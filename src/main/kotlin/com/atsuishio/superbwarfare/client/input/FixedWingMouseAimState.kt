package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Matrix4fc
import org.joml.Vector3d
import org.joml.Vector3dc

public class FixedWingMouseAimState {
   private final var frame: Long = java.lang.Long.MIN_VALUE
   private final var nanos: Long
   private final var mouseX: Double
   private final var mouseY: Double
   private final var basis: Basis?
   private final var body: Basis?
   private final var director: Basis?
   private final var directorInputNanos: Long
   private final var target: FixedWingPilotIntent?
   private final var presented: FixedWingPilotIntent?
   private final var centering: Boolean
   private final var gestureStart: FixedWingPilotIntent?
   private final var gestureTarget: FixedWingPilotIntent?
   private final var gestureVertical: FixedWingPilotIntent?
   private final var qualificationFrame: Long = java.lang.Long.MIN_VALUE
   private final var deliberateDown: Double
   private final var deliberateUp: Double
   private final var lowerTurnRequested: Boolean
   private final var mouseGestureFrame: Long = java.lang.Long.MIN_VALUE
   private final var lastMouseGestureNanos: Long

   public fun consumedMouseGesture(frameId: Long): Boolean {
      return this.mouseGestureFrame == frameId
   }

   public fun constrainTargets(constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent) {
      this.target = if (this.target != null) constrain.invoke(this.target) as FixedWingPilotIntent else null
      this.presented = if (this.presented != null) constrain.invoke(this.presented) as FixedWingPilotIntent else null
   }

   public fun sample(
      frameId: Long,
      nowNanos: Long,
      source: FixedWingPilotIntent,
      currentBasis: Basis,
      cursorX: Double,
      cursorY: Double,
      sensitivity: Double,
      inverted: Boolean,
      centeringPending: Boolean,
      constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent = FixedWingMouseAimState::sample$lambda$0
   ): FixedWingPilotIntent? {
      return sampleInternal$default(
         this, frameId, nowNanos, source, currentBasis, null, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, null, 2048, null
      )
   }

   public fun sampleHeld(
      frameId: Long,
      nowNanos: Long,
      source: FixedWingPilotIntent,
      currentBasis: Basis,
      bodyBasis: Basis,
      cursorX: Double,
      cursorY: Double,
      sensitivity: Double,
      inverted: Boolean,
      centeringPending: Boolean,
      constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent = FixedWingMouseAimState::sampleHeld$lambda$1
   ): FixedWingPilotIntent? {
      return sampleInternal$default(
         this, frameId, nowNanos, source, currentBasis, bodyBasis, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, null, 2048, null
      )
   }

   public fun sampleHelicopter(
      frameId: Long,
      nowNanos: Long,
      source: FixedWingPilotIntent,
      currentBasis: Basis,
      bodyBasis: Basis,
      cursorX: Double,
      cursorY: Double,
      sensitivity: Double,
      inverted: Boolean,
      centeringPending: Boolean,
      constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent
   ): FixedWingPilotIntent? {
      return this.sampleInternal(frameId, nowNanos, source, currentBasis, null, cursorX, cursorY, sensitivity, inverted, centeringPending, constrain, bodyBasis)
   }

   private fun sampleInternal(
      frameId: Long,
      nowNanos: Long,
      source: FixedWingPilotIntent,
      currentBasis: Basis,
      bodyBasis: Basis?,
      cursorX: Double,
      cursorY: Double,
      sensitivity: Double,
      inverted: Boolean,
      centeringPending: Boolean,
      constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent,
      directorBody: Basis? = null
   ): FixedWingPilotIntent? {
      if (java.lang.Double.isInfinite(cursorX)
         || java.lang.Double.isNaN(cursorX)
         || java.lang.Double.isInfinite(cursorY)
         || java.lang.Double.isNaN(cursorY)
         || !FixedWingMouseAimMath.INSTANCE.validBasis(currentBasis)) {
         this.reset()
         return null
      } else if (bodyBasis != null && !FixedWingMouseAimMath.INSTANCE.validBasis(bodyBasis)) {
         this.reset()
         return null
      } else if (directorBody != null && !FixedWingMouseAimMath.INSTANCE.validBasis(directorBody)) {
         this.reset()
         return null
      } else if (this.frame == frameId) {
         return this.presented
      } else {
         this.gestureStart = null
         this.gestureTarget = null
         this.gestureVertical = null
         val elapsed: Double = (nowNanos - this.nanos) * 1.0E-9
         val baseline: Boolean = this.target == null
            || this.basis == null
            || java.lang.Double.isInfinite((nowNanos - this.nanos).toDouble() * 1.0E-9)
            || java.lang.Double.isNaN(elapsed)
            || elapsed < 0.0
            || centeringPending
            || this.centering
            || bodyBasis != null && (this.body == null || elapsed > 0.5)
            || directorBody != null && (this.director == null || elapsed > 0.5)
            || directorBody == null && this.director != null
         var var10000: FixedWingPilotIntent = this.target
         if (this.target == null) {
            var10000 = source
         }

         var raw: FixedWingPilotIntent = var10000
         var10000 = this.presented
         if (this.presented == null) {
            var10000 = source
         }

         var smooth: FixedWingPilotIntent = var10000
         if (baseline) {
            this.clearInversionRequest()
            raw = source
            smooth = source
            this.directorInputNanos = nowNanos
         } else {
            if (bodyBasis != null && this.body != null) {
               val var35: FixedWingMouseAimMath = FixedWingMouseAimMath.INSTANCE
               var var10002: FixedWingMouseAimMath.Basis = this.body
               raw = var35.rebase(var10000, var10002, bodyBasis)
               val var36: FixedWingMouseAimMath = FixedWingMouseAimMath.INSTANCE
               var10002 = this.body
               smooth = var36.rebase(var10000, var10002, bodyBasis)
            }

            val dx: Double = cursorX - this.mouseX
            val dy: Double = cursorY - this.mouseY
            val userInput: Boolean = (bodyBasis == null || source.getManualMask() == 0)
               && !java.lang.Double.isInfinite(sensitivity)
               && !java.lang.Double.isNaN(sensitivity)
               && sensitivity > 0.0
               && (dx != 0.0 || dy != 0.0)
            var var37: FixedWingMouseAimMath.Basis = bodyBasis
            if (bodyBasis == null) {
               var37 = currentBasis
            }

            if (bodyBasis != null && !userInput && source.getManualMask() == 0) {
               raw = FixedWingMouseAimMath.INSTANCE.relax(raw, bodyBasis, elapsed)
            }

            if (directorBody != null && !userInput && source.getManualMask() == 0) {
               raw = FixedWingMouseAimMath.INSTANCE
                  .relax(
                     raw,
                     directorBody,
                     RangesKt.coerceAtLeast((double)(nowNanos - Math.max(this.nanos, this.directorInputNanos + 150000000L)) * 1.0E-9, 0.0),
                     1.5
                  )
            }

            if (userInput) {
               this.gestureStart = raw
               if (dy != 0.0) {
                  val var10001: FixedWingPilotIntent = this.acceptedVerticalOnly(raw, var37, dx, dy, sensitivity, inverted)
                  this.gestureVertical = if (var10001 != null) constrain.invoke(var10001) as FixedWingPilotIntent else null
               }
            }

            val var33: FixedWingPilotIntent = if (bodyBasis != null && source.getManualMask() != 0)
               raw
               else
               (
                  if (directorBody != null && userInput)
                     HelicopterDirectorSpring.INSTANCE.rotate(raw, var37, directorBody, dx, dy, sensitivity, inverted)
                     else
                     FixedWingMouseAimMath.INSTANCE.rotate(raw, var37, dx, dy, sensitivity, inverted)
               )
            if (var33 != null) {
               raw = if (userInput) constrain.invoke(var33) as FixedWingPilotIntent else var33
               if (userInput) {
                  this.gestureTarget = raw
                  this.mouseGestureFrame = frameId
                  this.lastMouseGestureNanos = nowNanos
                  this.directorInputNanos = nowNanos
               }
            }

            smooth = FixedWingMouseAimMath.INSTANCE
               .smooth(smooth, FixedWingPilotIntent.copy$default(raw, 0.0, 0.0, 0.0, source.getManualMask(), null, false, false, 119, null), elapsed)
         }

         if (bodyBasis != null && source.getManualMask() != 0) {
            this.clearInversionRequest()
         }

         this.frame = frameId
         this.nanos = nowNanos
         this.mouseX = cursorX
         this.mouseY = cursorY
         this.basis = currentBasis
         this.body = bodyBasis
         this.director = directorBody
         this.target = FixedWingPilotIntent.copy$default(raw, 0.0, 0.0, 0.0, source.getManualMask(), null, false, false, 119, null)
         this.presented = FixedWingPilotIntent.copy$default(smooth, 0.0, 0.0, 0.0, source.getManualMask(), null, false, false, 119, null)
         this.centering = centeringPending
         return this.presented
      }
   }

   public fun inversionRequested(modelView: Matrix4fc, projection: Matrix4fc, noseX: Double, noseY: Double, noseZ: Double): Boolean {
      if (this.qualificationFrame == this.frame) {
         return this.lowerTurnRequested
      } else {
         this.qualificationFrame = this.frame
         if (this.presented == null) {
            return false
         } else if (inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, this.presented) == null) {
            this.clearInversionRequest()
            return false
         } else if (this.target == null) {
            this.clearInversionRequest()
            return false
         } else {
            val raw: FixedWingPilotIntent = this.target
            val noseLength: Double = Math.sqrt(noseX * noseX + noseY * noseY + noseZ * noseZ)
            if (!java.lang.Double.isInfinite(noseLength) && !java.lang.Double.isNaN(noseLength) && !(noseLength < 1.0E-8)) {
               if (this.lowerTurnRequested
                  && (raw.getDirectionX() * noseX + raw.getDirectionY() * noseY + raw.getDirectionZ() * noseZ) / noseLength >= 0.9998476951563913
                  && this.nanos - this.lastMouseGestureNanos >= 100000000L) {
                  this.clearInversionRequest()
                  return false
               } else {
                  var var10000: java.lang.Double = if (this.target != null)
                     inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, this.target)
                     else
                     null
                  if (var10000 != null && (this.lowerTurnRequested || !(var10000 <= 0.35))) {
                     if (this.gestureStart == null) {
                        return this.lowerTurnRequested
                     } else {
                        var10000 = if (this.gestureTarget != null)
                           inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, this.gestureTarget)
                           else
                           null
                        if (var10000 != null && (this.lowerTurnRequested || !(var10000 <= 0.35))) {
                           val var24: FixedWingPilotIntent = this.gestureVertical
                           if (this.gestureVertical == null) {
                              if (!this.lowerTurnRequested) {
                                 this.deliberateDown = 0.0
                              }

                              return this.lowerTurnRequested
                           } else {
                              val var25: java.lang.Double = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, this.gestureStart)
                              val var26: java.lang.Double = inversionRequested$down(this, noseX, noseY, noseZ, modelView, projection, var24)
                              if (var25 != null && var26 != null) {
                                 val var27: Double = var26 - var25
                                 if (var27 > 0.0) {
                                    this.deliberateUp = 0.0
                                    this.deliberateDown = RangesKt.coerceAtMost(this.deliberateDown + var27, 0.25)
                                    if (this.deliberateDown >= 0.25 && var10000 > 0.6) {
                                       this.lowerTurnRequested = true
                                    }
                                 } else if (this.lowerTurnRequested) {
                                    this.deliberateUp = RangesKt.coerceAtMost(this.deliberateUp - var27, 0.25)
                                    if (this.deliberateUp >= 0.25) {
                                       this.clearInversionRequest()
                                    }
                                 } else {
                                    this.deliberateDown = 0.0
                                 }

                                 return this.lowerTurnRequested
                              } else {
                                 this.clearInversionRequest()
                                 return false
                              }
                           }
                        } else {
                           this.clearInversionRequest()
                           return false
                        }
                     }
                  } else {
                     this.clearInversionRequest()
                     return false
                  }
               }
            } else {
               this.clearInversionRequest()
               return false
            }
         }
      }
   }

   public fun clearInversionRequest() {
      this.lowerTurnRequested = false
      this.deliberateDown = 0.0
      this.deliberateUp = 0.0
      this.gestureStart = null
      this.gestureTarget = null
      this.gestureVertical = null
   }

   private fun acceptedVerticalOnly(start: FixedWingPilotIntent, basis: Basis, dx: Double, dy: Double, sensitivity: Double, inverted: Boolean): FixedWingPilotIntent? {
      val pixelScale: Double = Math.min(1.0, 256.0 / Math.hypot(dx, dy))
      val angle: Double = Vector3d(basis.getUp() as Vector3dc)
         .mul(Math.toRadians(-dx * pixelScale * sensitivity * 0.15))
         .fma(Math.toRadians(-dy * pixelScale * sensitivity * 0.15) * (if (inverted) -1.0 else 1.0), basis.getRight() as Vector3dc)
         .length()
      return if (!java.lang.Double.isInfinite(angle) && !java.lang.Double.isNaN(angle) && angle != 0.0)
         FixedWingMouseAimMath.INSTANCE.rotate(start, basis, 0.0, dy * pixelScale * Math.min(1.0, (Math.PI / 2) / angle), sensitivity, inverted)
         else
         null
   }

   public fun reset() {
      this.mouseGestureFrame = java.lang.Long.MIN_VALUE
      this.lastMouseGestureNanos = 0L
      this.frame = java.lang.Long.MIN_VALUE
      this.nanos = 0L
      this.basis = null
      this.body = null
      this.director = null
      this.directorInputNanos = 0L
      this.target = null
      this.presented = null
      this.centering = false
      this.qualificationFrame = java.lang.Long.MIN_VALUE
      this.clearInversionRequest()
   }

   @JvmStatic
   fun `sample$lambda$0`(it: FixedWingPilotIntent): FixedWingPilotIntent {
      return it
   }

   @JvmStatic
   fun `sampleHeld$lambda$1`(it: FixedWingPilotIntent): FixedWingPilotIntent {
      return it
   }

   @JvmStatic
   fun `inversionRequested$down`(
      `this$0`: FixedWingMouseAimState,
      `$noseX`: Double,
      `$noseY`: Double,
      `$noseZ`: Double,
      `$modelView`: Matrix4fc,
      `$projection`: Matrix4fc,
      intent: FixedWingPilotIntent
   ): java.lang.Double {
      if (`this$0`.body != null) {
         val var12: Vector3d = FixedWingMouseAimMath.INSTANCE.localDirection(intent, `this$0`.body)
         return RangesKt.coerceIn(-var12.y / Math.max(Math.abs(var12.z), 1.0E-8) / Math.tan(Math.toRadians(35.0)), -1.0, 1.0)
      } else {
         val local: java.lang.Float = FixedWingMouseAimMath.INSTANCE.screenVerticalError(intent, `$noseX`, `$noseY`, `$noseZ`, `$modelView`, `$projection`)
         return if (local != null) local.floatValue().toDouble() else null
      }
   }

   private companion object {
      public const val DELIBERATE_DOWN: Double
      public const val LOWER_ACQUIRE: Double
      public const val LOWER_CLEAR: Double
      public const val CAPTURE_ALIGNMENT: Double
      public const val CAPTURE_IDLE_NANOS: Long
   }
}
