package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.client.camera.AircraftHeadLook.Angles
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.InputConstants.Key
import java.util.UUID
import net.minecraft.client.Camera
import net.minecraft.client.CameraType
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import org.joml.Vector3d
import org.joml.Vector3f

public object VehicleFreeCameraController {
   private final var session: com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Session?
   private final var restoration: com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Restoration?
   private final var restorationObserved: Boolean
   private final var mouseResetPending: Boolean
   private final var releaseSequence: Long

   @JvmStatic
   public fun handleInput(input: Key, action: Int) {
      switch (action) {
         case 0:
            INSTANCE.release(input)
            break
         case 1:
            INSTANCE.begin(input)
         default:
      }
   }

   private fun begin(input: Key) {
      if (session == null && !AircraftTvClient.active() && ModKeyMappings.FREE_CAMERA.isActiveAndMatches(input)) {
         val var10000: LocalPlayer = MinecraftUtil.getMc().player
         if (var10000 != null) {
            val var12: ClientLevel = MinecraftUtil.getMc().level
            if (var12 != null) {
               val camera: Entity = var10000.getVehicle()
               val var13: VehicleEntity = camera as? VehicleEntity
               if ((camera as? VehicleEntity) != null) {
                  val seatIndex: Int = var13.getSeatIndex(var10000 as Entity)
                  if (!MinecraftUtil.getNotInGame() && !var10000.isSpectator() && var10000.isAlive() && !var10000.isRemoved()) {
                     if (seatIndex >= 0 && var13.allowFreeCam()) {
                        val var9: Camera = MinecraftUtil.getMc().gameRenderer.getMainCamera()
                        var head: Float = var9.getYRot()
                        if (!java.lang.Float.isInfinite(head) && !java.lang.Float.isNaN(head)) {
                           head = var9.getXRot()
                           if (!java.lang.Float.isInfinite(head) && !java.lang.Float.isNaN(head)) {
                              val var14: AircraftHeadLook.Angles
                              if (VehicleFreeCameraControllerKt.aircraftBodyReturn(var13.getVehicleType())
                                 && MinecraftUtil.getMc().options.getCameraType() === CameraType.FIRST_PERSON) {
                                 val look: Vector3f = var9.getLookVector()
                                 var14 = AircraftHeadLook.INSTANCE
                                    .fromWorld(
                                       var13.getVehicleTransform(MinecraftUtil.getMc().getFrameTime()),
                                       Vector3d(look.x().toDouble(), look.y().toDouble(), look.z().toDouble())
                                    )
                                 if (var14 == null) {
                                    return
                                 }
                              } else {
                                 var14 = null
                              }

                              if (var14 != null && PilotNoseCamera.inNoseView(var10000 as Player, var13)) {
                                 var14.limitToNoseView()
                              }

                              restoration = null
                              restorationObserved = false
                              val var10002: UUID = var10000.getUUID()
                              val var10005: UUID = var13.getUUID()
                              session = VehicleFreeCameraController.Session(
                                 var10002,
                                 var12,
                                 var13,
                                 var10005,
                                 seatIndex,
                                 input,
                                 var9.getYRot(),
                                 var9.getXRot(),
                                 ClientMouseHandler.freeCameraYaw,
                                 ClientMouseHandler.freeCameraPitch,
                                 var9.getYRot(),
                                 var9.getXRot(),
                                 var14,
                                 0,
                                 8192,
                                 null
                              )
                              this.resetMouseAtEdge()
                              return
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private fun release(input: Key) {
      if (session != null) {
         val active: VehicleFreeCameraController.Session = session
         if (input == session.getPressedInput()) {
            this.finish(active, this.contextMatches(active, MinecraftUtil.getMc().player as Player) && !MinecraftUtil.getNotInGame())
         }
      }
   }

   @JvmStatic
   public fun clearForSensorView() {
      if (session != null) {
         INSTANCE.finish(session, false)
      }

      restoration = null
      restorationObserved = false
   }

   @JvmStatic
   public fun tick(player: LocalPlayer?) {
      if (restorationObserved) {
         restoration = null
         restorationObserved = false
      } else {
         val active: VehicleFreeCameraController.Restoration = restoration
         if (restoration != null) {
            val bindingMatches: Entity = if (player != null) player.getVehicle() else null
            val contextMatches: VehicleEntity = bindingMatches as? VehicleEntity
            restoration.setClientTicks(restoration.getClientTicks() + 1)
            if (MinecraftUtil.getNotInGame() || !INSTANCE.restorationMatches(active, player as Player, contextMatches) || active.getClientTicks() > 4) {
               restoration = null
            }
         }
      }

      if (session != null) {
         val var5: VehicleFreeCameraController.Session = session
         session.setClientTicks(session.getClientTicks() + 1)
         val var7: Boolean = INSTANCE.contextMatches(var5, player as Player)
         if (!var7
            || !(ModKeyMappings.FREE_CAMERA.getKey() == var5.getPressedInput())
            || var5.getClientTicks() > 1 && !ModKeyMappings.FREE_CAMERA.isDown()
            || MinecraftUtil.getNotInGame()) {
            INSTANCE.finish(var5, var7 && !MinecraftUtil.getNotInGame())
         }
      }
   }

   private fun contextMatches(active: com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Session, player: Player?): Boolean {
      if (player != null && !player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         if (MinecraftUtil.getMc().level != active.getLevel() || player.level() != active.getLevel()) {
            return false
         } else if (!(player.getUUID() == active.getPlayerUuid())) {
            return false
         } else {
            val var4: Entity = player.getVehicle()
            val var10000: VehicleEntity = var4 as? VehicleEntity
            if ((var4 as? VehicleEntity) == null) {
               return false
            } else if (var10000 === active.getVehicle() && var10000.getUUID() == active.getVehicleUuid() && var10000.allowFreeCam()) {
               return var10000.getSeatIndex(player as Entity) == active.getSeatIndex()
            } else {
               return false
            }
         }
      } else {
         return false
      }
   }

   private fun restorationMatches(
      saved: com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Restoration,
      player: Player?,
      vehicle: VehicleEntity?
   ): Boolean {
      if (player == null || vehicle == null || MinecraftUtil.getMc().level != saved.getLevel() || player.level() != saved.getLevel()) {
         return false
      } else if (player.getUUID() == saved.getPlayerUuid() && vehicle === saved.getVehicle() && vehicle.getUUID() == saved.getVehicleUuid()) {
         return player.getVehicle() === vehicle && vehicle.getSeatIndex(player as Entity) == saved.getSeatIndex()
      } else {
         return false
      }
   }

   private fun finish(active: com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Session, restoreEntryView: Boolean) {
      if (session === active) {
         session = null
         val bodyCamera: Boolean = VehicleFreeCameraControllerKt.aircraftBodyReturn(active.getVehicle().getVehicleType())
         ClientMouseHandler.freeCameraYaw = if (bodyCamera) 0.0 else active.getEntryOffsetYaw()
         ClientMouseHandler.freeCameraPitch = if (bodyCamera) 0.0 else active.getEntryOffsetPitch()
         if (bodyCamera) {
            if (restoreEntryView) {
               FixedWingDynamicCamera.onFreeCameraReleased(active.getVehicle())
            } else {
               FixedWingDynamicCamera.INSTANCE.reset()
            }

            VehicleCameraResolver.updateFreeCameraSession(active.getPlayerUuid(), false)
         }

         restoration = if (restoreEntryView && !bodyCamera)
            VehicleFreeCameraController.Restoration(
               active.getPlayerUuid(),
               active.getLevel(),
               active.getVehicle(),
               active.getVehicleUuid(),
               active.getSeatIndex(),
               active.getEntryYaw(),
               active.getEntryPitch(),
               0,
               128,
               null
            )
            else
            null
         restorationObserved = false
         val var4: Int = releaseSequence++
         this.resetMouseAtEdge()
      }
   }

   private fun resetMouseAtEdge() {
      ClientMouseHandler.resetFreeCameraSampling()
      mouseResetPending = true
   }

   @JvmStatic
   public fun getReleaseSequence(): Long {
      return releaseSequence
   }

   @JvmStatic
   public fun applyMouseDelta(yawDegrees: Float, pitchDegrees: Float) {
      if (session != null) {
         val active: VehicleFreeCameraController.Session = session
         val head: AircraftHeadLook.Angles = session.getHead()
         val var6: Float
         if (head != null) {
            var6 = head.turn.toFloat()(yawDegrees.toDouble(), pitchDegrees.toDouble())
         } else {
            active.setYaw(Mth.wrapDegrees(active.getYaw() + yawDegrees))
            val acceptedPitch: Float = active.getPitchBand().clamp(active.getPitch() + pitchDegrees)
            var6 = acceptedPitch - active.getPitch()
            active.setPitch(acceptedPitch)
         }

         ClientMouseHandler.freeCameraYaw = Mth.wrapDegrees(ClientMouseHandler.freeCameraYaw - yawDegrees.toDouble())
         ClientMouseHandler.freeCameraPitch = Mth.wrapDegrees(ClientMouseHandler.freeCameraPitch + var6.toDouble())
      }
   }

   @JvmStatic
   public fun followBody(player: Player?, vehicle: VehicleEntity?, partialTicks: Float) {
      if (session != null) {
         val active: VehicleFreeCameraController.Session = session
         val var10000: AircraftHeadLook.Angles = session.getHead()
         if (var10000 != null) {
            if (player != null
               && vehicle != null
               && !java.lang.Float.isInfinite(partialTicks)
               && !java.lang.Float.isNaN(partialTicks)
               && INSTANCE.contextMatches(active, player)) {
               val var6: Vec2 = var10000.world(vehicle.getVehicleTransform(partialTicks))
               if (var6 != null) {
                  active.setYaw(var6.x)
                  active.setPitch(var6.y)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun isActive(): Boolean {
      return session != null
   }

   @JvmStatic
   public fun isActive(player: Player): Boolean {
      return session != null && INSTANCE.contextMatches(session, player)
   }

   @JvmStatic
   public fun hasPresentation(player: Player?, vehicle: VehicleEntity?): Boolean {
      if (session != null && player != null && vehicle != null && INSTANCE.contextMatches(session, player)) {
         return true
      } else {
         return restoration != null && INSTANCE.restorationMatches(restoration, player, vehicle)
      }
   }

   @JvmStatic
   public fun rotationOverride(player: Player?, vehicle: VehicleEntity?): Vec2? {
      val active: VehicleFreeCameraController.Session = session
      if (session != null && player != null && vehicle != null && INSTANCE.contextMatches(session, player)) {
         return Vec2(active.getYaw(), active.getPitch())
      } else if (restoration == null) {
         return null
      } else {
         val saved: VehicleFreeCameraController.Restoration = restoration
         if (!INSTANCE.restorationMatches(restoration, player, vehicle)) {
            return null
         } else {
            restorationObserved = true
            return Vec2(saved.getYaw(), saved.getPitch())
         }
      }
   }

   @JvmStatic
   public fun heldRotation(player: Player?, vehicle: VehicleEntity?): Vec2? {
      val active: VehicleFreeCameraController.Session = session
      if (session != null && player != null && vehicle != null && INSTANCE.contextMatches(session, player)) {
         return Vec2(active.getYaw(), active.getPitch())
      } else if (restoration == null) {
         return null
      } else {
         val saved: VehicleFreeCameraController.Restoration = restoration
         return if (INSTANCE.restorationMatches(restoration, player, vehicle)) Vec2(saved.getYaw(), saved.getPitch()) else null
      }
   }

   @JvmStatic
   public fun consumeMouseReset(): Boolean {
      val pending: Boolean = mouseResetPending
      mouseResetPending = false
      return pending
   }

   private data class Restoration(playerUuid: UUID,
      level: Any,
      vehicle: VehicleEntity,
      vehicleUuid: UUID,
      seatIndex: Int,
      yaw: Float,
      pitch: Float,
      clientTicks: Int = 0
   ) {
      public final val playerUuid: UUID
      public final val level: Any
      public final val vehicle: VehicleEntity
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val yaw: Float
      public final val pitch: Float

      public final var clientTicks: Int
         internal set

      init {
         this.playerUuid = playerUuid
         this.level = level
         this.vehicle = vehicle
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.yaw = yaw
         this.pitch = pitch
         this.clientTicks = clientTicks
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

      public operator fun component6(): Float {
         return this.yaw
      }

      public operator fun component7(): Float {
         return this.pitch
      }

      public operator fun component8(): Int {
         return this.clientTicks
      }

      public fun copy(
         playerUuid: UUID = this.playerUuid,
         level: Any = this.level,
         vehicle: VehicleEntity = this.vehicle,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         yaw: Float = this.yaw,
         pitch: Float = this.pitch,
         clientTicks: Int = this.clientTicks
      ): com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Restoration {
         return VehicleFreeCameraController.Restoration(playerUuid, level, vehicle, vehicleUuid, seatIndex, yaw, pitch, clientTicks)
      }

      public override fun toString(): String {
         return "Restoration(playerUuid=${this.playerUuid}, level=${this.level}, vehicle=${this.vehicle}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, yaw=${this.yaw}, pitch=${this.pitch}, clientTicks=${this.clientTicks})"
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
                              + java.lang.Float.hashCode(this.yaw)
                        )
                        * 31
                     + java.lang.Float.hashCode(this.pitch)
               )
               * 31
            + Integer.hashCode(this.clientTicks)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleFreeCameraController.Restoration) {
            return false
         } else {
            val var2: VehicleFreeCameraController.Restoration = other as VehicleFreeCameraController.Restoration
            if (!(this.playerUuid == (other as VehicleFreeCameraController.Restoration).playerUuid)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.vehicle == var2.vehicle)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (java.lang.Float.compare(this.yaw, var2.yaw) != 0) {
               return false
            } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
               return false
            } else {
               return this.clientTicks == var2.clientTicks
            }
         }
      }
   }

   private data class Session(playerUuid: UUID,
      level: Any,
      vehicle: VehicleEntity,
      vehicleUuid: UUID,
      seatIndex: Int,
      pressedInput: Key,
      entryYaw: Float,
      entryPitch: Float,
      entryOffsetYaw: Double,
      entryOffsetPitch: Double,
      yaw: Float,
      pitch: Float,
      head: Angles?,
      clientTicks: Int = 0
   ) {
      public final val playerUuid: UUID
      public final val level: Any
      public final val vehicle: VehicleEntity
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val pressedInput: Key
      public final val entryYaw: Float
      public final val entryPitch: Float
      public final val entryOffsetYaw: Double
      public final val entryOffsetPitch: Double

      public final var yaw: Float
         internal set

      public final var pitch: Float
         internal set

      public final val head: Angles?

      public final var clientTicks: Int
         internal set

      public final val pitchBand: VehicleFreeCameraPitchBand

      init {
         this.playerUuid = playerUuid
         this.level = level
         this.vehicle = vehicle
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.pressedInput = pressedInput
         this.entryYaw = entryYaw
         this.entryPitch = entryPitch
         this.entryOffsetYaw = entryOffsetYaw
         this.entryOffsetPitch = entryOffsetPitch
         this.yaw = yaw
         this.pitch = pitch
         this.head = head
         this.clientTicks = clientTicks
         this.pitchBand = VehicleFreeCameraPitchBand(this.entryPitch)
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

      public operator fun component6(): Key {
         return this.pressedInput
      }

      public operator fun component7(): Float {
         return this.entryYaw
      }

      public operator fun component8(): Float {
         return this.entryPitch
      }

      public operator fun component9(): Double {
         return this.entryOffsetYaw
      }

      public operator fun component10(): Double {
         return this.entryOffsetPitch
      }

      public operator fun component11(): Float {
         return this.yaw
      }

      public operator fun component12(): Float {
         return this.pitch
      }

      public operator fun component13(): Angles? {
         return this.head
      }

      public operator fun component14(): Int {
         return this.clientTicks
      }

      public fun copy(
         playerUuid: UUID = this.playerUuid,
         level: Any = this.level,
         vehicle: VehicleEntity = this.vehicle,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         pressedInput: Key = this.pressedInput,
         entryYaw: Float = this.entryYaw,
         entryPitch: Float = this.entryPitch,
         entryOffsetYaw: Double = this.entryOffsetYaw,
         entryOffsetPitch: Double = this.entryOffsetPitch,
         yaw: Float = this.yaw,
         pitch: Float = this.pitch,
         head: Angles? = this.head,
         clientTicks: Int = this.clientTicks
      ): com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController.Session {
         return VehicleFreeCameraController.Session(
            playerUuid,
            level,
            vehicle,
            vehicleUuid,
            seatIndex,
            pressedInput,
            entryYaw,
            entryPitch,
            entryOffsetYaw,
            entryOffsetPitch,
            yaw,
            pitch,
            head,
            clientTicks
         )
      }

      public override fun toString(): String {
         return "Session(playerUuid=${this.playerUuid}, level=${this.level}, vehicle=${this.vehicle}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, pressedInput=${this.pressedInput}, entryYaw=${this.entryYaw}, entryPitch=${this.entryPitch}, entryOffsetYaw=${this.entryOffsetYaw}, entryOffsetPitch=${this.entryOffsetPitch}, yaw=${this.yaw}, pitch=${this.pitch}, head=${this.head}, clientTicks=${this.clientTicks})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (
                                                                                          (
                                                                                                   (
                                                                                                            (
                                                                                                                     this.playerUuid.hashCode() * 31
                                                                                                                        + this.level.hashCode()
                                                                                                                  )
                                                                                                                  * 31
                                                                                                               + this.vehicle.hashCode()
                                                                                                         )
                                                                                                         * 31
                                                                                                      + this.vehicleUuid.hashCode()
                                                                                                )
                                                                                                * 31
                                                                                             + Integer.hashCode(this.seatIndex)
                                                                                       )
                                                                                       * 31
                                                                                    + this.pressedInput.hashCode()
                                                                              )
                                                                              * 31
                                                                           + java.lang.Float.hashCode(this.entryYaw)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Float.hashCode(this.entryPitch)
                                                            )
                                                            * 31
                                                         + java.lang.Double.hashCode(this.entryOffsetYaw)
                                                   )
                                                   * 31
                                                + java.lang.Double.hashCode(this.entryOffsetPitch)
                                          )
                                          * 31
                                       + java.lang.Float.hashCode(this.yaw)
                                 )
                                 * 31
                              + java.lang.Float.hashCode(this.pitch)
                        )
                        * 31
                     + (if (this.head == null) 0 else this.head.hashCode())
               )
               * 31
            + Integer.hashCode(this.clientTicks)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleFreeCameraController.Session) {
            return false
         } else {
            val var2: VehicleFreeCameraController.Session = other as VehicleFreeCameraController.Session
            if (!(this.playerUuid == (other as VehicleFreeCameraController.Session).playerUuid)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.vehicle == var2.vehicle)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (!(this.pressedInput == var2.pressedInput)) {
               return false
            } else if (java.lang.Float.compare(this.entryYaw, var2.entryYaw) != 0) {
               return false
            } else if (java.lang.Float.compare(this.entryPitch, var2.entryPitch) != 0) {
               return false
            } else if (java.lang.Double.compare(this.entryOffsetYaw, var2.entryOffsetYaw) != 0) {
               return false
            } else if (java.lang.Double.compare(this.entryOffsetPitch, var2.entryOffsetPitch) != 0) {
               return false
            } else if (java.lang.Float.compare(this.yaw, var2.yaw) != 0) {
               return false
            } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
               return false
            } else if (!(this.head == var2.head)) {
               return false
            } else {
               return this.clientTicks == var2.clientTicks
            }
         }
      }
   }
}
