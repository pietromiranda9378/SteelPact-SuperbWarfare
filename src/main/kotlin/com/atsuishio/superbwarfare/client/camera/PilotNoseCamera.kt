package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaultLog
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerLimits
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.collect.UnmodifiableIterator
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2

public object PilotNoseCamera {
   @JvmStatic
   public fun inNoseView(player: Player?, vehicle: VehicleEntity?): Boolean {
      return HelicopterWtCamera.pilotView(player, vehicle) === HelicopterWtPilotView.NOSE
         || FixedWingNoseCamera.pilotView(player, vehicle) === HelicopterWtPilotView.NOSE
   }

   @JvmStatic
   public fun hidesAirframe(entity: Entity?): Boolean {
      return HelicopterWtCamera.hidesAirframe(entity) || FixedWingNoseCamera.hidesAirframe(entity)
   }

   @JvmStatic
   public fun limitLook(vehicle: VehicleEntity, partialTicks: Float, yaw: Float, pitch: Float): Vec2 {
      val bodyYaw: Float = vehicle.getResolvedChassisYaw(partialTicks)
      val bodyPitch: Float = vehicle.getPitch(partialTicks)
      val bodyRoll: Float = vehicle.getRoll(partialTicks)
      val var10000: java.lang.String = HelicopterWtGunnerLimits.invalid(yaw, pitch, bodyYaw, bodyPitch, bodyRoll)
      if (var10000 != null) {
         report(
            vehicle,
            "nose:look:$var10000",
            "the nose view cannot be held inside its limits, $var10000 is not a number",
            "The view is not limited until the value is back"
         )
         return Vec2(yaw, pitch)
      } else {
         val look: HelicopterWtGunnerLimits.Look = PilotNoseView.INSTANCE.clampLook(yaw, pitch, bodyYaw, bodyPitch, bodyRoll)
         return Vec2(look.getYaw(), look.getPitch())
      }
   }

   @JvmStatic
   public fun boundAim(player: Player?, vehicle: VehicleEntity, aim: FixedWingPilotIntent, partialTicks: Float): FixedWingPilotIntent {
      if (!inNoseView(player, vehicle)) {
         return aim
      } else {
         val bodyYaw: Float = vehicle.getResolvedChassisYaw(partialTicks)
         val bodyPitch: Float = vehicle.getPitch(partialTicks)
         val bodyRoll: Float = vehicle.getRoll(partialTicks)
         val held: java.lang.String = HelicopterWtFaultLog.notNumber(
            TuplesKt.to("bodyYaw", bodyYaw.toDouble()), TuplesKt.to("bodyPitch", bodyPitch.toDouble()), TuplesKt.to("bodyRoll", bodyRoll.toDouble())
         )
         if (held != null) {
            report(
               vehicle,
               "nose:aim:$held",
               "the aim cannot be held inside the nose view's limits, $held is not a number",
               "The aim is not limited until the value is back"
            )
            return aim
         } else {
            val var10000: PilotNoseView.Direction = PilotNoseView.clampDirection(
               aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ(), bodyYaw, bodyPitch, bodyRoll
            )
            if (var10000 == null) {
               return aim
            } else {
               return if (!var10000.getChanged())
                  aim
                  else
                  FixedWingPilotIntent.copy$default(aim, var10000.getX(), var10000.getY(), var10000.getZ(), 0, null, false, false, 120, null)
            }
         }
      }
   }

   @JvmStatic
   public fun report(vehicle: Entity, key: String, what: String, consequence: String) {
      val id: java.lang.String = vehicle.getType().getDescriptionId()
      if (HelicopterWtFaultLog.first(id, key)) {
         val text: java.lang.String = "Nose camera fault on $id: $what. $consequence."
         Mod.LOGGER.error(text)
         val line: MutableComponent = Component.literal("[BVP] $text").withStyle(ChatFormatting.RED)
         val var10000: UnmodifiableIterator = vehicle.passengers.iterator()
         val var7: UnmodifiableIterator = var10000

         while (var7.hasNext()) {
            val passenger: Entity = var7.next() as Entity
            val var9: Player = passenger as? Player
            if ((passenger as? Player) != null) {
               var9.displayClientMessage(line as Component, false)
            }
         }
      }
   }
}
