package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleRangeBallistics {
   @NotNull
   public static final VehicleRangeBallistics INSTANCE = new VehicleRangeBallistics();
   private static final int ROCKET_SOLVER_PASSES = 36;

   private VehicleRangeBallistics() {
   }

   @Nullable
   public final VehicleRangeBallistics.Solution solve(
      @NotNull NominalShotSnapshot snapshot, @NotNull Vec3 target, @NotNull Function1<? super Vec3, Boolean> allowed
   ) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(allowed, "allowed");
      if (this.valid(snapshot) && this.finite(target)) {
         Vec3 offset = target.subtract(snapshot.getMuzzle().getPosition());
         if (!(offset.lengthSqr() < 1.0E-8) && !(offset.length() > snapshot.getSupportedMaxRangeBlocks())) {
            if (snapshot.getRocketFlight() != null) {
               Intrinsics.checkNotNull(offset);
               return this.solveRocket(snapshot, target, offset, allowed);
            } else {
               double coefficient = 0.0;
               double velocityCoefficient = 1.0;
               Vec3 gravityPosition = Vec3.ZERO;
               Vec3 gravityVelocity = Vec3.ZERO;
               double speed = snapshot.getLaunchSpeedBlocksPerTick();
               int step = 0;

               for (int var14 = snapshot.getHorizonTicks(); step < var14; step++) {
                  Vec3 q = offset.subtract(gravityPosition).subtract(snapshot.getInheritedPlatformMotion().scale(coefficient));
                  Vec3 r = gravityVelocity.add(snapshot.getInheritedPlatformMotion().scale(velocityCoefficient)).scale(-1.0);
                  double a = r.lengthSqr() - speed * speed * velocityCoefficient * velocityCoefficient;
                  double b = 2.0 * (q.dot(r) - speed * speed * coefficient * velocityCoefficient);
                  double c = q.lengthSqr() - speed * speed * coefficient * coefficient;
                  Iterator var23 = this.roots(a, b, c).iterator();

                  while (var23.hasNext()) {
                     double fraction = ((Number)var23.next()).doubleValue();
                     if (!(fraction < 0.0) && !(fraction > 1.0) && !(step + fraction <= 1.0E-8)) {
                        double scale = coefficient + velocityCoefficient * fraction;
                        if (!(scale <= 1.0E-8)) {
                           Vec3 direction = q.add(r.scale(fraction)).scale(1.0 / (scale * speed)).normalize();
                           Intrinsics.checkNotNull(direction);
                           if (this.finite(direction) && (Boolean)((kotlin.jvm.functions.Function1)allowed).invoke(direction)) {
                              NominalShotSnapshot shot = NominalShotSnapshot.copy$default(
                                 snapshot,
                                 null,
                                 0,
                                 0,
                                 null,
                                 null,
                                 null,
                                 null,
                                 0.0,
                                 null,
                                 NominalProjectileMotion.initialMotion(direction, speed, snapshot.getInheritedPlatformMotion()),
                                 0.0,
                                 0,
                                 0,
                                 0.0,
                                 null,
                                 null,
                                 null,
                                 null,
                                 261631,
                                 null
                              );
                              Vec3 var10000 = this.atTime$superbwarfare(shot, step + fraction);
                              if (var10000 != null) {
                                 Vec3 point = var10000;
                                 if (point.distanceToSqr(target) <= 0.0025) {
                                    return new VehicleRangeBallistics.Solution(direction, step + fraction);
                                 }
                              }
                           }
                        }
                     }
                  }

                  coefficient += velocityCoefficient;
                  gravityPosition = gravityPosition.add(gravityVelocity);
                  velocityCoefficient = NominalProjectileMotion.afterAirStep(new Vec3(velocityCoefficient, 0.0, 0.0), 0.0, snapshot.getMotionModel()).x;
                  Intrinsics.checkNotNull(gravityVelocity);
                  gravityVelocity = NominalProjectileMotion.afterAirStep(gravityVelocity, snapshot.getGravityPerTick(), snapshot.getMotionModel());
               }

               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   // $VF: synthetic method
   public static VehicleRangeBallistics.Solution solve$default(
      VehicleRangeBallistics var0, NominalShotSnapshot var1, Vec3 var2, Function1 var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = _a0 -> VehicleRangeBallistics.solve$lambda$0((Vec3)_a0);
      }

      return var0.solve(var1, var2, var3);
   }

   private final VehicleRangeBallistics.Solution solveRocket(NominalShotSnapshot snapshot, Vec3 target, Vec3 offset, Function1<? super Vec3, Boolean> allowed) {
      double range = offset.length();
      Vec3 sight = offset.scale(1.0 / range);
      Object direction = null;
      direction = sight;
      byte var9 = 36;

      for (int var10 = 0; var10 < var9; var10++) {
         int $i$a$_repeat_VehicleRangeBallistics$solveRocket$1 = 0;
         Intrinsics.checkNotNullExpressionValue(direction, "element");
         if (!(Boolean)((kotlin.jvm.functions.Function1)allowed).invoke(direction)) {
            return null;
         }

         NominalShotSnapshot var10000 = snapshot;
         Object var10001 = null;
         byte var10002 = 0;
         byte var10003 = 0;
         Object var10004 = null;
         Object var10005 = null;
         Object var10006 = null;
         Object var10007 = null;
         double var10008 = 0.0;
         Object var10009 = null;
         Vec3 var10010 = NominalProjectileMotion.initialMotion((Vec3)direction, snapshot.getLaunchSpeedBlocksPerTick(), snapshot.getInheritedPlatformMotion());
         double var10011 = 0.0;
         byte var10012 = 0;
         byte var10013 = 0;
         double var10014 = 0.0;
         Object var10015 = null;
         Object var10016 = null;
         Object var10017 = null;
         RocketMotorFlight var10018 = snapshot.getRocketFlight();
         if (var10018 != null) {
            RocketMotorFlight point = var10018;
            Object var14 = null;
            Object var15 = null;
            Object var16 = null;
            double var17 = 0.0;
            byte var19 = 0;
            byte var20 = 0;
            double var21 = 0.0;
            Vec3 var23 = var10010;
            Object var24 = null;
            double var25 = 0.0;
            Object var27 = null;
            Object var28 = null;
            Object var29 = null;
            Object var30 = null;
            byte var31 = 0;
            byte var32 = 0;
            Object var33 = null;
            int $i$a$_let_VehicleRangeBallistics$solveRocket$1$shot$1 = 0;
            RocketMotorFlight var36 = new RocketMotorFlight(point.getMotor(), 0.0, 0.0, (Vec3)direction);
            var10000 = snapshot;
            var10001 = var33;
            var10002 = var32;
            var10003 = var31;
            var10004 = var30;
            var10005 = var29;
            var10006 = var28;
            var10007 = var27;
            var10008 = var25;
            var10009 = var24;
            var10010 = var23;
            var10011 = var21;
            var10012 = var20;
            var10013 = var19;
            var10014 = var17;
            var10015 = var16;
            var10016 = var15;
            var10017 = var14;
            var10018 = var36;
         } else {
            var10018 = null;
         }

         NominalShotSnapshot shot = NominalShotSnapshot.copy$default(
            var10000,
            (UUID)var10001,
            var10002,
            var10003,
            (String)var10004,
            (ResourceLocation)var10005,
            (ResourceLocation)var10006,
            (VehicleMuzzleFrame)var10007,
            var10008,
            (Vec3)var10009,
            var10010,
            var10011,
            var10012,
            var10013,
            var10014,
            (NominalBlockCollisionModel)var10015,
            (NominalMotionModel)var10016,
            (NominalOwnerKinematics)var10017,
            var10018,
            130559,
            null
         );
         VehicleRangeBallistics var43 = INSTANCE;
         Intrinsics.checkNotNull(sight);
         Double var44 = var43.crossing(shot, sight, range);
         if (var44 == null) {
            return null;
         }

         double ticks = var44;
         Vec3 var45 = INSTANCE.atTime$superbwarfare(shot, ticks);
         if (var45 == null) {
            return null;
         }

         Vec3 point = var45;
         Vec3 miss = target.subtract(point);
         if (miss.lengthSqr() <= 0.0025) {
            return new VehicleRangeBallistics.Solution((Vec3)direction, ticks);
         }

         direction = direction.add(miss.scale(1.0 / range)).normalize();
         VehicleRangeBallistics var46 = INSTANCE;
         Intrinsics.checkNotNullExpressionValue(direction, "element");
         if (!var46.finite((Vec3)direction)) {
            return null;
         }
      }

      return null;
   }

   private final Double crossing(NominalShotSnapshot snapshot, Vec3 sight, double range) {
      NominalRelativeTrajectoryCache.Trajectory trajectory = NominalRelativeTrajectoryCache.INSTANCE.get(snapshot);
      int step = 0;

      for (int var7 = trajectory.getStepCount(); step < var7; step++) {
         double depth = new Vec3(trajectory.getPositionX()[step], trajectory.getPositionY()[step], trajectory.getPositionZ()[step]).dot(sight);
         double advance = new Vec3(trajectory.getMotionX()[step], trajectory.getMotionY()[step], trajectory.getMotionZ()[step]).dot(sight);
         if (!(advance <= 1.0E-8)) {
            double fraction = (range - depth) / advance;
            if ((0.0 <= fraction ? fraction <= 1.0 : false) && step + fraction > 1.0E-8) {
               return step + fraction;
            }
         }
      }

      return null;
   }

   @Nullable
   public final Vec3 atRangePlane(@NotNull NominalShotSnapshot snapshot, @NotNull Vec3 cameraOrigin, @NotNull Vec3 cameraDirection, double range) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(cameraOrigin, "cameraOrigin");
      Intrinsics.checkNotNullParameter(cameraDirection, "cameraDirection");
      if (this.valid(snapshot)
         && this.finite(cameraOrigin)
         && this.finite(cameraDirection)
         && !(cameraDirection.lengthSqr() < 1.0E-8)
         && !Double.isInfinite(range)
         && !Double.isNaN(range)
         && !(range <= 0.0)) {
         Vec3 normal = cameraDirection.normalize();
         double originDepth = snapshot.getMuzzle().getPosition().subtract(cameraOrigin).dot(normal);
         NominalRelativeTrajectoryCache.Trajectory trajectory = NominalRelativeTrajectoryCache.INSTANCE.get(snapshot);
         int step = 0;

         for (int var11 = trajectory.getStepCount(); step < var11; step++) {
            Vec3 start = new Vec3(trajectory.getPositionX()[step], trajectory.getPositionY()[step], trajectory.getPositionZ()[step]);
            Vec3 delta = new Vec3(trajectory.getMotionX()[step], trajectory.getMotionY()[step], trajectory.getMotionZ()[step]);
            double depth = originDepth + start.dot(normal);
            double advance = delta.dot(normal);
            if (!(advance <= 1.0E-8)) {
               double fraction = (range - depth) / advance;
               if (0.0 <= fraction ? fraction <= 1.0 : false) {
                  return this.atTime$superbwarfare(snapshot, step + fraction);
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Nullable
   public final Vec3 atTime$superbwarfare(@NotNull NominalShotSnapshot snapshot, double ticks) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      if (!(ticks <= 0.0) && !Double.isInfinite(ticks) && !Double.isNaN(ticks)) {
         NominalRelativeTrajectoryCache.Trajectory trajectory = NominalRelativeTrajectoryCache.INSTANCE.get(snapshot);
         int step = RangesKt.coerceAtLeast((int)Math.ceil(ticks) - 1, 0);
         if (step < trajectory.getStepCount()
            && !(ticks > snapshot.getHorizonTicks())
            && (trajectory.getOwnerExpiredStep() == 0 || step + 1 < trajectory.getOwnerExpiredStep())) {
            double fraction = ticks - step;
            double travelled = (step == 0 ? 0.0 : trajectory.getCumulativeTravel()[step - 1]) + trajectory.getSegmentLength()[step] * fraction;
            return travelled > snapshot.getSupportedMaxRangeBlocks()
               ? null
               : snapshot.getMuzzle()
                  .getPosition()
                  .add(
                     trajectory.getPositionX()[step] + trajectory.getMotionX()[step] * fraction,
                     trajectory.getPositionY()[step] + trajectory.getMotionY()[step] * fraction,
                     trajectory.getPositionZ()[step] + trajectory.getMotionZ()[step] * fraction
                  );
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private final List<Double> roots(double a, double b, double c) {
      if (Math.abs(a) < 1.0E-12) {
         return Math.abs(b) < 1.0E-12 ? CollectionsKt.emptyList() : CollectionsKt.listOf(-c / b);
      } else {
         double discriminant = b * b - 4.0 * a * c;
         if (!(discriminant < 0.0) && !Double.isInfinite(discriminant) && !Double.isNaN(discriminant)) {
            double q = -0.5 * (b + Math.copySign(Math.sqrt(discriminant), b));
            List var10000;
            if (Math.abs(q) < 1.0E-12) {
               var10000 = CollectionsKt.listOf(-b / (2.0 * a));
            } else {
               Double[] var11 = new Double[]{q / a, c / q};
               var10000 = CollectionsKt.sorted(CollectionsKt.listOf(var11));
            }

            return var10000;
         } else {
            return CollectionsKt.emptyList();
         }
      }
   }

   private final boolean valid(NominalShotSnapshot s) {
      int var2 = s.getHorizonTicks();
      if ((1 <= var2 ? var2 < 481 : false) && s.getConfiguredLifetimeTicks() >= 0 && s.getHorizonTicks() <= s.getConfiguredLifetimeTicks() + 1L) {
         double var6 = s.getLaunchSpeedBlocksPerTick();
         if (!Double.isInfinite(var6) && !Double.isNaN(var6) && s.getLaunchSpeedBlocksPerTick() > 0.0) {
            double var7 = s.getGravityPerTick();
            if (!Double.isInfinite(var7)
               && !Double.isNaN(var7)
               && s.getGravityPerTick() >= 0.0
               && this.finite(s.getInitialMotion())
               && this.finite(s.getMuzzle().getPosition())
               && this.finite(s.getInheritedPlatformMotion())) {
               double var8 = s.getSupportedMaxRangeBlocks();
               if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
                  double var9 = s.getSupportedMaxRangeBlocks();
                  if (0.0 <= var9 ? var9 <= 8192.0 : false) {
                     NominalProjectileModels.Model var10000 = NominalProjectileModels.INSTANCE.model$superbwarfare(s.getProjectileTypeId());
                     boolean var10;
                     if (var10000 == null) {
                        var10 = false;
                     } else {
                        NominalProjectileModels.Model it = var10000;
                        int $i$a$_let_VehicleRangeBallistics$valid$1 = 0;
                        var10 = it.getMotion() == s.getMotionModel() && it.getCollision() == s.getCollisionModel();
                     }

                     if (var10) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private static final boolean solve$lambda$0(Vec3 it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return true;
   }

      public static final class Solution {
      @NotNull
      private final Vec3 direction;
      private final double flightTicks;

      public Solution(@NotNull Vec3 direction, double flightTicks) {
         super();
         Intrinsics.checkNotNullParameter(direction, "direction");
         this.direction = direction;
         this.flightTicks = flightTicks;
      }

      @NotNull
      public final Vec3 getDirection() {
         return this.direction;
      }

      public final double getFlightTicks() {
         return this.flightTicks;
      }

      @NotNull
      public final Vec3 component1() {
         return this.direction;
      }

      public final double component2() {
         return this.flightTicks;
      }

      @NotNull
      public final VehicleRangeBallistics.Solution copy(@NotNull Vec3 direction, double flightTicks) {
         Intrinsics.checkNotNullParameter(direction, "direction");
         return new VehicleRangeBallistics.Solution(direction, flightTicks);
      }

      // $VF: synthetic method
      public static VehicleRangeBallistics.Solution copy$default(VehicleRangeBallistics.Solution var0, Vec3 var1, double var2, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.direction;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.flightTicks;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Solution(direction=" + this.direction + ", flightTicks=" + this.flightTicks + ")";
      }

      @Override
      public int hashCode() {
         int result = this.direction.hashCode();
         return result * 31 + Double.hashCode(this.flightTicks);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleRangeBallistics.Solution var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.direction, var2.direction) ? false : Double.compare(this.flightTicks, var2.flightTicks) == 0;
         }
      }
   }
}
