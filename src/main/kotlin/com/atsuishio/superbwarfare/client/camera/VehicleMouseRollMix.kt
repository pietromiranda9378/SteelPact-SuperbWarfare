package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import kotlin.math.abs

object VehicleMouseRollMix {
    private val GROUND_TYPES: Set<VehicleType> = setOf(
        VehicleType.TANK,
        VehicleType.APC,
        VehicleType.AA,
        VehicleType.CAR,
        VehicleType.ARTILLERY,
        VehicleType.DEFENSE
    )

    @JvmStatic
    fun appliesRollMix(hasFlightStrategy: Boolean, type: VehicleType?): Boolean {
        return hasFlightStrategy || type !in GROUND_TYPES
    }

    @JvmStatic
    fun mixYaw(dx: Double, dy: Double, roll: Float): Double {
        val absRoll = abs(roll)
        var i = when {
            roll < 0.0F -> 1.0
            roll > 0.0F -> -1.0
            else -> 0.0
        }
        if (absRoll > 90.0F) {
            i *= 1 - (absRoll - 90) / 90
        }
        return (1 - absRoll / 90) * dx + absRoll / 90 * dy * i
    }

    @JvmStatic
    fun mixPitch(dy: Double, dx: Double, roll: Float): Double {
        val absRoll = abs(roll)
        return (1 - absRoll / 90) * dy + absRoll / 90 * dx * (if (roll < 0.0F) -1 else 1)
    }
}
