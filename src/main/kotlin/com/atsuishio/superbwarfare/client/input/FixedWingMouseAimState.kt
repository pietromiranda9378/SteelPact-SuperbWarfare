package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimMath.Basis
import org.joml.Matrix4fc
import org.joml.Vector3d
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.math.tan

class FixedWingMouseAimState {
    private var frame: Long = Long.MIN_VALUE
    private var nanos: Long = 0L
    private var mouseX: Double = 0.0
    private var mouseY: Double = 0.0
    private var basis: Basis? = null
    private var body: Basis? = null
    private var director: Basis? = null
    private var directorInputNanos: Long = 0L
    private var target: FixedWingPilotIntent? = null
    private var presented: FixedWingPilotIntent? = null
    private var centering: Boolean = false
    private var gestureStart: FixedWingPilotIntent? = null
    private var gestureTarget: FixedWingPilotIntent? = null
    private var gestureVertical: FixedWingPilotIntent? = null
    private var qualificationFrame: Long = Long.MIN_VALUE
    private var deliberateDown: Double = 0.0
    private var deliberateUp: Double = 0.0
    private var lowerTurnRequested: Boolean = false
    private var mouseGestureFrame: Long = Long.MIN_VALUE
    private var lastMouseGestureNanos: Long = 0L

    fun consumedMouseGesture(frameId: Long): Boolean = mouseGestureFrame == frameId

    fun constrainTargets(constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent) {
        target = target?.let(constrain)
        presented = presented?.let(constrain)
    }

    fun sample(
        frameId: Long,
        nowNanos: Long,
        source: FixedWingPilotIntent,
        currentBasis: Basis,
        cursorX: Double,
        cursorY: Double,
        sensitivity: Double,
        inverted: Boolean,
        centeringPending: Boolean,
        constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent = { it }
    ): FixedWingPilotIntent? {
        return sampleInternal(
            frameId = frameId,
            nowNanos = nowNanos,
            source = source,
            currentBasis = currentBasis,
            bodyBasis = null,
            cursorX = cursorX,
            cursorY = cursorY,
            sensitivity = sensitivity,
            inverted = inverted,
            centeringPending = centeringPending,
            constrain = constrain
        )
    }

    fun sampleHeld(
        frameId: Long,
        nowNanos: Long,
        source: FixedWingPilotIntent,
        currentBasis: Basis,
        bodyBasis: Basis,
        cursorX: Double,
        cursorY: Double,
        sensitivity: Double,
        inverted: Boolean,
        centeringPending: Boolean,
        constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent = { it }
    ): FixedWingPilotIntent? {
        return sampleInternal(
            frameId = frameId,
            nowNanos = nowNanos,
            source = source,
            currentBasis = currentBasis,
            bodyBasis = bodyBasis,
            cursorX = cursorX,
            cursorY = cursorY,
            sensitivity = sensitivity,
            inverted = inverted,
            centeringPending = centeringPending,
            constrain = constrain
        )
    }

    fun sampleHelicopter(
        frameId: Long,
        nowNanos: Long,
        source: FixedWingPilotIntent,
        currentBasis: Basis,
        bodyBasis: Basis,
        cursorX: Double,
        cursorY: Double,
        sensitivity: Double,
        inverted: Boolean,
        centeringPending: Boolean,
        constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent
    ): FixedWingPilotIntent? {
        return sampleInternal(
            frameId = frameId,
            nowNanos = nowNanos,
            source = source,
            currentBasis = currentBasis,
            bodyBasis = null,
            cursorX = cursorX,
            cursorY = cursorY,
            sensitivity = sensitivity,
            inverted = inverted,
            centeringPending = centeringPending,
            constrain = constrain,
            directorBody = bodyBasis
        )
    }

    private fun sampleInternal(
        frameId: Long,
        nowNanos: Long,
        source: FixedWingPilotIntent,
        currentBasis: Basis,
        bodyBasis: Basis?,
        cursorX: Double,
        cursorY: Double,
        sensitivity: Double,
        inverted: Boolean,
        centeringPending: Boolean,
        constrain: (FixedWingPilotIntent) -> FixedWingPilotIntent,
        directorBody: Basis? = null
    ): FixedWingPilotIntent? {
        if (!cursorX.isFinite() || !cursorY.isFinite() || !FixedWingMouseAimMath.validBasis(currentBasis)) {
            reset()
            return null
        }
        if (bodyBasis != null && !FixedWingMouseAimMath.validBasis(bodyBasis)) {
            reset()
            return null
        }
        if (directorBody != null && !FixedWingMouseAimMath.validBasis(directorBody)) {
            reset()
            return null
        }
        if (frame == frameId) {
            return presented
        }

        gestureStart = null
        gestureTarget = null
        gestureVertical = null

        val elapsed = (nowNanos - nanos) * 1.0E-9
        val baseline = target == null ||
            basis == null ||
            !elapsed.isFinite() ||
            elapsed < 0.0 ||
            centeringPending ||
            centering ||
            (bodyBasis != null && (body == null || elapsed > 0.5)) ||
            (directorBody != null && (director == null || elapsed > 0.5)) ||
            (directorBody == null && director != null)

        var raw = target ?: source
        var smooth = presented ?: source

        if (baseline) {
            clearInversionRequest()
            raw = source
            smooth = source
            directorInputNanos = nowNanos
        } else {
            val prevBody = body
            if (bodyBasis != null && prevBody != null) {
                raw = FixedWingMouseAimMath.rebase(raw, prevBody, bodyBasis)
                smooth = FixedWingMouseAimMath.rebase(smooth, prevBody, bodyBasis)
            }

            val dx = cursorX - mouseX
            val dy = cursorY - mouseY
            val userInput = (bodyBasis == null || source.manualMask == 0) &&
                sensitivity.isFinite() &&
                sensitivity > 0.0 &&
                (dx != 0.0 || dy != 0.0)
            val inputBasis = bodyBasis ?: currentBasis

            if (bodyBasis != null && !userInput && source.manualMask == 0) {
                raw = FixedWingMouseAimMath.relax(raw, bodyBasis, elapsed)
            }

            if (directorBody != null && !userInput && source.manualMask == 0) {
                val returnElapsed = ((nowNanos - max(nanos, directorInputNanos + HelicopterDirectorSpring.QUIET_NANOS)) * 1.0E-9)
                    .coerceAtLeast(0.0)
                raw = FixedWingMouseAimMath.relax(
                    raw,
                    directorBody,
                    returnElapsed,
                    HelicopterDirectorSpring.RETURN_HALF_LIFE_SECONDS
                )
            }

            if (userInput) {
                gestureStart = raw
                if (dy != 0.0) {
                    gestureVertical = acceptedVerticalOnly(raw, inputBasis, dx, dy, sensitivity, inverted)?.let(constrain)
                }
            }

            val rotated = if (bodyBasis != null && source.manualMask != 0) {
                raw
            } else if (directorBody != null && userInput) {
                HelicopterDirectorSpring.rotate(raw, inputBasis, directorBody, dx, dy, sensitivity, inverted)
            } else {
                FixedWingMouseAimMath.rotate(raw, inputBasis, dx, dy, sensitivity, inverted)
            }

            if (rotated != null) {
                raw = if (userInput) constrain(rotated) else rotated
                if (userInput) {
                    gestureTarget = raw
                    mouseGestureFrame = frameId
                    lastMouseGestureNanos = nowNanos
                    directorInputNanos = nowNanos
                }
            }

            smooth = FixedWingMouseAimMath.smooth(smooth, raw.copy(manualMask = source.manualMask), elapsed)
        }

        if (bodyBasis != null && source.manualMask != 0) {
            clearInversionRequest()
        }

        frame = frameId
        nanos = nowNanos
        mouseX = cursorX
        mouseY = cursorY
        basis = currentBasis
        body = bodyBasis
        director = directorBody
        target = raw.copy(manualMask = source.manualMask)
        presented = smooth.copy(manualMask = source.manualMask)
        centering = centeringPending
        return presented
    }

    fun inversionRequested(
        modelView: Matrix4fc,
        projection: Matrix4fc,
        noseX: Double,
        noseY: Double,
        noseZ: Double
    ): Boolean {
        if (qualificationFrame == frame) {
            return lowerTurnRequested
        }
        qualificationFrame = frame

        fun down(intent: FixedWingPilotIntent): Double? {
            val activeBody = body
            return if (activeBody != null) {
                val local: Vector3d = FixedWingMouseAimMath.localDirection(intent, activeBody)
                (-local.y / max(abs(local.z), 1.0E-8) / tan(Math.toRadians(35.0))).coerceIn(-1.0, 1.0)
            } else {
                FixedWingMouseAimMath.screenVerticalError(intent, noseX, noseY, noseZ, modelView, projection)?.toDouble()
            }
        }

        val currentPresented = presented ?: return false
        if (down(currentPresented) == null) {
            clearInversionRequest()
            return false
        }
        val raw = target ?: run {
            clearInversionRequest()
            return false
        }

        val noseLength = sqrt(noseX * noseX + noseY * noseY + noseZ * noseZ)
        if (!noseLength.isFinite() || noseLength < 1.0E-8) {
            clearInversionRequest()
            return false
        }

        if (lowerTurnRequested &&
            (raw.directionX * noseX + raw.directionY * noseY + raw.directionZ * noseZ) / noseLength >= CAPTURE_ALIGNMENT &&
            nanos - lastMouseGestureNanos >= CAPTURE_IDLE_NANOS
        ) {
            clearInversionRequest()
            return false
        }

        val rawDown = down(raw)
        if (rawDown == null || (!lowerTurnRequested && rawDown <= LOWER_CLEAR)) {
            clearInversionRequest()
            return false
        }

        val start = gestureStart ?: return lowerTurnRequested
        val gestureDown = gestureTarget?.let(::down)
        if (gestureDown == null || (!lowerTurnRequested && gestureDown <= LOWER_CLEAR)) {
            clearInversionRequest()
            return false
        }

        val vertical = gestureVertical
        if (vertical == null) {
            if (!lowerTurnRequested) {
                deliberateDown = 0.0
            }
            return lowerTurnRequested
        }

        val startDown = down(start)
        val verticalDown = down(vertical)
        if (startDown == null || verticalDown == null) {
            clearInversionRequest()
            return false
        }

        val delta = verticalDown - startDown
        if (delta > 0.0) {
            deliberateUp = 0.0
            deliberateDown = (deliberateDown + delta).coerceAtMost(DELIBERATE_DOWN)
            if (deliberateDown >= DELIBERATE_DOWN && gestureDown > LOWER_ACQUIRE) {
                lowerTurnRequested = true
            }
        } else if (lowerTurnRequested) {
            deliberateUp = (deliberateUp - delta).coerceAtMost(DELIBERATE_DOWN)
            if (deliberateUp >= DELIBERATE_DOWN) {
                clearInversionRequest()
            }
        } else {
            deliberateDown = 0.0
        }

        return lowerTurnRequested
    }

    fun clearInversionRequest() {
        lowerTurnRequested = false
        deliberateDown = 0.0
        deliberateUp = 0.0
        gestureStart = null
        gestureTarget = null
        gestureVertical = null
    }

    private fun acceptedVerticalOnly(
        start: FixedWingPilotIntent,
        basis: Basis,
        dx: Double,
        dy: Double,
        sensitivity: Double,
        inverted: Boolean
    ): FixedWingPilotIntent? {
        val pixelScale = min(1.0, FixedWingMouseAimMath.MAX_PIXELS_PER_SAMPLE / hypot(dx, dy))
        val angle = Vector3d(basis.up)
            .mul(Math.toRadians(-dx * pixelScale * sensitivity * FixedWingMouseAimMath.DEGREES_PER_PIXEL))
            .fma(
                Math.toRadians(-dy * pixelScale * sensitivity * FixedWingMouseAimMath.DEGREES_PER_PIXEL) * (if (inverted) -1.0 else 1.0),
                basis.right
            )
            .length()
        if (!angle.isFinite() || angle == 0.0) {
            return null
        }
        return FixedWingMouseAimMath.rotate(
            start,
            basis,
            0.0,
            dy * pixelScale * min(1.0, FixedWingMouseAimMath.MAX_RADIANS_PER_SAMPLE / angle),
            sensitivity,
            inverted
        )
    }

    fun reset() {
        mouseGestureFrame = Long.MIN_VALUE
        lastMouseGestureNanos = 0L
        frame = Long.MIN_VALUE
        nanos = 0L
        basis = null
        body = null
        director = null
        directorInputNanos = 0L
        target = null
        presented = null
        centering = false
        qualificationFrame = Long.MIN_VALUE
        clearInversionRequest()
    }

    private companion object {
        const val DELIBERATE_DOWN = 0.25
        const val LOWER_ACQUIRE = 0.6
        const val LOWER_CLEAR = 0.35
        const val CAPTURE_ALIGNMENT = 0.9998476951563913
        const val CAPTURE_IDLE_NANOS = 100_000_000L
    }
}
