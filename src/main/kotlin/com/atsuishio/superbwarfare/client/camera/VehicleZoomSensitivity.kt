package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import kotlin.math.cbrt
import kotlin.math.tan

object VehicleZoomSensitivity {
    @JvmStatic
    fun preCubeFactor(baseFovDegrees: Double, magnification: Double): Double {
        return cbrt(turnRateFactor(baseFovDegrees, magnification))
    }

    @JvmStatic
    fun turnRateFactor(baseFovDegrees: Double, magnification: Double): Double {
        if (!magnification.isFinite() || magnification <= 1.0) {
            return 1.0
        }
        return if (baseFovDegrees.isFinite() && baseFovDegrees > 0.0 && baseFovDegrees < 180.0) {
            tan(Math.toRadians(baseFovDegrees / magnification) / 2.0) / tan(Math.toRadians(baseFovDegrees) / 2.0)
        } else {
            1.0 / magnification
        }
    }

    @JvmStatic
    fun currentPreCubeFactor(vehicle: VehicleEntity): Double {
        return VehicleZoomSensitivityClient.current(vehicle)
    }
}
