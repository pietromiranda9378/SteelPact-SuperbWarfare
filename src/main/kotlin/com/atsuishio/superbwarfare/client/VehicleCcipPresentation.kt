package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionCursor
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionSliceBudget
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotCaptureResult
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotDiagnostic
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotResult
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotStatus
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public object VehicleCcipPresentation {
   private final var context: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context?
   private final var view: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.View?
   private final var currentImpact: Vec3?
   private final var latestSnapshot: NominalShotSnapshot?
   private final var generation: Long
   private final var activeGeneration: Long
   private final var pendingCursor: NominalPredictionCursor?
   private final var pendingSnapshot: NominalShotSnapshot?
   private final var pendingGeneration: Long = java.lang.Long.MIN_VALUE
   private final var evaluationState: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.EvaluationState = VehicleCcipPresentation.EvaluationState.IDLE
   private final var lastPredictionContext: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context?
   private final var lastPredictionStatus: NominalShotStatus?
   private final var lastPredictionDiagnostic: NominalShotDiagnostic?
   private final var nextPredictionLogGameTime: Long = java.lang.Long.MIN_VALUE
   private final var lastProjectionContext: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context?
   private final var lastProjectionDiagnostic: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.ProjectionDiagnostic?
   private final var nextProjectionLogGameTime: Long = java.lang.Long.MIN_VALUE
   private final var lastAdmissionVehicleUuid: UUID?
   private final var lastAdmissionDiagnostic: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.AdmissionDiagnostic?
   private const val PROJECTION_LOG_INTERVAL_TICKS: Long = 10L
   private const val PREDICTION_LOG_INTERVAL_TICKS: Long = 10L
   private const val MAX_CURSOR_SEGMENTS: Int = 160
   private final val SLICE_BUDGET: NominalPredictionSliceBudget = NominalPredictionSliceBudget(160, 512, 1000000L)
   private final val VISIBLE_IMPACT_STATUSES: Set<NominalShotStatus> =
      SetsKt.setOf(new NominalShotStatus[]{NominalShotStatus.IMPACT, NominalShotStatus.WATER_SURFACE_IMPACT})

   @JvmStatic
   public fun impactIndicatorsEnabled(): Boolean {
      return false
   }

   @JvmStatic
   public fun tickClientEnd() {
      val minecraft: Minecraft = Minecraft.getInstance()
      val player: LocalPlayer = minecraft.player
      val seatIndex: Entity = if (minecraft.player != null) minecraft.player.getVehicle() else null
      val vehicle: VehicleEntity = seatIndex as? VehicleEntity
      if (minecraft.player == null || (seatIndex as? VehicleEntity) == null || minecraft.level == null) {
         clear()
      } else if (minecraft.screen != null) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.GUI_OPEN)
      } else if (minecraft.isPaused()) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.PAUSED)
      } else if (!minecraft.isWindowActive()) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.UNFOCUSED)
      } else if (VehicleFreeCameraController.hasPresentation(player as Player, vehicle)) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.FREECAM)
      } else {
         val var11: Int = vehicle.getSeatIndex(player as Entity)
         if (var11 < 0) {
            INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.INVALID_SEAT)
         } else {
            val selectedWeaponIndex: Int = vehicle.getPrimaryWeaponIndex(var11)
            if (selectedWeaponIndex < 0) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NO_SELECTED_WEAPON)
            } else if (vehicle.getGunName(var11, selectedWeaponIndex) == null) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NO_WEAPON_NAME)
            } else if (!INSTANCE.ccipEligible(vehicle, var11, selectedWeaponIndex)) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NON_FLIGHT_VEHICLE)
            } else {
               val var10000: VehicleCcipPresentation.Context = INSTANCE.context(player as Player, vehicle)
               if (var10000 == null) {
                  INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.INVALID_CONTEXT)
               } else {
                  if (!(context == var10000)) {
                     INSTANCE.resetForContext(var10000)
                  }

                  INSTANCE.reportAdmissionTransition(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.ADMITTED)
                  val capture: NominalShotCaptureResult = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, player as Entity, 1.0F)
                  val snapshot: NominalShotSnapshot = if (capture.getStatus() === NominalShotStatus.READY) capture.getSnapshot() else null
                  if (snapshot == null) {
                     INSTANCE.invalidateForCaptureFailure(vehicle, player as Player, var10000, capture.getStatus(), capture.getDiagnostic())
                  } else if (latestSnapshot != null && !VehicleShotPredictionService.isClientNominalSnapshotMateriallyStale(latestSnapshot, snapshot)) {
                     if (pendingCursor != null
                        && pendingGeneration == activeGeneration
                        && evaluationState === VehicleCcipPresentation.EvaluationState.IN_PROGRESS) {
                        INSTANCE.advancePending(vehicle, player as Player, var10000, activeGeneration)
                     } else {
                        latestSnapshot = snapshot
                        activeGeneration = INSTANCE.nextGeneration()
                        INSTANCE.cancelPending()
                        INSTANCE.beginPendingSnapshot(vehicle, player as Player, var10000, snapshot, activeGeneration)
                     }
                  } else {
                     latestSnapshot = snapshot
                     activeGeneration = INSTANCE.nextGeneration()
                     INSTANCE.clearDisplayedImpact()
                     INSTANCE.cancelPending()
                     INSTANCE.beginPendingSnapshot(vehicle, player as Player, var10000, snapshot, activeGeneration)
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun activeView(player: Player, partialTicks: Float): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.View? {
      return INSTANCE.activeView$superbwarfare(player, partialTicks, 0L)
   }

   internal fun activeView(player: Player, partialTicks: Float, nowNanos: Long): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.View? {
      val seatIndex: Entity = player.getVehicle()
      val var10000: VehicleEntity = seatIndex as? VehicleEntity
      if ((seatIndex as? VehicleEntity) == null) {
         return null
      } else {
         val minecraft: Minecraft = Minecraft.getInstance()
         if (minecraft.level != null
            && minecraft.screen == null
            && !minecraft.isPaused()
            && minecraft.isWindowActive()
            && !VehicleFreeCameraController.hasPresentation(player, var10000)) {
            val var14: Int = var10000.getSeatIndex(player as Entity)
            if (!this.ccipEligible(var10000, var14, var10000.getPrimaryWeaponIndex(var14))) {
               return null
            } else {
               val var15: VehicleCcipPresentation.Context = this.context(player, var10000)
               if (var15 == null) {
                  return null
               } else if (!(context == var15)) {
                  return null
               } else {
                  run label80@{
                     label45@
                     if (evaluationState != VehicleCcipPresentation.EvaluationState.VALID_SOLUTION) {
                        if (evaluationState === VehicleCcipPresentation.EvaluationState.IN_PROGRESS && currentImpact != null) {
                           var var18: NominalShotStatus
                           run label53@{
                              var16 = VISIBLE_IMPACT_STATUSES
                              if (view != null) {
                                 val var10001: NominalShotResult = view.getResult()
                                 if (var10001 != null) {
                                    var18 = var10001.getStatus()
                                    return@label53
                                 }
                              }

                              var18 = null
                           }

                           if (CollectionsKt.contains(var16, var18)) {
                              break@label45
                           }
                        }

                        var17 = false
                        return@label80
                     }

                     var17 = true
                  }

                  return if (var17) view else null
               }
            }
         } else {
            return null
         }
      }
   }

   @JvmStatic
   public fun presentationPoint(): Vec3? {
      return if (evaluationState === VehicleCcipPresentation.EvaluationState.VALID_SOLUTION
            || evaluationState === VehicleCcipPresentation.EvaluationState.IN_PROGRESS && currentImpact != null)
         currentImpact
         else
         null
   }

   @JvmStatic
   public fun clear() {
      context = null
      view = null
      currentImpact = null
      INSTANCE.cancelPending()
      latestSnapshot = null
      activeGeneration = INSTANCE.nextGeneration()
      evaluationState = VehicleCcipPresentation.EvaluationState.IDLE
      lastPredictionContext = null
      lastPredictionStatus = null
      lastPredictionDiagnostic = null
      nextPredictionLogGameTime = java.lang.Long.MIN_VALUE
      lastProjectionContext = null
      lastProjectionDiagnostic = null
      nextProjectionLogGameTime = java.lang.Long.MIN_VALUE
      lastAdmissionVehicleUuid = null
      lastAdmissionDiagnostic = null
   }

   private fun reject(vehicle: VehicleEntity, diagnostic: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.AdmissionDiagnostic) {
      context = null
      view = null
      currentImpact = null
      this.cancelPending()
      latestSnapshot = null
      activeGeneration = this.nextGeneration()
      evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
      lastPredictionContext = null
      lastPredictionStatus = null
      lastPredictionDiagnostic = null
      nextPredictionLogGameTime = java.lang.Long.MIN_VALUE
      lastProjectionContext = null
      lastProjectionDiagnostic = null
      nextProjectionLogGameTime = java.lang.Long.MIN_VALUE
      this.reportAdmissionTransition(vehicle, diagnostic)
   }

   private fun reportAdmissionTransition(vehicle: VehicleEntity, diagnostic: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.AdmissionDiagnostic) {
      if (!(lastAdmissionVehicleUuid == vehicle.getUUID()) || lastAdmissionDiagnostic != diagnostic) {
         lastAdmissionVehicleUuid = vehicle.getUUID()
         lastAdmissionDiagnostic = diagnostic
         Mod.LOGGER.info("CCIP admission transition vehicle={} diagnostic={}", vehicle.getUUID(), diagnostic)
      }
   }

   @JvmStatic
   public fun reportProjection(player: Player, diagnostic: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.ProjectionDiagnostic) {
      val gameTime: Entity = player.getVehicle()
      val var10000: VehicleEntity = gameTime as? VehicleEntity
      if ((gameTime as? VehicleEntity) != null) {
         val var7: VehicleCcipPresentation.Context = INSTANCE.context(player, var10000)
         if (var7 != null) {
            if (!(lastProjectionContext == var7) || lastProjectionDiagnostic != diagnostic) {
               val var6: Long = player.level().getGameTime()
               if (!(lastProjectionContext == var7) || var6 >= nextProjectionLogGameTime) {
                  lastProjectionContext = var7
                  lastProjectionDiagnostic = diagnostic
                  nextProjectionLogGameTime = var6 + 10L
                  Mod.LOGGER
                     .info(
                        "CCIP projection transition vehicle={} seat={} weapon={} diagnostic={}",
                        var7.getVehicleUuid(),
                        var7.getSeatIndex(),
                        var7.getWeaponName(),
                        diagnostic
                     )
               }
            }
         }
      }
   }

   private fun reportPredictionTransition(
      current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context,
      result: NominalShotResult,
      gameTime: Long
   ) {
      if (!(lastPredictionContext == current) || lastPredictionStatus != result.getStatus() || lastPredictionDiagnostic != result.getDiagnostic()) {
         if (gameTime >= nextPredictionLogGameTime) {
            lastPredictionContext = current
            lastPredictionStatus = result.getStatus()
            lastPredictionDiagnostic = result.getDiagnostic()
            nextPredictionLogGameTime = gameTime + 10L
            Mod.LOGGER
               .info(
                  "CCIP prediction transition vehicle={} seat={} weapon={} status={} diagnostic={}",
                  current.getVehicleUuid(),
                  current.getSeatIndex(),
                  current.getWeaponName(),
                  result.getStatus(),
                  result.getDiagnostic()
               )
         }
      }
   }

   private fun resetForContext(current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context) {
      this.cancelPending()
      context = current
      view = null
      currentImpact = null
      latestSnapshot = null
      activeGeneration = this.nextGeneration()
      evaluationState = VehicleCcipPresentation.EvaluationState.IDLE
      lastPredictionContext = null
      lastPredictionStatus = null
      lastPredictionDiagnostic = null
      nextPredictionLogGameTime = java.lang.Long.MIN_VALUE
      lastProjectionContext = null
      lastProjectionDiagnostic = null
      nextProjectionLogGameTime = java.lang.Long.MIN_VALUE
   }

   private fun beginPendingSnapshot(
      vehicle: VehicleEntity,
      player: Player,
      current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context,
      snapshot: NominalShotSnapshot,
      token: Long
   ) {
      pendingSnapshot = snapshot
      pendingGeneration = token
      val var10001: Level = vehicle.level()
      pendingCursor = VehicleShotPredictionService.beginClientNominalPrediction(snapshot, var10001)
      evaluationState = VehicleCcipPresentation.EvaluationState.IN_PROGRESS
      this.advancePending(vehicle, player, current, token)
   }

   private fun advancePending(vehicle: VehicleEntity, player: Player, current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context, token: Long) {
      if (token != activeGeneration || token != pendingGeneration) {
         this.cancelPending()
      } else if (evaluationState != VehicleCcipPresentation.EvaluationState.IN_PROGRESS) {
         this.cancelPending()
      } else if (pendingCursor != null) {
         val cursor: NominalPredictionCursor = pendingCursor
         if (pendingSnapshot == null) {
            this.cancelPending()
            evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
         } else {
            val snapshot: NominalShotSnapshot = pendingSnapshot
            label73@
            if (pendingSnapshot.getVehicleUuid() == current.getVehicleUuid()
               && snapshot.getSeatIndex() == current.getSeatIndex()
               && snapshot.getSelectedWeaponIndex() == current.getSelectedWeaponIndex()
               && snapshot.getWeaponName() == current.getWeaponName()
               && vehicle.level() === player.level()) {
               val performanceStarted: Long = ClientRenderPerformanceDiagnostics.startTimer()

               try {
                  ;
               } catch (var16: java.lang.Throwable) {
                  ClientRenderPerformanceDiagnostics.recordCcipSample(performanceStarted, 0)
               }

               ClientRenderPerformanceDiagnostics.recordCcipSample(performanceStarted, if (null != null) null.getVoxelVisits() else 0)
               if (null != null) {
                  run label66@{
                     switch (VehicleCcipPresentation.WhenMappings.$EnumSwitchMapping$0[null.getStatus().ordinal()]) {
                        case 1:
                           val var21: NominalPredictionCursor = null.getCursor()
                           if (var21 == null) {
                              val `$this$advancePending_u24lambda_u244`: VehicleCcipPresentation = this
                              this.clearDisplayedImpact()
                              `$this$advancePending_u24lambda_u244`.cancelPending()
                              evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
                              return
                           }

                           pendingCursor = var21
                           evaluationState = VehicleCcipPresentation.EvaluationState.IN_PROGRESS
                           break
                        case 2:
                           this.clearDisplayedImpact()
                           this.cancelPending()
                           evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
                           break
                        case 3:
                           val var10000: NominalShotResult = null.getResult()
                           if (var10000 == null) {
                              val `$this$advancePending_u24lambda_u245`: VehicleCcipPresentation = this
                              this.clearDisplayedImpact()
                              `$this$advancePending_u24lambda_u245`.cancelPending()
                              evaluationState = VehicleCcipPresentation.EvaluationState.INVALID_NUMERIC
                              return
                           }

                           this.cancelPending()
                           if (token != activeGeneration || latestSnapshot == null) {
                              return@label66
                           }

                           val var10001: NominalShotSnapshot = latestSnapshot
                           if (VehicleShotPredictionService.isClientNominalSnapshotMateriallyStale(snapshot, var10001)) {
                              return@label66
                           }

                           this.consumeResult(vehicle, player, current, var10000)
                           break
                        default:
                           throw NoWhenBranchMatchedException()
                     }

                     return
                  }

                  this.clearDisplayedImpact()
               }
            } else {
               this.clearDisplayedImpact()
               this.cancelPending()
               evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
            }
         }
      }
   }

   private fun cancelPending() {
      if (pendingCursor != null || pendingSnapshot != null) {
         VehicleShotPredictionService.cancelClientNominalPrediction()
      }

      pendingCursor = null
      pendingSnapshot = null
   }

   private fun clearDisplayedImpact() {
      view = null
      currentImpact = null
   }

   private fun consumeResult(
      vehicle: VehicleEntity,
      player: Player,
      current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context,
      result: NominalShotResult
   ) {
      evaluationState = this.evaluationState(result)
      var var10000: Vec3 = result.getPoint()
      if (var10000 != null) {
         run label58@{
            if (VISIBLE_IMPACT_STATUSES.contains(result.getStatus())) {
               var var9: Double = var10000.x
               if (!java.lang.Double.isInfinite(var10000.x) && !java.lang.Double.isNaN(var9)) {
                  var9 = var10000.y
                  if (!java.lang.Double.isInfinite(var10000.y) && !java.lang.Double.isNaN(var9)) {
                     var9 = var10000.z
                     if (!java.lang.Double.isInfinite(var10000.z) && !java.lang.Double.isNaN(var9)) {
                        var13 = true
                        return@label58
                     }
                  }
               }
            }

            var13 = false
         }

         var10000 = if (var13) var10000 else null
      } else {
         var10000 = null
      }

      currentImpact = var10000
      val var15: VehicleCcipPresentation.View
      if (var10000 != null) {
         val var10002: UUID = vehicle.getUUID()
         var15 = VehicleCcipPresentation.View(var10002, current.getSeatIndex(), current.getSelectedWeaponIndex(), current.getWeaponName(), result)
      } else {
         var15 = null
      }

      view = var15
      if (var10000 == null) {
         currentImpact = null
      }

      this.reportPredictionTransition(current, result, player.level().getGameTime())
   }

   private fun invalidateForCaptureFailure(
      vehicle: VehicleEntity,
      player: Player,
      current: com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context,
      status: NominalShotStatus,
      diagnostic: NominalShotDiagnostic
   ) {
      val result: NominalShotResult = NominalShotResult(status, null, null, null, 0.0, 0, diagnostic, 62, null)
      latestSnapshot = null
      activeGeneration = this.nextGeneration()
      this.clearDisplayedImpact()
      this.cancelPending()
      evaluationState = this.evaluationState(result)
      this.reportPredictionTransition(current, result, player.level().getGameTime())
   }

   private fun nextGeneration(): Long {
      generation++
      return generation
   }

   private fun evaluationState(result: NominalShotResult): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.EvaluationState {
      return if (VISIBLE_IMPACT_STATUSES.contains(result.getStatus()))
         VehicleCcipPresentation.EvaluationState.VALID_SOLUTION
         else
         (
            if (result.getDiagnostic() === NominalShotDiagnostic.OWNER_DISTANCE_EXPIRED)
               VehicleCcipPresentation.EvaluationState.OUT_OF_RANGE
               else
               (
                  if (result.getStatus() === NominalShotStatus.NO_IMPACT)
                     VehicleCcipPresentation.EvaluationState.NO_INTERSECTION
                     else
                     (
                        if (result.getStatus() === NominalShotStatus.UNLOADED_TERRAIN)
                           VehicleCcipPresentation.EvaluationState.UNLOADED_CHUNK
                           else
                           (
                              if (result.getStatus() === NominalShotStatus.BUDGET_EXCEEDED)
                                 VehicleCcipPresentation.EvaluationState.BUDGET_EXHAUSTED
                                 else
                                 (
                                    if (result.getStatus() === NominalShotStatus.NON_FINITE)
                                       VehicleCcipPresentation.EvaluationState.INVALID_NUMERIC
                                       else
                                       VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
                                 )
                           )
                     )
               )
         )
   }

   private fun context(player: Player, vehicle: VehicleEntity): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context? {
      if (player.isAlive() && !player.isSpectator() && !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.level() === player.level()) {
         val seatIndex: Int = vehicle.getSeatIndex(player as Entity)
         if (seatIndex < 0) {
            return null
         } else {
            val selectedWeaponIndex: Int = vehicle.getPrimaryWeaponIndex(seatIndex)
            val var10000: java.lang.String = vehicle.getGunName(seatIndex, selectedWeaponIndex)
            if (var10000 == null) {
               return null
            } else {
               val levelIdentity: Int = System.identityHashCode(player.level())
               val var7: VehicleCcipPresentation.Context = context
               if (context != null) {
                  val var8: VehicleCcipPresentation.Context = if (context.getLevelIdentity() == levelIdentity
                        && var7.getPlayerUuid() == player.getUUID()
                        && var7.getVehicleId() == vehicle.getId()
                        && var7.getVehicleUuid() == vehicle.getUUID()
                        && var7.getSeatIndex() == seatIndex
                        && var7.getSelectedWeaponIndex() == selectedWeaponIndex
                        && var7.getWeaponName() == var10000)
                     var7
                     else
                     null
                  if (var8 != null) {
                     return var8
                  }
               }

               val var10003: UUID = player.getUUID()
               val var10004: Int = vehicle.getId()
               val var10005: UUID = vehicle.getUUID()
               return VehicleCcipPresentation.Context(levelIdentity, var10003, var10004, var10005, seatIndex, selectedWeaponIndex, var10000)
            }
         }
      } else {
         return null
      }
   }

   private fun ccipEligible(vehicle: VehicleEntity, seatIndex: Int, selectedWeaponIndex: Int): Boolean {
      return seatIndex >= 0
         && selectedWeaponIndex >= 0
         && !vehicle.isFixedWingFlightVehicle()
         && vehicle.getVehicleType() != VehicleType.AIRPLANE
         && vehicle.resolveVehicleFlightStrategy() != null
   }

   public enum class AdmissionDiagnostic {
      ADMITTED,
      GUI_OPEN,
      PAUSED,
      UNFOCUSED,
      FREECAM,
      INVALID_SEAT,
      NO_SELECTED_WEAPON,
      NO_WEAPON_NAME,
      NON_FLIGHT_VEHICLE,
      INVALID_CONTEXT
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleCcipPresentation.AdmissionDiagnostic> {
         return $ENTRIES;
      }
   }

   private data class Context(levelIdentity: Int,
      playerUuid: UUID,
      vehicleId: Int,
      vehicleUuid: UUID,
      seatIndex: Int,
      selectedWeaponIndex: Int,
      weaponName: String
   ) {
      public final val levelIdentity: Int
      public final val playerUuid: UUID
      public final val vehicleId: Int
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val weaponName: String

      init {
         this.levelIdentity = levelIdentity
         this.playerUuid = playerUuid
         this.vehicleId = vehicleId
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.weaponName = weaponName
      }

      public operator fun component1(): Int {
         return this.levelIdentity
      }

      public operator fun component2(): UUID {
         return this.playerUuid
      }

      public operator fun component3(): Int {
         return this.vehicleId
      }

      public operator fun component4(): UUID {
         return this.vehicleUuid
      }

      public operator fun component5(): Int {
         return this.seatIndex
      }

      public operator fun component6(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component7(): String {
         return this.weaponName
      }

      public fun copy(
         levelIdentity: Int = this.levelIdentity,
         playerUuid: UUID = this.playerUuid,
         vehicleId: Int = this.vehicleId,
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         weaponName: String = this.weaponName
      ): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.Context {
         return VehicleCcipPresentation.Context(levelIdentity, playerUuid, vehicleId, vehicleUuid, seatIndex, selectedWeaponIndex, weaponName)
      }

      public override fun toString(): String {
         return "Context(levelIdentity=${this.levelIdentity}, playerUuid=${this.playerUuid}, vehicleId=${this.vehicleId}, vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, weaponName=${this.weaponName})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    ((Integer.hashCode(this.levelIdentity) * 31 + this.playerUuid.hashCode()) * 31 + Integer.hashCode(this.vehicleId)) * 31
                                       + this.vehicleUuid.hashCode()
                                 )
                                 * 31
                              + Integer.hashCode(this.seatIndex)
                        )
                        * 31
                     + Integer.hashCode(this.selectedWeaponIndex)
               )
               * 31
            + this.weaponName.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCcipPresentation.Context) {
            return false
         } else {
            val var2: VehicleCcipPresentation.Context = other as VehicleCcipPresentation.Context
            if (this.levelIdentity != (other as VehicleCcipPresentation.Context).levelIdentity) {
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
            } else {
               return this.weaponName == var2.weaponName
            }
         }
      }
   }

   private enum class EvaluationState {
      IDLE,
      IN_PROGRESS,
      VALID_SOLUTION,
      NO_INTERSECTION,
      OUT_OF_RANGE,
      UNLOADED_CHUNK,
      TEMPORARY_INVALID_CONTEXT,
      BUDGET_EXHAUSTED,
      INVALID_NUMERIC
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleCcipPresentation.EvaluationState> {
         return $ENTRIES;
      }
   }

   public enum class ProjectionDiagnostic {
      NOT_EVALUATED,
      VISIBLE,
      NON_FINITE,
      BEHIND_CAMERA,
      OFFSCREEN,
      MARGIN_CLIPPED
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleCcipPresentation.ProjectionDiagnostic> {
         return $ENTRIES;
      }
   }

   public data class View(vehicleUuid: UUID, seatIndex: Int, selectedWeaponIndex: Int, weaponName: String, result: NominalShotResult) {
      public final val vehicleUuid: UUID
      public final val seatIndex: Int
      public final val selectedWeaponIndex: Int
      public final val weaponName: String
      public final val result: NominalShotResult

      init {
         this.vehicleUuid = vehicleUuid
         this.seatIndex = seatIndex
         this.selectedWeaponIndex = selectedWeaponIndex
         this.weaponName = weaponName
         this.result = result
      }

      public operator fun component1(): UUID {
         return this.vehicleUuid
      }

      public operator fun component2(): Int {
         return this.seatIndex
      }

      public operator fun component3(): Int {
         return this.selectedWeaponIndex
      }

      public operator fun component4(): String {
         return this.weaponName
      }

      public operator fun component5(): NominalShotResult {
         return this.result
      }

      public fun copy(
         vehicleUuid: UUID = this.vehicleUuid,
         seatIndex: Int = this.seatIndex,
         selectedWeaponIndex: Int = this.selectedWeaponIndex,
         weaponName: String = this.weaponName,
         result: NominalShotResult = this.result
      ): com.atsuishio.superbwarfare.client.VehicleCcipPresentation.View {
         return VehicleCcipPresentation.View(vehicleUuid, seatIndex, selectedWeaponIndex, weaponName, result)
      }

      public override fun toString(): String {
         return "View(vehicleUuid=${this.vehicleUuid}, seatIndex=${this.seatIndex}, selectedWeaponIndex=${this.selectedWeaponIndex}, weaponName=${this.weaponName}, result=${this.result})"
      }

      public override fun hashCode(): Int {
         return (
                  ((this.vehicleUuid.hashCode() * 31 + Integer.hashCode(this.seatIndex)) * 31 + Integer.hashCode(this.selectedWeaponIndex)) * 31
                     + this.weaponName.hashCode()
               )
               * 31
            + this.result.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleCcipPresentation.View) {
            return false
         } else {
            val var2: VehicleCcipPresentation.View = other as VehicleCcipPresentation.View
            if (!(this.vehicleUuid == (other as VehicleCcipPresentation.View).vehicleUuid)) {
               return false
            } else if (this.seatIndex != var2.seatIndex) {
               return false
            } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
               return false
            } else if (!(this.weaponName == var2.weaponName)) {
               return false
            } else {
               return this.result == var2.result
            }
         }
      }
   }
}
