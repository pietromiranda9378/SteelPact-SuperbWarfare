package com.atsuishio.superbwarfare.api.projectile;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ResolvedProjectileCollision {
   private final float width;
   private final float height;

   public ResolvedProjectileCollision(float width, float height) {
      this.width = width;
      this.height = height;
   }

   public final float getWidth() {
      return this.width;
   }

   public final float getHeight() {
      return this.height;
   }

   public final float component1() {
      return this.width;
   }

   public final float component2() {
      return this.height;
   }

   @NotNull
   public final ResolvedProjectileCollision copy(float width, float height) {
      return new ResolvedProjectileCollision(width, height);
   }

   // $VF: synthetic method
   public static ResolvedProjectileCollision copy$default(ResolvedProjectileCollision var0, float var1, float var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.width;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.height;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ResolvedProjectileCollision(width=" + this.width + ", height=" + this.height + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.width);
      return result * 31 + Float.hashCode(this.height);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ResolvedProjectileCollision var2)) {
         return false;
      } else {
         return Float.compare(this.width, var2.width) != 0 ? false : Float.compare(this.height, var2.height) == 0;
      }
   }
}
