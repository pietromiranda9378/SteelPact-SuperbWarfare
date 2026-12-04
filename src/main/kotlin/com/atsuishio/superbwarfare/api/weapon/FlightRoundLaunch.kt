@file:UseSerializers(ResourceLocationSerializer::class, TagSerializer::class, UUIDSerializer::class, Vec3Serializer::class)

package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import java.util.UUID

@Serializable
data class FlightRoundLaunch(
    val projectileId: UUID,
    val sourceId: UUID,
    val launchServerTick: Long,
    val firstStepServerTick: Long,
    val position: Vec3,
    val velocity: Vec3,
    val gravity: Double,
    val fastThrowable: Boolean,
    val lifetime: Int,
    val profileId: ResourceLocation,
    val profileSnapshot: Tag,
    val shotSequence: Long,
    val representedRounds: Int
) {
    init {
        require(launchServerTick >= 0L && firstStepServerTick == launchServerTick + 1L)
        require(position.x.isFinite() && position.y.isFinite() && position.z.isFinite())
        require(velocity.x.isFinite() && velocity.y.isFinite() && velocity.z.isFinite())
        require(gravity.isFinite() && lifetime in 1..12000 && representedRounds in 1..1_000_000)
    }
}
