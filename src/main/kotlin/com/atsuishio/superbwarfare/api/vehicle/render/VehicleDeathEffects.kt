package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import java.util.UUID
import java.util.WeakHashMap

object VehicleDeathEffects {
    private val audiences = WeakHashMap<VehicleEntity, Audience>()
    private val exclusions = ThreadLocal<Set<UUID>?>()
    private val retained = ThreadLocal<VehicleEntity?>()

    fun capture(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        val tracked = (level.chunkSource.chunkMap as FarProjectileChunkMapAccessor)
            .`sbw$trackedEntities`()[vehicle.id] as? FarProjectileTrackedEntityAccessor
        val native = tracked?.`sbw$seenBy`()?.mapTo(HashSet()) { it.player.uuid } ?: emptySet()
        val excluded = level.players()
            .filter { FarTerrainServer.selected(it, vehicle) && it.uuid !in native }
            .mapTo(HashSet()) { it.uuid }
        audiences.entries.removeIf { (key, value) ->
            key.level() === level && level.gameTime - value.tick > 100L
        }
        audiences[vehicle] = Audience(level.gameTime, excluded)
        EliteDiagnostics.record(vehicle, "far_death", "AUDIENCE", "native", native.size, "compact", excluded.size)
    }

    fun exclusionsFor(vehicle: VehicleEntity): Set<UUID> {
        if (vehicle.vehicleType != VehicleType.AIRPLANE && vehicle.vehicleType != VehicleType.HELICOPTER) {
            if (!audiences.containsKey(vehicle)) {
                capture(vehicle)
            }
            return audiences[vehicle]?.excluded ?: emptySet()
        }
        return emptySet()
    }

    @JvmStatic
    fun allowsFullFx(player: UUID): Boolean {
        val current = exclusions.get() ?: emptySet()
        return player !in current
    }

    fun retainedRecipient(player: ServerPlayer): Boolean {
        val vehicle = retained.get() ?: return false
        return vehicle.level() === player.level() && FarTerrainServer.selected(player, vehicle)
    }

    fun withRetainedAircraft(vehicle: VehicleEntity?, action: () -> Unit) {
        val previous = retained.get()
        retained.set(
            if (vehicle != null && (vehicle.vehicleType === VehicleType.AIRPLANE || vehicle.vehicleType === VehicleType.HELICOPTER)) {
                vehicle
            } else {
                null
            }
        )
        try {
            action()
        } finally {
            if (previous == null) {
                retained.remove()
            } else {
                retained.set(previous)
            }
        }
    }

    fun withExclusions(excluded: Set<UUID>?, action: () -> Unit) {
        val previous = exclusions.get()
        exclusions.set(excluded)
        try {
            action()
        } finally {
            if (previous == null) {
                exclusions.remove()
            } else {
                exclusions.set(previous)
            }
        }
    }

    private data class Audience(
        val tick: Long,
        val excluded: Set<UUID>,
    )
}
