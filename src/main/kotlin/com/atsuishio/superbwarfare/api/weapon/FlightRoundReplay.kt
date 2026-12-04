package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

class FlightRoundReplay(
    val launchTime: Double,
    origin: Vec3,
    velocity: Vec3,
    private val gravity: Double,
    private val maximumAge: Int,
    private val fastThrowable: Boolean = false
) {
    var trackedExtendedFlight: Boolean = false
        internal set

    private var sweptUntil: Double? = null
    private val states = ArrayList<State>()
    private var terminal: State? = null
    private var terminalImpact: Boolean = false

    var clipSource: UUID? = null
        internal set

    private var walkFrom: State? = null
    private var walkedSteps: Int = 0
    private var contact: Contact? = null
    private var contactPresented: Boolean = false
    private var presentTerminal: Boolean = false
    private var terminalShownUntil: Double? = null
    private var maxPresented: Double = Double.NEGATIVE_INFINITY

    init {
        require(launchTime.isFinite() && finite(origin) && finite(velocity) && gravity.isFinite())
        require(maximumAge in 1..12000)
        states.add(State(launchTime, origin, velocity))
    }

    fun impactPoint(): Vec3? {
        val end = terminal
        if (end != null && terminalImpact) {
            return end.position
        }
        return if (contactPresented) contact?.position else null
    }

    fun impactConfirmed(): Boolean = terminal != null && terminalImpact

    fun impactPending(): Boolean = pendingEnd() != null

    fun impactPendingAge(): Double = pendingEnd()?.age ?: Double.NaN

    private fun pendingEnd(): Contact? {
        val end = terminal
        val target = if (end != null) {
            if (!terminalImpact) return null
            Contact(end.time, end.position, end.velocity, end.age)
        } else {
            contact ?: return null
        }
        return if (maxPresented < target.time) target else null
    }

    @JvmOverloads
    fun accept(
        time: Double,
        position: Vec3,
        velocity: Vec3,
        ended: Boolean,
        held: Boolean = false,
        simulationAge: Double = time - launchTime,
        impact: Boolean = false
    ) {
        if (!time.isFinite() ||
            time < launchTime ||
            (!trackedExtendedFlight && time > launchTime + 24000) ||
            !finite(position) ||
            !finite(velocity)
        ) {
            return
        }

        val state = State(time, position, velocity, held, simulationAge)
        if (ended) {
            val currentTerminal = terminal
            if (currentTerminal != null && time >= currentTerminal.time) {
                return
            }
            terminal = state
            terminalImpact = impact
            presentTerminal = impact && contactPresented
            return
        }

        val currentTerminal = terminal
        if (currentTerminal != null && time >= currentTerminal.time) {
            return
        }

        val existingIndex = states.indexOfFirst { it.time == time }
        if (existingIndex >= 0) {
            states[existingIndex] = state
        } else {
            states.add(state)
            if (states.size > 1) {
                states.sortBy { it.time }
            }
        }

        while (states.size > 64) {
            states.removeAt(1)
        }

        if (states.last() != walkFrom) {
            walkFrom = null
            walkedSteps = 0
            contact = null
            contactPresented = false
        }
    }

    fun stallHeld(): Boolean = stallHeldOn(maxPresented)

    fun farFlightPaused(): Boolean = farFlightPausedOn(maxPresented)

    fun stallHeldAt(requestedTime: Double): Boolean = stallHeldOn(presentedTimeFor(requestedTime))

    fun farFlightPausedAt(requestedTime: Double): Boolean = farFlightPausedOn(presentedTimeFor(requestedTime))

    private fun presentedTimeFor(requestedTime: Double): Double {
        require(requestedTime.isFinite()) { "Presentation time $requestedTime" }
        return bounded(requestedTime)
    }

    private fun bounded(requestedTime: Double): Double {
        val latest = clock?.latest() ?: return requestedTime
        return min(requestedTime, (latest + 8L).toDouble())
    }

    private fun stallHeldOn(time: Double): Boolean {
        if (farFlightPausedOn(time)) return true
        val activeClock = clock ?: return false
        val latest = activeClock.latest() ?: return false
        val end = terminal
        if (end != null && time >= end.time) return false
        return activeClock.stale() && time >= latest - 1.0
    }

    private fun farFlightPausedOn(time: Double): Boolean {
        val end = terminal
        if (end != null && time >= end.time) return false
        val state = states.lastOrNull { it.time <= time }
        return state != null && state.held
    }

    fun sample(requestedTime: Double): Sample? {
        if (!requestedTime.isFinite()) return null
        val serverTime = bounded(requestedTime)
        if (serverTime > maxPresented) {
            maxPresented = serverTime
        }

        if (serverTime < launchTime || (!trackedExtendedFlight && serverTime > launchTime + 24000)) {
            return null
        }

        val end = terminal
        if (end != null && serverTime > end.time) {
            if (!presentTerminal) return null
            val until = terminalShownUntil ?: (serverTime + 1.0).also { terminalShownUntil = it }
            return if (serverTime <= until) Sample(end.position, end.velocity, end.age) else null
        }

        val state = states.lastOrNull { it.time <= serverTime } ?: return null
        if (end != null && serverTime == end.time) {
            return Sample(end.position, end.velocity, end.age)
        }

        if (end == null && !state.held && state === states.last()) {
            val hit = contactBefore(state, serverTime)
            if (hit != null) {
                contactPresented = true
                return Sample(hit.position, hit.velocity, hit.age)
            }
        }

        val age = state.age + (if (state.held) 0.0 else serverTime - state.time)
        if (!trackedExtendedFlight && age > maximumAge) {
            return null
        }
        return Sample(positionAt(state, serverTime), velocityAt(state, serverTime), age)
    }

    fun sweepPresented(requestedTime: Double, visitor: SegmentVisitor) {
        if (!requestedTime.isFinite()) return
        val end = terminal
        val until = min(bounded(requestedTime), end?.time ?: Double.POSITIVE_INFINITY)
        var cursor = sweptUntil ?: states.lastOrNull { it.time <= until }?.time ?: return

        while (cursor < until) {
            val current = states.lastOrNull { it.time <= cursor } ?: return
            val next = states.firstOrNull { it.time > cursor }
            val segmentEnd = min(until, next?.time ?: Double.POSITIVE_INFINITY)
            val cappedEnd = if (trackedExtendedFlight) {
                segmentEnd
            } else {
                min(segmentEnd, current.time + maximumAge - current.age)
            }

            if (!current.held && cappedEnd > cursor) {
                val stepEnd = min(cappedEnd, current.time + floor(cursor - current.time) + 1.0)
                val hit = if (end == null && current === states.last()) contactBefore(current, stepEnd) else null
                val from = positionAt(current, cursor)
                val to = hit?.position ?: if (end != null && stepEnd == end.time && terminalImpact) {
                    end.position
                } else {
                    positionAt(current, stepEnd)
                }
                val alreadyAtContact = hit != null && hit.time <= cursor
                cursor = if (hit != null) segmentEnd else stepEnd
                sweptUntil = cursor
                if (!alreadyAtContact && from.distanceToSqr(to) > 1.0E-12 && !visitor.step(from, to)) {
                    return
                }
            } else {
                cursor = segmentEnd
                sweptUntil = segmentEnd
            }
        }
    }

    fun sampleAge(age: Double, presentedTime: Double): Sample? {
        if (!age.isFinite() ||
            age < 0.0 ||
            (!trackedExtendedFlight && age > maximumAge) ||
            !presentedTime.isFinite()
        ) {
            return null
        }

        val end = terminal
        if (end != null && age > end.age) {
            return null
        }

        for ((index, state) in states.withIndex()) {
            if (age < state.age || (state.held && age != state.age)) continue
            val time = state.time + (if (state.held) 0.0 else age - state.age)
            val next = states.getOrNull(index + 1)
            if (time <= presentedTime &&
                time < (next?.time ?: Double.POSITIVE_INFINITY) &&
                (end == null || time <= end.time)
            ) {
                val sample = sample(time)
                if (sample != null && abs(sample.age - age) < 1.0E-9) {
                    return sample
                }
            }
        }

        return if (end != null && end.age == age && end.time <= presentedTime) {
            sample(end.time)
        } else {
            null
        }
    }

    fun terminalTime(): Double? = terminal?.time

    private fun contactBefore(from: State, serverTime: Double): Contact? {
        val clip = clipper ?: return null
        if (walkFrom != from) {
            walkFrom = from
            walkedSteps = 0
            contact = null
            contactPresented = false
        }

        val existing = contact
        if (existing != null) {
            return if (serverTime >= existing.time) existing else null
        }

        val requestedStep = ceil(serverTime - from.time).toInt()
        val lastStep = if (trackedExtendedFlight) {
            requestedStep
        } else {
            requestedStep.coerceAtMost((maximumAge.toDouble() - from.age).toInt().coerceAtLeast(0))
        }

        while (walkedSteps < lastStep) {
            val step = walkedSteps + 1
            val start = positionAt(from, from.time + step - 1)
            val end = positionAt(from, from.time + step)
            walkedSteps = step
            val hit = clip.clip(start, end, clipSource)
            if (hit != null) {
                require(finite(hit)) { "Client contact test returned a non-finite point $hit" }
                val length = start.distanceTo(end)
                val fraction = if (length > 1.0E-9) (start.distanceTo(hit) / length).coerceIn(0.0, 1.0) else 0.0
                contact = Contact(
                    from.time + step - 1 + fraction,
                    hit,
                    velocityAt(from, from.time + step - 1),
                    from.age + step - 1 + fraction
                )
                break
            }
        }

        val resolved = contact
        return if (resolved != null && serverTime >= resolved.time) resolved else null
    }

    private fun positionAt(state: State, time: Double): Vec3 {
        if (state.held) return state.position
        val dt = time - state.time
        val steps = floor(dt)
        val partial = dt - steps
        if (!fastThrowable) {
            return state.position
                .add(state.velocity.scale(dt))
                .add(0.0, -gravity * (steps * (steps - 1) * 0.5 + steps * partial), 0.0)
        }

        var pos = state.position
        var vel = state.velocity
        val wholeSteps = steps.toInt()
        for (i in 0 until wholeSteps) {
            pos = pos.add(vel)
            vel = NominalProjectileMotion.afterFastThrowableAirStep(vel, gravity)
        }
        return pos.add(vel.scale(partial))
    }

    private fun velocityAt(state: State, time: Double): Vec3 {
        if (state.held) return state.velocity
        if (!fastThrowable) {
            return state.velocity.add(0.0, -gravity * floor(time - state.time), 0.0)
        }

        var vel = state.velocity
        val wholeSteps = floor(time - state.time).toInt()
        for (i in 0 until wholeSteps) {
            vel = NominalProjectileMotion.afterFastThrowableAirStep(vel, gravity)
        }
        return vel
    }

    fun interface Clipper {
        fun clip(from: Vec3, to: Vec3, source: UUID?): Vec3?
    }

    companion object {
        @JvmStatic
        var clipper: Clipper? = null

        @JvmStatic
        var clock: ServerClock? = null

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }
    }

    private class Contact(val time: Double, val position: Vec3, val velocity: Vec3, val age: Double)

    data class Sample(val position: Vec3, val velocity: Vec3, val age: Double) {
        val direction: Vec3
            get() = velocity.normalize()
    }

    fun interface SegmentVisitor {
        fun step(from: Vec3, to: Vec3): Boolean
    }

    interface ServerClock {
        fun latest(): Long?
        fun stale(): Boolean
    }

    data class State(
        val time: Double,
        val position: Vec3,
        val velocity: Vec3,
        val held: Boolean = false,
        val age: Double = 0.0
    )
}
