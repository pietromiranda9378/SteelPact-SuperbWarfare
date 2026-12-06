package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.resources.ResourceLocation

interface ProfiledProjectile {
    fun getProjectileProfileId(): ResourceLocation?

    fun getResolvedProjectileProfile(): ResolvedProjectileProfile?

    fun setProjectileProfileId(id: ResourceLocation?)

    fun copyProjectileProfileFrom(source: ProfiledProjectile) {
        setProjectileProfileId(source.getProjectileProfileId())
    }
}
