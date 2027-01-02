package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionCursor;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionSlice;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionSliceBudget;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalPredictionSliceStatus;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotCaptureResult;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotDiagnostic;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotResult;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotStatus;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleCcipPresentation {
   @NotNull
   public static final VehicleCcipPresentation INSTANCE = new VehicleCcipPresentation();
   @Nullable
   private static VehicleCcipPresentation.Context context;
   @Nullable
   private static VehicleCcipPresentation.View view;
   @Nullable
   private static Vec3 currentImpact;
   @Nullable
   private static NominalShotSnapshot latestSnapshot;
   private static long generation;
   private static long activeGeneration;
   @Nullable
   private static NominalPredictionCursor pendingCursor;
   @Nullable
   private static NominalShotSnapshot pendingSnapshot;
   private static long pendingGeneration = Long.MIN_VALUE;
   @NotNull
   private static VehicleCcipPresentation.EvaluationState evaluationState = VehicleCcipPresentation.EvaluationState.IDLE;
   @Nullable
   private static VehicleCcipPresentation.Context lastPredictionContext;
   @Nullable
   private static NominalShotStatus lastPredictionStatus;
   @Nullable
   private static NominalShotDiagnostic lastPredictionDiagnostic;
   private static long nextPredictionLogGameTime = Long.MIN_VALUE;
   @Nullable
   private static VehicleCcipPresentation.Context lastProjectionContext;
   @Nullable
   private static VehicleCcipPresentation.ProjectionDiagnostic lastProjectionDiagnostic;
   private static long nextProjectionLogGameTime = Long.MIN_VALUE;
   @Nullable
   private static UUID lastAdmissionVehicleUuid;
   @Nullable
   private static VehicleCcipPresentation.AdmissionDiagnostic lastAdmissionDiagnostic;
   private static final long PROJECTION_LOG_INTERVAL_TICKS = 10L;
   private static final long PREDICTION_LOG_INTERVAL_TICKS = 10L;
   private static final int MAX_CURSOR_SEGMENTS = 160;
   @NotNull
   private static final NominalPredictionSliceBudget SLICE_BUDGET = new NominalPredictionSliceBudget(160, 512, 1000000L);
   @NotNull
   private static final Set<NominalShotStatus> VISIBLE_IMPACT_STATUSES;

   private VehicleCcipPresentation() {
   }

   @JvmStatic
   public static final boolean impactIndicatorsEnabled() {
      return true;
   }

   @JvmStatic
   public static final void tickClientEnd() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      Entity seatIndex = player != null ? player.getVehicle() : null;
      VehicleEntity vehicle = seatIndex instanceof VehicleEntity ? (VehicleEntity)seatIndex : null;
      if (player == null || vehicle == null || minecraft.level == null) {
         clear();
      } else if (minecraft.screen != null) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.GUI_OPEN);
      } else if (minecraft.isPaused()) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.PAUSED);
      } else if (!minecraft.isWindowActive()) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.UNFOCUSED);
      } else if (VehicleFreeCameraController.hasPresentation((Player)player, vehicle)) {
         INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.FREECAM);
      } else {
         int seatIndexx = vehicle.getSeatIndex((Entity)player);
         if (seatIndexx < 0) {
            INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.INVALID_SEAT);
         } else {
            int selectedWeaponIndex = vehicle.getPrimaryWeaponIndex(seatIndexx);
            if (selectedWeaponIndex < 0) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NO_SELECTED_WEAPON);
            } else if (vehicle.getGunName(seatIndexx, selectedWeaponIndex) == null) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NO_WEAPON_NAME);
            } else if (!INSTANCE.ccipEligible(vehicle, seatIndexx, selectedWeaponIndex)) {
               INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.NON_FLIGHT_VEHICLE);
            } else {
               VehicleCcipPresentation.Context var10000 = INSTANCE.context((Player)player, vehicle);
               if (var10000 == null) {
                  INSTANCE.reject(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.INVALID_CONTEXT);
               } else {
                  VehicleCcipPresentation.Context current = var10000;
                  if (!Intrinsics.areEqual(context, current)) {
                     INSTANCE.resetForContext(current);
                  }

                  INSTANCE.reportAdmissionTransition(vehicle, VehicleCcipPresentation.AdmissionDiagnostic.ADMITTED);
                  NominalShotCaptureResult capture = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, (Entity)player, 1.0F);
                  NominalShotSnapshot previous = capture.getSnapshot();
                  int $i$a$_takeIf_VehicleCcipPresentation$tickClientEnd$snapshot$1 = 0;
                  NominalShotSnapshot snapshot = capture.getStatus() == NominalShotStatus.READY ? previous : null;
                  if (snapshot == null) {
                     INSTANCE.invalidateForCaptureFailure(vehicle, (Player)player, current, capture.getStatus(), capture.getDiagnostic());
                  } else {
                     previous = latestSnapshot;
                     if (previous != null && !VehicleShotPredictionService.isClientNominalSnapshotMateriallyStale(previous, snapshot)) {
                        if (pendingCursor != null
                           && pendingGeneration == activeGeneration
                           && evaluationState == VehicleCcipPresentation.EvaluationState.IN_PROGRESS) {
                           INSTANCE.advancePending(vehicle, (Player)player, current, activeGeneration);
                        } else {
                           latestSnapshot = snapshot;
                           activeGeneration = INSTANCE.nextGeneration();
                           INSTANCE.cancelPending();
                           INSTANCE.beginPendingSnapshot(vehicle, (Player)player, current, snapshot, activeGeneration);
                        }
                     } else {
                        latestSnapshot = snapshot;
                        activeGeneration = INSTANCE.nextGeneration();
                        INSTANCE.clearDisplayedImpact();
                        INSTANCE.cancelPending();
                        INSTANCE.beginPendingSnapshot(vehicle, (Player)player, current, snapshot, activeGeneration);
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleCcipPresentation.View activeView(@NotNull Player player, float partialTicks) {
      Intrinsics.checkNotNullParameter(player, "player");
      return INSTANCE.activeView$superbwarfare(player, partialTicks, 0L);
   }

   @Nullable
   public final VehicleCcipPresentation.View activeView$superbwarfare(@NotNull Player player, float partialTicks, long nowNanos) {
      Intrinsics.checkNotNullParameter(player, "player");
      Entity seatIndex = player.getVehicle();
      VehicleEntity var10000 = seatIndex instanceof VehicleEntity ? (VehicleEntity)seatIndex : null;
      if ((seatIndex instanceof VehicleEntity ? (VehicleEntity)seatIndex : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null
            && minecraft.screen == null
            && !minecraft.isPaused()
            && minecraft.isWindowActive()
            && !VehicleFreeCameraController.hasPresentation(player, vehicle)) {
            int seatIndexx = vehicle.getSeatIndex((Entity)player);
            int selectedWeaponIndex = vehicle.getPrimaryWeaponIndex(seatIndexx);
            if (!this.ccipEligible(vehicle, seatIndexx, selectedWeaponIndex)) {
               return null;
            } else {
               VehicleCcipPresentation.Context var15 = this.context(player, vehicle);
               if (var15 == null) {
                  return null;
               } else {
                  VehicleCcipPresentation.Context current = var15;
                  if (!Intrinsics.areEqual(context, current)) {
                     return null;
                  } else {
                     boolean var17 = false;
                     label80: {
                        label45:
                        if (evaluationState != VehicleCcipPresentation.EvaluationState.VALID_SOLUTION) {
                           if (evaluationState == VehicleCcipPresentation.EvaluationState.IN_PROGRESS && currentImpact != null) {
                              Object var16 = null;
                              NominalShotStatus var18;
                              label53: {
                                 var16 = VISIBLE_IMPACT_STATUSES;
                                 if (view != null) {
                                    NominalShotResult var10001 = view.getResult();
                                    if (var10001 != null) {
                                       var18 = var10001.getStatus();
                                       break label53;
                                    }
                                 }

                                 var18 = null;
                              }

                              if (VISIBLE_IMPACT_STATUSES.contains(var18)) {
                                 break label45;
                              }
                           }

                           var17 = false;
                           break label80;
                        }

                        var17 = true;
                     }

                     boolean presentationValid = var17;
                     VehicleCcipPresentation.View var11 = view;
                     int $i$a$_takeIf_VehicleCcipPresentation$activeView$1 = 0;
                     return presentationValid ? var11 : null;
                  }
               }
            }
         } else {
            return null;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 presentationPoint() {
      boolean presentationValid = evaluationState == VehicleCcipPresentation.EvaluationState.VALID_SOLUTION
         || evaluationState == VehicleCcipPresentation.EvaluationState.IN_PROGRESS && currentImpact != null;
      Vec3 var1 = currentImpact;
      int $i$a$_takeIf_VehicleCcipPresentation$presentationPoint$1 = 0;
      return presentationValid ? var1 : null;
   }

   @JvmStatic
   public static final void clear() {
      context = null;
      view = null;
      currentImpact = null;
      INSTANCE.cancelPending();
      latestSnapshot = null;
      activeGeneration = INSTANCE.nextGeneration();
      evaluationState = VehicleCcipPresentation.EvaluationState.IDLE;
      lastPredictionContext = null;
      lastPredictionStatus = null;
      lastPredictionDiagnostic = null;
      nextPredictionLogGameTime = Long.MIN_VALUE;
      lastProjectionContext = null;
      lastProjectionDiagnostic = null;
      nextProjectionLogGameTime = Long.MIN_VALUE;
      lastAdmissionVehicleUuid = null;
      lastAdmissionDiagnostic = null;
   }

   private final void reject(VehicleEntity vehicle, VehicleCcipPresentation.AdmissionDiagnostic diagnostic) {
      context = null;
      view = null;
      currentImpact = null;
      this.cancelPending();
      latestSnapshot = null;
      activeGeneration = this.nextGeneration();
      evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT;
      lastPredictionContext = null;
      lastPredictionStatus = null;
      lastPredictionDiagnostic = null;
      nextPredictionLogGameTime = Long.MIN_VALUE;
      lastProjectionContext = null;
      lastProjectionDiagnostic = null;
      nextProjectionLogGameTime = Long.MIN_VALUE;
      this.reportAdmissionTransition(vehicle, diagnostic);
   }

   private final void reportAdmissionTransition(VehicleEntity vehicle, VehicleCcipPresentation.AdmissionDiagnostic diagnostic) {
      if (!Intrinsics.areEqual(lastAdmissionVehicleUuid, vehicle.getUUID()) || lastAdmissionDiagnostic != diagnostic) {
         lastAdmissionVehicleUuid = vehicle.getUUID();
         lastAdmissionDiagnostic = diagnostic;
         Mod.LOGGER.info("CCIP admission transition vehicle={} diagnostic={}", vehicle.getUUID(), diagnostic);
      }
   }

   @JvmStatic
   public static final void reportProjection(@NotNull Player player, @NotNull VehicleCcipPresentation.ProjectionDiagnostic diagnostic) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(diagnostic, "diagnostic");
      Entity gameTime = player.getVehicle();
      VehicleEntity var10000 = gameTime instanceof VehicleEntity ? (VehicleEntity)gameTime : null;
      if ((gameTime instanceof VehicleEntity ? (VehicleEntity)gameTime : null) != null) {
         VehicleEntity vehicle = var10000;
         VehicleCcipPresentation.Context var7 = INSTANCE.context(player, vehicle);
         if (var7 != null) {
            VehicleCcipPresentation.Context current = var7;
            if (!Intrinsics.areEqual(lastProjectionContext, current) || lastProjectionDiagnostic != diagnostic) {
               long gameTimex = player.level().getGameTime();
               if (!Intrinsics.areEqual(lastProjectionContext, current) || gameTimex >= nextProjectionLogGameTime) {
                  lastProjectionContext = current;
                  lastProjectionDiagnostic = diagnostic;
                  nextProjectionLogGameTime = gameTimex + 10L;
                  Mod.LOGGER
                     .info(
                        "CCIP projection transition vehicle={} seat={} weapon={} diagnostic={}",
                        current.getVehicleUuid(),
                        current.getSeatIndex(),
                        current.getWeaponName(),
                        diagnostic
                     );
               }
            }
         }
      }
   }

   private final void reportPredictionTransition(VehicleCcipPresentation.Context current, NominalShotResult result, long gameTime) {
      if (!Intrinsics.areEqual(lastPredictionContext, current)
         || lastPredictionStatus != result.getStatus()
         || lastPredictionDiagnostic != result.getDiagnostic()) {
         if (gameTime >= nextPredictionLogGameTime) {
            lastPredictionContext = current;
            lastPredictionStatus = result.getStatus();
            lastPredictionDiagnostic = result.getDiagnostic();
            nextPredictionLogGameTime = gameTime + 10L;
            Mod.LOGGER
               .info(
                  "CCIP prediction transition vehicle={} seat={} weapon={} status={} diagnostic={}",
                  current.getVehicleUuid(),
                  current.getSeatIndex(),
                  current.getWeaponName(),
                  result.getStatus(),
                  result.getDiagnostic()
               );
         }
      }
   }

   private final void resetForContext(VehicleCcipPresentation.Context current) {
      this.cancelPending();
      context = current;
      view = null;
      currentImpact = null;
      latestSnapshot = null;
      activeGeneration = this.nextGeneration();
      evaluationState = VehicleCcipPresentation.EvaluationState.IDLE;
      lastPredictionContext = null;
      lastPredictionStatus = null;
      lastPredictionDiagnostic = null;
      nextPredictionLogGameTime = Long.MIN_VALUE;
      lastProjectionContext = null;
      lastProjectionDiagnostic = null;
      nextProjectionLogGameTime = Long.MIN_VALUE;
   }

   private final void beginPendingSnapshot(
      VehicleEntity vehicle, Player player, VehicleCcipPresentation.Context current, NominalShotSnapshot snapshot, long token
   ) {
      pendingSnapshot = snapshot;
      pendingGeneration = token;
      Level var10001 = vehicle.level();
      Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
      pendingCursor = VehicleShotPredictionService.beginClientNominalPrediction(snapshot, var10001);
      evaluationState = VehicleCcipPresentation.EvaluationState.IN_PROGRESS;
      this.advancePending(vehicle, player, current, token);
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private final void advancePending(VehicleEntity vehicle, Player player, VehicleCcipPresentation.Context current, long token) {
      if (token != activeGeneration || token != pendingGeneration) {
         this.cancelPending();
      } else if (evaluationState != VehicleCcipPresentation.EvaluationState.IN_PROGRESS) {
         this.cancelPending();
      } else if (pendingCursor != null) {
         NominalPredictionCursor cursor = pendingCursor;
         if (pendingSnapshot == null) {
            VehicleCcipPresentation $this$advancePending_u24lambda_u243 = this;
            int $i$a$_run_VehicleCcipPresentation$advancePending$snapshot$1 = 0;
            $this$advancePending_u24lambda_u243.cancelPending();
            evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT;
         } else {
            NominalShotSnapshot snapshot = pendingSnapshot;
            if (Intrinsics.areEqual(snapshot.getVehicleUuid(), current.getVehicleUuid())
               && snapshot.getSeatIndex() == current.getSeatIndex()
               && snapshot.getSelectedWeaponIndex() == current.getSelectedWeaponIndex()
               && Intrinsics.areEqual(snapshot.getWeaponName(), current.getWeaponName())
               && vehicle.level() == player.level()) {
               long performanceStarted = ClientRenderPerformanceDiagnostics.startTimer();
               NominalPredictionSlice slice = null;
               boolean var17 = false /* VF: Semaphore variable */;

               try {
                  var17 = true;
                  Level var10002 = vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
                  slice = VehicleShotPredictionService.advanceClientNominalPrediction(cursor, snapshot, var10002, SLICE_BUDGET);
                  var17 = false;
               } finally {
                  if (var17) {
                     ClientRenderPerformanceDiagnostics.recordCcipSample(performanceStarted, 0);
                  }
               }

               ClientRenderPerformanceDiagnostics.recordCcipSample(performanceStarted, slice != null ? slice.getVoxelVisits() : 0);
               if (slice != null) {
                  label109: {
                     switch (slice.getStatus()) {
                        case IN_PROGRESS:
                           NominalPredictionCursor var24 = slice.getCursor();
                           if (var24 == null) {
                              VehicleCcipPresentation $this$advancePending_u24lambda_u244 = this;
                              int $i$a$_run_VehicleCcipPresentation$advancePending$1 = 0;
                              $this$advancePending_u24lambda_u244.clearDisplayedImpact();
                              $this$advancePending_u24lambda_u244.cancelPending();
                              evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT;
                              return;
                           }

                           pendingCursor = var24;
                           evaluationState = VehicleCcipPresentation.EvaluationState.IN_PROGRESS;
                           break;
                        case CANCELLED:
                           this.clearDisplayedImpact();
                           this.cancelPending();
                           evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT;
                           break;
                        case COMPLETE:
                           NominalShotResult var10000 = slice.getResult();
                           if (var10000 == null) {
                              VehicleCcipPresentation $this$advancePending_u24lambda_u245 = this;
                              int $i$a$_run_VehicleCcipPresentation$advancePending$result$1 = 0;
                              $this$advancePending_u24lambda_u245.clearDisplayedImpact();
                              $this$advancePending_u24lambda_u245.cancelPending();
                              evaluationState = VehicleCcipPresentation.EvaluationState.INVALID_NUMERIC;
                              return;
                           }

                           NominalShotResult result = var10000;
                           this.cancelPending();
                           if (token != activeGeneration || latestSnapshot == null) {
                              break label109;
                           }

                           NominalShotSnapshot var10001 = latestSnapshot;
                           Intrinsics.checkNotNull(latestSnapshot);
                           if (VehicleShotPredictionService.isClientNominalSnapshotMateriallyStale(snapshot, var10001)) {
                              break label109;
                           }

                           this.consumeResult(vehicle, player, current, result);
                           break;
                        default:
                           throw new NoWhenBranchMatchedException();
                     }

                     return;
                  }

                  this.clearDisplayedImpact();
               }
            } else {
               this.clearDisplayedImpact();
               this.cancelPending();
               evaluationState = VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT;
            }
         }
      }
   }

   private final void cancelPending() {
      if (pendingCursor != null || pendingSnapshot != null) {
         VehicleShotPredictionService.cancelClientNominalPrediction();
      }

      pendingCursor = null;
      pendingSnapshot = null;
   }

   private final void clearDisplayedImpact() {
      view = null;
      currentImpact = null;
   }

   private final void consumeResult(VehicleEntity vehicle, Player player, VehicleCcipPresentation.Context current, NominalShotResult result) {
      evaluationState = this.evaluationState(result);
      Vec3 var10000 = result.getPoint();
      if (var10000 != null) {
         boolean var13 = false;
         Vec3 it;
         label58: {
            it = var10000;
            int $i$a$_takeIf_VehicleCcipPresentation$consumeResult$point$1 = 0;
            if (VISIBLE_IMPACT_STATUSES.contains(result.getStatus())) {
               double var9 = it.x;
               if (!Double.isInfinite(var9) && !Double.isNaN(var9)) {
                  var9 = it.y;
                  if (!Double.isInfinite(var9) && !Double.isNaN(var9)) {
                     var9 = it.z;
                     if (!Double.isInfinite(var9) && !Double.isNaN(var9)) {
                        var13 = true;
                        break label58;
                     }
                  }
               }
            }

            var13 = false;
         }

         var10000 = var13 ? it : null;
      } else {
         var10000 = null;
      }

      Vec3 point = var10000;
      currentImpact = point;
      VehicleCcipPresentation.View var15;
      if (point != null) {
         int $i$a$_let_VehicleCcipPresentation$consumeResult$1 = 0;
         UUID var10002 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         var15 = new VehicleCcipPresentation.View(var10002, current.getSeatIndex(), current.getSelectedWeaponIndex(), current.getWeaponName(), result);
      } else {
         var15 = null;
      }

      view = var15;
      if (point == null) {
         currentImpact = null;
      }

      this.reportPredictionTransition(current, result, player.level().getGameTime());
   }

   private final void invalidateForCaptureFailure(
      VehicleEntity vehicle, Player player, VehicleCcipPresentation.Context current, NominalShotStatus status, NominalShotDiagnostic diagnostic
   ) {
      NominalShotResult result = new NominalShotResult(status, null, null, null, 0.0, 0, diagnostic);
      latestSnapshot = null;
      activeGeneration = this.nextGeneration();
      this.clearDisplayedImpact();
      this.cancelPending();
      evaluationState = this.evaluationState(result);
      this.reportPredictionTransition(current, result, player.level().getGameTime());
   }

   private final long nextGeneration() {
      generation++;
      return generation;
   }

   private final VehicleCcipPresentation.EvaluationState evaluationState(NominalShotResult result) {
      return VISIBLE_IMPACT_STATUSES.contains(result.getStatus())
         ? VehicleCcipPresentation.EvaluationState.VALID_SOLUTION
         : (
            result.getDiagnostic() == NominalShotDiagnostic.OWNER_DISTANCE_EXPIRED
               ? VehicleCcipPresentation.EvaluationState.OUT_OF_RANGE
               : (
                  result.getStatus() == NominalShotStatus.NO_IMPACT
                     ? VehicleCcipPresentation.EvaluationState.NO_INTERSECTION
                     : (
                        result.getStatus() == NominalShotStatus.UNLOADED_TERRAIN
                           ? VehicleCcipPresentation.EvaluationState.UNLOADED_CHUNK
                           : (
                              result.getStatus() == NominalShotStatus.BUDGET_EXCEEDED
                                 ? VehicleCcipPresentation.EvaluationState.BUDGET_EXHAUSTED
                                 : (
                                    result.getStatus() == NominalShotStatus.NON_FINITE
                                       ? VehicleCcipPresentation.EvaluationState.INVALID_NUMERIC
                                       : VehicleCcipPresentation.EvaluationState.TEMPORARY_INVALID_CONTEXT
                                 )
                           )
                     )
               )
         );
   }

   private final VehicleCcipPresentation.Context context(Player player, VehicleEntity vehicle) {
      if (player.isAlive() && !player.isSpectator() && !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.level() == player.level()) {
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         if (seatIndex < 0) {
            return null;
         } else {
            int selectedWeaponIndex = vehicle.getPrimaryWeaponIndex(seatIndex);
            String var10000 = vehicle.getGunName(seatIndex, selectedWeaponIndex);
            if (var10000 == null) {
               return null;
            } else {
               String weaponName = var10000;
               int levelIdentity = System.identityHashCode(player.level());
               VehicleCcipPresentation.Context var7 = context;
               if (var7 != null) {
                  int $i$a$_takeIf_VehicleCcipPresentation$context$1 = 0;
                  VehicleCcipPresentation.Context var8 = var7.getLevelIdentity() == levelIdentity
                        && Intrinsics.areEqual(var7.getPlayerUuid(), player.getUUID())
                        && var7.getVehicleId() == vehicle.getId()
                        && Intrinsics.areEqual(var7.getVehicleUuid(), vehicle.getUUID())
                        && var7.getSeatIndex() == seatIndex
                        && var7.getSelectedWeaponIndex() == selectedWeaponIndex
                        && Intrinsics.areEqual(var7.getWeaponName(), weaponName)
                     ? var7
                     : null;
                  if (var8 != null) {
                     $i$a$_takeIf_VehicleCcipPresentation$context$1 = 0;
                     return var8;
                  }
               }

               UUID var10003 = player.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
               int var10004 = vehicle.getId();
               UUID var10005 = vehicle.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
               return new VehicleCcipPresentation.Context(levelIdentity, var10003, var10004, var10005, seatIndex, selectedWeaponIndex, weaponName);
            }
         }
      } else {
         return null;
      }
   }

   private final boolean ccipEligible(VehicleEntity vehicle, int seatIndex, int selectedWeaponIndex) {
      if (seatIndex < 0 || selectedWeaponIndex < 0) {
         return false;
      }
      com.atsuishio.superbwarfare.data.gun.GunData data = vehicle.getGunData(seatIndex, selectedWeaponIndex);
      if (data == null) {
         return false;
      }
      // Show CCIP reticle for guns, rockets, and unguided bombs on fixed-wing jets, planes, and helicopters
      if (data.get(com.atsuishio.superbwarfare.data.gun.GunProp.SEEK_WEAPON_INFO) != null) {
         return false;
      }
      VehicleType type = vehicle.getVehicleType();
      return vehicle.isFixedWingFlightVehicle()
         || type == VehicleType.AIRPLANE
         || type == VehicleType.HELICOPTER
         || vehicle.resolveVehicleFlightStrategy() != null;
   }

   static {
      NominalShotStatus[] var0 = new NominalShotStatus[]{NominalShotStatus.IMPACT, NominalShotStatus.WATER_SURFACE_IMPACT};
      VISIBLE_IMPACT_STATUSES = SetsKt.setOf(var0);
   }

      public static enum AdmissionDiagnostic {
      ADMITTED,
      GUI_OPEN,
      PAUSED,
      UNFOCUSED,
      FREECAM,
      INVALID_SEAT,
      NO_SELECTED_WEAPON,
      NO_WEAPON_NAME,
      NON_FLIGHT_VEHICLE,
      INVALID_CONTEXT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleCcipPresentation.AdmissionDiagnostic> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleCcipPresentation.AdmissionDiagnostic[] $values() {
         return new VehicleCcipPresentation.AdmissionDiagnostic[]{
            ADMITTED, GUI_OPEN, PAUSED, UNFOCUSED, FREECAM, INVALID_SEAT, NO_SELECTED_WEAPON, NO_WEAPON_NAME, NON_FLIGHT_VEHICLE, INVALID_CONTEXT
         };
      }
   }

      private static final class Context {
      private final int levelIdentity;
      @NotNull
      private final UUID playerUuid;
      private final int vehicleId;
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      @NotNull
      private final String weaponName;

      public Context(
         int levelIdentity,
         @NotNull UUID playerUuid,
         int vehicleId,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         int selectedWeaponIndex,
         @NotNull String weaponName
      ) {
         super();
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         this.levelIdentity = levelIdentity;
         this.playerUuid = playerUuid;
         this.vehicleId = vehicleId;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.weaponName = weaponName;
      }

      public final int getLevelIdentity() {
         return this.levelIdentity;
      }

      @NotNull
      public final UUID getPlayerUuid() {
         return this.playerUuid;
      }

      public final int getVehicleId() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final String getWeaponName() {
         return this.weaponName;
      }

      public final int component1() {
         return this.levelIdentity;
      }

      @NotNull
      public final UUID component2() {
         return this.playerUuid;
      }

      public final int component3() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID component4() {
         return this.vehicleUuid;
      }

      public final int component5() {
         return this.seatIndex;
      }

      public final int component6() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final String component7() {
         return this.weaponName;
      }

      @NotNull
      public final VehicleCcipPresentation.Context copy(
         int levelIdentity,
         @NotNull UUID playerUuid,
         int vehicleId,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         int selectedWeaponIndex,
         @NotNull String weaponName
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         return new VehicleCcipPresentation.Context(levelIdentity, playerUuid, vehicleId, vehicleUuid, seatIndex, selectedWeaponIndex, weaponName);
      }

      // $VF: synthetic method
      public static VehicleCcipPresentation.Context copy$default(
         VehicleCcipPresentation.Context var0, int var1, UUID var2, int var3, UUID var4, int var5, int var6, String var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.levelIdentity;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.playerUuid;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.vehicleId;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.seatIndex;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.selectedWeaponIndex;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.weaponName;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(levelIdentity="
            + this.levelIdentity
            + ", playerUuid="
            + this.playerUuid
            + ", vehicleId="
            + this.vehicleId
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", weaponName="
            + this.weaponName
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.levelIdentity);
         result = result * 31 + this.playerUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.vehicleId);
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         return result * 31 + this.weaponName.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCcipPresentation.Context var2)) {
            return false;
         } else if (this.levelIdentity != var2.levelIdentity) {
            return false;
         } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
            return false;
         } else if (this.vehicleId != var2.vehicleId) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else {
            return this.selectedWeaponIndex != var2.selectedWeaponIndex ? false : Intrinsics.areEqual(this.weaponName, var2.weaponName);
         }
      }
   }

      private static enum EvaluationState {
      IDLE,
      IN_PROGRESS,
      VALID_SOLUTION,
      NO_INTERSECTION,
      OUT_OF_RANGE,
      UNLOADED_CHUNK,
      TEMPORARY_INVALID_CONTEXT,
      BUDGET_EXHAUSTED,
      INVALID_NUMERIC;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleCcipPresentation.EvaluationState> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleCcipPresentation.EvaluationState[] $values() {
         return new VehicleCcipPresentation.EvaluationState[]{
            IDLE, IN_PROGRESS, VALID_SOLUTION, NO_INTERSECTION, OUT_OF_RANGE, UNLOADED_CHUNK, TEMPORARY_INVALID_CONTEXT, BUDGET_EXHAUSTED, INVALID_NUMERIC
         };
      }
   }

      public static enum ProjectionDiagnostic {
      NOT_EVALUATED,
      VISIBLE,
      NON_FINITE,
      BEHIND_CAMERA,
      OFFSCREEN,
      MARGIN_CLIPPED;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleCcipPresentation.ProjectionDiagnostic> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleCcipPresentation.ProjectionDiagnostic[] $values() {
         return new VehicleCcipPresentation.ProjectionDiagnostic[]{NOT_EVALUATED, VISIBLE, NON_FINITE, BEHIND_CAMERA, OFFSCREEN, MARGIN_CLIPPED};
      }
   }

      public static final class View {
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      @NotNull
      private final String weaponName;
      @NotNull
      private final NominalShotResult result;

      public View(@NotNull UUID vehicleUuid, int seatIndex, int selectedWeaponIndex, @NotNull String weaponName, @NotNull NominalShotResult result) {
         super();
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         Intrinsics.checkNotNullParameter(result, "result");
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.weaponName = weaponName;
         this.result = result;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final String getWeaponName() {
         return this.weaponName;
      }

      @NotNull
      public final NominalShotResult getResult() {
         return this.result;
      }

      @NotNull
      public final UUID component1() {
         return this.vehicleUuid;
      }

      public final int component2() {
         return this.seatIndex;
      }

      public final int component3() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final String component4() {
         return this.weaponName;
      }

      @NotNull
      public final NominalShotResult component5() {
         return this.result;
      }

      @NotNull
      public final VehicleCcipPresentation.View copy(
         @NotNull UUID vehicleUuid, int seatIndex, int selectedWeaponIndex, @NotNull String weaponName, @NotNull NominalShotResult result
      ) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         Intrinsics.checkNotNullParameter(result, "result");
         return new VehicleCcipPresentation.View(vehicleUuid, seatIndex, selectedWeaponIndex, weaponName, result);
      }

      // $VF: synthetic method
      public static VehicleCcipPresentation.View copy$default(
         VehicleCcipPresentation.View var0, UUID var1, int var2, int var3, String var4, NominalShotResult var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.vehicleUuid;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.seatIndex;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.selectedWeaponIndex;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.weaponName;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.result;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "View(vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", weaponName="
            + this.weaponName
            + ", result="
            + this.result
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         result = result * 31 + this.weaponName.hashCode();
         return result * 31 + this.result.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleCcipPresentation.View var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.weaponName, var2.weaponName) ? false : Intrinsics.areEqual(this.result, var2.result);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[NominalPredictionSliceStatus.values().length];

         try {
            var0[NominalPredictionSliceStatus.IN_PROGRESS.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[NominalPredictionSliceStatus.CANCELLED.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[NominalPredictionSliceStatus.COMPLETE.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
