package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3

class ClientImpactState {
    var point: Vec3? = null
        private set

    var confirmed: Boolean = false
        private set

    var entityContact: Boolean = false
        private set

    val stopped: Boolean
        get() = point != null

    var stopTick: Int = Int.MIN_VALUE
        private set

    private var stopFromPrediction: Boolean = false
    private var stopEntityId: Int = -1
    private var predictionHeldAtStop: Boolean = false
    private var lingerRequested: Boolean = false
    private var lingerRequestClock: Long = Long.MIN_VALUE
    private var lingerClock: Long = Long.MIN_VALUE
    private var lingerWaited: Long = 0L
    private var lingerHeldRun: Long = 0L
    private var heldLongReported: Boolean = false

    val lingering: Boolean
        get() = lingerRequested

    private var predictedStep: Int = Int.MIN_VALUE
    private var predictedPoint: Vec3? = null
    private var pendingFinal: Vec3? = null

    var pendingFinalStep: Int = Int.MIN_VALUE
        private set

    val pending: Boolean
        get() = pendingFinal != null

    fun noteLinger(clock: Long) {
        if (!lingerRequested) {
            lingerRequested = true
            lingerRequestClock = clock
            resetLingerCount()
        }
    }

    private fun resetLingerCount() {
        lingerClock = Long.MIN_VALUE
        lingerWaited = 0L
        lingerHeldRun = 0L
        heldLongReported = false
    }

    private fun countLinger(clock: Long, farFlightHeld: Boolean): Boolean {
        if (!lingerRequested || clock == Long.MIN_VALUE) {
            return false
        }
        if (lingerClock == Long.MIN_VALUE) {
            if (lingerRequestClock != Long.MIN_VALUE && clock <= lingerRequestClock) {
                return false
            }
            lingerClock = clock
            return true
        }
        if (clock > lingerClock) {
            val ticks = clock - lingerClock
            lingerClock = clock
            if (farFlightHeld) {
                lingerHeldRun += ticks
            } else {
                lingerWaited += ticks
                lingerHeldRun = 0L
                heldLongReported = false
            }
        }
        return true
    }

    fun lingeredFor(clock: Long, limit: Int): Boolean {
        return countLinger(clock, false) && lingerWaited > limit
    }

    fun lingerCheck(
        clock: Long,
        limit: Int,
        farFlightHeld: Boolean,
        removalDeferred: Boolean,
        longHoldTicks: Long
    ): LingerCheck {
        require(limit >= 0 && longHoldTicks > 0L) {
            "Lost-removal bound $limit ticks, long hold $longHoldTicks ticks"
        }
        if (!countLinger(clock, farFlightHeld)) {
            return LingerCheck.WAITING
        }
        if (farFlightHeld && lingerHeldRun > longHoldTicks && !heldLongReported) {
            heldLongReported = true
            return LingerCheck.HELD_LONG
        }
        return if (lingerWaited > limit && !removalDeferred) LingerCheck.LOST else LingerCheck.WAITING
    }

    @JvmOverloads
    fun stop(
        at: Vec3,
        entity: Boolean,
        tick: Int,
        fromPrediction: Boolean = false,
        entityId: Int = -1,
        predictionHeld: Boolean = false
    ): Boolean {
        require(finite(at)) { "Non-finite client impact point $at" }
        require(!(fromPrediction && entityId >= 0)) { "A stop on a prediction has no body of its own contact" }
        if (point != null) {
            return false
        }
        point = at
        entityContact = entity
        stopTick = tick
        stopFromPrediction = fromPrediction
        stopEntityId = entityId
        predictionHeldAtStop = predictionHeld || fromPrediction
        return true
    }

    fun easeStop(): ContactEase.Stop? {
        return if (point != null && !confirmed) {
            ContactEase.Stop(stopFromPrediction, predictionHeldAtStop, stopEntityId, stopTick)
        } else {
            null
        }
    }

    fun holdsAgainst(serverTick: Int): Boolean {
        if (confirmed) {
            return true
        }
        if (point == null) {
            return false
        }
        if (serverTick < stopTick) {
            return true
        }
        release()
        return false
    }

    fun predict(step: Int, at: Vec3) {
        require(finite(at)) { "Non-finite predicted contact $at" }
        if (!confirmed) {
            predictedStep = step
            predictedPoint = at
        }
    }

    fun stopAhead(): Pair<Int, Vec3>? {
        if (point != null) {
            return null
        }
        pendingFinal?.let { return pendingFinalStep to it }
        predictedPoint?.let { return predictedStep to it }
        return null
    }

    fun predictedFor(tick: Int): Vec3? {
        val predicted = predictedPoint ?: return null
        if (predictedStep == tick) {
            return predicted
        }
        if (predictedStep < tick) {
            predictedPoint = null
        }
        return null
    }

    fun withdraw(step: Int): Boolean {
        if (predictedStep == step) {
            predictedPoint = null
            predictedStep = Int.MIN_VALUE
        }
        return !confirmed && point != null && stopFromPrediction && stopTick == step && release()
    }

    fun nearer(from: Vec3, a: Vec3?, b: Vec3?): Vec3? {
        return when {
            a == null -> b
            b == null -> a
            from.distanceToSqr(a) <= from.distanceToSqr(b) -> a
            else -> b
        }
    }

    fun confirm(at: Vec3) {
        require(finite(at)) { "Non-finite server impact point $at" }
        check(!confirmed) { "A round's server impact point arrived twice" }
        point = at
        confirmed = true
        pendingFinal = null
        pendingFinalStep = Int.MIN_VALUE
        predictedPoint = null
        predictedStep = Int.MIN_VALUE
    }

    fun confirmLater(at: Vec3, step: Int) {
        require(finite(at)) { "Non-finite server impact point $at" }
        check(!confirmed && pendingFinal == null) { "A round's server impact point arrived twice" }
        if (point != null) {
            release()
        }
        pendingFinal = at
        pendingFinalStep = step
        predictedPoint = null
        predictedStep = Int.MIN_VALUE
    }

    fun takeDueFinal(tick: Int): Vec3? {
        val at = pendingFinal ?: return null
        if (tick < pendingFinalStep) {
            return null
        }
        confirm(at)
        return at
    }

    fun release(): Boolean {
        if (confirmed || point == null) {
            return false
        }
        point = null
        entityContact = false
        stopTick = Int.MIN_VALUE
        stopFromPrediction = false
        stopEntityId = -1
        predictionHeldAtStop = false
        predictedPoint = null
        predictedStep = Int.MIN_VALUE
        lingerRequested = false
        lingerRequestClock = Long.MIN_VALUE
        resetLingerCount()
        return true
    }

    private fun finite(v: Vec3): Boolean {
        return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
    }

    enum class LingerCheck {
        WAITING,
        LOST,
        HELD_LONG
    }
}
