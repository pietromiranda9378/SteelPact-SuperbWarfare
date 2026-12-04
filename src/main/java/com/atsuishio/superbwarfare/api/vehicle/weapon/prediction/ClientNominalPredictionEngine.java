package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ClientNominalPredictionEngine {
   @NotNull
   public static final ClientNominalPredictionEngine INSTANCE = new ClientNominalPredictionEngine();
   private static final double SOURCE_LOOKUP_RADIUS_BLOCKS = 64.0;

   private ClientNominalPredictionEngine() {
   }

   @NotNull
   public final NominalPredictionCursor begin(@NotNull NominalShotSnapshot snapshot, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(level, "level");
      return new NominalPredictionCursor(
         snapshot,
         level,
         NominalRelativeTrajectoryCache.INSTANCE.get(snapshot),
         0,
         snapshot.getMuzzle().getPosition(),
         0.0,
         null,
         this.findSourceVehicle(level, snapshot.getVehicleUuid(), snapshot.getMuzzle().getPosition()),
         null,
         null,
         false,
         null
      );
   }

   @NotNull
   public final NominalPredictionSlice advance(
      @NotNull NominalPredictionCursor cursor, @NotNull NominalShotSnapshot snapshot, @NotNull Level level, @NotNull NominalPredictionSliceBudget budget
   ) {
      Intrinsics.checkNotNullParameter(cursor, "cursor");
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(budget, "budget");
      if (Intrinsics.areEqual(cursor.getSnapshot(), snapshot) && cursor.getLevel$superbwarfare() == level) {
         long started = budget.getMaxNanos() > 0L ? System.nanoTime() : 0L;
         long deadlineNanos = budget.getMaxNanos() <= 0L
            ? 0L
            : (started <= Long.MAX_VALUE - budget.getMaxNanos() ? started + budget.getMaxNanos() : Long.MAX_VALUE);
         ObjectRef current = new ObjectRef();
         current.element = cursor;
         IntRef segments = new IntRef();
         IntRef voxelVisits = new IntRef();
         if (this.finite(snapshot.getMuzzle().getPosition()) && this.finite(snapshot.getInitialMotion())) {
            NominalOwnerKinematics var10000 = snapshot.getOwnerKinematics();
            boolean var65;
            if (var10000 == null) {
               var65 = false;
            } else {
               NominalOwnerKinematics it = var10000;
               int $i$a$_let_ClientNominalPredictionEngine$advance$1 = 0;
               var65 = !INSTANCE.finite(it.getPosition()) || !INSTANCE.finite(it.getMotionPerTick());
            }

            if (!var65) {
               Entity var66 = null;
               VehicleEntity sourceVehicle;
               label249: {
                  sourceVehicle = ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare();
                  if (sourceVehicle != null) {
                     int $i$a$_takeIf_ClientNominalPredictionEngine$advance$resolvedSource$1 = 0;
                     VehicleEntity var48 = !sourceVehicle.isRemoved() && sourceVehicle.level() == level ? sourceVehicle : null;
                     if (var48 != null) {
                        $i$a$_takeIf_ClientNominalPredictionEngine$advance$resolvedSource$1 = 0;
                        var66 = level.getEntity(var48.getId());
                        break label249;
                     }
                  }

                  var66 = null;
               }

               Entity resolvedSource = var66;
               if (sourceVehicle != null
                  && resolvedSource == sourceVehicle
                  && !sourceVehicle.isRemoved()
                  && sourceVehicle.level() == level
                  && Intrinsics.areEqual(sourceVehicle.getUUID(), snapshot.getVehicleUuid())) {
                  if (((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare() == null) {
                     NominalRelativeTrajectoryCache.Trajectory trajectory = ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare();
                     VehicleNominalCollision.Capture capture = VehicleNominalCollision.INSTANCE
                        .capturePath(
                           level,
                           sourceVehicle,
                           snapshot.getMuzzle().getPosition(),
                           trajectory.getPositionX(),
                           trajectory.getPositionY(),
                           trajectory.getPositionZ(),
                           trajectory.getCumulativeTravel(),
                           trajectory.getStepCount(),
                           snapshot.getSupportedMaxRangeBlocks(),
                           deadlineNanos
                        );
                     if (capture.getContextUnavailable()) {
                        return advance$complete(
                           segments,
                           voxelVisits,
                           new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), null, null, 0.0, 0, NominalShotDiagnostic.VEHICLE_CONTEXT_UNAVAILABLE)
                        );
                     }

                     current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), capture.getCandidates(), ((NominalPredictionCursor)current.element).getVehicleQueryCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare());
                     if (capture.getCandidates() == null || capture.getDeadlineExceeded()) {
                        return advance$pending(current, segments, voxelVisits);
                     }
                  }

                  while (!advance$timedOut(deadlineNanos)) {
                     NominalRelativeTrajectoryCache.Trajectory trajectoryx = ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare();
                     if (((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare() >= trajectoryx.getStepCount()) {
                        boolean exhausted = snapshot.getConfiguredLifetimeTicks() + 1L > snapshot.getHorizonTicks();
                        int last = RangesKt.coerceAtLeast(trajectoryx.getStepCount() - 1, 0);
                        Vec3 direction = trajectoryx.getStepCount() == 0
                           ? null
                           : this.finiteDirection(trajectoryx.getMotionX()[last], trajectoryx.getMotionY()[last], trajectoryx.getMotionZ()[last]);
                        return advance$complete(
                           segments,
                           voxelVisits,
                           new NominalShotResult(
                              exhausted ? NominalShotStatus.BUDGET_EXCEEDED : NominalShotStatus.NO_IMPACT,
                              ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                              direction,
                              (double)snapshot.getHorizonTicks(),
                              ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                              snapshot.getHorizonTicks(),
                              exhausted ? NominalShotDiagnostic.PREDICTION_BUDGET_EXHAUSTED : NominalShotDiagnostic.NO_BLOCK_WITHIN_LIFETIME
                           )
                        );
                     }

                     int segmentIndex = ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare();
                     int step = segmentIndex + 1;
                     double segmentLength = trajectoryx.getSegmentLength()[segmentIndex];
                     double motionX = trajectoryx.getMotionX()[segmentIndex];
                     double motionY = trajectoryx.getMotionY()[segmentIndex];
                     double motionZ = trajectoryx.getMotionZ()[segmentIndex];
                     Vec3 direction = this.finiteDirection(motionX, motionY, motionZ);
                     if (Double.isInfinite(segmentLength) || Double.isNaN(segmentLength)) {
                        return advance$complete(
                           segments,
                           voxelVisits,
                           new NominalShotResult(
                              NominalShotStatus.NON_FINITE,
                              ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                              direction,
                              (double)segmentIndex,
                              ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                              segmentIndex,
                              NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE
                           )
                        );
                     }

                     if (segmentLength <= 1.0E-9) {
                        return advance$complete(
                           segments,
                           voxelVisits,
                           new NominalShotResult(
                              NominalShotStatus.NO_IMPACT,
                              ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                              direction,
                              (double)segmentIndex,
                              ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                              segmentIndex,
                              NominalShotDiagnostic.NO_BLOCK_WITHIN_LIFETIME
                           )
                        );
                     }

                     double remaining = snapshot.getSupportedMaxRangeBlocks() - ((NominalPredictionCursor)current.element).getTravelled$superbwarfare();
                     if (remaining <= 0.0) {
                        return advance$complete(
                           segments,
                           voxelVisits,
                           new NominalShotResult(
                              NominalShotStatus.BUDGET_EXCEEDED,
                              ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                              direction,
                              (double)segmentIndex,
                              ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                              segmentIndex,
                              NominalShotDiagnostic.PREDICTION_BUDGET_EXHAUSTED
                           )
                        );
                     }

                     double fraction = Math.min(1.0, remaining / segmentLength);
                     Vec3 end = fraction == 1.0
                        ? new Vec3(
                           snapshot.getMuzzle().getPosition().x + trajectoryx.getPositionX()[step],
                           snapshot.getMuzzle().getPosition().y + trajectoryx.getPositionY()[step],
                           snapshot.getMuzzle().getPosition().z + trajectoryx.getPositionZ()[step]
                        )
                        : new Vec3(
                           ((NominalPredictionCursor)current.element).getPosition$superbwarfare().x + motionX * fraction,
                           ((NominalPredictionCursor)current.element).getPosition$superbwarfare().y + motionY * fraction,
                           ((NominalPredictionCursor)current.element).getPosition$superbwarfare().z + motionZ * fraction
                        );
                     VehicleNominalCollision.Hit vehicleHit = ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare();
                     if (!((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare()) {
                        VehicleNominalCollision.Cursor vehicleCursor = ((NominalPredictionCursor)current.element).getVehicleQueryCursor$superbwarfare();
                        if (vehicleCursor == null) {
                           if (segments.element >= budget.getMaxSegments()) {
                              return advance$pending(current, segments, voxelVisits);
                           }

                           VehicleNominalCollision.Begin startedQuery = VehicleNominalCollision.INSTANCE
                              .beginSegment(
                                 level,
                                 ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(),
                                 ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                                 end,
                                 deadlineNanos
                              );
                           if (startedQuery.getContextUnavailable()) {
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 new NominalShotResult(
                                    NominalShotStatus.INVALID_CONTEXT,
                                    ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                                    direction,
                                    (double)segmentIndex,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    segmentIndex,
                                    NominalShotDiagnostic.VEHICLE_CONTEXT_UNAVAILABLE
                                 )
                              );
                           }

                           if (startedQuery.getDeadlineExceeded()) {
                              current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), startedQuery.getCursor(), ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare());
                              return advance$pending(current, segments, voxelVisits);
                           }

                           vehicleCursor = startedQuery.getCursor();
                           if (vehicleCursor == null) {
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 new NominalShotResult(
                                    NominalShotStatus.INVALID_CONTEXT,
                                    ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                                    direction,
                                    (double)segmentIndex,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    segmentIndex,
                                    NominalShotDiagnostic.VEHICLE_CONTEXT_UNAVAILABLE
                                 )
                              );
                           }

                           current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), vehicleCursor, ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare());
                           int trace = segments.element++;
                        }

                        VehicleNominalCollision.Advance vehicleAdvance = VehicleNominalCollision.INSTANCE.advance(level, vehicleCursor, deadlineNanos);
                        VehicleNominalCollision.Query vehicleQuery = vehicleAdvance.getResult();
                        if (vehicleQuery == null) {
                           current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), vehicleAdvance.getCursor(), ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare());
                           return advance$pending(current, segments, voxelVisits);
                        }

                        if (vehicleQuery.getContextUnavailable()) {
                           return advance$complete(
                              segments,
                              voxelVisits,
                              new NominalShotResult(
                                 NominalShotStatus.INVALID_CONTEXT,
                                 ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                                 direction,
                                 (double)segmentIndex,
                                 ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                 segmentIndex,
                                 NominalShotDiagnostic.VEHICLE_CONTEXT_UNAVAILABLE
                              )
                           );
                        }

                        vehicleHit = vehicleQuery.getHit();
                        current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), null, true, vehicleHit);
                        if (advance$timedOut(deadlineNanos)) {
                           return advance$pending(current, segments, voxelVisits);
                        }
                     }

                     LoadedTraceCursor traceCursor = ((NominalPredictionCursor)current.element).getTraceCursor$superbwarfare();
                     if (traceCursor == null) {
                        traceCursor = LoadedChunkBlockTrace.INSTANCE
                           .begin(((NominalPredictionCursor)current.element).getPosition$superbwarfare(), end, snapshot.getCollisionModel(), true, true);
                        current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), traceCursor, ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleQueryCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare());
                        if (advance$timedOut(deadlineNanos)) {
                           return advance$pending(current, segments, voxelVisits);
                        }
                     }

                     int availableVoxels = budget.getMaxVoxelVisits() - voxelVisits.element;
                     if (availableVoxels <= 0) {
                        NominalPredictionSlice _pending = advance$pending(current, segments, voxelVisits);
                        return _pending.copy(
                           _pending.getStatus(),
                           ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), ((NominalPredictionCursor)current.element).getSegmentIndex$superbwarfare(), ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(), traceCursor, ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleQueryCursor$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleQueryDone$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleHit$superbwarfare()),
                           _pending.getResult(),
                           _pending.getSegments(),
                           _pending.getVoxelVisits()
                        );
                     }

                     LoadedTraceAdvance trace = LoadedChunkBlockTrace.INSTANCE.advance(level, traceCursor, availableVoxels, deadlineNanos);
                     voxelVisits.element = voxelVisits.element + trace.getVisited();
                     LoadedBlockTrace traceResult = trace.getResult();
                     if (traceResult == null) {
                        NominalPredictionCursor var10001 = (NominalPredictionCursor)current.element;
                        LoadedTraceCursor var10008 = trace.getCursor();
                        if (var10008 == null) {
                           String eventDistance = "Required value was null.";
                           throw new IllegalArgumentException(eventDistance.toString());
                        }

                        current.element = var10001.copy(var10001.getSnapshot(), var10001.getLevel$superbwarfare(), var10001.getTrajectory$superbwarfare(), var10001.getSegmentIndex$superbwarfare(), var10001.getPosition$superbwarfare(), var10001.getTravelled$superbwarfare(), var10008, var10001.getSourceVehicle$superbwarfare(), var10001.getVehicleCandidates$superbwarfare(), var10001.getVehicleQueryCursor$superbwarfare(), var10001.getVehicleQueryDone$superbwarfare(), var10001.getVehicleHit$superbwarfare());
                     } else {
                        Vec3 tracePoint = traceResult.getFrontier();
                        if (!this.finite(tracePoint)) {
                           return advance$complete(
                              segments,
                              voxelVisits,
                              new NominalShotResult(
                                 NominalShotStatus.NON_FINITE,
                                 ((NominalPredictionCursor)current.element).getPosition$superbwarfare(),
                                 direction,
                                 (double)segmentIndex,
                                 ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                 segmentIndex,
                                 NominalShotDiagnostic.TRACE_RESULT_NON_FINITE
                              )
                           );
                        }

                        double eventDistance = ((NominalPredictionCursor)current.element).getPosition$superbwarfare().distanceTo(tracePoint);
                        double traceFraction = RangesKt.coerceIn(traceResult.getCompletedFraction(), 0.0, 1.0);
                        if (vehicleHit != null && vehicleHit.getFraction() + 1.0E-9 < traceFraction) {
                           return advance$complete(
                              segments,
                              voxelVisits,
                              this.eventResult(
                                 NominalShotStatus.IMPACT,
                                 vehicleHit.getPoint(),
                                 direction,
                                 segmentIndex,
                                 segmentLength * vehicleHit.getFraction(),
                                 segmentLength,
                                 ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                 step,
                                 NominalShotDiagnostic.FIRST_VEHICLE_COLLISION
                              )
                           );
                        }

                        switch (traceResult.getEvent()) {
                           case LIQUID:
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 this.eventResult(
                                    NominalShotStatus.WATER_SURFACE_IMPACT,
                                    tracePoint,
                                    direction,
                                    segmentIndex,
                                    eventDistance,
                                    segmentLength,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    step,
                                    NominalShotDiagnostic.FIRST_WATER_SURFACE_CONTACT
                                 )
                              );
                           case CONTEXT_SENSITIVE:
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 this.eventResult(
                                    NominalShotStatus.UNSUPPORTED,
                                    tracePoint,
                                    direction,
                                    segmentIndex,
                                    eventDistance,
                                    segmentLength,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    step,
                                    NominalShotDiagnostic.TRACE_CONTEXT_SENSITIVE
                                 )
                              );
                           case UNLOADED:
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 this.eventResult(
                                    NominalShotStatus.UNLOADED_TERRAIN,
                                    tracePoint,
                                    direction,
                                    segmentIndex,
                                    eventDistance,
                                    segmentLength,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    segmentIndex,
                                    NominalShotDiagnostic.TRACE_UNLOADED
                                 )
                              );
                           case BLOCK:
                              BlockHitResult var69 = traceResult.getHit();
                              if (var69 == null) {
                                 String var45 = "Required value was null.";
                                 throw new IllegalArgumentException(var45.toString());
                              }

                              BlockHitResult hit = var69;
                              double hitDistance = ((NominalPredictionCursor)current.element).getPosition$superbwarfare().distanceTo(hit.getLocation());
                              NominalShotStatus var10003 = NominalShotStatus.IMPACT;
                              Vec3 var10004 = hit.getLocation();
                              Intrinsics.checkNotNullExpressionValue(var10004, "getLocation(...)");
                              return advance$complete(
                                 segments,
                                 voxelVisits,
                                 this.eventResult(
                                    var10003,
                                    var10004,
                                    direction,
                                    segmentIndex,
                                    hitDistance,
                                    segmentLength,
                                    ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                    step,
                                    NominalShotDiagnostic.NONE
                                 )
                              );
                           case CLEAR:
                              if (vehicleHit != null) {
                                 return advance$complete(
                                    segments,
                                    voxelVisits,
                                    this.eventResult(
                                       NominalShotStatus.IMPACT,
                                       vehicleHit.getPoint(),
                                       direction,
                                       segmentIndex,
                                       segmentLength * vehicleHit.getFraction(),
                                       segmentLength,
                                       ((NominalPredictionCursor)current.element).getTravelled$superbwarfare(),
                                       step,
                                       NominalShotDiagnostic.FIRST_VEHICLE_COLLISION
                                    )
                                 );
                              }

                              double previousTravel = segmentIndex == 0 ? 0.0 : trajectoryx.getCumulativeTravel()[segmentIndex - 1];
                              double travelled = previousTravel + segmentLength * fraction;
                              if (fraction < 1.0) {
                                 return advance$complete(
                                    segments,
                                    voxelVisits,
                                    new NominalShotResult(
                                       NominalShotStatus.BUDGET_EXCEEDED,
                                       end,
                                       direction,
                                       segmentIndex + fraction,
                                       travelled,
                                       step,
                                       NominalShotDiagnostic.PREDICTION_BUDGET_EXHAUSTED
                                    )
                                 );
                              }

                              current.element = ((NominalPredictionCursor)current.element).copy(((NominalPredictionCursor)current.element).getSnapshot(), ((NominalPredictionCursor)current.element).getLevel$superbwarfare(), ((NominalPredictionCursor)current.element).getTrajectory$superbwarfare(), step, end, travelled, null, ((NominalPredictionCursor)current.element).getSourceVehicle$superbwarfare(), ((NominalPredictionCursor)current.element).getVehicleCandidates$superbwarfare(), null, false, null);
                              var10000 = snapshot.getOwnerKinematics();
                              if (var10000 != null) {
                                 NominalOwnerKinematics owner = var10000;
                                 int $i$a$_let_ClientNominalPredictionEngine$advance$2 = 0;
                                 if (trajectoryx.getOwnerExpiredStep() == step) {
                                    return advance$complete(
                                       segments,
                                       voxelVisits,
                                       new NominalShotResult(
                                          owner.getUncertaintyMarginBlocks() > 0.0 ? NominalShotStatus.UNSUPPORTED : NominalShotStatus.NO_IMPACT,
                                          end,
                                          direction,
                                          (double)step,
                                          travelled,
                                          step,
                                          NominalShotDiagnostic.OWNER_DISTANCE_EXPIRED
                                       )
                                    );
                                 }
                              } else {
                                 var10000 = null;
                              }

                              if (!this.finite(end)) {
                                 return advance$complete(
                                    segments,
                                    voxelVisits,
                                    new NominalShotResult(NominalShotStatus.NON_FINITE, null, null, null, 0.0, step, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
                                 );
                              }
                              break;
                           default:
                              throw new NoWhenBranchMatchedException();
                        }
                     }
                  }

                  return advance$pending(current, segments, voxelVisits);
               }

               return advance$complete(
                  segments,
                  voxelVisits,
                  new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, ((NominalPredictionCursor)current.element).getPosition$superbwarfare(), null, null, 0.0, 0, NominalShotDiagnostic.VEHICLE_CONTEXT_UNAVAILABLE)
               );
            }
         }

         return advance$complete(
            segments,
            voxelVisits,
            new NominalShotResult(NominalShotStatus.NON_FINITE, null, null, null, 0.0, 0, NominalShotDiagnostic.LAUNCH_STATE_NON_FINITE)
         );
      } else {
         return new NominalPredictionSlice(NominalPredictionSliceStatus.CANCELLED, null, new NominalShotResult(NominalShotStatus.INVALID_CONTEXT, null, null, null, 0.0, 0, NominalShotDiagnostic.PREDICTION_CANCELLED), 0, 0);
      }
   }

   private final NominalShotResult eventResult(
      NominalShotStatus status,
      Vec3 point,
      Vec3 direction,
      int segmentIndex,
      double distance,
      double segmentLength,
      double travelled,
      int steps,
      NominalShotDiagnostic diagnostic
   ) {
      return new NominalShotResult(status, point, direction, segmentIndex + distance / segmentLength, travelled + distance, steps, diagnostic);
   }

   private final boolean finite(Vec3 value) {
      double var2 = value.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = value.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = value.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private final Vec3 finiteDirection(double x, double y, double z) {
      Vec3 var7 = new Vec3(x, y, z);
      int $i$a$_takeIf_ClientNominalPredictionEngine$finiteDirection$1 = 0;
      boolean var10000 = INSTANCE.finite(var7) && var7.lengthSqr() > 1.0E-12;
      return (var10000 ? var7 : null) != null ? (var10000 ? var7 : null).normalize() : null;
   }

   private final VehicleEntity findSourceVehicle(Level level, UUID uuid, Vec3 anchor) {
      if (!this.finite(anchor)) {
         return null;
      } else {
         double r = 64.0;
         AABB bounds = new AABB(anchor.x - r, anchor.y - r, anchor.z - r, anchor.x + r, anchor.y + r, anchor.z + r);
         VehicleEntity match = null;

         for (VehicleEntity candidate : level.getEntitiesOfClass(VehicleEntity.class, bounds)) {
            if (Intrinsics.areEqual(candidate.getUUID(), uuid)) {
               if (match != null && match != candidate) {
                  return null;
               }

               match = candidate;
            }
         }

         return match;
      }
   }

   private static final boolean advance$timedOut(long deadlineNanos) {
      return deadlineNanos != 0L && System.nanoTime() >= deadlineNanos;
   }

   private static final NominalPredictionSlice advance$pending(ObjectRef<NominalPredictionCursor> current, IntRef segments, IntRef voxelVisits) {
      return new NominalPredictionSlice(NominalPredictionSliceStatus.IN_PROGRESS, (NominalPredictionCursor)current.element, null, segments.element, voxelVisits.element);
   }

   private static final NominalPredictionSlice advance$complete(IntRef segments, IntRef voxelVisits, NominalShotResult result) {
      return new NominalPredictionSlice(NominalPredictionSliceStatus.COMPLETE, null, result, segments.element, voxelVisits.element);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[LoadedTraceEvent.values().length];

         try {
            var0[LoadedTraceEvent.LIQUID.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[LoadedTraceEvent.CONTEXT_SENSITIVE.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[LoadedTraceEvent.UNLOADED.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[LoadedTraceEvent.BLOCK.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[LoadedTraceEvent.CLEAR.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
