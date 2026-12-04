package com.atsuishio.superbwarfare.api.vehicle.render

internal class FarTerrainFrameGate {
    var revision: Long = -1L
        private set

    var acknowledged: Long = -1L
        private set

    var committed: Long = -1L
        private set

    private var lastActivity: Long = 0L

    fun clear() {
        revision = -1L
        acknowledged = -1L
        committed = -1L
        lastActivity = 0L
    }

    fun plan(next: Long, tick: Long): Boolean {
        if (next < 0L || next < revision) return false
        lastActivity = tick
        if (next == revision) return false
        revision = next
        acknowledged = -1L
        return true
    }

    fun acknowledge() {
        acknowledged = revision
    }

    fun acceptFrame(frameRevision: Long, tick: Long): Boolean {
        if (revision < 0L || frameRevision != revision) return false
        lastActivity = tick
        return true
    }

    fun commit(frameRevision: Long) {
        if (revision >= 0L && frameRevision == revision) {
            committed = frameRevision
        }
    }

    fun age(tick: Long): Long = tick - lastActivity

    fun ready(tick: Long): Boolean = committed >= 0L && tick >= lastActivity
}
