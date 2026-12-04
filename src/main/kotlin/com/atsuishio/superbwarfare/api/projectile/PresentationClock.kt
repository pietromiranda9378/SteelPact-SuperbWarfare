package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

class PresentationClock(spawnStep: Int, spawnPosition: Vec3) {
    var presented: Double = spawnStep.toDouble()
        private set

    var lastAdvance: Double = 0.0
        private set

    var held: Boolean = false
        private set

    var contactAt: Double = Double.NaN
        private set

    var contactPoint: Vec3? = null
        private set

    var contactStep: Int = Int.MIN_VALUE
        private set

    var contactSegmentEnd: Vec3? = null
        private set

    private val steps = IntArray(HISTORY) { Int.MIN_VALUE }
    private val points = arrayOfNulls<Vec3>(HISTORY)

    val reachedContact: Boolean
        get() = !contactAt.isNaN() && presented >= contactAt

    init {
        record(spawnStep, spawnPosition)
    }

    fun record(step: Int, position: Vec3) {
        require(finite(position)) { "Step $step at $position" }
        val slot = Math.floorMod(step, HISTORY)
        steps[slot] = step
        points[slot] = position
    }

    fun positionAt(step: Int): Vec3? {
        val slot = Math.floorMod(step, HISTORY)
        return if (steps[slot] == step) points[slot] else null
    }

    fun advance(serverSmoothed: Double?, serverNewest: Int?, rate: Double): Double {
        require(rate.isFinite() && rate >= 0.0) { "Server rate $rate" }
        require(serverSmoothed == null || serverSmoothed.isFinite()) { "Server progress $serverSmoothed" }

        var step = (if (serverSmoothed == null) {
            NOMINAL_ADVANCE
        } else {
            rate + correction(TARGET_LEAD - (presented - serverSmoothed))
        }).coerceIn(0.0, MAX_RATE)

        if (serverNewest != null && presented + step > serverNewest + 8) {
            step = max(0.0, (serverNewest + 8).toDouble() - presented)
        }
        if (step < MIN_ADVANCE) {
            step = 0.0
        }

        held = step == 0.0 && !reachedContact
        lastAdvance = step
        presented += step
        return step
    }

    fun hold() {
        lastAdvance = 0.0
        held = !reachedContact
    }

    fun neededStep(): Int {
        return ceil(presented).toInt()
    }

    fun oldestNeededStep(): Int {
        return floor(presented).toInt()
    }

    fun point(): Vec3 {
        return pointAt(presented)
    }

    fun pointOrNull(): Vec3? {
        if (reachedContact) {
            return contactPoint
        }
        val k = floor(presented).toInt()
        if (positionAt(k) == null) {
            return null
        }
        return if (presented > k && k + 1 != contactStep && positionAt(k + 1) == null) null else point()
    }

    fun presentedAt(partialTick: Float): Double {
        return presented - lastAdvance * (1.0 - partialTick)
    }

    fun pointAt(clock: Double): Vec3 {
        if (!contactAt.isNaN() && clock >= contactAt) {
            return contactPoint!!
        }
        val k = floor(clock).toInt()
        val f = clock - k
        val from = at(k)
        if (f == 0.0) {
            return from
        }
        val to = if (k + 1 == contactStep) contactSegmentEnd!! else at(k + 1)
        return from.lerp(to, f)
    }

    fun contact(step: Int, point: Vec3, segmentEnd: Vec3) {
        require(finite(point) && finite(segmentEnd)) {
            "Contact on step $step at $point towards $segmentEnd"
        }
        val segmentStart = positionAt(step - 1) ?: positionAt(step) ?: point
        val length = segmentStart.distanceTo(segmentEnd)
        val f = if (length > 1.0E-9) (segmentStart.distanceTo(point) / length).coerceIn(0.0, 1.0) else 0.0
        contactStep = step
        contactAt = (step - 1) + f
        contactPoint = point
        contactSegmentEnd = segmentEnd
    }

    fun approach(stopStep: Int, stop: Vec3, previous: Double): Boolean {
        require(finite(stop) && previous.isFinite()) {
            "Stop on step $stopStep at $stop, previous $previous"
        }
        val last = stopStep - 1
        val k0 = floor(previous).toInt()
        val first = if (previous > k0) k0 + 2 else k0 + 1
        if (first > last) {
            return false
        }
        val anchorStep = first - 1
        val anchor = positionAt(anchorStep) ?: return false
        val toStop = stop.subtract(anchor)
        val length2 = toStop.lengthSqr()
        if (length2 < 1.0E-12) {
            return false
        }
        var passes = false
        for (k in first..last) {
            val pos = positionAt(k)
            if (pos != null && pos.subtract(anchor).dot(toStop) > length2) {
                passes = true
                break
            }
        }
        if (!passes) {
            return false
        }
        for (k in first..last) {
            if (positionAt(k) != null) {
                record(k, anchor.add(toStop.scale((k - anchorStep).toDouble() / (last - anchorStep).toDouble())))
            }
        }
        if (contactStep == stopStep) {
            contact(stopStep, contactPoint!!, contactSegmentEnd!!)
        }
        return true
    }

    fun clearContact() {
        contactStep = Int.MIN_VALUE
        contactAt = Double.NaN
        contactPoint = null
        contactSegmentEnd = null
    }

    fun rebase(step: Int, position: Vec3) {
        clearContact()
        steps.fill(Int.MIN_VALUE)
        points.fill(null)
        presented = step.toDouble()
        lastAdvance = 0.0
        held = false
        record(step, position)
    }

    private fun at(step: Int): Vec3 {
        return positionAt(step) ?: throw IllegalStateException(
            "Presentation at clock $presented needs step $step, which is not recorded (kept: ${steps.filter { it != Int.MIN_VALUE }.sorted()})"
        )
    }

    companion object {
        const val TARGET_LEAD: Double = 0.5
        const val GAIN: Double = 0.05
        const val CATCHUP_GAIN: Double = 0.5
        const val MAX_RATE: Double = 2.0
        const val MIN_ADVANCE: Double = 0.001
        const val NOMINAL_ADVANCE: Double = 1.0
        const val HISTORY: Int = 64

        @JvmStatic
        fun correction(error: Double): Double {
            return if (error <= 1.0) GAIN * error else GAIN + CATCHUP_GAIN * (error - 1.0)
        }

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }
    }
}
