package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.flightdisplay.ThirdPersonFlightHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.ArtilleryHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.HelicopterWtHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.OldAircraftHud;
import com.atsuishio.superbwarfare.client.overlay.weapon.PlaneNoseHud;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MathTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(Dist.CLIENT)
public final class VehicleMainWeaponHudOverlay extends CommonOverlay {
   @NotNull
   public static final VehicleMainWeaponHudOverlay INSTANCE = new VehicleMainWeaponHudOverlay();
   @NotNull
   public static final String EMPTY = "@Empty";
   private static float lerpLock = 1.0F;
   @JvmField
   public static boolean lock;
   @NotNull
   private static final ResourceLocation FRAME_GREEN = Mod.Companion.loc("textures/overlay/frame/frame_green.png");
   @NotNull
   private static final ResourceLocation FRAME_TARGET = Mod.Companion.loc("textures/overlay/frame/frame_target.png");
   @NotNull
   private static final ResourceLocation FRAME_TARGET_TRIANGLE = Mod.Companion.loc("textures/overlay/frame/frame_target_triangle.png");
   @NotNull
   private static final ResourceLocation FRAME_LOCK = Mod.Companion.loc("textures/overlay/frame/frame_lock.png");
   @NotNull
   private static final ResourceLocation IND_1 = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind1.png");
   @NotNull
   private static final ResourceLocation IND_2 = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind2.png");
   @NotNull
   private static final ResourceLocation IND_3 = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind3.png");
   @NotNull
   private static final ResourceLocation IND_4 = Mod.Companion.loc("textures/overlay/vehicle/aircraft/locking_ind4.png");
   @NotNull
   private static final ResourceLocation SHOOT_INDICATOR = Mod.Companion.loc("textures/overlay/frame/frame_diamond.png");
   @NotNull
   private static final ResourceLocation BLOCK = Mod.Companion.loc("textures/overlay/misc/block.png");
   @Nullable
   private static List<? extends Entity> entities;

   private VehicleMainWeaponHudOverlay() {
      super("vehicle_main_weapon_hud");
   }

   @Nullable
   public final List<Entity> getEntities() {
      return (List<Entity>)(Object)((List<Entity>)(Object)(entities));
   }

   public final void setEntities(@Nullable List<? extends Entity> var1) {
      entities = var1;
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && !ClientEventHandler.isEditing;
   }

   @SubscribeEvent
   public static void __sub_onVehicleMainWeaponHudOverlayClientTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onVehicleMainWeaponHudOverlayClientTick(event);
   }

   public final void onVehicleMainWeaponHudOverlayClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof VehicleEntity) {
               GunData var9 = ((VehicleEntity)vehicle).getGunData((Entity)player);
               if (var9 != null) {
                  GunData gunData = var9;
                  SeekWeaponInfo var10 = gunData.get(GunProp.SEEK_WEAPON_INFO);
                  if (var10 != null) {
                     SeekWeaponInfo seekInfo = var10;
                     Camera camera = MinecraftUtil.getMc().gameRenderer.getMainCamera();
                     Vec3 var11 = ((VehicleEntity)vehicle).getSeekPos((Entity)player, 1.0F);
                     if (var11 == null) {
                        var11 = camera.getPosition();
                     }

                     Vec3 cameraPos = var11;
                     Vec3 seekVec = ((VehicleEntity)vehicle).getSeekVec((Entity)player, 1.0F);
                     entities = new SeekTool.Builder((Entity)player)
                        .withinRangeSeekWeapon(
                           seekInfo.getSeekRange(), seekInfo.getMaxGuidedRange(), seekInfo.getAffectedByStealthTarget(), seekInfo.getCanGuidedByRadar()
                        )
                        .withinAngle(cameraPos, seekVec, seekInfo.getSeekAngle())
                        .baseFilter()
                        .heightRange(seekInfo.getMinTargetHeight(), seekInfo.getMaxTargetHeight())
                        .sizeBiggerThan(seekInfo.getMinTargetSize())
                        .smokeFilter()
                        .noVehicle()
                        .noClip()
                        .notFriendly()
                        .buildSeekWeapon(seekInfo.getCanGuidedByRadar());
                  }
               }
            }
         }
      }
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (vehicle instanceof VehicleEntity) {
         boolean aircraft = AircraftHudRouting.INSTANCE.isAircraft((VehicleEntity)vehicle);
         boolean suiteHud = aircraft
            && (
               HelicopterWtHud.render(
                     $this$render.getGuiGraphics(),
                     (VehicleEntity)vehicle,
                     (Player)$this$render.getPlayer(),
                     $this$render.getPartialTick(),
                     $this$render.getScreenWidth(),
                     $this$render.getScreenHeight()
                  )
                  || PlaneNoseHud.render(
                     $this$render.getGuiGraphics(),
                     (VehicleEntity)vehicle,
                     (Player)$this$render.getPlayer(),
                     $this$render.getPartialTick(),
                     $this$render.getScreenWidth(),
                     $this$render.getScreenHeight()
                  )
            );
         if (aircraft && !suiteHud) {
            ThirdPersonFlightHud.render(
               $this$render.getGuiGraphics(),
               (VehicleEntity)vehicle,
               $this$render.getPartialTick(),
               $this$render.getScreenWidth(),
               $this$render.getScreenHeight()
            );
         }

         String type = ((VehicleEntity)vehicle).computed().getHudType();
         if (!Intrinsics.areEqual(type, "@Empty")) {
            GunData gunData = ((VehicleEntity)vehicle).getGunData((Entity)$this$render.getPlayer());
            if (gunData != null || Intrinsics.areEqual(type, "@Aircraft")) {
               PoseStack poseStack = $this$render.getGuiGraphics().pose();
               poseStack.pushPose();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.setShader(VehicleMainWeaponHudOverlay::render$lambda$0);
               RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               if (aircraft && !suiteHud && (!$this$render.isFirstPerson() || !((VehicleEntity)vehicle).isFixedWingFlightVehicle())) {
                  AircraftHud.INSTANCE
                     .renderFlightControls(
                        (VehicleEntity)vehicle,
                        (Player)$this$render.getPlayer(),
                        $this$render.getGuiGraphics(),
                        $this$render.getPartialTick(),
                        $this$render.getScreenWidth(),
                        $this$render.getScreenHeight()
                     );
               }

               if (!suiteHud && AircraftHudRouting.INSTANCE.legacyFlightHud(aircraft, $this$render.isFirstPerson())) {
                  switch (type.hashCode()) {
                     case -1585305545:
                        if (type.equals("@Helicopter")) {
                           HelicopterHud.INSTANCE
                              .render(
                                 (VehicleEntity)vehicle,
                                 (Player)$this$render.getPlayer(),
                                 $this$render.getGui(),
                                 $this$render.getGuiGraphics(),
                                 $this$render.getPartialTick(),
                                 $this$render.getScreenWidth(),
                                 $this$render.getScreenHeight()
                              );
                        }
                        break;
                     case -1415139098:
                        if (type.equals("@Artillery")) {
                           ArtilleryHud.INSTANCE
                              .render(
                                 (VehicleEntity)vehicle,
                                 (Player)$this$render.getPlayer(),
                                 $this$render.getGui(),
                                 $this$render.getGuiGraphics(),
                                 $this$render.getPartialTick(),
                                 $this$render.getScreenWidth(),
                                 $this$render.getScreenHeight()
                              );
                        }
                        break;
                     case -1283513859:
                        if (type.equals("@OldAircraft")) {
                           OldAircraftHud.INSTANCE
                              .render(
                                 (VehicleEntity)vehicle,
                                 (Player)$this$render.getPlayer(),
                                 $this$render.getGui(),
                                 $this$render.getGuiGraphics(),
                                 $this$render.getPartialTick(),
                                 $this$render.getScreenWidth(),
                                 $this$render.getScreenHeight()
                              );
                        }
                        break;
                     case -337163402:
                        if (type.equals("@Aircraft")) {
                           AircraftHud.INSTANCE
                              .render(
                                 (VehicleEntity)vehicle,
                                 (Player)$this$render.getPlayer(),
                                 $this$render.getGui(),
                                 $this$render.getGuiGraphics(),
                                 $this$render.getPartialTick(),
                                 $this$render.getScreenWidth(),
                                 $this$render.getScreenHeight()
                              );
                        }
                        break;
                     case 61466187:
                        if (type.equals("@Land")) {
                           LandVehicleHud.INSTANCE
                              .render(
                                 (VehicleEntity)vehicle,
                                 (Player)$this$render.getPlayer(),
                                 $this$render.getGui(),
                                 $this$render.getGuiGraphics(),
                                 $this$render.getPartialTick(),
                                 $this$render.getScreenWidth(),
                                 $this$render.getScreenHeight()
                              );
                        }
                  }
               }

               SeekWeaponInfo seekInfo = gunData != null ? gunData.get(GunProp.SEEK_WEAPON_INFO) : null;
               if (seekInfo == null) {
                  poseStack.popPose();
               } else {
                  int seekTime = seekInfo.getSeekTime();
                  if (seekInfo.getOnlyLockEntity() && entities != null) {
                     Entity targetEntity = ClientEventHandler.lockingEntityVehicle;
                     Entity nearestEntity = ClientEventHandler.nearestEntityVehicle;
                     List var10000 = entities;
                     Intrinsics.checkNotNull(entities);

                     for (Entity e : (java.lang.Iterable<Entity>)(var10000)) {
                        if (!e.getType().is(ModTags.EntityTypes.DECOY)) {
                           Vec3 pos3 = VectorTool.lerpGetEntityBoundingBoxCenter(e, $this$render.getPartialTick());
                           Entity decoy = TraceTool.findLookDecoy(
                              (Player)$this$render.getPlayer(),
                              $this$render.getCameraPos(),
                              $this$render.getCameraPos().vectorTo(pos3).normalize(),
                              seekInfo.getSeekRange()
                           );
                           if (decoy == null && VectorToolKt.canSee(pos3) && !seekInfo.getOnlyLockBlock()) {
                              Vec3 point = VectorToolKt.worldToScreen(pos3);
                              boolean lockOn = ClientEventHandler.lockOnVehicle && targetEntity != null && e.getId() == targetEntity.getId();
                              int var48 = e.getId();
                              Integer var10001 = ClientEventHandler.seekingEntityVehicle == null
                                 ? (nearestEntity != null ? nearestEntity.getId() : null)
                                 : (ClientEventHandler.seekingEntityVehicle != null ? ClientEventHandler.seekingEntityVehicle.getId() : null);
                              boolean nearest = var10001 != null && var48 == var10001;
                              poseStack.pushPose();
                              float x = (float)point.x;
                              float y = (float)point.y;
                              if (lockOn) {
                                 lock = true;
                                 poseStack.pushPose();
                                 poseStack.translate(x, y, 0.0F);
                                 String str = e.getDisplayName().getString()
                                    + " ["
                                    + FormatTool.format1D(e.distanceTo((Entity)$this$render.getPlayer()))
                                    + "m]";
                                 $this$render.getGuiGraphics()
                                    .drawString($this$render.getMc().font, str, -$this$render.getMc().font.width(str) / 2, -20, 16760191, false);
                                 poseStack.popPose();
                                 RenderHelper.blit(poseStack, FRAME_LOCK, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                 nearestEntity = targetEntity;
                                 if (seekInfo.getCalculateTrajectory()) {
                                    Vec3 var50 = ((VehicleEntity)vehicle).getShootPos((Entity)$this$render.getPlayer(), $this$render.getPartialTick());
                                    Vec3 var51 = VectorTool.lerpGetEntityBoundingBoxCenter(targetEntity, $this$render.getPartialTick());
                                    Vec3 var10002 = targetEntity.getDeltaMovement().scale(1.25);
                                    Intrinsics.checkNotNullExpressionValue(var10002, "scale(...)");
                                    Vec3 shootVector = RangeTool.calculateFiringSolution(
                                          var50,
                                          var51,
                                          var10002,
                                          ((VehicleEntity)vehicle).getProjectileVelocity((Entity)$this$render.getPlayer()),
                                          ((VehicleEntity)vehicle).getProjectileGravity((Entity)$this$render.getPlayer())
                                       )
                                       .normalize();
                                    Vec3 point0 = ((VehicleEntity)vehicle)
                                       .getShootPos((Entity)$this$render.getPlayer(), $this$render.getPartialTick())
                                       .add(
                                          shootVector.scale(
                                             ((VehicleEntity)vehicle)
                                                .getShootPos((Entity)$this$render.getPlayer(), $this$render.getPartialTick())
                                                .distanceTo(VectorTool.lerpGetEntityBoundingBoxCenter(targetEntity, $this$render.getPartialTick()))
                                          )
                                       );
                                    Intrinsics.checkNotNullExpressionValue(point0, "add(...)");
                                    point0 = VectorToolKt.worldToScreen(point0);
                                    if (VectorToolKt.canSee(point0)) {
                                       poseStack.pushPose();
                                       float x0 = (float)point0.x;
                                       float y0 = (float)point0.y;
                                       Vec3 targetHudPos = new Vec3(x, y, 0.0);
                                       Vec3 shootHudPos = new Vec3(x0, y0, 0.0);
                                       RenderHelper.blit(poseStack, SHOOT_INDICATOR, x0 - 12, y0 - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                       poseStack.popPose();
                                       double dis = targetHudPos.distanceTo(shootHudPos);

                                       for (double i = 3.0; i < dis - 3; i += 3.0) {
                                          Vec3 toVec = targetHudPos.vectorTo(shootHudPos).normalize();
                                          Vec3 p0 = targetHudPos.add(toVec.scale(i));
                                          RenderHelper.blit(
                                             poseStack, BLOCK, (float)(p0.x - 0.5), (float)(p0.y - 0.5), 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F
                                          );
                                       }
                                    }
                                 }
                              } else if (nearest && !lock) {
                                 lerpLock = Mth.lerp($this$render.getPartialTick(), lerpLock, ClientEventHandler.seekingTimeVehicle);
                                 float lockTime = RangesKt.coerceIn((seekTime - lerpLock) * (20.0F / seekTime), 0.0F, 20.0F);
                                 if (ClientEventHandler.seekingTimeVehicle > 0) {
                                    RenderHelper.blit(poseStack, IND_1, x - 12, y - 12 - lockTime, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                    RenderHelper.blit(poseStack, IND_2, x - 12, y - 12 + lockTime, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                    RenderHelper.blit(poseStack, IND_3, x - 12 - lockTime, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                    RenderHelper.blit(poseStack, IND_4, x - 12 + lockTime, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                                 }

                                 if (ClientEventHandler.seekingTimeVehicle == 0) {
                                    poseStack.pushPose();
                                    poseStack.translate(x, y, 0.0F);
                                    String string = "[" + ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString() + "]";
                                    int width = $this$render.getMc().font.width(string);
                                    $this$render.getGuiGraphics().drawString($this$render.getMc().font, string, -width / 2, 10, 16760191, false);
                                    poseStack.popPose();
                                 }

                                 poseStack.pushPose();
                                 poseStack.translate(x, y, 0.0F);
                                 String str = e.getDisplayName().getString()
                                    + " ["
                                    + FormatTool.format1D(e.distanceTo((Entity)$this$render.getPlayer()))
                                    + "m]";
                                 $this$render.getGuiGraphics()
                                    .drawString($this$render.getMc().font, str, -$this$render.getMc().font.width(str) / 2, -20, 16760191, false);
                                 poseStack.popPose();
                                 RenderHelper.blit(
                                    poseStack,
                                    ClientEventHandler.seekingTimeVehicle > 0 ? FRAME_TARGET : FRAME_TARGET_TRIANGLE,
                                    x - 12,
                                    y - 12,
                                    0.0F,
                                    0.0F,
                                    24.0F,
                                    24.0F,
                                    24.0F,
                                    24.0F,
                                    1.0F
                                 );
                              } else {
                                 RenderHelper.blit(poseStack, FRAME_GREEN, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                              }

                              poseStack.popPose();
                           }
                        }
                     }
                  } else {
                     Vec3 pos = ClientEventHandler.lockingPosVehicle;
                     if (pos != null) {
                        boolean lockOn = ClientEventHandler.lockOnVehicle;
                        Vec3 point = VectorToolKt.worldToScreen(pos);
                        if (VectorToolKt.canSee(pos)) {
                           poseStack.pushPose();
                           float x = (float)point.x;
                           float y = (float)point.y;
                           lerpLock = Mth.lerp($this$render.getPartialTick(), lerpLock, ClientEventHandler.seekingTimeVehicle);
                           float lockTimex = RangesKt.coerceIn((seekTime - lerpLock) * (20.0F / seekTime), 0.0F, 20.0F);
                           if (ClientEventHandler.seekingTimeVehicle > 0 && !lockOn) {
                              RenderHelper.blit(poseStack, IND_1, x - 12, y - 12 - lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                              RenderHelper.blit(poseStack, IND_2, x - 12, y - 12 + lockTimex, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                              RenderHelper.blit(poseStack, IND_3, x - 12 - lockTimex, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                              RenderHelper.blit(poseStack, IND_4, x - 12 + lockTimex, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                           }

                           if (ClientEventHandler.seekingTimeVehicle == 0) {
                              poseStack.pushPose();
                              poseStack.translate(x, y, 0.0F);
                              String string = "[" + ModKeyMappings.VEHICLE_SEEK.getKey().getDisplayName().getString() + "]";
                              int width = $this$render.getMc().font.width(string);
                              $this$render.getGuiGraphics().drawString($this$render.getMc().font, string, -width / 2, 10, 16760191, false);
                              poseStack.popPose();
                           }

                           RenderHelper.blit(poseStack, lockOn ? FRAME_LOCK : FRAME_TARGET, x - 12, y - 12, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F, 1.0F);
                           poseStack.popPose();
                        }
                     }
                  }

                  poseStack.popPose();
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void renderEnergyInfo(
      @NotNull VehicleEntity vehicle, @NotNull GuiGraphics guiGraphics, int screenWidth, int screenHeight, @NotNull Font font
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(font, "font");
      if (vehicle.isOperationalPowerLimited() && vehicle.hasEnergyStorage()) {
         if (vehicle.getEnergy() < 0.02 * vehicle.getMaxEnergy()) {
            guiGraphics.drawString(font, (Component)Component.literal("NO POWER!"), screenWidth / 2 - 144, screenHeight / 2 + 14, -65536, false);
         } else if (vehicle.getEnergy() < 0.2 * vehicle.getMaxEnergy()) {
            guiGraphics.drawString(font, (Component)Component.literal("LOW POWER"), screenWidth / 2 - 144, screenHeight / 2 + 14, 16739072, false);
         }
      }
   }

   @JvmStatic
   public static final void renderWeaponInfoFirst(
      @NotNull GuiGraphics guiGraphics,
      @NotNull VehicleEntity vehicle,
      @Nullable Player player,
      @NotNull GunData data,
      @NotNull Font font,
      int screenWidth,
      int screenHeight,
      int color
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(font, "font");
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         int heat = vehicle.getWeaponHeat((LivingEntity)player);
         Component component = vehicle.firstPersonAmmoComponent(data, player);
         guiGraphics.drawString(
            font,
            component,
            (screenWidth - font.width((FormattedText)component)) / 2,
            screenHeight - 65,
            MathTool.getGradientColor(color, 16711680, heat, 2),
            false
         );
      }
   }

   @JvmStatic
   public static final void renderWeaponInfoThird(
      @NotNull GuiGraphics guiGraphics, @NotNull VehicleEntity vehicle, @Nullable Player player, @NotNull GunData data, @NotNull Font font
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(font, "font");
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         if (vehicle.hasWeapon()) {
            float heat = vehicle.getWeaponHeat((LivingEntity)player) / 100.0F;
            Component component = vehicle.thirdPersonAmmoComponent(data, player);
            guiGraphics.drawString(font, component, 30, -9, Mth.hsvToRgb(0.0F, heat, 1.0F), false);
         }
      }
   }

   @JvmStatic
   public static final void renderWeaponInfoThirdAir(
      @NotNull GuiGraphics guiGraphics, @NotNull VehicleEntity vehicle, @Nullable Player player, @NotNull GunData data, @NotNull Font font
   ) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(font, "font");
      if (!vehicle.usesGroundVehicleWeaponScheme()) {
         if (vehicle.hasWeapon()) {
            float heat = vehicle.getWeaponHeat((LivingEntity)player) / 100.0F;
            Component component = vehicle.thirdPersonAmmoComponent(data, player);
            int length = font.width((FormattedText)component);
            guiGraphics.drawString(font, component, -length / 2, -9, Mth.hsvToRgb(0.0F, heat, 1.0F), false);
         }
      }
   }

   @NotNull
   public final Vec3 getAroundPos(@NotNull Vec3 direction, @NotNull Vec3 center, double radius) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(center, "center");
      Vec3 directionx = direction.normalize();
      Vec3 randomPerp = this.getRandomPerpendicular(directionx);
      Vec3 u = randomPerp.normalize();
      Vec3 v = directionx.cross(u).normalize();
      double theta = Math.PI * 2;
      double xOffset = radius * (Math.cos(theta) * u.x + Math.sin(theta) * v.x);
      double yOffset = radius * (Math.cos(theta) * u.y + Math.sin(theta) * v.y);
      double zOffset = radius * (Math.cos(theta) * u.z + Math.sin(theta) * v.z);
      Vec3 var10000 = center.add(xOffset, yOffset, zOffset);
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   private final Vec3 getRandomPerpendicular(Vec3 dir) {
      Vec3 candidate1 = new Vec3(dir.y, -dir.x, 0.0);
      return candidate1.lengthSqr() > 1.0E-4 ? candidate1 : new Vec3(0.0, dir.z, -dir.y);
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }
}
