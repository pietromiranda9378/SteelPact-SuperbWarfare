package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow

object AircraftLoadoutLoad {
    const val DRAG_AREA: String = "DragAreaM2"
    const val AIR_DENSITY: Double = 1.225
    private const val ROLL_GYRATION_SEMI_SPAN: Double = 0.38
    private const val OUTER_STATION_SPAN: Double = 0.7
    private const val RACK_DRAG_PER_KG: Double = 2.0E-4

    fun effect(referenceMassKg: Double, load: Load): Effect {
        if (!referenceMassKg.isFinite() || referenceMassKg <= 0.0 || load.massKg <= 0.0) {
            return Effect.NONE
        }
        val total = referenceMassKg + load.massKg
        val massScale = referenceMassKg / total
        val airframeInertia = referenceMassKg * (ROLL_GYRATION_SEMI_SPAN * (load.semiSpan / OUTER_STATION_SPAN)).pow(2)
        val rollScale = (if (airframeInertia > 0.0) airframeInertia / (airframeInertia + load.rollInertiaKgM2) else 1.0)
            .coerceIn(0.2, 1.0)
        return Effect(
            massScale,
            massScale,
            rollScale,
            0.5 * AIR_DENSITY * load.dragAreaM2.coerceAtLeast(0.0) / total,
        )
    }

    @JvmStatic
    fun of(vehicle: VehicleEntity): Load {
        val definition = AircraftArmamentManager.definition(vehicle) ?: return Load.EMPTY
        var mass = 0.0
        var drag = 0.0
        var inertia = 0.0
        var span = 0.0
        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            val id = mount.get("Id").asString
            val positions = AircraftArmamentRegistry.mountPositions(mount)
            val internal = mount.get("Internal")?.asBoolean == true
            if (!internal) {
                span = max(span, positions.maxOf { abs(it.x) })
            }
            val store = AircraftArmamentManager.equippedStore(vehicle, id) ?: continue
            val capacity = AircraftArmamentManager.mountCapacity(vehicle, id)
            if (capacity <= 0) continue
            val perCopy = (store.get("Capacity")?.asInt ?: 1).coerceAtLeast(1)
            val copies = (capacity / (perCopy * positions.size)).coerceAtLeast(1)
            val share = if (released(store)) {
                AircraftArmamentManager.mountRemaining(vehicle, id).toDouble() / capacity
            } else {
                1.0
            }
            val (unitMass, unitDrag) = mountLoad(store, copies, share, internal)
            for (index in AircraftArmamentRegistry.storePositions(mount, store)) {
                val p = positions[index]
                mass += unitMass
                drag += unitDrag
                inertia += unitMass * p.x * p.x
            }
        }
        return Load(mass, drag, inertia, span)
    }

    fun released(store: JsonObject): Boolean {
        return store.get("Category")?.asString in setOf(
            "BOMB",
            "AIR_TO_AIR",
            "AIR_TO_GROUND",
            "ANTI_RADIATION",
            "CRUISE",
            "LASER_GUIDED",
            "COMMAND_GUIDED",
        )
    }

    fun mountLoad(store: JsonObject, copies: Int, share: Double, internal: Boolean): Pair<Double, Double> {
        val rack = store.get("RackMassKg")?.asDouble ?: 0.0
        val full = AircraftArmamentRegistry.selectionMassKg(store, copies)
        val factor = if (released(store)) share.coerceIn(0.0, 1.0) else 1.0
        val payload = (full - rack).coerceAtLeast(0.0) * factor
        if (internal) {
            return (payload + rack) to 0.0
        }
        val explicitDrag = store.get(DRAG_AREA)
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?.asDouble
            ?.takeIf { it.isFinite() && it >= 0.0 }
        val dragArea = (explicitDrag ?: estimatedDragArea(store, full / copies)) * copies * factor +
            (if (rack > 0.0) RACK_DRAG_PER_KG * rack else 0.0)
        return (payload + rack) to dragArea
    }

    fun estimatedDragArea(store: JsonObject, massKg: Double): Double {
        if (massKg <= 0.0) return 0.0
        val coeff = when (store.get("Category")?.asString) {
            "GUN_TURRET" -> 0.0
            "FUEL_TANK" -> 4.0E-4
            "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE", "LASER_GUIDED", "COMMAND_GUIDED" -> 6.0E-4
            "VISUAL_ONLY" -> 8.0E-4
            "ECM_POD", "TARGETING_POD", "ELECTRONIC_SUPPORT" -> 0.0012
            "GUN_POD", "MISSILE_LAUNCHER" -> 0.002
            "ROCKET_POD" -> 0.004
            else -> 8.0E-4
        }
        return coeff * massKg.pow(2.0 / 3.0)
    }

    data class Effect(
        val thrustScale: Double,
        val liftScale: Double,
        val rollScale: Double,
        val extraParasiteDragPerMetre: Double,
    ) {
        fun parasiteDragPerMetre(simulationLengthScale: Double): Double {
            return if (simulationLengthScale > 0.0) extraParasiteDragPerMetre / simulationLengthScale else 0.0
        }

        companion object {
            @JvmField
            val NONE: Effect = Effect(1.0, 1.0, 1.0, 0.0)
        }
    }

    data class Load(
        val massKg: Double,
        val dragAreaM2: Double,
        val rollInertiaKgM2: Double,
        val semiSpan: Double,
    ) {
        companion object {
            @JvmField
            val EMPTY: Load = Load(0.0, 0.0, 0.0, 0.0)
        }
    }
}
