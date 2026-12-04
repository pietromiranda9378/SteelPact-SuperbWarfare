package com.atsuishio.superbwarfare.api.vehicle.flight

import com.atsuishio.superbwarfare.compat.SoundBarrierCompat
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.SonicBoomMessage
import com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.SoundTool
import java.util.UUID
import kotlin.math.max
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries

internal object FixedWingSonicBoom {
    fun emit(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        val center = vehicle.position().add(0.0, vehicle.bbHeight.toDouble() * 0.5, 0.0)
        val nativeBursts = SoundBarrierCompat.particles(vehicle)

        EliteDiagnostics.record(
            vehicle,
            "fixed_wing",
            "SONIC_EFFECT",
            "provider",
            if (nativeBursts.isEmpty()) "sbw_fallback" else "supersonic",
            "bursts",
            nativeBursts.size,
            "particles",
            nativeBursts.sumOf { max(1, it.count) },
            "threshold_kmh",
            FixedWingHandlingProfile.GAME_MACH_ONE_KMH
        )

        if (nativeBursts.isEmpty()) {
            SoundTool.playDistantSound(
                level,
                ModSounds.SONIC_BOOM.get(),
                center,
                128.0f,
                0.85f,
                null,
                vehicle,
                null,
                "SONIC_BOOM"
            )
        }

        val direction = Vec3.directionFromRotation(vehicle.xRot, vehicle.yRot)
        val message = SonicBoomMessage(center, direction, (vehicle.bbWidth * 0.65f).coerceIn(1.5f, 8.0f), nativeBursts)

        for (player in level.players()) {
            val distanceSq = player.distanceToSqr(center)
            if (distanceSq > 4194304.0) continue

            MinecraftUtil.sendPacketTo(player, message)
            if (nativeBursts.isNotEmpty()) {
                val tier = when {
                    distanceSq < 40000.0 -> "close"
                    distanceSq <= 490000.0 -> "medium"
                    else -> "far"
                }
                val sound = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation("supersonic", "sonic_boom_$tier"))
                    ?: ModSounds.SONIC_BOOM.get()
                MinecraftUtil.sendPacketTo(
                    player,
                    SoundClientMessage(
                        sound.location,
                        center.x,
                        center.y,
                        center.z,
                        128.0f,
                        1.0f,
                        UUID.randomUUID(),
                        vehicle.uuid,
                        null,
                        "SONIC_BOOM"
                    )
                )
            }
        }
    }
}
