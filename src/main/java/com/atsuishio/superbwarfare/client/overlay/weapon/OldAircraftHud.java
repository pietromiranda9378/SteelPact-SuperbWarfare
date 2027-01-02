package com.atsuishio.superbwarfare.client.overlay.weapon;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.VehicleCcipPresentation;
import com.atsuishio.superbwarfare.client.overlay.AircraftHudRouting;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public final class OldAircraftHud {
   @NotNull
   public static final OldAircraftHud INSTANCE = new OldAircraftHud();
   @NotNull
   public static final String ID = "@OldAircraft";
   private static float lerpVy = 1.0F;
   private static float diffY;
   private static float diffX;
   private static double bombHitPosX;
   private static double bombHitPosY;
   @NotNull
   private static final ResourceLocation BOMB_SCOPE = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope.png");
   @NotNull
   private static final ResourceLocation BOMB_SCOPE_PITCH = Mod.Companion.loc("textures/overlay/vehicle/aircraft/bomb_scope_pitch.png");
   @NotNull
   private static final ResourceLocation HUD_BASE = Mod.Companion.loc("textures/overlay/vehicle/crosshair/old_aircraft_gun.png");
   @NotNull
   private static final ResourceLocation CROSSHAIR_3P = Mod.Companion.loc("textures/overlay/vehicle/crosshair/third_camera.png");
   @NotNull
   private static final ResourceLocation BOMB_RING = Mod.Companion.loc("textures/overlay/crosshair/rex_circle.png");
   private static float mouseX;
   private static float mouseY;
   private static double dis = 512.0;

   private OldAircraftHud() {
   }

   public final double getBombHitPosX() {
      return bombHitPosX;
   }

   public final void setBombHitPosX(double var1) {
      bombHitPosX = var1;
   }

   public final double getBombHitPosY() {
      return bombHitPosY;
   }

   public final void setBombHitPosY(double var1) {
      bombHitPosY = var1;
   }

   @SubscribeEvent
   public static void __sub_onOldAircraftHudClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onOldAircraftHudClientTick(event);
   }

   public final void onOldAircraftHudClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof VehicleEntity) {
               if (Intrinsics.areEqual(((VehicleEntity)vehicle).computed().getHudType(), "@OldAircraft")) {
                  if (!((VehicleEntity)vehicle).isFixedWingFlightVehicle() && ((VehicleEntity)vehicle).getVehicleType() != VehicleType.AIRPLANE) {
                     Vec3 shootPos = ((VehicleEntity)vehicle).getShootPosForHud((Entity)player, 1.0F);
                     BlockHitResult result = player.level()
                        .clip(
                           new ClipContext(
                              shootPos,
                              shootPos.add(((VehicleEntity)vehicle).getShootDirectionForHud((Entity)player, 1.0F).scale(512.0)),
                              Block.VISUAL,
                              Fluid.NONE,
                              (Entity)player
                           )
                        );
                     Vec3 hitPos = result.getLocation();
                     dis = shootPos.distanceTo(hitPos);
                     Entity lookingEntity = ((VehicleEntity)vehicle).getPlayerLookAtEntityOnVehicle((Entity)player, 512.0, 1.0F);
                     if (lookingEntity != null) {
                        dis = shootPos.distanceTo(lookingEntity.position());
                     }
                  }
               }
            }
         }
      }
   }

   public final void render(
      @NotNull VehicleEntity vehicle,
      @NotNull Player player,
      @NotNull ForgeGui gui,
      @NotNull GuiGraphics guiGraphics,
      float partialTick,
      int screenWidth,
      int screenHeight
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(gui, "gui");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      if (vehicle.getSeatIndex((Entity)player) == 0) {
         if (!vehicle.isFixedWingFlightVehicle() && vehicle.getVehicleType() != VehicleType.AIRPLANE) {
            Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
            Vec3 cameraPos = camera.getPosition();
            PoseStack poseStack = guiGraphics.pose();
            GunData var10000 = vehicle.getGunData((Entity)player);
            if (var10000 != null) {
               GunData gunData = var10000;
               poseStack.pushPose();
               boolean bomb = Intrinsics.areEqual(gunData.get(GunProp.CROSSHAIR), "@AirBomb");
               int color = vehicle.getHudColor();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(OldAircraftHud::render$lambda$0);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               lerpVy = (float)Mth.lerp(0.021F * partialTick, lerpVy, vehicle.getDeltaMovement().y() * 20);
               diffY = (float)Mth.lerp(partialTick, diffY, ClientMouseHandler.lerpSpeedX);
               diffX = (float)Mth.lerp(partialTick, diffX, ClientMouseHandler.lerpSpeedY);
               Vec3 shootPos = vehicle.getShootPosForHud((Entity)player, partialTick);
               Vec3 pos = cameraPos.add(vehicle.getViewVector(partialTick).scale(512.0));
               Vec3 posCross = shootPos.add(vehicle.getShootDirectionForHud((Entity)player, partialTick).scale(dis));
               if (bomb) {
                  Vec3 bombHitPosO = ClientEventHandler.bombHitPosO;
                  Vec3 bombHitPos = ClientEventHandler.bombHitPos;
                  double bombHitPosX = Mth.lerp(partialTick, bombHitPosO.x, bombHitPos.x);
                  double bombHitPosY = Mth.lerp(partialTick, bombHitPosO.y, bombHitPos.y);
                  double bombHitPosZ = Mth.lerp(partialTick, bombHitPosO.z, bombHitPos.z);
                  posCross = new Vec3(bombHitPosX, bombHitPosY, bombHitPosZ);
               }

               Intrinsics.checkNotNull(pos);
               Vec3 p = VectorToolKt.worldToScreen(pos);
               Intrinsics.checkNotNull(posCross);
               Vec3 pCross = VectorToolKt.worldToScreen(posCross);
               if (bomb && VehicleCcipPresentation.impactIndicatorsEnabled() && ClientEventHandler.zoomVehicle) {
                  Intrinsics.checkNotNull(posCross);
                  if (VectorToolKt.canSee(posCross)) {
                     float f = Math.min(screenWidth, screenHeight);
                     float f1 = Math.min(screenWidth / f, screenHeight / f);
                     int i = Mth.floor(f * f1);
                     int j = Mth.floor(f * f1);
                     float x = (float)screenWidth / 2;
                     float y = (float)screenHeight / 2;
                     poseStack.pushPose();
                     poseStack.translate(x, y, 0.0F);
                     Component component = vehicle.thirdPersonAmmoComponent(gunData, player);
                     guiGraphics.drawString(MinecraftUtil.getMc().font, component, 25, -11, 1, false);
                     poseStack.popPose();
                     RenderHelper.preciseBlit(guiGraphics, BOMB_SCOPE, x - 1.5F * i, y - 1.5F * j, 0.0F, 0.0F, 3 * i, 3 * j, 3 * i, 3 * j);
                     poseStack.pushPose();
                     poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), x, y, 0.0F);
                     RenderHelper.preciseBlit(
                        guiGraphics, BOMB_SCOPE_PITCH, x - 1.5F * i, y - 1.5F * j - 4 * vehicle.getPitch(partialTick), 0.0F, 0.0F, 3 * i, 3 * j, 3 * i, 3 * j
                     );
                     VehicleHudOverlay.renderKillIndicatorDynamic(
                        guiGraphics, x - 7.5F + (float)(2 * (Math.random() - 0.5F)), y - 7.5F + (float)(2 * (Math.random() - 0.5F))
                     );
                     poseStack.popPose();
                     return;
                  }
               }

               poseStack.pushPose();
               if ((MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) && VectorToolKt.canSee(pos)) {
                  float x = (float)p.x;
                  float y = (float)p.y;
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(OldAircraftHud::render$lambda$1);
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  RenderHelper.blit(poseStack, HUD_BASE, x - 24, y - 18, 0.0F, 0.0F, 48.0F, 48.0F, 48.0F, 48.0F, color);
                  VehicleHudOverlay.renderKillIndicatorDynamic(
                     guiGraphics, x - 7.5F + (float)(2 * (Math.random() - 0.5F)), y - 1.5F + (float)(2 * (Math.random() - 0.5F))
                  );
               }

               poseStack.pushPose();
               if (!AircraftHudRouting.INSTANCE.isAircraft(vehicle) && (!bomb || VehicleCcipPresentation.impactIndicatorsEnabled())) {
                  Intrinsics.checkNotNull(posCross);
                  if (VectorToolKt.canSee(posCross)) {
                     float x = (float)pCross.x;
                     float y = (float)pCross.y;
                     float xCross = x;
                     float yCross = y;
                     if (Intrinsics.areEqual(gunData.get(GunProp.CROSSHAIR), "@AirBomb")) {
                        OldAircraftHud.bombHitPosX = Mth.lerp(0.25 * partialTick, OldAircraftHud.bombHitPosX, x);
                        OldAircraftHud.bombHitPosY = Mth.lerp(0.25 * partialTick, OldAircraftHud.bombHitPosY, y);
                        xCross = (float)OldAircraftHud.bombHitPosX;
                        yCross = (float)OldAircraftHud.bombHitPosY;
                     }

                     if (MinecraftUtil.getMc().options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
                        ResourceLocation cross = CROSSHAIR_3P;
                        float size = 16.0F;
                        if (Intrinsics.areEqual(gunData.get(GunProp.CROSSHAIR), "@AirBomb")) {
                           cross = BOMB_RING;
                           size = 24.0F;
                        } else {
                           mouseX = Mth.lerp(0.1F * partialTick, mouseX, (float)ClientMouseHandler.lerpSpeedX);
                           mouseY = Mth.lerp(0.1F * partialTick, mouseY, (float)ClientMouseHandler.lerpSpeedY);
                           RenderHelper.preciseBlit(guiGraphics, BOMB_RING, xCross - 8 + mouseX, yCross - 8 + mouseY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F);
                        }

                        poseStack.pushPose();
                        poseStack.rotateAround(Axis.ZP.rotationDegrees(vehicle.getRoll(partialTick)), xCross, yCross, 0.0F);
                        poseStack.pushPose();
                        poseStack.translate(xCross, yCross, 0.0F);
                        poseStack.scale(0.75F, 0.75F, 1.0F);
                        float heat = vehicle.getWeaponHeat((LivingEntity)player) / 100.0F;
                        Component component = vehicle.thirdPersonAmmoComponent(gunData, player);
                        guiGraphics.drawString(MinecraftUtil.getMc().font, component, 25, -9, Mth.hsvToRgb(0.0F, heat, 1.0F), false);
                        if (vehicle.hasDecoy()) {
                           if (vehicle.getDecoyReady()) {
                              guiGraphics.drawString(
                                 Minecraft.getInstance().font,
                                 (Component)Component.translatable("tips.superbwarfare.flare.ready")
                                    .append((Component)Component.literal(" [" + ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString() + "]")),
                                 25,
                                 1,
                                 -1,
                                 false
                              );
                           } else {
                              guiGraphics.drawString(
                                 Minecraft.getInstance().font, (Component)Component.translatable("tips.superbwarfare.flare.reloading"), 25, 1, 16711680, false
                              );
                           }
                        }

                        poseStack.popPose();
                        if (Intrinsics.areEqual(gunData.get(GunProp.CROSSHAIR), "@AirBomb")) {
                           RenderHelper.preciseBlit(guiGraphics, cross, xCross - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size);
                        } else {
                           RenderHelper.preciseBlit(guiGraphics, cross, xCross - 0.5F * size, yCross - 0.5F * size, 0.0F, 0.0F, size, size, size, size);
                        }

                        VehicleHudOverlay.renderKillIndicatorDynamic(
                           guiGraphics, xCross - 7.5F + (float)(2 * (Math.random() - 0.5F)), yCross - 7.5F + (float)(2 * (Math.random() - 0.5F))
                        );
                        poseStack.popPose();
                     }
                  }
               }

               poseStack.popPose();
               poseStack.popPose();
            }
         } else {
            AircraftHud.INSTANCE.render(vehicle, player, gui, guiGraphics, partialTick, screenWidth, screenHeight);
         }
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final ShaderInstance render$lambda$1() {
      return GameRenderer.getPositionTexShader();
   }
}
