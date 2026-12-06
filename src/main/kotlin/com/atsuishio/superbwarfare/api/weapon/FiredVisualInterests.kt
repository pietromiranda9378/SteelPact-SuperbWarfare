package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import net.minecraft.resources.ResourceLocation

data class FiredVisualInterestContext(
    val weaponId: ResourceLocation?,
    val projectileProfileId: ResourceLocation?
)

fun interface FiredVisualInterest {
    fun isInterested(context: FiredVisualInterestContext): Boolean
}

object FiredVisualInterests {
    private val interests = OrderedProviderRegistry<ResourceLocation, FiredVisualInterest>()

    @JvmStatic
    fun register(id: ResourceLocation, interest: FiredVisualInterest) {
        interests.register(id, interest)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = interests.unregister(id)

    @JvmStatic
    fun hasInterest(context: FiredVisualInterestContext): Boolean {
        for ((id, interest) in interests.snapshot()) {
            try {
                if (interest.isInterested(context)) {
                    return true
                }
            } catch (e: RuntimeException) {
                Mod.LOGGER.warn(
                    "Fired visual interest {} failed for weapon {} and projectile profile {}",
                    id,
                    context.weaponId,
                    context.projectileProfileId,
                    e
                )
            }
        }
        return false
    }
}
