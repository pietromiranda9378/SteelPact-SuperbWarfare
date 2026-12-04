package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.FiredVisualMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.network.PacketDistributor
import net.minecraftforge.network.PacketDistributor.TargetPoint
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

object FiredVisualRecords {
    private const val FALLBACK_TRACKING_RADIUS: Double = 128.0
    private val serverSessionId: UUID = UUID.randomUUID()
    private val nextSequence = AtomicLong()

    @JvmStatic
    fun publish(parameters: ShootParameters, result: ShotResult) {
        if (!result.isAccepted()) return

        val shooter = parameters.shooter
        val source = parameters.ammoSupplier ?: parameters.shooter
        val profileId = result.projectileProfileId
        val weaponId = ProjectileProfiles.resolve(profileId)?.combat?.weaponId
            ?: ResourceLocation.tryParse(parameters.data.id)

        if (!FiredVisualInterests.hasInterest(FiredVisualInterestContext(weaponId, profileId))) return

        val muzzlePosition = result.muzzlePosition ?: parameters.shootPosition
        val direction = result.direction ?: parameters.shootDirection
        val effectPosition = parameters.effectPosition ?: muzzlePosition
        val effectDirection = parameters.effectDirection ?: direction

        val record = FiredVisualRecord(
            serverSessionId,
            nextSequence.incrementAndGet(),
            source?.id ?: -1,
            source?.uuid,
            shooter?.id ?: -1,
            shooter?.uuid,
            weaponId,
            profileId,
            muzzlePosition,
            direction,
            result.spawnedProjectileIds,
            effectPosition,
            effectDirection,
            FiredVisualFrameReference.from(parameters.frameReference),
            FlightRoundVisuals.capture(source as? VehicleEntity, result.spawnedProjectileIds)
        )

        val target = if (source != null) {
            PacketDistributor.TRACKING_ENTITY_AND_SELF.with { source }
        } else {
            PacketDistributor.NEAR.with {
                TargetPoint(
                    muzzlePosition.x,
                    muzzlePosition.y,
                    muzzlePosition.z,
                    FALLBACK_TRACKING_RADIUS,
                    parameters.level.dimension()
                )
            }
        }
        MinecraftUtil.sendPacketTo(target, FiredVisualMessage(record))
    }
}
