package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.vehicle.action.VehicleAction
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionContext
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionState
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionStopReason
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionUpdate
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID

class VehicleSecondaryFireAction(private val vehicle: VehicleEntity) : VehicleAction {
    private var held = false
    private var operatorId: UUID? = null
    private var seatIndex = -1
    private var contextToken: String? = null

    override fun handleInput(context: VehicleActionContext, held: Boolean): VehicleActionUpdate {
        if (held && !bindOrValidate(context)) {
            this.held = false
            return VehicleActionUpdate.COMPLETE_ROLLBACK
        }
        this.held = held
        update(context, held)
        return if (held) VehicleActionUpdate.CONTINUE else VehicleActionUpdate.COMPLETE_COMMIT
    }

    override fun tick(context: VehicleActionContext): VehicleActionUpdate {
        val operator = context.operator() ?: return VehicleActionUpdate.COMPLETE_ROLLBACK
        if (!held) return VehicleActionUpdate.COMPLETE_COMMIT
        val token = contextToken
        if (operator.uuid == operatorId && token != null && vehicle.isSecondaryWeaponContextValid(operator, seatIndex, token)) {
            vehicle.updateSecondaryWeaponTrigger(operator, true)
            return VehicleActionUpdate.CONTINUE
        }
        vehicle.updateSecondaryWeaponTrigger(operator, false)
        return VehicleActionUpdate.COMPLETE_ROLLBACK
    }

    override fun state(context: VehicleActionContext): VehicleActionState {
        return VehicleActionState(VehicleWeaponActionIds.FIRE_SECONDARY, if (held) 1 else 0)
    }

    override fun onStopped(context: VehicleActionContext, reason: VehicleActionStopReason) {
        update(context, false)
        held = false
        operatorId = null
        seatIndex = -1
        contextToken = null
    }

    private fun update(context: VehicleActionContext, value: Boolean) {
        context.operator()?.let { vehicle.updateSecondaryWeaponTrigger(it, value) }
    }

    private fun bindOrValidate(context: VehicleActionContext): Boolean {
        val operator = context.operator() ?: return false
        val currentSeat = vehicle.getSeatIndex(operator)
        if (currentSeat < 0 || !vehicle.hasSecondaryWeapon(currentSeat)) return false
        val currentToken = vehicle.secondaryWeaponContextToken(currentSeat)
        if (operatorId == null) {
            operatorId = operator.uuid
            seatIndex = currentSeat
            contextToken = currentToken
            return true
        }
        return operatorId == operator.uuid &&
            seatIndex == currentSeat &&
            contextToken == currentToken &&
            vehicle.isSecondaryWeaponContextValid(operator, seatIndex, currentToken)
    }
}
