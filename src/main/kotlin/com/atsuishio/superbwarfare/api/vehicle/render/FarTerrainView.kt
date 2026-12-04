package com.atsuishio.superbwarfare.api.vehicle.render

import java.util.UUID

internal data class FarTerrainView(
    val vehicles: Set<UUID>,
    val offsetX: Double,
    val offsetZ: Double
) {
    companion object {
        const val MAX_CAMERA_OFFSET: Double = 128.0

        fun parse(vehicles: List<String>, x: Double, z: Double): FarTerrainView? {
            if (vehicles.size > 256 ||
                x.isInfinite() || x.isNaN() ||
                z.isInfinite() || z.isNaN() ||
                x * x + z * z > 16384.0001
            ) {
                return null
            }
            val ids = LinkedHashSet<UUID>()
            for (value in vehicles) {
                val parsed = runCatching { UUID.fromString(value) }.getOrNull() ?: return null
                if (parsed.toString() != value || !ids.add(parsed)) {
                    return null
                }
            }
            return FarTerrainView(ids, x, z)
        }
    }
}
