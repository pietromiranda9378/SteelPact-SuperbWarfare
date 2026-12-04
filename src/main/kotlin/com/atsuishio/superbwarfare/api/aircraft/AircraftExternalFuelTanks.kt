package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3
import java.math.BigDecimal

object AircraftExternalFuelTanks {
    const val CATEGORY: String = "FUEL_TANK"
    const val KEY: String = "FuelTank"
    const val MAX_CAPACITY_LITRES: Double = 100000.0
    const val JETTISON_ACTION: String = "superbwarfare:jettison_stores"
    const val AFTERBURNER_SECONDS_PER_1000L: Double = 18.0
    const val MAX_EXTRA_AFTERBURNER_SECONDS: Double = 360.0
    private val RESOURCE_ID: Regex = Regex("[a-z0-9_.-]+:[a-z0-9/._-]+")
    private val INCOMPATIBLE: Set<String> = setOf(
        "Guidance",
        "TargetingPod",
        "ElectronicSupport",
        "CommandGuidance",
        "Flight",
        "Bomb",
        "ProjectileProfile",
        "LaunchGunProfile",
        "GunProfile",
        "AmmoItem",
        "Damage",
        "BlastDamage",
        "BlastRadius",
        "EnergyCost",
        "FireRate",
        "AnyPylon",
    )

    @JvmStatic
    fun validateStore(store: JsonObject) {
        val category = store.get("Category")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
        require((category == CATEGORY) == store.has(KEY)) {
            "Only FUEL_TANK stores carry a required FuelTank block."
        }
        if (category != CATEGORY) return

        require(INCOMPATIBLE.none { store.has(it) }) {
            "External fuel tanks cannot carry firing or sensor definitions."
        }
        for (key in listOf("Model", "Texture")) {
            val value = store.get(key)
            val valid = value != null &&
                value.isJsonPrimitive &&
                value.asJsonPrimitive.isString &&
                value.asString.length <= 128 &&
                RESOURCE_ID.matches(value.asString)
            require(valid) { "Fuel tank $key requires a resource ID." }
        }
        val capacity = store.get("Capacity")
        if (capacity != null) {
            require(
                capacity.isJsonPrimitive &&
                    capacity.asJsonPrimitive.isNumber &&
                    capacity.asBigDecimal.compareTo(BigDecimal.ONE) == 0
            ) { "Fuel tank Capacity is one physical item, not an ammunition count." }
        }
        val block = store.get(KEY)
        require(block.isJsonObject && block.asJsonObject.keySet() == setOf("CapacityLitres")) {
            "FuelTank requires only CapacityLitres."
        }
        val litresEl = block.asJsonObject.get("CapacityLitres")
        require(litresEl.isJsonPrimitive && litresEl.asJsonPrimitive.isNumber) {
            "CapacityLitres must be numeric."
        }
        val litres = litresEl.asDouble
        require(litres.isFinite() && litres > 0.0 && litres <= MAX_CAPACITY_LITRES) {
            "Invalid external fuel capacity."
        }
    }

    @JvmStatic
    fun capacityLitres(store: JsonObject): Double {
        validateStore(store)
        val category = store.get("Category")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
        return if (category == CATEGORY) {
            store.getAsJsonObject(KEY).get("CapacityLitres").asDouble
        } else {
            0.0
        }
    }

    @JvmStatic
    fun carriedCapacityLitres(
        storesByMount: Map<String, JsonObject>,
        physicalCountsByMount: Map<String, Int>,
    ): Double {
        require(physicalCountsByMount.keys.all { storesByMount.containsKey(it) }) {
            "Tank count refers to an unknown fitted mount."
        }
        var total = 0.0
        for ((mountId, store) in storesByMount) {
            val litres = capacityLitres(store)
            if (litres == 0.0) continue
            val count = physicalCountsByMount[mountId]
                ?: throw IllegalArgumentException("Missing physical tank count for $mountId.")
            require(count in 0..32) { "Invalid physical tank count for $mountId." }
            total += litres * count
            require(total.isFinite()) { "Carried fuel capacity overflow." }
        }
        return total
    }

    @JvmStatic
    fun extraAfterburnerSeconds(litres: Double): Double {
        if (!litres.isFinite() || litres <= 0.0) return 0.0
        return (litres / 1000.0 * AFTERBURNER_SECONDS_PER_1000L).coerceIn(0.0, MAX_EXTRA_AFTERBURNER_SECONDS)
    }

    @JvmStatic
    fun fuelBurnMultiplier(litres: Double): Double {
        if (!litres.isFinite() || litres <= 0.0) return 1.0
        return 1.0 / (1.0 + (litres / 2500.0).coerceAtMost(1.5))
    }

    @JvmStatic
    fun carriedLitres(
        definition: JsonObject,
        selections: (String) -> String?,
        store: (String) -> JsonObject?,
        detached: (Vec3) -> Boolean,
    ): Double {
        val storesByMount = LinkedHashMap<String, JsonObject>()
        val countsByMount = LinkedHashMap<String, Int>()
        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            val mountId = mount.get("Id").asString
            val storeId = selections(mountId) ?: continue
            val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == storeId } == true
            if (!allowed) continue
            val fitted = store(storeId) ?: continue
            val category = fitted.get("Category")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString
            if (category != CATEGORY) continue

            val positions = AircraftArmamentRegistry.mountPositions(mount)
            val active = AircraftArmamentRegistry.storePositions(mount, fitted).count { index ->
                !detached(positions[index])
            }
            if (active > 0) {
                storesByMount[mountId] = fitted
                countsByMount[mountId] = active
            }
        }
        return if (storesByMount.isEmpty()) 0.0 else carriedCapacityLitres(storesByMount, countsByMount)
    }
}
