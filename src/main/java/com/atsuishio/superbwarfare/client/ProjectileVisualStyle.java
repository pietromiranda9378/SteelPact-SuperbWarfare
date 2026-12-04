package com.atsuishio.superbwarfare.client;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileVisualStyle {
   private final boolean fast;
   private final float red;
   private final float green;
   private final float blue;
   private final float renderScale;
   private final boolean suppressNative;

   public ProjectileVisualStyle(boolean fast, float red, float green, float blue, float renderScale, boolean suppressNative) {
      this.fast = fast;
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.renderScale = renderScale;
      this.suppressNative = suppressNative;
   }

   public final boolean getFast() {
      return this.fast;
   }

   public final float getRed() {
      return this.red;
   }

   public final float getGreen() {
      return this.green;
   }

   public final float getBlue() {
      return this.blue;
   }

   public final float getRenderScale() {
      return this.renderScale;
   }

   public final boolean getSuppressNative() {
      return this.suppressNative;
   }

   public final boolean component1() {
      return this.fast;
   }

   public final float component2() {
      return this.red;
   }

   public final float component3() {
      return this.green;
   }

   public final float component4() {
      return this.blue;
   }

   public final float component5() {
      return this.renderScale;
   }

   public final boolean component6() {
      return this.suppressNative;
   }

   @NotNull
   public final ProjectileVisualStyle copy(boolean fast, float red, float green, float blue, float renderScale, boolean suppressNative) {
      return new ProjectileVisualStyle(fast, red, green, blue, renderScale, suppressNative);
   }

   // $VF: synthetic method
   public static ProjectileVisualStyle copy$default(
      ProjectileVisualStyle var0, boolean var1, float var2, float var3, float var4, float var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.fast;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.red;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.green;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.blue;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.renderScale;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.suppressNative;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileVisualStyle(fast="
         + this.fast
         + ", red="
         + this.red
         + ", green="
         + this.green
         + ", blue="
         + this.blue
         + ", renderScale="
         + this.renderScale
         + ", suppressNative="
         + this.suppressNative
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Boolean.hashCode(this.fast);
      result = result * 31 + Float.hashCode(this.red);
      result = result * 31 + Float.hashCode(this.green);
      result = result * 31 + Float.hashCode(this.blue);
      result = result * 31 + Float.hashCode(this.renderScale);
      return result * 31 + Boolean.hashCode(this.suppressNative);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileVisualStyle var2)) {
         return false;
      } else if (this.fast != var2.fast) {
         return false;
      } else if (Float.compare(this.red, var2.red) != 0) {
         return false;
      } else if (Float.compare(this.green, var2.green) != 0) {
         return false;
      } else if (Float.compare(this.blue, var2.blue) != 0) {
         return false;
      } else {
         return Float.compare(this.renderScale, var2.renderScale) != 0 ? false : this.suppressNative == var2.suppressNative;
      }
   }
}
