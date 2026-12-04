package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.VehicleHelicopterAtgmCameraRayMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import org.joml.Vector3f

@OnlyIn(Dist.CLIENT)
public object VehicleHelicopterAtgmCameraRayClient {
   private final var context: com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context?
   private final var pending: com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.PendingSample?
   private final var streamWasEligible: Boolean
   private final var contextEpoch: Long
   private final var sequence: Long
   private final var clientTick: Long

   @JvmStatic
   public fun tickClientEnd() {
      clientTick = INSTANCE.nextNonnegative(clientTick)
      val minecraft: Minecraft = Minecraft.getInstance()
      val player: LocalPlayer = minecraft.player
      val current: Entity = if (minecraft.player != null) minecraft.player.getVehicle() else null
      val vehicle: VehicleEntity = current as? VehicleEntity
      val var10: VehicleHelicopterAtgmCameraRayClient.Context = if (minecraft.player != null)
         (if ((current as? VehicleEntity) != null) INSTANCE.contextOf(minecraft.player as Player, current as? VehicleEntity) else null)
         else
         null
      if (minecraft.player != null && vehicle != null && var10 != null) {
         if (!(context == var10)) {
            context = var10
            contextEpoch = INSTANCE.nextNonnegative(contextEpoch)
            streamWasEligible = false
            pending = null
         }

         val var13: VehicleHelicopterAtgmCameraRayClient = INSTANCE
         if (!var13.eligible(minecraft, player as Player, vehicle)) {
            pending = null
            streamWasEligible = false
         } else if (!streamWasEligible) {
            streamWasEligible = true
            contextEpoch = INSTANCE.nextNonnegative(contextEpoch)
            pending = null
         } else {
            if (pending != null) {
               val v: VehicleHelicopterAtgmCameraRayClient.PendingSample = pending
               val var14: VehicleHelicopterAtgmCameraRayClient.PendingSample = if (pending.getContext() == var10) v else null
               if (var14 != null) {
                  pending = null
                  sequence = INSTANCE.nextNonnegative(sequence)
                  MinecraftUtil.sendPacketToServer(
                     VehicleHelicopterAtgmCameraRayMessage(
                        var10.getPlayerUuid(),
                        var10.getVehicleId(),
                        var10.getVehicleUuid(),
                        var10.getDimension(),
                        var10.getSeatIndex(),
                        contextEpoch,
                        sequence,
                        clientTick,
                        INSTANCE.toSerializedVector(var14.getOrigin()),
                        INSTANCE.toSerializedVector(var14.getDirection())
                     )
                  )
                  return
               }
            }

            val var11: VehicleHelicopterAtgmCameraRayClient = INSTANCE
            pending = null
         }
      } else {
         INSTANCE.clearSession()
      }
   }

   @JvmStatic
   public fun capturePresented() {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (minecraft.player != null) {
         val player: LocalPlayer = minecraft.player
         val camera: Entity = minecraft.player.getVehicle()
         val var10000: VehicleEntity = camera as? VehicleEntity
         if ((camera as? VehicleEntity) != null) {
            val var12: VehicleHelicopterAtgmCameraRayClient.Context = INSTANCE.contextOf(player as Player, var10000)
            if (var12 != null) {
               val var13: VehicleHelicopterAtgmCameraRayClient = INSTANCE
               if (var13.eligible(minecraft, player as Player, var10000)) {
                  if (!(context == var12)) {
                     context = var12
                     contextEpoch = INSTANCE.nextNonnegative(contextEpoch)
                     streamWasEligible = false
                     pending = null
                  }

                  val var11: Camera = minecraft.gameRenderer.getMainCamera()
                  val origin: Vec3 = var11.getPosition()
                  val direction: Vec3 = Vec3(var11.getLookVector())
                  val var14: VehicleHelicopterAtgmCameraRayClient = INSTANCE
                  if (var14.isFinite(origin) && INSTANCE.isFinite(direction)) {
                     if (!(origin.distanceToSqr(var10000.position()) > 4096.0)) {
                        val lengthSquared: Double = direction.lengthSqr()
                        if (!(lengthSquared < 1.0E-8) && !java.lang.Double.isInfinite(lengthSquared) && !java.lang.Double.isNaN(lengthSquared)) {
                           val var10004: Vec3 = direction.normalize()
                           pending = VehicleHelicopterAtgmCameraRayClient.PendingSample(var12, origin, var10004)
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun clear() {
      INSTANCE.clearSession()
   }

   private fun contextOf(player: Player, vehicle: VehicleEntity): com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context? {
      if (player.isAlive() && !player.isSpectator() && !player.isRemoved() && !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.level() === player.level()) {
         val seatIndex: Int = vehicle.getSeatIndex(player as Entity)
         if (seatIndex >= 0 && vehicle.getNthEntity(seatIndex) === player) {
            val var10002: Int = System.identityHashCode(player.level())
            val var10003: ResourceLocation = player.level().dimension().location()
            val var10004: UUID = player.getUUID()
            val var10005: Int = vehicle.getId()
            val var10006: UUID = vehicle.getUUID()
            return VehicleHelicopterAtgmCameraRayClient.Context(var10002, var10003, var10004, var10005, var10006, seatIndex)
         } else {
            return null
         }
      } else {
         return null
      }
   }

   private fun eligible(minecraft: Minecraft, player: Player, vehicle: VehicleEntity): Boolean {
      if (minecraft.level != null
         && minecraft.screen == null
         && !minecraft.isPaused()
         && minecraft.isWindowActive()
         && player.isAlive()
         && !player.isSpectator()
         && !vehicle.isRemoved()
         && !vehicle.isWreck()
         && !VehicleFreeCameraController.hasPresentation(player, vehicle)) {
         val seatIndex: Int = vehicle.getSeatIndex(player as Entity)
         return this.hasAtgmCapableSeat(vehicle, seatIndex) || vehicle.streamsPilotTurretAim(seatIndex)
      } else {
         return false
      }
   }

   private fun hasAtgmCapableSeat(vehicle: VehicleEntity, seatIndex: Int): Boolean {
      if (vehicle.getSeat(seatIndex) == null) {
         return false
      } else {
         val `$this$any$iv`: java.lang.Iterable = vehicle.getWeaponIds(seatIndex)
         val var12: Boolean
         if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
            var12 = false
         } else {
            for (Object element$iv : $this$any$iv) {
               val var10000: GunData = vehicle.getGunData(`element$iv` as String)
               if (var10000 != null && VehicleWeaponGuidance.isAtgm(var10000)) {
                  return true
               }
            }

            var12 = false
         }

         return var12
      }
   }

   private fun clearSession() {
      context = null
      pending = null
      streamWasEligible = false
   }

   private fun nextNonnegative(value: Long): Long {
      return if (value == Long.MAX_VALUE) 0L else value + 1L
   }

   private fun Vec3.isFinite(): Boolean {
      var var2: Double = `$this$isFinite`.x
      if (!java.lang.Double.isInfinite(`$this$isFinite`.x) && !java.lang.Double.isNaN(var2)) {
         var2 = `$this$isFinite`.y
         if (!java.lang.Double.isInfinite(`$this$isFinite`.y) && !java.lang.Double.isNaN(var2)) {
            var2 = `$this$isFinite`.z
            if (!java.lang.Double.isInfinite(`$this$isFinite`.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   private fun Vec3.toSerializedVector(): Vector3f {
      return Vector3f((float)`$this$toSerializedVector`.x, (float)`$this$toSerializedVector`.y, (float)`$this$toSerializedVector`.z)
   }

   private data class Context(val levelIdentity: Int, val dimension: ResourceLocation, val playerUuid: UUID, val vehicleId: Int, val vehicleUuid: UUID, val seatIndex: Int) {
      public final val levelIdentity: Int
      public final val dimension: ResourceLocation
      public final val playerUuid: UUID
      public final val vehicleId: Int
      public final val vehicleUuid: UUID
      public final val seatIndex: Int

      init {
         this.levelIdentity = levelIdentity
         this.dimension = dimension
         this.playerUuid = playerUuid
         this.vehicleId = vehicleId
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
      }

      public operator fun component1(): Int {
         return this.levelIdentity
      }

      public operator fun component2(): ResourceLocation {
         return this.dimension
      }

      public operator fun component3(): UUID {
         return this.playerUuid
      }

      public operator fun component4(): Int {
         return this.vehicleId
      }

      public operator fun component5(): UUID {
         return this.vehicleUuid
      }

      public operator fun component6(): Int {
         return this.seatIndex
      }

      public fun copy(
         levelIdentity: Int = this.levelIdentity,
         dimension: ResourceLocation = this.dimension,
         playerUuid: UUID = this.playerUuid,
         vehicleId: Int = this.vehicleId,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex
      ): com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context {
         return VehicleHelicopterAtgmCameraRayClient.Context(levelIdentity, dimension, playerUuid, vehicleId, vehicleUuid, seatIndex)
      }

      public override fun toString(): String {
         return "Context(levelIdentity=${this.levelIdentity}, dimension=${this.dimension}, playerUuid=${this.playerUuid}, vehicleId=${this.vehicleId}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((Integer.hashCode(this.levelIdentity) * 31 + this.dimension.hashCode()) * 31 + this.playerUuid.hashCode()) * 31
                              + Integer.hashCode(this.vehicleId)
                        )
                        * 31
                     + this.vehicleUuid.hashCode()
               )
               * 31
            + Integer.hashCode(this.seatIndex)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleHelicopterAtgmCameraRayClient.Context) {
            return false
         } else {
            val var2: VehicleHelicopterAtgmCameraRayClient.Context = other as VehicleHelicopterAtgmCameraRayClient.Context
            if (this.levelIdentity != (other as VehicleHelicopterAtgmCameraRayClient.Context).levelIdentity) {
               return false
            } else if (!(this.dimension == var2.dimension)) {
               return false
            } else if (!(this.playerUuid == var2.playerUuid)) {
               return false
            } else if (this.vehicleId != var2.vehicleId) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else {
               return this.seatIndex == var2.seatIndex
            }
         }
      }
   }

   private data class PendingSample(val context: com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context, val origin: Vec3, val direction: Vec3) {
      public final val context: com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context
      public final val origin: Vec3
      public final val direction: Vec3

      init {
         this.context = context
         this.origin = origin
         this.direction = direction
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context {
         return this.context
      }

      public operator fun component2(): Vec3 {
         return this.origin
      }

      public operator fun component3(): Vec3 {
         return this.direction
      }

      public fun copy(
         context: com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.Context = this.context,
         origin: Vec3 = this.origin,
         direction: Vec3 = this.direction
      ): com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient.PendingSample {
         return VehicleHelicopterAtgmCameraRayClient.PendingSample(context, origin, direction)
      }

      public override fun toString(): String {
         return "PendingSample(context=${this.context}, origin=${this.origin}, direction=${this.direction})"
      }

      public override fun hashCode(): Int {
         return (this.context.hashCode() * 31 + this.origin.hashCode()) * 31 + this.direction.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleHelicopterAtgmCameraRayClient.PendingSample) {
            return false
         } else {
            val var2: VehicleHelicopterAtgmCameraRayClient.PendingSample = other as VehicleHelicopterAtgmCameraRayClient.PendingSample
            if (!(this.context == (other as VehicleHelicopterAtgmCameraRayClient.PendingSample).context)) {
               return false
            } else if (!(this.origin == var2.origin)) {
               return false
            } else {
               return this.direction == var2.direction
            }
         }
      }
   }
}
