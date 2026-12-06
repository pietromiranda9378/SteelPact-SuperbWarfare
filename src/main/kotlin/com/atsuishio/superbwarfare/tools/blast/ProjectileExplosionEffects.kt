package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.ExplosionDamageCalculator
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraftforge.event.ForgeEventFactory

internal object ProjectileExplosionEffects {
    fun <T> scoped(level: ServerLevel, source: Entity?, work: () -> T): T =
        if (ProjectileCollisionQueries.inScope(level) ||
            source == null ||
            (source !is Projectile && !ExternalMunitionBlasts.isExternal(source))
        ) {
            work()
        } else {
            ProjectileCollisionQueries.withLoadedColumns(level, source, work)
        }

    @JvmStatic
    fun emptyAtMissingCenter(
        level: Level,
        source: Entity?,
        damage: DamageSource?,
        calculator: ExplosionDamageCalculator?,
        x: Double,
        y: Double,
        z: Double,
        radius: Float,
    ): Explosion? = if (ProjectileCollisionQueries.allowsEffectCenter(level, x, y, z)) {
        null
    } else {
        Explosion(level, source, damage, calculator, x, y, z, radius, false, Explosion.BlockInteraction.KEEP)
    }

    fun blockState(level: Level, pos: BlockPos): BlockState? =
        if (ProjectileCollisionQueries.inScope(level)) {
            (level as ServerLevel).chunkSource.getChunkNow(pos.x shr 4, pos.z shr 4)?.getBlockState(pos)
        } else {
            level.getBlockState(pos)
        }

    @JvmStatic
    fun detonate(level: Level, explosion: Explosion, targets: MutableList<Entity>, radius: Double) {
        withLoadedTargets(level, explosion, targets) {
            ForgeEventFactory.onExplosionDetonate(level, explosion, targets, radius)
        }
    }

    inline fun withLoadedTargets(
        level: Level,
        explosion: Explosion,
        targets: MutableList<Entity>,
        notify: () -> Unit,
    ) {
        if (!ProjectileCollisionQueries.inScope(level)) {
            notify()
            return
        }
        filterLoaded(level, explosion, targets)
        notify()
        filterLoaded(level, explosion, targets)
    }

    internal fun filterLoaded(level: Level, explosion: Explosion, targets: MutableList<Entity>) {
        targets.removeIf { it.level() !== level || !ProjectileCollisionQueries.allowsInteraction(level, it.x, it.z) }
        explosion.toBlow.removeIf { !ProjectileCollisionQueries.allowsInteraction(level, it.x.toDouble(), it.z.toDouble()) }
    }
}
