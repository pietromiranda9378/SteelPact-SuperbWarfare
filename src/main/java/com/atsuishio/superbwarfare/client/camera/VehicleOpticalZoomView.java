package com.atsuishio.superbwarfare.client.camera;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleOpticalZoomView {
   @NotNull
   private final VehicleOpticalZoomProfile profile;
   private final double magnification;
   private final double minMagnification;
   private final double maxMagnification;
   private final boolean heldActive;

   public VehicleOpticalZoomView(
      @NotNull VehicleOpticalZoomProfile profile, double magnification, double minMagnification, double maxMagnification, boolean heldActive
   ) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      super();
      this.profile = profile;
      this.magnification = magnification;
      this.minMagnification = minMagnification;
      this.maxMagnification = maxMagnification;
      this.heldActive = heldActive;
   }

   @NotNull
   public final VehicleOpticalZoomProfile getProfile() {
      return this.profile;
   }

   public final double getMagnification() {
      return this.magnification;
   }

   public final double getMinMagnification() {
      return this.minMagnification;
   }

   public final double getMaxMagnification() {
      return this.maxMagnification;
   }

   public final boolean getHeldActive() {
      return this.heldActive;
   }

   @NotNull
   public final VehicleOpticalZoomProfile component1() {
      return this.profile;
   }

   public final double component2() {
      return this.magnification;
   }

   public final double component3() {
      return this.minMagnification;
   }

   public final double component4() {
      return this.maxMagnification;
   }

   public final boolean component5() {
      return this.heldActive;
   }

   @NotNull
   public final VehicleOpticalZoomView copy(
      @NotNull VehicleOpticalZoomProfile profile, double magnification, double minMagnification, double maxMagnification, boolean heldActive
   ) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      return new VehicleOpticalZoomView(profile, magnification, minMagnification, maxMagnification, heldActive);
   }

   // $VF: synthetic method
   public static VehicleOpticalZoomView copy$default(
      VehicleOpticalZoomView var0, VehicleOpticalZoomProfile var1, double var2, double var4, double var6, boolean var8, int var9, Object var10
   ) {
      if ((var9 & 1) != 0) {
         var1 = var0.profile;
      }

      if ((var9 & 2) != 0) {
         var2 = var0.magnification;
      }

      if ((var9 & 4) != 0) {
         var4 = var0.minMagnification;
      }

      if ((var9 & 8) != 0) {
         var6 = var0.maxMagnification;
      }

      if ((var9 & 16) != 0) {
         var8 = var0.heldActive;
      }

      return var0.copy(var1, var2, var4, var6, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleOpticalZoomView(profile="
         + this.profile
         + ", magnification="
         + this.magnification
         + ", minMagnification="
         + this.minMagnification
         + ", maxMagnification="
         + this.maxMagnification
         + ", heldActive="
         + this.heldActive
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.profile.hashCode();
      result = result * 31 + Double.hashCode(this.magnification);
      result = result * 31 + Double.hashCode(this.minMagnification);
      result = result * 31 + Double.hashCode(this.maxMagnification);
      return result * 31 + Boolean.hashCode(this.heldActive);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleOpticalZoomView var2)) {
         return false;
      } else if (this.profile != var2.profile) {
         return false;
      } else if (Double.compare(this.magnification, var2.magnification) != 0) {
         return false;
      } else if (Double.compare(this.minMagnification, var2.minMagnification) != 0) {
         return false;
      } else {
         return Double.compare(this.maxMagnification, var2.maxMagnification) != 0 ? false : this.heldActive == var2.heldActive;
      }
   }
}
