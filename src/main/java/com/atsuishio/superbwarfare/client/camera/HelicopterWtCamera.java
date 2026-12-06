package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtAim;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtPilotView;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData;
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream;
import com.atsuishio.superbwarfare.tools.CameraTool;
import kotlin.NoWhenBranchMatchedException;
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
import org.joml.Matrix4d;
import org.joml.Vector4d;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class HelicopterWtCamera {
   @NotNull
   public static final HelicopterWtCamera INSTANCE = new HelicopterWtCamera();
   public static final double CHASE_PIVOT_RISE = 0.22;
   @Nullable
   private static VehicleEntity boundVehicle;
   @NotNull
   private static HelicopterWtPilotView view = HelicopterWtPilotView.FIRST;

   private HelicopterWtCamera() {
   }

   private final boolean localPilot(Player player, VehicleEntity vehicle) {
      return player != null
         && vehicle != null
         && player == Minecraft.getInstance().player
         && ((LocalPlayer)player).getVehicle() == vehicle
         && HelicopterWtSuites.active(vehicle)
         && vehicle.getSeatIndex((Entity)player) == 0;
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
   public static final boolean togglePerspective(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      HelicopterWtPilotView var10000 = pilotView(player, vehicle);
      if (var10000 == null) {
         return false;
      } else {
         HelicopterWtPilotView current = var10000;
         view = current.next();
         INSTANCE.apply();
         return true;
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
               boundVehicle = vehicle;
               view = HelicopterWtPilotView.FIRST;
               this.apply();
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 aimDirection(@NotNull Player player, @NotNull VehicleEntity vehicle, float partialTicks) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      FixedWingPilotIntent var10000 = FixedWingMouseAimInput.suiteAim(player, vehicle);
      if (var10000 != null) {
         FixedWingPilotIntent it = var10000;
         int $i$a$_let_HelicopterWtCamera$aimDirection$1 = 0;
         return new Vec3(it.getDirectionX(), it.getDirectionY(), it.getDirectionZ());
      } else {
         FixedWingPilotIntentClientStream.View var8 = FixedWingPilotIntentClient.activeView(player);
         if (var8 != null) {
            FixedWingPilotIntentClientStream.View sent = var8;
            int $i$a$_let_HelicopterWtCamera$aimDirection$2 = 0;
            HelicopterWtAim.Direction aim = HelicopterWtAim.clamp(sent.getDirectionX(), sent.getDirectionY(), sent.getDirectionZ());
            if (aim != null) {
               return new Vec3(aim.getX(), aim.getY(), aim.getZ());
            }

            HelicopterWtFaults.report(
               vehicle,
               "camera:aim",
               "the aim last sent is not a direction (" + sent.getDirectionX() + ", " + sent.getDirectionY() + ", " + sent.getDirectionZ() + ")",
               "The view looks along the nose until the mouse gives a new aim"
            );
         }

         Vec3 var9 = Vec3.directionFromRotation(vehicle.getPitch(partialTicks), vehicle.getResolvedChassisYaw(partialTicks));
         Intrinsics.checkNotNullExpressionValue(var9, "directionFromRotation(...)");
         return var9;
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 worldPoint(@NotNull VehicleEntity vehicle, float partialTicks, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Vector4d point = vehicle.getTransformFromString("Vehicle", partialTicks).transform(new Vector4d(x, y, z, 1.0));
      return new Vec3(point.x, point.y, point.z);
   }

   private final boolean sensorView(VehicleEntity vehicle) {
      return AircraftArmamentClient.sensorView(vehicle);
   }

   @Nullable
   public final Vec2 rotation$superbwarfare(@NotNull VehicleCameraRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      int $i$a$_with_HelicopterWtCamera$rotation$1 = 0;
      HelicopterWtPilotView shown = pilotView(request.getPlayer(), request.getVehicle());
      if (shown != null && !INSTANCE.sensorView(request.getVehicle())) {
         Vec3 aim = aimDirection(request.getPlayer(), request.getVehicle(), request.getPartialTicks());
         float yaw = (float)HelicopterWtAim.yawDegrees(aim.x, aim.z);
         float pitch = (float)HelicopterWtAim.pitchDegrees(aim.x, aim.y, aim.z);
         return shown == HelicopterWtPilotView.NOSE
            ? PilotNoseCamera.limitLook(request.getVehicle(), request.getPartialTicks(), yaw, pitch)
            : new Vec2(yaw, pitch);
      } else {
         return null;
      }
   }

   @Nullable
   public final Vec3 position$superbwarfare(@NotNull VehicleCameraRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      int $i$a$_with_HelicopterWtCamera$position$1 = 0;
      HelicopterWtSuite var10000 = HelicopterWtSuites.of(request.getVehicle());
      if (var10000 != null) {
         HelicopterWtViewData var17 = var10000.wtViewData();
         if (var17 != null) {
            HelicopterWtViewData data = var17;
            if (INSTANCE.sensorView(request.getVehicle())) {
               return null;
            }

            Vec3 var18 = INSTANCE.gunnerSight(request.getPlayer(), request.getVehicle(), data, request.getFirstPerson(), request.getPartialTicks());
            if (var18 != null) {
               Vec3 it = var18;
               int $i$a$_let_HelicopterWtCamera$position$1$1 = 0;
               return it;
            }

            HelicopterWtPilotView var19 = pilotView(request.getPlayer(), request.getVehicle());
            if (var19 == null) {
               return null;
            }

            Vec3 look;
            label76: {
               Vec3 var22;
               switch (var19) {
                  case NOSE:
                     var22 = worldPoint(request.getVehicle(), request.getPartialTicks(), data.getNoseX(), data.getNoseY(), data.getNoseZ());
                     break;
                  case COCKPIT:
                     var22 = null;
                     break;
                  case CHASE:
                     SeatInfo var20 = (SeatInfo)CollectionsKt.getOrNull(request.getVehicle().computed().seats(), 0);
                     CameraPos seat = var20 != null ? var20.getCameraPos() : null;
                     if (seat == null) {
                        HelicopterWtFaults.report(
                           request.getVehicle(),
                           "camera:chase",
                           "the pilot's seat has no CameraPos in the vehicle data",
                           "The chase view uses the vehicle's default camera"
                        );
                        return null;
                     }

                     VehicleCameraResolver.ChaseFrame chase = VehicleCameraResolver.INSTANCE
                        .helicopterChaseFrame$superbwarfare(
                           request.getVehicle(),
                           request.getPartialTicks(),
                           AircraftChaseCameraOffset.INSTANCE.chase(request.getVehicle().getVehicleType(), seat.getAircraftCameraPos())
                        );
                     Vec3 pivot = chase.getCenter().add(0.0, chase.getRadius() * 0.22, 0.0);
                     Vec2 held = VehicleFreeCameraController.heldRotation(request.getPlayer(), request.getVehicle());
                     look = held != null
                        ? Vec3.directionFromRotation(held.y, held.x)
                        : aimDirection(request.getPlayer(), request.getVehicle(), request.getPartialTicks());
                     double var10 = look.x;
                     if (Double.isInfinite(var10) || Double.isNaN(var10)) {
                        break label76;
                     }

                     var10 = look.y;
                     if (Double.isInfinite(var10) || Double.isNaN(var10)) {
                        break label76;
                     }

                     var10 = look.z;
                     if (Double.isInfinite(var10) || Double.isNaN(var10)) {
                        break label76;
                     }

                     Vec3 camera = pivot.subtract(look.scale(chase.getRadius()));
                     Vector4d var21 = new Vector4d(camera.x, camera.y, camera.z, 1.0);
                     Matrix4d var10001 = new Matrix4d().translation(pivot.x, pivot.y, pivot.z);
                     Intrinsics.checkNotNullExpressionValue(var10001, "translation(...)");
                     var22 = CameraTool.maxZoom(var21, var10001);
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }

               return var22;
            }

            HelicopterWtFaults.report(
               request.getVehicle(), "camera:orbit", "the chase look is not a direction (" + look + ")", "The chase view uses the vehicle's default camera"
            );
            return null;
         }
      }

      return null;
   }

   private final Vec3 gunnerSight(Player player, VehicleEntity vehicle, HelicopterWtViewData data, boolean firstPerson, float partialTicks) {
      HelicopterWtGunnerView var10000 = data.getGunner();
      if (var10000 == null) {
         return null;
      } else {
         HelicopterWtGunnerView station = var10000;
         return firstPerson && vehicle.getSeatIndex((Entity)player) == station.getSeat()
            ? worldPoint(vehicle, partialTicks, station.getSightX(), station.getSightY(), station.getSightZ())
            : null;
      }
   }

   @JvmStatic
   public static final boolean gunnerView(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      if (player != null && vehicle != null && player == Minecraft.getInstance().player) {
         HelicopterWtSuite var10000 = HelicopterWtSuites.of(vehicle);
         if (var10000 != null) {
            HelicopterWtViewData var3 = var10000.wtViewData();
            if (var3 != null) {
               HelicopterWtViewData data = var3;
               return ((LocalPlayer)player).getVehicle() == vehicle
                  && data.isGunnerSeat(vehicle.getSeatIndex((Entity)player))
                  && Minecraft.getInstance().options.getCameraType().isFirstPerson();
            }
         }

         return false;
      } else {
         return false;
      }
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
         return player.getVehicle() == vehicle && !INSTANCE.sensorView(vehicle) ? pilotView((Player)player, vehicle) == HelicopterWtPilotView.NOSE : false;
      }
   }

   @JvmStatic
   public static final boolean levelFirstPerson(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      HelicopterWtPilotView var10000 = pilotView(player, vehicle);
      return (var10000 != null ? var10000.getFirstPerson() : false) || gunnerView(player, vehicle);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[HelicopterWtPilotView.values().length];

         try {
            var0[HelicopterWtPilotView.NOSE.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[HelicopterWtPilotView.COCKPIT.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[HelicopterWtPilotView.CHASE.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
