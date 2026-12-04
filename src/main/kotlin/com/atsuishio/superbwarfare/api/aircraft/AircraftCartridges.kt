package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min

object AircraftCartridges {
    const val CHAFF_CARTRIDGES_PER_ITEM: Int = 16
    const val FALLBACK_CAPACITY: Int = 16
    const val MAX_COUNT: Int = 2000

    fun builtIn(definition: AircraftCountermeasureDefinition, chaffShare: Double): Counts {
        val split = definition.splitCartridges
        if (split > 0 && definition.flares && definition.chaff) {
            val flares = floor(split * (1.0 - chaffShare.coerceIn(0.0, 1.0)) + 0.5).toInt()
            return Counts(flares, split - flares)
        }
        return Counts(
            if (definition.flares) definition.flareCount else 0,
            if (definition.chaff) definition.chaffCount else 0,
        )
    }

    @JvmOverloads
    fun capacity(
        definition: AircraftCountermeasureDefinition,
        chaffShare: Double,
        extraFlares: Int = 0,
        extraChaff: Int = 0,
    ): Counts {
        val load = builtIn(definition, chaffShare)
        return Counts(
            ((if (!definition.flares) 0 else if (load.flares > 0) load.flares else FALLBACK_CAPACITY) +
                extraFlares.coerceAtLeast(0)).coerceAtMost(MAX_COUNT),
            ((if (!definition.chaff) 0 else if (load.chaff > 0) load.chaff else FALLBACK_CAPACITY) +
                extraChaff.coerceAtLeast(0)).coerceAtMost(MAX_COUNT),
        )
    }

    fun flareItemsToLoad(left: Int, capacity: Int, available: Int): Int {
        return min((capacity - left).coerceAtLeast(0), available.coerceAtLeast(0))
    }

    fun chaffItemsToLoad(left: Int, capacity: Int, available: Int): Int {
        val missing = (capacity - left).coerceAtLeast(0)
        val needed = if (missing / CHAFF_CARTRIDGES_PER_ITEM == 0 && left == 0 && missing > 0) {
            1
        } else {
            missing / CHAFF_CARTRIDGES_PER_ITEM
        }
        return min(needed, available.coerceAtLeast(0))
    }

    fun heat(helicopter: Boolean, engineRunning: Boolean, afterburner: Boolean, throttle: Double): Double {
        val t = if (throttle.isFinite()) throttle.coerceIn(0.0, 1.0) else 1.0
        return when {
            !engineRunning -> 0.15
            helicopter -> 0.2 + 0.3 * t
            afterburner -> 3.0
            else -> 0.35 + 0.65 * t
        }
    }

    fun signatureChanged(sentHeat: Double, sentG: Double, heat: Double, gLoad: Double): Boolean {
        return sentHeat.isNaN() || abs(heat - sentHeat) > 0.05 || abs(gLoad - sentG) > 0.5
    }

    data class Counts(val flares: Int, val chaff: Int)
}
