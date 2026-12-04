package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig

object FixedWingPitchControl {
    const val DEFAULT_INVERTED = false

    @JvmStatic
    fun isInverted(): Boolean = PlaneControlConfig.INVERT_POINTING_PITCH.get()

    @JvmStatic
    fun setAndSave(inverted: Boolean) {
        if (PlaneControlConfig.INVERT_POINTING_PITCH.get() != inverted) {
            PlaneControlConfig.INVERT_POINTING_PITCH.set(inverted)
            PlaneControlConfig.INVERT_POINTING_PITCH.save()
        }
    }

    @JvmStatic
    fun apply(delta: Double): Double = if (isInverted()) -delta else delta
}
