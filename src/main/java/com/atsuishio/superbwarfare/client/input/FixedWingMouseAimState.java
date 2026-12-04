package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class FixedWingMouseAimState {
   @NotNull
   private static final FixedWingMouseAimState.Companion Companion = new FixedWingMouseAimState.Companion(null);
   private long frame = Long.MIN_VALUE;
   private long nanos;
   private double mouseX;
   private double mouseY;
   @Nullable
   private FixedWingMouseAimMath.Basis basis;
   @Nullable
   private FixedWingMouseAimMath.Basis body;
   @Nullable
   private FixedWingMouseAimMath.Basis director;
   private long directorInputNanos;
   @Nullable
   private FixedWingPilotIntent target;
   @Nullable
   private FixedWingPilotIntent presented;
   private boolean centering;
   @Nullable
   private FixedWingPilotIntent gestureStart;
   @Nullable
   private FixedWingPilotIntent gestureTarget;
   @Nullable
   private FixedWingPilotIntent gestureVertical;
   private long qualificationFrame = Long.MIN_VALUE;
   private double deliberateDown;
   private double deliberateUp;
   private boolean lowerTurnRequested;
   private long mouseGestureFrame = Long.MIN_VALUE;
   private long lastMouseGestureNanos;
   @Deprecated
   public static final double DELIBERATE_DOWN = 0.25;
   @Deprecated
   public static final double LOWER_ACQUIRE = 0.6;
   @Deprecated
   public static final double LOWER_CLEAR = 0.35;
   @Deprecated
   public static final double CAPTURE_ALIGNMENT = 0.9998476951563913;
   @Deprecated
   public static final long CAPTURE_IDLE_NANOS = 100000000L;

   public final boolean consumedMouseGesture(long frameId) {
      return this.mouseGestureFrame == frameId;
   }

   public final void constrainTargets(@NotNull Function1<? super FixedWingPilotIntent, FixedWingPilotIntent> constrain) {
      Intrinsics.checkNotNullParameter(constrain, "constrain");
      this.target = this.target != null ? (FixedWingPilotIntent)constrain.invoke(this.target) : null;
      this.presented = this.presented != null ? (FixedWingPilotIntent)constrain.invoke(this.presented) : null;
   }

   @Nullable
   public final FixedWingPilotIntent sample(
      long frameId,
      long nowNanos,
      @NotNull FixedWingPilotIntent source,
      @NotNull FixedWingMouseAimMath.Basis currentBasis,
      double cursorX,
      double cursorY,
      double sensitivity,
      boolean inverted,
      boolean centeringPending,
      @NotNull Function1<? super FixedWingPilotIntent, FixedWingPilotIntent> constrain
   ) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(currentBasis, "currentBasis");
      Intrinsics.checkNotNullParameter(constrain, "constrain");
      return sampleInternal$default(
         this, frameId, nowNanos, source, currentBasis, null, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, null, 2048, null
      );
   }

   // $VF: synthetic method
   public static FixedWingPilotIntent sample$default(
      FixedWingMouseAimState var0,
      long var1,
      long var3,
      FixedWingPilotIntent var5,
      FixedWingMouseAimMath.Basis var6,
      double var7,
      double var9,
      double var11,
      boolean var13,
      boolean var14,
      Function1 var15,
      int var16,
      Object var17
   ) {
      if ((var16 & 512) != 0) {
         var15 = _a0 -> FixedWingMouseAimState.sample$lambda$0((FixedWingPilotIntent)_a0);
      }

      return var0.sample(var1, var3, var5, var6, var7, var9, var11, var13, var14, var15);
   }

   @Nullable
   public final FixedWingPilotIntent sampleHeld(
      long frameId,
      long nowNanos,
      @NotNull FixedWingPilotIntent source,
      @NotNull FixedWingMouseAimMath.Basis currentBasis,
      @NotNull FixedWingMouseAimMath.Basis bodyBasis,
      double cursorX,
      double cursorY,
      double sensitivity,
      boolean inverted,
      boolean centeringPending,
      @NotNull Function1<? super FixedWingPilotIntent, FixedWingPilotIntent> constrain
   ) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(currentBasis, "currentBasis");
      Intrinsics.checkNotNullParameter(bodyBasis, "bodyBasis");
      Intrinsics.checkNotNullParameter(constrain, "constrain");
      return sampleInternal$default(
         this, frameId, nowNanos, source, currentBasis, bodyBasis, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, null, 2048, null
      );
   }

   // $VF: synthetic method
   public static FixedWingPilotIntent sampleHeld$default(
      FixedWingMouseAimState var0,
      long var1,
      long var3,
      FixedWingPilotIntent var5,
      FixedWingMouseAimMath.Basis var6,
      FixedWingMouseAimMath.Basis var7,
      double var8,
      double var10,
      double var12,
      boolean var14,
      boolean var15,
      Function1 var16,
      int var17,
      Object var18
   ) {
      if ((var17 & 1024) != 0) {
         var16 = _a0 -> FixedWingMouseAimState.sampleHeld$lambda$1((FixedWingPilotIntent)_a0);
      }

      return var0.sampleHeld(var1, var3, var5, var6, var7, var8, var10, var12, var14, var15, var16);
   }

   @Nullable
   public final FixedWingPilotIntent sampleHelicopter(
      long frameId,
      long nowNanos,
      @NotNull FixedWingPilotIntent source,
      @NotNull FixedWingMouseAimMath.Basis currentBasis,
      @NotNull FixedWingMouseAimMath.Basis bodyBasis,
      double cursorX,
      double cursorY,
      double sensitivity,
      boolean inverted,
      boolean centeringPending,
      @NotNull Function1<? super FixedWingPilotIntent, FixedWingPilotIntent> constrain
   ) {
      Intrinsics.checkNotNullParameter(source, "source");
      Intrinsics.checkNotNullParameter(currentBasis, "currentBasis");
      Intrinsics.checkNotNullParameter(bodyBasis, "bodyBasis");
      Intrinsics.checkNotNullParameter(constrain, "constrain");
      return this.sampleInternal(frameId, nowNanos, source, currentBasis, null, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, bodyBasis);
   }

   private final FixedWingPilotIntent sampleInternal(
      long frameId,
      long nowNanos,
      FixedWingPilotIntent source,
      FixedWingMouseAimMath.Basis currentBasis,
      FixedWingMouseAimMath.Basis bodyBasis,
      double cursorX,
      double cursorY,
      double sensitivity,
      boolean inverted,
      boolean centeringPending,
      Function1<? super FixedWingPilotIntent, FixedWingPilotIntent> constrain,
      FixedWingMouseAimMath.Basis directorBody
   ) {
      if (Double.isInfinite(cursorX)
         || Double.isNaN(cursorX)
         || Double.isInfinite(cursorY)
         || Double.isNaN(cursorY)
         || !FixedWingMouseAimMath.INSTANCE.validBasis(currentBasis)) {
         this.reset();
         return null;
      } else if (bodyBasis != null && !FixedWingMouseAimMath.INSTANCE.validBasis(bodyBasis)) {
         this.reset();
         return null;
      } else if (directorBody != null && !FixedWingMouseAimMath.INSTANCE.validBasis(directorBody)) {
         this.reset();
         return null;
      } else if (this.frame == frameId) {
         return this.presented;
      } else {
         this.gestureStart = null;
         this.gestureTarget = null;
         this.gestureVertical = null;
         FixedWingMouseAimMath.Basis previousBasis = this.basis;
         double elapsed = (nowNanos - this.nanos) * 1.0E-9;
         boolean baseline = this.target == null
            || previousBasis == null
            || Double.isInfinite(elapsed)
            || Double.isNaN(elapsed)
            || elapsed < 0.0
            || centeringPending
            || this.centering
            || bodyBasis != null && (this.body == null || elapsed > 0.5)
            || directorBody != null && (this.director == null || elapsed > 0.5)
            || directorBody == null && this.director != null;
         FixedWingPilotIntent var10000 = this.target;
         if (this.target == null) {
            var10000 = source;
         }

         FixedWingPilotIntent raw = var10000;
         var10000 = this.presented;
         if (this.presented == null) {
            var10000 = source;
         }

         FixedWingPilotIntent smooth = var10000;
         if (baseline) {
            this.clearInversionRequest();
            raw = source;
            smooth = source;
            this.directorInputNanos = nowNanos;
         } else {
            if (bodyBasis != null && this.body != null) {
               FixedWingMouseAimMath var35 = FixedWingMouseAimMath.INSTANCE;
               FixedWingMouseAimMath.Basis var10002 = this.body;
               Intrinsics.checkNotNull(this.body);
               raw = var35.rebase(raw, var10002, bodyBasis);
               FixedWingMouseAimMath var36 = FixedWingMouseAimMath.INSTANCE;
               var10002 = this.body;
               Intrinsics.checkNotNull(this.body);
               smooth = var36.rebase(smooth, var10002, bodyBasis);
            }

            double dx = cursorX - this.mouseX;
            double dy = cursorY - this.mouseY;
            boolean userInput = (bodyBasis == null || source.getManualMask() == 0)
               && !Double.isInfinite(sensitivity)
               && !Double.isNaN(sensitivity)
               && sensitivity > 0.0
               && (dx != 0.0 || dy != 0.0);
            FixedWingMouseAimMath.Basis var37 = bodyBasis;
            if (bodyBasis == null) {
               var37 = currentBasis;
            }

            FixedWingMouseAimMath.Basis inputBasis = var37;
            if (bodyBasis != null && !userInput && source.getManualMask() == 0) {
               raw = FixedWingMouseAimMath.INSTANCE.relax(raw, bodyBasis, elapsed);
            }

            if (directorBody != null && !userInput && source.getManualMask() == 0) {
               long quietStart = Math.max(this.nanos, this.directorInputNanos + 150000000L);
               raw = FixedWingMouseAimMath.INSTANCE.relax(raw, directorBody, RangesKt.coerceAtLeast((nowNanos - quietStart) * 1.0E-9, 0.0), 1.5);
            }

            if (userInput) {
               this.gestureStart = raw;
               if (dy != 0.0) {
                  FixedWingPilotIntent var10001 = this.acceptedVerticalOnly(raw, inputBasis, dx, dy, sensitivity, inverted);
                  this.gestureVertical = var10001 != null ? (FixedWingPilotIntent)constrain.invoke(var10001) : null;
               }
            }

            FixedWingPilotIntent rotated = bodyBasis != null && source.getManualMask() != 0
               ? raw
               : (
                  directorBody != null && userInput
                     ? HelicopterDirectorSpring.INSTANCE.rotate(raw, inputBasis, directorBody, dx, dy, sensitivity, inverted)
                     : FixedWingMouseAimMath.INSTANCE.rotate(raw, inputBasis, dx, dy, sensitivity, inverted)
               );
            if (rotated != null) {
               raw = userInput ? (FixedWingPilotIntent)constrain.invoke(rotated) : rotated;
               if (userInput) {
                  this.gestureTarget = raw;
                  this.mouseGestureFrame = frameId;
                  this.lastMouseGestureNanos = nowNanos;
                  this.directorInputNanos = nowNanos;
               }
            }

            smooth = FixedWingMouseAimMath.INSTANCE
               .smooth(smooth, (raw).copy(raw.getDirectionX(), raw.getDirectionY(), raw.getDirectionZ(), source.getManualMask(), raw.getScreenRollInput(), raw.getFirstPerson(), raw.getInversionRequested()), elapsed);
         }

         if (bodyBasis != null && source.getManualMask() != 0) {
            this.clearInversionRequest();
         }

         this.frame = frameId;
         this.nanos = nowNanos;
         this.mouseX = cursorX;
         this.mouseY = cursorY;
         this.basis = currentBasis;
         this.body = bodyBasis;
         this.director = directorBody;
         this.target = (raw).copy(raw.getDirectionX(), raw.getDirectionY(), raw.getDirectionZ(), source.getManualMask(), raw.getScreenRollInput(), raw.getFirstPerson(), raw.getInversionRequested());
         this.presented = (smooth).copy(smooth.getDirectionX(), smooth.getDirectionY(), smooth.getDirectionZ(), source.getManualMask(), smooth.getScreenRollInput(), smooth.getFirstPerson(), smooth.getInversionRequested());
         this.centering = centeringPending;
         return this.presented;
      }
   }

   // $VF: synthetic method
   static FixedWingPilotIntent sampleInternal$default(
      FixedWingMouseAimState var0,
      long var1,
      long var3,
      FixedWingPilotIntent var5,
      FixedWingMouseAimMath.Basis var6,
      FixedWingMouseAimMath.Basis var7,
      double var8,
      double var10,
      double var12,
      boolean var14,
      boolean var15,
      Function1 var16,
      FixedWingMouseAimMath.Basis var17,
      int var18,
      Object var19
   ) {
      if ((var18 & 2048) != 0) {
         var17 = null;
      }

      return var0.sampleInternal(var1, var3, var5, var6, var7, var8, var10, var12, var14, var15, var16, var17);
   }

   public final boolean inversionRequested(@NotNull Matrix4fc modelView, @NotNull Matrix4fc projection, double noseX, double noseY, double noseZ) {
      Intrinsics.checkNotNullParameter(modelView, "modelView");
      Intrinsics.checkNotNullParameter(projection, "projection");
      if (this.qualificationFrame == this.frame) {
         return this.lowerTurnRequested;
      } else {
         this.qualificationFrame = this.frame;
         if (this.presented == null) {
            return false;
         } else {
            FixedWingPilotIntent shown = this.presented;
            if (inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, shown) == null) {
               this.clearInversionRequest();
               return false;
            } else if (this.target == null) {
               FixedWingMouseAimState $this$inversionRequested_u24lambda_u242 = this;
               int $i$a$_run_FixedWingMouseAimState$inversionRequested$raw$1 = 0;
               $this$inversionRequested_u24lambda_u242.clearInversionRequest();
               return false;
            } else {
               FixedWingPilotIntent raw = this.target;
               double noseLength = Math.sqrt(noseX * noseX + noseY * noseY + noseZ * noseZ);
               if (!Double.isInfinite(noseLength) && !Double.isNaN(noseLength) && !(noseLength < 1.0E-8)) {
                  double alignment = (raw.getDirectionX() * noseX + raw.getDirectionY() * noseY + raw.getDirectionZ() * noseZ) / noseLength;
                  if (this.lowerTurnRequested && alignment >= 0.9998476951563913 && this.nanos - this.lastMouseGestureNanos >= 100000000L) {
                     this.clearInversionRequest();
                     return false;
                  } else {
                     Double var10000;
                     if (this.target != null) {
                        FixedWingPilotIntent p0 = this.target;
                        int $i$a$_let_FixedWingMouseAimState$inversionRequested$remainingDown$1 = 0;
                        var10000 = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, p0);
                     } else {
                        var10000 = null;
                     }

                     Double remainingDown = var10000;
                     if (remainingDown != null && (this.lowerTurnRequested || !(remainingDown <= 0.35))) {
                        if (this.gestureStart == null) {
                           return this.lowerTurnRequested;
                        } else {
                           FixedWingPilotIntent start = this.gestureStart;
                           if (this.gestureTarget != null) {
                              FixedWingPilotIntent p0 = this.gestureTarget;
                              int $i$a$_let_FixedWingMouseAimState$inversionRequested$targetDown$1 = 0;
                              var10000 = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, p0);
                           } else {
                              var10000 = null;
                           }

                           Double targetDown = var10000;
                           if (targetDown != null && (this.lowerTurnRequested || !(targetDown <= 0.35))) {
                              FixedWingPilotIntent vertical = this.gestureVertical;
                              if (vertical == null) {
                                 if (!this.lowerTurnRequested) {
                                    this.deliberateDown = 0.0;
                                 }

                                 return this.lowerTurnRequested;
                              } else {
                                 Double before = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, start);
                                 Double after = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, vertical);
                                 if (before != null && after != null) {
                                    double acceptedDown = after - before;
                                    if (acceptedDown > 0.0) {
                                       this.deliberateUp = 0.0;
                                       this.deliberateDown = RangesKt.coerceAtMost(this.deliberateDown + acceptedDown, 0.25);
                                       if (this.deliberateDown >= 0.25 && targetDown > 0.6) {
                                          this.lowerTurnRequested = true;
                                       }
                                    } else if (this.lowerTurnRequested) {
                                       this.deliberateUp = RangesKt.coerceAtMost(this.deliberateUp - acceptedDown, 0.25);
                                       if (this.deliberateUp >= 0.25) {
                                          this.clearInversionRequest();
                                       }
                                    } else {
                                       this.deliberateDown = 0.0;
                                    }

                                    return this.lowerTurnRequested;
                                 } else {
                                    this.clearInversionRequest();
                                    return false;
                                 }
                              }
                           } else {
                              this.clearInversionRequest();
                              return false;
                           }
                        }
                     } else {
                        this.clearInversionRequest();
                        return false;
                     }
                  }
               } else {
                  this.clearInversionRequest();
                  return false;
               }
            }
         }
      }
   }

   public final void clearInversionRequest() {
      this.lowerTurnRequested = false;
      this.deliberateDown = 0.0;
      this.deliberateUp = 0.0;
      this.gestureStart = null;
      this.gestureTarget = null;
      this.gestureVertical = null;
   }

   private final FixedWingPilotIntent acceptedVerticalOnly(
      FixedWingPilotIntent start, FixedWingMouseAimMath.Basis basis, double dx, double dy, double sensitivity, boolean inverted
   ) {
      double pixels = Math.hypot(dx, dy);
      double pixelScale = Math.min(1.0, 256.0 / pixels);
      double yaw = Math.toRadians(-dx * pixelScale * sensitivity * 0.15);
      double pitch = Math.toRadians(-dy * pixelScale * sensitivity * 0.15) * (inverted ? -1.0 : 1.0);
      double angle = new Vector3d((Vector3dc)basis.getUp()).mul(yaw).fma(pitch, (Vector3dc)basis.getRight()).length();
      if (!Double.isInfinite(angle) && !Double.isNaN(angle) && angle != 0.0) {
         double angleScale = Math.min(1.0, (Math.PI / 2) / angle);
         return FixedWingMouseAimMath.INSTANCE.rotate(start, basis, 0.0, dy * pixelScale * angleScale, sensitivity, inverted);
      } else {
         return null;
      }
   }

   public final void reset() {
      this.mouseGestureFrame = Long.MIN_VALUE;
      this.lastMouseGestureNanos = 0L;
      this.frame = Long.MIN_VALUE;
      this.nanos = 0L;
      this.basis = null;
      this.body = null;
      this.director = null;
      this.directorInputNanos = 0L;
      this.target = null;
      this.presented = null;
      this.centering = false;
      this.qualificationFrame = Long.MIN_VALUE;
      this.clearInversionRequest();
   }

   private static final FixedWingPilotIntent sample$lambda$0(FixedWingPilotIntent it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final FixedWingPilotIntent sampleHeld$lambda$1(FixedWingPilotIntent it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final Double inversionRequested$down(
      FixedWingMouseAimState this$0, double $noseX, double $noseY, double $noseZ, Matrix4fc $modelView, Matrix4fc $projection, FixedWingPilotIntent intent
   ) {
      FixedWingMouseAimMath.Basis aircraft = this$0.body;
      if (aircraft != null) {
         Vector3d local = FixedWingMouseAimMath.INSTANCE.localDirection(intent, aircraft);
         return RangesKt.coerceIn(-local.y / Math.max(Math.abs(local.z), 1.0E-8) / Math.tan(Math.toRadians(35.0)), -1.0, 1.0);
      } else {
         Float local = FixedWingMouseAimMath.INSTANCE.screenVerticalError(intent, $noseX, $noseY, $noseZ, $modelView, $projection);
         return local != null ? (double)local.floatValue() : null;
      }
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
