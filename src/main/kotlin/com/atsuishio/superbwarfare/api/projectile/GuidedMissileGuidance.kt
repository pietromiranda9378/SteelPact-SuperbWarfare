package com.atsuishio.superbwarfare.api.projectile

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object GuidedMissileGuidance {
    const val TICKS_PER_SECOND: Double = 20.0
    private const val MIN_VECTOR_LENGTH_SQUARED: Double = 1.0E-16
    private const val MIN_LOOK_AHEAD_BLOCKS: Double = 2.0
    const val DEFAULT_LASER_SEEKER_DEGREES: Double = 45.0
    private val LASER_SEEKER_COSINE: Double = cos(Math.toRadians(DEFAULT_LASER_SEEKER_DEGREES))
    const val TV_SPEED_CAP: Double = 5.555555555555555
    const val TV_CRUISE_MARGIN: Double = 1.25
    const val TV_CRUISE_MIN_SPEED: Double = 4.2
    const val TV_CRUISE_MAX_SPEED: Double = 5.0
    const val TV_CRUISE_ACCELERATION: Double = 0.03
    const val TV_CRUISE_PUSH_BAND: Double = 1.0
    const val TV_PATH_GRAVITY: Double = 0.035
    const val TV_OVERSPEED_RETAIN: Double = 0.85
    const val TV_MIN_SPEED: Double = 1.0
    const val TV_SUSTAIN_TICKS: Int = 600
    const val TV_COAST_DRAG: Double = 0.008

    fun removeSpinPerturbation(velocity: Vec3, inherited: Vec3, previousOffset: Vec3): Vec3 {
        val relative = velocity.subtract(inherited)
        val clean = relative.subtract(previousOffset)
        return if (finite(clean) && clean.lengthSqr() > MIN_VECTOR_LENGTH_SQUARED) {
            clean.normalize().scale(relative.length()).add(inherited)
        } else {
            velocity
        }
    }

    fun spinPerturbation(velocity: Vec3, inherited: Vec3, age: Int, maximumSpeed: Double = 6.0): Vec3 {
        val relative = velocity.subtract(inherited)
        val speed = relative.length()
        if (!finite(relative) || speed < 1.0E-8) {
            return velocity
        }
        val forward = relative.scale(1.0 / speed)
        val right = forward.cross(if (abs(forward.y) < 0.9) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0)).normalize()
        val up = right.cross(forward).normalize()
        val fraction = if (maximumSpeed.isFinite() && maximumSpeed > 0.0) {
            (speed / maximumSpeed).coerceIn(0.0, 1.0)
        } else {
            1.0
        }
        val amplitude = Math.toRadians(0.22 + (1.0 - fraction) * (1.0 - fraction))
        return forward
            .add(right.scale(cos(age.toDouble() * PI / 10.0) * amplitude))
            .add(up.scale((sin(age.toDouble() * PI / 10.0) + sin(age.toDouble() * PI / 17.0) * 0.35) * amplitude))
            .normalize()
            .scale(speed)
            .add(inherited)
    }

    fun pointDirection(position: Vec3, target: Vec3?): Vec3? {
        if (target == null || !finite(position) || !finite(target)) {
            return null
        }
        val delta = target.subtract(position)
        return if (delta.lengthSqr() > MIN_VECTOR_LENGTH_SQUARED) delta else null
    }

    fun laserInterceptDirection(position: Vec3, target: Vec3?, relativeSpeed: Double, inherited: Vec3): Vec3? {
        val dir = pointDirection(position, target)?.normalize() ?: return null
        if (!finite(inherited) || !relativeSpeed.isFinite() || relativeSpeed <= 1.0E-8) {
            return null
        }
        val along = inherited.dot(dir)
        val perpSqr = (inherited.lengthSqr() - along * along).coerceAtLeast(0.0)
        val forwardSpeed = (along + sqrt((relativeSpeed * relativeSpeed - perpSqr).coerceAtLeast(0.0)))
            .coerceAtLeast(relativeSpeed * 0.1)
        val result = dir.scale(forwardSpeed).subtract(inherited)
        return if (finite(result) && result.lengthSqr() > 1.0E-12) result else null
    }

    @JvmOverloads
    fun laserSeekerDirection(
        position: Vec3,
        facing: Vec3,
        target: Vec3?,
        relativeSpeed: Double,
        inherited: Vec3,
        coneDegrees: Double = DEFAULT_LASER_SEEKER_DEGREES
    ): Vec3? {
        val dir = pointDirection(position, target) ?: return null
        if (!finite(facing) || !facing.lengthSqr().isFinite() || facing.lengthSqr() <= MIN_VECTOR_LENGTH_SQUARED) {
            return null
        }
        if (!dir.lengthSqr().isFinite()) {
            return null
        }
        val cosine = if (coneDegrees.isFinite() && coneDegrees in 1.0..90.0) {
            cos(Math.toRadians(coneDegrees))
        } else {
            LASER_SEEKER_COSINE
        }
        if (facing.normalize().dot(dir.normalize()) + 1.0E-12 < cosine) {
            return null
        }
        return laserInterceptDirection(position, target, relativeSpeed, inherited)
    }

    fun tvSeekerDirection(
        position: Vec3,
        facing: Vec3,
        target: Vec3?,
        relativeSpeed: Double,
        inherited: Vec3,
        gimbalDegrees: Double
    ): Vec3? {
        val dir = pointDirection(position, target) ?: return null
        if (!finite(facing) || facing.lengthSqr() <= MIN_VECTOR_LENGTH_SQUARED || !dir.lengthSqr().isFinite()) {
            return null
        }
        if (facing.normalize().dot(dir.normalize()) + 1.0E-12 < cos(Math.toRadians(gimbalDegrees))) {
            return null
        }
        return laserInterceptDirection(position, target, relativeSpeed, inherited)
    }

    @JvmStatic
    fun easeToward(current: Vec3, desired: Vec3, fraction: Double): Vec3 {
        if (!finite(current) || !finite(desired) || current.lengthSqr() <= MIN_VECTOR_LENGTH_SQUARED) {
            return desired
        }
        if (desired.lengthSqr() <= MIN_VECTOR_LENGTH_SQUARED) {
            return current
        }
        val a = current.normalize()
        val b = desired.normalize()
        val f = if (fraction.isFinite()) fraction.coerceIn(0.0, 1.0) else 1.0
        val mixed = a.scale(1.0 - f).add(b.scale(f))
        return if (mixed.lengthSqr() > MIN_VECTOR_LENGTH_SQUARED) mixed.normalize() else b
    }

    @JvmStatic
    fun tvCruiseSpeed(platformSpeed: Double, profileMaxSpeed: Double): Double {
        val platform = if (platformSpeed.isFinite()) platformSpeed.coerceAtLeast(0.0) else 0.0
        val maxProfile = if (profileMaxSpeed.isFinite() && profileMaxSpeed > 0.0) {
            platform + profileMaxSpeed
        } else {
            Double.MAX_VALUE
        }
        return max((platform + TV_CRUISE_MARGIN).coerceIn(TV_CRUISE_MIN_SPEED, TV_CRUISE_MAX_SPEED), platform)
            .coerceAtMost(maxProfile)
            .coerceAtMost(TV_SPEED_CAP)
            .coerceAtMost(16.0)
    }

    @JvmOverloads
    @JvmStatic
    fun tvCruiseStep(speed: Double, target: Double, burning: Boolean, climbSine: Double = 0.0): Double {
        val v = if (speed.isFinite()) speed.coerceAtLeast(0.0) else 0.0
        if (target <= 0.0 || !target.isFinite()) {
            return v
        }
        val climb = if (climbSine.isFinite()) climbSine.coerceIn(-1.0, 1.0) else 0.0
        val thrust = if (burning) TV_COAST_DRAG + TV_CRUISE_ACCELERATION * ((target - v) / TV_CRUISE_PUSH_BAND).coerceIn(0.0, 1.0) else 0.0
        val next = v - TV_PATH_GRAVITY * climb + thrust - TV_COAST_DRAG * (v / target) * (v / target)
        val ceiling = max(TV_SPEED_CAP, TV_SPEED_CAP + (v - TV_SPEED_CAP) * TV_OVERSPEED_RETAIN)
        return next.coerceAtMost(ceiling).coerceAtLeast(min(TV_MIN_SPEED, ceiling)).coerceAtMost(16.0)
    }

    @JvmStatic
    fun topAttackLoftBlocks(
        position: Vec3,
        target: Vec3,
        maxLoftBlocks: Double,
        diveRangeBlocks: Double,
        fullLoftRangeBlocks: Double
    ): Double {
        require(maxLoftBlocks.isFinite() && maxLoftBlocks > 0.0) { "Invalid maxLoftBlocks: $maxLoftBlocks" }
        require(diveRangeBlocks.isFinite() && diveRangeBlocks >= 0.0) { "Invalid diveRangeBlocks: $diveRangeBlocks" }
        require(fullLoftRangeBlocks.isFinite() && fullLoftRangeBlocks > diveRangeBlocks) {
            "Invalid fullLoftRangeBlocks: $fullLoftRangeBlocks <= $diveRangeBlocks"
        }
        if (!finite(position) || !finite(target)) {
            return 0.0
        }
        val range = position.subtract(target).horizontalDistance()
        if (range <= diveRangeBlocks) {
            return 0.0
        }
        val u = 1.0 - ((range - diveRangeBlocks) / (fullLoftRangeBlocks - diveRangeBlocks).coerceAtLeast(1.0)).coerceIn(0.0, 1.0)
        return maxLoftBlocks * (1.0 - u * u)
    }

    @JvmStatic
    fun topAttackLoftBlocks(position: Vec3, target: Vec3, spec: TopAttackLoftSpec): Double {
        return if (!spec.enabled) {
            0.0
        } else {
            topAttackLoftBlocks(position, target, spec.maxLoftBlocks, spec.diveRangeBlocks, spec.fullLoftRangeBlocks)
        }
    }

    fun topAttackDirection(position: Vec3, target: Vec3, spec: TopAttackLoftSpec): Vec3? {
        if (!finite(position) || !finite(target)) {
            return null
        }
        val delta = target.add(0.0, topAttackLoftBlocks(position, target, spec), 0.0).subtract(position)
        return if (delta.lengthSqr() > MIN_VECTOR_LENGTH_SQUARED) delta else null
    }

    @JvmStatic
    fun steer(
        velocity: Vec3,
        inheritedMotion: Vec3,
        targetDirection: Vec3,
        maxTurnRateDegreesPerSecond: Double
    ): Vec3 {
        return steerBounded(velocity, inheritedMotion, targetDirection, maxTurnRateDegreesPerSecond, 180.0)
    }

    fun steerManeuver(
        velocity: Vec3,
        inheritedMotion: Vec3,
        targetDirection: Vec3,
        configuredTurnRate: Double,
        policy: GuidedManeuverPolicy
    ): Vec3 {
        return steerBounded(
            velocity,
            inheritedMotion,
            targetDirection,
            policy.effectiveTurnRate(velocity.subtract(inheritedMotion).length(), configuredTurnRate),
            policy.bodyTurnCeiling
        )
    }

    private fun steerBounded(
        velocity: Vec3,
        inheritedMotion: Vec3,
        targetDirection: Vec3,
        maxTurnRateDegreesPerSecond: Double,
        ceiling: Double
    ): Vec3 {
        if (!finite(velocity) ||
            !finite(inheritedMotion) ||
            !finite(targetDirection) ||
            !maxTurnRateDegreesPerSecond.isFinite() ||
            maxTurnRateDegreesPerSecond <= 0.0
        ) {
            return velocity
        }
        val relative = velocity.subtract(inheritedMotion)
        val speed = relative.length()
        val targetLengthSquared = targetDirection.lengthSqr()
        if (!speed.isFinite() ||
            speed * speed <= MIN_VECTOR_LENGTH_SQUARED ||
            !targetLengthSquared.isFinite() ||
            targetLengthSquared <= MIN_VECTOR_LENGTH_SQUARED
        ) {
            return velocity
        }
        val forward = relative.scale(1.0 / speed)
        val target = targetDirection.normalize()
        val angle = acos(forward.dot(target).coerceIn(-1.0, 1.0))
        val limit = Math.toRadians(maxTurnRateDegreesPerSecond.coerceAtMost(ceiling) / TICKS_PER_SECOND)
        if (angle <= limit) {
            return target.scale(speed).add(inheritedMotion)
        }
        var axis = forward.cross(target)
        if (axis.lengthSqr() <= MIN_VECTOR_LENGTH_SQUARED) {
            axis = forward.cross(if (abs(forward.y) < 0.9) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0))
        }
        val result = forward.scale(cos(limit))
            .add(axis.normalize().cross(forward).scale(sin(limit)))
            .normalize()
            .scale(speed)
            .add(inheritedMotion)
        return if (finite(result)) result else velocity
    }

    @JvmStatic
    fun designatedOrRay(
        position: Vec3,
        designated: Vec3?,
        rayOrigin: Vec3?,
        rayDirection: Vec3?,
        relativeSpeed: Double,
        lookAheadTicks: Int
    ): Vec3? {
        if (designated != null) {
            pointDirection(position, designated)?.let { return it }
        }
        return if (rayOrigin != null && rayDirection != null) {
            targetOnRay(position, rayOrigin, rayDirection, relativeSpeed, lookAheadTicks)
        } else {
            null
        }
    }

    fun targetOnRay(
        position: Vec3,
        rayOrigin: Vec3,
        rayDirection: Vec3,
        relativeSpeed: Double,
        lookAheadTicks: Int
    ): Vec3? {
        if (!finite(position) || !finite(rayOrigin) || !finite(rayDirection)) {
            return null
        }
        val dirLenSqr = rayDirection.lengthSqr()
        if (!dirLenSqr.isFinite() ||
            dirLenSqr <= MIN_VECTOR_LENGTH_SQUARED ||
            !relativeSpeed.isFinite() ||
            relativeSpeed < 0.0 ||
            lookAheadTicks <= 0
        ) {
            return null
        }
        val dir = rayDirection.normalize()
        val ahead = max(MIN_LOOK_AHEAD_BLOCKS, relativeSpeed * lookAheadTicks.coerceAtMost(60))
        val steering = rayOrigin
            .add(dir.scale(max(ahead, position.subtract(rayOrigin).dot(dir) + ahead)))
            .subtract(position)
        return if (finite(steering) && steering.lengthSqr() > MIN_VECTOR_LENGTH_SQUARED) steering else null
    }

    private fun finite(vector: Vec3): Boolean {
        return vector.x.isFinite() && vector.y.isFinite() && vector.z.isFinite()
    }

    enum class GuidedTargetMode {
        LASER,
        TV,
        TOP_ATTACK;

        companion object {
            val EXTENSION_ID: ResourceLocation = ResourceLocation("superbwarfare", "guided_target_v1")

            fun parse(profileId: String, element: JsonElement): GuidedTargetMode {
                if (!element.isJsonObject) {
                    throw IllegalStateException("[SBW Guided Target] $profileId: superbwarfare:guided_target_v1 must be an object ($element)")
                }
                val modeEl = element.asJsonObject.get("Mode")
                if (modeEl == null || !modeEl.isJsonPrimitive || !modeEl.asJsonPrimitive.isString) {
                    throw IllegalStateException("[SBW Guided Target] $profileId: Mode is missing or invalid ($modeEl)")
                }
                val modeName = modeEl.asString
                return entries.firstOrNull { it.name == modeName }
                    ?: throw IllegalStateException("[SBW Guided Target] $profileId: unknown Mode '$modeName' (allowed: ${entries.joinToString()})")
            }

            fun fromProfile(profile: ResolvedProjectileProfile?): GuidedTargetMode? {
                if (profile == null) return null
                val el = profile.extension(EXTENSION_ID) ?: return null
                return parse(profile.id.toString(), el)
            }
        }
    }

    data class TopAttackLoftSpec(
        val enabled: Boolean,
        val maxLoftBlocks: Double,
        val diveRangeBlocks: Double,
        val fullLoftRangeBlocks: Double
    ) {
        init {
            require(maxLoftBlocks.isFinite() && maxLoftBlocks > 0.0) {
                "MaxLoftBlocks must be finite and > 0 (got $maxLoftBlocks)"
            }
            require(diveRangeBlocks.isFinite() && diveRangeBlocks >= 0.0) {
                "DiveRangeBlocks must be finite and >= 0 (got $diveRangeBlocks)"
            }
            require(fullLoftRangeBlocks.isFinite() && fullLoftRangeBlocks > diveRangeBlocks) {
                "FullLoftRangeBlocks ($fullLoftRangeBlocks) must be finite and > DiveRangeBlocks ($diveRangeBlocks)"
            }
        }

        companion object {
            val EXTENSION_ID: ResourceLocation = ResourceLocation("superbwarfare", "top_attack_loft_v1")

            private fun fail(profileId: String, field: String, value: Any?): Nothing {
                throw IllegalStateException("[SBW Top Attack] $profileId: $field is missing or invalid ($value)")
            }

            fun parse(profileId: String, element: JsonElement): TopAttackLoftSpec {
                if (!element.isJsonObject) {
                    fail(profileId, "superbwarfare:top_attack_loft_v1", element)
                }
                val obj = element.asJsonObject
                val enabledEl = obj.get("Enabled")
                if (enabledEl == null || !enabledEl.isJsonPrimitive || !enabledEl.asJsonPrimitive.isBoolean) {
                    fail(profileId, "Enabled", enabledEl)
                }
                val maxLoft = readFiniteDouble(profileId, obj, "MaxLoftBlocks")
                val diveRange = readFiniteDouble(profileId, obj, "DiveRangeBlocks")
                val fullLoftRange = readFiniteDouble(profileId, obj, "FullLoftRangeBlocks")
                if (maxLoft <= 0.0) {
                    fail(profileId, "MaxLoftBlocks", maxLoft)
                }
                if (diveRange < 0.0) {
                    fail(profileId, "DiveRangeBlocks", diveRange)
                }
                if (fullLoftRange <= diveRange) {
                    fail(profileId, "FullLoftRangeBlocks", "$fullLoftRange <= DiveRangeBlocks($diveRange)")
                }
                return TopAttackLoftSpec(enabledEl.asBoolean, maxLoft, diveRange, fullLoftRange)
            }

            fun fromProfile(profile: ResolvedProjectileProfile?): TopAttackLoftSpec? {
                if (profile == null) return null
                val el = profile.extension(EXTENSION_ID) ?: return null
                return parse(profile.id.toString(), el)
            }

            private fun readFiniteDouble(profileId: String, obj: JsonObject, key: String): Double {
                val el = obj.get(key)
                if (el == null || !el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
                    fail(profileId, key, el)
                }
                val v = el.asDouble
                if (!v.isFinite()) {
                    fail(profileId, key, el)
                }
                return v
            }
        }
    }
}
