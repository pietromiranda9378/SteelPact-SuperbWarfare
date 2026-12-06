package com.atsuishio.superbwarfare.world.phys

import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.world.phys.EntityHitResult

class ExtendedEntityRayTraceResult(result: EntityResult) : EntityHitResult(result.entity, result.hitVec) {
    @get:JvmName("isHeadshot")
    val headshot: Boolean = result.headshot

    @get:JvmName("isLegShot")
    val legShot: Boolean = result.legShot

    val hitPart: OBB.Part? = result.hitPart
}