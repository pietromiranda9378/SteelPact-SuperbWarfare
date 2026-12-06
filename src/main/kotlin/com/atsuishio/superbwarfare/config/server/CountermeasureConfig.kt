package com.atsuishio.superbwarfare.config.server

import com.atsuishio.superbwarfare.config.buildServerConfig

object CountermeasureConfig {

    const val KINEMATIC = "kinematic"
    const val LEGACY = "legacy"

    @JvmField
    val MODEL = buildServerConfig {
        push("countermeasures")

        comment("kinematic: no flare/chaff cooldowns, built-in cartridge counts, seekers resist decoys by missile class unless")
        comment("the pilot pairs the release with a manoeuvre (power cut, beam/notch, high G). legacy: the old behaviour")
        defineInList("countermeasure_model", KINEMATIC, listOf(KINEMATIC, LEGACY))
    }

    @JvmField
    val SPLIT_DISPENSER_CHAFF_SHARE = buildServerConfig {
        comment("Aircraft with a War Thunder split dispenser (one cartridge pool for flares or chaff): the share loaded as chaff")
        defineInRange("split_dispenser_chaff_share", 0.5, 0.0, 1.0)
    }

    @JvmField
    val SEEKER_TERRAIN_MASK = buildServerConfig {
        comment("kinematic: an in-flight missile loses its lock when terrain blocks its line of sight longer than its seeker memory")
        define("seeker_terrain_mask", true)
    }

    @JvmField
    val DOPPLER_GATE_MS = buildServerConfig {
        comment("kinematic: Doppler radar seekers lose a target whose closing speed along the line of sight is below this (m/s,")
        comment("real speed; the notch fades out at twice this)")
        defineInRange("doppler_gate_speed_ms", 38.0, 1.0, 300.0)
    }

    @JvmField
    val STRICT_WARNING_HARDWARE = buildServerConfig {
        comment("When true, missile approach warnings require RWR (for radar threats) or MAW (for IR threats) hardware on the vehicle")
        define("strict_warning_hardware", true)
            .also { pop() }
    }

    @JvmStatic
    fun kinematic(): Boolean = runCatching { MODEL.get() != LEGACY }.getOrDefault(true)

    @JvmStatic
    fun splitChaffShare(): Double = runCatching { SPLIT_DISPENSER_CHAFF_SHARE.get() }.getOrDefault(0.5)

    @JvmStatic
    fun terrainMask(): Boolean = runCatching { SEEKER_TERRAIN_MASK.get() }.getOrDefault(true)

    @JvmStatic
    fun dopplerGateMs(): Double = runCatching { DOPPLER_GATE_MS.get() }.getOrDefault(38.0)

    @JvmStatic
    fun strictWarningHardware(): Boolean = runCatching { STRICT_WARNING_HARDWARE.get() }.getOrDefault(true)
}
