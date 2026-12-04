package com.atsuishio.superbwarfare.api.projectile

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import net.minecraft.world.phys.Vec3

object ContactEase {
    const val FLOAT_ALLOWANCE: Double = 0.05

    @JvmStatic
    fun allowance(
        stop: Stop,
        bullet: Boolean,
        otherPlayerPingTicks: Int?,
        targetSpeed: Double,
        velocityAtPrediction: Vec3?,
        velocityNow: Vec3?,
        ticksAhead: Int
    ): Allowance? {
        require(targetSpeed.isFinite() && targetSpeed >= 0.0) { "Target speed $targetSpeed" }
        if (!stop.fromPrediction) {
            if (stop.predictionHeld || stop.entityId < 0 || targetSpeed <= 0.0) {
                return null
            }
            return if (bullet && otherPlayerPingTicks != null && otherPlayerPingTicks >= 1) {
                Allowance(
                    Kind.LAG_COMPENSATED,
                    targetSpeed * (otherPlayerPingTicks + 2) + FLOAT_ALLOWANCE,
                    "shooter ping $otherPlayerPingTicks tick(s), target speed ${java.lang.String.format(Locale.ROOT, "%.3f", targetSpeed)} blocks/tick"
                )
            } else {
                Allowance(
                    Kind.BEFORE_PREDICTION,
                    targetSpeed * 2 + FLOAT_ALLOWANCE,
                    "target speed ${java.lang.String.format(Locale.ROOT, "%.3f", targetSpeed)} blocks/tick, step ${stop.step}"
                )
            }
        }
        if (velocityAtPrediction == null || velocityNow == null) {
            return null
        }
        require(ticksAhead >= 1) { "A prediction made $ticksAhead ticks before its step" }
        val change = velocityNow.subtract(velocityAtPrediction).length()
        if (change <= 0.0) {
            return null
        }
        return Allowance(
            Kind.COURSE_CHANGE,
            change * (ticksAhead + 1) + FLOAT_ALLOWANCE,
            "target velocity changed by ${java.lang.String.format(Locale.ROOT, "%.3f", change)} blocks/tick, prediction made $ticksAhead tick(s) ahead"
        )
    }

    class Allowance(val kind: Kind, val bound: Double, val detail: String)

    enum class Kind(val warning: String) {
        LAG_COMPENSATED("Body hits eased to the server's lag-compensated point (another player's shot, its latency rewound the target)"),
        BEFORE_PREDICTION("Body contacts reached before any server prediction for that step, eased to the server's point"),
        COURSE_CHANGE("Targets changed course after the server's prediction, rounds eased to the server's point")
    }

    class Stop(
        val fromPrediction: Boolean,
        val predictionHeld: Boolean,
        val entityId: Int,
        val step: Int
    )
}
