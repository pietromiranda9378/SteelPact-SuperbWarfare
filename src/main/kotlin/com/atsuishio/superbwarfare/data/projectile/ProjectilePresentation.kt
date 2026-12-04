package com.atsuishio.superbwarfare.data.projectile

import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedGsonObject
import com.google.gson.JsonObject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation

@Serializable
data class ProjectilePresentation(
    @SerialName("Weapon")
    val weapon: String,

    @SerialName("Ammo")
    val ammo: String? = null,

    @SerialName("VisualProfile")
    val visualProfile: String,

    @SerialName("Extensions")
    val extensions: SerializedGsonObject = JsonObject(),
) {
    init {
        require(WEAPON.matches(weapon)) { "Weapon must be <entity type>/<weapon> or a gun id" }
        require(ammo == null || RESOURCE_ID.matches(ammo)) { "Ammo must be an item id" }
        require(RESOURCE_ID.matches(visualProfile)) { "VisualProfile must be a resource id" }
    }

    companion object {
        private val RESOURCE_ID = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+")
        private val WEAPON = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+(/[A-Za-z0-9_@.-]+)?")
    }
}

object ProjectilePresentations {
    private var byShot: Map<String, ResourceLocation> = emptyMap()
    private var byId: Map<ResourceLocation, ResolvedProjectileProfile> = emptyMap()

    @JvmStatic
    fun forShot(weapon: String?, ammo: String?): ResourceLocation? {
        if (weapon == null) return null
        if (ammo != null) {
            byShot[key(weapon, ammo)]?.let { return it }
        }
        return byShot[key(weapon, null)]
    }

    @JvmStatic
    fun profile(id: ResourceLocation?): ResolvedProjectileProfile? = if (id != null) byId[id] else null

    @JvmStatic
    fun reload(records: Map<String, Any>) {
        val shots = LinkedHashMap<String, ResourceLocation>()
        val profiles = LinkedHashMap<ResourceLocation, ResolvedProjectileProfile>()

        for (key in records.keys.sorted()) {
            val record = records[key] as? ProjectilePresentation ?: continue
            val id = ResourceLocation.tryParse(key) ?: continue
            shots.putIfAbsent(key(record.weapon, record.ammo), id)
            profiles[id] = profile(id, record)
        }

        byShot = shots
        byId = profiles
    }

    private fun key(weapon: String, ammo: String?): String {
        return if (ammo == null) weapon else "$weapon#$ammo"
    }

    internal fun profile(id: ResourceLocation, record: ProjectilePresentation): ResolvedProjectileProfile {
        return ResolvedProjectileProfile(
            id = id,
            combat = null,
            visualProfile = ResourceLocation(record.visualProfile),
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
