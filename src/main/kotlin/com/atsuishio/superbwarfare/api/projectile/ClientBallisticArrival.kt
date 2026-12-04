package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
object ClientBallisticArrival {
    private val pending = ArrayList<Entity>()
    private val stepping = ArrayList<Entity>()
    private var lastOutsideBundleReport: Long = Long.MIN_VALUE
    private var unreported: Int = 0

    internal fun arrived(entity: Entity) {
        pending.add(entity)
    }

    @JvmStatic
    fun bundleHandled() {
        if (pending.isEmpty()) return
        ArrivalSteps.run(
            pending,
            stepping,
            { step(it) },
            { "${EntityType.getKey(it.type)} ${it.stringUUID}" }
        )
    }

    @SubscribeEvent
    fun tickStarted(event: ClientTickEvent) {
        if (event.phase == Phase.START && pending.isNotEmpty()) {
            unreported += pending.size
            val now = System.nanoTime()
            if (lastOutsideBundleReport == Long.MIN_VALUE || now - lastOutsideBundleReport > 10_000_000_000L) {
                lastOutsideBundleReport = now
                Mod.LOGGER.error(
                    "[SBW PROJECTILE] {} ballistic round(s) arrived outside a pairing bundle (e.g. {} {}); their arrival step was not taken, so they show one tick parked at the spawn point",
                    unreported,
                    EntityType.getKey(pending[0].type),
                    pending[0].stringUUID
                )
                unreported = 0
            }
            pending.clear()
        }
    }

    private fun step(entity: Entity) {
        if (entity.isRemoved) return
        if (entity !is SmoothedBallisticProjectile || !entity.smoothsBallisticFlight()) return
        if (entity is ProjectileEntity && entity.isImpactShrapnel) return

        val level = entity.level() as? ClientLevel
            ?: throw IllegalStateException(
                "Ballistic round ${entity.uuid} read its spawn data in a non-client level ${entity.level()}"
            )
        check(level.getEntity(entity.id) == entity) {
            "Ballistic round ${entity.uuid} (id ${entity.id}) arrived without being in its client level"
        }
        level.tickNonPassenger(entity)
    }
}

internal object ArrivalSteps {
    inline fun <T> run(
        pending: MutableList<T>,
        batch: MutableList<T>,
        step: (T) -> Unit,
        name: (T) -> String
    ) {
        check(batch.isEmpty()) {
            "Arrival steps re-entered while ${batch.size} arrival(s) were being stepped"
        }
        batch.addAll(pending)
        pending.clear()
        var failure: IllegalStateException? = null
        try {
            for (item in batch) {
                try {
                    step(item)
                } catch (e: Exception) {
                    val named = IllegalStateException("[SBW PROJECTILE] Arrival step of ${name(item)} failed", e)
                    if (failure == null) {
                        failure = named
                    } else {
                        failure.addSuppressed(named)
                    }
                }
            }
        } finally {
            batch.clear()
        }
        failure?.let { throw it }
    }
}
