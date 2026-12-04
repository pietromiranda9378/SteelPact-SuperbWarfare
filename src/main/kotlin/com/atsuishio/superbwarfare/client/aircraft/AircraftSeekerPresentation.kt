package com.atsuishio.superbwarfare.client.aircraft

import kotlin.enums.EnumEntries

public class AircraftSeekerPresentation {
   private final var identity: String = ""
   private final var lastTime: Double = java.lang.Double.NaN

   public final var convergence: Double
      private set

   private final var circle: com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerPresentation.Circle?
   private final var circleTime: Double = java.lang.Double.NaN

   public fun circle(seek: AircraftSeekView, seconds: Double, searchX: Double, searchY: Double, searchRadius: Double, target: Pair<Double, Double>?): com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerPresentation.Circle {
      val progress: Double = this.sample(seek, seconds)
      val desired: AircraftSeekerPresentation.Circle = AircraftSeekerPresentation.Circle(
         searchX
            + ((if (target != null) (target.getFirst() as java.lang.Number).doubleValue() else searchX) - searchX)
               * (if (target == null) 0.0 else progress * progress * (3 - 2 * progress)),
         searchY
            + ((if (target != null) (target.getSecond() as java.lang.Number).doubleValue() else searchY) - searchY)
               * (if (target == null) 0.0 else progress * progress * (3 - 2 * progress)),
         searchRadius + (8.0 - searchRadius) * (if (target == null) 0.0 else progress * progress * (3 - 2 * progress))
      )
      val previous: AircraftSeekerPresentation.Circle = this.circle
      val result: Double = this.circleTime
      val alpha: Double = if (java.lang.Double.isInfinite(this.circleTime) || java.lang.Double.isNaN(result))
         1.0
         else
         1 - Math.exp(-RangesKt.coerceIn(seconds - this.circleTime, 0.0, 0.2) * 24.toDouble())
      val var21: AircraftSeekerPresentation.Circle = if (previous == null)
         desired
         else
         AircraftSeekerPresentation.Circle(
            previous.getX() + (desired.getX() - previous.getX()) * alpha,
            previous.getY() + (desired.getY() - previous.getY()) * alpha,
            previous.getRadius() + (desired.getRadius() - previous.getRadius()) * alpha
         )
      this.circle = var21
      this.circleTime = seconds
      return var21
   }

   public fun sample(seek: AircraftSeekView, seconds: Double): Double {
      val var10000: java.lang.String = seek.getWeaponId()
      var var10001: Any = seek.getTarget()
      if (var10001 == null) {
         var10001 = seek.getPosition()
      }

      label48: {
         val next: java.lang.String = "$var10000:$var10001"
         if (this.identity == next && !java.lang.Double.isInfinite(seconds) && !java.lang.Double.isNaN(seconds)) {
            val dt: Double = this.lastTime
            if (!java.lang.Double.isInfinite(this.lastTime) && !java.lang.Double.isNaN(dt)) {
               break label48
            }
         }

         this.identity = next
         this.lastTime = seconds
         this.convergence = 0.0
      }

      val var9: Double = RangesKt.coerceIn(seconds - this.lastTime, 0.0, 0.2)
      this.lastTime = seconds
      this.convergence = if (seek.getReady())
         1.0
         else
         this.convergence
            + ((if (seek.getTarget() == null && seek.getPosition() == null) 0.0 else seek.getProgress()) - this.convergence)
               * (1 - Math.exp(-var9 * 18.toDouble()))
      return this.convergence
   }

   public fun reset() {
      this.identity = ""
      this.lastTime = java.lang.Double.NaN
      this.convergence = 0.0
      this.circle = null
      this.circleTime = java.lang.Double.NaN
   }

   public data class Circle(x: Double, y: Double, radius: Double) {
      public final val x: Double
      public final val y: Double
      public final val radius: Double

      init {
         this.x = x
         this.y = y
         this.radius = radius
      }

      public fun point(angle: Double): Pair<Double, Double> {
         return Pair(this.x + Math.cos(angle) * this.radius, this.y - Math.sin(angle) * this.radius)
      }

      public operator fun component1(): Double {
         return this.x
      }

      public operator fun component2(): Double {
         return this.y
      }

      public operator fun component3(): Double {
         return this.radius
      }

      public fun copy(x: Double = this.x, y: Double = this.y, radius: Double = this.radius): com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerPresentation.Circle {
         return AircraftSeekerPresentation.Circle(x, y, radius)
      }

      public override fun toString(): String {
         return "Circle(x=${this.x}, y=${this.y}, radius=${this.radius})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.x) * 31 + java.lang.Double.hashCode(this.y)) * 31 + java.lang.Double.hashCode(this.radius)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftSeekerPresentation.Circle) {
            return false
         } else {
            val var2: AircraftSeekerPresentation.Circle = other as AircraftSeekerPresentation.Circle
            if (java.lang.Double.compare(this.x, (other as AircraftSeekerPresentation.Circle).x) != 0) {
               return false
            } else if (java.lang.Double.compare(this.y, var2.y) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.radius, var2.radius) == 0
            }
         }
      }
   }

   public companion object {
      public fun tone(seek: AircraftSeekView?): com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerPresentation.Tone {
         return if (seek == null || !seek.getActiveAam())
            AircraftSeekerPresentation.Tone.SILENT
            else
            (
               if (seek.getReady())
                  AircraftSeekerPresentation.Tone.LOCK
                  else
                  (
                     if (seek.getGuidanceMode() == "INFRARED" && seek.getTarget() != null && seek.getProgress() > 0.0)
                        AircraftSeekerPresentation.Tone.ACQUIRE
                        else
                        (
                           if (seek.getGuidanceMode() == "INFRARED" && seek.getSlot() == "PRIMARY")
                              AircraftSeekerPresentation.Tone.SEARCH
                              else
                              AircraftSeekerPresentation.Tone.SILENT
                        )
                  )
            )
      }
   }

   public enum class Tone {
      SILENT,
      SEARCH,
      ACQUIRE,
      LOCK
      @JvmStatic
      fun getEntries(): EnumEntries<AircraftSeekerPresentation.Tone> {
         return $ENTRIES;
      }
   }
}
