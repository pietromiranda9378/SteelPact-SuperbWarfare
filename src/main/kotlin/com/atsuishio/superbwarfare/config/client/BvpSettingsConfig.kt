package com.atsuishio.superbwarfare.config.client

import com.atsuishio.superbwarfare.config.buildClientConfig

object BvpSettingsConfig {

    enum class InstrumentMode {
        ACTIVE,
        STATIC,
    }

    @JvmField
    val COCKPIT_INSTRUMENTS = buildClientConfig {
        push("bvp_settings")

        comment("ACTIVE: dials, lamps and screens work. STATIC: they show a fixed picture and cost next to nothing")
        defineEnum("cockpit_instruments", InstrumentMode.ACTIVE)
    }

    @JvmField
    val HUD_GUNSIGHT = buildClientConfig {
        comment("ACTIVE: HUD and gunsight symbols work. STATIC: they show a fixed picture and cost next to nothing")
        defineEnum("hud_gunsight", InstrumentMode.ACTIVE)
            .also { pop() }
    }

    @JvmStatic
    fun instrumentsStatic(): Boolean = COCKPIT_INSTRUMENTS.get() == InstrumentMode.STATIC

    @JvmStatic
    fun hudStatic(): Boolean = HUD_GUNSIGHT.get() == InstrumentMode.STATIC
}
