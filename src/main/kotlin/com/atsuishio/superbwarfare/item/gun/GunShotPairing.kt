package com.atsuishio.superbwarfare.item.gun

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun
import com.atsuishio.superbwarfare.perk.Perk
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.level.LevelEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import java.util.UUID
import java.util.WeakHashMap

@Mod.EventBusSubscriber(modid = com.atsuishio.superbwarfare.Mod.MODID)
internal object GunShotPairing {
    private val worlds = WeakHashMap<ServerLevel, LeadWindow<Stream>>()
    private val current = ThreadLocal<ScheduledRate>()
    private val heldSpin = WeakHashMap<ServerPlayer, Spin>()

    fun <T> withScheduledRate(parameters: ShootParameters, eventRpm: Int?, action: () -> T): T {
        if (eventRpm == null) return action()
        val previous = current.get()
        current.set(ScheduledRate(parameters, eventRpm))
        return try {
            action()
        } finally {
            if (previous == null) {
                current.remove()
            } else {
                current.set(previous)
            }
        }
    }

    private fun hand(parameters: ShootParameters): ServerPlayer? {
        val player = parameters.shooter as? ServerPlayer ?: return null
        return if (player === parameters.ammoSupplier && player.mainHandItem === parameters.data.stack) {
            player
        } else {
            null
        }
    }

    private fun bonus(player: ServerPlayer, data: GunData): Int {
        val spin = heldSpin[player] ?: return 0
        return if (spin.stack === data.stack && spin.mode == data.selectedFireMode.get()) {
            spin.bonus
        } else {
            0
        }
    }

    private fun rate(parameters: ShootParameters): Long {
        val scheduled = current.get()?.takeIf { it.parameters === parameters }
        if (scheduled != null) return scheduled.eventRpm.toLong()
        val data = parameters.data
        val player = hand(parameters)
        return data.get(GunProp.RPM).toLong() + (if (player == null) 0 else bonus(player, data))
    }

    fun nextHandheldBonus(previous: Int, data: GunData): Int {
        var bonus = previous
        for (type in Perk.Type.entries) {
            bonus = data.perk.getInstances(type).maxOfOrNull { instance ->
                instance.perk().getModifiedCustomRPM(bonus, data, instance)
            } ?: bonus
        }
        return if (data.stack.`is`(ModItems.DEVOTION.get())) {
            (bonus + 15).coerceAtMost(500)
        } else {
            bonus
        }
    }

    fun accepted(parameters: ShootParameters) {
        val player = hand(parameters) ?: return
        val data = parameters.data
        val next = nextHandheldBonus(bonus(player, data), data)
        if (next != 0) {
            heldSpin[player] = Spin(data.stack, data.selectedFireMode.get(), next)
        } else {
            heldSpin.remove(player)
        }
    }

    fun release(player: ServerPlayer) {
        heldSpin.remove(player)
    }

    fun checkReload(player: ServerPlayer, data: GunData) {
        if (heldSpin[player]?.stack === data.stack && (data.reload.normal() || data.reload.empty())) {
            release(player)
        }
    }

    fun groupSize(rpm: Long): Int = if (rpm <= 1800L) 1 else (rpm / 900L).toInt()

    fun groupSize(parameters: ShootParameters): Int = groupSize(rate(parameters))

    fun stream(parameters: ShootParameters): Stream {
        val data = parameters.data
        val vehicle = if (data.item is VehicleGun) parameters.ammoSupplier as? VehicleEntity else null
        val station = data.vehicleWeaponIdentity ?: parameters.frameReference?.weaponName
        val physicalGun: Any = if (vehicle != null && station != null) vehicle.uuid else data.stack
        return Stream(
            physicalGun,
            if (vehicle != null) station else null,
            parameters.shooter?.uuid,
            data.selectedFireMode.get()
        )
    }

    fun window(level: ServerLevel): LeadWindow<Stream> {
        val window = worlds.getOrPut(level) { LeadWindow() }
        window.advance(level.gameTime)
        return window
    }

    fun closeIfOpen(parameters: ShootParameters) {
        worlds[parameters.level]?.remember(stream(parameters), null)
    }

    @SubscribeEvent
    @JvmStatic
    fun tick(event: TickEvent.LevelTickEvent) {
        val level = event.level as? ServerLevel ?: return
        if (event.phase != TickEvent.Phase.END) return
        val window = worlds[level] ?: return
        window.advance(level.gameTime)
        if (window.empty) {
            worlds.remove(level)
        }
    }

    @SubscribeEvent
    @JvmStatic
    fun unload(event: LevelEvent.Unload) {
        val level = event.level as? ServerLevel ?: return
        worlds.remove(level)
    }

    private data class ScheduledRate(val parameters: ShootParameters, val eventRpm: Int)

    private data class Spin(val stack: ItemStack, val mode: Int, val bonus: Int)

    internal data class Stream(
        val gun: Any,
        val station: String?,
        val controller: UUID?,
        val mode: Int
    )
}
