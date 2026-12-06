package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackBeltPath {
   @NotNull
   public static final TrackBeltPath.Companion Companion = new TrackBeltPath.Companion(null);
   @NotNull
   private final float[] segZ0;
   @NotNull
   private final float[] segY0;
   @NotNull
   private final float[] segZ1;
   @NotNull
   private final float[] segY1;
   @NotNull
   private final float[] start;
   private final float length;
   @NotNull
   private final int[] touched;
   private static final float ARC_STEP = 0.08726647F;

   private TrackBeltPath(float[] segZ0, float[] segY0, float[] segZ1, float[] segY1, float[] start, float length, int[] touched) {
      this.segZ0 = segZ0;
      this.segY0 = segY0;
      this.segZ1 = segZ1;
      this.segY1 = segY1;
      this.start = start;
      this.length = length;
      this.touched = touched;
   }

   public final float getLength() {
      return this.length;
   }

   @NotNull
   public final int[] getTouched() {
      return this.touched;
   }

   public final int getSegments() {
      return this.segZ0.length;
   }

   public final void pointInto(float distance, @NotNull float[] out, int offset) {
      Intrinsics.checkNotNullParameter(out, "out");
      float d = distance % this.length;
      if (d < 0.0F) {
         d += this.length;
      }

      int low = 0;
      int high = this.segZ0.length - 1;

      while (low < high) {
         int mid = low + high + 1 >>> 1;
         if (this.start[mid] <= d) {
            low = mid;
         } else {
            high = mid - 1;
         }
      }

      float segLength = (low + 1 < this.start.length ? this.start[low + 1] : this.length) - this.start[low];
      float t = segLength > 1.0E-6F ? RangesKt.coerceIn((d - this.start[low]) / segLength, 0.0F, 1.0F) : 0.0F;
      out[offset] = this.segZ0[low] + (this.segZ1[low] - this.segZ0[low]) * t;
      out[offset + 1] = this.segY0[low] + (this.segY1[low] - this.segY0[low]) * t;
   }

   @JvmStatic
   @Nullable
   public static final TrackBeltPath fromWheels(@NotNull float[] z, @NotNull float[] y, @NotNull float[] radii, boolean ordered) {
      return Companion.fromWheels(z, y, radii, ordered);
   }

   // $VF: synthetic method
   public TrackBeltPath(
      float[] segZ0, float[] segY0, float[] segZ1, float[] segY1, float[] start, float length, int[] touched, DefaultConstructorMarker $constructor_marker
   ) {
      this(segZ0, segY0, segZ1, segY1, start, length, touched);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final TrackBeltPath fromWheels(@NotNull float[] z, @NotNull float[] y, @NotNull float[] radii, boolean ordered) {
         Intrinsics.checkNotNullParameter(z, "z");
         Intrinsics.checkNotNullParameter(y, "y");
         Intrinsics.checkNotNullParameter(radii, "radii");
         int n = z.length;
         if (y.length != n || radii.length != n) {
            String var18 = "Failed requirement.";
            throw new IllegalArgumentException(var18.toString());
         } else {
            Iterable $this$filter$iv = (Iterable)RangesKt.until(0, n);
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               boolean var10000;
               label66: {
                  int it = ((Number)element$iv$iv).intValue();
                  int $i$a$_filter_TrackBeltPath$Companion$fromWheels$usable$1 = 0;
                  float var16 = z[it];
                  if (!Float.isInfinite(var16) && !Float.isNaN(var16)) {
                     var16 = y[it];
                     if (!Float.isInfinite(var16) && !Float.isNaN(var16)) {
                        var16 = radii[it];
                        if (!Float.isInfinite(var16) && !Float.isNaN(var16) && radii[it] > 0.0F) {
                           var10000 = true;
                           break label66;
                        }
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            List usable = (List)destination$iv$iv;
            if (usable.size() < 2) {
               return null;
            } else {
               List loop = ordered ? this.orientClockwise(usable, z, y) : this.hull(usable, z, y, radii);
               return loop.size() < 2 ? null : this.build(loop, z, y, radii);
            }
         }
      }

      private final List<Integer> orientClockwise(List<Integer> order, float[] z, float[] y) {
         double area = 0.0;
         int k = 0;

         for (int var7 = order.size(); k < var7; k++) {
            int a = ((Number)order.get(k)).intValue();
            int b = ((Number)order.get((k + 1) % order.size())).intValue();
            area += (double)(z[b] - z[a]) * (y[b] + y[a]);
         }

         return area >= 0.0 ? order : CollectionsKt.reversed(order);
      }

      private final List<Integer> hull(List<Integer> ids, float[] z, float[] y, float[] r) {
         int samples = 72;
         ArrayList points = new ArrayList(ids.size() * samples);
         Iterator lower = ids.iterator();

         while (lower.hasNext()) {
            int i = ((Number)lower.next()).intValue();

            for (int k = 0; k < samples; k++) {
               double a = (Math.PI * 2) * k / samples;
               points.add(new Triple(z[i] + r[i] * Math.cos(a), y[i] + r[i] * Math.sin(a), i));
            }
         }

         CollectionsKt.<Triple<Double, Double, Integer>>sortWith(
            points,
            (a, b) -> {
               int c = Double.compare(((Number)a.getFirst()).doubleValue(), ((Number)b.getFirst()).doubleValue());
               return c != 0 ? c : Double.compare(((Number)a.getSecond()).doubleValue(), ((Number)b.getSecond()).doubleValue());
            }
         );
         ArrayList lowerx = new ArrayList();
         Iterator var44 = points.iterator();
         Intrinsics.checkNotNullExpressionValue(var44, "iterator(...)");
         Iterator var25 = var44;

         while (var25.hasNext()) {
            Triple p = (Triple)var25.next();
            Intrinsics.checkNotNullExpressionValue(p, "next(...)");

            while (lowerx.size() >= 2) {
               Triple var47 = (Triple)lowerx.get(lowerx.size() - 2);
               Intrinsics.checkNotNullExpressionValue(var47, "get(...)");
               Object var10001 = lowerx.get(lowerx.size() - 1);
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               if (!(hull$cross(var47, (Triple<Double, Double, Integer>)var10001, p) <= 0.0)) {
                  break;
               }

               lowerx.remove(lowerx.size() - 1);
            }

            lowerx.add(p);
         }

         ArrayList upper = new ArrayList();

         for (Object _pObj : CollectionsKt.asReversedMutable(points)) {
            Triple p = (Triple)_pObj;
            while (upper.size() >= 2) {
               Triple var49 = (Triple)upper.get(upper.size() - 2);
               Intrinsics.checkNotNullExpressionValue(var49, "get(...)");
               Object var51 = upper.get(upper.size() - 1);
               Intrinsics.checkNotNullExpressionValue(var51, "get(...)");
               if (!(hull$cross(var49, (Triple<Double, Double, Integer>)var51, p) <= 0.0)) {
                  break;
               }

               upper.remove(upper.size() - 1);
            }

            upper.add(p);
         }

         List ccw = CollectionsKt.plus(CollectionsKt.dropLast(lowerx, 1), CollectionsKt.dropLast(upper, 1));
         ArrayList order = new ArrayList();

         for (Object _pObj : CollectionsKt.asReversed(ccw)) {
            Triple p = (Triple)_pObj;
            if (order.isEmpty() || ((Number)CollectionsKt.last(order)).intValue() != ((Number)p.getThird()).intValue()) {
               order.add(p.getThird());
            }
         }

         while (order.size() > 1 && ((Number)CollectionsKt.first(order)).intValue() == ((Number)CollectionsKt.last(order)).intValue()) {
            order.remove(order.size() - 1);
         }

         HashSet seen = new HashSet();
         Iterable $this$filter$iv = order;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            int it = ((Number)element$iv$iv).intValue();
            int $i$a$_filter_TrackBeltPath$Companion$hull$unique$1 = 0;
            if (seen.add(it)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List unique = (List)destination$iv$iv;
         Iterable $this$minByOrNull$iv = (Iterable)CollectionsKt.getIndices(unique);
         int $i$f$minByOrNull = 0;
         Iterator iterator$iv = $this$minByOrNull$iv.iterator();
         Integer _frontIdx;
         if (!iterator$iv.hasNext()) {
            _frontIdx = null;
         } else {
            Object minElem$iv = iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               _frontIdx = (Integer)minElem$iv;
            } else {
               int it = ((Number)minElem$iv).intValue();
               int $i$a$_minByOrNull_TrackBeltPath$Companion$hull$front$1 = 0;
               float minValue$iv = z[((Number)unique.get(it)).intValue()];

               do {
                  Object e$iv = iterator$iv.next();
                  int itx = ((Number)e$iv).intValue();
                  int $i$a$_minByOrNull_TrackBeltPath$Companion$hull$front$1x = 0;
                  float v$iv = z[((Number)unique.get(itx)).intValue()];
                  if (Float.compare(minValue$iv, v$iv) > 0) {
                     minElem$iv = e$iv;
                     minValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               _frontIdx = (Integer)minElem$iv;
            }
         }

         int front = _frontIdx != null ? _frontIdx : 0;
         return CollectionsKt.plus(CollectionsKt.drop(unique, front), CollectionsKt.take(unique, front));
      }

      private final TrackBeltPath build(List<Integer> loop, float[] z, float[] y, float[] r) {
         int m = loop.size();
         float[] tz0 = new float[m];
         float[] ty0 = new float[m];
         float[] tz1 = new float[m];
         float[] ty1 = new float[m];

         for (int k = 0; k < m; k++) {
            int a = ((Number)loop.get(k)).intValue();
            int b = ((Number)loop.get((k + 1) % m)).intValue();
            float dz = z[b] - z[a];
            float dy = y[b] - y[a];
            float dist = (float)Math.hypot(dz, dy);
            if (dist < 1.0E-4F) {
               return null;
            }

            float base = (float)Math.atan2(dy, dz);
            float off = (float)Math.asin(RangesKt.coerceIn((r[b] - r[a]) / dist, -1.0F, 1.0F));
            float normal = base + off + (float) (Math.PI / 2);
            tz0[k] = z[a] + (float)Math.cos(normal) * r[a];
            ty0[k] = y[a] + (float)Math.sin(normal) * r[a];
            tz1[k] = z[b] + (float)Math.cos(normal) * r[b];
            ty1[k] = y[b] + (float)Math.sin(normal) * r[b];
         }

         ArrayList pz = new ArrayList();
         ArrayList py = new ArrayList();

         for (int k = 0; k < m; k++) {
            build$add(pz, py, tz0[k], ty0[k]);
            build$add(pz, py, tz1[k], ty1[k]);
            int w = ((Number)loop.get((k + 1) % m)).intValue();
            float from = (float)Math.atan2(ty1[k] - y[w], tz1[k] - z[w]);
            int next = (k + 1) % m;
            float to = (float)Math.atan2(ty0[next] - y[w], tz0[next] - z[w]);
            float sweep = to - from;

            while (sweep > 0.0F) {
               sweep -= (float) (Math.PI * 2);
            }

            while (sweep <= (float) (-Math.PI * 2)) {
               sweep += (float) (Math.PI * 2);
            }

            int steps = Math.max(1, (int)((float)Math.ceil(Math.abs(sweep) / 0.08726647F)));

            for (int s = 1; s < steps; s++) {
               float angle = from + sweep * s / steps;
               build$add(pz, py, z[w] + (float)Math.cos(angle) * r[w], y[w] + (float)Math.sin(angle) * r[w]);
            }
         }

         if (pz.size() >= 2
            && (float)Math.hypot(
                  ((Number)CollectionsKt.first(pz)).floatValue() - ((Number)CollectionsKt.last(pz)).floatValue(),
                  ((Number)CollectionsKt.first(py)).floatValue() - ((Number)CollectionsKt.last(py)).floatValue()
               )
               < 1.0E-4F) {
            pz.remove(pz.size() - 1);
            py.remove(py.size() - 1);
         }

         int count = pz.size();
         if (count < 3) {
            return null;
         } else {
            float[] z0 = new float[count];
            float[] y0 = new float[count];
            float[] z1 = new float[count];
            float[] y1 = new float[count];
            float[] start = new float[count];
            float total = 0.0F;

            for (int i = 0; i < count; i++) {
               int j = (i + 1) % count;
               Object var10002 = pz.get(i);
               Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
               z0[i] = ((Number)var10002).floatValue();
               var10002 = py.get(i);
               Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
               y0[i] = ((Number)var10002).floatValue();
               var10002 = pz.get(j);
               Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
               z1[i] = ((Number)var10002).floatValue();
               var10002 = py.get(j);
               Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
               y1[i] = ((Number)var10002).floatValue();
               start[i] = total;
               total += (float)Math.hypot(z1[i] - z0[i], y1[i] - y0[i]);
            }

            return !(total > 0.001F) ? null : new TrackBeltPath(z0, y0, z1, y1, start, total, CollectionsKt.toIntArray(loop), null);
         }
      }

      private static final double hull$cross(Triple<Double, Double, Integer> o, Triple<Double, Double, Integer> a, Triple<Double, Double, Integer> b) {
         return (((Number)a.getFirst()).doubleValue() - ((Number)o.getFirst()).doubleValue())
               * (((Number)b.getSecond()).doubleValue() - ((Number)o.getSecond()).doubleValue())
            - (((Number)a.getSecond()).doubleValue() - ((Number)o.getSecond()).doubleValue())
               * (((Number)b.getFirst()).doubleValue() - ((Number)o.getFirst()).doubleValue());
      }

      private static final void build$add(ArrayList<Float> pz, ArrayList<Float> py, float zv, float yv) {
         if (pz.isEmpty()
            || !((float)Math.hypot(zv - ((Number)CollectionsKt.last(pz)).floatValue(), yv - ((Number)CollectionsKt.last(py)).floatValue()) < 1.0E-4F)) {
            pz.add(zv);
            py.add(yv);
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
