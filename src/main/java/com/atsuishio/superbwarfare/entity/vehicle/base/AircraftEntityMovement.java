package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.List;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class AircraftEntityMovement {
   @NotNull
   public static final AircraftEntityMovement INSTANCE = new AircraftEntityMovement();

   private AircraftEntityMovement() {
   }

   @NotNull
   public final Vec3 resolve(
      @NotNull Vec3 requested, @NotNull AABB bounds, @NotNull List<OBB> parts, @NotNull Function2<? super Vec3, ? super AABB, ? extends Vec3> nativeCollision
   ) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Intrinsics.checkNotNullParameter(parts, "parts");
      Intrinsics.checkNotNullParameter(nativeCollision, "nativeCollision");
      AABB current = bounds;
      double[] order = new double[]{requested.x, requested.y, requested.z};
      double[] admitted = order;
      int[] var10000;
      if (Math.abs(requested.x) < Math.abs(requested.z)) {
         int[] var8 = new int[]{1, 2, 0};
         var10000 = var8;
      } else {
         int[] var20 = new int[]{1, 0, 2};
         var10000 = var20;
      }

      int[] orderx = var10000;
      int var21 = 0;

      for (int var9 = orderx.length; var21 < var9; var21++) {
         int axis = orderx[var21];
         if (admitted[axis] != 0.0) {
            Vec3 nativeVal = (Vec3)nativeCollision.invoke(this.vector(axis, admitted[axis]), current);
            double amount = this.component(nativeVal, axis);

            for (OBB part : parts) {
               Vec3 movement = this.vector(axis, amount);
               FixedWingContactSweep.Body var22 = new FixedWingContactSweep.Body(part);
               Vec3 var10001 = movement.reverse();
               Intrinsics.checkNotNullExpressionValue(var10001, "reverse(...)");
               FixedWingContactSweep.Contact var23 = var22.sweep(var10001, current);
               if (var23 != null) {
                  FixedWingContactSweep.Contact contact = var23;
                  Vec3 normal = contact.getNormal().reverse();
                  if (!(movement.dot(normal) >= -1.0E-10)) {
                     amount *= contact.getFraction();
                  }
               }
            }

            admitted[axis] = amount;
            current = current.move(this.vector(axis, amount));
         }
      }

      return new Vec3(admitted[0], admitted[1], admitted[2]);
   }

   private final Vec3 vector(int axis, double value) {
      return switch (axis) {
         case 0 -> new Vec3(value, 0.0, 0.0);
         case 1 -> new Vec3(0.0, value, 0.0);
         default -> new Vec3(0.0, 0.0, value);
      };
   }

   private final double component(Vec3 value, int axis) {
      return switch (axis) {
         case 0 -> value.x;
         case 1 -> value.y;
         default -> value.z;
      };
   }
}
