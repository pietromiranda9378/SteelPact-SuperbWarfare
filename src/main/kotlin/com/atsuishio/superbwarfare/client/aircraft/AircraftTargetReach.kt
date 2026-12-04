package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.function.BiFunction
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

public object AircraftTargetReach {
   public const val NOTE: String = "TOO FAR"
   private final var installed: Boolean

   @JvmStatic
   public fun tooFar(origin: Vec3, nose: Vec3, target: Vec3, reach: List<com.atsuishio.superbwarfare.client.aircraft.AircraftTargetReach.Reach>): Boolean {
      if (!reach.isEmpty() && !(nose.lengthSqr() < 1.0E-12)) {
         val line: Vec3 = target.subtract(origin)
         val distance: Double = line.length()
         if (!java.lang.Double.isInfinite(distance) && !java.lang.Double.isNaN(distance) && !(distance < 1.0E-6)) {
            val cosine: Double = nose.normalize().dot(line.scale(1.0 / distance))
            var inCone: Boolean = false

            for (AircraftTargetReach.Reach r : reach) {
               if (r.getConeDegrees() > 0.0 && !(cosine < Math.cos(Math.toRadians(r.getConeDegrees())))) {
                  if (distance <= r.getRange()) {
                     return false
                  }

                  inCone = true
               }
            }

            return inCone
         } else {
            return false
         }
      } else {
         return false
      }
   }

   @JvmStatic
   public fun install() {
      if (!installed) {
         installed = true
         val var0: AircraftTargetReach = INSTANCE

         try {
            val var5: Any = Result.constructor-impl(
               Class.forName("dev.ballistics.client.VehicleRadarDisplay")
                  .getMethod("setMarkerNote", BiFunction.class)
                  .invoke(null, AircraftTargetReach::install$lambda$1$lambda$0)
            )
         } catch (var4: java.lang.Throwable) {
            val `$this$install_u24lambda_u241`: Any = Result.constructor-impl(ResultKt.createFailure(var4))
         }
      }
   }

   private fun note(target: Vec3): String? {
      val mc: Minecraft = Minecraft.getInstance()
      val d: Entity = if (mc.player != null) mc.player.getVehicle() else null
      val var10000: VehicleEntity = d as? VehicleEntity
      if ((d as? VehicleEntity) == null) {
         return null
      } else {
         val var7: AircraftArmamentSnapshot = AircraftArmamentClient.getVehicleSnapshot(var10000)
         if (var7 != null) {
            val var8: AircraftSeekView = var7.getSeek()
            if (var8 != null) {
               val var9: java.util.List = var8.getReach()
               if (var9 != null) {
                  if (var9.isEmpty()) {
                     return null
                  }

                  val var6: Vector3d = var10000.getVehicleTransform(1.0F).transformDirection(Vector3d(0.0, 0.0, 1.0))
                  val var10: Vec3 = var10000.getBoundingBox().getCenter()
                  return if (tooFar(var10, Vec3(var6.x, var6.y, var6.z), target, var9)) "TOO FAR" else null
               }
            }
         }

         return null
      }
   }

   @JvmStatic
   fun `install$lambda$1$lambda$0`(`$this_runCatching`: AircraftTargetReach, position: Vec3, var2: java.lang.Double): java.lang.String {
      return `$this_runCatching`.note(position)
   }

   public data class Reach(coneDegrees: Double, range: Double) {
      public final val coneDegrees: Double
      public final val range: Double

      init {
         this.coneDegrees = coneDegrees
         this.range = range
      }

      public operator fun component1(): Double {
         return this.coneDegrees
      }

      public operator fun component2(): Double {
         return this.range
      }

      public fun copy(coneDegrees: Double = this.coneDegrees, range: Double = this.range): com.atsuishio.superbwarfare.client.aircraft.AircraftTargetReach.Reach {
         return AircraftTargetReach.Reach(coneDegrees, range)
      }

      public override fun toString(): String {
         return "Reach(coneDegrees=${this.coneDegrees}, range=${this.range})"
      }

      public override fun hashCode(): Int {
         return java.lang.Double.hashCode(this.coneDegrees) * 31 + java.lang.Double.hashCode(this.range)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftTargetReach.Reach) {
            return false
         } else {
            val var2: AircraftTargetReach.Reach = other as AircraftTargetReach.Reach
            if (java.lang.Double.compare(this.coneDegrees, (other as AircraftTargetReach.Reach).coneDegrees) != 0) {
               return false
            } else {
               return java.lang.Double.compare(this.range, var2.range) == 0
            }
         }
      }
   }
}
