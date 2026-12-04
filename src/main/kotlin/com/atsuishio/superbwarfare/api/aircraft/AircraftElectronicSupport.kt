package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject

object AircraftElectronicSupport {
    const val CATEGORY: String = "ELECTRONIC_SUPPORT"
    const val BLOCK: String = "ElectronicSupport"
    private val bands: Set<String> = setOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M")

    fun validateStore(store: JsonObject) {
        require((store.get("Category")?.asString == CATEGORY) == store.has(BLOCK)) {
            "An electronic support store needs ElectronicSupport metadata."
        }
        val raw = store.get(BLOCK) ?: return
        require(store.has("Model") && store.has("Texture")) {
            "Electronic support equipment needs its physical model."
        }
        require(raw.isJsonObject)
        val block = raw.asJsonObject
        require(block.keySet() == setOf("Type", "Bands"))
        require(block.get("Type")?.asString == "RADAR_RECEIVER")
        val receiverBands = checkNotNull(block.getAsJsonArray("Bands")) { "Receiver bands are required" }
        require(
            receiverBands.size() in 1..bands.size &&
                receiverBands.all { it.isJsonPrimitive && it.asJsonPrimitive.isString && it.asString in bands }
        )
        require(receiverBands.map { it.asString }.distinct().size == receiverBands.size())
        val forbidden = listOf(
            "TargetingPod",
            "AnyPylon",
            "Guidance",
            "FuelTank",
            "CommandGuidance",
            "Flight",
            "Bomb",
            "ProjectileProfile",
            "LaunchGunProfile",
            "GunProfile",
            "AmmoItem",
        )
        require(forbidden.none { store.has(it) }) {
            "Electronic support equipment cannot supply an optical, fuel or firing payload."
        }
    }
}
