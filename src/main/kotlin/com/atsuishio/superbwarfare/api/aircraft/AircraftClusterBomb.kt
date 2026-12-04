package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.UUID
import java.util.WeakHashMap
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

object AircraftClusterBomb {
    const val MAX_SUBMUNITIONS: Int = 256
    private const val KEY: String = "BvpCluster"
    private const val SENSOR_KEY: String = "BvpClusterSensor"
    private const val TYPED_CHILD_KEY: String = "BvpClusterTypedChild"
    private const val TNT_KEY: String = "TntKg"
    private const val DROP_ID_KEY: String = "ClusterDropId"
    const val BOMBLET_TNT_JSON_KEY: String = "BombletTntEquivalentKg"
    private val dropEngagements: WeakHashMap<ServerLevel, LinkedHashMap<UUID, MutableMap<UUID, Int>>> = WeakHashMap()
    private val CHILD_PROFILE: ResourceLocation = ResourceLocation("berts_vehicle_pack", "cluster_bomblet")
    const val OPENING_CHARGE_KG: Double = 1.0

    fun configured(bomb: AerialBombEntity): Boolean = bomb.persistentData.contains(KEY)

    fun isTypedChild(bomb: AerialBombEntity): Boolean = bomb.persistentData.getBoolean(TYPED_CHILD_KEY)

    fun isSensorDispenser(bomb: AerialBombEntity): Boolean = bomb.persistentData.contains(SENSOR_KEY)

    @JvmStatic
    fun configure(bomb: AerialBombEntity, json: JsonObject) {
        require(!bomb.level().isClientSide)
        fun profile(key: String): ResourceLocation? {
            val raw = json.get(key)?.asString ?: return null
            return checkNotNull(ResourceLocation.tryParse(raw)) { "Invalid cluster $key" }
        }

        val mode = json.get("Mode")?.asString ?: "HE"
        val config = Configuration(
            count = json.get("Count").asInt,
            releaseHeight = json.get("ReleaseHeight").asDouble,
            spreadSpeed = json.get("SpreadSpeed").asDouble,
            damage = json.get("BombletDamage").asFloat,
            radius = json.get("BombletRadius").asFloat,
            lifetime = json.get("LifetimeTicks").asInt,
            mode = mode,
            bombletProfile = profile("BombletProfile"),
            sensorRadius = json.get("SensorRadius")?.asDouble ?: 0.0,
            sensorShots = json.get("SensorShots")?.asInt ?: 0,
            sensorProjectileProfile = profile("SensorProjectileProfile"),
        )
        val tag = CompoundTag()
        tag.putInt("Count", config.count)
        tag.putDouble("Height", config.releaseHeight)
        tag.putDouble("Spread", config.spreadSpeed)
        tag.putFloat("Damage", config.damage)
        tag.putFloat("Radius", config.radius)
        tag.putInt("Life", config.lifetime)
        tag.putString("Mode", config.mode)
        config.bombletProfile?.let { tag.putString("BombletProfile", it.toString()) }
        config.sensorProjectileProfile?.let { tag.putString("SensorProjectileProfile", it.toString()) }
        if (mode == "SENSOR_FUZED") {
            tag.putDouble("SensorRadius", config.sensorRadius)
            tag.putInt("SensorShots", config.sensorShots)
        }
        tag.putDouble(TNT_KEY, TntEquivalents.sanitize(json.get(BOMBLET_TNT_JSON_KEY)?.asDouble ?: 0.0))
        bomb.persistentData.put(KEY, tag)
        bomb.setExplosionDamageValue(0.0f)
        bomb.setExplosionRadiusValue(0.0f)
        TntEquivalents.set(bomb, 0.0)
    }

    fun tick(bomb: AerialBombEntity): Boolean {
        val level = bomb.level() as? ServerLevel ?: return false
        if (isSensorDispenser(bomb)) return sensorTick(bomb, level)
        if (!bomb.persistentData.contains(KEY) || bomb.tickCount < 4 || bomb.deltaMovement.y >= 0.0) return false

        val height = bomb.persistentData.getCompound(KEY).getDouble("Height").coerceIn(2.0, 32.0)
        val motion = bomb.deltaMovement
        val fall = -motion.y
        val hit = level.clip(
            ClipContext(
                bomb.position(),
                bomb.position().add(0.0, -(height + fall + 1.0), 0.0),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                bomb,
            )
        )
        if (hit.type == HitResult.Type.MISS) return false
        val fraction = openFraction(bomb.y - hit.location.y, height, fall) ?: return false
        return release(bomb, bomb.position().add(motion.scale(fraction)))
    }

    internal fun openFraction(clearance: Double, height: Double, fall: Double): Double? {
        if (!clearance.isFinite() || fall <= 0.0) return null
        val over = clearance - height
        return when {
            over <= 0.0 -> 0.0
            over > fall -> null
            else -> over / fall
        }
    }

    internal fun spread(count: Int, speed: Double, phase: Double): List<Vec3> {
        require(count in 1..MAX_SUBMUNITIONS && speed.isFinite() && speed in 0.0..1.0 && phase.isFinite())
        val goldenAngle = Math.PI * (3.0 - sqrt(5.0))
        return (0 until count).map { i ->
            val radius = speed * sqrt((i + 0.5) / count)
            Vec3(cos(phase + goldenAngle * i) * radius, -0.04, sin(phase + goldenAngle * i) * radius)
        }
    }

    private fun engagementMap(level: ServerLevel, dropId: UUID): MutableMap<UUID, Int> {
        val perLevel = dropEngagements.computeIfAbsent(level) { LinkedHashMap() }
        if (!perLevel.containsKey(dropId) && perLevel.size >= 256) {
            perLevel.keys.firstOrNull()?.let { perLevel.remove(it) }
        }
        return perLevel.computeIfAbsent(dropId) { HashMap() }
    }

    internal fun skeetLeadDirection(
        origin: Vec3,
        targetCenter: Vec3,
        targetVelocity: Vec3,
        skeetSpeed: Double = 1.6,
    ): Vec3 {
        val rel = targetCenter.subtract(origin)
        val dist = rel.length()
        if (!dist.isFinite() || dist <= 1.0E-4) return Vec3(0.0, -1.0, 0.0)
        val tgo = (dist / max(skeetSpeed, 0.5)).coerceIn(0.0, 20.0)
        val velocity = if (
            targetVelocity.x.isFinite() &&
            targetVelocity.y.isFinite() &&
            targetVelocity.z.isFinite() &&
            targetVelocity.lengthSqr() <= 16.0
        ) {
            targetVelocity
        } else {
            Vec3.ZERO
        }
        val aim = targetCenter.add(velocity.scale(tgo)).subtract(origin)
        return if (aim.lengthSqr() > 1.0E-6) aim.normalize() else rel.normalize()
    }

    private fun sensorTick(dispenser: AerialBombEntity, level: ServerLevel): Boolean {
        if (dispenser.tickCount % 2 != 0) return true
        val tag = dispenser.persistentData.getCompound(SENSOR_KEY)
        val remaining = tag.getInt("Shots")
        if (remaining <= 0) {
            dispenser.discard()
            return true
        }
        val radius = tag.getDouble("Radius").coerceIn(2.0, 16.0)
        val profile = ResourceLocation.tryParse(tag.getString("Profile"))
        if (profile == null || ProjectileProfiles.resolve(profile)?.combat == null) {
            dispenser.discard()
            return true
        }
        val dropId = if (tag.hasUUID(DROP_ID_KEY)) tag.getUUID(DROP_ID_KEY) else null
        val engagements = dropId?.let { engagementMap(level, it) }
        val candidates = level.getEntitiesOfClass(
            VehicleEntity::class.java,
            AABB.ofSize(dispenser.position(), radius * 2.0, radius * 2.0, radius * 2.0),
        ) { target ->
            target.isAlive &&
                !target.isWreck &&
                !AircraftProjectileDamage.isAircraft(target) &&
                target != dispenser.owner?.vehicle &&
                target.y <= dispenser.y + 1.0 &&
                target.position().distanceToSqr(dispenser.position()) <= radius * radius
        }
        val target = candidates
            .sortedWith(compareBy({ engagements?.get(it.uuid) ?: 0 }, { it.position().distanceToSqr(dispenser.position()) }))
            .firstOrNull { candidate ->
                level.clip(
                    ClipContext(
                        dispenser.position(),
                        candidate.boundingBox.center,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        dispenser,
                    )
                ).type == HitResult.Type.MISS
            } ?: return true

        val child = ModEntities.SC_50.get().create(level) ?: return true
        child.owner = dispenser.owner
        child.setPos(dispenser.x, dispenser.y, dispenser.z)
        val stepVel = Vec3(target.x - target.xo, target.y - target.yo, target.z - target.zo)
        val targetVel = if (stepVel.lengthSqr() in 1.0E-6..16.0) stepVel else target.deltaMovement
        child.deltaMovement = skeetLeadDirection(dispenser.position(), target.boundingBox.center, targetVel, 1.6).scale(1.6)
        child.lifeValue = 30
        val aircraftId = dispenser.persistentData.takeIf { it.hasUUID("BvpBombAircraft") }?.getUUID("BvpBombAircraft")
            ?: dispenser.uuid
        child.configure("DUMB", aircraftId, 0.01f, 0.0, 0.0, 0.0f, 0.0f, null)
        child.persistentData.putBoolean(TYPED_CHILD_KEY, true)
        TntEquivalents.set(child, tag.getDouble(TNT_KEY) / tag.getInt("TotalShots").coerceAtLeast(1))
        ProjectileProfiles.assign(child, profile)
        if (level.addFreshEntity(child)) {
            engagements?.merge(target.uuid, 1, Int::plus)
            tag.putInt("Shots", remaining - 1)
            if (remaining == 1) dispenser.discard()
        }
        return true
    }

    fun consumeSensorImpact(bomb: AerialBombEntity): Boolean {
        if (!isSensorDispenser(bomb)) return false
        bomb.discard()
        return true
    }

    private fun burst(bomb: AerialBombEntity, at: Vec3) {
        runCatching {
            CustomExplosion.Builder(bomb)
                .attacker(bomb.owner)
                .damage(0.0f)
                .radius(0.0f)
                .position(at)
                .tntEquivalent(OPENING_CHARGE_KG)
                .keepBlock()
                .explode()
        }.onFailure {
            AircraftMunitionDebug.log(bomb, "cluster opening burst failed: ${it.message}")
        }
    }

    fun release(bomb: AerialBombEntity, at: Vec3): Boolean {
        val level = bomb.level() as? ServerLevel ?: return false
        val data = bomb.persistentData
        if (!data.contains(KEY)) return false
        if (data.getBoolean("BvpClusterReleased")) return true
        data.putBoolean("BvpClusterReleased", true)
        val tag = data.getCompound(KEY)

        val config = try {
            val mode = tag.getString("Mode").ifBlank { "HE" }
            Configuration(
                count = tag.getInt("Count"),
                releaseHeight = tag.getDouble("Height"),
                spreadSpeed = tag.getDouble("Spread"),
                damage = tag.getFloat("Damage"),
                radius = tag.getFloat("Radius"),
                lifetime = tag.getInt("Life"),
                mode = mode,
                bombletProfile = tag.getString("BombletProfile").takeIf { it.isNotBlank() }?.let { ResourceLocation.tryParse(it) },
                sensorRadius = tag.getDouble("SensorRadius"),
                sensorShots = tag.getInt("SensorShots"),
                sensorProjectileProfile = tag.getString("SensorProjectileProfile").takeIf { it.isNotBlank() }?.let { ResourceLocation.tryParse(it) },
            )
        } catch (_: IllegalArgumentException) {
            bomb.discard()
            return true
        }

        val childProfile = when (config.mode) {
            "HEAT" -> config.bombletProfile
            "SENSOR_FUZED" -> config.sensorProjectileProfile
            else -> CHILD_PROFILE
        }
        if (childProfile == null || (config.mode != "HE" && ProjectileProfiles.resolve(childProfile)?.combat == null)) {
            bomb.discard()
            return true
        }

        val aircraftId = if (data.hasUUID("BvpBombAircraft")) data.getUUID("BvpBombAircraft") else bomb.uuid
        val baseMotion = bomb.deltaMovement
        burst(bomb, at)
        val dropId = UUID.randomUUID()
        var spawned = 0
        for (offset in spread(config.count, config.spreadSpeed, level.random.nextDouble() * Math.PI * 2.0)) {
            val child = ModEntities.SC_50.get().create(level) ?: continue
            child.owner = bomb.owner
            child.setPos(at.x, at.y + 0.15, at.z)
            child.deltaMovement = baseMotion.add(offset)
            child.lifeValue = config.lifetime
            val sensor = config.mode == "SENSOR_FUZED"
            child.configure(
                "DUMB",
                aircraftId,
                if (sensor) 0.025f else bomb.gravityValue,
                1.0,
                0.0,
                if (sensor) 0.0f else config.damage,
                if (sensor) 0.0f else config.radius,
                null,
            )
            TntEquivalents.set(child, if (sensor) 0.0 else tag.getDouble(TNT_KEY))
            if (sensor) {
                val sensorTag = CompoundTag()
                sensorTag.putDouble("Radius", config.sensorRadius)
                sensorTag.putInt("Shots", config.sensorShots)
                sensorTag.putInt("TotalShots", config.sensorShots)
                sensorTag.putString("Profile", childProfile.toString())
                sensorTag.putDouble(TNT_KEY, tag.getDouble(TNT_KEY))
                sensorTag.putUUID(DROP_ID_KEY, dropId)
                child.persistentData.put(SENSOR_KEY, sensorTag)
                ProjectileProfiles.assign(child, CHILD_PROFILE)
            } else {
                if (config.mode == "HEAT") {
                    child.persistentData.putBoolean(TYPED_CHILD_KEY, true)
                }
                ProjectileProfiles.assign(child, childProfile)
            }
            if (level.addFreshEntity(child)) spawned++
        }
        AircraftMunitionDebug.log(bomb, "cluster release mode=${config.mode} bomblets=$spawned lifetime=${config.lifetime}")
        bomb.discard()
        return true
    }

    data class Configuration(
        val count: Int,
        val releaseHeight: Double,
        val spreadSpeed: Double,
        val damage: Float,
        val radius: Float,
        val lifetime: Int,
        val mode: String = "HE",
        val bombletProfile: ResourceLocation? = null,
        val sensorRadius: Double = 0.0,
        val sensorShots: Int = 0,
        val sensorProjectileProfile: ResourceLocation? = null,
    ) {
        init {
            require(count in 1..MAX_SUBMUNITIONS && releaseHeight.isFinite() && releaseHeight in 2.0..32.0)
            require(spreadSpeed.isFinite() && spreadSpeed in 0.0..1.0)
            require(damage.isFinite() && damage in 0.0f..2000.0f && radius.isFinite() && radius in 0.1f..8.0f)
            require(lifetime in 20..200)
            require(mode in setOf("HE", "HEAT", "SENSOR_FUZED"))
            require((mode == "HEAT") == (bombletProfile != null))
            require((mode == "SENSOR_FUZED") == (sensorProjectileProfile != null))
            if (mode == "SENSOR_FUZED") {
                require(sensorRadius in 2.0..16.0 && sensorShots in 1..4)
            } else {
                require(sensorRadius == 0.0 && sensorShots == 0)
            }
            if (mode != "HE") {
                require(damage == 0.0f)
            }
        }
    }
}
