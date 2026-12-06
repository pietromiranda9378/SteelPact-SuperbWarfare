package com.atsuishio.superbwarfare.tools.blast;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.List;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;

public final class BlastDistance {
   @NotNull
   public static final BlastDistance INSTANCE = new BlastDistance();
   public static final double VEHICLE_QUERY_MARGIN = 4.0;

   private BlastDistance() {
   }

   @JvmStatic
   public static final double toVehicle(@NotNull VehicleEntity vehicle, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(point, "point");
      Double best = AircraftDamageSections.distanceTo(vehicle, point);
      if (best != null) {
         double it = best.doubleValue();
         int $i$a$_takeIf_BlastDistance$toVehicle$1 = 0;
         Double var3 = !Double.isInfinite(it) && !Double.isNaN(it) ? best : null;
         if (var3 != null) {
            it = var3.doubleValue();
            $i$a$_takeIf_BlastDistance$toVehicle$1 = 0;
            return it;
         }
      }

      double bestx = Math.sqrt(vehicle.getBoundingBox().distanceToSqr(point));
      if (bestx <= 0.0) {
         return 0.0;
      } else {
         BlastDistance box = INSTANCE;

         Object var15;
         try {
            int $i$a$_runCatching_BlastDistance$toVehicle$boxes$1 = 0;
            var15 = ((Object)(vehicle.getOBBs()));
         } catch (Throwable var10) {
            var15 = ((Object)(ResultKt.createFailure(var10)));
         }

         List var10000 = (List)(((var15) instanceof kotlin.Result.Failure) ? null : var15);
         if (var10000 == null) {
            return bestx;
         } else {
            for (OBB boxx : (java.lang.Iterable<OBB>)(var10000)) {
               double d = toBox(boxx.center, boxx.extents(), boxx.rotation(), point.x, point.y, point.z);
               if (d < bestx) {
                  bestx = d;
               }

               if (bestx <= 0.0) {
                  return 0.0;
               }
            }

            return bestx;
         }
      }
   }

   @JvmStatic
   public static final double toBox(@NotNull OBB box, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(box, "box");
      Intrinsics.checkNotNullParameter(point, "point");
      return toBox(box.center, box.extents(), box.rotation(), point.x, point.y, point.z);
   }

   @JvmStatic
   public static final double toBox(@NotNull Vector3d center, @NotNull Vector3d extents, @NotNull Quaterniond rotation, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(extents, "extents");
      Intrinsics.checkNotNullParameter(rotation, "rotation");
      Vector3d local = new Vector3d(x - center.x, y - center.y, z - center.z);
      new Quaterniond((Quaterniondc)rotation).invert().transform(local);
      double dx = INSTANCE.excess(local.x, extents.x);
      double dy = INSTANCE.excess(local.y, extents.y);
      double dz = INSTANCE.excess(local.z, extents.z);
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
      return !Double.isInfinite(d) && !Double.isNaN(d) ? d : Double.POSITIVE_INFINITY;
   }

   private final double excess(double v, double half) {
      double a = Math.abs(v) - Math.abs(half);
      return a > 0.0 ? a : 0.0;
   }
}
