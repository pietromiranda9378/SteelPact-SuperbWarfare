package com.atsuishio.superbwarfare.event;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSetupState;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient;
import com.atsuishio.superbwarfare.client.VehicleWeaponSlotCycleClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.AircraftChaseCameraOffset;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.client.input.VehicleDismountInput;
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionInput;
import com.atsuishio.superbwarfare.client.screens.VehicleBeltScreen;
import com.atsuishio.superbwarfare.client.screens.WeaponEditScreen;
import com.atsuishio.superbwarfare.compat.CompatHolder;
import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper;
import com.atsuishio.superbwarfare.config.client.ReloadConfig;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekType;
import com.atsuishio.superbwarfare.data.gun.subdata.Perks;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.ItemScreenProvider;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.message.send.AdjustMortarAngleMessage;
import com.atsuishio.superbwarfare.network.message.send.AdjustZoomFovMessage;
import com.atsuishio.superbwarfare.network.message.send.DoubleJumpMessage;
import com.atsuishio.superbwarfare.network.message.send.DroneFireMessage;
import com.atsuishio.superbwarfare.network.message.send.EditMessage;
import com.atsuishio.superbwarfare.network.message.send.FireKeyMessage;
import com.atsuishio.superbwarfare.network.message.send.FireModeMessage;
import com.atsuishio.superbwarfare.network.message.send.InteractMessage;
import com.atsuishio.superbwarfare.network.message.send.ParachuteMessage;
import com.atsuishio.superbwarfare.network.message.send.ReloadMessage;
import com.atsuishio.superbwarfare.network.message.send.SensitivityMessage;
import com.atsuishio.superbwarfare.network.message.send.SetFiringParametersMessage;
import com.atsuishio.superbwarfare.network.message.send.SwitchScopeMessage;
import com.atsuishio.superbwarfare.network.message.send.UnloadMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.minecraftforge.client.event.InputEvent.MouseScrollingEvent;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class ClickEventHandler {
   @NotNull
   public static final ClickEventHandler INSTANCE = new ClickEventHandler();
   @JvmField
   public static boolean switchZoom;
   @Nullable
   private static Key pressedFireInput;
   @Nullable
   private static Key pressedHoldZoomInput;
   @Nullable
   private static Key pressedSwitchZoomInput;
   @NotNull
   private static final ScrollPacketCoalescer pendingScroll = new ScrollPacketCoalescer();

   private ClickEventHandler() {
   }

   private final KeyMapping profileMapping(KeyMapping ordinary, KeyMapping vehicle) {
      return VehicleControlBindings.isActive() ? vehicle : ordinary;
   }

   private final KeyMapping fireMapping() {
      return this.profileMapping(ModKeyMappings.FIRE, ModKeyMappings.VEHICLE_FIRE);
   }

   private final KeyMapping holdZoomMapping() {
      return this.profileMapping(ModKeyMappings.HOLD_ZOOM, ModKeyMappings.VEHICLE_HOLD_ZOOM);
   }

   private final KeyMapping switchZoomMapping() {
      return this.profileMapping(ModKeyMappings.SWITCH_ZOOM, ModKeyMappings.VEHICLE_SWITCH_ZOOM);
   }

   private final KeyMapping reloadMapping() {
      return this.profileMapping(ModKeyMappings.RELOAD, ModKeyMappings.VEHICLE_RELOAD);
   }

   private final KeyMapping cycleAmmoMapping() {
      return this.profileMapping(ModKeyMappings.FIRE_MODE, ModKeyMappings.VEHICLE_CYCLE_AMMO);
   }

   private final KeyMapping changeAmmoForwardMapping() {
      return this.profileMapping(ModKeyMappings.CHANGE_AMMO_FORWARD, ModKeyMappings.VEHICLE_CHANGE_AMMO_FORWARD);
   }

   private final KeyMapping changeAmmoBackwardMapping() {
      return this.profileMapping(ModKeyMappings.CHANGE_AMMO_BACKWARD, ModKeyMappings.VEHICLE_CHANGE_AMMO_BACKWARD);
   }

   private final KeyMapping thermalMapping() {
      return this.profileMapping(ModKeyMappings.ACTIVE_THERMAL_IMAGING, ModKeyMappings.VEHICLE_ACTIVE_THERMAL_IMAGING);
   }

   private final boolean ordinaryMappingMatches(KeyMapping mapping, Key input) {
      return !VehicleControlBindings.shouldSuppress(mapping) && mapping.isActiveAndMatches(input);
   }

   private final Key mouseInput(int button) {
      Key var10000 = Type.MOUSE.getOrCreate(button);
      Intrinsics.checkNotNullExpressionValue(var10000, "getOrCreate(...)");
      return var10000;
   }

   private final Key keyboardInput(net.minecraftforge.client.event.InputEvent.Key event) {
      Key var10000 = InputConstants.getKey(event.getKey(), event.getScanCode());
      Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
      return var10000;
   }

   private final GunData controlledVehicleGunData(Player player) {
      Entity var4 = player.getVehicle();
      VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
      if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         return vehicle.banHand((LivingEntity)player) && vehicle.hasWeapon(seatIndex) ? vehicle.getGunData((Entity)player) : null;
      }
   }

   private final void handleReloadPress() {
      ClientEventHandler.burstFireAmount = 0;
      ClientEventHandler.isEditing = false;
      ClientEventHandler.seekingTime = 0;
      ClientEventHandler.lockOn = false;
      ClientEventHandler.lockingEntity = null;
      ClientEventHandler.seekingEntity = null;
      ClientEventHandler.lockingPos = null;
      MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE);
   }

   private final boolean openBeltMenu(Player player) {
      Entity var4 = player.getVehicle();
      VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
      if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) == null) {
         return false;
      } else {
         VehicleEntity vehicle = var10000;
         if (!VehicleBeltSelection.canEdit(vehicle)) {
            return false;
         } else {
            int seat = vehicle.getSeatIndex((Entity)player);
            if (VehicleBeltSelection.beltGuns(vehicle, seat).isEmpty()) {
               return false;
            } else {
               Minecraft.getInstance().setScreen(new VehicleBeltScreen(vehicle, seat));
               return true;
            }
         }
      }
   }

   private final void handleBeltMenuPress(Player player) {
      Entity var3 = player.getVehicle();
      VehicleEntity var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
      if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) != null) {
         VehicleEntity vehicle = var10000;
         if (!this.openBeltMenu(player)) {
            player.displayClientMessage(
               (Component)Component.literal(VehicleBeltSelection.canEdit(vehicle) ? "No belts to choose for this seat" : "Stop on the ground to change belts"),
               true
            );
         }
      }
   }

   private final void handleCycleAmmoPress(Player player, ItemStack stack) {
      GunData vehicleData = this.controlledVehicleGunData(player);
      if (vehicleData != null) {
         if (vehicleData.get(GunProp.AMMO_CONSUMER).size() > 1) {
            MinecraftUtil.sendPacketToServer(new EditMessage(5, true, true));
         }
      } else if (stack.getItem() instanceof GunItem) {
         MinecraftUtil.sendPacketToServer(new FireModeMessage(false));
      }

      ClientEventHandler.burstFireAmount = 0;
   }

   private final boolean handleBeltSetupInput(Player player, Key input) {
      boolean setup = ModKeyMappings.VEHICLE_BELT_MENU.isActiveAndMatches(input);
      boolean cycle = this.cycleAmmoMapping().isActiveAndMatches(input);
      if (!setup && !cycle) {
         return false;
      } else {
         GunData data = this.controlledVehicleGunData(player);
         VehicleBeltSetupState.Action action = VehicleBeltSetupState.route(
            true,
            Minecraft.getInstance().screen != null,
            setup,
            cycle,
            data != null && !VehicleBeltSelection.belts(data).isEmpty(),
            data != null && VehicleBeltSelection.configured(data)
         );
         if (action != VehicleBeltSetupState.Action.SETUP) {
            return false;
         } else {
            this.handleBeltMenuPress(player);
            return true;
         }
      }
   }

   private final void handleChangeAmmoPress(Player player, ItemStack stack, boolean add) {
      Entity vehicleData = player.getVehicle();
      if (!AircraftArmamentClient.isPodActive(vehicleData instanceof VehicleEntity ? (VehicleEntity)vehicleData : null)) {
         GunData vehicleDatax = this.controlledVehicleGunData(player);
         if (vehicleDatax != null) {
            if (vehicleDatax.get(GunProp.AMMO_CONSUMER).size() > 1) {
               MinecraftUtil.sendPacketToServer(new EditMessage(5, add, true));
               ClientEventHandler.burstFireAmount = 0;
            }
         } else {
            if (stack.getItem() instanceof GunItem) {
               GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
               if (data.get(GunProp.AMMO_CONSUMER).size() > 1) {
                  MinecraftUtil.sendPacketToServer(new EditMessage(5, add, false));
                  ClientEventHandler.burstFireAmount = 0;
               }
            }
         }
      }
   }

   private final void handleThermalPress(Player player) {
      Entity vehicle = player.getVehicle();
      if (vehicle instanceof VehicleEntity veh) {
         int index = veh.getSeatIndex((Entity)player);
         SeatInfo seat = (SeatInfo)CollectionsKt.getOrNull(veh.computed().seats(), index);
         boolean hasThermal = com.atsuishio.superbwarfare.tools.VehicleOpticsPolicy.seatHasThermal(veh, seat);
         if (hasThermal) {
            if (!ClientEventHandler.activeVehicleNvd && !ClientEventHandler.activeThermalImaging) {
               ClientEventHandler.activeVehicleNvd = true;
               ClientEventHandler.activeThermalImaging = false;
               player.playSound((SoundEvent)ModSounds.NIGHT_VISION_ACTIVATE.get());
            } else if (ClientEventHandler.activeVehicleNvd && !ClientEventHandler.activeThermalImaging) {
               ClientEventHandler.activeVehicleNvd = false;
               ClientEventHandler.activeThermalImaging = true;
               player.playSound((SoundEvent)ModSounds.CANNON_ZOOM_IN.get());
            } else {
               ClientEventHandler.activeVehicleNvd = false;
               ClientEventHandler.activeThermalImaging = false;
               player.playSound((SoundEvent)ModSounds.CANNON_ZOOM_OUT.get());
            }
         } else if (com.atsuishio.superbwarfare.tools.VehicleOpticsPolicy.vehicleHasNvd(veh)) {
            ClientEventHandler.activeThermalImaging = false;
            ClientEventHandler.activeVehicleNvd = !ClientEventHandler.activeVehicleNvd;
            if (ClientEventHandler.activeVehicleNvd) {
               player.playSound((SoundEvent)ModSounds.NIGHT_VISION_ACTIVATE.get());
            } else {
               player.playSound((SoundEvent)ModSounds.CANNON_ZOOM_OUT.get());
            }
         }
      } else if (!VehicleControlBindings.isActive()) {
         CuriosApi.getCuriosInventory((LivingEntity)player).ifPresent(_a0 -> ClickEventHandler.handleThermalPress$lambda$2(player, (ICuriosItemHandler)_a0));
      }
   }

   @SubscribeEvent
   public static void __sub_onButtonReleased_1(@NotNull Pre event) {
      INSTANCE.onButtonReleased(event);
   }

   public final void onButtonReleased(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getAction() == 0) {
         Key input = this.mouseInput(event.getButton());
         VehicleDismountInput.handleInput(input, event.getAction());
         VehicleFreeCameraController.handleInput(input, event.getAction());
         VehicleOpticalZoomController.releaseHold(input);
         if (!MinecraftUtil.getNotInGame()) {
            LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
            if (var10000 != null) {
               LocalPlayer player = var10000;
               if (!player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
                  if (Intrinsics.areEqual(input, pressedFireInput)) {
                     this.handleWeaponFireRelease();
                     pressedFireInput = null;
                  }

                  if (Intrinsics.areEqual(input, pressedHoldZoomInput)) {
                     this.handleWeaponZoomRelease();
                     pressedHoldZoomInput = null;
                  } else if (Intrinsics.areEqual(input, pressedSwitchZoomInput) && !switchZoom) {
                     this.handleWeaponZoomRelease();
                  }

                  if (Intrinsics.areEqual(input, pressedSwitchZoomInput)) {
                     pressedSwitchZoomInput = null;
                  }
               }
            }
         }
      }
   }

   private final boolean cancelFireKey(Player player, ItemStack stack) {
      Entity vehicle = player.getVehicle();
      return stack.getItem() instanceof GunItem
         || stack.is((Item)ModItems.MONITOR.get())
         || stack.is((Item)ModItems.LUNGE_MINE.get())
         || stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())
         || player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())
         || vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).banHand((LivingEntity)player);
   }

   private final boolean cancelZoomKey(Player player, ItemStack stack) {
      Entity vehicle = player.getVehicle();
      return stack.getItem() instanceof GunItem
         || vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).banHand((LivingEntity)player) && !stack.getItem().isEdible();
   }

   @SubscribeEvent
   public static void __sub_onButtonPressed_2(@NotNull Pre event) {
      INSTANCE.onButtonPressed(event);
   }

   public final void onButtonPressed(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (VehicleWeaponSelectionInput.handleInput(this.mouseInput(event.getButton()), event.getAction())) {
         event.setCanceled(true);
      } else if (event.getAction() == 1) {
         Key input = this.mouseInput(event.getButton());
         VehicleDismountInput.handleInput(input, event.getAction());
         VehicleFreeCameraController.handleInput(input, event.getAction());
         if (!MinecraftUtil.getNotInGame()) {
            LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
            if (var10000 != null) {
               LocalPlayer player = var10000;
               if (!player.isSpectator()) {
                  if (player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
                     event.setCanceled(true);
                  } else if (this.handleBeltSetupInput((Player)player, input)) {
                     event.setCanceled(true);
                  } else {
                     ItemStack stack = player.getMainHandItem();
                     int button = event.getButton();
                     KeyMapping fireKey = this.fireMapping();
                     if (fireKey.isActiveAndMatches(input)) {
                        Player var10001 = (Player)player;
                        Intrinsics.checkNotNull(stack);
                        if (this.cancelFireKey(var10001, stack)) {
                           event.setCanceled(true);
                        }
                     }

                     KeyMapping zoomKey = this.holdZoomMapping();
                     if (zoomKey.isActiveAndMatches(input)) {
                        Player var8 = (Player)player;
                        Intrinsics.checkNotNull(stack);
                        if (this.cancelZoomKey(var8, stack)) {
                           event.setCanceled(true);
                        }
                     }

                     if (button == 2) {
                        if (stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                           event.setCanceled(true);
                        }

                        if (stack.is((Item)ModItems.MONITOR.get()) && player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                           event.setCanceled(true);
                        }
                     }

                     if (this.ordinaryMappingMatches(ModKeyMappings.MARK, input)) {
                        if (stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                           MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE);
                        }

                        if (stack.is((Item)ModItems.MONITOR.get()) && player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                           Intrinsics.checkNotNull(stack);
                           this.droneLeftClick(stack, (Player)player);
                        }
                     }

                     if (stack.getItem() instanceof GunItem
                        || player.getVehicle() instanceof VehicleEntity
                        || stack.is((Item)ModItems.MONITOR.get())
                        || stack.is((Item)ModItems.LUNGE_MINE.get())
                        || stack.is(Items.SPYGLASS) && player.isScoping() && player.getOffhandItem().is((Item)ModItems.FIRING_PARAMETERS.get())
                        || stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                        if (fireKey.isActiveAndMatches(input)) {
                           pressedFireInput = input;
                           Player var9 = (Player)player;
                           Intrinsics.checkNotNull(stack);
                           this.handleWeaponFirePress(var9, stack);
                        }

                        if (zoomKey.isActiveAndMatches(input)) {
                           pressedHoldZoomInput = input;
                           Player var10 = (Player)player;
                           Intrinsics.checkNotNull(stack);
                           this.handleWeaponZoomPress(var10, stack);
                           VehicleOpticalZoomController.beginHold((Player)player, input);
                           switchZoom = false;
                        } else if (this.switchZoomMapping().isActiveAndMatches(input)) {
                           pressedSwitchZoomInput = input;
                           Player var11 = (Player)player;
                           Intrinsics.checkNotNull(stack);
                           this.handleWeaponZoomPress(var11, stack);
                           switchZoom = !switchZoom;
                        }
                     }

                     if (this.reloadMapping().isActiveAndMatches(input)) {
                        this.handleReloadPress();
                     }

                     if (this.cycleAmmoMapping().isActiveAndMatches(input)) {
                        Player var12 = (Player)player;
                        Intrinsics.checkNotNull(stack);
                        this.handleCycleAmmoPress(var12, stack);
                     }

                     if (this.changeAmmoForwardMapping().isActiveAndMatches(input)) {
                        Player var13 = (Player)player;
                        Intrinsics.checkNotNull(stack);
                        this.handleChangeAmmoPress(var13, stack, false);
                     }

                     if (this.changeAmmoBackwardMapping().isActiveAndMatches(input)) {
                        Player var14 = (Player)player;
                        Intrinsics.checkNotNull(stack);
                        this.handleChangeAmmoPress(var14, stack, true);
                     }

                     if (this.thermalMapping().isActiveAndMatches(input)) {
                        this.handleThermalPress((Player)player);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopSwing_3(@NotNull InteractionKeyMappingTriggered event) {
      INSTANCE.stopSwing(event);
   }

   public final void stopSwing(@NotNull InteractionKeyMappingTriggered event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (player.getItemInHand(event.getHand()).getItem() instanceof GunItem) {
            event.setSwingHand(false);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onMouseScrolling_4(@NotNull MouseScrollingEvent event) {
      INSTANCE.onMouseScrolling(event);
   }

   public final void onMouseScrolling(@NotNull MouseScrollingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (!MinecraftUtil.getNotInGame()) {
            if (!player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
               ItemStack stack = player.getMainHandItem();
               double scroll = event.getScrollDelta();
               Entity vehicle = player.getVehicle();
               if (vehicle instanceof VehicleEntity && VehicleFreeCameraController.isActive((Player)player)) {
                  if (Intrinsics.areEqual(player, ((VehicleEntity)vehicle).getFirstPassenger())) {
                     ClientMouseHandler.custom3pDistance = AircraftChaseCameraOffset.INSTANCE
                        .freeLookDistance(((VehicleEntity)vehicle).getVehicleType(), ClientMouseHandler.custom3pDistance, event.getScrollDelta());
                  }

                  event.setCanceled(true);
               } else if (VehicleOpticalZoomController.adjustFromScroll((Player)player, scroll)) {
                  event.setCanceled(true);
               } else {
                  if (!Screen.hasShiftDown()
                     && vehicle instanceof VehicleEntity
                     && ((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))
                     && ((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
                     if (ClientEventHandler.switchVehicleWeaponCooldown <= 0) {
                        if (scroll == 0.0) {
                           return;
                        }

                        VehicleWeaponSlotCycleClient.request(VehicleWeaponSlot.SECONDARY, scroll > 0.0 ? -1 : 1);
                        ClientEventHandler.switchVehicleWeaponCooldown = 3;
                     }

                     event.setCanceled(true);
                  }

                  if (stack.getItem() instanceof GunItem && ClientEventHandler.zoom) {
                     GunData.Companion var9 = GunData.Companion;
                     Intrinsics.checkNotNull(stack);
                     GunData data = GunData.Companion.from$default(var9, stack, null, 2, null);
                     if (data.canSwitchScope()) {
                        pendingScroll.addScopeSwitch(scroll);
                     } else if (data.canAdjustZoom() || stack.is((Item)ModItems.MINIGUN.get())) {
                        pendingScroll.addZoomFov(scroll);
                     }

                     event.setCanceled(true);
                  }

                  if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
                     ClientEventHandler.droneFov = RangesKt.coerceIn(ClientEventHandler.droneFov + 0.4 * scroll, 1.0, 6.0);
                     event.setCanceled(true);
                  }

                  if (player.isUsingItem() && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                     ClientEventHandler.artilleryIndicatorCustomZoom = RangesKt.coerceIn(
                        ClientEventHandler.artilleryIndicatorCustomZoom + 0.4 * scroll, -2.0, 6.0
                     );
                     event.setCanceled(true);
                  }

                  Entity looking = TraceTool.findLookingEntity((Entity)player, 6.0);
                  if (looking instanceof MortarEntity && player.isShiftKeyDown()) {
                     pendingScroll.addMortarAngle(scroll);
                     event.setCanceled(true);
                  }
               }
            }
         }
      }
   }

   public final void clearPendingScroll() {
      pendingScroll.clear();
   }

   @SubscribeEvent
   public static void __sub_flushPendingScroll_5(@NotNull ClientTickEvent event) {
      INSTANCE.flushPendingScroll(event);
   }

   public final void flushPendingScroll(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         ScrollPacketCoalescer.Flush flush = pendingScroll.drain();
         if (!flush.isEmpty() && MinecraftUtil.getLocalPlayer() != null) {
            if (flush.getSwitchScope()) {
               MinecraftUtil.sendPacketToServer(new SwitchScopeMessage(1.0));
            }

            if (flush.getZoomFov() != 0.0) {
               MinecraftUtil.sendPacketToServer(new AdjustZoomFovMessage(flush.getZoomFov()));
            }

            if (flush.getMortarAngle() != 0.0) {
               MinecraftUtil.sendPacketToServer(new AdjustMortarAngleMessage(flush.getMortarAngle()));
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onKeyPressed_6(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      INSTANCE.onKeyPressed(event);
   }

   public final void onKeyPressed(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      Intrinsics.checkNotNullParameter(event, "event");
      int key = event.getKey();
      if (key >= 0) {
         Key input = this.keyboardInput(event);
         if (!VehicleWeaponSelectionInput.handleInput(input, event.getAction())) {
            VehicleDismountInput.handleInput(input, event.getAction());
            VehicleFreeCameraController.handleInput(input, event.getAction());
            if (event.getAction() == 0) {
               VehicleOpticalZoomController.releaseHold(input);
            }

            if (!MinecraftUtil.getNotInGame()) {
               LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
               if (var10000 != null) {
                  LocalPlayer player = var10000;
                  if (!player.isSpectator()) {
                     if (!player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
                        if (event.getAction() != 1 || !this.handleBeltSetupInput((Player)player, input)) {
                           ItemStack stack = player.getMainHandItem();
                           Entity vehicle = player.getVehicle();
                           if (event.getAction() == 1) {
                              if (ModKeyMappings.VEHICLE_SWITCH_PRIMARY.isActiveAndMatches(input)) {
                                 VehicleWeaponSlotCycleClient.request$default(VehicleWeaponSlot.PRIMARY, 0, 2, null);
                              }

                              if (ModKeyMappings.VEHICLE_CYCLE_SIGHT_ZERO.isActiveAndMatches(input)) {
                                 VehicleGeometricZeroDistanceClient.requestCycle((Player)player);
                              }

                              if (this.thermalMapping().isActiveAndMatches(input)) {
                                 this.handleThermalPress((Player)player);
                              }

                              KeyMapping var10001 = Minecraft.getInstance().options.keyJump;
                              Intrinsics.checkNotNullExpressionValue(var10001, "keyJump");
                              if (this.ordinaryMappingMatches(var10001, input)) {
                                 this.handleDoubleJump((Player)player);
                                 this.handleParachute();
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.CONFIG, input)) {
                                 this.handleConfigScreen((Player)player);
                              }

                              if (this.reloadMapping().isActiveAndMatches(input)) {
                                 this.handleReloadPress();
                              }

                              if (this.cycleAmmoMapping().isActiveAndMatches(input)) {
                                 Player var16 = (Player)player;
                                 Intrinsics.checkNotNull(stack);
                                 this.handleCycleAmmoPress(var16, stack);
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.CHANGE_FIRE_MODE_BACKWARD, input)) {
                                 MinecraftUtil.sendPacketToServer(new FireModeMessage(false));
                                 ClientEventHandler.burstFireAmount = 0;
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.CHANGE_FIRE_MODE_FORWARD, input)) {
                                 MinecraftUtil.sendPacketToServer(new FireModeMessage(true));
                                 ClientEventHandler.burstFireAmount = 0;
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.INTERACT, input)) {
                                 if (stack.getItem() instanceof GunItem) {
                                    KeyMapping.click(MinecraftUtil.getMc().options.keyUse.getKey());
                                 } else if (stack.is((Item)ModItems.MONITOR.get())) {
                                    MinecraftUtil.sendPacketToServer(InteractMessage.INSTANCE);
                                 }
                              }

                              if (this.controlledVehicleGunData((Player)player) == null && stack.getItem() instanceof GunItem) {
                                 GunData.Companion var13 = GunData.Companion;
                                 Intrinsics.checkNotNull(stack);
                                 GunData data = GunData.Companion.from$default(var13, stack, null, 2, null);
                                 if (this.ordinaryMappingMatches(ModKeyMappings.UNLOAD, input)) {
                                    if (data.useBackpackAmmo() || data.ammo.get() + data.virtualAmmo.get() <= 0) {
                                       return;
                                    }

                                    MinecraftUtil.sendPacketToServer(UnloadMessage.INSTANCE);
                                    ClientEventHandler.burstFireAmount = 0;
                                 }
                              }

                              if (this.changeAmmoForwardMapping().isActiveAndMatches(input)) {
                                 Player var17 = (Player)player;
                                 Intrinsics.checkNotNull(stack);
                                 this.handleChangeAmmoPress(var17, stack, false);
                              }

                              if (this.changeAmmoBackwardMapping().isActiveAndMatches(input)) {
                                 Player var18 = (Player)player;
                                 Intrinsics.checkNotNull(stack);
                                 this.handleChangeAmmoPress(var18, stack, true);
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.EDIT_MODE, input)) {
                                 if (stack.getItem() instanceof ItemScreenProvider var14) {
                                    Intrinsics.checkNotNull(stack);
                                    Screen screen = var14.getItemScreen(stack, (Player)player, InteractionHand.MAIN_HAND);
                                    if (screen != null) {
                                       Minecraft.getInstance().setScreen(screen);
                                       if (screen instanceof WeaponEditScreen) {
                                          ClientEventHandler.onOpenEditScreen();
                                       }

                                       return;
                                    }
                                 }

                                 ItemStack offHand = player.getOffhandItem();
                                 if (offHand.getItem() instanceof ItemScreenProvider var15) {
                                    Intrinsics.checkNotNull(offHand);
                                    Screen screen = var15.getItemScreen(offHand, (Player)player, InteractionHand.OFF_HAND);
                                    if (screen != null) {
                                       Minecraft.getInstance().setScreen(screen);
                                       return;
                                    }
                                 }
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.BREATH, input) && !ClientEventHandler.exhaustion && ClientEventHandler.zoom) {
                                 ClientEventHandler.breath = true;
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.SENSITIVITY_INCREASE, input)) {
                                 MinecraftUtil.sendPacketToServer(new SensitivityMessage(true));
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.SENSITIVITY_REDUCE, input)) {
                                 MinecraftUtil.sendPacketToServer(new SensitivityMessage(false));
                              }

                              if (stack.getItem() instanceof GunItem
                                 || vehicle instanceof VehicleEntity
                                 || stack.is((Item)ModItems.MONITOR.get())
                                 || stack.is(Items.SPYGLASS) && player.isScoping() && player.getOffhandItem().is((Item)ModItems.FIRING_PARAMETERS.get())
                                 || stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                                 if (this.fireMapping().isActiveAndMatches(input)) {
                                    pressedFireInput = input;
                                    Player var19 = (Player)player;
                                    Intrinsics.checkNotNull(stack);
                                    this.handleWeaponFirePress(var19, stack);
                                 }

                                 if (this.holdZoomMapping().isActiveAndMatches(input)) {
                                    pressedHoldZoomInput = input;
                                    Player var21 = (Player)player;
                                    Intrinsics.checkNotNull(stack);
                                    this.handleWeaponZoomPress(var21, stack);
                                    VehicleOpticalZoomController.beginHold((Player)player, input);
                                    switchZoom = false;
                                    return;
                                 }

                                 if (this.switchZoomMapping().isActiveAndMatches(input)) {
                                    pressedSwitchZoomInput = input;
                                    Player var20 = (Player)player;
                                    Intrinsics.checkNotNull(stack);
                                    this.handleWeaponZoomPress(var20, stack);
                                    switchZoom = !switchZoom;
                                 }
                              }

                              if (this.ordinaryMappingMatches(ModKeyMappings.MARK, input)) {
                                 if (stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                                    MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE);
                                 }

                                 if (stack.is((Item)ModItems.MONITOR.get()) && player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                                    Intrinsics.checkNotNull(stack);
                                    this.droneLeftClick(stack, (Player)player);
                                 }
                              }
                           } else if (event.getAction() == 0) {
                              if (Intrinsics.areEqual(input, pressedFireInput)) {
                                 this.handleWeaponFireRelease();
                                 pressedFireInput = null;
                              }

                              if (Intrinsics.areEqual(input, pressedHoldZoomInput)) {
                                 this.handleWeaponZoomRelease();
                                 pressedHoldZoomInput = null;
                              } else if (Intrinsics.areEqual(input, pressedSwitchZoomInput) && !switchZoom) {
                                 this.handleWeaponZoomRelease();
                              }

                              if (Intrinsics.areEqual(input, pressedSwitchZoomInput)) {
                                 pressedSwitchZoomInput = null;
                              }

                              if (Intrinsics.areEqual(ModKeyMappings.BREATH.getKey(), input)) {
                                 ClientEventHandler.breath = false;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void handleWeaponFirePress(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      ClientEventHandler.isEditing = false;
      if (!player.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
         Entity vehicle = player.getVehicle();
         if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
            if (((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))) {
               ClientEventHandler.holdFireVehicle = true;
            }
         } else {
            if (stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
               ClientEventHandler.holdingFireKey = true;
            }

            if (stack.is(Items.SPYGLASS) && player.isScoping() && player.getOffhandItem().is((Item)ModItems.FIRING_PARAMETERS.get())) {
               MinecraftUtil.sendPacketToServer(SetFiringParametersMessage.INSTANCE);
            }

            if (stack.is((Item)ModItems.MONITOR.get())) {
               if (player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                  ClientEventHandler.holdingFireKey = true;
               } else {
                  this.droneLeftClick(stack, player);
               }
            }

            if (stack.is((Item)ModItems.LUNGE_MINE.get())) {
               ClientEventHandler.usingLunge = true;
            }

            Item item = stack.getItem();
            if (item instanceof GunItem && ClientEventHandler.clientTimer.getProgress() == 0L && !MinecraftUtil.getNotInGame()) {
               GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
               DefaultGunResource resource = GunResource.compute(stack);
               if (!stack.is((Item)ModItems.BOCEK.get())) {
                  if (!data.meleeOnly()) {
                     if (stack.is((Item)ModItems.QL_1031.get())
                        && Intrinsics.areEqual(GunData.selectedFireModeInfo$default(data, null, 1, null).name, "Hold")
                        && ((GunItem)item).canShoot(data, (Entity)player)) {
                        player.playSound((SoundEvent)ModSounds.QL_1031_CHARGE.get(), 1.0F, 1.0F);
                        ClientEventHandler.shouldPlayDischargeSound = true;
                     }

                     SoundEvent triggerSound = resource.triggerSound;
                     if (triggerSound != null && !data.meleeOnly()) {
                        player.playSound(triggerSound, 1.0F, 1.0F);
                     }
                  }
               } else {
                  ClientEventHandler.bowPower = 0.0;
                  ClientEventHandler.holdingFireKey = true;
                  player.setSprinting(false);
                  if (data.hasEnoughAmmoToShoot((Entity)player)) {
                     return;
                  }
               }

               if (data.useBackpackAmmo() || data.meleeOnly() || data.hasEnoughAmmoToShoot((Entity)player) || data.reload.time() != 0) {
                  MinecraftUtil.sendPacketToServer(new FireKeyMessage(0, ClientEventHandler.bowPower, ClientEventHandler.zoom));
                  if (ClientEventHandler.drawTime < 0.01) {
                     FireMode fireMode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode;
                     if (fireMode == FireMode.BURST) {
                        if (ClientEventHandler.burstFireAmount == 0) {
                           ClientEventHandler.noSprintTicks = 8.0F;
                           player.setSprinting(false);
                           ClientEventHandler.burstFireAmount = data.get(GunProp.BURST_AMOUNT).intValue();
                        }
                     } else if (fireMode == FireMode.SEMI && ClientEventHandler.burstFireAmount == 0) {
                        ClientEventHandler.noSprintTicks = 3.0F;
                        player.setSprinting(false);
                        ClientEventHandler.burstFireAmount = 1;
                     }

                     ClientEventHandler.holdingFireKey = true;
                     player.setSprinting(false);
                  }
               } else if ((Boolean)ReloadConfig.LEFT_CLICK_RELOAD.get()) {
                  MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE);
                  ClientEventHandler.burstFireAmount = 0;
                  ClientEventHandler.seekingTime = 0;
                  ClientEventHandler.lockOn = false;
                  ClientEventHandler.lockingEntity = null;
                  ClientEventHandler.seekingEntity = null;
                  ClientEventHandler.lockingPos = null;
               }
            }
         }
      }
   }

   public final void handleWeaponFireRelease() {
      MinecraftUtil.sendPacketToServer(new FireKeyMessage(1, ClientEventHandler.bowPower, ClientEventHandler.zoom));
      ClientEventHandler.bowPull = false;
      ClientEventHandler.holdingFireKey = false;
      ClientEventHandler.holdFireVehicle = false;
      ClientEventHandler.isEditing = false;
      ClientEventHandler.customRpm = 0;
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (!player.isSpectator()) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is((Item)ModItems.BOCEK.get())) {
               MinecraftUtil.sendPacketToServer(ReloadMessage.INSTANCE);
            }

            if (stack.getItem() instanceof GunItem) {
               GunData.Companion var5 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var5, stack, null, 2, null);
               FireMode fireMode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode;
               if (fireMode != FireMode.BURST) {
                  ClientEventHandler.burstFireAmount = 0;
               }

               if (data.get(GunProp.SEEK_TYPE) == SeekType.HOLD_FIRE) {
                  ClientEventHandler.stopWeaponSeekSound((Player)Minecraft.getInstance().player);
               }
            }
         }
      }
   }

   public final void handleWeaponZoomPress(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      ClientEventHandler.isEditing = false;
      Entity vehicle = player.getVehicle();
      if (vehicle instanceof VehicleEntity
         && ((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))
         && ((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
         ClientEventHandler.zoomVehicle = true;
      } else if (stack.getItem() instanceof GunItem) {
         if (GunResource.compute(stack).canZoom) {
            GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
            ClientEventHandler.zoom = true;
            short level = data.perk.getLevel(ModPerks.INTELLIGENT_CHIP);
            if (level > 0 && ClientEventHandler.lockedEntity == null) {
               Entity var7;
               label27: {
                  Perks var10000 = data.perk;
                  Object var10001 = ModPerks.PHASE_PENETRATING_BULLET.get();
                  Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                  if (!var10000.has((Perk)var10001)) {
                     Perks var6 = data.perk;
                     var10001 = ModPerks.BEAST_BULLET.get();
                     Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                     if (!var6.has((Perk)var10001)) {
                        var7 = SeekTool.seekLivingEntity((Entity)player, 32 + (double)8 * (level - 1), 20.0);
                        break label27;
                     }
                  }

                  var7 = SeekTool.seekEntityThroughWall((Entity)player, 32 + (double)8 * (level - 1), 20.0);
               }

               ClientEventHandler.lockedEntity = var7;
            }
         }
      }
   }

   public final void handleWeaponZoomRelease() {
      ClientEventHandler.zoom = false;
      ClientEventHandler.zoomVehicle = false;
      ClientEventHandler.lockedEntity = null;
      ClientEventHandler.stopWeaponSeekSound((Player)Minecraft.getInstance().player);
      ClientEventHandler.breath = false;
   }

   public final void handleDoubleJump(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Level level = player.level();
      double x = player.getX();
      double y = player.getY();
      double z = player.getZ();
      if (level.isLoaded(player.blockPosition())) {
         if (ClientEventHandler.canDoubleJump) {
            player.setDeltaMovement(new Vec3(player.getLookAngle().x, 0.8, player.getLookAngle().z));
            level.playLocalSound(x, y, z, (SoundEvent)ModSounds.DOUBLE_JUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
            MinecraftUtil.sendPacketToServer(DoubleJumpMessage.INSTANCE);
            ClientEventHandler.canDoubleJump = false;
         }
      }
   }

   public final void handleParachute() {
      MinecraftUtil.sendPacketToServer(ParachuteMessage.INSTANCE);
   }

   public final void handleConfigScreen(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (ModList.get().isLoaded("cloth_config")) {
         CompatHolder.INSTANCE.hasMod("cloth_config", ClickEventHandler::handleConfigScreen$lambda$4);
      } else {
         player.displayClientMessage((Component)Component.translatable("tips.superbwarfare.no_cloth_config").withStyle(ChatFormatting.RED), true);
      }
   }

   public final void droneLeftClick(@NotNull ItemStack stack, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
         Level var10000 = player.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         String var10001 = stack.getOrCreateTag().getString("LinkedDrone");
         Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
         DroneEntity var7 = EntityFindUtil.findDrone(var10000, var10001);
         if (var7 == null) {
            return;
         }

         DroneEntity drone = var7;
         Entity lookingEntity = SeekTool.seekLivingEntity(drone, 512.0, 2 / ClientEventHandler.droneFovLerp);
         BlockHitResult result = player.level()
            .clip(new ClipContext(drone.getEyePosition(), drone.getEyePosition().add(drone.getLookAngle().scale(512.0)), Block.OUTLINE, Fluid.NONE, drone));
         Vec3 pos = result.getLocation();
         if (lookingEntity != null && !player.isShiftKeyDown()) {
            pos = lookingEntity.position();
         }

         Vector3f var10002 = pos.toVector3f();
         Intrinsics.checkNotNullExpressionValue(var10002, "toVector3f(...)");
         MinecraftUtil.sendPacketToServer(new DroneFireMessage(var10002));
      }
   }

   private static final Unit handleThermalPress$lambda$2$lambda$0(Player $player, SlotResult it) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(it, "it");
      ClientEventHandler.activeThermalImaging = !ClientEventHandler.activeThermalImaging;
      if (ClientEventHandler.activeThermalImaging) {
         $player.playSound((SoundEvent)ModSounds.NIGHT_VISION_ACTIVATE.get());
      } else {
         $player.playSound((SoundEvent)ModSounds.CANNON_ZOOM_OUT.get());
      }

      return Unit.INSTANCE;
   }

   private static final void handleThermalPress$lambda$2$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit handleThermalPress$lambda$2(Player $player, ICuriosItemHandler it) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter(it, "it");
      it.findFirstCurio((Item)ModItems.THERMAL_IMAGING_GOGGLES.get()).ifPresent(_a0 -> ClickEventHandler.handleThermalPress$lambda$2$lambda$0($player, (SlotResult)_a0));
      return Unit.INSTANCE;
   }

   private static final void handleThermalPress$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   private static final void handleConfigScreen$lambda$4() {
      MinecraftUtil.getMc().setScreen(ClothConfigHelper.INSTANCE.getConfigScreen(null));
   }
}
