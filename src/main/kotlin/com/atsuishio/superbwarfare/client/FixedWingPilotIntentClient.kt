package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.flight.PilotIntentFlightStrategy
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentKey
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream.View
import com.atsuishio.superbwarfare.network.message.receive.FixedWingPilotIntentStateMessage
import com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.entity.EntityMountEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FixedWingPilotIntentClient {
   private final val stream: FixedWingPilotIntentClientStream = FixedWingPilotIntentClientStream()
   private final var connection: ClientPacketListener?
   private final var level: ClientLevel?
   private final var owner: Player?
   private final var vehicle: VehicleEntity?
   private final var clientTick: Long

   @JvmStatic
   public fun activeView(player: Player): View? {
      return if (INSTANCE.observe(player)) stream.view() else null
   }

   @JvmOverloads
   @JvmStatic
   public fun offer(
      player: Player,
      x: Double,
      y: Double,
      z: Double,
      manualMask: Int,
      centerAim: Boolean = false,
      screenRollInput: Float? = null,
      inversionRequested: Boolean = false
   ): Boolean {
      if (!INSTANCE.observe(player)) {
         return false
      } else {
         val minecraft: Minecraft = Minecraft.getInstance()
         if (minecraft.screen == null && minecraft.isWindowActive() && minecraft.mouseHandler.isMouseGrabbed()) {
            return stream.offer(x, y, z, manualMask, centerAim, screenRollInput, minecraft.options.getCameraType().isFirstPerson(), inversionRequested)
         } else {
            stream.releaseManual()
            return false
         }
      }
   }

   @JvmStatic
   public fun clearScreenGuidance(player: Player) {
      if (INSTANCE.observe(player)) {
         stream.clearScreenGuidance()
      }
   }

   @JvmStatic
   public fun releaseManual(player: Player) {
      if (INSTANCE.observe(player)) {
         stream.releaseManual()
      }
   }

   @JvmStatic
   public fun accept(message: FixedWingPilotIntentStateMessage) {
      val var10000: LocalPlayer = Minecraft.getInstance().player
      if (var10000 != null) {
         if (INSTANCE.observe(var10000 as Player)) {
            stream.accept(message)
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val minecraft: Int = clientTick++
         val var6: Minecraft = Minecraft.getInstance()
         val player: LocalPlayer = var6.player
         if (var6.player == null) {
            this.observe(null)
         } else if (this.observe(var6.player as Player)) {
            label33:
            if (var6.screen == null && var6.isWindowActive() && var6.mouseHandler.isMouseGrabbed()) {
               if (player.getVehicle() is VehicleEntity) {
                  val var10000: Player = player as Player
                  val var10001: Entity = player.getVehicle()
                  if (VehicleFreeCameraController.hasPresentation(var10000, var10001 as VehicleEntity)) {
                     stream.releaseManual()
                     break label33
                  }
               }

               stream.setFirstPerson(var6.options.getCameraType().isFirstPerson())
            } else {
               stream.releaseManual()
            }

            val var7: FixedWingPilotIntentMessage = stream.nextMessage(clientTick)
            if (var7 != null) {
               MinecraftUtil.sendPacketToServer(var7)
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun mount(event: EntityMountEvent) {
      if (!event.isCanceled() && event.getEntityMounting() === Minecraft.getInstance().player) {
         stream.retire()
      }
   }

   private fun observe(player: Player?): Boolean {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (connection != minecraft.getConnection()) {
         connection = minecraft.getConnection()
         stream.resetConnection()
         level = null
         owner = null
         vehicle = null
         clientTick = 0L
      }

      val eligible: Entity = if (player != null) player.getVehicle() else null
      val current: VehicleEntity = eligible as? VehicleEntity
      if (connection == null
         || player == null
         || player != minecraft.player
         || minecraft.level == null
         || (player as LocalPlayer).level() != minecraft.level
         || !(player as LocalPlayer).isAlive()
         || (player as LocalPlayer).isRemoved()
         || (player as LocalPlayer).isSpectator()
         || (eligible as? VehicleEntity) == null
         || (eligible as? VehicleEntity).isRemoved()
         || (eligible as? VehicleEntity).isWreck()
         || (eligible as? VehicleEntity).level() != minecraft.level
         || (eligible as? VehicleEntity).getSeatIndex(player as Entity) != 0
         || (eligible as? VehicleEntity).getNthEntity(0) != player
         || !(eligible as? VehicleEntity).usesPilotIntentSteering()
         || (eligible as? VehicleEntity).resolveVehicleFlightStrategy() !is PilotIntentFlightStrategy) {
         stream.bind(null)
         level = null
         owner = null
         vehicle = null
         return false
      } else {
         if (level != minecraft.level || owner != player || vehicle != current) {
            stream.retire()
         }

         level = minecraft.level
         owner = player
         vehicle = current
         val var10000: FixedWingPilotIntentClientStream = stream
         val var10003: UUID = (player as LocalPlayer).getUUID()
         val var10004: Int = current.getId()
         val var10005: UUID = current.getUUID()
         val var10006: ResourceLocation = current.level().dimension().location()
         var10000.bind(FixedWingPilotIntentKey(var10003, var10004, var10005, var10006))
         return true
      }
   }

   @JvmOverloads
   @JvmStatic
   fun offer(player: Player, x: Double, y: Double, z: Double, manualMask: Int, centerAim: Boolean, screenRollInput: java.lang.Float?): Boolean {
      return offer$default(player, x, y, z, manualMask, centerAim, screenRollInput, false, 128, null)
   }

   @JvmOverloads
   @JvmStatic
   fun offer(player: Player, x: Double, y: Double, z: Double, manualMask: Int, centerAim: Boolean): Boolean {
      return offer$default(player, x, y, z, manualMask, centerAim, null, false, 192, null)
   }

   @JvmOverloads
   @JvmStatic
   fun offer(player: Player, x: Double, y: Double, z: Double, manualMask: Int): Boolean {
      return offer$default(player, x, y, z, manualMask, false, null, false, 224, null)
   }
}
