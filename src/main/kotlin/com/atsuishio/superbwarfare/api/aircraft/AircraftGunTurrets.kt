package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation

object AircraftGunTurrets {
    const val CATEGORY: String = "GUN_TURRET"
    const val DEFAULTS: String = "DefaultSelections"
    private val STORE_KEYS: Set<String> = setOf("Schema", "Name", "Category", "Capacity", "MaxPerPylon")

    @JvmStatic
    fun isTurret(store: JsonObject?): Boolean {
        return store?.get("Category")?.takeIf { it.isJsonPrimitive }?.asString == CATEGORY
    }

    fun validateStore(store: JsonObject) {
        if (!isTurret(store)) return
        val extra = store.keySet() - STORE_KEYS
        require(extra.isEmpty()) { "A GUN_TURRET fit is part of the airframe and carries no $extra." }
        require(store.get("Capacity")?.asInt == 1 && store.get("MaxPerPylon")?.asInt == 1) {
            "A GUN_TURRET fit is one turret: Capacity and MaxPerPylon are 1."
        }
    }

    fun defaults(definition: JsonObject): Map<String, String> {
        val raw = definition.get(DEFAULTS) ?: return emptyMap()
        require(raw.isJsonObject && raw.asJsonObject.size() <= 16) {
            "DefaultSelections is an object of at most 16 stations."
        }
        return raw.asJsonObject.entrySet().associate { (station, fit) ->
            require(
                fit.isJsonPrimitive &&
                    fit.asJsonPrimitive.isString &&
                    fit.asString.length <= 128 &&
                    ResourceLocation.tryParse(fit.asString) != null
            ) { "DefaultSelections.$station is a store id." }
            station to fit.asString
        }
    }

    fun validateArmament(definition: JsonObject, stores: (String) -> JsonObject?) {
        val mounts = AircraftArmamentRegistry.mounts(definition).associateBy { it.get("Id").asString }
        val turretStations = LinkedHashSet<String>()
        for ((station, mount) in mounts) {
            val allowed = (mount.getAsJsonArray("AllowedStores") ?: JsonArray()).map { it.asString }
            val fits = allowed.filter { isTurret(stores(it)) }
            if (fits.isEmpty()) continue
            turretStations.add(station)
            require(fits.size == allowed.size) {
                "Turret station $station takes only GUN_TURRET fits, not ${allowed - fits.toSet()}."
            }
            require(mount.has("Position") && mount.get("Internal")?.asBoolean != true) {
                "Turret station $station is one external single station."
            }
            val nativeIds = mount.getAsJsonObject("NativeWeaponIds")
            for (fit in fits) {
                require(nativeIds != null && nativeIds.has(fit)) {
                    "Turret fit $fit on $station names no guns in NativeWeaponIds."
                }
            }
        }
        val defaults = defaults(definition)
        require(defaults.keys == turretStations) {
            "DefaultSelections must name exactly the turret stations $turretStations, not ${defaults.keys}."
        }
        for ((station, fit) in defaults) {
            val allowed = mounts.getValue(station).getAsJsonArray("AllowedStores")
            require(allowed.any { it.asString == fit }) {
                "DefaultSelections.$station: $fit is not one of the station's fits."
            }
        }
    }
}
