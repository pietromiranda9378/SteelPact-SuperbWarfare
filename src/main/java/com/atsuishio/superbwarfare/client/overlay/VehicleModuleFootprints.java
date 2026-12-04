package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudKind;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleModuleHudMarker;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public final class VehicleModuleFootprints {
   @NotNull
   public static final VehicleModuleFootprints INSTANCE = new VehicleModuleFootprints();
   private static final int SUB = 2;

   private VehicleModuleFootprints() {
   }

   public final boolean hasFootprint(@NotNull VehicleModuleHudMarker marker) {
      Intrinsics.checkNotNullParameter(marker, "marker");
      var $this$any$iv = marker.getFootprints();
      int $i$f$any = 0;
      boolean var20;
      if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
         var20 = false;
      } else {
         Iterator var4 = $this$any$iv.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var20 = false;
               break;
            }

            label47: {
               Object element$iv = var4.next();
               double[] it = (double[])element$iv;
               int $i$a$-any-VehicleModuleFootprints$hasFootprint$1 = 0;
               if (it.length >= 6) {
                  double[] $this$all$iv = it;
                  int $i$f$all = 0;
                  int var10 = 0;
                  int var11 = it.length;

                  while (true) {
                     if (var10 >= var11) {
                        var20 = true;
                        break;
                     }

                     double element$ivx = $this$all$iv[var10];
                     int $i$a$-all-VehicleModuleFootprints$hasFootprint$1$1 = 0;
                     if (Double.isInfinite(element$ivx) || Double.isNaN(element$ivx)) {
                        var20 = false;
                        break;
                     }

                     var10++;
                  }

                  if (var20) {
                     var20 = true;
                     break label47;
                  }
               }

               var20 = false;
            }

            if (var20) {
               var20 = true;
               break;
            }
         }
      }

      return var20;
   }

   public final double area(@NotNull VehicleModuleHudMarker marker, @NotNull VehicleHullRaster.Image hull) {
      Intrinsics.checkNotNullParameter(marker, "marker");
      Intrinsics.checkNotNullParameter(hull, "hull");
      Iterable var3 = marker.getFootprints();
      double var4 = 0.0;

      for (Object var7 : var3) {
         double[] flat = (double[])var7;
         int $i$a$-sumOfDouble-VehicleModuleFootprints$area$1 = 0;
         double[] p = INSTANCE.project(flat, hull);
         double a = 0.0;
         int var13 = p.length + -1;
         int i = 0;
         int var15 = ProgressionUtilKt.getProgressionLastElement(0, var13, 2);
         if (i <= var15) {
            while (true) {
               int j = (i + 2) % p.length;
               a += p[i] * p[j + 1] - p[j] * p[i + 1];
               if (i == var15) {
                  break;
               }

               i += 2;
            }
         }

         double var19 = Math.abs(a) / 2;
         var4 += var19;
      }

      return var4;
   }

   @NotNull
   public final double[] project(@NotNull double[] flat, @NotNull VehicleHullRaster.Image hull) {
      Intrinsics.checkNotNullParameter(flat, "flat");
      Intrinsics.checkNotNullParameter(hull, "hull");
      int var3 = 0;
      int var4 = flat.length;

      double[] var5;
      for (var5 = new double[var4]; var3 < var4; var3++) {
         var5[var3] = var3 % 2 == 0 ? hull.hudX(flat[var3]) : hull.hudY(flat[var3]);
      }

      return var5;
   }

   @NotNull
   public final Pair<Double, Double> centre(@NotNull VehicleModuleHudMarker marker, @NotNull VehicleHullRaster.Image hull) {
      Intrinsics.checkNotNullParameter(marker, "marker");
      Intrinsics.checkNotNullParameter(hull, "hull");
      double sx = 0.0;
      double sy = 0.0;
      int n = 0;

      for (double[] flat : marker.getFootprints()) {
         double[] p = this.project(flat, hull);
         int var11 = p.length + -1;
         int i = 0;
         int var13 = ProgressionUtilKt.getProgressionLastElement(0, var11, 2);
         if (i <= var13) {
            while (true) {
               sx += p[i];
               sy += p[i + 1];
               n++;
               if (i == var13) {
                  break;
               }

               i += 2;
            }
         }
      }

      return n == 0 ? TuplesKt.to(hull.hudX(marker.getModelX()), hull.hudY(marker.getModelZ())) : TuplesKt.to(sx / n, sy / n);
   }

   public final void draw(
      @NotNull GuiGraphics g, @NotNull VehicleModuleHudMarker marker, @NotNull VehicleHullRaster.Image hull, int fill, int outline, boolean destroyed
   ) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(marker, "marker");
      Intrinsics.checkNotNullParameter(hull, "hull");
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.scale(0.5F, 0.5F, 1.0F);

      for (double[] flat : marker.getFootprints()) {
         if (flat.length >= 6) {
            double[] $this$all$iv = flat;
            int $i$f$all = 0;
            int var12 = 0;
            int var13 = flat.length;

            boolean var10000;
            while (true) {
               if (var12 >= var13) {
                  var10000 = true;
                  break;
               }

               double element$iv = $this$all$iv[var12];
               int $i$a$-all-VehicleModuleFootprints$draw$1 = 0;
               if (Double.isInfinite(element$iv) || Double.isNaN(element$iv)) {
                  var10000 = false;
                  break;
               }

               var12++;
            }

            if (var10000) {
               $this$all$iv = this.project(flat, hull);
               $i$f$all = 0;

               for (int var24 = $this$all$iv.length; $i$f$all < var24; $i$f$all++) {
                  $this$all$iv[$i$f$all] *= 2.0;
               }

               this.scanFill(g, $this$all$iv, outline & 16777215 | -536870912);
               double[] inset = this.inset($this$all$iv, 1.0);
               if (inset != null) {
                  this.scanFill(g, inset, destroyed ? -536344052 : fill & 16777215 | -1879048192);
               }
            }
         }
      }

      pose.popPose();
   }

   @NotNull
   public final String label(@NotNull VehicleModuleHudMarker marker) {
      Intrinsics.checkNotNullParameter(marker, "marker");
      String var10000 = marker.getId().toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
      String id = var10000;
      switch (marker.getKind()) {
         case ENGINE:
            var10000 = "ENG";
            break;
         case AMMO:
            var10000 = "AMMO";
            break;
         case WEAPON:
            var10000 = "GUN";
            break;
         case TRACK:
            var10000 = StringsKt.startsWith$default(id, "left", false, 2, null)
               ? "L TRK"
               : (StringsKt.startsWith$default(id, "right", false, 2, null) ? "R TRK" : "TRK");
            break;
         case WHEEL:
            var10000 = "WHL";
            break;
         case MODULE:
            if (StringsKt.contains$default(id, "fuel", false, 2, null)) {
               var10000 = "FUEL";
            } else if (StringsKt.contains$default(id, "optic", false, 2, null) || StringsKt.contains$default(id, "sight", false, 2, null)) {
               var10000 = "OPT";
            } else if (StringsKt.contains$default(id, "radio", false, 2, null)) {
               var10000 = "RAD";
            } else if (StringsKt.contains$default(id, "crew", false, 2, null)
               || StringsKt.contains$default(id, "driver", false, 2, null)
               || StringsKt.contains$default(id, "gunner", false, 2, null)
               || StringsKt.contains$default(id, "commander", false, 2, null)) {
               var10000 = "CREW";
            } else if (StringsKt.contains$default(id, "trans", false, 2, null) || StringsKt.contains$default(id, "gearbox", false, 2, null)) {
               var10000 = "TRANS";
            } else if (StringsKt.contains$default(id, "turret", false, 2, null) || StringsKt.contains$default(id, "drive", false, 2, null)) {
               var10000 = "TUR";
            } else if (StringsKt.contains$default(id, "rotor", false, 2, null)) {
               var10000 = "ROTOR";
            } else {
               String $this$filter$iv = StringsKt.substringBefore$default(id, ':', null, 2, null);
               int $i$f$filter = 0;
               CharSequence $this$filterTo$iv$iv = $this$filter$iv;
               var destination$iv$iv = new StringBuilder();
               int $i$f$filterTo = 0;
               int index$iv$iv = 0;

               for (int var9 = $this$filterTo$iv$iv.length(); index$iv$iv < var9; index$iv$iv++) {
                  char element$iv$iv = $this$filterTo$iv$iv.charAt(index$iv$iv);
                  int $i$a$-filter-VehicleModuleFootprints$label$1 = 0;
                  if (Character.isLetter(element$iv$iv)) {
                     destination$iv$iv.append(element$iv$iv);
                  }
               }

               String var14 = ((StringBuilder)destination$iv$iv).toString();
               Intrinsics.checkNotNullExpressionValue(var14, "toString(...)");
               var10000 = StringsKt.take(var14, 4).toUpperCase(Locale.ROOT);
               Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return var10000;
   }

   private final double[] inset(double[] p, double by) {
      double cx = 0.0;
      double cy = 0.0;
      int n = p.length / 2;

      for (int i = 0; i < n; i++) {
         cx += p[2 * i];
         cy += p[2 * i + 1];
      }

      cx /= n;
      cy /= n;
      double extent = 0.0;

      for (int i = 0; i < n; i++) {
         extent = Math.max(extent, Math.max(Math.abs(p[2 * i] - cx), Math.abs(p[2 * i + 1] - cy)));
      }

      if (extent <= by * 1.5) {
         return null;
      } else {
         double k = (extent - by) / extent;
         int var13 = 0;
         int var14 = p.length;

         double[] var15;
         for (var15 = new double[var14]; var13 < var14; var13++) {
            var15[var13] = var13 % 2 == 0 ? cx + (p[var13] - cx) * k : cy + (p[var13] - cy) * k;
         }

         return var15;
      }
   }

   private final void scanFill(GuiGraphics g, double[] p, int color) {
      int n = p.length / 2;
      double y0 = Double.POSITIVE_INFINITY;
      double y1 = Double.NEGATIVE_INFINITY;

      for (int i = 0; i < n; i++) {
         y0 = Math.min(y0, p[2 * i + 1]);
         y1 = Math.max(y1, p[2 * i + 1]);
      }

      if (!(y1 - y0 > 400.0)) {
         double[] xs = new double[n];
         int y = (int)Math.floor(y0);
         int last = (int)Math.ceil(y1);
         if (last <= y) {
            double lo = Double.POSITIVE_INFINITY;
            double hi = Double.NEGATIVE_INFINITY;

            for (int i = 0; i < n; i++) {
               lo = Math.min(lo, p[2 * i]);
               hi = Math.max(hi, p[2 * i]);
            }

            g.fill(MathKt.roundToInt(lo), y, Math.max(MathKt.roundToInt(hi), MathKt.roundToInt(lo) + 1), y + 1, color);
         } else {
            while (y < last) {
               double yc = y + 0.5;
               int count = 0;

               for (int i = 0; i < n; i++) {
                  double ax = p[2 * i];
                  double ay = p[2 * i + 1];
                  double bx = p[(2 * i + 2) % p.length];
                  double by = p[(2 * i + 3) % p.length];
                  if (ay <= yc && by > yc || by <= yc && ay > yc) {
                     xs[count++] = ax + (yc - ay) / (by - ay) * (bx - ax);
                  }
               }

               ArraysKt.sort(xs, 0, count);

               for (int k = 0; k + 1 < count; k += 2) {
                  int a = MathKt.roundToInt(xs[k]);
                  int b = MathKt.roundToInt(xs[k + 1]);
                  g.fill(a, y, Math.max(b, a + 1), y + 1, color);
               }

               y++;
            }
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleModuleHudKind.values().length];

         try {
            var0[VehicleModuleHudKind.ENGINE.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleModuleHudKind.AMMO.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleModuleHudKind.WEAPON.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleModuleHudKind.TRACK.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleModuleHudKind.WHEEL.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleModuleHudKind.MODULE.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
