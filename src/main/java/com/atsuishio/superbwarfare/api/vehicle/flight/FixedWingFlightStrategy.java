package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftExternalFuelTanks;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutLoad;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FixedWingFlightStrategy extends VehicleFlightStrategy implements PilotIntentFlightStrategy {
   @NotNull
   public static final FixedWingFlightStrategy.Companion Companion = new FixedWingFlightStrategy.Companion(null);
   @NotNull
   private final FixedWingFlightProfile profile;
   @NotNull
   private final FixedWingHandlingProfile handling;
   @NotNull
   private final VehicleFlightStrategyKind strategyKind;
   @NotNull
   private final FixedWingFlightModel model;
   @NotNull
   private final FixedWingMouseAimController mouseAim;
   @NotNull
   private final FixedWingPilotIntentState pilotIntent;
   private boolean initialized;
   private long lastServerTick;
   @Nullable
   private UUID controllerUuid;
   private double afterburnerRemaining;
   private final boolean limitedAfterburner;
   @Nullable
   private FixedWingControlSurfaceSnapshot surfaceSnapshot;
   @NotNull
   private final FixedWingAfterburnerControl afterburnerControl;
   @NotNull
   private final FixedWingSonicCrossing sonicCrossing;
   private final double afterburnerFuelCostPerTick;
   @Nullable
   private AircraftTerrainContact groundPitchSource;
   private double groundPitchLimit;
   private long cachedTankRevision;
   private int cachedTankBreakup;
   private double cachedExternalFuelLitres;
   private double appliedExtraAfterburnerSec;
   @Nullable
   private FixedWingStoreLoad storeLoadCache;
   private int storeLoadRevision;
   private long storeLoadTick;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final double AIR_DENSITY_KG_PER_M3 = 1.225;

   @JvmOverloads
   public FixedWingFlightStrategy(@NotNull FixedWingFlightProfile profile, @NotNull FixedWingHandlingProfile handling) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(handling, "handling");
      super();
      this.profile = profile;
      this.handling = handling;
      this.strategyKind = VehicleFlightStrategyKind.FIXED_WING;
      this.model = new FixedWingFlightModel(this.handling);
      this.mouseAim = new FixedWingMouseAimController(this.handling);
      this.pilotIntent = new FixedWingPilotIntentState();
      this.lastServerTick = Long.MIN_VALUE;
      Double var10001 = this.profile.getAfterburnerFuelSeconds();
      this.afterburnerRemaining = var10001 != null ? var10001 : 0.0;
      this.limitedAfterburner = this.profile.getAfterburnerFuelSeconds() != null;
      this.afterburnerControl = new FixedWingAfterburnerControl();
      this.sonicCrossing = new FixedWingSonicCrossing();
      this.afterburnerFuelCostPerTick = this.profile.getAfterburnerConsumptionPerSecond() * 0.05;
      this.groundPitchLimit = 18.0;
      this.cachedTankRevision = Long.MIN_VALUE;
      this.cachedTankBreakup = Integer.MIN_VALUE;
   }

   // $VF: synthetic method
   public FixedWingFlightStrategy(FixedWingFlightProfile var1, FixedWingHandlingProfile var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 2) != 0) {
         var2 = FixedWingHandlingProfile.GAME_JET;
      }

      this(var1, var2);
   }

   @NotNull
   public final FixedWingFlightProfile getProfile() {
      return this.profile;
   }

   @NotNull
   public final FixedWingHandlingProfile getHandling() {
      return this.handling;
   }

   @Override
   public boolean acceptIntent(
      @NotNull VehicleEntity vehicle,
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return this.acceptPilotIntent(
         vehicle, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, inversionRequested
      );
   }

   @Nullable
   @Override
   public FixedWingPilotIntentSnapshot intentSnapshot(@NotNull VehicleEntity vehicle, @NotNull Player controller) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return this.pilotIntentSnapshot(vehicle, controller);
   }

   @Override
   public void clearIntentControls() {
      this.clearPilotControls();
   }

   @NotNull
   @Override
   public VehicleFlightStrategyKind getStrategyKind() {
      return this.strategyKind;
   }

   private final void syncExternalFuelTanks(VehicleEntity vehicle) {
      long rev = AircraftArmamentManager.INSTANCE.equipmentRevision$superbwarfare(vehicle);
      int mask = AircraftWreckBreakup.mask(vehicle);
      if (rev != this.cachedTankRevision || mask != this.cachedTankBreakup) {
         this.cachedTankRevision = rev;
         this.cachedTankBreakup = mask;
         double litres = AircraftArmamentManager.externalFuelLitres(vehicle);
         this.cachedExternalFuelLitres = litres;
         if (this.limitedAfterburner) {
            Double var10000 = this.profile.getAfterburnerFuelSeconds();
            double base = var10000 != null ? var10000 : 0.0;
            double nextExtra = AircraftExternalFuelTanks.extraAfterburnerSeconds(litres);
            double delta = nextExtra - this.appliedExtraAfterburnerSec;
            this.afterburnerRemaining = RangesKt.coerceIn(this.afterburnerRemaining + delta, 0.0, base + nextExtra);
            this.appliedExtraAfterburnerSec = nextExtra;
         }
      }
   }

   private final double effectiveAfterburnerFuelCostPerTick() {
      return this.afterburnerFuelCostPerTick * AircraftExternalFuelTanks.fuelBurnMultiplier(this.cachedExternalFuelLitres);
   }

   private final int effectiveEnergyCost(int baseCost) {
      if (baseCost > 0 && !(this.cachedExternalFuelLitres <= 0.0)) {
         double mult = AircraftExternalFuelTanks.fuelBurnMultiplier(this.cachedExternalFuelLitres);
         return Math.max(1, (int)Math.rint(baseCost * mult));
      } else {
         return baseCost;
      }
   }

   public final void observePilotThrottleInput(@NotNull VehicleEntity vehicle, double throttleAxis) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide) {
         Entity controlsEnabled = vehicle.getNthEntity(0);
         Player pilot = controlsEnabled instanceof Player ? (Player)controlsEnabled : null;
         boolean controlsEnabledx = pilot != null
            && pilot.getVehicle() == vehicle
            && pilot.isAlive()
            && !pilot.isSpectator()
            && Intrinsics.areEqual(pilot.getUUID(), this.controllerUuid);
         this.afterburnerControl
            .update(this.model.getThrottle(), throttleAxis, this.afterburnerEligible(vehicle, controlsEnabledx, this.engineAvailability(vehicle)));
      }
   }

   private final boolean afterburnerEligible(VehicleEntity vehicle, boolean controlsEnabled, double engineAvailability) {
      return controlsEnabled
         && !vehicle.isWreck()
         && !vehicle.isInFluidType()
         && this.profile.getAfterburnerEnabled()
         && vehicle.computed().getAfterburner()
         && engineAvailability > 0.0
         && vehicle.hasOperationalPower(this.effectiveEnergyCost(this.handling.getAfterburnerOperationalEnergyPerTick()))
         && (!this.limitedAfterburner || this.afterburnerRemaining > 0.0 && this.afterburnerRemaining >= this.effectiveAfterburnerFuelCostPerTick());
   }

   @Override
   public void onActivated(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.resetFromPhysicalPose(vehicle);
      this.cachedTankRevision = Long.MIN_VALUE;
      this.cachedTankBreakup = Integer.MIN_VALUE;
      this.appliedExtraAfterburnerSec = 0.0;
      Double var10001 = this.profile.getAfterburnerFuelSeconds();
      this.afterburnerRemaining = var10001 != null ? var10001 : 0.0;
      this.syncExternalFuelTanks(vehicle);
   }

   @Override
   public void onDeactivated(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.sonicCrossing.reset();
      this.clearPilotControls();
      this.initialized = false;
      this.lastServerTick = Long.MIN_VALUE;
   }

   public final void clearPilotControls() {
      this.controllerUuid = null;
      this.pilotIntent.clear();
      this.mouseAim.reset();
      this.model.resetControls(true);
      this.afterburnerControl.reset();
      this.surfaceSnapshot = null;
   }

   @NotNull
   @Override
   public VehicleFlightTickResult tickServer(@NotNull VehicleEntity vehicle, @NotNull VehicleFlightInputContext input) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(input, "input");
      if (vehicle.level().isClientSide) {
         int $i$a$_check_FixedWingFlightStrategy$tickServer$1 = 0;
         String var71 = "Fixed-wing dynamics are server-authoritative";
         throw new IllegalStateException(var71.toString());
      } else {
         FixedWingArcade.sync();
         if (!this.initialized
            || this.lastServerTick != Long.MIN_VALUE && input.getServerTick() - this.lastServerTick != 1L
            || this.attitudeDiscontinuous(input)) {
            this.resetFromPhysicalPose(vehicle);
         }

         Player pilot;
         boolean playerControls;
         FixedWingExternalCommand var10000;
         pilot = this.synchronizePilot(vehicle);
         playerControls = pilot != null && input.getOccupied() && !input.getWreck();
         label194:
         if (pilot == null && !input.getWreck()) {
            FixedWingExternalPilot var78 = FixedWingExternalPilot.Companion.of(vehicle);
            if (var78 != null) {
               var10000 = var78.command(vehicle, this, this.model, input);
               if (var10000 != null) {
                  FixedWingExternalCommand var8 = var10000;
                  int $i$a$_takeIf_FixedWingFlightStrategy$tickServer$external$1 = 0;
                  var10000 = var8.valid() ? var8 : null;
                  break label194;
               }
            }

            var10000 = null;
         } else {
            var10000 = null;
         }

         FixedWingExternalCommand external = var10000;
         boolean controlsEnabled = playerControls || external != null;
         if (external != null) {
            this.model.holdThrottle$superbwarfare(external.getThrottle());
         }

         double throttleAxis = external != null ? 0.0 : input.getFixedWingThrottleAxis();
         this.syncExternalFuelTanks(vehicle);
         int energyCost = this.effectiveEnergyCost(this.handling.getOperationalEnergyPerTick());
         boolean propulsionAvailable = !input.getWreck() && !input.getInFluid() && vehicle.hasOperationalPower(energyCost);
         double engineAvailability = propulsionAvailable ? this.engineAvailability(vehicle) : 0.0;
         boolean var80;
         if (external != null) {
            this.afterburnerControl.reset();
            var80 = external.getAfterburner() && this.model.getThrottle() >= 0.999999999 && this.afterburnerEligible(vehicle, true, engineAvailability);
         } else {
            var80 = this.afterburnerControl
               .update(this.model.getThrottle(), throttleAxis, this.afterburnerEligible(vehicle, controlsEnabled, engineAvailability));
         }

         boolean requestedAfterburner = var80;
         double referenceAltitude = (vehicle.getY() - vehicle.level().getSeaLevel()) / this.handling.getSimulationLengthScale();
         double density = FixedWingAtmosphere.densityRatio(referenceAltitude);
         double temperature = FixedWingAtmosphere.temperatureKelvin(referenceAltitude);
         double vx = input.getAirVelocity().x * 20.0;
         double vy = input.getAirVelocity().y * 20.0;
         double vz = input.getAirVelocity().z * 20.0;
         this.mouseAim.update(this.model, this.pilotIntent.sample(input.getServerTick()), playerControls, input.getOnGround(), vx, vy, vz, density);
         this.model.setGroundPitchLimitDegrees(this.groundPitchLimit(vehicle));
         this.model.setAoaLimiterOverride(playerControls && (input.getRawInputBits() & 16384) != 0);
         FixedWingFlightModel var27 = this.model;
         long p0 = input.getServerTick();
         int $i$a$_takeIf_FixedWingFlightStrategy$tickServer$2 = input.getOnGround();
         boolean var31 = external == null && input.getFixedWingAirbrakeRequested();
         FixedWingSurfaceInput var32 = external != null ? external : this.mouseAim;
         FixedWingSurfaceDamage var33 = FixedWingSurfaceDamage.Companion.from(vehicle);
         FixedWingStoreLoad var34 = this.storeLoad(vehicle);
         double var35 = vehicle.hasFixedWingLandingGear() ? 1.0 - vehicle.getSynchedGearRot() : 0.0;
         AircraftTerrainContact var81 = vehicle.computed().getAircraftTerrainContact();
         boolean var82;
         if (var81 != null) {
            AircraftTerrainContact it = var81;
            int $i$a$_let_FixedWingFlightStrategy$tickServer$validStep$1 = 0;
            var82 = it.validWheelContacts() && it.gearDeployed(vehicle.getSynchedGearRot());
         } else {
            var82 = false;
         }

         boolean var37 = var82;
         double var38 = vehicle.hasVariableWingSweep() ? vehicle.getSynchedWingSweep() : 0.0;
         boolean validStep = FixedWingFlightModel.step$default(
            var27,
            p0,
            vx,
            vy,
            vz,
            (boolean)$i$a$_takeIf_FixedWingFlightStrategy$tickServer$2,
            controlsEnabled,
            throttleAxis,
            0.0,
            0.0,
            0.0,
            var31,
            requestedAfterburner,
            false,
            engineAvailability,
            0.0,
            density,
            temperature,
            var32,
            var35,
            var37,
            var33,
            var34,
            var38,
            21376,
            null
         );
         if (!validStep) {
            this.afterburnerControl.reset();
         }

         if (input.getServerTick() % 2L == 0L && pilot != null && EliteDiagnostics.isServerEnabled()) {
            Entity var83 = vehicle;
            Object[] var73 = new Object[]{
               "input_kmh",
               input.getAirVelocity().length() * 72.0,
               "output_kmh",
               this.model.getSpeedMps() * 3.6,
               "grounded",
               input.getOnGround(),
               "throttle",
               this.model.getThrottle(),
               "engine",
               engineAvailability,
               "afterburner",
               this.model.getAfterburnerActive(),
               "thrust",
               this.model.getThrustAccelerationMps2(),
               "wheel_contact_admitted",
               this.model.getRunwayContactAdmitted(),
               "runway_launch_multiplier",
               this.model.getRunwayLaunchMultiplier(),
               "runway_base_horizontal_thrust_mps2",
               this.model.getRunwayBaseHorizontalThrustMps2(),
               "drag",
               this.model.getDragAccelerationMps2(),
               "maneuver_drag",
               this.model.getManeuverDragAccelerationMps2(),
               "valid",
               validStep
            };
            EliteDiagnostics.record(var83, "fixed_wing", "SPEED_STEP", var73);
         }

         if (validStep && !input.getOnGround() && !input.getWreck()) {
            if (this.sonicCrossing.update(this.model.getSpeedMps() * 3.6, input.getServerTick())) {
               FixedWingSonicBoom.INSTANCE.emit(vehicle);
               Entity var84 = vehicle;
               Object[] var74 = new Object[]{"speed_kmh", this.model.getSpeedMps() * 3.6, "threshold_kmh", 350};
               EliteDiagnostics.record(var84, "fixed_wing", "SONIC_BOOM", var74);
            }
         } else {
            this.sonicCrossing.reset();
         }

         if (this.model.getThrustAccelerationMps2() > 0.0) {
            vehicle.consumeOperationalPower(
               this.model.getAfterburnerActive() ? this.effectiveEnergyCost(this.handling.getAfterburnerOperationalEnergyPerTick()) : energyCost
            );
         }

         if (this.model.getAfterburnerActive() && this.limitedAfterburner) {
            this.afterburnerRemaining = Math.max(0.0, this.afterburnerRemaining - this.effectiveAfterburnerFuelCostPerTick());
         }

         this.lastServerTick = input.getServerTick();
         this.initialized = true;
         this.surfaceSnapshot = null;
         Vec3 var85 = new Vec3(this.model.getVelocityX() / 20.0, this.model.getVelocityY() / 20.0, this.model.getVelocityZ() / 20.0);
         double var10001 = this.model.getNormalizedLift();
         double var10002 = this.model.getAngleOfAttackDegrees();
         double var10003 = this.model.getThrustAccelerationMps2() * this.profile.getMassKg();
         double var10004 = this.model.getThrottle();
         float var10005 = (float)this.model.getYawDegrees();
         float var10006 = (float)this.model.getPitchDegrees();
         float var10007 = (float)this.model.getRollDegrees();
         boolean var10008 = true;
         Double var10009;
         if (validStep) {
            Double var75 = this.model.getLiftAccelerationMps2() / this.handling.getGravityMps2();
            double var76 = var75.doubleValue();
            boolean var54 = true;
            float var53 = var10007;
            float var52 = var10006;
            float var51 = var10005;
            double var49 = var10004;
            double var47 = var10003;
            double var45 = var10002;
            double var43 = var10001;
            Vec3 var42 = var85;
            $i$a$_takeIf_FixedWingFlightStrategy$tickServer$2 = 0;
            boolean var55 = !Double.isInfinite(var76) && !Double.isNaN(var76);
            var85 = var42;
            var10001 = var43;
            var10002 = var45;
            var10003 = var47;
            var10004 = var49;
            var10005 = var51;
            var10006 = var52;
            var10007 = var53;
            var10008 = var54;
            var10009 = var55 ? var75 : null;
         } else {
            var10009 = null;
         }

         Double var56 = var10009;
         boolean var57 = var10008;
         float var58 = var10007;
         float var59 = var10006;
         float var60 = var10005;
         double var61 = var10004;
         double var63 = var10003;
         double var65 = var10002;
         double var67 = var10001;
         Vec3 var69 = var85;
         return new VehicleFlightTickResult(var69, var67, var65, var63, var61, var60, var59, var58, var57, var56);
      }
   }

   @Nullable
   public final FixedWingControlSurfaceSnapshot controlSurfaceSnapshot() {
      if (this.lastServerTick == Long.MIN_VALUE) {
         return null;
      } else {
         FixedWingControlSurfaceSnapshot var1 = this.surfaceSnapshot;
         if (var1 != null) {
            int $i$a$_let_FixedWingFlightStrategy$controlSurfaceSnapshot$1 = 0;
            return var1;
         } else {
            var1 = new FixedWingControlSurfaceSnapshot(
               this.lastServerTick,
               (float)this.model.getElevator(),
               (float)this.model.getAileron(),
               (float)this.model.getRudder(),
               (float)this.model.getAirbrake(),
               (float)this.model.getThrottle(),
               this.model.getAfterburnerActive(),
               this.model.getWheelBrakeActive()
            );
            int $i$a$_also_FixedWingFlightStrategy$controlSurfaceSnapshot$2 = 0;
            this.surfaceSnapshot = var1;
            return var1;
         }
      }
   }

   @NotNull
   public final FixedWingFlightState stateSnapshot() {
      double referenceSpeed = this.model.getSpeedMps() / this.handling.getSimulationLengthScale();
      double dynamicPressure = 0.6125 * this.model.getSampledDensityRatio() * referenceSpeed * referenceSpeed;
      double referenceForce = dynamicPressure * this.profile.getReferenceWingAreaM2();
      double liftForce = this.model.getLiftAccelerationMps2() / this.handling.getSimulationLengthScale() * this.profile.getMassKg();
      double dragForce = this.model.getDragAccelerationMps2() / this.handling.getSimulationLengthScale() * this.profile.getMassKg();
      return new FixedWingFlightState(
         this.lastServerTick == Long.MIN_VALUE ? 0L : this.lastServerTick,
         this.model.getSpeedMps(),
         this.model.getAngleOfAttackDegrees(),
         this.model.getThrottle(),
         this.model.getAfterburnerActive(),
         this.model.getStallActive(),
         this.model.getYawDegrees(),
         this.model.getPitchDegrees(),
         this.model.getRollDegrees(),
         this.model.getForwardVelocityMps(),
         this.model.getLateralVelocityMps(),
         this.model.getVerticalVelocityMps(),
         dynamicPressure,
         referenceForce > 1.0E-9 ? liftForce / referenceForce : 0.0,
         referenceForce > 1.0E-9 ? dragForce / referenceForce : 0.0,
         liftForce,
         dragForce,
         this.model.getThrustAccelerationMps2() / this.handling.getSimulationLengthScale() * this.profile.getMassKg(),
         this.handling.getGravityMps2(),
         this.model.getControlEffectiveness(),
         this.model.getStallSeverity(),
         this.model.getYawRateDegreesPerSecond(),
         this.model.getPitchRateDegreesPerSecond(),
         this.model.getRollRateDegreesPerSecond(),
         this.profile.getId(),
         this.profile.getMassKg(),
         this.handling.getMaximumIndicatedSpeedMps(),
         this.handling.getMaximumSpeedMps(),
         this.model.getEffectiveLiftReferenceSpeedMps(),
         this.handling.getStallAngleDegrees(),
         this.handling.getMaximumSpeedMps(),
         0.0,
         this.handling.getStickSensitivity(),
         this.handling.getStickDeadzone(),
         this.handling.getStickResponsePerSecond(),
         this.handling.getAutomaticReturnPerSecond(),
         this.model.getQuaternionX(),
         this.model.getQuaternionY(),
         this.model.getQuaternionZ(),
         this.model.getQuaternionW(),
         this.model.getVirtualPitchTarget(),
         this.model.getVirtualRollTarget(),
         this.model.getAirflowAuthority(),
         this.model.getSideslipDegrees(),
         this.model.getLiftAccelerationMps2(),
         this.model.getDragAccelerationMps2(),
         this.model.getSideDragAccelerationMps2(),
         this.model.getOverspeedDragAccelerationMps2(),
         this.model.getThrustAccelerationMps2(),
         this.model.getPreStepKineticEnergyPerKg(),
         this.model.getPostStepKineticEnergyPerKg(),
         this.model.getStepThrustWorkPerKg(),
         this.model.getStepGravityWorkPerKg(),
         this.model.getStepDragWorkPerKg(),
         this.model.getStepSideWorkPerKg(),
         this.model.getStepLiftWorkPerKg(),
         this.model.getStepGroundResistanceWorkPerKg()
      );
   }

   @JvmOverloads
   public final boolean acceptPilotIntent(
      @NotNull VehicleEntity vehicle,
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      double directionSquared = worldX * worldX + worldY * worldY + worldZ * worldZ;
      if (!Double.isInfinite(directionSquared)
         && !Double.isNaN(directionSquared)
         && (0.998001 <= directionSquared ? directionSquared <= 1.002001 : false)
         && (manualMask & 15) == manualMask) {
         if (screenRollInput != null) {
            float qx = screenRollInput;
            if (Float.isInfinite(qx) || Float.isNaN(qx) || !RangesKt.rangeTo(-1.0F, 1.0F).contains(screenRollInput)) {
               return false;
            }
         }

         if (inversionRequested && screenRollInput == null) {
            return false;
         } else if (vehicle.level().isClientSide
            || controller.getVehicle() != vehicle
            || controller.level() != vehicle.level()
            || vehicle.getNthEntity(0) != controller
            || !controller.isAlive()
            || controller.isSpectator()
            || vehicle.isWreck()) {
            return false;
         } else if (this.synchronizePilot(vehicle) != controller) {
            return false;
         } else {
            double qx = this.model.getQuaternionX();
            double qy = this.model.getQuaternionY();
            double qz = this.model.getQuaternionZ();
            double qw = this.model.getQuaternionW();
            FixedWingPilotIntentState var10000 = this.pilotIntent;
            UUID var10001 = controller.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            boolean accepted = var10000.offer(
               var10001,
               controlEpoch,
               sequence,
               vehicle.level().getGameTime(),
               centerAim ? 2.0 * (qx * qz + qy * qw) : worldX,
               centerAim ? 2.0 * (qy * qz - qx * qw) : worldY,
               centerAim ? 1.0 - 2.0 * (qx * qx + qy * qy) : worldZ,
               manualMask,
               centerAim ? null : screenRollInput,
               firstPerson,
               !centerAim && inversionRequested
            );
            if (accepted && centerAim) {
               this.mouseAim.resetGuidance();
            }

            return accepted;
         }
      } else {
         return false;
      }
   }

   // $VF: synthetic method
   public static boolean acceptPilotIntent$default(
      FixedWingFlightStrategy var0,
      VehicleEntity var1,
      Player var2,
      long var3,
      long var5,
      double var7,
      double var9,
      double var11,
      int var13,
      boolean var14,
      Float var15,
      boolean var16,
      boolean var17,
      int var18,
      Object var19
   ) {
      if (var19 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: acceptPilotIntent");
      } else {
         if ((var18 & 512) != 0) {
            var15 = null;
         }

         if ((var18 & 1024) != 0) {
            var16 = false;
         }

         if ((var18 & 2048) != 0) {
            var17 = false;
         }

         return var0.acceptPilotIntent(var1, var2, var3, var5, var7, var9, var11, var13, var14, var15, var16, var17);
      }
   }

   @Nullable
   public final FixedWingPilotIntentSnapshot pilotIntentSnapshot(@NotNull VehicleEntity vehicle, @NotNull Player controller) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (vehicle.level().isClientSide
         || controller.getVehicle() != vehicle
         || controller.level() != vehicle.level()
         || vehicle.getNthEntity(0) != controller
         || !controller.isAlive()
         || controller.isSpectator()
         || vehicle.isWreck()) {
         return null;
      } else {
         return this.synchronizePilot(vehicle) != controller ? null : this.pilotIntent.snapshot(vehicle.level().getGameTime());
      }
   }

   private final Player synchronizePilot(VehicleEntity vehicle) {
      if (!this.initialized) {
         this.resetFromPhysicalPose(vehicle);
      }

      Entity var4 = vehicle.getNthEntity(0);
      Player var10000 = var4 instanceof Player ? (Player)var4 : null;
      if ((var4 instanceof Player ? (Player)var4 : null) != null) {
         Player var11 = var10000;
         int $i$a$_takeIf_FixedWingFlightStrategy$synchronizePilot$pilot$1 = 0;
         var10000 = var11.getVehicle() == vehicle && var11.isAlive() && !var11.isSpectator() && !vehicle.isWreck() ? var11 : null;
      } else {
         var10000 = null;
      }

      Player pilot = var10000;
      if (!Intrinsics.areEqual(pilot != null ? pilot.getUUID() : null, this.controllerUuid)) {
         this.model.resetControls(true);
         this.mouseAim.reset();
         this.afterburnerControl.reset();
         this.controllerUuid = pilot != null ? pilot.getUUID() : null;
         double qx = this.model.getQuaternionX();
         double qy = this.model.getQuaternionY();
         double qz = this.model.getQuaternionZ();
         double qw = this.model.getQuaternionW();
         this.pilotIntent.bind(this.controllerUuid, 2.0 * (qx * qz + qy * qw), 2.0 * (qy * qz - qx * qw), 1.0 - 2.0 * (qx * qx + qy * qy));
      }

      return pilot;
   }

   private final FixedWingStoreLoad storeLoad(VehicleEntity vehicle) {
      int revision = AircraftArmamentManager.weaponSelectionRevision(vehicle);
      long tick = vehicle.level().getGameTime();
      if (this.storeLoadCache != null) {
         FixedWingStoreLoad it = this.storeLoadCache;
         int $i$a$_let_FixedWingFlightStrategy$storeLoad$1 = 0;
         if (this.storeLoadRevision == revision && tick - this.storeLoadTick < 20L) {
            return it;
         }
      }

      FixedWingFlightStrategy var6 = this;

      FixedWingFlightStrategy $this$storeLoad_u24lambda_u248;
      try {
         $this$storeLoad_u24lambda_u248 = var6;
         int $i$a$_runCatching_FixedWingFlightStrategy$storeLoad$load$1 = 0;
         AircraftLoadoutLoad.Effect effect = FixedWingArcade.storeEffect($this$storeLoad_u24lambda_u248.profile.getMassKg(), AircraftLoadoutLoad.of(vehicle));
         double drag = effect.parasiteDragPerMetre($this$storeLoad_u24lambda_u248.handling.getSimulationLengthScale()) / 1.7057934061994329;
         double var10000 = RangesKt.coerceIn(effect.getThrustScale(), 0.05, 1.0);
         double var10001 = RangesKt.coerceIn(effect.getRollScale(), 0.05, 1.0);
         Double var12 = drag;
         double it = var12.doubleValue();
         double var15 = var10001;
         double var17 = var10000;
         int $i$a$_takeIf_FixedWingFlightStrategy$storeLoad$load$1$1 = 0;
         boolean var22 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0;
         double var23 = (var22 ? var12 : null) != null ? var22 ? var12 : null : 0.0;
         $this$storeLoad_u24lambda_u248 = (FixedWingFlightStrategy)Result.constructor-impl(new FixedWingStoreLoad(var17, var15, var23));
      } catch (Throwable var29) {
         $this$storeLoad_u24lambda_u248 = (FixedWingFlightStrategy)Result.constructor-impl(ResultKt.createFailure(var29));
      }

      FixedWingStoreLoad var33 = FixedWingStoreLoad.CLEAN;
      FixedWingStoreLoad load = (FixedWingStoreLoad)(Result.isFailure-impl($this$storeLoad_u24lambda_u248) ? var33 : $this$storeLoad_u24lambda_u248);
      this.storeLoadCache = load;
      this.storeLoadRevision = revision;
      this.storeLoadTick = tick;
      return load;
   }

   @NotNull
   public final FixedWingStoreLoad currentStoreLoad() {
      return this.model.getStoreLoad();
   }

   private final double engineAvailability(VehicleEntity vehicle) {
      if (!vehicle.getMainEngineDamaged() && !vehicle.getSubEngineDamaged()) {
         double maximum = vehicle.getEngineMaxHealth();
         double main = vehicle.getMainEngineHealth();
         double sub = vehicle.getSubEngineHealth();
         return !Double.isInfinite(maximum)
               && !Double.isNaN(maximum)
               && !(maximum <= 0.0)
               && !Double.isInfinite(main)
               && !Double.isNaN(main)
               && !Double.isInfinite(sub)
               && !Double.isNaN(sub)
            ? RangesKt.coerceIn(Math.min(main, sub) / maximum, 0.0, 1.0)
            : 0.0;
      } else {
         return 0.0;
      }
   }

   private final void resetFromPhysicalPose(VehicleEntity vehicle) {
      this.sonicCrossing.reset();
      this.model.reset(vehicle.getYRot(), vehicle.getXRot(), vehicle.getRoll());
      this.pilotIntent.clear();
      this.mouseAim.reset();
      this.afterburnerControl.reset();
      this.controllerUuid = null;
      this.surfaceSnapshot = null;
      this.initialized = true;
      this.lastServerTick = Long.MIN_VALUE;
   }

   public final double groundGearSettleWeight$superbwarfare(double speedMps) {
      FixedWingTakeoffHandling var10000 = this.handling.getTakeoffHandling();
      double reference = var10000 != null ? var10000.getReferenceSpeedMps() : this.handling.getLiftReferenceSpeedMps();
      return FixedWingGroundAttitude.INSTANCE.settleWeight(speedMps, reference);
   }

   public final void acceptGroundPitch$superbwarfare(double pitchDegrees) {
      this.model.acceptGroundPitch$superbwarfare(pitchDegrees);
   }

   private final double groundPitchLimit(VehicleEntity vehicle) {
      AircraftTerrainContact terrain = vehicle.computed().getAircraftTerrainContact();
      if (terrain != this.groundPitchSource) {
         double var8;
         FixedWingFlightStrategy var10000;
         label19: {
            this.groundPitchSource = terrain;
            var10000 = this;
            if (terrain != null) {
               int $i$a$_takeIf_FixedWingFlightStrategy$groundPitchLimit$1 = 0;
               boolean var7 = terrain.valid();
               var10000 = this;
               AircraftTerrainContact var10001 = var7 ? terrain : null;
               if ((var7 ? terrain : null) != null) {
                  var8 = var10001.groundPitchLimitDegrees();
                  break label19;
               }
            }

            var8 = 18.0;
         }

         var10000.groundPitchLimit = var8;
      }

      return this.groundPitchLimit;
   }

   private final boolean attitudeDiscontinuous(VehicleFlightInputContext input) {
      return VehicleFlightAttitude.INSTANCE
            .separationDegrees(
               (float)input.getBodyYawDegrees(),
               (float)input.getBodyPitchDegrees(),
               (float)input.getBodyRollDegrees(),
               (float)this.model.getYawDegrees(),
               (float)this.model.getPitchDegrees(),
               (float)this.model.getRollDegrees()
            )
         > 45.0;
   }

   @JvmOverloads
   public FixedWingFlightStrategy(@NotNull FixedWingFlightProfile profile) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      this(profile, null, 2, null);
   }

   @JvmOverloads
   public final boolean acceptPilotIntent(
      @NotNull VehicleEntity vehicle,
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptPilotIntent$default(
         this, vehicle, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, false, 2048, null
      );
   }

   @JvmOverloads
   public final boolean acceptPilotIntent(
      @NotNull VehicleEntity vehicle,
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptPilotIntent$default(
         this, vehicle, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, false, false, 3072, null
      );
   }

   @JvmOverloads
   public final boolean acceptPilotIntent(
      @NotNull VehicleEntity vehicle,
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptPilotIntent$default(
         this, vehicle, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, null, false, false, 3584, null
      );
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
