package com.atsuishio.superbwarfare.api.vehicle.pose

import net.minecraft.world.phys.Vec3

internal object VehiclePoseComposition {
    fun flightSample(anchor: Vec3, yaw: Float, pitch: Float, roll: Float): VehiclePoseSnapshot {
        require(anchor.x.isFinite() && anchor.y.isFinite() && anchor.z.isFinite() && yaw.isFinite() && pitch.isFinite() && roll.isFinite())
        return VehiclePoseSnapshot.IDENTITY.withBasePose(pitch, roll).withChassisSample(anchor, yaw)
    }

    fun sample(
        previous: VehiclePoseSnapshot,
        provider: VehiclePoseProvider?,
        flightOwnsAttitude: Boolean,
        nativePitch: Float,
        nativeRoll: Float,
        anchor: Vec3,
        yaw: Float,
    ): VehiclePoseSnapshot? {
        if (provider == null) {
            return null
        }
        if (flightOwnsAttitude) {
            return if (previous.isIdentity()) null else VehiclePoseSnapshot.IDENTITY.withChassisSample(anchor, yaw)
        }
        val provided = provider.updateVehiclePose(previous)
        require(
            provided.basePitchDegrees.isFinite() &&
                provided.baseRollDegrees.isFinite() &&
                provided.chassisYawDegrees.isFinite() &&
                provided.pitchDegrees.isFinite() &&
                provided.rollDegrees.isFinite() &&
                provided.groundBias.isFinite() &&
                provided.collisionStepOffset.isFinite() &&
                provided.collisionStepVelocity.isFinite()
        ) { "Vehicle pose provider returned non-finite components" }
        val layered = if (provider.usesLegacyBasePose()) {
            provided.withBasePose(nativePitch, nativeRoll)
        } else {
            provided.withBasePose(0.0F, 0.0F)
        }
        val sampled = layered.withChassisSample(anchor, yaw)
        return if (!sampled.hasSameChassisSample(previous)) sampled else null
    }
}
