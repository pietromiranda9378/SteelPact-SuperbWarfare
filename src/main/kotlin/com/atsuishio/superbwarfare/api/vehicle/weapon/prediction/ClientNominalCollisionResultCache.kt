package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.data.gun.GunData
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.lang.ref.WeakReference

internal object ClientNominalCollisionResultCache {
    private const val DETECT_LIQUID = true
    private const val REJECT_CONTEXT_SENSITIVE = true
    private var entry: Entry? = null

    fun captureGunState(data: GunData): GunState {
        return GunState(
            selectedAmmoType = data.selectedAmmoType.get(),
            selectedFireMode = data.selectedFireMode.get(),
            ammo = data.ammo.get(),
            virtualAmmo = data.virtualAmmo.get(),
            fireIndex = data.fireIndex.get(),
            heatBits = java.lang.Double.doubleToRawLongBits(data.heat.get()),
            overHeat = data.overHeat.get(),
            shootTimer = data.shootTimer.get(),
            reloadState = data.reload.state().ordinal,
            reloadTime = data.reload.time(),
            reloadStage = data.reload.stage(),
            prepareTime = data.reload.prepareTimer.get(),
            prepareLoadTime = data.reload.prepareLoadTimer.get(),
            iterativeLoadTime = data.reload.iterativeLoadTimer.get(),
            finishTime = data.reload.finishTimer.get(),
            pendingProgressPercent = data.reload.pendingProgressPercent(),
            reloadStartPending = data.reload.reloadStarter.shouldStart(),
            singleReloadStartPending = data.reload.singleReloadStarter.shouldStart(),
            stageThreeStartPending = data.reload.stage3Starter.shouldStart()
        )
    }

    fun lookup(level: Level, snapshot: NominalShotSnapshot, gunState: GunState): NominalShotResult? {
        val cached = entry ?: return null
        if (cached.level.get() === level &&
            cached.levelIdentity == System.identityHashCode(level) &&
            cached.key.gameTime == level.gameTime
        ) {
            return if (cached.key == key(level, snapshot, gunState)) cached.result else null
        }
        entry = null
        return null
    }

    fun store(level: Level, snapshot: NominalShotSnapshot, gunState: GunState, result: NominalShotResult) {
        if (!cacheable(result)) {
            invalidate()
            return
        }
        entry = Entry(
            levelIdentity = System.identityHashCode(level),
            level = WeakReference(level),
            key = key(level, snapshot, gunState),
            result = result
        )
    }

    fun invalidate() {
        entry = null
    }

    private fun key(level: Level, snapshot: NominalShotSnapshot, gunState: GunState): Key {
        return Key(
            dimension = level.dimension(),
            gameTime = level.gameTime,
            snapshot = snapshot,
            gunState = gunState,
            detectLiquid = DETECT_LIQUID,
            rejectContextSensitive = REJECT_CONTEXT_SENSITIVE
        )
    }

    private fun cacheable(result: NominalShotResult): Boolean {
        return result.status != NominalShotStatus.INVALID_CONTEXT &&
            result.diagnostic != NominalShotDiagnostic.FIRST_VEHICLE_COLLISION &&
            result.status != NominalShotStatus.NON_FINITE &&
            (result.point == null || finite(result.point)) &&
            (result.direction == null || finite(result.direction)) &&
            (result.timeOfFlightTicks == null || result.timeOfFlightTicks.isFinite()) &&
            result.travelledDistanceBlocks.isFinite()
    }

    private fun finite(vector: Vec3): Boolean {
        return vector.x.isFinite() && vector.y.isFinite() && vector.z.isFinite()
    }

    private data class Entry(
        val levelIdentity: Int,
        val level: WeakReference<Level>,
        val key: Key,
        val result: NominalShotResult,
    )

    internal data class GunState(
        val selectedAmmoType: Int,
        val selectedFireMode: Int,
        val ammo: Int,
        val virtualAmmo: Int,
        val fireIndex: Int,
        val heatBits: Long,
        val overHeat: Boolean,
        val shootTimer: Int,
        val reloadState: Int,
        val reloadTime: Int,
        val reloadStage: Int,
        val prepareTime: Int,
        val prepareLoadTime: Int,
        val iterativeLoadTime: Int,
        val finishTime: Int,
        val pendingProgressPercent: Int,
        val reloadStartPending: Boolean,
        val singleReloadStartPending: Boolean,
        val stageThreeStartPending: Boolean,
    )

    private data class Key(
        val dimension: ResourceKey<Level>,
        val gameTime: Long,
        val snapshot: NominalShotSnapshot,
        val gunState: GunState,
        val detectLiquid: Boolean,
        val rejectContextSensitive: Boolean,
    )
}
