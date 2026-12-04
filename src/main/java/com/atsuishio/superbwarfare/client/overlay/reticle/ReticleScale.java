package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public sealed interface ReticleScale permits ReticleScale.Angular, ReticleScale.Screen {
      public static final class Angular implements ReticleScale {
      @NotNull
      private final ReticleUnit unit;
      private final double ratedMagnification;

      public Angular(@NotNull ReticleUnit unit, double ratedMagnification) {
         super();
         Intrinsics.checkNotNullParameter(unit, "unit");
         this.unit = unit;
         this.ratedMagnification = ratedMagnification;
      }

      @NotNull
      public final ReticleUnit getUnit() {
         return this.unit;
      }

      public final double getRatedMagnification() {
         return this.ratedMagnification;
      }

      @NotNull
      public final ReticleUnit component1() {
         return this.unit;
      }

      public final double component2() {
         return this.ratedMagnification;
      }

      @NotNull
      public final ReticleScale.Angular copy(@NotNull ReticleUnit unit, double ratedMagnification) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         return new ReticleScale.Angular(unit, ratedMagnification);
      }

      // $VF: synthetic method
      public static ReticleScale.Angular copy$default(ReticleScale.Angular var0, ReticleUnit var1, double var2, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.unit;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.ratedMagnification;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Angular(unit=" + this.unit + ", ratedMagnification=" + this.ratedMagnification + ")";
      }

      @Override
      public int hashCode() {
         int result = this.unit.hashCode();
         return result * 31 + Double.hashCode(this.ratedMagnification);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleScale.Angular var2)) {
            return false;
         } else {
            return this.unit != var2.unit ? false : Double.compare(this.ratedMagnification, var2.ratedMagnification) == 0;
         }
      }
   }

      public static final class Screen implements ReticleScale {
      private final double unitsPerScreen;

      public Screen(double unitsPerScreen) {
         this.unitsPerScreen = unitsPerScreen;
      }

      public final double getUnitsPerScreen() {
         return this.unitsPerScreen;
      }

      public final double component1() {
         return this.unitsPerScreen;
      }

      @NotNull
      public final ReticleScale.Screen copy(double unitsPerScreen) {
         return new ReticleScale.Screen(unitsPerScreen);
      }

      // $VF: synthetic method
      public static ReticleScale.Screen copy$default(ReticleScale.Screen var0, double var1, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.unitsPerScreen;
         }

         return var0.copy(var1);
      }

      @NotNull
      @Override
      public String toString() {
         return "Screen(unitsPerScreen=" + this.unitsPerScreen + ")";
      }

      @Override
      public int hashCode() {
         return Double.hashCode(this.unitsPerScreen);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else {
            return !(other instanceof ReticleScale.Screen var2) ? false : Double.compare(this.unitsPerScreen, var2.unitsPerScreen) == 0;
         }
      }
   }
}
