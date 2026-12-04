package com.atsuishio.superbwarfare.tools.blast

import kotlin.math.pow
import kotlin.math.sqrt

object BlastPush {
    const val LIGHT_THRESHOLD_KG = 5.0
    const val HEAVY_THRESHOLD_KG = 20.0
    const val HEAVY_TONNES = 30.0
    const val MAX_SPEED_MPS = 32.0
    private const val BASE_SPEED_MPS = 0.5
    private const val GROWTH = 0.8

    @JvmStatic
    fun threshold(massTonnes: Double): Double =
        if (massTonnes.isFinite() && massTonnes >= HEAVY_TONNES) HEAVY_THRESHOLD_KG else LIGHT_THRESHOLD_KG

    @JvmStatic
    fun falloff(distance: Double, pushRadius: Double): Double {
        if (pushRadius <= 0.0 || !distance.isFinite()) return 0.0
        val f = (1.0 - distance.coerceAtLeast(0.0) / pushRadius).coerceIn(0.0, 1.0)
        return f * f
    }

    @JvmStatic
    fun speedMps(kg: Double, distance: Double, pushRadius: Double, massTonnes: Double): Double {
        val threshold = threshold(massTonnes)
        if (!kg.isFinite() || kg < threshold) return 0.0
        val f = falloff(distance, pushRadius)
        if (f <= 0.0) return 0.0
        val referenceMass = if (threshold == HEAVY_THRESHOLD_KG) 50.0 else 20.0
        val effectiveMass = if (massTonnes.isFinite() && massTonnes > 0.0) massTonnes else referenceMass
        val massScale = sqrt(referenceMass / effectiveMass).coerceIn(0.6, 1.6)
        return (BASE_SPEED_MPS * (kg / threshold).pow(GROWTH) * f * massScale).coerceAtMost(MAX_SPEED_MPS)
    }

    @JvmStatic
    fun liftShare(distance: Double, pushRadius: Double): Double =
        0.35 + 0.65 * sqrt(falloff(distance, pushRadius))
}
