package com.atsuishio.superbwarfare.event;

import com.atsuishio.superbwarfare.client.MouseMovementHandler;
import com.atsuishio.superbwarfare.client.VehicleAimPresentationController;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorRenderPass;
import com.atsuishio.superbwarfare.client.input.AircraftMouseFilter;
import com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput;
import com.atsuishio.superbwarfare.config.client.ControlConfig;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.message.send.MouseMoveMessage;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class ClientMouseHandler {
   @NotNull
   public static final ClientMouseHandler INSTANCE = new ClientMouseHandler();
   @Nullable
   private static VehicleEntity legacyPodOwner;
   private static boolean sightMouse;
   @JvmField
   @NotNull
   public static Vec2 posO = new Vec2(0.0F, 0.0F);
   @JvmField
   @NotNull
   public static Vec2 posN = new Vec2(0.0F, 0.0F);
   @JvmField
   public static double lerpSpeedX;
   @JvmField
   public static double lerpSpeedY;
   @JvmField
   public static double speedX;
   @JvmField
   public static double speedY;
   @JvmField
   public static double freeCameraPitch;
   @JvmField
   public static double freeCameraYaw;
   @JvmField
   public static double custom3pDistance;
   @JvmField
   public static double custom3pDistanceLerp;
   @JvmField
   public static double mouseXMoveTick;
   @JvmField
   public static double mouseYMoveTick;

   private ClientMouseHandler() {
   }

   @SubscribeEvent
   public static void __sub_handleClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.handleClientTick(event);
   }

   public final void handleClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         VehicleFreeCameraController.tick(MinecraftUtil.getLocalPlayer());
         VehicleOpticalZoomController.tick(MinecraftUtil.getLocalPlayer());
         if (VehicleFreeCameraController.consumeMouseReset()) {
            this.resetMouseSampling();
         }

         LocalPlayer player = MinecraftUtil.getLocalPlayer();
         if (player == null) {
            legacyPodOwner = null;
            this.resetMouseSampling();
            FixedWingMouseAimInput.clear$default(FixedWingMouseAimInput.INSTANCE, null, 1, null);
            VehicleAimPresentationController.tick(null);
         } else {
            Entity speed = player.getVehicle();
            VehicleAimPresentationController.tick(speed instanceof VehicleEntity ? (VehicleEntity)speed : null);
            posO = posN;
            posN = MouseMovementHandler.INSTANCE.getMousePos();
            float speedx = 256.0F;
            float moveSpeedX = Mth.clamp(posN.x - posO.x, -speedx, speedx);
            float moveSpeedY = Mth.clamp(posN.y - posO.y, -speedx, speedx);
            Entity podActive = player.getVehicle();
            VehicleEntity podAircraft = podActive instanceof VehicleEntity ? (VehicleEntity)podActive : null;
            if (AircraftTvClient.activeFor(podAircraft)) {
               legacyPodOwner = podAircraft;
               boolean available = !MinecraftUtil.getNotInGame()
                  && MinecraftUtil.getMc().isWindowActive()
                  && MinecraftUtil.getMc().mouseHandler.isMouseGrabbed()
                  && !MinecraftUtil.getMc().isPaused();
               Intrinsics.checkNotNull(podAircraft);
               double sensitivity = podAircraft.getMouseSensitivity();
               int invert = MinecraftUtil.getMc().options.invertYMouse().get() ? -1 : 1;
               speedX = available ? sensitivity * moveSpeedX : 0.0;
               speedY = available ? invert * sensitivity * moveSpeedY : 0.0;
               lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX);
               lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY);
               mouseXMoveTick = 0.0;
               mouseYMoveTick = 0.0;
               MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
            } else if (AircraftArmamentClient.isSightActive(podAircraft)) {
               sightMouse = true;
               speedX = 0.0;
               speedY = 0.0;
               lerpSpeedX = 0.0;
               lerpSpeedY = 0.0;
               mouseXMoveTick = 0.0;
               mouseYMoveTick = 0.0;
               MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
            } else {
               if (sightMouse) {
                  sightMouse = false;
                  this.resetMouseSampling();
               }

               boolean podActivex = AircraftArmamentClient.sensorView(podAircraft);
               if (legacyPodOwner == null || legacyPodOwner == podAircraft && podActivex) {
                  if (podActivex && podAircraft != null && !podAircraft.isFixedWingFlightVehicle()) {
                     legacyPodOwner = podAircraft;
                     Vec2 axes = AircraftArmamentClient.INSTANCE.legacyPodAxes(podAircraft);
                     speedX = 0.0;
                     speedY = 0.0;
                     lerpSpeedX = 0.0;
                     lerpSpeedY = 0.0;
                     mouseXMoveTick = 0.0;
                     mouseYMoveTick = 0.0;
                     MinecraftUtil.sendPacketToServer(new MouseMoveMessage(axes.x, axes.y));
                  } else {
                     Entity stack = player.getVehicle();
                     VehicleEntity heldFreeCameraVehicle = stack instanceof VehicleEntity ? (VehicleEntity)stack : null;
                     if (heldFreeCameraVehicle != null && VehicleFreeCameraController.isActive((Player)player)) {
                        if (heldFreeCameraVehicle.usesPilotIntentSteering()) {
                           FixedWingMouseAimInput.INSTANCE.clear((Player)player);
                        }

                        boolean isAircraftOperator = Intrinsics.areEqual(player, heldFreeCameraVehicle.getFirstPassenger())
                           && (
                              heldFreeCameraVehicle.getVehicleType() == VehicleType.AIRPLANE
                                 || heldFreeCameraVehicle.getVehicleType() == VehicleType.HELICOPTER
                           );
                        int invert = isAircraftOperator && ControlConfig.INVERT_AIRCRAFT_CONTROL.get() ? -1 : 1;
                        double sensitivity = heldFreeCameraVehicle.getMouseSensitivity();
                        speedX = sensitivity * moveSpeedX * (ClientEventHandler.zoomVehicle ? 0.3 : 1.0);
                        speedY = invert * sensitivity * moveSpeedY * (ClientEventHandler.zoomVehicle ? 0.4 : 1.0);
                        lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX);
                        lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY);
                        if (isAircraftOperator && !heldFreeCameraVehicle.isFixedWingFlightVehicle()) {
                           MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
                        }
                     } else {
                        ItemStack stackx = player.getMainHandItem();
                        if (stackx.is((Item)ModItems.MONITOR.get())
                           && stackx.getOrCreateTag().getBoolean("Using")
                           && stackx.getOrCreateTag().getBoolean("Linked")) {
                           Level var10000 = player.level();
                           Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
                           String var10001 = stackx.getOrCreateTag().getString("LinkedDrone");
                           Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
                           DroneEntity var27 = EntityFindUtil.findDrone(var10000, var10001);
                           if (var27 != null) {
                              DroneEntity drone = var27;
                              FixedWingMouseAimInput.INSTANCE.clear((Player)player);
                              speedX = drone.getMouseSensitivity() / ClientEventHandler.droneFovLerp * moveSpeedX;
                              speedY = drone.getMouseSensitivity() / ClientEventHandler.droneFovLerp * moveSpeedY;
                              lerpSpeedX = Mth.lerp(0.3, lerpSpeedX, speedX);
                              lerpSpeedY = Mth.lerp(0.3, lerpSpeedY, speedY);
                              if (MinecraftUtil.getNotInGame()) {
                                 MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
                              } else {
                                 MinecraftUtil.sendPacketToServer(new MouseMoveMessage(lerpSpeedX, lerpSpeedY));
                              }
                           }
                        } else {
                           Entity vehicle = player.getVehicle();
                           if (vehicle instanceof VehicleEntity
                              && ((VehicleEntity)vehicle).usesPilotIntentSteering()
                              && ((VehicleEntity)vehicle).getSeatIndex((Entity)player) == 0) {
                              FixedWingMouseAimInput.INSTANCE.tick((Player)player, (VehicleEntity)vehicle);
                              speedX = 0.0;
                              speedY = 0.0;
                              lerpSpeedX = 0.0;
                              lerpSpeedY = 0.0;
                              mouseXMoveTick = 0.0;
                              mouseYMoveTick = 0.0;
                           } else {
                              FixedWingMouseAimInput.clear$default(FixedWingMouseAimInput.INSTANCE, null, 1, null);
                              if (vehicle instanceof VehicleEntity
                                 && Intrinsics.areEqual(player, ((VehicleEntity)vehicle).getFirstPassenger())
                                 && (
                                    ((VehicleEntity)vehicle).getVehicleType() == VehicleType.AIRPLANE
                                       || ((VehicleEntity)vehicle).getVehicleType() == VehicleType.HELICOPTER
                                 )) {
                                 int y = 1;
                                 if (!((VehicleEntity)vehicle).isFixedWingFlightVehicle() && (Boolean)ControlConfig.INVERT_AIRCRAFT_CONTROL.get()) {
                                    y = -1;
                                 }

                                 double sensitivity = ((VehicleEntity)vehicle).getMouseSensitivity();
                                 speedX = sensitivity * moveSpeedX * (ClientEventHandler.zoomVehicle ? 0.3 : 1.0);
                                 speedY = y * sensitivity * moveSpeedY * (ClientEventHandler.zoomVehicle ? 0.4 : 1.0);
                                 mouseXMoveTick = Mth.lerp(0.1, mouseXMoveTick, speedX);
                                 mouseYMoveTick = Mth.lerp(0.1, mouseYMoveTick, speedY);
                                 if (((VehicleEntity)vehicle).getVehicleType() == VehicleType.AIRPLANE) {
                                    lerpSpeedX = AircraftMouseFilter.INSTANCE.advance(lerpSpeedX, speedX, mouseXMoveTick, 0.006, 0.12);
                                    lerpSpeedY = AircraftMouseFilter.INSTANCE.advance(lerpSpeedY, speedY, mouseYMoveTick, 0.005, 0.12);
                                 } else {
                                    lerpSpeedX = AircraftMouseFilter.INSTANCE.advance(lerpSpeedX, speedX * 0.5, mouseXMoveTick, 0.0045, 0.1);
                                    lerpSpeedY = AircraftMouseFilter.INSTANCE.advance(lerpSpeedY, speedY * 0.5, mouseYMoveTick, 0.0035, 0.1);
                                 }

                                 double i = 0.0;
                                 if (((VehicleEntity)vehicle).getRoll() < 0.0F) {
                                    i = 1.0;
                                 } else if (((VehicleEntity)vehicle).getRoll() > 0.0F) {
                                    i = -1.0;
                                 }

                                 if (Mth.abs(((VehicleEntity)vehicle).getRoll()) > 90.0F) {
                                    i *= 1 - (Mth.abs(((VehicleEntity)vehicle).getRoll()) - 90) / 90;
                                 }

                                 if (MinecraftUtil.getNotInGame()) {
                                    MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
                                 } else if (!ClientEventHandler.isFreeCam((Player)player)) {
                                    if (MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
                                       if (((VehicleEntity)vehicle).computed().getEngineType() != EngineType.TOM6) {
                                          MinecraftUtil.sendPacketToServer(
                                             new MouseMoveMessage(
                                                (1 - Math.abs(((VehicleEntity)vehicle).getRoll()) / 90) * lerpSpeedX
                                                   + Math.abs(((VehicleEntity)vehicle).getRoll()) / 90 * lerpSpeedY * i,
                                                (1 - Math.abs(((VehicleEntity)vehicle).getRoll()) / 90) * lerpSpeedY
                                                   + Math.abs(((VehicleEntity)vehicle).getRoll()) / 90
                                                      * lerpSpeedX
                                                      * (((VehicleEntity)vehicle).getRoll() < 0.0F ? -1.0 : 1.0)
                                             )
                                          );
                                       }
                                    } else {
                                       MinecraftUtil.sendPacketToServer(new MouseMoveMessage(lerpSpeedX, lerpSpeedY));
                                    }
                                 } else {
                                    MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  legacyPodOwner = null;
                  this.resetMouseSampling();
                  MinecraftUtil.sendPacketToServer(new MouseMoveMessage(0.0, 0.0));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_handleClientTick_2(@NotNull ComputeCameraAngles event) {
      INSTANCE.handleClientTick(event);
   }

   public final void handleClientTick(@NotNull ComputeCameraAngles event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!AircraftSensorRenderPass.active()) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (MinecraftUtil.getNotInGame()) {
               freeCameraYaw = 0.0;
               freeCameraPitch = 0.0;
            } else {
               float times = MinecraftUtil.getMc().getDeltaFrameTime();
               if (AircraftTvClient.active()) {
                  if (!MinecraftUtil.getNotInGame()
                     && MinecraftUtil.getMc().isWindowActive()
                     && MinecraftUtil.getMc().mouseHandler.isMouseGrabbed()
                     && !MinecraftUtil.getMc().isPaused()) {
                     AircraftTvClient.applyMouseDelta(0.2 * times * lerpSpeedX, 0.15 * times * lerpSpeedY);
                  }
               } else if (VehicleFreeCameraController.isActive((Player)player)) {
                  VehicleFreeCameraController.applyMouseDelta((float)(0.2F * times * lerpSpeedX), (float)(0.15F * times * lerpSpeedY));
               } else if (isLinkedDroneView((Player)player)) {
                  freeCameraYaw = freeCameraYaw - 0.2F * times * lerpSpeedX;
                  freeCameraPitch = freeCameraPitch + 0.15F * times * lerpSpeedY;
               }

               Entity hover = player.getVehicle();
               VehicleEntity vehicle = hover instanceof VehicleEntity ? (VehicleEntity)hover : null;
               boolean var10;
               if (vehicle != null) {
                  int $i$a$_let_ClientMouseHandler$handleClientTick$hover$1 = 0;
                  var10 = vehicle.getVehicleType() == VehicleType.HELICOPTER && vehicle.getHoverMode();
               } else {
                  var10 = false;
               }

               boolean hoverx = var10;
               if (!VehicleFreeCameraController.hasPresentation((Player)player, vehicle)) {
                  double s = MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON ? 0.6 : 0.2;
                  if (hoverx) {
                     s *= 0.5;
                  }

                  freeCameraYaw = Mth.lerp(s * times, freeCameraYaw, 0.0);
                  freeCameraPitch = Mth.lerp(s * times, freeCameraPitch, 0.0);
               }

               while (freeCameraYaw > 180.0) {
                  freeCameraYaw -= 360;
               }

               while (freeCameraYaw <= -180.0) {
                  freeCameraYaw += 360;
               }

               while (freeCameraPitch > 180.0) {
                  freeCameraPitch -= 360;
               }

               while (freeCameraPitch <= -180.0) {
                  freeCameraPitch += 360;
               }

               custom3pDistanceLerp = Mth.lerp(times, custom3pDistanceLerp, custom3pDistance);
            }
         }
      }
   }

   private final void resetMouseSampling() {
      Vec2 current = MouseMovementHandler.INSTANCE.getMousePos();
      posO = current;
      posN = current;
      speedX = 0.0;
      speedY = 0.0;
      lerpSpeedX = 0.0;
      lerpSpeedY = 0.0;
      mouseXMoveTick = 0.0;
      mouseYMoveTick = 0.0;
   }

   @JvmStatic
   public static final void resetFreeCameraSampling() {
      INSTANCE.resetMouseSampling();
   }

   @JvmStatic
   public static final boolean isLinkedDroneView(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      ItemStack stack = player.getMainHandItem();
      if (!stack.is((Item)ModItems.MONITOR.get())) {
         return false;
      } else {
         CompoundTag tag = stack.getOrCreateTag();
         if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
            Level var10000 = player.level();
            Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
            String var10001 = tag.getString("LinkedDrone");
            Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
            return EntityFindUtil.findDrone(var10000, var10001) != null;
         } else {
            return false;
         }
      }
   }

   @JvmStatic
   public static final int invertY() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         return 1;
      } else {
         LocalPlayer player = var10000;
         Entity var2 = player.getVehicle();
         VehicleEntity var3 = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
         if ((var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null) == null) {
            return 1;
         } else {
            VehicleEntity vehicle = var3;
            if ((vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER)
               && Intrinsics.areEqual(vehicle.getFirstPassenger(), player)) {
               return ControlConfig.INVERT_AIRCRAFT_CONTROL.get() ? -1 : 1;
            } else {
               return 1;
            }
         }
      }
   }

   @JvmStatic
   public static final double changeSensitivity(double original) {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         return original;
      } else {
         LocalPlayer player = var10000;
         if (AircraftTvClient.active()) {
            return 0.0;
         } else if (player.hasEffect((MobEffect)ModMobEffects.SHOCK.get()) && !player.isSpectator()) {
            return 0.0;
         } else {
            ItemStack stack = player.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
               return 0.0;
            } else if (ClientEventHandler.isFreeCam((Player)player)) {
               return 0.0;
            } else if (player.isUsingItem()
               && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())
               && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
               return original / RangesKt.coerceAtLeast(1 + 0.2 * ClientEventHandler.artilleryIndicatorZoom, 0.1);
            } else {
               Entity vehicle = player.getVehicle();
               if (vehicle instanceof VehicleEntity) {
                  Double data = AircraftArmamentClient.sightMagnification((VehicleEntity)vehicle);
                  if (data != null) {
                     double it = data.doubleValue();
                     int $i$a$_let_ClientMouseHandler$changeSensitivity$1 = 0;
                     return original / Math.sqrt(RangesKt.coerceAtLeast(it, 1.0));
                  }
               }

               if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
                  return ((VehicleEntity)vehicle)
                     .getSensitivity(
                        original, ClientEventHandler.zoomVehicle, ((VehicleEntity)vehicle).getSeatIndex((Entity)player), ((VehicleEntity)vehicle).onGround()
                     );
               } else {
                  if (stack.getItem() instanceof GunItem) {
                     GunData.Companion var11 = GunData.Companion;
                     Intrinsics.checkNotNull(stack);
                     GunData data = GunData.Companion.from$default(var11, stack, null, 2, null);
                     int customSens = data.sensitivity.get();
                     if (!player.getMainHandItem().isEmpty() && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
                        return original
                           / RangesKt.coerceAtLeast(1 + 0.2 * (data.zoom() - 0.3 * customSens) * ClientEventHandler.zoomTime, 0.1)
                           * (((Number)ControlConfig.MOUSE_SENSITIVITY.get()).floatValue() / 100.0F);
                     }
                  }

                  return original;
               }
            }
         }
      }
   }
}
