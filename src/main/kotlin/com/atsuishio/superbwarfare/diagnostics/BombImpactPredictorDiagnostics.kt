package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombFlight
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPredictor
import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.authlib.GameProfile
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.util.FakePlayerFactory
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.ProjectileImpactEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin

@EventBusSubscriber(modid = "superbwarfare")
object BombImpactPredictorDiagnostics {
    private const val STORE: String = "berts_vehicle_pack:fab_250"
    private const val PASS_MISS_BLOCKS: Double = 0.5
    private var active: Run? = null
    private val CASES: List<Case> = listOf(
        Case("level_4_bpt", 4.0, 0.0, 0.0, 150.0),
        Case("level_8_bpt", 8.0, 0.0, 90.0, 150.0),
        Case("climb_18_deg", 6.0, 18.0, 180.0, 120.0),
        Case("dive_40_deg", 6.0, -40.0, 270.0, 200.0),
        Case("low_40_agl", 5.0, 0.0, 45.0, 40.0),
        Case("high_250_agl", 5.0, 0.0, 225.0, 250.0)
    )

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("bvp_bomb_ccip_test")
                .requires { it.hasPermission(2) }
                .executes { ctx ->
                    val s = ctx.source.server
                    val level = s.getLevel(Level.OVERWORLD) ?: return@executes 0
                    val online = ctx.source.player
                    val valid = if (online != null) {
                        online.gameProfile.name == "BvpDiagnostics" && s.playerCount == 1
                    } else {
                        s.playerCount == 0
                    }
                    if (active == null &&
                        valid &&
                        s.isDedicatedServer &&
                        !s.usesAuthentication() &&
                        s.localIp == "127.0.0.1" &&
                        s.port == 25579 &&
                        Files.isRegularFile(s.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))
                    ) {
                        val player = online ?: FakePlayerFactory.get(
                            level,
                            GameProfile(
                                UUID.nameUUIDFromBytes("BvpDiagnostics".toByteArray(Charsets.UTF_8)),
                                "BvpDiagnostics"
                            )
                        )
                        active = Run(level, player)
                        1
                    } else {
                        0
                    }
                }
        )
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.END) return
        val run = active ?: return
        try {
            if (run.tick()) {
                finish(null)
            }
        } catch (e: Exception) {
            finish(e)
        }
    }

    @SubscribeEvent
    fun impact(event: ProjectileImpactEvent) {
        val run = active ?: return
        if (event.entity === run.bomb && event.rayTraceResult.type == Type.BLOCK && run.impact == null) {
            run.impact = event.rayTraceResult.location
            val hit = event.rayTraceResult as? BlockHitResult
            run.impactBlock = hit?.let {
                ForgeRegistries.BLOCKS.getKey(run.level.getBlockState(it.blockPos).block)?.toString()
            }
        }
    }

    @SubscribeEvent
    fun stop(event: ServerStoppingEvent) {
        if (active != null) {
            finish(IllegalStateException("Server stopped"))
        }
    }

    private fun finish(error: Exception?) {
        val run = active
        active = null
        run?.finish(error)
    }

    private class Case(
        val name: String,
        val speed: Double,
        val pitch: Double,
        val yaw: Double,
        val agl: Double
    )

    private class Run(
        val level: ServerLevel,
        val player: ServerPlayer
    ) {
        val results = JsonArray()
        val forced = LinkedHashSet<ChunkPos>()
        var index: Int = 0
        var waiting: Int = 0
        var site: Vec3? = null
        var ground: Double = 0.0
        var bomb: AerialBombEntity? = null
        var impact: Vec3? = null
        var impactBlock: String? = null
        var age: Int = 0
        var viaHud: Vec3? = null
        var viaTrace: Vec3? = null
        var failures: Int = 0
        val store: JsonObject = AircraftArmamentRegistry.INSTANCE.stores[ResourceLocation(STORE)]
            ?: error("Real authored bomb missing")
        val bombData: JsonObject = store.getAsJsonObject("Bomb")
        val drag: Double = bombData.get("DragMultiplier").asDouble

        fun direction(case: Case): Vec3 {
            val yaw = Math.toRadians(case.yaw)
            val pitch = Math.toRadians(case.pitch)
            return Vec3(-sin(yaw) * cos(pitch), sin(pitch), cos(yaw) * cos(pitch))
        }

        fun siteOf(number: Int): BlockPos = BlockPos(2048 + number * 4096, 0, 2048)

        fun force(chunk: ChunkPos) {
            for (dx in -1..1) {
                for (dz in -1..1) {
                    val near = ChunkPos(chunk.x + dx, chunk.z + dz)
                    if (forced.add(near)) {
                        level.setChunkForced(near.x, near.z, true)
                    }
                }
            }
        }

        fun prepare(case: Case) {
            val base = siteOf(index)
            force(ChunkPos(base))
            ground = level.getChunk(base).getHeight(Types.MOTION_BLOCKING, base.x, base.z) + 1.0
            val origin = Vec3(base.x + 0.5, ground + case.agl, base.z + 0.5)
            AircraftBombPredictor.trace(
                origin,
                AircraftBombFlight.initialMotion(direction(case).scale(case.speed)),
                AircraftBombPredictor.entityGravity(bombData),
                drag
            ) { _, next ->
                force(ChunkPos(BlockPos.containing(next)))
                if (next.y < ground - 64.0) AircraftBombPredictor.Hit.UNKNOWN else AircraftBombPredictor.Hit.NONE
            }
            forced.forEach { level.getChunk(it.x, it.z) }
            site = origin
            waiting = 0
        }

        fun release(case: Case, origin: Vec3) {
            val plane = ForgeRegistries.ENTITY_TYPES
                .getValue(ResourceLocation("berts_vehicle_pack:su_25"))
                ?.create(level) as? VehicleEntity
                ?: error("Carrier unavailable")
            plane.setPos(origin)
            plane.yRot = case.yaw.toFloat()
            plane.yRotO = plane.yRot
            plane.xRot = (-case.pitch).toFloat()
            plane.xRotO = plane.xRot
            plane.deltaMovement = direction(case).scale(case.speed)
            check(level.addFreshEntity(plane)) { "Carrier refused" }

            val definition = AircraftArmamentManager.definition(plane)
                ?: error("Carrier has no armament definition")
            val mount = AircraftArmamentRegistry.INSTANCE.mounts(definition).firstOrNull { pair ->
                pair.getAsJsonArray("AllowedStores")?.any { it.asString == STORE } == true
            } ?: error("No su_25 mount carries $STORE")

            val key = mount.get("Id").asString
            val selections = CompoundTag().apply { putString(key, STORE) }
            plane.persistentData.put("BvpAircraftArmament", CompoundTag().apply { put("Selections", selections) })

            val mountPoint = AircraftMountSweep.position(
                mount,
                0,
                AircraftPylonRacks.INSTANCE.launchPosition(mount, store, 1, 0, STORE),
                plane.deltaMovement.length()
            )
            val offset = AircraftPylonRacks.INSTANCE.launchOffset(mount, store, 1, 0, STORE)

            viaHud = AircraftBombPredictor.predictImpact(plane, "AircraftStore:$key")
            val launchPoint = AircraftBombFlight.launchOrigin(plane, mountPoint.add(offset))
            viaTrace = AircraftBombPredictor.trace(
                launchPoint,
                AircraftBombFlight.initialMotion(plane.deltaMovement),
                AircraftBombPredictor.entityGravity(bombData),
                drag
            ) { point, next ->
                AircraftBombPredictor.terrainSegment(level, point, next, plane)
            }

            check(AircraftBombLauncher.launch(plane, player, mountPoint, store, null, offset)) { "Launch refused" }
            bomb = level.allEntities
                .filterIsInstance<AerialBombEntity>()
                .single {
                    it.persistentData.hasUUID("BvpBombAircraft") &&
                        it.persistentData.getUUID("BvpBombAircraft") == plane.uuid
                }
            plane.discard()
        }

        fun tick(): Boolean {
            if (index >= CASES.size) return true
            val case = CASES[index]
            val shot = bomb
            if (shot == null) {
                val origin = site
                if (origin == null) {
                    prepare(case)
                    return false
                }
                val ready = forced.all { level.isPositionEntityTicking(it.worldPosition) }
                if (!ready) {
                    waiting++
                    check(waiting < 1200) { "Chunks never reached entity ticking" }
                    return false
                }
                impact = null
                impactBlock = null
                age = 0
                release(case, origin)
                return false
            }

            age++
            if (!shot.isRemoved) {
                check(age < 620) { "${case.name}: bomb outlived its 600-tick life" }
                return false
            }

            record(case)
            bomb = null
            site = null
            index++
            return false
        }

        fun horizontal(a: Vec3, b: Vec3): Double = a.subtract(b).horizontalDistance()

        fun record(case: Case) {
            fun vec(out: JsonObject, name: String, value: Vec3?) {
                val array = JsonArray().also { arr ->
                    value?.let {
                        arr.add(it.x)
                        arr.add(it.y)
                        arr.add(it.z)
                    }
                }
                out.add(name, array)
            }

            val actual = impact
            val out = JsonObject()
            out.addProperty("case", case.name)
            out.addProperty("speedBlocksPerTick", case.speed)
            out.addProperty("pitchDegrees", case.pitch)
            out.addProperty("yawDegrees", case.yaw)
            out.addProperty("releaseAgl", case.agl)
            out.addProperty("flightTicks", age)
            vec(out, "predictedPredictImpact", viaHud)
            vec(out, "predictedTrace", viaTrace)
            vec(out, "actualImpact", actual)
            out.addProperty("impactBlock", impactBlock)

            val hud = if (actual != null && viaHud != null) horizontal(actual, viaHud!!) else Double.NaN
            val trace = if (actual != null && viaTrace != null) horizontal(actual, viaTrace!!) else Double.NaN
            if (hud.isFinite()) out.addProperty("horizontalMissPredictImpact", hud)
            if (trace.isFinite()) out.addProperty("horizontalMissTrace", trace)

            val pass = hud < PASS_MISS_BLOCKS && trace < PASS_MISS_BLOCKS
            out.addProperty("pass", pass)
            if (!pass) failures++
            results.add(out)
        }

        fun finish(error: Exception?) {
            bomb?.takeUnless { it.isRemoved }?.discard()
            forced.forEach { level.setChunkForced(it.x, it.z, false) }
            val out = JsonObject().apply {
                addProperty(
                    "status",
                    if (error == null && failures == 0 && results.size() == CASES.size) "PASS" else "FAIL"
                )
                addProperty("store", STORE)
                addProperty("carrier", "berts_vehicle_pack:su_25")
                addProperty("passMissBlocks", PASS_MISS_BLOCKS)
                add("cases", results)
                error?.let { addProperty("error", it.toString()) }
            }
            Files.writeString(
                Path.of("bomb-ccip-accuracy.json"),
                GsonBuilder().setPrettyPrinting().create().toJson(out)
            )
            level.server.sendSystemMessage(Component.literal("BOMB_CCIP_RESULT ${out.get("status").asString}"))
        }
    }
}
