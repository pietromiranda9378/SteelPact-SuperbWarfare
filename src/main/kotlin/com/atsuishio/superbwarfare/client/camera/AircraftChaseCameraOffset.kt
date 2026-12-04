package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import net.minecraft.world.phys.Vec3

public object AircraftChaseCameraOffset {
   public const val FIXED_WING_DISTANCE_SCALE: Double = 1.4
   public const val HELICOPTER_DISTANCE_SCALE: Double = 1.45
   public const val HELICOPTER_EXTRA_HEIGHT_BLOCKS: Double = 1.5
   public const val HELICOPTER_LEFT_PER_BACK: Double = 0.0
   public const val HELICOPTER_FREELOOK_MIN: Double = -3.0
   public const val HELICOPTER_FREELOOK_MAX: Double = 48.0
   public const val HELICOPTER_FREELOOK_STEP: Double = 2.0
   public const val DEFAULT_FREELOOK_MIN: Double = -3.0
   public const val DEFAULT_FREELOOK_MAX: Double = 8.0

   public fun freeLookDistance(type: VehicleType?, current: Double, delta: Double): Double {
      return if (type === VehicleType.HELICOPTER) RangesKt.coerceIn(current - delta * 2.0, -3.0, 48.0) else RangesKt.coerceIn(current - delta, -3.0, 8.0)
   }

   public fun chase(type: VehicleType?, authored: Vec3): Vec3 {
      var var10000: Vec3
      switch (type == null ? -1 : AircraftChaseCameraOffset.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         case 1:
            var10000 = authored.scale(1.4)
            break
         case 2:
            val back: Double = -authored.z * 1.45
            var10000 = Vec3(authored.x + 0.0 * RangesKt.coerceAtLeast(-authored.z * 1.45, 0.0), authored.y * 1.45 + 1.5, -back)
            break
         default:
            var10000 = authored
      }

      return var10000
   }

   public fun thirdPerson(type: VehicleType?, authored: Vec3): Vec3 {
      val chase: Vec3 = this.chase(type, Vec3(authored.x, authored.y, -authored.z))
      return Vec3(chase.x, chase.y, -chase.z)
   }
}
