package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.io.File

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object DiagnosticHeldKeys {
    private const val REQUEST: String = "diagnostic-keys.request"
    private const val POLL_TICKS: Int = 2
    private var poll: Int = 0
    private var held: Set<String> = emptySet()

    @JvmStatic
    fun isHeld(mapping: KeyMapping): Boolean {
        return held.isNotEmpty() && mapping.name in held
    }

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent) {
        if (event.phase != Phase.START) return
        poll++
        if (poll < POLL_TICKS) return
        poll = 0

        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
            held = emptySet()
            return
        }

        val file = File(Minecraft.getInstance().gameDirectory, REQUEST)
        val next = if (!file.isFile) {
            emptySet()
        } else {
            runCatching {
                file.readText()
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .toSet()
            }.getOrElse { emptySet() }
        }

        if (next != held) {
            Mod.LOGGER.info(
                "Diagnostic held keys: {}",
                if (next.isEmpty()) "none" else next.joinToString(" ")
            )
        }
        held = next
    }
}
