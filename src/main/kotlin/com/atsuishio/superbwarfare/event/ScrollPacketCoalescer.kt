package com.atsuishio.superbwarfare.event

class ScrollPacketCoalescer {
    private var scopeSwitches = 0
    private var zoomFov = 0.0
    private var mortarAngle = 0.0

    fun addScopeSwitch(scroll: Double) {
        if (scroll != 0.0) {
            scopeSwitches++
        }
    }

    fun addZoomFov(scroll: Double) {
        zoomFov += scroll
    }

    fun addMortarAngle(scroll: Double) {
        mortarAngle += scroll
    }

    fun drain(): Flush {
        val flush = Flush(scopeSwitches % 2 == 1, zoomFov, mortarAngle)
        clear()
        return flush
    }

    fun clear() {
        scopeSwitches = 0
        zoomFov = 0.0
        mortarAngle = 0.0
    }

    data class Flush(
        val switchScope: Boolean,
        val zoomFov: Double,
        val mortarAngle: Double
    ) {
        val isEmpty: Boolean
            get() = !switchScope && zoomFov == 0.0 && mortarAngle == 0.0
    }
}
