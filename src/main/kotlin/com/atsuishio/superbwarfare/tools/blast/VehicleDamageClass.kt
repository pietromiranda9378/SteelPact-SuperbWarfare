package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity

enum class VehicleDamageClass(val blastMultiplier: Double) {
    MBT(1.0),
    MBT_CHASSIS(1.5),
    IFV(2.0),
    WHEELED(2.5),
    LIGHT(3.0),
    CAR(6.0),
    STATIC(6.0),
    AIRPLANE(4.0),
    HELICOPTER(4.0),
    SHIP(1.0);

    val aircraft: Boolean
        get() = this == AIRPLANE || this == HELICOPTER

    val ground: Boolean
        get() = !aircraft && this != SHIP

    companion object {
        @JvmStatic
        fun of(vehicle: VehicleEntity): VehicleDamageClass? {
            val authored = vehicle.computed().damageClass ?: return null
            return runCatching { valueOf(authored) }.getOrNull()
        }

        @JvmStatic
        fun isAircraftType(type: VehicleType?): Boolean =
            type == VehicleType.AIRPLANE || type == VehicleType.HELICOPTER
    }
}
