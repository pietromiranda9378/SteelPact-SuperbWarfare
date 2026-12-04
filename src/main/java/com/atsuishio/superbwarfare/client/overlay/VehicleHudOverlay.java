package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient;
import com.atsuishio.superbwarfare.client.VehicleHudScaleController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltFamily;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltProfile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@OnlyIn(Dist.CLIENT)
public final class VehicleHudOverlay extends CommonOverlay {
   @NotNull
   public static final VehicleHudOverlay INSTANCE = new VehicleHudOverlay();
   @NotNull
   private static final ResourceLocation ARMOR = Mod.Companion.loc("textures/overlay/vehicle/base/armor.png");
   @NotNull
   private static final ResourceLocation ENERGY = Mod.Companion.loc("textures/overlay/vehicle/base/energy.png");
   @NotNull
   private static final ResourceLocation VALUE_BAR = Mod.Companion.loc("textures/overlay/vehicle/base/value_bar.png");
   @NotNull
   private static final ResourceLocation VALUE_FRAME = Mod.Companion.loc("textures/overlay/vehicle/base/value_frame.png");
   @NotNull
   private static final ResourceLocation DRIVER = Mod.Companion.loc("textures/overlay/vehicle/base/driver.png");
   @NotNull
   private static final ResourceLocation PASSENGER = Mod.Companion.loc("textures/overlay/vehicle/base/passenger.png");
   @NotNull
   private static final ResourceLocation HIT_MARKER = Mod.Companion.loc("textures/overlay/crosshair/hit_marker.png");
   @NotNull
   private static final ResourceLocation HIT_MARKER_VEHICLE = Mod.Companion.loc("textures/overlay/crosshair/hit_marker_vehicle.png");
   @NotNull
   private static final ResourceLocation HEADSHOT_MARKER = Mod.Companion.loc("textures/overlay/crosshair/headshot_marker.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_1 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_1.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_2 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_2.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_3 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_3.png");
   @NotNull
   private static final ResourceLocation KILL_MARKER_4 = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_4.png");

   private VehicleHudOverlay() {
      super("vehicle_hud");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      VehicleHudScaleController.INSTANCE.sync((Player)$this$render.getPlayer());
      if (this.shouldRenderHud((Player)$this$render.getPlayer())) {
         Entity entity = $this$render.getPlayer().getVehicle();
         if (entity instanceof VehicleEntity) {
            PoseStack poseStack = $this$render.getGuiGraphics().pose();
            poseStack.pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(VehicleHudOverlay::render$lambda$0);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (!Intrinsics.areEqual(((VehicleEntity)entity).computed().getHudType(), "@Land")) {
               int compatHeight = this.getArmorPlateCompatHeight((Player)$this$render.getPlayer());
               if (((VehicleEntity)entity).isOperationalPowerLimited() && ((VehicleEntity)entity).hasEnergyStorage()) {
                  float energy = ((VehicleEntity)entity).getEnergy();
                  float maxEnergy = ((VehicleEntity)entity).getMaxEnergy();
                  RenderHelper.preciseBlit(
                     $this$render.getGuiGraphics(),
                     ENERGY,
                     10.0F,
                     $this$render.getScreenHeight() - 22 - compatHeight,
                     100.0F,
                     0.0F,
                     0.0F,
                     8.0F,
                     8.0F,
                     8.0F,
                     8.0F
                  );
                  RenderHelper.preciseBlit(
                     $this$render.getGuiGraphics(),
                     VALUE_FRAME,
                     20.0F,
                     $this$render.getScreenHeight() - 21 - compatHeight,
                     100.0F,
                     0.0F,
                     0.0F,
                     60.0F,
                     6.0F,
                     60.0F,
                     6.0F
                  );
                  RenderHelper.preciseBlit(
                     $this$render.getGuiGraphics(),
                     VALUE_BAR,
                     20.0F,
                     $this$render.getScreenHeight() - 21 - compatHeight,
                     100.0F,
                     0.0F,
                     0.0F,
                     (int)(60 * energy / maxEnergy),
                     6.0F,
                     60.0F,
                     6.0F
                  );
               }

               int $i$a$_run_VehicleHudOverlay$render$2 = 0;
               float health = ((VehicleEntity)entity).getHealth();
               float maxHealth = ((VehicleEntity)entity).getMaxHealth();
               RenderHelper.preciseBlit(
                  $this$render.getGuiGraphics(), ARMOR, 10.0F, $this$render.getScreenHeight() - 13 - compatHeight, 100.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F
               );
               RenderHelper.preciseBlit(
                  $this$render.getGuiGraphics(),
                  VALUE_FRAME,
                  20.0F,
                  $this$render.getScreenHeight() - 12 - compatHeight,
                  100.0F,
                  0.0F,
                  0.0F,
                  60.0F,
                  6.0F,
                  60.0F,
                  6.0F
               );
               RenderHelper.preciseBlit(
                  $this$render.getGuiGraphics(),
                  VALUE_BAR,
                  20.0F,
                  $this$render.getScreenHeight() - 12 - compatHeight,
                  100.0F,
                  0.0F,
                  0.0F,
                  (int)(60 * health / maxHealth),
                  6.0F,
                  60.0F,
                  6.0F
               );
            }

            if (AircraftDamageSections.segmented((VehicleEntity)entity)) {
               AircraftModuleHud.INSTANCE
                  .render($this$render.getGuiGraphics(), (VehicleEntity)entity, $this$render.getScreenWidth(), $this$render.getScreenHeight());
            }

            this.renderWeaponInfo($this$render.getGuiGraphics(), (VehicleEntity)entity, $this$render.getScreenWidth(), $this$render.getScreenHeight());
            this.renderGroundSpeed(
               $this$render.getGuiGraphics(),
               (VehicleEntity)entity,
               $this$render.getPartialTick(),
               $this$render.getScreenWidth(),
               $this$render.getScreenHeight()
            );
            this.renderGroundZero($this$render.getGuiGraphics(), (VehicleEntity)entity, $this$render.getScreenWidth(), $this$render.getScreenHeight());
            this.renderPassengerInfo($this$render.getGuiGraphics(), (VehicleEntity)entity, $this$render.getScreenWidth(), $this$render.getScreenHeight());
            this.renderOpticalZoomInfo(
               $this$render.getGuiGraphics(),
               (Player)$this$render.getPlayer(),
               (VehicleEntity)entity,
               $this$render.getScreenWidth(),
               $this$render.getScreenHeight()
            );
            poseStack.popPose();
         }
      }
   }

   private final void renderGroundSpeed(GuiGraphics guiGraphics, VehicleEntity vehicle, float partialTick, int screenWidth, int screenHeight) {
      if (Intrinsics.areEqual(vehicle.computed().getHudType(), "@Land")) {
         GroundVehicleStatusHud.INSTANCE.render(guiGraphics, vehicle, partialTick, screenWidth, screenHeight);
      }
   }

   private final void renderGroundZero(GuiGraphics guiGraphics, VehicleEntity vehicle, int screenWidth, int screenHeight) {
      if (Intrinsics.areEqual(vehicle.computed().getHudType(), "@Land")) {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 != null) {
            LocalPlayer player = var10000;
            String key = ModKeyMappings.VEHICLE_CYCLE_SIGHT_ZERO.getKey().getDisplayName().getString();
            int seat = vehicle.getSeatIndex((Entity)player);
            String var21;
            if (VehicleLaserRangefinder.INSTANCE.enabled(vehicle, seat, vehicle.getSelectedWeapon(seat))) {
               VehicleGeometricZeroDistanceClient.ActiveFcsView state = VehicleGeometricZeroDistanceClient.activeFcsState((Player)player);
               if ((state != null ? state.getStatus() : null) == VehicleGeometricZeroWireStatus.SOLUTION) {
                  Double var19 = state.getMeasuredRangeBlocks();
                  if (var19 == null) {
                     return;
                  }

                  Double var12 = var19;
                  double it = var12.doubleValue();
                  int $i$a$_takeIf_VehicleHudOverlay$renderGroundZero$text$distance$1 = 0;
                  Double var20 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0 ? var12 : null;
                  if (var20 == null) {
                     return;
                  }

                  double distance = var20;
                  var21 = "[" + key + "] Zero " + FormatTool.format1DZ$default(distance, null, 2, null) + " m";
               } else {
                  VehicleGeometricZeroWireStatus var22 = state != null ? state.getStatus() : null;
                  switch (var22 == null ? -1 : VehicleHudOverlay.WhenMappings.$EnumSwitchMapping$0[var22.ordinal()]) {
                     case 1:
                        var21 = "[" + key + "] LRF: no return";
                        break;
                     case 2:
                        var21 = "[" + key + "] LRF: no ballistic solution";
                        break;
                     default:
                        var21 = "[" + key + "] Laser rangefinder";
                  }
               }
            } else {
               Integer var23 = VehicleGeometricZeroDistanceClient.activeDistance((Player)player);
               if (var23 == null) {
                  return;
               }

               int var18 = var23;
               var21 = "[" + key + "] Zero " + var18;
            }

            String text = var21;
            this.drawBounded(
               guiGraphics,
               text,
               12,
               GroundVehicleStatusHud.auxiliaryY(screenHeight, 1),
               GroundVehicleStatusHud.textWidth(screenWidth),
               vehicle.getHudColor(),
               VehicleHudOverlay.HudTextAlign.LEFT
            );
         }
      }
   }

   private final void renderOpticalZoomInfo(GuiGraphics guiGraphics, Player player, VehicleEntity vehicle, int screenWidth, int screenHeight) {
      VehicleOpticalZoomView var10000 = VehicleOpticalZoomController.activeView(player);
      if (var10000 != null) {
         VehicleOpticalZoomView zoom = var10000;
         MutableComponent text = Component.literal("ZOOM " + FormatTool.format1DZ(zoom.getMagnification(), "×"));
         if (Intrinsics.areEqual(vehicle.computed().getHudType(), "@Land")) {
            String var10002 = text.getString();
            Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
            this.drawBounded(
               guiGraphics,
               var10002,
               12,
               GroundVehicleStatusHud.auxiliaryY(screenHeight, 3),
               GroundVehicleStatusHud.textWidth(screenWidth),
               vehicle.getHudColor(),
               VehicleHudOverlay.HudTextAlign.LEFT
            );
         } else {
            Font font = Minecraft.getInstance().font;
            int x = (screenWidth - font.width((FormattedText)text)) / 2;
            guiGraphics.drawString(font, (Component)text, x, screenHeight - 42, vehicle.getHudColor(), true);
         }
      }
   }

   private final boolean shouldRenderHud(Player player) {
      return player == null ? false : !player.isSpectator() && player.getVehicle() instanceof VehicleEntity;
   }

   private final int getArmorPlateCompatHeight(Player player) {
      ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
      if (Intrinsics.areEqual(stack, ItemStack.EMPTY)) {
         return 0;
      } else {
         if (stack.getTag() != null) {
            CompoundTag var10000 = stack.getTag();
            Intrinsics.checkNotNull(var10000);
            if (var10000.contains("ArmorPlate")) {
               if (!(Boolean)DisplayConfig.ARMOR_PLATE_HUD.get()) {
                  return 0;
               }

               return 9;
            }
         }

         return 0;
      }
   }

   @JvmStatic
   public static final void renderKillIndicator(@Nullable GuiGraphics guiGraphics, float w, float h) {
      float posX = w / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F));
      float posY = h / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F));
      float rate = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F;
      if (CrossHairOverlay.hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.killIndicator > 0) {
         float posX1 = w / 2.0F - 7.5F - 2 + rate;
         float posY1 = h / 2.0F - 7.5F - 2 + rate;
         float posX2 = w / 2.0F - 7.5F + 2 - rate;
         float posY2 = h / 2.0F - 7.5F + 2 - rate;
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }
   }

   @JvmStatic
   public static final void renderKillIndicatorDynamic(@Nullable GuiGraphics guiGraphics, float posX, float posY) {
      float rate = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F;
      if (CrossHairOverlay.hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }

      if (CrossHairOverlay.killIndicator > 0) {
         float posX1 = posX - 2 + rate;
         float posY1 = posY - 2 + rate;
         float posX2 = posX + 2 - rate;
         float posY2 = posY + 2 - rate;
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
      }
   }

   private final void renderPassengerInfo(GuiGraphics guiGraphics, VehicleEntity vehicle, int w, int h) {
      Font font = Minecraft.getInstance().font;
      List passengers = vehicle.getOrderedPassengers();
      int var7 = passengers.size() + -1;
      int var8 = 0;
      if (0 <= var7) {
         do {
            int index = var8++;
            int i = var7--;
            Entity passenger = (Entity)passengers.get(i);
            boolean ground = Intrinsics.areEqual(vehicle.computed().getHudType(), "@Land");
            int y = ground ? GroundHudLayout.Companion.passengerRowY(h, index) : h - 35 - index * 12;
            ObjectRef name = new ObjectRef();
            name.element = "---";
            if (passenger != null) {
               name.element = passenger.getName().getString();
            }

            if (passenger instanceof Player) {
               CuriosApi.getCuriosInventory((LivingEntity)passenger).ifPresent(VehicleHudOverlay::renderPassengerInfo$lambda$6);
            }

            guiGraphics.drawString(font, ground ? font.plainSubstrByWidth((String)name.element, 72) : (String)name.element, 42, y, 6749952, true);
            String num = "[" + (i + 1) + "]";
            guiGraphics.drawString(font, num, 25 - font.width(num), y, 6749952, true);
            RenderHelper.preciseBlit(guiGraphics, index == passengers.size() - 1 ? DRIVER : PASSENGER, 30.0F, y, 100.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F);
         } while (0 <= var7);
      }
   }

   private final void renderWeaponInfo(GuiGraphics guiGraphics, VehicleEntity vehicle, int w, int h) {
      LocalPlayer var10000 = Minecraft.getInstance().player;
      if (var10000 != null) {
         LocalPlayer player = var10000;
         boolean aircraft = AircraftHudRouting.INSTANCE.isAircraft(vehicle);
         boolean groundScheme = vehicle.usesGroundVehicleWeaponScheme();
         if (VehicleWeaponHudRouting.INSTANCE.independentPanel(groundScheme, vehicle.banHand((LivingEntity)player), aircraft)) {
            VehicleSystemsHud.INSTANCE.ground(guiGraphics, vehicle, (Player)player, w, h, aircraft && !groundScheme);
         }
      }
   }

   private final String displayAmmoName(GunData data) {
      ProjectileBeltProfile belt = data.get(GunProp.PROJECTILE_BELT);
      if (belt != null && belt.isValid()) {
         switch (belt.getFamily()) {
            case RUSSIAN_127:
            case WESTERN_127:
               return "12.7mm Belt";
            case RUSSIAN_COAX_762:
            case WESTERN_COAX_762:
               return "7.62mm Belt";
            case KPVT:
               return this.displayKpvtBeltLabel(belt);
            default:
               String resourceId = belt.getName();
               int $i$a$_takeIf_VehicleHudOverlay$displayAmmoName$1 = 0;
               String consumer = !StringsKt.isBlank(resourceId) ? resourceId : null;
               if (consumer != null) {
                  $i$a$_takeIf_VehicleHudOverlay$displayAmmoName$1 = 0;
                  return INSTANCE.sanitizeDisplayText(INSTANCE.stripDisplayCountSuffix(consumer));
               }
         }
      }

      String selectedName = data.get(GunProp.NAME);
      String baseName = data.getDefault().getName();
      CharSequence var12 = selectedName;
      if (var12 != null && !StringsKt.isBlank(var12) && !Intrinsics.areEqual(selectedName, baseName) && !this.isGenericDescriptor(selectedName)) {
         String var10002 = Component.translatable(selectedName).getString();
         Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
         String translated = this.sanitizeDisplayText(this.stripDisplayCountSuffix(var10002));
         if (!this.isGenericDescriptor(translated)) {
            return translated;
         }
      }

      AmmoConsumer consumer = GunData.selectedAmmoConsumer$default(data, null, 1, null);
      String var10000;
      if (consumer.getType() == AmmoConsumer.AmmoConsumeType.INFINITE) {
         var10000 = "Infinity";
      } else if (consumer.getType() == AmmoConsumer.AmmoConsumeType.ENERGY) {
         var10000 = "Energy";
      } else if (!consumer.stack().isEmpty()) {
         var10000 = consumer.stack().getDescriptionId();
         Intrinsics.checkNotNullExpressionValue(var10000, "getDescriptionId(...)");
         var10000 = var10000.toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
         String resourceId = var10000;
         String display = consumer.stack().getHoverName().getString();
         if (!StringsKt.contains$default(resourceId, "level_", false, 2, null)
            && !StringsKt.contains$default(resourceId, "anti_ground", false, 2, null)
            && !StringsKt.contains$default(resourceId, "large_caliber", false, 2, null)
            && !StringsKt.endsWith$default(resourceId, "_ammo", false, 2, null)
            && !this.isGenericDescriptor(resourceId)
            && !this.isGenericDescriptor(display)) {
            Intrinsics.checkNotNull(display);
            String var9 = this.sanitizeDisplayText(this.stripDisplayCountSuffix(display));
            int $i$a$_takeIf_VehicleHudOverlay$displayAmmoName$3 = 0;
            var10000 = !StringsKt.isBlank(var9) ? var9 : null;
            if (var10000 == null) {
               var10000 = "";
            }
         } else {
            var10000 = "";
         }
      } else {
         var10000 = "";
      }

      return var10000;
   }

   private final String displayWeaponName(GunData data) {
      String var7;
      label44: {
         var7 = data.getDefault().getName();
         if (var7 != null) {
            String var4 = var7;
            int $i$a$_takeIf_VehicleHudOverlay$displayWeaponName$key$1 = 0;
            var7 = !StringsKt.isBlank(var4) ? var4 : null;
            if (var7 != null) {
               break label44;
            }
         }

         var7 = data.get(GunProp.NAME);
      }

      String key = var7;
      if (key != null && !this.isGenericDescriptor(key)) {
         if (this.isKpvtBelt(data) || !Intrinsics.areEqual(key, "weapon.superbwarfare.7_62mm_coax") && !this.isCoaxBelt(data)) {
            String var10002 = Component.translatable(key).getString();
            Intrinsics.checkNotNullExpressionValue(var10002, "getString(...)");
            String translated = this.sanitizeDisplayText(this.stripDisplayCountSuffix(var10002));
            return this.isGenericDescriptor(translated) ? "unavailable" : translated;
         } else {
            return "7.62mm Coax";
         }
      } else {
         return "unavailable";
      }
   }

   private final String loadedAmmoLabel(VehicleEntity vehicle, GunData data) {
      int available = vehicle.getAmmo(data);
      String count = available == Integer.MAX_VALUE ? "∞" : String.valueOf(RangesKt.coerceAtLeast(available, 0));
      if (data.reloading()) {
         return count + " · RELOADING";
      } else {
         int cost = data.get(GunProp.AMMO_COST_PER_SHOOT).intValue();
         return available < cost && data.backupAmmoCount.get() < cost ? count + " · AMMO NEEDED" : count;
      }
   }

   private final String displayKpvtBeltLabel(ProjectileBeltProfile belt) {
      String var10000;
      label38: {
         String var4 = belt.getName();
         int $i$a$_takeIf_VehicleHudOverlay$displayKpvtBeltLabel$authored$1 = 0;
         String var3 = !StringsKt.isBlank(var4) ? var4 : null;
         if (var3 != null) {
            int $i$a$_let_VehicleHudOverlay$displayKpvtBeltLabel$authored$2 = 0;
            var4 = INSTANCE.sanitizeDisplayText(INSTANCE.stripDisplayCountSuffix(var3));
            if (var4 != null) {
               int $i$a$_takeIf_VehicleHudOverlay$displayKpvtBeltLabel$authored$3 = 0;
               String it = !StringsKt.isBlank(var4) ? var4 : null;
               if (it != null) {
                  var10000 = it;
                  break label38;
               }
            }
         }

         var10000 = "Belt";
      }

      String authored = var10000;
      return StringsKt.contains(authored, "14.5", true) ? authored : "14.5mm " + authored;
   }

   private final boolean isKpvtBelt(GunData data) {
      ProjectileBeltProfile var10000 = data.get(GunProp.PROJECTILE_BELT);
      return var10000 != null ? var10000.isKpvtTyped() : false;
   }

   private final boolean isCoaxBelt(GunData data) {
      ProjectileBeltProfile var10000 = data.get(GunProp.PROJECTILE_BELT);
      if (var10000 != null) {
         ProjectileBeltFamily var3 = var10000.getFamily();
         if (var3 != null) {
            ProjectileBeltFamily family = var3;
            return family == ProjectileBeltFamily.RUSSIAN_COAX_762 || family == ProjectileBeltFamily.WESTERN_COAX_762;
         }
      }

      return false;
   }

   private final String sanitizeDisplayText(String value) {
      String result = value;
      int marker = StringsKt.indexOf$default(value, '%', 0, false, 6, null);

      while (marker >= 0 && marker + 3 < result.length()) {
         int cursor = marker + 1;

         while (cursor < result.length() && Character.isDigit(result.charAt(cursor))) {
            cursor++;
         }

         if (cursor > marker + 1 && cursor + 1 < result.length() && result.charAt(cursor) == '$' && Character.isLetter(result.charAt(cursor + 1))) {
            String var10000 = result.substring(0, marker);
            Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
            String var10001 = result.substring(cursor + 2);
            Intrinsics.checkNotNullExpressionValue(var10001, "substring(...)");
            result = StringsKt.trim(var10000 + var10001).toString();
            marker = StringsKt.indexOf$default(result, '%', RangesKt.coerceAtMost(marker, result.length()), false, 4, null);
         } else {
            marker = StringsKt.indexOf$default(result, '%', marker + 1, false, 4, null);
         }
      }

      CharSequence var7 = result;
      Regex var5 = new Regex("\\s+");
      String var6 = " ";
      return StringsKt.trim(var5.replace(var7, var6)).toString();
   }

   private final String stripDisplayCountSuffix(String value) {
      int end = value.length();

      while (end > 0 && CharsKt.isWhitespace(value.charAt(end - 1))) {
         end--;
      }

      if (end < 2) {
         return StringsKt.trim(value).toString();
      } else {
         int digitStart = end;

         while (digitStart > 0 && Character.isDigit(value.charAt(digitStart - 1))) {
            digitStart--;
         }

         if (digitStart == end) {
            return StringsKt.trim(value).toString();
         } else {
            int marker = digitStart;
            if (digitStart > 0 && (value.charAt(digitStart - 1) == 's' || value.charAt(digitStart - 1) == 'S')) {
               marker = digitStart - 1;
            }

            if (marker > 0 && (value.charAt(marker - 1) == 'x' || value.charAt(marker - 1) == 'X' || value.charAt(marker - 1) == 215)) {
               marker--;

               while (marker > 0 && CharsKt.isWhitespace(value.charAt(marker - 1))) {
                  marker--;
               }

               String var10000 = value.substring(0, marker);
               Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
               return StringsKt.trimEnd(var10000).toString();
            } else {
               return StringsKt.trim(value).toString();
            }
         }
      }
   }

   private final boolean isGenericDescriptor(String value) {
      if (value != null) {
         String var10000 = value.toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
         if (var10000 != null) {
            var10000 = StringsKt.replace$default(var10000, '_', ' ', false, 4, null);
            if (var10000 != null) {
               var10000 = StringsKt.replace$default(var10000, '-', ' ', false, 4, null);
               if (var10000 != null) {
                  String normalized = var10000;
                  return StringsKt.contains$default(normalized, "level 2 ap shell", false, 2, null)
                     || StringsKt.contains$default(normalized, "small caliber armor piercing", false, 2, null)
                     || StringsKt.contains$default(normalized, "large caliber armor piercing", false, 2, null)
                     || StringsKt.contains$default(normalized, "medium anti ground missile", false, 2, null)
                     || StringsKt.contains$default(normalized, "small anti ground missile", false, 2, null)
                     || StringsKt.contains$default(normalized, "large anti ground missile", false, 2, null);
               }
            }
         }
      }

      return false;
   }

   private final String displayWeaponLine(GunData data) {
      String platform = this.displayWeaponName(data);
      int $i$a$_let_VehicleHudOverlay$displayWeaponLine$1 = 0;
      String var4 = INSTANCE.displayAmmoName(data);
      int $i$a$_takeIf_VehicleHudOverlay$displayWeaponLine$1$1 = 0;
      String var7 = !StringsKt.isBlank(var4) && !StringsKt.equals(var4, platform, true) ? var4 : null;
      if (var7 != null) {
         int $i$a$_let_VehicleHudOverlay$displayWeaponLine$1$2 = 0;
         var4 = platform + " · " + var7;
         if (var4 != null) {
            return var4;
         }
      }

      return platform;
   }

   private final void drawBounded(GuiGraphics guiGraphics, String text, int anchorX, int y, int maxWidth, int color, VehicleHudOverlay.HudTextAlign align) {
      Font font = Minecraft.getInstance().font;
      int boundedWidth = RangesKt.coerceAtLeast(maxWidth, 1);
      String var10000;
      if (font.width(text) <= boundedWidth) {
         var10000 = text;
      } else {
         String ellipsis = "…";
         int prefixWidth = RangesKt.coerceAtLeast(boundedWidth - font.width(ellipsis), 0);
         var10000 = font.plainSubstrByWidth(text, prefixWidth) + ellipsis;
      }

      String shown = var10000;
      int shownWidth = font.width(shown);

      int drawX = switch (align) {
         case LEFT -> 0;
         case CENTER -> -shownWidth / 2;
         case RIGHT -> -shownWidth;
         default -> throw new NoWhenBranchMatchedException();
      };
      PoseStack pose = guiGraphics.pose();
      pose.pushPose();
      pose.translate(anchorX, y, 0.0F);
      guiGraphics.drawString(font, shown, drawX, 0, color, true);
      pose.popPose();
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final Unit renderPassengerInfo$lambda$5$lambda$3(ObjectRef $name, SlotResult s) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(s, "s");
      if (s.stack().hasCustomHoverName()) {
         $name.element = s.stack().getHoverName().getString();
      }

      return Unit.INSTANCE;
   }

   private static final void renderPassengerInfo$lambda$5$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit renderPassengerInfo$lambda$5(ObjectRef $name, ICuriosItemHandler c) {
      Intrinsics.checkNotNullParameter($name, "$name");
      Intrinsics.checkNotNullParameter(c, "c");
      c.findFirstCurio((Item)ModItems.DOG_TAG.get()).ifPresent(VehicleHudOverlay::renderPassengerInfo$lambda$5$lambda$4);
      return Unit.INSTANCE;
   }

   private static final void renderPassengerInfo$lambda$6(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

      private static enum HudTextAlign {
      LEFT,
      CENTER,
      RIGHT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<VehicleHudOverlay.HudTextAlign> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleHudOverlay.HudTextAlign[] $values() {
         return new VehicleHudOverlay.HudTextAlign[]{LEFT, CENTER, RIGHT};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$2;

      static {
         int[] var0 = new int[VehicleGeometricZeroWireStatus.values().length];

         try {
            var0[VehicleGeometricZeroWireStatus.NO_BLOCK_HIT.ordinal()] = 1;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.NO_SOLUTION.ordinal()] = 2;
         } catch (NoSuchFieldError var10) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[ProjectileBeltFamily.values().length];

         try {
            var0[ProjectileBeltFamily.RUSSIAN_127.ordinal()] = 1;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[ProjectileBeltFamily.WESTERN_127.ordinal()] = 2;
         } catch (NoSuchFieldError var8) {
         }

         try {
            var0[ProjectileBeltFamily.RUSSIAN_COAX_762.ordinal()] = 3;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[ProjectileBeltFamily.WESTERN_COAX_762.ordinal()] = 4;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[ProjectileBeltFamily.KPVT.ordinal()] = 5;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$1 = var0;
         var0 = new int[VehicleHudOverlay.HudTextAlign.values().length];

         try {
            var0[VehicleHudOverlay.HudTextAlign.LEFT.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleHudOverlay.HudTextAlign.CENTER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleHudOverlay.HudTextAlign.RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$2 = var0;
      }
   }
}
