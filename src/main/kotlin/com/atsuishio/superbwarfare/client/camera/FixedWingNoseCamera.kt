package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView.Point
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FixedWingNoseCamera {
   private final var boundVehicle: VehicleEntity?
   private final var view: HelicopterWtPilotView = HelicopterWtPilotView.FIRST

   private fun localPilot(player: Player?, vehicle: VehicleEntity?): Boolean {
      return player != null
         && vehicle != null
         && player === Minecraft.getInstance().player
         && (player as LocalPlayer).getVehicle() === vehicle
         && !vehicle.isRemoved()
         && vehicle.isFixedWingFlightVehicle()
         && vehicle.getSeatIndex(player as Entity) == 0
         && !vehicle.isPassengerStationLocalAimController(player as Entity)
   }

   @JvmStatic
   public fun pilotView(player: Player?, vehicle: VehicleEntity?): HelicopterWtPilotView? {
      if (INSTANCE.localPilot(player, vehicle) && boundVehicle === vehicle) {
         val firstPerson: Boolean = Minecraft.getInstance().options.getCameraType().isFirstPerson()
         return if (view.getFirstPerson() == firstPerson) view else (if (firstPerson) HelicopterWtPilotView.COCKPIT else HelicopterWtPilotView.CHASE)
      } else {
         return null
      }
   }

   @JvmStatic
   public fun ownsPerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
      return INSTANCE.localPilot(player, vehicle)
   }

   @JvmStatic
   public fun togglePerspective(player: Player?, vehicle: VehicleEntity?): Boolean {
      if (!INSTANCE.localPilot(player, vehicle)) {
         return false
      } else {
         if (boundVehicle != vehicle) {
            val var10000: FixedWingNoseCamera = INSTANCE
            var10000.bind(vehicle)
         }

         val var3: HelicopterWtPilotView = pilotView(player, vehicle)
         if (var3 == null) {
            return false
         } else {
            view = var3.next()
            INSTANCE.apply()
            return true
         }
      }
   }

   private fun apply() {
      Minecraft.getInstance().options.setCameraType(if (view.getFirstPerson()) CameraType.FIRST_PERSON else CameraType.THIRD_PERSON_BACK)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val player: LocalPlayer = Minecraft.getInstance().player
         val var4: Entity = if (player != null) player.getVehicle() else null
         val vehicle: VehicleEntity = var4 as? VehicleEntity
         if (!this.localPilot(player as Player, var4 as? VehicleEntity)) {
            boundVehicle = null
         } else {
            if (boundVehicle != vehicle) {
               this.bind(vehicle)
            }
         }
      }
   }

   private fun bind(vehicle: VehicleEntity) {
      boundVehicle = vehicle
      view = HelicopterWtPilotView.FIRST
      this.apply()
   }

   private fun noseShown(player: Player?, vehicle: VehicleEntity?): Boolean {
      return vehicle != null && pilotView(player, vehicle) === HelicopterWtPilotView.NOSE && !AircraftArmamentClient.sensorView(vehicle)
   }

   @JvmStatic
   public fun nosePoint(vehicle: VehicleEntity): Point? {
      val contact: AircraftTerrainContact = vehicle.computed().getAircraftTerrainContact()
      val var10000: PilotNoseView.Point
      if (contact != null) {
         val `$this$map$iv`: java.lang.Iterable = contact.getBodyParts()
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(
               PilotNoseView.HullPart(
                  (`item$iv$iv` as AircraftTerrainBox).getMinimum().x,
                  (`item$iv$iv` as AircraftTerrainBox).getMinimum().y,
                  (`item$iv$iv` as AircraftTerrainBox).getMinimum().z,
                  (`item$iv$iv` as AircraftTerrainBox).getMaximum().x,
                  (`item$iv$iv` as AircraftTerrainBox).getMaximum().y,
                  (`item$iv$iv` as AircraftTerrainBox).getMaximum().z,
                  (`item$iv$iv` as AircraftTerrainBox).getWingSide()
               )
            )
         }

         var10000 = PilotNoseView.nosePoint(`destination$iv$iv` as MutableList<PilotNoseView.HullPart>)
      } else {
         var10000 = null
      }

      if (var10000 == null) {
         PilotNoseCamera.report(
            vehicle,
            "nose:point",
            if (contact == null)
               "the aircraft data has no AircraftTerrainContact"
               else
               "AircraftTerrainContact.BodyParts has no hull part on the centreline (or one that is not a number)",
            "The nose view shows the cockpit eye, with the airframe drawn"
         )
      }

      return var10000
   }

   internal fun position(request: VehicleCameraRequest): Vec3? {
      label13:
      if (request.getFirstPerson() && INSTANCE.noseShown(request.getPlayer(), request.getVehicle())) {
         val var10000: PilotNoseView.Point = nosePoint(request.getVehicle())
         return if (var10000 == null)
            null
            else
            HelicopterWtCamera.worldPoint(request.getVehicle(), request.getPartialTicks(), var10000.getX(), var10000.getY(), var10000.getZ())
      } else {
         return null
      }
   }

   internal fun limit(request: VehicleCameraRequest, rotation: Vec2): Vec2 {
      return if (request.getFirstPerson() && INSTANCE.noseShown(request.getPlayer(), request.getVehicle()))
         PilotNoseCamera.limitLook(request.getVehicle(), request.getPartialTicks(), rotation.x, rotation.y)
         else
         rotation
   }

   @JvmStatic
   public fun hidesAirframe(entity: Entity?): Boolean {
      var var10000: VehicleEntity = entity as? VehicleEntity
      if ((entity as? VehicleEntity) == null) {
         val var3: Entity = if (entity != null) entity.getVehicle() else null
         var10000 = var3 as? VehicleEntity
         if ((var3 as? VehicleEntity) == null) {
            return false
         }
      }

      val var4: LocalPlayer = Minecraft.getInstance().player
      if (var4 == null) {
         return false
      } else if (var4.getVehicle() === var10000 && INSTANCE.noseShown(var4 as Player, var10000)) {
         return nosePoint(var10000) != null
      } else {
         return false
      }
   }
}
