package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightTickResult
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.phys.Vec3
import kotlin.math.max

internal class AamTargetFlight(private val heading: Float) : VehicleFlightStrategy() {
    override fun tickServer(vehicle: VehicleEntity, input: VehicleFlightInputContext): VehicleFlightTickResult {
        return result(heading)
    }

    companion object {
        const val DEFAULT_DISTANCE: Int = 160
        const val MIN_DISTANCE: Int = 64
        const val MAX_DISTANCE: Int = 512
        const val LIFETIME_TICKS: Long = 1200L
        const val MAX_TARGETS: Int = 4
        const val SPEED_BLOCKS_PER_TICK: Double = 1.5

        fun spawnPosition(
            origin: Vec3,
            yaw: Float,
            distance: Int,
            terrainHeight: Int,
            maxBuildHeight: Int
        ): Vec3 {
            require(distance in MIN_DISTANCE..MAX_DISTANCE && yaw.isFinite())
            require(origin.x.isFinite() && origin.y.isFinite() && origin.z.isFinite())
            val ahead = origin.add(Vec3.directionFromRotation(0.0f, yaw).scale(distance.toDouble()))
            val altitude = max(origin.y + 24.0, terrainHeight.toDouble() + 32.0)
            require(altitude <= maxBuildHeight - 16.0) {
                "Not enough airspace here; use a lower, open area."
            }
            return Vec3(ahead.x, altitude, ahead.z)
        }

        fun result(yaw: Float): VehicleFlightTickResult {
            return VehicleFlightTickResult(
                Vec3.directionFromRotation(0.0f, yaw).scale(SPEED_BLOCKS_PER_TICK),
                0.0,
                0.0,
                0.55,
                0.55,
                yaw,
                0.0f,
                0.0f,
                true,
                1.0
            )
        }
    }
}
