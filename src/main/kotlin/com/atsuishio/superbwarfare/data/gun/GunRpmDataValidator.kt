package com.atsuishio.superbwarfare.data.gun

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

object GunRpmDataValidator {
    const val MIN_RPM: Int = 1
    const val MAX_RPM: Int = 114514

    private val json = Json {
        isLenient = true
        allowTrailingComma = true
        allowSpecialFloatingPointValues = true
    }

    private const val RULE =
        "Every weapon states its fire rate as \"RPM\": a whole number of rounds per minute from 1 to 114514; SBW no longer assumes 600 or clamps the value"

    @JvmStatic
    fun validateGun(file: String, text: String) {
        val element = json.parseToJsonElement(text)
        val obj = element as? JsonObject
            ?: throw IllegalArgumentException("Gun data $file is not a JSON object")
        val found = problems(obj)
        require(found.isEmpty()) {
            "Gun data $file: ${found.joinToString("; ")}. $RULE"
        }
    }

    @JvmStatic
    fun validateVehicleWeapons(file: String, weapons: Map<String, JsonObject>) {
        val found = weapons.flatMap { (name, weapon) ->
            problems(weapon).map { problem -> "weapon '$name' $problem" }
        }
        require(found.isEmpty()) {
            "Vehicle data $file: ${found.joinToString("; ")}. $RULE"
        }
    }

    @JvmStatic
    fun problems(weapon: JsonObject): List<String> {
        val found = ArrayList<String>(1)
        val rpm = weapon["RPM"]
        if (rpm == null) {
            found.add("declares no RPM")
        } else {
            rateProblem(rpm)?.let { found.add("RPM $it") }
        }

        entries(weapon["AmmoType"]).forEachIndexed { index, entry ->
            overrideRpm(entry)?.let { rpmElement ->
                rateProblem(rpmElement)?.let { problem ->
                    found.add("AmmoType[$index] Override RPM $problem")
                }
            }
        }

        entries(weapon["AvailableFireModes"]).forEachIndexed { index, entry ->
            overrideRpm(entry)?.let { rpmElement ->
                rateProblem(rpmElement)?.let { problem ->
                    found.add("AvailableFireModes[$index] Override RPM $problem")
                }
            }
        }

        return found
    }

    private fun overrideRpm(entry: JsonElement): JsonElement? {
        val overrideObj = (entry as? JsonObject)?.get("Override") as? JsonObject ?: return null
        return overrideObj["RPM"]
    }

    private fun entries(element: JsonElement?): List<JsonElement> {
        return when (element) {
            null -> emptyList()
            is JsonArray -> element
            else -> listOf(element)
        }
    }

    private fun rateProblem(value: JsonElement): String? {
        val primitive = value as? JsonPrimitive
        if (primitive == null || primitive.isString) {
            return "$value is not a number"
        }
        val whole = primitive.content.toLongOrNull()
            ?: return "${primitive.content} is not a whole number"
        return if (whole in MIN_RPM.toLong()..MAX_RPM.toLong()) {
            null
        } else {
            "$whole is outside $MIN_RPM..$MAX_RPM"
        }
    }
}
