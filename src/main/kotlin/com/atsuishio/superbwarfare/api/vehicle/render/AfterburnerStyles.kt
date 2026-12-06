package com.atsuishio.superbwarfare.api.vehicle.render

object AfterburnerStyles {
    const val TIERS: Int = 5

    private class Base(
        val smoke: Double,
        val flicker: Double,
        val lengthNoise: Double,
        val spread: Double,
        val raggedness: Double,
        val diamonds: Int,
        val crispness: Double,
        val regularity: Double,
        val purity: Double,
        val lengthScale: Double,
        val palette: FloatArray
    )

    class Style(
        val tier: Int,
        val smoke: Double,
        val flicker: Double,
        val lengthNoise: Double,
        val spread: Double,
        val raggedness: Double,
        val diamonds: Int,
        val diamondCrispness: Double,
        val diamondRegularity: Double,
        val palette: FloatArray,
        val purity: Double,
        val bodyGain: Double,
        val lengthScale: Double
    ) {
        val brightness: Double
            get() = brightness(bodyGain, smoke, diamonds, diamondCrispness)
    }

    private val BASES: Array<Base> = arrayOf(
        Base(
            0.85,
            2.2,
            0.1,
            0.7,
            0.26,
            0,
            0.0,
            0.0,
            0.25,
            1.06,
            floatArrayOf(1.0f, 0.8f, 0.45f, 0.95f, 0.55f, 0.18f, 0.72f, 0.3f, 0.08f, 1.0f, 0.72f, 0.42f)
        ),
        Base(
            0.4,
            1.5,
            0.06,
            0.4,
            0.16,
            2,
            0.3,
            0.35,
            0.4,
            1.03,
            floatArrayOf(1.0f, 0.88f, 0.62f, 1.0f, 0.62f, 0.24f, 0.9f, 0.38f, 0.12f, 1.0f, 0.82f, 0.55f)
        ),
        Base(
            0.12,
            1.0,
            0.03,
            0.18,
            0.08,
            4,
            0.55,
            0.6,
            0.55,
            1.0,
            floatArrayOf(0.92f, 0.94f, 1.0f, 1.0f, 0.66f, 0.34f, 0.95f, 0.45f, 0.2f, 1.0f, 0.86f, 0.78f)
        ),
        Base(
            0.02,
            0.55,
            0.012,
            0.06,
            0.04,
            5,
            0.8,
            0.82,
            0.7,
            0.98,
            floatArrayOf(0.86f, 0.92f, 1.0f, 0.66f, 0.6f, 1.0f, 0.95f, 0.55f, 0.45f, 0.86f, 0.84f, 1.0f)
        ),
        Base(
            0.0,
            0.3,
            0.004,
            0.0,
            0.02,
            6,
            0.95,
            0.95,
            0.85,
            0.97,
            floatArrayOf(0.82f, 0.9f, 1.0f, 0.56f, 0.56f, 1.0f, 0.8f, 0.5f, 0.46f, 0.88f, 0.88f, 1.0f)
        )
    )

    private val TARGET: Double = brightness(1.0, 0.0, 5, 0.5)

    private fun brightness(bodyGain: Double, smoke: Double, diamonds: Int, crispness: Double): Double =
        bodyGain * (1.0 - 0.1 * smoke) + 0.04 * diamonds * (0.75 + 0.45 * crispness)

    @JvmStatic
    fun of(tier: Int, intensity: Double, throttle: Double): Style {
        val t = tier.coerceIn(0, 4)
        val b = BASES[t]
        val clampedIntensity = if (!intensity.isInfinite() && !intensity.isNaN()) intensity.coerceIn(0.0, 1.0) else 1.0
        val clampedThrottle = if (!throttle.isInfinite() && !throttle.isNaN()) throttle.coerceIn(0.0, 1.0) else 1.0
        val q = 1.0 - clampedIntensity
        val smoke = (b.smoke * (1.0 + 0.6 * q) * (0.75 + 0.25 * clampedThrottle)).coerceAtMost(1.0)
        val crisp = b.crispness * (1.0 - 0.5 * q)
        val gain = (TARGET - 0.04 * b.diamonds * (0.75 + 0.45 * crisp)) / (1.0 - 0.1 * smoke)
        return Style(
            tier = t,
            smoke = smoke,
            flicker = b.flicker * (1.0 + 0.6 * q),
            lengthNoise = b.lengthNoise * (1.0 + 0.6 * q),
            spread = b.spread,
            raggedness = b.raggedness * (1.0 + 0.8 * q),
            diamonds = b.diamonds,
            diamondCrispness = crisp,
            diamondRegularity = b.regularity,
            palette = b.palette,
            purity = b.purity,
            bodyGain = gain,
            lengthScale = b.lengthScale
        )
    }

    @JvmStatic
    fun blend(authored: FloatArray?, fallback: FloatArray, style: Style): FloatArray {
        val base = if (authored != null && authored.size >= 12) authored else fallback
        val w = style.purity.toFloat()
        return FloatArray(12) { i -> base[i] + (style.palette[i] - base[i]) * w }
    }
}
