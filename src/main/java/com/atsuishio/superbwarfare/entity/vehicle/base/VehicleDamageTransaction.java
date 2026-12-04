package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRejection;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleDamageTransaction<Source, Destruction> {
   @NotNull
   private final VehicleDamageAccess<Source, Destruction> access;

   public VehicleDamageTransaction(@NotNull VehicleDamageAccess<Source, Destruction> access) {
      Intrinsics.checkNotNullParameter(access, "access");
      super();
      this.access = access;
   }

   public final boolean hurt(@NotNull Source source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (!this.access.acceptsSource((Source)source)) {
         return false;
      } else {
         this.access.reportDebug((Source)source, amount);
         float computedAmount = this.access.computeAfterModifiers((Source)source, amount);
         this.access.commit((Source)source, computedAmount, ResolvedVehicleModulePolicy.APPLY_NATIVE, true);
         return this.access.invokeVanillaHurt((Source)source, computedAmount);
      }
   }

   @NotNull
   public final ResolvedVehicleDamageResult applyResolved(
      @NotNull Source source,
      float amount,
      boolean lethal,
      @NotNull ResolvedVehicleModulePolicy modulePolicy,
      boolean feedback,
      @Nullable Destruction destructionContext
   ) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(modulePolicy, "modulePolicy");
      if (!this.access.isServerAuthority()) {
         return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.NOT_SERVER_AUTHORITY);
      } else if (!Float.isInfinite(amount) && !Float.isNaN(amount) && !(amount <= 0.0F)) {
         if (this.access.isWreck() || this.access.getHealth() <= 0.0F || !this.access.isAlive()) {
            return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.ALREADY_DESTROYED);
         } else if (!this.access.acceptsSource((Source)source)) {
            return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.SOURCE_REJECTED);
         } else {
            this.access.reportDebug((Source)source, amount);
            float requestedCommitAmount = lethal ? Math.max(amount, this.access.getHealth()) : amount;
            float commitAmount = Math.min(requestedCommitAmount, this.access.getMaxHealth() + 1.0F);
            float healthBefore = this.access.getHealth();
            this.access.commit((Source)source, commitAmount, modulePolicy, feedback);
            float appliedAmount = RangesKt.coerceAtLeast(healthBefore - this.access.getHealth(), 0.0F);
            boolean destroyed = false;
            if (this.access.getHealth() <= 0.0F && !this.access.isWreck()) {
               Object var10001 = destructionContext;
               if (destructionContext == null) {
                  var10001 = this.access.defaultDestructionContext();
               }

               this.access.destroy((Destruction)var10001);
               destroyed = true;
            }

            return new ResolvedVehicleDamageResult(true, appliedAmount, destroyed, ResolvedVehicleDamageRejection.NONE);
         }
      } else {
         return ResolvedVehicleDamageResult.Companion.rejected(ResolvedVehicleDamageRejection.INVALID_AMOUNT);
      }
   }
}
