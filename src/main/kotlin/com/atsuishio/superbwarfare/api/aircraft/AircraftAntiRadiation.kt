package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject

object AircraftAntiRadiation {
    const val BLOCK: String = "AntiRadiation"
    const val RECEIVER_TYPE: String = "RADAR_RECEIVER"
    private val bands: Set<String> = setOf("D", "F", "I")

    @JvmStatic
    fun validateStore(store: JsonObject) {
        val raw = store.get(BLOCK) ?: return
        val categoryOk = store.get("Category")?.let {
            it.isJsonPrimitive && it.asJsonPrimitive.isString && it.asString == "ANTI_RADIATION"
        } ?: false
        require(categoryOk) { "AntiRadiation is only valid for ANTI_RADIATION stores." }

        val guidance = store.get("Guidance")
        val guidanceOk = guidance != null && guidance.isJsonObject && (
            guidance.asJsonObject.get("Mode")?.let {
                it.isJsonPrimitive && it.asJsonPrimitive.isString && it.asString == "ANTI_RADIATION"
            } ?: false
        )
        require(guidanceOk) { "AntiRadiation requires ANTI_RADIATION guidance." }

        require(raw.isJsonObject && raw.asJsonObject.keySet() == setOf("RadarBand", "ReceiverType")) {
            "AntiRadiation requires exactly RadarBand and ReceiverType."
        }

        val block = raw.asJsonObject
        block.get("RadarBand").let {
            require(it.isJsonPrimitive && it.asJsonPrimitive.isString && bands.contains(it.asString)) {
                "Anti-radiation receiver band must be D, F or I."
            }
        }
        block.get("ReceiverType").let {
            require(it.isJsonPrimitive && it.asJsonPrimitive.isString && it.asString == RECEIVER_TYPE) {
                "Anti-radiation equipment requires RADAR_RECEIVER."
            }
        }
    }

    @JvmStatic
    fun receiverSupported(missile: JsonObject, receiverStores: Iterable<JsonObject>): Boolean {
        if (!missile.has(BLOCK)) return true
        if (runCatching { validateStore(missile) }.isFailure) return false

        val band = missile.getAsJsonObject(BLOCK).get("RadarBand").asString
        return receiverStores.any { receiver ->
            runCatching {
                AircraftElectronicSupport.validateStore(receiver)
                receiver.get("Category")?.asString == "ELECTRONIC_SUPPORT" &&
                    receiver.getAsJsonObject("ElectronicSupport")?.let {
                        it.get("Type").asString == RECEIVER_TYPE &&
                            it.getAsJsonArray("Bands").any { value -> value.asString == band }
                    } == true
            }.getOrDefault(false)
        }
    }
}
