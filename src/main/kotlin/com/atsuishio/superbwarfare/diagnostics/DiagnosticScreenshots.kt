package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import net.minecraft.client.Minecraft
import net.minecraft.client.Screenshot
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.io.File

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object DiagnosticScreenshots {
    private const val REQUEST: String = "diagnostic-screenshot.request"
    private const val POLL_TICKS: Int = 4
    private var burst: Burst? = null
    private var poll: Int = 0

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent) {
        if (event.phase != Phase.END) return
        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return

        val mc = Minecraft.getInstance()
        val active = burst
        if (active != null) {
            step(mc, active)
            return
        }

        poll++
        if (poll < POLL_TICKS) return
        poll = 0

        val file = File(mc.gameDirectory, REQUEST)
        if (!file.isFile) return

        val parts = runCatching {
            file.readText().trim().split(Regex("\\s+"))
        }.getOrElse { emptyList() }
        file.delete()

        val prefix = parts.getOrNull(0)?.takeIf { Regex("[A-Za-z0-9_-]{1,40}").matches(it) } ?: return
        val delay = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 200) ?: 0
        val remaining = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 40) ?: 1
        val interval = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 40) ?: 2

        burst = Burst(prefix, delay, remaining, interval)
        Mod.LOGGER.info("Diagnostic screenshot burst requested: {}", parts.joinToString(" "))
    }

    private fun step(mc: Minecraft, active: Burst) {
        if (active.delay > 0) {
            active.delay--
            return
        }
        val name = "${active.prefix}-${active.index.toString().padStart(2, '0')}.png"
        Screenshot.grab(mc.gameDirectory, name, mc.mainRenderTarget) {}
        Mod.LOGGER.info("Diagnostic screenshot {} particles={}", name, mc.particleEngine.countParticles())
        active.index++
        active.remaining--
        if (active.remaining <= 0) {
            burst = null
        } else {
            active.delay = active.interval - 1
        }
    }

    private class Burst(
        val prefix: String,
        var delay: Int,
        var remaining: Int,
        val interval: Int,
        var index: Int = 0
    )
}
