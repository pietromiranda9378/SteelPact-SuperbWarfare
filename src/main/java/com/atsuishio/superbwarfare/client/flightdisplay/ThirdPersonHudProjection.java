package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Collection;
import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ThirdPersonHudProjection {
   @NotNull
   public static final ThirdPersonHudProjection INSTANCE = new ThirdPersonHudProjection();
   public static final float PAINT_WIDTH = 512.0F;
   public static final float PAINT_HEIGHT = 368.0F;
   public static final float STROKE_SCALE = 0.0F;
   public static final float RING_WEIGHT = 0.5F;
   public static final double WIDTH_SHARE = 0.6;
   public static final double HEIGHT_SHARE = 0.9;
   public static final int HOTBAR_CLEARANCE = 60;

   private ThirdPersonHudProjection() {
   }

   @Nullable
   public final ThirdPersonHudProjection.Placement fit(int width, int height, double x, double y, double w, double degreeX, double degreeY, double degreeW) {
      if (width > 0 && height > 0) {
         Double[] pixelsPerDegree = new Double[]{x, y, w, degreeX, degreeY, degreeW};
         var $this$all$iv = CollectionsKt.listOf(pixelsPerDegree);
         int $i$f$all = 0;
         boolean var10000;
         if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
            var10000 = true;
         } else {
            Iterator hudWidth = $this$all$iv.iterator();

            while (true) {
               if (!hudWidth.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = hudWidth.next();
               double p0 = ((Number)element$iv).doubleValue();
               int $i$a$-all-ThirdPersonHudProjection$fit$1 = 0;
               if (Double.isInfinite(p0) || Double.isNaN(p0)) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (var10000 && !(w <= 1.0E-4) && !(degreeW <= 1.0E-4) && (0.0 <= x ? x <= width : false) && (0.0 <= y ? y <= height : false)) {
            double pixelsPerDegreex = Math.hypot(degreeX - x, degreeY - y);
            if (pixelsPerDegreex < 1.0E-4) {
               return null;
            }

            double hudWidth = Math.min(width * 0.6, height * 0.9);
            double hudHeight = hudWidth * 368.0F / 512.0F;
            double k = pixelsPerDegreex * 512.0F / hudWidth;
            if (!Double.isInfinite(k) && !Double.isNaN(k) && !(k > Float.MAX_VALUE)) {
               return new ThirdPersonHudProjection.Placement((float)(x - hudWidth / 2), (float)(y - hudHeight / 2), (float)hudWidth, (float)hudHeight, (float)k);
            }

            return null;
         }
      }

      return null;
   }

   public final int clipBottom(int height) {
      return RangesKt.coerceAtLeast(height - 60, 0);
   }

      public static final class Placement {
      private final float left;
      private final float top;
      private final float width;
      private final float height;
      private final float texelsPerDegree;

      public Placement(float left, float top, float width, float height, float texelsPerDegree) {
         this.left = left;
         this.top = top;
         this.width = width;
         this.height = height;
         this.texelsPerDegree = texelsPerDegree;
      }

      public final float getLeft() {
         return this.left;
      }

      public final float getTop() {
         return this.top;
      }

      public final float getWidth() {
         return this.width;
      }

      public final float getHeight() {
         return this.height;
      }

      public final float getTexelsPerDegree() {
         return this.texelsPerDegree;
      }

      public final float getScale() {
         return this.width / 512.0F;
      }

      public final float component1() {
         return this.left;
      }

      public final float component2() {
         return this.top;
      }

      public final float component3() {
         return this.width;
      }

      public final float component4() {
         return this.height;
      }

      public final float component5() {
         return this.texelsPerDegree;
      }

      @NotNull
      public final ThirdPersonHudProjection.Placement copy(float left, float top, float width, float height, float texelsPerDegree) {
         return new ThirdPersonHudProjection.Placement(left, top, width, height, texelsPerDegree);
      }

      // $VF: synthetic method
      public static ThirdPersonHudProjection.Placement copy$default(
         ThirdPersonHudProjection.Placement var0, float var1, float var2, float var3, float var4, float var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.left;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.top;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.width;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.height;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.texelsPerDegree;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Placement(left="
            + this.left
            + ", top="
            + this.top
            + ", width="
            + this.width
            + ", height="
            + this.height
            + ", texelsPerDegree="
            + this.texelsPerDegree
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.left);
         result = result * 31 + Float.hashCode(this.top);
         result = result * 31 + Float.hashCode(this.width);
         result = result * 31 + Float.hashCode(this.height);
         return result * 31 + Float.hashCode(this.texelsPerDegree);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ThirdPersonHudProjection.Placement var2)) {
            return false;
         } else if (Float.compare(this.left, var2.left) != 0) {
            return false;
         } else if (Float.compare(this.top, var2.top) != 0) {
            return false;
         } else if (Float.compare(this.width, var2.width) != 0) {
            return false;
         } else {
            return Float.compare(this.height, var2.height) != 0 ? false : Float.compare(this.texelsPerDegree, var2.texelsPerDegree) == 0;
         }
      }
   }
}
