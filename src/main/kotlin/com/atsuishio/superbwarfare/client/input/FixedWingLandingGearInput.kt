package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightActionIds
import com.atsuishio.superbwarfare.client.VehicleActionInputClient
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre
import net.minecraftforge.client.event.ScreenEvent.Opening
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FixedWingLandingGearInput {
   private final var context: com.atsuishio.superbwarfare.client.input.FixedWingLandingGearInput.Context?
   private final val edge: LandingGearPressEdge<Key> = LandingGearPressEdge()

   private fun current(): com.atsuishio.superbwarfare.client.input.FixedWingLandingGearInput.Context? {
      val minecraft: Minecraft = Minecraft.getInstance()
      val var10000: ClientPacketListener = minecraft.getConnection()
      if (var10000 == null) {
         return null
      } else if (minecraft.player == null) {
         return null
      } else {
         val player: LocalPlayer = minecraft.player
         if (minecraft.level == null) {
            return null
         } else {
            val level: ClientLevel = minecraft.level
            val var7: Entity = minecraft.player.getVehicle()
            val var8: VehicleEntity = var7 as? VehicleEntity
            if ((var7 as? VehicleEntity) == null) {
               return null
            } else if (minecraft.screen == null
               && minecraft.isWindowActive()
               && minecraft.mouseHandler.isMouseGrabbed()
               && player.isAlive()
               && !player.isSpectator()
               && !var8.isRemoved()
               && !var8.isWreck()
               && var8.level() === level
               && player.level() === level
               && var8.hasFixedWingLandingGear()
               && var8.getSeatIndex(player as Entity) == 0
               && var8.getNthEntity(0) === player
               && !VehicleFreeCameraController.hasPresentation(player as Player, var8)) {
               val mapping: VehicleKeyMapping = ModKeyMappings.FIXED_WING_LANDING_GEAR
               val var10004: Player = player as Player
               val var10006: Key = ModKeyMappings.FIXED_WING_LANDING_GEAR.getKey()
               val var10007: KeyModifier = mapping.getKeyModifier()
               return FixedWingLandingGearInput.Context(var10000, level, var10004, var8, var10006, var10007)
            } else {
               return null
            }
         }
      }
   }

   private fun clear() {
      context = null
      edge.clear()
      VehicleActionInputClient.clear(VehicleFlightActionIds.LANDING_GEAR)
   }

   private fun input(key: Key, action: Int) {
      if (action == 0) {
         edge.release(key)
      } else if (action == 1) {
         val var10000: FixedWingLandingGearInput.Context = this.current()
         if (var10000 == null) {
            this.clear()
         } else {
            if (!(context == var10000)) {
               this.clear()
            }

            context = var10000
            if (ModKeyMappings.FIXED_WING_LANDING_GEAR.isActiveAndMatches(key) && edge.press(key)) {
               VehicleActionInputClient.sync(var10000.getVehicle(), VehicleFlightActionIds.LANDING_GEAR, true, "pilot:0")
               VehicleActionInputClient.sync(var10000.getVehicle(), VehicleFlightActionIds.LANDING_GEAR, false, "pilot:0")
            }
         }
      }
   }

   @SubscribeEvent
   public fun key(event: net.minecraftforge.client.event.InputEvent.Key) {
      val var10001: Key = InputConstants.getKey(event.getKey(), event.getScanCode())
      this.input(var10001, event.getAction())
   }

   @SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
   public fun mouse(event: Pre) {
      val var10001: Key = Type.MOUSE.getOrCreate(event.getButton())
      this.input(var10001, event.getAction())
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && !(context == this.current())) {
         this.clear()
      }
   }

   @SubscribeEvent
   public fun screen(event: Opening) {
      if (event.getNewScreen() != null) {
         this.clear()
      }
   }

   private data class Context(val connection: ClientPacketListener, val level: ClientLevel, val player: Player, val vehicle: VehicleEntity, val key: Key, val modifier: KeyModifier) {
      public final val connection: ClientPacketListener
      public final val level: ClientLevel
      public final val player: Player
      public final val vehicle: VehicleEntity
      public final val key: Key
      public final val modifier: KeyModifier

      init {
         this.connection = connection
         this.level = level
         this.player = player
         this.vehicle = vehicle
         this.key = key
         this.modifier = modifier
      }

      public operator fun component1(): ClientPacketListener {
         return this.connection
      }

      public operator fun component2(): ClientLevel {
         return this.level
      }

      public operator fun component3(): Player {
         return this.player
      }

      public operator fun component4(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component5(): Key {
         return this.key
      }

      public operator fun component6(): KeyModifier {
         return this.modifier
      }

      public fun copy(
         connection: ClientPacketListener = this.connection,
         level: ClientLevel = this.level,
         player: Player = this.player,
         vehicle: VehicleEntity = this.vehicle,
         key: Key = this.key,
         modifier: KeyModifier = this.modifier
      ): com.atsuishio.superbwarfare.client.input.FixedWingLandingGearInput.Context {
         return FixedWingLandingGearInput.Context(connection, level, player, vehicle, key, modifier)
      }

      public override fun toString(): String {
         return "Context(connection=${this.connection}, level=${this.level}, player=${this.player}, vehicle=${this.vehicle}, key=${this.key}, modifier=${this.modifier})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.connection.hashCode() * 31 + this.level.hashCode()) * 31 + this.player.hashCode()) * 31 + this.vehicle.hashCode()) * 31
                     + this.key.hashCode()
               )
               * 31
            + this.modifier.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingLandingGearInput.Context) {
            return false
         } else {
            val var2: FixedWingLandingGearInput.Context = other as FixedWingLandingGearInput.Context
            if (!(this.connection == (other as FixedWingLandingGearInput.Context).connection)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.player == var2.player)) {
               return false
            } else if (!(this.vehicle == var2.vehicle)) {
               return false
            } else if (!(this.key == var2.key)) {
               return false
            } else {
               return this.modifier === var2.modifier
            }
         }
      }
   }
}
