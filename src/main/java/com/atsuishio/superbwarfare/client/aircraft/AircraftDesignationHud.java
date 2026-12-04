package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftDesignationHud {
   @NotNull
   public static final AircraftDesignationHud INSTANCE = new AircraftDesignationHud();
   private static final int RED = -54485;
   private static final double HALF_GUI = 5.0;
   private static final double EDGE_GUI = 8.0;

   private AircraftDesignationHud() {
   }

   @NotNull
   public final AircraftDesignationHud.Geometry geometry(double guiScale) {
      Double var6 = guiScale;
      double it = var6.doubleValue();
      int $i$a$-takeIf-AircraftDesignationHud$geometry$scale$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 1.0 ? var6 : null;
      double scale = var10000 != null ? var10000 : 1.0;
      int frame = RangesKt.coerceAtLeast((int)(scale / 2.0), 1);
      return new AircraftDesignationHud.Geometry(MathKt.roundToInt(5.0 * scale), frame, frame);
   }

   public final void render(@NotNull GuiGraphics graphics, @NotNull List<? extends Vec3> points, int width, int height) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Intrinsics.checkNotNullParameter(points, "points");
      if (!points.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         double scale = mc.getWindow().getGuiScale();
         AircraftDesignationHud.Geometry g = this.geometry(scale);
         boolean numbered = points.size() > 1;
         Iterable $this$forEachIndexed$iv = points;
         int $i$f$forEachIndexed = 0;
         int index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var15 = index$iv++;
            if (var15 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            Vec3 point = (Vec3)item$iv;
            int $i$a$-forEachIndexed-AircraftDesignationHud$render$1 = 0;
            Vec3 p = VectorToolKt.worldToScreen(point);
            double var20 = p.x;
            if (!Double.isInfinite(var20) && !Double.isNaN(var20)) {
               var20 = p.y;
               if (!Double.isInfinite(var20) && !Double.isNaN(var20)) {
                  var20 = p.z;
                  if (!Double.isInfinite(var20) && !Double.isNaN(var20) && !(p.z <= 1.0E-4)) {
                     var20 = width - 8.0;
                     double var22 = p.x;
                     if (8.0 <= var22 ? var22 <= var20 : false) {
                        var20 = height - 8.0;
                        var22 = p.y;
                        if (8.0 <= var22 ? var22 <= var20 : false) {
                           PoseStack pose = graphics.pose();
                           pose.pushPose();
                           pose.translate(p.x, p.y, 0.0);
                           pose.scale((float)(1.0 / scale), (float)(1.0 / scale), 1.0F);
                           int h = g.getHalf();
                           int t = g.getFrame();
                           graphics.fill(-h, -h, h, -h + t, -54485);
                           graphics.fill(-h, h - t, h, h, -54485);
                           graphics.fill(-h, -h + t, -h + t, h - t, -54485);
                           graphics.fill(h - t, -h + t, h, h - t, -54485);
                           graphics.fill(-g.getDot(), -g.getDot(), g.getDot(), g.getDot(), -54485);
                           pose.popPose();
                           if (numbered) {
                              pose.pushPose();
                              pose.translate(p.x, p.y - g.getHalf() / scale - 2.0 - mc.font.lineHeight, 0.0);
                              graphics.drawCenteredString(mc.font, String.valueOf(var15 + 1), 0, 0, -54485);
                              pose.popPose();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

      public static final class Geometry {
      private final int half;
      private final int frame;
      private final int dot;

      public Geometry(int half, int frame, int dot) {
         this.half = half;
         this.frame = frame;
         this.dot = dot;
      }

      public final int getHalf() {
         return this.half;
      }

      public final int getFrame() {
         return this.frame;
      }

      public final int getDot() {
         return this.dot;
      }

      public final int component1() {
         return this.half;
      }

      public final int component2() {
         return this.frame;
      }

      public final int component3() {
         return this.dot;
      }

      @NotNull
      public final AircraftDesignationHud.Geometry copy(int half, int frame, int dot) {
         return new AircraftDesignationHud.Geometry(half, frame, dot);
      }

      // $VF: synthetic method
      public static AircraftDesignationHud.Geometry copy$default(AircraftDesignationHud.Geometry var0, int var1, int var2, int var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.half;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.frame;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.dot;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Geometry(half=" + this.half + ", frame=" + this.frame + ", dot=" + this.dot + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.half);
         result = result * 31 + Integer.hashCode(this.frame);
         return result * 31 + Integer.hashCode(this.dot);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftDesignationHud.Geometry var2)) {
            return false;
         } else if (this.half != var2.half) {
            return false;
         } else {
            return this.frame != var2.frame ? false : this.dot == var2.dot;
         }
      }
   }
}
