package com.atsuishio.superbwarfare.diagnostics

import java.util.Random
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal object TestAircraftPlacement {
    const val MIN_DISTANCE: Int = 0
    const val MAX_DISTANCE: Int = 1000
    const val MIN_AMOUNT: Int = 1
    const val MAX_AMOUNT: Int = 5
    const val LIFETIME_TICKS: Long = 6000L
    const val MAX_LIVE: Int = 20
    const val STAGGER: Double = 15.0
    const val FIGHTER_LIFT: Double = 70.0
    const val BOMBER_LIFT: Double = 100.0
    const val TOP_MARGIN: Double = 30.0
    const val MIN_CLEARANCE: Double = 30.0

    fun validDistance(distance: Int): Boolean = distance in MIN_DISTANCE..MAX_DISTANCE

    fun validAmount(amount: Int): Boolean = amount in MIN_AMOUNT..MAX_AMOUNT

    fun bearings(amount: Int, random: Random): DoubleArray {
        require(validAmount(amount))
        val spacing = 360.0 / amount
        val start = random.nextDouble() * 360.0
        return DoubleArray(amount) { index ->
            TestAircraftPilotLogic.wrap(start + index * spacing + (random.nextDouble() - 0.5) * 0.4 * spacing)
        }
    }

    fun offset(distance: Double, bearing: Double): Pair<Double, Double> {
        val radians = Math.toRadians(bearing)
        return -sin(radians) * distance to cos(radians) * distance
    }

    fun altitude(
        anchorY: Double,
        terrainY: Double,
        bomber: Boolean,
        index: Int,
        amount: Int,
        maxBuildHeight: Int
    ): Double? {
        require(validAmount(amount) && index in 0 until amount)
        val wanted = max(anchorY, terrainY) + if (bomber) BOMBER_LIFT else FIGHTER_LIFT
        val base = min(wanted, maxBuildHeight - TOP_MARGIN - STAGGER * (amount - 1))
        val y = base + STAGGER * index
        return if (y >= terrainY + MIN_CLEARANCE) y else null
    }

    fun heading(bearing: Double, distance: Int, direction: Int): Double {
        return if (distance == 0) {
            TestAircraftPilotLogic.wrap(bearing)
        } else {
            TestAircraftPilotLogic.wrap(bearing + 90.0 * direction)
        }
    }

    fun orbitRadius(distance: Int): Double = max(150.0, min(distance.toDouble(), 600.0))

    fun leashRadius(distance: Int): Double = distance + 600.0

    fun expired(spawnTick: Long, now: Long): Boolean = now - spawnTick >= LIFETIME_TICKS

    fun <T> picks(candidates: List<T>, amount: Int, random: Random): List<T> {
        require(candidates.isNotEmpty() && amount >= 0)
        val out = ArrayList<T>(amount)
        var round: List<T> = emptyList()
        while (out.size < amount) {
            if (round.isEmpty()) {
                round = candidates.shuffled(random)
            }
            out.add(round.first())
            round = round.drop(1)
        }
        return out
    }
}
