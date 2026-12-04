package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import net.minecraft.world.phys.Vec3

public object ProjectileExhaustPresentation {
   @JvmStatic
   public fun segment(previous: FlightRoundClientSample, current: FlightRoundClientSample, centerHeight: Double, localOffset: Vec3): com.atsuishio.superbwarfare.client.ProjectileExhaustPresentation.Segment? {
      return if (previous.getStatus() === FlightRoundSampleStatus.ACTIVE
            && current.getStatus() === FlightRoundSampleStatus.ACTIVE
            && !(previous.getSimulationAge() > current.getSimulationAge())
            && !java.lang.Double.isInfinite(centerHeight)
            && !java.lang.Double.isNaN(centerHeight))
         ProjectileExhaustPresentation.Segment(
            anchor(previous, centerHeight, localOffset),
            anchor(current, centerHeight, localOffset),
            current.getVelocity(),
            previous.getSimulationAge(),
            current.getSimulationAge()
         )
         else
         null
   }

   @JvmStatic
   public fun anchor(sample: FlightRoundClientSample, centerHeight: Double, localOffset: Vec3): Vec3 {
      val forward: Vec3 = sample.getVelocity().normalize()
      val right: Vec3 = (if (Math.abs(forward.y) < 0.95) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0)).cross(forward).normalize()
      val var10000: Vec3 = sample.getPosition()
         .add(0.0, centerHeight, 0.0)
         .add(right.scale(localOffset.x))
         .add(forward.cross(right).normalize().scale(localOffset.y))
         .add(forward.scale(localOffset.z))
      return var10000
   }

   public data class Segment(start: Vec3, end: Vec3, velocity: Vec3, previousAge: Double, age: Double) {
      public final val start: Vec3
      public final val end: Vec3
      public final val velocity: Vec3
      public final val previousAge: Double
      public final val age: Double

      init {
         this.start = start
         this.end = end
         this.velocity = velocity
         this.previousAge = previousAge
         this.age = age
      }

      public fun ageAt(fraction: Double): Double {
         return this.previousAge + (this.age - this.previousAge) * RangesKt.coerceIn(fraction, 0.0, 1.0)
      }

      public operator fun component1(): Vec3 {
         return this.start
      }

      public operator fun component2(): Vec3 {
         return this.end
      }

      public operator fun component3(): Vec3 {
         return this.velocity
      }

      public operator fun component4(): Double {
         return this.previousAge
      }

      public operator fun component5(): Double {
         return this.age
      }

      public fun copy(
         start: Vec3 = this.start,
         end: Vec3 = this.end,
         velocity: Vec3 = this.velocity,
         previousAge: Double = this.previousAge,
         age: Double = this.age
      ): com.atsuishio.superbwarfare.client.ProjectileExhaustPresentation.Segment {
         return ProjectileExhaustPresentation.Segment(start, end, velocity, previousAge, age)
      }

      public override fun toString(): String {
         return "Segment(start=${this.start}, end=${this.end}, velocity=${this.velocity}, previousAge=${this.previousAge}, age=${this.age})"
      }

      public override fun hashCode(): Int {
         return (((this.start.hashCode() * 31 + this.end.hashCode()) * 31 + this.velocity.hashCode()) * 31 + java.lang.Double.hashCode(this.previousAge)) * 31
            + java.lang.Double.hashCode(this.age)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is ProjectileExhaustPresentation.Segment) {
            return false
         } else {
            val var2: ProjectileExhaustPresentation.Segment = other as ProjectileExhaustPresentation.Segment
            if (!(this.start == (other as ProjectileExhaustPresentation.Segment).start)) {
               return false
            } else if (!(this.end == var2.end)) {
               return false
            } else if (!(this.velocity == var2.velocity)) {
               return false
            } else if (java.lang.Double.compare(this.previousAge, var2.previousAge) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.age, var2.age) == 0
            }
         }
      }
   }
}
