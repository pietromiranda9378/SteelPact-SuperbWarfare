package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3

object PresentedImpact {
    @JvmStatic
    fun drawnAtContact(clock: PresentationClock?): Boolean {
        return clock != null && clock.reachedContact
    }

    @JvmStatic
    fun point(state: ClientImpactState, clock: PresentationClock?): Vec3? {
        val p = state.point ?: return null
        return if (drawnAtContact(clock)) p else null
    }

    @JvmStatic
    fun confirmed(state: ClientImpactState, clock: PresentationClock?): Boolean {
        return state.confirmed && point(state, clock) != null
    }

    @JvmStatic
    fun pending(state: ClientImpactState, clock: PresentationClock?): Boolean {
        return (state.point != null || state.pending) && !drawnAtContact(clock)
    }

    @JvmStatic
    fun pendingStep(state: ClientImpactState, clock: PresentationClock?): Int {
        if (!pending(state, clock)) {
            return Int.MIN_VALUE
        }
        return if (state.pending) {
            state.pendingFinalStep
        } else {
            checkNotNull(clock) { "Pending impact without a presentation" }
            clock.contactStep
        }
    }

    @JvmStatic
    fun pendingAt(state: ClientImpactState, clock: PresentationClock?): Double {
        if (!pending(state, clock)) {
            return Double.NaN
        }
        return if (state.pending) {
            state.pendingFinalStep.toDouble()
        } else {
            checkNotNull(clock) { "Pending impact without a presentation" }
            clock.contactAt
        }
    }

    @JvmStatic
    fun impactAt(state: ClientImpactState, clock: PresentationClock?): Double {
        return if (point(state, clock) != null) clock!!.contactAt else Double.NaN
    }

    @JvmStatic
    fun stallHeld(state: ClientImpactState, clock: PresentationClock?, removed: Boolean): Boolean {
        return clock != null && clock.held && point(state, clock) == null && !removed
    }

    @JvmStatic
    fun farFlightPaused(
        state: ClientImpactState,
        presentation: ClientFlightPresentation,
        removed: Boolean
    ): Boolean {
        return presentation.farFlightHeld && stallHeld(state, presentation.clock, removed)
    }
}
