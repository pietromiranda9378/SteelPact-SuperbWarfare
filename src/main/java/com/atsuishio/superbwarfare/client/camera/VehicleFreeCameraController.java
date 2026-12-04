package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3f;

public final class VehicleFreeCameraController {
   @NotNull
   public static final VehicleFreeCameraController INSTANCE = new VehicleFreeCameraController();
   @Nullable
   private static VehicleFreeCameraController.Session session;
   @Nullable
   private static VehicleFreeCameraController.Restoration restoration;
   private static boolean restorationObserved;
   private static boolean mouseResetPending;
   private static long releaseSequence;

   private VehicleFreeCameraController() {
   }

   @JvmStatic
   public static final void handleInput(@NotNull Key input, int action) {
      Intrinsics.checkNotNullParameter(input, "input");
      switch (action) {
         case 0:
            INSTANCE.release(input);
            break;
         case 1:
            INSTANCE.begin(input);
      }
   }

   private final void begin(Key input) {
      if (session == null && !AircraftTvClient.active() && ModKeyMappings.FREE_CAMERA.isActiveAndMatches(input)) {
         LocalPlayer var10000 = MinecraftUtil.getMc().player;
         if (var10000 != null) {
            LocalPlayer player = var10000;
            ClientLevel var12 = MinecraftUtil.getMc().level;
            if (var12 != null) {
               ClientLevel level = var12;
               Entity camera = player.getVehicle();
               VehicleEntity var13 = camera instanceof VehicleEntity ? (VehicleEntity)camera : null;
               if ((camera instanceof VehicleEntity ? (VehicleEntity)camera : null) != null) {
                  VehicleEntity vehicle = var13;
                  int seatIndex = vehicle.getSeatIndex((Entity)player);
                  if (!MinecraftUtil.getNotInGame() && !player.isSpectator() && player.isAlive() && !player.isRemoved()) {
                     if (seatIndex >= 0 && vehicle.allowFreeCam()) {
                        Camera camerax = MinecraftUtil.getMc().gameRenderer.getMainCamera();
                        float head = camerax.getYRot();
                        if (!Float.isInfinite(head) && !Float.isNaN(head)) {
                           head = camerax.getXRot();
                           if (!Float.isInfinite(head) && !Float.isNaN(head)) {
                              AircraftHeadLook.Angles var14;
                              if (VehicleFreeCameraControllerKt.aircraftBodyReturn(vehicle.getVehicleType())
                                 && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
                                 Vector3f look = camerax.getLookVector();
                                 var14 = AircraftHeadLook.INSTANCE
                                    .fromWorld(vehicle.getVehicleTransform(MinecraftUtil.getMc().getFrameTime()), new Vector3d(look.x(), look.y(), look.z()));
                                 if (var14 == null) {
                                    return;
                                 }
                              } else {
                                 var14 = null;
                              }

                              AircraftHeadLook.Angles headx = var14;
                              if (headx != null && PilotNoseCamera.inNoseView((Player)player, vehicle)) {
                                 headx.limitToNoseView();
                              }

                              restoration = null;
                              restorationObserved = false;
                              UUID var10002 = player.getUUID();
                              Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                              UUID var10005 = vehicle.getUUID();
                              Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
                              session = new VehicleFreeCameraController.Session(
                                 var10002,
                                 level,
                                 vehicle,
                                 var10005,
                                 seatIndex,
                                 input,
                                 camerax.getYRot(),
                                 camerax.getXRot(),
                                 ClientMouseHandler.freeCameraYaw,
                                 ClientMouseHandler.freeCameraPitch,
                                 camerax.getYRot(),
                                 camerax.getXRot(),
                                 headx,
                                 0,
                                 8192,
                                 null
                              );
                              this.resetMouseAtEdge();
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final void release(Key input) {
      if (session != null) {
         VehicleFreeCameraController.Session active = session;
         if (Intrinsics.areEqual(input, active.getPressedInput())) {
            this.finish(active, this.contextMatches(active, (Player)MinecraftUtil.getMc().player) && !MinecraftUtil.getNotInGame());
         }
      }
   }

   @JvmStatic
   public static final void clearForSensorView() {
      if (session != null) {
         VehicleFreeCameraController.Session it = session;
         int $i$a$-let-VehicleFreeCameraController$clearForSensorView$1 = 0;
         INSTANCE.finish(it, false);
      }

      restoration = null;
      restorationObserved = false;
   }

   @JvmStatic
   public static final void tick(@Nullable LocalPlayer player) {
      if (restorationObserved) {
         restoration = null;
         restorationObserved = false;
      } else {
         VehicleFreeCameraController.Restoration saved = restoration;
         if (saved != null) {
            Entity bindingMatches = player != null ? player.getVehicle() : null;
            VehicleEntity vehicle = bindingMatches instanceof VehicleEntity ? (VehicleEntity)bindingMatches : null;
            int var8 = saved.getClientTicks();
            saved.setClientTicks(var8 + 1);
            if (MinecraftUtil.getNotInGame() || !INSTANCE.restorationMatches(saved, (Player)player, vehicle) || saved.getClientTicks() > 4) {
               restoration = null;
            }
         }
      }

      if (session != null) {
         VehicleFreeCameraController.Session active = session;
         int var6 = active.getClientTicks();
         active.setClientTicks(var6 + 1);
         boolean contextMatches = INSTANCE.contextMatches(active, (Player)player);
         boolean bindingMatches = Intrinsics.areEqual(ModKeyMappings.FREE_CAMERA.getKey(), active.getPressedInput());
         boolean physicalHold = active.getClientTicks() <= 1 || ModKeyMappings.FREE_CAMERA.isDown();
         if (!contextMatches || !bindingMatches || !physicalHold || MinecraftUtil.getNotInGame()) {
            INSTANCE.finish(active, contextMatches && !MinecraftUtil.getNotInGame());
         }
      }
   }

   private final boolean contextMatches(VehicleFreeCameraController.Session active, Player player) {
      if (player != null && !player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         if (MinecraftUtil.getMc().level != active.getLevel() || player.level() != active.getLevel()) {
            return false;
         } else if (!Intrinsics.areEqual(player.getUUID(), active.getPlayerUuid())) {
            return false;
         } else {
            Entity var4 = player.getVehicle();
            VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
            if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) == null) {
               return false;
            } else {
               VehicleEntity vehicle = var10000;
               return vehicle == active.getVehicle() && Intrinsics.areEqual(vehicle.getUUID(), active.getVehicleUuid()) && vehicle.allowFreeCam()
                  ? vehicle.getSeatIndex((Entity)player) == active.getSeatIndex()
                  : false;
            }
         }
      } else {
         return false;
      }
   }

   private final boolean restorationMatches(VehicleFreeCameraController.Restoration saved, Player player, VehicleEntity vehicle) {
      if (player == null || vehicle == null || MinecraftUtil.getMc().level != saved.getLevel() || player.level() != saved.getLevel()) {
         return false;
      } else {
         return Intrinsics.areEqual(player.getUUID(), saved.getPlayerUuid())
               && vehicle == saved.getVehicle()
               && Intrinsics.areEqual(vehicle.getUUID(), saved.getVehicleUuid())
            ? player.getVehicle() == vehicle && vehicle.getSeatIndex((Entity)player) == saved.getSeatIndex()
            : false;
      }
   }

   private final void finish(VehicleFreeCameraController.Session active, boolean restoreEntryView) {
      if (session == active) {
         session = null;
         boolean bodyCamera = VehicleFreeCameraControllerKt.aircraftBodyReturn(active.getVehicle().getVehicleType());
         ClientMouseHandler.freeCameraYaw = bodyCamera ? 0.0 : active.getEntryOffsetYaw();
         ClientMouseHandler.freeCameraPitch = bodyCamera ? 0.0 : active.getEntryOffsetPitch();
         if (bodyCamera) {
            if (restoreEntryView) {
               FixedWingDynamicCamera.onFreeCameraReleased(active.getVehicle());
            } else {
               FixedWingDynamicCamera.INSTANCE.reset();
            }

            VehicleCameraResolver.updateFreeCameraSession(active.getPlayerUuid(), false);
         }

         restoration = restoreEntryView && !bodyCamera
            ? new VehicleFreeCameraController.Restoration(
               active.getPlayerUuid(),
               active.getLevel(),
               active.getVehicle(),
               active.getVehicleUuid(),
               active.getSeatIndex(),
               active.getEntryYaw(),
               active.getEntryPitch(),
               0,
               128,
               null
            )
            : null;
         restorationObserved = false;
         int var4 = releaseSequence++;
         this.resetMouseAtEdge();
      }
   }

   private final void resetMouseAtEdge() {
      ClientMouseHandler.resetFreeCameraSampling();
      mouseResetPending = true;
   }

   @JvmStatic
   public static final long getReleaseSequence() {
      return releaseSequence;
   }

   @JvmStatic
   public static final void applyMouseDelta(float yawDegrees, float pitchDegrees) {
      if (session != null) {
         VehicleFreeCameraController.Session active = session;
         float acceptedPitchDelta = 0.0F;
         AircraftHeadLook.Angles head = active.getHead();
         if (head != null) {
            acceptedPitchDelta = (float)head.turn(yawDegrees, pitchDegrees);
         } else {
            active.setYaw(Mth.wrapDegrees(active.getYaw() + yawDegrees));
            float acceptedPitch = active.getPitchBand().clamp(active.getPitch() + pitchDegrees);
            acceptedPitchDelta = acceptedPitch - active.getPitch();
            active.setPitch(acceptedPitch);
         }

         ClientMouseHandler.freeCameraYaw = Mth.wrapDegrees(ClientMouseHandler.freeCameraYaw - yawDegrees);
         ClientMouseHandler.freeCameraPitch = Mth.wrapDegrees(ClientMouseHandler.freeCameraPitch + acceptedPitchDelta);
      }
   }

   @JvmStatic
   public static final void followBody(@Nullable Player player, @Nullable VehicleEntity vehicle, float partialTicks) {
      if (session != null) {
         VehicleFreeCameraController.Session active = session;
         AircraftHeadLook.Angles var10000 = active.getHead();
         if (var10000 != null) {
            AircraftHeadLook.Angles head = var10000;
            if (player != null && vehicle != null && !Float.isInfinite(partialTicks) && !Float.isNaN(partialTicks) && INSTANCE.contextMatches(active, player)) {
               Vec2 var6 = head.world(vehicle.getVehicleTransform(partialTicks));
               if (var6 != null) {
                  Vec2 view = var6;
                  active.setYaw(view.x);
                  active.setPitch(view.y);
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean isActive() {
      return session != null;
   }

   @JvmStatic
   public static final boolean isActive(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (session == null) {
         return false;
      } else {
         VehicleFreeCameraController.Session active = session;
         return INSTANCE.contextMatches(active, player);
      }
   }

   @JvmStatic
   public static final boolean hasPresentation(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      VehicleFreeCameraController.Session active = session;
      if (active != null && player != null && vehicle != null && INSTANCE.contextMatches(active, player)) {
         return true;
      } else {
         boolean var10000;
         if (restoration != null) {
            VehicleFreeCameraController.Restoration it = restoration;
            int $i$a$-let-VehicleFreeCameraController$hasPresentation$1 = 0;
            var10000 = INSTANCE.restorationMatches(it, player, vehicle);
         } else {
            var10000 = false;
         }

         return var10000;
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec2 rotationOverride(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      VehicleFreeCameraController.Session active = session;
      if (active != null && player != null && vehicle != null && INSTANCE.contextMatches(active, player)) {
         return new Vec2(active.getYaw(), active.getPitch());
      } else if (restoration == null) {
         return null;
      } else {
         VehicleFreeCameraController.Restoration saved = restoration;
         if (!INSTANCE.restorationMatches(saved, player, vehicle)) {
            return null;
         } else {
            restorationObserved = true;
            return new Vec2(saved.getYaw(), saved.getPitch());
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec2 heldRotation(@Nullable Player player, @Nullable VehicleEntity vehicle) {
      VehicleFreeCameraController.Session active = session;
      if (active != null && player != null && vehicle != null && INSTANCE.contextMatches(active, player)) {
         return new Vec2(active.getYaw(), active.getPitch());
      } else if (restoration == null) {
         return null;
      } else {
         VehicleFreeCameraController.Restoration saved = restoration;
         return INSTANCE.restorationMatches(saved, player, vehicle) ? new Vec2(saved.getYaw(), saved.getPitch()) : null;
      }
   }

   @JvmStatic
   public static final boolean consumeMouseReset() {
      boolean pending = mouseResetPending;
      mouseResetPending = false;
      return pending;
   }

      private static final class Restoration {
      @NotNull
      private final UUID playerUuid;
      @NotNull
      private final Object level;
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;
      private final float yaw;
      private final float pitch;
      private int clientTicks;

      public Restoration(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         float yaw,
         float pitch,
         int clientTicks
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         super();
         this.playerUuid = playerUuid;
         this.level = level;
         this.vehicle = vehicle;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.yaw = yaw;
         this.pitch = pitch;
         this.clientTicks = clientTicks;
      }

      // $VF: synthetic method
      public Restoration(
         UUID var1, Object var2, VehicleEntity var3, UUID var4, int var5, float var6, float var7, int var8, int var9, DefaultConstructorMarker var10
      ) {
         if ((var9 & 128) != 0) {
            var8 = 0;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8);
      }

      @NotNull
      public final UUID getPlayerUuid() {
         return this.playerUuid;
      }

      @NotNull
      public final Object getLevel() {
         return this.level;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final int getClientTicks() {
         return this.clientTicks;
      }

      public final void setClientTicks(int var1) {
         this.clientTicks = <set-?>;
      }

      @NotNull
      public final UUID component1() {
         return this.playerUuid;
      }

      @NotNull
      public final Object component2() {
         return this.level;
      }

      @NotNull
      public final VehicleEntity component3() {
         return this.vehicle;
      }

      @NotNull
      public final UUID component4() {
         return this.vehicleUuid;
      }

      public final int component5() {
         return this.seatIndex;
      }

      public final float component6() {
         return this.yaw;
      }

      public final float component7() {
         return this.pitch;
      }

      public final int component8() {
         return this.clientTicks;
      }

      @NotNull
      public final VehicleFreeCameraController.Restoration copy(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         float yaw,
         float pitch,
         int clientTicks
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         return new VehicleFreeCameraController.Restoration(playerUuid, level, vehicle, vehicleUuid, seatIndex, yaw, pitch, clientTicks);
      }

      // $VF: synthetic method
      public static VehicleFreeCameraController.Restoration copy$default(
         VehicleFreeCameraController.Restoration var0,
         UUID var1,
         Object var2,
         VehicleEntity var3,
         UUID var4,
         int var5,
         float var6,
         float var7,
         int var8,
         int var9,
         Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.playerUuid;
         }

         if ((var9 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var9 & 4) != 0) {
            var3 = var0.vehicle;
         }

         if ((var9 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var9 & 16) != 0) {
            var5 = var0.seatIndex;
         }

         if ((var9 & 32) != 0) {
            var6 = var0.yaw;
         }

         if ((var9 & 64) != 0) {
            var7 = var0.pitch;
         }

         if ((var9 & 128) != 0) {
            var8 = var0.clientTicks;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "Restoration(playerUuid="
            + this.playerUuid
            + ", level="
            + this.level
            + ", vehicle="
            + this.vehicle
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", yaw="
            + this.yaw
            + ", pitch="
            + this.pitch
            + ", clientTicks="
            + this.clientTicks
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.playerUuid.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.vehicle.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Float.hashCode(this.yaw);
         result = result * 31 + Float.hashCode(this.pitch);
         return result * 31 + Integer.hashCode(this.clientTicks);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleFreeCameraController.Restoration var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (Float.compare(this.yaw, var2.yaw) != 0) {
            return false;
         } else {
            return Float.compare(this.pitch, var2.pitch) != 0 ? false : this.clientTicks == var2.clientTicks;
         }
      }
   }

      private static final class Session {
      @NotNull
      private final UUID playerUuid;
      @NotNull
      private final Object level;
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;
      @NotNull
      private final Key pressedInput;
      private final float entryYaw;
      private final float entryPitch;
      private final double entryOffsetYaw;
      private final double entryOffsetPitch;
      private float yaw;
      private float pitch;
      @Nullable
      private final AircraftHeadLook.Angles head;
      private int clientTicks;
      @NotNull
      private final VehicleFreeCameraPitchBand pitchBand;

      public Session(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         @NotNull Key pressedInput,
         float entryYaw,
         float entryPitch,
         double entryOffsetYaw,
         double entryOffsetPitch,
         float yaw,
         float pitch,
         @Nullable AircraftHeadLook.Angles head,
         int clientTicks
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(pressedInput, "pressedInput");
         super();
         this.playerUuid = playerUuid;
         this.level = level;
         this.vehicle = vehicle;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.pressedInput = pressedInput;
         this.entryYaw = entryYaw;
         this.entryPitch = entryPitch;
         this.entryOffsetYaw = entryOffsetYaw;
         this.entryOffsetPitch = entryOffsetPitch;
         this.yaw = yaw;
         this.pitch = pitch;
         this.head = head;
         this.clientTicks = clientTicks;
         this.pitchBand = new VehicleFreeCameraPitchBand(this.entryPitch);
      }

      // $VF: synthetic method
      public Session(
         UUID var1,
         Object var2,
         VehicleEntity var3,
         UUID var4,
         int var5,
         Key var6,
         float var7,
         float var8,
         double var9,
         double var11,
         float var13,
         float var14,
         AircraftHeadLook.Angles var15,
         int var16,
         int var17,
         DefaultConstructorMarker var18
      ) {
         if ((var17 & 8192) != 0) {
            var16 = 0;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var11, var13, var14, var15, var16);
      }

      @NotNull
      public final UUID getPlayerUuid() {
         return this.playerUuid;
      }

      @NotNull
      public final Object getLevel() {
         return this.level;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      @NotNull
      public final Key getPressedInput() {
         return this.pressedInput;
      }

      public final float getEntryYaw() {
         return this.entryYaw;
      }

      public final float getEntryPitch() {
         return this.entryPitch;
      }

      public final double getEntryOffsetYaw() {
         return this.entryOffsetYaw;
      }

      public final double getEntryOffsetPitch() {
         return this.entryOffsetPitch;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final void setYaw(float var1) {
         this.yaw = <set-?>;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final void setPitch(float var1) {
         this.pitch = <set-?>;
      }

      @Nullable
      public final AircraftHeadLook.Angles getHead() {
         return this.head;
      }

      public final int getClientTicks() {
         return this.clientTicks;
      }

      public final void setClientTicks(int var1) {
         this.clientTicks = <set-?>;
      }

      @NotNull
      public final VehicleFreeCameraPitchBand getPitchBand() {
         return this.pitchBand;
      }

      @NotNull
      public final UUID component1() {
         return this.playerUuid;
      }

      @NotNull
      public final Object component2() {
         return this.level;
      }

      @NotNull
      public final VehicleEntity component3() {
         return this.vehicle;
      }

      @NotNull
      public final UUID component4() {
         return this.vehicleUuid;
      }

      public final int component5() {
         return this.seatIndex;
      }

      @NotNull
      public final Key component6() {
         return this.pressedInput;
      }

      public final float component7() {
         return this.entryYaw;
      }

      public final float component8() {
         return this.entryPitch;
      }

      public final double component9() {
         return this.entryOffsetYaw;
      }

      public final double component10() {
         return this.entryOffsetPitch;
      }

      public final float component11() {
         return this.yaw;
      }

      public final float component12() {
         return this.pitch;
      }

      @Nullable
      public final AircraftHeadLook.Angles component13() {
         return this.head;
      }

      public final int component14() {
         return this.clientTicks;
      }

      @NotNull
      public final VehicleFreeCameraController.Session copy(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         @NotNull Key pressedInput,
         float entryYaw,
         float entryPitch,
         double entryOffsetYaw,
         double entryOffsetPitch,
         float yaw,
         float pitch,
         @Nullable AircraftHeadLook.Angles head,
         int clientTicks
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(pressedInput, "pressedInput");
         return new VehicleFreeCameraController.Session(
            playerUuid,
            level,
            vehicle,
            vehicleUuid,
            seatIndex,
            pressedInput,
            entryYaw,
            entryPitch,
            entryOffsetYaw,
            entryOffsetPitch,
            yaw,
            pitch,
            head,
            clientTicks
         );
      }

      // $VF: synthetic method
      public static VehicleFreeCameraController.Session copy$default(
         VehicleFreeCameraController.Session var0,
         UUID var1,
         Object var2,
         VehicleEntity var3,
         UUID var4,
         int var5,
         Key var6,
         float var7,
         float var8,
         double var9,
         double var11,
         float var13,
         float var14,
         AircraftHeadLook.Angles var15,
         int var16,
         int var17,
         Object var18
      ) {
         if ((var17 & 1) != 0) {
            var1 = var0.playerUuid;
         }

         if ((var17 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var17 & 4) != 0) {
            var3 = var0.vehicle;
         }

         if ((var17 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var17 & 16) != 0) {
            var5 = var0.seatIndex;
         }

         if ((var17 & 32) != 0) {
            var6 = var0.pressedInput;
         }

         if ((var17 & 64) != 0) {
            var7 = var0.entryYaw;
         }

         if ((var17 & 128) != 0) {
            var8 = var0.entryPitch;
         }

         if ((var17 & 256) != 0) {
            var9 = var0.entryOffsetYaw;
         }

         if ((var17 & 512) != 0) {
            var11 = var0.entryOffsetPitch;
         }

         if ((var17 & 1024) != 0) {
            var13 = var0.yaw;
         }

         if ((var17 & 2048) != 0) {
            var14 = var0.pitch;
         }

         if ((var17 & 4096) != 0) {
            var15 = var0.head;
         }

         if ((var17 & 8192) != 0) {
            var16 = var0.clientTicks;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var11, var13, var14, var15, var16);
      }

      @NotNull
      @Override
      public String toString() {
         return "Session(playerUuid="
            + this.playerUuid
            + ", level="
            + this.level
            + ", vehicle="
            + this.vehicle
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", pressedInput="
            + this.pressedInput
            + ", entryYaw="
            + this.entryYaw
            + ", entryPitch="
            + this.entryPitch
            + ", entryOffsetYaw="
            + this.entryOffsetYaw
            + ", entryOffsetPitch="
            + this.entryOffsetPitch
            + ", yaw="
            + this.yaw
            + ", pitch="
            + this.pitch
            + ", head="
            + this.head
            + ", clientTicks="
            + this.clientTicks
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.playerUuid.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.vehicle.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + this.pressedInput.hashCode();
         result = result * 31 + Float.hashCode(this.entryYaw);
         result = result * 31 + Float.hashCode(this.entryPitch);
         result = result * 31 + Double.hashCode(this.entryOffsetYaw);
         result = result * 31 + Double.hashCode(this.entryOffsetPitch);
         result = result * 31 + Float.hashCode(this.yaw);
         result = result * 31 + Float.hashCode(this.pitch);
         result = result * 31 + (this.head == null ? 0 : this.head.hashCode());
         return result * 31 + Integer.hashCode(this.clientTicks);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleFreeCameraController.Session var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (!Intrinsics.areEqual(this.pressedInput, var2.pressedInput)) {
            return false;
         } else if (Float.compare(this.entryYaw, var2.entryYaw) != 0) {
            return false;
         } else if (Float.compare(this.entryPitch, var2.entryPitch) != 0) {
            return false;
         } else if (Double.compare(this.entryOffsetYaw, var2.entryOffsetYaw) != 0) {
            return false;
         } else if (Double.compare(this.entryOffsetPitch, var2.entryOffsetPitch) != 0) {
            return false;
         } else if (Float.compare(this.yaw, var2.yaw) != 0) {
            return false;
         } else if (Float.compare(this.pitch, var2.pitch) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.head, var2.head) ? false : this.clientTicks == var2.clientTicks;
         }
      }
   }
}
