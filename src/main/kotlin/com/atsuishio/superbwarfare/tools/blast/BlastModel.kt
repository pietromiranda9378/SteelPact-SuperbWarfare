package com.atsuishio.superbwarfare.tools.blast

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class BlastZone {
    FIREBALL,
    SEVERE,
    MODERATE,
    OUTSIDE,
}

data class BlastRadii(
    val fireball: Double,
    val severe: Double,
    val moderate: Double,
)

data class BlastCylinder(
    val ox: Double,
    val oy: Double,
    val oz: Double,
    val dx: Double,
    val dy: Double,
    val dz: Double,
    val radius: Double,
    val length: Double,
) {
    val volume: Double
        get() = PI * radius * radius * length

    val reach: Double
        get() = sqrt(length * length + radius * radius)

    init {
        require(listOf(ox, oy, oz, dx, dy, dz, radius, length).all { it.isFinite() })
        require(radius > 0.0 && length > 0.0)
        require(abs(dx * dx + dy * dy + dz * dz - 1.0) < 1e-6) {
            "Cylinder axis must be a unit vector"
        }
    }

    fun axial(x: Double, y: Double, z: Double): Double =
        (x - ox) * dx + (y - oy) * dy + (z - oz) * dz

    fun contains(x: Double, y: Double, z: Double): Boolean {
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return false
        val t = axial(x, y, z)
        if (t < 0.0 || t > length) return false
        val px = x - ox - dx * t
        val py = y - oy - dy * t
        val pz = z - oz - dz * t
        return px * px + py * py + pz * pz <= radius * radius
    }

    fun axisDistanceToBox(
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
    ): Double {
        var lo = 0.0
        var hi = length
        repeat(60) {
            val third = (hi - lo) / 3.0
            val m1 = lo + third
            val m2 = hi - third
            if (pointBoxDistance(m1, minX, minY, minZ, maxX, maxY, maxZ) <=
                pointBoxDistance(m2, minX, minY, minZ, maxX, maxY, maxZ)
            ) {
                hi = m2
            } else {
                lo = m1
            }
        }
        return pointBoxDistance((lo + hi) * 0.5, minX, minY, minZ, maxX, maxY, maxZ)
    }

    fun intersectsBox(
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
    ): Boolean {
        if (!listOf(minX, minY, minZ, maxX, maxY, maxZ).all { it.isFinite() }) return false
        val cx = (minX + maxX) * 0.5
        val cy = (minY + maxY) * 0.5
        val cz = (minZ + maxZ) * 0.5
        val centerAxial = axial(cx, cy, cz)
        val halfSpan = abs(dx) * (maxX - minX) * 0.5 +
            abs(dy) * (maxY - minY) * 0.5 +
            abs(dz) * (maxZ - minZ) * 0.5
        if (centerAxial + halfSpan < 0.0 || centerAxial - halfSpan > length) return false
        return axisDistanceToBox(minX, minY, minZ, maxX, maxY, maxZ) <= radius
    }

    fun bounds(): DoubleArray {
        val ex = radius * sqrt(max(0.0, 1.0 - dx * dx))
        val ey = radius * sqrt(max(0.0, 1.0 - dy * dy))
        val ez = radius * sqrt(max(0.0, 1.0 - dz * dz))
        val endX = ox + dx * length
        val endY = oy + dy * length
        val endZ = oz + dz * length
        return doubleArrayOf(
            min(ox, endX) - ex,
            min(oy, endY) - ey,
            min(oz, endZ) - ez,
            max(ox, endX) + ex,
            max(oy, endY) + ey,
            max(oz, endZ) + ez,
        )
    }

    private fun pointBoxDistance(
        t: Double,
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
    ): Double {
        val x = ox + dx * t
        val y = oy + dy * t
        val z = oz + dz * t
        val cx = x.coerceIn(minX, maxX) - x
        val cy = y.coerceIn(minY, maxY) - y
        val cz = z.coerceIn(minZ, maxZ) - z
        return sqrt(cx * cx + cy * cy + cz * cz)
    }
}

data class BlastParameters(
    val fireballK: Double = 0.5,
    val severeK: Double = 1.8,
    val moderateK: Double = 3.5,
    val vehicleRadiusFactor: Double = 1.4,
    val vehicleDamagePerKg: Double = 3.0,
    val vehicleMinKg: Double = 25.0,
    val shockwaveMinKg: Double = 1000.0,
    val infantryCentreDamage: Double = 40.0,
    val exposureFloor: Double = 0.1,
    val softVehicleCentreDamage: Double = 40.0,
    val penetratorRadiusFactor: Double = 0.5,
    val blockForcePerCbrtKg: Double = 8.0,
    val groundKillRadiusFactor: Double = 0.6,
) {
    init {
        require(
            listOf(fireballK, severeK, moderateK, vehicleRadiusFactor, penetratorRadiusFactor)
                .all { it.isFinite() && it > 0.0 },
        ) {
            "Blast radius factors must be finite and positive"
        }
        require(fireballK <= severeK && severeK <= moderateK) {
            "Blast radii must be ordered fireball <= severe <= moderate"
        }
        require(
            listOf(
                vehicleDamagePerKg,
                vehicleMinKg,
                shockwaveMinKg,
                infantryCentreDamage,
                softVehicleCentreDamage,
                blockForcePerCbrtKg,
            ).all { it.isFinite() && it >= 0.0 },
        ) {
            "Blast damage parameters must be finite and non-negative"
        }
        require(exposureFloor.isFinite() && exposureFloor in 0.0..1.0) {
            "Exposure floor must be within 0..1"
        }
    }

    companion object {
        @JvmField
        val DEFAULT = BlastParameters()
    }
}

object BlastModel {
    private val PRESENTATION_TIER_LIMITS = doubleArrayOf(2.0, 4.0, 7.0, 10.0, 20.0)
    private const val SHOCKWAVE_PARTICLES_PER_SQUARE_METRE = 0.5
    private const val SHOCKWAVE_MIN_PARTICLES = 64
    private val GOLDEN_ANGLE = PI * (3.0 - sqrt(5.0))
    private const val FIREBALL_MIN_PUFFS = 3
    private const val FIREBALL_MAX_PUFFS = 48
    private const val FIREBALL_PUFFS_PER_METRE = 5.0
    const val FIREBALL_SPRITE_EDGE = 0.8
    private const val FIREBALL_MIN_TICKS = 10
    private const val FIREBALL_MAX_TICKS = 32
    private const val FIREBALL_GROWTH_FRACTION = 0.2
    private const val FIREBALL_GLOW_FRACTION = 0.72
    private const val FIREBALL_MIN_AUDIENCE = 96.0
    private const val FIREBALL_MAX_AUDIENCE = 512.0

    private val FIREBALL_COLOR_KEYS = arrayOf(
        doubleArrayOf(0.0, 1.0, 0.98, 0.88, 1.0),
        doubleArrayOf(0.12, 1.0, 0.84, 0.42, 1.0),
        doubleArrayOf(0.35, 1.0, 0.52, 0.12, 0.95),
        doubleArrayOf(0.6, 0.82, 0.26, 0.06, 0.85),
        doubleArrayOf(0.8, 0.34, 0.14, 0.08, 0.55),
        doubleArrayOf(1.0, 0.15, 0.12, 0.11, 0.0),
    )

    @JvmField
    val RADIUS_BOOST_TIERS: List<Pair<Double, Double>> = listOf(
        500.0 to 2.0,
        100.0 to 1.5,
        20.0 to 1.25,
    )

    @JvmStatic
    fun valid(kg: Double): Boolean = kg.isFinite() && kg > 0.0

    @JvmStatic
    fun radiusBoost(kg: Double): Double {
        if (!valid(kg)) return 1.0
        for ((minKg, factor) in RADIUS_BOOST_TIERS) {
            if (kg >= minKg) return factor
        }
        return 1.0
    }

    @JvmStatic
    fun baseRadius(k: Double, kg: Double): Double =
        if (valid(kg) && k.isFinite() && k > 0.0) k * cbrt(kg) else 0.0

    @JvmStatic
    fun radius(k: Double, kg: Double): Double = baseRadius(k, kg) * radiusBoost(kg)

    @JvmStatic
    fun chargeForRadius(radius: Double, k: Double): Double {
        if (radius <= 0.0 || !radius.isFinite() || k <= 0.0) return 0.0
        val s = radius / k
        var upper = Double.POSITIVE_INFINITY
        for ((minKg, factor) in RADIUS_BOOST_TIERS) {
            val base = s / factor
            val kg = base * base * base
            if (kg >= minKg * 0.999999999 && kg < upper * 1.000000001) {
                return kg
            }
            upper = minKg
        }
        return s * s * s
    }

    @JvmStatic
    fun radii(kg: Double, parameters: BlastParameters = BlastParameters.DEFAULT): BlastRadii =
        BlastRadii(
            radius(parameters.fireballK, kg),
            radius(parameters.severeK, kg),
            radius(parameters.moderateK, kg),
        )

    @JvmStatic
    fun classify(distance: Double, radii: BlastRadii): BlastZone {
        if (!distance.isFinite() || distance < 0.0) return BlastZone.OUTSIDE
        return when {
            distance <= radii.fireball -> BlastZone.FIREBALL
            distance <= radii.severe -> BlastZone.SEVERE
            distance <= radii.moderate -> BlastZone.MODERATE
            else -> BlastZone.OUTSIDE
        }
    }

    @JvmStatic
    fun severeFalloff(distance: Double, radii: BlastRadii): Double {
        if (!distance.isFinite() || distance < 0.0 || radii.severe <= 0.0) return 0.0
        if (distance <= radii.fireball) return 1.0
        if (distance >= radii.severe) return 0.0
        val span = radii.severe - radii.fireball
        if (span <= 0.0) return 0.0
        val p = 1.0 - (distance - radii.fireball) / span
        return (p * p + p) * 0.5
    }

    @JvmStatic
    fun exposure(seenFraction: Double, floor: Double): Double = max(
        if (seenFraction.isFinite()) seenFraction.coerceIn(0.0, 1.0) else 0.0,
        if (floor.isFinite()) floor.coerceIn(0.0, 1.0) else 0.0,
    )

    @JvmStatic
    fun infantryDamage(
        distance: Double,
        seenFraction: Double,
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = parameters.infantryCentreDamage *
        severeFalloff(distance, radii) *
        exposure(seenFraction, parameters.exposureFloor)

    @JvmStatic
    fun infantryPeakScale(kg: Double): Double =
        if (!valid(kg)) 1.0 else cbrt(kg / 0.25).coerceIn(0.25, 10.0)

    @JvmStatic
    fun infantryDamageFor(
        kg: Double,
        distance: Double,
        seenFraction: Double,
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = infantryPeakScale(kg) * infantryDamage(distance, seenFraction, radii, parameters)

    @JvmStatic
    fun classBlastDamage(
        kg: Double,
        distance: Double,
        radii: BlastRadii,
        multiplier: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = if (valid(kg) && multiplier > 0.0) {
        parameters.vehicleDamagePerKg * kg * severeFalloff(distance, radii) * multiplier
    } else {
        0.0
    }

    @JvmStatic
    fun groundBlastDamage(
        kg: Double,
        distance: Double,
        radii: BlastRadii,
        multiplier: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double {
        if (!valid(kg) || multiplier <= 0.0 || !distance.isFinite() || distance < 0.0 || distance >= radii.severe) {
            return 0.0
        }
        val kill = parameters.groundKillRadiusFactor * radii.fireball
        val factor = if (distance <= kill) {
            1.0
        } else {
            val ratio = kill / distance
            ratio * ratio * ratio
        }
        return parameters.vehicleDamagePerKg * kg * factor * multiplier
    }

    @JvmStatic
    fun softVehicleDamage(
        distance: Double,
        seenFraction: Double,
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = parameters.softVehicleCentreDamage *
        severeFalloff(distance, radii) *
        exposure(seenFraction, parameters.exposureFloor)

    @JvmStatic
    fun vehicleTrueDamageRadius(
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = parameters.vehicleRadiusFactor * radii.fireball

    @JvmStatic
    fun damagesVehicles(
        kg: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Boolean = valid(kg) && kg >= parameters.vehicleMinKg

    @JvmStatic
    fun vehicleTrueDamage(
        kg: Double,
        distance: Double,
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double {
        if (!damagesVehicles(kg, parameters) || !distance.isFinite() || distance < 0.0) return 0.0
        return if (distance <= vehicleTrueDamageRadius(radii, parameters)) {
            parameters.vehicleDamagePerKg * kg
        } else {
            0.0
        }
    }

    @JvmStatic
    fun vehicleTrueDamageInCylinder(
        kg: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = if (damagesVehicles(kg, parameters)) parameters.vehicleDamagePerKg * kg else 0.0

    @JvmStatic
    fun producesShockwave(
        kg: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Boolean = valid(kg) && kg >= parameters.shockwaveMinKg

    @JvmStatic
    fun sphereVolume(radius: Double): Double = (PI * 4.0 / 3.0) * radius * radius * radius

    @JvmStatic
    fun penetratorCylinder(
        ox: Double,
        oy: Double,
        oz: Double,
        dirX: Double,
        dirY: Double,
        dirZ: Double,
        fireballRadius: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): BlastCylinder? {
        val lengthSquared = dirX * dirX + dirY * dirY + dirZ * dirZ
        if (!lengthSquared.isFinite() || lengthSquared < 1e-12 || !fireballRadius.isFinite() || fireballRadius <= 0.0) {
            return null
        }
        if (!ox.isFinite() || !oy.isFinite() || !oz.isFinite()) return null
        val inverse = 1.0 / sqrt(lengthSquared)
        val radius = parameters.penetratorRadiusFactor * fireballRadius
        val length = sphereVolume(fireballRadius) / (PI * radius * radius)
        return BlastCylinder(
            ox,
            oy,
            oz,
            dirX * inverse,
            dirY * inverse,
            dirZ * inverse,
            radius,
            length,
        )
    }

    @JvmStatic
    fun blockForce(
        kg: Double,
        distance: Double,
        fireballRadius: Double,
        randomUnit: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double {
        if (!valid(kg) || !distance.isFinite() || distance < 0.0 || fireballRadius <= 0.0 || distance > fireballRadius) {
            return 0.0
        }
        val clampedRandom = if (randomUnit.isFinite()) randomUnit.coerceIn(0.0, 1.0) else 0.5
        val jitter = 0.85 + 0.3 * clampedRandom
        val ratio = distance / fireballRadius
        return parameters.blockForcePerCbrtKg * cbrt(kg) * jitter * (1.0 - ratio * ratio)
    }

    @JvmStatic
    fun cylinderBlockForce(
        kg: Double,
        parameters: BlastParameters = BlastParameters.DEFAULT,
    ): Double = if (valid(kg)) parameters.blockForcePerCbrtKg * cbrt(kg) else 0.0

    @JvmStatic
    fun queryRadius(
        radii: BlastRadii,
        parameters: BlastParameters = BlastParameters.DEFAULT,
        cylinder: BlastCylinder? = null,
    ): Double = max(
        max(radii.severe, vehicleTrueDamageRadius(radii, parameters)),
        cylinder?.reach ?: 0.0,
    )

    @JvmStatic
    fun presentationTier(radius: Double): Int {
        if (!radius.isFinite() || radius <= 0.0) return 0
        var tier = 0
        for (limit in PRESENTATION_TIER_LIMITS) {
            if (radius >= limit) tier++
        }
        return tier
    }

    @JvmStatic
    fun presentationRadius(authoredRadius: Double, radii: BlastRadii): Double {
        val authored = if (authoredRadius.isFinite() && authoredRadius > 0.0) authoredRadius else 0.0
        return max(authored, radii.severe)
    }

    @JvmStatic
    fun shockwaveParticleCount(moderateRadius: Double, budget: Int): Int {
        if (budget <= 0 || !moderateRadius.isFinite() || moderateRadius <= 0.0) return 0
        return ceil(2.0 * PI * moderateRadius * moderateRadius * SHOCKWAVE_PARTICLES_PER_SQUARE_METRE)
            .coerceIn(min(SHOCKWAVE_MIN_PARTICLES, budget).toDouble(), budget.toDouble())
            .toInt()
    }

    @JvmStatic
    fun shockwaveRadiusAt(progress: Double, from: Double, to: Double): Double {
        val t = if (progress.isFinite()) progress.coerceIn(0.0, 1.0) else 1.0
        val inv = 1.0 - t
        return from + (to - from) * (1.0 - inv * inv)
    }

    @JvmStatic
    fun fireballPuffCount(radius: Double, budget: Int): Int {
        if (budget <= 0 || !radius.isFinite() || radius <= 0.0) return 0
        val raw = ceil(FIREBALL_MIN_PUFFS + FIREBALL_PUFFS_PER_METRE * radius)
            .coerceAtMost(FIREBALL_MAX_PUFFS.toDouble())
            .toInt()
        return min(raw, budget)
    }

    @JvmStatic
    fun fireballPuffHalfSize(radius: Double, count: Int): Double {
        if (!radius.isFinite() || radius <= 0.0 || count <= 0) return 0.0
        return radius * if (count <= 4) 0.62 else 0.5
    }

    @JvmStatic
    fun fireballPuffReach(radius: Double, halfSize: Double): Double =
        max(0.0, radius - FIREBALL_SPRITE_EDGE * halfSize)

    @JvmStatic
    fun fireballLifetimeTicks(radius: Double): Int {
        if (!radius.isFinite() || radius <= 0.0) return FIREBALL_MIN_TICKS
        return (9.0 + 6.0 * sqrt(radius)).toInt().coerceIn(FIREBALL_MIN_TICKS, FIREBALL_MAX_TICKS)
    }

    @JvmStatic
    fun fireballExpansionAt(progress: Double): Double {
        val t = if (progress.isFinite()) (progress / FIREBALL_GROWTH_FRACTION).coerceIn(0.0, 1.0) else 1.0
        val inverse = 1.0 - t
        return 1.0 - inverse * inverse * inverse
    }

    @JvmStatic
    fun fireballColorAt(progress: Double, out: FloatArray) {
        require(out.size >= 4)
        val p = if (progress.isFinite()) progress.coerceIn(0.0, 1.0) else 1.0
        var index = 0
        while (index < FIREBALL_COLOR_KEYS.size - 2 && p > FIREBALL_COLOR_KEYS[index + 1][0]) {
            index++
        }
        val a = FIREBALL_COLOR_KEYS[index]
        val b = FIREBALL_COLOR_KEYS[index + 1]
        val span = b[0] - a[0]
        val f = if (span <= 0.0) 1.0 else ((p - a[0]) / span).coerceIn(0.0, 1.0)
        for (channel in 0 until 4) {
            out[channel] = (a[channel + 1] + (b[channel + 1] - a[channel + 1]) * f).toFloat()
        }
    }

    @JvmStatic
    fun fireballGlowing(progress: Double): Boolean =
        progress.isFinite() && progress < FIREBALL_GLOW_FRACTION

    @JvmStatic
    fun fireballPuffOffset(u1: Double, u2: Double, u3: Double, upperOnly: Boolean, out: DoubleArray) {
        require(out.size >= 3)
        val z = 2.0 * u1.coerceIn(0.0, 1.0) - 1.0
        val angle = 2.0 * PI * u2.coerceIn(0.0, 1.0)
        val horizontal = sqrt(max(0.0, 1.0 - z * z))
        val distance = cbrt(u3.coerceIn(0.0, 1.0))
        val y = horizontal * sin(angle) * distance
        out[0] = horizontal * cos(angle) * distance
        out[1] = if (upperOnly) abs(y) else y
        out[2] = z * distance
    }

    @JvmStatic
    fun fireballAudienceRange(radius: Double): Double =
        if (!radius.isFinite() || radius <= 0.0) {
            FIREBALL_MIN_AUDIENCE
        } else {
            (FIREBALL_MIN_AUDIENCE + 48.0 * radius).coerceAtMost(FIREBALL_MAX_AUDIENCE)
        }

    @JvmStatic
    fun hemisphereDirection(index: Int, count: Int, phase: Double, out: DoubleArray) {
        require(count > 0 && index in 0 until count && out.size >= 3)
        val y = (index + 0.5) / count
        val horizontal = sqrt(max(0.0, 1.0 - y * y))
        val angle = phase + GOLDEN_ANGLE * index
        out[0] = horizontal * cos(angle)
        out[1] = y
        out[2] = horizontal * sin(angle)
    }
}
