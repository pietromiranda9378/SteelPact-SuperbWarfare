package com.atsuishio.superbwarfare.api.vehicle.presentation

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraftforge.registries.ForgeRegistries
import java.util.concurrent.ConcurrentHashMap

object VehicleScreenEffects {
    private val SCREEN_EFFECT_IDS: MutableSet<ResourceLocation> = ConcurrentHashMap.newKeySet<ResourceLocation>().apply {
        add(ResourceLocation("minecraft", "nausea"))
        add(ResourceLocation("minecraft", "blindness"))
        add(ResourceLocation("minecraft", "darkness"))
    }

    @JvmStatic
    fun blocks(ridingVehicle: Boolean, sentByOwnVehicle: Boolean): Boolean =
        ridingVehicle && !sentByOwnVehicle

    @JvmStatic
    fun shields(entity: Entity?): Boolean =
        entity != null && (entity.vehicle is VehicleEntity || entity.rootVehicle is VehicleEntity)

    @JvmStatic
    fun receives(player: Entity, source: Entity?): Boolean =
        !blocks(
            shields(player),
            source != null && (player.vehicle === source || player.rootVehicle === source.rootVehicle)
        )

    @JvmStatic
    fun registerScreenEffect(id: ResourceLocation) {
        SCREEN_EFFECT_IDS.add(id)
    }

    @JvmStatic
    fun isScreenEffect(effect: MobEffect?): Boolean {
        val key = effect?.let { ForgeRegistries.MOB_EFFECTS.getKey(it) } ?: return false
        return key in SCREEN_EFFECT_IDS
    }
}
