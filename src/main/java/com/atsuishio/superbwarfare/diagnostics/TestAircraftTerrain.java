package com.atsuishio.superbwarfare.diagnostics;

import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class TestAircraftTerrain {
   @NotNull
   private final Function2<Integer, Integer, Boolean> loaded;
   @NotNull
   private final Function2<Integer, Integer, Integer> exact;
   @NotNull
   private final Function2<Integer, Integer, Integer> estimate;
   @NotNull
   private final TestAircraftTerrainEstimates estimates;
   private int estimated;

   public TestAircraftTerrain(
      @NotNull Function2<? super Integer, ? super Integer, Boolean> loaded,
      @NotNull Function2<? super Integer, ? super Integer, Integer> exact,
      @NotNull Function2<? super Integer, ? super Integer, Integer> estimate,
      @NotNull TestAircraftTerrainEstimates estimates
   ) {
      super();
      Intrinsics.checkNotNullParameter(loaded, "loaded");
      Intrinsics.checkNotNullParameter(exact, "exact");
      Intrinsics.checkNotNullParameter(estimate, "estimate");
      Intrinsics.checkNotNullParameter(estimates, "estimates");
      this.loaded = (Function2<Integer,Integer,Boolean>)(Object)(Function2<Integer,Integer,Boolean>)(Object)(loaded);
      this.exact = (Function2<Integer,Integer,Integer>)(Object)(Function2<Integer,Integer,Integer>)(Object)(exact);
      this.estimate = (Function2<Integer,Integer,Integer>)(Object)(Function2<Integer,Integer,Integer>)(Object)(estimate);
      this.estimates = estimates;
   }

   // $VF: synthetic method
   public TestAircraftTerrain(Function2 var1, Function2 var2, Function2 var3, TestAircraftTerrainEstimates var4, int var5, DefaultConstructorMarker var6) {
      this(var1, var2, var3, ((var5 & 8) != 0 ? (new TestAircraftTerrainEstimates(null, 0, 3, null)) : var4));
   }

   public final int getEstimated() {
      return this.estimated;
   }

   public final double height(double x, double z, long now) {
      if (!Double.isInfinite(x) && !Double.isNaN(x) && !Double.isInfinite(z) && !Double.isNaN(z)) {
         int bx = (int)Math.floor(x);
         int bz = (int)Math.floor(z);
         int cx = bx >> 4;
         int cz = bz >> 4;
         if ((Boolean)this.loaded.invoke(cx, cz)) {
            return ((Number)this.exact.invoke(bx, bz)).intValue();
         } else {
            int before = this.estimates.getEstimated();
            double var12 = this.estimates.height(cx, cz, this.estimate);
            int $i$a$_also_TestAircraftTerrain$height$1 = 0;
            this.estimated = this.estimated + (this.estimates.getEstimated() - before);
            return var12;
         }
      } else {
         return Double.NaN;
      }
   }
}
