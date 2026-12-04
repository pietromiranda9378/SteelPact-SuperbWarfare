package com.atsuishio.superbwarfare.diagnostics;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TestAircraftArea {
   private final double anchorX;
   private final double anchorY;
   private final double anchorZ;
   private final double orbitRadius;
   private final double leashRadius;
   private final double ceiling;
   private final double stagger;

   public TestAircraftArea(double anchorX, double anchorY, double anchorZ, double orbitRadius, double leashRadius, double ceiling, double stagger) {
      this.anchorX = anchorX;
      this.anchorY = anchorY;
      this.anchorZ = anchorZ;
      this.orbitRadius = orbitRadius;
      this.leashRadius = leashRadius;
      this.ceiling = ceiling;
      this.stagger = stagger;
   }

   public final double getAnchorX() {
      return this.anchorX;
   }

   public final double getAnchorY() {
      return this.anchorY;
   }

   public final double getAnchorZ() {
      return this.anchorZ;
   }

   public final double getOrbitRadius() {
      return this.orbitRadius;
   }

   public final double getLeashRadius() {
      return this.leashRadius;
   }

   public final double getCeiling() {
      return this.ceiling;
   }

   public final double getStagger() {
      return this.stagger;
   }

   public final double component1() {
      return this.anchorX;
   }

   public final double component2() {
      return this.anchorY;
   }

   public final double component3() {
      return this.anchorZ;
   }

   public final double component4() {
      return this.orbitRadius;
   }

   public final double component5() {
      return this.leashRadius;
   }

   public final double component6() {
      return this.ceiling;
   }

   public final double component7() {
      return this.stagger;
   }

   @NotNull
   public final TestAircraftArea copy(double anchorX, double anchorY, double anchorZ, double orbitRadius, double leashRadius, double ceiling, double stagger) {
      return new TestAircraftArea(anchorX, anchorY, anchorZ, orbitRadius, leashRadius, ceiling, stagger);
   }

   // $VF: synthetic method
   public static TestAircraftArea copy$default(
      TestAircraftArea var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15, Object var16
   ) {
      if ((var15 & 1) != 0) {
         var1 = var0.anchorX;
      }

      if ((var15 & 2) != 0) {
         var3 = var0.anchorY;
      }

      if ((var15 & 4) != 0) {
         var5 = var0.anchorZ;
      }

      if ((var15 & 8) != 0) {
         var7 = var0.orbitRadius;
      }

      if ((var15 & 16) != 0) {
         var9 = var0.leashRadius;
      }

      if ((var15 & 32) != 0) {
         var11 = var0.ceiling;
      }

      if ((var15 & 64) != 0) {
         var13 = var0.stagger;
      }

      return var0.copy(var1, var3, var5, var7, var9, var11, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "TestAircraftArea(anchorX="
         + this.anchorX
         + ", anchorY="
         + this.anchorY
         + ", anchorZ="
         + this.anchorZ
         + ", orbitRadius="
         + this.orbitRadius
         + ", leashRadius="
         + this.leashRadius
         + ", ceiling="
         + this.ceiling
         + ", stagger="
         + this.stagger
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.anchorX);
      result = result * 31 + Double.hashCode(this.anchorY);
      result = result * 31 + Double.hashCode(this.anchorZ);
      result = result * 31 + Double.hashCode(this.orbitRadius);
      result = result * 31 + Double.hashCode(this.leashRadius);
      result = result * 31 + Double.hashCode(this.ceiling);
      return result * 31 + Double.hashCode(this.stagger);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TestAircraftArea var2)) {
         return false;
      } else if (Double.compare(this.anchorX, var2.anchorX) != 0) {
         return false;
      } else if (Double.compare(this.anchorY, var2.anchorY) != 0) {
         return false;
      } else if (Double.compare(this.anchorZ, var2.anchorZ) != 0) {
         return false;
      } else if (Double.compare(this.orbitRadius, var2.orbitRadius) != 0) {
         return false;
      } else if (Double.compare(this.leashRadius, var2.leashRadius) != 0) {
         return false;
      } else {
         return Double.compare(this.ceiling, var2.ceiling) != 0 ? false : Double.compare(this.stagger, var2.stagger) == 0;
      }
   }
}
