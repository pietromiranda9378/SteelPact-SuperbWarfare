package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.mojang.logging.LogUtils
import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger

object ProjectileProfilePolicies {
    private val logger: Logger = LogUtils.getLogger()
    private val providers = OrderedProviderRegistry<ResourceLocation, ProjectileProfilePolicy>()

    @JvmStatic
    fun register(id: ResourceLocation, provider: ProjectileProfilePolicy) {
        providers.register(id, provider)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean {
        return providers.unregister(id)
    }

    @JvmStatic
    fun presentation(input: ProjectilePresentationInput): ProjectilePresentationPatch? {
        for ((id, provider) in providers.snapshot()) {
            try {
                provider.presentation(input)?.let { return it }
            } catch (e: RuntimeException) {
                logger.warn("Projectile presentation policy {} failed for {}", id, input.template.id, e)
            }
        }
        return null
    }

    @JvmStatic
    fun roundMatches(query: ProjectileRoundQuery, roundId: ResourceLocation?): Boolean {
        if (roundId == null) return false
        return providers.snapshot().values.any { it.roundMatches(query, roundId) }
    }

    @JvmStatic
    fun terrain(input: ProjectileTerrainInput): ProjectileTerrainDecision {
        for (provider in providers.snapshot().values) {
            val decision = provider.terrain(input)
            if (decision != ProjectileTerrainDecision.INHERIT) {
                return decision
            }
        }
        return ProjectileTerrainDecision.INHERIT
    }
}
