package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3
import kotlin.math.acos
import kotlin.math.min

object AircraftHelmetSight {
    const val SIGHT: String = "HelmetSight"
    const val STORE_LIMIT: String = "HelmetOffBoresightDegrees"
    const val ENGAGE_DEGREES: Double = 2.0
    const val ACQUIRE_CONE_DEGREES: Double = 4.0
    const val TRACK_CONE_DEGREES: Double = 8.0
    const val STALE_TICKS: Long = 10L
    const val REPORT_INTERVAL_TICKS: Long = 2L

    @JvmStatic
    fun sight(definition: JsonObject?): Sight? {
        return runCatching {
            val raw = definition?.getAsJsonObject(SIGHT) ?: return null
            Sight(raw.get("Name").asString, raw.get("MaxOffBoresightDegrees").asDouble)
        }.getOrNull()
    }

    @JvmStatic
    fun missileLimit(store: JsonObject?): Double? {
        val value = runCatching {
            if (store?.get("Category")?.asString != "AIR_TO_AIR") return null
            store.getAsJsonObject("Guidance")?.get(STORE_LIMIT)?.asDouble
        }.getOrNull()
        return value?.takeIf { it.isFinite() && it > 0.0 }
    }

    @JvmStatic
    fun limit(definition: JsonObject?, store: JsonObject?): Double? {
        val aircraft = sight(definition)?.maxOffBoresightDegrees ?: return null
        val missile = missileLimit(store) ?: return null
        return min(aircraft, missile)
    }

    fun validateSight(definition: JsonObject) {
        val raw = definition.get(SIGHT) ?: return
        require(raw.isJsonObject) { "HelmetSight must be an object" }
        val sight = raw.asJsonObject
        val nameLength = sight.get("Name")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
            ?.length
        require(nameLength != null && nameLength in 1..32) {
            "HelmetSight.Name must be 1-32 characters"
        }
        val maxDeg = sight.get("MaxOffBoresightDegrees")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?.asDouble
        require(maxDeg != null && maxDeg.isFinite() && maxDeg in 15.0..120.0) {
            "HelmetSight.MaxOffBoresightDegrees must be 15-120"
        }
    }

    fun validateStore(store: JsonObject) {
        val guidance = store.getAsJsonObject("Guidance") ?: return
        val raw = guidance.get(STORE_LIMIT) ?: return
        require(raw.isJsonPrimitive && raw.asJsonPrimitive.isNumber) {
            "HelmetOffBoresightDegrees must be a number"
        }
        val value = raw.asDouble
        require(value.isFinite() && value in 15.0..90.0) {
            "HelmetOffBoresightDegrees must be 15-90"
        }
        require(store.get("Category")?.asString == "AIR_TO_AIR") {
            "Only air-to-air seekers take a helmet cue"
        }
    }

    @JvmStatic
    fun angleDegrees(a: Vec3, b: Vec3): Double {
        val la = a.length()
        val lb = b.length()
        if (la < 1.0E-9 || lb < 1.0E-9) return 180.0
        return Math.toDegrees(acos((a.dot(b) / (la * lb)).coerceIn(-1.0, 1.0)))
    }

    @JvmStatic
    fun cueing(nose: Vec3, view: Vec3, limit: Double): Boolean {
        return angleDegrees(nose, view) in ENGAGE_DEGREES..limit
    }

    @JvmStatic
    fun line(nose: Vec3, view: Vec3?, toTarget: Vec3?, limit: Double, storeCone: Double): Line? {
        val cue = view?.takeIf { cueing(nose, it, limit) }?.normalize()
        val held = toTarget?.takeIf { it.lengthSqr() > 1.0E-12 && angleDegrees(nose, it) <= limit }?.normalize()
        return if (held == null || (cue != null && angleDegrees(cue, held) > TRACK_CONE_DEGREES)) {
            cue?.let { Line(it, ACQUIRE_CONE_DEGREES, true) }
        } else {
            Line(held, storeCone.coerceIn(1.0, 60.0), false)
        }
    }

    data class Line(val forward: Vec3, val coneDegrees: Double, val cue: Boolean = false)

    data class Sight(val name: String, val maxOffBoresightDegrees: Double)
}
