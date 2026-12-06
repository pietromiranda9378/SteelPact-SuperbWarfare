package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehicleCopies {
   @NotNull
   public static final FarVehicleCopies INSTANCE = new FarVehicleCopies();
   @NotNull
   public static final String SURFACE_DAMAGE_KEY = "sbw_surface_damage";
   @NotNull
   public static final String SECTIONS_KEY = "sbw_sections";
   @NotNull
   public static final String COUNTERMEASURE_KEY = "sbw_cm";
   @NotNull
   private static final FarVehicleCopyRegistry<VehicleEntity, FarVehiclePresentation> copies = new FarVehicleCopyRegistry<>(256);
   @NotNull
   private static final IdentityHashMap<VehicleEntity, Double> visualRadii = new IdentityHashMap<>();

   private FarVehicleCopies() {
   }

   @Nullable
   public final VehicleEntity find(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return copies.find(_a0 -> FarVehicleCopies.find$lambda$0(id, _a0));
   }

   @JvmStatic
   public static final boolean isRadarEmitting(@NotNull FarVehicleSnapshot snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      String var10000 = snapshot.getVisualData().get("sbw_cm");
      if (var10000 == null) {
         return false;
      } else {
         String raw = var10000;
         CharSequence var4 = raw;
         char[] var3 = new char[]{','};
         List parts = StringsKt.split(var4, var3, false, 0);
         return parts.size() >= 4 && Intrinsics.areEqual(parts.get(3), "1");
      }
   }

   @JvmStatic
   public static final boolean isCopy(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return copies.contains(vehicle);
   }

   @JvmStatic
   @Nullable
   public static final FarVehiclePresentation frame(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return copies.get(vehicle);
   }

   public final void register(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide || vehicle.level().getEntity(vehicle.getId()) == vehicle) {
         String var2 = "Failed requirement.";
         throw new IllegalArgumentException(var2.toString());
      } else {
         copies.register(vehicle);
         AircraftTerrainContact var10000 = vehicle.computed().getAircraftTerrainContact();
         if (var10000 != null) {
            AircraftTerrainContact definition = var10000;
            int $i$a$_let_FarVehicleCopies$register$1 = 0;
            AircraftTerrainBox[] var5 = new AircraftTerrainBox[]{definition.getFuselage(), definition.getLandingGear()};
            List boxes = CollectionsKt.listOf(var5);
            Iterator var7 = boxes.iterator();
            if (!var7.hasNext()) {
               throw new NoSuchElementException();
            }

            AircraftTerrainBox it = (AircraftTerrainBox)var7.next();
            int $i$a$_maxOf_FarVehicleCopies$register$1$x$1 = 0;
            double var10 = Math.max(Math.abs(it.getMinimum().x), Math.abs(it.getMaximum().x));

            while (var7.hasNext()) {
               AircraftTerrainBox itx = (AircraftTerrainBox)var7.next();
               int $i$a$_maxOf_FarVehicleCopies$register$1$x$1x = 0;
               double var14 = Math.max(Math.abs(itx.getMinimum().x), Math.abs(itx.getMaximum().x));
               var10 = Math.max(var10, var14);
            }

            Iterator var34 = boxes.iterator();
            if (!var34.hasNext()) {
               throw new NoSuchElementException();
            }

            AircraftTerrainBox itx = (AircraftTerrainBox)var34.next();
            int $i$a$_maxOf_FarVehicleCopies$register$1$y$1 = 0;
            double var20 = Math.max(Math.abs(itx.getMinimum().y), Math.abs(itx.getMaximum().y));

            while (var34.hasNext()) {
               AircraftTerrainBox itxx = (AircraftTerrainBox)var34.next();
               int $i$a$_maxOf_FarVehicleCopies$register$1$y$1x = 0;
               double var24 = Math.max(Math.abs(itxx.getMinimum().y), Math.abs(itxx.getMaximum().y));
               var20 = Math.max(var20, var24);
            }

            Iterator var38 = boxes.iterator();
            if (!var38.hasNext()) {
               throw new NoSuchElementException();
            }

            AircraftTerrainBox itxx = (AircraftTerrainBox)var38.next();
            int $i$a$_maxOf_FarVehicleCopies$register$1$z$1 = 0;
            double var37 = Math.max(Math.abs(itxx.getMinimum().z), Math.abs(itxx.getMaximum().z));

            while (var38.hasNext()) {
               AircraftTerrainBox itxxx = (AircraftTerrainBox)var38.next();
               int $i$a$_maxOf_FarVehicleCopies$register$1$z$1x = 0;
               double var30 = Math.max(Math.abs(itxxx.getMinimum().z), Math.abs(itxxx.getMaximum().z));
               var37 = Math.max(var37, var30);
            }

            visualRadii.put(vehicle, Math.sqrt(var10 * var10 + var20 * var20 + var37 * var37));
         }
      }
   }

   @Nullable
   public final AABB visualBounds(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Double var10000 = visualRadii.get(vehicle);
      if (var10000 != null) {
         double radius = var10000;
         return new AABB(
            vehicle.getX() - radius,
            vehicle.getY() - radius,
            vehicle.getZ() - radius,
            vehicle.getX() + radius,
            vehicle.getY() + radius,
            vehicle.getZ() + radius
         );
      } else {
         return null;
      }
   }

   public final void remove(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      copies.remove(vehicle);
      visualRadii.remove(vehicle);
   }

   public final void clear() {
      copies.clear();
      visualRadii.clear();
   }

   @NotNull
   public final FarVehicleSnapshot capture(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.level().isClientSide) {
         String var29 = "Failed requirement.";
         throw new IllegalArgumentException(var29.toString());
      } else {
         Map var59 = null;
         VehiclePoseSnapshot pose;
         VehicleRenderPartSnapshot parts;
         Float var58;
         label166: {
            VehiclePoseSnapshot partsx = vehicle.getVehiclePoseSnapshot(1.0F);
            Vec3 seat = vehicle.position();
            float weapon = vehicle.getYRot();
            pose = (partsx).copy(partsx.getSequence(), partsx.getServerTick(), weapon, partsx.getBasePitchDegrees(), partsx.getBaseRollDegrees(), partsx.getPitchDegrees(), partsx.getRollDegrees(), partsx.getGroundBias(), partsx.getCollisionStepOffset(), partsx.getCollisionStepVelocity(), seat);
            parts = VehicleRenderPartSnapshot.Companion.capture(vehicle, vehicle.getYRot(), 1.0F);
            int seatx = vehicle.getTurretControllerIndex();
            int weaponx = seatx >= 0 ? vehicle.getSelectedWeapon(seatx) : -1;
            if (!vehicle.isWreck()
               && seatx >= 0
               && weaponx >= 0
               && vehicle.getNthEntity(seatx) instanceof Player
               && Intrinsics.areEqual(vehicle.getGunName(seatx, weaponx), "GrenadeLauncher")) {
               VehicleAimProfile var10000 = vehicle.resolveVehicleAimProfile(seatx, weaponx);
               if ((var10000 != null ? var10000.getChannel() : null) == VehicleAimChannel.TURRET) {
                  var58 = parts.getBarrelPitchDegrees();
                  break label166;
               }
            }

            var58 = null;
         }

         Float agsPitch;
         label155: {
            agsPitch = var58;
            FarVehicleVisualExtension modules = vehicle instanceof FarVehicleVisualExtension ? (FarVehicleVisualExtension)vehicle : null;
            if (modules != null) {
               Map damaged = modules.captureFarRenderVisuals();
               if (damaged != null) {
                  Map flight = MapsKt.toMutableMap(damaged);
                  if (flight != null) {
                     var59 = flight;
                     break label155;
                  }
               }
            }

            var59 = new LinkedHashMap();
         }

         Map visuals = var59;
         visuals.remove("sbw.fixed_wing_controls_v1");
         visuals.remove("sbw_surface_damage");
         visuals.remove("sbw_sections");
         visuals.remove("sbw_cm");
         if (!vehicle.isWreck()) {
            boolean radarOn = vehicle.isRadarEmitting();
            boolean cmAircraft = AircraftCountermeasures.Companion.isAircraft(vehicle);
            if (radarOn || cmAircraft) {
               String encoded = vehicle.getFlareBurstSeq()
                  + ","
                  + vehicle.getChaffBurstSeq()
                  + ","
                  + (vehicle.isChaffEmitting() ? 1 : 0)
                  + ","
                  + (radarOn ? 1 : 0)
                  + ","
                  + RangesKt.coerceIn(vehicle.getChaffLevel(), 0, 12);
               if (visuals.size() < 12) {
                  visuals.put("sbw_cm", encoded);
               }
            }
         }

         String var60 = AircraftDamageSections.brokenModules(vehicle);
         if (var60 != null) {
            String broken = var60;
            int $i$a$_let_FarVehicleCopies$capture$1 = 0;
            byte[] var61 = vehicle.getOverride().getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(var61, "getBytes(...)");
            int var62 = var61.length;
            Iterable sweep = visuals.entrySet();
            int index$iv = var62;
            int accumulator$iv = 0;

            for (Object var16 : sweep) {
               Entry encoded = (Entry)var16;
               int $i$a$_sumOfInt_FarVehicleCopies$capture$1$bytes$1 = 0;
               byte[] var63 = ((String)encoded.getKey()).getBytes(Charsets.UTF_8);
               Intrinsics.checkNotNullExpressionValue(var63, "getBytes(...)");
               int var64 = var63.length;
               byte[] var10001 = ((String)encoded.getValue()).getBytes(Charsets.UTF_8);
               Intrinsics.checkNotNullExpressionValue(var10001, "getBytes(...)");
               int index = var64 + var10001.length;
               accumulator$iv += index;
            }

            int bytes = index$iv + accumulator$iv;
            if (visuals.size() < 12 && bytes + broken.length() + 12 <= 8192) {
               visuals.put("sbw_sections", broken);
            }
         }

         if (!vehicle.isWreck() && vehicle.isFixedWingFlightVehicle()) {
            AircraftSurfaceModules modules = AircraftSurfaceModules.INSTANCE;
            Iterable var38 = AircraftSurfaceModules.ids;
            int initial$iv = 0;
            int $i$f$foldIndexed = 0;
            int index$iv = 0;
            int accumulator$iv = initial$iv;

            for (Object element$iv : var38) {
               int var51 = index$iv++;
               if (var51 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               ResourceLocation id = (ResourceLocation)element$iv;
               int $i$a$_foldIndexed_FarVehicleCopies$capture$damaged$1 = 0;
               accumulator$iv = AircraftSurfaceModules.damaged(vehicle, id) ? accumulator$iv | 1 << var51 : accumulator$iv;
            }

            if (visuals.size() < 11) {
               visuals.put("sbw_surface_damage", String.valueOf(accumulator$iv));
            }

            VehicleFlightInstrumentSnapshot flight = vehicle.getVehicleFlightPresentationSnapshot(1.0F);
            FixedWingControlSurfaceSnapshot controls = flight.getControlSurfaces();
            if (controls != null && controls.getServerTick() == flight.getServerTick()) {
               float var66 = 0.0F;
               label123: {
                  if (vehicle.hasVariableWingSweep()) {
                     float var45 = vehicle.getSynchedWingSweep();
                     if (!Float.isInfinite(var45) && !Float.isNaN(var45)) {
                        var66 = RangesKt.coerceIn(vehicle.getSynchedWingSweep(), 0.0F, 1.0F);
                        break label123;
                     }
                  }

                  var66 = 0.0F;
               }

               float sweep = var66;
               FarFixedWingVisualState var46 = FarFixedWingVisualState.Companion
                  .create(
                     flight.getSequence(),
                     flight.getServerTick(),
                     controls.getElevator(),
                     controls.getAileron(),
                     controls.getRudder(),
                     flight.getThrottle(),
                     controls.getAirbrake(),
                     controls.getAfterburnerActive(),
                     sweep
                  );
               if (var46 != null) {
                  int $i$a$_let_FarVehicleCopies$capture$2 = 0;
                  String encoded = var46.encode();
                  byte[] var67 = vehicle.getOverride().getBytes(Charsets.UTF_8);
                  Intrinsics.checkNotNullExpressionValue(var67, "getBytes(...)");
                  int var68 = var67.length;
                  Iterable var53 = visuals.entrySet();
                  int var54 = var68;
                  int var55 = 0;

                  for (Object var22 : var53) {
                     Entry field = (Entry)var22;
                     int $i$a$_sumOfInt_FarVehicleCopies$capture$2$bytes$1 = 0;
                     byte[] var69 = ((String)field.getKey()).getBytes(Charsets.UTF_8);
                     Intrinsics.checkNotNullExpressionValue(var69, "getBytes(...)");
                     int var70 = var69.length;
                     byte[] var71 = ((String)field.getValue()).getBytes(Charsets.UTF_8);
                     Intrinsics.checkNotNullExpressionValue(var71, "getBytes(...)");
                     int var26 = var70 + var71.length;
                     var55 += var26;
                  }

                  int bytes = var54 + var55;
                  if (visuals.size() < 12 && bytes + encoded.length() + 26 <= 8192) {
                     visuals.put("sbw.fixed_wing_controls_v1", encoded);
                  }
               }
            }
         }

         int var10002 = vehicle.getId();
         String var10003 = vehicle.getUUID().toString();
         Intrinsics.checkNotNullExpressionValue(var10003, "toString(...)");
         String var10004 = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString();
         Intrinsics.checkNotNullExpressionValue(var10004, "toString(...)");
         double var10005 = vehicle.getX();
         double var10006 = vehicle.getY();
         double var10007 = vehicle.getZ();
         float var10008 = vehicle.getYRot();
         float var10009 = vehicle.getXRot();
         float var10010 = vehicle.getRoll();
         int var10011 = vehicle.tickCount;
         String var10012 = pose.encode();
         VehicleRenderPartSnapshot var10013 = VehicleRenderPartSnapshot.copy$default(
            parts, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, agsPitch, 0.0F, 0, 0.0F, false, false, false, 260095, null
         );
         RunningGearRenderState var10014 = RunningGearRenderState.Companion.capture(vehicle, 1.0F);
         float var10015 = vehicle.getPower();
         double var10016 = vehicle.getTargetSpeed();
         double var10017 = vehicle.getDeltaMovement().x;
         double var10018 = vehicle.getDeltaMovement().y;
         double var10019 = vehicle.getDeltaMovement().z;
         float var10020 = vehicle.getPropellerRot();
         float var10021 = vehicle.getGearRot();
         Float[] var34 = new Float[]{
            vehicle.getFlap1LRot(),
            vehicle.getFlap1RRot(),
            vehicle.getFlap1L2Rot(),
            vehicle.getFlap1R2Rot(),
            vehicle.getFlap2LRot(),
            vehicle.getFlap2RRot(),
            vehicle.getFlap3Rot()
         };
         List var10022 = CollectionsKt.listOf(var34);
         List var10023 = CollectionsKt.toList(vehicle.getSelectedWeapon());
         float var10024 = vehicle.getHealth();
         boolean var10025 = vehicle.isWreck();
         boolean var10026 = vehicle.getSympatheticDetonated();
         boolean var10027 = vehicle.getTurretBurned();
         ImmutableList var10028 = vehicle.passengers;
         Intrinsics.checkNotNullExpressionValue(vehicle.passengers, "passengers");
         return new FarVehicleSnapshot(
            var10002,
            var10003,
            var10004,
            var10005,
            var10006,
            var10007,
            var10008,
            var10009,
            var10010,
            var10011,
            var10012,
            var10013,
            var10014,
            var10015,
            var10016,
            var10017,
            var10018,
            var10019,
            var10020,
            var10021,
            var10022,
            var10023,
            var10024,
            var10025,
            var10026,
            var10027,
            !((Collection)var10028).isEmpty(),
            vehicle.getOverride(),
            MapsKt.toMap(visuals),
            vehicle.getAircraftWreckStart(),
            vehicle.getAircraftWreckWings(),
            vehicle.getAircraftWreckMotionX(),
            vehicle.getAircraftWreckMotionY(),
            vehicle.getAircraftWreckMotionZ(),
            vehicle.getAircraftWreckImpactTime(),
            vehicle.onGround()
         );
      }
   }

   public final void apply(@NotNull VehicleEntity vehicle, @NotNull FarVehicleStore.Entry entry, double renderTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(entry, "entry");
      if (!isCopy(vehicle) || !vehicle.level().isClientSide || vehicle.level().getEntity(vehicle.getId()) == vehicle) {
         int $i$a$_require_FarVehicleCopies$apply$1 = 0;
         String var16 = "Far state may only mutate a render copy";
         throw new IllegalArgumentException(var16.toString());
      } else {
         FarVehiclePresentation previousFrame = frame(vehicle);
         FarVehicleStore.Entry segment = FarVehicleStore.Companion.segment(entry, renderTick);
         float alpha = FarVehicleStore.Companion.alpha(segment, renderTick);
         FarVehicleSnapshot s = FarVehicleStore.Companion.interpolate(segment, alpha, entry.getCurrent());
         Vec3 anchor = new Vec3(s.getX(), s.getY(), s.getZ());
         VehiclePoseSnapshot farControls = VehiclePoseSnapshot.Companion.interpolate(segment.getPreviousPose(), segment.getCurrentPose(), alpha);
         float farSweep = s.getYaw();
         VehiclePoseSnapshot pose = (farControls).copy(farControls.getSequence(), farControls.getServerTick(), farSweep, farControls.getBasePitchDegrees(), farControls.getBaseRollDegrees(), farControls.getPitchDegrees(), farControls.getRollDegrees(), farControls.getGroundBias(), farControls.getCollisionStepOffset(), farControls.getCollisionStepVelocity(), anchor);
         FarFixedWingVisualState farControlsx = FarVehicleStore.Companion.fixedWingControls(entry, segment, alpha);
         copies.update(
            vehicle,
            new FarVehiclePresentation(
               s,
               new VehicleChassisPresentation(pose, anchor, s.getYaw(), pose.getServerTick(), alpha, segment.getPreviousPose().getSequence(), segment.getCurrentPose().getSequence(), 2, VehicleChassisPresentation.Mode.REMOTE_INTERPOLATED, 0.0, 0.0, 0.0F),
               farControlsx
            )
         );
         vehicle.setPos(anchor);
         vehicle.xo = s.getX();
         vehicle.yo = s.getY();
         vehicle.zo = s.getZ();
         vehicle.setYRot(s.getYaw());
         vehicle.yRotO = s.getYaw();
         vehicle.setXRot(s.getPitch());
         vehicle.xRotO = s.getPitch();
         vehicle.setRoll(s.getRoll());
         vehicle.setPrevRoll(s.getRoll());
         vehicle.tickCount = s.getAge();
         vehicle.setDeltaMovement(new Vec3(s.getMotionX(), s.getMotionY(), s.getMotionZ()));
         vehicle.setPower(s.getPower());
         vehicle.setTargetSpeed(s.getTargetSpeed());
         vehicle.setTurretYRot(s.getParts().getTurretWorldYawDegrees());
         vehicle.setTurretYRotO(vehicle.getTurretYRot());
         vehicle.setTurretXRot(s.getParts().getTurretPitchDegrees());
         vehicle.setTurretXRotO(vehicle.getTurretXRot());
         vehicle.setGunYRot(s.getParts().getStationYawFromRenderedHullDegrees() + s.getParts().getTurretYawFromRenderedHullDegrees());
         vehicle.setGunYRotO(vehicle.getGunYRot());
         vehicle.setGunXRot(-s.getParts().getStationPitchDegrees());
         vehicle.setGunXRotO(vehicle.getGunXRot());
         vehicle.setLeftWheelRot(s.getRunningGear().getLeftWheelRotation());
         vehicle.setLeftWheelRotO(vehicle.getLeftWheelRot());
         vehicle.setRightWheelRot(s.getRunningGear().getRightWheelRotation());
         vehicle.setRightWheelRotO(vehicle.getRightWheelRot());
         vehicle.setLeftTrack(s.getRunningGear().getLeftTrackPhase());
         vehicle.setLeftTrackO(vehicle.getLeftTrack());
         vehicle.setRightTrack(s.getRunningGear().getRightTrackPhase());
         vehicle.setRightTrackO(vehicle.getRightTrack());
         vehicle.setRudderRot(s.getRunningGear().getRudderRotation());
         vehicle.setRudderRotO(vehicle.getRudderRot());
         vehicle.setPropellerRot(s.getPropeller());
         vehicle.setPropellerRotO(s.getPropeller());
         vehicle.setSynchedPropellerRot(s.getPropeller());
         vehicle.setGearRot(s.getGear());
         vehicle.setSynchedGearRot(s.getGear());
         farSweep = farControlsx != null ? farControlsx.getWingSweep() : 0.0F;
         vehicle.setWingSweep(farSweep);
         vehicle.setWingSweepO(farSweep);
         vehicle.setSynchedWingSweep(farSweep);
         vehicle.setFlap1LRot(s.getFlaps().get(0).floatValue());
         vehicle.setFlap1LRotO(s.getFlaps().get(0).floatValue());
         vehicle.setFlap1RRot(s.getFlaps().get(1).floatValue());
         vehicle.setFlap1RRotO(s.getFlaps().get(1).floatValue());
         vehicle.setFlap1L2Rot(s.getFlaps().get(2).floatValue());
         vehicle.setFlap1L2RotO(s.getFlaps().get(2).floatValue());
         vehicle.setFlap1R2Rot(s.getFlaps().get(3).floatValue());
         vehicle.setFlap1R2RotO(s.getFlaps().get(3).floatValue());
         vehicle.setFlap2LRot(s.getFlaps().get(4).floatValue());
         vehicle.setFlap2LRotO(s.getFlaps().get(4).floatValue());
         vehicle.setFlap2RRot(s.getFlaps().get(5).floatValue());
         vehicle.setFlap2RRotO(s.getFlaps().get(5).floatValue());
         vehicle.setFlap3Rot(s.getFlaps().get(6).floatValue());
         vehicle.setFlap3RotO(s.getFlaps().get(6).floatValue());
         vehicle.setCannonRecoilTime(s.getParts().getCannonRecoilTime());
         vehicle.setCannonRecoilForce(s.getParts().getCannonRecoilForce());
         vehicle.setRecoilShake(s.getParts().getRecoilShake());
         vehicle.setRecoilShakeO(vehicle.getRecoilShake());
         if (!Intrinsics.areEqual(vehicle.getSelectedWeapon(), s.getSelectedWeapons())) {
            vehicle.setSelectedWeapon(s.getSelectedWeapons());
         }

         vehicle.setHealth(s.getHealth());
         vehicle.setWreck(s.getWreck());
         vehicle.setAircraftWreckStart(s.getAircraftWreckStart());
         vehicle.setAircraftWreckWings(s.getAircraftWreckWings());
         vehicle.setAircraftWreckMotionX(s.getAircraftWreckMotionX());
         vehicle.setAircraftWreckMotionY(s.getAircraftWreckMotionY());
         vehicle.setAircraftWreckMotionZ(s.getAircraftWreckMotionZ());
         vehicle.setAircraftWreckImpactTime(s.getAircraftWreckImpactTime());
         vehicle.setOnGround(s.getGrounded());
         vehicle.setSympatheticDetonated(s.getTurretEjected());
         vehicle.setTurretBurned(s.getTurretBurned());
         String modules = this.sectionUpdate$superbwarfare(previousFrame != null ? previousFrame.getSnapshot() : null, s);
         if (modules != null && !Intrinsics.areEqual(vehicle.getEntityData().get(VehicleEntity.MODULE_STATE_SNAPSHOT), modules)) {
            vehicle.getEntityData().set(VehicleEntity.MODULE_STATE_SNAPSHOT, modules);
         }

         String cmValue = s.getVisualData().get("sbw_cm");
         if (!s.getWreck() && cmValue != null) {
            String var20;
            label63: {
               if (previousFrame != null) {
                  FarVehicleSnapshot var10001 = previousFrame.getSnapshot();
                  if (var10001 != null) {
                     Map var19 = var10001.getVisualData();
                     if (var19 != null) {
                        var20 = (String)var19.get("sbw_cm");
                        break label63;
                     }
                  }
               }

               var20 = null;
            }

            if (!Intrinsics.areEqual(cmValue, var20)) {
               label56: {
                  if (previousFrame != null) {
                     FarVehicleSnapshot var21 = previousFrame.getSnapshot();
                     if (var21 != null) {
                        Map var22 = var21.getVisualData();
                        if (var22 != null) {
                           var20 = (String)var22.get("sbw_cm");
                           break label56;
                        }
                     }
                  }

                  var20 = null;
               }

               AircraftCountermeasureEffects.onFarCountermeasures(vehicle, var20, cmValue);
            }
         }

         FarVehicleVisualExtension var10000 = vehicle instanceof FarVehicleVisualExtension ? (FarVehicleVisualExtension)vehicle : null;
         if ((vehicle instanceof FarVehicleVisualExtension ? (FarVehicleVisualExtension)vehicle : null) != null) {
            var10000.applyFarRenderVisuals(s.getVisualData());
         }
      }
   }

   @Nullable
   public final String sectionUpdate$superbwarfare(@Nullable FarVehicleSnapshot previous, @NotNull FarVehicleSnapshot current) {
      Intrinsics.checkNotNullParameter(current, "current");
      String sections = current.getVisualData().get("sbw_sections");
      if (previous != null && Intrinsics.areEqual(previous.getVisualData().get("sbw_sections"), sections)) {
         return null;
      } else {
         String var10000 = sections;
         if (sections == null) {
            var10000 = "";
         }

         return AircraftDamageSections.farModuleSnapshot(var10000);
      }
   }

   private static final boolean find$lambda$0(UUID $id, VehicleEntity it) {
      Intrinsics.checkNotNullParameter($id, "$id");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(it.getUUID(), $id);
   }
}
