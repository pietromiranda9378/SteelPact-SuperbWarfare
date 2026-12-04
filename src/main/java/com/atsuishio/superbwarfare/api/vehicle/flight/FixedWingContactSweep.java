package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class FixedWingContactSweep {
   @NotNull
   public static final FixedWingContactSweep INSTANCE = new FixedWingContactSweep();

   private FixedWingContactSweep() {
   }

      private static final class Axis {
      private final double x;
      private final double y;
      private final double z;
      private final double radius;

      public Axis(double x, double y, double z, double radius) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.radius = radius;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getZ() {
         return this.z;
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
         return this.z;
      }

      public final double component4() {
         return this.radius;
      }

      @NotNull
      public final FixedWingContactSweep.Axis copy(double x, double y, double z, double radius) {
         return new FixedWingContactSweep.Axis(x, y, z, radius);
      }

      // $VF: synthetic method
      public static FixedWingContactSweep.Axis copy$default(
         FixedWingContactSweep.Axis var0, double var1, double var3, double var5, double var7, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.y;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.z;
         }

         if ((var9 & 8) != 0) {
            var7 = var0.radius;
         }

         return var0.copy(var1, var3, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Axis(x=" + this.x + ", y=" + this.y + ", z=" + this.z + ", radius=" + this.radius + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         result = result * 31 + Double.hashCode(this.z);
         return result * 31 + Double.hashCode(this.radius);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingContactSweep.Axis var2)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else if (Double.compare(this.y, var2.y) != 0) {
            return false;
         } else {
            return Double.compare(this.z, var2.z) != 0 ? false : Double.compare(this.radius, var2.radius) == 0;
         }
      }
   }

         public static final class Body {
      @NotNull
      private final Vector3d center;
      @NotNull
      private final Vector3d[] basis;
      @NotNull
      private final Vector3d extents;
      @NotNull
      private final List<FixedWingContactSweep.Axis> axes;
      @NotNull
      private final AABB bounds;

      public Body(@NotNull OBB box) {
         Intrinsics.checkNotNullParameter(box, "box");
         super();
         this.center = new Vector3d((Vector3dc)box.center);
         this.basis = box.getAxes();
         this.extents = new Vector3d((Vector3dc)box.extents());
         if (!this.center.isFinite() || !this.extents.isFinite() || !(this.extents.x >= 0.0) || !(this.extents.y >= 0.0) || !(this.extents.z >= 0.0)) {
            String var19 = "Failed requirement.";
            throw new IllegalArgumentException(var19.toString());
         } else {
            Object[] $this$all$iv = this.basis;
            int $i$f$all = 0;
            int x = 0;
            int $i$f$filter = $this$all$iv.length;

            boolean var10000;
            while (true) {
               if (x >= $i$f$filter) {
                  var10000 = true;
                  break;
               }

               Object element$iv = $this$all$iv[x];
               int $i$a$_all_FixedWingContactSweep$Body$1 = 0;
               if (!element$iv.isFinite() || !(Math.abs(element$iv.lengthSquared() - 1.0) < 1.0E-6)) {
                  var10000 = false;
                  break;
               }

               x++;
            }

            if (!var10000) {
               String var18 = "Failed requirement.";
               throw new IllegalArgumentException(var18.toString());
            } else {
               Vector3d[] var16 = new Vector3d[]{new Vector3d(1.0, 0.0, 0.0), new Vector3d(0.0, 1.0, 0.0), new Vector3d(0.0, 0.0, 1.0)};
               $this$all$iv = var16;
               ArrayList candidates = new ArrayList(15);
               CollectionsKt.addAll(candidates, var16);
               CollectionsKt.addAll(candidates, this.basis);
               Vector3d[] var20 = this.basis;
               $i$f$filter = 0;

               for (int var27 = var20.length; $i$f$filter < var27; $i$f$filter++) {
                  Vector3d local = var20[$i$f$filter];
                  int var31 = 0;

                  for (int var9 = $this$all$iv.length; var31 < var9; var31++) {
                     Vector3d fixed = (Vector3d)$this$all$iv[var31];
                     candidates.add(local.cross((Vector3dc)fixed, new Vector3d()));
                  }
               }

               Iterable var21 = candidates;
               $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : var21) {
                  Vector3d it = (Vector3d)element$iv$iv;
                  int $i$a$_filter_FixedWingContactSweep$Body$2 = 0;
                  if (it.lengthSquared() > 1.0E-12) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               var var22 = (Iterable & List)destination$iv$iv;
               $i$f$filter = 0;
               destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var22, 10));
               $i$f$filterTo = 0;

               for (Object item$iv$iv : var22) {
                  Vector3d var39 = (Vector3d)item$iv$iv;
                  int $i$a$_map_FixedWingContactSweep$Body$3 = 0;
                  var39.mul(1.0 / Math.sqrt(var39.lengthSquared()));
                  destination$iv$iv.add(
                     new FixedWingContactSweep.Axis(
                        var39.x,
                        var39.y,
                        var39.z,
                        Math.abs(var39.dot((Vector3dc)this.basis[0])) * this.extents.x
                           + Math.abs(var39.dot((Vector3dc)this.basis[1])) * this.extents.y
                           + Math.abs(var39.dot((Vector3dc)this.basis[2])) * this.extents.z
                     )
                  );
               }

               this.axes = (List<FixedWingContactSweep.Axis>)destination$iv$iv;
               double xx = Math.abs(this.basis[0].x) * this.extents.x + Math.abs(this.basis[1].x) * this.extents.y + Math.abs(this.basis[2].x) * this.extents.z;
               double y = Math.abs(this.basis[0].y) * this.extents.x + Math.abs(this.basis[1].y) * this.extents.y + Math.abs(this.basis[2].y) * this.extents.z;
               double z = Math.abs(this.basis[0].z) * this.extents.x + Math.abs(this.basis[1].z) * this.extents.y + Math.abs(this.basis[2].z) * this.extents.z;
               this.bounds = new AABB(this.center.x - xx, this.center.y - y, this.center.z - z, this.center.x + xx, this.center.y + y, this.center.z + z);
            }
         }
      }

      @NotNull
      public final AABB getBounds() {
         return this.bounds;
      }

      @Nullable
      public final FixedWingContactSweep.Contact sweep(@NotNull Vec3 displacement, @NotNull AABB obstacle) {
         boolean var10000;
         label93: {
            Intrinsics.checkNotNullParameter(displacement, "displacement");
            Intrinsics.checkNotNullParameter(obstacle, "obstacle");
            double target = displacement.x;
            if (!Double.isInfinite(target) && !Double.isNaN(target)) {
               target = displacement.y;
               if (!Double.isInfinite(target) && !Double.isNaN(target)) {
                  target = displacement.z;
                  if (!Double.isInfinite(target) && !Double.isNaN(target)) {
                     var10000 = true;
                     break label93;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var48 = "Failed requirement.";
            throw new IllegalArgumentException(var48.toString());
         } else {
            Vec3 target = obstacle.getCenter();
            double halfX = obstacle.getXsize() * 0.5;
            double halfY = obstacle.getYsize() * 0.5;
            double halfZ = obstacle.getZsize() * 0.5;
            double rx = this.center.x - target.x;
            double ry = this.center.y - target.y;
            double rz = this.center.z - target.z;
            double entry = 0.0;
            double exit = 1.0;
            Vec3 entryNormal = Vec3.ZERO;
            double minimumPenetration = Double.POSITIVE_INFINITY;
            Vec3 overlapNormal = Vec3.ZERO;
            boolean overlapping = true;

            for (FixedWingContactSweep.Axis axis : this.axes) {
               double radius = axis.getRadius() + Math.abs(axis.getX()) * halfX + Math.abs(axis.getY()) * halfY + Math.abs(axis.getZ()) * halfZ;
               double distance = rx * axis.getX() + ry * axis.getY() + rz * axis.getZ();
               double velocity = displacement.x * axis.getX() + displacement.y * axis.getY() + displacement.z * axis.getZ();
               double penetration = radius - Math.abs(distance);
               if (penetration < -1.0E-9) {
                  overlapping = false;
               }

               if (penetration < minimumPenetration) {
                  minimumPenetration = penetration;
                  double sign = distance < 0.0 ? -1.0 : 1.0;
                  overlapNormal = new Vec3(axis.getX() * sign, axis.getY() * sign, axis.getZ() * sign);
               }

               if (Math.abs(velocity) < 1.0E-12) {
                  if (penetration < -1.0E-9) {
                     return null;
                  }
               } else {
                  double a = (-radius - distance) / velocity;
                  double b = (radius - distance) / velocity;
                  double first = Math.min(a, b);
                  double last = Math.max(a, b);
                  if (first > entry) {
                     entry = first;
                     double sign = velocity > 0.0 ? -1.0 : 1.0;
                     entryNormal = new Vec3(axis.getX() * sign, axis.getY() * sign, axis.getZ() * sign);
                  }

                  exit = Math.min(exit, last);
                  if (entry > exit + 1.0E-9) {
                     return null;
                  }
               }
            }

            if (exit < 0.0 || entry > 1.0) {
               return null;
            } else if (!overlapping) {
               double var10002 = RangesKt.coerceIn(entry, 0.0, 1.0);
               Intrinsics.checkNotNull(entryNormal);
               return new FixedWingContactSweep.Contact(var10002, entryNormal, false, 0.0, 8, null);
            } else if (minimumPenetration <= 1.0E-8 && displacement.dot(overlapNormal) > 0.0) {
               return null;
            } else {
               Intrinsics.checkNotNull(overlapNormal);
               return new FixedWingContactSweep.Contact(0.0, overlapNormal, true, RangesKt.coerceAtLeast(minimumPenetration, 0.0));
            }
         }
      }

      @NotNull
      public final List<Vec3> contactPatch(@NotNull List<? extends Vec3> face, @NotNull Vec3 displacement) {
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(displacement, "displacement");
         List polygon = face;
         Vec3 position = new Vec3(this.center.x, this.center.y, this.center.z).add(displacement);

         for (int axis = 0; axis < 3; axis++) {
            Double[] sign = new Double[]{-1.0, 1.0};
            Iterator var6 = CollectionsKt.listOf(sign).iterator();

            while (var6.hasNext()) {
               double signx = ((Number)var6.next()).doubleValue();
               Vector3d direction = this.basis[axis];
               Vec3 normal = new Vec3(direction.x * signx, direction.y * signx, direction.z * signx);
               double limit = position.dot(normal) + this.extents.get(axis);
               polygon = FixedWingContactSurface.INSTANCE.clip$superbwarfare(polygon, normal, limit);
               if (polygon.isEmpty()) {
                  return polygon;
               }
            }
         }

         return polygon;
      }
   }

      public static final class Contact {
      private final double fraction;
      @NotNull
      private final Vec3 normal;
      private final boolean initiallyOverlapping;
      private final double penetrationDepth;

      public Contact(double fraction, @NotNull Vec3 normal, boolean initiallyOverlapping, double penetrationDepth) {
         Intrinsics.checkNotNullParameter(normal, "normal");
         super();
         this.fraction = fraction;
         this.normal = normal;
         this.initiallyOverlapping = initiallyOverlapping;
         this.penetrationDepth = penetrationDepth;
      }

      // $VF: synthetic method
      public Contact(double var1, Vec3 var3, boolean var4, double var5, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 8) != 0) {
            var5 = 0.0;
         }

         this(var1, var3, var4, var5);
      }

      public final double getFraction() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 getNormal() {
         return this.normal;
      }

      public final boolean getInitiallyOverlapping() {
         return this.initiallyOverlapping;
      }

      public final double getPenetrationDepth() {
         return this.penetrationDepth;
      }

      public final double component1() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 component2() {
         return this.normal;
      }

      public final boolean component3() {
         return this.initiallyOverlapping;
      }

      public final double component4() {
         return this.penetrationDepth;
      }

      @NotNull
      public final FixedWingContactSweep.Contact copy(double fraction, @NotNull Vec3 normal, boolean initiallyOverlapping, double penetrationDepth) {
         Intrinsics.checkNotNullParameter(normal, "normal");
         return new FixedWingContactSweep.Contact(fraction, normal, initiallyOverlapping, penetrationDepth);
      }

      // $VF: synthetic method
      public static FixedWingContactSweep.Contact copy$default(
         FixedWingContactSweep.Contact var0, double var1, Vec3 var3, boolean var4, double var5, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.fraction;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.normal;
         }

         if ((var7 & 4) != 0) {
            var4 = var0.initiallyOverlapping;
         }

         if ((var7 & 8) != 0) {
            var5 = var0.penetrationDepth;
         }

         return var0.copy(var1, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contact(fraction="
            + this.fraction
            + ", normal="
            + this.normal
            + ", initiallyOverlapping="
            + this.initiallyOverlapping
            + ", penetrationDepth="
            + this.penetrationDepth
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.fraction);
         result = result * 31 + this.normal.hashCode();
         result = result * 31 + Boolean.hashCode(this.initiallyOverlapping);
         return result * 31 + Double.hashCode(this.penetrationDepth);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingContactSweep.Contact var2)) {
            return false;
         } else if (Double.compare(this.fraction, var2.fraction) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.normal, var2.normal)) {
            return false;
         } else {
            return this.initiallyOverlapping != var2.initiallyOverlapping ? false : Double.compare(this.penetrationDepth, var2.penetrationDepth) == 0;
         }
      }
   }
}
