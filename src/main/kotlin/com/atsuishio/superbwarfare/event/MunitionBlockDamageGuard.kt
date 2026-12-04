package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.tools.CustomExplosion
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraftforge.event.level.ExplosionEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
object MunitionBlockDamageGuard {
    private val OWN_NAMESPACES: Set<String> = setOf("superbwarfare", "berts_vehicle_pack")

    @JvmStatic
    fun isMunition(entity: Entity?): Boolean {
        if (entity == null) return false
        val namespace = EntityType.getKey(entity.type).namespace
        if (namespace in OWN_NAMESPACES) return true
        return entity is Projectile && namespace != "minecraft"
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onDetonate(event: ExplosionEvent.Detonate) {
        if (event.level.isClientSide || ExplosionConfig.MUNITION_BLOCK_DAMAGE.get()) return
        val explosion = event.explosion
        if (explosion is CustomExplosion ||
            isMunition(explosion.directSourceEntity) ||
            isMunition(explosion.exploder)
        ) {
            event.affectedBlocks.clear()
        }
    }
}
