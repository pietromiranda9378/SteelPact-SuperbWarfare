package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.lang.reflect.Method
import java.util.UUID
import java.util.WeakHashMap

@EventBusSubscriber(modid = "superbwarfare")
object AircraftNativeThreats {
    private val missiles = WeakHashMap<MissileProjectile, Boolean>()

    private val report: Method? by lazy {
        runCatching {
            Class.forName("dev.ballistics.AircraftThreatHooks")
                .getMethod("guidanceReport", Entity::class.java, Entity::class.java)
        }.getOrNull()
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        tracked(event.entity)
    }

    @JvmStatic
    fun tracked(entity: Entity) {
        if (!entity.level().isClientSide && entity is MissileProjectile) {
            missiles[entity] = true
        }
    }

    @SubscribeEvent
    fun left(event: EntityLeaveLevelEvent) {
        val missile = event.entity as? MissileProjectile ?: return
        missiles.remove(missile)
        runCatching {
            report?.invoke(null, missile, null)
        }
    }

    @SubscribeEvent
    fun tick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val level = event.level as? ServerLevel ?: return
        for (missile in missiles.keys.toList()) {
            if (missile.level() === level) {
                runCatching {
                    report?.invoke(null, missile, target(missile, level))
                }
            }
        }
    }

    internal fun forEachHoming(level: ServerLevel, action: (MissileProjectile, Entity) -> Unit) {
        for (missile in missiles.keys.toList()) {
            if (missile.level() === level) {
                val target = target(missile, level)
                if (target != null) {
                    action(missile, target)
                }
            }
        }
    }

    private fun target(missile: MissileProjectile, level: ServerLevel): Entity? {
        val uuid: UUID? = when {
            missile.isRemoved || missile.lost || missile.lostTarget || missile.distracted -> null
            missile is WireGuideMissileEntity -> missile.actualGuidanceTargetUUID
            else -> runCatching { UUID.fromString(missile.targetUUID) }.getOrNull()
        }
        val entity = uuid?.let { level.getEntity(it) } ?: return null
        return entity.takeIf { it.isAlive && !it.isRemoved }
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        missiles.clear()
    }
}
