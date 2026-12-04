package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject

object AircraftMountGearInterlock {
    const val KEY: String = "RequiresRetractedGear"

    fun required(mount: JsonObject): Boolean {
        return mount.get(KEY)?.asBoolean == true
    }
}
