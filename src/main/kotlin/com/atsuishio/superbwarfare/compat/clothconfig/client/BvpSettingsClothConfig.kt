package com.atsuishio.superbwarfare.compat.clothconfig.client

import com.atsuishio.superbwarfare.config.client.BvpSettingsConfig
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.network.chat.Component

object BvpSettingsClothConfig {
    fun init(root: ConfigBuilder, entryBuilder: ConfigEntryBuilder) {
        val category = root.getOrCreateCategory(Component.translatable("config.superbwarfare.client.bvp_settings"))

        category.addEntry(
            entryBuilder
                .startEnumSelector(
                    Component.translatable("config.superbwarfare.client.bvp_settings.cockpit_instruments"),
                    BvpSettingsConfig.InstrumentMode::class.java,
                    BvpSettingsConfig.COCKPIT_INSTRUMENTS.get()
                )
                .setDefaultValue(BvpSettingsConfig.InstrumentMode.ACTIVE)
                .setEnumNameProvider(::modeName)
                .setSaveConsumer { BvpSettingsConfig.COCKPIT_INSTRUMENTS.set(it) }
                .setTooltip(Component.translatable("config.superbwarfare.client.bvp_settings.cockpit_instruments.des"))
                .build()
        )

        category.addEntry(
            entryBuilder
                .startEnumSelector(
                    Component.translatable("config.superbwarfare.client.bvp_settings.hud_gunsight"),
                    BvpSettingsConfig.InstrumentMode::class.java,
                    BvpSettingsConfig.HUD_GUNSIGHT.get()
                )
                .setDefaultValue(BvpSettingsConfig.InstrumentMode.ACTIVE)
                .setEnumNameProvider(::modeName)
                .setSaveConsumer { BvpSettingsConfig.HUD_GUNSIGHT.set(it) }
                .setTooltip(Component.translatable("config.superbwarfare.client.bvp_settings.hud_gunsight.des"))
                .build()
        )
    }

    private fun modeName(mode: Enum<*>): Component {
        return Component.translatable(
            if (mode == BvpSettingsConfig.InstrumentMode.STATIC) {
                "config.superbwarfare.client.bvp_settings.static"
            } else {
                "config.superbwarfare.client.bvp_settings.active"
            }
        )
    }
}
