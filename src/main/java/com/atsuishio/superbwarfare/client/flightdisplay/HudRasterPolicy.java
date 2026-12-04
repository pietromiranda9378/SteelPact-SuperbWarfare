package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HudRasterPolicy {
   @NotNull
   public static final HudRasterPolicy INSTANCE = new HudRasterPolicy();
   public static final int MAX_SIZE = 4096;
   public static final double MAX_ZOOM_STROKE = 4.0;

   private HudRasterPolicy() {
   }

   @NotNull
   public final HudRasterPolicy.Plan plan(int heightPixels, double cameraFov, double baseFov, float texelsPerDegree, int hardwareLimit, int widthPixels) {
      Double var12 = cameraFov;
      double it = var12.doubleValue();
      int $i$a$_takeIf_HudRasterPolicy$plan$fov$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var12 : null;
      double fov = var10000 != null ? RangesKt.coerceIn((double)((double)(var10000)), (double)((double)(0.01)), (double)((double)(175.0))) : 70.0;
      Double focal = baseFov;
      double itx = focal.doubleValue();
      int $i$a$_takeIf_HudRasterPolicy$plan$base$1 = 0;
      boolean var42 = !Double.isInfinite(itx) && !Double.isNaN(itx) && (1.0 <= itx ? itx <= 175.0 : false);
      double base = (var42 ? focal : null) != null ? var42 ? focal : null : 70.0;
      Float var37 = texelsPerDegree;
      float itxx = var37.floatValue();
      $i$a$_takeIf_HudRasterPolicy$plan$base$1 = 0;
      Float var43 = !Float.isInfinite(itxx) && !Float.isNaN(itxx) && itxx > 0.0F ? var37 : null;
      float ppd = var43 != null ? var43 : 20.0F;
      double focalx = RangesKt.coerceAtLeast(heightPixels, 1) / (2 * Math.tan(Math.toRadians(fov) / 2));
      double pixelsPerTexel = RangesKt.coerceAtLeast(focalx * Math.toRadians(1.0) / ppd, 1.0E-5);
      double magnification = RangesKt.coerceAtLeast(Math.tan(Math.toRadians(base) / 2) / Math.tan(Math.toRadians(fov) / 2), 1.0);
      double physicalStroke = RangesKt.coerceIn(2 * Math.pow(magnification, 0.25), 2.0, 4.0);
      int limit = RangesKt.coerceIn(hardwareLimit, 512, 4096);
      double samples = Math.min(2.0, limit / (RangesKt.coerceAtLeast(Math.max(widthPixels, heightPixels), 1) * 1.1));
      int wanted = RangesKt.coerceAtLeast((int)Math.ceil(512 * pixelsPerTexel * samples), 1536);
      Integer[] span = new Integer[]{1536, 2048, 3072, 4096};
      Iterable $this$firstOrNull$iv = CollectionsKt.listOf(span);
      int $i$f$firstOrNull = 0;
      Iterator var30 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (var30.hasNext()) {
            Object element$iv = var30.next();
            int itxxx = ((Number)element$iv).intValue();
            int $i$a$_firstOrNull_HudRasterPolicy$plan$size$1 = 0;
            if (itxxx < wanted) {
               continue;
            }

            var10000 = (Double)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      int size = (Integer)var10000 != null ? (Integer)var10000 : 4096;
      int target = RangesKt.coerceAtMost(size, limit);
      double spanx = Math.min(512.0, target / (samples * pixelsPerTexel));
      return new HudRasterPolicy.Plan(
         target, (float)(physicalStroke / pixelsPerTexel), (float)(0.5 / pixelsPerTexel / spanx), (float)spanx, (float)pixelsPerTexel
      );
   }

   // $VF: synthetic method
   public static HudRasterPolicy.Plan plan$default(
      HudRasterPolicy var0, int var1, double var2, double var4, float var6, int var7, int var8, int var9, Object var10
   ) {
      if ((var9 & 16) != 0) {
         var7 = 4096;
      }

      if ((var9 & 32) != 0) {
         var8 = var1;
      }

      return var0.plan(var1, var2, var4, var6, var7, var8);
   }

   public final int ringSegments(float radiusTexels, int targetSize, float logicalSpan) {
      float radius = RangesKt.coerceAtLeast(radiusTexels, 0.0F) * targetSize / logicalSpan;
      return RangesKt.coerceIn((int)Math.ceil(Math.PI * Math.sqrt(radius / 0.5)), 64, 1024);
   }

   // $VF: synthetic method
   public static int ringSegments$default(HudRasterPolicy var0, float var1, int var2, float var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = 512.0F;
      }

      return var0.ringSegments(var1, var2, var3);
   }

      public static final class Plan {
      private final int targetSize;
      private final float strokeTexels;
      private final float haloUv;
      private final float logicalSpan;
      private final float screenPixelsPerTexel;

      public Plan(int targetSize, float strokeTexels, float haloUv, float logicalSpan, float screenPixelsPerTexel) {
         this.targetSize = targetSize;
         this.strokeTexels = strokeTexels;
         this.haloUv = haloUv;
         this.logicalSpan = logicalSpan;
         this.screenPixelsPerTexel = screenPixelsPerTexel;
      }

      // $VF: synthetic method
      public Plan(int var1, float var2, float var3, float var4, float var5, int var6, DefaultConstructorMarker var7) {
      this(var1, var2, var3, var4, ((var6 & 16) != 0 ? (1.0F) : var5));
   }

      public final int getTargetSize() {
         return this.targetSize;
      }

      public final float getStrokeTexels() {
         return this.strokeTexels;
      }

      public final float getHaloUv() {
         return this.haloUv;
      }

      public final float getLogicalSpan() {
         return this.logicalSpan;
      }

      public final float getScreenPixelsPerTexel() {
         return this.screenPixelsPerTexel;
      }

      public final int component1() {
         return this.targetSize;
      }

      public final float component2() {
         return this.strokeTexels;
      }

      public final float component3() {
         return this.haloUv;
      }

      public final float component4() {
         return this.logicalSpan;
      }

      public final float component5() {
         return this.screenPixelsPerTexel;
      }

      @NotNull
      public final HudRasterPolicy.Plan copy(int targetSize, float strokeTexels, float haloUv, float logicalSpan, float screenPixelsPerTexel) {
         return new HudRasterPolicy.Plan(targetSize, strokeTexels, haloUv, logicalSpan, screenPixelsPerTexel);
      }

      // $VF: synthetic method
      public static HudRasterPolicy.Plan copy$default(
         HudRasterPolicy.Plan var0, int var1, float var2, float var3, float var4, float var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.targetSize;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.strokeTexels;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.haloUv;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.logicalSpan;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.screenPixelsPerTexel;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Plan(targetSize="
            + this.targetSize
            + ", strokeTexels="
            + this.strokeTexels
            + ", haloUv="
            + this.haloUv
            + ", logicalSpan="
            + this.logicalSpan
            + ", screenPixelsPerTexel="
            + this.screenPixelsPerTexel
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.targetSize);
         result = result * 31 + Float.hashCode(this.strokeTexels);
         result = result * 31 + Float.hashCode(this.haloUv);
         result = result * 31 + Float.hashCode(this.logicalSpan);
         return result * 31 + Float.hashCode(this.screenPixelsPerTexel);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HudRasterPolicy.Plan var2)) {
            return false;
         } else if (this.targetSize != var2.targetSize) {
            return false;
         } else if (Float.compare(this.strokeTexels, var2.strokeTexels) != 0) {
            return false;
         } else if (Float.compare(this.haloUv, var2.haloUv) != 0) {
            return false;
         } else {
            return Float.compare(this.logicalSpan, var2.logicalSpan) != 0 ? false : Float.compare(this.screenPixelsPerTexel, var2.screenPixelsPerTexel) == 0;
         }
      }
   }
}
