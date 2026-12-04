package com.atsuishio.superbwarfare.diagnostics

import net.minecraft.client.particle.Particle
import java.util.HashMap
import java.util.LinkedHashMap

object ParticleProbe {
    @JvmField
    @Volatile
    var hideParticles: Boolean = false

    @JvmField
    @Volatile
    var hideBlasts: Boolean = false

    @JvmField
    @Volatile
    var counting: Boolean = false

    private val counts = HashMap<Class<*>, IntArray>()

    @JvmStatic
    fun count(particle: Particle) {
        counts.getOrPut(particle.javaClass) { IntArray(1) }[0]++
    }

    fun start() {
        counts.clear()
        counting = true
    }

    fun finish(frames: Int): Map<String, Double> {
        counting = false
        val out = LinkedHashMap<String, Double>()
        counts.entries
            .sortedByDescending { it.value[0] }
            .take(12)
            .forEach { entry ->
                val name = entry.key.simpleName.ifEmpty { entry.key.name }
                out[name] = if (frames == 0) 0.0 else entry.value[0].toDouble() / frames
            }
        counts.clear()
        return out
    }
}
