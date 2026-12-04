package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.tools.blast.ProjectileExplosionEffects
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraftforge.event.ForgeEventFactory

object QuietExplosion {
    @JvmOverloads
    @JvmStatic
    fun explode(
        level: ServerLevel,
        source: Entity?,
        x: Double,
        y: Double,
        z: Double,
        radius: Float,
        interaction: Level.ExplosionInteraction,
        damageSource: DamageSource? = null,
    ): Explosion = ProjectileExplosionEffects.scoped(level, source) {
        ProjectileExplosionEffects.emptyAtMissingCenter(level, source, damageSource, null, x, y, z, radius)
            ?.let { return@scoped it }

        val explosion = Explosion(
            level,
            source,
            damageSource,
            null,
            x,
            y,
            z,
            radius,
            false,
            blockInteraction(level, source, interaction),
        )
        if (!ForgeEventFactory.onExplosionStart(level, explosion)) {
            explosion.explode()
            explosion.finalizeExplosion(false)
        }
        explosion
    }

    internal fun blockInteraction(
        level: Level,
        source: Entity?,
        interaction: Level.ExplosionInteraction,
    ): Explosion.BlockInteraction = when (interaction) {
        Level.ExplosionInteraction.NONE -> Explosion.BlockInteraction.KEEP
        Level.ExplosionInteraction.BLOCK -> decay(level, GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY)
        Level.ExplosionInteraction.MOB -> if (ForgeEventFactory.getMobGriefingEvent(level, source)) {
            decay(level, GameRules.RULE_MOB_EXPLOSION_DROP_DECAY)
        } else {
            Explosion.BlockInteraction.KEEP
        }
        Level.ExplosionInteraction.TNT -> decay(level, GameRules.RULE_TNT_EXPLOSION_DROP_DECAY)
    }

    private fun decay(level: Level, rule: GameRules.Key<GameRules.BooleanValue>): Explosion.BlockInteraction {
        return if (level.gameRules.getBoolean(rule)) {
            Explosion.BlockInteraction.DESTROY_WITH_DECAY
        } else {
            Explosion.BlockInteraction.DESTROY
        }
    }
}
