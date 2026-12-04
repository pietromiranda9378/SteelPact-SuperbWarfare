package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.Vec3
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

@EventBusSubscriber(modid = "superbwarfare")
object DistantBombDiagnostics {
    private var active: Run? = null

    @SubscribeEvent
    fun commands(event: RegisterCommandsEvent) {
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return
        event.dispatcher.register(
            Commands.literal("bvp_distant_bomb_test")
                .requires { it.hasPermission(2) }
                .executes { ctx ->
                    val p = ctx.source.playerOrException
                    val s = p.server
                    if (active == null &&
                        !p.isPassenger &&
                        s.isDedicatedServer &&
                        !s.usesAuthentication() &&
                        s.localIp == "127.0.0.1" &&
                        s.port == 25579 &&
                        s.playerCount == 1 &&
                        p.gameProfile.name == "BvpDiagnostics" &&
                        p.abilities.instabuild &&
                        p.level().dimension() == Level.OVERWORLD &&
                        Files.isRegularFile(s.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))
                    ) {
                        val run = Run(p)
                        active = run
                        try {
                            run.prepare()
                        } catch (e: Exception) {
                            finish(e)
                        }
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
        if (event.entity === run.bomb && event.rayTraceResult.type == Type.BLOCK) {
            run.impact = event.rayTraceResult.location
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

    private class Run(val player: ServerPlayer) {
        val level = player.serverLevel()
        val previous = player.position()
        val yaw = player.yRot
        val pitch = player.xRot
        val origin = Vec3(14336.5, 1600.0, 14336.5)
        val cases = JsonArray()
        var carrier: VehicleEntity? = null
        var bomb: AerialBombEntity? = null
        var impact: Vec3? = null
        var age: Int = 0

        fun checkCase(name: String, pass: Boolean) {
            val entry = JsonObject().apply {
                addProperty("case", name)
                addProperty("pass", pass)
                addProperty("tick", age)
            }
            cases.add(entry)
            check(pass) { name }
        }

        fun prepare() {
            val store = AircraftArmamentRegistry.INSTANCE.stores[ResourceLocation("berts_vehicle_pack:fab_250")]
                ?: error("Real authored bomb missing")
            player.teleportTo(level, origin.x, origin.y, origin.z, 0.0f, 85.0f)
            val plane = ForgeRegistries.ENTITY_TYPES
                .getValue(ResourceLocation("berts_vehicle_pack:su_25"))
                ?.create(level) as? VehicleEntity
                ?: error("Carrier unavailable")
            carrier = plane
            plane.setPos(origin)
            plane.deltaMovement = Vec3(0.0, 0.0, 8.0)
            checkCase("real carrier accepted", level.addFreshEntity(plane))
            checkCase(
                "authored dumb bomb launched",
                AircraftBombLauncher.launch(plane, player, Vec3(0.0, -2.0, 0.0), store)
            )
            val spawned = level.allEntities
                .filterIsInstance<AerialBombEntity>()
                .single {
                    it.persistentData.hasUUID("BvpBombAircraft") &&
                        it.persistentData.getUUID("BvpBombAircraft") == plane.uuid
                }
            bomb = spawned
            plane.discard()
            checkCase("bomb has authored 600-tick native life", spawned.life == 600)
        }

        fun tick(): Boolean {
            age++
            val current = bomb ?: error("No bomb")
            if (age == 145) {
                checkCase("bomb survives old seven-second limit", !current.isRemoved)
                checkCase("bomb advances beyond ordinary terrain loading", current.z - origin.z > 450.0)
            }
            if (current.isRemoved) {
                checkCase("real block collision observed before removal", impact != null)
                checkCase("impact occurs after seven seconds", age > 140)
                checkCase("impact more than 512 blocks away", impact!!.subtract(origin).horizontalDistance() > 512.0)
                return true
            }
            check(age < 580) { "Bomb stalled or missed its real impact before authored lifetime" }
            return false
        }

        fun finish(error: Exception?) {
            bomb?.takeUnless { it.isRemoved }?.discard()
            carrier?.takeUnless { it.isRemoved }?.discard()
            player.teleportTo(level, previous.x, previous.y, previous.z, yaw, pitch)
            val out = JsonObject().apply {
                addProperty("status", if (error == null) "PASS" else "FAIL")
                add("cases", cases)
                error?.let { addProperty("error", it.toString()) }
                impact?.let { addProperty("impact", it.toString()) }
            }
            Files.writeString(
                Path.of("distant-bomb-reliability.json"),
                GsonBuilder().setPrettyPrinting().create().toJson(out)
            )
            player.sendSystemMessage(Component.literal("Distant bomb reliability: ${out.get("status").asString}"))
        }
    }
}
