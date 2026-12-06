package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.data.gun.value.ReloadState

enum class ReloadTransitionCause {
    DIRECT_REQUEST,
    AMMO_CONSUMER_CHANGE,
    STATUS_RESET
}

enum class ReloadTransitionMode {
    NO_CHANGE,
    RESET,
    START_RELOAD
}

data class ReloadTransitionAction @JvmOverloads constructor(
    val mode: ReloadTransitionMode,
    val progressPercent: Int = 0
) {
    init {
        require(progressPercent in 0..99) { "progressPercent must be between 0 and 99" }
        require(mode == ReloadTransitionMode.START_RELOAD || progressPercent == 0) {
            "progressPercent is only valid when starting a reload"
        }
    }

    companion object {
        @JvmField
        val RESET: ReloadTransitionAction = ReloadTransitionAction(ReloadTransitionMode.RESET)

        @JvmField
        val START_FULL: ReloadTransitionAction = ReloadTransitionAction(ReloadTransitionMode.START_RELOAD)

        @JvmStatic
        fun startAtProgress(progressPercent: Int): ReloadTransitionAction {
            return ReloadTransitionAction(ReloadTransitionMode.START_RELOAD, progressPercent)
        }
    }
}

data class ReloadTransitionPolicy @JvmOverloads constructor(
    val idleLoadedConsumerSwitch: ReloadTransitionAction = ReloadTransitionAction.RESET,
    val activeOrEmptyConsumerSwitch: ReloadTransitionAction = ReloadTransitionAction.RESET
) {
    fun forConsumerSwitch(wasReloading: Boolean, hadMagazineAmmo: Boolean): ReloadTransitionAction {
        return if (!wasReloading && hadMagazineAmmo) idleLoadedConsumerSwitch else activeOrEmptyConsumerSwitch
    }

    companion object {
        const val VEHICLE_PARTIAL_RELOAD_PROGRESS_PERCENT: Int = 66

        @JvmField
        val LEGACY: ReloadTransitionPolicy = ReloadTransitionPolicy()

        @JvmField
        val VEHICLE_DEFAULT: ReloadTransitionPolicy = ReloadTransitionPolicy(
            ReloadTransitionAction.startAtProgress(VEHICLE_PARTIAL_RELOAD_PROGRESS_PERCENT),
            ReloadTransitionAction.START_FULL
        )
    }
}

data class ReloadTransitionResult(
    val cause: ReloadTransitionCause,
    val mode: ReloadTransitionMode,
    val previousState: ReloadState,
    val previousRemainingTicks: Int,
    val progressPercent: Int,
    val previousAmmoConsumerIndex: Int? = null,
    val selectedAmmoConsumerIndex: Int? = null
) {
    fun changed(): Boolean = mode != ReloadTransitionMode.NO_CHANGE

    fun reloadRequested(): Boolean = mode === ReloadTransitionMode.START_RELOAD
}
