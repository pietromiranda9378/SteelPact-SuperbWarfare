package com.atsuishio.superbwarfare.api.vehicle.aim;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

public final class VehicleSightConvergence {
   @NotNull
   public static final VehicleSightConvergence INSTANCE = new VehicleSightConvergence();
   public static final double MAX_RANGE_BLOCKS = 512.0;
   public static final double MIN_RANGE_BLOCKS = 5.0;
   private static final double MIN_DIRECTION_LENGTH_SQR = 1.0E-12;
   public static final double TURRET_MUZZLE_CLEARANCE_BLOCKS = 1.0;
   private static final double MIN_MUZZLE_TO_TARGET_BLOCKS = 0.25;
   private static final int RANGE_BISECTION_STEPS = 24;
   private static final double HULL_CLEARANCE_BLOCKS = 1.5;

   private VehicleSightConvergence() {
   }

   public final double measure(
      @NotNull Level level, @NotNull VehicleEntity vehicle, @NotNull Vec3 origin, @NotNull Vec3 direction, @NotNull Iterable<? extends Entity> candidates
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(candidates, "candidates");
      if (this.finite(origin) && this.finite(direction) && !(direction.lengthSqr() <= 1.0E-12)) {
         Vec3 end = origin.add(direction.normalize().scale(512.0));
         ClipContext context = new ClipContext(origin, end, Block.COLLIDER, Fluid.NONE, vehicle);
         VehicleLaserRangefinder var10000 = VehicleLaserRangefinder.INSTANCE;
         Intrinsics.checkNotNull(end);
         VehicleLaserRangefinder.TerrainLimit terrain = var10000.traceTerrain$superbwarfare(origin, end, _a0 -> VehicleSightConvergence.measure$lambda$0(level, context, origin, end, _a0));
         Vec3 var25 = terrain.getPoint();
         double var26;
         if (var25 != null) {
            Vec3 it = var25;
            int $i$a$_let_VehicleSightConvergence$measure$nearestSqr$1 = 0;
            var26 = origin.distanceToSqr(it);
         } else {
            var26 = Double.POSITIVE_INFINITY;
         }

         double nearestSqr = var26;
         double reachSqr = Math.min(nearestSqr, terrain.getLimitSquared());
         Vec3 reachEnd = origin.add(direction.normalize().scale(Math.sqrt(reachSqr)));
         AABB ray = new AABB(origin, reachEnd);
         AABB hull = vehicle.getBoundingBox().inflate(1.5);

         for (Entity target : candidates) {
            if (target != vehicle
               && !target.isRemoved()
               && target.isAlive()
               && !target.isSpectator()
               && target.getVehicle() != vehicle
               && (!(target instanceof LivingEntity) || !((LivingEntity)target).isInvisible() && !((LivingEntity)target).getBoundingBox().intersects(hull))) {
               Vec3 var28;
               if (target instanceof VehicleEntity) {
                  if (!((VehicleEntity)target).getBoundingBox().inflate(64.0).intersects(ray)) {
                     continue;
                  }

                  var10000 = VehicleLaserRangefinder.INSTANCE;
                  VehicleEntity var10001 = (VehicleEntity)target;
                  Intrinsics.checkNotNull(reachEnd);
                  var28 = var10000.vehicleRayHit$superbwarfare(var10001, origin, reachEnd);
               } else if (target instanceof LivingEntity) {
                  if (!((LivingEntity)target).getBoundingBox().intersects(ray)) {
                     continue;
                  }

                  var28 = (Vec3)((LivingEntity)target).getBoundingBox().clip(origin, reachEnd).orElse(null);
               } else {
                  var28 = null;
               }

               if (var28 != null) {
                  Vec3 hit = var28;
                  double distanceSqr = origin.distanceToSqr(hit);
                  if (!Double.isInfinite(distanceSqr) && !Double.isNaN(distanceSqr) && distanceSqr < nearestSqr) {
                     nearestSqr = distanceSqr;
                  }
               }
            }
         }

         return this.clampRange(!Double.isInfinite(nearestSqr) && !Double.isNaN(nearestSqr) ? Math.sqrt(nearestSqr) : null);
      } else {
         return 512.0;
      }
   }

   public final double clampRange(@Nullable Double measured) {
      if (measured != null) {
         double var2 = measured;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            return RangesKt.coerceIn((double)((double)(measured)), (double)((double)(5.0)), (double)((double)(512.0)));
         }
      }

      return 512.0;
   }

   @Nullable
   public final Vec3 direction(@NotNull Vec3 muzzle, @NotNull Vec3 sightOrigin, @NotNull Vec3 sightDirection, double range) {
      Intrinsics.checkNotNullParameter(muzzle, "muzzle");
      Intrinsics.checkNotNullParameter(sightOrigin, "sightOrigin");
      Intrinsics.checkNotNullParameter(sightDirection, "sightDirection");
      if (sightDirection.lengthSqr() <= 1.0E-12) {
         return null;
      } else {
         Vec3 target = sightOrigin.add(sightDirection.normalize().scale(range));
         Vec3 bore = muzzle.vectorTo(target);
         double lengthSqr = bore.lengthSqr();
         return !Double.isInfinite(lengthSqr) && !Double.isNaN(lengthSqr) && lengthSqr > 1.0E-12 ? bore.normalize() : null;
      }
   }

   public final double turretConvergenceRange(
      @NotNull VehicleEntity vehicle, @NotNull Vec3 muzzle, @NotNull Vec3 sightOrigin, @NotNull Vec3 sightDirection, double range, float partialTicks
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(muzzle, "muzzle");
      Intrinsics.checkNotNullParameter(sightOrigin, "sightOrigin");
      Intrinsics.checkNotNullParameter(sightDirection, "sightDirection");
      if (this.finite(sightOrigin)
         && this.finite(sightDirection)
         && !(sightDirection.lengthSqr() <= 1.0E-12)
         && !Double.isInfinite(range)
         && !Double.isNaN(range)) {
         VehicleSightConvergence.TurretSample var10000 = this.sampleTurret(vehicle, muzzle, partialTicks);
         if (var10000 == null) {
            return range;
         } else {
            VehicleSightConvergence.TurretSample sample = var10000;
            double farthest = sightOrigin.distanceTo(sample.getRingWorld())
               + sample.getRingWorld().distanceTo(sample.getTrunnionWorld())
               + sample.getTrunnionWorld().distanceTo(muzzle)
               + 1.0;
            if (!Double.isInfinite(farthest) && !Double.isNaN(farthest) && !(range >= farthest)) {
               Vec3 unit = sightDirection.normalize();
               return this.nearestLayableRange(range, Math.min(farthest, 512.0), _a0 -> VehicleSightConvergence.turretConvergenceRange$lambda$2(sample, sightOrigin, unit, _a0));
            } else {
               return range;
            }
         }
      } else {
         return range;
      }
   }

   public final double nearestLayableRange(double near, double far, @NotNull Function1<? super Double, Boolean> layable) {
      Intrinsics.checkNotNullParameter(layable, "layable");
      if (!(near >= far) && !(Boolean)layable.invoke(near)) {
         if (!(Boolean)layable.invoke(far)) {
            return far;
         } else {
            double low = 0.0;
            low = near;
            double high = 0.0;
            high = far;
            byte var6 = 24;

            for (int var7 = 0; var7 < var6; var7++) {
               int $i$a$_repeat_VehicleSightConvergence$nearestLayableRange$1 = 0;
               double middle = 0.5 * (low + high);
               if ((Boolean)layable.invoke(middle)) {
                  high = middle;
               } else {
                  low = middle;
               }
            }

            return high;
         }
      } else {
         return near;
      }
   }

   @Nullable
   public final Vec3 turretBoreThrough(@NotNull VehicleEntity vehicle, @NotNull Vec3 muzzle, @NotNull Vec3 target, float partialTicks) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(muzzle, "muzzle");
      Intrinsics.checkNotNullParameter(target, "target");
      if (this.finite(muzzle) && this.finite(target)) {
         VehicleSightConvergence.TurretSample var10000 = this.sampleTurret(vehicle, muzzle, partialTicks);
         if (var10000 == null) {
            VehicleSightConvergence $this$turretBoreThrough_u24lambda_u244 = this;
            int $i$a$_run_VehicleSightConvergence$turretBoreThrough$sample$1 = 0;
            if (vehicle.hasTurret() && vehicle.getBarrelPosition() != null) {
               return null;
            } else {
               Vec3 line = muzzle.vectorTo(target);
               return line.lengthSqr() > 1.0E-12 ? line.normalize() : null;
            }
         } else {
            VehicleSightConvergence.TurretSample sample = var10000;
            VehicleSightConvergence.BoreAngles var11 = solveBoreAngles$default(this, sample.getGeometry(), sample.getBase().worldToLocal(target), 0.0, 4, null);
            if (var11 == null) {
               return null;
            } else {
               VehicleSightConvergence.BoreAngles angles = var11;
               Vec3 direction = sample.getBase().localDirectionToWorld(angles.localDirection());
               return this.finite(direction) && direction.lengthSqr() > 1.0E-12 ? direction : null;
            }
         }
      } else {
         return null;
      }
   }

   private final VehicleSightConvergence.TurretSample sampleTurret(VehicleEntity vehicle, Vec3 muzzle, float partialTicks) {
      if (!this.finite(muzzle)) {
         return null;
      } else if (vehicle.hasTurret() && vehicle.getBarrelPosition() != null) {
         VehicleTransformSnapshot base = vehicle.getTurretBaseTransformSnapshot(partialTicks);
         Matrix4d turret = vehicle.getTurretTransform(partialTicks);
         Matrix4d barrel = vehicle.getBarrelTransform(partialTicks);
         Vec3 ringWorld = this.origin(turret);
         Vec3 trunnionWorld = this.origin(barrel);
         VehicleSightConvergence.TurretBoreGeometry geometry = new VehicleSightConvergence.TurretBoreGeometry(
            base.worldToLocal(ringWorld), this.inverseTransform(turret, trunnionWorld), this.inverseTransform(barrel, muzzle)
         );
         return this.finite(geometry.getRing()) && this.finite(geometry.getTrunnion()) && this.finite(geometry.getMuzzle())
            ? new VehicleSightConvergence.TurretSample(base, geometry, ringWorld, trunnionWorld)
            : null;
      } else {
         return this.sampleHelicopterStation(vehicle, muzzle, partialTicks);
      }
   }

   private final VehicleSightConvergence.TurretSample sampleHelicopterStation(VehicleEntity vehicle, Vec3 muzzle, float partialTicks) {
      if (vehicle.hasPassengerWeaponStation() && vehicle.isHullParentedPassengerWeaponStation()) {
         int seat = vehicle.getPassengerWeaponStationControllerIndex();
         if (!HelicopterTurretAim.gunner(vehicle.getVehicleType(), VehicleAimChannel.PASSENGER_WEAPON, seat)) {
            return null;
         } else {
            Matrix4d var10000 = vehicle.getPassengerStationAimBase(partialTicks);
            if (var10000 == null) {
               return null;
            } else {
               Matrix4d baseMatrix = var10000;
               VehicleTransformSnapshot base = new VehicleTransformSnapshot("WeaponStationBase", 0, 0L, baseMatrix);
               Matrix4d station = vehicle.getGunTransform(partialTicks);
               Matrix4d barrel = vehicle.getPassengerWeaponStationBarrelPosition() != null
                  ? vehicle.getPassengerWeaponStationBarrelTransform(partialTicks)
                  : station;
               Vec3 ringWorld = this.origin(station);
               Vec3 trunnionWorld = this.origin(barrel);
               VehicleSightConvergence.TurretBoreGeometry geometry = new VehicleSightConvergence.TurretBoreGeometry(
                  base.worldToLocal(ringWorld), this.inverseTransform(station, trunnionWorld), this.inverseTransform(barrel, muzzle)
               );
               return this.finite(geometry.getRing()) && this.finite(geometry.getTrunnion()) && this.finite(geometry.getMuzzle())
                  ? new VehicleSightConvergence.TurretSample(base, geometry, ringWorld, trunnionWorld)
                  : null;
            }
         }
      } else {
         return null;
      }
   }

   @Nullable
   public final VehicleSightConvergence.BoreAngles solveBoreAngles(
      @NotNull VehicleSightConvergence.TurretBoreGeometry geometry, @NotNull Vec3 target, double minMuzzleToTarget
   ) {
      Intrinsics.checkNotNullParameter(geometry, "geometry");
      Intrinsics.checkNotNullParameter(target, "target");
      double tx = target.x - geometry.getRing().x;
      double ty = target.y - geometry.getRing().y;
      double tz = target.z - geometry.getRing().z;
      double rho = Math.sqrt(tx * tx + tz * tz);
      double lateral = geometry.getTrunnion().x + geometry.getMuzzle().x;
      if (!Double.isInfinite(rho) && !Double.isNaN(rho) && !(rho <= Math.abs(lateral) + 0.25)) {
         double yaw = Math.atan2(tx, tz) - Math.asin(lateral / rho);
         double forward = Math.sqrt(rho * rho - lateral * lateral);
         double qy = ty - geometry.getTrunnion().y;
         double qz = forward - geometry.getTrunnion().z;
         if (qz <= 0.0) {
            return null;
         } else {
            double sigma = Math.sqrt(qy * qy + qz * qz);
            double rise = geometry.getMuzzle().y;
            if (sigma <= Math.abs(rise)) {
               return null;
            } else {
               double muzzleToTarget = Math.sqrt(sigma * sigma - rise * rise) - geometry.getMuzzle().z;
               if (!(muzzleToTarget >= minMuzzleToTarget)) {
                  return null;
               } else {
                  double pitch = Math.asin(rise / sigma) - Math.atan2(qy, qz);
                  return !Double.isInfinite(yaw) && !Double.isNaN(yaw) && !Double.isInfinite(pitch) && !Double.isNaN(pitch)
                     ? new VehicleSightConvergence.BoreAngles(Math.toDegrees(yaw), Math.toDegrees(pitch))
                     : null;
               }
            }
         }
      } else {
         return null;
      }
   }

   // $VF: synthetic method
   public static VehicleSightConvergence.BoreAngles solveBoreAngles$default(
      VehicleSightConvergence var0, VehicleSightConvergence.TurretBoreGeometry var1, Vec3 var2, double var3, int var5, Object var6
   ) {
      if ((var5 & 4) != 0) {
         var3 = 0.25;
      }

      return var0.solveBoreAngles(var1, var2, var3);
   }

   @NotNull
   public final Vec3 muzzleAt(@NotNull VehicleSightConvergence.TurretBoreGeometry geometry, @NotNull VehicleSightConvergence.BoreAngles angles) {
      Intrinsics.checkNotNullParameter(geometry, "geometry");
      Intrinsics.checkNotNullParameter(angles, "angles");
      double yaw = Math.toRadians(angles.getYawDegrees());
      double pitch = Math.toRadians(angles.getPitchDegrees());
      Vec3 m = geometry.getMuzzle();
      double bx = m.x + geometry.getTrunnion().x;
      double by = m.y * Math.cos(pitch) - m.z * Math.sin(pitch) + geometry.getTrunnion().y;
      double bz = m.y * Math.sin(pitch) + m.z * Math.cos(pitch) + geometry.getTrunnion().z;
      return new Vec3(
         Math.cos(yaw) * bx + Math.sin(yaw) * bz + geometry.getRing().x,
         by + geometry.getRing().y,
         -Math.sin(yaw) * bx + Math.cos(yaw) * bz + geometry.getRing().z
      );
   }

   private final Vec3 origin(Matrix4d matrix) {
      return new Vec3(matrix.m30(), matrix.m31(), matrix.m32());
   }

   private final Vec3 inverseTransform(Matrix4d matrix, Vec3 point) {
      Vector3d local = new Matrix4d((Matrix4dc)matrix).invert().transformPosition(new Vector3d(point.x, point.y, point.z));
      return new Vec3(local.x, local.y, local.z);
   }

   @Nullable
   public final Vec3 borePointNear(@NotNull Vec3 muzzle, @NotNull Vec3 boreDirection, @NotNull Vec3 sightPoint) {
      Intrinsics.checkNotNullParameter(muzzle, "muzzle");
      Intrinsics.checkNotNullParameter(boreDirection, "boreDirection");
      Intrinsics.checkNotNullParameter(sightPoint, "sightPoint");
      if (boreDirection.lengthSqr() <= 1.0E-12) {
         return null;
      } else {
         Vec3 unit = boreDirection.normalize();
         double along = muzzle.vectorTo(sightPoint).dot(unit);
         return !Double.isInfinite(along) && !Double.isNaN(along) && !(along <= 0.0) ? muzzle.add(unit.scale(along)) : null;
      }
   }

   @NotNull
   public final Vec3 elevate(@NotNull Vec3 direction, double elevationDegrees) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      if (elevationDegrees != 0.0 && !Double.isInfinite(elevationDegrees) && !Double.isNaN(elevationDegrees)) {
         Vec3 unit = direction.normalize();
         double horizontal = Math.sqrt(unit.x * unit.x + unit.z * unit.z);
         double pitch = Math.atan2(unit.y, horizontal) + Math.toRadians(elevationDegrees);
         double scale = horizontal > 1.0E-9 ? Math.cos(pitch) / horizontal : 0.0;
         return new Vec3(unit.x * scale, Math.sin(pitch), unit.z * scale);
      } else {
         return direction;
      }
   }

   private final boolean finite(Vec3 value) {
      double var2 = value.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = value.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = value.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private static final VehicleLaserRangefinder.TerrainProbe measure$lambda$0(Level $level, ClipContext $context, Vec3 $origin, Vec3 $end, BlockPos pos) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($origin, "$origin");
      Intrinsics.checkNotNullParameter(pos, "pos");
      VehicleLaserRangefinder.TerrainProbe var10000;
      if (!$level.hasChunkAt(pos)) {
         var10000 = new VehicleLaserRangefinder.TerrainProbe(false, null);
      } else {
         VehicleLaserRangefinder var10003 = VehicleLaserRangefinder.INSTANCE;
         BlockState var10005 = $level.getBlockState(pos);
         Intrinsics.checkNotNullExpressionValue(var10005, "getBlockState(...)");
         BlockGetter var10006 = (BlockGetter)$level;
         Intrinsics.checkNotNull($end);
         var10000 = new VehicleLaserRangefinder.TerrainProbe(true, var10003.clipLaserBlock$superbwarfare($context, var10005, var10006, pos, $origin, $end));
      }

      return var10000;
   }

   private static final boolean turretConvergenceRange$lambda$2(VehicleSightConvergence.TurretSample $sample, Vec3 $sightOrigin, Vec3 $unit, double candidate) {
      Intrinsics.checkNotNullParameter($sample, "$sample");
      Intrinsics.checkNotNullParameter($sightOrigin, "$sightOrigin");
      VehicleSightConvergence var10000 = INSTANCE;
      VehicleSightConvergence.TurretBoreGeometry var10001 = $sample.getGeometry();
      VehicleTransformSnapshot var10002 = $sample.getBase();
      Vec3 var10003 = $sightOrigin.add($unit.scale(candidate));
      Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
      return var10000.solveBoreAngles(var10001, var10002.worldToLocal(var10003), 1.0) != null;
   }

      public static final class BoreAngles {
      private final double yawDegrees;
      private final double pitchDegrees;

      public BoreAngles(double yawDegrees, double pitchDegrees) {
         this.yawDegrees = yawDegrees;
         this.pitchDegrees = pitchDegrees;
      }

      public final double getYawDegrees() {
         return this.yawDegrees;
      }

      public final double getPitchDegrees() {
         return this.pitchDegrees;
      }

      @NotNull
      public final Vec3 localDirection() {
         double yaw = Math.toRadians(this.yawDegrees);
         double pitch = Math.toRadians(this.pitchDegrees);
         double horizontal = Math.cos(pitch);
         return new Vec3(Math.sin(yaw) * horizontal, -Math.sin(pitch), Math.cos(yaw) * horizontal);
      }

      public final double component1() {
         return this.yawDegrees;
      }

      public final double component2() {
         return this.pitchDegrees;
      }

      @NotNull
      public final VehicleSightConvergence.BoreAngles copy(double yawDegrees, double pitchDegrees) {
         return new VehicleSightConvergence.BoreAngles(yawDegrees, pitchDegrees);
      }

      // $VF: synthetic method
      public static VehicleSightConvergence.BoreAngles copy$default(VehicleSightConvergence.BoreAngles var0, double var1, double var3, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.yawDegrees;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.pitchDegrees;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "BoreAngles(yawDegrees=" + this.yawDegrees + ", pitchDegrees=" + this.pitchDegrees + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.yawDegrees);
         return result * 31 + Double.hashCode(this.pitchDegrees);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleSightConvergence.BoreAngles var2)) {
            return false;
         } else {
            return Double.compare(this.yawDegrees, var2.yawDegrees) != 0 ? false : Double.compare(this.pitchDegrees, var2.pitchDegrees) == 0;
         }
      }
   }

      public static final class TurretBoreGeometry {
      @NotNull
      private final Vec3 ring;
      @NotNull
      private final Vec3 trunnion;
      @NotNull
      private final Vec3 muzzle;

      public TurretBoreGeometry(@NotNull Vec3 ring, @NotNull Vec3 trunnion, @NotNull Vec3 muzzle) {
         super();
         Intrinsics.checkNotNullParameter(ring, "ring");
         Intrinsics.checkNotNullParameter(trunnion, "trunnion");
         Intrinsics.checkNotNullParameter(muzzle, "muzzle");
         this.ring = ring;
         this.trunnion = trunnion;
         this.muzzle = muzzle;
      }

      @NotNull
      public final Vec3 getRing() {
         return this.ring;
      }

      @NotNull
      public final Vec3 getTrunnion() {
         return this.trunnion;
      }

      @NotNull
      public final Vec3 getMuzzle() {
         return this.muzzle;
      }
   }

      private static final class TurretSample {
      @NotNull
      private final VehicleTransformSnapshot base;
      @NotNull
      private final VehicleSightConvergence.TurretBoreGeometry geometry;
      @NotNull
      private final Vec3 ringWorld;
      @NotNull
      private final Vec3 trunnionWorld;

      public TurretSample(
         @NotNull VehicleTransformSnapshot base,
         @NotNull VehicleSightConvergence.TurretBoreGeometry geometry,
         @NotNull Vec3 ringWorld,
         @NotNull Vec3 trunnionWorld
      ) {
         super();
         Intrinsics.checkNotNullParameter(base, "base");
         Intrinsics.checkNotNullParameter(geometry, "geometry");
         Intrinsics.checkNotNullParameter(ringWorld, "ringWorld");
         Intrinsics.checkNotNullParameter(trunnionWorld, "trunnionWorld");
         this.base = base;
         this.geometry = geometry;
         this.ringWorld = ringWorld;
         this.trunnionWorld = trunnionWorld;
      }

      @NotNull
      public final VehicleTransformSnapshot getBase() {
         return this.base;
      }

      @NotNull
      public final VehicleSightConvergence.TurretBoreGeometry getGeometry() {
         return this.geometry;
      }

      @NotNull
      public final Vec3 getRingWorld() {
         return this.ringWorld;
      }

      @NotNull
      public final Vec3 getTrunnionWorld() {
         return this.trunnionWorld;
      }
   }
}
