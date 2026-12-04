package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.effect.TransientLights
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.destruction.TurretEjectionPolicy
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.google.gson.GsonBuilder
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.Commands
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@EventBusSubscriber(modid = "superbwarfare")
object TankDeathDiagnostics {
    private const val KILL_TICK: Int = 100
    private const val AFTER_TICKS: Int = 500
    private val RACK_CAUSE = ResourceLocation("berts_vehicle_pack", "ammo_rack")
    private val RACK_PROFILE = ResourceLocation("berts_vehicle_pack", "ammo_rack_explosion")
    private val RACK_CRUSH = ResourceLocation("berts_vehicle_pack", "ammo_rack_turret_crush")
    private var active: Run? = null

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("bvp_tank_death")
                .requires { it.hasPermission(2) }
                .then(
                    Commands.argument("label", StringArgumentType.word())
                        .then(
                            Commands.argument("vehicle", StringArgumentType.word())
                                .then(
                                    Commands.argument("count", IntegerArgumentType.integer(1, 20))
                                        .then(
                                            Commands.argument("distance", IntegerArgumentType.integer(4, 400))
                                                .then(
                                                    Commands.argument("mode", StringArgumentType.word())
                                                        .executes { context ->
                                                            val label = StringArgumentType.getString(context, "label")
                                                            val mode = StringArgumentType.getString(context, "mode")
                                                            val player = context.source.playerOrException
                                                            if (active == null &&
                                                                Regex("[A-Za-z0-9_-]{1,40}").matches(label) &&
                                                                mode in setOf("rack", "plain") &&
                                                                player.vehicle == null &&
                                                                player.server.isDedicatedServer &&
                                                                player.server.localIp == "127.0.0.1"
                                                            ) {
                                                                val run = Run(
                                                                    player,
                                                                    label,
                                                                    StringArgumentType.getString(context, "vehicle"),
                                                                    IntegerArgumentType.getInteger(context, "count"),
                                                                    IntegerArgumentType.getInteger(context, "distance"),
                                                                    mode == "rack"
                                                                )
                                                                active = run
                                                                try {
                                                                    run.prepare()
                                                                } catch (e: Exception) {
                                                                    run.finish("ERROR", e.toString())
                                                                }
                                                                if (active != null) 1 else 0
                                                            } else {
                                                                0
                                                            }
                                                        }
                                                )
                                        )
                                )
                        )
                )
        )
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun tickStart(event: ServerTickEvent) {
        val run = active ?: return
        if (event.phase == Phase.START && event.server == run.player.server) {
            run.tickStart = System.nanoTime()
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun tickEnd(event: ServerTickEvent) {
        val run = active ?: return
        if (event.phase == Phase.END && event.server == run.player.server) {
            try {
                run.tick()
            } catch (e: Exception) {
                run.finish("ERROR", e.stackTraceToString().take(2000))
            }
        }
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        val run = active ?: return
        if (run.player.server === event.server) {
            run.finish("STOPPED", "Server stopping")
        }
    }

    private class Run(
        val player: ServerPlayer,
        val label: String,
        val vehicleId: String,
        val count: Int,
        val distance: Int,
        val rack: Boolean
    ) {
        val level = player.serverLevel()
        val vehicles = ArrayList<VehicleEntity>()
        val tickMs = ArrayList<Double>()
        var tickStart: Long = 0L
        var killMs: Double = 0.0
        var elapsed: Int = 0
        val origin: Vec3 = player.position()

        fun prepare() {
            val type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation("berts_vehicle_pack", vehicleId))
                ?: error("Unknown vehicle $vehicleId")
            val yaw = Math.toRadians(player.yRot.toDouble())
            val forward = Vec3(-sin(yaw), 0.0, cos(yaw))
            val right = Vec3(-forward.z, 0.0, forward.x)
            val ground = level.getHeight(Types.MOTION_BLOCKING, origin.x.toInt(), origin.z.toInt()).toDouble()
            for (i in 0 until count) {
                val at = origin
                    .add(forward.scale(distance.toDouble()))
                    .add(right.scale((i - (count - 1) / 2.0) * 8.0))
                val vehicle = type.create(level) as? VehicleEntity
                    ?: error("Not a vehicle: $vehicleId")
                vehicle.load(CompoundTag())
                vehicle.moveTo(at.x, ground, at.z, player.yRot + 180.0f, 0.0f)
                check(level.addFreshEntity(vehicle)) { "Insertion failed" }
                vehicles.add(vehicle)
            }
            log("SPAWNED", "count" to count, "distance" to distance)
        }

        fun tick() {
            elapsed++
            val ms = (System.nanoTime() - tickStart) / 1_000_000.0
            if (elapsed == KILL_TICK) {
                log("KILL")
                val start = System.nanoTime()
                vehicles.forEach(::kill)
                killMs = (System.nanoTime() - start) / 1_000_000.0
            }
            if (elapsed >= KILL_TICK) {
                tickMs.add(ms)
            }
            if (elapsed == KILL_TICK + AFTER_TICKS) {
                finish("OK", null)
            }
        }

        fun kill(vehicle: VehicleEntity) {
            val source = ModDamageTypes.causeCustomExplosionDamage(level.registryAccess(), player, player)
            val hit = vehicle.position().add(0.0, vehicle.bbHeight * 0.6, 0.0)
            val contextBuilder = VehicleDestructionContext.builder()
                .directSource(vehicle)
                .attacker(player)
                .turretPolicy(TurretEjectionPolicy.FORCE_EJECT)
            if (rack) {
                contextBuilder
                    .turretImpulse(vehicle.getUpVec(1.0f).scale(1.25).add(vehicle.deltaMovement).add(0.0, 0.65, 0.0))
                    .turretCrushPolicy(RACK_CRUSH)
                    .explosionCause(RACK_CAUSE)
                    .explosionProfile(RACK_PROFILE)
                    .particlePosition(hit)
            }
            val context = contextBuilder
                .wreckVisual(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type))
                .build()
            vehicle.applyResolvedDamage(
                ResolvedVehicleDamageRequest(
                    source,
                    max(1.0f, vehicle.health),
                    ResolvedVehicleModulePolicy.SKIP_NATIVE,
                    context,
                    true,
                    true
                )
            )
            if (rack && !vehicle.deathFireball()) {
                TransientLights.spawn(level, hit, 15, 12)
            }
        }

        fun entities(): Map<String, Int> {
            val counts = HashMap<String, Int>()
            val box = AABB(origin, origin).inflate(distance + count * 8.0 + 64.0)
            for (entity in level.getEntities(null, box) { it !is ServerPlayer }) {
                counts.merge(ForgeRegistries.ENTITY_TYPES.getKey(entity.type).toString(), 1, Int::plus)
            }
            return counts
        }

        fun log(event: String, vararg extra: Pair<String, Any>) {
            Mod.LOGGER.info(
                "BVP_TANKDEATH {} {} {}",
                label,
                event,
                extra.joinToString(" ") { "${it.first}=${it.second}" }
            )
        }

        fun finish(status: String, error: String?) {
            active = null
            val sorted = tickMs.sorted()
            fun pct(p: Double): Double =
                if (sorted.isEmpty()) 0.0 else sorted[(p * sorted.size).toInt().coerceIn(0, sorted.size - 1)]

            val report = linkedMapOf<String, Any?>(
                "label" to label,
                "status" to status,
                "error" to error,
                "completedUtc" to Instant.now().toString(),
                "vehicle" to vehicleId,
                "count" to count,
                "distance" to distance,
                "mode" to if (rack) "rack" else "plain",
                "killCallMs" to killMs,
                "killTickMs" to tickMs.firstOrNull(),
                "firstSecondMeanMs" to tickMs.take(20).average().takeIf { !it.isNaN() },
                "after25sMs" to linkedMapOf(
                    "mean" to tickMs.average().takeIf { !it.isNaN() },
                    "p50" to pct(0.5),
                    "p95" to pct(0.95),
                    "max" to sorted.lastOrNull()
                ),
                "entitiesAtEnd" to entities()
            )
            runCatching {
                val dir = Path.of("logs", "bvp-tankdeath")
                Files.createDirectories(dir)
                Files.writeString(
                    dir.resolve("$label.json"),
                    GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report)
                )
            }
            log(
                "END",
                "status" to status,
                "killTickMs" to (tickMs.firstOrNull() ?: 0.0),
                "entities" to report["entitiesAtEnd"].toString().replace(' ', '_')
            )
            level.getEntities(
                null,
                AABB(origin, origin).inflate(distance + count * 8.0 + 64.0)
            ) {
                it is VehicleEntity || it is TurretWreckEntity || it is ItemEntity
            }.forEach { it.discard() }
            player.sendSystemMessage(Component.literal("Tank death $label: $status"))
        }
    }
}
