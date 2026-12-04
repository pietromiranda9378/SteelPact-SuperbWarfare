package com.atsuishio.superbwarfare.api.aircraft

object AircraftStoreModelForward {
    const val KEY: String = "ModelForward"
    const val NEGATIVE_Z: String = "-Z"
    const val POSITIVE_Z: String = "+Z"
    const val DEFAULT: String = "-Z"
    val values: Set<String> = setOf("-Z", "+Z")

    fun mountYawDegrees(modelForward: String): Float {
        return if (modelForward == "+Z") 180.0f else 0.0f
    }
}
