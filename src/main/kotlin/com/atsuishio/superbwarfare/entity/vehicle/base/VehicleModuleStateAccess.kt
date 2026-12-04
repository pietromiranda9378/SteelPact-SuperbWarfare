package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import net.minecraft.resources.ResourceLocation

internal interface VehicleModuleStateAccess {
   public val isClientSide: Boolean

   public abstract fun providedDefinition(id: ResourceLocation): VehicleModuleDefinition? {
   }

   public abstract fun definition(id: ResourceLocation): VehicleModuleDefinition? {
   }

   public abstract fun state(id: ResourceLocation): VehicleModuleState? {
   }

   public abstract fun setState(id: ResourceLocation, health: Double, destroyed: Boolean): VehicleModuleState? {
   }

   public abstract fun legacyMaximum(adapter: VehicleModuleAdapter): Float {
   }

   public abstract fun legacyState(adapter: VehicleModuleAdapter): LegacyVehicleModuleState {
   }

   public abstract fun writeLegacyState(adapter: VehicleModuleAdapter, health: Float, destroyed: Boolean) {
   }

   public abstract fun snapshot(): String {
   }

   public abstract fun publishSnapshot(payload: String) {
   }
}
