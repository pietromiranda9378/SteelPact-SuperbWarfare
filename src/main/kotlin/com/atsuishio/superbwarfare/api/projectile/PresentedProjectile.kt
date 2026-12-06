package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.resources.ResourceLocation

interface PresentedProjectile {
    fun getPresentationId(): ResourceLocation?

    fun setPresentationId(id: ResourceLocation?)
}
