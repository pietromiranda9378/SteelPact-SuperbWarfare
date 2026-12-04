package com.atsuishio.superbwarfare.api.projectile

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import java.math.BigDecimal
import java.util.Collections
import kotlin.math.ln
import kotlin.math.ln1p
import kotlin.math.max
import kotlin.math.min

class PhysicalRocketMotor(stages: List<Stage>) {
    val stages: List<Stage> = Collections.unmodifiableList(ArrayList(stages))
    val burnDurationSeconds: Double

    init {
        require(this.stages.all { it.impulse(0.0, it.durationSeconds).isFinite() }) {
            "Motor impulse must be finite"
        }
        require(this.stages.size in 1..MAX_STAGES) {
            "Motor requires 1..$MAX_STAGES stages"
        }
        for ((prev, next) in this.stages.zipWithNext()) {
            require(prev.massEndKg == next.massStartKg) {
                "Adjacent motor stage masses must be continuous"
            }
        }
        burnDurationSeconds = this.stages.sumOf { it.durationSeconds }
        require(burnDurationSeconds.isFinite() && burnDurationSeconds <= MAX_BURN_SECONDS) {
            "Total motor burn exceeds $MAX_BURN_SECONDS seconds"
        }
    }

    fun deltaVelocityMetresPerSecond(elapsedSeconds: Double, deltaSeconds: Double): Double {
        require(elapsedSeconds.isFinite() && elapsedSeconds >= 0.0)
        require(deltaSeconds.isFinite() && deltaSeconds >= 0.0)
        if (deltaSeconds == 0.0 || elapsedSeconds >= burnDurationSeconds) {
            return 0.0
        }
        val end = elapsedSeconds + min(deltaSeconds, burnDurationSeconds - elapsedSeconds)
        var stageStart = 0.0
        var result = 0.0
        for (stage in stages) {
            val stageEnd = stageStart + stage.durationSeconds
            val localStart = max(elapsedSeconds, stageStart) - stageStart
            val localEnd = min(end, stageEnd) - stageStart
            if (localEnd > localStart) {
                result += stage.impulse(
                    localStart.coerceIn(0.0, stage.durationSeconds),
                    localEnd.coerceIn(0.0, stage.durationSeconds)
                )
            }
            stageStart = stageEnd
            if (stageEnd >= end) {
                break
            }
        }
        return result
    }

    fun deltaSpeedBlocksPerTick(completedTicks: Int): Double {
        require(completedTicks >= 0)
        return deltaVelocityMetresPerSecond(completedTicks.toDouble() / TICKS_PER_SECOND, 1.0 / TICKS_PER_SECOND) / TICKS_PER_SECOND
    }

    fun toJson(): JsonObject {
        val root = JsonObject()
        root.addProperty("Version", VERSION)
        val array = JsonArray()
        for (stage in stages) {
            val s = JsonObject()
            s.addProperty("DurationSeconds", stage.durationSeconds)
            s.addProperty("ThrustNewtons", stage.thrustNewtons)
            s.addProperty("MassStartKg", stage.massStartKg)
            s.addProperty("MassEndKg", stage.massEndKg)
            array.add(s)
        }
        root.add("Stages", array)
        return root
    }

    fun toTag(): CompoundTag {
        val root = CompoundTag()
        root.putInt("Version", VERSION)
        val list = ListTag()
        for (stage in stages) {
            val s = CompoundTag()
            s.putDouble("DurationSeconds", stage.durationSeconds)
            s.putDouble("ThrustNewtons", stage.thrustNewtons)
            s.putDouble("MassStartKg", stage.massStartKg)
            s.putDouble("MassEndKg", stage.massEndKg)
            list.add(s)
        }
        root.put("Stages", list)
        return root
    }

    companion object {
        const val VERSION: Int = 1
        const val MAX_STAGES: Int = 8
        const val MAX_BURN_SECONDS: Double = 1800.0
        const val MAX_THRUST_NEWTONS: Double = 1_000_000.0
        const val MIN_MASS_KG: Double = 0.05
        const val MAX_MASS_KG: Double = 50_000.0
        const val MAX_ACCELERATION_METRES_PER_SECOND_SQUARED: Double = 5000.0
        private const val TICKS_PER_SECOND: Double = 20.0
        private val ROOT_KEYS = setOf("Version", "Stages")
        private val STAGE_KEYS = setOf("DurationSeconds", "ThrustNewtons", "MassStartKg", "MassEndKg")

        @JvmStatic
        fun fromJson(root: JsonObject): PhysicalRocketMotor {
            require(root.keySet() == ROOT_KEYS) { "Motor requires only Version and Stages" }
            val version = root.get("Version")
            require(version.isJsonPrimitive && version.asJsonPrimitive.isNumber && version.asBigDecimal.compareTo(BigDecimal.ONE) == 0) {
                "Unsupported motor version"
            }
            val array = root.get("Stages")
            require(array.isJsonArray && array.asJsonArray.size() in 1..MAX_STAGES)

            fun number(stage: JsonObject, key: String): Double {
                val n = stage.get(key)
                require(n.isJsonPrimitive && n.asJsonPrimitive.isNumber) { "$key must be an SI number" }
                return n.asDouble
            }

            val stages = array.asJsonArray.map { value ->
                require(value.isJsonObject && value.asJsonObject.keySet() == STAGE_KEYS)
                val stage = value.asJsonObject
                Stage(
                    number(stage, "DurationSeconds"),
                    number(stage, "ThrustNewtons"),
                    number(stage, "MassStartKg"),
                    number(stage, "MassEndKg")
                )
            }
            return PhysicalRocketMotor(stages)
        }

        @JvmStatic
        fun fromTag(root: CompoundTag): PhysicalRocketMotor {
            require(
                root.allKeys == ROOT_KEYS &&
                    root.contains("Version", 3) &&
                    root.getInt("Version") == VERSION &&
                    root.contains("Stages", 9)
            )
            val list = root.getList("Stages", 10)
            require(list.size in 1..MAX_STAGES)
            val stages = (0 until list.size).map { idx ->
                val stage = list.getCompound(idx)
                require(stage.allKeys == STAGE_KEYS && STAGE_KEYS.all { stage.contains(it, 6) })
                Stage(
                    stage.getDouble("DurationSeconds"),
                    stage.getDouble("ThrustNewtons"),
                    stage.getDouble("MassStartKg"),
                    stage.getDouble("MassEndKg")
                )
            }
            return PhysicalRocketMotor(stages)
        }
    }

    data class Stage(
        val durationSeconds: Double,
        val thrustNewtons: Double,
        val massStartKg: Double,
        val massEndKg: Double
    ) {
        init {
            require(durationSeconds.isFinite() && durationSeconds > 0.0 && durationSeconds <= MAX_BURN_SECONDS)
            require(thrustNewtons.isFinite() && thrustNewtons > 0.0 && thrustNewtons <= MAX_THRUST_NEWTONS)
            require(massStartKg.isFinite() && massStartKg in MIN_MASS_KG..MAX_MASS_KG)
            require(massEndKg.isFinite() && massEndKg in MIN_MASS_KG..massStartKg)
            require(thrustNewtons / massEndKg <= MAX_ACCELERATION_METRES_PER_SECOND_SQUARED) {
                "Stage peak acceleration exceeds domain limit"
            }
        }

        internal fun impulse(start: Double, end: Double): Double {
            val dt = end - start
            if (dt <= 0.0) {
                return 0.0
            }
            val flow = (massStartKg - massEndKg) / durationSeconds
            if (flow == 0.0) {
                return thrustNewtons / massStartKg * dt
            }
            val endMass = massEndKg + flow * (durationSeconds - end)
            val ratio = flow * dt / endMass
            return when {
                ratio == 0.0 -> thrustNewtons / endMass * dt
                ratio.isFinite() -> thrustNewtons * dt / endMass * (ln1p(ratio) / ratio)
                else -> thrustNewtons / flow * (ln(endMass + flow * dt) - ln(endMass))
            }
        }
    }
}
