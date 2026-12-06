package com.atsuishio.superbwarfare.api.weapon

data class ShotFrameReference(
    val weaponName: String,
    val positionSlot: Int?,
    val directionSlot: Int?,
    val muzzlePositionAttachment: String?,
    val muzzleDirectionAttachment: String?,
    val effectPositionAttachment: String?,
    val effectDirectionAttachment: String?,
    val sourceTransformSequence: Int,
    val sourceTransformServerTick: Long,
    val serverGameTime: Long
)
