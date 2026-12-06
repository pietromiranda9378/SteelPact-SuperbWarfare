package com.atsuishio.superbwarfare.diagnostics

object FramePhases {
    @JvmField
    var active: Boolean = false

    @JvmField
    var entitiesStart: Long = 0L

    @JvmField
    var entitiesNanos: Long = 0L

    @JvmField
    var particlesStart: Long = 0L

    @JvmField
    var particlesNanos: Long = 0L

    @JvmField
    var tickStart: Long = 0L

    @JvmField
    var tickNanos: Long = 0L

    @JvmField
    var ticks: Int = 0

    @JvmField
    var renderStart: Long = 0L

    @JvmField
    var renderNanos: Long = 0L

    @JvmField
    var joins: Int = 0

    @JvmField
    var meshUploads: Int = 0

    @JvmField
    var meshUploadNanos: Long = 0L

    fun reset() {
        entitiesNanos = 0L
        particlesNanos = 0L
        tickNanos = 0L
        ticks = 0
        renderNanos = 0L
        joins = 0
        meshUploads = 0
        meshUploadNanos = 0L
    }
}
