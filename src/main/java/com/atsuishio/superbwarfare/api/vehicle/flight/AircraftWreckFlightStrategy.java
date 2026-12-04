package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftWreckFlightStrategy extends VehicleFlightStrategy {
   @NotNull
   public static final AircraftWreckFlightStrategy.Companion Companion = new AircraftWreckFlightStrategy.Companion(null);
   private int ticks;
   private double initialPitch;
   private double initialRoll;
   public static final double MOMENTUM_RETENTION = 0.9995;

   @Override
   public void onActivated(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.ticks = 0;
   }

   @NotNull
   @Override
   public VehicleFlightTickResult tickServer(@NotNull VehicleEntity vehicle, @NotNull VehicleFlightInputContext input) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(input, "input");
      if (this.ticks == 0) {
         this.initialPitch = input.getBodyPitchDegrees();
         this.initialRoll = input.getBodyRollDegrees();
      }

      Double var13;
      label32: {
         VehicleFlightStrategy gravity = vehicle.resolveVehicleFlightStrategy();
         FixedWingFlightStrategy fixedWing = gravity instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)gravity : null;
         if (fixedWing != null) {
            FixedWingHandlingProfile var10001 = fixedWing.getHandling();
            if (var10001 != null) {
               var13 = var10001.getGravityMps2();
               break label32;
            }
         }

         var13 = null;
      }

      double it = Companion.gravityPerTick$superbwarfare(var13, input.getGravityPerTick());
      int $i$a$_let_AircraftWreckFlightStrategy$tickServer$gravity$1 = 0;
      double gravity = AircraftWreckBreakup.mask(vehicle) != 0 ? RangesKt.coerceAtLeast(it, 0.024516625) : it;
      VehicleFlightTickResult var6 = AircraftFuselageWreck.INSTANCE.step$superbwarfare(vehicle, input, gravity);
      if (var6 != null) {
         $i$a$_let_AircraftWreckFlightStrategy$tickServer$gravity$1 = 0;
         return var6;
      } else {
         AircraftWreckFlightStrategy.Companion var10000 = Companion;
         VehicleFlightInputContext var14 = input.copy(input.getServerTick(), input.getRawInputBits(), input.getMouseInputX(), input.getMouseInputY(), input.getPreviousMotion(), input.getRequestedMotion(), input.getLookDirection(), input.getUpDirection(), input.getEnginePower(), input.getOccupied(), input.getWreck(), input.getHoverMode(), gravity, input.getAirVelocity(), input.getThrottleInput(), input.getPitchInput(), input.getRollInput(), input.getYawInput(), input.getAfterburnerRequested(), input.getBrakeRequested(), input.getOnGround(), input.getInFluid(), input.getBodyYawDegrees(), input.getBodyPitchDegrees(), input.getBodyRollDegrees(), input.getFixedWingThrottleAxis(), input.getFixedWingMousePitchDelta(), input.getFixedWingMouseRollDelta(), input.getFixedWingRudderInput(), input.getFixedWingAfterburnerRequested(), input.getFixedWingAirbrakeRequested(), input.getFixedWingRecenterRequested());
         int var11 = this.ticks++;
         return var10000.step$superbwarfare(
            var14,
            var11,
            (vehicle.getUUID().getLeastSignificantBits() & 1L) == 0L ? 1 : -1,
            vehicle.getSympatheticDetonated(),
            this.initialPitch,
            this.initialRoll,
            vehicle.getUUID().getLeastSignificantBits(),
            AircraftWreckBreakup.mask(vehicle),
            AircraftFuselageWreck.fragmented(vehicle)
         );
      }
   }

         public static final class Companion {
      private Companion() {
      }

      public final double gravityPerTick$superbwarfare(@Nullable Double fixedWingGravityMps2, double legacyPerTick) {
         return RangesKt.coerceAtLeast(fixedWingGravityMps2 != null ? fixedWingGravityMps2 / 400.0 : legacyPerTick, 0.0);
      }

      private final double smooth(double value) {
         double it = RangesKt.coerceIn(value, 0.0, 1.0);
         int $i$a$_let_AircraftWreckFlightStrategy$Companion$smooth$1 = 0;
         return it * it * (3 - 2 * it);
      }

      public final double noseDownIntensity$superbwarfare(double pitchDegrees) {
         return !Double.isInfinite(pitchDegrees) && !Double.isNaN(pitchDegrees) ? this.smooth((Mth.wrapDegrees(pitchDegrees) - 15.0) / 60.0) : 0.0;
      }

      @NotNull
      public final VehicleFlightTickResult step$superbwarfare(
         @NotNull VehicleFlightInputContext input,
         int ticks,
         int direction,
         boolean impacted,
         double initialPitch,
         double initialRoll,
         long seed,
         int detachedWings,
         boolean slideOnGround
      ) {
         Intrinsics.checkNotNullParameter(input, "input");
         boolean grounded = !input.getInFluid() && (impacted || input.getOnGround() && input.getWreck());
         double horizontalRetention = input.getInFluid() ? 0.92 : (detachedWings == 3 ? 0.99 : (detachedWings != 0 ? 0.992 : 0.9995));
         double verticalRetention = input.getInFluid() ? 0.92 : 0.9995;
         Vec3 motion = grounded
            ? (
               slideOnGround
                  ? AircraftFuselageWreck.INSTANCE.hullMotion$superbwarfare(input.getPreviousMotion(), true, false, input.getGravityPerTick())
                  : Vec3.ZERO
            )
            : new Vec3(
               input.getPreviousMotion().x * horizontalRetention,
               input.getPreviousMotion().y * verticalRetention - RangesKt.coerceAtLeast(input.getGravityPerTick(), input.getInFluid() ? 0.018 : 0.0),
               input.getPreviousMotion().z * horizontalRetention
            );
         double instability = this.smooth((ticks - (detachedWings != 0 ? 3.0 : 30.0)) / 45.0);
         double dive = detachedWings == 3
            ? this.smooth((ticks - 10.0) / 65.0)
            : (detachedWings != 0 ? this.smooth((ticks - 30.0) / 85.0) : this.smooth((ticks - 95.0) / 85.0));
         double phase = (seed & 65535L) / 65536.0 * Math.PI * 2;
         double secondPhase = (seed >>> 16 & 65535L) / 65536.0 * Math.PI * 2;
         int handedness = RangesKt.coerceIn(direction, -1, 1);
         double spin = handedness
            * (1.2 + Math.sin(ticks * 0.047 + phase) * 1.7 + Math.sin(ticks * 0.083 + secondPhase) * 0.8)
            * instability
            * (1 - dive * 0.65);
         double wanderingPitch = 12.0 + Math.sin(ticks * 0.043 + secondPhase) * 9.0;
         double coastPitch = initialPitch + Mth.wrapDegrees(wanderingPitch - initialPitch) * instability;
         double targetPitch = coastPitch + Mth.wrapDegrees(82.0 - coastPitch) * dive;
         double pitch = grounded
            ? input.getBodyPitchDegrees()
            : input.getBodyPitchDegrees() + RangesKt.coerceIn(Mth.wrapDegrees(targetPitch - input.getBodyPitchDegrees()), -1.8, 1.8);
         double wanderingRoll = initialRoll + Math.sin(ticks * 0.039 + phase) * 60.0 + Math.sin(ticks * 0.071 + secondPhase) * 38.0;
         double flatRock = RangesKt.coerceIn(Mth.wrapDegrees(wanderingRoll - input.getBodyRollDegrees()), -3.0, 3.0) * instability;

         double wingRoll = switch (detachedWings) {
            case 1 -> 1.0;
            case 2 -> -1.0;
            default -> 0.0;
         };
         double rollStep = wingRoll != 0.0
            ? wingRoll * (1.0 + 5.0 * this.smooth(ticks / 25.0)) + Math.sin(ticks * 0.17 + phase) * 0.4
            : flatRock * (1 - dive) + handedness * 2.5 * dive;
         double roll = grounded ? input.getBodyRollDegrees() : Mth.wrapDegrees(input.getBodyRollDegrees() + rollStep);
         Intrinsics.checkNotNull(motion);
         return new VehicleFlightTickResult(
            motion,
            0.0,
            0.0,
            0.0,
            0.0,
            (float)Mth.wrapDegrees(input.getBodyYawDegrees() + (grounded ? 0.0 : spin)),
            (float)pitch,
            (float)roll,
            true,
            null,
            512,
            null
         );
      }

      // $VF: synthetic method
      public static VehicleFlightTickResult step$superbwarfare$default(
         AircraftWreckFlightStrategy.Companion var0,
         VehicleFlightInputContext var1,
         int var2,
         int var3,
         boolean var4,
         double var5,
         double var7,
         long var9,
         int var11,
         boolean var12,
         int var13,
         Object var14
      ) {
         if ((var13 & 16) != 0) {
            var5 = var1.getBodyPitchDegrees();
         }

         if ((var13 & 32) != 0) {
            var7 = var1.getBodyRollDegrees();
         }

         if ((var13 & 64) != 0) {
            var9 = 0L;
         }

         if ((var13 & 128) != 0) {
            var11 = 0;
         }

         if ((var13 & 256) != 0) {
            var12 = false;
         }

         return var0.step$superbwarfare(var1, var2, var3, var4, var5, var7, var9, var11, var12);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
