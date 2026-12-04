package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftMountSweep {
   @NotNull
   public static final AircraftMountSweep.Companion Companion = new AircraftMountSweep.Companion(null);
   @NotNull
   private final Vec3 pivot;
   @NotNull
   private final Vec3 axis;
   private final double maxDegrees;
   @NotNull
   private final List<Pair<Double, Double>> points;
   @Nullable
   private final Vec3 swivelPivot;

   @JvmOverloads
   public AircraftMountSweep(@NotNull Vec3 pivot, @NotNull Vec3 axis, double maxDegrees, @NotNull List<Pair<Double, Double>> points, @Nullable Vec3 swivelPivot) {
      super();
      Intrinsics.checkNotNullParameter(pivot, "pivot");
      Intrinsics.checkNotNullParameter(axis, "axis");
      Intrinsics.checkNotNullParameter(points, "points");
      this.pivot = pivot;
      this.axis = axis;
      this.maxDegrees = maxDegrees;
      this.points = points;
      this.swivelPivot = swivelPivot;
   }

   // $VF: synthetic method
   public AircraftMountSweep(Vec3 var1, Vec3 var2, double var3, List var5, Vec3 var6, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, var3, var5, ((var7 & 16) != 0 ? (null) : var6));
   }

   @NotNull
   public final Vec3 getPivot() {
      return this.pivot;
   }

   @NotNull
   public final Vec3 getAxis() {
      return this.axis;
   }

   public final double getMaxDegrees() {
      return this.maxDegrees;
   }

   @NotNull
   public final List<Pair<Double, Double>> getPoints() {
      return this.points;
   }

   @Nullable
   public final Vec3 getSwivelPivot() {
      return this.swivelPivot;
   }

   @NotNull
   public final Vec3 positionAtFraction(@NotNull Vec3 point, double fraction) {
      Intrinsics.checkNotNullParameter(point, "point");
      double f = !Double.isInfinite(fraction) && !Double.isNaN(fraction) ? RangesKt.coerceIn(fraction, 0.0, 1.0) : 0.0;
      if (f == 0.0) {
         return point;
      } else {
         Quaterniond q = new Quaterniond().rotationAxis(Math.toRadians(this.maxDegrees * f), this.axis.x, this.axis.y, this.axis.z);
         if (this.swivelPivot != null) {
            Vec3 offset = this.swivelPivot.subtract(this.pivot);
            Vector3d rotated = q.transform(new Vector3d(offset.x, offset.y, offset.z));
            Vec3 var11 = point.add(rotated.x - offset.x, rotated.y - offset.y, rotated.z - offset.z);
            Intrinsics.checkNotNullExpressionValue(var11, "add(...)");
            return var11;
         } else {
            Vec3 offset = point.subtract(this.pivot);
            Vector3d rotated = q.transform(new Vector3d(offset.x, offset.y, offset.z));
            Vec3 var10000 = this.pivot.add(rotated.x, rotated.y, rotated.z);
            Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
            return var10000;
         }
      }
   }

   @NotNull
   public final Vec3 position(@NotNull Vec3 point, double speed) {
      Intrinsics.checkNotNullParameter(point, "point");
      return this.positionAtFraction(point, this.fraction(speed));
   }

   public final double fraction(double speed) {
      if (!Double.isInfinite(speed) && !Double.isNaN(speed) && !(speed <= 0.0)) {
         int i = 1;

         for (int var4 = this.points.size(); i < var4; i++) {
            if (speed < ((Number)this.points.get(i).getFirst()).doubleValue()) {
               Pair a = this.points.get(i - 1);
               Pair b = this.points.get(i);
               return ((Number)a.getSecond()).doubleValue()
                  + (((Number)b.getSecond()).doubleValue() - ((Number)a.getSecond()).doubleValue())
                     * (speed - ((Number)a.getFirst()).doubleValue())
                     / (((Number)b.getFirst()).doubleValue() - ((Number)a.getFirst()).doubleValue());
            }
         }

         return 1.0;
      } else {
         return 0.0;
      }
   }

   @NotNull
   public final Vec3 component1() {
      return this.pivot;
   }

   @NotNull
   public final Vec3 component2() {
      return this.axis;
   }

   public final double component3() {
      return this.maxDegrees;
   }

   @NotNull
   public final List<Pair<Double, Double>> component4() {
      return this.points;
   }

   @Nullable
   public final Vec3 component5() {
      return this.swivelPivot;
   }

   @NotNull
   public final AircraftMountSweep copy(
      @NotNull Vec3 pivot, @NotNull Vec3 axis, double maxDegrees, @NotNull List<Pair<Double, Double>> points, @Nullable Vec3 swivelPivot
   ) {
      Intrinsics.checkNotNullParameter(pivot, "pivot");
      Intrinsics.checkNotNullParameter(axis, "axis");
      Intrinsics.checkNotNullParameter(points, "points");
      return new AircraftMountSweep(pivot, axis, maxDegrees, points, swivelPivot);
   }

   // $VF: synthetic method
   public static AircraftMountSweep copy$default(AircraftMountSweep var0, Vec3 var1, Vec3 var2, double var3, List var5, Vec3 var6, int var7, Object var8) {
      if ((var7 & 1) != 0) {
         var1 = var0.pivot;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.axis;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.maxDegrees;
      }

      if ((var7 & 8) != 0) {
         var5 = var0.points;
      }

      if ((var7 & 16) != 0) {
         var6 = var0.swivelPivot;
      }

      return var0.copy(var1, var2, var3, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftMountSweep(pivot="
         + this.pivot
         + ", axis="
         + this.axis
         + ", maxDegrees="
         + this.maxDegrees
         + ", points="
         + this.points
         + ", swivelPivot="
         + this.swivelPivot
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.pivot.hashCode();
      result = result * 31 + this.axis.hashCode();
      result = result * 31 + Double.hashCode(this.maxDegrees);
      result = result * 31 + this.points.hashCode();
      return result * 31 + (this.swivelPivot == null ? 0 : this.swivelPivot.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftMountSweep var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.pivot, var2.pivot)) {
         return false;
      } else if (!Intrinsics.areEqual(this.axis, var2.axis)) {
         return false;
      } else if (Double.compare(this.maxDegrees, var2.maxDegrees) != 0) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.points, var2.points) ? false : Intrinsics.areEqual(this.swivelPivot, var2.swivelPivot);
      }
   }

   @JvmOverloads
   public AircraftMountSweep(@NotNull Vec3 pivot, @NotNull Vec3 axis, double maxDegrees, @NotNull List<Pair<Double, Double>> points) {
      this(pivot, axis, maxDegrees, points, null, 16, null);
      Intrinsics.checkNotNullParameter(pivot, "pivot");
      Intrinsics.checkNotNullParameter(axis, "axis");
      Intrinsics.checkNotNullParameter(points, "points");
   }

   @JvmStatic
   @NotNull
   public static final Vec3 positionAtFraction(@NotNull JsonObject mount, int index, @NotNull Vec3 point, double fraction) {
      return Companion.positionAtFraction(mount, index, point, fraction);
   }

   @JvmStatic
   @NotNull
   public static final Vec3 position(@NotNull JsonObject mount, int index, @NotNull Vec3 point, double speed) {
      return Companion.position(mount, index, point, speed);
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final List<AircraftMountSweep> decode(@NotNull JsonObject mount, int positions) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         JsonArray var10000 = mount.getAsJsonArray("SweepFrames");
         if (var10000 == null) {
            return CollectionsKt.emptyList();
         } else {
            JsonArray frames = var10000;
            JsonElement var64 = mount.get("Internal");
            if ((var64 != null ? var64.getAsBoolean() : false) || frames.size() != positions) {
               String var44 = "Failed requirement.";
               throw new IllegalArgumentException(var44.toString());
            } else {
               Iterable $this$map$iv = (Iterable)frames;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  boolean var67 = false;
                  JsonElement entry = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftMountSweep$Companion$decode$1 = 0;
                  JsonObject frame = entry.getAsJsonObject();
                  Vec3 var65 = AircraftArmamentRegistry.INSTANCE.vector(frame.get("Pivot"));
                  if (var65 == null) {
                     String var45 = "Required value was null.";
                     throw new IllegalArgumentException(var45.toString());
                  }

                  Vec3 pivot = var65;
                  if (!(pivot.length() <= 128.0)) {
                     String var14 = "Failed requirement.";
                     throw new IllegalArgumentException(var14.toString());
                  }

                  Vec3 var66 = AircraftArmamentRegistry.INSTANCE.vector(frame.get("Axis"));
                  if (var66 == null) {
                     String var46 = "Required value was null.";
                     throw new IllegalArgumentException(var46.toString());
                  }

                  Vec3 axis = var66;
                  double angle = axis.lengthSqr();
                  if (0.999 <= angle ? !(angle <= 1.001) : true) {
                     String var16 = "Failed requirement.";
                     throw new IllegalArgumentException(var16.toString());
                  }

                  label223: {
                     angle = frame.get("MaxDegrees").getAsDouble();
                     if (!Double.isInfinite(angle) && !Double.isNaN(angle)) {
                        double var20 = Math.abs(angle);
                        if (0.001 <= var20 ? var20 <= 90.0 : false) {
                           var67 = true;
                           break label223;
                        }
                     }

                     var67 = false;
                  }

                  if (!var67) {
                     String var49 = "Failed requirement.";
                     throw new IllegalArgumentException(var49.toString());
                  }

                  JsonArray raw = frame.getAsJsonArray("Points");
                  int points = raw.size();
                  if (2 <= points ? points >= 17 : true) {
                     String var52 = "Failed requirement.";
                     throw new IllegalArgumentException(var52.toString());
                  }

                  Intrinsics.checkNotNull(raw);
                  Iterable $this$map$ivx = (Iterable)raw;
                  int $i$f$mapx = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                  int $i$f$mapTox = 0;

                  for (Object item$iv$ivx : $this$map$ivx) {
                     JsonElement b = (JsonElement)item$iv$ivx;
                     int $i$a$_map_AircraftMountSweep$Companion$decode$1$points$1 = 0;
                     JsonArray point = b.getAsJsonArray();
                     if (point.size() != 2) {
                        String var35 = "Failed requirement.";
                        throw new IllegalArgumentException(var35.toString());
                     }

                     double speed = point.get(0).getAsDouble();
                     double fraction = point.get(1).getAsDouble();
                     if (Double.isInfinite(speed)
                        || Double.isNaN(speed)
                        || (0.0 <= speed ? !(speed <= 100000.0) : true)
                        || Double.isInfinite(fraction)
                        || Double.isNaN(fraction)
                        || (0.0 <= fraction ? !(fraction <= 1.0) : true)) {
                        String var42 = "Failed requirement.";
                        throw new IllegalArgumentException(var42.toString());
                     }

                     destination$iv$ivx.add(TuplesKt.to(speed, fraction));
                  }

                  List pointsx = (List)destination$iv$ivx;
                  if (!Intrinsics.areEqual(CollectionsKt.first(pointsx), TuplesKt.to(0.0, 0.0))
                     || ((Number)((Pair)CollectionsKt.last(pointsx)).getSecond()).doubleValue() != 1.0) {
                     String var56 = "Failed requirement.";
                     throw new IllegalArgumentException(var56.toString());
                  }

                  $this$map$ivx = CollectionsKt.zipWithNext(pointsx);
                  $i$f$mapx = 0;
                  boolean var68;
                  if ($this$map$ivx instanceof Collection && ((Collection)$this$map$ivx).isEmpty()) {
                     var68 = true;
                  } else {
                     Iterator $this$mapTo$iv$iv = $this$map$ivx.iterator();

                     while (true) {
                        if (!$this$mapTo$iv$iv.hasNext()) {
                           var68 = true;
                           break;
                        }

                        destination$iv$ivx = (Collection)$this$mapTo$iv$iv.next();
                        Pair var60 = (Pair)destination$iv$ivx;
                        int $i$a$_all_AircraftMountSweep$Companion$decode$1$1 = 0;
                        Pair a = (Pair)var60.component1();
                        Pair bx = (Pair)var60.component2();
                        if (!(((Number)bx.getFirst()).doubleValue() > ((Number)a.getFirst()).doubleValue())
                           || !(((Number)bx.getSecond()).doubleValue() >= ((Number)a.getSecond()).doubleValue())) {
                           var68 = false;
                           break;
                        }
                     }
                  }

                  if (!var68) {
                     String var55 = "Failed requirement.";
                     throw new IllegalArgumentException(var55.toString());
                  }

                  Vec3 var70;
                  if (frame.has("SwivelPivot")) {
                     Vec3 var69 = AircraftArmamentRegistry.INSTANCE.vector(frame.get("SwivelPivot"));
                     if (var69 == null) {
                        String var59 = "Required value was null.";
                        throw new IllegalArgumentException(var59.toString());
                     }

                     Vec3 v = var69;
                     if (!(v.length() <= 128.0)) {
                        String var58 = "Failed requirement.";
                        throw new IllegalArgumentException(var58.toString());
                     }

                     var70 = v;
                  } else {
                     var70 = null;
                  }

                  Vec3 swivelPivot = var70;
                  Vec3 var10003 = axis.normalize();
                  Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
                  destination$iv$iv.add(new AircraftMountSweep(pivot, var10003, angle, pointsx, swivelPivot));
               }

               return (List<AircraftMountSweep>)destination$iv$iv;
            }
         }
      }

      @JvmStatic
      @NotNull
      public final Vec3 positionAtFraction(@NotNull JsonObject mount, int index, @NotNull Vec3 point, double fraction) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(point, "point");
         List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
         AircraftMountSweep var10000 = (AircraftMountSweep)CollectionsKt.getOrNull(this.decode(mount, positions.size()), index);
         if (var10000 == null) {
            return point;
         } else {
            AircraftMountSweep sweep = var10000;
            Vec3 var8 = point.add(sweep.positionAtFraction((Vec3)positions.get(index), fraction).subtract((Vec3)positions.get(index)));
            Intrinsics.checkNotNullExpressionValue(var8, "add(...)");
            return var8;
         }
      }

      @JvmStatic
      @NotNull
      public final Vec3 position(@NotNull JsonObject mount, int index, @NotNull Vec3 point, double speed) {
         Intrinsics.checkNotNullParameter(mount, "mount");
         Intrinsics.checkNotNullParameter(point, "point");
         List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
         AircraftMountSweep var10000 = (AircraftMountSweep)CollectionsKt.getOrNull(this.decode(mount, positions.size()), index);
         if (var10000 == null) {
            return point;
         } else {
            AircraftMountSweep sweep = var10000;
            Vec3 var8 = point.add(sweep.position((Vec3)positions.get(index), speed).subtract((Vec3)positions.get(index)));
            Intrinsics.checkNotNullExpressionValue(var8, "add(...)");
            return var8;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
