package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.BiFunction;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftTargetReach {
   @NotNull
   public static final AircraftTargetReach INSTANCE = new AircraftTargetReach();
   @NotNull
   public static final String NOTE = "TOO FAR";
   private static boolean installed;

   private AircraftTargetReach() {
   }

   @JvmStatic
   public static final boolean tooFar(@NotNull Vec3 origin, @NotNull Vec3 nose, @NotNull Vec3 target, @NotNull List<AircraftTargetReach.Reach> reach) {
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(nose, "nose");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(reach, "reach");
      if (!reach.isEmpty() && !(nose.lengthSqr() < 1.0E-12)) {
         Vec3 line = target.subtract(origin);
         double distance = line.length();
         if (!Double.isInfinite(distance) && !Double.isNaN(distance) && !(distance < 1.0E-6)) {
            double cosine = nose.normalize().dot(line.scale(1.0 / distance));
            boolean inCone = false;

            for (AircraftTargetReach.Reach r : reach) {
               if (r.getConeDegrees() > 0.0 && !(cosine < Math.cos(Math.toRadians(r.getConeDegrees())))) {
                  if (distance <= r.getRange()) {
                     return false;
                  }

                  inCone = true;
               }
            }

            return inCone;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final void install() {
      if (!installed) {
         installed = true;
         AircraftTargetReach var0 = INSTANCE;

         try {
            int $i$a$_runCatching_AircraftTargetReach$install$1 = 0;
            Class var10000 = Class.forName("dev.ballistics.client.VehicleRadarDisplay");
            Class[] var3 = new Class[]{BiFunction.class};
            Method var7 = var10000.getMethod("setMarkerNote", var3);
            Object[] var6 = new Object[]{(BiFunction<Vec3, Double, String>)(_a0, _a1) -> AircraftTargetReach.install$lambda$1$lambda$0(INSTANCE, _a0, _a1)};
            Object var5 = ((Object)(var7.invoke(null, var6)));
         } catch (Throwable var4) {
            Object $this$install_u24lambda_u241 = ((Object)(ResultKt.createFailure(var4)));
         }
      }
   }

   private final String note(Vec3 target) {
      Minecraft mc = Minecraft.getInstance();
      Entity d = mc.player != null ? mc.player.getVehicle() : null;
      VehicleEntity var10000 = d instanceof VehicleEntity ? (VehicleEntity)d : null;
      if ((d instanceof VehicleEntity ? (VehicleEntity)d : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         AircraftArmamentSnapshot var7 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
         if (var7 != null) {
            AircraftSeekView var8 = var7.getSeek();
            if (var8 != null) {
               List var9 = var8.getReach();
               if (var9 != null) {
                  List reach = var9;
                  if (reach.isEmpty()) {
                     return null;
                  }

                  Vector3d dx = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0));
                  Vec3 var10 = vehicle.getBoundingBox().getCenter();
                  Intrinsics.checkNotNullExpressionValue(var10, "getCenter(...)");
                  return tooFar(var10, new Vec3(dx.x, dx.y, dx.z), target, reach) ? "TOO FAR" : null;
               }
            }
         }

         return null;
      }
   }

   private static final String install$lambda$1$lambda$0(AircraftTargetReach $this_runCatching, Vec3 position, Double var2) {
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      return $this_runCatching.note(position);
   }

      public static final class Reach {
      private final double coneDegrees;
      private final double range;

      public Reach(double coneDegrees, double range) {
         this.coneDegrees = coneDegrees;
         this.range = range;
      }

      public final double getConeDegrees() {
         return this.coneDegrees;
      }

      public final double getRange() {
         return this.range;
      }

      public final double component1() {
         return this.coneDegrees;
      }

      public final double component2() {
         return this.range;
      }

      @NotNull
      public final AircraftTargetReach.Reach copy(double coneDegrees, double range) {
         return new AircraftTargetReach.Reach(coneDegrees, range);
      }

      // $VF: synthetic method
      public static AircraftTargetReach.Reach copy$default(AircraftTargetReach.Reach var0, double var1, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.coneDegrees;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.range;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Reach(coneDegrees=" + this.coneDegrees + ", range=" + this.range + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.coneDegrees);
         return result * 31 + Double.hashCode(this.range);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftTargetReach.Reach var2)) {
            return false;
         } else {
            return Double.compare(this.coneDegrees, var2.coneDegrees) != 0 ? false : Double.compare(this.range, var2.range) == 0;
         }
      }
   }
}
