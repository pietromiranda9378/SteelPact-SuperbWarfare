package com.atsuishio.superbwarfare.api.vehicle.aim;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleAimLead {
   @NotNull
   public static final VehicleAimLead INSTANCE = new VehicleAimLead();
   public static final double INPUT_TO_SNAPSHOT_TICKS = 2.25;
   public static final double MAX_AGE_TICKS = 10.0;
   public static final double REST_EPSILON_DEGREES = 1.0E-4;
   private static final double MILLISECONDS_PER_TICK = 50.0;

   private VehicleAimLead() {
   }

   public final double ageTicks(int latencyMs) {
      double roundTrip = latencyMs > 0 ? latencyMs / 50.0 : 0.0;
      return RangesKt.coerceIn(3.75 + roundTrip, 0.0, 10.0);
   }

   @NotNull
   public final Vec3 advance(
      @NotNull Vec3 authoritativeWorldBore, @NotNull Vec3 desiredWorldBore, double maxYawRateDegPerTick, double maxPitchRateDegPerTick, double ageTicks
   ) {
      Intrinsics.checkNotNullParameter(authoritativeWorldBore, "authoritativeWorldBore");
      Intrinsics.checkNotNullParameter(desiredWorldBore, "desiredWorldBore");
      VehicleSightConvergence.BoreAngles var10000 = this.angles(authoritativeWorldBore);
      if (var10000 == null) {
         return authoritativeWorldBore;
      } else {
         VehicleSightConvergence.BoreAngles authoritative = var10000;
         var10000 = this.angles(desiredWorldBore);
         if (var10000 == null) {
            return authoritativeWorldBore;
         } else {
            VehicleSightConvergence.BoreAngles desired = var10000;
            VehicleAimLead.Step var13 = this.step(authoritative, desired, maxYawRateDegPerTick * ageTicks, maxPitchRateDegPerTick * ageTicks, null);
            if (var13 == null) {
               return authoritativeWorldBore;
            } else {
               VehicleAimLead.Step step = var13;
               return step.getAngles().localDirection();
            }
         }
      }
   }

   @Nullable
   public final VehicleAimLead.Step step(
      @NotNull VehicleSightConvergence.BoreAngles authoritative,
      @NotNull VehicleSightConvergence.BoreAngles desired,
      double yawBudgetDegrees,
      double pitchBudgetDegrees,
      @Nullable VehicleAimLead.Limits limits
   ) {
      Intrinsics.checkNotNullParameter(authoritative, "authoritative");
      Intrinsics.checkNotNullParameter(desired, "desired");
      return this.replay(authoritative, CollectionsKt.listOf(new VehicleAimLead.Command(desired, 1.0)), yawBudgetDegrees, pitchBudgetDegrees, limits);
   }

   @Nullable
   public final VehicleAimLead.Step replay(
      @NotNull VehicleSightConvergence.BoreAngles authoritative,
      @NotNull List<VehicleAimLead.Command> commands,
      double yawRatePerTick,
      double pitchRatePerTick,
      @Nullable VehicleAimLead.Limits limits
   ) {
      Intrinsics.checkNotNullParameter(authoritative, "authoritative");
      Intrinsics.checkNotNullParameter(commands, "commands");
      VehicleAimLead.Command var10000 = (VehicleAimLead.Command)CollectionsKt.lastOrNull(commands);
      if (var10000 == null) {
         return null;
      } else {
         VehicleAimLead.Command last = var10000;
         if (this.finite(authoritative) && this.finite(last.getAngles())) {
            double yawRate = !Double.isInfinite(yawRatePerTick) && !Double.isNaN(yawRatePerTick) ? RangesKt.coerceAtLeast(yawRatePerTick, 0.0) : 0.0;
            double pitchRate = !Double.isInfinite(pitchRatePerTick) && !Double.isNaN(pitchRatePerTick) ? RangesKt.coerceAtLeast(pitchRatePerTick, 0.0) : 0.0;
            double desiredYaw = this.clampYaw(last.getAngles().getYawDegrees(), limits);
            double desiredPitch = this.clampPitch(last.getAngles().getPitchDegrees(), limits);
            double yawError = Mth.wrapDegrees(desiredYaw - authoritative.getYawDegrees());
            double pitchError = desiredPitch - authoritative.getPitchDegrees();
            if (Math.abs(yawError) <= 1.0E-4 && Math.abs(pitchError) <= 1.0E-4) {
               return null;
            } else {
               double yaw = 0.0;
               double pitch = 0.0;

               for (VehicleAimLead.Command command : commands) {
                  double ticks = command.getTicks();
                  if (!Double.isInfinite(ticks) && !Double.isNaN(ticks) && !(ticks <= 0.0) && this.finite(command.getAngles())) {
                     double targetYaw = Mth.wrapDegrees(this.clampYaw(command.getAngles().getYawDegrees(), limits) - authoritative.getYawDegrees());
                     double targetPitch = this.clampPitch(command.getAngles().getPitchDegrees(), limits) - authoritative.getPitchDegrees();
                     yaw += RangesKt.coerceIn(Mth.wrapDegrees(targetYaw - yaw), -yawRate * ticks, yawRate * ticks);
                     pitch += RangesKt.coerceIn(targetPitch - pitch, -pitchRate * ticks, pitchRate * ticks);
                  }
               }

               double yawStep = RangesKt.coerceIn(yaw, Math.min(0.0, yawError), Math.max(0.0, yawError));
               double pitchStep = RangesKt.coerceIn(pitch, Math.min(0.0, pitchError), Math.max(0.0, pitchError));
               if (yawStep == 0.0 && pitchStep == 0.0) {
                  return null;
               } else {
                  boolean reached = yawStep == yawError && pitchStep == pitchError;
                  double progress = reached ? 1.0 : RangesKt.coerceIn(Math.hypot(yawStep, pitchStep) / Math.hypot(yawError, pitchError), 0.0, 1.0);
                  double pitchReached = pitchStep == pitchError ? desiredPitch : authoritative.getPitchDegrees() + pitchStep;
                  return new VehicleAimLead.Step(new VehicleSightConvergence.BoreAngles(authoritative.getYawDegrees() + yawStep, pitchReached), progress);
               }
            }
         } else {
            return null;
         }
      }
   }

   private final double clampYaw(double yaw, VehicleAimLead.Limits limits) {
      return limits != null && !VehicleAimMath.INSTANCE.isFullYawRange(limits.getMinYaw(), limits.getMaxYaw())
         ? RangesKt.coerceIn(yaw, limits.getMinYaw(), limits.getMaxYaw())
         : yaw;
   }

   private final double clampPitch(double pitch, VehicleAimLead.Limits limits) {
      return limits == null ? pitch : RangesKt.coerceIn(pitch, limits.getMinPitch(), limits.getMaxPitch());
   }

   @Nullable
   public final VehicleAimLead.Lead lead(
      @NotNull VehicleSightConvergence.TurretBoreGeometry geometry,
      @NotNull VehicleSightConvergence.BoreAngles authoritative,
      @NotNull Vec3 authoritativeLocalDirection,
      @NotNull List<VehicleAimLead.Command> commands,
      double yawRatePerTick,
      double pitchRatePerTick,
      @Nullable VehicleAimLead.Limits limits,
      double liveRangeBlocks
   ) {
      Intrinsics.checkNotNullParameter(geometry, "geometry");
      Intrinsics.checkNotNullParameter(authoritative, "authoritative");
      Intrinsics.checkNotNullParameter(authoritativeLocalDirection, "authoritativeLocalDirection");
      Intrinsics.checkNotNullParameter(commands, "commands");
      VehicleAimLead.Step var10000 = this.replay(authoritative, commands, yawRatePerTick, pitchRatePerTick, limits);
      if (var10000 == null) {
         return null;
      } else {
         VehicleAimLead.Step step = var10000;
         Vec3 muzzle = VehicleSightConvergence.INSTANCE.muzzleAt(geometry, step.getAngles());
         Vec3 direction = this.turn(authoritativeLocalDirection, authoritative, step.getAngles());
         if (this.finite(muzzle) && this.finite(direction) && !(direction.lengthSqr() <= 1.0E-12)) {
            Vec3 var10003 = direction.normalize();
            Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
            return new VehicleAimLead.Lead(muzzle, var10003, step.getProgress(), liveRangeBlocks);
         } else {
            return null;
         }
      }
   }

   @Nullable
   public final VehicleSightConvergence.BoreAngles angles(@NotNull Vec3 direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      if (this.finite(direction) && !(direction.lengthSqr() <= 1.0E-12)) {
         double horizontal = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
         return new VehicleSightConvergence.BoreAngles(
            Math.toDegrees(Math.atan2(direction.x, direction.z)), -Math.toDegrees(Math.atan2(direction.y, horizontal))
         );
      } else {
         return null;
      }
   }

   private final Vec3 turn(Vec3 direction, VehicleSightConvergence.BoreAngles from, VehicleSightConvergence.BoreAngles to) {
      Vec3 barrel = this.rotateX(this.rotateY(direction, -from.getYawDegrees()), -from.getPitchDegrees());
      return this.rotateY(this.rotateX(barrel, to.getPitchDegrees()), to.getYawDegrees());
   }

   private final Vec3 rotateY(Vec3 v, double degrees) {
      double r = Math.toRadians(degrees);
      double c = Math.cos(r);
      double s = Math.sin(r);
      return new Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c);
   }

   private final Vec3 rotateX(Vec3 v, double degrees) {
      double r = Math.toRadians(degrees);
      double c = Math.cos(r);
      double s = Math.sin(r);
      return new Vec3(v.x, v.y * c - v.z * s, v.y * s + v.z * c);
   }

   private final boolean finite(VehicleSightConvergence.BoreAngles angles) {
      double var2 = angles.getYawDegrees();
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = angles.getPitchDegrees();
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            return true;
         }
      }

      return false;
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

      public static final class Command {
      @NotNull
      private final VehicleSightConvergence.BoreAngles angles;
      private final double ticks;

      public Command(@NotNull VehicleSightConvergence.BoreAngles angles, double ticks) {
         super();
         Intrinsics.checkNotNullParameter(angles, "angles");
         this.angles = angles;
         this.ticks = ticks;
      }

      @NotNull
      public final VehicleSightConvergence.BoreAngles getAngles() {
         return this.angles;
      }

      public final double getTicks() {
         return this.ticks;
      }
   }

         public static final class Lead {
      @NotNull
      private final Vec3 muzzle;
      @NotNull
      private final Vec3 direction;
      private final double progress;
      private final double liveRangeBlocks;

      public Lead(@NotNull Vec3 muzzle, @NotNull Vec3 direction, double progress, double liveRangeBlocks) {
         super();
         Intrinsics.checkNotNullParameter(muzzle, "muzzle");
         Intrinsics.checkNotNullParameter(direction, "direction");
         this.muzzle = muzzle;
         this.direction = direction;
         this.progress = progress;
         this.liveRangeBlocks = liveRangeBlocks;
      }

      @NotNull
      public final Vec3 getMuzzle() {
         return this.muzzle;
      }

      @NotNull
      public final Vec3 getDirection() {
         return this.direction;
      }

      public final double getProgress() {
         return this.progress;
      }

      public final double getLiveRangeBlocks() {
         return this.liveRangeBlocks;
      }

      public final double pairedRange(@Nullable Double laidRangeBlocks) {
         double live = this.liveRangeBlocks;
         if (laidRangeBlocks != null) {
            double it = laidRangeBlocks.doubleValue();
            int $i$a$_takeIf_VehicleAimLead$Lead$pairedRange$laid$1 = 0;
            Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? laidRangeBlocks : null;
            if (var10000 != null) {
               double laid = var10000;
               if (!Double.isInfinite(live) && !Double.isNaN(live) && !(live <= 0.0)) {
                  if (this.progress >= 1.0) {
                     return live;
                  }

                  if (this.progress <= 0.0) {
                     return laid;
                  }

                  return 1.0 / ((1.0 - this.progress) / laid + this.progress / live);
               }

               return laid;
            }
         }

         return live;
      }
   }

      public static final class Limits {
      private final float minYaw;
      private final float maxYaw;
      private final float minPitch;
      private final float maxPitch;

      public Limits(float minYaw, float maxYaw, float minPitch, float maxPitch) {
         this.minYaw = minYaw;
         this.maxYaw = maxYaw;
         this.minPitch = minPitch;
         this.maxPitch = maxPitch;
      }

      public final float getMinYaw() {
         return this.minYaw;
      }

      public final float getMaxYaw() {
         return this.maxYaw;
      }

      public final float getMinPitch() {
         return this.minPitch;
      }

      public final float getMaxPitch() {
         return this.maxPitch;
      }

      public final float component1() {
         return this.minYaw;
      }

      public final float component2() {
         return this.maxYaw;
      }

      public final float component3() {
         return this.minPitch;
      }

      public final float component4() {
         return this.maxPitch;
      }

      @NotNull
      public final VehicleAimLead.Limits copy(float minYaw, float maxYaw, float minPitch, float maxPitch) {
         return new VehicleAimLead.Limits(minYaw, maxYaw, minPitch, maxPitch);
      }

      // $VF: synthetic method
      public static VehicleAimLead.Limits copy$default(VehicleAimLead.Limits var0, float var1, float var2, float var3, float var4, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.minYaw;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.maxYaw;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.minPitch;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.maxPitch;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Limits(minYaw=" + this.minYaw + ", maxYaw=" + this.maxYaw + ", minPitch=" + this.minPitch + ", maxPitch=" + this.maxPitch + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.minYaw);
         result = result * 31 + Float.hashCode(this.maxYaw);
         result = result * 31 + Float.hashCode(this.minPitch);
         return result * 31 + Float.hashCode(this.maxPitch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimLead.Limits var2)) {
            return false;
         } else if (Float.compare(this.minYaw, var2.minYaw) != 0) {
            return false;
         } else if (Float.compare(this.maxYaw, var2.maxYaw) != 0) {
            return false;
         } else {
            return Float.compare(this.minPitch, var2.minPitch) != 0 ? false : Float.compare(this.maxPitch, var2.maxPitch) == 0;
         }
      }
   }

      public static final class Step {
      @NotNull
      private final VehicleSightConvergence.BoreAngles angles;
      private final double progress;

      public Step(@NotNull VehicleSightConvergence.BoreAngles angles, double progress) {
         super();
         Intrinsics.checkNotNullParameter(angles, "angles");
         this.angles = angles;
         this.progress = progress;
      }

      @NotNull
      public final VehicleSightConvergence.BoreAngles getAngles() {
         return this.angles;
      }

      public final double getProgress() {
         return this.progress;
      }
   }
}
