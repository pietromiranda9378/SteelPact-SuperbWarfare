package com.atsuishio.superbwarfare.tools.blast

import kotlin.math.cbrt
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

object BlastVisuals {
    const val MUSHROOM_KG = 1000.0
    const val MIN_VISUAL_RADIUS = 0.35
    const val MAX_CHUNKS = 120

    @JvmStatic
    fun chargeFromFireballRadius(
        fireballRadius: Double,
        k: Double = BlastParameters.DEFAULT.fireballK,
    ): Double = BlastModel.chargeForRadius(fireballRadius, k)

    @JvmStatic
    fun scale(kg: Double): Double = if (kg.isFinite() && kg > 0.0) cbrt(kg) else 0.0

    @JvmStatic
    fun visualRadius(fireballRadius: Double): Double = max(fireballRadius, MIN_VISUAL_RADIUS)

    @JvmStatic
    fun expansionTicks(kg: Double): Double = (0.6 * scale(kg)).coerceIn(1.0, 9.0)

    @JvmStatic
    fun expansionAt(ageTicks: Double, kg: Double): Double {
        if (ageTicks <= 0.0) return 0.0
        val inverse = 1.0 - (ageTicks / expansionTicks(kg)).coerceIn(0.0, 1.0)
        return 1.0 - inverse * inverse * inverse
    }

    @JvmStatic
    fun fireHoldTicks(kg: Double): Double = 2.0 + 0.8 * expansionTicks(kg)

    @JvmStatic
    fun fireFadeTicks(kg: Double): Double = 6.0 + 2.4 * scale(kg)

    @JvmStatic
    fun fireEndTicks(kg: Double): Double = expansionTicks(kg) + fireHoldTicks(kg) + fireFadeTicks(kg)

    @JvmStatic
    fun flashTicks(kg: Double): Double = 2.0 + 0.4 * scale(kg)

    @JvmStatic
    fun smokeTicks(kg: Double): Double = 36.0 + 10.0 * scale(kg)

    @JvmStatic
    fun dustTicks(kg: Double): Double = 30.0 + 7.0 * scale(kg)

    @JvmStatic
    fun producesMushroom(kg: Double): Boolean = kg.isFinite() && kg >= MUSHROOM_KG

    @JvmStatic
    fun mushroomTicks(kg: Double): Double = (12.0 + 0.5 * scale(kg)) * 20.0

    @JvmStatic
    fun mushroomRiseTauTicks(kg: Double): Double = (2.5 + 0.08 * scale(kg)) * 20.0

    @JvmStatic
    fun mushroomRiseAt(ticksSinceStart: Double, kg: Double): Double =
        if (ticksSinceStart <= 0.0) 0.0 else 1.0 - exp(-ticksSinceStart / mushroomRiseTauTicks(kg))

    @JvmStatic
    fun chunkCount(kg: Double): Int {
        val s = scale(kg)
        return if (s <= 0.0) 0 else (10.0 + 5.0 * s).roundToInt().coerceAtMost(MAX_CHUNKS)
    }

    @JvmStatic
    fun chunkSize(kg: Double): Double = 0.1 + 0.07 * scale(kg)

    @JvmStatic
    fun chunkSpeed(kg: Double): Double = 6.0 + 3.5 * sqrt(scale(kg))

    @JvmStatic
    fun firePuffCount(visualRadius: Double): Int =
        (12.0 + 10.0 * visualRadius).roundToInt().coerceIn(12, 90)

    @JvmStatic
    fun smokePuffCount(visualRadius: Double): Int =
        (10.0 + 9.0 * visualRadius).roundToInt().coerceIn(10, 110)

    @JvmStatic
    fun dustPuffCount(visualRadius: Double): Int =
        (8.0 + 6.0 * visualRadius).roundToInt().coerceIn(8, 60)

    @JvmStatic
    fun totalTicks(kg: Double): Double {
        var end = max(fireEndTicks(kg), max(smokeTicks(kg), dustTicks(kg)) + expansionTicks(kg))
        if (producesMushroom(kg)) {
            end = max(end, expansionTicks(kg) + mushroomTicks(kg))
        }
        return end + 220.0
    }
}
