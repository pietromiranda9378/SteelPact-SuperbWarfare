package com.atsuishio.superbwarfare.data.projectile

import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass
import com.atsuishio.superbwarfare.data.IDBasedData
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedGsonObject
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedResourceLocation
import com.google.gson.JsonObject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
enum class MotionSyncPolicy {
    INHERIT,
    NONE,
    ENTITY_INTERVAL,
    EVERY_TICK,
}

@Serializable
enum class ProjectileTrailMode {
    DEFAULT,
    REPLACE,
    SUPPRESS,
}

@Serializable
data class PenetrationCurve(
    @SerialName("DistancesMetres")
    val distancesMetres: List<Double> = emptyList(),

    @SerialName("PenetrationMm")
    val penetrationMm: List<Double> = emptyList(),
) {
    fun isValid(): Boolean {
        if (distancesMetres.isEmpty() || distancesMetres.size != penetrationMm.size || distancesMetres.size > MAX_SAMPLES) {
            return false
        }

        var previousDistance = -1.0
        for (index in distancesMetres.indices) {
            val distance = distancesMetres[index]
            val penetration = penetrationMm[index]
            if (!distance.isFinite() || distance < 0.0 || distance <= previousDistance || !penetration.isFinite() || penetration < 0.0) {
                return false
            }
            previousDistance = distance
        }
        return true
    }

    fun sample(distanceMetres: Double): Double? {
        if (!isValid() || !distanceMetres.isFinite()) return null
        if (distanceMetres <= distancesMetres.first()) return penetrationMm.first()
        val last = distancesMetres.lastIndex
        if (distanceMetres >= distancesMetres[last]) return penetrationMm[last]

        for (index in 1..last) {
            val upperDistance = distancesMetres[index]
            if (distanceMetres <= upperDistance) {
                val lowerDistance = distancesMetres[index - 1]
                val fraction = (distanceMetres - lowerDistance) / (upperDistance - lowerDistance)
                return penetrationMm[index - 1] + (penetrationMm[index] - penetrationMm[index - 1]) * fraction
            }
        }
        return null
    }

    companion object {
        private const val MAX_SAMPLES = 32
    }
}

@Serializable
data class RicochetCurve(
    @SerialName("IncidenceAnglesDegrees")
    val incidenceAnglesDegrees: List<Double> = emptyList(),

    @SerialName("Probability")
    val probability: List<Double> = emptyList(),
) {
    fun isValid(): Boolean {
        if (incidenceAnglesDegrees.isEmpty() || incidenceAnglesDegrees.size != probability.size || incidenceAnglesDegrees.size > MAX_SAMPLES) {
            return false
        }

        var previous = -1.0
        for (index in incidenceAnglesDegrees.indices) {
            val angle = incidenceAnglesDegrees[index]
            val chance = probability[index]
            if (!angle.isFinite() || angle < 0.0 || angle > 90.0 || angle <= previous || !chance.isFinite() || chance < 0.0 || chance > 1.0) {
                return false
            }
            previous = angle
        }
        return true
    }

    fun probabilityAtIncidence(angleDegrees: Double): Double? {
        if (!isValid() || !angleDegrees.isFinite()) return null
        if (angleDegrees <= incidenceAnglesDegrees.first()) return probability.first()
        val last = incidenceAnglesDegrees.lastIndex
        if (angleDegrees >= incidenceAnglesDegrees[last]) return probability[last]

        for (index in 1..last) {
            val upperAngle = incidenceAnglesDegrees[index]
            if (angleDegrees <= upperAngle) {
                val lowerAngle = incidenceAnglesDegrees[index - 1]
                val fraction = (angleDegrees - lowerAngle) / (upperAngle - lowerAngle)
                return probability[index - 1] + (probability[index] - probability[index - 1]) * fraction
            }
        }
        return null
    }

    companion object {
        private const val MAX_SAMPLES = 32
    }
}

@Serializable
data class ProjectileHeAspectData(
    @SerialName("PenetrationMm")
    var penetrationMm: Double? = null,

    @SerialName("HullDamage")
    var hullDamage: Int? = null,

    @SerialName("ModuleDamage")
    var moduleDamage: Int? = null,
)

@Serializable
data class ProjectileCombatData(
    @SerialName("WeaponId")
    var weaponId: SerializedResourceLocation? = null,

    @SerialName("RoundId")
    var roundId: SerializedResourceLocation? = null,

    @SerialName("MunitionType")
    var munitionType: SerializedResourceLocation? = null,

    @SerialName("DamageType")
    var damageType: SerializedResourceLocation? = null,

    @SerialName("CaliberMm")
    var caliberMm: Double? = null,

    @SerialName("DiameterMm")
    var diameterMm: Double? = null,

    @SerialName("HullDamageClass")
    var hullDamageClass: ProjectileHullDamageClass? = null,

    @SerialName("HullDamage")
    var hullDamage: Int? = null,

    @SerialName("ModuleDamage")
    var moduleDamage: Int? = null,

    @SerialName("PenetrationMm")
    var penetrationMm: Double? = null,

    @SerialName("PenetrationCurve")
    var penetrationCurve: PenetrationCurve? = null,

    @SerialName("RicochetCurve")
    var ricochetCurve: RicochetCurve? = null,

    @SerialName("Tandem")
    var tandem: Boolean = false,

    @SerialName("HeAspect")
    var heAspect: ProjectileHeAspectData? = null,
)

@Serializable
data class ProjectileCollisionData(
    @SerialName("Width")
    var width: Float = 0.0f,

    @SerialName("Height")
    var height: Float = 0.0f,
)

@Serializable
data class GuidedPropulsionData @JvmOverloads constructor(
    @SerialName("InitialSpeed")
    var initialSpeed: Double? = null,

    @SerialName("MaxSpeed")
    var maxSpeed: Double? = null,

    @SerialName("AccelerationPerTick")
    var accelerationPerTick: Double? = null,

    @SerialName("ThrustDurationTicks")
    var thrustDurationTicks: Int? = null,

    @SerialName("MaxTurnRateDegreesPerSecond")
    var maxTurnRateDegreesPerSecond: Double? = null,

    @SerialName("GuidanceLookAheadTicks")
    var guidanceLookAheadTicks: Int? = null,

    @SerialName("IgnitionDelayTicks")
    var ignitionDelayTicks: Int? = null,

    @SerialName("EjectionSpeed")
    var ejectionSpeed: Double? = null,

    @SerialName("EjectionGravityPerTick")
    var ejectionGravityPerTick: Double? = null,

    @SerialName("GlideDragAreaM2")
    var glideDragAreaM2: Double? = null,

    @SerialName("GlideMassKg")
    var glideMassKg: Double? = null,
)

@Serializable
class DefaultProjectileProfile : IDBasedData<DefaultProjectileProfile> {
    @Transient
    private var profileId: String = ""

    @SerialName("Combat")
    var combat: ProjectileCombatData? = null

    @SerialName("VisualProfile")
    var visualProfile: SerializedResourceLocation? = null

    @SerialName("ImpactVisualProfile")
    var impactVisualProfile: SerializedResourceLocation? = null

    @SerialName("MotionSync")
    var motionSync: MotionSyncPolicy = MotionSyncPolicy.INHERIT

    @SerialName("Collision")
    var collision: ProjectileCollisionData? = null

    @SerialName("Luminance")
    var luminance: Int = 0

    @SerialName("TrailMode")
    var trailMode: ProjectileTrailMode = ProjectileTrailMode.DEFAULT

    @SerialName("RenderScale")
    var renderScale: Float = 1.0f

    @SerialName("GuidedPropulsion")
    var guidedPropulsion: GuidedPropulsionData? = null

    @SerialName("Extensions")
    var extensions: SerializedGsonObject = JsonObject()

    override fun getId(): String = profileId

    override fun setId(id: String) {
        profileId = id
    }
}
