package com.atsuishio.superbwarfare.api.vehicle.aim

import net.minecraft.util.Mth
import java.util.ArrayList
import java.util.EnumMap
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal class VehicleAimPresentationTimeline {
    private val histories = EnumMap<VehicleAimChannel, ChannelHistory>(VehicleAimChannel::class.java)

    var epoch: Int = 0
        private set

    fun clear() {
        histories.clear()
        epoch++
    }

    fun retainChannels(activeChannels: Set<VehicleAimChannel>) {
        if (histories.keys.removeIf { !activeChannels.contains(it) }) {
            epoch++
        }
    }

    fun canAccept(snapshot: VehicleAimSnapshot): Boolean {
        if (!finite(snapshot)) return false
        val history = histories[snapshot.channel] ?: return true
        return isAcceptable(history, snapshot)
    }

    fun offer(
        snapshot: VehicleAimSnapshot,
        clientTick: Int,
        receiptPartialTicks: Float = 0.0f,
        hullYaw: Float = Float.NaN,
        hullPitch: Float = Float.NaN
    ): Boolean {
        if (!finite(snapshot)) return false
        val receiptClientTime = clientTick.toDouble() + receiptPartialTicks.coerceIn(0.0f, 1.0f)
        if (!receiptClientTime.isFinite()) return false

        val history = histories.getOrPut(snapshot.channel) { ChannelHistory() }
        if (!isAcceptable(history, snapshot)) {
            return false
        }

        if (history.seatIndex != snapshot.seatIndex ||
            history.selectedWeaponIndex != snapshot.selectedWeaponIndex ||
            history.mode != snapshot.mode
        ) {
            history.samples.clear()
            history.receiptClientTicks.clear()
            history.hullYaws.clear()
            history.hullPitches.clear()
            epoch++
            history.seatIndex = snapshot.seatIndex
            history.selectedWeaponIndex = snapshot.selectedWeaponIndex
            history.mode = snapshot.mode
        }

        history.samples.add(snapshot)
        history.receiptClientTicks.add(receiptClientTime)
        history.hullYaws.add(if (hullYaw.isFinite()) hullYaw else Float.NaN)
        history.hullPitches.add(if (hullPitch.isFinite()) hullPitch else Float.NaN)
        history.lastOfferClientTick = clientTick
        history.contextRebound = false

        while (history.samples.size > MAX_SAMPLES) {
            history.samples.removeAt(0)
            history.receiptClientTicks.removeAt(0)
            history.hullYaws.removeAt(0)
            history.hullPitches.removeAt(0)
        }
        return true
    }

    private fun isAcceptable(history: ChannelHistory, snapshot: VehicleAimSnapshot): Boolean {
        val last = history.samples.lastOrNull() ?: return true
        return VehicleAimMath.isNewerSequence(snapshot.sequence, last.sequence) &&
            snapshot.serverTick >= last.serverTick &&
            (history.seatIndex != snapshot.seatIndex ||
                history.selectedWeaponIndex != snapshot.selectedWeaponIndex ||
                history.mode != snapshot.mode ||
                history.contextRebound ||
                snapshot.serverTick != last.serverTick)
    }

    fun rebindCompatibleContext(
        channel: VehicleAimChannel,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        mode: VehicleAimMode,
        clientTick: Int,
        compatible: (Int) -> Boolean
    ): Boolean {
        val history = histories[channel] ?: return false
        if (history.seatIndex != seatIndex || history.samples.isEmpty()) {
            return false
        }
        if (history.selectedWeaponIndex == selectedWeaponIndex && history.mode === mode) {
            return true
        }
        val clientAge = clientTick - history.lastOfferClientTick
        if (clientAge !in 0..MAX_CONTEXT_REBIND_TICKS ||
            (history.selectedWeaponIndex != selectedWeaponIndex && !compatible(history.selectedWeaponIndex))
        ) {
            return false
        }

        val rebound = history.samples.map { sample ->
            sample.copy(
                seatIndex = seatIndex,
                selectedWeaponIndex = selectedWeaponIndex,
                mode = mode,
                targetYaw = sample.actualYaw,
                targetPitch = sample.actualPitch
            )
        }
        rebound.forEachIndexed { index, sample ->
            history.samples[index] = sample
        }
        history.selectedWeaponIndex = selectedWeaponIndex
        history.mode = mode
        history.contextRebound = true
        epoch++
        return true
    }

    fun beginControllerEpoch(changedChannels: Set<VehicleAimChannel>) {
        epoch++
        for (channel in changedChannels) {
            val history = histories[channel] ?: continue
            val physicalIndex = history.samples.lastIndex
            val physical = history.samples.getOrNull(physicalIndex) ?: continue
            val physicalReceipt = history.receiptClientTicks.getOrNull(physicalIndex) ?: history.lastOfferClientTick.toDouble()
            val physicalHullYaw = history.hullYaws.getOrNull(physicalIndex) ?: Float.NaN
            val physicalHullPitch = history.hullPitches.getOrNull(physicalIndex) ?: Float.NaN
            history.samples.clear()
            history.receiptClientTicks.clear()
            history.hullYaws.clear()
            history.hullPitches.clear()
            history.samples.add(
                physical.copy(
                    mode = VehicleAimMode.INACTIVE,
                    targetYaw = physical.actualYaw,
                    targetPitch = physical.actualPitch,
                    locked = false,
                    laidRangeBlocks = Float.NaN
                )
            )
            history.receiptClientTicks.add(physicalReceipt)
            history.hullYaws.add(physicalHullYaw)
            history.hullPitches.add(physicalHullPitch)
            history.mode = VehicleAimMode.INACTIVE
            history.contextRebound = true
        }
    }

    fun resolveAt(
        channel: VehicleAimChannel,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        serverTick: Double
    ): VehicleAimPresentationSample? {
        if (!serverTick.isFinite()) return null
        val history = histories[channel]
            ?.takeIf { it.seatIndex == seatIndex && it.selectedWeaponIndex == selectedWeaponIndex }
            ?: return null
        val samples = history.samples
        val first = samples.firstOrNull() ?: return null
        if (serverTick < first.serverTick) {
            return complete(samples.last(), serverTick, tailHeld = true, contextRebound = history.contextRebound)
                .copy(lockedDiagnostic = false)
        }
        for (index in 1 until samples.size) {
            val lower = samples[index - 1]
            val upper = samples[index]
            if (serverTick <= upper.serverTick) {
                val tickGap = upper.serverTick - lower.serverTick
                if (tickGap > 0L && VehicleAimMath.isNewerSequence(upper.sequence, lower.sequence)) {
                    if (tickGap != 1L) {
                        return if (serverTick < upper.serverTick) {
                            held(lower, serverTick)
                        } else {
                            complete(upper, serverTick, tailHeld = false, contextRebound = history.contextRebound)
                        }
                    }
                    val alpha = (serverTick - lower.serverTick.toDouble()).toFloat().coerceIn(0.0f, 1.0f)
                    return interpolate(lower, upper, alpha, serverTick, serverTick)
                }
                return null
            }
        }
        val last = samples.last()
        val age = serverTick - last.serverTick
        if (age < -TIME_EPSILON) return null
        return complete(last, serverTick, tailHeld = age > TIME_EPSILON, contextRebound = history.contextRebound)
    }

    fun resolveChannelAt(channel: VehicleAimChannel, serverTick: Double): VehicleAimPresentationSample? {
        val history = histories[channel] ?: return null
        return resolveAt(channel, history.seatIndex, history.selectedWeaponIndex, serverTick)
    }

    fun resolveLatest(
        channel: VehicleAimChannel,
        seatIndex: Int,
        selectedWeaponIndex: Int,
        partialTicks: Float,
        clientTick: Int,
        presentationServerTick: Double,
        presentedHullYaw: Float = Float.NaN,
        presentedHullPitch: Float = Float.NaN,
        presentedHullRoll: Float = 0.0f,
        turretCustomPitch: Float = 0.0f
    ): VehicleAimPresentationSample? {
        if (!presentationServerTick.isFinite()) return null
        val history = histories[channel]
            ?.takeIf { it.seatIndex == seatIndex && it.selectedWeaponIndex == selectedWeaponIndex }
            ?: return null
        val upperIndex = history.samples.lastIndex
        val upper = history.samples.getOrNull(upperIndex) ?: return null
        if (clientTick - history.lastOfferClientTick < 0) return null

        val now = clientTick.toDouble() + partialTicks.coerceIn(0.0f, 1.0f)
        val upperHullYaw = history.hullYaws.getOrNull(upperIndex) ?: Float.NaN
        val worldSpace = presentedHullYaw.isFinite() && upperHullYaw.isFinite()
        val upperHullPitch = history.hullPitches.getOrNull(upperIndex) ?: Float.NaN
        val pitchBasis = if (worldSpace && presentedHullPitch.isFinite() && upperHullPitch.isFinite()) {
            PresentedHullPitch(
                presentedHullPitch,
                if (presentedHullRoll.isFinite()) presentedHullRoll else 0.0f,
                if (turretCustomPitch.isFinite()) turretCustomPitch else 0.0f
            )
        } else {
            null
        }
        val upperAxes = onPresentedHullPitch(upper.actualYaw, upper.actualPitch, upperHullPitch, pitchBasis)
        val upperYaw = upperAxes?.yaw ?: upper.actualYaw
        val upperPitch = upperAxes?.pitch ?: upper.actualPitch
        val hullCorrection = if (worldSpace) Mth.wrapDegrees(presentedHullYaw - upperHullYaw) else 0.0f

        fun settled(): VehicleAimPresentationSample {
            val base = complete(upper, presentationServerTick, tailHeld = false, contextRebound = history.contextRebound)
            return if (hullCorrection == 0.0f && upperAxes == null) {
                base
            } else {
                base.copy(actualYaw = upperYaw + hullCorrection, actualPitch = upperPitch)
            }
        }

        val curve = playbackCurve(history, worldSpace, pitchBasis) ?: return settled()
        val windowStart = now - SMOOTHING_WINDOW_TICKS
        if (windowStart >= curve.lastTime - TIME_EPSILON) {
            return settled()
        }

        val mean = curve.mean(windowStart, now)
        val offset = (mean[0] - curve.lastYaw).toFloat()
        val yaw = upperYaw + hullCorrection + if (worldSpace) -offset else offset
        val pitch = mean[1].toFloat()
        if (!yaw.isFinite() || !pitch.isFinite()) {
            return settled()
        }
        return VehicleAimPresentationSample(
            upper.channel,
            upper.seatIndex,
            upper.selectedWeaponIndex,
            upper.mode,
            yaw,
            pitch,
            presentationServerTick,
            upper.serverTick.toDouble(),
            true,
            history.contextRebound,
            history.samples[curve.firstSampleIndex].sequence,
            upper.sequence,
            (1.0 - (curve.lastTime - windowStart) / (SMOOTHING_WINDOW_TICKS + RECEIPT_RAMP_TICKS)).toFloat().coerceIn(0.0f, 1.0f),
            false,
            rangeFromInverse(mean[2])
        )
    }

    private fun onPresentedHullPitch(
        yaw: Float,
        pitch: Float,
        sampleHullPitch: Float,
        basis: PresentedHullPitch?
    ): VehicleAimMath.DirectionAngles? {
        if (basis == null || !sampleHullPitch.isFinite()) return null
        val delta = sampleHullPitch - basis.pitch
        if (delta == 0.0f || !delta.isFinite()) return null

        val yawRadians = Math.toRadians(yaw.toDouble())
        val pitchRadians = Math.toRadians(pitch.toDouble())
        var x = cos(pitchRadians) * sin(yawRadians)
        var y = -sin(pitchRadians)
        var z = cos(pitchRadians) * cos(yawRadians)

        fun rotateX(degrees: Double) {
            val radians = Math.toRadians(degrees)
            val c = cos(radians)
            val s = sin(radians)
            val ny = y * c - z * s
            val nz = y * s + z * c
            y = ny
            z = nz
        }

        fun rotateZ(degrees: Double) {
            val radians = Math.toRadians(degrees)
            val c = cos(radians)
            val s = sin(radians)
            val nx = x * c - y * s
            val ny = x * s + y * c
            x = nx
            y = ny
        }

        rotateX(basis.customPitch.toDouble())
        rotateZ(basis.roll.toDouble())
        rotateX(delta.toDouble())
        rotateZ(-basis.roll.toDouble())
        rotateX(-basis.customPitch.toDouble())

        val angles = VehicleAimMath.directionAngles(x, y, z)
        if (!angles.yaw.isFinite() || !angles.pitch.isFinite()) return null
        return VehicleAimMath.DirectionAngles(yaw + Mth.wrapDegrees(angles.yaw - yaw), angles.pitch)
    }

    private fun playbackCurve(
        history: ChannelHistory,
        worldSpace: Boolean = false,
        pitchBasis: PresentedHullPitch? = null
    ): PlaybackCurve? {
        val samples = history.samples
        val receipts = history.receiptClientTicks
        val hulls = history.hullYaws
        val hullPitches = history.hullPitches
        if (samples.size < 2 || receipts.size != samples.size) return null
        if (worldSpace && hulls.size != samples.size) return null
        if (pitchBasis != null && hullPitches.size != samples.size) return null

        var first = samples.lastIndex
        while (first > 0) {
            val prev = samples[first - 1]
            val curr = samples[first]
            val tickGap = curr.serverTick - prev.serverTick
            if (tickGap !in 1L until MAX_SMOOTHED_TICK_GAP || !VehicleAimMath.isNewerSequence(curr.sequence, prev.sequence)) {
                break
            }
            if (!receipts[first - 1].isFinite()) break
            if (worldSpace && !hulls[first - 1].isFinite()) break
            if (pitchBasis != null && !hullPitches[first - 1].isFinite()) break
            first--
        }
        if (first == samples.lastIndex) return null

        val runSize = samples.size - first
        val sampleYaws = FloatArray(runSize)
        val samplePitches = FloatArray(runSize)
        for (offset in 0 until runSize) {
            val s = samples[first + offset]
            val axes = onPresentedHullPitch(s.actualYaw, s.actualPitch, hullPitches.getOrNull(first + offset) ?: Float.NaN, pitchBasis)
            sampleYaws[offset] = axes?.yaw ?: s.actualYaw
            samplePitches[offset] = axes?.pitch ?: s.actualPitch
        }

        fun yawOf(index: Int): Float {
            return if (worldSpace) hulls[index] - sampleYaws[index - first] else sampleYaws[index - first]
        }

        val capacity = runSize * 2
        val times = DoubleArray(capacity)
        val yaws = DoubleArray(capacity)
        val pitches = DoubleArray(capacity)
        val inverseRanges = DoubleArray(capacity)

        var unwrappedYaw = yawOf(first).toDouble()
        times[0] = receipts[first]
        yaws[0] = unwrappedYaw
        pitches[0] = samplePitches[0].toDouble()
        inverseRanges[0] = inverseRange(samples[first].laidRangeBlocks)
        var size = 1

        for (index in (first + 1)..samples.lastIndex) {
            val sample = samples[index]
            val receipt = receipts[index]
            if (!receipt.isFinite()) return null

            val previousTime = times[size - 1]
            val previousYaw = yaws[size - 1]
            val previousPitch = pitches[size - 1]
            val previousInverseRange = inverseRanges[size - 1]
            if (receipt > previousTime + TIME_EPSILON) {
                times[size] = receipt
                yaws[size] = previousYaw
                pitches[size] = previousPitch
                inverseRanges[size] = previousInverseRange
                size++
            }
            val knot = min(max(receipt, previousTime) + RECEIPT_RAMP_TICKS, receipt + MAX_KNOT_LAG_TICKS)
                .coerceAtLeast(times[size - 1])
            unwrappedYaw += Mth.wrapDegrees(yawOf(index) - yawOf(index - 1))
            times[size] = knot
            yaws[size] = unwrappedYaw
            pitches[size] = samplePitches[index - first].toDouble()
            inverseRanges[size] = inverseRange(sample.laidRangeBlocks)
            size++
        }

        return PlaybackCurve(times, yaws, pitches, inverseRanges, size, first)
    }

    fun resolveLatestChannel(
        channel: VehicleAimChannel,
        partialTicks: Float,
        clientTick: Int,
        presentationServerTick: Double,
        presentedHullYaw: Float = Float.NaN,
        presentedHullPitch: Float = Float.NaN,
        presentedHullRoll: Float = 0.0f,
        turretCustomPitch: Float = 0.0f
    ): VehicleAimPresentationSample? {
        val history = histories[channel] ?: return null
        return resolveLatest(
            channel,
            history.seatIndex,
            history.selectedWeaponIndex,
            partialTicks,
            clientTick,
            presentationServerTick,
            presentedHullYaw,
            presentedHullPitch,
            presentedHullRoll,
            turretCustomPitch
        )
    }

    private fun interpolate(
        lower: VehicleAimSnapshot,
        upper: VehicleAimSnapshot,
        alpha: Float,
        presentationServerTick: Double,
        sourceServerTick: Double
    ): VehicleAimPresentationSample {
        return VehicleAimPresentationSample(
            upper.channel,
            upper.seatIndex,
            upper.selectedWeaponIndex,
            upper.mode,
            lower.actualYaw + Mth.wrapDegrees(upper.actualYaw - lower.actualYaw) * alpha,
            Mth.lerp(alpha, lower.actualPitch, upper.actualPitch),
            presentationServerTick,
            sourceServerTick,
            false,
            false,
            lower.sequence,
            upper.sequence,
            alpha,
            if (alpha >= 1.0f) upper.locked else lower.locked,
            rangeFromInverse(Mth.lerp(alpha.toDouble(), inverseRange(lower.laidRangeBlocks), inverseRange(upper.laidRangeBlocks)))
        )
    }

    private fun held(snapshot: VehicleAimSnapshot, presentationServerTick: Double): VehicleAimPresentationSample? {
        val age = presentationServerTick - snapshot.serverTick
        if (age < -TIME_EPSILON) return null
        return complete(snapshot, presentationServerTick, tailHeld = age > TIME_EPSILON, contextRebound = false)
    }

    private fun complete(
        snapshot: VehicleAimSnapshot,
        presentationServerTick: Double,
        tailHeld: Boolean,
        contextRebound: Boolean
    ): VehicleAimPresentationSample {
        return VehicleAimPresentationSample(
            snapshot.channel,
            snapshot.seatIndex,
            snapshot.selectedWeaponIndex,
            snapshot.mode,
            snapshot.actualYaw,
            snapshot.actualPitch,
            presentationServerTick,
            snapshot.serverTick.toDouble(),
            tailHeld,
            contextRebound,
            snapshot.sequence,
            snapshot.sequence,
            1.0f,
            snapshot.locked,
            snapshot.laidRangeBlocks
        )
    }

    private fun inverseRange(rangeBlocks: Float): Double {
        return if (rangeBlocks.isFinite() && rangeBlocks > 0.0f) 1.0 / rangeBlocks else 0.0
    }

    private fun rangeFromInverse(inverse: Double): Float {
        return if (inverse.isFinite() && inverse > MIN_INVERSE_RANGE) (1.0 / inverse).toFloat() else Float.NaN
    }

    private fun finite(snapshot: VehicleAimSnapshot): Boolean {
        return snapshot.seatIndex >= 0 &&
            snapshot.selectedWeaponIndex >= 0 &&
            snapshot.serverTick >= 0L &&
            snapshot.targetYaw.isFinite() &&
            snapshot.targetPitch.isFinite() &&
            snapshot.actualYaw.isFinite() &&
            snapshot.actualPitch.isFinite()
    }

    private data class ChannelHistory(
        var seatIndex: Int = -1,
        var selectedWeaponIndex: Int = -1,
        var mode: VehicleAimMode = VehicleAimMode.INACTIVE,
        var lastOfferClientTick: Int = Int.MIN_VALUE,
        var contextRebound: Boolean = false,
        val samples: ArrayList<VehicleAimSnapshot> = ArrayList(MAX_SAMPLES),
        val receiptClientTicks: ArrayList<Double> = ArrayList(MAX_SAMPLES),
        val hullYaws: ArrayList<Float> = ArrayList(MAX_SAMPLES),
        val hullPitches: ArrayList<Float> = ArrayList(MAX_SAMPLES)
    )

    private class PlaybackCurve(
        val times: DoubleArray,
        val yaws: DoubleArray,
        val pitches: DoubleArray,
        val inverseRanges: DoubleArray,
        val size: Int,
        val firstSampleIndex: Int
    ) {
        val firstTime: Double
            get() = times[0]

        val lastTime: Double
            get() = times[size - 1]

        val lastYaw: Double
            get() = yaws[size - 1]

        fun mean(from: Double, to: Double): DoubleArray {
            val width = to - from
            if (width <= TIME_EPSILON) {
                return valueAt(to)
            }
            var yawSum = 0.0
            var pitchSum = 0.0
            var inverseRangeSum = 0.0

            if (from < times[0]) {
                val span = min(to, times[0]) - from
                yawSum += yaws[0] * span
                pitchSum += pitches[0] * span
                inverseRangeSum += inverseRanges[0] * span
            }

            for (index in 0 until size - 1) {
                val t0 = times[index]
                val t1 = times[index + 1]
                val lo = max(from, t0)
                val hi = min(to, t1)
                if (hi > lo && t1 > t0) {
                    val a = (lo - t0) / (t1 - t0)
                    val b = (hi - t0) / (t1 - t0)
                    val yawLo = yaws[index] + (yaws[index + 1] - yaws[index]) * a
                    val yawHi = yaws[index] + (yaws[index + 1] - yaws[index]) * b
                    val pitchLo = pitches[index] + (pitches[index + 1] - pitches[index]) * a
                    val pitchHi = pitches[index] + (pitches[index + 1] - pitches[index]) * b
                    val inverseLo = inverseRanges[index] + (inverseRanges[index + 1] - inverseRanges[index]) * a
                    val inverseHi = inverseRanges[index] + (inverseRanges[index + 1] - inverseRanges[index]) * b
                    val span = hi - lo
                    yawSum += (yawLo + yawHi) * 0.5 * span
                    pitchSum += (pitchLo + pitchHi) * 0.5 * span
                    inverseRangeSum += (inverseLo + inverseHi) * 0.5 * span
                }
            }

            if (to > lastTime) {
                val span = to - max(from, lastTime)
                yawSum += yaws[size - 1] * span
                pitchSum += pitches[size - 1] * span
                inverseRangeSum += inverseRanges[size - 1] * span
            }

            return doubleArrayOf(yawSum / width, pitchSum / width, inverseRangeSum / width)
        }

        private fun valueAt(time: Double): DoubleArray {
            if (time <= times[0]) {
                return doubleArrayOf(yaws[0], pitches[0], inverseRanges[0])
            }
            for (index in 0 until size - 1) {
                if (time <= times[index + 1]) {
                    val span = times[index + 1] - times[index]
                    if (span <= 0.0) {
                        return doubleArrayOf(yaws[index + 1], pitches[index + 1], inverseRanges[index + 1])
                    }
                    val t = (time - times[index]) / span
                    return doubleArrayOf(
                        yaws[index] + (yaws[index + 1] - yaws[index]) * t,
                        pitches[index] + (pitches[index + 1] - pitches[index]) * t,
                        inverseRanges[index] + (inverseRanges[index + 1] - inverseRanges[index]) * t
                    )
                }
            }
            return doubleArrayOf(yaws[size - 1], pitches[size - 1], inverseRanges[size - 1])
        }
    }

    private class PresentedHullPitch(
        val pitch: Float,
        val roll: Float,
        val customPitch: Float
    )

    companion object {
        const val MAX_SAMPLES = 16
        const val MAX_CONTEXT_REBIND_TICKS = 20
        private const val RECEIPT_RAMP_TICKS = 0.5
        private const val MAX_KNOT_LAG_TICKS = 2.0
        private const val SMOOTHING_WINDOW_TICKS = 2.0
        const val LOCAL_PLAYBACK_DELAY_TICKS = 0.0
        private const val MAX_SMOOTHED_TICK_GAP = 5L
        private const val TIME_EPSILON = 1.0E-6
        private const val MIN_INVERSE_RANGE = 1.0E-6
    }
}
