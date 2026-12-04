package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WheelSteeringProfile {
   @NotNull
   private final String steeringBone;
   @NotNull
   private final String wheelBone;
   private final float maxAngleDegrees;
   private final int sign;

   public WheelSteeringProfile(@NotNull String steeringBone, @NotNull String wheelBone, float maxAngleDegrees, int sign) {
      Intrinsics.checkNotNullParameter(steeringBone, "steeringBone");
      Intrinsics.checkNotNullParameter(wheelBone, "wheelBone");
      super();
      this.steeringBone = steeringBone;
      this.wheelBone = wheelBone;
      this.maxAngleDegrees = maxAngleDegrees;
      this.sign = sign;
   }

   @NotNull
   public final String getSteeringBone() {
      return this.steeringBone;
   }

   @NotNull
   public final String getWheelBone() {
      return this.wheelBone;
   }

   public final float getMaxAngleDegrees() {
      return this.maxAngleDegrees;
   }

   public final int getSign() {
      return this.sign;
   }

   @NotNull
   public final String component1() {
      return this.steeringBone;
   }

   @NotNull
   public final String component2() {
      return this.wheelBone;
   }

   public final float component3() {
      return this.maxAngleDegrees;
   }

   public final int component4() {
      return this.sign;
   }

   @NotNull
   public final WheelSteeringProfile copy(@NotNull String steeringBone, @NotNull String wheelBone, float maxAngleDegrees, int sign) {
      Intrinsics.checkNotNullParameter(steeringBone, "steeringBone");
      Intrinsics.checkNotNullParameter(wheelBone, "wheelBone");
      return new WheelSteeringProfile(steeringBone, wheelBone, maxAngleDegrees, sign);
   }

   // $VF: synthetic method
   public static WheelSteeringProfile copy$default(WheelSteeringProfile var0, String var1, String var2, float var3, int var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.steeringBone;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.wheelBone;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.maxAngleDegrees;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.sign;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "WheelSteeringProfile(steeringBone="
         + this.steeringBone
         + ", wheelBone="
         + this.wheelBone
         + ", maxAngleDegrees="
         + this.maxAngleDegrees
         + ", sign="
         + this.sign
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.steeringBone.hashCode();
      result = result * 31 + this.wheelBone.hashCode();
      result = result * 31 + Float.hashCode(this.maxAngleDegrees);
      return result * 31 + Integer.hashCode(this.sign);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WheelSteeringProfile var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.steeringBone, var2.steeringBone)) {
         return false;
      } else if (!Intrinsics.areEqual(this.wheelBone, var2.wheelBone)) {
         return false;
      } else {
         return Float.compare(this.maxAngleDegrees, var2.maxAngleDegrees) != 0 ? false : this.sign == var2.sign;
      }
   }
}
