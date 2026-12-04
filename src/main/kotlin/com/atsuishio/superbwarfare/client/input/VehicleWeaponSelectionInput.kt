package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot
import com.atsuishio.superbwarfare.client.VehicleWeaponSlotCycleClient
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.tools.mc
import com.atsuishio.superbwarfare.tools.notInGame
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.screens.Screen
import net.minecraft.world.entity.player.Player
import org.lwjgl.glfw.GLFW

object VehicleWeaponSelectionInput {
    @JvmStatic
    fun eligible(): Boolean {
        if (notInGame || mc.isPaused) {
            return false
        }
        val player = mc.player ?: return false
        val vehicle = player.vehicle as? VehicleEntity ?: return false
        val seat = vehicle.getSeatIndex(player)
        return player.isAlive &&
            !player.isRemoved &&
            !player.isSpectator &&
            !player.hasEffect(ModMobEffects.SHOCK.get()) &&
            !vehicle.isRemoved &&
            !vehicle.isWreck &&
            vehicle.level() === player.level() &&
            seat >= 0 &&
            vehicle.getNthEntity(seat) === player &&
            vehicle.banHand(player) &&
            vehicle.hasWeapon(seat)
    }

    @JvmStatic
    fun handleInput(input: InputConstants.Key, action: Int): Boolean {
        if (action == 1 && eligible() && !seatModifierDown()) {
            val hotbarMatched = mc.options.keyHotbarSlots.any { it.isActiveAndMatches(input) }
            if (!hotbarMatched && ModKeyMappings.VEHICLE_SWITCH_SECONDARY.isActiveAndMatches(input)) {
                return VehicleWeaponSlotCycleClient.request(VehicleWeaponSlot.SECONDARY)
            }
        }
        return false
    }

    @JvmStatic
    fun holdProgress(vehicle: VehicleEntity, player: Player): Float? = null

    @JvmStatic
    fun defersPrimary(mapping: KeyMapping): Boolean = false

    @JvmStatic
    fun seatModifierDown(): Boolean {
        val key = mc.options.keyShift.key
        return when (key.type) {
            InputConstants.Type.KEYSYM -> key != InputConstants.UNKNOWN && InputConstants.isKeyDown(mc.window.window, key.value)
            InputConstants.Type.MOUSE -> GLFW.glfwGetMouseButton(mc.window.window, key.value) == GLFW.GLFW_PRESS
            else -> Screen.hasShiftDown()
        }
    }
}
