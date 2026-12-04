package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts
import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import java.util.concurrent.ConcurrentSkipListMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

object ProjectileTrailProviders {
    private val fallbackProviders = ConcurrentSkipListMap<String, ProjectileTrailProvider>()

    @JvmStatic
    fun registerFallback(id: ResourceLocation, provider: ProjectileTrailProvider) {
        fallbackProviders[id.toString()] = provider
    }

    @JvmStatic
    fun unregisterFallback(id: ResourceLocation) {
        fallbackProviders.remove(id.toString())
    }

    @JvmStatic
    fun emit(projectile: FastThrowableProjectile, kind: ProjectileTrailKind): Boolean {
        val suppressGuided = (projectile.level().isClientSide && ClientProjectileTerrainImpacts.hidden(projectile))
            || (projectile is WireGuideMissileEntity && projectile.suppressesGuidedPropulsionTrail())
        val trailMode = ProjectileProfiles.resolve(projectile)?.trailMode ?: ProjectileTrailMode.DEFAULT
        return emitDecision(suppressGuided, trailMode) {
            fallbackProviders.values.any { it.emit(projectile, kind) }
        }
    }

    internal fun emitDecision(suppressGuidedTrail: Boolean, trailMode: ProjectileTrailMode, invokeProviders: () -> Boolean): Boolean {
        if (suppressGuidedTrail) return true
        return trailMode === ProjectileTrailMode.SUPPRESS || invokeProviders()
    }

    @JvmStatic
    fun suppressesNativeLaunchFx(entity: Entity): Boolean {
        if (entity is WireGuideMissileEntity && entity.suppressesGuidedPropulsionTrail()) {
            return true
        }
        val trailMode = ProjectileProfiles.resolve(entity)?.trailMode ?: ProjectileTrailMode.DEFAULT
        return when (trailMode) {
            ProjectileTrailMode.DEFAULT -> false
            ProjectileTrailMode.SUPPRESS, ProjectileTrailMode.CUSTOM -> true
        }
    }
}
