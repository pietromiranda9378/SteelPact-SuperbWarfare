package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRejection
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy

internal class VehicleDamageTransaction<Source, Destruction>(access: VehicleDamageAccess<Any, Any>) {
   private final val access: VehicleDamageAccess<Any, Any>

   init {
      this.access = access
   }

   public fun hurt(source: Any, amount: Float): Boolean {
      if (!this.access.acceptsSource((Source)source)) {
         return false
      } else {
         this.access.reportDebug((Source)source, amount)
         val computedAmount: Float = this.access.computeAfterModifiers((Source)source, amount)
         this.access.commit((Source)source, computedAmount, ResolvedVehicleModulePolicy.APPLY_NATIVE, true)
         return this.access.invokeVanillaHurt((Source)source, computedAmount)
      }
   }

   public fun applyResolved(source: Any, amount: Float, lethal: Boolean, modulePolicy: ResolvedVehicleModulePolicy, feedback: Boolean, destructionContext: Any?): ResolvedVehicleDamageResult {
      if (!this.access.isServerAuthority()) {
         return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.NOT_SERVER_AUTHORITY)
      } else if (!java.lang.Float.isInfinite(amount) && !java.lang.Float.isNaN(amount) && !(amount <= 0.0F)) {
         if (this.access.isWreck() || this.access.getHealth() <= 0.0F || !this.access.isAlive()) {
            return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.ALREADY_DESTROYED)
         } else if (!this.access.acceptsSource((Source)source)) {
            return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.SOURCE_REJECTED)
         } else {
            this.access.reportDebug((Source)source, amount)
            val commitAmount: Float = Math.min(if (lethal) Math.max(amount, this.access.getHealth()) else amount, this.access.getMaxHealth() + 1.0F)
            val healthBefore: Float = this.access.getHealth()
            this.access.commit((Source)source, commitAmount, modulePolicy, feedback)
            val appliedAmount: Float = RangesKt.coerceAtLeast(healthBefore - this.access.getHealth(), 0.0F)
            var destroyed: Boolean = false
            if (this.access.getHealth() <= 0.0F && !this.access.isWreck()) {
               var var10001: Any = destructionContext
               if (destructionContext == null) {
                  var10001 = this.access.defaultDestructionContext()
               }

               this.access.destroy((Destruction)var10001)
               destroyed = true
            }

            return ResolvedVehicleDamageResult(true, appliedAmount, destroyed, ResolvedVehicleDamageRejection.NONE)
         }
      } else {
         return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.INVALID_AMOUNT)
      }
   }
}
