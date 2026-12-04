package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import java.util.ArrayList
import net.minecraft.world.phys.Vec3

internal object RocketLaunchCloud {
   public fun particles(due: FlightRoundClientSample, previousStep: FlightRoundClientSample, gaussian: () -> Double): List<
         com.atsuishio.superbwarfare.client.RocketLaunchCloud.Particle
      > {
      if (due.getStatus() === FlightRoundSampleStatus.ACTIVE
         && previousStep.getStatus() === FlightRoundSampleStatus.ACTIVE
         && due.getSimulationAge() == 3.0
         && previousStep.getSimulationAge() == 2.0) {
         val var4: Byte = 25
         val var5: ArrayList = ArrayList(25)

         for (int var6 = 0; var6 < var4; var6++) {
            val var10002: Boolean = var6 >= 15
            val var10003: Vec3 = previousStep.getPosition()
               .add(
                  (gaussian.invoke() as java.lang.Number).doubleValue() * 0.8,
                  (gaussian.invoke() as java.lang.Number).doubleValue() * 0.8,
                  (gaussian.invoke() as java.lang.Number).doubleValue() * 0.8
               )
            var5.add(
               RocketLaunchCloud.Particle(
                  var10002,
                  var10003,
                  Vec3(
                     (gaussian.invoke() as java.lang.Number).doubleValue() * 0.01,
                     (gaussian.invoke() as java.lang.Number).doubleValue() * 0.01,
                     (gaussian.invoke() as java.lang.Number).doubleValue() * 0.01
                  )
               )
            )
         }

         return var5
      } else {
         return CollectionsKt.emptyList()
      }
   }

   public data class Particle(campfire: Boolean, position: Vec3, velocity: Vec3) {
      public final val campfire: Boolean
      public final val position: Vec3
      public final val velocity: Vec3

      init {
         this.campfire = campfire
         this.position = position
         this.velocity = velocity
      }

      public operator fun component1(): Boolean {
         return this.campfire
      }

      public operator fun component2(): Vec3 {
         return this.position
      }

      public operator fun component3(): Vec3 {
         return this.velocity
      }

      public fun copy(campfire: Boolean = this.campfire, position: Vec3 = this.position, velocity: Vec3 = this.velocity): com.atsuishio.superbwarfare.client.RocketLaunchCloud.Particle {
         return RocketLaunchCloud.Particle(campfire, position, velocity)
      }

      public override fun toString(): String {
         return "Particle(campfire=${this.campfire}, position=${this.position}, velocity=${this.velocity})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Boolean.hashCode(this.campfire) * 31 + this.position.hashCode()) * 31 + this.velocity.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is RocketLaunchCloud.Particle) {
            return false
         } else {
            val var2: RocketLaunchCloud.Particle = other as RocketLaunchCloud.Particle
            if (this.campfire != (other as RocketLaunchCloud.Particle).campfire) {
               return false
            } else if (!(this.position == var2.position)) {
               return false
            } else {
               return this.velocity == var2.velocity
            }
         }
      }
   }
}
