package com.atsuishio.superbwarfare.api.audio

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.SpatialAudioMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import kotlin.math.max

object SpatialAudio {
    private fun SoundEvent?.usable(): Boolean {
        return this != null && this.location != SoundEvents.EMPTY.location
    }

    @JvmOverloads
    @JvmStatic
    fun emit(
        level: ServerLevel,
        pos: Vec3,
        cue: Cue,
        gain: Float = 1.0F,
        pitch: Float = 1.0F,
        source: Entity? = null,
        operator: Entity? = null,
        category: Category = Category.WEAPON,
        weapon: String? = null,
        minDistance: Double = 0.0
    ) {
        if (!cue.firstPerson.usable() && !cue.near.usable() && !cue.far.usable() && !cue.veryFar.usable()) {
            return
        }
        if (!pos.x.isFinite() || !pos.y.isFinite() || !pos.z.isFinite()) {
            return
        }

        val maxRange = cue.maxRange.coerceIn(8.0F, 2048.0F)
        val nearRange = cue.nearRange.coerceIn(4.0F, maxRange)
        val farRange = cue.farRange.coerceIn(nearRange, maxRange)

        val message = SpatialAudioMessage(
            cue.firstPerson.takeIf { it.usable() }?.location,
            cue.near.takeIf { it.usable() }?.location,
            cue.far.takeIf { it.usable() }?.location,
            cue.veryFar.takeIf { it.usable() }?.location,
            pos.x,
            pos.y,
            pos.z,
            nearRange,
            farRange,
            maxRange,
            gain.coerceIn(0.0F, 4.0F),
            pitch.coerceIn(0.25F, 4.0F),
            source?.id ?: -1,
            operator?.id ?: -1,
            category.ordinal,
            weapon?.take(96),
            VehicleSettingsCategory.wireCodeOf(source)
        )

        val reach = (maxRange + 16.0) * (maxRange + 16.0)
        var sent = 0

        for (player in level.players()) {
            val crew = source != null && (player.vehicle === source || player.rootVehicle === source)
            if (minDistance > 0.0 && (crew || player == operator || player.distanceToSqr(pos) < minDistance * minDistance)) {
                continue
            }
            if (player === operator || crew || player.distanceToSqr(pos) <= reach) {
                MinecraftUtil.sendPacketTo(player, message)
                sent++
            }
        }

        NetworkTelemetry.recordSystemWork("fx.spatial_audio", sent, sent)
    }

    @JvmStatic
    fun weaponCue(
        firstPerson: SoundEvent?,
        near: SoundEvent?,
        far: SoundEvent?,
        veryFar: SoundEvent?,
        nearRadius: Float,
        farRadius: Float,
        veryFarRadius: Float
    ): Cue {
        val max = (max(nearRadius, max(farRadius, veryFarRadius)) * 16.0F).coerceAtLeast(32.0F)
        val nearEnd = (nearRadius * 16.0F).coerceIn(12.0F, max)
        return Cue(
            firstPerson,
            near,
            far,
            veryFar,
            nearEnd,
            (farRadius * 16.0F).coerceIn(nearEnd, max),
            max
        )
    }

    @JvmStatic
    fun emitTo(
        player: ServerPlayer,
        pos: Vec3,
        cue: Cue,
        gain: Float = 1.0F,
        pitch: Float = 1.0F,
        source: Entity? = null
    ) {
        MinecraftUtil.sendPacketTo(
            player,
            SpatialAudioMessage(
                cue.firstPerson?.location,
                cue.near?.location,
                cue.far?.location,
                cue.veryFar?.location,
                pos.x,
                pos.y,
                pos.z,
                cue.nearRange,
                cue.farRange,
                cue.maxRange,
                gain,
                pitch,
                source?.id ?: -1,
                player.id,
                Category.MECHANICAL.ordinal,
                null,
                VehicleSettingsCategory.wireCodeOf(source)
            )
        )
    }

    enum class Category(val cap: Int) {
        WEAPON(40),
        EXPLOSION(24),
        MECHANICAL(16)
    }

    data class Cue(
        val firstPerson: SoundEvent?,
        val near: SoundEvent?,
        val far: SoundEvent?,
        val veryFar: SoundEvent?,
        val nearRange: Float,
        val farRange: Float,
        val maxRange: Float
    )
}
