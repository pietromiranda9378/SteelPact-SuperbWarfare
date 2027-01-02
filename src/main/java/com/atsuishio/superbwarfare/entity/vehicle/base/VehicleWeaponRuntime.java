package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.api.aircraft.AircraftRocketPodOrder;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolution;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionFailure;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltRound;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.GunShotPairing;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponRuntime {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final Function0<Boolean> shouldEmitNativeSound;
   @NotNull
   private final Function1<String, Integer> executingEventRpm;
   @NotNull
   private final VehicleWeaponStateCache<GunData> weaponState;
   @NotNull
   private final LandingGearFireNotice landingGearFireNotice;
   @Nullable
   private DefaultVehicleData normalizationDataOwner;
   private int normalizationFingerprint;
   @NotNull
   private final Map<Integer, VehicleWeaponRuntime.SelectionCache> selectionCache;
   @NotNull
   private final Pair<Long, List<Integer>>[] clientSelection;

   public VehicleWeaponRuntime(
      @NotNull VehicleEntity vehicle, @NotNull Function0<Boolean> shouldEmitNativeSound, @NotNull Function1<? super String, Integer> executingEventRpm
   ) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(shouldEmitNativeSound, "shouldEmitNativeSound");
      Intrinsics.checkNotNullParameter(executingEventRpm, "executingEventRpm");
      this.vehicle = vehicle;
      this.shouldEmitNativeSound = shouldEmitNativeSound;
      this.executingEventRpm = (Function1<String,Integer>)(Object)(Function1<String,Integer>)(Object)(executingEventRpm);
      this.weaponState = new VehicleWeaponStateCache<>();
      this.landingGearFireNotice = new LandingGearFireNotice();
      this.normalizationFingerprint = Integer.MIN_VALUE;
      this.selectionCache = new LinkedHashMap<>();
      this.clientSelection = new Pair[8];
   }

   @NotNull
   public final ShotResult fire(
      @Nullable LivingEntity living,
      @Nullable String weaponName,
      @Nullable UUID targetEntityUuid,
      @Nullable Vec3 targetPos,
      @NotNull Function0<Boolean> permitsSelectedAttempt
   ) {
      Intrinsics.checkNotNullParameter(permitsSelectedAttempt, "permitsSelectedAttempt");
      return this.fireInternal(living, weaponName, targetEntityUuid, targetPos, permitsSelectedAttempt, true);
   }

   private final ShotResult fireInternal(
      LivingEntity living, String weaponName, UUID targetEntityUuid, Vec3 targetPos, Function0<Boolean> permitsSelectedAttempt, boolean routeRocketPods
   ) {
      Level selectedName = this.vehicle.level();
      ServerLevel serverLevel = selectedName instanceof ServerLevel ? (ServerLevel)selectedName : null;
      String var10000 = weaponName;
      if (weaponName == null) {
         var10000 = this.vehicle.getGunName(this.vehicle.getSeatIndex((Entity)living));
      }

      String selectedNamex = var10000;
      int firingSeat = this.vehicle.getSeatIndex((Entity)living);
      if (firingSeat >= 0 && selectedNamex != null && !this.vehicle.seatWeaponAuthorized(firingSeat, selectedNamex)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, selectedNamex);
      } else if (weaponName != null && this.sharesMountWithSelected(living, weaponName)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, weaponName);
      } else {
         List rocketCandidates = routeRocketPods && selectedNamex != null
            ? AircraftRocketPodOrder.INSTANCE.candidates$superbwarfare(this.vehicle, selectedNamex)
            : null;
         if (rocketCandidates != null) {
            if (weaponName == null && !(Boolean)permitsSelectedAttempt.invoke()) {
               return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, selectedNamex);
            } else {
               ShotResult rejected = ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, selectedNamex);

               for (AircraftRocketPodOrder.Candidate candidate : (java.lang.Iterable<AircraftRocketPodOrder.Candidate>)(rocketCandidates)) {
                  ShotResult result = this.fireInternal(living, candidate.getName(), targetEntityUuid, targetPos, permitsSelectedAttempt, false);
                  if (result.isAccepted()) {
                     AircraftRocketPodOrder.INSTANCE.accepted$superbwarfare(this.vehicle, candidate.getName(), candidate.getSide());
                     return result;
                  }

                  rejected = result;
               }

               return rejected;
            }
         } else if (selectedNamex != null && AircraftStoreWeapons.INSTANCE.mountId(selectedNamex) != null) {
            ShotRejectionReason rejected = this.vehicle.isWreck()
               ? ShotRejectionReason.WRECKED
               : (
                  serverLevel == null
                     ? ShotRejectionReason.NOT_SERVER_AUTHORITY
                     : (
                        this.vehicle.isVehicleActionFireAllowed() && (weaponName != null || permitsSelectedAttempt.invoke())
                           ? null
                           : ShotRejectionReason.ACTION_BLOCKED
                     )
               );
            if (rejected != null) {
               return ShotResult.Companion.rejected(rejected, selectedNamex);
            } else {
               ShotResult var32 = AircraftArmamentManager.tryFireStore(this.vehicle, living, selectedNamex);
               if (var32 == null) {
                  var32 = ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, selectedNamex);
               }

               return var32;
            }
         } else {
            VehicleShotTransaction this_$iv = VehicleShotTransaction.INSTANCE;
            boolean wrecked$iv = this.vehicle.isWreck();
            boolean serverAuthority$iv = serverLevel != null;
            int $i$f$execute = 0;
            ShotResult var29;
            if (wrecked$iv) {
               var29 = ShotResult.Companion.rejected(ShotRejectionReason.WRECKED, weaponName);
            } else if (!serverAuthority$iv) {
               var29 = ShotResult.Companion.rejected(ShotRejectionReason.NOT_SERVER_AUTHORITY, weaponName);
            } else {
               int $i$a$_execute_VehicleWeaponRuntime$fireInternal$1 = 0;
               if (!this.vehicle.isVehicleActionFireAllowed() || weaponName == null && !(Boolean)permitsSelectedAttempt.invoke()) {
                  var29 = ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName);
               } else {
                  $i$a$_execute_VehicleWeaponRuntime$fireInternal$1 = 0;
                  var10000 = weaponName;
                  if (weaponName == null) {
                     var10000 = this.vehicle.getGunName(this.vehicle.getSeatIndex((Entity)living));
                  }

                  String name = var10000;
                  VehicleMuzzleFrame var31 = name == null || this.vehicle.getGunData(name) == null
                     ? null
                     : (weaponName == null ? this.vehicle.resolveMuzzleFrame((Entity)living, 1.0F) : this.vehicle.resolveMuzzleFrame(name, 1.0F));
                  if (var31 == null) {
                     var29 = ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, weaponName);
                  } else {
                     Object context$iv = var31;
                     int $i$a$_execute_VehicleWeaponRuntime$fireInternal$3 = 0;
                     ObjectRef result = new ObjectRef();
                     result.element = ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, ((VehicleMuzzleFrame)context$iv).getWeaponName());
                     this.vehicle.modifyGunData(((VehicleMuzzleFrame)context$iv).getWeaponName(), _a0 -> VehicleWeaponRuntime.fireInternal$lambda$3$lambda$2(result, this, living, serverLevel, (VehicleMuzzleFrame)context$iv, targetEntityUuid, targetPos, _a0));
                     ShotResult result$iv = (ShotResult)result.element;
                     if (result$iv.isAccepted()) {
                        int $i$a$_execute_VehicleWeaponRuntime$fireInternal$4 = 0;
                        this.vehicle
                           .afterShoot(
                              this.vehicle.getGunData(((VehicleMuzzleFrame)context$iv).getWeaponName()), ((VehicleMuzzleFrame)context$iv).getDirection()
                           );
                        if ((Boolean)this.shouldEmitNativeSound.invoke()) {
                           this.vehicle.playShootSound3p(living, ((VehicleMuzzleFrame)context$iv).getWeaponName());
                        }
                     }

                     var29 = result$iv;
                  }
               }
            }

            return var29;
         }
      }
   }

   private final ShotResult performShot(
      LivingEntity living, ServerLevel serverLevel, GunData data, VehicleMuzzleFrame muzzle, UUID targetEntityUuid, Vec3 targetPos
   ) {
      if (!AircraftArmamentManager.allowsWeapon(this.vehicle, muzzle.getWeaponName())) {
         return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName());
      } else {
         PassengerWeaponStationBinding station = this.vehicle.computed().getPassengerWeaponStationBinding();
         if (station != null
            && (Intrinsics.areEqual(muzzle.getWeaponName(), station.getWeaponId()) || station.getWeaponIds().contains(muzzle.getWeaponName()))
            && !station.permitsFire(-this.vehicle.getGunYRot(), -this.vehicle.getGunXRot())) {
            VehicleWeaponShotDiagnostics.recordBoundary(
               this.vehicle, living, muzzle.getWeaponName(), VehicleWeaponShotDiagnostics.Boundary.CAN_SHOOT, "STATION_FIRE_EXCLUSION"
            );
            return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName());
         } else if (!VehicleWeaponRuntimeKt.permitsLandingGearShot(
            data.get(GunProp.REQUIRES_RETRACTED_LANDING_GEAR), this.vehicle.getGearUp(), this.vehicle.getSynchedGearRot()
         )) {
            if (living instanceof ServerPlayer) {
               LandingGearFireNotice var13 = this.landingGearFireNotice;
               UUID var10001 = ((ServerPlayer)living).getUUID();
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               if (var13.shouldNotify(var10001, serverLevel.getGameTime())) {
                  ((ServerPlayer)living)
                     .displayClientMessage((Component)Component.literal("Firing blocked by landing gear").withStyle(ChatFormatting.RED), true);
               }
            }

            VehicleWeaponShotDiagnostics.recordBoundary(
               this.vehicle, living, muzzle.getWeaponName(), VehicleWeaponShotDiagnostics.Boundary.CAN_SHOOT, "LANDING_GEAR_NOT_RETRACTED"
            );
            return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName());
         } else {
            ProjectileBeltResolution belt = data.resolveProjectileBelt();
            if (belt.getStatus() != ProjectileBeltResolutionStatus.INVALID) {
               VehicleEntity var12 = this.vehicle;
               String var14 = muzzle.getWeaponName();
               GunData var16 = belt.getProjectileData();
               if (var16 == null) {
                  var16 = data;
               }

               VehicleWeaponGuidanceContext guidance = var12.captureVehicleWeaponGuidanceContext(living, var14, var16);
               Entity var15 = this.vehicle.getAmmoSupplier();
               Entity var17 = (Entity)living;
               Vec3 var10005 = muzzle.getPosition();
               Vec3 var10006 = muzzle.getDirection();
               double var10008 = this.vehicle.effectiveVehicleWeaponSpread(muzzle.getWeaponName(), data);
               boolean var10012 = (Boolean)this.shouldEmitNativeSound.invoke();
               Vec3 var10013 = muzzle.getEffectPosition();
               Vec3 var10014 = muzzle.getEffectDirection();
               ShotFrameReference var10015 = muzzle.getFrameReference();
               ProjectileBeltRound var10018 = belt.getRound();
               ShootParameters parameters = new ShootParameters(
                  var15,
                  var17,
                  serverLevel,
                  var10005,
                  var10006,
                  data,
                  var10008,
                  true,
                  targetEntityUuid,
                  targetPos,
                  var10012,
                  var10013,
                  var10014,
                  var10015,
                  guidance,
                  belt.getProjectileData(),
                  var10018 != null ? var10018.getTracer() : null
               );
               ShotResult result = GunShotPairing.INSTANCE
                  .<ShotResult>withScheduledRate(
                     parameters, (Integer)this.executingEventRpm.invoke(muzzle.getWeaponName()), () -> VehicleWeaponRuntime.performShot$lambda$5(data, parameters)
                  )
                  .withWeaponName(muzzle.getWeaponName());
               if (result.getReason() == ShotRejectionReason.CANNOT_SHOOT) {
                  VehicleWeaponShotDiagnostics.recordCanShootFailure(this.vehicle, living, muzzle.getWeaponName(), data);
               }

               if (result.isAccepted() && belt.getStatus() == ProjectileBeltResolutionStatus.READY) {
                  data.advanceProjectileBelt(belt.getBarrelSlot());
               }

               return result;
            } else {
               String var18;
               VehicleEntity var10000;
               String var10002;
               VehicleWeaponShotDiagnostics.Boundary var10003;
               label50: {
                  var10000 = this.vehicle;
                  var10002 = muzzle.getWeaponName();
                  var10003 = VehicleWeaponShotDiagnostics.Boundary.BELT;
                  ProjectileBeltResolutionFailure var10004 = belt.getFailure();
                  if (var10004 != null) {
                     var18 = var10004.name();
                     if (var18 != null) {
                        break label50;
                     }
                  }

                  var18 = "INVALID_RESOLUTION";
               }

               VehicleWeaponShotDiagnostics.recordBoundary(var10000, living, var10002, var10003, var18);
               return ShotResult.Companion.rejected(ShotRejectionReason.PROJECTILE_CREATION_FAILED, muzzle.getWeaponName());
            }
         }
      }
   }

   public final void tickWeapons() {
      Map live = this.vehicle.getGunDataMap();
      Map published = this.vehicle.publishedGunDataSnapshot$superbwarfare();
      List pods = AircraftArmamentManager.INSTANCE.gunPodChannels$superbwarfare(this.vehicle, false);
      Set fittedPods = pods.isEmpty() ? SetsKt.emptySet() : CollectionsKt.toHashSet(AircraftGunPodGroups.INSTANCE.equipped(this.vehicle));

      for (Entry var6 : (java.util.Set<Entry>)(java.util.Set)live.entrySet()) {
         String name = (String)var6.getKey();
         GunData data = (GunData)var6.getValue();
         if (!pods.contains(name) || fittedPods.contains(name)) {
            data.vehicleWeaponIdentity = name;
            if (data.get(GunProp.BELT_FED)) {
               int capacity = data.get(GunProp.MAGAZINE).intValue();
               if (capacity > 0) {
                  int var10 = data.ammo.get();
                  if (0 <= var10 ? var10 > capacity : true) {
                     data.ammo.set(RangesKt.coerceIn(data.ammo.get(), 0, capacity));
                  }
               }
            }

            data.tick(this.vehicle, true);
         }
      }

      Map var10000 = WeaponSnapshotPublisher.INSTANCE.changedSnapshot(live, published, GunData::copy);
      if (var10000 != null) {
         Map snapshot = var10000;
         this.vehicle.publishWeaponRuntimeSnapshot$superbwarfare(snapshot);
         this.weaponState.published(snapshot);
      }
   }

   @NotNull
   public final Map<String, GunData> resolveGunDataMap(@NotNull Map<String, GunData> rawMap, @NotNull DefaultVehicleData config) {
      Intrinsics.checkNotNullParameter(rawMap, "rawMap");
      Intrinsics.checkNotNullParameter(config, "config");
      return this.weaponState.resolve(rawMap, config, _a0 -> VehicleWeaponRuntime.resolveGunDataMap$lambda$7(config, rawMap, _a0));
   }

   public final boolean modifyLive(@NotNull String name, @NotNull Consumer<GunData> consumer) {
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      Map live = this.vehicle.getGunDataMap();
      GunData var10000 = (GunData)live.get(name);
      if (var10000 == null) {
         return false;
      } else {
         GunData data = var10000;
         data.vehicleWeaponIdentity = name;
         consumer.accept(data);
         data.save();
         Map published = this.vehicle.publishedGunDataSnapshot$superbwarfare();
         Map var7 = WeaponSnapshotPublisher.INSTANCE.changedSnapshot(live, published, GunData::copy);
         if (var7 == null) {
            return true;
         } else {
            Map snapshot = var7;
            this.vehicle.publishWeaponRuntimeSnapshot$superbwarfare(snapshot);
            this.weaponState.published(snapshot);
            this.selectionCache.clear();
            java.util.Arrays.fill(this.clientSelection, null);
            return true;
         }
      }
   }

   public final void invalidateResolvedGunData() {
      this.weaponState.clear();
      this.selectionCache.clear();
      java.util.Arrays.fill(this.clientSelection, null);
   }

   public final void invalidateConfiguration() {
      this.weaponState.invalidateConfiguration();
      this.selectionCache.clear();
      java.util.Arrays.fill(this.clientSelection, null);
      this.normalizationDataOwner = null;
      this.normalizationFingerprint = Integer.MIN_VALUE;
   }

   private final boolean sharesMountWithSelected(LivingEntity living, String weaponName) {
      int seat = this.vehicle.getSeatIndex((Entity)living);
      if (seat < 0) {
         return false;
      } else {
         String var8;
         label50: {
            GunData var10000 = this.vehicle.getGunData(weaponName);
            if (var10000 != null) {
               DefaultGunData var7 = var10000.getDefault();
               if (var7 != null) {
                  var8 = var7.getMountGroup();
                  break label50;
               }
            }

            var8 = null;
         }

         String group = var8;
         CharSequence selected = group;
         if (selected == null || StringsKt.isBlank(selected)) {
            return false;
         } else {
            var8 = this.vehicle.getGunName(seat);
            if (var8 == null) {
               return false;
            } else {
               String selectedx = var8;
               if (!Intrinsics.areEqual(selectedx, weaponName)) {
                  label34: {
                     GunData var10 = this.vehicle.getGunData(selectedx);
                     if (var10 != null) {
                        DefaultGunData var11 = var10.getDefault();
                        if (var11 != null) {
                           var8 = var11.getMountGroup();
                           break label34;
                        }
                     }

                     var8 = null;
                  }

                  if (Intrinsics.areEqual(var8, group)) {
                     return true;
                  }
               }

               return false;
            }
         }
      }
   }

   @NotNull
   public final List<Integer> validWeaponIndices(int seatIndex) {
      Level level = this.vehicle.level();
      if (level.isClientSide && (0 <= seatIndex ? seatIndex < this.clientSelection.length : false)) {
         long time = level.getGameTime();
         Pair var10000 = this.clientSelection[seatIndex];
         if (this.clientSelection[seatIndex] != null) {
            Pair var7 = var10000;
            int $i$a$_let_VehicleWeaponRuntime$validWeaponIndices$1 = 0;
            long at = ((Number)var7.component1()).longValue();
            List indices = (List)var7.component2();
            if (at == time) {
               return indices;
            }
         }

         List var5 = this.validWeaponIndicesUncached(seatIndex);
         int $i$a$_also_VehicleWeaponRuntime$validWeaponIndices$2 = 0;
         this.clientSelection[seatIndex] = TuplesKt.to(time, var5);
         return var5;
      } else {
         return this.validWeaponIndicesUncached(seatIndex);
      }
   }

   private final List<Integer> validWeaponIndicesUncached(int seatIndex) {
      List weapons = this.vehicle.getWeaponIds(seatIndex);
      boolean aircraft = AircraftArmamentManager.definition(this.vehicle) != null;
      int revision = aircraft ? AircraftArmamentManager.weaponSelectionRevision(this.vehicle) : 0;
      Map liveAmmo = aircraft ? this.vehicle.getGunDataMap() : MapsKt.emptyMap();
      DefaultVehicleData owner = this.vehicle.computed();
      VehicleWeaponRuntime.SelectionCache previous = this.selectionCache.get(seatIndex);
      if (previous != null
         && previous.getTick() == this.vehicle.tickCount
         && previous.getRevision() == revision
         && previous.getOwner() == owner
         && VehicleWeaponRuntimeKt.matchesVehicleWeaponAmmo(previous.getNativeAmmo(), liveAmmo)
         && Intrinsics.areEqual(previous.getWeapons(), weapons)) {
         return previous.getIndices();
      } else {
         List var10000;
         if (aircraft) {
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(liveAmmo.size());
            int $i$f$mapTo = 0;

            for (Entry item$iv$iv : (java.util.Set<Entry>)(java.util.Set)liveAmmo.entrySet()) {
               int $i$a$_map_VehicleWeaponRuntime$validWeaponIndicesUncached$ammo$1 = 0;
               String id = (String)item$iv$iv.getKey();
               GunData gun = (GunData)item$iv$iv.getValue();
               destination$iv$iv.add(TuplesKt.to(id, gun.ammo.get()));
            }

            var10000 = (List)destination$iv$iv;
         } else {
            var10000 = CollectionsKt.emptyList();
         }

         List ammo = var10000;
         Set twins = aircraft && seatIndex == 0 ? AircraftGunPodGroups.INSTANCE.pilotBankTwins(this.vehicle) : SetsKt.emptySet();
         Iterable $this$filter$iv = (Iterable)CollectionsKt.getIndices(weapons);
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            int index = ((Number)element$iv$iv).intValue();
            int $i$a$_filter_VehicleWeaponRuntime$validWeaponIndicesUncached$indices$1 = 0;
            String name = (String)CollectionsKt.getOrNull(weapons, index);
            CharSequence var21 = name;
            if (var21 != null
               && !StringsKt.isBlank(var21)
               && !twins.contains(name)
               && this.vehicle.getGunData(name) != null
               && this.vehicle.seatWeaponAuthorized(seatIndex, name)
               && AircraftArmamentManager.selectableWeapon(this.vehicle, name)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List indices = (List)destination$iv$iv;
         if (0 <= seatIndex ? seatIndex < this.vehicle.getMaxPassengers() : false) {
            Integer var25 = seatIndex;
            this.selectionCache.put(var25, new VehicleWeaponRuntime.SelectionCache(this.vehicle.tickCount, revision, owner, ammo, weapons, indices));
         }

         return indices;
      }
   }

   public final int resolvedPrimaryIndex(int seatIndex, @NotNull List<Integer> ordered) {
      Intrinsics.checkNotNullParameter(ordered, "ordered");
      if (ordered.isEmpty()) {
         return -1;
      } else {
         Integer persisted = (Integer)CollectionsKt.getOrNull(this.vehicle.getSelectedWeapon(), seatIndex);
         if (persisted != null) {
            int it = persisted.intValue();
            int $i$a$_takeIf_VehicleWeaponRuntime$resolvedPrimaryIndex$1 = 0;
            Integer var10000 = ordered.contains(it) ? persisted : null;
            if (var10000 != null) {
               return var10000;
            }
         }

         return ((Number)CollectionsKt.first(ordered)).intValue();
      }
   }

   @Nullable
   public final Integer resolvedSecondaryIndex(int seatIndex, @NotNull List<Integer> ordered, int primaryIndex) {
      Intrinsics.checkNotNullParameter(ordered, "ordered");
      if (ordered.size() >= 2 && ordered.contains(primaryIndex)) {
         Integer persisted = (Integer)CollectionsKt.getOrNull(this.vehicle.getSecondaryWeapon(), seatIndex);
         if (persisted != null) {
            int it = persisted.intValue();
            int $i$a$_takeIf_VehicleWeaponRuntime$resolvedSecondaryIndex$1 = 0;
            Integer var10000 = ordered.contains(it) && it != primaryIndex ? persisted : null;
            if (var10000 != null) {
               return var10000;
            }
         }

         Iterable $this$firstOrNull$iv = ordered;
         int $i$f$firstOrNull = 0;

         for (Object element$iv : $this$firstOrNull$iv) {
            int it = ((Number)element$iv).intValue();
            int $i$a$_firstOrNull_VehicleWeaponRuntime$resolvedSecondaryIndex$2 = 0;
            if (it != primaryIndex) {
               return (Integer)element$iv;
            }
         }

         return (Integer)null;
      } else {
         return null;
      }
   }

   public final int selectedWeaponIndex(int seatIndex) {
      if (this.vehicle.level().isClientSide) {
         Integer var10000 = (Integer)CollectionsKt.getOrNull(this.vehicle.getSelectedWeapon(), seatIndex);
         int persisted = var10000 != null ? var10000 : -1;
         if (persisted >= 0) {
            ImmutableList var10 = this.vehicle.passengers;
            Intrinsics.checkNotNullExpressionValue(this.vehicle.passengers, "passengers");
            Iterable $this$none$iv = (Iterable)var10;
            int $i$f$none = 0;
            boolean var11;
            if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
               var11 = true;
            } else {
               Iterator var5 = $this$none$iv.iterator();

               while (true) {
                  if (!var5.hasNext()) {
                     var11 = true;
                     break;
                  }

                  Object element$iv = var5.next();
                  Entity it = (Entity)element$iv;
                  int $i$a$_none_VehicleWeaponRuntime$selectedWeaponIndex$1 = 0;
                  if (it instanceof Player && ((Player)it).isLocalPlayer()) {
                     var11 = false;
                     break;
                  }
               }
            }

            if (var11) {
               return persisted;
            }
         }
      }

      List ordered = this.validWeaponIndices(seatIndex);
      return this.resolvedPrimaryIndex(seatIndex, ordered);
   }

   @Nullable
   public final Integer secondaryWeaponIndex(int seatIndex) {
      List ordered = this.validWeaponIndices(seatIndex);
      return ordered.size() < 2 ? null : this.resolvedSecondaryIndex(seatIndex, ordered, this.resolvedPrimaryIndex(seatIndex, ordered));
   }

   public final boolean setWeaponSlotIndex(int seatIndex, @NotNull VehicleWeaponSlot slot, int targetWeaponIndex) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      List ordered = this.validWeaponIndices(seatIndex);
      if (!ordered.isEmpty() && ordered.contains(targetWeaponIndex)) {
         int oldPrimary = this.resolvedPrimaryIndex(seatIndex, ordered);
         Integer oldSecondary = this.resolvedSecondaryIndex(seatIndex, ordered, oldPrimary);
         if (oldPrimary < 0) {
            return false;
         } else {
            int nextPrimary = 0;
            Integer nextSecondary = null;
            switch (slot) {
               case PRIMARY:
                  nextPrimary = targetWeaponIndex;
                  Integer var10000;
                  if (oldSecondary != null && targetWeaponIndex == oldSecondary) {
                     Integer var9 = oldPrimary;
                     int it = var9.intValue();
                     int $i$a$_takeIf_VehicleWeaponRuntime$setWeaponSlotIndex$1 = 0;
                     var10000 = it >= 0 ? var9 : null;
                  } else if (oldSecondary != null) {
                     int it = oldSecondary.intValue();
                     int $i$a$_takeIf_VehicleWeaponRuntime$setWeaponSlotIndex$2 = 0;
                     var10000 = it != targetWeaponIndex ? oldSecondary : null;
                  } else {
                     var10000 = null;
                  }

                  nextSecondary = var10000;
                  break;
               case SECONDARY:
                  if (targetWeaponIndex == oldPrimary) {
                     if (oldSecondary == null) {
                        return false;
                     }

                     nextPrimary = oldSecondary;
                     nextSecondary = oldPrimary;
                  } else {
                     nextPrimary = oldPrimary;
                     nextSecondary = targetWeaponIndex;
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            return nextSecondary != null && nextPrimary == nextSecondary ? false : this.applyWeaponSlotState(seatIndex, nextPrimary, nextSecondary);
         }
      } else {
         return false;
      }
   }

   public final boolean cycleWeaponSlot(int seatIndex, @NotNull VehicleWeaponSlot slot, int delta) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      List ordered = this.validWeaponIndices(seatIndex);
      if (ordered.isEmpty()) {
         return false;
      } else {
         int primary = this.resolvedPrimaryIndex(seatIndex, ordered);
         Integer secondary = this.resolvedSecondaryIndex(seatIndex, ordered, primary);
         Integer blocked = slot == VehicleWeaponSlot.PRIMARY ? secondary : Integer.valueOf(primary);
         Iterable $this$filter$iv = ordered;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            int it = ((Number)element$iv$iv).intValue();
            int $i$a$_filter_VehicleWeaponRuntime$cycleWeaponSlot$candidates$1 = 0;
            if (blocked == null || it != blocked) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List candidates = (List)destination$iv$iv;
         if (candidates.size() < 2) {
            return false;
         } else {
            int var20;
            switch (slot) {
               case PRIMARY:
                  var20 = primary;
                  break;
               case SECONDARY:
                  if (secondary == null) {
                     return false;
                  }

                  var20 = secondary;
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            int current = var20;
            $i$f$filter = candidates.indexOf(current);
            if ($i$f$filter < 0) {
               return false;
            } else {
               int nextOrdinal = (int)Math.floorMod((long)$i$f$filter + delta, (long)candidates.size());
               return this.setWeaponSlotIndex(seatIndex, slot, ((Number)candidates.get(nextOrdinal)).intValue());
            }
         }
      }
   }

   private final boolean applyWeaponSlotState(int seatIndex, int primaryIndex, Integer secondaryIndex) {
      int old = this.vehicle.getMaxPassengers();
      ArrayList next = new ArrayList(old);

      for (int oldPrimary = 0; oldPrimary < old; oldPrimary++) {
         int $i$a$_List_VehicleWeaponRuntime$applyWeaponSlotState$valid$1 = 0;
         next.add(this.validWeaponIndices(oldPrimary));
      }

      List valid = next;
      VehicleWeaponSlots oldx = VehicleWeaponSlots.Companion.normalize(valid, this.vehicle.getSelectedWeapon(), this.vehicle.getSecondaryWeapon());
      VehicleWeaponSlots var10000 = oldx.select(valid, seatIndex, primaryIndex, secondaryIndex);
      if (var10000 == null) {
         return false;
      } else {
         VehicleWeaponSlots nextx = var10000;
         if (Intrinsics.areEqual(nextx, oldx)) {
            return false;
         } else {
            int oldPrimary = oldx.getPrimary().get(seatIndex).intValue();
            Integer _oldSecVal = oldx.getSecondary().get(seatIndex);
            int it = _oldSecVal != null ? _oldSecVal.intValue() : -1;
            int $i$a$_takeIf_VehicleWeaponRuntime$applyWeaponSlotState$oldSecondary$1 = 0;
            Integer oldSecondary = it >= 0 ? _oldSecVal : null;
            this.vehicle.setSelectedWeapon(nextx.getPrimary());
            this.vehicle.setSecondaryWeapon(nextx.getSecondary());
            LinkedHashSet _withdraw = new LinkedHashSet();
            $i$a$_takeIf_VehicleWeaponRuntime$applyWeaponSlotState$oldSecondary$1 = 0;
            if (oldPrimary != primaryIndex) {
               _withdraw.add(oldPrimary);
            }

            if (!Intrinsics.areEqual(oldSecondary, secondaryIndex) && oldSecondary != null) {
               _withdraw.add(oldSecondary);
            }

            Iterable var23 = _withdraw;
            it = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : var23) {
               int itx = ((Number)element$iv$iv).intValue();
               int $i$a$_filter_VehicleWeaponRuntime$applyWeaponSlotState$2 = 0;
               if (itx >= 0) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            var var24 = (List)destination$iv$iv;
            it = 0;

            for (Object element$iv : var24) {
               $i$f$filterTo = ((Number)element$iv).intValue();
               int $i$a$_forEach_VehicleWeaponRuntime$applyWeaponSlotState$3 = 0;
               this.vehicle.withdrawWeaponOnSelectionChange$superbwarfare(seatIndex, $i$f$filterTo);
            }

            if (oldPrimary != primaryIndex) {
               this.vehicle.notifyWeaponContextChanged$superbwarfare(seatIndex, oldPrimary, primaryIndex);
            }

            return true;
         }
      }
   }

   public final void normalizePersistedWeaponSlots() {
      if (!this.vehicle.level().isClientSide) {
         DefaultVehicleData data = this.vehicle.computed();
         int fingerprint = this.weaponSlotNormalizationFingerprint(data);
         if (this.normalizationDataOwner != data || this.normalizationFingerprint != fingerprint) {
            List oldPrimary = this.vehicle.getSelectedWeapon();
            List oldSecondary = this.vehicle.getSecondaryWeapon();
            int next = this.vehicle.getMaxPassengers();
            ArrayList seat = new ArrayList(next);

            for (int var8 = 0; var8 < next; var8++) {
               int $i$a$_List_VehicleWeaponRuntime$normalizePersistedWeaponSlots$valid$1 = 0;
               seat.add(this.validWeaponIndices(var8));
            }

            List valid = seat;
            VehicleWeaponSlots nextx = VehicleWeaponSlots.Companion.normalize(valid, oldPrimary, oldSecondary);
            if (!Intrinsics.areEqual(oldPrimary, nextx.getPrimary())) {
               this.vehicle.setSelectedWeapon(nextx.getPrimary());
            }

            if (!Intrinsics.areEqual(oldSecondary, nextx.getSecondary())) {
               this.vehicle.setSecondaryWeapon(nextx.getSecondary());
            }

            int seatx = 0;

            for (int var15 = nextx.getPrimary().size(); seatx < var15; seatx++) {
               Integer var10000 = (Integer)CollectionsKt.getOrNull(oldPrimary, seatx);
               int previous = var10000 != null ? var10000 : -1;
               if (previous != nextx.getPrimary().get(seatx).intValue()) {
                  this.vehicle.notifyWeaponContextChanged$superbwarfare(seatx, previous, nextx.getPrimary().get(seatx).intValue());
               }
            }

            this.normalizationDataOwner = data;
            this.normalizationFingerprint = this.weaponSlotNormalizationFingerprint(data);
         }
      }
   }

   private final int weaponSlotNormalizationFingerprint(DefaultVehicleData data) {
      int result = System.identityHashCode(data);
      result = 31 * result + AircraftArmamentManager.weaponSelectionRevision(this.vehicle);
      result = 31 * result + this.vehicle.getSelectedWeapon().hashCode();
      return 31 * result + this.vehicle.getSecondaryWeapon().hashCode();
   }

   private static final void fireInternal$lambda$3$lambda$2(
      ObjectRef $result,
      VehicleWeaponRuntime this$0,
      LivingEntity $living,
      ServerLevel $serverLevel,
      VehicleMuzzleFrame $muzzle,
      UUID $targetEntityUuid,
      Vec3 $targetPos,
      GunData data
   ) {
      Intrinsics.checkNotNullParameter($result, "$result");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($muzzle, "$muzzle");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNull($serverLevel);
      $result.element = this$0.performShot($living, $serverLevel, data, $muzzle, $targetEntityUuid, $targetPos);
   }

   private static final ShotResult performShot$lambda$5(GunData $data, ShootParameters $parameters) {
      Intrinsics.checkNotNullParameter($data, "$data");
      Intrinsics.checkNotNullParameter($parameters, "$parameters");
      return $data.shootWithResult($parameters);
   }

   private static final DefaultGunData resolveGunDataMap$lambda$7$lambda$6(Entry $kv) {
      Intrinsics.checkNotNullParameter($kv, "$kv");
      return (DefaultGunData)$kv.getValue();
   }

   private static final Map resolveGunDataMap$lambda$7(DefaultVehicleData $config, Map $rawMap, Map previous) {
      Intrinsics.checkNotNullParameter($config, "$config");
      Intrinsics.checkNotNullParameter($rawMap, "$rawMap");
      Intrinsics.checkNotNullParameter(previous, "previous");
      LinkedHashMap newMap = new LinkedHashMap($config.weapons().size());

      for (Entry kv : (java.util.Set<Entry>)(java.util.Set)$config.weapons().entrySet()) {
         ItemStack var10000;
         label18: {
            GunData oldData = (GunData)$rawMap.get(kv.getKey());
            if (oldData != null && oldData.stack != null) {
               var10000 = oldData.stack.copy();
               if (var10000 != null) {
                  break label18;
               }
            }

            var10000 = new ItemStack((ItemLike)ModItems.VEHICLE_GUN.get());
         }

         ItemStack stack = var10000;
         GunData data = GunData.Companion.fromSeeded(stack, () -> VehicleWeaponRuntime.resolveGunDataMap$lambda$7$lambda$6(kv), (GunData)previous.get(kv.getKey()));
         data.vehicleWeaponIdentity = (String)kv.getKey();
         newMap.put(kv.getKey(), data);
      }

      return newMap;
   }

      private static final class SelectionCache {
      private final int tick;
      private final int revision;
      @NotNull
      private final DefaultVehicleData owner;
      @NotNull
      private final List<Pair<String, Integer>> nativeAmmo;
      @NotNull
      private final List<String> weapons;
      @NotNull
      private final List<Integer> indices;

      public SelectionCache(
         int tick,
         int revision,
         @NotNull DefaultVehicleData owner,
         @NotNull List<Pair<String, Integer>> nativeAmmo,
         @NotNull List<String> weapons,
         @NotNull List<Integer> indices
      ) {
         super();
         Intrinsics.checkNotNullParameter(owner, "owner");
         Intrinsics.checkNotNullParameter(nativeAmmo, "nativeAmmo");
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         Intrinsics.checkNotNullParameter(indices, "indices");
         this.tick = tick;
         this.revision = revision;
         this.owner = owner;
         this.nativeAmmo = nativeAmmo;
         this.weapons = weapons;
         this.indices = indices;
      }

      public final int getTick() {
         return this.tick;
      }

      public final int getRevision() {
         return this.revision;
      }

      @NotNull
      public final DefaultVehicleData getOwner() {
         return this.owner;
      }

      @NotNull
      public final List<Pair<String, Integer>> getNativeAmmo() {
         return this.nativeAmmo;
      }

      @NotNull
      public final List<String> getWeapons() {
         return this.weapons;
      }

      @NotNull
      public final List<Integer> getIndices() {
         return this.indices;
      }

      public final int component1() {
         return this.tick;
      }

      public final int component2() {
         return this.revision;
      }

      @NotNull
      public final DefaultVehicleData component3() {
         return this.owner;
      }

      @NotNull
      public final List<Pair<String, Integer>> component4() {
         return this.nativeAmmo;
      }

      @NotNull
      public final List<String> component5() {
         return this.weapons;
      }

      @NotNull
      public final List<Integer> component6() {
         return this.indices;
      }

      @NotNull
      public final VehicleWeaponRuntime.SelectionCache copy(
         int tick,
         int revision,
         @NotNull DefaultVehicleData owner,
         @NotNull List<Pair<String, Integer>> nativeAmmo,
         @NotNull List<String> weapons,
         @NotNull List<Integer> indices
      ) {
         Intrinsics.checkNotNullParameter(owner, "owner");
         Intrinsics.checkNotNullParameter(nativeAmmo, "nativeAmmo");
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         Intrinsics.checkNotNullParameter(indices, "indices");
         return new VehicleWeaponRuntime.SelectionCache(tick, revision, owner, nativeAmmo, weapons, indices);
      }

      // $VF: synthetic method
      public static VehicleWeaponRuntime.SelectionCache copy$default(
         VehicleWeaponRuntime.SelectionCache var0, int var1, int var2, DefaultVehicleData var3, List var4, List var5, List var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.tick;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.revision;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.owner;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.nativeAmmo;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.weapons;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.indices;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "SelectionCache(tick="
            + this.tick
            + ", revision="
            + this.revision
            + ", owner="
            + this.owner
            + ", nativeAmmo="
            + this.nativeAmmo
            + ", weapons="
            + this.weapons
            + ", indices="
            + this.indices
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.tick);
         result = result * 31 + Integer.hashCode(this.revision);
         result = result * 31 + this.owner.hashCode();
         result = result * 31 + this.nativeAmmo.hashCode();
         result = result * 31 + this.weapons.hashCode();
         return result * 31 + this.indices.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponRuntime.SelectionCache var2)) {
            return false;
         } else if (this.tick != var2.tick) {
            return false;
         } else if (this.revision != var2.revision) {
            return false;
         } else if (!Intrinsics.areEqual(this.owner, var2.owner)) {
            return false;
         } else if (!Intrinsics.areEqual(this.nativeAmmo, var2.nativeAmmo)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.weapons, var2.weapons) ? false : Intrinsics.areEqual(this.indices, var2.indices);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleWeaponSlot.values().length];

         try {
            var0[VehicleWeaponSlot.PRIMARY.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleWeaponSlot.SECONDARY.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
