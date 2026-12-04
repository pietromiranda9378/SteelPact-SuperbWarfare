package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.network.PayloadContext
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.serialization.kserializer.SerializedUUID
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.MinecraftUtil.sendPacketTo
import kotlinx.serialization.Serializable
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.ForgeHooks
import org.slf4j.LoggerFactory
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.*
import kotlin.random.Random

private const val MAX_MELEE_TARGETS = 16

@Serializable
data class MeleeAttackMessage(val uuidList: List<SerializedUUID>) : ServerPacketPayload() {
    override fun PayloadContext.handler() {
        val player = sender()
        if (player.isSpectator || !player.isAlive) return

        val stack = player.mainHandItem
        val item = stack.item as? GunItem ?: return
        val data = GunData.from(stack)
        if (!item.hasMeleeAttack(data)) return

        val level = player.level()
        val duration = data.get(GunProp.MELEE_DURATION).coerceAtLeast(1)
        if (!cooldownTracker.tryAttack(player.uuid, level.gameTime, duration)) {
            warnOnce(player, "cooldown (duration=${duration}t)")
            return
        }

        val maxDistance = player.entityReach + data.get(GunProp.MELEE_RANGE) + 2.0
        val maxDistanceSqr = maxDistance * maxDistance
        val halfConeDegrees = (data.get(GunProp.MELEE_ANGLE).coerceIn(1, 180) * 0.5 + 15.0).coerceAtMost(180.0)
        val minDot = cos(Math.toRadians(halfConeDegrees))
        val look = player.lookAngle.normalize()
        val eye = player.eyePosition

        var rejectedByGeometry = 0
        val entities = uuidList.asSequence()
            .distinct()
            .take(MAX_MELEE_TARGETS)
            .mapNotNull { EntityFindUtil.findEntity(level, it.toString()) }
            .filter { target ->
                if (target === player || !target.isAlive) return@filter false
                if (target.boundingBox.distanceToSqr(eye) > maxDistanceSqr) {
                    rejectedByGeometry++
                    return@filter false
                }
                val aimPoint = target.boundingBox.center
                if (!withinMeleeCone(eye, look, aimPoint, minDot)) {
                    rejectedByGeometry++
                    return@filter false
                }
                val clip = level.clip(ClipContext(eye, aimPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                if (clip.type == HitResult.Type.BLOCK && clip.location.distanceToSqr(eye) + 0.25 < aimPoint.distanceToSqr(eye)) {
                    rejectedByGeometry++
                    return@filter false
                }
                true
            }
            .toList()

        if (rejectedByGeometry > 0) {
            warnOnce(player, "rejected $rejectedByGeometry out-of-cone/occluded target(s)")
        }

        if (entities.isEmpty()) return

        attack(player, entities)
        player.swing(InteractionHand.MAIN_HAND)
    }

    fun attack(attacker: Player, targets: List<Entity>) {
        var hurtCount = 0
        targets.forEachIndexed { index, target ->
            if (!ForgeHooks.onPlayerAttackTarget(attacker, target)) return@forEachIndexed
            if (!target.isAttackable) return@forEachIndexed
            if (target.skipAttackInteraction(attacker)) return@forEachIndexed

            val damage = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * max((10.0 - index) / 10.0, 0.1)
            if (damage <= 0) return@forEachIndexed

            var knockback = attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK)
            attacker.level().playSound(
                null,
                attacker.x,
                attacker.y,
                attacker.z,
                SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                attacker.soundSource,
                1.0f,
                1.0f
            )

            val currentHealth = (target as? LivingEntity)?.health ?: 0.0F
            val canHurt = target.hurt(attacker.damageSources().playerAttack(attacker), damage.toFloat())
            if (!canHurt) {
                attacker.level().playSound(
                    null,
                    attacker.x,
                    attacker.y,
                    attacker.z,
                    SoundEvents.PLAYER_ATTACK_NODAMAGE,
                    attacker.soundSource,
                    1.0f,
                    1.0f
                )
            } else {
                hurtCount++

                val vec = attacker.deltaMovement
                if (attacker.isSprinting) {
                    knockback++
                }
                if (knockback > 0) {
                    if (target is LivingEntity) {
                        target.knockback(
                            knockback * 0.5,
                            sin(attacker.yRot * PI / 180.0),
                            -cos(attacker.yRot * PI / 180.0)
                        )
                    } else {
                        target.push(
                            -sin(attacker.yRot * PI / 180.0) * knockback / 2.0,
                            0.1,
                            cos(attacker.yRot * PI / 180.0) * knockback / 2.0
                        )
                    }

                    attacker.deltaMovement = vec.multiply(0.6, 1.0, 0.6)
                    attacker.isSprinting = false
                }

                if (target is ServerPlayer && target.hurtMarked) {
                    sendPacketTo(target, ClientboundSetEntityMotionPacket(target))
                    target.hurtMarked = false
                    target.deltaMovement = vec
                }

                if (index == 0) {
                    attacker.level().playSound(
                        null,
                        target,
                        ModSounds.MELEE_HIT.get(),
                        SoundSource.PLAYERS,
                        1f,
                        ((2 * Random.nextDouble() - 1) * 0.1f + 1.0f).toFloat()
                    )
                    attacker.crit(target)
                }

                attacker.setLastHurtMob(target)
                if (target is LivingEntity) {
                    EnchantmentHelper.doPostHurtEffects(target, attacker)
                }
                EnchantmentHelper.doPostDamageEffects(attacker, target)

                if (target is LivingEntity) {
                    attacker.awardStat(Stats.DAMAGE_DEALT, ((currentHealth - target.health) * 10.0F).roundToInt())
                }
            }

            if (hurtCount > 0) {
                attacker.sweepAttack()
            }
        }
    }

    companion object {
        private val LOGGER = LoggerFactory.getLogger(MeleeAttackMessage::class.java)
        private const val WARN_INTERVAL_NANOS = 10_000_000_000L
        private val lastWarnNanos = ConcurrentHashMap<UUID, Long>()
        internal val cooldownTracker = CooldownTracker()

        internal fun withinMeleeCone(eye: Vec3, normalizedLook: Vec3, targetCenter: Vec3, minDot: Double): Boolean {
            val delta = targetCenter.subtract(eye)
            val distSqr = delta.lengthSqr()
            if (distSqr <= 1.5625) return true
            return delta.scale(1.0 / sqrt(distSqr)).dot(normalizedLook) >= minDot
        }

        private fun warnOnce(player: ServerPlayer, reason: String) {
            val now = System.nanoTime()
            val prev = lastWarnNanos[player.uuid] ?: 0L
            if (now - prev >= WARN_INTERVAL_NANOS) {
                lastWarnNanos[player.uuid] = now
                LOGGER.warn("[SBW Security] MeleeAttackMessage from player={}: {}", player.gameProfile.name, reason)
            }
        }

        class CooldownTracker {
            private val lastSwingTick = ConcurrentHashMap<UUID, Long>()

            fun tryAttack(playerId: UUID, gameTime: Long, durationTicks: Int): Boolean {
                val minInterval = (durationTicks - 1).coerceAtLeast(1).toLong()
                val prev = lastSwingTick[playerId]
                if (prev != null && gameTime >= prev && gameTime - prev < minInterval) {
                    return false
                }
                if (lastSwingTick.size > 4096) {
                    lastSwingTick.clear()
                }
                lastSwingTick[playerId] = gameTime
                return true
            }

            fun clear() {
                lastSwingTick.clear()
            }
        }
    }
}