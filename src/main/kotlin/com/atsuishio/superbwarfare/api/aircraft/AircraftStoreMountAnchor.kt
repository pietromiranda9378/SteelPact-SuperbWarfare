package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3

object AircraftStoreMountAnchor {
    const val KEY: String = "MountAnchor"
    const val MAX_LENGTH_BLOCKS: Double = 8.0

    fun validate(store: JsonObject) {
        val element = store.get(KEY) ?: return
        val vector = AircraftArmamentRegistry.vector(element)
            ?: throw IllegalArgumentException("MountAnchor must be a finite [x, y, z]")
        if (!store.has("Model")) {
            throw IllegalArgumentException("MountAnchor describes an authored model")
        }
        if (vector.length() > MAX_LENGTH_BLOCKS) {
            throw IllegalArgumentException("MountAnchor is outside the store model")
        }
    }

    fun read(store: JsonObject): Vec3 {
        val element = store.get(KEY)
        if (element != null) {
            val vector = AircraftArmamentRegistry.vector(element)
            if (vector != null) return vector
        }
        return Vec3.ZERO
    }
}
