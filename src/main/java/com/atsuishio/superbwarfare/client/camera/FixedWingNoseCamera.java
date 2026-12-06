package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView;
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotNoseView;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FixedWingNoseCamera {
   @NotNull
   public static final FixedWingNoseCamera INSTANCE = new FixedWingNoseCamera();
   @Nullable
   private static VehicleEntity boundVehicle;
   @NotNull
   private static HelicopterWtPilotView view = HelicopterWtPilotView.FIRST;

   private FixedWingNoseCamera() {
   }

   private final boolean localPilot(Player player, VehicleEntity vehicle) {
      return player != null
         && vehicle != null
         && player == Minecraft.getInstance().player
         && ((LocalPlayer)player).getVehicle() == vehicle
         && !vehicle.isRemoved()
         && vehicle.isFixedWingFlightVehicle()
         && vehicle.getSeatIndex((Entity)player) == 0
         && !vehicle.isPassengerStationLocalAimController((Entity)player);
   }

   @JvmStatic
   @Nullable
   public static final HelicopterWtPilotView pilotView(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      if (INSTANCE.localPilot(player, vehicle) && boundVehicle == vehicle) {
         boolean firstPerson = Minecraft.getInstance().options.getCameraType().isFirstPerson();
         return view.getFirstPerson() == firstPerson ? view : (firstPerson ? HelicopterWtPilotView.COCKPIT : HelicopterWtPilotView.CHASE);
      } else {
         return null;
      }
   }

   @JvmStatic
   public static final boolean ownsPerspective(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      return INSTANCE.localPilot(player, vehicle);
   }

   @JvmStatic
   public static final boolean togglePerspective(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      if (!INSTANCE.localPilot(player, vehicle)) {
         return false;
      } else {
         if (boundVehicle != vehicle) {
            FixedWingNoseCamera var10000 = INSTANCE;
            Intrinsics.checkNotNull(vehicle);
            var10000.bind(vehicle);
         }

         HelicopterWtPilotView var3 = pilotView(player, vehicle);
         if (var3 == null) {
            return false;
         } else {
            HelicopterWtPilotView current = var3;
            view = current.next();
            INSTANCE.apply();
            return true;
         }
      }
   }

   private final void apply() {
      Minecraft.getInstance().options.setCameraType(view.getFirstPerson() ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         LocalPlayer player = Minecraft.getInstance().player;
         Entity var4 = player != null ? player.getVehicle() : null;
         VehicleEntity vehicle = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
         if (!this.localPilot((Player)player, vehicle)) {
            boundVehicle = null;
         } else {
            if (boundVehicle != vehicle) {
               Intrinsics.checkNotNull(vehicle);
               this.bind(vehicle);
            }
         }
      }
   }

   private final void bind(VehicleEntity vehicle) {
      boundVehicle = vehicle;
      view = HelicopterWtPilotView.FIRST;
      this.apply();
   }

   private final boolean noseShown(Player player, VehicleEntity vehicle) {
      return vehicle != null && pilotView(player, vehicle) == HelicopterWtPilotView.NOSE && !AircraftArmamentClient.sensorView(vehicle);
   }

   @JvmStatic
   @Nullable
   public static final PilotNoseView.Point nosePoint(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftTerrainContact contact = vehicle.computed().getAircraftTerrainContact();
      PilotNoseView.Point var10000;
      if (contact != null) {
         int $i$a$_let_FixedWingNoseCamera$nosePoint$point$1 = 0;
         Iterable $this$map$iv = contact.getBodyParts();
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftTerrainBox part = (AircraftTerrainBox)item$iv$iv;
            int $i$a$_map_FixedWingNoseCamera$nosePoint$point$1$1 = 0;
            destination$iv$iv.add(
               new PilotNoseView.HullPart(
                  part.getMinimum().x,
                  part.getMinimum().y,
                  part.getMinimum().z,
                  part.getMaximum().x,
                  part.getMaximum().y,
                  part.getMaximum().z,
                  part.getWingSide()
               )
            );
         }

         var10000 = PilotNoseView.nosePoint((List<PilotNoseView.HullPart>)destination$iv$iv);
      } else {
         var10000 = null;
      }

      PilotNoseView.Point point = var10000;
      if (point == null) {
         PilotNoseCamera.report(
            vehicle,
            "nose:point",
            contact == null
               ? "the aircraft data has no AircraftTerrainContact"
               : "AircraftTerrainContact.BodyParts has no hull part on the centreline (or one that is not a number)",
            "The nose view shows the cockpit eye, with the airframe drawn"
         );
      }

      return point;
   }

   @Nullable
   public final Vec3 position$superbwarfare(@NotNull VehicleCameraRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      int $i$a$_with_FixedWingNoseCamera$position$1 = 0;
      if (request.getFirstPerson() && INSTANCE.noseShown(request.getPlayer(), request.getVehicle())) {
         PilotNoseView.Point var10000 = nosePoint(request.getVehicle());
         if (var10000 == null) {
            return null;
         } else {
            PilotNoseView.Point nose = var10000;
            return HelicopterWtCamera.worldPoint(request.getVehicle(), request.getPartialTicks(), nose.getX(), nose.getY(), nose.getZ());
         }
      } else {
         return null;
      }
   }

   @NotNull
   public final Vec2 limit$superbwarfare(@NotNull VehicleCameraRequest request, @NotNull Vec2 rotation) {
      Intrinsics.checkNotNullParameter(request, "request");
      Intrinsics.checkNotNullParameter(rotation, "rotation");
      int $i$a$_with_FixedWingNoseCamera$limit$1 = 0;
      return request.getFirstPerson() && INSTANCE.noseShown(request.getPlayer(), request.getVehicle())
         ? PilotNoseCamera.limitLook(request.getVehicle(), request.getPartialTicks(), rotation.x, rotation.y)
         : rotation;
   }

   @JvmStatic
   public static final boolean hidesAirframe(@Nullable Entity entity) {
      VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
      if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) == null) {
         Entity var3 = entity != null ? entity.getVehicle() : null;
         var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
         if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) == null) {
            return false;
         }
      }

      VehicleEntity vehicle = var10000;
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 == null) {
         return false;
      } else {
         LocalPlayer player = var4;
         return player.getVehicle() == vehicle && INSTANCE.noseShown((Player)player, vehicle) ? nosePoint(vehicle) != null : false;
      }
   }
}
