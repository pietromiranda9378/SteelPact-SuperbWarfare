package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentationTimeline;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleClientPresentationStateOwner {
   @Nullable
   private DefaultVehicleData vehicleAimProfileDataOwner;
   @NotNull
   private final HashMap<Long, VehicleAimProfile> vehicleAimProfileCache = new HashMap<>();
   private int vehiclePoseSequence;
   @NotNull
   private VehiclePoseSnapshot vehiclePosePrevious = VehiclePoseSnapshot.IDENTITY;
   @NotNull
   private VehiclePoseSnapshot vehiclePoseCurrent = VehiclePoseSnapshot.IDENTITY;
   @NotNull
   private String vehiclePosePayload = "";
   private int vehiclePoseClientUpdateTick = Integer.MIN_VALUE;
   @Nullable
   private PendingVehiclePoseAbsolute vehiclePoseAbsolutePending;
   @NotNull
   private final VehicleChassisPresentationTimeline vehicleChassisPresentationTimeline = new VehicleChassisPresentationTimeline();
   @Nullable
   private VehicleChassisPresentation chassisPresentationCache;
   private int chassisPresentationCacheTick = Integer.MIN_VALUE;
   private int chassisPresentationCachePartialBits;
   @NotNull
   private final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> aimPresentationCache = new HashMap<>();
   private int aimPresentationCacheTick = Integer.MIN_VALUE;
   private int aimPresentationCachePartialBits;
   private int aimPresentationCacheEpoch = Integer.MIN_VALUE;
   @NotNull
   private final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> aimPresentationContinuity = new HashMap<>();
   @NotNull
   private final HashMap<AimPresentationCacheKey, Integer> aimPresentationResolvedSequences = new HashMap<>();
   @NotNull
   private final HashSet<AimPresentationCacheKey> aimPresentationTraceCacheHits = new HashSet<>();
   private int aimPresentationContinuityEpoch = Integer.MIN_VALUE;
   @NotNull
   private final LinkedHashMap<AimPresentationCacheKey, AimPresentationAdmissionReason> aimPresentationAdmissionReasons = new LinkedHashMap<>();
   private boolean aimPresentationControllerEpochInitialized;
   @Nullable
   private UUID aimPresentationTurretControllerUuid;
   @Nullable
   private UUID aimPresentationStationControllerUuid;

   @Nullable
   public final DefaultVehicleData getVehicleAimProfileDataOwner() {
      return this.vehicleAimProfileDataOwner;
   }

   public final void setVehicleAimProfileDataOwner(@Nullable DefaultVehicleData var1) {
      this.vehicleAimProfileDataOwner = <set-?>;
   }

   @NotNull
   public final HashMap<Long, VehicleAimProfile> getVehicleAimProfileCache() {
      return this.vehicleAimProfileCache;
   }

   public final int getVehiclePoseSequence() {
      return this.vehiclePoseSequence;
   }

   public final void setVehiclePoseSequence(int var1) {
      this.vehiclePoseSequence = <set-?>;
   }

   @NotNull
   public final VehiclePoseSnapshot getVehiclePosePrevious() {
      return this.vehiclePosePrevious;
   }

   public final void setVehiclePosePrevious(@NotNull VehiclePoseSnapshot var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehiclePosePrevious = <set-?>;
   }

   @NotNull
   public final VehiclePoseSnapshot getVehiclePoseCurrent() {
      return this.vehiclePoseCurrent;
   }

   public final void setVehiclePoseCurrent(@NotNull VehiclePoseSnapshot var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehiclePoseCurrent = <set-?>;
   }

   @NotNull
   public final String getVehiclePosePayload() {
      return this.vehiclePosePayload;
   }

   public final void setVehiclePosePayload(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehiclePosePayload = <set-?>;
   }

   public final int getVehiclePoseClientUpdateTick() {
      return this.vehiclePoseClientUpdateTick;
   }

   public final void setVehiclePoseClientUpdateTick(int var1) {
      this.vehiclePoseClientUpdateTick = <set-?>;
   }

   @Nullable
   public final PendingVehiclePoseAbsolute getVehiclePoseAbsolutePending() {
      return this.vehiclePoseAbsolutePending;
   }

   public final void setVehiclePoseAbsolutePending(@Nullable PendingVehiclePoseAbsolute var1) {
      this.vehiclePoseAbsolutePending = <set-?>;
   }

   @NotNull
   public final VehicleChassisPresentationTimeline getVehicleChassisPresentationTimeline() {
      return this.vehicleChassisPresentationTimeline;
   }

   @Nullable
   public final VehicleChassisPresentation getChassisPresentationCache() {
      return this.chassisPresentationCache;
   }

   public final void setChassisPresentationCache(@Nullable VehicleChassisPresentation var1) {
      this.chassisPresentationCache = <set-?>;
   }

   public final int getChassisPresentationCacheTick() {
      return this.chassisPresentationCacheTick;
   }

   public final void setChassisPresentationCacheTick(int var1) {
      this.chassisPresentationCacheTick = <set-?>;
   }

   public final int getChassisPresentationCachePartialBits() {
      return this.chassisPresentationCachePartialBits;
   }

   public final void setChassisPresentationCachePartialBits(int var1) {
      this.chassisPresentationCachePartialBits = <set-?>;
   }

   @NotNull
   public final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> getAimPresentationCache() {
      return this.aimPresentationCache;
   }

   public final int getAimPresentationCacheTick() {
      return this.aimPresentationCacheTick;
   }

   public final void setAimPresentationCacheTick(int var1) {
      this.aimPresentationCacheTick = <set-?>;
   }

   public final int getAimPresentationCachePartialBits() {
      return this.aimPresentationCachePartialBits;
   }

   public final void setAimPresentationCachePartialBits(int var1) {
      this.aimPresentationCachePartialBits = <set-?>;
   }

   public final int getAimPresentationCacheEpoch() {
      return this.aimPresentationCacheEpoch;
   }

   public final void setAimPresentationCacheEpoch(int var1) {
      this.aimPresentationCacheEpoch = <set-?>;
   }

   @NotNull
   public final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> getAimPresentationContinuity() {
      return this.aimPresentationContinuity;
   }

   @NotNull
   public final HashMap<AimPresentationCacheKey, Integer> getAimPresentationResolvedSequences() {
      return this.aimPresentationResolvedSequences;
   }

   @NotNull
   public final HashSet<AimPresentationCacheKey> getAimPresentationTraceCacheHits() {
      return this.aimPresentationTraceCacheHits;
   }

   public final int getAimPresentationContinuityEpoch() {
      return this.aimPresentationContinuityEpoch;
   }

   public final void setAimPresentationContinuityEpoch(int var1) {
      this.aimPresentationContinuityEpoch = <set-?>;
   }

   @NotNull
   public final LinkedHashMap<AimPresentationCacheKey, AimPresentationAdmissionReason> getAimPresentationAdmissionReasons() {
      return this.aimPresentationAdmissionReasons;
   }

   public final boolean getAimPresentationControllerEpochInitialized() {
      return this.aimPresentationControllerEpochInitialized;
   }

   public final void setAimPresentationControllerEpochInitialized(boolean var1) {
      this.aimPresentationControllerEpochInitialized = <set-?>;
   }

   @Nullable
   public final UUID getAimPresentationTurretControllerUuid() {
      return this.aimPresentationTurretControllerUuid;
   }

   public final void setAimPresentationTurretControllerUuid(@Nullable UUID var1) {
      this.aimPresentationTurretControllerUuid = <set-?>;
   }

   @Nullable
   public final UUID getAimPresentationStationControllerUuid() {
      return this.aimPresentationStationControllerUuid;
   }

   public final void setAimPresentationStationControllerUuid(@Nullable UUID var1) {
      this.aimPresentationStationControllerUuid = <set-?>;
   }
}
