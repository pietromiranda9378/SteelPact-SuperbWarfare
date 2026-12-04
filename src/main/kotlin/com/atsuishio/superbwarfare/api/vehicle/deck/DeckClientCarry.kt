package com.atsuishio.superbwarfare.api.vehicle.deck

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = EventBusSubscriber.Bus.MOD)
object DeckClientCarry {
    private var ridingOwner: Int = -1
    private var ridingTick: Int = Int.MIN_VALUE
    private var lastDeckVelocity: Vec3 = Vec3.ZERO

    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        DeckCarry.localPlayerHook = DeckCarry.LocalCarry { owner, from, to, surface ->
            carry(owner, from, to, surface)
        }
    }

    private fun carry(owner: Entity, from: DeckPose, to: DeckPose, surface: DeckSurface) {
        val player = Minecraft.getInstance().player ?: return
        if (player.level() !== owner.level() || player.vehicle != null || player.isSpectator) return

        val tick = player.tickCount
        val wasRiding = ridingOwner == owner.id && tick - ridingTick <= 1
        if (DeckCarry.isOnDeck(player, from, surface)) {
            val moved = DeckCarry.move(player, from, to)
            if (!wasRiding) {
                player.deltaMovement = player.deltaMovement.subtract(moved.x, 0.0, moved.z)
            }
            ridingOwner = owner.id
            ridingTick = tick
            lastDeckVelocity = moved
        } else if (wasRiding) {
            player.deltaMovement = player.deltaMovement.add(lastDeckVelocity.x, 0.0, lastDeckVelocity.z)
            ridingOwner = -1
        }
    }
}
