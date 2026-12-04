package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.api.aircraft.AircraftRocketPodOrder
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason
import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolution
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionFailure
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltRound
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.gun.GunShotPairing
import com.google.common.collect.ImmutableList
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.UUID
import java.util.Map.Entry
import java.util.function.Consumer
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

internal class VehicleWeaponRuntime(vehicle: VehicleEntity, shouldEmitNativeSound: () -> Boolean, executingEventRpm: (String) -> Int?) {
   private final val vehicle: VehicleEntity
   private final val shouldEmitNativeSound: () -> Boolean
   private final val executingEventRpm: (String) -> Int?
   private final val weaponState: VehicleWeaponStateCache<GunData>
   private final val landingGearFireNotice: LandingGearFireNotice
   private final var normalizationDataOwner: DefaultVehicleData?
   private final var normalizationFingerprint: Int
   private final val selectionCache: MutableMap<Int, com.atsuishio.superbwarfare.entity.vehicle.base.VehicleWeaponRuntime.SelectionCache>
   private final val clientSelection: Array<Pair<Long, List<Int>>?>

   init {
      this.vehicle = vehicle
      this.shouldEmitNativeSound = shouldEmitNativeSound
      this.executingEventRpm = executingEventRpm
      this.weaponState = new VehicleWeaponStateCache<>()
      this.landingGearFireNotice = LandingGearFireNotice()
      this.normalizationFingerprint = Integer.MIN_VALUE
      this.selectionCache = new LinkedHashMap<>()
      this.clientSelection = new Pair[8]
   }

   public fun fire(living: LivingEntity?, weaponName: String?, targetEntityUuid: UUID?, targetPos: Vec3?, permitsSelectedAttempt: () -> Boolean): ShotResult {
      return this.fireInternal(living, weaponName, targetEntityUuid, targetPos, permitsSelectedAttempt, true)
   }

   private fun fireInternal(
      living: LivingEntity?,
      weaponName: String?,
      targetEntityUuid: UUID?,
      targetPos: Vec3?,
      permitsSelectedAttempt: () -> Boolean,
      routeRocketPods: Boolean
   ): ShotResult {
      val selectedName: Level = this.vehicle.level()
      val serverLevel: ServerLevel = selectedName as? ServerLevel
      var var10000: java.lang.String = weaponName
      if (weaponName == null) {
         var10000 = this.vehicle.getGunName(this.vehicle.getSeatIndex(living as Entity))
      }

      val firingSeat: Int = this.vehicle.getSeatIndex(living as Entity)
      if (firingSeat >= 0 && var10000 != null && !this.vehicle.seatWeaponAuthorized(firingSeat, var10000)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, var10000)
      } else if (weaponName != null && this.sharesMountWithSelected(living, weaponName)) {
         return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, weaponName)
      } else {
         val rocketCandidates: java.util.List = if (routeRocketPods && var10000 != null)
            AircraftRocketPodOrder.INSTANCE.candidates$superbwarfare(this.vehicle, var10000)
            else
            null
         if (rocketCandidates != null) {
            if (weaponName == null && !permitsSelectedAttempt.invoke() as java.lang.Boolean) {
               return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, var10000)
            } else {
               var var22: ShotResult = ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, var10000)

               for (AircraftRocketPodOrder.Candidate candidate : rocketCandidates) {
                  val var25: ShotResult = this.fireInternal(living, var24.getName(), targetEntityUuid, targetPos, permitsSelectedAttempt, false)
                  if (var25.isAccepted()) {
                     AircraftRocketPodOrder.INSTANCE.accepted$superbwarfare(this.vehicle, var24.getName(), var24.getSide())
                     return var25
                  }

                  var22 = var25
               }

               return var22
            }
         } else if (var10000 != null && AircraftStoreWeapons.INSTANCE.mountId(var10000) != null) {
            val var21: ShotRejectionReason = if (this.vehicle.isWreck())
               ShotRejectionReason.WRECKED
               else
               (
                  if (serverLevel == null)
                     ShotRejectionReason.NOT_SERVER_AUTHORITY
                     else
                     (
                        if (this.vehicle.isVehicleActionFireAllowed() && (weaponName != null || permitsSelectedAttempt.invoke()))
                           null
                           else
                           ShotRejectionReason.ACTION_BLOCKED
                     )
               )
            if (var21 != null) {
               return ShotResult.Companion.rejected(var21, var10000)
            } else {
               var var32: ShotResult = AircraftArmamentManager.tryFireStore(this.vehicle, living, var10000)
               if (var32 == null) {
                  var32 = ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, var10000)
               }

               return var32
            }
         } else {
            val `this_$iv`: VehicleShotTransaction = VehicleShotTransaction.INSTANCE
            val `wrecked$iv`: Boolean = this.vehicle.isWreck()
            val `serverAuthority$iv`: Boolean = serverLevel != null
            val var29: ShotResult
            if (`wrecked$iv`) {
               var29 = ShotResult.Companion.rejected(ShotRejectionReason.WRECKED, weaponName)
            } else if (!`serverAuthority$iv`) {
               var29 = ShotResult.Companion.rejected(ShotRejectionReason.NOT_SERVER_AUTHORITY, weaponName)
            } else if (!this.vehicle.isVehicleActionFireAllowed() || weaponName == null && !permitsSelectedAttempt.invoke() as java.lang.Boolean) {
               var29 = ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName)
            } else {
               var10000 = weaponName
               if (weaponName == null) {
                  var10000 = this.vehicle.getGunName(this.vehicle.getSeatIndex(living as Entity))
               }

               val var31: VehicleMuzzleFrame = if (var10000 == null || this.vehicle.getGunData(var10000) == null)
                  null
                  else
                  (if (weaponName == null) this.vehicle.resolveMuzzleFrame(living as Entity, 1.0F) else this.vehicle.resolveMuzzleFrame(var10000, 1.0F))
               if (var31 == null) {
                  var29 = ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, weaponName)
               } else {
                  val result: ObjectRef = ObjectRef()
                  result.element = ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, var31.getWeaponName())
                  this.vehicle.modifyGunData(var31.getWeaponName(), VehicleWeaponRuntime::fireInternal$lambda$3$lambda$2)
                  val `result$iv`: ShotResult = result.element as ShotResult
                  if ((result.element as ShotResult).isAccepted()) {
                     this.vehicle.afterShoot(this.vehicle.getGunData(var31.getWeaponName()), var31.getDirection())
                     if (this.shouldEmitNativeSound.invoke() as java.lang.Boolean) {
                        this.vehicle.playShootSound3p(living, var31.getWeaponName())
                     }
                  }

                  var29 = `result$iv`
               }
            }

            return var29
         }
      }
   }

   private fun performShot(
      living: LivingEntity?,
      serverLevel: ServerLevel,
      data: GunData,
      muzzle: VehicleMuzzleFrame,
      targetEntityUuid: UUID?,
      targetPos: Vec3?
   ): ShotResult {
      if (!AircraftArmamentManager.allowsWeapon(this.vehicle, muzzle.getWeaponName())) {
         return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName())
      } else {
         val station: PassengerWeaponStationBinding = this.vehicle.computed().getPassengerWeaponStationBinding()
         if (station != null
            && (muzzle.getWeaponName() == station.getWeaponId() || station.getWeaponIds().contains(muzzle.getWeaponName()))
            && !station.permitsFire(-this.vehicle.getGunYRot(), -this.vehicle.getGunXRot())) {
            VehicleWeaponShotDiagnostics.recordBoundary(
               this.vehicle, living, muzzle.getWeaponName(), VehicleWeaponShotDiagnostics.Boundary.CAN_SHOOT, "STATION_FIRE_EXCLUSION"
            )
            return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName())
         } else if (!VehicleWeaponRuntimeKt.permitsLandingGearShot(
            data.get(GunProp.REQUIRES_RETRACTED_LANDING_GEAR), this.vehicle.getGearUp(), this.vehicle.getSynchedGearRot()
         )) {
            if (living is ServerPlayer) {
               val var13: LandingGearFireNotice = this.landingGearFireNotice
               val var10001: UUID = (living as ServerPlayer).getUUID()
               if (var13.shouldNotify(var10001, serverLevel.getGameTime())) {
                  (living as ServerPlayer)
                     .displayClientMessage(Component.literal("Firing blocked by landing gear").withStyle(ChatFormatting.RED) as Component, true)
               }
            }

            VehicleWeaponShotDiagnostics.recordBoundary(
               this.vehicle, living, muzzle.getWeaponName(), VehicleWeaponShotDiagnostics.Boundary.CAN_SHOOT, "LANDING_GEAR_NOT_RETRACTED"
            )
            return ShotResult.Companion.rejected(ShotRejectionReason.CANNOT_SHOOT, muzzle.getWeaponName())
         } else {
            val belt: ProjectileBeltResolution = data.resolveProjectileBelt()
            if (belt.getStatus() != ProjectileBeltResolutionStatus.INVALID) {
               val var12: VehicleEntity = this.vehicle
               val var14: java.lang.String = muzzle.getWeaponName()
               var var16: GunData = belt.getProjectileData()
               if (var16 == null) {
                  var16 = data
               }

               val guidance: VehicleWeaponGuidanceContext = var12.captureVehicleWeaponGuidanceContext(living, var14, var16)
               val var15: Entity = this.vehicle.getAmmoSupplier()
               val var17: Entity = living as Entity
               val var10005: Vec3 = muzzle.getPosition()
               val var10006: Vec3 = muzzle.getDirection()
               val var10008: Double = this.vehicle.effectiveVehicleWeaponSpread(muzzle.getWeaponName(), data)
               val var10012: Boolean = this.shouldEmitNativeSound.invoke() as java.lang.Boolean
               val var10013: Vec3 = muzzle.getEffectPosition()
               val var10014: Vec3 = muzzle.getEffectDirection()
               val var10015: ShotFrameReference = muzzle.getFrameReference()
               val var10018: ProjectileBeltRound = belt.getRound()
               val parameters: ShootParameters = ShootParameters(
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
                  if (var10018 != null) var10018.getTracer() else null
               )
               val result: ShotResult = GunShotPairing.INSTANCE
                  .<ShotResult>withScheduledRate(
                     parameters, this.executingEventRpm.invoke(muzzle.getWeaponName()) as Int, VehicleWeaponRuntime::performShot$lambda$5
                  )
                  .withWeaponName(muzzle.getWeaponName())
               if (result.getReason() === ShotRejectionReason.CANNOT_SHOOT) {
                  VehicleWeaponShotDiagnostics.recordCanShootFailure(this.vehicle, living, muzzle.getWeaponName(), data)
               }

               if (result.isAccepted() && belt.getStatus() === ProjectileBeltResolutionStatus.READY) {
                  data.advanceProjectileBelt(belt.getBarrelSlot())
               }

               return result
            } else {
               var var18: java.lang.String
               var var10000: VehicleEntity
               var var10002: java.lang.String
               var var10003: VehicleWeaponShotDiagnostics.Boundary
               label50: {
                  var10000 = this.vehicle
                  var10002 = muzzle.getWeaponName()
                  var10003 = VehicleWeaponShotDiagnostics.Boundary.BELT
                  val var10004: ProjectileBeltResolutionFailure = belt.getFailure()
                  if (var10004 != null) {
                     var18 = var10004.name()
                     if (var18 != null) {
                        break label50
                     }
                  }

                  var18 = "INVALID_RESOLUTION"
               }

               VehicleWeaponShotDiagnostics.recordBoundary(var10000, living, var10002, var10003, var18)
               return ShotResult.Companion.rejected(ShotRejectionReason.PROJECTILE_CREATION_FAILED, muzzle.getWeaponName())
            }
         }
      }
   }

   public fun tickWeapons() {
      val live: java.util.Map = this.vehicle.getGunDataMap()
      val published: java.util.Map = this.vehicle.publishedGunDataSnapshot$superbwarfare()
      val pods: java.util.List = AircraftArmamentManager.INSTANCE.gunPodChannels$superbwarfare(this.vehicle, false)
      val fittedPods: java.util.Set = if (pods.isEmpty()) SetsKt.emptySet() else CollectionsKt.toHashSet(AircraftGunPodGroups.INSTANCE.equipped(this.vehicle))

      for (Entry var6 : live.entrySet()) {
         val name: java.lang.String = var6.getKey() as java.lang.String
         val data: GunData = var6.getValue() as GunData
         if (!pods.contains(name) || fittedPods.contains(name)) {
            data.vehicleWeaponIdentity = name
            if (data.get(GunProp.BELT_FED)) {
               val capacity: Int = data.get(GunProp.MAGAZINE).intValue()
               if (capacity > 0) {
                  val var10: Int = data.ammo.get()
                  if (0 > var10 || var10 > capacity) {
                     data.ammo.set(RangesKt.coerceIn(data.ammo.get(), 0, capacity))
                  }
               }
            }

            data.tick(this.vehicle, true)
         }
      }

      val var10000: java.util.Map = WeaponSnapshotPublisher.INSTANCE.changedSnapshot(live, published, <unrepresentable>.INSTANCE)
      if (var10000 != null) {
         this.vehicle.publishWeaponRuntimeSnapshot$superbwarfare(var10000)
         this.weaponState.published(var10000)
      }
   }

   public fun resolveGunDataMap(rawMap: Map<String, GunData>, config: DefaultVehicleData): Map<String, GunData> {
      return this.weaponState.resolve(rawMap, config, VehicleWeaponRuntime::resolveGunDataMap$lambda$7)
   }

   public fun modifyLive(name: String, consumer: Consumer<GunData>): Boolean {
      val live: java.util.Map = this.vehicle.getGunDataMap()
      val var10000: GunData = live.get(name) as GunData
      if (var10000 == null) {
         return false
      } else {
         var10000.vehicleWeaponIdentity = name
         consumer.accept(var10000)
         var10000.save()
         val var7: java.util.Map = WeaponSnapshotPublisher.INSTANCE
            .changedSnapshot(live, this.vehicle.publishedGunDataSnapshot$superbwarfare(), <unrepresentable>.INSTANCE)
         if (var7 == null) {
            return true
         } else {
            this.vehicle.publishWeaponRuntimeSnapshot$superbwarfare(var7)
            this.weaponState.published(var7)
            this.selectionCache.clear()
            ArraysKt.fill$default(this.clientSelection, null, 0, 0, 6, null)
            return true
         }
      }
   }

   public fun invalidateResolvedGunData() {
      this.weaponState.clear()
      this.selectionCache.clear()
      ArraysKt.fill$default(this.clientSelection, null, 0, 0, 6, null)
   }

   public fun invalidateConfiguration() {
      this.weaponState.invalidateConfiguration()
      this.selectionCache.clear()
      ArraysKt.fill$default(this.clientSelection, null, 0, 0, 6, null)
      this.normalizationDataOwner = null
      this.normalizationFingerprint = Integer.MIN_VALUE
   }

   private fun sharesMountWithSelected(living: LivingEntity?, weaponName: String): Boolean {
      val seat: Int = this.vehicle.getSeatIndex(living as Entity)
      if (seat < 0) {
         return false
      } else {
         var var8: java.lang.String
         label50: {
            val var10000: GunData = this.vehicle.getGunData(weaponName)
            if (var10000 != null) {
               val var7: DefaultGunData = var10000.getDefault()
               if (var7 != null) {
                  var8 = var7.getMountGroup()
                  break label50
               }
            }

            var8 = null
         }

         if (var8 == null || StringsKt.isBlank(var8)) {
            return false
         } else {
            var8 = this.vehicle.getGunName(seat)
            if (var8 == null) {
               return false
            } else {
               if (!(var8 == weaponName)) {
                  label34: {
                     val var10: GunData = this.vehicle.getGunData(var8)
                     if (var10 != null) {
                        val var11: DefaultGunData = var10.getDefault()
                        if (var11 != null) {
                           var8 = var11.getMountGroup()
                           break label34
                        }
                     }

                     var8 = null
                  }

                  if (var8 == var8) {
                     return true
                  }
               }

               return false
            }
         }
      }
   }

   public fun validWeaponIndices(seatIndex: Int): List<Int> {
      val level: Level = this.vehicle.level()
      if (level.isClientSide && 0 <= seatIndex && seatIndex < this.clientSelection.length) {
         val time: Long = level.getGameTime()
         val var10000: Pair = this.clientSelection[seatIndex]
         if (this.clientSelection[seatIndex] != null) {
            val at: Long = (var10000.component1() as java.lang.Number).longValue()
            val indices: java.util.List = var10000.component2() as java.util.List
            if (at == time) {
               return indices
            }
         }

         val var5: java.util.List = this.validWeaponIndicesUncached(seatIndex)
         this.clientSelection[seatIndex] = TuplesKt.to(time, var5)
         return var5
      } else {
         return this.validWeaponIndicesUncached(seatIndex)
      }
   }

   private fun validWeaponIndicesUncached(seatIndex: Int): List<Int> {
      val weapons: java.util.List = this.vehicle.getWeaponIds(seatIndex)
      val aircraft: Boolean = AircraftArmamentManager.definition(this.vehicle) != null
      val revision: Int = if (aircraft) AircraftArmamentManager.weaponSelectionRevision(this.vehicle) else 0
      val liveAmmo: java.util.Map = if (aircraft) this.vehicle.getGunDataMap() else MapsKt.emptyMap()
      val owner: DefaultVehicleData = this.vehicle.computed()
      val previous: VehicleWeaponRuntime.SelectionCache = this.selectionCache.get(seatIndex)
      if (previous != null
         && previous.getTick() == this.vehicle.tickCount
         && previous.getRevision() == revision
         && previous.getOwner() === owner
         && VehicleWeaponRuntimeKt.matchesVehicleWeaponAmmo(previous.getNativeAmmo(), liveAmmo)
         && previous.getWeapons() == weapons) {
         return previous.getIndices()
      } else {
         val var10000: java.util.List
         if (aircraft) {
            val `$i$f$filter`: java.util.Collection = ArrayList(liveAmmo.size())

            for (Entry item$iv$iv : liveAmmo.entrySet()) {
               `$i$f$filter`.add(TuplesKt.to(`$i$f$filterTo`.getKey() as java.lang.String, (`$i$f$filterTo`.getValue() as GunData).ammo.get()))
            }

            var10000 = `$i$f$filter` as java.util.List
         } else {
            var10000 = CollectionsKt.emptyList()
         }

         val twins: java.util.Set = if (aircraft && seatIndex == 0) AircraftGunPodGroups.INSTANCE.pilotBankTwins(this.vehicle) else SetsKt.emptySet()
         val `$this$filter$iv`: java.lang.Iterable = CollectionsKt.getIndices(weapons) as java.lang.Iterable
         val var26: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            val name: java.lang.String = CollectionsKt.getOrNull(weapons, (var28 as java.lang.Number).intValue()) as java.lang.String
            if (name != null
               && !StringsKt.isBlank(name)
               && !twins.contains(name)
               && this.vehicle.getGunData(name) != null
               && this.vehicle.seatWeaponAuthorized(seatIndex, name)
               && AircraftArmamentManager.selectableWeapon(this.vehicle, name)) {
               var26.add(var28)
            }
         }

         val var23: java.util.List = var26 as java.util.List
         if (0 <= seatIndex && seatIndex < this.vehicle.getMaxPassengers()) {
            this.selectionCache.put(seatIndex, VehicleWeaponRuntime.SelectionCache(this.vehicle.tickCount, revision, owner, var10000, weapons, var23))
         }

         return var23
      }
   }

   public fun resolvedPrimaryIndex(seatIndex: Int, ordered: List<Int>): Int {
      if (ordered.isEmpty()) {
         return -1
      } else {
         val persisted: Int = CollectionsKt.getOrNull(this.vehicle.getSelectedWeapon(), seatIndex) as Int
         if (persisted != null) {
            val var10000: Int = if (ordered.contains(persisted.intValue())) persisted else null
            if (var10000 != null) {
               return var10000
            }
         }

         return (CollectionsKt.first(ordered) as java.lang.Number).intValue()
      }
   }

   public fun resolvedSecondaryIndex(seatIndex: Int, ordered: List<Int>, primaryIndex: Int): Int? {
      if (ordered.size() >= 2 && ordered.contains(primaryIndex)) {
         val persisted: Int = CollectionsKt.getOrNull(this.vehicle.getSecondaryWeapon(), seatIndex) as Int
         if (persisted != null) {
            val `$i$f$firstOrNull`: Int = persisted.intValue()
            val var10000: Int = if (ordered.contains(`$i$f$firstOrNull`) && `$i$f$firstOrNull` != primaryIndex) persisted else null
            if (var10000 != null) {
               return var10000
            }
         }

         val `$this$firstOrNull$iv`: java.lang.Iterable
         for (Object element$iv : $this$firstOrNull$iv) {
            if ((`element$iv` as java.lang.Number).intValue() != primaryIndex) {
               return `element$iv` as Int
            }
         }

         return null as Int
      } else {
         return null
      }
   }

   public fun selectedWeaponIndex(seatIndex: Int): Int {
      if (this.vehicle.level().isClientSide) {
         val var10000: Int = CollectionsKt.getOrNull(this.vehicle.getSelectedWeapon(), seatIndex) as Int
         val ordered: Int = (var10000 ?: -1).toInt()
         if (ordered >= 0) {
            val var10: ImmutableList = this.vehicle.passengers
            val `$this$none$iv`: java.lang.Iterable = var10 as java.lang.Iterable
            var var11: Boolean
            if (var10 as java.lang.Iterable is java.util.Collection && ((var10 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
               var11 = true
            } else {
               val var5: java.util.Iterator = `$this$none$iv`.iterator()

               while (true) {
                  if (!var5.hasNext()) {
                     var11 = true
                     break
                  }

                  val it: Entity = var5.next() as Entity
                  if (it is Player && (it as Player).isLocalPlayer()) {
                     var11 = false
                     break
                  }
               }
            }

            if (var11) {
               return ordered
            }
         }
      }

      return this.resolvedPrimaryIndex(seatIndex, this.validWeaponIndices(seatIndex))
   }

   public fun secondaryWeaponIndex(seatIndex: Int): Int? {
      val ordered: java.util.List = this.validWeaponIndices(seatIndex)
      return if (ordered.size() < 2) null else this.resolvedSecondaryIndex(seatIndex, ordered, this.resolvedPrimaryIndex(seatIndex, ordered))
   }

   public fun setWeaponSlotIndex(seatIndex: Int, slot: VehicleWeaponSlot, targetWeaponIndex: Int): Boolean {
      val ordered: java.util.List = this.validWeaponIndices(seatIndex)
      if (!ordered.isEmpty() && ordered.contains(targetWeaponIndex)) {
         val oldPrimary: Int = this.resolvedPrimaryIndex(seatIndex, ordered)
         val oldSecondary: Int = this.resolvedSecondaryIndex(seatIndex, ordered, oldPrimary)
         if (oldPrimary < 0) {
            return false
         } else {
            var var12: Int
            var var13: Int
            switch (VehicleWeaponRuntime.WhenMappings.$EnumSwitchMapping$0[slot.ordinal()]) {
               case 1:
                  var var10000: Int
                  label57: {
                     var12 = targetWeaponIndex
                     if (oldSecondary != null) {
                        if (targetWeaponIndex == oldSecondary) {
                           val var9: Int = oldPrimary
                           var10000 = if (var9.intValue() >= 0) var9 else null
                           break label57
                        }
                     }

                     var10000 = if (oldSecondary != null) (if (oldSecondary.intValue() != targetWeaponIndex) oldSecondary else null) else null
                  }

                  var13 = var10000
                  break
               case 2:
                  if (targetWeaponIndex == oldPrimary) {
                     if (oldSecondary == null) {
                        return false
                     }

                     var12 = oldSecondary
                     var13 = oldPrimary
                  } else {
                     var12 = oldPrimary
                     var13 = targetWeaponIndex
                  }
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            if (var13 != null) {
               if (var12 == var13) {
                  return false
               }
            }

            return this.applyWeaponSlotState(seatIndex, var12, var13)
         }
      } else {
         return false
      }
   }

   public fun cycleWeaponSlot(seatIndex: Int, slot: VehicleWeaponSlot, delta: Int): Boolean {
      val ordered: java.util.List = this.validWeaponIndices(seatIndex)
      if (ordered.isEmpty()) {
         return false
      } else {
         label58: {
            val primary: Int = this.resolvedPrimaryIndex(seatIndex, ordered)
            val secondary: Int = this.resolvedSecondaryIndex(seatIndex, ordered, primary)
            val blocked: Int = if (slot === VehicleWeaponSlot.PRIMARY) secondary else primary
            val current: java.lang.Iterable = ordered
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               var var10000: Boolean
               label47: {
                  val it: Int = (`element$iv$iv` as java.lang.Number).intValue()
                  if (blocked != null) {
                     if (it == blocked) {
                        var10000 = false
                        break label47
                     }
                  }

                  var10000 = true
               }

               if (var10000) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            val candidates: java.util.List = `destination$iv$iv` as java.util.List
            if ((`destination$iv$iv` as java.util.List).size() < 2) {
               return false
            } else {
               var var20: Int
               switch (VehicleWeaponRuntime.WhenMappings.$EnumSwitchMapping$0[slot.ordinal()]) {
                  case 1:
                     var20 = primary
                     break
                  case 2:
                     if (secondary == null) {
                        return false
                     }

                     var20 = secondary
                     break
                  default:
                     throw NoWhenBranchMatchedException()
               }

               val var19: Int = candidates.indexOf(var20)
               return var19 >= 0
                  && this.setWeaponSlotIndex(
                     seatIndex, slot, (candidates.get(Math.floorMod.toInt()(var19.toLong() + delta.toLong(), candidates.size().toLong())) as java.lang.Number).intValue()
                  )
            }
         }
      }
   }

   private fun applyWeaponSlotState(seatIndex: Int, primaryIndex: Int, secondaryIndex: Int?): Boolean {
      val old: Int = this.vehicle.getMaxPassengers()
      val next: ArrayList = ArrayList(old)

      for (int oldPrimary = 0; oldPrimary < old; oldPrimary++) {
         next.add(this.validWeaponIndices(oldPrimary))
      }

      val var19: VehicleWeaponSlots = VehicleWeaponSlots.Companion.normalize(next, this.vehicle.getSelectedWeapon(), this.vehicle.getSecondaryWeapon())
      val var10000: VehicleWeaponSlots = var19.select(next, seatIndex, primaryIndex, secondaryIndex)
      if (var10000 == null) {
         return false
      } else if (var10000 == var19) {
         return false
      } else {
         val var21: Int = var19.getPrimary().get(seatIndex).intValue()
         var `$this$forEach$iv`: LinkedHashSet = var19.getSecondary().get(seatIndex)
         val oldSecondary: Int = (if ((`$this$forEach$iv` as java.lang.Number).intValue() >= 0) `$this$forEach$iv` else null) as Int
         this.vehicle.setSelectedWeapon(var10000.getPrimary())
         this.vehicle.setSecondaryWeapon(var10000.getSecondary())
         `$this$forEach$iv` = LinkedHashSet()
         if (var21 != primaryIndex) {
            `$this$forEach$iv`.add(var21)
         }

         if (!(oldSecondary == secondaryIndex) && oldSecondary != null) {
            `$this$forEach$iv`.add(oldSecondary)
         }

         val var23: java.lang.Iterable = `$this$forEach$iv`
         val `element$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : var23) {
            if ((`element$iv$iv` as java.lang.Number).intValue() >= 0) {
               `element$iv`.add(`element$iv$iv`)
            }
         }

         for (Object element$ivx : $this$forEach$iv) {
            this.vehicle.withdrawWeaponOnSelectionChange$superbwarfare(seatIndex, (`element$ivx` as java.lang.Number).intValue())
         }

         if (var21 != primaryIndex) {
            this.vehicle.notifyWeaponContextChanged$superbwarfare(seatIndex, var21, primaryIndex)
         }

         return true
      }
   }

   public fun normalizePersistedWeaponSlots() {
      if (!this.vehicle.level().isClientSide) {
         val data: DefaultVehicleData = this.vehicle.computed()
         if (this.normalizationDataOwner != data || this.normalizationFingerprint != this.weaponSlotNormalizationFingerprint(data)) {
            val oldPrimary: java.util.List = this.vehicle.getSelectedWeapon()
            val oldSecondary: java.util.List = this.vehicle.getSecondaryWeapon()
            val next: Int = this.vehicle.getMaxPassengers()
            val seat: ArrayList = ArrayList(next)

            for (int var8 = 0; var8 < next; var8++) {
               seat.add(this.validWeaponIndices(var8))
            }

            val var13: VehicleWeaponSlots = VehicleWeaponSlots.Companion.normalize(seat, oldPrimary, oldSecondary)
            if (!(oldPrimary == var13.getPrimary())) {
               this.vehicle.setSelectedWeapon(var13.getPrimary())
            }

            if (!(oldSecondary == var13.getSecondary())) {
               this.vehicle.setSecondaryWeapon(var13.getSecondary())
            }

            var var14: Int = 0

            for (int var15 = next.getPrimary().size(); seat < var15; seat++) {
               val var10000: Int = CollectionsKt.getOrNull(oldPrimary, var14) as Int
               val previous: Int = (var10000 ?: -1).toInt()
               if (previous != var13.getPrimary().get(var14).intValue()) {
                  this.vehicle.notifyWeaponContextChanged$superbwarfare(var14, previous, var13.getPrimary().get(var14).intValue())
               }
            }

            this.normalizationDataOwner = data
            this.normalizationFingerprint = this.weaponSlotNormalizationFingerprint(data)
         }
      }
   }

   private fun weaponSlotNormalizationFingerprint(data: DefaultVehicleData): Int {
      return 31
            * (
               31 * (31 * System.identityHashCode(data) + AircraftArmamentManager.weaponSelectionRevision(this.vehicle))
                  + this.vehicle.getSelectedWeapon().hashCode()
            )
         + this.vehicle.getSecondaryWeapon().hashCode()
   }

   @JvmStatic
   fun `fireInternal$lambda$3$lambda$2`(
      `$result`: ObjectRef,
      `this$0`: VehicleWeaponRuntime,
      `$living`: LivingEntity,
      `$serverLevel`: ServerLevel,
      `$muzzle`: VehicleMuzzleFrame,
      `$targetEntityUuid`: UUID,
      `$targetPos`: Vec3,
      data: GunData
   ) {
      `$result`.element = `this$0`.performShot(`$living`, `$serverLevel`, data, `$muzzle`, `$targetEntityUuid`, `$targetPos`)
   }

   @JvmStatic
   fun `performShot$lambda$5`(`$data`: GunData, `$parameters`: ShootParameters): ShotResult {
      return `$data`.shootWithResult(`$parameters`)
   }

   @JvmStatic
   fun `resolveGunDataMap$lambda$7$lambda$6`(`$kv`: Entry): DefaultGunData {
      return `$kv`.getValue() as DefaultGunData
   }

   @JvmStatic
   fun `resolveGunDataMap$lambda$7`(`$config`: DefaultVehicleData, `$rawMap`: java.util.Map, previous: java.util.Map): java.util.Map {
      val newMap: LinkedHashMap = LinkedHashMap(`$config`.weapons().size())

      for (Entry kv : $config.weapons().entrySet()) {
         var var10000: ItemStack
         label18: {
            val oldData: GunData = `$rawMap`.get(kv.getKey()) as GunData
            if (oldData != null && oldData.stack != null) {
               var10000 = oldData.stack.copy()
               if (var10000 != null) {
                  break label18
               }
            }

            var10000 = ItemStack(ModItems.VEHICLE_GUN.get() as ItemLike)
         }

         val data: GunData = GunData.Companion
            .fromSeeded(var10000, VehicleWeaponRuntime::resolveGunDataMap$lambda$7$lambda$6, previous.get(kv.getKey()) as GunData)
         data.vehicleWeaponIdentity = kv.getKey() as java.lang.String
         newMap.put(kv.getKey(), data)
      }

      return newMap
   }

   private data class SelectionCache(tick: Int,
      revision: Int,
      owner: DefaultVehicleData,
      nativeAmmo: List<Pair<String, Int>>,
      weapons: List<String>,
      indices: List<Int>
   ) {
      public final val tick: Int
      public final val revision: Int
      public final val owner: DefaultVehicleData
      public final val nativeAmmo: List<Pair<String, Int>>
      public final val weapons: List<String>
      public final val indices: List<Int>

      init {
         this.tick = tick
         this.revision = revision
         this.owner = owner
         this.nativeAmmo = nativeAmmo
         this.weapons = weapons
         this.indices = indices
      }

      public operator fun component1(): Int {
         return this.tick
      }

      public operator fun component2(): Int {
         return this.revision
      }

      public operator fun component3(): DefaultVehicleData {
         return this.owner
      }

      public operator fun component4(): List<Pair<String, Int>> {
         return this.nativeAmmo
      }

      public operator fun component5(): List<String> {
         return this.weapons
      }

      public operator fun component6(): List<Int> {
         return this.indices
      }

      public fun copy(
         tick: Int = this.tick,
         revision: Int = this.revision,
         owner: DefaultVehicleData = this.owner,
         nativeAmmo: List<Pair<String, Int>> = this.nativeAmmo,
         weapons: List<String> = this.weapons,
         indices: List<Int> = this.indices
      ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleWeaponRuntime.SelectionCache {
         return VehicleWeaponRuntime.SelectionCache(tick, revision, owner, nativeAmmo, weapons, indices)
      }

      public override fun toString(): String {
         return "SelectionCache(tick=${this.tick}, revision=${this.revision}, owner=${this.owner}, nativeAmmo=${this.nativeAmmo}, weapons=${this.weapons}, indices=${this.indices})"
      }

      public override fun hashCode(): Int {
         return (
                  (((Integer.hashCode(this.tick) * 31 + Integer.hashCode(this.revision)) * 31 + this.owner.hashCode()) * 31 + this.nativeAmmo.hashCode()) * 31
                     + this.weapons.hashCode()
               )
               * 31
            + this.indices.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleWeaponRuntime.SelectionCache) {
            return false
         } else {
            val var2: VehicleWeaponRuntime.SelectionCache = other as VehicleWeaponRuntime.SelectionCache
            if (this.tick != (other as VehicleWeaponRuntime.SelectionCache).tick) {
               return false
            } else if (this.revision != var2.revision) {
               return false
            } else if (!(this.owner == var2.owner)) {
               return false
            } else if (!(this.nativeAmmo == var2.nativeAmmo)) {
               return false
            } else if (!(this.weapons == var2.weapons)) {
               return false
            } else {
               return this.indices == var2.indices
            }
         }
      }
   }
}
