package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import java.math.BigDecimal
import kotlin.math.abs

class GuidedPhysicalRocketFlight private constructor(
    val configuration: Configuration,
    val launchAxis: Vec3,
    bodyAxis: Vec3,
    completedTicks: Int
) {
    var bodyAxis: Vec3 = bodyAxis
        private set

    var completedTicks: Int = completedTicks
        private set

    val burning: Boolean
        get() = completedTicks / 20.0 < configuration.flight.motor.burnDurationSeconds

    fun advance(velocityAfterGravity: Vec3): Vec3 {
        return advanceScaled(velocityAfterGravity, 1.0)
    }

    internal fun advanceScaled(velocityAfterGravity: Vec3, blocksPerMetre: Double): Vec3 {
        require(finite(velocityAfterGravity) && velocityAfterGravity.lengthSqr().isFinite())
        val added = PhysicalRocketFlight.boundedAxialImpulse(
            velocityAfterGravity,
            bodyAxis,
            configuration.flight.motor.deltaSpeedBlocksPerTick(completedTicks) * blocksPerMetre,
            configuration.flight.maximumSpeedMetresPerSecond / 20.0 * blocksPerMetre
        )
        if (completedTicks < Int.MAX_VALUE) {
            completedTicks++
        }
        return velocityAfterGravity.add(bodyAxis.scale(added))
    }

    fun steer(velocity: Vec3, desired: Vec3): Vec3 {
        return steerScaled(velocity, desired, 1.0)
    }

    internal fun steerScaled(
        velocity: Vec3,
        desired: Vec3,
        loadFactorScale: Double,
        metresPerBlock: Double = 1.0
    ): Vec3 {
        require(loadFactorScale.isFinite() && loadFactorScale >= 1.0)
        require(metresPerBlock.isFinite() && metresPerBlock > 0.0)
        val base = configuration.maneuver.copy(metresPerBlock = metresPerBlock)
        val maneuver = if (loadFactorScale == 1.0) {
            base
        } else {
            base.copy(maxLoadFactorG = base.maxLoadFactorG * loadFactorScale)
        }
        val result = GuidedMissileGuidance.steerManeuver(
            velocity,
            Vec3.ZERO,
            desired,
            configuration.turnDegreesPerSecond,
            maneuver
        )
        val speed = velocity.length()
        if (speed.isFinite() && speed > 1.0E-6) {
            val bodyMotion = GuidedMissileGuidance.steerManeuver(
                bodyAxis.scale(speed),
                Vec3.ZERO,
                desired,
                configuration.turnDegreesPerSecond,
                maneuver
            )
            if (finite(bodyMotion) && bodyMotion.lengthSqr() > 1.0E-12) {
                bodyAxis = bodyMotion.normalize()
            }
        }
        return result
    }

    fun toTag(): CompoundTag {
        val tag = CompoundTag()
        tag.putInt("Version", 1)
        val motorState = CompoundTag()
        motorState.putInt("Version", 1)
        motorState.put("Configuration", configuration.flight.toTag())
        motorState.putInt("CompletedTicks", completedTicks)
        val launchList = ListTag()
        launchList.add(DoubleTag.valueOf(launchAxis.x))
        launchList.add(DoubleTag.valueOf(launchAxis.y))
        launchList.add(DoubleTag.valueOf(launchAxis.z))
        motorState.put("LaunchAxis", launchList)
        tag.put("MotorState", motorState)

        val bodyList = ListTag()
        bodyList.add(DoubleTag.valueOf(bodyAxis.x))
        bodyList.add(DoubleTag.valueOf(bodyAxis.y))
        bodyList.add(DoubleTag.valueOf(bodyAxis.z))
        tag.put("BodyAxis", bodyList)

        val steering = CompoundTag()
        steering.putDouble("MaximumTurnRateDegreesPerSecond", configuration.turnDegreesPerSecond)
        steering.putDouble("MaxLoadFactorG", configuration.maneuver.maxLoadFactorG)
        steering.putDouble("SeekerConeDegrees", configuration.maneuver.seekerConeDegrees)
        steering.putDouble("SeekerRateDegreesPerSecond", configuration.maneuver.seekerRateDegrees)
        tag.put("Steering", steering)
        return tag
    }

    companion object {
        @JvmField
        val ID: ResourceLocation = ResourceLocation("superbwarfare", "physical_laser_guidance_v1")
        const val SAVE_KEY: String = "SbwPhysicalLaserFlight"
        private val steeringKeys = setOf(
            "MaximumTurnRateDegreesPerSecond",
            "MaxLoadFactorG",
            "SeekerConeDegrees",
            "SeekerRateDegreesPerSecond"
        )

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }

        @JvmStatic
        fun fromProfile(profile: ResolvedProjectileProfile?): Configuration? {
            val motor = profile?.extension(PhysicalRocketFlight.ID)
            val steering = profile?.extension(ID)
            if (motor == null && steering == null) {
                return null
            }
            require(motor != null && motor.isJsonObject && steering != null && steering.isJsonObject)
            require(profile.guidedPropulsion == null) { "Physical and legacy guided propulsion cannot coexist" }
            val target = profile.extension(ResourceLocation("superbwarfare", "guided_target_v1"))
            require(target != null && target.isJsonObject)
            val mode = target.asJsonObject.get("Mode")
            require(mode != null && mode.isJsonPrimitive && mode.asJsonPrimitive.isString && mode.asString == "LASER")

            val j = steering.asJsonObject
            require(j.keySet() == setOf("Version", "MaximumTurnRateDegreesPerSecond"))
            val version = j.get("Version")
            require(version.isJsonPrimitive && version.asJsonPrimitive.isNumber && version.asBigDecimal.compareTo(BigDecimal.ONE) == 0)
            val rate = j.get("MaximumTurnRateDegreesPerSecond")
            require(rate.isJsonPrimitive && rate.asJsonPrimitive.isNumber)
            val maneuver = GuidedManeuverPolicy.from(profile)
                ?: throw IllegalArgumentException("Physical LASER requires a valid maneuver policy")
            return Configuration(
                PhysicalRocketFlight.parseConfiguration(motor.asJsonObject),
                rate.asDouble,
                maneuver
            )
        }

        @JvmStatic
        fun start(configuration: Configuration, sampledAxis: Vec3): GuidedPhysicalRocketFlight {
            val normalized = PhysicalRocketFlight.start(configuration.flight, sampledAxis).launchAxis
            return GuidedPhysicalRocketFlight(configuration, normalized, normalized, 0)
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): GuidedPhysicalRocketFlight {
            require(
                tag.allKeys == setOf("Version", "MotorState", "BodyAxis", "Steering") &&
                    tag.contains("Version", 3) &&
                    tag.getInt("Version") == 1 &&
                    tag.contains("MotorState", 10) &&
                    tag.contains("Steering", 10) &&
                    tag.contains("BodyAxis", 9)
            )
            val motorState = PhysicalRocketFlight.fromTag(tag.getCompound("MotorState"))
            val s = tag.getCompound("Steering")
            require(s.allKeys == steeringKeys && steeringKeys.all { s.contains(it, 6) })
            val config = Configuration(
                motorState.configuration,
                s.getDouble("MaximumTurnRateDegreesPerSecond"),
                GuidedManeuverPolicy(
                    s.getDouble("MaxLoadFactorG"),
                    s.getDouble("SeekerConeDegrees"),
                    s.getDouble("SeekerRateDegreesPerSecond")
                )
            )
            val bodyList = tag.getList("BodyAxis", 6)
            require(bodyList.size == 3)
            val body = Vec3(bodyList.getDouble(0), bodyList.getDouble(1), bodyList.getDouble(2))
            require(finite(body) && abs(body.lengthSqr() - 1.0) <= 1.0E-9)
            return GuidedPhysicalRocketFlight(config, motorState.launchAxis, body, motorState.completedTicks)
        }

        @JvmStatic
        fun writeSpawn(state: GuidedPhysicalRocketFlight?, buffer: FriendlyByteBuf) {
            buffer.writeBoolean(state != null)
            if (state != null) {
                buffer.writeNbt(state.toTag())
            }
        }

        @JvmStatic
        fun readSpawn(buffer: FriendlyByteBuf): GuidedPhysicalRocketFlight? {
            if (!buffer.readBoolean()) {
                return null
            }
            val tag = buffer.readNbt(NbtAccounter(24576L)) ?: throw IllegalArgumentException("Required value was null.")
            return fromTag(tag)
        }
    }

    data class Configuration(
        val flight: PhysicalRocketFlight.Configuration,
        val turnDegreesPerSecond: Double,
        val maneuver: GuidedManeuverPolicy
    ) {
        init {
            require(turnDegreesPerSecond.isFinite() && turnDegreesPerSecond in 0.1..180.0)
            require(maneuver.maxLoadFactorG.isFinite() && maneuver.maxLoadFactorG in 0.1..50.0)
            require(maneuver.seekerConeDegrees.isFinite() && maneuver.seekerConeDegrees in 1.0..90.0)
            require(maneuver.seekerRateDegrees.isFinite() && maneuver.seekerRateDegrees in 0.1..180.0)
            require(maneuver.bodyTurnLimitScale == 1.0) { "Physical LASER steering cannot multiply its turn limit" }
        }
    }
}
