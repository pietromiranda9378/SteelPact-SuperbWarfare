package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import kotlin.jvm.JvmOverloads;

public final class VehicleDestructionLifecycleServiceKt {
   @JvmOverloads
   public static final double wreckDisposalChargeKg(double deathChargeKg, boolean tntActive) {
      return deathChargeKg > 0.0 && tntActive ? 0.35 : 0.0;
   }

   // $VF: synthetic method
   public static double wreckDisposalChargeKg$default(double var0, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = TntBlast.active(var0);
      }

      return wreckDisposalChargeKg(var0, var2);
   }

   @JvmOverloads
   public static final double wreckDisposalChargeKg(double deathChargeKg) {
      return wreckDisposalChargeKg$default(deathChargeKg, false, 2, null);
   }
}
