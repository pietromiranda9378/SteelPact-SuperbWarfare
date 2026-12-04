package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus
import com.atsuishio.superbwarfare.network.message.receive.VehicleGeometricZeroDistanceAckMessage
import com.atsuishio.superbwarfare.network.message.send.SetVehicleGeometricZeroDistanceMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleGeometricZeroDistanceClient {
   public const val DEFAULT_DISTANCE_BLOCKS: Int = 100
   public const val MAX_FCS_ZERO_RANGE_BLOCKS: Double = 8192.0
   public const val MAX_FCS_ZERO_ELEVATION_DEGREES: Double = 180.0
   private final var observedConnection: ClientPacketListener?
   private final var nextSequence: Long
   private final var state: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.State?

   @JvmStatic
   public fun requestCycle(player: Player): Boolean {
      val minecraft: Minecraft = Minecraft.getInstance()
      val var10000: ClientPacketListener = minecraft.getConnection()
      if (var10000 == null) {
         return false
      } else if (minecraft.player != player) {
         return false
      } else {
         val var9: VehicleGeometricZeroDistanceClient.Context = INSTANCE.contextOf(player)
         if (var9 == null) {
            INSTANCE.resetContext()
            return false
         } else {
            INSTANCE.observeConnection(var10000)
            val var10: VehicleGeometricZeroDistanceClient.State = INSTANCE.ensureState(var9)
            if (var10 == null) {
               return false
            } else if (var10.getPendingFcsSequence() != null) {
               return false
            } else if (nextSequence == java.lang.Long.MAX_VALUE) {
               return false
            } else {
               nextSequence++
               var10.setLastSentSequence(nextSequence)
               val var11: Int
               if (var9.getHasFcs()) {
                  var10.setPendingDistance(null)
                  var10.setFcsState(null)
                  var10.setPendingFcsSequence(nextSequence)
                  var11 = null
               } else {
                  var10.setPendingFcsSequence(null)
                  val var12: VehicleGeometricZeroDistanceClient = INSTANCE
                  val var10001: Int = var10.getPendingDistance()
                  val value: Int = var12.nextDistance(var10001 ?: var10.getAuthoritativeDistance())
                  var10.setPendingDistance(value)
                  var11 = value
               }

               MinecraftUtil.sendPacketToServer(
                  SetVehicleGeometricZeroDistanceMessage(
                     var9.getVehicleId(), var9.getVehicleUuid(), var9.getDimension(), var9.getSeatIndex(), var9.getSelectedWeaponIndex(), var11, nextSequence
                  )
               )
               return true
            }
         }
      }
   }

   @JvmStatic
   public fun activeDistance(player: Player): Int? {
      val var10000: VehicleGeometricZeroDistanceClient.Context = INSTANCE.currentContext(player)
      if (var10000 == null) {
         return null
      } else {
         val var3: VehicleGeometricZeroDistanceClient.State = INSTANCE.ensureState(var10000)
         if (var3 == null) {
            return null
         } else if (var10000.getHasFcs()) {
            return null
         } else {
            val var4: Int = var3.getPendingDistance()
            return var4 ?: var3.getAuthoritativeDistance()
         }
      }
   }

   @JvmStatic
   public fun activeFcsState(player: Player): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView? {
      val var10000: VehicleGeometricZeroDistanceClient.Context = INSTANCE.currentContext(player)
      if (var10000 == null) {
         return null
      } else if (!var10000.getHasFcs()) {
         return null
      } else {
         val var7: VehicleGeometricZeroDistanceClient.State = INSTANCE.ensureState(var10000)
         if (var7 == null) {
            return null
         } else {
            val var8: VehicleGeometricZeroDistanceClient.ActiveFcsView = var7.getFcsState()
            if (var8 == null) {
               return null
            } else {
               if (var8.getStatus() != VehicleGeometricZeroWireStatus.INACTIVE) {
                  val var9: java.lang.Long = var7.getPendingFcsSequence()
                  if ((var9 == null || var8.getRequestSequence() >= var9.longValue()) && INSTANCE.matches(var8, var10000, var7)) {
                     return var8
                  }
               }

               return null
            }
         }
      }
   }

   @JvmStatic
   public fun accept(message: VehicleGeometricZeroDistanceAckMessage) {
      val minecraft: Minecraft = Minecraft.getInstance()
      val var10000: ClientPacketListener = minecraft.getConnection()
      if (var10000 == null) {
         val var11: VehicleGeometricZeroDistanceClient = INSTANCE
         clear()
      } else {
         INSTANCE.observeConnection(var10000)
         if (minecraft.player == null) {
            INSTANCE.resetContext()
         } else {
            val var13: VehicleGeometricZeroDistanceClient.Context = INSTANCE.currentContext(minecraft.player as Player)
            if (var13 != null) {
               val var14: VehicleGeometricZeroDistanceClient.State = INSTANCE.ensureState(var13)
               if (var14 != null) {
                  if (INSTANCE.messageContextMatches(message, var13)
                     && message.getOperatorUuid() == var13.getPlayerUuid()
                     && message.getRequestSequence() > var14.getLastAcknowledgedSequence()
                     && message.getRequestSequence() <= var14.getLastSentSequence()
                     && INSTANCE.wireSafe(message)) {
                     switch (VehicleGeometricZeroDistanceClient.WhenMappings.$EnumSwitchMapping$0[message.getStatus().ordinal()]) {
                        case 1:
                           if (var13.getHasFcs() || message.getDistanceBlocks() == null) {
                              return
                           }

                           var14.setAuthoritativeDistance(message.getDistanceBlocks())
                           var14.setPendingFcsSequence(null)
                           if (message.getRequestSequence() == var14.getLastSentSequence()) {
                              var14.setPendingDistance(null)
                           }
                           break
                        case 2:
                        case 3:
                        case 4:
                        case 5:
                        case 6:
                           if (!var13.getHasFcs() || message.getDistanceBlocks() != null) {
                              return
                           }

                           val pending: java.lang.Long = var14.getPendingFcsSequence()
                           if (pending != null && message.getRequestSequence() < pending) {
                              return
                           }

                           var14.setFcsState(
                              if (message.getStatus() === VehicleGeometricZeroWireStatus.INACTIVE)
                                 null
                                 else
                                 VehicleGeometricZeroDistanceClient.ActiveFcsView(
                                    message.getVehicleId(),
                                    message.getVehicleUuid(),
                                    message.getDimension(),
                                    message.getOperatorUuid(),
                                    message.getSeatIndex(),
                                    message.getSelectedWeaponIndex(),
                                    message.getRequestSequence(),
                                    message.getRevision(),
                                    message.getContextEpoch(),
                                    message.getAuthoritativeServerTick(),
                                    message.getStatus(),
                                    message.getMeasuredRangeBlocks(),
                                    message.getElevationOffsetDegrees(),
                                    message.getSourceTransformSequence(),
                                    message.getSourceTransformServerTick()
                                 )
                           )
                           val var9: Long = message.getRequestSequence()
                           if (pending != null) {
                              if (pending == var9) {
                                 var14.setPendingFcsSequence(null)
                              }
                           }
                           break
                        default:
                           throw NoWhenBranchMatchedException()
                     }

                     var14.setLastAcknowledgedSequence(message.getRequestSequence())
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun clear() {
      observedConnection = null
      nextSequence = 0L
      state = null
   }

   private fun resetContext() {
      state = null
   }

   private fun currentContext(player: Player): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context? {
      val minecraft: Minecraft = Minecraft.getInstance()
      val var10000: ClientPacketListener = minecraft.getConnection()
      if (var10000 == null) {
         val var6: VehicleGeometricZeroDistanceClient = this
         clear()
         return null
      } else if (minecraft.player != player) {
         this.resetContext()
         return null
      } else {
         this.observeConnection(var10000)
         var var8: VehicleGeometricZeroDistanceClient.Context = this.contextOf(player)
         if (var8 == null) {
            this.resetContext()
            var8 = null
         }

         return var8
      }
   }

   private fun contextOf(player: Player): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context? {
      val selectedWeaponIndex: Entity = player.getVehicle()
      val var10000: VehicleEntity = selectedWeaponIndex as? VehicleEntity
      if ((selectedWeaponIndex as? VehicleEntity) == null) {
         return null
      } else if (player.isAlive()
         && !player.isSpectator()
         && !player.isRemoved()
         && !var10000.isRemoved()
         && !var10000.isWreck()
         && var10000.level() === player.level()
         && var10000.resolveVehicleFlightStrategy() == null) {
         val seatIndex: Int = var10000.getSeatIndex(player as Entity)
         if (seatIndex >= 0
            && var10000.getNthEntity(seatIndex) === player
            && var10000.getTurretControllerIndex() == seatIndex
            && var10000.getNthEntity(var10000.getTurretControllerIndex()) === player) {
            val var11: Int = var10000.getSelectedWeapon(seatIndex)
            val var6: VehicleAimProfile = var10000.getVehicleAimPresentationProfile(player as Entity, VehicleAimChannel.TURRET)
            if (var6 != null) {
               val var7: VehicleAimProfile = if (var6.getDefaultMode() === VehicleAimMode.PLAYER_LOOK_AIM) var6 else null
               if (var7 != null) {
                  val var10002: Level = var10000.level()
                  val var10003: ResourceLocation = var10000.level().dimension().location()
                  val var10004: UUID = player.getUUID()
                  val var10005: Int = var10000.getId()
                  val var10006: UUID = var10000.getUUID()
                  return VehicleGeometricZeroDistanceClient.Context(
                     var10002,
                     var10003,
                     var10004,
                     var10005,
                     var10006,
                     seatIndex,
                     var11,
                     var7,
                     VehicleLaserRangefinder.INSTANCE.enabled(var10000, seatIndex, var11)
                  )
               }
            }

            return null
         } else {
            return null
         }
      } else {
         return null
      }
   }

   private fun observeConnection(connection: ClientPacketListener) {
      if (observedConnection != connection) {
         observedConnection = connection
         nextSequence = 0L
         state = null
      }
   }

   private fun ensureState(context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.State? {
      val previous: VehicleGeometricZeroDistanceClient.State = state
      if (state == null) {
         val var7: VehicleGeometricZeroDistanceClient.State = this.freshState(context)
         state = var7
         return var7
      } else if (state.getContext().getLevel() != context.getLevel()
         || !(previous.getContext().getDimension() == context.getDimension())
         || !(previous.getContext().getPlayerUuid() == context.getPlayerUuid())
         || previous.getContext().getVehicleId() != context.getVehicleId()
         || !(previous.getContext().getVehicleUuid() == context.getVehicleUuid())
         || previous.getContext().getSeatIndex() != context.getSeatIndex()) {
         val var6: VehicleGeometricZeroDistanceClient.State = this.freshState(context)
         state = var6
         return var6
      } else if (this.compatible(previous.getContext().getProfile(), context.getProfile()) && previous.getContext().getHasFcs() == context.getHasFcs()) {
         if (previous.getContext().getSelectedWeaponIndex() != context.getSelectedWeaponIndex()) {
            previous.setLastSentSequence(Math.max(previous.getLastSentSequence(), nextSequence))
            previous.setLastAcknowledgedSequence(Math.max(previous.getLastAcknowledgedSequence(), nextSequence))
            previous.setPendingDistance(null)
            previous.setFcsState(null)
            previous.setPendingFcsSequence(null)
         }

         previous.setContext(context)
         return previous
      } else {
         val var3: VehicleGeometricZeroDistanceClient.State = this.freshState(context)
         state = var3
         return var3
      }
   }

   private fun freshState(context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.State {
      return VehicleGeometricZeroDistanceClient.State(context, 0, null, null, null, nextSequence, nextSequence, 30, null)
   }

   private fun messageContextMatches(
      message: VehicleGeometricZeroDistanceAckMessage,
      context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context
   ): Boolean {
      return message.getVehicleId() == context.getVehicleId()
         && message.getVehicleUuid() == context.getVehicleUuid()
         && message.getDimension() == context.getDimension()
         && message.getSeatIndex() == context.getSeatIndex()
         && message.getSelectedWeaponIndex() == context.getSelectedWeaponIndex()
   }

   private fun matches(
      message: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView,
      context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context,
      current: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.State
   ): Boolean {
      return message.getVehicleId() == context.getVehicleId()
         && message.getVehicleUuid() == context.getVehicleUuid()
         && message.getDimension() == context.getDimension()
         && message.getOperatorUuid() == context.getPlayerUuid()
         && message.getSeatIndex() == context.getSeatIndex()
         && message.getSelectedWeaponIndex() == context.getSelectedWeaponIndex()
         && message.getRequestSequence() <= current.getLastSentSequence()
         && message.getRequestSequence() == current.getLastAcknowledgedSequence()
   }

   private fun wireSafe(message: VehicleGeometricZeroDistanceAckMessage): Boolean {
      if (message.getRequestSequence() <= 0L
         || message.getRevision() < 0L
         || message.getContextEpoch() < 0L
         || message.getAuthoritativeServerTick() < 0L
         || message.getSourceTransformServerTick() < -1L) {
         return false
      } else if (message.getDistanceBlocks() != null && !VehicleAimProfile.Companion.isSupportedGeometricZeroDistance(message.getDistanceBlocks())) {
         return false
      } else {
         val range: java.lang.Double = message.getMeasuredRangeBlocks()
         if (range != null) {
            val elevation: Double = range
            if (java.lang.Double.isInfinite(elevation) || java.lang.Double.isNaN(elevation) || range < 0.0 || range > 8192.0) {
               return false
            }
         }

         val var6: java.lang.Double = message.getElevationOffsetDegrees()
         if (var6 != null) {
            val var4: Double = var6
            if (java.lang.Double.isInfinite(var4) || java.lang.Double.isNaN(var4) || Math.abs(var6) > 180.0) {
               return false
            }
         }

         var var10000: Boolean
         switch (VehicleGeometricZeroDistanceClient.WhenMappings.$EnumSwitchMapping$0[message.getStatus().ordinal()]) {
            case 1:
               var10000 = message.getDistanceBlocks() != null
                  && message.getMeasuredRangeBlocks() == null
                  && message.getElevationOffsetDegrees() == null
                  && message.getSourceTransformSequence() == -1
                  && message.getSourceTransformServerTick() == -1L
               break
            case 2:
            case 4:
               var10000 = message.getDistanceBlocks() == null && range == null && var6 == null
               break
            case 3:
               var10000 = message.getDistanceBlocks() == null && var6 == null
               break
            case 5:
               var10000 = message.getDistanceBlocks() == null && range != null && var6 == null
               break
            case 6:
               var10000 = message.getDistanceBlocks() == null && range != null && var6 != null
               break
            default:
               throw NoWhenBranchMatchedException()
         }

         return var10000
      }
   }

   private fun compatible(previous: VehicleAimProfile, selected: VehicleAimProfile): Boolean {
      return previous.getChannel() === selected.getChannel()
         && previous.getYawRateDegreesPerSecond() == selected.getYawRateDegreesPerSecond()
         && previous.getPitchRateDegreesPerSecond() == selected.getPitchRateDegreesPerSecond()
         && previous.getMinYaw() == selected.getMinYaw()
         && previous.getMaxYaw() == selected.getMaxYaw()
         && previous.getMinPitch() == selected.getMinPitch()
         && previous.getMaxPitch() == selected.getMaxPitch()
         && previous.getSoftYawLimitDegrees() == selected.getSoftYawLimitDegrees()
         && previous.getSoftPitchLimitDegrees() == selected.getSoftPitchLimitDegrees()
         && previous.getDefaultMode() === selected.getDefaultMode()
         && previous.getSnapToNeutralWhenInactive() == selected.getSnapToNeutralWhenInactive()
         && previous.getNeutralYaw() == selected.getNeutralYaw()
         && previous.getNeutralPitch() == selected.getNeutralPitch()
         && previous.getGeometricZeroDistanceBlocks() == selected.getGeometricZeroDistanceBlocks()
   }

   private fun nextDistance(current: Int): Int {
      var var10000: Short
      switch (current) {
         case 50:
            var10000 = 100
            break
         case 100:
            var10000 = 200
            break
         default:
            var10000 = 50
      }

      return var10000
   }

   public data class ActiveFcsView(vehicleId: Int,
      vehicleUuid: UUID,
      dimension: ResourceLocation,
      operatorUuid: UUID,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      requestSequence: Long,
      revision: Long,
      contextEpoch: Long,
      authoritativeServerTick: Long,
      status: VehicleGeometricZeroWireStatus,
      measuredRangeBlocks: Double?,
      elevationOffsetDegrees: Double?,
      sourceTransformSequence: Int,
      sourceTransformServerTick: Long
   ) {
      public final val vehicleId: Int
      public final val vehicleUuid: UUID
      public final val dimension: ResourceLocation
      public final val operatorUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val requestSequence: Long
      public final val revision: Long
      public final val contextEpoch: Long
      public final val authoritativeServerTick: Long
      public final val status: VehicleGeometricZeroWireStatus
      public final val measuredRangeBlocks: Double?
      public final val elevationOffsetDegrees: Double?
      public final val sourceTransformSequence: Int
      public final val sourceTransformServerTick: Long

      init {
         this.vehicleId = vehicleId
         this.vehicleUuid = vehicleUuid
         this.dimension = dimension
         this.operatorUuid = operatorUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.requestSequence = requestSequence
         this.revision = revision
         this.contextEpoch = contextEpoch
         this.authoritativeServerTick = authoritativeServerTick
         this.status = status
         this.measuredRangeBlocks = measuredRangeBlocks
         this.elevationOffsetDegrees = elevationOffsetDegrees
         this.sourceTransformSequence = sourceTransformSequence
         this.sourceTransformServerTick = sourceTransformServerTick
      }

      public operator fun component1(): Int {
         return this.vehicleId
      }

      public operator fun component2(): UUID {
         return this.vehicleUuid
      }

      public operator fun component3(): ResourceLocation {
         return this.dimension
      }

      public operator fun component4(): UUID {
         return this.operatorUuid
      }

      public operator fun component5(): Int {
         return this.seatIndex
      }

      public operator fun component6(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component7(): Long {
         return this.requestSequence
      }

      public operator fun component8(): Long {
         return this.revision
      }

      public operator fun component9(): Long {
         return this.contextEpoch
      }

      public operator fun component10(): Long {
         return this.authoritativeServerTick
      }

      public operator fun component11(): VehicleGeometricZeroWireStatus {
         return this.status
      }

      public operator fun component12(): Double? {
         return this.measuredRangeBlocks
      }

      public operator fun component13(): Double? {
         return this.elevationOffsetDegrees
      }

      public operator fun component14(): Int {
         return this.sourceTransformSequence
      }

      public operator fun component15(): Long {
         return this.sourceTransformServerTick
      }

      public fun copy(
         vehicleId: Int = this.vehicleId,
         vehicleUuid: UUID = this.vehicleUuid,
         dimension: ResourceLocation = this.dimension,
         operatorUuid: UUID = this.operatorUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         requestSequence: Long = this.requestSequence,
         revision: Long = this.revision,
         contextEpoch: Long = this.contextEpoch,
         authoritativeServerTick: Long = this.authoritativeServerTick,
         status: VehicleGeometricZeroWireStatus = this.status,
         measuredRangeBlocks: Double? = this.measuredRangeBlocks,
         elevationOffsetDegrees: Double? = this.elevationOffsetDegrees,
         sourceTransformSequence: Int = this.sourceTransformSequence,
         sourceTransformServerTick: Long = this.sourceTransformServerTick
      ): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView {
         return VehicleGeometricZeroDistanceClient.ActiveFcsView(
            vehicleId,
            vehicleUuid,
            dimension,
            operatorUuid,
            seatIndex,
            selectedWeaponIndex,
            requestSequence,
            revision,
            contextEpoch,
            authoritativeServerTick,
            status,
            measuredRangeBlocks,
            elevationOffsetDegrees,
            sourceTransformSequence,
            sourceTransformServerTick
         )
      }

      public override fun toString(): String {
         return "ActiveFcsView(vehicleId=${this.vehicleId}, vehicleUuid=${this.vehicleUuid}, dimension=${this.dimension}, operatorUuid=${this.operatorUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, requestSequence=${this.requestSequence}, revision=${this.revision}, contextEpoch=${this.contextEpoch}, authoritativeServerTick=${this.authoritativeServerTick}, status=${this.status}, measuredRangeBlocks=${this.measuredRangeBlocks}, elevationOffsetDegrees=${this.elevationOffsetDegrees}, sourceTransformSequence=${this.sourceTransformSequence}, sourceTransformServerTick=${this.sourceTransformServerTick})"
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
                                                                                                                     (
                                                                                                                              Integer.hashCode(this.vehicleId)
                                                                                                                                    * 31
                                                                                                                                 + this.vehicleUuid.hashCode()
                                                                                                                           )
                                                                                                                           * 31
                                                                                                                        + this.dimension.hashCode()
                                                                                                                  )
                                                                                                                  * 31
                                                                                                               + this.operatorUuid.hashCode()
                                                                                                         )
                                                                                                         * 31
                                                                                                      + Integer.hashCode(this.seatIndex)
                                                                                                )
                                                                                                * 31
                                                                                             + Integer.hashCode(this.selectedWeaponIndex)
                                                                                       )
                                                                                       * 31
                                                                                    + java.lang.Long.hashCode(this.requestSequence)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Long.hashCode(this.revision)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Long.hashCode(this.contextEpoch)
                                                            )
                                                            * 31
                                                         + java.lang.Long.hashCode(this.authoritativeServerTick)
                                                   )
                                                   * 31
                                                + this.status.hashCode()
                                          )
                                          * 31
                                       + (if (this.measuredRangeBlocks == null) 0 else this.measuredRangeBlocks.hashCode())
                                 )
                                 * 31
                              + (if (this.elevationOffsetDegrees == null) 0 else this.elevationOffsetDegrees.hashCode())
                        )
                        * 31
                     + Integer.hashCode(this.sourceTransformSequence)
               )
               * 31
            + java.lang.Long.hashCode(this.sourceTransformServerTick)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleGeometricZeroDistanceClient.ActiveFcsView) {
            return false
         } else {
            val var2: VehicleGeometricZeroDistanceClient.ActiveFcsView = other as VehicleGeometricZeroDistanceClient.ActiveFcsView
            if (this.vehicleId != (other as VehicleGeometricZeroDistanceClient.ActiveFcsView).vehicleId) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (!(this.dimension == var2.dimension)) {
               return false
            } else if (!(this.operatorUuid == var2.operatorUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
               return false
            } else if (this.requestSequence != var2.requestSequence) {
               return false
            } else if (this.revision != var2.revision) {
               return false
            } else if (this.contextEpoch != var2.contextEpoch) {
               return false
            } else if (this.authoritativeServerTick != var2.authoritativeServerTick) {
               return false
            } else if (this.status != var2.status) {
               return false
            } else if (!(this.measuredRangeBlocks == var2.measuredRangeBlocks)) {
               return false
            } else if (!(this.elevationOffsetDegrees == var2.elevationOffsetDegrees)) {
               return false
            } else if (this.sourceTransformSequence != var2.sourceTransformSequence) {
               return false
            } else {
               return this.sourceTransformServerTick == var2.sourceTransformServerTick
            }
         }
      }
   }

   private data class Context(level: Level,
      dimension: ResourceLocation,
      playerUuid: UUID,
      vehicleId: Int,
      vehicleUuid: UUID,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      profile: VehicleAimProfile,
      hasFcs: Boolean
   ) {
      public final val level: Level
      public final val dimension: ResourceLocation
      public final val playerUuid: UUID
      public final val vehicleId: Int
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val profile: VehicleAimProfile
      public final val hasFcs: Boolean

      init {
         this.level = level
         this.dimension = dimension
         this.playerUuid = playerUuid
         this.vehicleId = vehicleId
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.profile = profile
         this.hasFcs = hasFcs
      }

      public operator fun component1(): Level {
         return this.level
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

      public operator fun component7(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component8(): VehicleAimProfile {
         return this.profile
      }

      public operator fun component9(): Boolean {
         return this.hasFcs
      }

      public fun copy(
         level: Level = this.level,
         dimension: ResourceLocation = this.dimension,
         playerUuid: UUID = this.playerUuid,
         vehicleId: Int = this.vehicleId,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         profile: VehicleAimProfile = this.profile,
         hasFcs: Boolean = this.hasFcs
      ): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context {
         return VehicleGeometricZeroDistanceClient.Context(
            level, dimension, playerUuid, vehicleId, vehicleUuid, seatIndex, selectedWeaponIndex, profile, hasFcs
         )
      }

      public override fun toString(): String {
         return "Context(level=${this.level}, dimension=${this.dimension}, playerUuid=${this.playerUuid}, vehicleId=${this.vehicleId}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, profile=${this.profile}, hasFcs=${this.hasFcs})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      ((this.level.hashCode() * 31 + this.dimension.hashCode()) * 31 + this.playerUuid.hashCode()) * 31
                                                         + Integer.hashCode(this.vehicleId)
                                                   )
                                                   * 31
                                                + this.vehicleUuid.hashCode()
                                          )
                                          * 31
                                       + Integer.hashCode(this.seatIndex)
                                 )
                                 * 31
                              + Integer.hashCode(this.selectedWeaponIndex)
                        )
                        * 31
                     + this.profile.hashCode()
               )
               * 31
            + java.lang.Boolean.hashCode(this.hasFcs)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleGeometricZeroDistanceClient.Context) {
            return false
         } else {
            val var2: VehicleGeometricZeroDistanceClient.Context = other as VehicleGeometricZeroDistanceClient.Context
            if (!(this.level == (other as VehicleGeometricZeroDistanceClient.Context).level)) {
               return false
            } else if (!(this.dimension == var2.dimension)) {
               return false
            } else if (!(this.playerUuid == var2.playerUuid)) {
               return false
            } else if (this.vehicleId != var2.vehicleId) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
               return false
            } else if (!(this.profile == var2.profile)) {
               return false
            } else {
               return this.hasFcs == var2.hasFcs
            }
         }
      }
   }

   private data class State(context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context,
      authoritativeDistance: Int = 100,
      pendingDistance: Int? = null,
      fcsState: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView? = null,
      pendingFcsSequence: Long? = null,
      lastSentSequence: Long = 0L,
      lastAcknowledgedSequence: Long = 0L
   ) {
      public final var context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context
         internal set

      public final var authoritativeDistance: Int
         internal set

      public final var pendingDistance: Int?
         internal set

      public final var fcsState: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView?
         internal set

      public final var pendingFcsSequence: Long?
         internal set

      public final var lastSentSequence: Long
         internal set

      public final var lastAcknowledgedSequence: Long
         internal set

      init {
         this.context = context
         this.authoritativeDistance = authoritativeDistance
         this.pendingDistance = pendingDistance
         this.fcsState = fcsState
         this.pendingFcsSequence = pendingFcsSequence
         this.lastSentSequence = lastSentSequence
         this.lastAcknowledgedSequence = lastAcknowledgedSequence
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context {
         return this.context
      }

      public operator fun component2(): Int {
         return this.authoritativeDistance
      }

      public operator fun component3(): Int? {
         return this.pendingDistance
      }

      public operator fun component4(): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView? {
         return this.fcsState
      }

      public operator fun component5(): Long? {
         return this.pendingFcsSequence
      }

      public operator fun component6(): Long {
         return this.lastSentSequence
      }

      public operator fun component7(): Long {
         return this.lastAcknowledgedSequence
      }

      public fun copy(
         context: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.Context = this.context,
         authoritativeDistance: Int = this.authoritativeDistance,
         pendingDistance: Int? = this.pendingDistance,
         fcsState: com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.ActiveFcsView? = this.fcsState,
         pendingFcsSequence: Long? = this.pendingFcsSequence,
         lastSentSequence: Long = this.lastSentSequence,
         lastAcknowledgedSequence: Long = this.lastAcknowledgedSequence
      ): com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient.State {
         return VehicleGeometricZeroDistanceClient.State(
            context, authoritativeDistance, pendingDistance, fcsState, pendingFcsSequence, lastSentSequence, lastAcknowledgedSequence
         )
      }

      public override fun toString(): String {
         return "State(context=${this.context}, authoritativeDistance=${this.authoritativeDistance}, pendingDistance=${this.pendingDistance}, fcsState=${this.fcsState}, pendingFcsSequence=${this.pendingFcsSequence}, lastSentSequence=${this.lastSentSequence}, lastAcknowledgedSequence=${this.lastAcknowledgedSequence})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (this.context.hashCode() * 31 + Integer.hashCode(this.authoritativeDistance)) * 31
                                                + (if (this.pendingDistance == null) 0 else this.pendingDistance.hashCode())
                                          )
                                          * 31
                                       + (if (this.fcsState == null) 0 else this.fcsState.hashCode())
                                 )
                                 * 31
                              + (if (this.pendingFcsSequence == null) 0 else this.pendingFcsSequence.hashCode())
                        )
                        * 31
                     + java.lang.Long.hashCode(this.lastSentSequence)
               )
               * 31
            + java.lang.Long.hashCode(this.lastAcknowledgedSequence)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleGeometricZeroDistanceClient.State) {
            return false
         } else {
            val var2: VehicleGeometricZeroDistanceClient.State = other as VehicleGeometricZeroDistanceClient.State
            if (!(this.context == (other as VehicleGeometricZeroDistanceClient.State).context)) {
               return false
            } else if (this.authoritativeDistance != var2.authoritativeDistance) {
               return false
            } else if (!(this.pendingDistance == var2.pendingDistance)) {
               return false
            } else if (!(this.fcsState == var2.fcsState)) {
               return false
            } else if (!(this.pendingFcsSequence == var2.pendingFcsSequence)) {
               return false
            } else if (this.lastSentSequence != var2.lastSentSequence) {
               return false
            } else {
               return this.lastAcknowledgedSequence == var2.lastAcknowledgedSequence
            }
         }
      }
   }
}
