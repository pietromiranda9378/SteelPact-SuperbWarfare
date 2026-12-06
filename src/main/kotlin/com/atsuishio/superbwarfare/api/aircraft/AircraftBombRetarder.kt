package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtAccounter
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

class AircraftBombRetarder private constructor(
    val configuration: Configuration,
    completedTicks: Int,
) {
    var completedTicks: Int = completedTicks
        private set

    fun advance(velocityAfterGravity: Vec3): Vec3 {
        require(
            velocityAfterGravity.x.isFinite() &&
                velocityAfterGravity.y.isFinite() &&
                velocityAfterGravity.z.isFinite() &&
                velocityAfterGravity.lengthSqr().isFinite()
        )
        val startSeconds = completedTicks / 20.0
        val denominator = 1.0 +
            velocityAfterGravity.length() *
            20.0 *
            configuration.airDensityKgPerCubicMetre *
            configuration.integratedDragArea(startSeconds, startSeconds + 0.05) /
            (2.0 * configuration.massKg)
        if (completedTicks < Int.MAX_VALUE) {
            completedTicks++
        }
        return velocityAfterGravity.scale(1.0 / denominator)
    }

    fun toTag(): CompoundTag {
        val tag = CompoundTag()
        tag.put("Configuration", configuration.toTag())
        tag.putInt("CompletedTicks", completedTicks)
        return tag
    }

    companion object {
        const val SAVE_KEY: String = "BvpBombRetarderV1"

        private val DOUBLE_KEYS: Set<String> = setOf(
            "MassKg",
            "AirDensityKgPerCubicMetre",
            "StowedDragAreaSquareMetres",
            "DeployedDragAreaSquareMetres",
            "DeploymentStartSeconds",
            "DeploymentFullSeconds",
        )

        private val CONFIG_KEYS: Set<String> = DOUBLE_KEYS + "Version"

        @JvmStatic
        fun parse(raw: JsonObject): Configuration {
            require(raw.keySet() == CONFIG_KEYS)
            require(
                raw.get("Version").isJsonPrimitive &&
                    raw.get("Version").asJsonPrimitive.isNumber &&
                    raw.get("Version").asBigDecimal.intValueExact() == 1
            )
            DOUBLE_KEYS.forEach { key ->
                require(raw.get(key).isJsonPrimitive && raw.get(key).asJsonPrimitive.isNumber)
            }
            return Configuration(
                raw.get("MassKg").asDouble,
                raw.get("AirDensityKgPerCubicMetre").asDouble,
                raw.get("StowedDragAreaSquareMetres").asDouble,
                raw.get("DeployedDragAreaSquareMetres").asDouble,
                raw.get("DeploymentStartSeconds").asDouble,
                raw.get("DeploymentFullSeconds").asDouble,
            )
        }

        @JvmStatic
        fun resolveFromBomb(store: JsonObject, bomb: JsonObject): Configuration? {
            val explicit = bomb.get("Retarder")
            if (explicit != null) {
                require(
                    explicit.isJsonObject &&
                        bomb.get("Mode")?.asString == "DUMB" &&
                        bomb.get("DragMultiplier")?.asDouble == 0.0 &&
                        !bomb.has("Cluster") &&
                        !bomb.has("Penetrator")
                )
                val config = parse(explicit.asJsonObject)
                require(abs(config.massKg - store.get("MassKg").asDouble) <= 1.0E-6)
                return config
            }

            val retarded = (bomb.get("Retarded")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean == true) ||
                (store.get("Retarded")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean == true)
            val areaElement = bomb.get("RetarderDragArea") ?: store.get("RetarderDragArea")
            if (!retarded && areaElement == null) return null

            if (bomb.get("Mode")?.asString != "DUMB" || bomb.has("Cluster") || bomb.has("Penetrator")) {
                throw IllegalArgumentException("Retarded bombs must be DUMB bombs without Cluster or Penetrator")
            }

            val massKg = store.get("MassKg")?.asDouble ?: 250.0
            val deployedArea = if (areaElement != null) {
                if (!areaElement.isJsonPrimitive || !areaElement.asJsonPrimitive.isNumber) {
                    throw IllegalArgumentException("RetarderDragArea must be numeric")
                }
                areaElement.asDouble
            } else {
                (massKg * 0.018).coerceIn(2.0, 16.0)
            }
            return Configuration(massKg, 1.225, 0.05, deployedArea, 0.3, 0.7)
        }

        @JvmStatic
        fun start(configuration: Configuration): AircraftBombRetarder {
            return AircraftBombRetarder(configuration, 0)
        }

        @JvmStatic
        fun fromTag(tag: CompoundTag): AircraftBombRetarder {
            require(
                tag.allKeys == setOf("Configuration", "CompletedTicks") &&
                    tag.contains("Configuration", 10) &&
                    tag.contains("CompletedTicks", 3) &&
                    tag.getInt("CompletedTicks") >= 0
            )
            val configTag = tag.getCompound("Configuration")
            require(
                configTag.allKeys == CONFIG_KEYS &&
                    configTag.contains("Version", 3) &&
                    configTag.getInt("Version") == 1
            )
            DOUBLE_KEYS.forEach { key ->
                require(configTag.contains(key, 6))
            }
            return AircraftBombRetarder(
                Configuration(
                    configTag.getDouble("MassKg"),
                    configTag.getDouble("AirDensityKgPerCubicMetre"),
                    configTag.getDouble("StowedDragAreaSquareMetres"),
                    configTag.getDouble("DeployedDragAreaSquareMetres"),
                    configTag.getDouble("DeploymentStartSeconds"),
                    configTag.getDouble("DeploymentFullSeconds"),
                ),
                tag.getInt("CompletedTicks"),
            )
        }

        @JvmStatic
        fun writeSpawn(state: AircraftBombRetarder?, buffer: FriendlyByteBuf) {
            buffer.writeBoolean(state != null)
            if (state != null) {
                buffer.writeNbt(state.toTag())
            }
        }

        @JvmStatic
        fun readSpawn(buffer: FriendlyByteBuf): AircraftBombRetarder? {
            return if (buffer.readBoolean()) {
                val tag = requireNotNull(buffer.readNbt(NbtAccounter(16384L)))
                fromTag(tag)
            } else {
                null
            }
        }
    }

    data class Configuration(
        val massKg: Double,
        val airDensityKgPerCubicMetre: Double,
        val stowedDragAreaSquareMetres: Double,
        val deployedDragAreaSquareMetres: Double,
        val deploymentStartSeconds: Double,
        val deploymentFullSeconds: Double,
    ) {
        init {
            require(massKg.isFinite() && massKg in 0.05..50000.0)
            require(airDensityKgPerCubicMetre.isFinite() && airDensityKgPerCubicMetre in 0.01..2.0)
            require(stowedDragAreaSquareMetres.isFinite() && stowedDragAreaSquareMetres in 0.0..10.0)
            require(deployedDragAreaSquareMetres.isFinite() && deployedDragAreaSquareMetres > stowedDragAreaSquareMetres && deployedDragAreaSquareMetres <= 100.0)
            require(deploymentStartSeconds.isFinite() && deploymentStartSeconds in 0.0..30.0)
            require(deploymentFullSeconds.isFinite() && deploymentFullSeconds >= deploymentStartSeconds && deploymentFullSeconds <= 30.0)
        }

        private fun openingIntegral(time: Double): Double {
            val elapsed = (time - deploymentStartSeconds).coerceAtLeast(0.0)
            val duration = deploymentFullSeconds - deploymentStartSeconds
            return if (duration == 0.0) {
                elapsed
            } else if (elapsed <= duration) {
                elapsed * elapsed / (2.0 * duration)
            } else {
                elapsed - duration / 2.0
            }
        }

        internal fun integratedDragArea(startSeconds: Double, endSeconds: Double): Double {
            return stowedDragAreaSquareMetres * (endSeconds - startSeconds) +
                (deployedDragAreaSquareMetres - stowedDragAreaSquareMetres) *
                (openingIntegral(endSeconds) - openingIntegral(startSeconds))
        }

        fun toTag(): CompoundTag {
            val tag = CompoundTag()
            tag.putInt("Version", 1)
            tag.putDouble("MassKg", massKg)
            tag.putDouble("AirDensityKgPerCubicMetre", airDensityKgPerCubicMetre)
            tag.putDouble("StowedDragAreaSquareMetres", stowedDragAreaSquareMetres)
            tag.putDouble("DeployedDragAreaSquareMetres", deployedDragAreaSquareMetres)
            tag.putDouble("DeploymentStartSeconds", deploymentStartSeconds)
            tag.putDouble("DeploymentFullSeconds", deploymentFullSeconds)
            return tag
        }
    }
}
