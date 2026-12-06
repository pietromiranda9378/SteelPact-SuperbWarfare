package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightState;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class EliteVehicleDiagnostics {
   @NotNull
   public static final EliteVehicleDiagnostics INSTANCE = new EliteVehicleDiagnostics();

   private EliteVehicleDiagnostics() {
   }

   private final boolean relevant(Entity entity) {
      return entity instanceof VehicleEntity || entity instanceof FastThrowableProjectile;
   }

   @SubscribeEvent
   public static void __sub_loaded_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.loaded(event);
   }

   public final void loaded(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity entity = event.getEntity();
      Level var10000 = entity.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      if (EliteDiagnostics.isEnabled(var10000)) {
         Intrinsics.checkNotNull(entity);
         if (this.relevant(entity)) {
            Object[] var3 = new Object[]{"position", entity.position(), "motion", entity.getDeltaMovement(), "from_disk", event.loadedFromDisk()};
            EliteDiagnostics.record(entity, "lifecycle", "loaded", var3);
            return;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_unloaded_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.unloaded(event);
   }

   public final void unloaded(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity entity = event.getEntity();
      Level var10000 = entity.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      if (EliteDiagnostics.isEnabled(var10000)) {
         Intrinsics.checkNotNull(entity);
         if (this.relevant(entity)) {
            Object[] var3 = new Object[]{"reason", entity.removalReason, "position", entity.position(), "motion", entity.getDeltaMovement()};
            EliteDiagnostics.record(entity, "lifecycle", "unloaded", var3);
            return;
         }
      }
   }

   @JvmStatic
   public static final void vehicle(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Level var10000 = vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      if (EliteDiagnostics.isEnabled(var10000)) {
         if ((vehicle.tickCount + vehicle.getId()) % 20 == 0) {
            for (Entry instruments : (java.util.Set<Entry>)(java.util.Set)vehicle.getGunDataMap().entrySet()) {
               String name = (String)instruments.getKey();
               GunData data = (GunData)instruments.getValue();
               if (data.get(GunProp.BELT_FED)) {
                  Entity var27 = vehicle;
                  Object[] $this$mapTo$iv$iv = new Object[]{
                     "weapon",
                     name,
                     "loaded",
                     data.ammo.get(),
                     "capacity",
                     data.get(GunProp.MAGAZINE),
                     "reserve_synced",
                     data.backupAmmoCount.get(),
                     "remaining_ticks",
                     data.reload.time(),
                     "reload_state",
                     data.reload.state().name(),
                     "reload_revision",
                     data.reload.soundCycleRevision(),
                     "belt_phase",
                     data.projectileBeltPhase.get()
                  };
                  EliteDiagnostics.record(var27, "aircraft_belt", "state_sample", $this$mapTo$iv$iv);
               }
            }
         }

         VehicleFlightStrategy flight = vehicle.resolveVehicleFlightStrategy();
         if (flight != null || (vehicle.tickCount + vehicle.getId()) % 5 == 0) {
            Entity var28 = vehicle;
            Object[] var19 = new Object[]{
               "position",
               vehicle.position(),
               "velocity",
               vehicle.getDeltaMovement(),
               "speed_blocks_per_second",
               vehicle.getDeltaMovement().length() * 20,
               "yaw",
               vehicle.getYRot(),
               "pitch",
               vehicle.getXRot(),
               "roll",
               vehicle.getRoll(),
               "turret_yaw",
               vehicle.getTurretYRot(),
               "turret_pitch",
               vehicle.getTurretXRot(),
               "health",
               vehicle.getHealth(),
               "max_health",
               vehicle.getMaxHealth(),
               "wreck",
               vehicle.isWreck(),
               "on_ground",
               vehicle.onGround(),
               "power",
               vehicle.getPower(),
               "engine",
               vehicle.engineRunning(),
               "passengers",
               null
            };
            ImmutableList var10005 = vehicle.passengers;
            Intrinsics.checkNotNullExpressionValue(vehicle.passengers, "passengers");
            Iterable var21 = (Iterable)var10005;
            byte var16 = 29;
            String var14 = "movement_health";
            String var13 = "vehicle";
            Entity var12 = var28;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var21, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : var21) {
               Entity it = (Entity)item$iv$iv;
               int $i$a$_map_EliteVehicleDiagnostics$vehicle$1 = 0;
               destination$iv$iv.add(it.getUUID());
            }

            List var17 = (List)destination$iv$iv;
            var19[var16] = CollectionsKt.joinToString(var17, ",", "", "", -1, "...", null);
            EliteDiagnostics.record(var12, var13, var14, var19);
            if (flight != null) {
               VehicleFlightInstrumentSnapshot instrumentsx = vehicle.getVehicleFlightInstrumentSnapshot(1.0F);
               Entity var29 = vehicle;
               Object[] var22 = new Object[]{
                  "strategy",
                  flight.getClass().getSimpleName(),
                  "sequence",
                  instrumentsx.getSequence(),
                  "server_tick",
                  instrumentsx.getServerTick(),
                  "rotor_lift",
                  instrumentsx.getRotorLift(),
                  "collective",
                  instrumentsx.getCollective(),
                  "thrust",
                  instrumentsx.getThrust(),
                  "throttle",
                  instrumentsx.getThrottle(),
                  "motion_includes_gravity",
                  instrumentsx.getMotionIncludesGravity()
               };
               EliteDiagnostics.record(var29, "flight", "sample", var22);
               FixedWingFlightStrategy var30 = flight instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)flight : null;
               if ((flight instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)flight : null) != null) {
                  FixedWingFlightState var31 = var30.stateSnapshot();
                  if (var31 != null) {
                     FixedWingFlightState s = var31;
                     $i$f$mapTo = 0;
                     Entity var32 = vehicle;
                     Object[] var26 = new Object[]{
                        "profile",
                        s.getProfileId(),
                        "speed_mps",
                        s.getSpeedMps(),
                        "aoa_degrees",
                        s.getAngleOfAttackDegrees(),
                        "throttle",
                        s.getThrottle(),
                        "afterburner",
                        s.getAfterburnerActive(),
                        "stall",
                        s.getStallActive(),
                        "forward_mps",
                        s.getForwardVelocityMps(),
                        "lateral_mps",
                        s.getLateralVelocityMps(),
                        "vertical_mps",
                        s.getVerticalVelocityMps(),
                        "pressure_pa",
                        s.getDynamicPressurePa(),
                        "lift_coefficient",
                        s.getLiftCoefficient(),
                        "drag_coefficient",
                        s.getDragCoefficient(),
                        "lift_n",
                        s.getLiftForceNewtons(),
                        "drag_n",
                        s.getDragForceNewtons(),
                        "thrust_n",
                        s.getThrustForceNewtons(),
                        "control_effectiveness",
                        s.getControlEffectiveness(),
                        "stall_severity",
                        s.getStallSeverity(),
                        "yaw_deg_s",
                        s.getYawRateDegPerSecond(),
                        "pitch_deg_s",
                        s.getPitchRateDegPerSecond(),
                        "roll_deg_s",
                        s.getRollRateDegPerSecond(),
                        "mass_kg",
                        s.getMassKg(),
                        "max_speed_mps",
                        s.getMaxEngineSpeedMps(),
                        "stall_speed_mps",
                        s.getStallSpeedMps(),
                        "stall_aoa",
                        s.getStallAoADegrees(),
                        "world_speed_envelope_mps",
                        s.getWorldSpeedEnvelopeMps()
                     };
                     EliteDiagnostics.record(var32, "flight", "fixed_wing", var26);
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void projectile(@NotNull FastThrowableProjectile projectile) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      Level var10000 = projectile.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      if (EliteDiagnostics.isEnabled(var10000) && projectile.tickCount % 2 == 0) {
         Entity var4 = null;
         ResolvedProjectileProfile resolved;
         WireGuideMissileEntity guided;
         Object[] var3;
         ResourceLocation var5;
         label43: {
            resolved = ProjectileProfiles.resolve((Entity)projectile);
            guided = projectile instanceof WireGuideMissileEntity ? (WireGuideMissileEntity)projectile : null;
            var4 = (Entity)projectile;
            var3 = new Object[20];
            var3[0] = "profile";
            var3[1] = ProjectileProfiles.profileId((Entity)projectile);
            var3[2] = "round";
            if (resolved != null) {
               ProjectileCombatDescriptor var10005 = resolved.getCombat();
               if (var10005 != null) {
                  var5 = var10005.getRoundId();
                  break label43;
               }
            }

            var5 = null;
         }

         label38: {
            var3[3] = var5;
            var3[4] = "munition_type";
            if (resolved != null) {
               ProjectileCombatDescriptor var6 = resolved.getCombat();
               if (var6 != null) {
                  var5 = var6.getMunitionType();
                  break label38;
               }
            }

            var5 = null;
         }

         var3[5] = var5;
         var3[6] = "position";
         var3[7] = projectile.position();
         var3[8] = "velocity";
         var3[9] = projectile.getDeltaMovement();
         var3[10] = "speed_blocks_per_second";
         var3[11] = projectile.getDeltaMovement().length() * 20;
         var3[12] = "owner";
         Entity var8 = projectile.getOwner();
         var3[13] = var8 != null ? var8.getUUID() : null;
         var3[14] = "age_ticks";
         var3[15] = projectile.tickCount;
         var3[16] = "propulsion_phase";
         var3[17] = guided != null ? guided.guidedPropulsionPhase() : null;
         var3[18] = "relative_speed";
         var3[19] = guided != null ? guided.guidedPropulsionSpeed() : null;
         EliteDiagnostics.record(((Entity)var4), "projectile", "flight", var3);
      }
   }
}
