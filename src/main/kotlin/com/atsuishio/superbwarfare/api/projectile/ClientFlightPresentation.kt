package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import net.minecraft.world.phys.Vec3
import kotlin.math.max
import kotlin.math.min

class ClientFlightPresentation(spawnStep: Int, spawnPosition: Vec3) {
    val clock: PresentationClock = PresentationClock(spawnStep, spawnPosition)

    var physical: Vec3 = spawnPosition
        private set

    var drawn: Vec3 = spawnPosition
        private set

    var serverPaused: Boolean = false
        internal set

    var farFlightHeld: Boolean = false
        private set

    var stopAhead: Pair<Int, Vec3>? = null
        internal set

    fun tick(
        round: PresentedRound,
        serverSmoothed: Double?,
        serverNewest: Int?,
        rate: Double,
        eagerStep: Int,
        label: () -> String
    ) {
        val start = round.position()
        val previous = clock.presented
        if (start != drawn) {
            PresentationReport.movedBetweenTicks(start.distanceTo(drawn), label)
        }

        round.steps = round.steps - 1
        round.setPosition(physical)
        var completed = false

        try {
            if (serverPaused) {
                clock.hold()
            } else {
                clock.advance(serverSmoothed, serverNewest, rate)
            }

            farFlightHeld = serverPaused && clock.held
            val needed = min(
                max(clock.neededStep(), eagerStep),
                clock.oldestNeededStep() + BallisticSync.MAX_ALIGNED_STEPS - 2
            )

            while (!round.removed && round.steps < needed) {
                round.steps = round.steps + 1
                round.step()
                clock.record(round.steps, round.position())
            }

            completed = !round.removed
            if (completed) {
                val contact = clock.contactPoint
                if (contact != null && !clock.reachedContact) {
                    clock.approach(clock.contactStep, contact, previous)
                } else {
                    stopAhead?.let { (step, point) ->
                        clock.approach(step, point, previous)
                    }
                }
            }
        } finally {
            physical = round.position()
            drawn = if (completed) {
                clock.point()
            } else {
                clock.pointOrNull() ?: physical
            }
            round.setPosition(drawn)
        }
    }

    fun stopOnTakenStep(round: PresentedRound, step: Int, point: Vec3) {
        val segmentEnd = if (clock.contactStep == step) {
            clock.contactSegmentEnd!!
        } else {
            clock.positionAt(step) ?: run {
                Mod.LOGGER.error(
                    "[SBW PROJECTILE] Contact on step {}: copy position after that step is not kept (copy at step {}, presented {}); resting at contact point",
                    step,
                    round.steps,
                    clock.presented
                )
                point
            }
        }

        clock.contact(step, point, segmentEnd)
        physical = point
        repaint(round)
    }

    fun resume(round: PresentedRound, pathAt: (Int) -> Vec3?): Vec3? {
        val k0 = clock.oldestNeededStep()
        val f = clock.presented - k0
        val base0 = pathAt(k0) ?: return null
        val atPresented = if (f == 0.0) {
            base0
        } else {
            val base1 = pathAt(k0 + 1) ?: return null
            base0.lerp(base1, f)
        }

        val offset = drawn.subtract(atPresented)
        val last = max(round.steps, k0)
        val shifted = ArrayList<Vec3>(last - k0 + 1)
        for (k in k0..last) {
            val p = pathAt(k) ?: return null
            shifted.add(p.add(offset))
        }

        clock.clearContact()
        for ((index, p) in shifted.withIndex()) {
            clock.record(k0 + index, p)
        }

        physical = clock.positionAt(round.steps) ?: shifted.last()
        return offset
    }

    fun snap(round: PresentedRound, pathAt: (Int) -> Vec3?, at: Vec3) {
        val k0 = clock.oldestNeededStep()
        clock.clearContact()
        val last = max(round.steps, k0 + 1)
        for (k in k0..last) {
            clock.record(k, pathAt(k) ?: at)
        }

        physical = clock.positionAt(round.steps) ?: at
        drawn = clock.point()
        round.setPosition(drawn)
    }

    fun rebase(round: PresentedRound, step: Int, position: Vec3) {
        clock.rebase(step, position)
        physical = position
        drawn = position
        round.setPosition(position)
    }

    fun repaint(round: PresentedRound) {
        val point = clock.point()
        if (point != drawn) {
            drawn = point
            round.setPosition(point)
        }
    }

    fun presentedAt(partialTick: Float): Double {
        return clock.presentedAt(partialTick)
    }
}
