package com.atsuishio.superbwarfare.api.vehicle.action

import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import java.util.UUID

enum class VehicleActionUpdate {
    CONTINUE,
    COMPLETE_COMMIT,
    COMPLETE_ROLLBACK,
}

enum class VehicleActionStopReason {
    COMPLETED,
    INPUT_CANCELLED,
    ACTION_ROLLBACK,
    OPERATOR_LEFT,
    VEHICLE_WRECKED,
    VEHICLE_REMOVED,
}

data class VehicleActionState @JvmOverloads constructor(
    val phaseId: ResourceLocation,
    val phaseTicks: Int = 0,
    val targetId: ResourceLocation? = null
)

class VehicleActionContext internal constructor(
    val vehicle: VehicleEntity,
    val operatorId: UUID,
    val journal: VehicleActionTransactionJournal
) {
    fun operator(): Player? {
        val passenger = vehicle.passengers.firstOrNull { it is Player && it.uuid == operatorId } as? Player
        if (passenger != null) {
            return passenger
        }
        return VehicleExternalDriver.operator(vehicle)?.takeIf { it.uuid == operatorId }
    }
}

abstract class VehicleAction {
    open val requiresUnlockedControls: Boolean = false

    abstract fun handleInput(context: VehicleActionContext, held: Boolean): VehicleActionUpdate

    abstract fun tick(context: VehicleActionContext): VehicleActionUpdate

    abstract fun state(context: VehicleActionContext): VehicleActionState

    open fun controlPolicy(context: VehicleActionContext): VehicleActionControlPolicy =
        VehicleActionControlPolicy.ALLOW_ALL

    open fun onStopped(context: VehicleActionContext, reason: VehicleActionStopReason) {
    }
}

fun interface VehicleActionFactory {
    fun create(vehicle: VehicleEntity): VehicleAction?
}
