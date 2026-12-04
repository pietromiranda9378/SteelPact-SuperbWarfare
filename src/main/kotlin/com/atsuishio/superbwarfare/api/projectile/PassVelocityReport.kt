package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.Locale
import kotlin.math.acos
import kotlin.math.max

object PassVelocityReport {
    private const val EVERY_NS: Long = 10_000_000_000L
    private const val TOLERANCE: Double = 1.0E-9
    private val counts = LinkedHashMap<String, Int>()
    private val worst = LinkedHashMap<String, String>()
    private var lastReport: Long = Long.MIN_VALUE

    @JvmStatic
    var mismatches: Long = 0L
        private set

    @JvmStatic
    fun check(round: Entity, result: HitResult, before: Vec3, modeledFactor: Double, after: Vec3) {
        val expected = before.scale(modeledFactor)
        val scale = max(before.length(), 1.0E-12)
        if (after.subtract(expected).length() / scale <= TOLERANCE) {
            return
        }
        mismatches++
        val target = when (result) {
            is EntityHitResult -> EntityType.getKey(result.entity.type).toString()
            is BlockHitResult -> "block ${BuiltInRegistries.BLOCK.getKey(round.level().getBlockState(result.blockPos).block)}"
            else -> result.type.name
        }
        val key = "${EntityType.getKey(round.type)} on $target"
        counts.merge(key, 1) { a, b -> a + b }
        val ratio = after.length() / scale
        val turned = if (after.length() > 0.0 && before.length() > 0.0) {
            Math.toDegrees(acos((after.dot(before) / (after.length() * before.length())).coerceIn(-1.0, 1.0)))
        } else {
            0.0
        }
        worst[key] = "modeled factor ${java.lang.String.format(Locale.ROOT, "%.4f", modeledFactor)}, actual speed ratio ${java.lang.String.format(Locale.ROOT, "%.4f", ratio)}, turned ${java.lang.String.format(Locale.ROOT, "%.2f", turned)} deg"
    }

    @JvmStatic
    fun flush(nowNs: Long, force: Boolean) {
        if (counts.isEmpty()) return
        if (force || lastReport == Long.MIN_VALUE || nowNs - lastReport >= EVERY_NS) {
            lastReport = nowNs
            val total = counts.values.sum()
            val summary = counts.entries.joinToString("; ") { "${it.value} x ${it.key} (${worst[it.key]})" }
            Mod.LOGGER.error(
                "[SBW PROJECTILE] {} contact(s) changed a client-flown round's velocity in a way its clients and the contact lookahead do not model: {}",
                total,
                summary
            )
            counts.clear()
            worst.clear()
        }
    }
}
