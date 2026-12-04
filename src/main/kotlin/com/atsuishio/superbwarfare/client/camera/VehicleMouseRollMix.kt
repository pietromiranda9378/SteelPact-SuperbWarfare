package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType

public object VehicleMouseRollMix {
   private final val GROUND_TYPES: Set<VehicleType> =
      SetsKt.setOf(new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.ARTILLERY, VehicleType.DEFENSE})

   @JvmStatic
   public fun appliesRollMix(hasFlightStrategy: Boolean, type: VehicleType?): Boolean {
      return hasFlightStrategy || !CollectionsKt.contains(GROUND_TYPES, type)
   }

   @JvmStatic
   public fun mixYaw(dx: Double, dy: Double, roll: Float): Double {
      val absRoll: Float = Math.abs(roll)
      var i: Double = 0.0
      if (roll < 0.0F) {
         i = 1.0
      } else if (roll > 0.0F) {
         i = -1.0
      }

      if (absRoll > 90.0F) {
         i *= 1 - (absRoll - 90) / 90
      }

      return (1 - absRoll / 90) * dx + absRoll / 90 * dy * i
   }

   @JvmStatic
   public fun mixPitch(dy: Double, dx: Double, roll: Float): Double {
      val absRoll: Float = Math.abs(roll)
      return (1 - absRoll / 90) * dy + absRoll / 90 * dx * (if (roll < 0.0F) -1 else 1)
   }
}
