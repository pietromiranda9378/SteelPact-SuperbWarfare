package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.client.particle.FxLights
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.io.File

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object FxPreview {
    private const val REQUEST: String = "diagnostic-fx.request"

    @Volatile
    @JvmStatic
    var engine: Engine? = null
        private set

    private var poll: Int = 0
    private val probes = ArrayList<Probe>()

    @SubscribeEvent
    fun onClientTick(event: ClientTickEvent) {
        if (event.phase != Phase.END) return

        probes.removeIf { p ->
            FxLights.sustain(p.key, p.x, p.y, p.z, p.radius, p.level, p.boost, 1.0f, 0.55f, 0.25f)
            p.ticks--
            p.ticks <= 0
        }

        poll++
        if (poll < 4) return
        poll = 0

        if (!DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) return

        readLights()
        val file = File(Minecraft.getInstance().gameDirectory, REQUEST)
        if (!file.isFile) return

        val parts = runCatching {
            file.readText().trim().split(Regex("\\s+"))
        }.getOrElse { emptyList() }
        file.delete()

        engine = when (parts.getOrNull(0)) {
            "dry" -> Engine(parts.getOrNull(1)?.toDoubleOrNull()?.coerceIn(0.0, 1.0) ?: 1.0, false)
            "ab" -> Engine(1.0, true)
            else -> null
        }
        Mod.LOGGER.info("FX preview: {}", parts.joinToString(" "))
    }

    private fun readLights() {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val file = File(mc.gameDirectory, "diagnostic-light.request")
        if (!file.isFile) return

        val lines = runCatching { file.readLines() }.getOrElse { emptyList() }
        file.delete()

        for (line in lines) {
            val p = line.trim().split(Regex("\\s+"))
            if (p.firstOrNull() == "off") {
                probes.clear()
                continue
            }
            val v = p.mapNotNull { it.toDoubleOrNull() }
            if (v.size >= 6) {
                probes.add(
                    Probe(
                        83562883710976L or (probes.size.toLong() + 1L),
                        player.x + v[0],
                        player.y + v[1],
                        player.z + v[2],
                        v[3],
                        v[4],
                        v.getOrElse(6) { 1.0 },
                        v[5].toInt()
                    )
                )
            }
        }
        Mod.LOGGER.info("FX light probes: {}", probes.size)
    }

    class Engine(
        @JvmField val throttle: Double,
        @JvmField val afterburner: Boolean
    )

    private class Probe(
        val key: Long,
        val x: Double,
        val y: Double,
        val z: Double,
        val radius: Double,
        val level: Double,
        val boost: Double,
        var ticks: Int
    )
}
