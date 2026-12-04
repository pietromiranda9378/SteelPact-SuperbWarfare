package com.atsuishio.superbwarfare.client.overlay.weapon

import kotlin.math.MathKt

public class HelicopterWtHudLayout(width: Int, height: Int, guiScale: Double) {
   public final val width: Int
   public final val height: Int
   public final val guiScale: Double
   public final val centerX: Float
   public final val centerY: Float
   private final val h: Float
   public final val stroke: Float
   public final val textScale: Float
   public final val aimRingRadius: Float
   public final val hardpointHalfHeight: Float
   public final val hardpointHalfWidth: Float
   public final val hardpointHalfGap: Float
   public final val crosshairSquare: Float
   public final val crosshairGap: Float
   public final val crosshairLine: Float
   public final val crosshairLineInner: Float
   public final val crosshairLineOuter: Float
   public final val arrowHead: Float
   public final val ladderX: Float
   public final val ladderHalfHeight: Float
   public final val ladderLongTick: Float
   public final val ladderShortTick: Float
   public final val ladderCaret: Float
   public final val blockRight: Float
   public final val blockLine: Float
   public final val blockLeft: Float
   public final val tapeY: Float
   public final val tapePixelsPerDegree: Float
   public final val tapeHalfSpanDegrees: Double
   public final val tapeLongTick: Float
   public final val tapeShortTick: Float
   public final val sightGap: Float
   public final val sightArm: Float
   public final val sightOuterStart: Float
   public final val sightOuterEnd: Float
   public final val sightDiagonalStart: Float
   public final val sightDiagonalEnd: Float
   public final val boxHalfWidth: Float
   public final val boxTop: Float
   public final val boxHeight: Float
   public final val boxCorner: Float
   public final val boxMarkHalfWidth: Float
   public final val boxMarkHalfHeight: Float
   public final val frameHalfWidth: Float
   public final val frameTop: Float
   public final val frameBottom: Float

   init {
      this.width = width
      this.height = height
      this.guiScale = guiScale
      if (this.width <= 0 || this.height <= 0) {
         throw IllegalArgumentException(("HUD layout: screen size ${this.width}x${this.height}").toString())
      } else if (java.lang.Double.isInfinite(guiScale) || java.lang.Double.isNaN(guiScale) || !(guiScale > 0.0)) {
         throw IllegalArgumentException(("HUD layout: GUI scale $guiScale").toString())
      } else {
         this.centerX = this.width / 2.0F
         this.centerY = this.height / 2.0F
         this.h = this.height
         this.stroke = Math.max(0.0016F * this.h, (1.5 / this.guiScale).toFloat())
         this.textScale = Math.max(0.0165F * this.h / 8.0F, 0.5F)
         this.aimRingRadius = 0.02F * this.h
         this.hardpointHalfHeight = 0.04F * this.h / 2.0F
         this.hardpointHalfWidth = 0.02F * this.h / 2.0F
         this.hardpointHalfGap = 0.005F * this.h / 2.0F
         this.crosshairSquare = Math.max(0.004F * this.h, (3.0 / this.guiScale).toFloat())
         this.crosshairGap = this.crosshairSquare
         this.crosshairLine = 0.06F * this.h
         this.crosshairLineInner = this.crosshairSquare / 2.0F + this.crosshairGap
         this.crosshairLineOuter = this.crosshairLineInner + this.crosshairLine
         this.arrowHead = 0.014F * this.h
         this.ladderX = this.centerX + 0.3F * this.h
         this.ladderHalfHeight = 0.15F * this.h / 2.0F
         this.ladderLongTick = 0.024F * this.h
         this.ladderShortTick = 0.011F * this.h
         this.ladderCaret = 0.012F * this.h
         this.blockRight = this.width - 8.0F
         this.blockLine = 0.03F * this.h
         this.blockLeft = this.blockRight - 0.2F * this.h
         this.tapeY = 0.158F * this.h
         this.tapePixelsPerDegree = 0.0077F * this.h
         this.tapeHalfSpanDegrees = 13.5
         this.tapeLongTick = 0.016F * this.h
         this.tapeShortTick = 0.009F * this.h
         this.sightGap = 0.013F * this.h
         this.sightArm = 0.048F * this.h
         this.sightOuterStart = 0.128F * this.h
         this.sightOuterEnd = 0.232F * this.h
         this.sightDiagonalStart = 0.05F * this.h
         this.sightDiagonalEnd = 0.085F * this.h
         this.boxHalfWidth = 0.28F * this.h / 2.0F
         this.boxTop = 0.763F * this.h
         this.boxHeight = 0.137F * this.h
         this.boxCorner = 0.055F * this.h
         this.boxMarkHalfWidth = 0.045F * this.h / 2.0F
         this.boxMarkHalfHeight = 0.02F * this.h / 2.0F
         this.frameHalfWidth = Math.min(0.854F * this.h / 2.0F, this.width.toFloat() / 2.0F - 2.0F)
         this.frameTop = 0.06F * this.h
         this.frameBottom = 0.936F * this.h
      }
   }

   public fun arrow(forwardKmh: Double, rightKmh: Double, topSpeedKmh: Double): com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHudLayout.Arrow {
      if (java.lang.Double.isInfinite(forwardKmh)
         || java.lang.Double.isNaN(forwardKmh)
         || java.lang.Double.isInfinite(rightKmh)
         || java.lang.Double.isNaN(rightKmh)) {
         throw IllegalArgumentException(("HUD arrow: speed $forwardKmh, $rightKmh km/h").toString())
      } else if (java.lang.Double.isInfinite(topSpeedKmh) || java.lang.Double.isNaN(topSpeedKmh) || !(topSpeedKmh > 0.0)) {
         throw IllegalArgumentException(("HUD arrow: top speed $topSpeedKmh km/h").toString())
      } else {
         val speed: Double = Math.hypot(forwardKmh, rightKmh)
         if (speed < 1.0) {
            return HelicopterWtHudLayout.Arrow(false, 0.0F, 0.0F, 0.0F)
         } else {
            val length: Float = (float)(Math.min(1.0, speed / topSpeedKmh) * 0.12 * this.h)
            return HelicopterWtHudLayout.Arrow(true, (rightKmh / speed * length).toFloat(), (-forwardKmh / speed * length).toFloat(), length)
         }
      }
   }

   public fun ladderTickY(index: Int): Float {
      return this.centerY - this.ladderHalfHeight + 2.0F * this.ladderHalfHeight * index / 16
   }

   public fun ladderTickLong(index: Int): Boolean {
      return index % 4 == 0
   }

   public fun ladderCaretY(verticalSpeedMps: Double): Float {
      if (java.lang.Double.isInfinite(verticalSpeedMps) || java.lang.Double.isNaN(verticalSpeedMps)) {
         throw IllegalArgumentException(("HUD ladder: vertical speed $verticalSpeedMps m/s").toString())
      } else {
         return this.centerY - (float)(RangesKt.coerceIn(verticalSpeedMps / 20.0, -1.0, 1.0) * this.ladderHalfHeight)
      }
   }

   public fun blockLineY(index: Int, topInset: Int): Float {
      return Math.max(topInset.toFloat(), 0.0F) + 8.0F + this.blockLine * (index + 0.5F)
   }

   public fun tapeX(headingDegrees: Double, viewHeadingDegrees: Double): Float? {
      val offset: Double = HelicopterWtHudLayout.Companion.access$wrap(Companion, headingDegrees - viewHeadingDegrees)
      return if (!(offset < -this.tapeHalfSpanDegrees) && !(offset > this.tapeHalfSpanDegrees))
         this.centerX + (float)(offset * this.tapePixelsPerDegree.toDouble())
         else
         null
   }

   public fun boxMark(yaw: Double, pitch: Double, yawLimit: Double, pitchUp: Double, pitchDown: Double): com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHudLayout.Point {
      if (java.lang.Double.isInfinite(yaw) || java.lang.Double.isNaN(yaw) || java.lang.Double.isInfinite(pitch) || java.lang.Double.isNaN(pitch)) {
         throw IllegalArgumentException(("HUD sight box: look $yaw, $pitch degrees").toString())
      } else if (!(yawLimit > 0.0) || !(pitchUp > 0.0) || !(pitchDown > 0.0)) {
         throw IllegalArgumentException(("HUD sight box: limits $yawLimit, $pitchUp, $pitchDown").toString())
      } else {
         return HelicopterWtHudLayout.Point(
            this.centerX + (float)(RangesKt.coerceIn(yaw / yawLimit, -1.0, 1.0) * (this.boxHalfWidth - this.boxMarkHalfWidth)),
            this.boxTop
               + this.boxMarkHalfHeight
               + (float)(RangesKt.coerceIn((pitch + pitchUp) / (pitchUp + pitchDown), 0.0, 1.0) * (this.boxHeight - 2.0F * this.boxMarkHalfHeight))
         )
      }
   }

   public data class Arrow(visible: Boolean, dx: Float, dy: Float, length: Float) {
      public final val visible: Boolean
      public final val dx: Float
      public final val dy: Float
      public final val length: Float

      init {
         this.visible = visible
         this.dx = dx
         this.dy = dy
         this.length = length
      }

      public operator fun component1(): Boolean {
         return this.visible
      }

      public operator fun component2(): Float {
         return this.dx
      }

      public operator fun component3(): Float {
         return this.dy
      }

      public operator fun component4(): Float {
         return this.length
      }

      public fun copy(visible: Boolean = this.visible, dx: Float = this.dx, dy: Float = this.dy, length: Float = this.length): com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHudLayout.Arrow {
         return HelicopterWtHudLayout.Arrow(visible, dx, dy, length)
      }

      public override fun toString(): String {
         return "Arrow(visible=${this.visible}, dx=${this.dx}, dy=${this.dy}, length=${this.length})"
      }

      public override fun hashCode(): Int {
         return ((java.lang.Boolean.hashCode(this.visible) * 31 + java.lang.Float.hashCode(this.dx)) * 31 + java.lang.Float.hashCode(this.dy)) * 31
            + java.lang.Float.hashCode(this.length)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is HelicopterWtHudLayout.Arrow) {
            return false
         } else {
            val var2: HelicopterWtHudLayout.Arrow = other as HelicopterWtHudLayout.Arrow
            if (this.visible != (other as HelicopterWtHudLayout.Arrow).visible) {
               return false
            } else if (java.lang.Float.compare(this.dx, var2.dx) != 0) {
               return false
            } else if (java.lang.Float.compare(this.dy, var2.dy) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.length, var2.length) == 0
            }
         }
      }
   }

      public companion object {
      public const val STROKE_SHARE: Float
      public const val TEXT_SHARE: Float
      public const val AIM_RING_RADIUS: Float
      public const val HARDPOINT_HEIGHT: Float
      public const val HARDPOINT_WIDTH: Float
      public const val HARDPOINT_STROKE_GAP: Float
      public const val CROSSHAIR_LINE: Float
      public const val CROSSHAIR_SQUARE: Float
      public const val CROSSHAIR_MIN_SQUARE_PIXELS: Double
      public const val ARROW_MAX: Double
      public const val ARROW_MIN_KMH: Double
      public const val ARROW_HEAD: Float
      public const val LADDER_OFFSET: Float
      public const val LADDER_HEIGHT: Float
      public const val LADDER_TICKS: Int
      public const val LADDER_LONG_TICK: Float
      public const val LADDER_SHORT_TICK: Float
      public const val LADDER_CARET: Float
      public const val LADDER_FULL_SCALE_MPS: Double
      public const val BLOCK_MARGIN_PIXELS: Float
      public const val BLOCK_LINE_SHARE: Float
      public const val BLOCK_WIDTH: Float
      public const val TAPE_Y: Float
      public const val TAPE_PIXELS_PER_DEGREE: Float
      public const val TAPE_HALF_SPAN_DEGREES: Double
      public const val TAPE_LONG_TICK: Float
      public const val TAPE_SHORT_TICK: Float
      public const val SIGHT_GAP: Float
      public const val SIGHT_ARM: Float
      public const val SIGHT_OUTER_START: Float
      public const val SIGHT_OUTER_END: Float
      public const val SIGHT_DIAGONAL_START: Float
      public const val SIGHT_DIAGONAL_END: Float
      public const val BOX_WIDTH: Float
      public const val BOX_TOP: Float
      public const val BOX_HEIGHT: Float
      public const val BOX_CORNER: Float
      public const val BOX_MARK_WIDTH: Float
      public const val BOX_MARK_HEIGHT: Float
      public const val FRAME_WIDTH: Float
      public const val FRAME_TOP: Float
      public const val FRAME_BOTTOM: Float

      public fun headingLabel(degrees: Int): String {
         var var10000: java.lang.String
         switch (Math.floorMod(degrees, 360)) {
            case 0:
               var10000 = "N"
               break
            case 90:
               var10000 = "E"
               break
            case 180:
               var10000 = "S"
               break
            case 270:
               var10000 = "W"
               break
            default:
               var10000 = java.lang.String.valueOf(Math.floorMod(degrees, 360))
         }

         return var10000
      }

      public fun whole(value: Double): Int {
         if (java.lang.Double.isInfinite(value) || java.lang.Double.isNaN(value)) {
            throw IllegalArgumentException(("HUD readout: $value is not a number").toString())
         } else {
            return MathKt.roundToInt(value)
         }
      }

      public fun collectivePercent(share: Double): Int {
         if (java.lang.Double.isInfinite(share) || java.lang.Double.isNaN(share)) {
            throw IllegalArgumentException(("HUD collective: $share is not a number").toString())
         } else {
            return if (share == 0.5)
               50
               else
               (if (share < 0.5) Math.min.toInt()(49.0, Math.floor(share * 100.0 + 1.0E-9)) else Math.max.toInt()(51.0, Math.ceil(share * 100.0 - 1.0E-9)))
         }
      }

      private fun wrap(degrees: Double): Double {
         var wrapped: Double = degrees % 360.0
         if (degrees % 360.0 >= 180.0) {
            wrapped -= 360.0
         }

         if (wrapped < -180.0) {
            wrapped += 360.0
         }

         return wrapped
      }
   }

   public data class Point(x: Float, y: Float) {
      public final val x: Float
      public final val y: Float

      init {
         this.x = x
         this.y = y
      }

      public operator fun component1(): Float {
         return this.x
      }

      public operator fun component2(): Float {
         return this.y
      }

      public fun copy(x: Float = this.x, y: Float = this.y): com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHudLayout.Point {
         return HelicopterWtHudLayout.Point(x, y)
      }

      public override fun toString(): String {
         return "Point(x=${this.x}, y=${this.y})"
      }

      public override fun hashCode(): Int {
         return java.lang.Float.hashCode(this.x) * 31 + java.lang.Float.hashCode(this.y)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is HelicopterWtHudLayout.Point) {
            return false
         } else {
            val var2: HelicopterWtHudLayout.Point = other as HelicopterWtHudLayout.Point
            if (java.lang.Float.compare(this.x, (other as HelicopterWtHudLayout.Point).x) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.y, var2.y) == 0
            }
         }
      }
   }
}
