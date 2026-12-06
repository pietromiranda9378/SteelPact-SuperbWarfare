package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.util.IdentityHashMap
import java.util.Locale
import java.util.UUID
import kotlin.math.max

@EventBusSubscriber(modid = "superbwarfare")
object AamTestTargets {
    private const val MARKER: String = "SbwAamTestTarget"
    private val ticket: TicketType<UUID> = TicketType.create("sbw_aam_test", UUID::compareTo, 40)
    private val owners = LinkedHashMap<UUID, Run>()
    private val vehicles = IdentityHashMap<VehicleEntity, Run>()
    private val outcomes = LinkedHashMap<UUID, String>()

    @JvmStatic
    fun flightStrategy(vehicle: VehicleEntity): VehicleFlightStrategy? {
        if (vehicle.level().isClientSide || vehicle.isRemoved || vehicle.isWreck || vehicle.health <= 0.0f) {
            return null
        }
        return vehicles[vehicle]?.flight
    }

    fun spawn(player: ServerPlayer, distance: Int): String {
        require(distance in AamTargetFlight.MIN_DISTANCE..AamTargetFlight.MAX_DISTANCE) {
            "Target distance must be 64..512 blocks."
        }
        require(player.uuid in owners || owners.size < AamTargetFlight.MAX_TARGETS) {
            "Four AAM targets are already active; clear one or wait for cleanup."
        }

        val level = player.serverLevel()
        val heading = (player.vehicle as? VehicleEntity)?.yRot ?: player.yRot
        val origin = player.eyePosition
        val block = BlockPos.containing(origin.add(Vec3.directionFromRotation(0.0f, heading).scale(distance.toDouble())))
        require(level.worldBorder.isWithinBounds(block)) {
            "Target would be outside the world border."
        }

        val terrain = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, block.x, block.z)
        val position = AamTargetFlight.spawnPosition(origin, heading, distance, terrain, level.maxBuildHeight)

        val type = listOf("berts_vehicle_pack:mig_15bis", "superbwarfare:a_10a")
            .firstNotNullOfOrNull { ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation(it)) }
            ?: throw IllegalArgumentException("No supported aircraft is registered.")
        val vehicle = type.create(level) as? VehicleEntity
            ?: throw IllegalArgumentException("Registered target is not an SBW vehicle.")
        require(vehicle.vehicleType == VehicleType.AIRPLANE) {
            "Target must be an aircraft."
        }

        vehicle.moveTo(position.x, position.y, position.z, heading, 0.0f)
        vehicle.applyVehicleFlightAttitude(heading, 0.0f, 0.0f)
        vehicle.deltaMovement = AamTargetFlight.result(heading).motion
        vehicle.setOnGround(false)
        vehicle.setLastDriverUUID("")
        vehicle.isInvulnerable = false
        vehicle.customName = Component.literal("AAM TEST TARGET")
        vehicle.isCustomNameVisible = true
        vehicle.persistentData.putBoolean(MARKER, true)

        val run = Run(player, vehicle, heading)
        val previous = owners.put(player.uuid, run)
        vehicles[vehicle] = run
        try {
            updateTickets(run)
            require(level.addFreshEntity(vehicle)) {
                "The server rejected the target spawn."
            }
            vehicle.health = vehicle.maxHealth
        } catch (e: Exception) {
            owners.remove(player.uuid)
            if (previous != null) {
                owners[player.uuid] = previous
            }
            remove(run)
            throw e
        }

        previous?.let { remove(it) }
        outcomes.remove(player.uuid)
        return "AAM target spawned ${distance}m ahead, flying straight at 108 km/h. It expires in 60s. /sbw test status; /sbw test clear."
    }

    fun status(player: ServerPlayer): String {
        val run = owners[player.uuid]
            ?: return outcomes[player.uuid] ?: "No AAM target. Use /sbw test aircraft [64..512]."
        val v = run.vehicle
        val distance = if (player.level() == run.level) "${player.distanceTo(v).toInt()}m" else "other dimension"
        val secondsLeft = ((run.expires - run.level.gameTime).coerceAtLeast(0L) + 19L) / 20L
        val state = when {
            v.isWreck || v.health <= 0.0f -> "destroyed"
            v.onGround() -> "grounded"
            else -> "airborne"
        }
        return java.lang.String.format(
            Locale.ROOT,
            "AAM target %s: HP %.0f/%.0f, %s, %ds left; %s.",
            v.uuid.toString().take(8),
            max(v.health, 0.0f),
            v.maxHealth,
            distance,
            secondsLeft,
            state
        )
    }

    fun clear(player: ServerPlayer): String {
        val run = owners.remove(player.uuid) ?: return "No active AAM target to clear."
        remove(run)
        return "AAM target cleared.".also { recordOutcome(player.uuid, it) }
    }

    private fun recordOutcome(owner: UUID, message: String) {
        outcomes[owner] = message
        while (outcomes.size > 16) {
            outcomes.remove(outcomes.keys.first())
        }
    }

    private fun updateTickets(run: Run) {
        val next = run.vehicle.position().add(AamTargetFlight.result(run.heading).motion.scale(8.0))
        val needed = setOf(run.vehicle.chunkPosition(), ChunkPos(BlockPos.containing(next)))
        for (old in run.tickets - needed) {
            run.level.chunkSource.removeRegionTicket(ticket, old, 2, run.vehicle.uuid)
        }
        for (pos in needed) {
            if (pos !in run.tickets || run.level.gameTime % 20L == 0L) {
                run.level.chunkSource.addRegionTicket(ticket, pos, 2, run.vehicle.uuid)
            }
        }
        run.tickets.clear()
        run.tickets.addAll(needed)
    }

    private fun remove(run: Run) {
        vehicles.remove(run.vehicle)
        for (pos in run.tickets) {
            run.level.chunkSource.removeRegionTicket(ticket, pos, 2, run.vehicle.uuid)
        }
        run.tickets.clear()
        if (!run.vehicle.isRemoved) {
            run.vehicle.discard()
        }
    }

    private fun finish(run: Run, reason: String) {
        if (owners[run.owner.uuid] !== run) return
        owners.remove(run.owner.uuid)
        val message = "$reason Final target HP ${max(run.vehicle.health, 0.0f).toInt()}/${run.vehicle.maxHealth.toInt()}."
        recordOutcome(run.owner.uuid, message)
        if (run.owner.connection.connection.isConnected) {
            run.owner.sendSystemMessage(Component.literal(message))
        }
        remove(run)
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.START) return
        for (run in owners.values.toList()) {
            val vehicle = run.vehicle
            if (!run.owner.connection.connection.isConnected || run.owner.level() != run.level) {
                finish(run, "AAM target cleaned up after owner left.")
                continue
            }
            if (vehicle.isRemoved) {
                finish(run, "AAM target removed.")
                continue
            }
            if (vehicle.isWreck || vehicle.health <= 0.0f) {
                val deadAt = run.wreckAt ?: run.level.gameTime.also { run.wreckAt = it }
                if (vehicle.sympatheticDetonated && run.level.gameTime - deadAt >= 100L) {
                    finish(run, "AAM target destroyed.")
                    continue
                }
            }
            when {
                run.level.gameTime >= run.expires -> finish(run, "AAM target expired.")
                vehicle.isVehicle -> finish(run, "AAM target test ended because it was occupied.")
                else -> updateTickets(run)
            }
        }
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        if (event.level is ServerLevel &&
            event.entity.persistentData.getBoolean(MARKER) &&
            event.entity !in vehicles
        ) {
            event.isCanceled = true
            event.entity.discard()
        }
    }

    @SubscribeEvent
    fun logout(event: PlayerLoggedOutEvent) {
        owners.remove(event.entity.uuid)?.let(::remove)
        outcomes.remove(event.entity.uuid)
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        owners.values.toList().forEach(::remove)
        owners.clear()
        vehicles.clear()
        outcomes.clear()
    }

    private class Run(
        val owner: ServerPlayer,
        val vehicle: VehicleEntity,
        val heading: Float
    ) {
        val level: ServerLevel = owner.serverLevel()
        val expires: Long = level.gameTime + AamTargetFlight.LIFETIME_TICKS
        val flight = AamTargetFlight(heading)
        val tickets = LinkedHashSet<ChunkPos>()
        var wreckAt: Long? = null
    }
}
