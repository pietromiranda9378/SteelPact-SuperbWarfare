package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.Layout
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment.Placement
import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3
import kotlin.math.min

object AircraftPylonRacks {
    const val MAX_COPIES: Int = 12
    const val MAX_BAY_COPIES: Int = 512
    val FIXED_RACK_CATEGORIES: Set<String> = setOf(
        "BOMB",
        "AIR_TO_AIR",
        "AIR_TO_GROUND",
        "LASER_GUIDED",
        "COMMAND_GUIDED"
    )
    val AUTHORED_FIXED_RACK_CATEGORIES: Set<String> = FIXED_RACK_CATEGORIES + setOf(
        "ANTI_RADIATION",
        "CRUISE",
        "ROCKET_POD",
        "GUN_POD",
        "ECM_POD",
        "ELECTRONIC_SUPPORT"
    )
    val MULTI_ROUND_FIXED_RACK_CATEGORIES: Set<String> = setOf(
        "ROCKET_POD",
        "GUN_POD",
        "LASER_GUIDED",
        "COMMAND_GUIDED"
    )

    fun fixedSelectionCopies(
        currentStore: String?,
        chosenStore: String,
        currentCopies: Int,
        requestedCopies: Int?,
        authoredCopies: Int? = null
    ): Int {
        if (authoredCopies != null) {
            require(authoredCopies in 1..MAX_COPIES)
        }
        val copies = authoredCopies ?: if (currentStore == chosenStore) currentCopies.coerceAtLeast(1) else 1
        if (requestedCopies != null && requestedCopies != copies) {
            throw IllegalArgumentException("Rack quantity cannot be edited.")
        }
        return copies
    }

    fun selectionCopies(
        currentStore: String?,
        chosenStore: String,
        currentCopies: Int,
        requestedCopies: Int?,
        authoredCopies: Int? = null,
        internal: Boolean = false
    ): Int {
        if (internal && authoredCopies == null) {
            val copies = requestedCopies ?: if (currentStore == chosenStore) currentCopies else 1
            if (copies !in 1..MAX_BAY_COPIES) {
                throw IllegalArgumentException("Invalid internal bay quantity.")
            }
            return copies
        }
        return fixedSelectionCopies(currentStore, chosenStore, currentCopies, requestedCopies, authoredCopies)
    }

    @JvmOverloads
    fun maxCopies(
        aircraftLimit: Int,
        mountLimit: Int,
        storeLimit: Int,
        category: String,
        capacity: Int,
        massKg: Double,
        maxPylonMassKg: Double,
        internal: Boolean = false,
        rackMassKg: Double = 0.0,
        selectionMassKg: Double? = null,
        fixedRackCount: Int? = null
    ): Int {
        if (internal && fixedRackCount != null && category in AUTHORED_FIXED_RACK_CATEGORIES) {
            require(fixedRackCount in 1..MAX_COPIES)
            return fixedRackCount
        }
        if (internal && category in setOf("BOMB", "CRUISE", "AIR_TO_AIR", "AIR_TO_GROUND", "LASER_GUIDED", "ANTI_RADIATION")) {
            val massCap = if (massKg > 0.0 && maxPylonMassKg.isFinite()) {
                (maxPylonMassKg / (massKg * capacity.coerceAtLeast(1))).toInt().coerceIn(1, MAX_BAY_COPIES)
            } else {
                1
            }
            return min(massCap, mountLimit.coerceIn(1, MAX_BAY_COPIES))
        }
        if (fixedRackCount != null && category in AUTHORED_FIXED_RACK_CATEGORIES) {
            require(selectionMassKg == null || (selectionMassKg.isFinite() && selectionMassKg > 0.0))
            require(fixedRackCount in 1..MAX_COPIES)
            return fixedRackCount
        }
        if (category !in FIXED_RACK_CATEGORIES) return 1
        require(selectionMassKg == null || (selectionMassKg.isFinite() && selectionMassKg > 0.0))
        return (min(aircraftLimit, min(mountLimit, storeLimit)).coerceIn(1, MAX_COPIES) / capacity.coerceAtLeast(1))
            .coerceAtLeast(1)
    }

    fun maxCopies(definition: JsonObject, mount: JsonObject, store: JsonObject): Int {
        val isInternal = mount.get("Internal")?.asBoolean == true
        val mountLimit = if (isInternal) {
            mount.get("MaxWeaponsPerPylon")?.asInt ?: definition.get("MaxWeaponsPerPylon")?.asInt ?: MAX_BAY_COPIES
        } else {
            mount.get("MaxWeaponsPerPylon")?.asInt ?: MAX_COPIES
        }
        val aircraftLimit = definition.get("MaxWeaponsPerPylon")?.asInt ?: 1
        val storeLimit = store.get("MaxPerPylon")?.asInt ?: 1
        val category = store.get("Category").asString
        val capacity = store.get("Capacity")?.asInt ?: 1
        val massKg = store.get("MassKg")?.asDouble ?: 0.0
        val maxPylonMassKg = mount.get("MaxPylonMassKg")?.asDouble
            ?: definition.get("MaxPylonMassKg")?.asDouble
            ?: Double.POSITIVE_INFINITY
        val rackMassKg = store.get("RackMassKg")?.asDouble ?: 0.0
        val selectionMassKg = store.get("SelectionMassKg")?.asDouble
        val fixedRackCount = store.get("FixedRackCount")?.asInt
        return maxCopies(
            aircraftLimit,
            mountLimit,
            storeLimit,
            category,
            capacity,
            massKg,
            maxPylonMassKg,
            isInternal,
            rackMassKg,
            selectionMassKg,
            fixedRackCount
        )
    }

    @JvmOverloads
    fun offset(copy: Int, copies: Int, spacing: Vec3, rackColumns: Int? = null): Vec3 {
        require(copies in 1..MAX_BAY_COPIES && copy in 0 until copies)
        require(rackColumns == null || rackColumns in 1..MAX_COPIES)
        if (copies == 3 && rackColumns == null) {
            return when (copy) {
                0 -> Vec3(-spacing.x * 0.5, 0.0, 0.0)
                1 -> Vec3(spacing.x * 0.5, 0.0, 0.0)
                else -> Vec3(0.0, -spacing.y, 0.0)
            }
        }
        val columns = min(copies, rackColumns ?: 3)
        val row = copy / columns
        val col = copy % columns
        val rowCount = min(columns, copies - row * columns)
        return Vec3(
            (col - (rowCount - 1) * 0.5) * spacing.x,
            -row * spacing.y,
            -row * spacing.z
        )
    }

    fun spacing(store: JsonObject): Vec3 {
        return AircraftArmamentRegistry.vector(store.get("RackSpacing")) ?: Vec3(0.6, 0.4, 0.0)
    }

    private fun registeredId(store: JsonObject): String? {
        return AircraftArmamentRegistry.stores.entries.firstOrNull { it.value == store }?.key?.toString()
    }

    @JvmOverloads
    fun layout(mount: JsonObject, store: JsonObject, copies: Int, storeId: String? = registeredId(store)): Layout {
        return AircraftStoreAttachment.layout(
            AircraftArmamentRegistry.mountPositions(mount),
            AircraftStoreAttachment.stations(mount),
            mount.has("Left"),
            mount.get("Internal")?.asBoolean == true,
            AircraftStoreAttachment.anchors(store),
            AircraftStoreAttachment.adapter(mount, store, storeId),
            copies,
            spacing(store),
            store.get("RackColumns")?.asInt,
            storeId,
            AircraftStoreAttachment.prefersAdapter(mount, store, storeId),
            only(mount, store),
            AircraftStoreAttachment.pylonAdapter(mount)
        )
    }

    fun only(mount: JsonObject, store: JsonObject): Int? {
        val positions = AircraftArmamentRegistry.storePositions(mount, store)
        return positions.takeIf { it.size < AircraftArmamentRegistry.mountPositions(mount).size }?.single()
    }

    private fun placement(mount: JsonObject, store: JsonObject, copies: Int, fired: Int, storeId: String?): Placement {
        val positions = AircraftArmamentRegistry.mountPositions(mount)
        val capacity = store.get("Capacity")?.asInt ?: 1
        require(fired in 0 until capacity * positions.size * copies)
        val isInternal = mount.get("Internal")?.asBoolean == true
        val hasStationOrAdapter = isInternal && (
            AircraftStoreAttachment.stations(mount).any { it.isNotEmpty() } ||
                AircraftStoreAttachment.adapter(mount, store, storeId) != null
            )
        val effectiveCopies = if (isInternal && !hasStationOrAdapter) 1 else copies
        val index = if (isInternal && !hasStationOrAdapter) {
            fired % positions.size
        } else {
            (fired / positions.size) % effectiveCopies * positions.size + (fired % positions.size)
        }
        return layout(mount, store, effectiveCopies, storeId).placements[index]
    }

    @JvmOverloads
    fun launchPosition(mount: JsonObject, store: JsonObject, copies: Int, fired: Int, storeId: String? = registeredId(store)): Vec3 {
        return placement(mount, store, copies, fired, storeId).point
    }

    @JvmOverloads
    fun launchOffset(mount: JsonObject, store: JsonObject, copies: Int, fired: Int, storeId: String? = registeredId(store)): Vec3 {
        val placement = placement(mount, store, copies, fired, storeId)
        return placement.launch.subtract(placement.point)
    }

    @JvmOverloads
    fun launchPoint(mount: JsonObject, store: JsonObject, copies: Int, fired: Int, storeId: String? = registeredId(store)): Vec3 {
        return placement(mount, store, copies, fired, storeId).launch
    }
}
