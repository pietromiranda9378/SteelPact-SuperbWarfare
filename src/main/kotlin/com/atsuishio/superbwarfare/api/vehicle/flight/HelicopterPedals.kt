package com.atsuishio.superbwarfare.api.vehicle.flight

object HelicopterPedals {
    const val YAW_LEFT_INPUT_BIT: Int = 1024
    const val YAW_RIGHT_INPUT_BIT: Int = 2048

    @JvmStatic
    fun direction(bits: Int): Int {
        val left = (bits and YAW_LEFT_INPUT_BIT) != 0
        val right = (bits and YAW_RIGHT_INPUT_BIT) != 0
        return when {
            left == right -> 0
            right -> 1
            else -> -1
        }
    }
}
