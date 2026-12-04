package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleProviders
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import net.minecraft.resources.ResourceLocation

internal class VehicleEntityModuleStateAccess(vehicle: VehicleEntity) : VehicleModuleStateAccess {
   private final val vehicle: VehicleEntity

   public open val isClientSide: Boolean
      public open get() {
         return this.vehicle.level().isClientSide
      }


   init {
      this.vehicle = vehicle
   }

   public override fun providedDefinition(id: ResourceLocation): VehicleModuleDefinition? {
      return VehicleModuleProviders.resolve(this.vehicle, id)
   }

   public override fun definition(id: ResourceLocation): VehicleModuleDefinition? {
      return this.vehicle.getVehicleModuleDefinition(id)
   }

   public override fun state(id: ResourceLocation): VehicleModuleState? {
      return this.vehicle.getVehicleModuleState(id)
   }

   public override fun setState(id: ResourceLocation, health: Double, destroyed: Boolean): VehicleModuleState? {
      return this.vehicle.setVehicleModuleState(id, health, destroyed)
   }

   public override fun legacyMaximum(adapter: VehicleModuleAdapter): Float {
      var var10000: Float
      switch (VehicleEntityModuleStateAccess.WhenMappings.$EnumSwitchMapping$0[adapter.ordinal()]) {
         case 1:
            var10000 = this.vehicle.getTurretMaxHealth()
            break
         case 2:
         case 3:
            var10000 = this.vehicle.getWheelMaxHealth()
            break
         case 4:
         case 5:
            var10000 = this.vehicle.getEngineMaxHealth()
            break
         case 6:
            throw IllegalStateException("Generic modules do not use legacy storage".toString())
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public override fun legacyState(adapter: VehicleModuleAdapter): LegacyVehicleModuleState {
      var var10000: LegacyVehicleModuleState
      switch (VehicleEntityModuleStateAccess.WhenMappings.$EnumSwitchMapping$0[adapter.ordinal()]) {
         case 1:
            var10000 = LegacyVehicleModuleState(this.vehicle.getTurretHealth(), this.vehicle.getTurretDamaged())
            break
         case 2:
            var10000 = LegacyVehicleModuleState(this.vehicle.getLeftWheelHealth(), this.vehicle.getLeftWheelDamaged())
            break
         case 3:
            var10000 = LegacyVehicleModuleState(this.vehicle.getRightWheelHealth(), this.vehicle.getRightWheelDamaged())
            break
         case 4:
            var10000 = LegacyVehicleModuleState(this.vehicle.getMainEngineHealth(), this.vehicle.getMainEngineDamaged())
            break
         case 5:
            var10000 = LegacyVehicleModuleState(this.vehicle.getSubEngineHealth(), this.vehicle.getSubEngineDamaged())
            break
         case 6:
            throw IllegalStateException("Generic modules do not use legacy storage".toString())
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public override fun writeLegacyState(adapter: VehicleModuleAdapter, health: Float, destroyed: Boolean) {
      switch (VehicleEntityModuleStateAccess.WhenMappings.$EnumSwitchMapping$0[adapter.ordinal()]) {
         case 1:
            this.vehicle.setTurretHealth(health)
            this.vehicle.setTurretDamaged(destroyed)
            break
         case 2:
            this.vehicle.setLeftWheelHealth(health)
            this.vehicle.setLeftWheelDamaged(destroyed)
            break
         case 3:
            this.vehicle.setRightWheelHealth(health)
            this.vehicle.setRightWheelDamaged(destroyed)
            break
         case 4:
            this.vehicle.setMainEngineHealth(health)
            this.vehicle.setMainEngineDamaged(destroyed)
            break
         case 5:
            this.vehicle.setSubEngineHealth(health)
            this.vehicle.setSubEngineDamaged(destroyed)
            break
         case 6:
            throw IllegalStateException("Generic modules do not use legacy storage".toString())
         default:
            throw NoWhenBranchMatchedException()
      }
   }

   public override fun snapshot(): String {
      val var10000: Any = this.vehicle.getEntityData().get(VehicleEntity.MODULE_STATE_SNAPSHOT)
      return var10000 as java.lang.String
   }

   public override fun publishSnapshot(payload: String) {
      this.vehicle.publishModuleStateSnapshot$superbwarfare(payload)
   }
}
