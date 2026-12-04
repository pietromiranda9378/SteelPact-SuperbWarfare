package com.atsuishio.superbwarfare.api.projectile

import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class PhysicalRocketFlight private constructor(
    val configuration: Configuration,
    val launchAxis: Vec3,
    completedTicks: Int
) {
    var completedTicks: Int = completedTicks
        private set

    fun advance(velocityAfterGravity: Vec3): Vec3 {
        require(finite(velocityAfterGravity) && velocityAfterGravity.lengthSqr().isFinite())
        val increment = boundedAxialImpulse(
            velocityAfterGravity,
            launchAxis,
            configuration.motor.deltaSpeedBlocksPerTick(completedTicks),
            configuration.maximumSpeedMetresPerSecond / 20.0
        )
        if (completedTicks < Int.MAX_VALUE) {
            completedTicks++
        }
        return velocityAfterGravity.add(launchAxis.scale(increment))
    }

    fun toTag(): CompoundTag {
        val tag = CompoundTag()
        tag.putInt("Version", 1)
        tag.put("Configuration", configuration.toTag())
        tag.putInt("CompletedTicks", completedTicks)
        val axisList = ListTag()
        axisList.add(DoubleTag.valueOf(launchAxis.x))
        axisList.add(DoubleTag.valueOf(launchAxis.y))
        axisList.add(DoubleTag.valueOf(launchAxis.z))
        tag.put("LaunchAxis", axisList)
        return tag
    }

    companion object {
        @JvmField
        val ID: ResourceLocation = ResourceLocation("superbwarfare", "physical_rocket_motor_v1")
        const val SAVE_KEY: String = "SbwPhysicalRocketFlight"
        private val CONFIG_KEYS = setOf("Motor", "MaximumSpeedMetresPerSecond")

        private fun finite(v: Vec3): Boolean {
            return v.x.isFinite() && v.y.isFinite() && v.z.isFinite()
        }

        @JvmStatic
        fun parseConfiguration(raw: JsonObject): Configuration {
            require(raw.keySet() == CONFIG_KEYS && raw.get("Motor").isJsonObject)
            val speed = raw.get("MaximumSpeedMetresPerSecond")
            require(speed.isJsonPrimitive && speed.asJsonPrimitive.isNumber)
            return Configuration(
                PhysicalRocketMotor.fromJson(raw.get("Motor").asJsonObject),
                speed.asDouble
            )
        }

        @JvmStatic
        fun relativeLaunchMotion(sampledRelativeAxis: Vec3, exitSpeedBlocksPerTick: Double): Vec3 {
            require(finite(sampledRelativeAxis) && sampledRelativeAxis.lengthSqr().isFinite() && sampledRelativeAxis.lengthSqr() > 1.0E-12)
            require(exitSpeedBlocksPerTick.isFinite() && exitSpeedBlocksPerTick >= 0.0)
            val motion = sampledRelativeAxis.scale(exitSpeedBlocksPerTick)
            require(finite(motion) && motion.lengthSqr().isFinite())
            return motion
        }

        @JvmStatic
        fun start(configuration: Configuration, sampledRelativeAxis: Vec3): PhysicalRocketFlight {
            require(finite(sampledRelativeAxis) && sampledRelativeAxis.lengthSqr().isFinite() && sampledRelativeAxis.lengthSqr() > 1.0E-12) {
                "Motor needs a finite spread-relative launch axis"
            }
            val normalized = sampledRelativeAxis.scale(1.0 / sampledRelativeAxis.length())
            return PhysicalRocketFlight(configuration, normalized, 0)
        }

        @JvmStatic
        fun writeSpawn(state: PhysicalRocketFlight?, buffer: FriendlyByteBuf) {
            buffer.writeBoolean(state != null)
            if (state != null) {
                buffer.writeNbt(state.toTag())
            }
        }

        @JvmStatic
        fun readSpawn(buffer: FriendlyByteBuf): PhysicalRocketFlight? {
            if (!buffer.readBoolean()) {
                return null
            }
            val tag = buffer.readNbt(NbtAccounter(16384L)) ?: throw IllegalArgumentException("Required value was null.")
            return fromTag(tag)
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): PhysicalRocketFlight {
            require(tag.allKeys == setOf("Version", "Configuration", "CompletedTicks", "LaunchAxis"))
            require(
                tag.contains("Version", 3) &&
                    tag.getInt("Version") == 1 &&
                    tag.contains("CompletedTicks", 3) &&
                    tag.getInt("CompletedTicks") >= 0 &&
                    tag.contains("Configuration", 10) &&
                    tag.contains("LaunchAxis", 9)
            )
            val c = tag.getCompound("Configuration")
            require(c.allKeys == CONFIG_KEYS && c.contains("Motor", 10) && c.contains("MaximumSpeedMetresPerSecond", 6))
            val config = Configuration(
                PhysicalRocketMotor.fromTag(c.getCompound("Motor")),
                c.getDouble("MaximumSpeedMetresPerSecond")
            )
            val a = tag.getList("LaunchAxis", 6)
            require(a.size == 3)
            val axis = Vec3(a.getDouble(0), a.getDouble(1), a.getDouble(2))
            require(finite(axis) && abs(axis.lengthSqr() - 1.0) <= 1.0E-9)
            return PhysicalRocketFlight(config, axis, tag.getInt("CompletedTicks"))
        }

        internal fun boundedAxialImpulse(v: Vec3, axis: Vec3, requested: Double, configuredCap: Double): Double {
            require(requested.isFinite() && requested >= 0.0 && configuredCap.isFinite() && configuredCap > 0.0)
            if (requested == 0.0) {
                return 0.0
            }
            val speedSquared = v.lengthSqr()
            val limit = max(configuredCap, sqrt(speedSquared))
            val remaining = max(0.0, limit * limit - speedSquared)
            val along = v.dot(axis)
            val root = sqrt(along * along + remaining)
            val cap = if (along >= 0.0) {
                if (root + along == 0.0) 0.0 else remaining / (root + along)
            } else {
                root - along
            }
            return min(requested, cap)
        }
    }

    data class Configuration(
        val motor: PhysicalRocketMotor,
        val maximumSpeedMetresPerSecond: Double
    ) {
        init {
            require(maximumSpeedMetresPerSecond.isFinite() && maximumSpeedMetresPerSecond in 1.0..2000.0)
        }

        fun toTag(): CompoundTag {
            val tag = CompoundTag()
            tag.put("Motor", motor.toTag())
            tag.putDouble("MaximumSpeedMetresPerSecond", maximumSpeedMetresPerSecond)
            return tag
        }
    }
}
