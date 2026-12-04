package com.atsuishio.superbwarfare.entity.vehicle.utils;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class TerrainSupportPlane {
   @NotNull
   public static final TerrainSupportPlane INSTANCE = new TerrainSupportPlane();

   private TerrainSupportPlane() {
   }

   public final double groundBias(@NotNull List<? extends Pair<? extends Vec3, Double>> contacts, double pitch, double roll, double pivot) {
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      if (contacts.size() < 3) {
         return 0.0;
      } else {
         Matrix4d transform = new Matrix4d()
            .translate(0.0, pivot, 0.0)
            .rotateX(Math.toRadians(pitch))
            .rotateZ(Math.toRadians(roll))
            .translate(0.0, -pivot, 0.0);
         double upY = transform.transformDirection(new Vector3d(0.0, 1.0, 0.0)).y;
         if (upY < 0.35) {
            return 0.0;
         } else {
            Iterator var11 = contacts.iterator();
            if (!var11.hasNext()) {
               throw new NoSuchElementException();
            } else {
               Pair var12 = (Pair)var11.next();
               int $i$a$-maxOf-TerrainSupportPlane$groundBias$1 = 0;
               Vec3 local = (Vec3)var12.component1();
               double ground = ((Number)var12.component2()).doubleValue();
               Vector3d point = transform.transformPosition(new Vector3d(local.x, local.y, local.z));
               double var18 = (ground - point.y) / upY;

               while (var11.hasNext()) {
                  Pair var27 = (Pair)var11.next();
                  int $i$a$-maxOf-TerrainSupportPlane$groundBias$1x = 0;
                  Vec3 localx = (Vec3)var27.component1();
                  double groundx = ((Number)var27.component2()).doubleValue();
                  Vector3d pointx = transform.transformPosition(new Vector3d(localx.x, localx.y, localx.z));
                  double var25 = (groundx - pointx.y) / upY;
                  var18 = Math.max(var18, var25);
               }

               return RangesKt.coerceIn(var18, -0.75, 0.75);
            }
         }
      }
   }

   @Nullable
   public final Vec3 fit(@NotNull List<? extends Vec3> points) {
      Intrinsics.checkNotNullParameter(points, "points");
      if (points.size() >= 3) {
         var $this$any$iv = points;
         int $i$f$any = 0;
         boolean var54;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var54 = false;
         } else {
            Iterator y = $this$any$iv.iterator();

            while (true) {
               if (!y.hasNext()) {
                  var54 = false;
                  break;
               }

               label95: {
                  Object element$iv = y.next();
                  Vec3 it = (Vec3)element$iv;
                  int $i$a$-any-TerrainSupportPlane$fit$1 = 0;
                  double xx = it.x;
                  if (!Double.isInfinite(xx) && !Double.isNaN(xx)) {
                     xx = it.y;
                     if (!Double.isInfinite(xx) && !Double.isNaN(xx)) {
                        xx = it.z;
                        if (!Double.isInfinite(xx) && !Double.isNaN(xx)) {
                           var54 = false;
                           break label95;
                        }
                     }
                  }

                  var54 = true;
               }

               if (var54) {
                  var54 = true;
                  break;
               }
            }
         }

         if (!var54) {
            Iterable var31 = points;
            double var33 = 0.0;

            for (Object var40 : var31) {
               Vec3 it = (Vec3)var40;
               int $i$a$-sumOfDouble-TerrainSupportPlane$fit$x$1 = 0;
               double var28 = it.x;
               var33 += var28;
            }

            double x = var33 / points.size();
            Iterable var34 = points;
            double var37 = 0.0;

            for (Object var45 : var34) {
               Vec3 it = (Vec3)var45;
               int $i$a$-sumOfDouble-TerrainSupportPlane$fit$y$1 = 0;
               double var52 = it.y;
               var37 += var52;
            }

            double y = var37 / points.size();
            Iterable var41 = points;
            double var44 = 0.0;

            for (Object var48 : var41) {
               Vec3 it = (Vec3)var48;
               int $i$a$-sumOfDouble-TerrainSupportPlane$fit$z$1 = 0;
               double var53 = it.z;
               var44 += var53;
            }

            double z = var44 / points.size();
            double xx = 0.0;
            double zz = 0.0;
            double xz = 0.0;
            double xy = 0.0;
            double zy = 0.0;

            for (Vec3 p : points) {
               double dx = p.x - x;
               double dy = p.y - y;
               double dz = p.z - z;
               xx += dx * dx;
               zz += dz * dz;
               xz += dx * dz;
               xy += dx * dy;
               zy += dz * dy;
            }

            double determinant = xx * zz - xz * xz;
            if (Math.abs(determinant) < 1.0E-9) {
               return null;
            }

            return new Vec3((xy * zz - zy * xz) / determinant, 0.0, (zy * xx - xy * xz) / determinant);
         }
      }

      return null;
   }
}
