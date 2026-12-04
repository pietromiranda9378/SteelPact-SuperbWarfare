package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import java.util.Locale

object AircraftGuidanceLabels {
    fun mode(store: JsonObject): String {
        store.getAsJsonObject("Guidance")?.let { guidance ->
            val label = guidance.get("Presentation")?.asString ?: guidance.get("Mode")?.asString
            if (label != null) return label
        }
        return store.getAsJsonObject("CommandGuidance")?.get("Mode")?.asString
            ?: store.getAsJsonObject("Bomb")?.get("Mode")?.asString
            ?: when (store.get("Category")?.asString) {
                "LASER_GUIDED" -> "LASER"
                "CRUISE" -> "GPS"
                "BOMB", "ROCKET_POD" -> "DUMB"
                "TARGETING_POD" -> "DESIGNATOR"
                else -> ""
            }
    }

    fun shortLabel(mode: String): String = short(mode)

    fun short(mode: String): String {
        return when (mode.uppercase(Locale.ROOT)) {
            "INFRARED", "GROUND_INFRARED" -> "IR"
            "SEMI_ACTIVE_RADAR" -> "SARH"
            "ACTIVE_RADAR", "ACTIVE_SURFACE_RADAR" -> "ARH"
            "ANTI_RADIATION" -> "ARM"
            "LASER", "LASER_GUIDED" -> "LASER"
            "GPS", "GPS_GUIDED", "CRUISE" -> "GPS"
            "FIRE_AND_FORGET" -> "F&F"
            "DUMB", "UNGUIDED" -> "DUMB"
            "DESIGNATOR" -> "TGP"
            else -> mode.uppercase(Locale.ROOT).take(8)
        }
    }

    fun description(mode: String): String {
        return when (val label = short(mode)) {
            "IR" -> "Infrared homing"
            "SARH" -> "Semi-active radar homing"
            "ARH" -> "Active radar homing"
            "ARM" -> "Passive radar homing"
            "LASER" -> "Laser guided"
            "GPS" -> "GPS guided"
            "TV" -> "TV seeker · steer through the seeker view"
            "SACLOS" -> "Command guided · keep sight on target"
            "MCLOS" -> "Manual command · arrow keys steer"
            "F&F" -> "Fire and forget"
            "DUMB" -> "Unguided"
            "TGP" -> "Targeting pod · sensor view and laser designator"
            "" -> "Direct fire"
            else -> label
        }
    }
}
