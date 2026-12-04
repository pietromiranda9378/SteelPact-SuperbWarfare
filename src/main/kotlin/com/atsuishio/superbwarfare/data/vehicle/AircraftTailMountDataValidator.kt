package com.atsuishio.superbwarfare.data.vehicle

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

object AircraftTailMountDataValidator {
    private val SURFACE_KEYS = setOf("Id", "Kind", "Sections", "Mount", "Carriers")

    private val json = Json {
        isLenient = true
        allowTrailingComma = true
        allowSpecialFloatingPointValues = true
    }

    private const val RULE =
        "Every surface of Kind ELEVATOR states \"Mount\": \"FUSELAGE\", or \"FIN\" with \"Carriers\", the fin sections (\"<RUDDER surface id>_<section>\", from section 0 upward on one fin) that carry it; SBW assumes nothing for a tailplane that does not say what carries it"

    @JvmStatic
    fun validate(vehicleId: String, file: String, text: String, layout: AircraftDamageLayout?) {
        val found = unknownKeys(text) + problems(layout)
        require(found.isEmpty()) {
            "Vehicle data $file (vehicle $vehicleId): ${found.joinToString("; ")}. $RULE"
        }
    }

    @JvmStatic
    fun unknownKeys(text: String): List<String> {
        val root = json.parseToJsonElement(text) as? JsonObject
            ?: throw IllegalArgumentException("Vehicle data is not a JSON object")
        val layout = root["AircraftDamageLayout"]
        if (layout == null || layout is JsonNull) return emptyList()
        val layoutObj = layout as? JsonObject ?: return emptyList()
        val surfaces = layoutObj["Surfaces"] ?: return emptyList()
        if (surfaces is JsonNull) return emptyList()
        if (surfaces !is JsonArray) {
            return listOf("AircraftDamageLayout.Surfaces is not a list")
        }

        val found = ArrayList<String>()
        surfaces.forEachIndexed { index, element ->
            val surface = element as? JsonObject
            if (surface == null) {
                found.add("AircraftDamageLayout.Surfaces[$index] is not an object")
            } else {
                for (key in surface.keys) {
                    if (key !in SURFACE_KEYS) {
                        found.add(
                            "AircraftDamageLayout.Surfaces[$index] has the unknown key \"$key\" (a surface has ${SURFACE_KEYS.joinToString(", ")})"
                        )
                    }
                }
            }
        }
        return found
    }

    @JvmStatic
    fun problems(layout: AircraftDamageLayout?): List<String> {
        if (layout == null) return emptyList()

        val found = ArrayList<String>()
        val finSections = LinkedHashMap<String, Pair<String, Int>>()

        for (surface in layout.surfaces) {
            if (surface.kind == "RUDDER") {
                for (index in surface.sections.indices) {
                    finSections["${surface.id}_$index"] = surface.id to index
                }
            }
        }

        layout.surfaces.forEachIndexed { index, surface ->
            val at = "AircraftDamageLayout.Surfaces[$index] (Id \"${surface.id}\", Kind \"${surface.kind}\")"
            val mount = surface.mount
            val carriers = surface.carriers
            if (surface.kind != "ELEVATOR") {
                if (mount != null) {
                    found.add("$at.Mount is only allowed on a surface of Kind ELEVATOR")
                }
                if (carriers != null) {
                    found.add("$at.Carriers is only allowed on a surface of Kind ELEVATOR")
                }
            } else if (mount == null) {
                found.add("$at.Mount is missing")
            } else if (mount == "FUSELAGE") {
                if (carriers != null) {
                    found.add("$at.Carriers is not allowed with Mount \"FUSELAGE\"")
                }
            } else if (mount == "FIN") {
                found.addAll(carrierProblems("$at.Carriers", carriers, finSections))
            } else {
                found.add("$at.Mount \"$mount\" is neither \"FUSELAGE\" nor \"FIN\"")
            }
        }

        return found
    }

    private fun carrierProblems(
        at: String,
        carriers: List<String>?,
        finSections: Map<String, Pair<String, Int>>,
    ): List<String> {
        if (carriers == null) {
            return listOf("$at is missing: Mount \"FIN\" names the fin sections that carry the surface")
        }
        if (carriers.isEmpty()) {
            return listOf("$at is empty: Mount \"FIN\" names the fin sections that carry the surface")
        }

        val found = ArrayList<String>()
        val known = if (finSections.isEmpty()) {
            "this aircraft has no RUDDER surface"
        } else {
            "the RUDDER sections are ${finSections.keys.joinToString(", ")}"
        }
        val seen = HashSet<String>()
        carriers.forEachIndexed { index, carrier ->
            if (!seen.add(carrier)) {
                found.add("$at[$index] \"$carrier\" is listed twice")
            } else if (carrier !in finSections) {
                found.add("$at[$index] \"$carrier\" names no section of a RUDDER surface ($known)")
            }
        }
        if (found.isNotEmpty()) return found

        val fins = carriers.map { finSections.getValue(it).first }.distinct()
        if (fins.size > 1) {
            return listOf(
                "$at names sections of ${fins.size} fins (${fins.joinToString(", ")}): one surface is carried by one fin"
            )
        }

        val sections = carriers.map { finSections.getValue(it).second }.sorted()
        return if (sections != sections.indices.toList()) {
            listOf(
                "$at ${carriers.joinToString(", ", "[", "]")} must run from section 0 of ${fins.single()} upward without a gap (a broken fin section takes the ones above it)"
            )
        } else {
            emptyList()
        }
    }
}
