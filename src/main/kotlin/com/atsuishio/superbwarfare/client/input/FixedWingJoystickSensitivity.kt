package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig

object FixedWingJoystickSensitivity {
    const val MINIMUM: Double = 0.1
    const val MAXIMUM: Double = 2.0
    const val DEFAULT: Double = 1.0

    @JvmStatic
    fun normalize(value: Double): Double {
        return if (value.isFinite()) value.coerceIn(MINIMUM, MAXIMUM) else DEFAULT
    }

    @JvmStatic
    fun get(): Double {
        return normalize(PlaneControlConfig.JOYSTICK_SENSITIVITY.get())
    }

    @JvmStatic
    fun setAndSave(value: Double) {
        val normalized = normalize(value)
        if (PlaneControlConfig.JOYSTICK_SENSITIVITY.get() != normalized) {
            PlaneControlConfig.JOYSTICK_SENSITIVITY.set(normalized)
            PlaneControlConfig.JOYSTICK_SENSITIVITY.save()
        }
    }

    @JvmStatic
    fun scale(delta: Double, multiplier: Double): Double {
        return delta * normalize(multiplier)
    }
}
