package com.atsuishio.superbwarfare.api.projectile

import kotlin.math.ceil
import kotlin.math.max

internal class DeferredRemovals<T : Any>(
    private val nanoTime: () -> Long = System::nanoTime,
    private val times: ((T) -> RoundTimes?)? = null
) {
    private val items = ArrayList<Item<T>>()

    var clientTicks: Long = 0L
        private set

    private var framesThisTick: Int = 0
    private var frameless: Long = 0L
    private var framelessSince: Long = 0L

    val waiting: Int
        get() = items.size

    fun any(predicate: (T) -> Boolean): Boolean {
        return items.any { predicate(it.value) }
    }

    fun defer(value: T, ticksUntilDeadline: Long, flyingToPoint: Boolean) {
        require(ticksUntilDeadline >= 0L) { "Deadline $ticksUntilDeadline ticks" }
        val item = Item(value, clientTicks, clientTicks + ticksUntilDeadline, flyingToPoint, nanoTime())
        times?.invoke(value)?.let { item.note(it) }
        items.add(item)
    }

    fun frameEnded(ready: (T) -> Boolean): List<T> {
        framesThisTick++
        if (items.isEmpty()) {
            return emptyList()
        }
        val done = ArrayList<T>()
        val it = items.iterator()
        while (it.hasNext()) {
            val item = it.next()
            item.frames++
            item.lastFrameTick = clientTicks
            if (ready(item.value)) {
                done.add(item.value)
                it.remove()
            } else if (times == null) {
                item.framesSinceDue++
            } else {
                val t = times.invoke(item.value)
                if (t != null) {
                    item.note(t)
                    if (!t.oldPresented.isNaN() && !item.due.isNaN() && t.oldPresented >= item.due) {
                        item.framesSinceDue++
                    }
                }
            }
        }
        return done
    }

    fun tickStarted(): Late<T> {
        if (framesThisTick == 0) {
            if (frameless == 0L) {
                framelessSince = clientTicks
            }
            frameless++
        } else {
            frameless = 0L
        }
        framesThisTick = 0
        clientTicks++

        if (items.isEmpty()) {
            return Late(
                emptyList(), 0L, framelessSince,
                emptyList(), 0, Double.NaN, Double.NaN, 0,
                emptyList(), 0, Double.NaN, Double.NaN, 0, 0L,
                emptyList()
            )
        }

        val now = nanoTime()
        val stalled = ArrayList<T>()
        val faulty = ArrayList<T>()
        val overdue = ArrayList<T>()
        val gone = ArrayList<T>()
        var longest = 0L
        var faultyFlying = 0
        var faultyDue = Double.NaN
        var faultyPresented = Double.NaN
        var faultyFrames = 0
        var overdueFlying = 0
        var overdueDue = Double.NaN
        var overduePresented = Double.NaN
        var overdueFrames = 0
        var overdueWaited = 0L

        val it = items.iterator()
        while (it.hasNext()) {
            val item = it.next()
            item.mostTicksWithoutFrame = max(item.mostTicksWithoutFrame, clientTicks - item.lastFrameTick)
            if (times != null) {
                val t = times.invoke(item.value)
                if (t == null) {
                    it.remove()
                    gone.add(item.value)
                    continue
                }
                item.note(t)
            }

            val waited = now - item.deferredNs
            if (waited >= WALL_BOUND_NS) {
                it.remove()
                overdue.add(item.value)
                if (item.flyingToPoint) {
                    overdueFlying++
                }
                overdueWaited = max(overdueWaited, waited)
                if (overdue.size == 1) {
                    overdueDue = item.due
                    overduePresented = item.presented
                    overdueFrames = item.framesSinceDue
                }
            } else if (clientTicks > item.deadline && (times == null || item.presented >= item.due + PRESENTED_DEADLINE_STEPS)) {
                it.remove()
                if (item.framesSinceDue > 0) {
                    faulty.add(item.value)
                    if (item.flyingToPoint) {
                        faultyFlying++
                    }
                    if (faulty.size == 1) {
                        faultyDue = item.due
                        faultyPresented = item.presented
                        faultyFrames = item.framesSinceDue
                    }
                } else {
                    stalled.add(item.value)
                    longest = max(longest, item.mostTicksWithoutFrame)
                }
            }
        }

        return Late(
            stalled, longest, framelessSince,
            faulty, faultyFlying, faultyDue, faultyPresented, faultyFrames,
            overdue, overdueFlying, overdueDue, overduePresented, overdueFrames, overdueWaited,
            gone
        )
    }

    fun clear() {
        items.clear()
        framesThisTick = 0
        frameless = 0L
    }

    companion object {
        const val AT_POINT_DEADLINE_TICKS: Long = 2L
        const val PRESENTED_DEADLINE_STEPS: Double = 2.0
        const val WALL_BOUND_NS: Long = 5_000_000_000L
        const val MIN_DEADLINE_RATE: Double = 0.5

        @JvmStatic
        fun flyingDeadlineTicks(remainingSteps: Double, rate: Double): Long {
            require(remainingSteps.isFinite() && rate.isFinite()) {
                "Remaining $remainingSteps steps at rate $rate"
            }
            return ceil(remainingSteps.coerceAtLeast(0.0) / max(rate, MIN_DEADLINE_RATE)).toLong() + AT_POINT_DEADLINE_TICKS
        }
    }

    private class Item<T>(
        val value: T,
        val deferredAt: Long,
        val deadline: Long,
        val flyingToPoint: Boolean,
        val deferredNs: Long
    ) {
        var frames: Int = 0
        var framesSinceDue: Int = 0
        var due: Double = Double.NaN
        var presented: Double = Double.NaN
        var lastFrameTick: Long = deferredAt
        var mostTicksWithoutFrame: Long = 0L

        fun note(t: RoundTimes) {
            if (!t.dueAtRest.isNaN()) {
                if (!due.isNaN() && t.dueAtRest > due) {
                    framesSinceDue = 0
                }
                due = t.dueAtRest
            }
            presented = t.presented
        }
    }

    class Late<T>(
        val stalled: List<T>,
        val longestStallTicks: Long,
        val stallStartedAt: Long,
        val faulty: List<T>,
        val faultyFlying: Int,
        val faultyDueAtRest: Double,
        val faultyPresented: Double,
        val faultyFramesSinceDue: Int,
        val overdue: List<T>,
        val overdueFlying: Int,
        val overdueDueAtRest: Double,
        val overduePresented: Double,
        val overdueFramesSinceDue: Int,
        val overdueWaitedNs: Long,
        val gone: List<T>
    ) {
        val isEmpty: Boolean
            get() = stalled.isEmpty() && faulty.isEmpty() && overdue.isEmpty() && gone.isEmpty()
    }

    class RoundTimes(
        val presented: Double,
        val oldPresented: Double,
        val dueAtRest: Double
    )
}
