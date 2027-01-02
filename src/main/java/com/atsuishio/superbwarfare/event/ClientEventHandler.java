package com.atsuishio.superbwarfare.event;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleScreenEffects;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponActionIds;
import com.atsuishio.superbwarfare.capability.ModCapabilities;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler;
import com.atsuishio.superbwarfare.client.VehicleActionInputClient;
import com.atsuishio.superbwarfare.client.VehicleCcipPresentation;
import com.atsuishio.superbwarfare.client.VehicleHelicopterAtgmCameraRayClient;
import com.atsuishio.superbwarfare.client.VehicleHudScaleController;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen;
import com.atsuishio.superbwarfare.client.animation.AnimationCurves;
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera;
import com.atsuishio.superbwarfare.client.camera.ScreenShakeCameraEffect;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView;
import com.atsuishio.superbwarfare.client.camera.VehicleZoomSmoother;
import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.client.input.VehicleControlProfile;
import com.atsuishio.superbwarfare.client.input.VehicleDismountInput;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.shader.ThermalShaderHandler;
import com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle;
import com.atsuishio.superbwarfare.client.sound.VehicleReloadSounds;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekType;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.data.gun.subdata.Perks;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.GunShotPairing;
import com.atsuishio.superbwarfare.item.gun.launcher.SuperStarShooterItem;
import com.atsuishio.superbwarfare.network.ClientPacketBudget;
import com.atsuishio.superbwarfare.network.message.send.ActiveThermalImagingMessage;
import com.atsuishio.superbwarfare.network.message.send.AimVillagerMessage;
import com.atsuishio.superbwarfare.network.message.send.ArtilleryIndicatorFireMessage;
import com.atsuishio.superbwarfare.network.message.send.LungeMineAttackMessage;
import com.atsuishio.superbwarfare.network.message.send.MeleeAttackMessage;
import com.atsuishio.superbwarfare.network.message.send.ManpadsSoundMessage;
import com.atsuishio.superbwarfare.network.message.send.SeekingWeaponWarningMessage;
import com.atsuishio.superbwarfare.network.message.send.ShootMessage;
import com.atsuishio.superbwarfare.network.message.send.VehicleActionInputMessage;
import com.atsuishio.superbwarfare.network.message.send.VehicleFireMessage;
import com.atsuishio.superbwarfare.network.message.send.VehicleMovementMessage;
import com.atsuishio.superbwarfare.network.message.send.WeaponZoomingMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource;
import com.atsuishio.superbwarfare.resource.gun.GunResource;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MathTool;
import com.atsuishio.superbwarfare.tools.MillisTimer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.client.event.RenderGuiEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.minecraftforge.client.event.ViewportEvent.ComputeFogColor;
import net.minecraftforge.client.event.ViewportEvent.ComputeFov;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class ClientEventHandler {
   @NotNull
   public static final ClientEventHandler INSTANCE = new ClientEventHandler();
   @JvmField
   public static double zoomTime;
   @JvmField
   public static double zoomPos;
   @JvmField
   public static double zoomPosZ;
   @JvmField
   public static double swayTime;
   @JvmField
   public static double swayX;
   @JvmField
   public static double swayY;
   @JvmField
   public static double moveTime;
   @JvmField
   public static double sprintTime;
   @JvmField
   public static double movePosX;
   @JvmField
   public static double movePosY;
   @JvmField
   public static double moveRotZ;
   @JvmField
   public static double sprintBasicRotX;
   @JvmField
   public static double sprintBasicRotY;
   @JvmField
   public static double sprintBasicRotZ;
   @JvmField
   public static double sprintPosX;
   @JvmField
   public static double sprintPosY;
   @JvmField
   public static double sprintBasicPosX;
   @JvmField
   public static double sprintBasicPosY;
   @JvmField
   public static double sprintBasicPosZ;
   @JvmField
   public static double movePosHorizon;
   @JvmField
   public static double velocityY;
   @JvmField
   @NotNull
   public static double[] turnRot;
   @JvmField
   @NotNull
   public static double[] cameraRot;
   @JvmField
   public static double fireRecoilTime;
   @JvmField
   public static double firePosTimer;
   @JvmField
   public static double fireRotTimer;
   @JvmField
   public static double boltMove;
   @JvmField
   public static double firePosZ;
   @JvmField
   public static double customAnimSpeed = 1.0;
   @JvmField
   public static double recoilHorizon;
   @JvmField
   public static double recoilY;
   @JvmField
   public static double recoilForce;
   @JvmField
   public static double droneFov = 1.0;
   @JvmField
   public static double droneFovLerp = 1.0;
   @JvmField
   public static double currentFov;
   @JvmField
   public static double bowPullTimer;
   @JvmField
   public static double bowPower;
   @JvmField
   public static double bowPullPos;
   @JvmField
   public static double gunSpread;
   @JvmField
   public static double fireSpread;
   @JvmField
   public static double fireCooldown;
   @JvmField
   public static double lookDistance;
   private static int cmProgramActionSequence;
   @JvmField
   public static double cameraLocation = 0.6;
   @JvmField
   public static int switchVehicleWeaponCooldown;
   @JvmField
   public static double drawTime = 1.0;
   @JvmField
   public static int shellIndex;
   @JvmField
   @NotNull
   public static double[] shellIndexTime;
   @JvmField
   @NotNull
   public static double[] randomShell;
   @JvmField
   public static double customZoom;
   @JvmField
   public static double artilleryIndicatorZoom = 1.0;
   @JvmField
   public static double artilleryIndicatorCustomZoom;
   @JvmField
   @NotNull
   public static MillisTimer clientTimer = new MillisTimer();
   @JvmField
   public static boolean holdingFireKey;
   @JvmField
   public static boolean bowPull;
   @JvmField
   public static boolean zoom;
   @JvmField
   public static boolean breath;
   @JvmField
   public static float stamina;
   @JvmField
   public static double switchTime;
   @JvmField
   public static double moveFadeTime;
   @JvmField
   public static double sprintFadeTime;
   @JvmField
   public static boolean exhaustion;
   @JvmField
   public static boolean holdFireVehicle;
   private static int scheduledVehicleTriggerEntityId = -1;
   private static int scheduledVehicleTriggerSeatIndex = -1;
   private static int scheduledVehicleTriggerWeaponIndex = -1;
   @Nullable
   private static String scheduledVehicleTriggerWeaponName;
   private static boolean scheduledVehicleTriggerHeld;
   @Nullable
   private static UUID scheduledVehicleTargetUuid;
   @Nullable
   private static Vec3 scheduledVehicleTargetPos;
   @JvmField
   public static boolean zoomVehicle;
   @NotNull
   private static final VehicleZoomSmoother vehicleZoomSmoother = new VehicleZoomSmoother(0.0, 1, null);
   @JvmField
   public static int burstFireAmount;
   @JvmField
   public static int customRpm;
   @JvmField
   public static int gunMelee;
   @JvmField
   public static int holdingFireKeyTicks;
   @JvmField
   public static float holdingFireKeyTicks0;
   @JvmField
   public static boolean shouldPlayDischargeSound = true;
   @JvmField
   public static double revolverPreTime;
   @JvmField
   public static double revolverWheelPreTime;
   @JvmField
   public static double shakeTime;
   @JvmField
   public static double shakeRadius;
   @JvmField
   public static double shakeAmplitude;
   @JvmField
   @NotNull
   public static double[] shakePos;
   @JvmField
   public static double shakeType;
   @JvmField
   public static double lerpShake;
   @JvmField
   public static boolean usingLunge;
   @JvmField
   public static int lungeAttack;
   @JvmField
   public static int lungeDraw;
   @JvmField
   public static int lungeSprint;
   @JvmField
   @Nullable
   public static Entity lockedEntity;
   @JvmField
   public static int aimVillagerCountdown;
   @JvmField
   @Nullable
   public static CameraType lastCameraType;
   @JvmField
   public static float cameraPitch;
   @JvmField
   public static float cameraYaw;
   @JvmField
   public static float cameraRoll;
   @JvmField
   public static float noSprintTicks;
   @JvmField
   public static boolean canDoubleJump;
   @JvmField
   public static int holdArtilleryIndicator;
   @JvmField
   public static boolean isEditing;
   @JvmField
   public static int shootCoolDown;
   @JvmField
   @Nullable
   public static Entity nearestEntity;
   @JvmField
   @Nullable
   public static Entity seekingEntity;
   @JvmField
   @Nullable
   public static Entity lockingEntity;
   @JvmField
   @Nullable
   public static Vec3 seekingPos;
   @JvmField
   @Nullable
   public static Vec3 lockingPos;
   @JvmField
   public static int seekingTime;
   @JvmField
   public static int guideType;
   @JvmField
   public static boolean lockOn;
   @JvmField
   @Nullable
   public static Entity nearestEntityVehicle;
   @JvmField
   @Nullable
   public static Entity seekingEntityVehicle;
   @JvmField
   @Nullable
   public static Entity lockingEntityVehicle;
   @JvmField
   @Nullable
   public static Vec3 seekingPosVehicle;
   @JvmField
   @Nullable
   public static Vec3 lockingPosVehicle;
   @JvmField
   public static int seekingTimeVehicle;
   @JvmField
   public static boolean lockOnVehicle;
   @JvmField
   @Nullable
   public static UUID lastOperatingGunUUID;
   @JvmField
   public static short keysCache;
   private static float aimZoomCache = 1.0F;
   private static int aimZoomVehicleId = -1;
   @JvmField
   @NotNull
   public static TDMSavedData tdmSavedData = new TDMSavedData();
   @JvmField
   public static boolean activeThermalImaging;
   @JvmField
   public static boolean activeVehicleNvd;
   @JvmField
   public static double fov = 70.0;
   @JvmField
   @Nullable
   public static Matrix4f modelViewMatrix;
   @JvmField
   @Nullable
   public static Matrix4f projectionMatrix;
   private static float lastX;
   private static float lastY;
   @JvmField
   @NotNull
   public static Vec3 bombHitPosO;
   @JvmField
   @NotNull
   public static Vec3 bombHitPos;

   private ClientEventHandler() {
   }

   @JvmStatic
   public static final double currentVehicleZoomMagnification(@NotNull VehicleEntity vehicle, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      if (player.getVehicle() != vehicle) {
         return 1.0;
      } else {
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         return seatIndex < 0 ? 1.0 : vehicleZoomSmoother.currentForSeat(vehicle.getId(), seatIndex);
      }
   }

   @SubscribeEvent
   public static void __sub_handleWeaponTurn_1(@NotNull RenderHandEvent event) {
      INSTANCE.handleWeaponTurn(event);
   }

   public final void handleWeaponTurn(@NotNull RenderHandEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         float xRotOffset = Mth.lerp(event.getPartialTick(), player.xBobO, player.xBob);
         float yRotOffset = Mth.lerp(event.getPartialTick(), player.yBobO, player.yBob);
         float xRot = player.getViewXRot(event.getPartialTick()) - xRotOffset;
         float yRot = player.getViewYRot(event.getPartialTick()) - yRotOffset;
         turnRot[0] = RangesKt.coerceIn(0.05 * xRot, -5.0, 5.0) * (1 - 0.75 * zoomTime);
         turnRot[1] = RangesKt.coerceIn(0.05 * yRot, -10.0, 10.0) * (1 - 0.75 * zoomTime);
         turnRot[2] = RangesKt.coerceIn(0.1 * yRot, -10.0, 10.0) * (1 - zoomTime);
      }
   }

   @JvmStatic
   public static final boolean isFreeCam(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      return VehicleFreeCameraController.isActive(player);
   }

   private final boolean isMoving() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         return false;
      } else {
         LocalPlayer player = var10000;
         return MinecraftUtil.getMc().options.keyLeft.isDown()
            || MinecraftUtil.getMc().options.keyRight.isDown()
            || MinecraftUtil.getMc().options.keyUp.isDown()
            || MinecraftUtil.getMc().options.keyDown.isDown()
            || player.isSprinting();
      }
   }

   @SubscribeEvent
   public static void __sub_handleClientTick_2(@NotNull ClientTickEvent event) {
      INSTANCE.handleClientTick(event);
   }

   public final void handleClientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase != Phase.START) {
         VehicleDismountInput.tick();
         VehicleCcipPresentation.tickClientEnd();
         VehicleHelicopterAtgmCameraRayClient.tickClientEnd();
         VehicleNativeLoopSoundLifecycle.tick();
         VehicleHudScaleController.INSTANCE.tick();
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            ItemStack stack = player.getMainHandItem();
            if (MinecraftUtil.getNotInGame() && !ClickEventHandler.switchZoom) {
               zoom = false;
            }

            if (player.onGround() && canDoubleJump) {
               canDoubleJump = false;
            }

            recoilForce *= 0.55;
            ClientSyncedEntityHandler.INSTANCE.clean();
            isProne((Player)player);
            this.handleVariableDecrease();
            this.aimAtVillager((Player)player);
            CrossHairOverlay.handleRenderDamageIndicator();
            this.staminaSystem();
            this.handlePlayerSprint();
            Player var10001 = (Player)player;
            Intrinsics.checkNotNull(stack);
            this.handleLungeAttack(var10001, stack);
            this.handleGunMelee((Player)player, stack);
            this.weaponZooming(stack);
         this.lockWeaponSeeking((Player)player, stack);
         // Drive seamless client-side MANPADS audio tones (active/locking/locked) with zero silent gap
         if (player.getMainHandItem().is(ModItems.IGLA_9K38.get())) {
            int stage = lockOn ? 2 : (seekingTime >= 2 ? 1 : 0);
            com.atsuishio.superbwarfare.client.sound.ManpadsSoundLoop.setStage(player, stage);
         } else {
            com.atsuishio.superbwarfare.client.sound.ManpadsSoundLoop.stopAll();
         }
         // Allow radar range cycle keybind (default ';') to update the 2D radar HUD even outside 3D cockpit MFDs
         if (player.getVehicle() instanceof VehicleEntity radarVeh
            && com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar.hasRadar(radarVeh)) {
            while (ModKeyMappings.RADAR_CYCLE_RANGE.consumeClick()) {
               if (net.minecraft.client.gui.screens.Screen.hasShiftDown()) {
                  com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar.toggleMode();
               } else {
                  com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar.cycleRange();
               }
            }
         }
            this.vehicleWeaponSeeking((Player)player);
            this.handleThermalImaging((Player)player);
            this.handleShootDelay((Player)player, stack);
            this.handleControlVehicle((Player)player, stack);
            this.handleArtilleryIndicator((Player)player, stack);
            this.calculateBombHitPos((Player)player);
         }
      }
   }

   @JvmStatic
   public static final boolean hasThermalImagingGoggles() {
      Object var0 = CuriosApi.getCuriosInventory((LivingEntity)MinecraftUtil.getLocalPlayer())
         .map(_a0 -> ClientEventHandler.hasThermalImagingGoggles$lambda$0((ICuriosItemHandler)_a0))
         .orElse(false);
      Intrinsics.checkNotNullExpressionValue(var0, "orElse(...)");
      return (Boolean)var0;
   }

   public final void handleThermalImaging(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      boolean hasThermalImagingGoggles = hasThermalImagingGoggles();
      boolean inVehicle = false;
      boolean wantBwTv = false;
      Entity vehicle = player.getVehicle();
      if (vehicle instanceof VehicleEntity veh) {
         inVehicle = true;
         int index = veh.getSeatIndex((Entity)player);
         if (index != -1) {
            SeatInfo seat = (SeatInfo)CollectionsKt.getOrNull(veh.computed().seats(), index);
            if (com.atsuishio.superbwarfare.tools.VehicleOpticsPolicy.seatHasThermal(veh, seat)) {
               hasThermalImagingGoggles = true;
            }
            if (com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay.isBwTvCamera(veh)
               && Minecraft.getInstance().options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON) {
               boolean inSightOrPod = com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient.isSightActive(veh)
                  || com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient.isPodActive(veh);
               boolean isGunnerSeat = index > 0 && (index == veh.getTurretControllerIndex() || index == veh.getPassengerWeaponStationControllerIndex());
               if (inSightOrPod || isGunnerSeat) {
                  wantBwTv = true;
               }
            }
         }
      } else {
         activeVehicleNvd = false;
      }

      if (activeThermalImaging && hasThermalImagingGoggles) {
         activeVehicleNvd = false;
         if (!"thermal".equals(activeOpticsShader) || Minecraft.getInstance().gameRenderer.currentEffect() == null) {
            turnOnThermalImaging();
         }
      } else if (activeVehicleNvd && inVehicle) {
         activeThermalImaging = false;
         ThermalShaderHandler.Companion.setActive(false);
         if (!"nvd".equals(activeOpticsShader) || Minecraft.getInstance().gameRenderer.currentEffect() == null) {
            activeOpticsShader = "nvd";
            MinecraftUtil.getMc().gameRenderer.loadEffect(Mod.Companion.loc("shaders/post/nvd_green.json"));
         }
      } else if (wantBwTv) {
         activeThermalImaging = false;
         activeVehicleNvd = false;
         ThermalShaderHandler.Companion.setActive(false);
         if (!"bw_tv".equals(activeOpticsShader) || Minecraft.getInstance().gameRenderer.currentEffect() == null) {
            activeOpticsShader = "bw_tv";
            MinecraftUtil.getMc().gameRenderer.loadEffect(Mod.Companion.loc("shaders/post/bw_tv.json"));
         }
      } else {
         activeThermalImaging = false;
         activeVehicleNvd = false;
         turnOffThermalImaging();
      }

      boolean active = ((PlayerVariable)player.getCapability(ModCapabilities.PLAYER_VARIABLE, null).orElse(new PlayerVariable())).getActiveThermalImaging();
      if (activeThermalImaging && !active) {
         MinecraftUtil.sendPacketToServer(new ActiveThermalImagingMessage(true));
      }

      if (active && !activeThermalImaging) {
         MinecraftUtil.sendPacketToServer(new ActiveThermalImagingMessage(false));
      }
   }

   private static String activeOpticsShader = null;

   @JvmStatic
   public static final void turnOnThermalImaging() {
      activeOpticsShader = "thermal";
      ThermalShaderHandler.Companion.setActive(true);
      MinecraftUtil.getMc().gameRenderer.loadEffect(Mod.Companion.loc("shaders/post/night_vision.json"));
   }

   @JvmStatic
   public static final void turnOffThermalImaging() {
      activeOpticsShader = null;
      MinecraftUtil.getMc().gameRenderer.shutdownEffect();
      ThermalShaderHandler.Companion.setActive(false);
   }

   public final void handleShootDelay(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Item item = stack.getItem();
      if (item instanceof GunItem) {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         UUID uuid = null;

         try {
            uuid = data.gunDataTag.getUUID("UUID");
         } catch (Exception var8) {
         }

         if (MinecraftUtil.getNotInGame()) {
            burstFireAmount = 0;
         }

         if (uuid == null || !Intrinsics.areEqual(uuid, lastOperatingGunUUID)) {
            this.resetGunStatus();
            this.resetLungeMineStatus();
         }

         lastOperatingGunUUID = uuid;
         if ((holdingFireKey || zoom && stack.is((Item)ModItems.MINIGUN.get())) && ((GunItem)item).canShoot(data, (Entity)player)) {
            holdingFireKeyTicks = RangesKt.coerceAtMost(holdingFireKeyTicks + 1, data.get(GunProp.SHOOT_DELAY).intValue() + 1);
            if (stack.is((Item)ModItems.MINIGUN.get())) {
               float rpm = data.get(GunProp.RPM).floatValue() / 3600.0F;
               player.playSound((SoundEvent)ModSounds.MINIGUN_ROTATE.get(), 1.0F, 0.7F + rpm);
            }

            if (stack.is((Item)ModItems.QL_1031.get()) && player.tickCount % 5 == 0) {
               double random = (Math.random() - 0.5) * 2;
               player.level()
                  .addParticle(
                     (ParticleOptions)ParticleTypes.CHERRY_LEAVES,
                     player.getX() + random,
                     player.getEyeY() + 0.5 * random,
                     player.getZ() + random,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      } else {
         lastOperatingGunUUID = null;
      }
   }

   public final void handleArtilleryIndicator(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      if ((
            stack.is((Item)ModItems.ARTILLERY_INDICATOR.get())
               || stack.is((Item)ModItems.MONITOR.get()) && player.getOffhandItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())
         )
         && holdingFireKey) {
         holdArtilleryIndicator = RangesKt.coerceIn(holdArtilleryIndicator + 1, 0, 20);
         if (holdArtilleryIndicator >= 19 && shootCoolDown == 0) {
            MinecraftUtil.sendPacketToServer(ArtilleryIndicatorFireMessage.INSTANCE);
            shootCoolDown = 10;
         }
      } else {
         holdArtilleryIndicator = 0;
      }

      if (shootCoolDown > 0) {
         int var3 = shootCoolDown;
         shootCoolDown = var3 + -1;
      }
   }

   public final void calculateBombHitPos(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Entity var4 = player.getVehicle();
      VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
      if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) != null) {
         VehicleEntity vehicle = var10000;
         GunData gunData = vehicle.getGunData((Entity)player);
         bombHitPosO = bombHitPos;
         Vec3 var6;
         if (gunData != null && Intrinsics.areEqual(gunData.get(GunProp.CROSSHAIR), "@AirBomb")) {
            var6 = vehicle.bombHitPos((Entity)player);
         } else {
            Vec3 var5 = Vec3.ZERO;
            Intrinsics.checkNotNull(var5);
            var6 = var5;
         }

         bombHitPos = var6;
      }
   }

   public final void handleControlVehicle(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      short keys = 0;
      Entity vehicle = player.getVehicle();
      VehicleControlProfile movementProfile = VehicleControlProfile.Companion.resolve(player);
      VehicleControlBindings.MovementMappings var10000;
      if (movementProfile != null) {
         int $i$a$_let_ClientEventHandler$handleControlVehicle$movement$1 = 0;
         var10000 = VehicleControlBindings.movementMappings(movementProfile);
      } else {
         var10000 = null;
      }

      VehicleControlBindings.MovementMappings movement = var10000;
      boolean var23;
      if (vehicle instanceof VehicleEntity) {
         int seatIndex = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
         var23 = seatIndex >= 0 && ((VehicleEntity)vehicle).hasWeapon(seatIndex);
      } else {
         var23 = false;
      }

      boolean weaponSeatSpaceOwned = var23;
      boolean var24;
      if (weaponSeatSpaceOwned && vehicle instanceof VehicleEntity) {
         int seatIndex = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
         var24 = seatIndex >= 0 && ((VehicleEntity)vehicle).hasSecondaryWeapon(seatIndex);
      } else {
         var24 = false;
      }

      boolean secondarySpaceOwned = var24;
      if (vehicle instanceof VehicleEntity) {
         int seatIndex = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
         Integer secondaryIndex = seatIndex >= 0 ? ((VehicleEntity)vehicle).getSecondaryWeaponIndex(seatIndex) : null;
         String var26;
         if (seatIndex < 0) {
            var26 = "-1:";
         } else {
            Object var25 = null;
            String var10001;
            label208: {
               var25 = seatIndex;
               if (secondaryIndex != null) {
                  int it = secondaryIndex.intValue();
                  int $i$a$_let_ClientEventHandler$handleControlVehicle$secondaryContextKey$1 = 0;
                  String var15 = ((VehicleEntity)vehicle).getGunName(seatIndex, it);
                  var25 = seatIndex;
                  var10001 = var15;
                  if (var15 != null) {
                     break label208;
                  }
               }

               var10001 = "";
            }

            var26 = var25 + ":" + var10001;
         }

         String secondaryContextKey = var26;
         VehicleActionInputClient.sync(
            (VehicleEntity)vehicle,
            VehicleWeaponActionIds.FIRE_SECONDARY,
            !MinecraftUtil.getNotInGame() && secondarySpaceOwned && ModKeyMappings.VEHICLE_FIRE_SECONDARY.isDown(),
            secondaryContextKey
         );
      } else {
         VehicleActionInputClient.clear(VehicleWeaponActionIds.FIRE_SECONDARY);
      }

      if (!MinecraftUtil.getNotInGame() && movement != null) {
         if (movement.getLeft().isDown()) {
            keys = (short)(keys | 1);
         }

         if (movement.getRight().isDown()) {
            keys = (short)(keys | 2);
         }

         if (movement.getForward().isDown()) {
            keys = (short)(keys | 4);
         }

         if (movement.getBackward().isDown()) {
            keys = (short)(keys | 8);
         }

         if (movement.getDown().isDown()) {
            keys = (short)(keys | 32);
         }

         if (movementProfile == VehicleControlProfile.DRONE && !weaponSeatSpaceOwned && ModKeyMappings.DRONE_ASCEND.isDown()) {
            keys = (short)(keys | 16);
         }

         if (movementProfile == VehicleControlProfile.HELICOPTER && ModKeyMappings.HELICOPTER_HOVER.isDown() && HelicopterWtSuites.active(vehicle)) {
            keys = (short)(keys | 16);
         }

         if (movementProfile == VehicleControlProfile.HELICOPTER) {
            if (ModKeyMappings.HELICOPTER_YAW_LEFT.isDown()) {
               keys = (short)(keys | 1024);
            }

            if (ModKeyMappings.HELICOPTER_YAW_RIGHT.isDown()) {
               keys = (short)(keys | 2048);
            }
         }

         if (VehicleControlBindings.isPhysicallyHeld(ModKeyMappings.RELEASE_DECOY)) {
            keys = (short)(keys | 64);
         }

         if (VehicleControlBindings.isPhysicallyHeld(ModKeyMappings.RELEASE_CHAFF)) {
            keys = (short)(keys | 512);
         }

         if (holdFireVehicle) {
            keys = (short)(keys | 128);
         }

         KeyMapping var27 = movement.getAuxiliary();
         if (var27 != null ? var27.isDown() : false) {
            keys = (short)(keys | 256);
         }

         if (movementProfile == VehicleControlProfile.PLANE && ModKeyMappings.FIXED_WING_AOA_LIMIT_OVERRIDE.isDown()) {
            keys = (short)(keys | 16384);
         }
      } else if (!MinecraftUtil.getNotInGame() && vehicle instanceof VehicleEntity && AircraftCountermeasures.Companion.isAircraft((VehicleEntity)vehicle)) {
         if (VehicleControlBindings.isPhysicallyHeld(ModKeyMappings.RELEASE_DECOY)) {
            keys = (short)(keys | 64);
         }

         if (VehicleControlBindings.isPhysicallyHeld(ModKeyMappings.RELEASE_CHAFF)) {
            keys = (short)(keys | 512);
         }
      }

      if (!MinecraftUtil.getNotInGame() && vehicle instanceof VehicleEntity && AircraftCountermeasures.Companion.isAircraft((VehicleEntity)vehicle)) {
         while (ModKeyMappings.CYCLE_COUNTERMEASURE_PROGRAM.consumeClick()) {
            int var19 = cmProgramActionSequence++;
            MinecraftUtil.sendPacketToServer(
               new VehicleActionInputMessage(((VehicleEntity)vehicle).getId(), "superbwarfare:cycle_cm_program", cmProgramActionSequence, true)
            );
         }
      } else {
         while (ModKeyMappings.CYCLE_COUNTERMEASURE_PROGRAM.consumeClick()) {
         }
      }

      float var28;
      if (!MinecraftUtil.getNotInGame() && zoomVehicle && vehicle instanceof VehicleEntity) {
         VehicleOpticalZoomView var21 = VehicleOpticalZoomController.activeView(player);
         var28 = var21 != null ? (float)var21.getMagnification() : (float)((VehicleEntity)vehicle).getDefaultZoom((Entity)player);
      } else {
         var28 = 1.0F;
      }

      float zoom = var28;
      int aimVehicleId = (vehicle instanceof VehicleEntity ? (VehicleEntity)vehicle : null) != null
         ? (vehicle instanceof VehicleEntity ? (VehicleEntity)vehicle : null).getId()
         : -1;
      if (keys != keysCache || zoom != aimZoomCache || aimVehicleId != aimZoomVehicleId || aimVehicleId != -1 && player.tickCount % 20 == 0) {
         MinecraftUtil.sendPacketToServer(new VehicleMovementMessage(keys, zoom));
         keysCache = keys;
         aimZoomCache = zoom;
         aimZoomVehicleId = aimVehicleId;
      }
   }

   public final void lockWeaponSeeking(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Item item = stack.getItem();
      if (item instanceof GunItem) {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         int lockTime = data.get(GunProp.SEEK_TIME).intValue();
         float fovAdjust = ((Number)MinecraftUtil.getMc().options.fov().get()).floatValue() / 80.0F;
         double seekAngle = data.get(GunProp.SEEK_ANGLE).doubleValue() * fovAdjust;
         double range = data.get(GunProp.SEEK_RANGE).doubleValue();
         double maxGuidedRange = data.get(GunProp.MAX_GUIDED_RANGE).doubleValue();
         boolean canGuidedByRadar = data.get(GunProp.CAN_GUIDED_BY_RADAR);
         boolean affectedByStealthTarget = data.get(GunProp.AFFECTED_BY_STEALTH_TARGET);
         Vec3 cameraPos = MinecraftUtil.getMc().gameRenderer.getMainCamera().getPosition();
         if (zoomTime > 0.7) {
            nearestEntity = new SeekTool.Builder((Entity)player)
               .withinRangeSeekWeapon(range, maxGuidedRange, affectedByStealthTarget, canGuidedByRadar)
               .withinAngle(seekAngle)
               .baseFilter()
               .heightRange(data.get(GunProp.MIN_TARGET_HEIGHT).doubleValue(), data.get(GunProp.MAX_TARGET_HEIGHT).doubleValue())
               .smokeFilter()
               .noVehicle()
               .noClip()
               .buildWithClosestSeekWeapon(canGuidedByRadar);
            Entity decoy = TraceTool.findLookDecoy(player, cameraPos, player.getViewVector(1.0F), range);
            if (decoy != null && decoy.getType().is(ModTags.EntityTypes.DECOY)) {
               nearestEntity = decoy;
               this.seekFailure(player);
            }

            if (data.get(GunProp.SEEK_TYPE) == SeekType.HOLD_FIRE) {
               if (nearestEntity != null && !player.isShiftKeyDown()) {
                  if (seekingTime > lockTime + 2 && !lockOn) {
                     lockingEntity = seekingEntity;
                     lockOn = true;
                  }

                  label159:
                  if (seekingEntity != null) {
                     Vec3 var24 = player.getLookAngle();
                     Intrinsics.checkNotNullExpressionValue(var24, "getLookAngle(...)");
                     Vec3 var34 = player.getEyePosition();
                     Entity var42 = seekingEntity;
                     Intrinsics.checkNotNull(seekingEntity);
                     var34 = var34.vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var42, 1.0F));
                     Intrinsics.checkNotNullExpressionValue(var34, "vectorTo(...)");
                     if (!(VectorToolKt.angleTo(var24, var34) > seekAngle) && SeekTool.NOT_IN_SMOKE.test(seekingEntity)) {
                        Entity var36 = (Entity)player;
                        var42 = seekingEntity;
                        Intrinsics.checkNotNull(seekingEntity);
                        if (this.noClip(var36, var42)) {
                           break label159;
                        }
                     }

                     this.seekFailure(player);
                  }

                  if (holdingFireKey) {
                     if (seekingEntity == null) {
                        seekingEntity = nearestEntity;
                     }

                     if (nearestEntity != null && lockingPos == null) {
                        int var20 = seekingTime++;
                        Entity var25 = seekingEntity;
                        Intrinsics.checkNotNull(seekingEntity);
                        if ((!var25.passengers.isEmpty() || seekingEntity instanceof VehicleEntity) && player.tickCount % 3 == 0 && !lockOn) {
                           Entity var49 = seekingEntity;
                           Intrinsics.checkNotNull(seekingEntity);
                           UUID var50 = var49.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var50, "getUUID(...)");
                           MinecraftUtil.sendPacketToServer(new SeekingWeaponWarningMessage(false, var50));
                        }

                        guideType = 0;
                     }
                  } else {
                     if (lockOn) {
                        if (lockingEntity != null) {
                           double var44 = gunSpread;
                           boolean var48 = zoom;
                           Entity var54 = lockingEntity;
                           Intrinsics.checkNotNull(lockingEntity);
                           UUID var55 = var54.getUUID();
                           Entity var57 = lockingEntity;
                           Intrinsics.checkNotNull(lockingEntity);
                           MinecraftUtil.sendPacketToServer(new ShootMessage(var44, var48, var55, var57.getEyePosition().toVector3f()));
                        }

                        lockOn = false;
                     }

                     this.seekFailure(player);
                  }
               } else {
                  BlockHitResult result = player.level()
                     .clip(
                        new ClipContext(
                           player.getEyePosition(),
                           player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)),
                           Block.VISUAL,
                           Fluid.ANY,
                           (Entity)player
                        )
                     );
                  seekingPos = result.getLocation();
                  if (seekingTime > lockTime + 2 && !lockOn) {
                     lockOn = true;
                  }

                  label173:
                  if (lockingPos != null) {
                     Vec3 var22 = player.getLookAngle();
                     Intrinsics.checkNotNullExpressionValue(var22, "getLookAngle(...)");
                     Vec3 var31 = player.getEyePosition();
                     Vec3 var39 = lockingPos;
                     Intrinsics.checkNotNull(lockingPos);
                     var31 = var31.vectorTo(var39);
                     Intrinsics.checkNotNullExpressionValue(var31, "vectorTo(...)");
                     if (!(VectorToolKt.angleTo(var22, var31) > seekAngle)) {
                        Entity var33 = (Entity)player;
                        var39 = lockingPos;
                        Intrinsics.checkNotNull(lockingPos);
                        if (this.noClip(var33, var39)) {
                           break label173;
                        }
                     }

                     seekingTime = 0;
                     this.seekFailure(player);
                  }

                  if (!holdingFireKey) {
                     if (lockOn) {
                        if (lockingPos != null) {
                           double var41 = gunSpread;
                           boolean var47 = zoom;
                           Vec3 var56 = lockingPos;
                           Intrinsics.checkNotNull(lockingPos);
                           MinecraftUtil.sendPacketToServer(new ShootMessage(var41, var47, null, var56.toVector3f()));
                        }

                        lockOn = false;
                     }

                     this.seekFailure(player);
                  } else {
                     label166: {
                        if (seekingPos != null) {
                           Vec3 var23 = seekingPos;
                           Intrinsics.checkNotNull(seekingPos);
                           if (var23.distanceToSqr(player.getEyePosition()) < range * range) {
                              int var18 = seekingTime++;
                              if (seekingTime == 1) {
                                 lockingPos = seekingPos;
                              }
                              break label166;
                           }
                        }

                        seekingTime = 0;
                        lockingPos = null;
                     }

                     guideType = 1;
                  }
               }
            } else if (data.get(GunProp.SEEK_TYPE) == SeekType.HOLD_ZOOM) {
               if (seekingTime > lockTime + 2 && !lockOn && seekingEntity != null) {
                  lockingEntity = seekingEntity;
                  lockOn = true;
               }

               if (zoomTime > 0.7) {
                  if (seekingEntity == null && nearestEntity != null) {
                     seekingEntity = nearestEntity;
                     manpadsLostGraceTicks = 0;
                  }

                  boolean targetValid = false;
                  if (seekingEntity != null) {
                     Entity tracked = seekingEntity;
                     boolean alive = tracked.isAlive() && !tracked.isRemoved();
                     double distSq = tracked.distanceToSqr(player.getEyePosition());
                     boolean inRange = distSq <= range * range;
                     Vec3 look = player.getLookAngle();
                     Vec3 toTarget = player.getEyePosition().vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(tracked, 1.0F));
                     // Hysteresis: keep slightly wider cone while tracking an active lock so brief jitter does not wipe progress
                     double activeAngle = seekingTime > 0 ? seekAngle * 1.45 : seekAngle;
                     boolean inAngle = VectorToolKt.angleTo(look, toTarget) <= activeAngle;
                     boolean notSmoked = SeekTool.NOT_IN_SMOKE.test(tracked);
                     boolean clearLos = this.noClip(player, tracked);
                     boolean isDecoy = tracked.getType().is(ModTags.EntityTypes.DECOY);
                     targetValid = alive && inRange && inAngle && notSmoked && clearLos && !isDecoy;
                  }

                  if (targetValid && seekingEntity != null) {
                     manpadsLostGraceTicks = 0;
                     if (data.hasEnoughAmmoToShoot((Entity)player)) {
                        int resultx = seekingTime++;
                        Entity var21 = seekingEntity;
                        if ((!var21.passengers.isEmpty() || var21 instanceof VehicleEntity) && player.tickCount % 3 == 0 && !lockOn) {
                           UUID var45 = var21.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var45, "getUUID(...)");
                           MinecraftUtil.sendPacketToServer(new SeekingWeaponWarningMessage(false, var45));
                        }
                     }
                  } else if (seekingEntity != null) {
                     // Grace window: tolerate brief LOS/FOV/entity-tracking flickers without resetting seekingTime to 0
                     if (!seekingEntity.isAlive() || seekingEntity.isRemoved() || seekingEntity.distanceToSqr(player.getEyePosition()) > range * range) {
                        this.seekFailure(player);
                     } else if (++manpadsLostGraceTicks > MANPADS_MAX_GRACE_TICKS) {
                        this.seekFailure(player);
                     }
                  }
               } else {
                  this.seekFailure(player);
               }

               if (lockOn && holdingFireKey && lockingEntity != null) {
                  double var38 = gunSpread;
                  boolean var46 = zoom;
                  Entity var10004 = lockingEntity;
                  Intrinsics.checkNotNull(lockingEntity);
                  UUID var53 = var10004.getUUID();
                  Entity var10005 = lockingEntity;
                  Intrinsics.checkNotNull(lockingEntity);
                  MinecraftUtil.sendPacketToServer(new ShootMessage(var38, var46, var53, var10005.getEyePosition().toVector3f()));
                  holdingFireKey = false;
               }
            }
         } else {
            this.seekFailure(player);
         }

         if (nearestEntity != null && seekingEntity == null) {
            Entity var26 = nearestEntity;
            if (var26.getType().is(ModTags.EntityTypes.DECOY)) {
               this.seekFailure(player);
            }
         }

         if (lockingEntity != null) {
            Entity var27 = lockingEntity;
            Intrinsics.checkNotNull(lockingEntity);
            if (!var27.isAlive()) {
               this.seekFailure(player);
            }
         }

         if (seekingTime == 2) {
            this.playLockingSound(data, player);
         }

         if (seekingTime > lockTime) {
            this.playLockedSound(data, player);
            if (guideType == 0 && lockingEntity != null) {
               Entity var28 = lockingEntity;
               Intrinsics.checkNotNull(lockingEntity);
               if ((!var28.passengers.isEmpty() || lockingEntity instanceof VehicleEntity) && player.tickCount % 2 == 0) {
                  Entity var51 = lockingEntity;
                  Intrinsics.checkNotNull(lockingEntity);
                  UUID var52 = var51.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var52, "getUUID(...)");
                  MinecraftUtil.sendPacketToServer(new SeekingWeaponWarningMessage(true, var52));
               }
            }
         }
      }
   }

   public final void vehicleWeaponSeeking(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Entity seekWeaponInfo = player.getVehicle();
      VehicleEntity var10000 = seekWeaponInfo instanceof VehicleEntity ? (VehicleEntity)seekWeaponInfo : null;
      if ((seekWeaponInfo instanceof VehicleEntity ? (VehicleEntity)seekWeaponInfo : null) != null) {
         VehicleEntity vehicle = var10000;
         GunData var27 = vehicle.getGunData((Entity)player);
         if (var27 != null) {
            GunData data = var27;
            SeekWeaponInfo var28 = data.get(GunProp.SEEK_WEAPON_INFO);
            if (var28 != null) {
               SeekWeaponInfo seekWeaponInfox = var28;
               int lockTime = seekWeaponInfox.getSeekTime();
               double seekAngle = seekWeaponInfox.getSeekAngle();
               double seekRange = seekWeaponInfox.getSeekRange();
               Vec3 var29 = vehicle.getSeekPos((Entity)player, 1.0F);
               if (var29 == null) {
                  var29 = MinecraftUtil.getMc().gameRenderer.getMainCamera().getPosition();
               }

               Vec3 cameraPos = var29;
               Vec3 var30 = vehicle.getSeekVec((Entity)player, 1.0F);
               if (var30 != null) {
                  Vec3 seekVec = var30;
                  double minTargetHeight = seekWeaponInfox.getMinTargetHeight();
                  double maxTargetHeight = seekWeaponInfox.getMaxTargetHeight();
                  double minTargetSize = seekWeaponInfox.getMinTargetSize();
                  double maxGuidedRange = seekWeaponInfox.getMaxGuidedRange();
                  boolean canGuidedByRadar = seekWeaponInfox.getCanGuidedByRadar();
                  boolean affectedByStealthTarget = seekWeaponInfox.getAffectedByStealthTarget();
                  nearestEntityVehicle = new SeekTool.Builder((Entity)player)
                     .withinRangeSeekWeapon(seekRange, maxGuidedRange, affectedByStealthTarget, canGuidedByRadar)
                     .withinAngle(cameraPos, seekVec, seekAngle)
                     .baseFilter()
                     .heightRange(minTargetHeight, maxTargetHeight)
                     .sizeBiggerThan(minTargetSize)
                     .smokeFilter()
                     .noVehicle()
                     .noClip()
                     .notFriendly()
                     .buildWithClosest(cameraPos, seekVec, canGuidedByRadar);
                  Entity decoy = TraceTool.findLookDecoy(player, cameraPos, seekVec, seekRange);
                  if (decoy != null && decoy.getType().is(ModTags.EntityTypes.DECOY)) {
                     nearestEntityVehicle = decoy;
                     this.seekFailure(player);
                  }

                  if (seekWeaponInfox.getOnlyLockBlock()) {
                     BlockHitResult result = player.level()
                        .clip(new ClipContext(cameraPos, cameraPos.add(seekVec.scale(seekRange)), Block.VISUAL, Fluid.ANY, (Entity)player));
                     seekingPosVehicle = result.getLocation();
                     if (seekingTimeVehicle > lockTime + 2 && !lockOnVehicle) {
                        lockOnVehicle = true;
                     }

                     label121:
                     if (lockingPosVehicle != null) {
                        Vec3 var10002 = lockingPosVehicle;
                        Intrinsics.checkNotNull(lockingPosVehicle);
                        Vec3 var10001 = cameraPos.vectorTo(var10002);
                        Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
                        if (!(VectorToolKt.angleTo(seekVec, var10001) > seekAngle)) {
                           Entity var35 = (Entity)player;
                           var10002 = lockingPosVehicle;
                           Intrinsics.checkNotNull(lockingPosVehicle);
                           if (this.noClip(var35, var10002)) {
                              break label121;
                           }
                        }

                        this.seekFailure(player);
                     }

                     label116:
                     if (ModKeyMappings.VEHICLE_SEEK.isDown()) {
                        if (seekingPosVehicle != null) {
                           Vec3 var31 = seekingPosVehicle;
                           Intrinsics.checkNotNull(seekingPosVehicle);
                           if (var31.distanceToSqr(cameraPos) < seekRange * seekRange) {
                              int var24 = seekingTimeVehicle++;
                              if (seekingTimeVehicle == 1) {
                                 lockingPosVehicle = seekingPosVehicle;
                              }
                              break label116;
                           }
                        }

                        this.seekFailure(player);
                     } else {
                        this.seekFailure(player);
                     }
                  } else if (seekWeaponInfox.getOnlyLockEntity()) {
                     if (seekingTimeVehicle > lockTime + 2 && !lockOnVehicle) {
                        lockingEntityVehicle = seekingEntityVehicle;
                        lockOnVehicle = true;
                     }

                     if (ModKeyMappings.VEHICLE_SEEK.isDown()) {
                        if (seekingEntityVehicle == null) {
                           seekingEntityVehicle = nearestEntityVehicle;
                        }

                        if (seekingEntityVehicle != null && lockingPosVehicle == null) {
                           int var26 = seekingTimeVehicle++;
                           Entity var32 = seekingEntityVehicle;
                           Intrinsics.checkNotNull(seekingEntityVehicle);
                           if ((!var32.getPassengers().isEmpty() || seekingEntityVehicle instanceof VehicleEntity)
                              && player.tickCount % 3 == 0
                              && !lockOnVehicle) {
                              Entity var10003 = seekingEntityVehicle;
                              Intrinsics.checkNotNull(seekingEntityVehicle);
                              UUID var41 = var10003.getUUID();
                              Intrinsics.checkNotNullExpressionValue(var41, "getUUID(...)");
                              MinecraftUtil.sendPacketToServer(new SeekingWeaponWarningMessage(false, var41));
                           }
                        }
                     } else {
                        this.seekFailure(player);
                     }
                  }

                  label100:
                  if (seekingEntityVehicle != null) {
                     Entity var39 = seekingEntityVehicle;
                     Intrinsics.checkNotNull(seekingEntityVehicle);
                     Vec3 var36 = cameraPos.vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var39, 1.0F));
                     Intrinsics.checkNotNullExpressionValue(var36, "vectorTo(...)");
                     if (!(VectorToolKt.angleTo(seekVec, var36) > seekAngle) && SeekTool.NOT_IN_SMOKE.test(seekingEntityVehicle)) {
                        Entity var37 = (Entity)player;
                        var39 = seekingEntityVehicle;
                        Intrinsics.checkNotNull(seekingEntityVehicle);
                        if (this.noClip(var37, var39)) {
                           break label100;
                        }
                     }

                     this.seekFailure(player);
                  }

                  if (lockingEntityVehicle != null) {
                     Entity var33 = lockingEntityVehicle;
                     Intrinsics.checkNotNull(lockingEntityVehicle);
                     if (!var33.isAlive()) {
                        this.seekFailure(player);
                     }
                  }

                  if (seekingTimeVehicle == 2) {
                     this.playLockingSound(data, player);
                  }

                  if (seekingTimeVehicle > lockTime) {
                     this.playLockedSound(data, player);
                     if (seekWeaponInfox.getOnlyLockEntity() && lockingEntityVehicle != null) {
                        Entity var34 = lockingEntityVehicle;
                        Intrinsics.checkNotNull(lockingEntityVehicle);
                        if ((!var34.passengers.isEmpty() || lockingEntityVehicle instanceof VehicleEntity) && player.tickCount % 2 == 0) {
                           Entity var42 = lockingEntityVehicle;
                           Intrinsics.checkNotNull(lockingEntityVehicle);
                           UUID var43 = var42.getUUID();
                           Intrinsics.checkNotNullExpressionValue(var43, "getUUID(...)");
                           MinecraftUtil.sendPacketToServer(new SeekingWeaponWarningMessage(true, var43));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int manpadsLostGraceTicks = 0;
   private static final int MANPADS_MAX_GRACE_TICKS = 18;

   public final void seekFailure(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      manpadsLostGraceTicks = 0;
      seekingTimeVehicle = 0;
      lockOnVehicle = false;
      lockingEntityVehicle = null;
      seekingEntityVehicle = null;
      lockingPosVehicle = null;
      seekingTime = 0;
      lockOn = false;
      lockingEntity = null;
      seekingEntity = null;
      lockingPos = null;
      VehicleMainWeaponHudOverlay.lock = false;
      stopVehicleSeekSound(player);
      if (iglaLockSoundActive) {
         iglaLockSoundActive = false;
         iglaSoundStage = 0;
         lastIglaLockedSoundTick = 0L;
         MinecraftUtil.sendPacketToServer(new ManpadsSoundMessage(0));
      }
   }

   private static boolean iglaLockSoundActive = false;
   private static int iglaSoundStage = 0;
   private static long lastIglaLockedSoundTick = 0L;

   public final void playLockingSound(@NotNull GunData data, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
      SoundEvent sound = soundInfo.getLocking();
      if (sound == ModSounds.IGLA_LOCKING.get()) {
         iglaLockSoundActive = true;
         iglaSoundStage = 1;
         lastIglaLockedSoundTick = 0L;
         if (player instanceof LocalPlayer lp) {
            com.atsuishio.superbwarfare.client.sound.ManpadsSoundLoop.setStage(lp, 1);
         }
      } else {
         player.playSound(sound, 2.0F, 1.0F);
      }
   }

   public final void playLockedSound(@NotNull GunData data, @NotNull Player player) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(player, "player");
      SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
      SoundEvent sound = soundInfo.getLocked();
      if (sound == ModSounds.IGLA_LOCKED.get()) {
         iglaLockSoundActive = true;
         iglaSoundStage = 2;
         lastIglaLockedSoundTick = player.level().getGameTime();
         if (player instanceof LocalPlayer lp) {
            com.atsuishio.superbwarfare.client.sound.ManpadsSoundLoop.setStage(lp, 2);
         }
      } else {
         player.playSound(sound, 2.0F, 1.0F);
      }
   }

   public final boolean noClip(@NotNull Entity entity, @NotNull Entity e) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(e, "e");
      return entity.level().clip(new ClipContext(entity.getEyePosition(), e.getEyePosition(), Block.COLLIDER, Fluid.NONE, entity)).getType() != Type.BLOCK;
   }

   public final boolean noClip(@NotNull Entity entity, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return entity.level().clip(new ClipContext(entity.getEyePosition(), pos, Block.COLLIDER, Fluid.NONE, entity)).getType() != Type.BLOCK;
   }

   public final void weaponZooming(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (stack.getItem() instanceof GunItem) {
         MinecraftUtil.sendPacketToServer(new WeaponZoomingMessage(zoomTime >= 0.7));
      }
   }

   public final void staminaSystem() {
      if (!MinecraftUtil.getMc().isPaused()) {
         if (MinecraftUtil.getLocalPlayer() != null) {
            if (breath) {
               stamina += 0.5F;
            } else if (stamina > 0.0F) {
               stamina = RangesKt.coerceAtLeast(stamina - 0.5F, 0.0F);
            }

            if (stamina >= 100.0F) {
               exhaustion = true;
               breath = false;
            }

            if (exhaustion && stamina <= 0.0F) {
               exhaustion = false;
            }

            if (ModKeyMappings.BREATH.isDown() && zoom) {
               switchTime = RangesKt.coerceAtMost(switchTime + 0.65, 5.0);
            } else if (switchTime > 0.0 && stamina == 0.0F) {
               switchTime = RangesKt.coerceAtLeast(switchTime - 0.15, 0.0);
            }
         }
      }
   }

   public final void handlePlayerSprint() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (player.isShiftKeyDown() || player.isPassenger() || player.isInWater() || zoom) {
            noSprintTicks = 3.0F;
         }

         if (noSprintTicks > 0.0F) {
            float var2 = noSprintTicks;
            noSprintTicks = var2 + -1.0F;
         }

         if (zoom || holdingFireKey) {
            player.setSprinting(false);
         }
      }
   }

   private final void handleVariableDecrease() {
      if (holdingFireKeyTicks > 0 && !holdingFireKey) {
         int var1 = holdingFireKeyTicks;
         holdingFireKeyTicks = var1 + -1;
         if (holdingFireKeyTicks == 0) {
            holdingFireKeyTicks0 = 0.0F;
         }
      }

      if (aimVillagerCountdown > 0) {
         int var2 = aimVillagerCountdown;
         aimVillagerCountdown = var2 + -1;
      }

      if (switchVehicleWeaponCooldown > 0) {
         int var3 = switchVehicleWeaponCooldown;
         switchVehicleWeaponCooldown = var3 + -1;
      }
   }

   @JvmStatic
   public static final boolean isProne(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Level level = player.level();
      if (player.getPose() == Pose.SWIMMING && !player.isSwimming()) {
         return true;
      } else {
         Vec3 forward = new Vec3(player.getLookAngle().x, 0.0, player.getLookAngle().z).normalize();
         return player.isCrouching()
            && level.getBlockState(BlockPos.containing(player.getX() + 0.7 * forward.x, player.getY() + 0.5, player.getZ() + 0.7 * forward.z)).canOcclude()
            && !level.getBlockState(BlockPos.containing(player.getX() + 0.7 * forward.x, player.getY() + 1.5, player.getZ() + 0.7 * forward.z)).canOcclude();
      }
   }

   public final void handleGunMelee(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Item item = stack.getItem();
      if (item instanceof GunItem) {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         Entity vehicle = player.getVehicle();
         if (((GunItem)item).hasMeleeAttack(data)
            && gunMelee == 0
            && drawTime < 0.01
            && (ModKeyMappings.MELEE.isDown() || data.meleeOnly() && holdingFireKey)
            && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)player))
            && !holdFireVehicle
            && !MinecraftUtil.getNotInGame()
            && !isEditing
            && !GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.normal()
            && !GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.empty()
            && !data.reloading()
            && !data.charging()
            && !player.getCooldowns().isOnCooldown(item)) {
            gunMelee = data.get(GunProp.MELEE_DURATION).intValue();
            fireCooldown = gunMelee + 4.0;
         }

         if (gunMelee == data.get(GunProp.MELEE_DURATION).intValue() - data.get(GunProp.MELEE_DAMAGE_TIME).intValue()) {
            this.doGunMeleeAttack(player, data.get(GunProp.MELEE_ANGLE).intValue(), data.get(GunProp.MELEE_RANGE).doubleValue());
         }
      }

      if (gunMelee > 0) {
         int var6 = gunMelee;
         gunMelee = var6 + -1;
      }
   }

   public final void doGunMeleeAttack(@NotNull Player player, double angle, double customRange) {
      Intrinsics.checkNotNullParameter(player, "player");
      player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
      Entity lookingEntity = TraceTool.findMeleeEntity((Entity)player, player.getEntityReach() + customRange);
      List targetEntities = SeekTool.seekLivingEntities((Entity)player, player.getEntityReach() + customRange, angle / 2);
      List attackList = new ArrayList();
      if (lookingEntity != null) {
         attackList.add(lookingEntity);
      }

      if (!targetEntities.isEmpty()) {
         Intrinsics.checkNotNull(targetEntities);
         Iterable $this$filter$iv = targetEntities;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Entity it = (Entity)element$iv$iv;
            int $i$a$_filter_ClientEventHandler$doGunMeleeAttack$list$1 = 0;
            if (it != null && it.isAlive() && !Intrinsics.areEqual(it, lookingEntity)) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$filter$iv = (List)destination$iv$iv;
         $i$f$filter = 0;
         List list = CollectionsKt.sortedWith(
            (Iterable<Entity>)$this$filter$iv,
            java.util.Comparator.comparingDouble((Entity it) -> com.atsuishio.superbwarfare.tools.VectorToolKt.angleTo(player.getLookAngle(), player.getEyePosition().vectorTo(it.getEyePosition())))
         );
         CollectionsKt.addAll(attackList, list);
      }

      player.swing(InteractionHand.MAIN_HAND);
      Iterable $this$map$iv = attackList;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         Entity var28 = (Entity)item$iv$iv;
         int $i$a$_map_ClientEventHandler$doGunMeleeAttack$1 = 0;
         destination$iv$iv.add(var28.getUUID());
      }

      List var20 = (List)destination$iv$iv;
      MinecraftUtil.sendPacketToServer(new MeleeAttackMessage(var20));
   }

   public final void handleLungeAttack(@NotNull Player player, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (stack.is((Item)ModItems.LUNGE_MINE.get()) && lungeAttack == 0 && lungeDraw == 0 && usingLunge) {
         lungeAttack = 18;
         usingLunge = false;
         player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
      }

      if (stack.is((Item)ModItems.LUNGE_MINE.get()) && (lungeAttack >= 9 && lungeAttack <= 10.5 || lungeSprint > 0)) {
         Entity lookingEntity = TraceTool.findLookingEntity((Entity)player, player.getEntityReach() + 1.5);
         BlockHitResult result = player.level()
            .clip(
               new ClipContext(
                  player.getEyePosition(),
                  player.getEyePosition().add(player.getLookAngle().scale(player.getBlockReach() + 0.5)),
                  Block.OUTLINE,
                  Fluid.NONE,
                  (Entity)player
               )
            );
         Vec3 looking = Vec3.atLowerCornerOf(
            (Vec3i)player.level()
               .clip(
                  new ClipContext(
                     player.getEyePosition(),
                     player.getEyePosition().add(player.getLookAngle().scale(player.getBlockReach() + 0.5)),
                     Block.OUTLINE,
                     Fluid.NONE,
                     (Entity)player
                  )
               )
               .getBlockPos()
         );
         BlockState blockState = player.level().getBlockState(BlockPos.containing(looking.x, looking.y, looking.z));
         if (lookingEntity != null) {
            UUID var10003 = lookingEntity.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
            Vec3 var10004 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10004, "getLocation(...)");
            MinecraftUtil.sendPacketToServer(new LungeMineAttackMessage(0, var10003, var10004));
            lungeSprint = 0;
            lungeAttack = 0;
            lungeDraw = 15;
         } else if ((
               blockState.canOcclude()
                  || blockState.getBlock() instanceof DoorBlock
                  || blockState.getBlock() instanceof CrossCollisionBlock
                  || blockState.getBlock() instanceof BellBlock
            )
            && lungeSprint == 0) {
            UUID var10 = player.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10, "getUUID(...)");
            Vec3 var11 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var11, "getLocation(...)");
            MinecraftUtil.sendPacketToServer(new LungeMineAttackMessage(1, var10, var11));
            lungeSprint = 0;
            lungeAttack = 0;
            lungeDraw = 15;
         }
      }

      if (lungeSprint > 0) {
         int var7 = lungeSprint;
         lungeSprint = var7 + -1;
      }

      if (lungeAttack > 0) {
         int var8 = lungeAttack;
         lungeAttack = var8 + -1;
      }

      if (lungeDraw > 0) {
         int var9 = lungeDraw;
         lungeDraw = var9 + -1;
      }
   }

   @SubscribeEvent
   public static void __sub_handleWeaponFire_3(@NotNull RenderTickEvent event) {
      INSTANCE.handleWeaponFire(event);
   }

   public final void handleWeaponFire(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (MinecraftUtil.getClientLevel() != null) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (MinecraftUtil.getNotInGame()) {
               holdingFireKey = false;
            }

            ItemStack stack = player.getMainHandItem();
            Item item = stack.getItem();
            if (!(item instanceof GunItem)) {
               clientTimer.stop();
               fireSpread = 0.0;
               gunSpread = 0.0;
            } else {
               GunData.Companion var41 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var41, stack, null, 2, null);
               DefaultGunResource resource = GunResource.compute(stack);
               FireMode mode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode;
               double partialHoldingFireKeyTicks = Mth.lerp(this.getDelta(), holdingFireKeyTicks0, holdingFireKeyTicks);
               holdingFireKeyTicks0 = holdingFireKeyTicks;
               if (partialHoldingFireKeyTicks > holdingFireKeyTicks
                  && partialHoldingFireKeyTicks > data.get(GunProp.SHOOT_DELAY).doubleValue() * 0.25
                  && shouldPlayDischargeSound) {
                  SoundEvent dischargeSound = resource.dischargeSound;
                  if (dischargeSound != null) {
                     player.playSound(dischargeSound, (float)partialHoldingFireKeyTicks * 0.03F, 0.6F + (float)partialHoldingFireKeyTicks * 0.02F);
                  }

                  shouldPlayDischargeSound = false;
                  burstFireAmount = 0;
               }

               if (!((GunItem)item).canShoot(data, (Entity)player)) {
                  burstFireAmount = 0;
               }

               float times = RangesKt.coerceAtMost(this.getDelta(), 0.8F);
               double basicDev = data.get(GunProp.SPREAD).doubleValue();
               double walk = this.isMoving() ? 0.3 * basicDev : 0.0;
               double sprint = player.isSprinting() ? 0.25 * basicDev : 0.0;
               double crouching = player.isCrouching() ? -0.15 * basicDev : 0.0;
               double prone = isProne((Player)player) ? -0.3 * basicDev : 0.0;
               double jump = player.onGround() ? 0.0 : 0.35 * basicDev;
               double ride = player.onGround() ? -0.25 * basicDev : 0.0;
               double zoomSpread = 1 - (1 - data.get(GunProp.ZOOM_SPREAD_RATE).doubleValue()) * zoomTime;
               double spread = !data.isShotgun() && !stack.is((Item)ModItems.MINIGUN.get())
                  ? zoomSpread * (0.7 * basicDev + walk + sprint + crouching + prone + jump + ride + 0.8 * fireSpread)
                  : 1.2 * zoomSpread * (basicDev + 0.2 * (walk + sprint + crouching + prone + jump + ride) + fireSpread);
               gunSpread = Mth.lerp(0.14 * times, gunSpread, spread);
               double weight = data.get(GunProp.WEIGHT).doubleValue();
               double speed = 5 / (weight + 4);
               fireCooldown = noSprintTicks == 0.0F && player.isSprinting() && !zoom && !holdingFireKey
                  ? RangesKt.coerceIn(fireCooldown + 3 * times, 0.0, 24.0)
                  : RangesKt.coerceIn(fireCooldown - 6 * speed * times, 0.0, 40.0);
               int rpm = RangesKt.coerceIn(data.get(GunProp.RPM).intValue() + customRpm, 1, 114514);
               double rps = rpm / 60.0;
               int cooldown = MathKt.roundToInt(1000 / rps);
               if (clientTimer.getProgress() == 0L && stack.is((Item)ModItems.TRACHELIUM.get()) && holdingFireKey) {
                  revolverPreTime = RangesKt.coerceIn(revolverPreTime + 0.3 * times, 0.0, 1.0);
                  revolverWheelPreTime = RangesKt.coerceIn(revolverWheelPreTime + 0.32 * times, 0.0, revolverPreTime > 0.7 ? 1.0 : 0.55);
               } else {
                  revolverPreTime = RangesKt.coerceIn(revolverPreTime - 1.2 * times, 0.0, 1.0);
               }

               Entity vehicle = player.getVehicle();
               if ((holdingFireKey || burstFireAmount > 0)
                  && holdingFireKeyTicks >= data.get(GunProp.SHOOT_DELAY).intValue()
                  && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)player))
                  && !holdFireVehicle
                  && ((GunItem)item).canShoot(data, (Entity)player)
                  && !((GunItem)item).useSpecialFireProcedure(data)
                  && fireCooldown == 0.0
                  && sprintBasicRotX * sprintBasicRotY * sprintBasicRotZ < 1.0E-4
                  && drawTime < 0.01
                  && !MinecraftUtil.getNotInGame()
                  && !isEditing) {
                  if (mode == FireMode.SEMI) {
                     if (clientTimer.getProgress() == 0L) {
                        clientTimer.start();
                        this.shootClient((Player)player);
                     }
                  } else {
                     if (!clientTimer.started()) {
                        clientTimer.start();
                        clientTimer.setProgress(cooldown + 1L);
                     }

                     if (clientTimer.getProgress() >= cooldown) {
                        long newProgress = clientTimer.getProgress();

                        do {
                           this.shootClient((Player)player);
                           newProgress -= cooldown;
                        } while (newProgress - cooldown > 0L);

                        clientTimer.setProgress(newProgress);
                     }
                  }

                  if (MinecraftUtil.getNotInGame()) {
                     clientTimer.stop();
                  }
               } else {
                  if (mode != FireMode.SEMI && clientTimer.getProgress() >= cooldown) {
                     clientTimer.stop();
                  }

                  fireSpread = 0.0;
               }

               if (mode == FireMode.SEMI && clientTimer.getProgress() >= cooldown) {
                  clientTimer.stop();
               }

               if (GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.normal()
                  || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.empty()) {
                  customRpm = 0;
               }

               data.save();
            }
         }
      }
   }

   public final void shootClient(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      ItemStack stack = player.getMainHandItem();
      Item mode = stack.getItem();
      GunItem var10000 = mode instanceof GunItem ? (GunItem)mode : null;
      if ((mode instanceof GunItem ? (GunItem)mode : null) != null) {
         GunItem item = var10000;
         GunData.Companion var8 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var8, stack, null, 2, null);
         if (item.canShoot(data, (Entity)player) && !item.useSpecialFireProcedure(data)) {
            FireMode modex = GunData.selectedFireModeInfo$default(data, null, 1, null).mode;
            if (modex != FireMode.AUTO) {
               holdingFireKey = false;
            }

            if (data.get(GunProp.CLEAR_HOLD_PROGRESS_AFTER_SHOOT)) {
               holdingFireKeyTicks = 0;
            }

            if (modex == FireMode.BURST && burstFireAmount == 1) {
               fireCooldown = data.get(GunProp.BURST_COOLDOWN).intValue();
            }

            if (burstFireAmount > 0) {
               int var6 = burstFireAmount;
               burstFireAmount = var6 + -1;
            }

            customRpm = GunShotPairing.INSTANCE.nextHandheldBonus(customRpm, data);
            if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0 && data.hasEnoughAmmoToShoot((Entity)player)) {
               data.bolt.needed.set(true);
            }

            revolverPreTime = 0.0;
            revolverWheelPreTime = 0.0;
            this.playGunClientSounds(player);
            this.handleClientShoot();
         }
      }
   }

   public final void handleClientShoot() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         ItemStack stack = player.getMainHandItem();
         if (stack.getItem() instanceof GunItem) {
            GunData.Companion var7 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var7, stack, null, 2, null);
            ShootMessage var8;
            UUID var9;
            if (lockedEntity != null) {
               Entity var10004 = lockedEntity;
               Intrinsics.checkNotNull(lockedEntity);
               var9 = var10004.getUUID();
            } else {
               var9 = null;
            }

            var8 = new ShootMessage(gunSpread, zoom, var9, null);
            MinecraftUtil.sendPacketToServer(var8);
            fireRecoilTime = 10.0;
            if (data.get(GunProp.RECOIL).doubleValue() != 0.0) {
               player.setDeltaMovement(player.getDeltaMovement().add(player.getViewVector(1.0F).scale(-data.get(GunProp.RECOIL).doubleValue())));
            }

            double gunRecoilY = data.get(GunProp.RECOIL_Y).doubleValue() * 10;
            recoilY = (float)(2 * Math.random() - 1) * gunRecoilY;
            if (shellIndex < 5) {
               int var6 = shellIndex++;
            }

            noSprintTicks = 7.0F;
            shellIndexTime[shellIndex] = 0.001;
            randomShell[0] = 1 + 0.2 * (Math.random() - 0.5);
            randomShell[1] = 0.2 + (Math.random() - 0.5);
            randomShell[2] = 0.7 + (Math.random() - 0.5);
         }
      }
   }

   public final void playGunClientSounds(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      ItemStack stack = player.getMainHandItem();
      Item item = stack.getItem();
      if (item instanceof GunItem) {
         if (Intrinsics.areEqual(item, ModItems.SENTINEL.get())) {
            Boolean flag = stack.getCapability(ForgeCapabilities.ENERGY).map(_a0 -> ClientEventHandler.playGunClientSounds$lambda$6((IEnergyStorage)_a0)).orElse(false);
            if (flag) {
               player.playSound((SoundEvent)ModSounds.SENTINEL_CHARGE_FIRE_1P.get(), 2.0F, (float)((2 * Math.random() - 1) * 0.05F + 1));
               return;
            }
         }

         if (Intrinsics.areEqual(item, ModItems.SECONDARY_CATACLYSM.get())) {
            Boolean hasEnoughEnergy = stack.getCapability(ForgeCapabilities.ENERGY).map(_a0 -> ClientEventHandler.playGunClientSounds$lambda$8((IEnergyStorage)_a0)).orElse(false);
            boolean isChargedFire = zoom && hasEnoughEnergy;
            if (isChargedFire) {
               player.playSound((SoundEvent)ModSounds.SECONDARY_CATACLYSM_FIRE_1P_CHARGE.get(), 2.0F, (float)((2 * Math.random() - 1) * 0.05F + 1.0F));
               return;
            }
         }

         GunData.Companion var10000 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
         Perk perk = data.perk.get(Perk.Type.AMMO);
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         float pitch = data.heat.get() <= 75.0 ? 1.0F : (float)(1 - 0.02 * Math.abs(75 - data.heat.get()));
         if (Intrinsics.areEqual(perk, ModPerks.BEAST_BULLET.get())) {
            player.playSound((SoundEvent)ModSounds.HENG.get(), 1.0F, (float)((2 * Math.random() - 1) * 0.1F + pitch));
         }

         boolean isSilent = data.attachment.get(AttachmentType.BARREL) == 2;
         SoundEvent fire1p = isSilent ? soundInfo.getFire1PSilent() : soundInfo.getFire1P();
         if (fire1p != null) {
            player.playSound(fire1p, 4.0F, (float)((2 * Math.random() - 1) * 0.05F + pitch));
         }

         double shooterHeight = player.getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (Vec3i)player.level()
                     .clip(
                        new ClipContext(
                           player.getEyePosition(),
                           player.getEyePosition().add(new Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           (Entity)player
                        )
                     )
                     .getBlockPos()
               )
            );
         int delay$iv = (int)(1 + 1.5 * shooterHeight);
         int $i$f$queueClientWorkIfDelayed = 0;
         Runnable playShellCasing = () -> {
            if (GunResource.compute(stack).ejectShell) {
               if (GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
                  Ammo var19 = GunData.selectedAmmoConsumer$default(data, null, 1, null).getPlayerAmmoType();
                  Intrinsics.checkNotNull(var19);
                  Ammo ammoType = var19;
                  switch (ammoType) {
                     case SHOTGUN:
                        player.playSound(
                           (SoundEvent)ModSounds.SHELL_CASING_SHOTGUN.get(),
                           (float)RangesKt.coerceAtLeast(0.75 - 0.12 * shooterHeight, 0.0),
                           (float)((2 * Math.random() - 1) * 0.05F + 1.0F)
                        );
                        break;
                     case SNIPER:
                     case HEAVY:
                        player.playSound(
                           (SoundEvent)ModSounds.SHELL_CASING_50CAL.get(),
                           (float)RangesKt.coerceAtLeast(1 - 0.15 * shooterHeight, 0.0),
                           (float)((2 * Math.random() - 1) * 0.05F + 1.0F)
                        );
                        break;
                     default:
                        player.playSound(
                           (SoundEvent)ModSounds.SHELL_CASING_NORMAL.get(),
                           (float)RangesKt.coerceAtLeast(1.5 - 0.2 * shooterHeight, 0.0),
                           (float)((2 * Math.random() - 1) * 0.05F + 1.0F)
                        );
                  }
               } else {
                  player.playSound(
                     (SoundEvent)ModSounds.SHELL_CASING_NORMAL.get(),
                     (float)RangesKt.coerceAtLeast(1.5 - 0.2 * shooterHeight, 0.0),
                     (float)((2 * Math.random() - 1) * 0.05F + 1.0F)
                  );
               }
            }
         };
         if (delay$iv > 0) {
            Mod.Companion.queueClientWork(delay$iv, playShellCasing);
         } else {
            playShellCasing.run();
         }
      }
   }

   @SubscribeEvent
   public static void __sub_handleVehicleFire_4(@NotNull RenderTickEvent event) {
      INSTANCE.handleVehicleFire(event);
   }

   public final void handleVehicleFire(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (MinecraftUtil.getClientLevel() != null) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (MinecraftUtil.getNotInGame()) {
               holdFireVehicle = false;
            }

            Entity vehicle = player.getVehicle();
            if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))) {
               int seatIndex = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
               int weaponIndex = ((VehicleEntity)vehicle).getSelectedWeapon(seatIndex);
               String weaponName = ((VehicleEntity)vehicle).getGunName(seatIndex, weaponIndex);
               if (((VehicleEntity)vehicle).getGunData(seatIndex, weaponIndex) == null) {
                  scheduledVehicleTriggerEntityId = -1;
                  return;
               }

               boolean held = holdFireVehicle;
               UUID targetUuid = lockingEntityVehicle != null ? lockingEntityVehicle.getUUID() : null;
               Vec3 targetPos = lockingPosVehicle;
               if (this.scheduledVehicleTriggerChanged(((VehicleEntity)vehicle).getId(), seatIndex, weaponIndex, weaponName, held, targetUuid, targetPos)) {
                  MinecraftUtil.sendPacketToServer(new VehicleFireMessage(targetUuid, targetPos != null ? targetPos.toVector3f() : null, held));
                  scheduledVehicleTriggerEntityId = ((VehicleEntity)vehicle).getId();
                  scheduledVehicleTriggerSeatIndex = seatIndex;
                  scheduledVehicleTriggerWeaponIndex = weaponIndex;
                  scheduledVehicleTriggerWeaponName = weaponName;
                  scheduledVehicleTriggerHeld = held;
                  scheduledVehicleTargetUuid = targetUuid;
                  scheduledVehicleTargetPos = targetPos;
               }
            } else {
               scheduledVehicleTriggerEntityId = -1;
               scheduledVehicleTriggerSeatIndex = -1;
               scheduledVehicleTriggerWeaponIndex = -1;
               scheduledVehicleTriggerWeaponName = null;
               scheduledVehicleTriggerHeld = false;
               scheduledVehicleTargetUuid = null;
               scheduledVehicleTargetPos = null;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_captureHelicopterAtgmCameraRay_5(@NotNull Post event) {
      INSTANCE.captureHelicopterAtgmCameraRay(event);
   }

   public final void captureHelicopterAtgmCameraRay(@NotNull Post event) {
      Intrinsics.checkNotNullParameter(event, "event");
      VehicleHelicopterAtgmCameraRayClient.capturePresented();
   }

   private final boolean scheduledVehicleTriggerChanged(
      int vehicleId, int seatIndex, int weaponIndex, String weaponName, boolean held, UUID targetUuid, Vec3 targetPos
   ) {
      boolean targetChanged = !Intrinsics.areEqual(scheduledVehicleTargetUuid, targetUuid) || !Intrinsics.areEqual(scheduledVehicleTargetPos, targetPos);
      return scheduledVehicleTriggerEntityId != vehicleId
         || scheduledVehicleTriggerSeatIndex != seatIndex
         || scheduledVehicleTriggerWeaponIndex != weaponIndex
         || !Intrinsics.areEqual(scheduledVehicleTriggerWeaponName, weaponName)
         || scheduledVehicleTriggerHeld != held
         || held && targetChanged;
   }

   @SubscribeEvent
   public static void __sub_handleWeaponBreathSway_6(@NotNull RenderTickEvent event) {
      INSTANCE.handleWeaponBreathSway(event);
   }

   public final void handleWeaponBreathSway(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         ItemStack stack = player.getMainHandItem();
         Item _heldItemSway = stack.getItem();
         GunItem var16 = _heldItemSway instanceof GunItem ? (GunItem)_heldItemSway : null;
         if ((_heldItemSway instanceof GunItem ? (GunItem)_heldItemSway : null) != null) {
            GunItem item = var16;
            Entity vehicle = player.getVehicle();
            if (!(vehicle instanceof VehicleEntity)
               || ((VehicleEntity)vehicle).getSeatIndex((Entity)player) != 0
               || !((VehicleEntity)vehicle).hidePassenger((Entity)player)) {
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.from(stack);
               float times = 2 * RangesKt.coerceAtMost(this.getDelta(), 0.8F);
               float pose = player.isCrouching() && player.getBbHeight() >= 1.0F && !isProne((Player)player)
                  ? 0.85F
                  : (isProne((Player)player) ? (data.attachment.get(AttachmentType.GRIP) != 3 && !item.hasBipod(data) ? 0.25F : 0.0F) : 1.0F);
               int stockType = data.attachment.get(AttachmentType.STOCK);

               double sway = switch (stockType) {
                  case 1 -> 1.0;
                  case 2 -> 0.55;
                  default -> 0.8;
               };
               float customWeight = RangesKt.coerceIn((float)data.get(GunProp.WEIGHT).doubleValue(), 1.0F, 30.0F);
               if (!breath && zoom) {
                  float newPitch = (float)(
                     player.getXRot()
                        - 0.01F
                           * Math.sin(0.03 * player.tickCount)
                           * pose
                           * Mth.nextDouble(RandomSource.create(), 0.1, 1.0)
                           * times
                           * sway
                           * (1 - 0.03 * customWeight)
                  );
                  player.setXRot(newPitch);
                  player.xRotO = player.getXRot();
                  float newYaw = (float)(
                     player.getYRot()
                        - 0.005F
                           * Math.cos(0.025 * (player.tickCount + (Math.PI * 2)))
                           * pose
                           * Mth.nextDouble(RandomSource.create(), 0.05, 1.25)
                           * times
                           * sway
                           * (1 - 0.03 * customWeight)
                  );
                  player.setYRot(newYaw);
                  player.yRotO = player.getYRot();
               }
            }
         }
      }
   }

   private final float getDelta() {
      return MinecraftUtil.getMc().getDeltaFrameTime();
   }

   @SubscribeEvent
   public static void __sub_computeCameraAngles_7(@NotNull ComputeCameraAngles event) {
      INSTANCE.computeCameraAngles(event);
   }

   public final void computeCameraAngles(@NotNull ComputeCameraAngles event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (MinecraftUtil.getClientLevel() != null) {
         Entity stack = event.getCamera().getEntity();
         LivingEntity var10000 = stack instanceof LivingEntity ? (LivingEntity)stack : null;
         if ((stack instanceof LivingEntity ? (LivingEntity)stack : null) != null) {
            LivingEntity entity = var10000;
            LocalPlayer var8 = MinecraftUtil.getLocalPlayer();
            if (var8 != null) {
               LocalPlayer player = var8;
               ItemStack stackx = entity.getMainHandItem();
               if (stackx.is((Item)ModItems.MONITOR.get()) && stackx.getOrCreateTag().getBoolean("Using") && stackx.getOrCreateTag().getBoolean("Linked")) {
                  this.handleDroneCamera(event, entity);
               }

               shakeTime = Mth.lerp(0.05 * this.getDelta(), shakeTime, 0.0);
               Entity vehicle = player.getVehicle();
               if (shakeTime > 0.0) {
                  float shakeRadiusAmplitude = RangesKt.coerceIn(
                     (float)(1 - player.position().distanceTo(new Vec3(shakePos[0], shakePos[1], shakePos[2])) / shakeRadius), 0.0F, 1.0F
                  );
                  cameraRoll = ScreenShakeCameraEffect.apply(event, shakeTime, shakeAmplitude, shakeRadiusAmplitude, shakeType, vehicle != null);
               }

               cameraPitch = event.getPitch();
               cameraYaw = event.getYaw();
               cameraRoll *= 0.99F;
               if (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
                  if (stackx.getItem() instanceof GunItem) {
                     this.handleWeaponSway(entity);
                     this.handleWeaponMove(entity);
                     this.handleWeaponZoom(entity);
                     this.handleWeaponFire(event, entity);
                     this.handleWeaponShell();
                     this.handleGunRecoil();
                     Intrinsics.checkNotNull(stackx);
                     this.handleBowPullAnimation(entity, stackx);
                     this.handleWeaponDraw(entity);
                     this.handlePlayerCamera(event);
                  }

                  this.handleShockCamera(event, entity);
               }
            }
         }
      }
   }

   private final void handleDroneCamera(ComputeCameraAngles event, LivingEntity entity) {
      ItemStack stack = entity.getMainHandItem();
      Level var10000 = entity.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      String var10001 = stack.getOrCreateTag().getString("LinkedDrone");
      Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
      DroneEntity var5 = EntityFindUtil.findDrone(var10000, var10001);
      if (var5 != null) {
         DroneEntity drone = var5;
         cameraRoll = drone.getRoll((float)event.getPartialTick() * (1 - drone.getPitch((float)event.getPartialTick()) / 90));
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void __sub_onRenderHand_8(@NotNull RenderHandEvent event) {
      INSTANCE.onRenderHand(event);
   }

   public final void onRenderHand(@NotNull RenderHandEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         InteractionHand leftHand = MinecraftUtil.getMc().options.mainHand().get() == HumanoidArm.RIGHT ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         InteractionHand rightHand = MinecraftUtil.getMc().options.mainHand().get() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         ItemStack rightHandItem = player.getItemInHand(rightHand);
         if (event.getHand() == leftHand) {
            if (rightHandItem.getItem() instanceof GunItem) {
               event.setCanceled(true);
            }

            if (rightHandItem.is((Item)ModItems.LUNGE_MINE.get())) {
               event.setCanceled(true);
            }

            if (player.isUsingItem() && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
               event.setCanceled(true);
            }
         }

         if (event.getHand() == rightHand) {
            if (rightHandItem.getItem() instanceof GunItem && drawTime > 0.15) {
               event.setCanceled(true);
            }

            if (player.isUsingItem() && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
               event.setCanceled(true);
            }
         }

         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
            Level var8 = player.level();
            Intrinsics.checkNotNullExpressionValue(var8, "level(...)");
            String var10001 = stack.getOrCreateTag().getString("LinkedDrone");
            Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
            if (EntityFindUtil.findDrone(var8, var10001) != null) {
               event.setCanceled(true);
            }
         }

         Entity vehicle = player.getVehicle();
         if (vehicle instanceof VehicleEntity
            && (
               ((VehicleEntity)vehicle).banHand((LivingEntity)player)
                  || !zoom && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON && isFreeCam((Player)player)
            )) {
            event.setCanceled(true);
         }
      }
   }

   private final void handleWeaponSway(LivingEntity entity) {
      ItemStack stack = entity.getMainHandItem();
      Player var10000 = entity instanceof Player ? (Player)entity : null;
      if ((entity instanceof Player ? (Player)entity : null) != null) {
         Player player = var10000;
         Item times = stack.getItem();
         GunItem var10 = times instanceof GunItem ? (GunItem)times : null;
         if ((times instanceof GunItem ? (GunItem)times : null) != null) {
            GunItem item = var10;
            GunData.Companion var11 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var11, stack, null, 2, null);
            float timesx = 2 * RangesKt.coerceAtMost(this.getDelta(), 0.8F);
            double pose = player.isShiftKeyDown() && player.getBbHeight() >= 1.0F && isProne(player)
               ? 0.85
               : (isProne(player) ? (data.attachment.get(AttachmentType.GRIP) != 3 && !item.hasBipod(data) ? 0.25 : 0.0) : 1.0);
            swayTime += 0.05 * timesx;
            swayX = pose * -0.008 * Math.sin(swayTime) * (1 - 0.95 * zoomTime);
            swayY = pose * 0.125 * Math.sin(swayTime - 1.585) * (1 - 0.95 * zoomTime) - 3 * moveRotZ;
         }
      }
   }

   private final void handleWeaponMove(LivingEntity entity) {
      ItemStack stack = entity.getMainHandItem();
      Player var10000 = entity instanceof Player ? (Player)entity : null;
      if ((entity instanceof Player ? (Player)entity : null) != null) {
         Player player = var10000;
         Item times = stack.getItem();
         GunItem var20 = times instanceof GunItem ? (GunItem)times : null;
         if ((times instanceof GunItem ? (GunItem)times : null) != null) {
            GunItem item = var20;
            GunData.Companion var21 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var21, stack, null, 2, null);
            float timesx = 3.7F * RangesKt.coerceAtMost(this.getDelta(), 0.8F);
            double moveSpeed = ((Player)entity).getDeltaMovement().horizontalDistance();
            double animSpeed = entity.onGround() ? (((Player)entity).isSprinting() ? 1.8 : 2.0) : 0.005;
            double customWeight = RangesKt.coerceIn(data.get(GunProp.WEIGHT).doubleValue(), 1.0, 50.0);
            if (!isEditing) {
               moveRotZ = !((Player)entity).isSprinting()
                     && MinecraftUtil.getMc().options.keyUp.isDown()
                     && firePosTimer == 0.0
                     && !(item instanceof SuperStarShooterItem)
                  ? Mth.lerp(0.2 * timesx, moveRotZ, 0.14) * (1 - zoomTime)
                  : Mth.lerp(0.2 * timesx, moveRotZ, 0.0) * (1 - zoomTime);
               if (((Player)entity).isSprinting()
                  && !data.reloading()
                  && firePosTimer == 0.0
                  && !ModKeyMappings.FIRE.isDown()
                  && noSprintTicks == 0.0F
                  && zoomTime < 0.5) {
                  sprintBasicRotX = RangesKt.coerceIn(Mth.lerp(0.3F * timesx / (customWeight + 4), sprintBasicRotX, 1.0), 0.0, 1.0);
                  sprintBasicRotY = RangesKt.coerceIn(Mth.lerp(0.18F * timesx / (customWeight + 4), sprintBasicRotY, 1.0), 0.0, 1.0);
                  sprintBasicRotZ = RangesKt.coerceIn(Mth.lerp(0.3F * timesx / (customWeight + 4), sprintBasicRotZ, 1.0), 0.0, 1.0);
                  sprintBasicPosX = RangesKt.coerceIn(Mth.lerp(0.8F * timesx / (customWeight + 4), sprintBasicPosX, 1.0), 0.0, 1.0);
                  sprintBasicPosY = RangesKt.coerceIn(Mth.lerp(0.25F * timesx / (customWeight + 4), sprintBasicPosY, 1.0), 0.0, 1.0);
                  sprintBasicPosZ = RangesKt.coerceIn(Mth.lerp(0.8F * timesx / (customWeight + 4), sprintBasicPosZ, 1.0), 0.0, 1.0);
               } else {
                  sprintBasicRotX = RangesKt.coerceIn(Mth.lerp(1.4F * timesx / customWeight, sprintBasicRotX, 0.0), 0.0, 1.0);
                  sprintBasicRotY = RangesKt.coerceIn(Mth.lerp(0.96F * timesx / customWeight, sprintBasicRotY, 0.0), 0.0, 1.0);
                  sprintBasicRotZ = RangesKt.coerceIn(Mth.lerp(1.4F * timesx / customWeight, sprintBasicRotZ, 0.0), 0.0, 1.0);
                  sprintBasicPosX = RangesKt.coerceIn(Mth.lerp(0.8F * timesx / customWeight, sprintBasicPosX, 0.0), 0.0, 1.0);
                  sprintBasicPosY = RangesKt.coerceIn(Mth.lerp(0.8F * timesx / customWeight, sprintBasicPosY, 0.0), 0.0, 1.0);
                  sprintBasicPosZ = RangesKt.coerceIn(Mth.lerp(0.8F * timesx / customWeight, sprintBasicPosZ, 0.0), 0.0, 1.0);
               }
            }

            if (this.isMoving()) {
               moveTime = moveTime + 0.15 * animSpeed * timesx * moveSpeed * (firePosTimer != 0.0 ? 0.4 : 1.0);
               sprintTime = sprintTime
                  + 0.15 * animSpeed * timesx * moveSpeed * (player.isSprinting() ? sprintBasicPosX : 1.0) * (firePosTimer != 0.0 ? 0.4 : 1.0);
               moveFadeTime = Mth.lerp(0.13 * timesx, moveFadeTime, 1.0);
            } else {
               moveFadeTime = Mth.lerp(0.1 * timesx, moveFadeTime, 0.0);
            }

            if (((Player)entity).isSprinting() && !data.reloading() && firePosTimer == 0.0 && !ModKeyMappings.FIRE.isDown() && noSprintTicks == 0.0F) {
               sprintFadeTime = entity.onGround() ? Mth.lerp(0.08 * timesx, sprintFadeTime, 1.0) : Mth.lerp(0.15 * timesx, sprintFadeTime, 0.0);
               sprintPosX = 2 * Math.sin(Math.PI * sprintTime) * sprintFadeTime;
               sprintPosY = 1 * Math.sin((Math.PI * 2) * sprintTime) * sprintFadeTime;
            } else {
               sprintPosX = Mth.lerp(0.1 * timesx, sprintPosX, 0.0);
               sprintPosY = Mth.lerp(0.1 * timesx, sprintPosY, 0.0);
               sprintFadeTime = Mth.lerp(0.1 * timesx, sprintFadeTime, 0.0);
            }

            movePosX = 0.2 * Math.sin(Math.PI * moveTime) * (1 - 0.4 * zoomTime) * moveFadeTime;
            movePosY = -0.135 * Math.sin((Math.PI * 2) * (moveTime - 0.25)) * (1 - 0.4 * zoomTime) * moveFadeTime;
            boolean left = MinecraftUtil.getMc().options.keyLeft.isDown();
            boolean right = MinecraftUtil.getMc().options.keyRight.isDown();
            double pos = 0.0;
            if (left) {
               pos = -0.04;
            }

            if (right) {
               pos = 0.04;
            }

            if (left && right) {
               pos = 0.0;
            }

            movePosHorizon = Mth.lerp(0.1 * timesx, movePosHorizon, pos * (1 - 1 * zoomTime));
            double velocity = ((Player)entity).getDeltaMovement().y + 0.078;
            velocityY = RangesKt.coerceIn(Mth.lerp(0.23 * timesx, velocityY, velocity) * (1 - 0.5 * zoomTime), -0.8, 0.8);
         }
      }
   }

   @JvmStatic
   public static final void gunRootMove(@NotNull AnimationProcessor<?> animationProcessor, float customX, float customY, float customZ, boolean useCustomAnim) {
      Intrinsics.checkNotNullParameter(animationProcessor, "animationProcessor");
      CoreGeoBone root = animationProcessor.getBone("root");
      float walkPosX = (float)movePosX;
      float walkPosY = (float)(swayY + movePosY);
      float walkPosZ = 0.0F;
      float walkRotX = (float)swayX;
      float walkRotY = (float)(0.2F * movePosX);
      float walkRotZ = (float)(0.2F * movePosX);
      int i = useCustomAnim ? 0 : 1;
      float basicSprintPosX = (float)(sprintBasicPosX * (1.5 + customX)) * i;
      double var10000 = sprintBasicPosY;
      double var10001 = -2.35 + customY;
      double var10002 = 8;
      Object var10003 = AnimationCurves.PARABOLA.apply(sprintBasicPosY);
      Intrinsics.checkNotNullExpressionValue(var10003, "apply(...)");
      float basicSprintPosY = (float)(var10000 * (var10001 - var10002 * ((Number)var10003).doubleValue())) * i;
      float basicSprintPosZ = (float)(sprintBasicPosZ * (-0.55 + customZ)) * i;
      float basicSprintRotX = (float)(sprintBasicRotX * 39 * (float) (Math.PI / 180.0)) * i;
      float basicSprintRotY = (float)(sprintBasicRotY * 35.6 * (float) (Math.PI / 180.0)) * i;
      float basicSprintRotZ = (float)(sprintBasicRotZ * 34.7 * (float) (Math.PI / 180.0)) * i;
      float gunPosX = (float)(walkPosX + basicSprintPosX + sprintPosX * i + 20 * drawTime + 9.3F * movePosHorizon) * (float)(1 - 0.5 * zoomTime);
      float gunPosY = (float)(walkPosY + basicSprintPosY + sprintPosY * i - 40 * drawTime - 2.0F * velocityY) * (float)(1 - 0.5 * zoomTime);
      float gunPosZ = (walkPosZ + basicSprintPosZ) * (float)(1 - 1 * zoomTime);
      float gunRotX = (float)(
         (walkRotX + basicSprintRotX - (float) (Math.PI / 3) * drawTime - 0.15F * velocityY) * (1 - 0.5 * zoomTime) + (float) (Math.PI / 180.0) * turnRot[0]
      );
      float gunRotY = (float)(
         (walkRotY + basicSprintRotY + 0.2F * sprintBasicPosX * i + (float) (Math.PI * 5.0 / 3.0) * drawTime) * (1 - 0.75 * zoomTime)
            + (float) (Math.PI / 180.0) * turnRot[1]
      );
      float gunRotZ = (float)(
         (walkRotZ + basicSprintRotZ + moveRotZ + (float) (Math.PI / 2) * drawTime + 2.7F * movePosHorizon) * (1 - 0.5 * zoomTime)
            + (float) (Math.PI / 180.0) * turnRot[2]
      );
      root.setPosX(gunPosX);
      root.setPosY(gunPosY);
      root.setPosZ(gunPosZ);
      root.setRotX(gunRotX);
      root.setRotY(gunRotY);
      root.setRotZ(gunRotZ);
   }

   private final void handleWeaponZoom(LivingEntity entity) {
      Player var10000 = entity instanceof Player ? (Player)entity : null;
      if ((entity instanceof Player ? (Player)entity : null) != null) {
         Player player = var10000;
         ItemStack stack = player.getMainHandItem();
         GunData.Companion var11 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var11, stack, null, 2, null);
         float times = 5 * this.getDelta();
         double weight = data.get(GunProp.WEIGHT).doubleValue();
         double speed = 7.0 / (weight + 2);
         Entity vehicle = player.getVehicle();
         if (zoom
            && (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)player))
            && !MinecraftUtil.getNotInGame()
            && drawTime < 0.01
            && !isEditing
            && (!data.reloading() || data.get(GunProp.ZOOM_RELOAD))) {
            if (fireCooldown <= 10.0) {
               zoomTime = RangesKt.coerceIn(zoomTime + 0.03 * speed * times, 0.0, 1.0);
            }
         } else {
            zoomTime = RangesKt.coerceIn(zoomTime - 0.04 * speed * times, 0.0, 1.0);
         }

         if (zoomPos > 0.8) {
            noSprintTicks = 5.0F;
         }

         zoomPos = AnimationCurves.EASE_IN_OUT_QUINT.apply(zoomTime).doubleValue();
         zoomPosZ = AnimationCurves.PARABOLA.apply(zoomTime).doubleValue();
      }
   }

   private final void handleWeaponFire(ComputeCameraAngles event, LivingEntity entity) {
      float times = (float)(1.65F * customAnimSpeed * RangesKt.coerceAtMost(MinecraftUtil.getMc().getDeltaFrameTime(), 0.48F));
      ItemStack stack = entity.getMainHandItem();
      GunData.Companion var10000 = GunData.Companion;
      Intrinsics.checkNotNull(stack);
      GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
      double amplitude = 25000.0 * data.get(GunProp.RECOIL_Y).doubleValue() * data.get(GunProp.RECOIL_X).doubleValue();
      if (fireRecoilTime > 0.0) {
         firePosTimer = 0.001;
         fireRotTimer = fireRotTimer > 0.0 ? 0.12 : 0.001;
         fireRecoilTime -= 7 * times;
         fireSpread += 0.1 * times;
         firePosZ = firePosZ + (0.8 * firePosZ + 0.4) * (4 * Math.random() + 0.85) * times;
         recoilForce += 0.5;
      }

      fireSpread = RangesKt.coerceIn(fireSpread - 0.1 * (Math.pow(fireSpread, 2) * times), 0.0, 2.0);
      firePosZ = RangesKt.coerceIn(firePosZ - 0.7 * (Math.pow(firePosZ, 2) * times), 0.0, 2.5);
      firePosZ *= 0.99;
      if (0.0 < firePosTimer) {
         firePosTimer += 0.16 * times;
      }

      if (0.0 < fireRotTimer) {
         fireRotTimer += 0.24 * times;
      }

      if (firePosTimer >= 2.0) {
         firePosTimer = 0.0;
      }

      if (fireRotTimer >= 3.0) {
         fireRotTimer = 0.0;
      }

      boltMove = firePosTimer > 0.0 && firePosTimer <= 0.5 ? 1.2 * Mth.sin((float) (Math.PI * 2) * (float)firePosTimer) : 0.0;
      if (boltMove > 1.0) {
         boltMove = 1.0;
      }

      if (!(entity instanceof Player) || !((Player)entity).isSpectator()) {
         double shake = MathTool.decayingOscillation(0.6F, 2.0F, 2.0F, (float)firePosTimer)
            * (1 + amplitude)
            * (float)(((Number)DisplayConfig.WEAPON_SCREEN_SHAKE.get()).doubleValue() / 100.0);
         if (recoilY > 0.0) {
            shake = -shake;
         }

         lerpShake = Mth.lerp(event.getPartialTick() * 0.5, lerpShake, shake);
         cameraRot[2] = lerpShake;
      }
   }

   @JvmStatic
   public static final void handleShootAnimation(
      @NotNull CoreGeoBone bone, float x, float y, float z, float rotX, float rotY, float rotZ, float zoomMultiply, float customSpeed
   ) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         ItemStack stack = player.getMainHandItem();
         Item _heldItemShoot = stack.getItem();
         GunItem var24 = _heldItemShoot instanceof GunItem ? (GunItem)_heldItemShoot : null;
         if ((_heldItemShoot instanceof GunItem ? (GunItem)_heldItemShoot : null) != null) {
            GunItem item = var24;
            customAnimSpeed = customSpeed;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.from(stack);
            int barrelType = data.attachment.get(AttachmentType.BARREL);
            int gripType = data.attachment.get(AttachmentType.GRIP);
            int scopeType = data.attachment.get(AttachmentType.SCOPE);

            float recoil = switch (barrelType) {
               case 1 -> 0.75F;
               case 2 -> 0.95F;
               default -> 1.0F;
            };

            float gripRecoilX = switch (gripType) {
               case 1 -> 0.85F;
               case 2 -> 0.95F;
               default -> 1.0F;
            };

            float gripRecoilY = switch (gripType) {
               case 1 -> 0.95F;
               case 2 -> 0.85F;
               default -> 1.0F;
            };

            float zoomRecoil = switch (scopeType) {
               case 2 -> 1.25F - (float)(zoomTime * 0.8F);
               case 3 -> 1.25F - (float)zoomTime;
               default -> 1.25F;
            };
            float pose = player.isShiftKeyDown() && player.getBbHeight() >= 1.0F && !isProne((Player)player)
               ? 0.85F
               : (isProne((Player)player) ? (data.attachment.get(AttachmentType.GRIP) != 3 && !item.hasBipod(data) ? 0.75F : 0.5F) : 1.0F);
            float zoomMultiplyx = RangesKt.coerceIn(zoomMultiply, 0.0F, 1.0F);
            float zoom = (float)(1 - zoomMultiplyx * zoomTime) * pose;
            bone.setPosX(zoom * x * (float)(recoilHorizon * (0.5F * firePosZ)));
            bone.setPosY(zoom * y * (float)(getBoneMoveY((float)firePosTimer) * 0.25 * (1 - 0.25 * zoomTime)));
            bone.setPosZ(zoom * z * (float)(getBoneMoveZ((float)firePosTimer) * 0.05 + 1.1F * firePosZ) * (float)(1 - 0.5 * zoomTime));
            bone.setRotX(
               zoom
                  * rotX
                  * (float)(-getBoneRotX((float)fireRotTimer) * (float) (Math.PI / 180.0) * 0.5F + 0.01F * firePosZ)
                  * gripRecoilX
                  * recoil
                  * (float)(1 - 0.85 * zoomTime)
                  * zoomRecoil
            );
            bone.setRotY(
               (float)(
                  3 * zoom * rotY * getBoneRotY((float)fireRotTimer) * (float) (Math.PI / 180.0)
                     * recoilHorizon
                     * gripRecoilY
                     * recoil
                     * (1 - 0.3 * zoomTime)
                     * zoomRecoil
               )
            );
            bone.setRotZ(
               (float)(
                  2 * zoom * rotZ * getBoneRotZ((float)fireRotTimer) * (float) (Math.PI / 180.0)
                     * recoilHorizon
                     * gripRecoilY
                     * recoil
                     * (1 - 0.5 * zoomTime)
                     * zoomRecoil
               )
            );
         }
      }
   }

   @JvmStatic
   public static final float getBoneRotX(float t) {
      return t <= 0.25F
         ? Mth.lerp(t / 0.25F, 0.0F, -5.82024F)
         : (
            t <= 0.5F
               ? Mth.lerp((t - 0.25F) / 0.25F, -5.82024F, -6.38564F)
               : (
                  t <= 0.75F
                     ? Mth.lerp((t - 0.5F) / 0.25F, -6.38564F, -6.0138F)
                     : (
                        t <= 1.0F
                           ? Mth.lerp((t - 0.75F) / 0.25F, -6.0138F, -3.22698F)
                           : (
                              t <= 1.3333F
                                 ? Mth.lerp((t - 1.0F) / 0.3333F, -3.22698F, -0.42425F)
                                 : (
                                    t <= 1.75F
                                       ? Mth.lerp((t - 1.3333F) / 0.4167F, -0.42425F, 0.23068F)
                                       : (
                                          t <= 2.0833F
                                             ? Mth.lerp((t - 1.75F) / 0.3333001F, 0.23068F, -0.09988F)
                                             : (
                                                t <= 2.4167F
                                                   ? Mth.lerp((t - 2.0833F) / 0.33339977F, -0.09988F, 0.04509F)
                                                   : Mth.lerp((t - 2.4167F) / 0.5833001F, 0.04509F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @JvmStatic
   public static final float getBoneRotY(float t) {
      return t <= 0.25F
         ? Mth.lerp(t / 0.25F, 0.0F, 1.33042F)
         : (
            t <= 0.5F
               ? Mth.lerp((t - 0.25F) / 0.25F, 1.33042F, -0.61289F)
               : (
                  t <= 0.75F
                     ? Mth.lerp((t - 0.5F) / 0.25F, -0.61289F, -0.64862F)
                     : (
                        t <= 1.0F
                           ? Mth.lerp((t - 0.75F) / 0.25F, -0.64862F, -0.95049F)
                           : (
                              t <= 1.3333F
                                 ? Mth.lerp((t - 1.0F) / 0.3333F, -0.95049F, 0.27786F)
                                 : (
                                    t <= 1.75F
                                       ? Mth.lerp((t - 1.3333F) / 0.4167F, 0.27786F, -0.21405F)
                                       : (
                                          t <= 2.0833F
                                             ? Mth.lerp((t - 1.75F) / 0.3333001F, -0.21405F, 0.076F)
                                             : (
                                                t <= 2.4167F
                                                   ? Mth.lerp((t - 2.0833F) / 0.33339977F, 0.076F, 0.01634F)
                                                   : Mth.lerp((t - 2.4167F) / 0.5833001F, 0.01634F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @JvmStatic
   public static final float getBoneRotZ(float t) {
      return t <= 0.25F
         ? Mth.lerp(t / 0.25F, 0.0F, 5.79388F)
         : (
            t <= 0.5F
               ? Mth.lerp((t - 0.25F) / 0.25F, 5.79388F, -1.91761F)
               : (
                  t <= 0.75F
                     ? Mth.lerp((t - 0.5F) / 0.25F, -1.91761F, -3.1926F)
                     : (
                        t <= 1.0F
                           ? Mth.lerp((t - 0.75F) / 0.25F, -3.1926F, 1.89646F)
                           : (
                              t <= 1.3333F
                                 ? Mth.lerp((t - 1.0F) / 0.3333F, 1.89646F, 0.43549F)
                                 : (
                                    t <= 1.75F
                                       ? Mth.lerp((t - 1.3333F) / 0.4167F, 0.43549F, -0.46178F)
                                       : (
                                          t <= 2.0833F
                                             ? Mth.lerp((t - 1.75F) / 0.3333001F, -0.46178F, 0.12379F)
                                             : (
                                                t <= 2.4167F
                                                   ? Mth.lerp((t - 2.0833F) / 0.33339977F, 0.12379F, -0.04605F)
                                                   : Mth.lerp((t - 2.4167F) / 0.5833001F, -0.04605F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @JvmStatic
   public static final float getBoneMoveY(float t) {
      return t <= 0.1667F
         ? Mth.lerp(t / 0.1667F, 0.0F, 0.25313F)
         : (
            t <= 0.3333F
               ? Mth.lerp((t - 0.1667F) / 0.16659999F, 0.25313F, 0.69563F)
               : (
                  t <= 0.5F
                     ? Mth.lerp((t - 0.3333F) / 0.1667F, 0.69563F, 0.54937F)
                     : (
                        t <= 0.6667F
                           ? Mth.lerp((t - 0.5F) / 0.1667F, 0.54937F, 0.05688F)
                           : (
                              t <= 0.8333F
                                 ? Mth.lerp((t - 0.6667F) / 0.16659999F, 0.05688F, -0.17F)
                                 : (
                                    t <= 1.0F
                                       ? Mth.lerp((t - 0.8333F) / 0.1667F, -0.17F, -0.28F)
                                       : (
                                          t <= 1.1667F
                                             ? Mth.lerp((t - 1.0F) / 0.1667F, -0.28F, -0.065F)
                                             : (
                                                t <= 1.3333F
                                                   ? Mth.lerp((t - 1.1667F) / 0.16659999F, -0.065F, 0.05F)
                                                   : (
                                                      t <= 1.5833F
                                                         ? Mth.lerp((t - 1.3333F) / 0.25F, 0.05F, 0.03F)
                                                         : Mth.lerp((t - 1.5833F) / 0.4167F, 0.03F, 0.0F)
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   @JvmStatic
   public static final float getBoneMoveZ(float t) {
      return t <= 0.1667F
         ? Mth.lerp(t / 0.1667F, 0.0F, 5.205F)
         : (
            t <= 0.3333F
               ? Mth.lerp((t - 0.1667F) / 0.16659999F, 5.205F, 2.775F)
               : (
                  t <= 0.4167F
                     ? Mth.lerp((t - 0.3333F) / 0.08340001F, 2.775F, 0.66F)
                     : (
                        t <= 0.5833F
                           ? Mth.lerp((t - 0.4167F) / 0.16659999F, 0.66F, -0.005F)
                           : (
                              t <= 0.75F
                                 ? Mth.lerp((t - 0.5833F) / 0.1667F, -0.005F, -0.485F)
                                 : (
                                    t <= 0.9167F
                                       ? Mth.lerp((t - 0.75F) / 0.1667F, -0.485F, -0.095F)
                                       : (
                                          t <= 1.1667F
                                             ? Mth.lerp((t - 0.9167F) / 0.25F, -0.095F, 0.06F)
                                             : (
                                                t <= 1.3333F
                                                   ? Mth.lerp((t - 1.1667F) / 0.16659999F, 0.06F, 0.1F)
                                                   : (
                                                      t <= 1.5833F
                                                         ? Mth.lerp((t - 1.3333F) / 0.25F, 0.1F, -0.03F)
                                                         : Mth.lerp((t - 1.5833F) / 0.4167F, -0.03F, 0.0F)
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private final void handleWeaponShell() {
      if (MinecraftUtil.getLocalPlayer() != null) {
         float times = RangesKt.coerceAtMost(this.getDelta(), 0.8F);
         if (shellIndex >= 5) {
            shellIndex = 0;
            shellIndexTime[0] = 0.001;
         }

         for (int i = 0; i < 5; i++) {
            if (shellIndexTime[i] > 0.0) {
               shellIndexTime[i] = RangesKt.coerceAtMost(shellIndexTime[i] + 8 * times, 50.0);
            }

            if (shellIndexTime[i] == 50.0) {
               shellIndexTime[i] = 0.0;
            }
         }
      }
   }

   private final void handleGunRecoil() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         ItemStack stack = player.getMainHandItem();
         Item _heldItemRecoil = stack.getItem();
         GunItem var22 = _heldItemRecoil instanceof GunItem ? (GunItem)_heldItemRecoil : null;
         if ((_heldItemRecoil instanceof GunItem ? (GunItem)_heldItemRecoil : null) != null) {
            GunItem item = var22;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.from(stack);
            float times = RangesKt.coerceAtMost(this.getDelta(), 1.6F);
            int barrelType = data.attachment.get(AttachmentType.BARREL);
            int gripType = data.attachment.get(AttachmentType.GRIP);

            double recoil = switch (barrelType) {
               case 1 -> 1.5;
               case 2 -> 2.2;
               default -> 2.4;
            };

            double gripRecoilX = switch (gripType) {
               case 1 -> 1.25;
               case 2 -> 0.25;
               default -> 1.5;
            };

            double gripRecoilY = switch (gripType) {
               case 1 -> 0.7;
               case 2 -> 1.75;
               default -> 2.0;
            };
            double customWeight = data.get(GunProp.WEIGHT).doubleValue();
            double gunRecoilX = data.get(GunProp.RECOIL_X).doubleValue();
            recoilHorizon = Mth.lerp(0.2 * times, recoilHorizon, 0.0) + recoilY;
            recoilY = 0.0;
            float pose = player.isShiftKeyDown() && player.getBbHeight() >= 1.0F && !isProne((Player)player)
               ? 0.7F
               : (isProne((Player)player) ? (data.attachment.get(AttachmentType.GRIP) != 3 && !item.hasBipod(data) ? 0.5F : 0.1F) : 1.0F);
            float newYaw = player.getYRot()
               - (float)(0.6 * recoilHorizon * pose * times * (0.5 + fireSpread) * recoil * (4 / (customWeight + 4)) * gripRecoilX);
            player.setYRot(newYaw);
            player.yRotO = player.getYRot();
            if (firePosTimer > 0.0) {
               float rotateX = (float)(
                     70 * pose * gunRecoilX * Math.sin(firePosTimer * Math.PI * 2) * (2.2 - firePosTimer) * recoil * (4 / (customWeight + 4)) * gripRecoilY
                        + 2 * recoilForce * recoilForce * gunRecoilX * pose * recoil * (4 / (customWeight + 4))
                  )
                  * times;
               if (rotateX < 0.0F) {
                  rotateX *= 1.8F;
               }

               player.setXRot(player.getXRot() - rotateX);
               player.xRotO = player.getXRot();
            }
         }
      }
   }

   private final void handleShockCamera(ComputeCameraAngles event, LivingEntity entity) {
      Player var10000 = entity instanceof Player ? (Player)entity : null;
      if ((entity instanceof Player ? (Player)entity : null) != null) {
         Player player = var10000;
         if (!player.isSpectator()) {
            if (!VehicleScreenEffects.shields((Entity)player)) {
               if (entity.hasEffect((MobEffect)ModMobEffects.SHOCK.get()) && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
                  float shakeStrength = ((Number)DisplayConfig.SHOCK_SCREEN_SHAKE.get()).intValue() / 100.0F;
                  if (shakeStrength <= 0.0F) {
                     return;
                  }

                  event.setYaw(
                     MinecraftUtil.getMc().gameRenderer.getMainCamera().getYRot() + (float)Mth.nextDouble(RandomSource.create(), -3.0, 3.0) * shakeStrength
                  );
                  event.setPitch(
                     MinecraftUtil.getMc().gameRenderer.getMainCamera().getXRot() + (float)Mth.nextDouble(RandomSource.create(), -3.0, 3.0) * shakeStrength
                  );
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void handleReloadShake(double boneRotX, double boneRotY, double boneRotZ) {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (!player.isSpectator()) {
            float shakeStrength = ((Number)DisplayConfig.WEAPON_SCREEN_SHAKE.get()).intValue() / 100.0F;
            if (!(shakeStrength <= 0.0F)) {
               cameraRot[0] = -boneRotX * shakeStrength;
               cameraRot[1] = -boneRotY * shakeStrength;
               cameraRot[2] = -boneRotZ * shakeStrength;
            }
         }
      }
   }

   private final void handlePlayerCamera(ComputeCameraAngles event) {
      float yaw = event.getYaw();
      float pitch = event.getPitch();
      float roll = event.getRoll();
      float times = RangesKt.coerceAtMost(this.getDelta(), 0.8F);
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (GLFW.glfwGetKey(MinecraftUtil.getMc().getWindow().getWindow(), 262) == 1) {
         cameraLocation = RangesKt.coerceIn(cameraLocation - 0.05 * this.getDelta(), -0.6, 0.6);
      }

      if (GLFW.glfwGetKey(MinecraftUtil.getMc().getWindow().getWindow(), 263) == 1) {
         cameraLocation = RangesKt.coerceIn(cameraLocation + 0.05 * this.getDelta(), -0.6, 0.6);
      }

      if (player != null) {
         Entity lookingEntity = SeekTool.seekEntity((Entity)player, 520.0, 5.0);
         double range = lookingEntity != null
            ? RangesKt.coerceAtLeast(player.distanceTo(lookingEntity), 0.01F)
            : RangesKt.coerceAtLeast(
               player.position()
                  .distanceTo(
                     Vec3.atLowerCornerOf(
                        (Vec3i)player.level()
                           .clip(
                              new ClipContext(
                                 player.getEyePosition(),
                                 player.getEyePosition().add(player.getLookAngle().scale(520.0)),
                                 Block.OUTLINE,
                                 Fluid.NONE,
                                 (Entity)player
                              )
                           )
                           .getBlockPos()
                     )
                  ),
               0.01
            );
         lookDistance = Mth.lerp(0.2 * times, lookDistance, range);
         lookDistance = Mth.lerp(0.2 * times, lookDistance, range);
         double angle = lookDistance != 0.0 && cameraLocation != 0.0
            ? Math.atan(Math.abs(cameraLocation) / (lookDistance + 2.9)) * (180.0F / (float)Math.PI)
            : 0.0;
         int r = 1;
         if (MinecraftUtil.getMc().options.getCameraType() != CameraType.FIRST_PERSON) {
            r = 0;
         }

         event.setPitch((float)(pitch + cameraRot[0] + (DisplayConfig.CAMERA_ROTATE.get() ? 0.2 : 0.0) * turnRot[0] * r + 3 * velocityY));
         if (MinecraftUtil.getMc().options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            event.setYaw((float)(yaw + cameraRot[1] + (DisplayConfig.CAMERA_ROTATE.get() ? 0.8 : 0.0) * turnRot[1] * r - angle * zoomPos));
         } else {
            event.setYaw((float)(yaw + cameraRot[1] + (DisplayConfig.CAMERA_ROTATE.get() ? 0.8 : 0.0) * turnRot[1] * r));
         }

         cameraRoll = (float)(roll + cameraRot[2] + (DisplayConfig.CAMERA_ROTATE.get() ? 0.35 : 0.0) * turnRot[2] * r);
      }
   }

   private final void handleBowPullAnimation(LivingEntity entity, ItemStack stack) {
      float times = 4 * RangesKt.coerceAtMost(this.getDelta(), 0.8F);
      GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
      if (holdingFireKey && data.hasEnoughAmmoToShoot((Entity)entity) && !bowPull && stack.is((Item)ModItems.BOCEK.get())) {
         entity.playSound((SoundEvent)ModSounds.BOCEK_PULL_1P.get(), 1.0F, 1.0F);
         bowPull = true;
      }

      if (bowPull) {
         bowPullTimer = RangesKt.coerceAtMost(bowPullTimer + 0.024 * times, 1.4);
         bowPower = RangesKt.coerceAtMost(bowPower + 0.018 * times, 1.0);
      } else {
         bowPullTimer = RangesKt.coerceAtLeast(bowPullTimer - 0.021 * times, 0.0);
         bowPower = RangesKt.coerceAtLeast(bowPower - 0.04 * times, 0.0);
      }

      bowPullPos = 0.5 * Math.cos(Math.PI * Math.pow(Math.pow(RangesKt.coerceIn(bowPullTimer, 0.0, 1.0), 2) - 1, 2)) + 0.5;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_captureFov_9(@NotNull ComputeFov event) {
      INSTANCE.captureFov(event);
   }

   public final void captureFov(@NotNull ComputeFov event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.usedConfiguredFov()) {
         fov = event.getFOV();
      }
   }

   @SubscribeEvent
   public static void __sub_onFovUpdate_10(@NotNull ComputeFov event) {
      INSTANCE.onFovUpdate(event);
   }

   public final void onFovUpdate(@NotNull ComputeFov event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 == null) {
         ClientEventHandler $this$onFovUpdate_u24lambda_u2411 = this;
         int $i$a$_run_ClientEventHandler$onFovUpdate$player$1 = 0;
         vehicleZoomSmoother.reset();
      } else {
         LocalPlayer player = var10000;
         if (MinecraftUtil.getMc().screen instanceof AircraftLoadoutScreen) {
            vehicleZoomSmoother.reset();
            event.setFOV(((Number)MinecraftUtil.getMc().options.fov().get()).intValue());
            currentFov = event.getFOV();
         } else {
            float times = RangesKt.coerceAtMost(this.getDelta(), 1.6F);
            long nowNanos = System.nanoTime();
            boolean advanceZoom = event.usedConfiguredFov();
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof VehicleEntity) {
               int seatIndex = ((VehicleEntity)vehicle).getSeatIndex((Entity)player);
               Double factor = AircraftArmamentClient.podMagnification((VehicleEntity)vehicle);
               if (factor != null) {
                  double targetPodZoom = factor.doubleValue();
                  int $i$a$_let_ClientEventHandler$onFovUpdate$1 = 0;
                  double smoothedPodZoom = vehicleZoomSmoother.sample(
                     ((VehicleEntity)vehicle).getId(), seatIndex, VehicleZoomSmoother.Mode.POD, targetPodZoom, nowNanos, advanceZoom
                  );
                  event.setFOV(VehicleZoomSmoother.Companion.applyPodFov(event.getFOV(), smoothedPodZoom));
                  currentFov = event.getFOV();
                  return;
               }

               if (((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
                  double var32;
                  if (zoomVehicle) {
                     VehicleOpticalZoomView heldOpticalZoom = VehicleOpticalZoomController.activeView((Player)player);
                     var32 = heldOpticalZoom != null ? heldOpticalZoom.getMagnification() : ((VehicleEntity)vehicle).getDefaultZoom((Entity)player);
                  } else {
                     var32 = 1.0;
                  }

                  double targetZoom = var32;
                  double smoothedZoom = vehicleZoomSmoother.sample(
                     ((VehicleEntity)vehicle).getId(), seatIndex, VehicleZoomSmoother.Mode.OPTICAL, targetZoom, nowNanos, advanceZoom
                  );
                  if (smoothedZoom > 1.0 || zoomVehicle) {
                     event.setFOV(VehicleZoomSmoother.Companion.applyOpticalFov(event.getFOV(), smoothedZoom));
                     currentFov = event.getFOV();
                     return;
                  }
               } else {
                  vehicleZoomSmoother.reset();
               }
            } else {
               vehicleZoomSmoother.reset();
            }

            ItemStack stack = player.getMainHandItem();
            double factorx = player.isUsingItem()
                  && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())
                  && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON
               ? 4.0 + artilleryIndicatorCustomZoom
               : 1.0;
            artilleryIndicatorZoom = Mth.lerp(0.3 * times, artilleryIndicatorZoom, factorx);
            event.setFOV(event.getFOV() / artilleryIndicatorZoom);
            if (stack.getItem() instanceof GunItem) {
               if (!event.usedConfiguredFov()) {
                  lastX = player.getXRot();
                  lastY = player.getYRot();
                  return;
               }

               double p = stack.is((Item)ModItems.BOCEK.get()) ? bowPullPos * zoomTime : zoomPos;
               GunData.Companion var33 = GunData.Companion;
               Intrinsics.checkNotNull(stack);
               GunData data = GunData.Companion.from$default(var33, stack, null, 2, null);
               customZoom = Mth.lerp(0.6 * times, customZoom, data.zoom() + (breath ? 0.75 : 0.0));
               if (MinecraftUtil.getMc().options.getCameraType().isFirstPerson()) {
                  event.setFOV(event.getFOV() / (1 + p * (customZoom - 1)));
               } else if (MinecraftUtil.getMc().options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                  event.setFOV(event.getFOV() / (1 + p * 0.01));
               }

               currentFov = event.getFOV();
               if (!zoom || MinecraftUtil.getNotInGame() || !(drawTime < 0.01) || isEditing) {
                  lockedEntity = null;
               } else if (player.isShiftKeyDown()) {
                  lockedEntity = null;
               } else {
                  short intelligentChipLevel = data.perk.getLevel(ModPerks.INTELLIGENT_CHIP);
                  double seekRange = 32.0 + 8.0 * (intelligentChipLevel - 1);
                  if (intelligentChipLevel > 0) {
                     label148: {
                        Entity var37 = null;
                        if (lockedEntity != null) {
                           Entity var34 = lockedEntity;
                           Intrinsics.checkNotNull(lockedEntity);
                           if (var34.isAlive()) {
                              break label148;
                           }
                        }

                        label102: {
                           Perks var35 = data.perk;
                           Object var10001 = ModPerks.PHASE_PENETRATING_BULLET.get();
                           Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                           if (!var35.has((Perk)var10001)) {
                              Perks var36 = data.perk;
                              var10001 = ModPerks.BEAST_BULLET.get();
                              Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                              if (!var36.has((Perk)var10001)) {
                                 var37 = SeekTool.seekLivingEntity((Entity)player, seekRange, 16 / customZoom);
                                 break label102;
                              }
                           }

                           var37 = SeekTool.seekEntityThroughWall((Entity)player, seekRange, 16 / customZoom);
                        }

                        lockedEntity = var37;
                     }

                     if (lockedEntity != null) {
                        Entity var38 = lockedEntity;
                        Intrinsics.checkNotNull(lockedEntity);
                        if (var38.isAlive()) {
                           Entity var39 = lockedEntity;
                           Intrinsics.checkNotNull(lockedEntity);
                           Vec3 targetVec = var39.getEyePosition((float)event.getPartialTick());
                           Vec3 playerVec = player.getEyePosition((float)event.getPartialTick());
                           boolean hasGravity = data.perk.getLevel(ModPerks.MICRO_MISSILE) <= 0;
                           double velocity = stack.is((Item)ModItems.BOCEK.get()) ? zoomTime * 24 : data.get(GunProp.VELOCITY).doubleValue();
                           Intrinsics.checkNotNull(playerVec);
                           Intrinsics.checkNotNull(targetVec);
                           Entity var10002 = lockedEntity;
                           Intrinsics.checkNotNull(lockedEntity);
                           Vec3 var42 = var10002.getDeltaMovement().scale(0.5);
                           Intrinsics.checkNotNullExpressionValue(var42, "scale(...)");
                           Vec3 toVec = RangeTool.calculateFiringSolution(
                              playerVec, targetVec, var42, velocity, hasGravity ? data.get(GunProp.GRAVITY).doubleValue() : 0.0
                           );
                           this.look((Player)player, toVec);
                           Entity var41 = lockedEntity;
                           Intrinsics.checkNotNull(lockedEntity);
                           if (player.distanceTo(var41) > seekRange) {
                              lockedEntity = null;
                           }
                        }
                     }
                  }
               }

               lastX = player.getXRot();
               lastY = player.getYRot();
            }

            if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
               droneFovLerp = Mth.lerp(0.1 * this.getDelta(), droneFovLerp, droneFov);
               event.setFOV(event.getFOV() / droneFovLerp);
               currentFov = event.getFOV();
            }
         }
      }
   }

   public final void look(@NotNull Player player, @NotNull Vec3 target) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(target, "target");
      double d0 = target.x;
      double d1 = target.y;
      double d2 = target.z;
      double d3 = Math.sqrt(d0 * d0 + d2 * d2);
      float fromX = lastX;
      float fromY = Mth.wrapDegrees(lastY);
      float toX = (float)Mth.wrapDegrees(-(Mth.atan2(d1, d3) * 180.0F / (float)Math.PI));
      float toY = (float)Mth.wrapDegrees(Mth.atan2(d2, d0) * 180.0F / (float)Math.PI - 90.0F);
      float diffY = Mth.wrapDegrees(toY - fromY);
      float finalY = Mth.wrapDegrees(fromY + diffY * 0.2F);
      player.setXRot(Mth.wrapDegrees(Mth.lerp(0.2F, fromX, toX)));
      player.setYRot(Mth.wrapDegrees(finalY));
   }

   @SubscribeEvent
   public static void __sub_setPlayerInvisible_11(@NotNull Pre event) {
      INSTANCE.setPlayerInvisible(event);
   }

   public final void setPlayerInvisible(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player otherPlayer = event.getEntity();
      Entity vehicle = otherPlayer.getVehicle();
      boolean diagnosticPilot = vehicle instanceof VehicleEntity
         && ((VehicleEntity)vehicle).isFixedWingFlightVehicle()
         && !MinecraftUtil.getMc().options.getCameraType().isFirstPerson()
         && DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.showAircraftPilot");
      if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).hidePassenger((Entity)otherPlayer) && !diagnosticPilot) {
         event.setCanceled(true);
      }

      if (PilotNoseCamera.hidesAirframe((Entity)otherPlayer)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void __sub_handleRenderCrossHair_12(@NotNull net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
      INSTANCE.handleRenderCrossHair(event);
   }

   public final void handleRenderCrossHair(@NotNull net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getOverlay(), VanillaGuiOverlay.CROSSHAIR.type())) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (MinecraftUtil.getMc().options.getCameraType().isFirstPerson()) {
               if (player.isUsingItem() && player.getUseItem().is((Item)ModItems.ARTILLERY_INDICATOR.get())) {
                  event.setCanceled(true);
               }

               ItemStack stack = player.getMainHandItem();
               if (stack.getItem() instanceof GunItem) {
                  event.setCanceled(true);
               }

               Entity vehicle = player.getVehicle();
               if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).hasWeapon(((VehicleEntity)vehicle).getSeatIndex((Entity)player))) {
                  event.setCanceled(true);
               }

               if (stack.is((Item)ModItems.MONITOR.get()) && stack.getOrCreateTag().getBoolean("Using") && stack.getOrCreateTag().getBoolean("Linked")) {
                  event.setCanceled(true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_handleAvoidRenderingHotbar_13(@NotNull net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
      INSTANCE.handleAvoidRenderingHotbar(event);
   }

   public final void handleAvoidRenderingHotbar(@NotNull net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getOverlay(), VanillaGuiOverlay.HOTBAR.type())) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            Entity vehicle = player.getVehicle();
            if (vehicle instanceof VehicleEntity && ((VehicleEntity)vehicle).banHand((LivingEntity)player)) {
               event.setCanceled(true);
            }
         }
      }
   }

   public final void resetGunStatus() {
      drawTime = 1.0;

      for (int i = 0; i < 5; i++) {
         shellIndexTime[i] = 0.0;
      }

      clientTimer.stop();
      zoom = false;
      holdingFireKeyTicks = 0;
      holdingFireKeyTicks0 = 0.0F;
      ClickEventHandler.switchZoom = false;
      burstFireAmount = 0;
      bowPullTimer = 0.0;
      bowPower = 0.0;
      noSprintTicks = 10.0F;
      seekingTime = 0;
      lockOn = false;
      lockingEntity = null;
      seekingEntity = null;
      lockingPos = null;
      isEditing = false;
      zoomTime = 0.0;
   }

   public final void resetLungeMineStatus() {
      lungeDraw = 30;
      lungeSprint = 0;
      lungeAttack = 0;
      usingLunge = false;
   }

   private final void handleWeaponDraw(LivingEntity entity) {
      float times = this.getDelta();
      ItemStack stack = entity.getMainHandItem();
      GunData.Companion var10000 = GunData.Companion;
      Intrinsics.checkNotNull(stack);
      GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
      double weight = data.get(GunProp.WEIGHT).doubleValue();
      double speed = 20 / (weight + 5);
      drawTime = RangesKt.coerceAtLeast(drawTime - RangesKt.coerceAtLeast(0.2 * speed * times * drawTime, 8.0E-4), 0.0);
   }

   @JvmStatic
   public static final void handleShells(float x, float y, @NotNull CoreGeoBone... shells) {
      Intrinsics.checkNotNullParameter(shells, "shells");
      int i = 0;

      for (int var4 = shells.length; i < var4 && i < 5; i++) {
         shells[i].setPosX((float)(-x * shellIndexTime[i] * ((150 - shellIndexTime[i]) / 150)));
         shells[i].setPosY((float)(y * randomShell[0] * shellIndexTime[i] - 0.025 * Math.pow(shellIndexTime[i], 2)));
         shells[i].setRotX((float)(randomShell[1] * shellIndexTime[i]));
         shells[i].setRotY((float)(randomShell[2] * shellIndexTime[i]));
      }
   }

   public final void aimAtVillager(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (aimVillagerCountdown <= 0) {
         if (zoom) {
            Entity var4 = TraceTool.findLookingEntity((Entity)player, 10.0);
            AbstractVillager var10000 = var4 instanceof AbstractVillager ? (AbstractVillager)var4 : null;
            if ((var4 instanceof AbstractVillager ? (AbstractVillager)var4 : null) == null) {
               return;
            }

            AbstractVillager entity = var10000;

            for (Entity e : SeekTool.seekLivingEntities((Entity)entity, 16.0, 120.0)) {
               if (Intrinsics.areEqual(e, player)) {
                  MinecraftUtil.sendPacketToServer(new AimVillagerMessage(entity.getId()));
                  aimVillagerCountdown = 80;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean canOpenEditScreen(@NotNull ItemStack stack, @Nullable InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return burstFireAmount == 0 && stack.getItem() instanceof GunItem && hand == InteractionHand.MAIN_HAND;
   }

   @JvmStatic
   public static final void onOpenEditScreen() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         isEditing = true;
         holdingFireKey = false;
         player.playSound((SoundEvent)ModSounds.EDIT_MODE.get(), 1.0F, 1.0F);
      }
   }

   @JvmStatic
   public static final void onCloseEditScreen() {
      isEditing = false;
   }

   @JvmStatic
   public static final void editModelShake() {
      velocityY = 0.2;
   }

   @JvmStatic
   public static final void stopSoundEvent(@NotNull ResourceLocation location, @NotNull SoundSource source) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(source, "source");
      MinecraftUtil.getMc().getSoundManager().stop(location, source);
   }

   @JvmStatic
   public static final void stopVehicleSeekSound(@Nullable Player player) {
      if (player != null) {
         Entity vehicle = player.getVehicle();
         if (vehicle instanceof VehicleEntity) {
            GunData var10000 = ((VehicleEntity)vehicle).getGunData((Entity)player);
            if (var10000 == null) {
               return;
            }

            GunData gunData = var10000;
            ResourceLocation location = gunData.get(GunProp.SOUND_INFO).getLocking().getLocation();
            Intrinsics.checkNotNull(location);
            stopSoundEvent(location, SoundSource.PLAYERS);
         }
      }
   }

   @JvmStatic
   public static final void stopWeaponSeekSound(@Nullable Player player) {
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.getItem() instanceof GunItem) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData gunData = GunData.Companion.from$default(var10000, stack, null, 2, null);
            ResourceLocation location = gunData.get(GunProp.SOUND_INFO).getLocking().getLocation();
            Intrinsics.checkNotNull(location);
            stopSoundEvent(location, SoundSource.PLAYERS);
         }
      }
   }

   @JvmStatic
   public static final void stopVehicleReloadSound(@Nullable Player player) {
      Entity var2 = player != null ? player.getVehicle() : null;
      VehicleEntity var10000 = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
      if ((var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null) != null) {
         VehicleEntity vehicle = var10000;
         VehicleReloadSounds var3 = VehicleReloadSounds.INSTANCE;
         UUID var10001 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         var3.detachListener(var10001);
      }
   }

   @SubscribeEvent
   public static void __sub_onRenderNameTag_14(@NotNull RenderNameTagEvent event) {
      INSTANCE.onRenderNameTag(event);
   }

   public final void onRenderNameTag(@NotNull RenderNameTagEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var4 = event.getEntity();
      Player var10000 = var4 instanceof Player ? (Player)var4 : null;
      if ((var4 instanceof Player ? (Player)var4 : null) != null) {
         Player entity = var10000;
         LocalPlayer var5 = MinecraftUtil.getLocalPlayer();
         if (var5 != null) {
            LocalPlayer self = var5;
            if (!Intrinsics.areEqual(self, entity)) {
               if (self.getVehicle() instanceof VehicleEntity) {
                  if (self.isPassengerOfSameVehicle((Entity)entity)) {
                     event.setResult(Result.DENY);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_onPlayerLoggedIn_15(@NotNull PlayerLoggedInEvent event) {
      INSTANCE.onPlayerLoggedIn(event);
   }

   public final void onPlayerLoggedIn(@NotNull PlayerLoggedInEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if ((Boolean)DisplayConfig.ENABLE_VERSION_CHECK_WARNING.get()) {
         Player var10000 = event.getEntity();
         if (var10000 != null) {
            Player player = var10000;
            if (ModVersionEventHandler.currentVersion != null && ModVersionEventHandler.previousVersion != null) {
               Object[] var3 = new Object[]{
                  Component.literal(ModVersionEventHandler.previousVersion + "").withStyle(ChatFormatting.YELLOW),
                  Component.literal(ModVersionEventHandler.currentVersion + "").withStyle(ChatFormatting.YELLOW)
               };
               player.displayClientMessage(
                  (Component)Component.translatable("tips.superbwarfare.vehicle_reset_kit_1", var3).withStyle(ChatFormatting.RED), false
               );
               var3 = new Object[]{
                  Component.literal("[")
                     .append(((Item)ModItems.VEHICLE_RESET_KIT.get()).getDefaultInstance().getHoverName())
                     .append("]")
                     .withStyle(ChatFormatting.GREEN)
               };
               player.displayClientMessage((Component)Component.translatable("tips.superbwarfare.vehicle_reset_kit_2", var3), false);
               player.displayClientMessage(
                  (Component)Component.translatable("tips.superbwarfare.vehicle_reset_kit_3")
                     .withStyle(ChatFormatting.AQUA)
                     .withStyle(ChatFormatting.UNDERLINE),
                  false
               );
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onClientLoggingOut_16(@NotNull LoggingOut event) {
      INSTANCE.onClientLoggingOut(event);
   }

   public final void onClientLoggingOut(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ClientPacketBudget.INSTANCE.reset();
      ClickEventHandler.INSTANCE.clearPendingScroll();
      VehicleReloadSounds.INSTANCE.clear();
      VehicleHudScaleController.INSTANCE.reset();
      tdmSavedData = new TDMSavedData();
   }

   @SubscribeEvent
   public static void __sub_onClientLevelUnload_17(@NotNull Unload event) {
      INSTANCE.onClientLevelUnload(event);
   }

   public final void onClientLevelUnload(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel().isClientSide()) {
         VehicleReloadSounds.INSTANCE.clear();
      }

      VehicleHudScaleController.INSTANCE.reset();
   }

   @SubscribeEvent
   public static void __sub_onFogColor_18(@NotNull ComputeFogColor event) {
      INSTANCE.onFogColor(event);
   }

   public final void onFogColor(@NotNull ComputeFogColor event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (activeThermalImaging) {
         event.setRed(0.1F);
         event.setGreen(0.1F);
         event.setBlue(0.1F);
      }
   }

   private static final Boolean hasThermalImagingGoggles$lambda$0(ICuriosItemHandler it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.findFirstCurio((Item)ModItems.THERMAL_IMAGING_GOGGLES.get()).isPresent();
   }

   private static final Boolean hasThermalImagingGoggles$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Boolean playGunClientSounds$lambda$6(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEnergyStored() > 0;
   }

   private static final Boolean playGunClientSounds$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Boolean playGunClientSounds$lambda$8(IEnergyStorage it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEnergyStored() >= 3000;
   }

   private static final Boolean playGunClientSounds$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      return (Boolean)$tmp0.invoke(p0);
   }

   static {
      double[] var0 = new double[]{0.0, 0.0, 0.0};
      turnRot = var0;
      var0 = new double[]{0.0, 0.0, 0.0};
      cameraRot = var0;
      var0 = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
      shellIndexTime = var0;
      var0 = new double[]{0.0, 0.0, 0.0};
      randomShell = var0;
      var0 = new double[]{0.0, 0.0, 0.0};
      shakePos = var0;
      Vec3 var10000 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      bombHitPosO = var10000;
      var10000 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      bombHitPos = var10000;
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Ammo.values().length];

         try {
            var0[Ammo.SHOTGUN.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Ammo.SNIPER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Ammo.HEAVY.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
