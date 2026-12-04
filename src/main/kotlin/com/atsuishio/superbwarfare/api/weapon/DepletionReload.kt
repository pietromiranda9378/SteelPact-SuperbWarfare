package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import kotlin.math.roundToInt

object DepletionReload {
    const val TICKS_PER_SECOND: Double = 20.0

    @JvmStatic
    fun seconds(knots: List<List<Double>>, magazine: Int, fired: Int): Double? {
        val pts = knots
            .filter { it.size >= 2 }
            .map { it[0] to it[1] }
            .sortedBy { it.first }
        if (pts.isEmpty() || magazine <= 0) return null

        val f = if (magazine <= 1) {
            1.0
        } else {
            ((fired - 1).coerceAtLeast(0).toDouble() / (magazine - 1).toDouble()).coerceIn(0.0, 1.0)
        }

        if (f <= pts.first().first) {
            return pts.first().second
        }

        for (i in 1 until pts.size) {
            val (x0, y0) = pts[i - 1]
            val (x1, y1) = pts[i]
            if (f <= x1) {
                return if (x1 <= x0) y1 else y0 + (y1 - y0) * (f - x0) / (x1 - x0)
            }
        }

        return pts.last().second
    }

    @JvmOverloads
    @JvmStatic
    fun ticks(data: GunData, fullChange: Boolean = false): Int? {
        val knots = data.getDefault().depletionReload
        if (knots.isEmpty()) return null

        val magazine = data.get(GunProp.MAGAZINE)
        val fired = if (fullChange) magazine else magazine - data.ammo.get().coerceIn(0, magazine)
        val seconds = seconds(knots, magazine, fired) ?: return null
        return (seconds * TICKS_PER_SECOND).roundToInt().coerceAtLeast(1)
    }
}
