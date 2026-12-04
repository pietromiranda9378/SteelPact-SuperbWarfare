@file:UseSerializers(ResourceLocationSerializer::class, UUIDSerializer::class, Vec3Serializer::class)

package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import java.util.UUID

@Serializable
data class FiredVisualRecord(
    val serverSessionId: UUID,
    val sequence: Long,
    val sourceEntityId: Int,
    val sourceEntityUuid: UUID?,
    val shooterEntityId: Int,
    val shooterEntityUuid: UUID?,
    val weaponId: ResourceLocation?,
    val projectileProfileId: ResourceLocation?,
    val muzzlePosition: Vec3,
    val direction: Vec3,
    val spawnedProjectileIds: List<UUID>,
    val effectPosition: Vec3 = muzzlePosition,
    val effectDirection: Vec3 = direction,
    val frameReference: FiredVisualFrameReference?,
    val flightRounds: List<FlightRoundLaunch> = emptyList()
) {
    init {
        require(flightRounds.size <= 64) { "Too many stamped flight rounds" }
    }
}
