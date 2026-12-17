package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleReticleGeometry {
   @NotNull
   public static final VehicleReticleGeometry INSTANCE = new VehicleReticleGeometry();
   private static final int CIRCLE_SEGMENTS = 96;
   public static final double MIN_CORE_PHYSICAL_PX = 1.3;
   public static final double FRINGE_PHYSICAL_PX = 0.7;
   public static final double HALO_PHYSICAL_PX = 1.8;

   private VehicleReticleGeometry() {
   }

   public final double boreRiseUnits(@NotNull ReticleScale scale, double elevationOffsetDegrees) {
      Intrinsics.checkNotNullParameter(scale, "scale");
      if (Double.isInfinite(elevationOffsetDegrees) || Double.isNaN(elevationOffsetDegrees)) {
         int $i$a$_require_VehicleReticleGeometry$boreRiseUnits$1 = 0;
         String var6 = "elevation offset is not finite: " + elevationOffsetDegrees;
         throw new IllegalArgumentException(var6.toString());
      } else {
         double var10000;
         if (scale instanceof ReticleScale.Angular) {
            var10000 = Math.toRadians(elevationOffsetDegrees) / ((ReticleScale.Angular)scale).getUnit().getRadians();
         } else {
            if (!(scale instanceof ReticleScale.Screen)) {
               throw new NoWhenBranchMatchedException();
            }

            var10000 = 0.0;
         }

         return var10000;
      }
   }

   public final double pixelsPerUnit(@NotNull ReticleScale scale, double screenWidth, double screenHeight, double baseFovDegrees) {
      Intrinsics.checkNotNullParameter(scale, "scale");
      if (!(screenWidth > 0.0) || !(screenHeight > 0.0)) {
         int $i$a$_require_VehicleReticleGeometry$pixelsPerUnit$1 = 0;
         String var14 = "screen size must be > 0: " + screenWidth + " x " + screenHeight;
         throw new IllegalArgumentException(var14.toString());
      } else if (Double.isInfinite(baseFovDegrees) || Double.isNaN(baseFovDegrees) || !(baseFovDegrees > 0.0) || !(baseFovDegrees < 180.0)) {
         int $i$a$_require_VehicleReticleGeometry$pixelsPerUnit$2 = 0;
         String var12 = "field of view out of range: " + baseFovDegrees;
         throw new IllegalArgumentException(var12.toString());
      } else {
         double var10000;
         if (scale instanceof ReticleScale.Angular) {
            double ratedFov = Math.toRadians(baseFovDegrees / ((ReticleScale.Angular)scale).getRatedMagnification());
            var10000 = screenHeight / 2.0 / Math.tan(ratedFov / 2.0) * ((ReticleScale.Angular)scale).getUnit().getRadians();
         } else {
            if (!(scale instanceof ReticleScale.Screen)) {
               throw new NoWhenBranchMatchedException();
            }

            var10000 = Math.min(screenWidth, screenHeight) / ((ReticleScale.Screen)scale).getUnitsPerScreen();
         }

         return var10000;
      }
   }

   public final double coreWidth(@NotNull VehicleReticleFamily family, double weight, @NotNull VehicleReticleGeometry.Frame frame) {
      Intrinsics.checkNotNullParameter(family, "family");
      Intrinsics.checkNotNullParameter(frame, "frame");
      return Math.max(family.getStroke() * weight * frame.getPixelsPerUnit(), 1.3 / frame.getGuiScale());
   }

   public final void emit(
      @NotNull VehicleReticleFamily family,
      @NotNull ReticleChannel channel,
      @NotNull VehicleReticleGeometry.Frame frame,
      @NotNull VehicleReticleGeometry.VertexSink sink
   ) {
      this.emit(family, channel, frame, false, sink);
   }

   public final void emit(
      @NotNull VehicleReticleFamily family,
      @NotNull ReticleChannel channel,
      @NotNull VehicleReticleGeometry.Frame frame,
      boolean nightVision,
      @NotNull VehicleReticleGeometry.VertexSink sink
   ) {
      Intrinsics.checkNotNullParameter(family, "family");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(sink, "sink");
      ReticleColors colors = family.colors(channel);
      int effectiveInk = nightVision ? 0xFFFCFEF9 : colors.getInk();
      int effectiveHalo = nightVision ? 0xFFD1EE90 : colors.getHalo();
      boolean isDarkInk = Math.max((effectiveInk >>> 16) & 0xFF, Math.max((effectiveInk >>> 8) & 0xFF, effectiveInk & 0xFF)) <= 0x20;
      if (isDarkInk) {
         effectiveHalo = 0x00000000;
      }
      List marks = family.marks(channel);
      double fringe = 0.7 / frame.getGuiScale();
      Boolean[] halo = isDarkInk ? new Boolean[]{false} : new Boolean[]{true, false};

      for (boolean halox : CollectionsKt.listOf(halo)) {
         double extra = halox ? 1.8 / frame.getGuiScale() : 0.0;

         for (ReticleMark mark : (java.lang.Iterable<ReticleMark>)(marks)) {
            int var10000;
            if (halox) {
               var10000 = effectiveHalo;
            } else {
               Integer var27 = mark.getInk();
               var10000 = nightVision ? effectiveInk : (var27 != null ? var27 : effectiveInk);
            }

            int color = var10000;
            if (mark instanceof ReticleMark.Line) {
               this.line(
                  frame.x(((ReticleMark.Line)mark).getX0()),
                  frame.y(((ReticleMark.Line)mark).getY0(), ((ReticleMark.Line)mark).getAnchor()),
                  frame.x(((ReticleMark.Line)mark).getX1()),
                  frame.y(((ReticleMark.Line)mark).getY1(), ((ReticleMark.Line)mark).getAnchor()),
                  this.coreWidth(family, ((ReticleMark.Line)mark).getWeight(), frame) + extra,
                  fringe,
                  color,
                  sink
               );
            } else if (mark instanceof ReticleMark.Path) {
               double w = this.coreWidth(family, ((ReticleMark.Path)mark).getWeight(), frame) + extra;
               IntProgression var19 = RangesKt.step((IntProgression)RangesKt.until(0, ((ReticleMark.Path)mark).getPoints().size() - 2), 2);
               int i = var19.getFirst();
               int var26 = var19.getLast();
               int var22 = var19.getStep();
               if (var22 > 0 && i <= var26 || var22 < 0 && var26 <= i) {
                  while (true) {
                     this.line(
                        frame.x(((ReticleMark.Path)mark).getPoints().get(i).doubleValue()),
                        frame.y(((ReticleMark.Path)mark).getPoints().get(i + 1).doubleValue(), ((ReticleMark.Path)mark).getAnchor()),
                        frame.x(((ReticleMark.Path)mark).getPoints().get(i + 2).doubleValue()),
                        frame.y(((ReticleMark.Path)mark).getPoints().get(i + 3).doubleValue(), ((ReticleMark.Path)mark).getAnchor()),
                        w,
                        fringe,
                        color,
                        sink
                     );
                     if (i == var26) {
                        break;
                     }

                     i += var22;
                  }
               }
            } else if (mark instanceof ReticleMark.Circle) {
               this.ring(
                  frame.x(((ReticleMark.Circle)mark).getCx()),
                  frame.y(((ReticleMark.Circle)mark).getCy(), ((ReticleMark.Circle)mark).getAnchor()),
                  ((ReticleMark.Circle)mark).getRadius() * frame.getPixelsPerUnit(),
                  this.coreWidth(family, ((ReticleMark.Circle)mark).getWeight(), frame) + extra,
                  fringe,
                  color,
                  sink
               );
            } else if (!(mark instanceof ReticleMark.Triangle)) {
               if (!(mark instanceof ReticleMark.Text)) {
                  throw new NoWhenBranchMatchedException();
               }
            } else {
               List p = ((ReticleMark.Triangle)mark).getPoints();
               double w = this.coreWidth(family, 1.0, frame) + extra;

               for (int i = 0; i < 3; i++) {
                  int j = (i + 1) % 3;
                  this.line(
                     frame.x(((Number)p.get(2 * i)).doubleValue()),
                     frame.y(((Number)p.get(2 * i + 1)).doubleValue(), ((ReticleMark.Triangle)mark).getAnchor()),
                     frame.x(((Number)p.get(2 * j)).doubleValue()),
                     frame.y(((Number)p.get(2 * j + 1)).doubleValue(), ((ReticleMark.Triangle)mark).getAnchor()),
                     w,
                     fringe,
                     color,
                     sink
                  );
               }

               if (!halox) {
                  this.triangle(
                     frame.x(((Number)p.get(0)).doubleValue()),
                     frame.y(((Number)p.get(1)).doubleValue(), ((ReticleMark.Triangle)mark).getAnchor()),
                     color,
                     frame.x(((Number)p.get(2)).doubleValue()),
                     frame.y(((Number)p.get(3)).doubleValue(), ((ReticleMark.Triangle)mark).getAnchor()),
                     color,
                     frame.x(((Number)p.get(4)).doubleValue()),
                     frame.y(((Number)p.get(5)).doubleValue(), ((ReticleMark.Triangle)mark).getAnchor()),
                     color,
                     sink
                  );
               }
            }
         }
      }
   }

   private final void triangle(double x0, double y0, int c0, double x1, double y1, int c1, double x2, double y2, int c2, VehicleReticleGeometry.VertexSink sink) {
      sink.vertex(x0, y0, c0);
      sink.vertex(x1, y1, c1);
      sink.vertex(x2, y2, c2);
   }

   private final void strip(
      double x0, double y0, double x1, double y1, int inner, double x2, double y2, double x3, double y3, int outer, VehicleReticleGeometry.VertexSink sink
   ) {
      this.triangle(x0, y0, inner, x1, y1, inner, x2, y2, outer, sink);
      this.triangle(x0, y0, inner, x2, y2, outer, x3, y3, outer, sink);
   }

   private final void line(double x0, double y0, double x1, double y1, double width, double fringe, int color, VehicleReticleGeometry.VertexSink sink) {
      double length = Math.hypot(x1 - x0, y1 - y0);
      if (!(length > 0.0)) {
         int $i$a$_require_VehicleReticleGeometry$line$1 = 0;
         String var30 = "zero-length reticle segment at " + x0 + ", " + y0;
         throw new IllegalArgumentException(var30.toString());
      } else {
         double ux = (x1 - x0) / length;
         double uy = (y1 - y0) / length;
         double nx = -uy * width / 2;
         double ny = ux * width / 2;
         double fx = -uy * fringe;
         double fy = ux * fringe;
         int transparent = color & 16777215;
         this.strip(x0 + nx, y0 + ny, x1 + nx, y1 + ny, color, x1 - nx, y1 - ny, x0 - nx, y0 - ny, color, sink);
         this.strip(x0 + nx, y0 + ny, x1 + nx, y1 + ny, color, x1 + nx + fx, y1 + ny + fy, x0 + nx + fx, y0 + ny + fy, transparent, sink);
         this.strip(x1 - nx, y1 - ny, x0 - nx, y0 - ny, color, x0 - nx - fx, y0 - ny - fy, x1 - nx - fx, y1 - ny - fy, transparent, sink);
         this.strip(
            x0 - nx,
            y0 - ny,
            x0 + nx,
            y0 + ny,
            color,
            x0 + nx - ux * fringe,
            y0 + ny - uy * fringe,
            x0 - nx - ux * fringe,
            y0 - ny - uy * fringe,
            transparent,
            sink
         );
         this.strip(
            x1 + nx,
            y1 + ny,
            x1 - nx,
            y1 - ny,
            color,
            x1 - nx + ux * fringe,
            y1 - ny + uy * fringe,
            x1 + nx + ux * fringe,
            y1 + ny + uy * fringe,
            transparent,
            sink
         );
      }
   }

   private final void ring(double x, double y, double radius, double width, double fringe, int color, VehicleReticleGeometry.VertexSink sink) {
      double inner = Math.max(0.0, radius - width / 2);
      double outer = radius + width / 2;
      int transparent = color & 16777215;

      for (int i = 0; i < 96; i++) {
         double a = i * 2 * Math.PI / 96;
         double b = (i + 1) * 2 * Math.PI / 96;
         double ca = Math.cos(a);
         double sa = Math.sin(a);
         double cb = Math.cos(b);
         double sb = Math.sin(b);
         this.strip(
            x + ca * inner, y + sa * inner, x + cb * inner, y + sb * inner, color, x + cb * outer, y + sb * outer, x + ca * outer, y + sa * outer, color, sink
         );
         this.strip(
            x + ca * outer,
            y + sa * outer,
            x + cb * outer,
            y + sb * outer,
            color,
            x + cb * (outer + fringe),
            y + sb * (outer + fringe),
            x + ca * (outer + fringe),
            y + sa * (outer + fringe),
            transparent,
            sink
         );
         double inside = Math.max(0.0, inner - fringe);
         this.strip(
            x + cb * inner,
            y + sb * inner,
            x + ca * inner,
            y + sa * inner,
            color,
            x + ca * inside,
            y + sa * inside,
            x + cb * inside,
            y + sb * inside,
            transparent,
            sink
         );
      }
   }

   @NotNull
   public final VehicleReticleGeometry.TextPlacement placeText(
      double anchorX, double anchorY, double size, @NotNull ReticleTextAlign align, double pixelsPerUnit, @NotNull Function1<? super Double, Double> width
   ) {
      Intrinsics.checkNotNullParameter(align, "align");
      Intrinsics.checkNotNullParameter(width, "width");
      double cap = size * pixelsPerUnit;
      double w = ((Number)width.invoke(cap)).doubleValue();

      double left = switch (align) {
         case LEFT -> anchorX;
         case CENTER -> anchorX - w / 2;
         case RIGHT -> anchorX - w;
         default -> throw new NoWhenBranchMatchedException();
      };
      return new VehicleReticleGeometry.TextPlacement(left, anchorY, cap);
   }

         public static final class Frame {
      private final double centerX;
      private final double centerY;
      private final double pixelsPerUnit;
      private final double guiScale;
      private final double boreRiseUnits;

      public Frame(double centerX, double centerY, double pixelsPerUnit, double guiScale, double boreRiseUnits) {
            super();
         boolean var10000;
         label86: {
            this.centerX = centerX;
            this.centerY = centerY;
            this.pixelsPerUnit = pixelsPerUnit;
            this.guiScale = guiScale;
            this.boreRiseUnits = boreRiseUnits;
            double var11 = this.centerX;
            if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
               var11 = this.centerY;
               if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                  var10000 = true;
                  break label86;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            int $i$a$_require_VehicleReticleGeometry$Frame$1 = 0;
            String var23 = "reticle centre is not finite: " + this.centerX + ", " + this.centerY;
            throw new IllegalArgumentException(var23.toString());
         } else {
            double var14 = this.pixelsPerUnit;
            if (Double.isInfinite(var14) || Double.isNaN(var14) || !(this.pixelsPerUnit > 0.0)) {
               int $i$a$_require_VehicleReticleGeometry$Frame$2 = 0;
               String var21 = "pixels per unit must be > 0: " + this.pixelsPerUnit;
               throw new IllegalArgumentException(var21.toString());
            } else {
               var14 = this.guiScale;
               if (Double.isInfinite(var14) || Double.isNaN(var14) || !(this.guiScale > 0.0)) {
                  int $i$a$_require_VehicleReticleGeometry$Frame$3 = 0;
                  String var19 = "GUI scale must be > 0: " + this.guiScale;
                  throw new IllegalArgumentException(var19.toString());
               } else {
                  var14 = this.boreRiseUnits;
                  if (Double.isInfinite(var14) || Double.isNaN(var14)) {
                     int $i$a$_require_VehicleReticleGeometry$Frame$4 = 0;
                     String var17 = "bore rise is not finite: " + this.boreRiseUnits;
                     throw new IllegalArgumentException(var17.toString());
                  }
               }
            }
         }
      }

      public final double getCenterX() {
         return this.centerX;
      }

      public final double getCenterY() {
         return this.centerY;
      }

      public final double getPixelsPerUnit() {
         return this.pixelsPerUnit;
      }

      public final double getGuiScale() {
         return this.guiScale;
      }

      public final double getBoreRiseUnits() {
         return this.boreRiseUnits;
      }

      public final double x(double u) {
         return this.centerX + u * this.pixelsPerUnit;
      }

      public final double y(double u, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return this.centerY + (anchor == ReticleAnchor.BORE ? u - this.boreRiseUnits : u) * this.pixelsPerUnit;
      }

      public final double component1() {
         return this.centerX;
      }

      public final double component2() {
         return this.centerY;
      }

      public final double component3() {
         return this.pixelsPerUnit;
      }

      public final double component4() {
         return this.guiScale;
      }

      public final double component5() {
         return this.boreRiseUnits;
      }

      @NotNull
      public final VehicleReticleGeometry.Frame copy(double centerX, double centerY, double pixelsPerUnit, double guiScale, double boreRiseUnits) {
         return new VehicleReticleGeometry.Frame(centerX, centerY, pixelsPerUnit, guiScale, boreRiseUnits);
      }

      // $VF: synthetic method
      public static VehicleReticleGeometry.Frame copy$default(
         VehicleReticleGeometry.Frame var0, double var1, double var3, double var5, double var7, double var9, int var11, Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.centerX;
         }

         if ((var11 & 2) != 0) {
            var3 = var0.centerY;
         }

         if ((var11 & 4) != 0) {
            var5 = var0.pixelsPerUnit;
         }

         if ((var11 & 8) != 0) {
            var7 = var0.guiScale;
         }

         if ((var11 & 16) != 0) {
            var9 = var0.boreRiseUnits;
         }

         return var0.copy(var1, var3, var5, var7, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "Frame(centerX="
            + this.centerX
            + ", centerY="
            + this.centerY
            + ", pixelsPerUnit="
            + this.pixelsPerUnit
            + ", guiScale="
            + this.guiScale
            + ", boreRiseUnits="
            + this.boreRiseUnits
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.centerX);
         result = result * 31 + Double.hashCode(this.centerY);
         result = result * 31 + Double.hashCode(this.pixelsPerUnit);
         result = result * 31 + Double.hashCode(this.guiScale);
         return result * 31 + Double.hashCode(this.boreRiseUnits);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleReticleGeometry.Frame var2)) {
            return false;
         } else if (Double.compare(this.centerX, var2.centerX) != 0) {
            return false;
         } else if (Double.compare(this.centerY, var2.centerY) != 0) {
            return false;
         } else if (Double.compare(this.pixelsPerUnit, var2.pixelsPerUnit) != 0) {
            return false;
         } else {
            return Double.compare(this.guiScale, var2.guiScale) != 0 ? false : Double.compare(this.boreRiseUnits, var2.boreRiseUnits) == 0;
         }
      }
   }

      public static final class TextPlacement {
      private final double left;
      private final double middleY;
      private final double capHeight;

      public TextPlacement(double left, double middleY, double capHeight) {
         this.left = left;
         this.middleY = middleY;
         this.capHeight = capHeight;
      }

      public final double getLeft() {
         return this.left;
      }

      public final double getMiddleY() {
         return this.middleY;
      }

      public final double getCapHeight() {
         return this.capHeight;
      }

      public final double component1() {
         return this.left;
      }

      public final double component2() {
         return this.middleY;
      }

      public final double component3() {
         return this.capHeight;
      }

      @NotNull
      public final VehicleReticleGeometry.TextPlacement copy(double left, double middleY, double capHeight) {
         return new VehicleReticleGeometry.TextPlacement(left, middleY, capHeight);
      }

      // $VF: synthetic method
      public static VehicleReticleGeometry.TextPlacement copy$default(
         VehicleReticleGeometry.TextPlacement var0, double var1, double var3, double var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.left;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.middleY;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.capHeight;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "TextPlacement(left=" + this.left + ", middleY=" + this.middleY + ", capHeight=" + this.capHeight + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.left);
         result = result * 31 + Double.hashCode(this.middleY);
         return result * 31 + Double.hashCode(this.capHeight);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleReticleGeometry.TextPlacement var2)) {
            return false;
         } else if (Double.compare(this.left, var2.left) != 0) {
            return false;
         } else {
            return Double.compare(this.middleY, var2.middleY) != 0 ? false : Double.compare(this.capHeight, var2.capHeight) == 0;
         }
      }
   }

      public interface VertexSink {
      void vertex(double var1, double var3, int var5);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ReticleTextAlign.values().length];

         try {
            var0[ReticleTextAlign.LEFT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ReticleTextAlign.CENTER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ReticleTextAlign.RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
