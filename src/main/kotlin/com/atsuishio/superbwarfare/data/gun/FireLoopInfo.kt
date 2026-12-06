package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.serialization.kserializer.SerializedSoundEvent
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class FireLoopInfo {
    @SerializedName("Loop")
    @SerialName("Loop")
    var loop: SerializedSoundEvent? = null

    @SerializedName("Start")
    @SerialName("Start")
    var start: SerializedSoundEvent? = null

    @SerializedName("Tail")
    @SerialName("Tail")
    var tail: SerializedSoundEvent? = null

    @SerializedName("Loop1P")
    @SerialName("Loop1P")
    var loop1P: SerializedSoundEvent? = null

    @SerializedName("Start1P")
    @SerialName("Start1P")
    var start1P: SerializedSoundEvent? = null

    @SerializedName("Tail1P")
    @SerialName("Tail1P")
    var tail1P: SerializedSoundEvent? = null

    @SerializedName("LoopFar")
    @SerialName("LoopFar")
    var loopFar: SerializedSoundEvent? = null

    @SerializedName("TailFar")
    @SerialName("TailFar")
    var tailFar: SerializedSoundEvent? = null

    @SerializedName("StartTicks")
    @SerialName("StartTicks")
    var startTicks: Int = 0

    @SerializedName("HoldTicks")
    @SerialName("HoldTicks")
    var holdTicks: Int = 1

    @SerializedName("Volume")
    @SerialName("Volume")
    var volume: Float = 1.0f

    @SerializedName("NearRange")
    @SerialName("NearRange")
    var nearRange: Float = 150.0f

    @SerializedName("FarRange")
    @SerialName("FarRange")
    var farRange: Float = 270.0f

    @SerializedName("MaxRange")
    @SerialName("MaxRange")
    var maxRange: Float = 384.0f
}
