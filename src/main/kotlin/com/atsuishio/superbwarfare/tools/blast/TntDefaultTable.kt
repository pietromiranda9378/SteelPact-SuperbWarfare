package com.atsuishio.superbwarfare.tools.blast

import com.google.gson.JsonElement

object TntDefaultTable {
    const val MAX_KG = 100000.0

    @JvmStatic
    fun parse(json: JsonElement): Map<String, Double> {
        require(json.isJsonObject) { "TNT defaults must be a JSON object" }
        val entriesElement = json.asJsonObject.get("entries") ?: return emptyMap()
        require(entriesElement.isJsonObject) { "\"entries\" must be an object" }

        val result = LinkedHashMap<String, Double>()
        for ((key, value) in entriesElement.asJsonObject.entrySet()) {
            require(key.isNotBlank() && key.length <= 256) { "Invalid TNT defaults key '$key'" }
            if (value == null || value.isJsonNull) continue
            require(value.isJsonPrimitive && value.asJsonPrimitive.isNumber) {
                "TNT default for $key must be a number"
            }
            val kg = value.asDouble
            require(kg.isFinite() && kg in 0.0..MAX_KG) {
                "TNT default for $key must be within 0..$MAX_KG kg"
            }
            if (kg > 0.0) {
                result[key] = kg
            }
        }
        return result
    }

    @JvmStatic
    fun configuredOrTable(configValue: Double, tableValue: Double?): Double =
        if (configValue.isFinite() && configValue >= 0.0) {
            configValue.coerceAtMost(MAX_KG)
        } else {
            tableValue ?: 0.0
        }
}
