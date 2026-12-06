package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.HeavyWarheadBlastPolicy
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.lang.reflect.Method
import java.util.WeakHashMap
import java.util.function.Function
import kotlin.math.abs

@EventBusSubscriber(modid = "superbwarfare")
object MissilePresentation {
    private val physicalWireId = ResourceLocation("berts_vehicle_pack", "physical_wire_v1")
    private var nozzleResolver: Function<Entity, NozzleOffset?>? = null
    private val emitted = WeakHashMap<Entity, Emission>()

    private val debug: Method? by lazy {
        runCatching {
            Class.forName("dev.ballistics.InterceptorDebug")
                .getMethod("munition", Entity::class.java, String::class.java)
        }.getOrNull()
    }

    private val clientVisual: Method? by lazy {
        runCatching {
            Class.forName("dev.ballistics.client.ClientTracks")
                .getMethod("hasVisual", Int::class.javaPrimitiveType)
        }.getOrNull()
    }

    private val bridge: Pair<Method, Method>? by lazy {
        runCatching {
            val type = Class.forName("dev.ballistics.MissileVisualHooks")
            type.getMethod("register", Entity::class.java, Double::class.javaPrimitiveType) to
                type.getMethod(
                    "impactAt",
                    Level::class.java,
                    Vec3::class.java,
                    Float::class.javaPrimitiveType,
                    Boolean::class.javaPrimitiveType
                )
        }.getOrNull()
    }

    private val attachedBridge: Method? by lazy {
        runCatching {
            Class.forName("dev.ballistics.MissileVisualHooks").getMethod(
                "registerAttached",
                Entity::class.java,
                Double::class.javaPrimitiveType,
                String::class.java,
                Double::class.javaPrimitiveType,
                Double::class.javaPrimitiveType,
                Boolean::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            )
        }.getOrNull()
    }

    @JvmStatic
    fun hasPhysicalWire(entity: Entity): Boolean = physicalWireCount(entity) > 0

    @JvmStatic
    fun physicalWireCount(entity: Entity): Int {
        return runCatching {
            val profile = ProjectileProfiles.resolve(entity) ?: return nativePhysicalWireCount(entity)
            val obj = profile.extension(physicalWireId)?.asJsonObject ?: return 0
            val schema = obj.get("Schema")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber } ?: return 0
            val enabled = obj.get("Enabled")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean } ?: return 0
            if (schema.asDouble != 1.0) return 0
            if (obj.keySet().any { it !in setOf("Schema", "Enabled", "WireCount") }) return 0
            val wireCount = obj.get("WireCount") ?: return 0
            if (!wireCount.isJsonPrimitive || !wireCount.asJsonPrimitive.isNumber) return 0
            val value = wireCount.asDouble
            if (enabled.asBoolean && value in setOf(1.0, 2.0)) value.toInt() else 0
        }.getOrDefault(0)
    }

    private fun nativePhysicalWireCount(entity: Entity): Int {
        val missile = entity as? WireGuideMissileEntity ?: return 0
        val context = missile.launcherGuidanceContext() ?: return 0
        val level = entity.level() as? ServerLevel ?: return 0
        val launcher = level.getEntity(context.launcherVehicleUUID) ?: return 0
        val type = BuiltInRegistries.ENTITY_TYPE.getKey(launcher.type).toString()
        return nativePhysicalWireCount(type, context.weaponName)
    }

    internal fun nativePhysicalWire(type: String, weapon: String): Boolean {
        return nativePhysicalWireCount(type, weapon) > 0
    }

    internal fun nativePhysicalWireCount(type: String, weapon: String): Int {
        if (weapon != "Missile") return 0
        return when (type) {
            "superbwarfare:tow",
            "superbwarfare:sodayo_pick_up_tow",
            "superbwarfare:bradley",
            "superbwarfare:lav_25" -> 2
            "superbwarfare:bmp_2" -> 1
            else -> 0
        }
    }

    @JvmStatic
    fun isTow(entity: Entity): Boolean {
        return runCatching {
            val profile = ProjectileProfiles.resolve(entity)
            if (profile != null) {
                val round = profile.combat?.roundId?.path ?: ""
                val visual = profile.visualProfileId?.path ?: ""
                return round.contains("bgm71") || round.endsWith("_tow") || visual.startsWith("tow")
            }
            nativePhysicalWireCount(entity) == 2
        }.getOrDefault(false)
    }

    @JvmStatic
    fun setNozzleResolver(resolver: Function<Entity, NozzleOffset?>) {
        nozzleResolver = resolver
    }

    @JvmStatic
    fun nozzleOffset(entity: Entity): NozzleOffset {
        val resolved = nozzleResolver?.apply(entity)
        if (resolved != null &&
            resolved.centerHeight.isFinite() &&
            resolved.rear.isFinite() &&
            abs(resolved.centerHeight) <= 32.0 &&
            resolved.rear in 0.0..32.0
        ) {
            return resolved
        }
        return NozzleOffset(entity.bbHeight * 0.5, 0.0)
    }

    @JvmStatic
    fun nozzlePosition(entity: Entity, partial: Float): Vec3 {
        val offset = nozzleOffset(entity)
        return entity.getPosition(partial)
            .add(0.0, offset.centerHeight, 0.0)
            .subtract(entity.getViewVector(partial).normalize().scale(offset.rear))
    }

    @JvmStatic
    fun hasSharedVisual(entity: Entity): Boolean {
        if (!entity.level().isClientSide || !isMissile(entity)) return false
        return runCatching {
            clientVisual?.invoke(null, entity.id) == true
        }.getOrDefault(false)
    }

    @JvmStatic
    fun flysRocketMotor(entity: Entity?): Boolean {
        if (entity is FastThrowableProjectile && entity.rocketMotorFlight() != null) {
            return true
        }
        if (entity is WireGuideMissileEntity) {
            return ProjectileProfiles.guidedPropulsion(entity)?.rocketMotor != null
        }
        return false
    }

    @JvmStatic
    fun isMissile(entity: Entity?): Boolean {
        return entity is MissileProjectile ||
            entity is SmallRocketEntity ||
            entity is MediumRocketEntity ||
            entity is RpgRocketStandardEntity ||
            entity is RpgRocketTBGEntity
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        if (event.level.isClientSide || !isMissile(event.entity)) return
        if (FlightRoundVisuals.isEnrolled(event.entity) || flysRocketMotor(event.entity)) return

        runCatching {
            val entity = event.entity
            val vehicle = (entity as? Projectile)?.owner?.let { it as? VehicleEntity ?: it.vehicle as? VehicleEntity }
            val airborne = vehicle?.vehicleType in setOf(VehicleType.AIRPLANE, VehicleType.HELICOPTER)
            val kind = when {
                entity is WireGuideMissileEntity -> if (isTow(entity)) "external_atgm_tow" else "external_atgm"
                entity.bbWidth >= 0.3F -> "external_large"
                else -> "external_small"
            }
            val offset = nozzleOffset(entity)
            val suffix = if (airborne) "_air" else "_ground"
            val attach: (String) -> Any? = { model ->
                attachedBridge?.invoke(
                    null,
                    entity,
                    entity.bbWidth.toDouble(),
                    "$model$suffix",
                    offset.centerHeight,
                    offset.rear,
                    entity is MissileProjectile,
                    physicalWireCount(entity)
                )
            }
            attachedBridge?.let { attach(kind) }
        }.onFailure {
            Mod.LOGGER.debug("Missile visual registration unavailable", it)
        }

        runCatching {
            debug?.invoke(null, event.entity, "missile spawned")
        }
    }

    @JvmStatic
    fun impact(level: Level, position: Vec3, source: Entity?, radius: Float): Boolean {
        if (!isMissile(source) || level.isClientSide || source == null) return false

        val previous = emitted[source]
        if (previous != null && previous.tick == level.gameTime && previous.point.distanceToSqr(position) < 0.0625) {
            return true
        }

        val authoredRadius = HeavyWarheadBlastPolicy.from(ProjectileProfiles.resolve(source))
        val baseRadius = authoredRadius?.outerRadius?.toFloat()
            ?: (source as? FastThrowableProjectile)?.explosionRadiusValue?.takeIf { it > 0.0F }
            ?: radius
        val effectiveRadius = maxOf(baseRadius, TntBlast.presentationRadius(source).toFloat())
        val accepted = effect(level, position, effectiveRadius.coerceIn(0.05F, 24.0F), false)
        if (accepted) {
            emitted[source] = Emission(level.gameTime, position)
            runCatching {
                debug?.invoke(null, source, "impact radius=$effectiveRadius at $position")
            }
        }
        return accepted
    }

    @JvmStatic
    fun effect(level: Level, position: Vec3, radius: Float, mushroom: Boolean): Boolean {
        if (level.isClientSide) return false
        return runCatching {
            bridge?.second?.invoke(null, level, position, radius, mushroom) == true
        }.getOrElse {
            Mod.LOGGER.debug("Missile impact presentation unavailable", it)
            false
        }
    }

    private data class Emission(val tick: Long, val point: Vec3)

    data class NozzleOffset(val centerHeight: Double, val rear: Double)
}
