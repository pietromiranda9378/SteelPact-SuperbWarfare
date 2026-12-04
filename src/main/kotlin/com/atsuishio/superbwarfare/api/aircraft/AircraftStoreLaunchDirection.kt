package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3

object AircraftStoreLaunchDirection {
    const val KEY: String = "LaunchDirection"

    fun read(store: JsonObject): Vec3? {
        val element = store.get(KEY) ?: return Vec3(0.0, 0.0, 1.0)
        val vector = AircraftArmamentRegistry.vector(element) ?: return null
        val lenSq = vector.lengthSqr()
        return if (lenSq in 0.99..1.01) vector.normalize() else null
    }

    fun validateStore(store: JsonObject) {
        if (!store.has(KEY)) return
        val category = store.get("Category")?.asString
        if (category !in setOf("COMMAND_GUIDED", "LASER_GUIDED")) {
            throw IllegalArgumentException("LaunchDirection belongs to a store released through its authored rail/tube launcher")
        }
        if (read(store) == null) {
            throw IllegalArgumentException("LaunchDirection must be a finite near-unit hull-local axis")
        }
    }
}
