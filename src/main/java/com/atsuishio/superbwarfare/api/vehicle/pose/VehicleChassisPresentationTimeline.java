package com.atsuishio.superbwarfare.api.vehicle.pose;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleChassisPresentationTimeline {
   @NotNull
   public static final VehicleChassisPresentationTimeline.Companion Companion = new VehicleChassisPresentationTimeline.Companion(null);
   @NotNull
   private final ArrayList<VehiclePoseSnapshot> samples = new ArrayList<>(16);
   @NotNull
   private final ArrayList<VehicleChassisPresentationTimeline.Prediction> predictions = new ArrayList<>(64);
   private double remoteCursor = Double.NaN;
   private int remoteLastClientTick = Integer.MIN_VALUE;
   private boolean remoteRecoveryPending;
   private boolean remoteBaselinePending;
   private boolean remoteWarming;
   private boolean remoteSoftRebasePending;
   private boolean remoteRebuffering;
   private int remoteRebufferWaitTicks;
   private long remoteLastNewestServerTick = Long.MIN_VALUE;
   private double remoteRate = 1.0;
   private int localProcessedSequence;
   private boolean localHasCorrespondence;
   @Nullable
   private VehiclePoseSnapshot localPosePrevious;
   @Nullable
   private VehiclePoseSnapshot localPoseCurrent;
   private Vec3 correctionPrevious = Vec3.ZERO;
   private Vec3 correctionCurrent = Vec3.ZERO;
   private Vec3 correctionTarget = Vec3.ZERO;
   private float yawCorrectionPrevious;
   private float yawCorrectionCurrent;
   private float yawCorrectionTarget;
   private boolean hardResetThisTick;
   @NotNull
   private VehicleChassisPresentationTimeline.ClientOwner clientOwner = VehicleChassisPresentationTimeline.ClientOwner.NONE;
   @Nullable
   private Double flightBlocksPerTick;
   public static final double OBSERVER_DELAY_TICKS = 2.0;
   public static final long MAX_INTERPOLATED_GAP = 3L;
   public static final double MAX_EXTRAPOLATION_TICKS = 0.0;
   public static final double POSITION_DEADBAND = 0.03125;
   public static final float YAW_DEADBAND = 1.0F;
   public static final double SOFT_FACTOR = 0.25;
   public static final double MAX_HORIZONTAL_CORRECTION = 0.1;
   public static final double MAX_COMPOSED_Y_CORRECTION = 0.055;
   public static final float MAX_YAW_CORRECTION = 2.0F;
   public static final double HARD_POSITION_RESET = 1.5;
   public static final float HARD_YAW_RESET = 30.0F;
   private static final int MAX_SAMPLES = 16;
   private static final int MAX_PREDICTIONS = 64;
   private static final int MAX_CLIENT_ADVANCE = 4;
   public static final double CATCH_UP_START_TICKS = 0.5;
   public static final double CATCH_UP_GAIN = 0.25;
   public static final double MAX_CATCH_UP = 0.5;

   public final int getDepth() {
      return this.samples.size();
   }

   public final void clear() {
      this.samples.clear();
      this.resetRemoteClock();
      resetLocalState$default(this, 0, 1, null);
      this.clientOwner = VehicleChassisPresentationTimeline.ClientOwner.NONE;
      this.flightBlocksPerTick = null;
      this.remoteRecoveryPending = false;
      this.remoteBaselinePending = false;
      this.remoteSoftRebasePending = false;
      this.remoteRebuffering = false;
      this.remoteRebufferWaitTicks = 0;
      this.remoteLastNewestServerTick = Long.MIN_VALUE;
   }

   private final void resetRemoteClock() {
      this.remoteCursor = Double.NaN;
      this.remoteLastClientTick = Integer.MIN_VALUE;
      this.remoteWarming = false;
      this.remoteSoftRebasePending = false;
      this.remoteRebuffering = false;
      this.remoteRebufferWaitTicks = 0;
      this.remoteLastNewestServerTick = Long.MIN_VALUE;
      this.remoteRate = 1.0;
   }

   private final void resetLocalState(int processedSequence) {
      this.predictions.clear();
      this.localProcessedSequence = processedSequence;
      this.localHasCorrespondence = false;
      this.localPosePrevious = null;
      this.localPoseCurrent = null;
      this.correctionPrevious = Vec3.ZERO;
      this.correctionCurrent = Vec3.ZERO;
      this.correctionTarget = Vec3.ZERO;
      this.yawCorrectionPrevious = 0.0F;
      this.yawCorrectionCurrent = 0.0F;
      this.yawCorrectionTarget = 0.0F;
      this.hardResetThisTick = false;
   }

   // $VF: synthetic method
   static void resetLocalState$default(VehicleChassisPresentationTimeline var0, int var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = 0;
      }

      var0.resetLocalState(var1);
   }

   public final boolean beginLocal(@NotNull Vec3 predictedAnchor, float predictedYaw) {
      Intrinsics.checkNotNullParameter(predictedAnchor, "predictedAnchor");
      if (this.clientOwner == VehicleChassisPresentationTimeline.ClientOwner.LOCAL) {
         return false;
      } else {
         VehicleChassisPresentation continuitySample = this.clientOwner == VehicleChassisPresentationTimeline.ClientOwner.REMOTE
            ? this.resolveRemote(0.0F)
            : null;
         this.clientOwner = VehicleChassisPresentationTimeline.ClientOwner.LOCAL;
         this.resetRemoteClock();
         VehiclePoseSnapshot var10001 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
         this.resetLocalState(var10001 != null ? var10001.getSequence() : 0);
         if (continuitySample != null && this.finite(predictedAnchor) && !Float.isInfinite(predictedYaw) && !Float.isNaN(predictedYaw)) {
            this.localPosePrevious = continuitySample.getPose();
            this.localPoseCurrent = continuitySample.getPose();
            Vec3 horizontal = new Vec3(continuitySample.getAnchor().x - predictedAnchor.x, 0.0, continuitySample.getAnchor().z - predictedAnchor.z);
            double composedY = continuitySample.getResolvedWorldY() - predictedAnchor.y;
            float yaw = Mth.wrapDegrees(continuitySample.getChassisYawDegrees() - predictedYaw);
            if (horizontal.horizontalDistance() <= 1.5 && Math.abs(composedY) <= 1.5 && Math.abs(yaw) <= 30.0F) {
               Vec3 correction = new Vec3(horizontal.x, composedY, horizontal.z);
               this.correctionPrevious = correction;
               this.correctionCurrent = correction;
               this.correctionTarget = correction;
               this.yawCorrectionPrevious = yaw;
               this.yawCorrectionCurrent = yaw;
               this.yawCorrectionTarget = yaw;
            }
         }

         return true;
      }
   }

   public final boolean beginRemote(int clientTick) {
      if (this.clientOwner == VehicleChassisPresentationTimeline.ClientOwner.REMOTE) {
         return false;
      } else {
         this.clientOwner = VehicleChassisPresentationTimeline.ClientOwner.REMOTE;
         VehiclePoseSnapshot var10001 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
         this.resetLocalState(var10001 != null ? var10001.getSequence() : 0);
         this.resetRemoteClock();
         this.remoteLastClientTick = clientTick;
         VehiclePoseSnapshot newest = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
         boolean retainedTailNeedsRecovery = !this.remoteBaselinePending && this.retainedTailRequiresRecovery();
         if (newest != null && !retainedTailNeedsRecovery) {
            this.remoteRecoveryPending = false;
            this.remoteCursor = newest.getServerTick() - 2.0;
            this.remoteBaselinePending = false;
            this.remoteLastNewestServerTick = newest.getServerTick();
         } else if (retainedTailNeedsRecovery) {
            this.remoteRecoveryPending = true;
         }

         return true;
      }
   }

   public final boolean suspendClientOwnership() {
      if (this.clientOwner == VehicleChassisPresentationTimeline.ClientOwner.NONE) {
         return false;
      } else {
         this.clientOwner = VehicleChassisPresentationTimeline.ClientOwner.NONE;
         this.resetRemoteClock();
         VehiclePoseSnapshot var10001 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
         this.resetLocalState(var10001 != null ? var10001.getSequence() : 0);
         return true;
      }
   }

   public final void offer(@NotNull VehiclePoseSnapshot snapshot, boolean discontinuity) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      this.offerSample(snapshot, discontinuity, null);
   }

   // $VF: synthetic method
   public static void offer$default(VehicleChassisPresentationTimeline var0, VehiclePoseSnapshot var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.offer(var1, var2);
   }

   public final void offerFlight(@NotNull VehiclePoseSnapshot snapshot, double blocksPerTick, boolean discontinuity) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      this.offerSample(snapshot, discontinuity, blocksPerTick);
   }

   // $VF: synthetic method
   public static void offerFlight$default(VehicleChassisPresentationTimeline var0, VehiclePoseSnapshot var1, double var2, boolean var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var4 = false;
      }

      var0.offerFlight(var1, var2, var4);
   }

   private final boolean spatialDiscontinuity(VehiclePoseSnapshot previous, VehiclePoseSnapshot current) {
      boolean var10000;
      if (this.flightBlocksPerTick != null) {
         double it = this.flightBlocksPerTick.doubleValue();
         int $i$a$_let_VehicleChassisPresentationTimeline$spatialDiscontinuity$1 = 0;
         var10000 = StampedFlightPresentation.INSTANCE.isSpatialDiscontinuity(previous, current, it);
      } else {
         var10000 = Companion.isSpatialDiscontinuity(previous, current);
      }

      return var10000;
   }

   private final boolean acceptedFlightStep(VehiclePoseSnapshot previous, VehiclePoseSnapshot current) {
      return this.flightBlocksPerTick != null && StampedFlightPresentation.INSTANCE.canInterpolate(previous, current);
   }

   private final void offerSample(VehiclePoseSnapshot snapshot, boolean discontinuity, Double blocksPerTick) {
      Vec3 var10000 = snapshot.getAnchor();
      if (var10000 != null) {
         Vec3 anchor = var10000;
         if (this.finite(anchor)) {
            float previous = snapshot.getChassisYawDegrees();
            if (!Float.isInfinite(previous) && !Float.isNaN(previous)) {
               VehiclePoseSnapshot previousx = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
               if (previousx != null && !snapshot.isNewerThan(previousx)) {
                  return;
               }

               this.flightBlocksPerTick = blocksPerTick;
               long var16;
               if (previousx != null) {
                  int $i$a$_let_VehicleChassisPresentationTimeline$offerSample$tickGap$1 = 0;
                  var16 = snapshot.getServerTick() - previousx.getServerTick();
               } else {
                  var16 = 0L;
               }

               long tickGap = var16;
               int var17;
               if (previousx != null) {
                  int $i$a$_let_VehicleChassisPresentationTimeline$offerSample$sequenceStep$1 = 0;
                  var17 = snapshot.getSequence() - previousx.getSequence();
               } else {
                  var17 = 0;
               }

               int sequenceStep = var17;
               boolean spatialReset = previousx != null && this.spatialDiscontinuity(previousx, snapshot);
               boolean safeChangedOnlyIdleGap = previousx != null && tickGap > 1L && sequenceStep == 1 && !spatialReset && !discontinuity;
               if (safeChangedOnlyIdleGap) {
                  long heldTick = snapshot.getServerTick() - 1L;
                  if (heldTick > previousx.getServerTick()) {
                     this.samples.add((previousx).copy(previousx.getSequence(), heldTick, previousx.getChassisYawDegrees(), previousx.getBasePitchDegrees(), previousx.getBaseRollDegrees(), previousx.getPitchDegrees(), previousx.getRollDegrees(), previousx.getGroundBias(), previousx.getCollisionStepOffset(), previousx.getCollisionStepVelocity(), previousx.getAnchor()));
                     this.remoteSoftRebasePending = true;
                  }
               }

               this.samples.add(snapshot);

               while (this.samples.size() > 16) {
                  this.samples.remove(0);
               }

               boolean unknownGap = previousx != null && (tickGap <= 0L || sequenceStep != 1 && !this.acceptedFlightStep(previousx, snapshot));
               if (previousx == null) {
                  this.remoteBaselinePending = true;
               }

               if (discontinuity || unknownGap || spatialReset) {
                  this.remoteRecoveryPending = true;
               }

               if (discontinuity) {
                  this.remoteBaselinePending = false;
               }

               return;
            }
         }
      }
   }

   public final void advanceRemote(int clientTick) {
      VehiclePoseSnapshot var10000 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
      if (var10000 != null) {
         VehiclePoseSnapshot newest = var10000;
         double previousRate = this.remoteRate;
         this.remoteRate = 1.0;
         if (!this.remoteRecoveryPending && !Double.isNaN(this.remoteCursor)) {
            if (this.remoteWarming) {
               this.remoteLastClientTick = clientTick;
               this.remoteLastNewestServerTick = newest.getServerTick();
               if (newest.getServerTick() - this.remoteCursor >= 2.0) {
                  this.remoteWarming = false;
               }
            } else {
               double delayedCursor = newest.getServerTick() - 2.0;
               if (this.remoteSoftRebasePending) {
                  this.remoteCursor = Math.max(this.remoteCursor, delayedCursor);
                  this.remoteSoftRebasePending = false;
                  this.remoteRebuffering = false;
                  this.remoteRebufferWaitTicks = 0;
                  this.remoteLastClientTick = clientTick;
                  this.remoteLastNewestServerTick = newest.getServerTick();
               } else {
                  boolean newestAdvanced = newest.getServerTick() > this.remoteLastNewestServerTick;
                  this.remoteLastNewestServerTick = Math.max(this.remoteLastNewestServerTick, newest.getServerTick());
                  if (newestAdvanced && this.remoteCursor >= delayedCursor && !this.remoteRebuffering) {
                     this.remoteRebuffering = true;
                     this.remoteRebufferWaitTicks = 0;
                     if (this.remoteCursor == delayedCursor) {
                        this.remoteCursor = RangesKt.coerceAtMost(this.remoteCursor + 1.0, newest.getServerTick());
                        this.remoteLastClientTick = clientTick;
                        return;
                     }
                  }

                  if (this.remoteRebuffering) {
                     this.remoteLastClientTick = clientTick;
                     if (!(delayedCursor < this.remoteCursor)) {
                        this.remoteRebuffering = false;
                        this.remoteRebufferWaitTicks = 0;
                        return;
                     }

                     this.remoteRebufferWaitTicks++;
                     if (this.remoteRebufferWaitTicks <= 2) {
                        return;
                     }

                     this.remoteRebuffering = false;
                     this.remoteRebufferWaitTicks = 0;
                  }

                  int elapsed = RangesKt.coerceIn(clientTick - this.remoteLastClientTick, 0, 4);
                  this.remoteLastClientTick = clientTick;
                  this.remoteCursor = RangesKt.coerceAtMost(this.remoteCursor + elapsed * previousRate, newest.getServerTick());
                  if (this.samples.size() >= 16) {
                     this.remoteCursor = Math.max(this.remoteCursor, (double)((VehiclePoseSnapshot)CollectionsKt.first(this.samples)).getServerTick());
                  }

                  this.remoteRate = this.catchUpRate(delayedCursor - this.remoteCursor);
               }
            }
         } else {
            boolean immediateBaseline = this.remoteRecoveryPending && !this.remoteBaselinePending;
            this.remoteCursor = immediateBaseline ? newest.getServerTick() : newest.getServerTick() - 2.0;
            this.remoteWarming = immediateBaseline;
            this.remoteRecoveryPending = false;
            this.remoteBaselinePending = false;
            this.remoteLastClientTick = clientTick;
            this.remoteLastNewestServerTick = newest.getServerTick();
         }
      }
   }

   private final double catchUpRate(double backlogTicks) {
      return backlogTicks > 0.5 ? 1.0 + Math.min(0.5, (backlogTicks - 0.5) * 0.25) : 1.0;
   }

   @Nullable
   public final VehicleChassisPresentation resolveRemote(float partialTicks) {
      if (this.samples.isEmpty()) {
         return null;
      } else {
         double newestBoundary = ((VehiclePoseSnapshot)CollectionsKt.last(this.samples)).getServerTick() + 0.0;
         double target = Double.isNaN(this.remoteCursor)
            ? ((VehiclePoseSnapshot)CollectionsKt.last(this.samples)).getServerTick() - 2.0
            : (
               !this.remoteWarming && !this.remoteRebuffering
                  ? RangesKt.coerceAtMost(this.remoteCursor + RangesKt.coerceIn(partialTicks, 0.0F, 1.0F) * this.remoteRate, newestBoundary)
                  : this.remoteCursor
            );
         VehiclePoseSnapshot first = (VehiclePoseSnapshot)CollectionsKt.first(this.samples);
         if (target <= first.getServerTick()) {
            return this.complete(first, target, 0.0F, first, first, VehicleChassisPresentation.Mode.REMOTE_BASELINE);
         } else {
            int index = 1;

            for (int var8 = this.samples.size(); index < var8; index++) {
               Object var10000 = this.samples.get(index - 1);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               VehiclePoseSnapshot lower = (VehiclePoseSnapshot)var10000;
               var10000 = this.samples.get(index);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               VehiclePoseSnapshot upper = (VehiclePoseSnapshot)var10000;
               if (!(target > upper.getServerTick())) {
                  long gap = upper.getServerTick() - lower.getServerTick();
                  if (gap > 0L && gap <= 3L) {
                     float alpha = RangesKt.coerceIn((float)((target - lower.getServerTick()) / gap), 0.0F, 1.0F);
                     VehiclePoseSnapshot pose = VehiclePoseSnapshot.Companion.interpolate(lower, upper, alpha);
                     return this.complete(pose, target, alpha, lower, upper, VehicleChassisPresentation.Mode.REMOTE_INTERPOLATED);
                  }

                  return this.complete(upper, target, 1.0F, upper, upper, VehicleChassisPresentation.Mode.REMOTE_BASELINE);
               }
            }

            VehiclePoseSnapshot newest = (VehiclePoseSnapshot)CollectionsKt.last(this.samples);
            return this.complete(newest, target, 1.0F, newest, newest, VehicleChassisPresentation.Mode.REMOTE_HELD);
         }
      }
   }

   @Nullable
   public final VehicleChassisPresentation resolveAuthoritativeAt(double serverTick) {
      if (!Double.isInfinite(serverTick) && !Double.isNaN(serverTick) && !this.samples.isEmpty()) {
         VehiclePoseSnapshot first = (VehiclePoseSnapshot)CollectionsKt.first(this.samples);
         if (serverTick < first.getServerTick()) {
            return null;
         } else {
            int index = 1;

            for (int var5 = this.samples.size(); index < var5; index++) {
               Object var10000 = this.samples.get(index - 1);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               VehiclePoseSnapshot lower = (VehiclePoseSnapshot)var10000;
               var10000 = this.samples.get(index);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               VehiclePoseSnapshot upper = (VehiclePoseSnapshot)var10000;
               if (!(serverTick > upper.getServerTick())) {
                  long gap = upper.getServerTick() - lower.getServerTick();
                  if (gap <= 0L) {
                     return null;
                  }

                  boolean syntheticHeldBridge = lower.getSequence() == upper.getSequence() && lower.hasSameChassisSample(upper);
                  boolean ordinarySequenceStep = upper.getSequence() - lower.getSequence() == 1 || this.acceptedFlightStep(lower, upper);
                  if (!syntheticHeldBridge && !ordinarySequenceStep) {
                     return serverTick == upper.getServerTick()
                        ? this.complete(upper, serverTick, 1.0F, upper, upper, VehicleChassisPresentation.Mode.REMOTE_BASELINE)
                        : null;
                  }

                  if (gap > 3L) {
                     return syntheticHeldBridge ? this.complete(lower, serverTick, 0.0F, lower, upper, VehicleChassisPresentation.Mode.REMOTE_HELD) : null;
                  }

                  float alpha = RangesKt.coerceIn((float)((serverTick - lower.getServerTick()) / gap), 0.0F, 1.0F);
                  VehiclePoseSnapshot pose = VehiclePoseSnapshot.Companion.interpolate(lower, upper, alpha);
                  return this.complete(pose, serverTick, alpha, lower, upper, VehicleChassisPresentation.Mode.REMOTE_INTERPOLATED);
               }
            }

            VehiclePoseSnapshot newest = (VehiclePoseSnapshot)CollectionsKt.last(this.samples);
            return this.complete(newest, serverTick, 1.0F, newest, newest, VehicleChassisPresentation.Mode.REMOTE_HELD);
         }
      } else {
         return null;
      }
   }

   @Nullable
   public final VehicleChassisPresentation resolveOwned(float partialTicks, @NotNull Vec3 predictedAnchor, float predictedYaw) {
      Intrinsics.checkNotNullParameter(predictedAnchor, "predictedAnchor");

      return switch (this.clientOwner) {
         case LOCAL -> this.resolveLocal(partialTicks, predictedAnchor, predictedYaw);
         case REMOTE -> this.resolveRemote(partialTicks);
         case NONE -> null;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final void recordLocalPrediction(long serverTick, @NotNull Vec3 anchor, float yaw) {
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      if (this.finite(anchor) && !Float.isInfinite(yaw) && !Float.isNaN(yaw)) {
         CollectionsKt.removeAll(this.predictions, _a0 -> VehicleChassisPresentationTimeline.recordLocalPrediction$lambda$3(serverTick, _a0));
         this.predictions.add(new VehicleChassisPresentationTimeline.Prediction(serverTick, anchor, yaw));

         while (this.predictions.size() > 64) {
            this.predictions.remove(0);
         }
      }
   }

   public final void advanceLocal() {
      this.hardResetThisTick = false;
      VehiclePoseSnapshot incoming = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
      if (incoming != null && incoming.getSequence() != this.localProcessedSequence) {
         this.localProcessedSequence = incoming.getSequence();
         Iterable $this$firstOrNull$iv = this.predictions;
         int $i$f$firstOrNull = 0;
         Iterator composedYError = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (composedYError.hasNext()) {
               Object element$iv = composedYError.next();
               VehicleChassisPresentationTimeline.Prediction it = (VehicleChassisPresentationTimeline.Prediction)element$iv;
               int $i$a$_firstOrNull_VehicleChassisPresentationTimeline$advanceLocal$predicted$1 = 0;
               if (it.getServerTick() != incoming.getServerTick()) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         VehicleChassisPresentationTimeline.Prediction predicted = (VehicleChassisPresentationTimeline.Prediction)var10000;
         if (predicted == null) {
            this.localHasCorrespondence = false;
            VehiclePoseSnapshot var14 = this.localPoseCurrent;
            if (this.localPoseCurrent == null) {
               var14 = incoming;
            }

            this.localPosePrevious = var14;
            this.localPoseCurrent = incoming;
            this.correctionTarget = Vec3.ZERO;
            this.yawCorrectionTarget = 0.0F;
            this.advanceCorrection();
         } else if (!this.localHasCorrespondence) {
            this.localHasCorrespondence = true;
            this.localPosePrevious = incoming;
            this.localPoseCurrent = incoming;
            this.correctionPrevious = this.correctionCurrent;
            this.yawCorrectionPrevious = this.yawCorrectionCurrent;
         } else {
            var10000 = incoming.getAnchor();
            if (var10000 != null) {
               Vec3 anchor = (Vec3)var10000;
               Vec3 horizontalError = new Vec3(anchor.x - predicted.getAnchor().x, 0.0, anchor.z - predicted.getAnchor().z);
               double composedYErrorx = anchor.y + incoming.getVerticalOffset() - predicted.getAnchor().y;
               float yawError = Mth.wrapDegrees(incoming.getChassisYawDegrees() - predicted.getYaw());
               this.correctionTarget = new Vec3(
                  horizontalError.horizontalDistance() <= 0.03125 ? 0.0 : horizontalError.x,
                  Math.abs(composedYErrorx) <= 0.03125 ? 0.0 : composedYErrorx,
                  horizontalError.horizontalDistance() <= 0.03125 ? 0.0 : horizontalError.z
               );
               this.yawCorrectionTarget = Math.abs(yawError) <= 1.0F ? 0.0F : yawError;
               VehiclePoseSnapshot var10001 = this.localPoseCurrent;
               if (this.localPoseCurrent == null) {
                  var10001 = incoming;
               }

               this.localPosePrevious = var10001;
               this.localPoseCurrent = incoming;
               if (!(horizontalError.horizontalDistance() > 1.5) && !(Math.abs(composedYErrorx) > 1.5) && !(Math.abs(yawError) > 30.0F)) {
                  this.advanceCorrection();
               } else {
                  this.correctionPrevious = this.correctionTarget;
                  this.correctionCurrent = this.correctionTarget;
                  this.yawCorrectionPrevious = this.yawCorrectionTarget;
                  this.yawCorrectionCurrent = this.yawCorrectionTarget;
                  this.hardResetThisTick = true;
               }
            }
         }
      } else {
         this.localPosePrevious = this.localPoseCurrent;
         this.advanceCorrection();
      }
   }

   @Nullable
   public final VehicleChassisPresentation resolveLocal(float partialTicks, @NotNull Vec3 predictedAnchor, float predictedYaw) {
      Intrinsics.checkNotNullParameter(predictedAnchor, "predictedAnchor");
      VehiclePoseSnapshot var10000 = this.localPoseCurrent;
      if (this.localPoseCurrent == null) {
         var10000 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
         if (var10000 == null) {
            return null;
         }
      }

      VehiclePoseSnapshot current = var10000;
      var10000 = this.localPosePrevious;
      if (this.localPosePrevious == null) {
         var10000 = current;
      }

      VehiclePoseSnapshot previous = var10000;
      float alpha = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F);
      VehiclePoseSnapshot pose = previous == current ? current : VehiclePoseSnapshot.Companion.interpolate(previous, current, alpha);
      Vec3 correction = new Vec3(
         Mth.lerp(alpha, this.correctionPrevious.x, this.correctionCurrent.x),
         Mth.lerp(alpha, this.correctionPrevious.y, this.correctionCurrent.y),
         Mth.lerp(alpha, this.correctionPrevious.z, this.correctionCurrent.z)
      );
      float yawCorrection = Mth.lerp(alpha, this.yawCorrectionPrevious, this.yawCorrectionCurrent);
      double composedWorldY = predictedAnchor.y + correction.y;
      Vec3 resolvedAnchor = new Vec3(predictedAnchor.x + correction.x, composedWorldY - pose.getVerticalOffset(), predictedAnchor.z + correction.z);
      float resolvedYaw = predictedYaw + yawCorrection;
      VehiclePoseSnapshot resolvedPose = (pose).copy(pose.getSequence(), pose.getServerTick(), resolvedYaw, pose.getBasePitchDegrees(), pose.getBaseRollDegrees(), pose.getPitchDegrees(), pose.getRollDegrees(), pose.getGroundBias(), pose.getCollisionStepOffset(), pose.getCollisionStepVelocity(), resolvedAnchor);
      return new VehicleChassisPresentation(
         resolvedPose,
         resolvedAnchor,
         resolvedYaw,
         (double)pose.getServerTick() + alpha,
         alpha,
         previous.getSequence(),
         current.getSequence(),
         this.samples.size(),
         this.hardResetThisTick
            ? VehicleChassisPresentation.Mode.DISCONTINUITY
            : (
               !(correction.lengthSqr() > 1.0E-12) && !(Math.abs(yawCorrection) > 1.0E-5F)
                  ? VehicleChassisPresentation.Mode.LOCAL_PREDICTED
                  : VehicleChassisPresentation.Mode.LOCAL_RECONCILED
            ),
         correction.horizontalDistance(),
         correction.y,
         yawCorrection
      );
   }

   private final void advanceCorrection() {
      this.correctionPrevious = this.correctionCurrent;
      this.yawCorrectionPrevious = this.yawCorrectionCurrent;
      Vec3 remaining = this.correctionTarget.subtract(this.correctionCurrent);
      Vec3 horizontal = new Vec3(remaining.x * 0.25, 0.0, remaining.z * 0.25);
      if (horizontal.horizontalDistance() > 0.1) {
         horizontal = horizontal.normalize().scale(0.1);
      }

      double vertical = RangesKt.coerceIn(remaining.y * 0.25, -0.055, 0.055);
      this.correctionCurrent = this.correctionCurrent.add(horizontal.x, vertical, horizontal.z);
      float yawStep = RangesKt.coerceIn(Mth.wrapDegrees(this.yawCorrectionTarget - this.yawCorrectionCurrent) * 0.25F, -2.0F, 2.0F);
      this.yawCorrectionCurrent += yawStep;
   }

   private final boolean retainedTailRequiresRecovery() {
      VehiclePoseSnapshot var10000 = (VehiclePoseSnapshot)CollectionsKt.lastOrNull(this.samples);
      if (var10000 == null) {
         return true;
      } else {
         int var19 = 0;
         VehiclePoseSnapshot newest = var10000;
         double target = newest.getServerTick() - 2.0;
         List $this$indexOfLast$iv = this.samples;
         int $i$f$indexOfLast = 0;
         ListIterator iterator$iv = $this$indexOfLast$iv.listIterator($this$indexOfLast$iv.size());

         while (true) {
            if (iterator$iv.hasPrevious()) {
               VehiclePoseSnapshot it = (VehiclePoseSnapshot)iterator$iv.previous();
               int $i$a$_indexOfLast_VehicleChassisPresentationTimeline$retainedTailRequiresRecovery$lowerIndex$1 = 0;
               if (!(it.getServerTick() <= target)) {
                  continue;
               }

               var19 = iterator$iv.nextIndex();
               break;
            }

            var19 = -1;
            break;
         }

         int lowerIndex = var19;
         if (lowerIndex < 0) {
            return true;
         } else {
            int index = lowerIndex + 1;
            $i$f$indexOfLast = CollectionsKt.getLastIndex(this.samples);
            if (index <= $i$f$indexOfLast) {
               while (true) {
                  var10000 = this.samples.get(index - 1);
                  Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                  VehiclePoseSnapshot lower = var10000;
                  var10000 = this.samples.get(index);
                  Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                  VehiclePoseSnapshot upper = var10000;
                  long gap = upper.getServerTick() - lower.getServerTick();
                  int sequenceStep = upper.getSequence() - lower.getSequence();
                  boolean syntheticHeldBridge = gap > 0L && sequenceStep == 0 && lower.hasSameChassisSample(upper);
                  boolean ordinaryAcceptedStep = (1L <= gap ? gap < 4L : false) && (sequenceStep == 1 || this.acceptedFlightStep(lower, upper));
                  if (!syntheticHeldBridge && !ordinaryAcceptedStep || this.spatialDiscontinuity(lower, upper)) {
                     return true;
                  }

                  if (index == $i$f$indexOfLast) {
                     break;
                  }

                  index++;
               }
            }

            return false;
         }
      }
   }

   private final VehicleChassisPresentation complete(
      VehiclePoseSnapshot pose, double target, float alpha, VehiclePoseSnapshot lower, VehiclePoseSnapshot upper, VehicleChassisPresentation.Mode mode
   ) {
      Vec3 var10000 = pose.getAnchor();
      if (var10000 == null) {
         var10000 = Vec3.ZERO;
      }

      Vec3 anchor = var10000;
      Intrinsics.checkNotNull(anchor);
      return new VehicleChassisPresentation(pose, anchor, pose.getChassisYawDegrees(), target, alpha, lower.getSequence(), upper.getSequence(), this.samples.size(), mode, 0.0, 0.0, 0.0F);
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

   private static final boolean recordLocalPrediction$lambda$3(long $serverTick, VehicleChassisPresentationTimeline.Prediction it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getServerTick() == $serverTick;
   }

      private static enum ClientOwner {
      NONE,
      LOCAL,
      REMOTE;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleChassisPresentationTimeline.ClientOwner> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleChassisPresentationTimeline.ClientOwner[] $values() {
         return new VehicleChassisPresentationTimeline.ClientOwner[]{NONE, LOCAL, REMOTE};
      }
   }

      public static final class Companion {
      private Companion() {
      }

      public final boolean isSpatialDiscontinuity(@NotNull VehiclePoseSnapshot previous, @NotNull VehiclePoseSnapshot current) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Vec3 var10000 = previous.getAnchor();
         if (var10000 == null) {
            return false;
         } else {
            Vec3 previousAnchor = var10000;
            var10000 = current.getAnchor();
            if (var10000 == null) {
               return false;
            } else {
               Vec3 currentAnchor = var10000;
               return Math.hypot(previousAnchor.x - currentAnchor.x, previousAnchor.z - currentAnchor.z) > 1.5
                  || Math.abs(currentAnchor.y + current.getVerticalOffset() - (previousAnchor.y + previous.getVerticalOffset())) > 1.5
                  || Math.abs(Mth.wrapDegrees(current.getChassisYawDegrees() - previous.getChassisYawDegrees())) > 30.0F;
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class Prediction {
      private final long serverTick;
      @NotNull
      private final Vec3 anchor;
      private final float yaw;

      public Prediction(long serverTick, @NotNull Vec3 anchor, float yaw) {
         super();
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         this.serverTick = serverTick;
         this.anchor = anchor;
         this.yaw = yaw;
      }

      public final long getServerTick() {
         return this.serverTick;
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.anchor;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final long component1() {
         return this.serverTick;
      }

      @NotNull
      public final Vec3 component2() {
         return this.anchor;
      }

      public final float component3() {
         return this.yaw;
      }

      @NotNull
      public final VehicleChassisPresentationTimeline.Prediction copy(long serverTick, @NotNull Vec3 anchor, float yaw) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new VehicleChassisPresentationTimeline.Prediction(serverTick, anchor, yaw);
      }

      // $VF: synthetic method
      public static VehicleChassisPresentationTimeline.Prediction copy$default(
         VehicleChassisPresentationTimeline.Prediction var0, long var1, Vec3 var3, float var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.serverTick;
         }

         if ((var5 & 2) != 0) {
            var3 = var0.anchor;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.yaw;
         }

         return var0.copy(var1, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Prediction(serverTick=" + this.serverTick + ", anchor=" + this.anchor + ", yaw=" + this.yaw + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.serverTick);
         result = result * 31 + this.anchor.hashCode();
         return result * 31 + Float.hashCode(this.yaw);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleChassisPresentationTimeline.Prediction var2)) {
            return false;
         } else if (this.serverTick != var2.serverTick) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.anchor, var2.anchor) ? false : Float.compare(this.yaw, var2.yaw) == 0;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleChassisPresentationTimeline.ClientOwner.values().length];

         try {
            var0[VehicleChassisPresentationTimeline.ClientOwner.LOCAL.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleChassisPresentationTimeline.ClientOwner.REMOTE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleChassisPresentationTimeline.ClientOwner.NONE.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
