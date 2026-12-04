package com.atsuishio.superbwarfare.network

enum class VehicleDismountEdge {
    PRESS,
    RELEASE,
    CANCEL,
}

enum class VehicleDismountGestureResult {
    IGNORED,
    ARMED,
    RELEASED,
    COMPLETED,
}

class VehicleDismountGesture(
    private val windowNanos: Long = CLIENT_WINDOW_NANOS,
) {
    private var firstPressNanos: Long? = null
    private var released = false

    fun expired(nowNanos: Long): Boolean {
        return firstPressNanos?.let { (nowNanos - it) !in 0L..windowNanos } ?: false
    }

    fun clear() {
        firstPressNanos = null
        released = false
    }

    fun accept(edge: VehicleDismountEdge, nowNanos: Long): VehicleDismountGestureResult {
        if (expired(nowNanos) || edge == VehicleDismountEdge.CANCEL) {
            clear()
        }
        return when (edge) {
            VehicleDismountEdge.CANCEL -> VehicleDismountGestureResult.IGNORED
            VehicleDismountEdge.PRESS -> {
                if (firstPressNanos == null) {
                    firstPressNanos = nowNanos
                    VehicleDismountGestureResult.ARMED
                } else if (released) {
                    clear()
                    VehicleDismountGestureResult.COMPLETED
                } else {
                    VehicleDismountGestureResult.IGNORED
                }
            }
            VehicleDismountEdge.RELEASE -> {
                if (firstPressNanos != null && !released) {
                    released = true
                    VehicleDismountGestureResult.RELEASED
                } else {
                    VehicleDismountGestureResult.IGNORED
                }
            }
        }
    }

    companion object {
        const val CLIENT_WINDOW_NANOS = 350_000_000L
        const val SERVER_WINDOW_NANOS = 700_000_000L
    }
}

class VehicleDismountAdmission<C> {
    private val gesture = VehicleDismountGesture(VehicleDismountGesture.SERVER_WINDOW_NANOS)
    private var context: C? = null
    private var lastSequence = 0L

    fun clearGesture() {
        context = null
        gesture.clear()
    }

    fun validate(current: C?, nowNanos: Long) {
        if (current == null || current != context || gesture.expired(nowNanos)) {
            clearGesture()
        }
    }

    fun accept(
        claimed: C,
        current: C?,
        sequence: Long,
        edge: VehicleDismountEdge,
        nowNanos: Long,
    ): VehicleDismountGestureResult {
        if (sequence <= 0L || sequence <= lastSequence) {
            return VehicleDismountGestureResult.IGNORED
        }
        if (current != null && claimed == current) {
            lastSequence = sequence
            validate(current, nowNanos)
            context = current
            return gesture.accept(edge, nowNanos)
        }
        clearGesture()
        return VehicleDismountGestureResult.IGNORED
    }
}
