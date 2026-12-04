package com.atsuishio.superbwarfare.api.vehicle.damage

import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext
import net.minecraft.world.damagesource.DamageSource

enum class ResolvedVehicleModulePolicy {
    APPLY_NATIVE,
    SKIP_NATIVE
}

enum class ResolvedVehicleDamageRejection {
    NONE,
    NOT_SERVER_AUTHORITY,
    SOURCE_REJECTED,
    INVALID_AMOUNT,
    ALREADY_DESTROYED
}

data class ResolvedVehicleDamageRequest @JvmOverloads constructor(
    val source: DamageSource,
    val amount: Float,
    val modulePolicy: ResolvedVehicleModulePolicy = ResolvedVehicleModulePolicy.APPLY_NATIVE,
    val destructionContext: VehicleDestructionContext? = null,
    val feedback: Boolean = true,
    val lethal: Boolean = false
)

data class ResolvedVehicleDamageResult(
    val accepted: Boolean,
    val appliedDamage: Float,
    val destroyed: Boolean,
    val rejection: ResolvedVehicleDamageRejection
) {
    companion object {
        fun rejected(reason: ResolvedVehicleDamageRejection): ResolvedVehicleDamageResult {
            return ResolvedVehicleDamageResult(
                accepted = false,
                appliedDamage = 0.0f,
                destroyed = false,
                rejection = reason
            )
        }
    }
}
