package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy

internal interface VehicleDamageAccess<Source, Destruction> {
   public val isServerAuthority: Boolean
   public val isWreck: Boolean
   public val isAlive: Boolean
   public val health: Float
   public val maxHealth: Float

   public abstract fun acceptsSource(source: Any): Boolean {
   }

   public abstract fun reportDebug(source: Any, amount: Float) {
   }

   public abstract fun computeAfterModifiers(source: Any, amount: Float): Float {
   }

   public abstract fun commit(source: Any, amount: Float, modulePolicy: ResolvedVehicleModulePolicy, feedback: Boolean) {
   }

   public abstract fun invokeVanillaHurt(source: Any, amount: Float): Boolean {
   }

   public abstract fun defaultDestructionContext(): Any {
   }

   public abstract fun destroy(context: Any) {
   }
}
