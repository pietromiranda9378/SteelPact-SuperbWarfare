package com.atsuishio.superbwarfare.api.vehicle.aim

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence.BoreAngles
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence.TurretBoreGeometry
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object VehicleAimLead {
    const val INPUT_TO_SNAPSHOT_TICKS = 2.25
    const val MAX_AGE_TICKS = 10.0
    const val REST_EPSILON_DEGREES = 1.0E-4
    private const val MILLISECONDS_PER_TICK = 50.0

    fun ageTicks(latencyMs: Int): Double {
        val roundTrip = if (latencyMs > 0) latencyMs / MILLISECONDS_PER_TICK else 0.0
        return (3.75 + roundTrip).coerceIn(0.0, MAX_AGE_TICKS)
    }

    fun advance(
        authoritativeWorldBore: Vec3,
        desiredWorldBore: Vec3,
        maxYawRateDegPerTick: Double,
        maxPitchRateDegPerTick: Double,
        ageTicks: Double
    ): Vec3 {
        val authoritative = angles(authoritativeWorldBore) ?: return authoritativeWorldBore
        val desired = angles(desiredWorldBore) ?: return authoritativeWorldBore
        val step = step(
            authoritative,
            desired,
            maxYawRateDegPerTick * ageTicks,
            maxPitchRateDegPerTick * ageTicks,
            null
        ) ?: return authoritativeWorldBore
        return step.angles.localDirection()
    }

    fun step(
        authoritative: BoreAngles,
        desired: BoreAngles,
        yawBudgetDegrees: Double,
        pitchBudgetDegrees: Double,
        limits: Limits?
    ): Step? {
        return replay(authoritative, listOf(Command(desired, 1.0)), yawBudgetDegrees, pitchBudgetDegrees, limits)
    }

    fun replay(
        authoritative: BoreAngles,
        commands: List<Command>,
        yawRatePerTick: Double,
        pitchRatePerTick: Double,
        limits: Limits?
    ): Step? {
        val latest = commands.lastOrNull() ?: return null
        if (!finite(authoritative) || !finite(latest.angles)) {
            return null
        }

        val yawRate = if (yawRatePerTick.isFinite()) yawRatePerTick.coerceAtLeast(0.0) else 0.0
        val pitchRate = if (pitchRatePerTick.isFinite()) pitchRatePerTick.coerceAtLeast(0.0) else 0.0

        val desiredPitch = clampPitch(latest.angles.pitchDegrees, limits)
        val yawError = Mth.wrapDegrees(clampYaw(latest.angles.yawDegrees, limits) - authoritative.yawDegrees)
        val pitchError = desiredPitch - authoritative.pitchDegrees

        if (abs(yawError) <= REST_EPSILON_DEGREES && abs(pitchError) <= REST_EPSILON_DEGREES) {
            return null
        }

        var yaw = 0.0
        var pitch = 0.0
        for (command in commands) {
            val ticks = command.ticks
            if (!ticks.isFinite() || ticks <= 0.0 || !finite(command.angles)) {
                continue
            }
            val targetYaw = Mth.wrapDegrees(clampYaw(command.angles.yawDegrees, limits) - authoritative.yawDegrees)
            val targetPitch = clampPitch(command.angles.pitchDegrees, limits) - authoritative.pitchDegrees
            yaw += Mth.wrapDegrees(targetYaw - yaw).coerceIn(-yawRate * ticks, yawRate * ticks)
            pitch += (targetPitch - pitch).coerceIn(-pitchRate * ticks, pitchRate * ticks)
        }

        val reachedYaw = yaw.coerceIn(min(0.0, yawError), max(0.0, yawError))
        val reachedPitch = pitch.coerceIn(min(0.0, pitchError), max(0.0, pitchError))
        if (reachedYaw == 0.0 && reachedPitch == 0.0) {
            return null
        }

        val finalAngles = BoreAngles(
            authoritative.yawDegrees + reachedYaw,
            if (reachedPitch == pitchError) desiredPitch else authoritative.pitchDegrees + reachedPitch
        )
        val progress = if (reachedYaw == yawError && reachedPitch == pitchError) {
            1.0
        } else {
            (hypot(reachedYaw, reachedPitch) / hypot(yawError, pitchError)).coerceIn(0.0, 1.0)
        }
        return Step(finalAngles, progress)
    }

    private fun clampYaw(yaw: Double, limits: Limits?): Double {
        return if (limits != null && !VehicleAimMath.isFullYawRange(limits.minYaw, limits.maxYaw)) {
            yaw.coerceIn(limits.minYaw.toDouble(), limits.maxYaw.toDouble())
        } else {
            yaw
        }
    }

    private fun clampPitch(pitch: Double, limits: Limits?): Double {
        return if (limits == null) pitch else pitch.coerceIn(limits.minPitch.toDouble(), limits.maxPitch.toDouble())
    }

    fun lead(
        geometry: TurretBoreGeometry,
        authoritative: BoreAngles,
        authoritativeLocalDirection: Vec3,
        commands: List<Command>,
        yawRatePerTick: Double,
        pitchRatePerTick: Double,
        limits: Limits?,
        liveRangeBlocks: Double
    ): Lead? {
        val step = replay(authoritative, commands, yawRatePerTick, pitchRatePerTick, limits) ?: return null
        val muzzle = VehicleSightConvergence.muzzleAt(geometry, step.angles)
        val direction = turn(authoritativeLocalDirection, authoritative, step.angles)
        if (!finite(muzzle) || !finite(direction) || direction.lengthSqr() <= 1.0E-12) {
            return null
        }
        return Lead(muzzle, direction.normalize(), step.progress, liveRangeBlocks)
    }

    fun angles(direction: Vec3): BoreAngles? {
        if (!finite(direction) || direction.lengthSqr() <= 1.0E-12) {
            return null
        }
        return BoreAngles(
            Math.toDegrees(atan2(direction.x, direction.z)),
            -Math.toDegrees(atan2(direction.y, sqrt(direction.x * direction.x + direction.z * direction.z)))
        )
    }

    private fun turn(direction: Vec3, from: BoreAngles, to: BoreAngles): Vec3 {
        return rotateY(
            rotateX(
                rotateX(
                    rotateY(direction, -from.yawDegrees),
                    -from.pitchDegrees
                ),
                to.pitchDegrees
            ),
            to.yawDegrees
        )
    }

    private fun rotateY(v: Vec3, degrees: Double): Vec3 {
        val r = Math.toRadians(degrees)
        val c = cos(r)
        val s = sin(r)
        return Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
    }

    private fun rotateX(v: Vec3, degrees: Double): Vec3 {
        val r = Math.toRadians(degrees)
        val c = cos(r)
        val s = sin(r)
        return Vec3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
    }

    private fun finite(angles: BoreAngles): Boolean {
        return angles.yawDegrees.isFinite() && angles.pitchDegrees.isFinite()
    }

    private fun finite(value: Vec3): Boolean {
        return value.x.isFinite() && value.y.isFinite() && value.z.isFinite()
    }

    class Command(val angles: BoreAngles, val ticks: Double)

    class Lead(
        val muzzle: Vec3,
        val direction: Vec3,
        val progress: Double,
        val liveRangeBlocks: Double
    ) {
        fun pairedRange(laidRangeBlocks: Double?): Double {
            val live = liveRangeBlocks
            val laid = laidRangeBlocks?.takeIf { it.isFinite() && it > 0.0 } ?: return live
            if (!live.isFinite() || live <= 0.0) {
                return laid
            }
            if (progress >= 1.0) return live
            if (progress <= 0.0) return laid
            return 1.0 / ((1.0 - progress) / laid + progress / live)
        }
    }

    data class Limits(
        val minYaw: Float,
        val maxYaw: Float,
        val minPitch: Float,
        val maxPitch: Float
    )

    class Step(val angles: BoreAngles, val progress: Double)
}
