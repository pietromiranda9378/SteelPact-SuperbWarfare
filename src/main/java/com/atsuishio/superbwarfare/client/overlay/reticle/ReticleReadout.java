package com.atsuishio.superbwarfare.client.overlay.reticle;

import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReticleReadout {
   private final double x;
   private final double y;
   private final double size;
   @NotNull
   private final ReticleTextAlign align;
   @NotNull
   private final String format;
   @Nullable
   private final Integer ink;

   public ReticleReadout(double x, double y, double size, @NotNull ReticleTextAlign align, @NotNull String format, @Nullable Integer ink) {
      Intrinsics.checkNotNullParameter(align, "align");
      Intrinsics.checkNotNullParameter(format, "format");
      super();
      this.x = x;
      this.y = y;
      this.size = size;
      this.align = align;
      this.format = format;
      this.ink = ink;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getSize() {
      return this.size;
   }

   @NotNull
   public final ReticleTextAlign getAlign() {
      return this.align;
   }

   @NotNull
   public final String getFormat() {
      return this.format;
   }

   @Nullable
   public final Integer getInk() {
      return this.ink;
   }

   @NotNull
   public final String text(@NotNull String range, @NotNull String zoom) {
      Intrinsics.checkNotNullParameter(range, "range");
      Intrinsics.checkNotNullParameter(zoom, "zoom");
      return StringsKt.replace$default(StringsKt.replace$default(this.format, "{range}", range, false, 4, null), "{zoom}", zoom, false, 4, null);
   }

   public final double component1() {
      return this.x;
   }

   public final double component2() {
      return this.y;
   }

   public final double component3() {
      return this.size;
   }

   @NotNull
   public final ReticleTextAlign component4() {
      return this.align;
   }

   @NotNull
   public final String component5() {
      return this.format;
   }

   @Nullable
   public final Integer component6() {
      return this.ink;
   }

   @NotNull
   public final ReticleReadout copy(double x, double y, double size, @NotNull ReticleTextAlign align, @NotNull String format, @Nullable Integer ink) {
      Intrinsics.checkNotNullParameter(align, "align");
      Intrinsics.checkNotNullParameter(format, "format");
      return new ReticleReadout(x, y, size, align, format, ink);
   }

   // $VF: synthetic method
   public static ReticleReadout copy$default(
      ReticleReadout var0, double var1, double var3, double var5, ReticleTextAlign var7, String var8, Integer var9, int var10, Object var11
   ) {
      if ((var10 & 1) != 0) {
         var1 = var0.x;
      }

      if ((var10 & 2) != 0) {
         var3 = var0.y;
      }

      if ((var10 & 4) != 0) {
         var5 = var0.size;
      }

      if ((var10 & 8) != 0) {
         var7 = var0.align;
      }

      if ((var10 & 16) != 0) {
         var8 = var0.format;
      }

      if ((var10 & 32) != 0) {
         var9 = var0.ink;
      }

      return var0.copy(var1, var3, var5, var7, var8, var9);
   }

   @NotNull
   @Override
   public String toString() {
      return "ReticleReadout(x="
         + this.x
         + ", y="
         + this.y
         + ", size="
         + this.size
         + ", align="
         + this.align
         + ", format="
         + this.format
         + ", ink="
         + this.ink
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.size);
      result = result * 31 + this.align.hashCode();
      result = result * 31 + this.format.hashCode();
      return result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ReticleReadout var2)) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.size, var2.size) != 0) {
         return false;
      } else if (this.align != var2.align) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.format, var2.format) ? false : Intrinsics.areEqual(this.ink, var2.ink);
      }
   }
}
