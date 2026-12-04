package com.atsuishio.superbwarfare.api.vehicle.action

data class VehicleActionControlPolicy(
    val allowsMovement: Boolean = true,
    val allowsFire: Boolean = true
) {
    fun combinedWith(other: VehicleActionControlPolicy): VehicleActionControlPolicy =
        VehicleActionControlPolicy(
            allowsMovement = allowsMovement && other.allowsMovement,
            allowsFire = allowsFire && other.allowsFire
        )

    companion object {
        @JvmField
        val ALLOW_ALL = VehicleActionControlPolicy()

        @JvmField
        val BLOCK_MOVEMENT_AND_FIRE = VehicleActionControlPolicy(allowsMovement = false, allowsFire = false)
    }
}
