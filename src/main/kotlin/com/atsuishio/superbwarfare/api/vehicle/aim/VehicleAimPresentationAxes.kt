package com.atsuishio.superbwarfare.api.vehicle.aim

import net.minecraft.world.phys.Vec3

internal object VehicleAimPresentationAxes {
    fun turret(
        stampedFlight: Boolean,
        directionFollowsTurretPitch: Boolean,
        acceptedYaw: Float,
        acceptedPitch: Float,
        selectedDirectionInAimBase: Vec3
    ): VehicleAimMath.DirectionAngles {
        return if (!stampedFlight && !directionFollowsTurretPitch) {
            VehicleAimMath.directionAngles(
                selectedDirectionInAimBase.x,
                selectedDirectionInAimBase.y,
                selectedDirectionInAimBase.z
            )
        } else {
            VehicleAimMath.DirectionAngles(acceptedYaw, acceptedPitch)
        }
    }
}
