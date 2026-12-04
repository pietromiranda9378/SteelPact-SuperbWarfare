package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.config.client.PlaneControlConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.Pair;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingDynamicCamera {
   @NotNull
   public static final FixedWingDynamicCamera INSTANCE = new FixedWingDynamicCamera();
   @Nullable
   private static VehicleEntity vehicle;
   @Nullable
   private static CameraType cameraType;
   @Nullable
   private static Object observedPlayer;
   @Nullable
   private static Object observedLevel;
   @NotNull
   private static final FixedWingCameraMotion motion = new FixedWingCameraMotion();
   @NotNull
   private static final FixedWingCameraReturnState returnState = new FixedWingCameraReturnState();
   private static long observedTick = Long.MIN_VALUE;

   private FixedWingDynamicCamera() {
   }

   @JvmStatic
   public static final double getStrength() {
      Object var10000 = PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return RangesKt.coerceIn(((Number)var10000).doubleValue(), 0.0, 1.0);
   }

   @JvmStatic
   public static final void setStrength(double value) {
      if (!Double.isInfinite(value) && !Double.isNaN(value)) {
         PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.set(RangesKt.coerceIn(value, 0.0, 1.0));
         PlaneControlConfig.DYNAMIC_CAMERA_STRENGTH.save();
      }
   }

   private final boolean eligible(VehicleEntity candidate) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return false;
      } else {
         LocalPlayer player = mc.player;
         return player.isAlive()
            && !player.isSpectator()
            && player.getVehicle() == candidate
            && candidate.level() == player.level()
            && candidate.level() == mc.level
            && candidate.usesPilotIntentSteering()
            && candidate.getSeatIndex((Entity)player) == 0
            && !candidate.isRemoved()
            && !candidate.isWreck()
            && mc.screen == null
            && mc.isWindowActive()
            && mc.mouseHandler.isMouseGrabbed()
            && !VehicleFreeCameraController.hasPresentation((Player)player, candidate);
      }
   }

   public final void observe(@NotNull VehicleEntity candidate, long frame, long nanos, float partialTick, @Nullable FixedWingPilotIntent target, boolean manual) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      if (!this.eligible(candidate)) {
         this.reset();
      } else {
         Minecraft mc = Minecraft.getInstance();
         CameraType type = mc.options.getCameraType();
         if (vehicle != candidate || cameraType != type || observedPlayer != mc.player || observedLevel != candidate.level()) {
            this.reset();
            vehicle = candidate;
            cameraType = type;
            observedPlayer = mc.player;
            observedLevel = candidate.level();
         }

         observedTick = candidate.level().getGameTime();
         if (Float.isInfinite(partialTick) || Float.isNaN(partialTick)) {
            this.reset();
         } else if (returnState.isBodyCentered()) {
            returnState.observeBodyFrame(frame, nanos);
         } else {
            motion.advance(frame, nanos, target, candidate.getResolvedChassisYaw(partialTick), candidate.getPitch(partialTick), getStrength(), manual);
         }
      }
   }

   @NotNull
   public final Vec2 offset(@NotNull VehicleEntity candidate, float partialTick) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      Minecraft mc = Minecraft.getInstance();
      if (vehicle != candidate
         || cameraType != mc.options.getCameraType()
         || observedPlayer != mc.player
         || observedLevel != candidate.level()
         || !this.eligible(candidate)) {
         this.reset();
         Vec2 var9 = Vec2.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec2.ZERO, "ZERO");
         return var9;
      } else if (!Float.isInfinite(partialTick)
         && !Float.isNaN(partialTick)
         && getStrength() != 0.0
         && !returnState.isBodyCentered()
         && FixedWingDynamicCameraKt.isCameraObservationAvailable(observedTick, candidate.level().getGameTime())) {
         Pair var4 = motion.sample();
         double yaw = ((Number)var4.component1()).doubleValue();
         double pitch = ((Number)var4.component2()).doubleValue();
         return new Vec2((float)yaw, (float)pitch);
      } else {
         Vec2 var10000 = Vec2.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec2.ZERO, "ZERO");
         return var10000;
      }
   }

   public final void reset() {
      vehicle = null;
      cameraType = null;
      observedPlayer = null;
      observedLevel = null;
      motion.reset();
      observedTick = Long.MIN_VALUE;
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer var10000;
      if (mc.player != null) {
         LocalPlayer seat = mc.player;
         int $i$a$_takeIf_FixedWingDynamicCamera$reset$player$1 = 0;
         var10000 = seat.isAlive() && !seat.isSpectator() ? seat : null;
      } else {
         var10000 = null;
      }

      LocalPlayer player = var10000;
      Entity it = player != null ? player.getVehicle() : null;
      VehicleEntity var10 = it instanceof VehicleEntity ? (VehicleEntity)it : null;
      VehicleEntity var11;
      if ((it instanceof VehicleEntity ? (VehicleEntity)it : null) != null) {
         VehicleEntity var9 = var10;
         int $i$a$_takeUnless_FixedWingDynamicCamera$reset$mounted$1 = 0;
         var11 = !var9.isRemoved() && !var9.isWreck() ? var9 : null;
      } else {
         var11 = null;
      }

      VehicleEntity mounted = var11;
      int seat = player != null && mounted != null ? mounted.getSeatIndex((Entity)player) : -1;
      returnState.retainContext(player, mounted, mc.level, seat);
   }

   @JvmStatic
   public static final void onFreeCameraReleased(@NotNull VehicleEntity candidate) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      INSTANCE.reset();
      if (INSTANCE.eligible(candidate)) {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 != null) {
            LocalPlayer player = var10000;
            FixedWingCameraReturnState var2 = returnState;
            Level var10003 = candidate.level();
            Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
            var2.hold(player, candidate, var10003, candidate.getSeatIndex((Entity)player));
         }
      }
   }

   @JvmStatic
   public static final void rearmFromMouseGesture(@NotNull VehicleEntity candidate, long frame, long nanos) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      if (INSTANCE.eligible(candidate)) {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 != null) {
            LocalPlayer player = var10000;
            returnState.retainContext(player, candidate, candidate.level(), candidate.getSeatIndex((Entity)player));
            if (returnState.rearm(frame, nanos)) {
               motion.reset();
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final String getReturnPhase() {
      return returnState.getPhase();
   }

   @JvmStatic
   public static final long getSuppressedReturnGestures() {
      return returnState.getSuppressedGestures();
   }

   @JvmStatic
   public static final long getReturnRearms() {
      return returnState.getRearms();
   }
}
