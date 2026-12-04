package com.atsuishio.superbwarfare.data.vehicle

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import net.minecraft.world.phys.Vec3

object EngineBoxDataValidator {
    val ROLES: Set<String> = linkedSetOf("THRUST", "LIFT", "TURBOSHAFT", "ROTOR", "TAIL_ROTOR")
    const val EPSILON: Double = 1.0E-6

    private const val RULE =
        "Every engine of a sectioned aircraft states \"Role\" (THRUST, LIFT, TURBOSHAFT, ROTOR or TAIL_ROTOR), \"Exhaust\", \"Min\" and \"Max\" in vehicle-local blocks, with Min below Max on every axis and Exhaust inside or on that box; SBW no longer fills in THRUST or (0, 0, 0)"

    @JvmStatic
    fun validate(file: String, data: DefaultVehicleData) {
        val layout = data.aircraftDamageLayout ?: return
        val found = problems(layout)
        require(found.isEmpty()) {
            "Vehicle data $file (${data.id}): ${found.joinToString("; ")}. $RULE"
        }
    }

    @JvmStatic
    fun problems(layout: AircraftDamageLayout): List<String> {
        if (layout.engines.isEmpty()) {
            return listOf("AircraftDamageLayout.Engines is empty")
        }

        val found = ArrayList<String>()
        layout.engines.forEachIndexed { index, engine ->
            val at = "AircraftDamageLayout.Engines[$index]"
            if (engine.role.isBlank()) {
                found.add("$at Role is missing")
            } else if (engine.role !in ROLES) {
                found.add("$at Role '${engine.role}' is not one of ${ROLES.joinToString(", ")}")
            }

            val exhaust = finite(at, "Exhaust", engine.exhaust, found)
            val direction = finite(at, "Direction", engine.direction, found)
            val minimum = finite(at, "Min", engine.minimum, found)
            val maximum = finite(at, "Max", engine.maximum, found)

            if (direction && engine.direction.lengthSqr() < 1.0E-12) {
                found.add("$at Direction ${text(engine.direction)} is zero")
            }

            if (minimum && maximum) {
                val low = engine.minimum
                val high = engine.maximum
                val axes = listOfNotNull(
                    if (low.x >= high.x) "x" else null,
                    if (low.y >= high.y) "y" else null,
                    if (low.z >= high.z) "z" else null,
                )
                if (axes.isNotEmpty()) {
                    found.add("$at Min ${text(low)} is not below Max ${text(high)} on ${axes.joinToString(", ")}")
                } else if (exhaust && !inside(engine.exhaust, low, high)) {
                    found.add("$at Exhaust ${text(engine.exhaust)} lies outside its box Min ${text(low)} .. Max ${text(high)}")
                }
            }
        }
        return found
    }

    private fun finite(at: String, field: String, value: Vec3, found: MutableList<String>): Boolean {
        if (value.x.isFinite() && value.y.isFinite() && value.z.isFinite()) {
            return true
        }
        found.add("$at $field ${text(value)} is missing or not finite")
        return false
    }

    private fun inside(point: Vec3, low: Vec3, high: Vec3): Boolean {
        return point.x >= low.x - EPSILON &&
            point.x <= high.x + EPSILON &&
            point.y >= low.y - EPSILON &&
            point.y <= high.y + EPSILON &&
            point.z >= low.z - EPSILON &&
            point.z <= high.z + EPSILON
    }

    private fun text(value: Vec3): String = "(${value.x}, ${value.y}, ${value.z})"
}
