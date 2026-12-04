package com.atsuishio.superbwarfare.api.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraftforge.registries.ForgeRegistries
import java.util.concurrent.ConcurrentHashMap

enum class VehicleSettingsCategory(val wireCode: Byte) {
    LAND(1),
    PLANE(2),
    HELICOPTER(3);

    val types: Set<VehicleType>
        get() = TYPES.getValue(this)

    companion object {
        const val NO_VEHICLE_WIRE: Byte = 0

        private val TYPES: Map<VehicleSettingsCategory, Set<VehicleType>>
        private val reportedEmpty = ConcurrentHashMap.newKeySet<String>()

        init {
            val byCategory = entries.associateWith { LinkedHashSet<VehicleType>() }
            for (type in VehicleType.entries) {
                if (type != VehicleType.EMPTY) {
                    byCategory.getValue(of(type)).add(type)
                }
            }
            for ((category, types) in byCategory) {
                check(types.isNotEmpty()) { "Vehicle Settings category $category has no VehicleType" }
            }
            val codes = entries.map { it.wireCode }
            check(codes.toSet().size == codes.size && !codes.contains(0.toByte())) {
                "Vehicle Settings wire codes must be unique and differ from 0: $codes"
            }
            TYPES = byCategory
        }

        @JvmStatic
        fun of(type: VehicleType): VehicleSettingsCategory = when (type) {
            VehicleType.TANK,
            VehicleType.APC,
            VehicleType.AA,
            VehicleType.CAR,
            VehicleType.ARTILLERY,
            VehicleType.DEFENSE,
            VehicleType.BOAT,
            VehicleType.SPECIAL -> LAND
            VehicleType.AIRPLANE -> PLANE
            VehicleType.HELICOPTER,
            VehicleType.DRONE -> HELICOPTER
            VehicleType.EMPTY -> throw IllegalArgumentException(
                "VehicleType EMPTY has no Vehicle Settings category (the vehicle definition sets no Type)"
            )
        }

        @JvmStatic
        fun fromWire(code: Byte): VehicleSettingsCategory? = when (code.toInt()) {
            0 -> null
            1 -> LAND
            2 -> PLANE
            3 -> HELICOPTER
            else -> throw IllegalArgumentException("Unknown vehicle settings category code $code")
        }

        @JvmStatic
        fun ofVehicle(vehicle: VehicleEntity): VehicleSettingsCategory? {
            val type = vehicle.vehicleType
            if (type != null && type != VehicleType.EMPTY) {
                return of(type)
            }
            val id = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type)?.toString() ?: vehicle.type.toString()
            if (reportedEmpty.add(id)) {
                Mod.LOGGER.error(
                    "Vehicle {} has VehicleType {}: it has no Vehicle Settings category, so its Engine/Firing sound levels are not applied",
                    id,
                    type ?: "<none>"
                )
            }
            return null
        }

        @JvmStatic
        fun wireCodeOf(source: Entity?): Byte {
            val vehicle = (source as? VehicleEntity)
                ?: (source?.rootVehicle as? VehicleEntity)?.takeIf { source !is LivingEntity }
                ?: return 0
            return ofVehicle(vehicle)?.wireCode ?: 0
        }
    }
}
