package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.network.VehicleDismountEdge
import com.atsuishio.superbwarfare.network.VehicleDismountGesture
import com.atsuishio.superbwarfare.network.VehicleDismountGestureResult
import com.atsuishio.superbwarfare.network.message.send.PlayerStopRidingMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.platform.InputConstants.Key
import java.util.UUID
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.event.entity.EntityMountEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber([Dist.CLIENT])
public object VehicleDismountInput {
   private final var connection: ClientPacketListener?
   private final var sequence: Long
   private final var context: com.atsuishio.superbwarfare.client.input.VehicleDismountInput.Context?
   private final val gesture: VehicleDismountGesture = VehicleDismountGesture(0L, 1, null)

   @JvmStatic
   public fun tick() {
      if (connection != MinecraftUtil.getMc().getConnection()) {
         context = null
         gesture.clear()
         connection = MinecraftUtil.getMc().getConnection()
         sequence = 0L
      }

      if (context != null) {
         if (!INSTANCE.valid(context) || gesture.expired(System.nanoTime())) {
            INSTANCE.cancel()
         }
      }
   }

   @JvmStatic
   public fun handleInput(input: Key, action: Int) {
      tick()
      if (action == 0) {
         if (context != null) {
            val var6: VehicleDismountInput.Context = context
            if (input == context.getInput()) {
               if (gesture.accept(VehicleDismountEdge.RELEASE, System.nanoTime()) === VehicleDismountGestureResult.RELEASED) {
                  INSTANCE.send(var6, VehicleDismountEdge.RELEASE)
               }
            }
         }
      } else if (action == 1 && ModKeyMappings.DISMOUNT.isActiveAndMatches(input)) {
         val var10000: LocalPlayer = MinecraftUtil.getMc().player
         if (var10000 != null) {
            val var5: Entity = var10000.getVehicle()
            val var7: VehicleEntity = var5 as? VehicleEntity
            if ((var5 as? VehicleEntity) != null) {
               var var8: VehicleDismountInput.Context = context
               if (context == null) {
                  val var10002: Player = var10000 as Player
                  val var10003: Level = var10000.level()
                  val var10005: UUID = var7.getUUID()
                  val var10006: Int = var7.getSeatIndex(var10000 as Entity)
                  val var10008: KeyModifier = ModKeyMappings.DISMOUNT.getKeyModifier()
                  var8 = VehicleDismountInput.Context(var10002, var10003, var7, var10005, var10006, input, var10008)
               }

               if (INSTANCE.valid(var8) && connection != null) {
                  context = var8
                  switch (VehicleDismountInput.WhenMappings.$EnumSwitchMapping$0[gesture.accept(VehicleDismountEdge.PRESS, System.nanoTime()).ordinal()]) {
                     case 1:
                        INSTANCE.send(var8, VehicleDismountEdge.PRESS)
                        var10000.displayClientMessage(Component.translatable("hud.superbwarfare.dismount_double_tap") as Component, true)
                        break
                     case 2:
                        INSTANCE.send(var8, VehicleDismountEdge.PRESS)
                        ClientEventHandler.stopVehicleReloadSound(var10000 as Player)
                        context = null
                     default:
                  }
               }
            }
         }
      }
   }

   private fun valid(active: com.atsuishio.superbwarfare.client.input.VehicleDismountInput.Context): Boolean {
      return !MinecraftUtil.getNotInGame()
         && MinecraftUtil.getMc().player === active.getPlayer()
         && MinecraftUtil.getMc().level === active.getLevel()
         && active.getPlayer().level() === active.getLevel()
         && (active.getPlayer() as LocalPlayer).isAlive()
         && !(active.getPlayer() as LocalPlayer).isRemoved()
         && !(active.getPlayer() as LocalPlayer).isSpectator()
         && !active.getPlayer().hasEffect(ModMobEffects.SHOCK.get() as MobEffect)
         && (active.getPlayer() as LocalPlayer).getVehicle() === active.getVehicle()
         && !active.getVehicle().isRemoved()
         && active.getVehicle().getUUID() == active.getVehicleUuid()
         && active.getVehicle().level() === active.getLevel()
         && active.getSeat() >= 0
         && active.getVehicle().getSeatIndex(active.getPlayer() as Entity) == active.getSeat()
         && active.getVehicle().getNthEntity(active.getSeat()) === active.getPlayer()
         && ModKeyMappings.DISMOUNT.getKey() == active.getInput()
         && ModKeyMappings.DISMOUNT.getKeyModifier() === active.getModifier()
   }

   private fun send(active: com.atsuishio.superbwarfare.client.input.VehicleDismountInput.Context, edge: VehicleDismountEdge) {
      if (connection === MinecraftUtil.getMc().getConnection() && connection != null && sequence != Long.MAX_VALUE) {
         val var10002: Int = active.getVehicle().getId()
         val var10003: UUID = active.getVehicleUuid()
         val var10004: ResourceLocation = active.getVehicle().level().dimension().location()
         val var10005: Int = active.getSeat()
         sequence++
         MinecraftUtil.sendPacketToServer(PlayerStopRidingMessage(var10002, var10003, var10004, var10005, edge, sequence))
      }
   }

   private fun cancel() {
      if (context != null) {
         INSTANCE.send(context, VehicleDismountEdge.CANCEL)
      }

      context = null
      gesture.clear()
   }

   @SubscribeEvent
   public fun mount(event: EntityMountEvent) {
      if (event.getEntityMounting() === MinecraftUtil.getMc().player) {
         this.cancel()
      }
   }

   private data class Context(val player: Player, val level: Level, val vehicle: VehicleEntity, val vehicleUuid: UUID, val seat: Int, val input: Key, val modifier: KeyModifier) {
      public final val player: Player
      public final val level: Level
      public final val vehicle: VehicleEntity
      public final val vehicleUuid: UUID
      public final val seat: Int
      public final val input: Key
      public final val modifier: KeyModifier

      init {
         this.player = player
         this.level = level
         this.vehicle = vehicle
         this.vehicleUuid = vehicleUuid
         this.seat = seat
         this.input = input
         this.modifier = modifier
      }

      public operator fun component1(): Player {
         return this.player
      }

      public operator fun component2(): Level {
         return this.level
      }

      public operator fun component3(): VehicleEntity {
         return this.vehicle
      }

      public operator fun component4(): UUID {
         return this.vehicleUuid
      }

      public operator fun component5(): Int {
         return this.seat
      }

      public operator fun component6(): Key {
         return this.input
      }

      public operator fun component7(): KeyModifier {
         return this.modifier
      }

      public fun copy(
         player: Player = this.player,
         level: Level = this.level,
         vehicle: VehicleEntity = this.vehicle,
         vehicleUuid: UUID = this.vehicleUuid,
         seat: Int = this.seat,
         input: Key = this.input,
         modifier: KeyModifier = this.modifier
      ): com.atsuishio.superbwarfare.client.input.VehicleDismountInput.Context {
         return VehicleDismountInput.Context(player, level, vehicle, vehicleUuid, seat, input, modifier)
      }

      public override fun toString(): String {
         return "Context(player=${this.player}, level=${this.level}, vehicle=${this.vehicle}, vehicleUuid=${this.vehicleUuid}, seat=${this.seat}, input=${this.input}, modifier=${this.modifier})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (((this.player.hashCode() * 31 + this.level.hashCode()) * 31 + this.vehicle.hashCode()) * 31 + this.vehicleUuid.hashCode()) * 31
                              + Integer.hashCode(this.seat)
                        )
                        * 31
                     + this.input.hashCode()
               )
               * 31
            + this.modifier.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleDismountInput.Context) {
            return false
         } else {
            val var2: VehicleDismountInput.Context = other as VehicleDismountInput.Context
            if (!(this.player == (other as VehicleDismountInput.Context).player)) {
               return false
            } else if (!(this.level == var2.level)) {
               return false
            } else if (!(this.vehicle == var2.vehicle)) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (this.seat != var2.seat) {
               return false
            } else if (!(this.input == var2.input)) {
               return false
            } else {
               return this.modifier === var2.modifier
            }
         }
      }
   }
}
