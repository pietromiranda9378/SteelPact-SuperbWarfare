package com.atsuishio.superbwarfare.api.vehicle.lifecycle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

interface VehicleItemLifecycleProvider {
    fun createFromEntity(vehicle: VehicleEntity): ItemStack?

    fun createFromType(type: EntityType<*>, level: Level): VehicleEntity?

    fun restorePlacementState(vehicle: VehicleEntity, state: CompoundTag): Boolean
}
