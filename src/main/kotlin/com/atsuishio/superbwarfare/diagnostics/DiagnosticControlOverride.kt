package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.io.File
import java.util.Arrays

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object DiagnosticControlOverride {
    private const val REQUEST: String = "diagnostic-controls.request"
    private const val POLL_TICKS: Int = 10
    private var poll: Int = 0
    private var values: DoubleArray? = null

    @JvmStatic
    fun current(): DoubleArray? = values

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent) {
        if (event.phase != Phase.END) return
        poll++
        if (poll < POLL_TICKS) return
        poll = 0

        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
            values = null
            return
        }

        val file = File(Minecraft.getInstance().gameDirectory, REQUEST)
        val next = if (!file.isFile) {
            null
        } else {
            runCatching {
                val parts = file.readText()
                    .trim()
                    .split(Regex("\\s+"))
                    .map { it.toDouble().coerceIn(-1.0, 1.0) }
                DoubleArray(3) { index -> parts.getOrElse(index) { 0.0 } }
            }.getOrNull()
        }

        if ((next == null) != (values == null) || (next != null && !Arrays.equals(next, values))) {
            Mod.LOGGER.info("Diagnostic control override: {}", next?.joinToString(" ") ?: "off")
        }
        values = next
    }
}
