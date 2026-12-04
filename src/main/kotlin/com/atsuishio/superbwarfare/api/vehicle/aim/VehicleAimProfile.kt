package com.atsuishio.superbwarfare.api.vehicle.aim

class VehicleAimProfile private constructor(builder: Builder) {
    val channel: VehicleAimChannel = builder.channel
    val directionFrame: VehicleAimDirectionFrame = builder.directionFrame
    val yawRateDegreesPerSecond: Float = builder.yawRateDegreesPerSecond
    val pitchRateDegreesPerSecond: Float = builder.pitchRateDegreesPerSecond
    val minYaw: Float = builder.minYaw
    val maxYaw: Float = builder.maxYaw
    val minPitch: Float = builder.minPitch
    val maxPitch: Float = builder.maxPitch
    val softYawLimitDegrees: Float = builder.softYawLimitDegrees
    val softPitchLimitDegrees: Float = builder.softPitchLimitDegrees
    val lockToleranceDegrees: Float = builder.lockToleranceDegrees
    val defaultMode: VehicleAimMode = builder.defaultMode
    val snapToNeutralWhenInactive: Boolean = builder.snapToNeutralWhenInactive
    val neutralYaw: Float = builder.neutralYaw
    val neutralPitch: Float = builder.neutralPitch
    val geometricZeroDistanceBlocks: Int = builder.geometricZeroDistanceBlocks

    init {
        require(yawRateDegreesPerSecond.isFinite() && yawRateDegreesPerSecond >= 0.0f)
        require(pitchRateDegreesPerSecond.isFinite() && pitchRateDegreesPerSecond >= 0.0f)
        require(minYaw.isFinite() && maxYaw.isFinite() && minYaw <= maxYaw)
        require(minPitch.isFinite() && maxPitch.isFinite() && minPitch <= maxPitch)
        require(softYawLimitDegrees.isFinite() && softYawLimitDegrees >= 0.0f)
        require(softPitchLimitDegrees.isFinite() && softPitchLimitDegrees >= 0.0f)
        require(lockToleranceDegrees.isFinite() && lockToleranceDegrees >= 0.0f)
        require(neutralYaw.isFinite() && neutralPitch.isFinite())
        require(isSupportedGeometricZeroDistance(geometricZeroDistanceBlocks)) {
            "geometric zero must be 50, 100, or 200 blocks"
        }
        require(directionFrame !== VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL || channel == VehicleAimChannel.PASSENGER_WEAPON)
    }

    class Builder internal constructor(internal val channel: VehicleAimChannel) {
        internal var directionFrame: VehicleAimDirectionFrame = VehicleAimDirectionFrame.LEGACY_WORLD
        internal var yawRateDegreesPerSecond: Float = 0.0f
        internal var pitchRateDegreesPerSecond: Float = 0.0f
        internal var minYaw: Float = -180.0f
        internal var maxYaw: Float = 180.0f
        internal var minPitch: Float = -90.0f
        internal var maxPitch: Float = 90.0f
        internal var softYawLimitDegrees: Float = 0.0f
        internal var softPitchLimitDegrees: Float = 0.0f
        internal var lockToleranceDegrees: Float = 0.35f
        internal var defaultMode: VehicleAimMode = VehicleAimMode.PLAYER_LOOK_AIM
        internal var snapToNeutralWhenInactive: Boolean = false
        internal var neutralYaw: Float = 0.0f
        internal var neutralPitch: Float = 0.0f
        internal var geometricZeroDistanceBlocks: Int = DEFAULT_GEOMETRIC_ZERO_DISTANCE_BLOCKS

        fun rates(yawDegreesPerSecond: Float, pitchDegreesPerSecond: Float): Builder = apply {
            yawRateDegreesPerSecond = yawDegreesPerSecond
            pitchRateDegreesPerSecond = pitchDegreesPerSecond
        }

        fun yawRange(minimum: Float, maximum: Float): Builder = apply {
            minYaw = minimum
            maxYaw = maximum
        }

        fun pitchRange(minimum: Float, maximum: Float): Builder = apply {
            minPitch = minimum
            maxPitch = maximum
        }

        fun softLimits(yawDegrees: Float, pitchDegrees: Float): Builder = apply {
            softYawLimitDegrees = yawDegrees
            softPitchLimitDegrees = pitchDegrees
        }

        fun lockTolerance(degrees: Float): Builder = apply {
            lockToleranceDegrees = degrees
        }

        fun defaultMode(mode: VehicleAimMode): Builder = apply {
            defaultMode = mode
        }

        fun directionFrame(frame: VehicleAimDirectionFrame): Builder = apply {
            directionFrame = frame
        }

        fun snapToNeutralWhenInactive(yaw: Float, pitch: Float): Builder = apply {
            snapToNeutralWhenInactive = true
            neutralYaw = yaw
            neutralPitch = pitch
        }

        fun geometricZeroDistanceBlocks(distanceBlocks: Int): Builder = apply {
            require(isSupportedGeometricZeroDistance(distanceBlocks)) {
                "geometric zero must be 50, 100, or 200 blocks"
            }
            geometricZeroDistanceBlocks = distanceBlocks
        }

        fun build(): VehicleAimProfile = VehicleAimProfile(this)
    }

    companion object {
        const val DEFAULT_GEOMETRIC_ZERO_DISTANCE_BLOCKS = 100

        @JvmStatic
        fun isSupportedGeometricZeroDistance(distanceBlocks: Int): Boolean {
            return distanceBlocks == 50 || distanceBlocks == 100 || distanceBlocks == 200
        }

        @JvmStatic
        fun builder(channel: VehicleAimChannel): Builder = Builder(channel)
    }
}
