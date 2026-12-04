package com.atsuishio.superbwarfare.data.projectile

import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedGsonObject
import com.google.gson.JsonObject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

@Serializable
data class ProjectileModelScale(
    @SerialName("Type")
    val type: String,

    @SerialName("LengthScale")
    val lengthScale: Float = 1.0f,

    @SerialName("DiameterScale")
    val diameterScale: Float = 1.0f,

    @SerialName("VisualProfile")
    val visualProfile: String? = null,

    @SerialName("Extensions")
    val extensions: SerializedGsonObject = JsonObject(),
) {
    init {
        require(RESOURCE_ID.matches(type)) { "Type must be an entity type id" }
        require(valid(lengthScale) && valid(diameterScale)) { "scales must be finite and in (0, 4.0]" }
        require(visualProfile == null || RESOURCE_ID.matches(visualProfile)) { "VisualProfile must be a resource id" }
        require(visualProfile != null || extensions.size() == 0) { "Extensions need a VisualProfile" }
    }

    companion object {
        const val MAX_SCALE: Float = 4.0f
        private val RESOURCE_ID = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+")

        private fun valid(value: Float): Boolean {
            return value.isFinite() && value > 0.0f && value <= MAX_SCALE
        }
    }
}

object ProjectileModelScales {
    private var byType: Map<String, ProjectileModelScale> = emptyMap()
    private var standIns: Map<String, ResolvedProjectileProfile> = emptyMap()

    @JvmStatic
    fun forType(typeId: String): ProjectileModelScale? = byType[typeId]

    @JvmStatic
    fun presentationProfile(entity: Entity): ResolvedProjectileProfile? {
        return ProjectileProfiles.resolve(entity)
            ?: ProjectilePresentations.profile((entity as? PresentedProjectile)?.presentationId)
            ?: standIns[EntityType.getKey(entity.type).toString()]
    }

    @JvmStatic
    fun reload(records: Map<String, Any>) {
        val index = index(records)
        byType = index
        standIns = index.values.mapNotNull { record ->
            standIn(record)?.let { profile -> record.type to profile }
        }.toMap()
    }

    internal fun index(records: Map<String, Any>): Map<String, ProjectileModelScale> {
        val out = LinkedHashMap<String, ProjectileModelScale>()
        for (key in records.keys.sorted()) {
            val scale = records[key] as? ProjectileModelScale ?: continue
            out.putIfAbsent(scale.type, scale)
        }
        return out
    }

    internal fun standIn(record: ProjectileModelScale): ResolvedProjectileProfile? {
        val profile = record.visualProfile ?: return null
        return ResolvedProjectileProfile(
            id = ResourceLocation(record.type),
            combat = null,
            visualProfile = ResourceLocation(profile),
            impactVisualProfile = null,
            motionSync = MotionSyncPolicy.INHERIT,
            collision = null,
            luminance = 0,
            trailMode = ProjectileTrailMode.DEFAULT,
            renderScale = 1.0f,
            extensions = record.extensions,
        )
    }
}
