package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAtmosphere
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

internal object FixedWingHudMetrics {
   public fun speedKmh(snapshot: VehicleFlightInstrumentSnapshot?): Double? {
      val var10000: VehicleFlightInstrumentSnapshot = this.acceptedSnapshot(snapshot)
      if (var10000 != null) {
         val var9: Vec3 = var10000.getMotion()
         if (var9 != null) {
            val var3: Double = var9.length() * 72.0
            val it: Double = var3.toDouble()
            return if (!Double.isInfinite(it) && !Double.isNaN(it)) var3 else null
         }
      }

      return null
   }

   public fun angle(previous: Float, current: Float, partialTick: Float): Float? {
      if (!Float.isInfinite(previous)
         && !Float.isNaN(previous)
         && !Float.isInfinite(current)
         && !Float.isNaN(current)
         && !Float.isInfinite(partialTick)
         && !Float.isNaN(partialTick)) {
         val var4: Float = Mth.rotLerp(RangesKt.coerceIn(partialTick, 0.0F, 1.0F), previous, current)
         val it: Float = var4.toFloat()
         return if (!Float.isInfinite(it) && !Float.isNaN(it)) var4 else null
      } else {
         return null
      }
   }

   public fun visibleProjection(point: Vec3, width: Int, height: Int): Boolean {
      if (width > 0 && height > 0) {
         var var4: Double = point.x
         if (!Double.isInfinite(point.x) && !Double.isNaN(var4)) {
            var4 = point.y
            if (!Double.isInfinite(point.y) && !Double.isNaN(var4)) {
               var4 = point.z
               if (!Double.isInfinite(point.z)
                  && !Double.isNaN(var4)
                  && point.z > 1.0E-4
                  && point.x >= 0.0
                  && point.x <= width
                  && point.y >= 0.0
                  && point.y <= height) {
                  return true
               }
            }
         }
      }

      return false
   }

   public fun acceptedSnapshot(snapshot: VehicleFlightInstrumentSnapshot?): VehicleFlightInstrumentSnapshot? {
      if (snapshot == null) {
         return null
      } else {
         val var10000: FixedWingControlSurfaceSnapshot = snapshot.getControlSurfaces()
         if (var10000 == null) {
            return null
         } else {
            return if (var10000.getServerTick() == snapshot.getServerTick()) snapshot else null
         }
      }
   }

   public fun mach(snapshot: VehicleFlightInstrumentSnapshot?, presentedVehicleY: Double, seaLevel: Double, simulationLengthScale: Double): Double? {
      val var10000: VehicleFlightInstrumentSnapshot = this.acceptedSnapshot(snapshot)
      if (var10000 == null) {
         return null
      } else if (!Double.isInfinite(simulationLengthScale)
         && !Double.isNaN(simulationLengthScale)
         && !(simulationLengthScale <= 0.0)
         && !Double.isInfinite(presentedVehicleY)
         && !Double.isNaN(presentedVehicleY)
         && !Double.isInfinite(seaLevel)
         && !Double.isNaN(seaLevel)) {
         val motion: Vec3 = var10000.getMotion()
         var speedMetresPerSecond: Double = motion.x
         if (!Double.isInfinite(motion.x) && !Double.isNaN(speedMetresPerSecond)) {
            speedMetresPerSecond = motion.y
            if (!Double.isInfinite(motion.y) && !Double.isNaN(speedMetresPerSecond)) {
               speedMetresPerSecond = motion.z
               if (!Double.isInfinite(motion.z) && !Double.isNaN(speedMetresPerSecond)) {
                  speedMetresPerSecond = Math.hypot(Math.hypot(motion.x, motion.y), motion.z) / simulationLengthScale * 20.0
                  val referenceAltitudeMetres: Double = (presentedVehicleY - seaLevel) / simulationLengthScale
                  if (!Double.isInfinite(speedMetresPerSecond)
                     && !Double.isNaN(speedMetresPerSecond)
                     && !Double.isInfinite((presentedVehicleY - seaLevel) / simulationLengthScale)
                     && !Double.isNaN((presentedVehicleY - seaLevel) / simulationLengthScale)) {
                     val var18: Double = speedMetresPerSecond
                        / (Math.sqrt(401.874018 * FixedWingAtmosphere.temperatureKelvin(referenceAltitudeMetres)) * 1.3060602613200636)
                     val it: Double = var18.toDouble()
                     return if (!Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0) var18 else null
                  }

                  return null
               }
            }
         }

         return null
      } else {
         return null
      }
   }

   public fun signedLiftG(snapshot: VehicleFlightInstrumentSnapshot?): Double? {
      val var10000: VehicleFlightInstrumentSnapshot = this.acceptedSnapshot(snapshot)
      if (var10000 != null) {
         val var8: Double = var10000.getFixedWingSignedLiftG()
         if (var8 != null) {
            val it: Double = var8.toDouble()
            return if (!Double.isInfinite(it) && !Double.isNaN(it)) var8 else null
         }
      }

      return null
   }
}
