package com.atsuishio.superbwarfare.api.vehicle.flight

data class FixedWingSweepProfile @JvmOverloads constructor(
    val minSweepDegrees: Double,
    val maxSweepDegrees: Double,
    val travelPerTick: Double = DEFAULT_TRAVEL_PER_TICK,
    val extendedLiftRefSpeedScale: Double = DEFAULT_EXTENDED_LIFT_REF_SPEED_SCALE,
    val sweptLiftRefSpeedScale: Double = DEFAULT_SWEPT_LIFT_REF_SPEED_SCALE,
    val extendedLiftSlopeScale: Double = DEFAULT_EXTENDED_LIFT_SLOPE_SCALE,
    val sweptLiftSlopeScale: Double = DEFAULT_SWEPT_LIFT_SLOPE_SCALE,
    val extendedInducedDragScale: Double = DEFAULT_EXTENDED_INDUCED_DRAG_SCALE,
    val sweptInducedDragScale: Double = DEFAULT_SWEPT_INDUCED_DRAG_SCALE,
    val extendedParasiteDragScale: Double = DEFAULT_EXTENDED_PARASITE_DRAG_SCALE,
    val sweptParasiteDragScale: Double = DEFAULT_SWEPT_PARASITE_DRAG_SCALE,
    val extendedWaveDragScale: Double = DEFAULT_EXTENDED_WAVE_DRAG_SCALE,
    val sweptWaveDragScale: Double = DEFAULT_SWEPT_WAVE_DRAG_SCALE,
    val extendedWaveDragOnsetShiftMach: Double = DEFAULT_EXTENDED_WAVE_DRAG_ONSET_SHIFT_MACH,
    val sweptWaveDragOnsetShiftMach: Double = DEFAULT_SWEPT_WAVE_DRAG_ONSET_SHIFT_MACH,
    val extendedSoftSpeedLimitScale: Double = DEFAULT_EXTENDED_SOFT_SPEED_LIMIT_SCALE,
    val sweptSoftSpeedLimitScale: Double = DEFAULT_SWEPT_SOFT_SPEED_LIMIT_SCALE,
    val extendedRollRateScale: Double = DEFAULT_EXTENDED_ROLL_RATE_SCALE,
    val sweptRollRateScale: Double = DEFAULT_SWEPT_ROLL_RATE_SCALE,
    val extendedPitchRateScale: Double = DEFAULT_EXTENDED_PITCH_RATE_SCALE,
    val sweptPitchRateScale: Double = DEFAULT_SWEPT_PITCH_RATE_SCALE,
    val extendedMaxLoadScale: Double = DEFAULT_EXTENDED_MAX_LOAD_SCALE,
    val sweptMaxLoadScale: Double = DEFAULT_SWEPT_MAX_LOAD_SCALE,
) {
    init {
        require(
            minSweepDegrees.isFinite() &&
                maxSweepDegrees.isFinite() &&
                minSweepDegrees in 0.0..85.0 &&
                maxSweepDegrees > minSweepDegrees &&
                maxSweepDegrees <= 89.0
        ) { "Invalid wing sweep angle range: $minSweepDegrees..$maxSweepDegrees" }
        require(travelPerTick.isFinite() && travelPerTick in 0.001..1.0) {
            "Invalid wing sweep travelPerTick: $travelPerTick"
        }
        val scales = doubleArrayOf(
            extendedLiftRefSpeedScale,
            sweptLiftRefSpeedScale,
            extendedLiftSlopeScale,
            sweptLiftSlopeScale,
            extendedInducedDragScale,
            sweptInducedDragScale,
            extendedParasiteDragScale,
            sweptParasiteDragScale,
            extendedWaveDragScale,
            sweptWaveDragScale,
            extendedSoftSpeedLimitScale,
            sweptSoftSpeedLimitScale,
            extendedRollRateScale,
            sweptRollRateScale,
            extendedPitchRateScale,
            sweptPitchRateScale,
            extendedMaxLoadScale,
            sweptMaxLoadScale,
        )
        require(scales.all { it.isFinite() && it in 0.1..5.0 }) {
            "Wing sweep aerodynamic scales must be finite and in 0.1..5.0"
        }
        require(extendedWaveDragOnsetShiftMach.isFinite() && extendedWaveDragOnsetShiftMach in -0.5..0.5) {
            "Invalid extendedWaveDragOnsetShiftMach: $extendedWaveDragOnsetShiftMach"
        }
        require(sweptWaveDragOnsetShiftMach.isFinite() && sweptWaveDragOnsetShiftMach in -0.5..0.5) {
            "Invalid sweptWaveDragOnsetShiftMach: $sweptWaveDragOnsetShiftMach"
        }
    }

    private fun clamp(sweep: Double): Double =
        if (sweep.isFinite()) sweep.coerceIn(0.0, 1.0) else 0.0

    private fun lerp(extended: Double, swept: Double, sweep: Double): Double =
        extended + (swept - extended) * clamp(sweep)

    fun angleDegrees(sweep: Double): Double = lerp(minSweepDegrees, maxSweepDegrees, sweep)

    fun liftRefSpeedScale(sweep: Double): Double = lerp(extendedLiftRefSpeedScale, sweptLiftRefSpeedScale, sweep)

    fun liftSlopeScale(sweep: Double): Double = lerp(extendedLiftSlopeScale, sweptLiftSlopeScale, sweep)

    fun inducedDragScale(sweep: Double): Double = lerp(extendedInducedDragScale, sweptInducedDragScale, sweep)

    fun parasiteDragScale(sweep: Double): Double = lerp(extendedParasiteDragScale, sweptParasiteDragScale, sweep)

    fun waveDragScale(sweep: Double): Double = lerp(extendedWaveDragScale, sweptWaveDragScale, sweep)

    fun waveDragOnsetShiftMach(sweep: Double): Double = lerp(extendedWaveDragOnsetShiftMach, sweptWaveDragOnsetShiftMach, sweep)

    fun softSpeedLimitScale(sweep: Double): Double = lerp(extendedSoftSpeedLimitScale, sweptSoftSpeedLimitScale, sweep)

    fun rollRateScale(sweep: Double): Double = lerp(extendedRollRateScale, sweptRollRateScale, sweep)

    fun pitchRateScale(sweep: Double): Double = lerp(extendedPitchRateScale, sweptPitchRateScale, sweep)

    fun maxLoadScale(sweep: Double): Double = lerp(extendedMaxLoadScale, sweptMaxLoadScale, sweep)

    companion object {
        const val DEFAULT_TRAVEL_PER_TICK: Double = 0.02
        const val DEFAULT_EXTENDED_LIFT_REF_SPEED_SCALE: Double = 0.86
        const val DEFAULT_SWEPT_LIFT_REF_SPEED_SCALE: Double = 1.22
        const val DEFAULT_EXTENDED_LIFT_SLOPE_SCALE: Double = 1.15
        const val DEFAULT_SWEPT_LIFT_SLOPE_SCALE: Double = 0.82
        const val DEFAULT_EXTENDED_INDUCED_DRAG_SCALE: Double = 0.72
        const val DEFAULT_SWEPT_INDUCED_DRAG_SCALE: Double = 1.55
        const val DEFAULT_EXTENDED_PARASITE_DRAG_SCALE: Double = 1.45
        const val DEFAULT_SWEPT_PARASITE_DRAG_SCALE: Double = 0.76
        const val DEFAULT_EXTENDED_WAVE_DRAG_SCALE: Double = 1.7
        const val DEFAULT_SWEPT_WAVE_DRAG_SCALE: Double = 0.65
        const val DEFAULT_EXTENDED_WAVE_DRAG_ONSET_SHIFT_MACH: Double = -0.14
        const val DEFAULT_SWEPT_WAVE_DRAG_ONSET_SHIFT_MACH: Double = 0.1
        const val DEFAULT_EXTENDED_SOFT_SPEED_LIMIT_SCALE: Double = 0.78
        const val DEFAULT_SWEPT_SOFT_SPEED_LIMIT_SCALE: Double = 1.08
        const val DEFAULT_EXTENDED_ROLL_RATE_SCALE: Double = 0.88
        const val DEFAULT_SWEPT_ROLL_RATE_SCALE: Double = 1.28
        const val DEFAULT_EXTENDED_PITCH_RATE_SCALE: Double = 1.12
        const val DEFAULT_SWEPT_PITCH_RATE_SCALE: Double = 0.88
        const val DEFAULT_EXTENDED_MAX_LOAD_SCALE: Double = 1.05
        const val DEFAULT_SWEPT_MAX_LOAD_SCALE: Double = 0.96
    }
}
