package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.config.server.FarRenderConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.FarVehicleFrameMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.server.ServerLifecycleHooks
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.IdentityHashMap
import java.util.UUID

@EventBusSubscriber(modid = "superbwarfare")
object FarVehiclePublisher {
    private const val MAX_REGISTERED_VEHICLES: Int = 4096

    private val vehicles = FarVehicleRegistry<VehicleEntity>(
        MAX_REGISTERED_VEHICLES,
        { it.isRemoved },
        { it.level().getEntity(it.id) === it }
    )
    private val logger: Logger = LoggerFactory.getLogger(FarVehiclePublisher::class.java)
    private var lastCaptureWarning: Long = -1200L
    private var session: String = UUID.randomUUID().toString()
    private var sequence: Long = 0L

    @SubscribeEvent
    fun loaded(event: EntityJoinLevelEvent) {
        val vehicle = event.entity as? VehicleEntity ?: return
        if (!event.level.isClientSide) {
            vehicles.joined(vehicle)
            FarTerrainServer.remember(vehicle)
        }
    }

    @SubscribeEvent
    fun unloaded(event: EntityLeaveLevelEvent) {
        val vehicle = event.entity as? VehicleEntity ?: return
        if (!event.level.isClientSide) {
            FarTerrainServer.departed(vehicle)
            vehicles.left(vehicle)
        }
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        FarTerrainServer.clear()
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        vehicles.clear()
        FarTerrainServer.clear()
        session = UUID.randomUUID().toString()
        sequence = 0L
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.END) return
        val server = ServerLifecycleHooks.getCurrentServer() ?: return
        sequence++
        val interval = FarRenderConfig.INTERVAL.get()
        val maxVehicles = FarRenderConfig.MAX_VEHICLES.get()
        val publishing = Math.floorMod(sequence, interval.toLong()) == 0L
        val visible = if (FarTerrainServer.needsVehicleVisibility(publishing)) {
            vehicles.visible()
        } else {
            vehicles.prune()
            emptyList()
        }
        FarTerrainServer.tick(server, visible)
        if (!publishing) return

        val byId by lazy(LazyThreadSafetyMode.NONE) { visible.associateBy { it.uuid } }
        val captured = IdentityHashMap<VehicleEntity, FarVehicleSnapshot?>()

        for (player in server.playerList.players) {
            val level = player.serverLevel()
            val radius = FarTerrainServer.radius(player)
            if (radius == 0) continue

            val updates = if (!FarRenderConfig.ENABLED.get()) {
                emptyList()
            } else {
                FarTerrainServer.selectedIds(player)
                    .asSequence()
                    .mapNotNull { byId[it] }
                    .filter { it.level() === level && !it.isRemoved && !it.isInvisible }
                    .sortedWith(compareBy<VehicleEntity> { it.distanceToSqr(player) }.thenBy { it.id })
                    .take(maxVehicles)
                    .mapNotNull { vehicle ->
                        AircraftArmamentManager.publishFarIfChanged(player, vehicle)
                        if (!captured.containsKey(vehicle)) {
                            FarVehicleSimulationPolicy.resumeLoadedFlight(vehicle)
                            val snapshot = try {
                                FarVehicleCopies.capture(vehicle).takeIf { it.valid() }
                            } catch (ex: RuntimeException) {
                                if (sequence - lastCaptureWarning >= 1200L) {
                                    lastCaptureWarning = sequence
                                    logger.warn("Unable to capture far vehicle {}", vehicle.type, ex)
                                }
                                null
                            }
                            captured[vehicle] = snapshot
                        }
                        captured[vehicle]?.let { redactForViewer(it, vehicle, player) }
                    }
                    .toList()
            }

            val frame = FarTerrainServer.frame(player, updates)
            val parts = frame.chunked(16).ifEmpty { listOf(emptyList()) }
            EliteDiagnostics.record(
                player,
                "far_render",
                "FRAME_PUBLISHED",
                "sequence",
                sequence,
                "vehicles",
                frame.size,
                "parts",
                parts.size,
                "range",
                radius,
                "farthest_squared",
                frame.lastOrNull()?.distanceSquared(player.x, player.y, player.z),
                "registered",
                vehicles.size,
                "updated",
                updates.size,
                "retained_without_capture",
                frame.size - updates.size
            )
            parts.forEachIndexed { partIndex, chunk ->
                MinecraftUtil.sendPacketTo(
                    player,
                    FarVehicleFrameMessage(
                        session,
                        level.dimension().location().toString(),
                        sequence,
                        level.gameTime,
                        interval,
                        radius,
                        partIndex,
                        parts.size,
                        chunk,
                        FarTerrainServer.token(player),
                        FarTerrainServer.revision(player)
                    )
                )
            }
        }
    }

    private fun redactForViewer(
        snapshot: FarVehicleSnapshot,
        vehicle: VehicleEntity,
        viewer: ServerPlayer
    ): FarVehicleSnapshot =
        if (isAlliedObserver(vehicle, viewer)) snapshot else redactNonAlly(snapshot, vehicle.maxHealth)

    private fun isAlliedObserver(vehicle: VehicleEntity, viewer: ServerPlayer): Boolean {
        if (viewer.rootVehicle === vehicle) return true
        val viewerTeam = viewer.team ?: return false
        if (vehicle.team === viewerTeam) return true
        return vehicle.passengers.any { it === viewer || it.team === viewerTeam }
    }

    internal fun redactNonAlly(snapshot: FarVehicleSnapshot, maxHealth: Float): FarVehicleSnapshot =
        snapshot.copy(
            selectedWeapons = List(snapshot.selectedWeapons.size) { 0 },
            health = if (snapshot.wreck) 0.0f else maxHealth,
            wreck = false,
            turretEjected = false,
            turretBurned = false,
            occupied = false
        )
}
