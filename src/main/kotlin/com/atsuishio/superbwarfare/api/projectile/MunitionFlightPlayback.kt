package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.max
import kotlin.math.min

class MunitionFlightPlayback {
    private val samples = ArrayList<Sample>(CAPACITY + 1)
    private var clock: Double = Double.NaN
    private val offsets = IntArray(JITTER_WINDOW_TICKS)
    private var offsetCount: Int = 0
    private var localTicks: Int = 0

    fun active(): Boolean {
        return samples.isNotEmpty()
    }

    fun targetDelayTicks(): Double {
        val latest = samples.lastOrNull() ?: return BASE_DELAY_TICKS
        return latest.stamp - targetTime()
    }

    private fun targetTime(): Double {
        if (offsetCount == 0) {
            return (samples.lastOrNull()?.stamp ?: 0) - BASE_DELAY_TICKS
        }
        var low = Int.MAX_VALUE
        var high = Int.MIN_VALUE
        for (i in 0 until offsetCount) {
            low = min(low, offsets[i])
            high = max(high, offsets[i])
        }
        return localTicks + max(low - BASE_DELAY_TICKS, high - MAX_DELAY_TICKS)
    }

    fun offer(sample: Sample): Boolean {
        if (!finite(sample.position) || !finite(sample.velocity) || !sample.yRot.isFinite() || !sample.xRot.isFinite()) {
            return false
        }
        val newest = samples.lastOrNull()
        if (newest != null) {
            if (newest.stamp - sample.stamp >= CAPACITY) {
                return false
            }
            if (sample.stamp - newest.stamp > RESYNC_TICKS) {
                reset()
            } else if (sample.stamp <= newest.stamp) {
                val idx = samples.indexOfFirst { it.stamp >= sample.stamp }
                if (idx >= 0 && samples[idx].stamp != sample.stamp) {
                    if (idx == 0 && samples.size >= CAPACITY) {
                        return false
                    }
                    samples.add(idx, sample)
                    trim()
                    return true
                }
                return false
            }
        }
        samples.add(sample)
        trim()
        return true
    }

    fun advance(): State? {
        val newest = samples.lastOrNull() ?: return null
        localTicks++
        recordOffset(newest.stamp - localTicks)
        val target = targetTime()
        val next = clock + 1.0
        clock = if (!clock.isNaN() && target - next <= RESYNC_TICKS) {
            min(next + ((target - next) * SLEW_GAIN).coerceIn(-MAX_SLEW, MAX_SLEW), newest.stamp + MAX_EXTRAPOLATION_TICKS)
        } else {
            target
        }
        return sample(clock)
    }

    fun sample(time: Double): State? {
        if (samples.isEmpty() || time.isNaN()) {
            return null
        }
        val first = samples.first()
        val last = samples.last()
        if (time <= first.stamp) {
            return State(first.position, tangent(0), first.yRot, first.xRot)
        }
        if (time >= last.stamp) {
            val pos = last.position.add(last.velocity.scale((time - last.stamp).coerceAtMost(MAX_EXTRAPOLATION_TICKS)))
            return State(pos, last.velocity, last.yRot, last.xRot)
        }

        var i = samples.size - 2
        while (i > 0 && samples[i].stamp > time) {
            i--
        }
        val a = samples[i]
        val b = samples[i + 1]
        val span = (b.stamp - a.stamp).toDouble()
        val u = ((time - a.stamp) / span).coerceIn(0.0, 1.0)
        val yRot = Mth.rotLerp(u.toFloat(), a.yRot, b.yRot)
        val xRot = Mth.lerp(u.toFloat(), a.xRot, b.xRot)
        if (span > MAX_CURVE_SPAN_TICKS) {
            val delta = b.position.subtract(a.position)
            return State(a.position.add(delta.scale(u)), delta.scale(1.0 / span), yRot, xRot)
        }

        val m0 = tangent(i).scale(span)
        val m1 = tangent(i + 1).scale(span)
        val u2 = u * u
        val u3 = u2 * u
        val position = a.position.scale(2.0 * u3 - 3.0 * u2 + 1.0)
            .add(m0.scale(u3 - 2.0 * u2 + u))
            .add(b.position.scale(-2.0 * u3 + 3.0 * u2))
            .add(m1.scale(u3 - u2))
        val velocity = a.position.scale(6.0 * u2 - 6.0 * u)
            .add(m0.scale(3.0 * u2 - 4.0 * u + 1.0))
            .add(b.position.scale(-6.0 * u2 + 6.0 * u))
            .add(m1.scale(3.0 * u2 - 2.0 * u))
            .scale(1.0 / span)
        return State(position, velocity, yRot, xRot)
    }

    fun reset() {
        samples.clear()
        clock = Double.NaN
        offsetCount = 0
        localTicks = 0
    }

    private fun tangent(index: Int): Vec3 {
        if (samples.size < 2) {
            return samples[index].velocity
        }
        val before = samples[max(0, index - 1)]
        val after = samples[min(samples.size - 1, index + 1)]
        return after.position.subtract(before.position).scale(1.0 / (after.stamp - before.stamp))
    }

    private fun trim() {
        while (samples.size > CAPACITY) {
            samples.removeAt(0)
        }
        while (samples.size > 3 && !clock.isNaN() && samples[2].stamp < clock - 1.0) {
            samples.removeAt(0)
        }
    }

    private fun recordOffset(offset: Int) {
        if (offsetCount == JITTER_WINDOW_TICKS) {
            System.arraycopy(offsets, 1, offsets, 0, JITTER_WINDOW_TICKS - 1)
            offsetCount--
        }
        offsets[offsetCount++] = offset
    }

    companion object {
        const val CAPACITY: Int = 24
        const val BASE_DELAY_TICKS: Double = 1.0
        const val MAX_DELAY_TICKS: Double = 4.0
        const val JITTER_WINDOW_TICKS: Int = 100
        const val RESYNC_TICKS: Int = 8
        const val SLEW_GAIN: Double = 0.05
        const val MAX_SLEW: Double = 0.05
        const val MAX_EXTRAPOLATION_TICKS: Double = 2.0
        const val MAX_CURVE_SPAN_TICKS: Double = 4.0

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }
    }

    data class Sample(
        val stamp: Int,
        val position: Vec3,
        val velocity: Vec3,
        val yRot: Float,
        val xRot: Float
    )

    data class State(
        val position: Vec3,
        val velocity: Vec3,
        val yRot: Float,
        val xRot: Float
    )
}
