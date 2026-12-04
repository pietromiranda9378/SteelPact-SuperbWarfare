package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.AamTestTargets;
import com.atsuishio.superbwarfare.diagnostics.WarDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleFlightController {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final AircraftWreckFlightStrategy wreckStrategy;
   @Nullable
   private VehicleFlightStrategy activeStrategy;
   private int sequence;
   @NotNull
   private String payload;
   @NotNull
   private VehicleFlightInstrumentSnapshot previous;
   @NotNull
   private VehicleFlightInstrumentSnapshot current;
   private boolean hasSnapshot;
   @Nullable
   private Integer acceptedClientSequence;
   private long acceptedClientServerTick;
   private int clientUpdateTick;
   private int clientPositionInterpolationTicks;
   @Nullable
   private Integer deliveredClientSequence;
   private int interpolatedTick;
   private int interpolatedPartialBits;
   private int interpolatedPreviousSequence;
   private int interpolatedCurrentSequence;
   private int interpolatedDurationTicks;
   @NotNull
   private VehicleFlightInstrumentSnapshot interpolated;
   private boolean motionIncludesGravityThisTick;
   private boolean strategyOwnsAttitudeThisTick;

   public VehicleFlightController(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.wreckStrategy = new AircraftWreckFlightStrategy();
      this.payload = "";
      this.previous = VehicleFlightInstrumentSnapshot.EMPTY;
      this.current = VehicleFlightInstrumentSnapshot.EMPTY;
      this.acceptedClientServerTick = -1L;
      this.clientUpdateTick = Integer.MIN_VALUE;
      this.clientPositionInterpolationTicks = 1;
      this.interpolatedTick = Integer.MIN_VALUE;
      this.interpolatedDurationTicks = 1;
      this.interpolated = VehicleFlightInstrumentSnapshot.EMPTY;
   }

   public final boolean getMotionIncludesGravityThisTick() {
      return this.motionIncludesGravityThisTick;
   }

   public final boolean getStrategyOwnsAttitudeThisTick() {
      return this.strategyOwnsAttitudeThisTick;
   }

   public final void beginTick() {
      this.motionIncludesGravityThisTick = false;
      this.strategyOwnsAttitudeThisTick = false;
   }

   public final boolean apply(@Nullable VehicleFlightStrategy strategy) {
      boolean aircraftWreck = this.vehicle.isWreck()
         && (this.vehicle.getVehicleType() == VehicleType.AIRPLANE || this.vehicle.getVehicleType() == VehicleType.HELICOPTER);
      VehicleFlightStrategy var10001;
      if (!aircraftWreck && AircraftWreckBreakup.mask(this.vehicle) == 0) {
         var10001 = AamTestTargets.flightStrategy(this.vehicle);
         if (var10001 == null) {
            var10001 = WarDiagnostics.flightStrategy(this.vehicle);
            if (var10001 == null) {
               var10001 = strategy;
            }
         }
      } else {
         var10001 = this.wreckStrategy;
      }

      this.transition(var10001);
      if (this.activeStrategy == null) {
         return false;
      } else {
         VehicleFlightStrategy selected = this.activeStrategy;
         this.strategyOwnsAttitudeThisTick = true;
         if (this.vehicle.level().isClientSide) {
            this.consumeClient(this.vehicle.readVehicleFlightInstrumentPayload());
            VehicleFlightInstrumentSnapshot applied = this.interpolateClientSnapshot(0.0F, this.clientPositionInterpolationTicks);
            this.motionIncludesGravityThisTick = applied.getMotionIncludesGravity();
            if (this.hasSnapshot) {
               this.vehicle.applyVehicleFlightMotion(applied.getMotion(), true);
               this.vehicle.applyVehicleFlightAttitude(applied.getBodyYaw(), applied.getBodyPitch(), applied.getBodyRoll());
               this.deliverClientSnapshot(selected);
            }

            return true;
         } else {
            VehicleFlightTickResult result;
            long serverTick;
            FixedWingControlSurfaceSnapshot var10000;
            label50: {
               selected.prepareServer(this.vehicle);
               result = selected.tickServer(this.vehicle, this.vehicle.createVehicleFlightInputContext());
               this.motionIncludesGravityThisTick = result.getMotionIncludesGravity();
               this.vehicle.applyVehicleFlightMotion(result.getMotion(), false);
               this.vehicle.applyVehicleFlightAttitude(result.getBodyYaw(), result.getBodyPitch(), result.getBodyRoll());
               serverTick = this.vehicle.level().getGameTime();
               FixedWingFlightStrategy var8 = selected instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)selected : null;
               if (var8 != null) {
                  FixedWingControlSurfaceSnapshot var9 = var8.controlSurfaceSnapshot();
                  if (var9 != null) {
                     int $i$a$_takeIf_VehicleFlightController$apply$controlSurfaces$1 = 0;
                     var10000 = var9.getServerTick() == serverTick ? var9 : null;
                     break label50;
                  }
               }

               var10000 = null;
            }

            FixedWingControlSurfaceSnapshot controlSurfaces = var10000;
            if (!this.hasPublishableChange(result, controlSurfaces)) {
               return true;
            } else {
               this.sequence++;
               this.previous = this.current;
               this.current = VehicleFlightInstrumentSnapshot.Companion.fromResult(this.sequence, serverTick, result, controlSurfaces);
               this.hasSnapshot = true;
               this.payload = this.current.encode();
               this.vehicle.publishVehicleFlightInstrumentPayload(this.payload);
               return true;
            }
         }
      }
   }

   @NotNull
   public final VehicleFlightInstrumentSnapshot snapshot(float partialTicks) {
      if (!this.vehicle.level().isClientSide) {
         return this.current;
      } else {
         this.consumeClient(this.vehicle.readVehicleFlightInstrumentPayload());
         return this.interpolateClientSnapshot(partialTicks, 1);
      }
   }

   public final void acceptGroundContactPitch(float pitch) {
      if (!this.vehicle.level().isClientSide && this.hasSnapshot) {
         if (this.activeStrategy != null) {
            FixedWingControlSurfaceSnapshot var19 = null;
            VehicleFlightStrategy strategy = this.activeStrategy;
            FixedWingFlightStrategy var10000 = strategy instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)strategy : null;
            if ((strategy instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)strategy : null) != null) {
               var10000.acceptGroundPitch$superbwarfare(pitch);
            }

            long serverTick;
            label49: {
               this.sequence++;
               serverTick = this.vehicle.level().getGameTime();
               var10000 = strategy instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)strategy : null;
               if ((strategy instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)strategy : null) != null) {
                  FixedWingControlSurfaceSnapshot var18 = var10000.controlSurfaceSnapshot();
                  if (var18 != null) {
                     FixedWingControlSurfaceSnapshot var8 = var18;
                     int $i$a$_takeIf_VehicleFlightController$acceptGroundContactPitch$surfaces$1 = 0;
                     var19 = var8.getServerTick() == serverTick ? var8 : null;
                     break label49;
                  }
               }

               var19 = null;
            }

            FixedWingControlSurfaceSnapshot surfaces = var19;
            VehicleFlightInstrumentSnapshot var6 = this.current;
            int var7 = this.sequence;
            Vec3 var10001 = this.vehicle.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
            Vec3 var15 = var10001;
            Double var16 = this.current.getFixedWingSignedLiftG();
            int $i$a$_takeIf_VehicleFlightController$acceptGroundContactPitch$1 = 0;
            boolean var14 = surfaces != null;
            Double it = var14 ? var16 : null;
            this.current = var6.copy(var7, serverTick, var6.getRotorLift(), var6.getCollective(), var6.getThrust(), var6.getThrottle(), var15, var6.getBodyYaw(), pitch, var6.getBodyRoll(), var6.getMotionIncludesGravity(), surfaces, it);
            this.payload = this.current.encode();
            this.vehicle.publishVehicleFlightInstrumentPayload(this.payload);
         }
      }
   }

   @NotNull
   public final VehicleFlightInstrumentSnapshot presentationSnapshot(float partialTicks) {
      if (!this.vehicle.level().isClientSide) {
         return this.current;
      } else {
         this.consumeClient(this.vehicle.readVehicleFlightInstrumentPayload());
         return this.interpolateClientSnapshot(partialTicks - 1.0F, this.clientPositionInterpolationTicks);
      }
   }

   @Nullable
   public final FixedWingControlSurfaceSnapshot controlSurfacePresentationSnapshot(float partialTicks) {
      return !Float.isInfinite(partialTicks) && !Float.isNaN(partialTicks) && this.vehicle.resolveVehicleFlightStrategy() instanceof FixedWingFlightStrategy
         ? this.presentationSnapshot(partialTicks).getControlSurfaces()
         : null;
   }

   private final VehicleFlightInstrumentSnapshot interpolateClientSnapshot(float partialTicks, int durationTicks) {
      if (Float.isInfinite(partialTicks) || Float.isNaN(partialTicks)) {
         return this.current.copy(this.current.getSequence(), this.current.getServerTick(), this.current.getRotorLift(), this.current.getCollective(), this.current.getThrust(), this.current.getThrottle(), this.current.getMotion(), this.current.getBodyYaw(), this.current.getBodyPitch(), this.current.getBodyRoll(), this.current.getMotionIncludesGravity(), null, null);
      } else if (this.previous.getSequence() == this.current.getSequence()) {
         return this.current;
      } else {
         int duration = RangesKt.coerceAtLeast(durationTicks, 1);
         int partialBits = Float.floatToRawIntBits(partialTicks);
         if (this.interpolatedTick == this.vehicle.tickCount
            && this.interpolatedPartialBits == partialBits
            && this.interpolatedPreviousSequence == this.previous.getSequence()
            && this.interpolatedCurrentSequence == this.current.getSequence()
            && this.interpolatedDurationTicks == duration) {
            return this.interpolated;
         } else {
            float alpha = (this.vehicle.tickCount - this.clientUpdateTick + partialTicks) / duration;
            this.interpolated = VehicleFlightInstrumentSnapshot.Companion.interpolate(this.previous, this.current, alpha);
            this.interpolatedTick = this.vehicle.tickCount;
            this.interpolatedPartialBits = partialBits;
            this.interpolatedPreviousSequence = this.previous.getSequence();
            this.interpolatedCurrentSequence = this.current.getSequence();
            this.interpolatedDurationTicks = duration;
            return this.interpolated;
         }
      }
   }

   public final void beginClientPositionInterpolation(int interpolationTicks) {
      if (this.vehicle.level().isClientSide) {
         this.clientPositionInterpolationTicks = RangesKt.coerceAtLeast(interpolationTicks, 1);
         this.interpolatedTick = Integer.MIN_VALUE;
      }
   }

   private final boolean hasPublishableChange(VehicleFlightTickResult result, FixedWingControlSurfaceSnapshot controlSurfaces) {
      if (!this.hasSnapshot) {
         return true;
      } else {
         Double var10000 = result.getFixedWingSignedLiftG();
         if (var10000 != null) {
            Double var4 = var10000;
            double it = var4.doubleValue();
            int $i$a$_takeIf_VehicleFlightController$hasPublishableChange$nextFixedWingSignedLiftG$1 = 0;
            var10000 = controlSurfaces != null ? var4 : null;
         } else {
            var10000 = null;
         }

         Double nextFixedWingSignedLiftG = var10000;
         return !Intrinsics.areEqual(this.current.getFixedWingSignedLiftG(), nextFixedWingSignedLiftG)
            || !this.sameControlSurfaces(this.current.getControlSurfaces(), controlSurfaces)
            || this.quantize(this.current.getRotorLift(), 1000) != this.quantize(result.getRotorLift(), 1000)
            || this.quantize(this.current.getCollective(), 1000) != this.quantize(result.getCollective(), 1000)
            || this.quantize(this.current.getThrust(), 1000) != this.quantize(result.getThrust(), 1000)
            || this.quantize(this.current.getThrottle(), 1000) != this.quantize(result.getThrottle(), 1000)
            || this.quantize(this.current.getMotion().x, 10000) != this.quantize(result.getMotion().x, 10000)
            || this.quantize(this.current.getMotion().y, 10000) != this.quantize(result.getMotion().y, 10000)
            || this.quantize(this.current.getMotion().z, 10000) != this.quantize(result.getMotion().z, 10000)
            || this.quantize(this.current.getBodyYaw(), 1000) != this.quantize(result.getBodyYaw(), 1000)
            || this.quantize(this.current.getBodyPitch(), 1000) != this.quantize(result.getBodyPitch(), 1000)
            || this.quantize(this.current.getBodyRoll(), 1000) != this.quantize(result.getBodyRoll(), 1000)
            || this.current.getMotionIncludesGravity() != result.getMotionIncludesGravity();
      }
   }

   private final boolean sameControlSurfaces(FixedWingControlSurfaceSnapshot previous, FixedWingControlSurfaceSnapshot next) {
      return previous != null && next != null
         ? previous.getElevator() == next.getElevator()
            && previous.getAileron() == next.getAileron()
            && previous.getRudder() == next.getRudder()
            && previous.getAirbrake() == next.getAirbrake()
            && previous.getThrottle() == next.getThrottle()
            && previous.getAfterburnerActive() == next.getAfterburnerActive()
            && previous.getWheelBrakeActive() == next.getWheelBrakeActive()
         : previous == next;
   }

   private final long quantize(double value, int scale) {
      return Math.round(value * scale);
   }

   public final boolean hasClientInstrumentSnapshot() {
      if (!this.vehicle.level().isClientSide) {
         return false;
      } else {
         this.consumeClient(this.vehicle.readVehicleFlightInstrumentPayload());
         return this.hasSnapshot;
      }
   }

   public final void consumeClient(@Nullable String incomingPayload) {
      if (this.vehicle.level().isClientSide) {
         String var10000 = incomingPayload;
         if (incomingPayload == null) {
            var10000 = "";
         }

         String incomingText = var10000;
         if (!Intrinsics.areEqual(incomingText, this.payload)) {
            this.payload = incomingText;
            if (StringsKt.isBlank(incomingText)) {
               this.clearSnapshots();
            } else {
               VehicleFlightInstrumentSnapshot incoming = VehicleFlightInstrumentSnapshot.Companion.decode(incomingText);
               if (incoming == null) {
                  this.previous = this.previous.copy(this.previous.getSequence(), this.previous.getServerTick(), this.previous.getRotorLift(), this.previous.getCollective(), this.previous.getThrust(), this.previous.getThrottle(), this.previous.getMotion(), this.previous.getBodyYaw(), this.previous.getBodyPitch(), this.previous.getBodyRoll(), this.previous.getMotionIncludesGravity(), null, null);
                  this.current = this.current.copy(this.current.getSequence(), this.current.getServerTick(), this.current.getRotorLift(), this.current.getCollective(), this.current.getThrust(), this.current.getThrottle(), this.current.getMotion(), this.current.getBodyYaw(), this.current.getBodyPitch(), this.current.getBodyRoll(), this.current.getMotionIncludesGravity(), null, null);
                  this.interpolatedTick = Integer.MIN_VALUE;
               } else {
                  Integer acceptedSequence = this.acceptedClientSequence;
                  if (acceptedSequence == null || incoming.getSequence() - acceptedSequence > 0 && incoming.getServerTick() >= this.acceptedClientServerTick) {
                     if (!this.hasSnapshot) {
                        this.previous = incoming;
                        this.current = incoming;
                     } else {
                        if (!incoming.isNewerThan(this.current)) {
                           return;
                        }

                        this.previous = this.interpolateClientSnapshot(0.0F, this.clientPositionInterpolationTicks);
                        this.current = incoming;
                     }

                     this.hasSnapshot = true;
                     this.acceptedClientSequence = incoming.getSequence();
                     this.acceptedClientServerTick = incoming.getServerTick();
                     this.clientUpdateTick = this.vehicle.tickCount;
                     this.interpolatedTick = Integer.MIN_VALUE;
                  }
               }
            }
         }
      }
   }

   public final void close() {
      this.transition(null);
      this.clearSnapshots();
   }

   private final void transition(VehicleFlightStrategy next) {
      if (this.activeStrategy != next) {
         boolean replacingStrategy = this.activeStrategy != null;
         if (this.activeStrategy != null) {
            this.activeStrategy.onDeactivated(this.vehicle);
         }

         this.activeStrategy = next;
         this.deliveredClientSequence = null;
         if (replacingStrategy) {
            this.clearSnapshots();
         }

         if (next != null) {
            next.onActivated(this.vehicle);
         }

         if (next == null && !this.vehicle.level().isClientSide && this.payload.length() > 0) {
            this.payload = "";
            this.clearSnapshots();
            this.vehicle.publishVehicleFlightInstrumentPayload("");
         }
      }
   }

   private final void clearSnapshots() {
      this.previous = VehicleFlightInstrumentSnapshot.EMPTY;
      this.current = VehicleFlightInstrumentSnapshot.EMPTY;
      this.hasSnapshot = false;
      this.clientUpdateTick = Integer.MIN_VALUE;
      this.clientPositionInterpolationTicks = 1;
      this.deliveredClientSequence = null;
      this.interpolatedTick = Integer.MIN_VALUE;
   }

   private final void deliverClientSnapshot(VehicleFlightStrategy strategy) {
      if (this.hasSnapshot && (this.deliveredClientSequence == null || this.current.getSequence() != this.deliveredClientSequence)) {
         strategy.onClientInstrumentSnapshot(this.vehicle, this.current);
         this.deliveredClientSequence = this.current.getSequence();
      }
   }
}
