package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudDamage;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudLayoutProvider;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class GroundVehicleStatusHud {
   @NotNull
   public static final GroundVehicleStatusHud INSTANCE = new GroundVehicleStatusHud();
   private static int lastDiagnosticVehicle = -1;
   private static long lastDiagnosticTick = Long.MIN_VALUE;

   private GroundVehicleStatusHud() {
   }

   @JvmStatic
   public static final int auxiliaryY(int height, int row) {
      return height - 58 + row * 12;
   }

   @JvmStatic
   public static final int textWidth(int width) {
      return Math.min(104, width - 24);
   }

   public final void render(@NotNull GuiGraphics g, @NotNull VehicleEntity v, float partial, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(v, "v");
      Font font = Minecraft.getInstance().font;
      int size = RangesKt.coerceIn((int)(height * 0.18F), 52, 84);
      int cx = 12 + size / 2;
      int cy = height - 68 - size / 2;
      int radius = size / 2;
      int y = -radius;
      if (y <= radius) {
         while (true) {
            int dx = (int)Math.sqrt(radius * radius - y * y);
            g.fill(cx - dx, cy + y, cx + dx + 1, cy + y + 1, 1881156409);
            if (y == radius) {
               break;
            }

            y++;
         }
      }

      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(cx, cy, 0.0);
      float scale = size / 40.0F;
      pose.scale(scale, scale, 1.0F);
      pose.pushPose();
      pose.mulPose(Axis.ZP.rotationDegrees(Mth.rotLerp(partial, v.getTurretYRotO(), v.getTurretYRot())));
      VehicleHullRaster.Image hull = GroundVehicleHullHud.INSTANCE.draw(g, v);
      ArrayList labels = new ArrayList();
      if (hull != null) {
         List var76;
         label204: {
            VehicleModuleHudLayoutProvider var10000 = v instanceof VehicleModuleHudLayoutProvider ? (VehicleModuleHudLayoutProvider)v : null;
            if ((v instanceof VehicleModuleHudLayoutProvider ? (VehicleModuleHudLayoutProvider)v : null) != null) {
               var76 = var10000.vehicleModuleHudLayout(partial);
               if (var76 != null) {
                  break label204;
               }
            }

            var76 = NativeVehicleModuleHudLayout.INSTANCE.sample(v, partial);
         }

         List markers = var76;
         long tick = v.level().getGameTime();
         boolean capture = EliteDiagnostics.isClientEnabled()
            && (lastDiagnosticVehicle != v.getId() || tick - lastDiagnosticTick >= 20L || tick < lastDiagnosticTick);
         if (capture) {
            lastDiagnosticVehicle = v.getId();
            lastDiagnosticTick = tick;
            Entity var77 = v;
            Object[] s = new Object[]{"count", markers.size()};
            EliteDiagnostics.record(var77, "ground_hud", "module_layout", s);
         }

         Iterable $this$filter$iv = markers;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            VehicleModuleHudMarker it = (VehicleModuleHudMarker)element$iv$iv;
            int $i$a$_filter_GroundVehicleStatusHud$render$outlined$1 = 0;
            if (VehicleModuleFootprints.INSTANCE.hasFootprint(it)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$filter$iv = (List)destination$iv$iv;
         $i$f$filter = 0;

         for (VehicleModuleHudMarker marker : CollectionsKt.sortedWith((List<VehicleModuleHudMarker>)$this$filter$iv, java.util.Comparator.<VehicleModuleHudMarker>comparingDouble(it -> VehicleModuleFootprints.INSTANCE.area(it, hull)).reversed())) {
            VehicleModuleHudDamage state = VehicleModuleHudDamage.Companion.from(marker.getHealth());
            VehicleModuleFootprints.INSTANCE.draw(g, marker, hull, state.getFill(), state.getOutline(), state.getDestroyed());
            Pair var58 = VehicleModuleFootprints.INSTANCE.centre(marker, hull);
            double lx = ((Number)var58.component1()).doubleValue();
            double ly = ((Number)var58.component2()).doubleValue();
            labels.add(new Triple(VehicleModuleFootprints.INSTANCE.label(marker), lx, ly));
            if (capture) {
               Entity var78 = v;
               Object[] var72 = new Object[]{
                  "module", marker.getId(), "kind", marker.getKind(), "polygons", marker.getFootprints().size(), "label_x", lx, "label_y", ly, "color", state
               };
               EliteDiagnostics.record(var78, "ground_hud", "module_outline", var72);
            }
         }

         for (VehicleModuleHudMarker markerx : (java.lang.Iterable<VehicleModuleHudMarker>)(markers)) {
            if (!VehicleModuleFootprints.INSTANCE.hasFootprint(markerx)) {
               double var54 = markerx.getModelX();
               if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                  var54 = markerx.getModelZ();
                  if (!Double.isInfinite(var54) && !Double.isNaN(var54)) {
                     List shape = VehicleSystemGlyphs.INSTANCE.module(markerx.getKind());
                     int x = MathKt.roundToInt(hull.hudX(markerx.getModelX())) - ((String)shape.get(0)).length() / 2;
                     boolean track = markerx.getKind() == VehicleModuleHudKind.TRACK;
                     if (track) {
                        double var64 = markerx.getModelMinZ();
                        if (Double.isInfinite(var64) || Double.isNaN(var64)) {
                           continue;
                        }

                        var64 = markerx.getModelMaxZ();
                        if (Double.isInfinite(var64) || Double.isNaN(var64) || markerx.getModelMaxZ() <= markerx.getModelMinZ()) {
                           continue;
                        }
                     }

                     int yx = track ? (int)Math.floor(hull.hudY(markerx.getModelMinZ())) : MathKt.roundToInt(hull.hudY(markerx.getModelZ())) - shape.size() / 2;
                     int bottom = track ? (int)Math.ceil(hull.hudY(markerx.getModelMaxZ())) : yx + shape.size();
                     VehicleModuleHudDamage state = VehicleModuleHudDamage.Companion.from(markerx.getHealth());
                     if (track) {
                        VehicleSystemGlyphs.INSTANCE.drawTrack(g, x, yx, bottom, state.getFill(), state.getOutline());
                     } else {
                        VehicleSystemGlyphs.INSTANCE.drawModule(g, shape, x, yx, state.getFill(), state.getOutline());
                     }

                     if (capture) {
                        Entity var79 = v;
                        Object[] var73 = new Object[]{
                           "module",
                           markerx.getId(),
                           "kind",
                           markerx.getKind(),
                           "model_x",
                           markerx.getModelX(),
                           "model_z",
                           markerx.getModelZ(),
                           "hud_x",
                           x,
                           "hud_y",
                           yx,
                           "model_min_z",
                           markerx.getModelMinZ(),
                           "model_max_z",
                           markerx.getModelMaxZ(),
                           "hud_bottom",
                           bottom,
                           "health",
                           markerx.getHealth().getHealth(),
                           "maximum",
                           markerx.getHealth().getMaximum(),
                           "destroyed",
                           markerx.getHealth().getDestroyed(),
                           "color",
                           state
                        };
                        EliteDiagnostics.record(var79, "ground_hud", "module_marker", var73);
                     }
                  }
               }
            }
         }
      }

      pose.popPose();
      if (!labels.isEmpty()) {
         double turn = Math.toRadians(Mth.rotLerp(partial, v.getTurretYRotO(), v.getTurretYRot()));
         double c = Math.cos(turn);
         double s = Math.sin(turn);
         float textScale = 0.42F;
         ArrayList placed = new ArrayList();
         Iterator var80 = labels.iterator();
         Intrinsics.checkNotNullExpressionValue(var80, "iterator(...)");
         Iterator var60 = var80;

         while (var60.hasNext()) {
            Triple var63 = (Triple)var60.next();
            Intrinsics.checkNotNullExpressionValue(var63, "next(...)");
            String text = (String)var63.component1();
            double xx = ((Number)var63.component2()).doubleValue();
            double yxx = ((Number)var63.component3()).doubleValue();
            float rx = (float)(xx * c - yxx * s);
            float ry = (float)(xx * s + yxx * c);
            float w = font.width(text) * textScale;
            float h = 8 * textScale;
            float[] $this$any$iv = new float[]{rx - w / 2 - 0.5F, ry - h / 2 - 0.5F, rx + w / 2 + 0.5F, ry + h / 2 + 0.5F};
            float[] box = $this$any$iv;
            var $this$any$ivx = placed;
            int $i$f$any = 0;
            boolean var82;
            if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
               var82 = false;
            } else {
               Iterator var37 = $this$any$ivx.iterator();

               while (true) {
                  if (!var37.hasNext()) {
                     var82 = false;
                     break;
                  }

                  Object element$iv = var37.next();
                  float[] it = (float[])element$iv;
                  int $i$a$_any_GroundVehicleStatusHud$render$1 = 0;
                  if (it[0] < box[2] && box[0] < it[2] && it[1] < box[3] && box[1] < it[3]) {
                     var82 = true;
                     break;
                  }
               }
            }

            if (!var82) {
               placed.add(box);
               pose.pushPose();
               pose.translate(rx, ry, 0.0);
               pose.scale(textScale, textScale, 1.0F);
               g.drawString(font, text, -font.width(text) / 2, -4, -855310, true);
               pose.popPose();
            }
         }
      }

      if (v.hasTurret()) {
         g.fill(0, -20, 1, -16, -3484965);
      }

      pose.popPose();
      double speed = RangesKt.coerceAtLeast(Mth.lerp(partial, v.getAbsoluteSpeedO(), v.getAbsoluteSpeed()) * 72.0, 0.0);
      g.drawString(font, "SPD  " + (int)speed + " km/h", 12, auxiliaryY(height, 0), -855310, true);
   }
}
