package com.atsuishio.superbwarfare.api.aircraft

object AircraftCountermeasureWire {
    private const val RADAR_EMITTING_FLAG: Int = Int.MIN_VALUE
    private const val COUNTS_FLAG: Int = Int.MIN_VALUE
    private const val PROGRAM_SHIFT: Int = 22
    private const val CHAFF_BURST_SHIFT: Int = 24
    private const val FLARE_BURST_SHIFT: Int = 26
    const val COUNT_MAX: Int = 2047

    @JvmOverloads
    fun pack(
        flares: Int,
        chaff: Int,
        threat: Int,
        emitting: Boolean,
        incoming: Int = 0,
        radarEmitting: Boolean = false,
    ): Int {
        return flares.coerceIn(0, 255) or
            (chaff.coerceIn(0, 65535) shl 8) or
            (threat.coerceIn(0, 3) shl 24) or
            (if (emitting) 67108864 else 0) or
            ((incoming and 15) shl 27) or
            (if (radarEmitting) RADAR_EMITTING_FLAG else 0)
    }

    fun flares(value: Int): Int = value and 255

    fun chaff(value: Int): Int = (value ushr 8) and 65535

    fun threat(value: Int): Int = (value ushr 24) and 3

    fun emitting(value: Int): Boolean = (value and 67108864) != 0

    fun incoming(value: Int): Int = (value ushr 27) and 15

    fun radarEmitting(value: Int): Boolean = (value and RADAR_EMITTING_FLAG) != 0

    @JvmOverloads
    fun packCounts(
        flares: Int,
        chaff: Int,
        program: Int = 0,
        chaffBurstSeq: Int = 0,
        flareBurstSeq: Int = 0,
    ): Int {
        return COUNTS_FLAG or
            flares.coerceIn(0, COUNT_MAX) or
            (chaff.coerceIn(0, COUNT_MAX) shl 11) or
            ((program and 3) shl PROGRAM_SHIFT) or
            ((chaffBurstSeq and 3) shl CHAFF_BURST_SHIFT) or
            ((flareBurstSeq and 3) shl FLARE_BURST_SHIFT)
    }

    @JvmOverloads
    fun packTimers(
        flareCooldown: Int,
        chaffCooldown: Int,
        program: Int = 0,
        chaffBurstSeq: Int = 0,
        flareBurstSeq: Int = 0,
    ): Int {
        return flareCooldown.coerceIn(0, 511) or
            (chaffCooldown.coerceIn(0, 511) shl 9) or
            ((program and 3) shl PROGRAM_SHIFT) or
            ((chaffBurstSeq and 3) shl CHAFF_BURST_SHIFT) or
            ((flareBurstSeq and 3) shl FLARE_BURST_SHIFT)
    }

    fun hasCounts(timers: Int): Boolean = (timers and COUNTS_FLAG) != 0

    fun flareCount(timers: Int): Int = timers and COUNT_MAX

    fun chaffCount(timers: Int): Int = (timers ushr 11) and COUNT_MAX

    fun program(timers: Int): Int = (timers ushr PROGRAM_SHIFT) and 3

    fun chaffBurstSeq(timers: Int): Int = (timers ushr CHAFF_BURST_SHIFT) and 3

    fun flareBurstSeq(timers: Int): Int = (timers ushr FLARE_BURST_SHIFT) and 3

    fun flareCooldown(timers: Int): Int = if (hasCounts(timers)) 0 else timers and 511

    fun chaffCooldown(timers: Int): Int = if (hasCounts(timers)) 0 else (timers shr 9) and 511
}
