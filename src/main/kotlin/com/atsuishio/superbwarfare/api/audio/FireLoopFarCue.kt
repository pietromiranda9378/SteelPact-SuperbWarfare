package com.atsuishio.superbwarfare.api.audio

import com.atsuishio.superbwarfare.data.gun.FireLoopInfo
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import kotlin.math.min

object FireLoopFarCue {
    const val INTERVAL_TICKS: Long = 30L
    private const val MARGIN_BLOCKS: Double = 8.0

    @JvmStatic
    fun due(last: Long?, now: Long): Boolean {
        return last == null || now < last || now - last >= INTERVAL_TICKS
    }

    @JvmStatic
    fun shot(
        level: ServerLevel,
        vehicle: Entity,
        info: FireLoopInfo,
        pos: Vec3,
        gain: Float,
        lastCues: MutableMap<ResourceLocation, Long>
    ) {
        val loopId = info.loop?.location ?: return
        val farCue = info.tailFar ?: info.loopFar ?: return
        val now = level.gameTime
        if (!due(lastCues[loopId], now)) return

        lastCues[loopId] = now
        val viewDistance = min(vehicle.type.clientTrackingRange(), level.server.playerList.viewDistance)
        SpatialAudio.emit(
            level,
            pos,
            SpatialAudio.Cue(null, null, farCue, farCue, info.nearRange, info.farRange, info.maxRange),
            gain,
            1.0F,
            vehicle,
            null,
            SpatialAudio.Category.WEAPON,
            null,
            viewDistance.toDouble() * 16.0 + MARGIN_BLOCKS
        )
    }
}
