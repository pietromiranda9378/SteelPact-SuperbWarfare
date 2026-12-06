package com.atsuishio.superbwarfare.entity.vehicle.base;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundDriveControls {
   private final boolean forward;
   private final boolean backward;
   private final boolean left;
   private final boolean right;
   private final boolean sprint;
   private final boolean brake;

   public GroundDriveControls(boolean forward, boolean backward, boolean left, boolean right, boolean sprint, boolean brake) {
      this.forward = forward;
      this.backward = backward;
      this.left = left;
      this.right = right;
      this.sprint = sprint;
      this.brake = brake;
   }

   public final boolean getForward() {
      return this.forward;
   }

   public final boolean getBackward() {
      return this.backward;
   }

   public final boolean getLeft() {
      return this.left;
   }

   public final boolean getRight() {
      return this.right;
   }

   public final boolean getSprint() {
      return this.sprint;
   }

   public final boolean getBrake() {
      return this.brake;
   }

   public final boolean getDrifting() {
      return this.brake && (this.left || this.right);
   }

   public final boolean component1() {
      return this.forward;
   }

   public final boolean component2() {
      return this.backward;
   }

   public final boolean component3() {
      return this.left;
   }

   public final boolean component4() {
      return this.right;
   }

   public final boolean component5() {
      return this.sprint;
   }

   public final boolean component6() {
      return this.brake;
   }

   @NotNull
   public final GroundDriveControls copy(boolean forward, boolean backward, boolean left, boolean right, boolean sprint, boolean brake) {
      return new GroundDriveControls(forward, backward, left, right, sprint, brake);
   }

   // $VF: synthetic method
   public static GroundDriveControls copy$default(
      GroundDriveControls var0, boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.forward;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.backward;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.left;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.right;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.sprint;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.brake;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundDriveControls(forward="
         + this.forward
         + ", backward="
         + this.backward
         + ", left="
         + this.left
         + ", right="
         + this.right
         + ", sprint="
         + this.sprint
         + ", brake="
         + this.brake
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Boolean.hashCode(this.forward);
      result = result * 31 + Boolean.hashCode(this.backward);
      result = result * 31 + Boolean.hashCode(this.left);
      result = result * 31 + Boolean.hashCode(this.right);
      result = result * 31 + Boolean.hashCode(this.sprint);
      return result * 31 + Boolean.hashCode(this.brake);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundDriveControls var2)) {
         return false;
      } else if (this.forward != var2.forward) {
         return false;
      } else if (this.backward != var2.backward) {
         return false;
      } else if (this.left != var2.left) {
         return false;
      } else if (this.right != var2.right) {
         return false;
      } else {
         return this.sprint != var2.sprint ? false : this.brake == var2.brake;
      }
   }
}
