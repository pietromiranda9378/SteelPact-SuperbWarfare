package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.entity.Entity

object BallisticArrival {
    @JvmStatic
    fun arrived(entity: Entity) {
        if (entity.level().isClientSide && !entity.isRemoved) {
            if (entity is SmoothedBallisticProjectile) {
                ClientBallisticArrival.arrived(entity)
            }
        }
    }
}
