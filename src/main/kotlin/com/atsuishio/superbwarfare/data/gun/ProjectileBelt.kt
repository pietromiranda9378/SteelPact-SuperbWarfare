package com.atsuishio.superbwarfare.data.gun

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import java.util.Collections

@Serializable
enum class ProjectileBeltTracer {
    INHERIT,
    NONE,
    SUPPRESS,
    RED,
    GREEN,
    WHITE,
    LIGHT_RED,
    BRIGHT_RED,
    DARK_RED,
    PINK,
}

@Serializable
enum class ProjectileBeltFamily {
    GENERIC,
    M242,
    TWO_A42,
    RH202,
    ZU23,
    WESTERN_127,
    WESTERN_COAX_762,
    RUSSIAN_COAX_762,
    RUSSIAN_127,
    KPVT,
    NR30,
}

@Serializable
data class ProjectileBeltRound(
    @SerialName("Shots")
    val shots: Int = 1,

    @SerialName("Ammo")
    val ammo: String? = null,

    @SerialName("Tracer")
    val tracer: ProjectileBeltTracer = ProjectileBeltTracer.INHERIT,

    @SerialName("Round")
    val roundId: String? = null,

    @SerialName("DisplayLabel")
    val displayLabel: String? = null,
)

internal class CompiledProjectileBelt private constructor(
    private val orderedShots: List<ProjectileBeltRound>
) {
    val cycleLength: Int
        get() = orderedShots.size

    fun roundAt(phase: Int): ProjectileBeltRound {
        return orderedShots[Math.floorMod(phase, cycleLength)]
    }

    companion object {
        fun compile(rounds: List<ProjectileBeltRound>, named: Boolean): CompiledProjectileBelt? {
            if (rounds.isEmpty() || rounds.size > 32) {
                return null
            }

            var length = 0L
            for (round in rounds) {
                if (round.shots !in 1..1024) {
                    return null
                }
                if (named && round.ammo == null) {
                    return null
                }
                if (round.ammo != null && !validReference(round.ammo)) {
                    return null
                }
                length += round.shots
                if (length > 4096L) {
                    return null
                }
            }

            val expanded = ArrayList<ProjectileBeltRound>(length.toInt())
            for (round in rounds) {
                val immutableRound = round.copy()
                repeat(round.shots) {
                    expanded.add(immutableRound)
                }
            }
            return CompiledProjectileBelt(Collections.unmodifiableList(expanded))
        }

        private fun validReference(value: String): Boolean {
            return value.isNotBlank() && value.length <= 256 && value.none { it.isISOControl() }
        }
    }
}

@Serializable
data class ProjectileBeltProfile(
    @SerialName("Rounds")
    val rounds: List<ProjectileBeltRound> = emptyList(),

    @SerialName("Name")
    val name: String = "",

    @SerialName("Family")
    val family: ProjectileBeltFamily = ProjectileBeltFamily.GENERIC,
) {
    @Transient
    private val compiled: CompiledProjectileBelt? = CompiledProjectileBelt.compile(rounds, isNamed())

    fun isNamed(): Boolean = name.isNotEmpty()

    fun isKpvtTyped(): Boolean = family == ProjectileBeltFamily.KPVT

    fun isValid(): Boolean = compiled != null

    fun cycleLength(): Int = compiled?.cycleLength ?: 0

    fun roundAt(phase: Int): ProjectileBeltRound? = compiled?.roundAt(phase)
}

object ProjectileBeltFeed {
    @JvmStatic
    fun roundIndex(phase: Int, slot: Int): Int = phase + slot

    @JvmStatic
    fun phaseAfterShot(phase: Int, slot: Int, barrels: Int, cycle: Int): Int {
        if (cycle <= 0) return 0
        val nextPhase = if (barrels <= 1 || Math.floorMod(slot, barrels) == barrels - 1) {
            phase.toLong() + 1L
        } else {
            phase.toLong()
        }
        return Math.floorMod(nextPhase, cycle.toLong()).toInt()
    }
}

enum class ProjectileBeltResolutionStatus {
    NONE,
    INVALID,
    READY,
}

enum class ProjectileBeltResolutionFailure {
    INVALID_PROFILE,
    INVALID_PHASE,
    EMPTY_CONSUMER_SET,
    BLANK_CONSUMER_IDENTITY,
    DUPLICATE_CONSUMER_IDENTITY,
    MISSING_COMPONENT_TARGET,
}

data class ProjectileBeltResolution(
    val status: ProjectileBeltResolutionStatus,
    val round: ProjectileBeltRound? = null,
    val projectileData: GunData? = null,
    val beltName: String? = null,
    val failure: ProjectileBeltResolutionFailure? = null,
    val barrelSlot: Int = 0,
)
