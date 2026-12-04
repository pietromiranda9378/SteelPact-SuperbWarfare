package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import net.minecraft.world.phys.Vec3

object AircraftChaseCameraOffset {
    const val FIXED_WING_DISTANCE_SCALE: Double = 1.4
    const val HELICOPTER_DISTANCE_SCALE: Double = 1.45
    const val HELICOPTER_EXTRA_HEIGHT_BLOCKS: Double = 1.5
    const val HELICOPTER_LEFT_PER_BACK: Double = 0.0
    const val HELICOPTER_FREELOOK_MIN: Double = -3.0
    const val HELICOPTER_FREELOOK_MAX: Double = 48.0
    const val HELICOPTER_FREELOOK_STEP: Double = 2.0
    const val DEFAULT_FREELOOK_MIN: Double = -3.0
    const val DEFAULT_FREELOOK_MAX: Double = 8.0

    fun freeLookDistance(type: VehicleType?, current: Double, delta: Double): Double {
        return if (type === VehicleType.HELICOPTER) {
            (current - delta * HELICOPTER_FREELOOK_STEP).coerceIn(HELICOPTER_FREELOOK_MIN, HELICOPTER_FREELOOK_MAX)
        } else {
            (current - delta).coerceIn(DEFAULT_FREELOOK_MIN, DEFAULT_FREELOOK_MAX)
        }
    }

    fun chase(type: VehicleType?, authored: Vec3): Vec3 {
        return when (type) {
            VehicleType.AIRPLANE -> authored.scale(FIXED_WING_DISTANCE_SCALE)
            VehicleType.HELICOPTER -> {
                val back = -authored.z * HELICOPTER_DISTANCE_SCALE
                Vec3(
                    authored.x + HELICOPTER_LEFT_PER_BACK * back.coerceAtLeast(0.0),
                    authored.y * HELICOPTER_DISTANCE_SCALE + HELICOPTER_EXTRA_HEIGHT_BLOCKS,
                    -back
                )
            }
            else -> authored
        }
    }

    fun thirdPerson(type: VehicleType?, authored: Vec3): Vec3 {
        val chase = chase(type, Vec3(authored.x, authored.y, -authored.z))
        return Vec3(chase.x, chase.y, -chase.z)
    }
}
