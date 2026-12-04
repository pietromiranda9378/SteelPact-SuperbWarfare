package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClickEventHandler
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.InputConstants.Key
import java.util.EnumMap
import java.util.UUID
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2

public object VehicleOpticalZoomController {
   private final val magnifications: EnumMap<VehicleOpticalZoomProfile, Double>
   private final var session: com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.HoldSession?
   private const val ZOOM_STEP: Double = 0.5
   private final val ARMORED_GROUND_TYPES: Set<VehicleType>

   @JvmStatic
   public fun beginHold(player: Player, input: Key) {
      if (session == null && !MinecraftUtil.getNotInGame() && ClientEventHandler.zoomVehicle) {
         if (ModKeyMappings.VEHICLE_HOLD_ZOOM.isActiveAndMatches(input)) {
            val var10000: VehicleOpticalZoomController.Context = INSTANCE.resolveContext(player)
            if (var10000 != null) {
               val var4: ClientLevel = MinecraftUtil.getMc().level
               if (var4 != null) {
                  val var10002: UUID = player.getUUID()
                  val var10004: VehicleEntity = var10000.getVehicle()
                  val var10005: UUID = var10000.getVehicle().getUUID()
                  session = VehicleOpticalZoomController.HoldSession(
                     var10002, var4, var10004, var10005, var10000.getSeatIndex(), var10000.getProfile(), input, 0.0, 128, null
                  )
               }
            }
         }
      }
   }

   @JvmStatic
   public fun releaseHold(input: Key) {
      if (session != null) {
         val active: VehicleOpticalZoomController.HoldSession = session
         if (session.getPressedInput() == input) {
            INSTANCE.clearHold(active)
         }
      }
   }

   @JvmStatic
   public fun tick(player: LocalPlayer?) {
      if (session != null) {
         val active: VehicleOpticalZoomController.HoldSession = session
         if (!INSTANCE.contextMatches(session, player as Player)
            || !(ModKeyMappings.VEHICLE_HOLD_ZOOM.getKey() == active.getPressedInput())
            || MinecraftUtil.getNotInGame()
            || !ClientEventHandler.zoomVehicle) {
            INSTANCE.clearHold(active)
         }
      }
   }

   @JvmStatic
   public fun adjustFromScroll(player: Player, scrollDelta: Double): Boolean {
      if (!java.lang.Double.isInfinite(scrollDelta)
         && !java.lang.Double.isNaN(scrollDelta)
         && scrollDelta != 0.0
         && !MinecraftUtil.getNotInGame()
         && !VehicleFreeCameraController.isActive(player)) {
         val var10000: VehicleOpticalZoomController.HoldSession = INSTANCE.activeSession(player)
         if (var10000 == null) {
            return false
         } else {
            val profile: VehicleOpticalZoomProfile = var10000.getProfile()
            val var7: VehicleOpticalZoomController.Context = INSTANCE.resolveContext(player)
            if (var7 != null) {
               val var8: ZoomBounds = var7.getBounds()
               if (var8 != null) {
                  var10000.setScrollRemainder(var10000.getScrollRemainder() + scrollDelta)
                  val wholeNotches: Int = var10000.getScrollRemainder().toInt()
                  if (wholeNotches != 0) {
                     var10000.setScrollRemainder(var10000.getScrollRemainder() - wholeNotches.toDouble())
                     magnifications.put(profile, RangesKt.coerceIn(INSTANCE.selected(profile, var8) + wholeNotches.toDouble() * 0.5, var8.getMin(), var8.getMax()))
                  }

                  return true
               }
            }

            return false
         }
      } else {
         return false
      }
   }

   @JvmStatic
   public fun currentView(player: Player? = MinecraftUtil.getMc().player as Player): VehicleOpticalZoomView? {
      if (player == null) {
         return null
      } else {
         val var10000: VehicleOpticalZoomController.Context = INSTANCE.resolveContext(player)
         if (var10000 == null) {
            return null
         } else {
            val var4: VehicleOpticalZoomController.HoldSession = INSTANCE.activeSession(player)
            return INSTANCE.view(var10000.getProfile(), var10000.getBounds(), (if (var4 != null) var4.getProfile() else null) === var10000.getProfile())
         }
      }
   }

   @JvmStatic
   public fun activeView(player: Player? = MinecraftUtil.getMc().player as Player): VehicleOpticalZoomView? {
      if (player == null) {
         return null
      } else {
         label13:
         if (INSTANCE.activeSession(player) == null) {
            return null
         } else {
            val var10000: VehicleOpticalZoomController.Context = INSTANCE.resolveContext(player)
            return if (var10000 == null) null else INSTANCE.view(var10000.getProfile(), var10000.getBounds(), true)
         }
      }
   }

   private fun VehicleOpticalZoomProfile.view(bounds: ZoomBounds, heldActive: Boolean): VehicleOpticalZoomView {
      return VehicleOpticalZoomView(`$this$view`, this.selected(`$this$view`, bounds), bounds.getMin(), bounds.getMax(), heldActive)
   }

   private fun selected(profile: VehicleOpticalZoomProfile, bounds: ZoomBounds): Double {
      var var10000: java.lang.Double = magnifications.get(profile)
      val var8: java.lang.Double = var10000 ?: profile.getDefaultMagnification()
      val it: Double = var8.doubleValue()
      var10000 = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var8 else null
      val clamped: Double = RangesKt.coerceIn(var10000 ?: profile.getDefaultMagnification(), bounds.getMin(), bounds.getMax())
      magnifications.put(profile, clamped)
      return clamped
   }

   private fun activeSession(player: Player): com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.HoldSession? {
      if (session == null) {
         return null
      } else {
         val active: VehicleOpticalZoomController.HoldSession = session
         if (this.contextMatches(session, player)
            && ModKeyMappings.VEHICLE_HOLD_ZOOM.getKey() == active.getPressedInput()
            && !MinecraftUtil.getNotInGame()
            && ClientEventHandler.zoomVehicle) {
            return active
         } else {
            this.clearHold(active)
            return null
         }
      }
   }

   private fun clearHold(active: com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.HoldSession) {
      if (session === active) {
         session = null
         if (!ClickEventHandler.switchZoom) {
            ClientEventHandler.zoomVehicle = false
         }
      }
   }

   private fun contextMatches(active: com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.HoldSession, player: Player?): Boolean {
      if (player != null && !player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         if (MinecraftUtil.getMc().level === active.getLevel() && player.level() === active.getLevel() && player.getUUID() == active.getPlayerUuid()) {
            val var10000: VehicleOpticalZoomController.Context = this.resolveContext(player)
            if (var10000 == null) {
               return false
            } else {
               return var10000.getVehicle() === active.getVehicle()
                  && var10000.getVehicle().getUUID() == active.getVehicleUuid()
                  && var10000.getSeatIndex() == active.getSeatIndex()
                  && var10000.getProfile() === active.getProfile()
            }
         } else {
            return false
         }
      } else {
         return false
      }
   }

   private fun resolveContext(player: Player): com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.Context? {
      if (!player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         val profile: Entity = player.getVehicle()
         val var10000: VehicleEntity = profile as? VehicleEntity
         if ((profile as? VehicleEntity) == null) {
            return null
         } else {
            val seatIndex: Int = var10000.getSeatIndex(player as Entity)
            if (seatIndex >= 0 && var10000.banHand(player as LivingEntity) && (var10000.hasWeapon(seatIndex) || var10000.isFixedWingFlightVehicle())) {
               val var7: VehicleOpticalZoomProfile
               if (var10000.isFixedWingFlightVehicle() && seatIndex == 0) {
                  var7 = VehicleOpticalZoomProfile.FIXED_WING_PILOT
               } else {
                  if (var10000.getVehicleType() === VehicleType.HELICOPTER) {
                     var7 = if (seatIndex == 0) VehicleOpticalZoomProfile.HELICOPTER_PILOT else VehicleOpticalZoomProfile.HELICOPTER_GUNNER
                  } else {
                     if (!CollectionsKt.contains(ARMORED_GROUND_TYPES, var10000.getVehicleType())) {
                        return null
                     }

                     var7 = if (seatIndex == var10000.getTurretControllerIndex())
                        VehicleOpticalZoomProfile.TANK_PRIMARY
                        else
                        (
                           if (var10000.isPassengerWeaponStationHeavyMachineGun(seatIndex, var10000.getPrimaryWeaponIndex(seatIndex)))
                              VehicleOpticalZoomProfile.TANK_PASSENGER_HMG
                              else
                              null
                        )
                  }

                  if (var7 == null) {
                     return null
                  }
               }

               return VehicleOpticalZoomController.Context(
                  var10000,
                  seatIndex,
                  var7,
                  if (var7 === VehicleOpticalZoomProfile.TANK_PRIMARY)
                     this.authoredGroundBounds(var10000, this.fallbackBounds(var7))
                     else
                     this.fallbackBounds(var7)
               )
            } else {
               return null
            }
         }
      } else {
         return null
      }
   }

   private fun VehicleOpticalZoomProfile.fallbackBounds(): ZoomBounds {
      return ZoomBounds(`$this$fallbackBounds`.getMinMagnification(), `$this$fallbackBounds`.getMaxMagnification())
   }

   private fun authoredGroundBounds(vehicle: VehicleEntity, fallback: ZoomBounds): ZoomBounds {
      val var5: VehicleOpticalZoomController = this

      var max: VehicleOpticalZoomController
      try {
         max = var5
         max = (VehicleOpticalZoomController)Result.constructor-impl(vehicle.computed().getOpticalZoomRange())
      } catch (var10: java.lang.Throwable) {
         max = (VehicleOpticalZoomController)Result.constructor-impl(ResultKt.createFailure(var10))
      }

      val var10000: Vec2 = (if (Result.isFailure-impl(max)) null else max) as Vec2
      if (var10000 == null) {
         return fallback
      } else {
         val min: Double = var10000.x
         val var12: Double = var10000.y
         return if (!java.lang.Double.isInfinite(min)
               && !java.lang.Double.isNaN(min)
               && !java.lang.Double.isInfinite(var12)
               && !java.lang.Double.isNaN(var12)
               && min > 0.0
               && var12 > min)
            ZoomBounds(min, var12)
            else
            fallback
      }
   }

   @JvmStatic
   fun {
      val var0: EnumMap = new EnumMap<>(VehicleOpticalZoomProfile::class.java)
      val `$this$magnifications_u24lambda_u241`: EnumMap = var0

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         `$this$magnifications_u24lambda_u241`.put(
            `element$iv` as VehicleOpticalZoomProfile, (`element$iv` as VehicleOpticalZoomProfile).getDefaultMagnification()
         )
      }

      magnifications = var0
      ARMORED_GROUND_TYPES = SetsKt.setOf(new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.DEFENSE})
   }

   private data class Context(vehicle: VehicleEntity, seatIndex: Int, profile: VehicleOpticalZoomProfile, bounds: ZoomBounds) {
      public final val vehicle: VehicleEntity
      public final val seatIndex: Int
      public final val profile: VehicleOpticalZoomProfile
      public final val bounds: ZoomBounds

      init {
         this.vehicle = vehicle
         this.seatIndex = seatIndex
         this.profile = profile
         this.bounds = bounds
      }

      public operator fun component1(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component2(): Int {
         return this.seatIndex
      }

      public operator fun component3(): VehicleOpticalZoomProfile {
         return this.profile
      }

      public operator fun component4(): ZoomBounds {
         return this.bounds
      }

      public fun copy(
         vehicle: VehicleEntity = this.vehicle,
         seatIndex: Int = this.seatIndex,
         profile: VehicleOpticalZoomProfile = this.profile,
         bounds: ZoomBounds = this.bounds
      ): com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.Context {
         return VehicleOpticalZoomController.Context(vehicle, seatIndex, profile, bounds)
      }

      public override fun toString(): String {
         return "Context(vehicle=${this.vehicle}, seatIndex=${this.seatIndex}, profile=${this.profile}, bounds=${this.bounds})"
      }

      public override fun hashCode(): Int {
         return ((this.vehicle.hashCode() * 31 + Integer.hashCode(this.seatIndex)) * 31 + this.profile.hashCode()) * 31 + this.bounds.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleOpticalZoomController.Context) {
            return false
         } else {
            val var2: VehicleOpticalZoomController.Context = other as VehicleOpticalZoomController.Context
            if (!(this.vehicle == (other as VehicleOpticalZoomController.Context).vehicle)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.profile != var2.profile) {
               return false
            } else {
               return this.bounds == var2.bounds
            }
         }
      }
   }

   private data class HoldSession(playerUuid: UUID,
      level: Any,
      vehicle: VehicleEntity,
      vehicleUuid: UUID,
      seatIndex: Int,
      profile: VehicleOpticalZoomProfile,
      pressedInput: Key,
      scrollRemainder: Double = 0.0
   ) {
      public final val playerUuid: UUID
      public final val level: Any
      public final val vehicle: VehicleEntity
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val profile: VehicleOpticalZoomProfile
      public final val pressedInput: Key

      public final var scrollRemainder: Double
         internal set

      init {
         this.playerUuid = playerUuid
         this.level = level
         this.vehicle = vehicle
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.profile = profile
         this.pressedInput = pressedInput
         this.scrollRemainder = scrollRemainder
      }

      public operator fun component1(): UUID {
         return this.playerUuid
      }

      public operator fun component2(): Any {
         return this.level
      }

      public operator fun component3(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component4(): UUID {
         return this.vehicleUuid
      }

      public operator fun component5(): Int {
         return this.seatIndex
      }

      public operator fun component6(): VehicleOpticalZoomProfile {
         return this.profile
      }

      public operator fun component7(): Key {
         return this.pressedInput
      }

      public operator fun component8(): Double {
         return this.scrollRemainder
      }

      public fun copy(
         playerUuid: UUID = this.playerUuid,
         level: Any = this.level,
         vehicle: VehicleEntity = this.vehicle,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         profile: VehicleOpticalZoomProfile = this.profile,
         pressedInput: Key = this.pressedInput,
         scrollRemainder: Double = this.scrollRemainder
      ): com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController.HoldSession {
         return VehicleOpticalZoomController.HoldSession(playerUuid, level, vehicle, vehicleUuid, seatIndex, profile, pressedInput, scrollRemainder)
      }

      public override fun toString(): String {
         return "HoldSession(playerUuid=${this.playerUuid}, level=${this.level}, vehicle=${this.vehicle}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, profile=${this.profile}, pressedInput=${this.pressedInput}, scrollRemainder=${this.scrollRemainder})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             ((this.playerUuid.hashCode() * 31 + this.level.hashCode()) * 31 + this.vehicle.hashCode()) * 31
                                                + this.vehicleUuid.hashCode()
                                          )
                                          * 31
                                       + Integer.hashCode(this.seatIndex)
                                 )
                                 * 31
                              + this.profile.hashCode()
                        )
                        * 31
                     + this.pressedInput.hashCode()
               )
               * 31
            + java.lang.Double.hashCode(this.scrollRemainder)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleOpticalZoomController.HoldSession) {
            return false
         } else {
            val var2: VehicleOpticalZoomController.HoldSession = other as VehicleOpticalZoomController.HoldSession
            if (!(this.playerUuid == (other as VehicleOpticalZoomController.HoldSession).playerUuid)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.vehicle == var2.vehicle)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.profile != var2.profile) {
               return false
            } else if (!(this.pressedInput == var2.pressedInput)) {
               return false
            } else {
               return java.lang.Double.compare(this.scrollRemainder, var2.scrollRemainder) == 0
            }
         }
      }
   }
}
