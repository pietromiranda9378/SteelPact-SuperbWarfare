package com.atsuishio.superbwarfare.api.projectile

import com.google.gson.JsonObject
import kotlin.math.acos
import kotlin.math.exp
import kotlin.math.pow
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

class TvPhysicalRocketFlight private constructor(
    val configuration: Configuration,
    private val motor: GuidedPhysicalRocketFlight,
    private var ejectionElapsed: Int
) {
    val ejecting: Boolean
        get() = ejectionElapsed < configuration.ejectionTicks

    val burning: Boolean
        get() = !ejecting && motor.burning

    val bodyAxis: Vec3
        get() = motor.bodyAxis

    var thrustAppliedLastStep: Boolean = false
        private set

    val fuelRemainingKg: Double
        get() {
            var remainingTime = motor.completedTicks / 20.0
            var fuel = 0.0
            for (stage in configuration.guided.flight.motor.stages) {
                val used = remainingTime.coerceIn(0.0, stage.durationSeconds)
                remainingTime = maxOf(0.0, remainingTime - stage.durationSeconds)
                fuel += (stage.massStartKg - stage.massEndKg) * (1.0 - used / stage.durationSeconds)
            }
            return fuel
        }

    private fun authority(speed: Double): Double {
        val speedMetresPerSecond = speed * 20.0 / BLOCKS_PER_METRE
        return (speedMetresPerSecond / configuration.liftFullAuthoritySpeedMetresPerSecond).pow(2).coerceIn(0.0, 1.0)
    }

    fun advance(velocityAfterGravity: Vec3): Vec3 {
        require(finite(velocityAfterGravity))
        thrustAppliedLastStep = false
        if (ejecting) {
            ejectionElapsed++
            return velocityAfterGravity
        }
        thrustAppliedLastStep = motor.burning
        val powered = motor.advanceScaled(velocityAfterGravity, BLOCKS_PER_METRE)
        val speed = powered.length()
        if (speed < 1.0E-9) return powered

        val axis = powered.scale(1.0 / speed)
        val upNormal = Vec3(0.0, 1.0, 0.0).subtract(axis.scale(axis.y))
        val cosGamma = upNormal.length()
        val lift = GRAVITY_PER_TICK * cosGamma * authority(speed)
        val lifted = if (cosGamma > 1.0E-6) powered.add(upNormal.scale(lift / cosGamma)) else powered
        val dragLoss = speed * (1.0 - exp(-configuration.dragPerSecond / 20.0)) + lift / configuration.liftToDragRatio
        return lifted.normalize().scale(maxOf(0.0, speed - dragLoss))
    }

    fun steer(velocity: Vec3, desired: Vec3): Vec3 {
        if (ejecting || velocity.lengthSqr() < 1.0E-12 || !finite(desired) || desired.lengthSqr() < 1.0E-12) {
            return velocity
        }
        val c = configuration.guided
        val speed = velocity.length()
        val topSpeed = c.flight.maximumSpeedMetresPerSecond / 20.0 * BLOCKS_PER_METRE
        val overspeed = if (speed > topSpeed) speed / topSpeed else 1.0
        val metresPerBlock = 1.0 / BLOCKS_PER_METRE
        val maneuver = c.maneuver.copy(
            maxLoadFactorG = c.maneuver.maxLoadFactorG * overspeed,
            metresPerBlock = metresPerBlock
        )
        val steeredDesired = GuidedMissileGuidance.steerManeuver(
            velocity,
            Vec3.ZERO,
            desired,
            c.turnDegreesPerSecond * authority(speed),
            maneuver
        )
        val turned = motor.steerScaled(velocity, steeredDesired, overspeed, metresPerBlock)
        val angle = acos(velocity.normalize().dot(turned.normalize()).coerceIn(-1.0, 1.0))
        return turned.scale(exp(-configuration.turnEnergyLoss * angle))
    }

    fun toTag(): CompoundTag {
        return CompoundTag().apply {
            putInt("Version", 1)
            put("GuidedMotor", motor.toTag())
            putInt("EjectionElapsed", ejectionElapsed)
            putInt("EjectionTicks", configuration.ejectionTicks)
            putDouble("DragPerSecond", configuration.dragPerSecond)
            putDouble("LiftToDragRatio", configuration.liftToDragRatio)
            putDouble("LiftFullAuthoritySpeedMetresPerSecond", configuration.liftFullAuthoritySpeedMetresPerSecond)
            putDouble("TurnEnergyLoss", configuration.turnEnergyLoss)
        }
    }

    companion object {
        @JvmField
        val ID = ResourceLocation("superbwarfare", "physical_tv_guidance_v1")
        const val SAVE_KEY = "SbwPhysicalTvFlight"
        const val BLOCKS_PER_METRE = 0.3265188842196688
        const val GRAVITY_PER_TICK = 0.008005141039832037

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite() && v.lengthSqr().isFinite()
        }

        @JvmStatic
        fun start(configuration: Configuration, sampledAxis: Vec3): TvPhysicalRocketFlight {
            return TvPhysicalRocketFlight(configuration, GuidedPhysicalRocketFlight.start(configuration.guided, sampledAxis), 0)
        }

        @JvmStatic
        fun fromProfile(profile: ResolvedProjectileProfile?): Configuration? {
            val raw = profile?.extension(ID) ?: return null
            require(raw.isJsonObject && profile.guidedPropulsion == null)
            val j = raw.asJsonObject
            val expectedKeys = setOf(
                "Version",
                "MaximumTurnRateDegreesPerSecond",
                "EjectionTicks",
                "DragPerSecond",
                "LiftToDragRatio",
                "LiftFullAuthoritySpeedMetresPerSecond",
                "TurnEnergyLoss"
            )
            require(j.keySet() == expectedKeys)
            require(j.entrySet().all { it.value.isJsonPrimitive && it.value.asJsonPrimitive.isNumber })
            require(j.get("Version").asDouble == 1.0 && j.get("EjectionTicks").asDouble == j.get("EjectionTicks").asInt.toDouble())
            val targetMode = profile.extension(ResourceLocation("superbwarfare", "guided_target_v1"))
                ?.asJsonObject
                ?.get("Mode")
                ?.asString
            require(targetMode == "TV")
            val flight = PhysicalRocketFlight.parseConfiguration(requireNotNull(profile.extension(PhysicalRocketFlight.ID)).asJsonObject)
            val maneuver = requireNotNull(GuidedManeuverPolicy.from(profile))
            return Configuration(
                GuidedPhysicalRocketFlight.Configuration(flight, j.get("MaximumTurnRateDegreesPerSecond").asDouble, maneuver),
                j.get("EjectionTicks").asInt,
                j.get("DragPerSecond").asDouble,
                j.get("LiftToDragRatio").asDouble,
                j.get("LiftFullAuthoritySpeedMetresPerSecond").asDouble,
                j.get("TurnEnergyLoss").asDouble
            )
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): TvPhysicalRocketFlight {
            val intKeys = listOf("Version", "EjectionTicks", "EjectionElapsed")
            val doubleKeys = listOf("DragPerSecond", "LiftToDragRatio", "LiftFullAuthoritySpeedMetresPerSecond", "TurnEnergyLoss")
            require(intKeys.all { tag.contains(it, Tag.TAG_INT.toInt()) })
            require(doubleKeys.all { tag.contains(it, Tag.TAG_DOUBLE.toInt()) })
            require(tag.contains("GuidedMotor", Tag.TAG_COMPOUND.toInt()))
            require(tag.getInt("Version") == 1)

            val motor = GuidedPhysicalRocketFlight.fromTag(tag.getCompound("GuidedMotor"))
            val config = Configuration(
                motor.configuration,
                tag.getInt("EjectionTicks"),
                tag.getDouble("DragPerSecond"),
                tag.getDouble("LiftToDragRatio"),
                tag.getDouble("LiftFullAuthoritySpeedMetresPerSecond"),
                tag.getDouble("TurnEnergyLoss")
            )
            val elapsed = tag.getInt("EjectionElapsed")
            require(elapsed in 0..config.ejectionTicks)
            require(elapsed == config.ejectionTicks || motor.completedTicks == 0)
            return TvPhysicalRocketFlight(config, motor, elapsed)
        }

        @JvmStatic
        fun writeSpawn(state: TvPhysicalRocketFlight?, buffer: FriendlyByteBuf) {
            buffer.writeBoolean(state != null)
            if (state != null) {
                buffer.writeNbt(state.toTag())
            }
        }

        @JvmStatic
        fun readSpawn(buffer: FriendlyByteBuf): TvPhysicalRocketFlight? {
            if (!buffer.readBoolean()) return null
            val tag = requireNotNull(buffer.readNbt(NbtAccounter(32768L)))
            return fromTag(tag)
        }
    }

    data class Configuration(
        val guided: GuidedPhysicalRocketFlight.Configuration,
        val ejectionTicks: Int,
        val dragPerSecond: Double,
        val liftToDragRatio: Double,
        val liftFullAuthoritySpeedMetresPerSecond: Double,
        val turnEnergyLoss: Double
    ) {
        init {
            require(ejectionTicks in 0..200)
            require(dragPerSecond.isFinite() && dragPerSecond in 0.0..2.0)
            require(liftToDragRatio.isFinite() && liftToDragRatio in 0.1..30.0)
            require(liftFullAuthoritySpeedMetresPerSecond.isFinite() && liftFullAuthoritySpeedMetresPerSecond in 1.0..1000.0)
            require(turnEnergyLoss.isFinite() && turnEnergyLoss in 0.0..10.0)
            val propellant = guided.flight.motor.stages.sumOf { it.massStartKg - it.massEndKg }
            require(propellant > 0.0) { "TV motor requires finite propellant mass" }
        }
    }
}
