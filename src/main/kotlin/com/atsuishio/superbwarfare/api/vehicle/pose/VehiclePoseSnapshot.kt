package com.atsuishio.superbwarfare.api.vehicle.pose

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import kotlin.math.abs

data class VehiclePoseSnapshot(
    val sequence: Int,
    val serverTick: Long,
    val chassisYawDegrees: Float,
    val basePitchDegrees: Float,
    val baseRollDegrees: Float,
    val pitchDegrees: Float,
    val rollDegrees: Float,
    val groundBias: Double,
    val collisionStepOffset: Double,
    val collisionStepVelocity: Double,
    val anchor: Vec3?,
) {
    val verticalOffset: Double
        get() = groundBias + collisionStepOffset

    fun isBaseIdentity(): Boolean =
        abs(basePitchDegrees) < ANGLE_EPSILON && abs(baseRollDegrees) < ANGLE_EPSILON

    fun isExtensionIdentity(): Boolean =
        abs(pitchDegrees) < ANGLE_EPSILON && abs(rollDegrees) < ANGLE_EPSILON && abs(verticalOffset) < OFFSET_EPSILON

    fun isIdentity(): Boolean = isBaseIdentity() && isExtensionIdentity()

    fun hasSamePose(other: VehiclePoseSnapshot): Boolean =
        abs(Mth.wrapDegrees(chassisYawDegrees - other.chassisYawDegrees)) < ANGLE_EPSILON &&
            abs(basePitchDegrees - other.basePitchDegrees) < ANGLE_EPSILON &&
            abs(baseRollDegrees - other.baseRollDegrees) < ANGLE_EPSILON &&
            abs(pitchDegrees - other.pitchDegrees) < ANGLE_EPSILON &&
            abs(rollDegrees - other.rollDegrees) < ANGLE_EPSILON &&
            abs(groundBias - other.groundBias) < OFFSET_EPSILON &&
            abs(collisionStepOffset - other.collisionStepOffset) < OFFSET_EPSILON &&
            abs(collisionStepVelocity - other.collisionStepVelocity) < OFFSET_EPSILON

    fun hasSameChassisSample(other: VehiclePoseSnapshot): Boolean =
        hasSamePose(other) && anchorsMatch(anchor, other.anchor)

    fun isNewerThan(other: VehiclePoseSnapshot): Boolean =
        sequence != other.sequence && sequence - other.sequence > 0

    fun withAuthority(sequence: Int, serverTick: Long): VehiclePoseSnapshot =
        copy(sequence = sequence, serverTick = serverTick)

    fun withAuthority(sequence: Int, serverTick: Long, anchor: Vec3, chassisYawDegrees: Float): VehiclePoseSnapshot {
        requireFiniteAnchor(anchor)
        require(chassisYawDegrees.isFinite()) { "chassisYawDegrees must be finite" }
        return copy(sequence = sequence, serverTick = serverTick, anchor = anchor, chassisYawDegrees = chassisYawDegrees)
    }

    fun withChassisSample(anchor: Vec3, chassisYawDegrees: Float): VehiclePoseSnapshot {
        requireFiniteAnchor(anchor)
        require(chassisYawDegrees.isFinite()) { "chassisYawDegrees must be finite" }
        return copy(anchor = anchor, chassisYawDegrees = chassisYawDegrees)
    }

    fun withBasePose(basePitchDegrees: Float, baseRollDegrees: Float): VehiclePoseSnapshot {
        require(basePitchDegrees.isFinite()) { "basePitchDegrees must be finite" }
        require(baseRollDegrees.isFinite()) { "baseRollDegrees must be finite" }
        return copy(basePitchDegrees = basePitchDegrees, baseRollDegrees = baseRollDegrees)
    }

    fun resolvedChassisWorldY(): Double? = anchor?.let { it.y + verticalOffset }

    fun applyBaseAttitude(transform: Matrix4d): Matrix4d {
        if (isBaseIdentity()) return transform
        transform.rotateX(Math.toRadians(basePitchDegrees.toDouble()))
        transform.rotateZ(Math.toRadians(baseRollDegrees.toDouble()))
        return transform
    }

    fun applyExtension(transform: Matrix4d, pivotY: Double): Matrix4d {
        if (isExtensionIdentity()) return transform
        transform.translate(0.0, verticalOffset, 0.0)
        transform.translate(0.0, pivotY, 0.0)
        transform.rotateX(Math.toRadians(pitchDegrees.toDouble()))
        transform.rotateZ(Math.toRadians(rollDegrees.toDouble()))
        transform.translate(0.0, -pivotY, 0.0)
        return transform
    }

    fun encode(): String {
        val chassisAnchor = anchor ?: throw IllegalArgumentException("Authoritative vehicle pose is missing its chassis anchor")
        val sb = StringBuilder(224)
        sb.append(CURRENT_SCHEMA).append(';')
        sb.append(sequence).append(';')
        sb.append(serverTick).append(';')
        sb.append(chassisYawDegrees).append(';')
        sb.append(basePitchDegrees).append(';')
        sb.append(baseRollDegrees).append(';')
        sb.append(pitchDegrees).append(';')
        sb.append(rollDegrees).append(';')
        sb.append(groundBias).append(';')
        sb.append(collisionStepOffset).append(';')
        sb.append(collisionStepVelocity).append(';')
        sb.append(chassisAnchor.x).append(';')
        sb.append(chassisAnchor.y).append(';')
        sb.append(chassisAnchor.z)
        return sb.toString()
    }

    companion object {
        private const val CURRENT_SCHEMA = 2
        private const val ANGLE_EPSILON = 1.0E-5F
        private const val OFFSET_EPSILON = 1.0E-5
        private const val POSITION_EPSILON = 1.0E-6

        @JvmField
        val IDENTITY: VehiclePoseSnapshot = VehiclePoseSnapshot(
            sequence = 0,
            serverTick = 0L,
            chassisYawDegrees = 0.0F,
            basePitchDegrees = 0.0F,
            baseRollDegrees = 0.0F,
            pitchDegrees = 0.0F,
            rollDegrees = 0.0F,
            groundBias = 0.0,
            collisionStepOffset = 0.0,
            collisionStepVelocity = 0.0,
            anchor = null,
        )

        @JvmStatic
        fun createComponents(
            pitchDegrees: Float,
            rollDegrees: Float,
            groundBias: Double,
            collisionStepOffset: Double,
            collisionStepVelocity: Double,
        ): VehiclePoseSnapshot {
            require(pitchDegrees.isFinite()) { "pitchDegrees must be finite" }
            require(rollDegrees.isFinite()) { "rollDegrees must be finite" }
            require(groundBias.isFinite()) { "groundBias must be finite" }
            require(collisionStepOffset.isFinite()) { "collisionStepOffset must be finite" }
            require(collisionStepVelocity.isFinite()) { "collisionStepVelocity must be finite" }
            return VehiclePoseSnapshot(0, 0L, 0.0F, 0.0F, 0.0F, pitchDegrees, rollDegrees, groundBias, collisionStepOffset, collisionStepVelocity, null)
        }

        @JvmStatic
        fun decode(payload: String?): VehiclePoseSnapshot? {
            if (payload.isNullOrEmpty()) return null
            val fields = payload.split(';', limit = 15)
            if (fields.size != 14) return null
            if (fields[0].toIntOrNull() != CURRENT_SCHEMA) return null
            val sequence = fields[1].toIntOrNull() ?: return null
            val serverTick = fields[2].toLongOrNull() ?: return null
            val chassisYawDegrees = fields[3].toFloatOrNull() ?: return null
            val basePitchDegrees = fields[4].toFloatOrNull() ?: return null
            val baseRollDegrees = fields[5].toFloatOrNull() ?: return null
            val pitchDegrees = fields[6].toFloatOrNull() ?: return null
            val rollDegrees = fields[7].toFloatOrNull() ?: return null
            val groundBias = fields[8].toDoubleOrNull() ?: return null
            val collisionStepOffset = fields[9].toDoubleOrNull() ?: return null
            val collisionStepVelocity = fields[10].toDoubleOrNull() ?: return null
            val anchorX = fields[11].toDoubleOrNull() ?: return null
            val anchorY = fields[12].toDoubleOrNull() ?: return null
            val anchorZ = fields[13].toDoubleOrNull() ?: return null
            val snapshot = VehiclePoseSnapshot(
                sequence,
                serverTick,
                chassisYawDegrees,
                basePitchDegrees,
                baseRollDegrees,
                pitchDegrees,
                rollDegrees,
                groundBias,
                collisionStepOffset,
                collisionStepVelocity,
                Vec3(anchorX, anchorY, anchorZ),
            )
            return snapshot.takeIf {
                it.chassisYawDegrees.isFinite() &&
                    it.basePitchDegrees.isFinite() &&
                    it.baseRollDegrees.isFinite() &&
                    it.pitchDegrees.isFinite() &&
                    it.rollDegrees.isFinite() &&
                    it.groundBias.isFinite() &&
                    it.collisionStepOffset.isFinite() &&
                    it.collisionStepVelocity.isFinite() &&
                    (it.anchor == null || isFiniteAnchor(it.anchor))
            }
        }

        @JvmStatic
        fun interpolate(previous: VehiclePoseSnapshot, current: VehiclePoseSnapshot, alpha: Float): VehiclePoseSnapshot {
            val clamped = Mth.clamp(alpha, 0.0F, 1.0F)
            if ((previous.anchor == null) != (current.anchor == null)) {
                return current
            }
            val anchor = if (previous.anchor != null && current.anchor != null) {
                Vec3(
                    Mth.lerp(clamped.toDouble(), previous.anchor.x, current.anchor.x),
                    Mth.lerp(clamped.toDouble(), previous.anchor.y, current.anchor.y),
                    Mth.lerp(clamped.toDouble(), previous.anchor.z, current.anchor.z),
                )
            } else {
                current.anchor ?: previous.anchor
            }
            return VehiclePoseSnapshot(
                sequence = current.sequence,
                serverTick = current.serverTick,
                chassisYawDegrees = Mth.rotLerp(clamped, previous.chassisYawDegrees, current.chassisYawDegrees),
                basePitchDegrees = Mth.lerp(clamped, previous.basePitchDegrees, current.basePitchDegrees),
                baseRollDegrees = Mth.rotLerp(clamped, previous.baseRollDegrees, current.baseRollDegrees),
                pitchDegrees = Mth.lerp(clamped, previous.pitchDegrees, current.pitchDegrees),
                rollDegrees = Mth.lerp(clamped, previous.rollDegrees, current.rollDegrees),
                groundBias = Mth.lerp(clamped.toDouble(), previous.groundBias, current.groundBias),
                collisionStepOffset = Mth.lerp(clamped.toDouble(), previous.collisionStepOffset, current.collisionStepOffset),
                collisionStepVelocity = Mth.lerp(clamped.toDouble(), previous.collisionStepVelocity, current.collisionStepVelocity),
                anchor = anchor,
            )
        }

        private fun anchorsMatch(first: Vec3?, second: Vec3?): Boolean {
            if (first != null && second != null) {
                return abs(first.x - second.x) < POSITION_EPSILON &&
                    abs(first.y - second.y) < POSITION_EPSILON &&
                    abs(first.z - second.z) < POSITION_EPSILON
            }
            return first == second
        }

        private fun requireFiniteAnchor(anchor: Vec3) {
            require(isFiniteAnchor(anchor)) { "Chassis anchor must be finite" }
        }

        private fun isFiniteAnchor(anchor: Vec3): Boolean =
            anchor.x.isFinite() && anchor.y.isFinite() && anchor.z.isFinite()
    }
}
