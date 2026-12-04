package com.atsuishio.superbwarfare.api.vehicle.weapon

import net.minecraft.nbt.CompoundTag

object VehicleBeltSetupState {
    const val CONFIGURED_TAG = "BeltSetupConfigured"

    @JvmStatic
    fun configured(state: CompoundTag): Boolean = state.getBoolean(CONFIGURED_TAG)

    @JvmStatic
    fun confirm(state: CompoundTag) {
        state.putBoolean(CONFIGURED_TAG, true)
    }

    @JvmStatic
    fun route(
        pressed: Boolean,
        screenOpen: Boolean,
        setupPressed: Boolean,
        cyclePressed: Boolean,
        selectedHasChoices: Boolean,
        configured: Boolean,
    ): Action {
        if (!pressed || screenOpen) return Action.NONE
        if (setupPressed) return Action.SETUP
        if (!cyclePressed) return Action.NONE
        return if (selectedHasChoices && !configured) Action.SETUP else Action.CYCLE
    }

    enum class Action {
        NONE,
        SETUP,
        CYCLE,
    }
}
