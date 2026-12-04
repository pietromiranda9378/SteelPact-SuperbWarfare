package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot
import com.atsuishio.superbwarfare.client.VehicleWeaponSlotCycleClient
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import org.lwjgl.glfw.GLFW

public object VehicleWeaponSelectionInput {
   @JvmStatic
   public fun eligible(): Boolean {
      if (!MinecraftUtil.getNotInGame() && !MinecraftUtil.getMc().isPaused()) {
         val var10000: LocalPlayer = MinecraftUtil.getMc().player
         if (var10000 == null) {
            return false
         } else {
            val var3: Entity = var10000.getVehicle()
            val var4: VehicleEntity = var3 as? VehicleEntity
            if ((var3 as? VehicleEntity) == null) {
               return false
            } else {
               val seat: Int = var4.getSeatIndex(var10000 as Entity)
               return var10000.isAlive()
                  && !var10000.isRemoved()
                  && !var10000.isSpectator()
                  && !var10000.hasEffect(ModMobEffects.SHOCK.get() as MobEffect)
                  && !var4.isRemoved()
                  && !var4.isWreck()
                  && var4.level() === var10000.level()
                  && seat >= 0
                  && var4.getNthEntity(seat) === var10000
                  && var4.banHand(var10000 as LivingEntity)
                  && var4.hasWeapon(seat)
            }
         }
      } else {
         return false
      }
   }

   @JvmStatic
   public fun handleInput(input: Key, action: Int): Boolean {
      if (action == 1 && eligible() && !seatModifierDown()) {
         val var10000: Array<KeyMapping> = MinecraftUtil.getMc().options.keyHotbarSlots
         val `$this$any$iv`: Array<Any> = var10000
         var var4: Int = 0
         val var5: Int = `$this$any$iv`.length

         while (true) {
            if (var4 >= var5) {
               var9 = false
               break
            }

            if ((`$this$any$iv`[var4] as KeyMapping).isActiveAndMatches(input)) {
               var9 = true
               break
            }

            var4++
         }

         if (!var9 && ModKeyMappings.VEHICLE_SWITCH_SECONDARY.isActiveAndMatches(input)) {
            return VehicleWeaponSlotCycleClient.request$default(VehicleWeaponSlot.SECONDARY, 0, 2, null)
         }
      }

      return false
   }

   @JvmStatic
   public fun holdProgress(vehicle: VehicleEntity, player: Player): Float? {
      return null
   }

   @JvmStatic
   public fun defersPrimary(mapping: KeyMapping): Boolean {
      return false
   }

   @JvmStatic
   public fun seatModifierDown(): Boolean {
      val var10000: Key = MinecraftUtil.getMc().options.keyShift.getKey()
      val var1: Type = var10000.getType()
      var var2: Boolean
      switch (var1 == null ? -1 : VehicleWeaponSelectionInput.WhenMappings.$EnumSwitchMapping$0[var1.ordinal()]) {
         case 1:
            var2 = !(var10000 == InputConstants.UNKNOWN) && InputConstants.isKeyDown(MinecraftUtil.getMc().getWindow().getWindow(), var10000.getValue())
            break
         case 2:
            var2 = GLFW.glfwGetMouseButton(MinecraftUtil.getMc().getWindow().getWindow(), var10000.getValue()) == 1
            break
         default:
            var2 = Screen.hasShiftDown()
      }

      return var2
   }
}
