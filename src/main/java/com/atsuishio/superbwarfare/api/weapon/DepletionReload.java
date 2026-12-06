package com.atsuishio.superbwarfare.api.weapon;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DepletionReload {
   @NotNull
   public static final DepletionReload INSTANCE = new DepletionReload();
   public static final double TICKS_PER_SECOND = 20.0;

   private DepletionReload() {
   }

   @JvmStatic
   @Nullable
   public static final Double seconds(@NotNull List<? extends List<Double>> knots, int magazine, int fired) {
      Intrinsics.checkNotNullParameter(knots, "knots");
      Iterable $this$filter$iv = knots;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         List it = (List)element$iv$iv;
         int $i$a$_filter_DepletionReload$seconds$pts$1 = 0;
         if (it.size() >= 2) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : $this$filter$iv) {
         List var31 = (List)item$iv$iv;
         int $i$a$_map_DepletionReload$seconds$pts$2 = 0;
         destination$iv$iv.add(TuplesKt.to(var31.get(0), var31.get(1)));
      }

      List<Pair> _ptsInput = (List<Pair>)destination$iv$iv;
      $i$f$filter = 0;
      List pts = CollectionsKt.sortedWith(_ptsInput, java.util.Comparator.comparingDouble(p -> ((Number)p.getFirst()).doubleValue()));
      if (!pts.isEmpty() && magazine > 0) {
         double f = magazine <= 1 ? 1.0 : RangesKt.coerceIn((double)RangesKt.coerceAtLeast(fired - 1, 0) / (magazine - 1), 0.0, 1.0);
         if (f <= ((Number)((Pair)CollectionsKt.first(pts)).getFirst()).doubleValue()) {
            return (Double)((Pair)CollectionsKt.first(pts)).getSecond();
         } else {
            int i = 1;

            for (int var25 = pts.size(); i < var25; i++) {
               Pair var27 = (Pair)pts.get(i - 1);
               double x0 = ((Number)var27.component1()).doubleValue();
               double y0 = ((Number)var27.component2()).doubleValue();
               Pair var13 = (Pair)pts.get(i);
               double x1 = ((Number)var13.component1()).doubleValue();
               double y1 = ((Number)var13.component2()).doubleValue();
               if (f <= x1) {
                  return x1 <= x0 ? y1 : y0 + (y1 - y0) * (f - x0) / (x1 - x0);
               }
            }

            return (Double)((Pair)CollectionsKt.last(pts)).getSecond();
         }
      } else {
         return null;
      }
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Integer ticks(@NotNull GunData data, boolean fullChange) {
      Intrinsics.checkNotNullParameter(data, "data");
      List knots = data.getDefault().getDepletionReload();
      if (knots.isEmpty()) {
         return null;
      } else {
         int magazine = data.get(GunProp.MAGAZINE).intValue();
         int fired = fullChange ? magazine : magazine - RangesKt.coerceIn(data.ammo.get(), 0, magazine);
         Double var10000 = seconds(knots, magazine, fired);
         if (var10000 != null) {
            double s = var10000;
            return RangesKt.coerceAtLeast(MathKt.roundToInt(s * 20.0), 1);
         } else {
            return null;
         }
      }
   }

   // $VF: synthetic method
   public static Integer ticks$default(GunData var0, boolean var1, int var2, Object var3) {
      if ((var2 & 2) != 0) {
         var1 = false;
      }

      return ticks(var0, var1);
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Integer ticks(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return ticks$default(data, false, 2, null);
   }
}
