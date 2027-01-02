package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimLead;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxySlot;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleSightConvergence;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatEyeRule;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotCaptureResult;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotResult;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotStatus;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.VehicleCcipPresentation;
import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient;
import com.atsuishio.superbwarfare.client.VehicleGunnerSightClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.FixedWingGunSight;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView;
import com.atsuishio.superbwarfare.client.overlay.reticle.ReticleChannel;
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleFamily;
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleGeometry;
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticleRenderer;
import com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles;
import com.atsuishio.superbwarfare.client.overlay.weapon.LandVehicleHud;
import com.atsuishio.superbwarfare.data.StringOrVec3;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4d;

@OnlyIn(Dist.CLIENT)
public final class VehicleCrosshairOverlay extends CommonOverlay {
   @NotNull
   public static final VehicleCrosshairOverlay INSTANCE = new VehicleCrosshairOverlay();
   @NotNull
   private static final ResourceOnceLogger LOGGER = new ResourceOnceLogger();
   @NotNull
   private static final Map<String, ResourceLocation> CROSSHAIR_MAP;
   @NotNull
   private static final ResourceLocation TANK_GUNNER_VIGNETTE = Mod.Companion.loc("textures/overlay/vehicle/tank_gunner_vignette.png");
   @NotNull
   private static final ResourceLocation TV_FRAME = Mod.Companion.loc("textures/overlay/vehicle/land/tv_frame.png");
   private static float scopeScale = 1.0F;
   private static final float THIRD_CROSS_CORE_GUI_PX = 0.56F;
   private static final float THIRD_CROSS_GAP_GUI_PX = 4.0F;
   private static final float THIRD_CROSS_REACH_GUI_PX = 10.5F;
   private static final int THIRD_CROSS_CORE = -1;
   private static final int THIRD_CROSS_EDGE = 1881811498;
   @Nullable
   private static Double lastBarrelEdgeAngle;
   private static final double EDGE_CHEVRON_ARM_PIXELS = 7.0;
   private static final double EDGE_CHEVRON_HALF_ANGLE = 0.7;
   @NotNull
   private static final double[] EDGE_CHEVRON_SIDES;
   @NotNull
   private static final double[] EDGE_CHEVRON_STROKE_OFFSETS;
   private static final int EDGE_CHEVRON_COLOR = -251676576;
   private static final float POD_CROSS_CORE_GUI_PX = 0.7F;
   private static final float POD_CROSS_GAP_GUI_PX = 2.5F;
   private static final float POD_CROSS_REACH_GUI_PX = 9.0F;
   private static final int POD_CROSS_LAID = -8323200;
   private static final int POD_CROSS_TRANSIT = -18336;
   private static final int POD_CROSS_EDGE = 1881811498;
   private static final int POD_CENTRE_TICK = -1;
   @NotNull
   private static final VehicleAimReticleProfile HELICOPTER_BARREL_RETICLE = new VehicleAimReticleProfile(-251707328, -262609290, 5.0, 14, 12, 5);
   private static final double AIM_STATE_MARKER_DISTANCE = 160.0;
   private static final double CENTER_HOLD_PIXELS = 1.0;
   @NotNull
   private static final ResourceLocation CROSSHAIR_B_TEXTURE = Mod.Companion.loc("textures/overlay/vehicle/cannon/roll_ind_white.png");
   private static final int CROSSHAIR_B_TEXTURE_SIZE = 32;
   private static final int CROSSHAIR_B_HALF_SIZE = 16;
   private static final int MAX_PHYSICAL_CROSSHAIR_RESOURCES = 128;
   @Nullable
   private static ResourceManager physicalCrosshairResourceManager;
   @NotNull
   private static final HashMap<String, Boolean> physicalCrosshairResourceCache = new HashMap<>();
   @NotNull
   private static final ResourceLocation CCIP_TEXTURE = Mod.Companion.loc("textures/overlay/vehicle/crosshair/ccip.png");
   @NotNull
   private static final ResourceLocation CCIP_TANK_TEXTURE = Mod.Companion.loc("textures/overlay/vehicle/crosshair/ccip_tank.png");
   @NotNull
   private static final Set<String> HUD_FRAME_DIRECTIONS;
   @NotNull
   private static final Set<VehicleType> GROUND_CCIP_TYPES;
   private static final int CCIP_TEXTURE_SIZE = 16;
   private static final int CCIP_HALF_SIZE = 8;
   private static final double CCIP_RESPONSE_RATE = 18.0;
   private static final double CCIP_MAX_DT_SECONDS = 0.25;
   private static final double CCIP_LARGE_JUMP_PIXELS = 96.0;
   private static final double CCIP_SNAP_EPSILON_PIXELS = 0.25;
   @NotNull
   private static final VehicleCrosshairOverlay.CcipScreenSmoother ccipScreenSmoother = new VehicleCrosshairOverlay.CcipScreenSmoother();

   private VehicleCrosshairOverlay() {
      super("vehicle_crosshair");
   }

   @NotNull
   public final Map<String, ResourceLocation> getCROSSHAIR_MAP() {
      return CROSSHAIR_MAP;
   }

   @Override
   public boolean shouldRender() {
      boolean shouldRender = super.shouldRender();
      if (!shouldRender) {
         this.resetScale();
         ccipScreenSmoother.reset();
         lastBarrelEdgeAngle = null;
      }

      return shouldRender;
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "this");
      Entity entity = $this$render.getPlayer().getVehicle();
      if (!(entity instanceof VehicleEntity)) {
         this.resetScale();
         ccipScreenSmoother.reset();
         lastBarrelEdgeAngle = null;
      } else {
         int index;
         int weaponIndex;
         VehicleAimReticleProfile aimReticleProfile;
         VehicleAimReticleRole var10000;
         label375: {
            index = ((VehicleEntity)entity).getSeatIndex((Entity)$this$render.getPlayer());
            weaponIndex = ((VehicleEntity)entity).getPrimaryWeaponIndex(index);
            VehicleAimReticleProfileProvider reticleProvider = entity instanceof VehicleAimReticleProfileProvider
               ? (VehicleAimReticleProfileProvider)entity
               : null;
            aimReticleProfile = reticleProvider != null ? reticleProvider.getVehicleAimReticleProfile(index, weaponIndex) : null;
            if (reticleProvider != null) {
               var10000 = reticleProvider.getVehicleAimReticleRole(index, weaponIndex);
               if (var10000 != null) {
                  break label375;
               }
            }

            var10000 = VehicleAimReticleRole.OTHER;
         }

         VehicleAimReticleRole reticleRole = var10000;
         boolean aircraft = AircraftHudRouting.INSTANCE.isAircraft((VehicleEntity)entity);
         if (aircraft) {
            this.resetScale();
            ccipScreenSmoother.reset();
            if (((VehicleEntity)entity).getVehicleType() == VehicleType.HELICOPTER) {
               this.renderHelicopterBarrelCross($this$render, (VehicleEntity)entity, index);
            }

            VehicleHudOverlay.renderKillIndicator($this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight());
         } else {
            GunData data = ((VehicleEntity)entity).getGunData(index);
            VehicleReticles.Choice var62;
            if (data == null) {
               var62 = null;
            } else {
               VehicleReticles var63 = VehicleReticles.INSTANCE;
               ResourceLocation var10001 = BuiltInRegistries.ENTITY_TYPE.getKey(((VehicleEntity)entity).getType());
               Intrinsics.checkNotNullExpressionValue(var10001, "getKey(...)");
               var62 = var63.choose(var10001, index, ((VehicleEntity)entity).getGunName(index, weaponIndex));
            }

            VehicleReticles.Choice sightReticle = var62;
            boolean familyStation = sightReticle != null && !(sightReticle instanceof VehicleReticles.Choice.Authored);
            boolean showCrosshairA = (reticleRole.getShowsCameraCommandReticle() || familyStation) && !aircraft;
            CameraType cameraType = Minecraft.getInstance().options.getCameraType();
            boolean thirdPersonCamera = cameraType == CameraType.THIRD_PERSON_BACK || cameraType == CameraType.THIRD_PERSON_FRONT;
            boolean hasAimStateMarker = !aircraft
               && aimReticleProfile != null
               && (cameraType == CameraType.FIRST_PERSON || thirdPersonCamera || !showCrosshairA);
            VehicleCrosshairOverlay.BarrelAim barrelAim = hasAimStateMarker
               ? resolveBarrelAim$default(this, $this$render, (VehicleEntity)entity, index, 0, false, 12, null)
               : VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
            VehicleCrosshairOverlay.BarrelReticle barrelReticle = (
                     barrelAim instanceof VehicleCrosshairOverlay.BarrelAim.Projected ? (VehicleCrosshairOverlay.BarrelAim.Projected)barrelAim : null
                  )
                  != null
               ? (barrelAim instanceof VehicleCrosshairOverlay.BarrelAim.Projected ? (VehicleCrosshairOverlay.BarrelAim.Projected)barrelAim : null)
                  .getReticle()
               : null;
            if (data != null && sightReticle != null) {
               PoseStack poseStack = $this$render.getGuiGraphics().pose();
               String crosshairPath = data.get(GunProp.CROSSHAIR);
               if (ClientEventHandler.zoomVehicle && !Intrinsics.areEqual(data.get(GunProp.CROSSHAIR_ZOOMING), "@Empty")) {
                  crosshairPath = data.get(GunProp.CROSSHAIR_ZOOMING);
               }

               boolean hasBaseCrosshair = showCrosshairA && (familyStation || !Intrinsics.areEqual(crosshairPath, "@Empty"));
               if (!hasBaseCrosshair) {
                  float vx = barrelReticle != null ? (float)barrelReticle.getReticleX() : $this$render.getScreenWidth() / 2.0F;
                  float vy = barrelReticle != null ? (float)barrelReticle.getReticleY() : $this$render.getScreenHeight() / 2.0F;
                  this.renderTankGunnerVignette($this$render, (VehicleEntity)entity, index, vx, vy);
                  this.renderCcipIndicator($this$render, (VehicleEntity)entity);
                  if (hasAimStateMarker) {
                     renderAimStateMarker$default(this, $this$render, (VehicleEntity)entity, index, barrelReticle, false, 8, null);
                  }

                  VehicleHudOverlay.renderKillIndicator($this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight());
                  this.resetScale();
               } else {
                  Object var64 = null;
                  Vec3 var65 = null;
                  int color = data.get(GunProp.CROSSHAIR_COLOR).get();
                  boolean groundCameraCommandAtCenter = showCrosshairA
                     && ((VehicleEntity)entity).resolveVehicleFlightStrategy() == null
                     && CollectionsKt.contains(GROUND_CCIP_TYPES, ((VehicleEntity)entity).getVehicleType())
                     && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON;
                  Double barrelEdgeAngle = groundCameraCommandAtCenter ? barrelAim.getEdgeAngle() : null;
                  boolean reticleOnBarrel = groundCameraCommandAtCenter && (barrelReticle != null || barrelEdgeAngle != null);
                  poseStack.pushPose();
                  if (!reticleOnBarrel) {
                     float recoil = Mth.lerp(
                        $this$render.getPartialTick(), (float)((VehicleEntity)entity).getRecoilShakeO(), (float)((VehicleEntity)entity).getRecoilShake()
                     );
                     poseStack.translate(
                        LandVehicleHud.INSTANCE.getLerpRecoil() * 6 + $this$render.getScreenWidth() * 0.025F * recoil,
                        recoil * 3 + $this$render.getScreenHeight() * 0.025F * recoil,
                        0.0F
                     );
                     poseStack.scale(1 - recoil * 0.05F, 1 - recoil * 0.05F, 1.0F);
                     poseStack.rotateAround(
                        Axis.ZP.rotationDegrees(-0.3F * ClientEventHandler.cameraRoll + 4 * LandVehicleHud.INSTANCE.getLerpRecoil()),
                        $this$render.getScreenWidth() / 2.0F,
                        $this$render.getScreenHeight() / 2.0F,
                        0.0F
                     );
                  }

                  VehicleCrosshairOverlay.HudRay frameHudRay;
                  float scale;
                  label304: {
                     RenderSystem.disableDepthTest();
                     RenderSystem.depthMask(false);
                     RenderSystem.enableBlend();
                     RenderSystem.setShader(VehicleCrosshairOverlay::render$lambda$0);
                     RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                     scopeScale = Mth.lerp($this$render.getPartialTick(), scopeScale, 1.0F);
                     scale = scopeScale;
                     frameHudRay = this.resolveFrameHudRay($this$render, (VehicleEntity)entity, index, weaponIndex, data);
                     if (frameHudRay != null) {
                        var64 = frameHudRay.getOrigin();
                        if (var64 != null) {
                           break label304;
                        }
                     }

                     var64 = ((VehicleEntity)entity).getShootPosForHud((Entity)$this$render.getPlayer(), $this$render.getPartialTick());
                  }

                  Vec3 shootPos;
                  label299: {
                     shootPos = ((Vec3)var64);
                     if (frameHudRay != null) {
                        var65 = frameHudRay.getDirection();
                        if (var65 != null) {
                           break label299;
                        }
                     }

                     var65 = ((VehicleEntity)entity).getShootDirectionForHud((Entity)$this$render.getPlayer(), $this$render.getPartialTick());
                  }

                  Vec3 shootDirection = var65;
                  BlockHitResult result = $this$render.getPlayer()
                     .level()
                     .clip(new ClipContext(shootPos, shootPos.add(shootDirection.scale(512.0)), Block.OUTLINE, Fluid.NONE, (Entity)$this$render.getPlayer()));
                  Vec3 hitPos = result.getLocation();
                  double dis = shootPos.distanceTo(hitPos);
                  Entity lookingEntity = ((VehicleEntity)entity)
                     .getPlayerLookAtEntityOnVehicle((Entity)$this$render.getPlayer(), 512.0, $this$render.getPartialTick());
                  if (lookingEntity != null) {
                     dis = shootPos.distanceTo(lookingEntity.position());
                  }

                  Vec3 pos = shootPos.add(shootDirection.scale(dis));
                  Intrinsics.checkNotNull(pos);
                  Vec3 p = VectorToolKt.worldToScreen(pos);
                  if (Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle) {
                     poseStack.pushPose();
                     if (hasBaseCrosshair) {
                        ResourceLocation texture = null;
                        if (!(sightReticle instanceof VehicleReticles.Choice.Authored)) {
                           texture = CROSSHAIR_MAP.get("@NoCross");
                        } else if (StringsKt.startsWith(crosshairPath, "@", false)) {
                           texture = CROSSHAIR_MAP.get(crosshairPath);
                        } else {
                           texture = ResourceLocation.tryParse(crosshairPath);
                        }

                        if (texture == null) {
                           if (!Intrinsics.areEqual(crosshairPath, "@Custom")) {
                              String finalCrosshairPath = crosshairPath;
                              LOGGER.log(crosshairPath, _a0 -> VehicleCrosshairOverlay.render$lambda$1(finalCrosshairPath, _a0));
                           }
                        } else {
                           float minWH = Math.min($this$render.getScreenWidth(), $this$render.getScreenHeight());
                           float scaledMinWH = Mth.floor(minWH * scale);
                           float centerW = ($this$render.getScreenWidth() - scaledMinWH) / 2;
                           float centerH = ($this$render.getScreenHeight() - scaledMinWH) / 2;
                           float x = reticleOnBarrel && barrelReticle != null
                              ? (float)barrelReticle.getReticleX()
                              : (groundCameraCommandAtCenter ? $this$render.getScreenWidth() / 2.0F : (float)p.x);
                           float y = reticleOnBarrel && barrelReticle != null
                              ? (float)barrelReticle.getReticleY()
                              : (groundCameraCommandAtCenter ? $this$render.getScreenHeight() / 2.0F : (float)p.y);
                           this.renderTankGunnerVignette($this$render, (VehicleEntity)entity, index, x, y);
                           boolean commandPointVisible = groundCameraCommandAtCenter || VectorToolKt.canSee(pos);
                           if (barrelEdgeAngle == null || !familyStation && Intrinsics.areEqual(crosshairPath, "@NoCross")) {
                              if (sightReticle instanceof VehicleReticles.Choice.Family && commandPointVisible) {
                                 Double solutionElevation = reticleOnBarrel
                                    ? (barrelReticle != null ? barrelReticle.getSolutionElevationDegrees() : null)
                                    : null;
                                 this.drawSightReticle(
                                    $this$render, (VehicleEntity)entity, ((VehicleReticles.Choice.Family)sightReticle).getFamily(), x, y, solutionElevation
                                 );
                                 VehicleHudOverlay.renderKillIndicator(
                                    $this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight()
                                 );
                              } else if (sightReticle instanceof VehicleReticles.Choice.Unassigned && commandPointVisible) {
                                 VehicleReticles.INSTANCE.reportUnassigned(((VehicleReticles.Choice.Unassigned)sightReticle).getStation());
                                 VehicleReticleRenderer.INSTANCE
                                    .drawUnassigned($this$render.getGuiGraphics(), x, y, ((VehicleReticles.Choice.Unassigned)sightReticle).getStation());
                                 VehicleHudOverlay.renderKillIndicator(
                                    $this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight()
                                 );
                              } else if (Intrinsics.areEqual(crosshairPath, "@VehicleDynamicCross") && commandPointVisible) {
                                 RenderHelper.blit(
                                    poseStack,
                                    texture,
                                    x - scaledMinWH / 2,
                                    y - scaledMinWH / 2,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 );
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    $this$render.getGuiGraphics(),
                                    x - 7.5F + (float)(2 * (Math.random() - 0.5F)),
                                    y - 7.5F + (float)(2 * (Math.random() - 0.5F))
                                 );
                                 ResourceLocation fixedTexture = CROSSHAIR_MAP.get("@VehicleFixedPoint");
                                 RenderHelper.blit(
                                    poseStack, fixedTexture, centerW, centerH, 0.0F, 0.0F, scaledMinWH, scaledMinWH, scaledMinWH, scaledMinWH, color
                                 );
                              } else if ((
                                    Intrinsics.areEqual(crosshairPath, "@AirCraftCommon")
                                       || Intrinsics.areEqual(crosshairPath, "@VehicleLaserCannon")
                                       || Intrinsics.areEqual(crosshairPath, "@VehicleCommonGunDynamic")
                                 )
                                 && commandPointVisible) {
                                 RenderHelper.blit(
                                    poseStack,
                                    texture,
                                    x - scaledMinWH / 2,
                                    y - scaledMinWH / 2,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 );
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    $this$render.getGuiGraphics(),
                                    x - 7.5F + (float)(2 * (Math.random() - 0.5F)),
                                    y - 7.5F + (float)(2 * (Math.random() - 0.5F))
                                 );
                              } else if (Intrinsics.areEqual(crosshairPath, "@VehicleCnHpjZooming")) {
                                 ResourceLocation dynamicTexture = CROSSHAIR_MAP.get("@VehicleDynamicCross");
                                 RenderHelper.blit(
                                    poseStack,
                                    dynamicTexture,
                                    x - scaledMinWH / 2,
                                    y - scaledMinWH / 2,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 );
                                 VehicleHudOverlay.renderKillIndicatorDynamic(
                                    $this$render.getGuiGraphics(),
                                    x - 7.5F + (float)(2 * (Math.random() - 0.5F)),
                                    y - 7.5F + (float)(2 * (Math.random() - 0.5F))
                                 );
                              } else if (Intrinsics.areEqual(crosshairPath, "@VehicleCommonCannonZooming")) {
                                 Object var68 = Minecraft.getInstance().options.fov().get();
                                 Intrinsics.checkNotNullExpressionValue(var68, "get(...)");
                                 float fovAdjust = 60.0F / ((Number)var68).floatValue();
                                 float f = Math.min($this$render.getScreenWidth(), $this$render.getScreenHeight());
                                 float f1 = Math.min($this$render.getScreenWidth() / f, $this$render.getScreenHeight() / f) * fovAdjust;
                                 int i = Mth.floor(f * f1);
                                 int j = Mth.floor(f * f1);
                                 int k = Mth.floor(x - i / 2.0F);
                                 int l = Mth.floor(y - j / 2.0F);
                                 RenderHelper.preciseBlit($this$render.getGuiGraphics(), texture, k, l, 0.0F, 0.0F, i, j, i, j);
                                 VehicleHudOverlay.renderKillIndicator(
                                    $this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight()
                                 );
                              } else {
                                 label436: {
                                    if (Intrinsics.areEqual(crosshairPath, "@VehicleCommonSeekMissile") && data.get(GunProp.SEEK_WEAPON_INFO) != null) {
                                       SeekWeaponInfo vec3 = data.get(GunProp.SEEK_WEAPON_INFO);
                                       if (vec3 != null ? vec3.getOnlyLockBlock() : false) {
                                          Vec3 vec3x = ClientEventHandler.seekingPosVehicle;
                                          if (ClientEventHandler.seekingTimeVehicle > 0) {
                                             vec3x = ClientEventHandler.lockingPosVehicle;
                                          }

                                          if (vec3x != null) {
                                             String string = MinecraftUtil.toFormattedString(vec3x);
                                             int width = Minecraft.getInstance().font.width(string);
                                             RenderHelper.blit(
                                                poseStack, texture, centerW, centerH, 0.0F, 0.0F, scaledMinWH, scaledMinWH, scaledMinWH, scaledMinWH, color
                                             );
                                             $this$render.getGuiGraphics()
                                                .drawString(
                                                   Minecraft.getInstance().font,
                                                   string,
                                                   (float)$this$render.getScreenWidth() / 2 - (float)width / 2,
                                                   (float)$this$render.getScreenHeight() - 73,
                                                   color,
                                                   false
                                                );
                                          }
                                          break label436;
                                       }
                                    }

                                    RenderHelper.blit(
                                       poseStack,
                                       texture,
                                       x - scaledMinWH / 2,
                                       y - scaledMinWH / 2,
                                       0.0F,
                                       0.0F,
                                       scaledMinWH,
                                       scaledMinWH,
                                       scaledMinWH,
                                       scaledMinWH,
                                       color
                                    );
                                    VehicleHudOverlay.renderKillIndicator(
                                       $this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight()
                                    );
                                 }
                              }
                           } else {
                              this.drawBarrelEdgeChevron($this$render, barrelEdgeAngle, barrelAim.getEdgeMargin());
                              if (Intrinsics.areEqual(crosshairPath, "@VehicleDynamicCross")) {
                                 RenderHelper.blit(
                                    poseStack,
                                    CROSSHAIR_MAP.get("@VehicleFixedPoint"),
                                    centerW,
                                    centerH,
                                    0.0F,
                                    0.0F,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    scaledMinWH,
                                    color
                                 );
                              }

                              VehicleHudOverlay.renderKillIndicator(
                                 $this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight()
                              );
                           }
                        }
                     }

                     poseStack.popPose();
                  } else if (hasBaseCrosshair
                     && Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK
                     && !ClientEventHandler.zoomVehicle
                     && VectorToolKt.canSee(pos)
                     && (
                        ((VehicleEntity)entity).getVehicleType() != VehicleType.AIRPLANE && ((VehicleEntity)entity).getVehicleType() != VehicleType.HELICOPTER
                           || ((VehicleEntity)entity).getSeatIndex((Entity)$this$render.getPlayer()) != 0
                     )) {
                     float x = (float)p.x;
                     float y = (float)p.y;
                     this.drawThirdPersonCross($this$render.getGuiGraphics(), x, y);
                     VehicleHudOverlay.renderKillIndicatorDynamic(
                        $this$render.getGuiGraphics(), x - 7.5F + (float)(2 * (Math.random() - 0.5F)), y - 7.5F + (float)(2 * (Math.random() - 0.5F))
                     );
                     poseStack.pushPose();
                     poseStack.translate(x, y, 0.0F);
                     poseStack.scale(0.75F, 0.75F, 1.0F);
                     GuiGraphics var66 = $this$render.getGuiGraphics();
                     VehicleEntity var67 = (VehicleEntity)entity;
                     Player var10002 = (Player)$this$render.getPlayer();
                     Font var10004 = $this$render.getMc().font;
                     Intrinsics.checkNotNullExpressionValue(var10004, "font");
                     VehicleMainWeaponHudOverlay.renderWeaponInfoThird(var66, var67, var10002, data, var10004);
                     if (((VehicleEntity)entity).getSeatIndex((Entity)$this$render.getPlayer()) == 0 && ((VehicleEntity)entity).hasDecoy()) {
                        if (((VehicleEntity)entity).getDecoyReady()) {
                           $this$render.getGuiGraphics()
                              .drawString(
                                 Minecraft.getInstance().font,
                                 (Component)Component.translatable("tips.superbwarfare.smoke.ready")
                                    .append((Component)Component.literal(" [" + ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString() + "]")),
                                 30,
                                 1,
                                 -1,
                                 false
                              );
                        } else {
                           $this$render.getGuiGraphics()
                              .drawString(
                                 Minecraft.getInstance().font, (Component)Component.translatable("tips.superbwarfare.smoke.reloading"), 30, 1, 16711680, false
                              );
                        }
                     }

                     poseStack.popPose();
                  }

                  poseStack.popPose();
                  this.renderCcipIndicator($this$render, (VehicleEntity)entity);
                  if (hasAimStateMarker) {
                     this.renderAimStateMarker($this$render, (VehicleEntity)entity, index, barrelReticle, !reticleOnBarrel);
                  }
               }
            } else {
               this.renderCcipIndicator($this$render, (VehicleEntity)entity);
               if (hasAimStateMarker) {
                  renderAimStateMarker$default(this, $this$render, (VehicleEntity)entity, index, barrelReticle, false, 8, null);
               }

               VehicleHudOverlay.renderKillIndicator($this$render.getGuiGraphics(), $this$render.getScreenWidth(), $this$render.getScreenHeight());
               this.resetScale();
            }
         }
      }
   }

   private final void resetScale() {
      scopeScale = 0.7F;
   }

   private final VehicleCrosshairOverlay.HudRay resolveFrameHudRay(
      RenderContext $this$resolveFrameHudRay, VehicleEntity entity, int seatIndex, int weaponIndex, GunData data
   ) {
      if (entity.resolveVehicleFlightStrategy() == null && CollectionsKt.contains(GROUND_CCIP_TYPES, entity.getVehicleType())) {
         VehicleAimPresentationFrame var10000 = entity.resolveAimPresentationFrame(
            (Entity)$this$resolveFrameHudRay.getPlayer(), $this$resolveFrameHudRay.getPartialTick()
         );
         if (var10000 == null) {
            return null;
         } else {
            VehicleAimPresentationFrame frame = var10000;
            if (frame.getChannel() == VehicleAimChannel.TURRET && frame.getSeatIndex() == seatIndex && frame.getSelectedWeaponIndex() == weaponIndex) {
               Object var33 = null;
               Vec3 var34 = null;
               VehicleAttachmentSnapshot attachments;
               ShootPos shootPos;
               label142: {
                  attachments = frame.getAttachments();
                  shootPos = data.get(GunProp.SHOOT_POS);
                  String hudDirection = shootPos.getHudOriginAttachment();
                  if (hudDirection != null) {
                     int $i$a$_takeIf_VehicleCrosshairOverlay$resolveFrameHudRay$origin$1 = 0;
                     String hudDirectionString = !StringsKt.isBlank(hudDirection) ? hudDirection : null;
                     if (hudDirectionString != null) {
                        int $i$a$_let_VehicleCrosshairOverlay$resolveFrameHudRay$origin$2 = 0;
                        Vec3 var10002 = Vec3.ZERO;
                        Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                        Vec3 hudDirectionVec = attachments.point(hudDirectionString, var10002);
                        if (hudDirectionVec != null) {
                           var33 = hudDirectionVec;
                           break label142;
                        }
                     }
                  }

                  var33 = attachments.point(VehicleSeatEyeRule.INSTANCE.legacyFrameName(shootPos.getTransform()), data.firePositionForHud());
                  if (var33 == null) {
                     return null;
                  }
               }

               Vec3 origin;
               label166: {
                  origin = ((Vec3)var33);
                  StringOrVec3 hudDirectionx = data.fireDirectionForHud();
                  String hudDirectionString = hudDirectionx != null ? hudDirectionx.getString() : null;
                  Vec3 hudDirectionVec = hudDirectionx != null ? hudDirectionx.getVec3() : null;
                  String var25 = shootPos.getHudDirectionAttachment();
                  if (var25 != null) {
                     int $i$a$_takeIf_VehicleCrosshairOverlay$resolveFrameHudRay$direction$1 = 0;
                     String var29 = !StringsKt.isBlank(var25) ? var25 : null;
                     if (var29 != null) {
                        int $i$a$_let_VehicleCrosshairOverlay$resolveFrameHudRay$direction$2 = 0;
                        Vec3 var16 = attachments.direction(var29, new Vec3(0.0, 0.0, 1.0));
                        if (var16 != null) {
                           var34 = var16;
                           break label166;
                        }
                     }
                  }

                  if (hudDirectionx != null) {
                     if (hudDirectionString != null) {
                        int $i$a$_takeIf_VehicleCrosshairOverlay$resolveFrameHudRay$direction$3 = 0;
                        String var31 = HUD_FRAME_DIRECTIONS.contains(hudDirectionString) ? hudDirectionString : null;
                        if (var31 != null) {
                           $i$a$_takeIf_VehicleCrosshairOverlay$resolveFrameHudRay$direction$3 = 0;
                           var34 = attachments.direction(var31, new Vec3(0.0, 0.0, 1.0));
                        } else {
                           var34 = null;
                        }
                     } else if (hudDirectionVec != null) {
                        int $i$a$_let_VehicleCrosshairOverlay$resolveFrameHudRay$direction$5 = 0;
                        var34 = attachments.direction(VehicleSeatEyeRule.INSTANCE.legacyFrameName(shootPos.getTransform()), hudDirectionVec);
                     } else {
                        var34 = null;
                     }
                  } else {
                     label165: {
                        if (shootPos.getViewDirection() == null) {
                           CharSequence var30 = shootPos.getViewDirectionAttachment();
                           if (var30 == null || StringsKt.isBlank(var30)) {
                              var34 = frame.getMuzzle().getDirection();
                              break label165;
                           }
                        }

                        var34 = null;
                     }
                  }

                  if (var34 == null) {
                     return null;
                  }
               }

               Vec3 direction = var34;
               double var26 = origin.x;
               if (!Double.isInfinite(var26) && !Double.isNaN(var26)) {
                  var26 = origin.y;
                  if (!Double.isInfinite(var26) && !Double.isNaN(var26)) {
                     var26 = origin.z;
                     if (!Double.isInfinite(var26) && !Double.isNaN(var26) && this.finiteDirection(direction)) {
                        Vec3 var10003 = direction.normalize();
                        Intrinsics.checkNotNullExpressionValue(var10003, "normalize(...)");
                        return new VehicleCrosshairOverlay.HudRay(origin, var10003);
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private final void drawSightReticle(
      RenderContext $this$drawSightReticle, VehicleEntity entity, VehicleReticleFamily family, double x, double y, Double solutionElevationDegrees
   ) {
      Minecraft minecraft = Minecraft.getInstance();
      double pixelsPerUnit = VehicleReticleGeometry.INSTANCE
         .pixelsPerUnit(
            family.getScale(),
            $this$drawSightReticle.getScreenWidth(),
            $this$drawSightReticle.getScreenHeight(),
            ((Number)minecraft.options.fov().get()).intValue()
         );
      double boreRise = solutionElevationDegrees == null ? 0.0 : VehicleReticleGeometry.INSTANCE.boreRiseUnits(family.getScale(), solutionElevationDegrees);
      boolean nightVision = !ClientEventHandler.activeThermalImaging
         && (ClientEventHandler.activeVehicleNvd
            || (entity.computed().getHasNVD()
               && minecraft.player != null
               && (minecraft.player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION) || minecraft.gameRenderer.currentEffect() != null)));
      // Use THERMAL channel geometry when NVG is active so non-thermal Cold War vehicles
      // still switch to their alternate simplified/night reticle shape while keeping NVG colors.
      ReticleChannel channel = (ClientEventHandler.activeThermalImaging || nightVision) ? ReticleChannel.THERMAL : ReticleChannel.DAY;
      VehicleReticleRenderer.INSTANCE
         .draw(
            $this$drawSightReticle.getGuiGraphics(),
            family,
            channel,
            x,
            y,
            pixelsPerUnit,
            minecraft.getWindow().getGuiScale(),
            this.sightRangeText($this$drawSightReticle, entity),
            this.sightZoomText($this$drawSightReticle, entity),
            x,
            y,
            boreRise,
            nightVision
         );
   }

   private final String sightZoomText(RenderContext $this$sightZoomText, VehicleEntity entity) {
      double var10000;
      if (!ClientEventHandler.zoomVehicle) {
         var10000 = 1.0;
      } else {
         VehicleOpticalZoomView var11 = VehicleOpticalZoomController.activeView((Player)$this$sightZoomText.getPlayer());
         var10000 = var11 != null ? var11.getMagnification() : entity.getDefaultZoom((Entity)$this$sightZoomText.getPlayer());
      }

      double magnification = var10000;
      if (Double.isInfinite(magnification) || Double.isNaN(magnification) || !(magnification > 0.0)) {
         int $i$a$_check_VehicleCrosshairOverlay$sightZoomText$1 = 0;
         String var10 = "sight magnification is " + magnification;
         throw new IllegalStateException(var10.toString());
      } else {
         Locale var6 = Locale.ROOT;
         String var7 = "%.1f";
         Object[] var8 = new Object[]{magnification};
         String var12 = String.format(var6, var7, Arrays.copyOf(var8, var8.length));
         Intrinsics.checkNotNullExpressionValue(var12, "format(...)");
         return var12;
      }
   }

   private final String sightRangeText(RenderContext $this$sightRangeText, VehicleEntity entity) {
      VehicleGeometricZeroDistanceClient.ActiveFcsView var10000 = VehicleGeometricZeroDistanceClient.activeFcsState((Player)$this$sightRangeText.getPlayer());
      if (var10000 == null) {
         return "----";
      } else {
         VehicleGeometricZeroDistanceClient.ActiveFcsView state = var10000;
         if (state.getStatus() != VehicleGeometricZeroWireStatus.SOLUTION) {
            return "----";
         } else {
            Double range = state.getMeasuredRangeBlocks();
            if (range != null) {
               double var4 = range;
               if (!Double.isInfinite(var4) && !Double.isNaN(var4) && !(range < 0.0)) {
                  Locale var5 = Locale.ROOT;
                  String var6 = "%04d%s";
                  Object[] var7 = new Object[]{MathKt.roundToInt(range), localizedRangeUnit(entity)};
                  String var8 = String.format(var5, var6, Arrays.copyOf(var7, var7.length));
                  Intrinsics.checkNotNullExpressionValue(var8, "format(...)");
                  return var8;
               }
            }

            VehicleReticles.INSTANCE.reportMissingRange("vehicle " + state.getVehicleId() + " seat " + state.getSeatIndex() + " range " + range);
            return "????";
         }
      }
   }

   private static String localizedRangeUnit(VehicleEntity entity) {
      if (entity == null) {
         return "m";
      }
      String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath().toLowerCase(Locale.ROOT);
      // Japan: メートル
      if (id.contains("type_10") || id.contains("type_90") || id.contains("type_74") || id.contains("type_87")
          || id.contains("type_89") || id.contains("type_16") || id.contains("type_93") || id.contains("type_96_apc")
          || id.contains("tk_x") || id.contains("oh_1") || id.contains("ah_64djp") || id.contains("f_15j") || id.contains("f_2a")) {
         return "メートル";
      }
      // Korea: 미터
      if (id.contains("k2a1") || id.contains("k2_black") || id.contains("k1a") || id.contains("k1e1")
          || id.contains("k21") || id.contains("k9_thunder") || id.contains("k30") || id.contains("k200")
          || id.contains("k808") || id.contains("biho") || id.contains("cheonma") || id.contains("kf_21") || id.contains("fa_50")) {
         return "미터";
      }
      // China: 米
      if (id.contains("ztz") || id.contains("zbd") || id.contains("zbl") || id.contains("ztl") || id.contains("ztq")
          || id.contains("vt_4") || id.contains("vt4") || id.contains("zsl") || id.contains("plz") || id.contains("pgz")
          || id.contains("type_63") || id.contains("type_59") || id.contains("type_69") || id.contains("type_96")
          || id.contains("type_99") || id.contains("wz_") || id.contains("wz5") || id.contains("wz1")
          || id.contains("hq_") || id.contains("hj_") || id.contains("mbt_2000") || id.contains("z_10")
          || id.contains("z_19") || id.contains("z_20") || id.contains("z_9") || id.contains("jh_7") || id.contains("q_5")) {
         return "米";
      }
      // Russia / USSR / Post-Soviet: м (Cyrillic U+043C)
      if (id.contains("bmp") || id.contains("bmd") || id.contains("btr") || id.contains("brdm")
          || id.contains("t55") || id.contains("t_55") || id.contains("t62") || id.contains("t_62")
          || id.contains("t64") || id.contains("t_64") || id.contains("t72") || id.contains("t_72")
          || id.contains("t80") || id.contains("t_80") || id.contains("t84") || id.contains("t_84")
          || id.contains("t90") || id.contains("t_90") || id.contains("t14") || id.contains("t_14")
          || id.contains("t15") || id.contains("t_15") || id.contains("2s") || id.contains("9k")
          || id.contains("9p") || id.contains("tunguska") || id.contains("shilka") || id.contains("zsu")
          || id.contains("pt76") || id.contains("pt_76") || id.contains("sprut") || id.contains("bmpt")
          || id.contains("mtlb") || id.contains("mt_lb") || id.contains("tigr") || id.contains("ural")
          || id.contains("kamaz") || id.contains("pantsir") || id.contains("buk_") || id.contains("tor_")
          || id.contains("osa_") || id.contains("strela") || id.contains("kornet") || id.contains("konkurs")
          || id.contains("ags_30") || id.contains("kord") || id.contains("dshk") || id.contains("gaz_")
          || id.contains("uaz_") || id.contains("mi_") || id.contains("ka_") || id.contains("su_") || id.contains("mig_")) {
         return "м";
      }
      return "m";
   }

   private final void drawThirdPersonCross(GuiGraphics guiGraphics, float x, float y) {
      Float gap = (float)Minecraft.getInstance().getWindow().getGuiScale();
      float it = gap.floatValue();
      int $i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 = 0;
      Float var10000 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? gap : null;
      float scale = var10000 != null ? var10000 : 1.0F;
      int core = RangesKt.coerceAtLeast(Math.round(scale * 0.56F), 1);
      int gapx = Math.round(scale * 4.0F);
      int reach = Math.round(scale * 10.5F);
      $i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 = -(core / 2);
      int b = $i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 + core;
      PoseStack pose = guiGraphics.pose();
      pose.pushPose();
      pose.translate(x, y, 0.0F);
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F);
      Pair[] var12 = new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, -1)};

      for (Pair var18 : CollectionsKt.listOf(var12)) {
         int edge = ((Number)var18.component1()).intValue();
         int color = ((Number)var18.component2()).intValue();
         guiGraphics.fill($i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 - edge, -reach - edge, b + edge, -gapx + edge, color);
         guiGraphics.fill($i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 - edge, gapx - edge, b + edge, reach + edge, color);
         guiGraphics.fill(-reach - edge, $i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 - edge, -gapx + edge, b + edge, color);
         guiGraphics.fill(gapx - edge, $i$a$_takeIf_VehicleCrosshairOverlay$drawThirdPersonCross$scale$1 - edge, reach + edge, b + edge, color);
      }

      pose.popPose();
   }

   private final void drawBarrelEdgeChevron(RenderContext $this$drawBarrelEdgeChevron, double angle, int margin) {
      Pair var5 = VehicleReticleEdge.edgePoint(angle, $this$drawBarrelEdgeChevron.getScreenWidth(), $this$drawBarrelEdgeChevron.getScreenHeight(), margin);
      double tipX = ((Number)var5.component1()).doubleValue();
      double tipY = ((Number)var5.component2()).doubleValue();
      double pointing = -angle;
      double[] var12 = EDGE_CHEVRON_SIDES;
      int var13 = 0;

      for (int var14 = var12.length; var13 < var14; var13++) {
         double side = var12[var13];
         double arm = pointing + java.lang.Math.PI + side * 0.7;
         double ux = java.lang.Math.cos(arm);
         double uy = java.lang.Math.sin(arm);
         double[] var23 = EDGE_CHEVRON_STROKE_OFFSETS;
         int var24 = 0;

         for (int var25 = var23.length; var24 < var25; var24++) {
            double offset = var23[var24];
            double ox = -uy * offset;
            double oy = ux * offset;
            this.drawFineLine($this$drawBarrelEdgeChevron, tipX + ox, tipY + oy, tipX + ux * 7.0 + ox, tipY + uy * 7.0 + oy, EDGE_CHEVRON_COLOR);
         }
      }
   }

   private final void renderAimStateMarker(
      RenderContext $this$renderAimStateMarker, VehicleEntity entity, int seatIndex, VehicleCrosshairOverlay.BarrelReticle reticle, boolean drawMarker
   ) {
      if (reticle != null) {
         double projectedX = reticle.getX();
         double projectedY = reticle.getY();
         int margin = reticle.getClampMargin();
         double x = VehicleReticleEdge.markerCoordinate(projectedX, margin, $this$renderAimStateMarker.getScreenWidth());
         double y = VehicleReticleEdge.markerCoordinate(projectedY, margin, $this$renderAimStateMarker.getScreenHeight());
         if (drawMarker
            && reticle.getImpactX() != null
            && reticle.getImpactY() != null
            && (0.0 <= projectedX ? projectedX <= $this$renderAimStateMarker.getScreenWidth() : false)
            && (0.0 <= projectedY ? projectedY <= $this$renderAimStateMarker.getScreenHeight() : false)) {
            int color = reticle.getLocked() ? -528416896 : -520112032;
            $this$renderAimStateMarker.getGuiGraphics()
               .enableScissor(0, 0, $this$renderAimStateMarker.getScreenWidth(), $this$renderAimStateMarker.getScreenHeight());
            this.drawFineLine($this$renderAimStateMarker, projectedX, projectedY, reticle.getImpactX(), reticle.getImpactY(), color);
            this.drawFineCircle($this$renderAimStateMarker, reticle.getImpactX(), reticle.getImpactY(), 1.7, color, true);
            $this$renderAimStateMarker.getGuiGraphics().disableScissor();
         }

         if (drawMarker) {
            this.drawAimStateMarker($this$renderAimStateMarker, x, y, reticle.getLocked(), entity);
         }
      }
   }

   // $VF: synthetic method
   static void renderAimStateMarker$default(
      VehicleCrosshairOverlay var0,
      RenderContext var1,
      VehicleEntity var2,
      int var3,
      VehicleCrosshairOverlay.BarrelReticle var4,
      boolean var5,
      int var6,
      Object var7
   ) {
      if ((var6 & 4) != 0) {
         VehicleCrosshairOverlay.BarrelAim var8 = resolveBarrelAim$default(var0, var1, var2, var3, 0, false, 12, null);
         var4 = (var8 instanceof VehicleCrosshairOverlay.BarrelAim.Projected ? (VehicleCrosshairOverlay.BarrelAim.Projected)var8 : null) != null
            ? (var8 instanceof VehicleCrosshairOverlay.BarrelAim.Projected ? (VehicleCrosshairOverlay.BarrelAim.Projected)var8 : null).getReticle()
            : null;
      }

      if ((var6 & 8) != 0) {
         var5 = true;
      }

      var0.renderAimStateMarker(var1, var2, var3, var4, var5);
   }

   private final void renderTankGunnerVignette(RenderContext context, VehicleEntity vehicle, int seatIndex, float reticleX, float reticleY) {
      CameraType camType = Minecraft.getInstance().options.getCameraType();
      if (camType != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
         return;
      }
      if (vehicle.getGunData(seatIndex) == null) {
         return;
      }
      VehicleType vt = vehicle.getVehicleType();
      if (vt == VehicleType.AIRPLANE || vt == VehicleType.HELICOPTER || vt == VehicleType.DRONE) {
         return;
      }
      var seat = vehicle.getSeat(seatIndex);
      if (seat == null || seat.getExposedToFire()) {
         return;
      }
      boolean enclosed = seat.isEnclosed() != null ? Boolean.TRUE.equals(seat.isEnclosed()) : seat.getHidePassenger();
      if (!enclosed) {
         return;
      }

      int sw = context.getScreenWidth();
      int sh = context.getScreenHeight();
      float safeX = Float.isFinite(reticleX) ? reticleX : sw / 2.0F;
      float safeY = Float.isFinite(reticleY) ? reticleY : sh / 2.0F;
      float padX = sw * 0.15F;
      float padY = sh * 0.15F;
      float dx = Mth.clamp(safeX - sw / 2.0F, -padX, padX);
      float dy = Mth.clamp(safeY - sh / 2.0F, -padY, padY);
      if (isDigitalScreenGunner(vehicle)) {
         drawTvFrame(context.getGuiGraphics(), sw, sh, dx, dy);
         return;
      }
      drawVignette(context.getGuiGraphics(), sw, sh, dx, dy);
   }

   public static void drawTvFrame(@NotNull GuiGraphics gg, int sw, int sh, float dx, float dy) {
      // Draw TV_FRAME FIRST with explicit alpha blending after flushing pending GuiGraphics geometry
      // (calling gg.fill before gg.blit caused RenderType.gui() to disable GL blending, turning low-alpha
      // scanlines into solid black stripes). Draw overlapping opaque bezel bars AFTER blit.
      int tvX = (int)java.lang.Math.floor(dx);
      int tvY = (int)java.lang.Math.floor(dy);
      gg.flush();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      gg.blit(TV_FRAME, tvX, tvY, sw, sh, 0.0F, 0.0F, 1920, 1080, 1920, 1080);
      gg.flush();
      if (tvY > 0) gg.fill(-2, -2, sw + 2, tvY + 1, 0xFF000000);
      if (tvY < 0) gg.fill(-2, tvY + sh - 1, sw + 2, sh + 2, 0xFF000000);
      if (tvX > 0) gg.fill(-2, -2, tvX + 1, sh + 2, 0xFF000000);
      if (tvX < 0) gg.fill(tvX + sw - 1, -2, sw + 2, sh + 2, 0xFF000000);
      gg.flush();
   }

   public static void drawVignette(@NotNull GuiGraphics gg, int sw, int sh, float dx, float dy) {
      float padX = sw * 0.15F;
      float padY = sh * 0.15F;
      int drawX = (int)java.lang.Math.floor(-padX + dx);
      int drawY = (int)java.lang.Math.floor(-padY + dy);
      int drawW = (int)java.lang.Math.ceil(sw + padX * 2.0F);
      int drawH = (int)java.lang.Math.ceil(sh + padY * 2.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      gg.blit(TANK_GUNNER_VIGNETTE, drawX, drawY, drawW, drawH, 0.0F, 0.0F, 1024, 571, 1024, 571);
   }

   public static boolean isBwTvCamera(@Nullable VehicleEntity vehicle) {
      if (vehicle == null) return false;
      String id = vehicle.getType().builtInRegistryHolder().key().location().getPath().toLowerCase(java.util.Locale.ROOT);
      return id.contains("ah_64") || id.contains("apache_ah1");
   }

   public static boolean isDigitalScreenGunner(@Nullable VehicleEntity vehicle) {
      if (vehicle == null) return false;
      String id = vehicle.getType().builtInRegistryHolder().key().location().getPath().toLowerCase(java.util.Locale.ROOT);
      // Explicitly optical periscope/telescopic helicopters (Raduga-Sh, M65 TSU, APX-M397, 9Sh119, collimator)
      if (id.contains("mi_24") || id.contains("ah_1f") || id.contains("ah_1g")
          || id.contains("bo_105") || id.contains("sa_342") || id.contains("md_500_tow")
          || id.contains("mi_4av") || id.contains("mi_2urn") || id.contains("mi_8mtv")) {
         return false;
      }
      // Modern helicopters with digital CRT/FLIR/TADS/GOES/EO-IR/MFD gunner sights
      if (id.contains("ah_64") || id.contains("apache_ah1") || id.contains("ah_1w") || id.contains("ah_1z")
          || id.contains("ka_50") || id.contains("ka_52") || id.contains("ka_29")
          || id.contains("mi_28") || id.contains("mi_35") || id.contains("mi_8amtsh") || id.contains("mi_17")
          || id.contains("rah_66") || id.contains("tiger_") || id.contains("oh_1") || id.contains("hal_lch")
          || id.contains("z_10") || id.contains("z_19") || id.contains("z_11") || id.contains("z_9")
          || id.contains("ah_60l") || id.contains("mh_60m") || id.contains("mh_60x")
          || id.contains("uh_1y") || id.contains("wildcat")) {
         return true;
      }
      // Modern ground vehicles / RWS / SPAA / IFVs / MBTs with digital screens (incl. QN-506, K-17/K-18 Bumerang, native underscore IDs)
      return id.contains("qn_506") || id.contains("qn506")
          || id.contains("k17_bumerang") || id.contains("k18_bumerang") || id.contains("bumerang")
          || id.contains("bmp2m") || id.contains("bmp3m") || id.contains("bmd_3") || id.contains("bmd_4")
          || id.contains("bmpt") || id.contains("btr80a") || id.contains("btr_82a") || id.contains("btr_90") || id.contains("btr_4")
          || id.contains("t90") || id.contains("t_90") || id.contains("t80bvm") || id.contains("t72b3")
          || id.contains("t84_oplot") || id.contains("t14") || id.contains("t15")
          || id.contains("m1a2") || id.contains("m_1a_2") || id.contains("m1_abrams_elite")
          || id.equals("bradley") || id.contains("m2a2") || id.contains("m3a3") || id.contains("m2_bradley")
          || id.contains("stryker") || id.contains("m1128") || id.contains("m1121_tow")
          || id.contains("m1097_avenger") || id.contains("m109a7") || id.contains("m142_")
          || id.contains("m1114_") || id.contains("m1116_") || id.contains("m8_ags")
          || id.contains("puma") || id.contains("lynx") || id.contains("boxer") || id.contains("fennek")
          || id.contains("marder_1a5") || id.contains("cv9040") || id.contains("anders_zssw30")
          || id.contains("challenger") || id.contains("leclerc") || id.contains("leopard_2") || id.contains("leo2a6")
          || id.contains("kf51") || id.contains("strv_122") || id.contains("namer") || id.contains("merkava_mk4")
          || id.contains("altay") || id.contains("k1a1") || id.contains("k2a1")
          || id.contains("type_10") || id.contains("type_16") || id.contains("type_87_spaa")
          || id.contains("type_93_sam") || id.contains("type_96_mpms")
          || id.contains("ztz99") || id.contains("ztz_99") || id.contains("zbd_04") || id.contains("zbd_05")
          || id.contains("zbd_09") || id.contains("ztl_09") || id.contains("ztd_05")
          || id.contains("vt_4") || id.contains("vt5") || id.contains("pgz_95") || id.contains("hq_6")
          || id.contains("csk131") || id.contains("gaz_tigr_kornet") || id.contains("tos_1a")
          || id.contains("tunguska") || id.contains("gepard") || id.contains("2s19")
          || id.contains("2s25") || id.contains("pzh_2000") || id.contains("lav_3") || id.contains("lav_ad")
          || id.contains("amx_10rc") || id.contains("vbci");
   }

   private final void renderHelicopterBarrelCross(RenderContext $this$renderHelicopterBarrelCross, VehicleEntity entity, int seatIndex) {
      if (seatIndex >= 0) {
         boolean sight = AircraftArmamentClient.isSightActive(entity);
         VehicleCrosshairOverlay.BarrelAim aim = VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
         VehicleAimChannel ownChannel = seatIndex == entity.getTurretControllerIndex()
            ? VehicleAimChannel.TURRET
            : (seatIndex == entity.getPassengerWeaponStationControllerIndex() ? VehicleAimChannel.PASSENGER_WEAPON : null);
         if (ownChannel != null && seatIndex > 0) {
            boolean gunnerTurretFirstPerson = Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
               && HelicopterTurretAim.gunner(entity.getVehicleType(), ownChannel, seatIndex);
            aim = resolveBarrelAim$default(this, $this$renderHelicopterBarrelCross, entity, seatIndex, 0, sight || gunnerTurretFirstPerson, 4, null);
         } else if (seatIndex == 0) {
            for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
               if (entity.aimProxyAvailable(channel)) {
                  VehicleAimProxySlot var10000 = entity.aimProxySlot(channel);
                  if (var10000 != null) {
                     VehicleAimProxySlot slot = var10000;
                     aim = this.resolveBarrelAim($this$renderHelicopterBarrelCross, entity, slot.getSeatIndex(), slot.getWeaponIndex(), sight);
                     if (!(aim instanceof VehicleCrosshairOverlay.BarrelAim.NoBarrel)) {
                        break;
                     }
                  }
               }
            }
         }

         float centerX = $this$renderHelicopterBarrelCross.getScreenWidth() / 2.0F;
         float centerY = $this$renderHelicopterBarrelCross.getScreenHeight() / 2.0F;
         if (!sight
            && seatIndex > 0
            && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON
            && ownChannel != null
            && HelicopterTurretAim.gunner(entity.getVehicleType(), ownChannel, seatIndex)
            && !AircraftArmamentClient.isPodActive(entity)
            && !com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient.activeFor(entity)) {
            int sw = $this$renderHelicopterBarrelCross.getScreenWidth();
            int sh = $this$renderHelicopterBarrelCross.getScreenHeight();
            if (isDigitalScreenGunner(entity)) {
               drawTvFrame($this$renderHelicopterBarrelCross.getGuiGraphics(), sw, sh, 0.0F, 0.0F);
            } else {
               drawVignette($this$renderHelicopterBarrelCross.getGuiGraphics(), sw, sh, 0.0F, 0.0F);
            }
         }
         if (aim instanceof VehicleCrosshairOverlay.BarrelAim.Projected) {
            VehicleCrosshairOverlay.BarrelReticle reticle = ((VehicleCrosshairOverlay.BarrelAim.Projected)aim).getReticle();
            Double edge = ((VehicleCrosshairOverlay.BarrelAim.Projected)aim).getEdgeAngle();
            if (edge != null) {
               this.drawBarrelEdgeChevron($this$renderHelicopterBarrelCross, edge, ((VehicleCrosshairOverlay.BarrelAim.Projected)aim).getEdgeMargin());
            } else {
               this.drawPodCross($this$renderHelicopterBarrelCross, (float)reticle.getReticleX(), (float)reticle.getReticleY(), reticle.getLocked());
            }
         } else if (aim instanceof VehicleCrosshairOverlay.BarrelAim.Behind) {
            this.drawBarrelEdgeChevron(
               $this$renderHelicopterBarrelCross,
               ((VehicleCrosshairOverlay.BarrelAim.Behind)aim).getEdgeAngle(),
               ((VehicleCrosshairOverlay.BarrelAim.Behind)aim).getEdgeMargin()
            );
         } else {
            if (!Intrinsics.areEqual(aim, VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE)) {
               throw new NoWhenBranchMatchedException();
            }

            if (sight) {
               this.drawPodCross($this$renderHelicopterBarrelCross, centerX, centerY, true);
            } else if (seatIndex == 0 && HelicopterWtSuites.of(entity) == null) {
               Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
               Vec3 cameraLook = new Vec3(camera.getLookVector());
               if (this.finiteDirection(cameraLook)) {
                  FixedWingGunSight var22 = FixedWingGunSight.INSTANCE;
                  Player var10002 = (Player)$this$renderHelicopterBarrelCross.getPlayer();
                  float var10003 = $this$renderHelicopterBarrelCross.getPartialTick();
                  Vec3 var10004 = camera.getPosition();
                  Intrinsics.checkNotNullExpressionValue(var10004, "getPosition(...)");
                  Vec3 var10005 = entity.getViewVector($this$renderHelicopterBarrelCross.getPartialTick());
                  Intrinsics.checkNotNullExpressionValue(var10005, "getViewVector(...)");
                  FixedWingGunSight.Sight ballistic = var22.pilotBallisticSight(entity, var10002, var10003, var10004, var10005);
                  if (ballistic.getPoint().subtract(camera.getPosition()).dot(cameraLook.normalize()) > 0.0) {
                     Vec3 screen = VectorToolKt.worldToScreen(ballistic.getPoint());
                     if (screen.z > 0.0) {
                        double var14 = screen.x;
                        if (!Double.isInfinite(var14) && !Double.isNaN(var14)) {
                           var14 = screen.y;
                           if (!Double.isInfinite(var14) && !Double.isNaN(var14)) {
                              this.drawPodCross($this$renderHelicopterBarrelCross, (float)screen.x, (float)screen.y, ballistic.getGunSolved());
                           }
                        }
                     }
                  }
               }
            }
         }

         if (sight) {
            this.drawSightCentre($this$renderHelicopterBarrelCross, centerX, centerY);
         }
      }
   }

   private final void drawPodCross(RenderContext $this$drawPodCross, float x, float y, boolean laid) {
      Float gap = (float)Minecraft.getInstance().getWindow().getGuiScale();
      float it = gap.floatValue();
      int $i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 = 0;
      Float var10000 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? gap : null;
      float scale = var10000 != null ? var10000 : 1.0F;
      int core = RangesKt.coerceAtLeast(Math.round(scale * 0.7F), 1);
      int gapx = Math.round(scale * 2.5F);
      int reach = Math.round(scale * 9.0F);
      $i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 = -(core / 2);
      int b = $i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 + core;
      PoseStack pose = $this$drawPodCross.getGuiGraphics().pose();
      pose.pushPose();
      pose.translate(x, y, 0.0F);
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F);
      int coreColor = laid ? POD_CROSS_LAID : POD_CROSS_TRANSIT;
      Pair[] var14 = new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, coreColor)};

      for (Pair var20 : CollectionsKt.listOf(var14)) {
         int edge = ((Number)var20.component1()).intValue();
         int color = ((Number)var20.component2()).intValue();
         $this$drawPodCross.getGuiGraphics()
            .fill($i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 - edge, -reach - edge, b + edge, -gapx + edge, color);
         $this$drawPodCross.getGuiGraphics().fill($i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 - edge, gapx - edge, b + edge, reach + edge, color);
         $this$drawPodCross.getGuiGraphics()
            .fill(-reach - edge, $i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 - edge, -gapx + edge, b + edge, color);
         $this$drawPodCross.getGuiGraphics().fill(gapx - edge, $i$a$_takeIf_VehicleCrosshairOverlay$drawPodCross$scale$1 - edge, reach + edge, b + edge, color);
      }

      pose.popPose();
   }

   private final void drawSightCentre(RenderContext $this$drawSightCentre, float x, float y) {
      Float near = (float)Minecraft.getInstance().getWindow().getGuiScale();
      float it = near.floatValue();
      int $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 = 0;
      Float var10000 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? near : null;
      float scale = var10000 != null ? var10000 : 1.0F;
      PoseStack pose = $this$drawSightCentre.getGuiGraphics().pose();
      pose.pushPose();
      pose.translate(x, y, 0.0F);
      pose.scale(1.0F / scale, 1.0F / scale, 1.0F);
      int nearx = Math.round(scale * 10.0F);
      int far = Math.round(scale * 14.0F);
      $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 = Math.max(1, Math.round(scale * 0.5F));
      Pair[] var10 = new Pair[]{TuplesKt.to(1, 1881811498), TuplesKt.to(0, -1)};

      for (Pair var16 : CollectionsKt.listOf(var10)) {
         int edge = ((Number)var16.component1()).intValue();
         int color = ((Number)var16.component2()).intValue();
         $this$drawSightCentre.getGuiGraphics()
            .fill(
               -$i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 - edge,
               -far - edge,
               $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 + edge,
               -nearx + edge,
               color
            );
         $this$drawSightCentre.getGuiGraphics()
            .fill(
               -$i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 - edge,
               nearx - edge,
               $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 + edge,
               far + edge,
               color
            );
         $this$drawSightCentre.getGuiGraphics()
            .fill(
               -far - edge,
               -$i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 - edge,
               -nearx + edge,
               $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 + edge,
               color
            );
         $this$drawSightCentre.getGuiGraphics()
            .fill(
               nearx - edge,
               -$i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 - edge,
               far + edge,
               $i$a$_takeIf_VehicleCrosshairOverlay$drawSightCentre$scale$1 + edge,
               color
            );
      }

      pose.popPose();
   }

   private final VehicleCrosshairOverlay.BarrelAim resolveBarrelAim(
      RenderContext $this$resolveBarrelAim, VehicleEntity entity, int seatIndex, int proxyWeaponIndex, boolean throughSight
   ) {
      VehicleAimReticleProfileProvider provider = entity instanceof VehicleAimReticleProfileProvider ? (VehicleAimReticleProfileProvider)entity : null;
      int weaponIndex = proxyWeaponIndex >= 0 ? proxyWeaponIndex : entity.getPrimaryWeaponIndex(seatIndex);
      GunData var10000 = entity.getGunData(seatIndex, weaponIndex);
      if (var10000 == null) {
         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
      } else {
         GunData gunData = var10000;
         if (VehicleWeaponGuidance.isAtgm(gunData) && !gunData.getDefault().getBarrelMarker()) {
            return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
         } else {
            VehicleAimReticleProfile var103 = null;
            VehicleMuzzleFrame var105 = null;
            label511: {
               if (provider != null) {
                  var103 = provider.getVehicleAimReticleProfile(seatIndex, weaponIndex);
                  if (var103 != null) {
                     break label511;
                  }
               }

               if (entity.getVehicleType() != VehicleType.HELICOPTER) {
                  return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
               }

               var103 = HELICOPTER_BARREL_RETICLE;
            }

            VehicleAimReticleProfile profile = var103;
            VehicleAimProfile aimProfile = entity.resolveVehicleAimProfile(seatIndex, weaponIndex);
            VehicleAimPresentationFrame var104;
            if (aimProfile != null) {
               int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$frame$1 = 0;
               var104 = entity.resolveAimPresentationFrame(aimProfile.getChannel(), seatIndex, weaponIndex, $this$resolveBarrelAim.getPartialTick());
            } else {
               var104 = null;
            }

            VehicleAimPresentationFrame frame;
            label512: {
               frame = var104;
               if (frame != null) {
                  var105 = frame.getMuzzle();
                  if (var105 != null) {
                     break label512;
                  }
               }

               if (proxyWeaponIndex >= 0) {
                  String var106 = entity.getGunName(seatIndex, weaponIndex);
                  if (var106 != null) {
                     String it = var106;
                     int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$muzzle$1 = 0;
                     var105 = entity.resolveMuzzleFrame(it, $this$resolveBarrelAim.getPartialTick());
                  } else {
                     var105 = null;
                  }
               } else {
                  if (entity.resolveVehicleFlightStrategy() == null && entity.getVehicleType() != VehicleType.HELICOPTER) {
                     return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
                  }

                  var105 = entity.resolveMuzzleFrame((Entity)$this$resolveBarrelAim.getPlayer(), $this$resolveBarrelAim.getPartialTick());
               }

               if (var105 == null) {
                  return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
               }
            }

            VehicleMuzzleFrame muzzle = var105;
            Vec3 origin = muzzle.getPosition();
            Vec3 direction = muzzle.getDirection();
            if (!(direction.lengthSqr() < 1.0E-6)) {
               double actualDirection = direction.x;
               if (!Double.isInfinite(actualDirection) && !Double.isNaN(actualDirection)) {
                  actualDirection = direction.y;
                  if (!Double.isInfinite(actualDirection) && !Double.isNaN(actualDirection)) {
                     actualDirection = direction.z;
                     if (!Double.isInfinite(actualDirection) && !Double.isNaN(actualDirection)) {
                        Object var108 = null;
                        Object var107 = null;
                        Vec3 var116 = null;
                        Object var109 = null;
                        Double var113 = 0.0;
                        Vec3 actualDirectionx = direction.normalize();
                        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
                        Vec3 cameraLook = new Vec3(camera.getLookVector());
                        if (!this.finiteDirection(cameraLook)) {
                           return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
                        }

                        VehicleGeometricZeroDistanceClient.ActiveFcsView zero;
                        VehicleGunnerSightClient.Sight sight;
                        label467: {
                           sight = entity.resolveVehicleFlightStrategy() != null && !throughSight
                              ? null
                              : VehicleGunnerSightClient.INSTANCE
                                 .frameSight(entity, (Player)$this$resolveBarrelAim.getPlayer(), $this$resolveBarrelAim.getPartialTick());
                           zero = VehicleGeometricZeroDistanceClient.activeFcsState((Player)$this$resolveBarrelAim.getPlayer());
                           if (zero != null) {
                              int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$zeroRange$1 = 0;
                              VehicleGeometricZeroDistanceClient.ActiveFcsView zeroElevation = zero.getStatus() == VehicleGeometricZeroWireStatus.SOLUTION
                                 ? zero
                                 : null;
                              if (zeroElevation != null) {
                                 var107 = zeroElevation.getMeasuredRangeBlocks();
                                 break label467;
                              }
                           }

                           var107 = null;
                        }

                        Double zeroRange;
                        label461: {
                           zeroRange = var107 != null ? ((Number)var107).doubleValue() : null;
                           if (zero != null) {
                              int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$zeroElevation$1 = 0;
                              VehicleGeometricZeroDistanceClient.ActiveFcsView impact = zero.getStatus() == VehicleGeometricZeroWireStatus.SOLUTION
                                 ? zero
                                 : null;
                              if (impact != null) {
                                 var108 = impact.getElevationOffsetDegrees();
                                 break label461;
                              }
                           }

                           var108 = null;
                        }

                        Double zeroElevation;
                        zeroElevation = var108 != null ? ((Number)var108).doubleValue() : null;
                        label454:
                        if (sight != null && zeroRange != null) {
                           NominalShotCaptureResult capture = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(
                              entity, (Entity)$this$resolveBarrelAim.getPlayer(), $this$resolveBarrelAim.getPartialTick()
                           );
                           NominalShotSnapshot var110 = capture.getSnapshot();
                           if (var110 != null) {
                              NominalShotSnapshot aimPoint = var110;
                              int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$impact$1 = 0;
                              NominalShotSnapshot var111 = aimPoint.getSelectedWeaponIndex() == weaponIndex ? aimPoint : null;
                              if (var111 != null) {
                                 NominalShotSnapshot shot = var111;
                                 $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$impact$1 = 0;
                                 var109 = VehicleRangeBallistics.INSTANCE.atRangePlane(shot, sight.getOrigin(), sight.getDirection(), zeroRange);
                                 break label454;
                              }
                           }

                           var109 = null;
                        } else {
                           var109 = null;
                        }

                        Vec3 impact;
                        Vec3 turretMuzzle;
                        label435: {
                           impact = ((Vec3)var109);
                           turretMuzzle = frame == null
                                 || frame.getChannel() != VehicleAimChannel.TURRET
                                    && (
                                       frame.getChannel() != VehicleAimChannel.PASSENGER_WEAPON
                                          || !HelicopterTurretAim.gunner(entity.getVehicleType(), frame.getChannel(), seatIndex)
                                    )
                              ? null
                              : frame.getMuzzle().getPosition();
                           if (frame != null) {
                              Float var71 = frame.getLaidRangeBlocks();
                              float it = var71.floatValue();
                              int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$presentedLaidRange$1 = 0;
                              Float var112 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? var71 : null;
                              if (var112 != null) {
                                 var113 = (double)var112.floatValue();
                                 break label435;
                              }
                           }

                           var113 = null;
                        }

                        Double presentedLaidRange = var113;
                        Vec3 var114;
                        if (sight != null) {
                           int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$sightPoint$1 = 0;
                           double range = zeroRange != null
                              ? resolveBarrelAim$laidRange(sight, turretMuzzle, entity, $this$resolveBarrelAim, zeroRange)
                              : (
                                 presentedLaidRange != null
                                    ? presentedLaidRange
                                    : resolveBarrelAim$laidRange(sight, turretMuzzle, entity, $this$resolveBarrelAim, sight.getRange())
                              );
                           var114 = sight.getOrigin().add(sight.getDirection().scale(range));
                        } else {
                           var114 = null;
                        }

                        label418: {
                           Vec3 sightPoint = var114;
                           if (sightPoint != null) {
                              int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$aimPoint$1 = 0;
                              VehicleSightConvergence var115 = VehicleSightConvergence.INSTANCE;
                              Intrinsics.checkNotNull(actualDirectionx);
                              var116 = var115.borePointNear(origin, actualDirectionx, sightPoint);
                              if (var116 != null) {
                                 break label418;
                              }
                           }

                           var116 = origin.add(actualDirectionx.scale(160.0));
                        }

                        Vec3 aimPoint = var116;
                        if (aimPoint.subtract(camera.getPosition()).dot(cameraLook.normalize()) <= 0.0) {
                           Intrinsics.checkNotNull(aimPoint);
                           return this.behindBarrelAim($this$resolveBarrelAim, aimPoint, profile.getClampMarginPixels());
                        }

                        Intrinsics.checkNotNull(aimPoint);
                        Vec3 projected = VectorToolKt.worldToScreen(aimPoint);
                        double projectedX = projected.x;
                        double projectedY = projected.y;
                        if (!Double.isInfinite(projectedX) && !Double.isNaN(projectedX) && !Double.isInfinite(projectedY) && !Double.isNaN(projectedY)) {
                           Object var118 = null;
                           Vec3 var121 = null;
                           Vec3 var124 = null;
                           if (projected.z <= 0.0) {
                              return this.behindBarrelAim($this$resolveBarrelAim, aimPoint, profile.getClampMarginPixels());
                           }

                           VehicleAimLead.Lead var117;
                           if (sight != null) {
                              int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$lead$1 = 0;
                              var117 = VehicleGunnerSightClient.INSTANCE
                                 .ledBore(entity, (Player)$this$resolveBarrelAim.getPlayer(), frame, sight, $this$resolveBarrelAim.getPartialTick());
                           } else {
                              var117 = null;
                           }

                           VehicleAimLead.Lead lead = var117;
                           label395:
                           if (sight != null && lead != null) {
                              VehicleSightConvergence var119 = VehicleSightConvergence.INSTANCE;
                              Vec3 var10001 = lead.getMuzzle();
                              Vec3 var10002 = lead.getDirection();
                              Vec3 var10003 = sight.getOrigin();
                              Vec3 var10004 = sight.getDirection();
                              double var10005;
                              if (zeroRange != null) {
                                 double centerResidual = zeroRange.doubleValue();
                                 Vec3 var56 = var10004;
                                 Vec3 var55 = var10003;
                                 Vec3 var53 = var10002;
                                 Vec3 var52 = var10001;
                                 VehicleSightConvergence var51 = var119;
                                 int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$ledScreen$1 = 0;
                                 double var57 = resolveBarrelAim$laidRange(sight, turretMuzzle, entity, $this$resolveBarrelAim, centerResidual);
                                 var119 = var51;
                                 var10001 = var52;
                                 var10002 = var53;
                                 var10003 = var55;
                                 var10004 = var56;
                                 var10005 = var57;
                              } else {
                                 var10005 = lead.pairedRange(presentedLaidRange);
                              }

                              var10003 = var10003.add(var10004.scale(var10005));
                              Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
                              Vec3 commandDirection = var119.borePointNear(var10001, var10002, var10003);
                              if (commandDirection != null) {
                                 int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$ledScreen$2 = 0;
                                 Vec3 var80 = commandDirection.subtract(camera.getPosition()).dot(cameraLook.normalize()) > 0.0 ? commandDirection : null;
                                 if (var80 != null) {
                                    Vec3 cameraOrigin = VectorToolKt.worldToScreen(var80);
                                    if (cameraOrigin != null) {
                                       boolean var120 = false;
                                       label379: {
                                          int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$ledScreen$3 = 0;
                                          double var40 = cameraOrigin.x;
                                          if (!Double.isInfinite(var40) && !Double.isNaN(var40)) {
                                             var40 = cameraOrigin.y;
                                             if (!Double.isInfinite(var40) && !Double.isNaN(var40)) {
                                                var120 = true;
                                                break label379;
                                             }
                                          }

                                          var120 = false;
                                       }

                                       var118 = var120 ? cameraOrigin : null;
                                       break label395;
                                    }
                                 }
                              }

                              var118 = null;
                           } else {
                              var118 = null;
                           }

                           Vec3 ledScreen;
                           ledScreen = ((Vec3)var118);
                           var121 = sight != null
                              ? VehicleSightConvergence.INSTANCE
                                 .direction(
                                    origin,
                                    sight.getOrigin(),
                                    sight.getDirection(),
                                    resolveBarrelAim$laidRange(sight, turretMuzzle, entity, $this$resolveBarrelAim, sight.getRange())
                                 )
                              : null;
                           label368:
                           if (var121 == null) {
                              Vec3 var122 = $this$resolveBarrelAim.getPlayer().getViewVector($this$resolveBarrelAim.getPartialTick());
                              if (var122 != null) {
                                 Vec3 var83 = var122;
                                 int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$commandDirection$1 = 0;
                                 Vec3 var123 = this.finiteDirection(var83) ? var83 : null;
                                 if (var123 != null) {
                                    var121 = var123.normalize();
                                    break label368;
                                 }
                              }

                              var121 = null;
                           }

                           boolean directionAligned;
                           label355: {
                              Vec3 commandDirection = var121;
                              directionAligned = commandDirection != null
                                 && aimProfile != null
                                 && java.lang.Math.toDegrees(java.lang.Math.acos(RangesKt.coerceIn(actualDirectionx.dot(commandDirection), -1.0, 1.0)))
                                    <= aimProfile.getLockToleranceDegrees();
                              Vec3 cameraOrigin = camera.getPosition();
                              Vec3 cameraDirection = cameraLook.normalize();
                              if (impact != null) {
                                 int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$impactProjection$1 = 0;
                                 Vec3 var86 = impact.subtract(cameraOrigin).dot(cameraDirection) > 0.0 ? impact : null;
                                 if (var86 != null) {
                                    Vec3 var90 = VectorToolKt.worldToScreen(var86);
                                    if (var90 != null) {
                                       boolean var125 = false;
                                       label343: {
                                          int $i$a$_takeIf_VehicleCrosshairOverlay$resolveBarrelAim$impactProjection$2 = 0;
                                          double reticleY = var90.x;
                                          if (!Double.isInfinite(reticleY) && !Double.isNaN(reticleY)) {
                                             reticleY = var90.y;
                                             if (!Double.isInfinite(reticleY) && !Double.isNaN(reticleY)) {
                                                var125 = true;
                                                break label343;
                                             }
                                          }

                                          var125 = false;
                                       }

                                       var124 = var125 ? var90 : null;
                                       break label355;
                                    }
                                 }
                              }

                              var124 = null;
                           }

                           Vec3 impactProjection = var124;
                           double var91 = (impactProjection != null ? impactProjection.x : projectedX) - $this$resolveBarrelAim.getScreenWidth() / 2.0;
                           double var94 = (impactProjection != null ? impactProjection.y : projectedY) - $this$resolveBarrelAim.getScreenHeight() / 2.0;
                           double centerResidual = java.lang.Math.hypot(var91, var94);
                           boolean locked = frame != null
                              && !frame.getContinuityReprojected()
                              && frame.getAim().getLockedDiagnostic()
                              && (zeroRange != null ? impactProjection != null : directionAligned)
                              && centerResidual <= profile.getCenterSnapPixels();
                           double var126 = impactProjection != null ? impactProjection.x : projectedX;
                           double var129;
                           if (ledScreen != null) {
                              double var99 = var126;
                              int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$reticleX$1 = 0;
                              double var101 = ledScreen.x - projectedX;
                              var126 = var99;
                              var129 = var101;
                           } else {
                              var129 = 0.0;
                           }

                           double reticleX = var126 + var129;
                           double var127 = impactProjection != null ? impactProjection.y : projectedY;
                           if (ledScreen != null) {
                              double var100 = var127;
                              int $i$a$_let_VehicleCrosshairOverlay$resolveBarrelAim$reticleY$1 = 0;
                              double var102 = ledScreen.y - projectedY;
                              var127 = var100;
                              var129 = var102;
                           } else {
                              var129 = 0.0;
                           }

                           double reticleY = var127 + var129;
                           if (java.lang.Math.hypot(
                                 reticleX - $this$resolveBarrelAim.getScreenWidth() / 2.0, reticleY - $this$resolveBarrelAim.getScreenHeight() / 2.0
                              )
                              <= 1.0) {
                              reticleX = $this$resolveBarrelAim.getScreenWidth() / 2.0;
                              reticleY = $this$resolveBarrelAim.getScreenHeight() / 2.0;
                           }

                           Double edgeAngle = VehicleReticleEdge.edgeAngle(
                              0.0,
                              0.0,
                              1.0,
                              reticleX,
                              reticleY,
                              $this$resolveBarrelAim.getScreenWidth(),
                              $this$resolveBarrelAim.getScreenHeight(),
                              lastBarrelEdgeAngle
                           );
                           if (edgeAngle != null) {
                              lastBarrelEdgeAngle = edgeAngle;
                           }

                           Double var128;
                           if (impactProjection == null) {
                              var128 = null;
                           } else {
                              var128 = zeroElevation;
                              if (zeroElevation == null) {
                                 int $i$a$_checkNotNull_VehicleCrosshairOverlay$resolveBarrelAim$solutionElevation$1 = 0;
                                 String var98 = "fire-control impact point without an elevation offset (vehicle " + entity.getId() + " seat " + seatIndex + ")";
                                 throw new IllegalStateException(var98.toString());
                              }
                           }

                           Double solutionElevation = var128;
                           return new VehicleCrosshairOverlay.BarrelAim.Projected(
                              new VehicleCrosshairOverlay.BarrelReticle(
                                 projectedX,
                                 projectedY,
                                 locked,
                                 impactProjection != null ? impactProjection.x : null,
                                 impactProjection != null ? impactProjection.y : null,
                                 profile.getClampMarginPixels(),
                                 reticleX,
                                 reticleY,
                                 solutionElevation
                              ),
                              edgeAngle
                           );
                        }

                        return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
                     }
                  }
               }
            }

            return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
         }
      }
   }

   // $VF: synthetic method
   static VehicleCrosshairOverlay.BarrelAim resolveBarrelAim$default(
      VehicleCrosshairOverlay var0, RenderContext var1, VehicleEntity var2, int var3, int var4, boolean var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var4 = -1;
      }

      if ((var6 & 8) != 0) {
         var5 = false;
      }

      return var0.resolveBarrelAim(var1, var2, var3, var4, var5);
   }

   private final VehicleCrosshairOverlay.BarrelAim behindBarrelAim(RenderContext $this$behindBarrelAim, Vec3 point, int margin) {
      if (ClientEventHandler.modelViewMatrix == null) {
         return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
      } else {
         Matrix4f view = ClientEventHandler.modelViewMatrix;
         if (ClientEventHandler.projectionMatrix == null) {
            return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
         } else {
            Matrix4f projection = ClientEventHandler.projectionMatrix;
            Vec3 relative = point.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
            Vector4d clip = new Vector4d(relative.x, relative.y, relative.z, 1.0);
            clip.mul((Matrix4fc)view);
            clip.mul((Matrix4fc)projection);
            double right = clip.x * $this$behindBarrelAim.getScreenWidth();
            double up = clip.y * $this$behindBarrelAim.getScreenHeight();
            double forward = clip.w * $this$behindBarrelAim.getScreenHeight() * projection.m11();
            if (!Double.isInfinite(right)
               && !Double.isNaN(right)
               && !Double.isInfinite(up)
               && !Double.isNaN(up)
               && !Double.isInfinite(forward)
               && !Double.isNaN(forward)) {
               Double var10000 = VehicleReticleEdge.edgeAngle(
                  right,
                  up,
                  forward,
                  Double.NaN,
                  Double.NaN,
                  $this$behindBarrelAim.getScreenWidth(),
                  $this$behindBarrelAim.getScreenHeight(),
                  lastBarrelEdgeAngle
               );
               if (var10000 != null) {
                  double angle = var10000;
                  lastBarrelEdgeAngle = angle;
                  return new VehicleCrosshairOverlay.BarrelAim.Behind(angle, margin);
               } else {
                  return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
               }
            } else {
               return VehicleCrosshairOverlay.BarrelAim.NoBarrel.INSTANCE;
            }
         }
      }
   }

   private final void renderCcipIndicator(RenderContext $this$renderCcipIndicator, VehicleEntity entity) {
      if (!VehicleCcipPresentation.impactIndicatorsEnabled()) {
         ccipScreenSmoother.reset();
      } else {
         VehicleCcipPresentation.View var10000 = VehicleCcipPresentation.activeView(
            (Player)$this$renderCcipIndicator.getPlayer(), $this$renderCcipIndicator.getPartialTick()
         );
         if (var10000 == null) {
            int $i$a$_run_VehicleCrosshairOverlay$renderCcipIndicator$view$1 = 0;
            ccipScreenSmoother.reset();
         } else {
            VehicleCcipPresentation.View view = var10000;
            NominalShotResult result = view.getResult();
            if (result.getStatus() != NominalShotStatus.IMPACT && result.getStatus() != NominalShotStatus.WATER_SURFACE_IMPACT) {
               ccipScreenSmoother.reset();
               VehicleCcipPresentation.reportProjection(
                  (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.NOT_EVALUATED
               );
            } else {
               Vec3 impact = VehicleCcipPresentation.presentationPoint();
               if (impact != null) {
                  double toPoint = impact.x;
                  if (!Double.isInfinite(toPoint) && !Double.isNaN(toPoint)) {
                     toPoint = impact.y;
                     if (!Double.isInfinite(toPoint) && !Double.isNaN(toPoint)) {
                        toPoint = impact.z;
                        if (!Double.isInfinite(toPoint) && !Double.isNaN(toPoint)) {
                           Vec3 toPointx = impact.subtract($this$renderCcipIndicator.getCameraPos());
                           Vec3 look = new Vec3($this$renderCcipIndicator.getCamera().getLookVector());
                           if (!(look.lengthSqr() <= 1.0E-8) && !(toPointx.dot(look.normalize()) <= 0.0)) {
                              Vec3 projected = VectorToolKt.worldToScreen(impact);
                              double x = projected.x;
                              if (!Double.isInfinite(x) && !Double.isNaN(x)) {
                                 x = projected.y;
                                 if (!Double.isInfinite(x) && !Double.isNaN(x)) {
                                    if (!(projected.x < 0.0)
                                       && !(projected.x >= $this$renderCcipIndicator.getScreenWidth())
                                       && !(projected.y < 0.0)
                                       && !(projected.y >= $this$renderCcipIndicator.getScreenHeight())) {
                                       if (!(projected.x < 8.0)
                                          && !(projected.x >= $this$renderCcipIndicator.getScreenWidth() - 8)
                                          && !(projected.y < 8.0)
                                          && !(projected.y >= $this$renderCcipIndicator.getScreenHeight() - 8)) {
                                          VehicleCrosshairOverlay.CcipScreenSmoother var18 = ccipScreenSmoother;
                                          Level var10001 = entity.level();
                                          Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
                                          UUID var10002 = $this$renderCcipIndicator.getPlayer().getUUID();
                                          Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                                          int var10003 = entity.getId();
                                          UUID var10004 = entity.getUUID();
                                          Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
                                          if (!var18.update(
                                             var10001,
                                             var10002,
                                             var10003,
                                             var10004,
                                             view.getSeatIndex(),
                                             view.getSelectedWeaponIndex(),
                                             view.getWeaponName(),
                                             result.getStatus(),
                                             projected.x,
                                             projected.y,
                                             RangesKt.coerceIn($this$renderCcipIndicator.getMc().getDeltaFrameTime() / 20.0, 0.0, 0.25)
                                          )) {
                                             VehicleCcipPresentation.reportProjection(
                                                (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE
                                             );
                                             return;
                                          }

                                          int xx = MathKt.roundToInt(ccipScreenSmoother.getX());
                                          int y = MathKt.roundToInt(ccipScreenSmoother.getY());
                                          if ((8 <= xx ? xx < $this$renderCcipIndicator.getScreenWidth() - 8 : false)
                                             && (8 <= y ? y < $this$renderCcipIndicator.getScreenHeight() - 8 : false)) {
                                             VehicleCcipPresentation.reportProjection(
                                                (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.VISIBLE
                                             );
                                             ResourceLocation texture = CollectionsKt.contains(GROUND_CCIP_TYPES, entity.getVehicleType())
                                                ? CCIP_TANK_TEXTURE
                                                : CCIP_TEXTURE;
                                             $this$renderCcipIndicator.getGuiGraphics().blit(texture, xx - 8, y - 8, 0.0F, 0.0F, 16, 16, 16, 16);
                                             return;
                                          }

                                          ccipScreenSmoother.reset();
                                          VehicleCcipPresentation.reportProjection(
                                             (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.MARGIN_CLIPPED
                                          );
                                          return;
                                       }

                                       ccipScreenSmoother.reset();
                                       VehicleCcipPresentation.reportProjection(
                                          (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.MARGIN_CLIPPED
                                       );
                                       return;
                                    }

                                    ccipScreenSmoother.reset();
                                    VehicleCcipPresentation.reportProjection(
                                       (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.OFFSCREEN
                                    );
                                    return;
                                 }
                              }

                              ccipScreenSmoother.reset();
                              VehicleCcipPresentation.reportProjection(
                                 (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE
                              );
                              return;
                           }

                           ccipScreenSmoother.reset();
                           VehicleCcipPresentation.reportProjection(
                              (Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.BEHIND_CAMERA
                           );
                           return;
                        }
                     }
                  }
               }

               ccipScreenSmoother.reset();
               VehicleCcipPresentation.reportProjection((Player)$this$renderCcipIndicator.getPlayer(), VehicleCcipPresentation.ProjectionDiagnostic.NON_FINITE);
            }
         }
      }
   }

   private final boolean finiteDirection(Vec3 direction) {
      double var2 = direction.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = direction.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = direction.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2) && direction.lengthSqr() > 1.0E-8) {
               return true;
            }
         }
      }

      return false;
   }

   private final void drawAimStateMarker(RenderContext $this$drawAimStateMarker, double x, double y, boolean locked, VehicleEntity entity) {
      ResourceLocation texture = this.resolvePhysicalCrosshairTexture(entity, locked);
      if (!Intrinsics.areEqual(texture, CROSSHAIR_B_TEXTURE)) {
         String var10000 = texture.getPath();
         String var10001 = CROSSHAIR_B_TEXTURE.getPath();
         Intrinsics.checkNotNullExpressionValue(var10001, "getPath(...)");
         if (!Intrinsics.areEqual(var10000, StringsKt.removeSuffix(var10001, ".png") + "_locked.png")) {
            RenderHelper.blit(
               $this$drawAimStateMarker.getGuiGraphics().pose(), texture, (float)(x - 16), (float)(y - 16), 0.0F, 0.0F, 32.0F, 32.0F, 32.0F, 32.0F, 1.0F
            );
            return;
         }
      }

      this.drawFineCircle($this$drawAimStateMarker, x, y, 3.2, locked ? -259981440 : -251676576, false);
   }

   private final void drawFineLine(RenderContext $this$drawFineLine, double x, double y, double endX, double endY, int color) {
      double length = java.lang.Math.hypot(endX - x, endY - y);
      if (!Double.isInfinite(length) && !Double.isNaN(length) && !(length > 4.0 * ($this$drawFineLine.getScreenWidth() + $this$drawFineLine.getScreenHeight()))
         )
       {
         PoseStack pose = $this$drawFineLine.getGuiGraphics().pose();
         pose.pushPose();
         pose.translate(x, y, 0.0);
         pose.mulPose(Axis.ZP.rotation((float)java.lang.Math.atan2(endY - y, endX - x)));
         pose.scale(0.25F, 0.25F, 1.0F);
         $this$drawFineLine.getGuiGraphics().fill(0, -1, RangesKt.coerceAtLeast(MathKt.roundToInt(length * 4), 1), 1, color);
         pose.popPose();
      }
   }

   private final void drawFineCircle(RenderContext $this$drawFineCircle, double x, double y, double radius, int color, boolean filled) {
      if (filled) {
         PoseStack pose = $this$drawFineCircle.getGuiGraphics().pose();
         pose.pushPose();
         pose.translate(x, y, 0.0);
         pose.scale(0.25F, 0.25F, 1.0F);
         double r = radius * 4;
         int row = -((int)r);
         int var14 = (int)r;
         if (row <= var14) {
            while (true) {
               int half = MathKt.roundToInt(java.lang.Math.sqrt(RangesKt.coerceAtLeast(r * r - row * row, 0.0)));
               $this$drawFineCircle.getGuiGraphics().fill(-half, row, half + 1, row + 1, color);
               if (row == var14) {
                  break;
               }

               row++;
            }
         }

         pose.popPose();
      } else {
         for (int i = 0; i < 40; i++) {
            double a = i * java.lang.Math.PI / 20;
            double b = (i + 1) * java.lang.Math.PI / 20;
            this.drawFineLine(
               $this$drawFineCircle,
               x + java.lang.Math.cos(a) * radius,
               y + java.lang.Math.sin(a) * radius,
               x + java.lang.Math.cos(b) * radius,
               y + java.lang.Math.sin(b) * radius,
               color
            );
         }
      }
   }

   private final ResourceLocation resolvePhysicalCrosshairTexture(VehicleEntity entity, boolean locked) {
      ResourceManager manager = Minecraft.getInstance().getResourceManager();
      if (manager != physicalCrosshairResourceManager) {
         physicalCrosshairResourceManager = manager;
         physicalCrosshairResourceCache.clear();
      }

      ResourceLocation var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
      ResourceLocation typeId = var10000;
      if (ClientEventHandler.zoomVehicle) {
         ResourceLocation base = new ResourceLocation(typeId.getNamespace(), "textures/overlay/vehicle/crosshair/" + typeId.getPath() + "_physical_zoom.png");
         int $i$a$_takeIf_VehicleCrosshairOverlay$resolvePhysicalCrosshairTexture$zoomTexture$1 = 0;
         VehicleCrosshairOverlay var10 = INSTANCE;
         Intrinsics.checkNotNull(manager);
         var10000 = var10.hasPhysicalCrosshairResource(manager, base) ? base : null;
      } else {
         var10000 = null;
      }

      ResourceLocation zoomTexture = var10000;
      var10000 = zoomTexture;
      if (zoomTexture == null) {
         var10000 = CROSSHAIR_B_TEXTURE;
      }

      ResourceLocation base = var10000;
      if (!locked) {
         return base;
      } else {
         String var10002 = base.getNamespace();
         String var10003 = base.getPath();
         Intrinsics.checkNotNullExpressionValue(var10003, "getPath(...)");
         ResourceLocation lockedTexture = new ResourceLocation(var10002, StringsKt.removeSuffix(var10003, ".png") + "_locked.png");
         Intrinsics.checkNotNull(manager);
         return this.hasPhysicalCrosshairResource(manager, lockedTexture) ? lockedTexture : base;
      }
   }

   private final boolean hasPhysicalCrosshairResource(ResourceManager manager, ResourceLocation location) {
      String var10000 = location.toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String key = var10000;
      Boolean present = physicalCrosshairResourceCache.get(key);
      if (present != null) {
         boolean it = present;
         int $i$a$_let_VehicleCrosshairOverlay$hasPhysicalCrosshairResource$1 = 0;
         return it;
      } else {
         if (physicalCrosshairResourceCache.size() >= 128) {
            Iterator $this$hasPhysicalCrosshairResource_u24lambda_u2434 = physicalCrosshairResourceCache.entrySet().iterator();
            int $i$a$_run_VehicleCrosshairOverlay$hasPhysicalCrosshairResource$2 = 0;
            if ($this$hasPhysicalCrosshairResource_u24lambda_u2434.hasNext()) {
               $this$hasPhysicalCrosshairResource_u24lambda_u2434.next();
               $this$hasPhysicalCrosshairResource_u24lambda_u2434.remove();
            }
         }

         boolean var9;
         try {
            var9 = manager.getResource(location).isPresent();
         } catch (RuntimeException var8) {
            var9 = false;
         }

         Boolean var10 = var9;
         physicalCrosshairResourceCache.put(key, var10);
         return var9;
      }
   }

   private static final ShaderInstance render$lambda$0() {
      return GameRenderer.getPositionTexShader();
   }

   private static final void render$lambda$1(String $finalCrosshairPath, Logger logger) {
      Intrinsics.checkNotNullParameter($finalCrosshairPath, "$finalCrosshairPath");
      Intrinsics.checkNotNullParameter(logger, "logger");
      logger.error("Failed to load crosshair texture for {}", $finalCrosshairPath);
   }

   private static final double resolveBarrelAim$laidRange(
      VehicleGunnerSightClient.Sight sight, Vec3 turretMuzzle, VehicleEntity $entity, RenderContext $this_resolveBarrelAim, double range
   ) {
      return sight != null && turretMuzzle != null
         ? VehicleSightConvergence.INSTANCE
            .turretConvergenceRange($entity, turretMuzzle, sight.getOrigin(), sight.getDirection(), range, $this_resolveBarrelAim.getPartialTick())
         : range;
   }

   static {
      Pair[] var0 = new Pair[]{
         TuplesKt.to("@VehicleUsApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_apc.png")),
         TuplesKt.to("@VehicleUsTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/us_tank.png")),
         TuplesKt.to("@VehicleRuApc", Mod.Companion.loc("textures/overlay/vehicle/crosshair/ru_apc.png")),
         TuplesKt.to("@VehicleCnTank", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_tank.png")),
         TuplesKt.to("@VehicleCommonMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_missile.png")),
         TuplesKt.to("@VehicleCommonSeekMissile", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_seek_missile.png")),
         TuplesKt.to("@VehicleCommonGun", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
         TuplesKt.to("@VehicleCommonGunDynamic", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_gun.png")),
         TuplesKt.to("@VehicleCommonCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon.png")),
         TuplesKt.to("@VehicleCommonCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cross.png")),
         TuplesKt.to("@VehicleDynamicCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_dynamic_cross.png")),
         TuplesKt.to("@VehicleFixedPoint", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_fixed_point.png")),
         TuplesKt.to("@VehicleCnHpjZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/cn_hpj_zooming.png")),
         TuplesKt.to("@VehicleCommonCannonZooming", Mod.Companion.loc("textures/overlay/vehicle/crosshair/common_cannon_zooming.png")),
         TuplesKt.to("@VehicleLaserCannon", Mod.Companion.loc("textures/overlay/vehicle/crosshair/laser_cannon.png")),
         TuplesKt.to("@AirCraftCommon", Mod.Companion.loc("textures/overlay/vehicle/aircraft/common.png")),
         TuplesKt.to("@NoCross", Mod.Companion.loc("textures/overlay/vehicle/crosshair/empty.png"))
      };
      CROSSHAIR_MAP = MapsKt.mapOf(var0);
      double[] var1 = new double[]{-1.0, 1.0};
      EDGE_CHEVRON_SIDES = var1;
      double[] var2 = new double[]{-0.25, 0.0, 0.25};
      EDGE_CHEVRON_STROKE_OFFSETS = var2;
      String[] var3 = new String[]{"Turret", "Barrel"};
      HUD_FRAME_DIRECTIONS = SetsKt.setOf(var3);
      VehicleType[] var4 = new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.ARTILLERY, VehicleType.DEFENSE};
      GROUND_CCIP_TYPES = SetsKt.setOf(var4);
   }

      private abstract static sealed class BarrelAim
      permits VehicleCrosshairOverlay.BarrelAim.Behind,
      VehicleCrosshairOverlay.BarrelAim.NoBarrel,
      VehicleCrosshairOverlay.BarrelAim.Projected {
      private BarrelAim() {
      }

      @Nullable
      public Double getEdgeAngle() {
         return null;
      }

      public int getEdgeMargin() {
         return 0;
      }

      // $VF: synthetic method
      public BarrelAim(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Behind extends VehicleCrosshairOverlay.BarrelAim {
         private final double edgeAngle;
         private final int edgeMargin;

         public Behind(double edgeAngle, int edgeMargin) {
            super(null);
            this.edgeAngle = edgeAngle;
            this.edgeMargin = edgeMargin;
         }

         @NotNull
         @Override
         public Double getEdgeAngle() {
            return this.edgeAngle;
         }

         @Override
         public int getEdgeMargin() {
            return this.edgeMargin;
         }
      }

            public static final class NoBarrel extends VehicleCrosshairOverlay.BarrelAim {
         @NotNull
         public static final VehicleCrosshairOverlay.BarrelAim.NoBarrel INSTANCE = new VehicleCrosshairOverlay.BarrelAim.NoBarrel();

         private NoBarrel() {
            super(null);
         }
      }

            public static final class Projected extends VehicleCrosshairOverlay.BarrelAim {
         @NotNull
         private final VehicleCrosshairOverlay.BarrelReticle reticle;
         @Nullable
         private final Double edgeAngle;

         public Projected(@NotNull VehicleCrosshairOverlay.BarrelReticle reticle, @Nullable Double edgeAngle) {
            super(null);
            Intrinsics.checkNotNullParameter(reticle, "reticle");
            this.reticle = reticle;
            this.edgeAngle = edgeAngle;
         }

         @NotNull
         public final VehicleCrosshairOverlay.BarrelReticle getReticle() {
            return this.reticle;
         }

         @Nullable
         @Override
         public Double getEdgeAngle() {
            return this.edgeAngle;
         }

         @Override
         public int getEdgeMargin() {
            return this.reticle.getClampMargin();
         }
      }
   }

      private static final class BarrelReticle {
      private final double x;
      private final double y;
      private final boolean locked;
      @Nullable
      private final Double impactX;
      @Nullable
      private final Double impactY;
      private final int clampMargin;
      private final double reticleX;
      private final double reticleY;
      @Nullable
      private final Double solutionElevationDegrees;

      public BarrelReticle(
         double x,
         double y,
         boolean locked,
         @Nullable Double impactX,
         @Nullable Double impactY,
         int clampMargin,
         double reticleX,
         double reticleY,
         @Nullable Double solutionElevationDegrees
      ) {
         this.x = x;
         this.y = y;
         this.locked = locked;
         this.impactX = impactX;
         this.impactY = impactY;
         this.clampMargin = clampMargin;
         this.reticleX = reticleX;
         this.reticleY = reticleY;
         this.solutionElevationDegrees = solutionElevationDegrees;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final boolean getLocked() {
         return this.locked;
      }

      @Nullable
      public final Double getImpactX() {
         return this.impactX;
      }

      @Nullable
      public final Double getImpactY() {
         return this.impactY;
      }

      public final int getClampMargin() {
         return this.clampMargin;
      }

      public final double getReticleX() {
         return this.reticleX;
      }

      public final double getReticleY() {
         return this.reticleY;
      }

      @Nullable
      public final Double getSolutionElevationDegrees() {
         return this.solutionElevationDegrees;
      }
   }

      private static final class CcipScreenSmoother {
      @Nullable
      private Object levelReference;
      @Nullable
      private UUID playerUuid;
      private int vehicleId;
      @Nullable
      private UUID vehicleUuid;
      private int seatIndex = -1;
      private int selectedWeaponIndex = -1;
      @Nullable
      private String weaponName;
      @Nullable
      private NominalShotStatus status;
      private boolean initialized;
      private double x;
      private double y;

      public CcipScreenSmoother() {
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final void reset() {
         this.levelReference = null;
         this.playerUuid = null;
         this.vehicleUuid = null;
         this.weaponName = null;
         this.status = null;
         this.seatIndex = -1;
         this.selectedWeaponIndex = -1;
         this.vehicleId = 0;
         this.initialized = false;
         this.x = 0.0;
         this.y = 0.0;
      }

      public final boolean update(
         @NotNull Object level,
         @NotNull UUID nextPlayerUuid,
         int nextVehicleId,
         @NotNull UUID nextVehicleUuid,
         int nextSeatIndex,
         int nextSelectedWeaponIndex,
         @NotNull String nextWeaponName,
         @NotNull NominalShotStatus nextStatus,
         double targetX,
         double targetY,
         double deltaSeconds
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(nextPlayerUuid, "nextPlayerUuid");
         Intrinsics.checkNotNullParameter(nextVehicleUuid, "nextVehicleUuid");
         Intrinsics.checkNotNullParameter(nextWeaponName, "nextWeaponName");
         Intrinsics.checkNotNullParameter(nextStatus, "nextStatus");
         if (!Double.isInfinite(targetX) && !Double.isNaN(targetX) && !Double.isInfinite(targetY) && !Double.isNaN(targetY)) {
            boolean sameContext = this.initialized
               && this.levelReference == level
               && Intrinsics.areEqual(this.playerUuid, nextPlayerUuid)
               && this.vehicleId == nextVehicleId
               && Intrinsics.areEqual(this.vehicleUuid, nextVehicleUuid)
               && this.seatIndex == nextSeatIndex
               && this.selectedWeaponIndex == nextSelectedWeaponIndex
               && Intrinsics.areEqual(this.weaponName, nextWeaponName)
               && this.status == nextStatus;
            if (!sameContext) {
               this.levelReference = level;
               this.playerUuid = nextPlayerUuid;
               this.vehicleId = nextVehicleId;
               this.vehicleUuid = nextVehicleUuid;
               this.seatIndex = nextSeatIndex;
               this.selectedWeaponIndex = nextSelectedWeaponIndex;
               this.weaponName = nextWeaponName;
               this.status = nextStatus;
               this.x = targetX;
               this.y = targetY;
               this.initialized = true;
               return true;
            } else {
               double distance = java.lang.Math.hypot(targetX - this.x, targetY - this.y);
               if (!Double.isInfinite(distance) && !Double.isNaN(distance) && !(distance >= 96.0)) {
                  double alpha = RangesKt.coerceIn(1.0 - java.lang.Math.exp(-18.0 * RangesKt.coerceIn(deltaSeconds, 0.0, 0.25)), 0.0, 1.0);
                  this.x = this.x + (targetX - this.x) * alpha;
                  this.y = this.y + (targetY - this.y) * alpha;
                  if (java.lang.Math.hypot(targetX - this.x, targetY - this.y) <= 0.25) {
                     this.x = targetX;
                     this.y = targetY;
                  }

                  double var20 = this.x;
                  if (!Double.isInfinite(var20) && !Double.isNaN(var20)) {
                     var20 = this.y;
                     if (!Double.isInfinite(var20) && !Double.isNaN(var20)) {
                        return true;
                     }
                  }

                  return false;
               } else {
                  this.x = targetX;
                  this.y = targetY;
                  return true;
               }
            }
         } else {
            this.reset();
            return false;
         }
      }
   }

      private static final class HudRay {
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final Vec3 direction;

      public HudRay(@NotNull Vec3 origin, @NotNull Vec3 direction) {
         super();
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         this.origin = origin;
         this.direction = direction;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final Vec3 getDirection() {
         return this.direction;
      }
   }
}
