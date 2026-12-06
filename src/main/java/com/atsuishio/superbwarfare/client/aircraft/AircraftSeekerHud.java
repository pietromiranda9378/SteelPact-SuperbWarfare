package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public final class AircraftSeekerHud {
   @NotNull
   public static final AircraftSeekerHud INSTANCE = new AircraftSeekerHud();
   @NotNull
   private static final AircraftSeekerPresentation presentation = new AircraftSeekerPresentation();

   private AircraftSeekerHud() {
   }

   public final void reset() {
      presentation.reset();
      AircraftSeekerSounds.INSTANCE.reset();
      AircraftHelmetSightClient.INSTANCE.reset();
   }

   public final double angularRadiusPixels$superbwarfare(double halfAngleDeg, double fovYDeg, int screenHeight) {
      if (!Double.isInfinite(halfAngleDeg) && !Double.isNaN(halfAngleDeg) && !Double.isInfinite(fovYDeg) && !Double.isNaN(fovYDeg) && screenHeight > 0) {
         double halfRad = Math.toRadians(RangesKt.coerceIn(halfAngleDeg, 0.25, 85.0));
         double halfFovYRad = Math.toRadians(RangesKt.coerceIn(fovYDeg, 5.0, 170.0) * 0.5);
         return Math.tan(halfRad) / Math.tan(halfFovYRad) * (screenHeight * 0.5);
      } else {
         return 0.0;
      }
   }

   public final void render(
      @NotNull GuiGraphics graphics,
      @NotNull VehicleEntity vehicle,
      @Nullable AircraftSeekView seek,
      @Nullable Vec3 target,
      float partial,
      int width,
      int height,
      @Nullable AircraftSeekerHud.Search search
   ) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (seek != null ? !seek.getActiveAam() : true) {
         presentation.reset();
      } else if (search != null && target == null) {
         presentation.reset();
      } else {
         Minecraft mc = Minecraft.getInstance();
         Matrix4d transform = vehicle.getVehicleTransform(partial);
         Vec3 forward = render$axis(transform, 0.0, 0.0, 1.0);
         Vec3 origin = mc.gameRenderer.getMainCamera().getPosition();
         Vec3 centre = origin.add(forward.scale(200.0));
         Vec3 var10000;
         if (search != null) {
            int $i$a$_let_AircraftSeekerHud$render$projectedCentre$1 = 0;
            var10000 = new Vec3(search.getX(), search.getY(), 1.0);
         } else {
            Intrinsics.checkNotNull(centre);
            var10000 = VectorToolKt.worldToScreen(centre);
         }

         Vec3 projectedCentre = var10000;
         if (!(projectedCentre.z <= 0.01)) {
            double fovYDeg = projectedCentre.x;
            if (!Double.isInfinite(fovYDeg) && !Double.isNaN(fovYDeg)) {
               fovYDeg = projectedCentre.y;
               if (!Double.isInfinite(fovYDeg) && !Double.isNaN(fovYDeg)) {
                  double fittedRadius;
                  double innerTrackerRadius;
                  label295: {
                     fovYDeg = RangesKt.coerceIn(((Number)mc.options.fov().get()).intValue(), 30.0, 110.0);
                     double outerAngularRadius = RangesKt.coerceIn(
                        this.angularRadiusPixels$superbwarfare(seek.getConeDegrees(), fovYDeg, height), 8.0, Math.max(width, height) * 1.5
                     );
                     fittedRadius = search != null ? search.getRadius() : outerAngularRadius;
                     double trackerHalfAngle = seek.getFovDegrees() > 0.0 ? seek.getFovDegrees() * 0.5 : 0.0;
                     innerTrackerRadius = trackerHalfAngle > 0.0 && trackerHalfAngle < seek.getConeDegrees() * 0.85
                        ? RangesKt.coerceIn(this.angularRadiusPixels$superbwarfare(trackerHalfAngle, fovYDeg, height), 5.0, fittedRadius * 0.85)
                        : 0.0;
                     if (target != null) {
                        var10000 = VectorToolKt.worldToScreen(target);
                        if (var10000 != null) {
                           boolean var72 = false;
                           Vec3 color;
                           label290: {
                              color = var10000;
                              int $i$a$_takeIf_AircraftSeekerHud$render$acquired$1 = 0;
                              if (color.z > 0.01) {
                                 double i = color.x;
                                 if (!Double.isInfinite(i) && !Double.isNaN(i)) {
                                    i = color.y;
                                    if (!Double.isInfinite(i) && !Double.isNaN(i)) {
                                       var72 = true;
                                       break label290;
                                    }
                                 }
                              }

                              var72 = false;
                           }

                           var10000 = var72 ? color : null;
                           break label295;
                        }
                     }

                     var10000 = null;
                  }

                  Vec3 acquired = var10000;
                  AircraftSeekerPresentation var73 = presentation;
                  AircraftSeekView var10001 = seek;
                  double var10002 = Util.getNanos() / 1.0E9;
                  double var10003 = projectedCentre.x;
                  double var10004 = projectedCentre.y;
                  double var10005 = innerTrackerRadius > 0.0 ? innerTrackerRadius : fittedRadius;
                  Pair var10006;
                  if (acquired != null) {
                     double var45 = var10005;
                     double var43 = projectedCentre.y;
                     double var41 = projectedCentre.x;
                     double var39 = var10002;
                     AircraftSeekerPresentation var37 = var73;
                     int $i$a$_let_AircraftSeekerHud$render$circle$1 = 0;
                     Pair var47 = new Pair(acquired.x, acquired.y);
                     var73 = var37;
                     var10001 = seek;
                     var10002 = var39;
                     var10003 = var41;
                     var10004 = var43;
                     var10005 = var45;
                     var10006 = var47;
                  } else {
                     var10006 = null;
                  }

                  AircraftSeekerPresentation.Circle circle = var73.circle(var10001, var10002, var10003, var10004, var10005, var10006);
                  int color = seek.getReady() ? -8323180 : -536874576;
                  int outerColor = seek.getReady() ? -2139029612 : -1996492368;
                  Vec3 previous = null;
                  graphics.enableScissor(0, 0, width, height);

                  try {
                     String[] var56 = new String[]{"ANTI_RADIATION", "GROUND_INFRARED"};
                     if (SetsKt.setOf(var56).contains(seek.getGuidanceMode())) {
                        double r = circle.getRadius();
                        Vec3[] var67 = new Vec3[]{
                           new Vec3(circle.getX() - r, circle.getY() - r, 1.0),
                           new Vec3(circle.getX() + r, circle.getY() - r, 1.0),
                           new Vec3(circle.getX() + r, circle.getY() + r, 1.0),
                           new Vec3(circle.getX() - r, circle.getY() + r, 1.0)
                        };
                        List points = CollectionsKt.listOf(var67);
                        int i = 0;

                        for (int var69 = points.size(); i < var69; i++) {
                           this.line$superbwarfare(graphics, (Vec3)points.get(i), (Vec3)points.get((i + 1) % 4), width, height, color);
                        }
                     } else {
                        if (innerTrackerRadius > 0.0 && search == null) {
                           Vec3 prevOuter = null;
                           AircraftSeekerPresentation.Circle outerCircle = new AircraftSeekerPresentation.Circle(
                              projectedCentre.x, projectedCentre.y, fittedRadius
                           );

                           for (int i = 0; i < 97; i++) {
                              double angle = i * Math.PI * 2 / 96;
                              Pair coords = outerCircle.point(angle);
                              Vec3 pt = new Vec3(((Number)coords.getFirst()).doubleValue(), ((Number)coords.getSecond()).doubleValue(), 1.0);
                              if (prevOuter != null) {
                                 this.line$superbwarfare(graphics, prevOuter, pt, width, height, outerColor);
                              }

                              prevOuter = pt;
                           }
                        }

                        for (int i = 0; i < 97; i++) {
                           double angle = i * Math.PI * 2 / 96;
                           Pair coordinates = circle.point(angle);
                           Vec3 point = new Vec3(((Number)coordinates.getFirst()).doubleValue(), ((Number)coordinates.getSecond()).doubleValue(), 1.0);
                           if (previous != null) {
                              this.line$superbwarfare(graphics, previous, point, width, height, color);
                           }

                           previous = point;
                        }
                     }

                     if (acquired != null && seek.getReady()) {
                        double var60 = width;
                        double var64 = acquired.x;
                        if (0.0 <= var64 ? var64 <= var60 : false) {
                           double var61 = height;
                           var64 = acquired.y;
                           if (0.0 <= var64 ? var64 <= var61 : false) {
                              graphics.drawCenteredString(mc.font, "LOCK", (int)acquired.x, (int)acquired.y + 13, color);
                           }
                        }
                     }
                  } finally {
                     graphics.disableScissor();
                  }

                  return;
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void render$default(
      AircraftSeekerHud var0,
      GuiGraphics var1,
      VehicleEntity var2,
      AircraftSeekView var3,
      Vec3 var4,
      float var5,
      int var6,
      int var7,
      AircraftSeekerHud.Search var8,
      int var9,
      Object var10
   ) {
      if ((var9 & 128) != 0) {
         var8 = null;
      }

      var0.render(var1, var2, var3, var4, var5, var6, var7, var8);
   }

   public final void line$superbwarfare(@NotNull GuiGraphics g, @NotNull Vec3 a, @NotNull Vec3 b, int width, int height, int color) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(a, "a");
      Intrinsics.checkNotNullParameter(b, "b");
      double dx = b.x - a.x;
      double dy = b.y - a.y;
      DoubleRef low = new DoubleRef();
      DoubleRef high = new DoubleRef();
      high.element = 1.0;
      if (line$clip(high, low, -dx, a.x) && line$clip(high, low, dx, width - a.x) && line$clip(high, low, -dy, a.y) && line$clip(high, low, dy, height - a.y)) {
         double x = a.x + low.element * dx;
         double y = a.y + low.element * dy;
         double sx = (high.element - low.element) * dx;
         double sy = (high.element - low.element) * dy;
         double length = Math.hypot(sx, sy);
         if (!(length < 0.01)) {
            double ox = -sy / length * 0.3;
            double oy = sx / length * 0.3;
            VertexConsumer buffer = g.bufferSource().getBuffer(RenderType.gui());
            Matrix4f matrix = g.pose().last().pose();
            line$vertex(buffer, matrix, color, x + ox, y + oy);
            line$vertex(buffer, matrix, color, x + sx + ox, y + sy + oy);
            line$vertex(buffer, matrix, color, x + sx - ox, y + sy - oy);
            line$vertex(buffer, matrix, color, x - ox, y - oy);
         }
      }
   }

   private static final Vec3 render$axis(Matrix4d transform, double x, double y, double z) {
      Vector3d v = transform.transformDirection(new Vector3d(x, y, z)).normalize();
      return new Vec3(v.x, v.y, v.z);
   }

   private static final boolean line$clip(DoubleRef high, DoubleRef low, double p, double q) {
      if (Math.abs(p) < 1.0E-9) {
         return q >= 0.0;
      } else {
         double r = q / p;
         if (p < 0.0) {
            if (r > high.element) {
               return false;
            }

            low.element = Math.max(low.element, r);
         } else {
            if (r < low.element) {
               return false;
            }

            high.element = Math.min(high.element, r);
         }

         return true;
      }
   }

   private static final void line$vertex(VertexConsumer buffer, Matrix4f matrix, int $color, double px, double py) {
      buffer.vertex(matrix, (float)px, (float)py, 0.0F).color($color >>> 16 & 0xFF, $color >>> 8 & 0xFF, $color & 0xFF, $color >>> 24 & 0xFF).endVertex();
   }

      public static final class Search {
      private final double x;
      private final double y;
      private final double radius;

      public Search(double x, double y, double radius) {
         this.x = x;
         this.y = y;
         this.radius = radius;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getRadius() {
         return this.radius;
      }

      public final double component1() {
         return this.x;
      }

      public final double component2() {
         return this.y;
      }

      public final double component3() {
         return this.radius;
      }

      @NotNull
      public final AircraftSeekerHud.Search copy(double x, double y, double radius) {
         return new AircraftSeekerHud.Search(x, y, radius);
      }

      // $VF: synthetic method
      public static AircraftSeekerHud.Search copy$default(AircraftSeekerHud.Search var0, double var1, double var3, double var5, int var7, Object var8) {
         if ((var7 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.y;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.radius;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Search(x=" + this.x + ", y=" + this.y + ", radius=" + this.radius + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         return result * 31 + Double.hashCode(this.radius);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftSeekerHud.Search var2)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else {
            return Double.compare(this.y, var2.y) != 0 ? false : Double.compare(this.radius, var2.radius) == 0;
         }
      }
   }
}
