package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMath;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController;
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleAimPresentationController {
   @NotNull
   public static final VehicleAimPresentationController INSTANCE = new VehicleAimPresentationController();
   @NotNull
   private static final WeakHashMap<VehicleEntity, EnumMap<VehicleAimChannel, VehicleAimPresentationController.State>> states = new WeakHashMap<>();
   private static final float TICKS_PER_SECOND = 20.0F;

   private VehicleAimPresentationController() {
   }

   @JvmStatic
   public static final void tick(@Nullable VehicleEntity vehicle) {
      INSTANCE.resetInactiveVehicles(vehicle);
      if (vehicle != null) {
         if (vehicle.level().isClientSide) {
            if (vehicle.isWreck()) {
               vehicle.setTurretYRotLock(0.0F);
               INSTANCE.resetVehicle(vehicle);
            } else {
               LocalPlayer player = Minecraft.getInstance().player;
               if (player != null && player.getVehicle() == vehicle) {
                  int seatIndex = vehicle.getSeatIndex((Entity)player);
                  if (seatIndex < 0) {
                     INSTANCE.resetVehicle(vehicle);
                  } else {
                     int selectedWeaponIndex = vehicle.getPrimaryWeaponIndex(seatIndex);
                     if (vehicle.isPassengerStationLocalAim(seatIndex, selectedWeaponIndex)) {
                        INSTANCE.resetVehicle(vehicle);
                     } else {
                        Map $this$getOrPut$iv = states;
                        int $i$f$getOrPut = 0;
                        Object value$iv = $this$getOrPut$iv.get(vehicle);
                        Object var10000;
                        if (value$iv == null) {
                           int $i$a$-getOrPut-VehicleAimPresentationController$tick$channelStates$1 = 0;
                           Object answer$iv = new EnumMap<>(VehicleAimChannel.class);
                           $this$getOrPut$iv.put(vehicle, answer$iv);
                           var10000 = (VehicleAimPresentationController)answer$iv;
                        } else {
                           var10000 = (VehicleAimPresentationController)value$iv;
                        }

                        EnumMap channelStates = (EnumMap)var10000;

                        for (VehicleAimChannel channel : VehicleAimChannel.getEntries()) {
                           int activeWeapon = RangesKt.coerceAtLeast(vehicle.getSelectedWeapon(seatIndex), 0);
                           boolean reloadStowed = channel == VehicleAimChannel.TURRET && vehicle.isVehicleAimChannelReloadStowed(activeWeapon);
                           if (!vehicle.isVehicleAimChannelStowed(channel) && !reloadStowed) {
                              VehicleAimProfile profile;
                              label80: {
                                 profile = vehicle.getVehicleAimPresentationProfile((Entity)player, channel);
                                 if (profile != null) {
                                    var10000 = profile.getDefaultMode();
                                    if (var10000 != null) {
                                       break label80;
                                    }
                                 }

                                 var10000 = VehicleAimMode.INACTIVE;
                              }

                              VehicleAimMode localMode = (VehicleAimMode)var10000;
                              boolean ownsChannel = profile != null && profile.getChannel() == channel && INSTANCE.controller(vehicle, channel) == player;
                              boolean eligible = localMode == VehicleAimMode.PLAYER_LOOK_AIM && ownsChannel;
                              if (!eligible) {
                                 if (ownsChannel) {
                                    Intrinsics.checkNotNull(profile);
                                    if (profile.getSnapToNeutralWhenInactive()) {
                                       INSTANCE.applyInactiveNeutral(vehicle, channel, profile);
                                    }
                                 }

                                 INSTANCE.resetChannel(channelStates, channel);
                              } else {
                                 var10000 = INSTANCE;
                                 Entity var10002 = (Entity)player;
                                 UUID var10008 = player.getUUID();
                                 Intrinsics.checkNotNullExpressionValue(var10008, "getUUID(...)");
                                 var10000.predict(
                                    vehicle,
                                    var10002,
                                    channelStates,
                                    channel,
                                    profile,
                                    new VehicleAimPresentationController.Context(var10008, seatIndex, selectedWeaponIndex)
                                 );
                              }
                           } else {
                              INSTANCE.resetChannel(channelStates, channel);
                           }
                        }

                        if (channelStates.isEmpty()) {
                           states.remove(vehicle);
                        }
                     }
                  }
               } else {
                  INSTANCE.resetVehicle(vehicle);
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Boolean localLock(@NotNull VehicleEntity vehicle, int seatIndex, int selectedWeaponIndex) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      EnumMap var3 = states.get(vehicle);
      if (var3 != null) {
         Collection var4 = var3.values();
         if (var4 != null) {
            Iterable $this$firstOrNull$iv = var4;
            int $i$f$firstOrNull = 0;
            Iterator var8 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (!var8.hasNext()) {
                  var10000 = null;
                  break;
               }

               Object element$iv = var8.next();
               VehicleAimPresentationController.State it = (VehicleAimPresentationController.State)element$iv;
               int $i$a$-firstOrNull-VehicleAimPresentationController$localLock$1 = 0;
               if (it.getContext().getSeatIndex() == seatIndex && it.getContext().getSelectedWeaponIndex() == selectedWeaponIndex) {
                  var10000 = element$iv;
                  break;
               }
            }

            VehicleAimPresentationController.State var5 = (VehicleAimPresentationController.State)var10000;
            if (var5 != null) {
               return var5.getLocked();
            }
         }
      }

      return null;
   }

   @JvmStatic
   public static final boolean isPredicting(@NotNull VehicleEntity vehicle, @NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      EnumMap var10000 = states.get(vehicle);
      return var10000 != null ? var10000.containsKey(channel) : false;
   }

   private final void predict(
      VehicleEntity vehicle,
      Entity controller,
      EnumMap<VehicleAimChannel, VehicleAimPresentationController.State> channelStates,
      VehicleAimChannel channel,
      VehicleAimProfile profile,
      VehicleAimPresentationController.Context context
   ) {
      VehicleAimPresentationController.State state = (VehicleAimPresentationController.State)channelStates.get(channel);
      if (state == null || !Intrinsics.areEqual(state.getContext(), context)) {
         state = new VehicleAimPresentationController.State(context, this.actualYaw(vehicle, channel), this.actualPitch(vehicle, channel), false);
         channelStates.put(channel, state);
      }

      boolean groundTurret;
      Vec3 var34;
      label92: {
         this.setPresentation(vehicle, channel, state.getYaw(), state.getPitch(), state.getYaw(), state.getPitch(), profile);
         groundTurret = channel == VehicleAimChannel.TURRET && vehicle.resolveVehicleFlightStrategy() == null;
         Player var10000 = controller instanceof Player ? (Player)controller : null;
         if ((controller instanceof Player ? (Player)controller : null) != null) {
            Player pitchDelta = var10000;
            int $i$a$-takeIf-VehicleAimPresentationController$predict$desired$1 = 0;
            Player var32 = groundTurret ? pitchDelta : null;
            if ((groundTurret ? pitchDelta : null) != null) {
               Player player = var32;
               int $i$a$-let-VehicleAimPresentationController$predict$desired$2 = 0;
               VehicleGunnerSightClient.Sight var33 = VehicleGunnerSightClient.INSTANCE.tickSight(vehicle, player);
               if (var33 != null) {
                  VehicleGunnerSightClient.Sight sight = var33;
                  int $i$a$-let-VehicleAimPresentationController$predict$desired$2$1 = 0;
                  var34 = VehicleGunnerSightClient.INSTANCE.desiredBore(vehicle, player, vehicle.getShootPos((Entity)player, 1.0F), sight);
               } else {
                  var34 = null;
               }

               if (var34 != null) {
                  break label92;
               }
            }
         }

         var34 = controller.getViewVector(1.0F);
      }

      Vec3 desired = var34;

      Vec3 current = switch (channel) {
         case TURRET -> vehicle.getBarrelVector(1.0F);
         case PASSENGER_WEAPON -> vehicle.getPassengerWeaponStationVector(1.0F);
         default -> throw new NoWhenBranchMatchedException();
      };
      Intrinsics.checkNotNull(desired);
      float yawDelta = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(desired) + VehicleVecUtils.getYRotFromVector(current));
      float pitchDelta = (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(desired) + VehicleVecUtils.getXRotFromVector(current));
      float gain = groundTurret ? this.closeAimGain(current, desired) : 1.0F;
      float yawStep = vehicle.resolveVehicleAimYawRateDegreesPerSecond(channel, profile.getYawRateDegreesPerSecond()) * gain / 20.0F;
      float pitchStep = vehicle.resolveVehicleAimPitchRateDegreesPerSecond(channel, profile.getPitchRateDegreesPerSecond()) * gain / 20.0F;
      boolean snap = groundTurret
         && yawStep > 0.0F
         && pitchStep > 0.0F
         && VehicleAimMath.INSTANCE.shouldSnap(yawDelta, pitchDelta, this.opticalZoom(vehicle, controller));
      float appliedYaw = snap ? yawDelta : Mth.clamp(yawDelta, -yawStep, yawStep);
      float appliedPitch = snap ? pitchDelta : Mth.clamp(pitchDelta, -pitchStep, pitchStep);
      float yawChange = snap
         ? -appliedYaw
         : VehicleAimMath.INSTANCE
            .softenDeltaNearRange(state.getYaw(), -appliedYaw, profile.getMinYaw(), profile.getMaxYaw(), profile.getSoftYawLimitDegrees());
      float pitchChange = snap
         ? appliedPitch
         : VehicleAimMath.INSTANCE
            .softenDeltaNearRange(state.getPitch(), appliedPitch, profile.getMinPitch(), profile.getMaxPitch(), profile.getSoftPitchLimitDegrees());
      float nextYaw = VehicleAimMath.INSTANCE.applyYawRange(state.getYaw() + yawChange, profile.getMinYaw(), profile.getMaxYaw());
      float nextPitch = Mth.clamp(state.getPitch() + pitchChange, profile.getMinPitch(), profile.getMaxPitch());
      float actualAppliedYaw = VehicleAimMath.INSTANCE.isFullYawRange(profile.getMinYaw(), profile.getMaxYaw())
         ? Mth.wrapDegrees(state.getYaw() - nextYaw)
         : state.getYaw() - nextYaw;
      float actualAppliedPitch = nextPitch - state.getPitch();
      boolean locked = Math.abs(yawDelta - actualAppliedYaw) <= profile.getLockToleranceDegrees()
         && Math.abs(pitchDelta - actualAppliedPitch) <= profile.getLockToleranceDegrees();
      this.setPresentation(vehicle, channel, state.getYaw(), state.getPitch(), nextYaw, nextPitch, profile);
      state.setYaw(nextYaw);
      state.setPitch(nextPitch);
      state.setLocked(locked);
   }

   private final float closeAimGain(Vec3 current, Vec3 desired) {
      double lengths = current.lengthSqr() * desired.lengthSqr();
      if (!Double.isInfinite(lengths) && !Double.isNaN(lengths) && !(lengths <= 1.0E-24)) {
         double cosine = RangesKt.coerceIn(current.dot(desired) / Math.sqrt(lengths), -1.0, 1.0);
         return VehicleAimMath.INSTANCE.closeAimMultiplier(Math.toDegrees(Math.acos(cosine)));
      } else {
         return 1.0F;
      }
   }

   private final float opticalZoom(VehicleEntity vehicle, Entity controller) {
      Player var10000 = controller instanceof Player ? (Player)controller : null;
      if ((controller instanceof Player ? (Player)controller : null) == null) {
         return 1.0F;
      } else {
         Player player = var10000;
         if (!ClientEventHandler.zoomVehicle) {
            return 1.0F;
         } else {
            VehicleOpticalZoomView var4 = VehicleOpticalZoomController.activeView(player);
            return var4 != null ? (float)var4.getMagnification() : (float)vehicle.getDefaultZoom((Entity)player);
         }
      }
   }

   private final float actualYaw(VehicleEntity vehicle, VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> vehicle.getTurretYRot();
         case PASSENGER_WEAPON -> vehicle.getGunYRot();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final float actualPitch(VehicleEntity vehicle, VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> vehicle.getTurretXRot();
         case PASSENGER_WEAPON -> vehicle.getGunXRot();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final void applyInactiveNeutral(VehicleEntity vehicle, VehicleAimChannel channel, VehicleAimProfile profile) {
      float neutralYaw = VehicleAimMath.INSTANCE.applyYawRange(profile.getNeutralYaw(), profile.getMinYaw(), profile.getMaxYaw());
      float neutralPitch = Mth.clamp(profile.getNeutralPitch(), profile.getMinPitch(), profile.getMaxPitch());
      this.setPresentation(vehicle, channel, neutralYaw, neutralPitch, neutralYaw, neutralPitch, profile);
   }

   private final void resetVehicle(VehicleEntity vehicle) {
      states.remove(vehicle);
   }

   private final void resetInactiveVehicles(VehicleEntity activeVehicle) {
      Iterator iterator = states.entrySet().iterator();

      while (iterator.hasNext()) {
         Object var10000 = iterator.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         Entry entry = (Entry)var10000;
         VehicleEntity vehicle = (VehicleEntity)entry.getKey();
         if (vehicle != activeVehicle) {
            iterator.remove();
         }
      }
   }

   private final void resetChannel(EnumMap<VehicleAimChannel, VehicleAimPresentationController.State> channelStates, VehicleAimChannel channel) {
      channelStates.remove(channel);
   }

   private final void setPresentation(
      VehicleEntity vehicle, VehicleAimChannel channel, float previousYaw, float previousPitch, float nextYaw, float nextPitch, VehicleAimProfile profile
   ) {
      float interpolationYaw = VehicleAimMath.INSTANCE.previousYawForInterpolation(previousYaw, nextYaw, profile.getMinYaw(), profile.getMaxYaw());
      switch (channel) {
         case TURRET:
            vehicle.setTurretYRotO(interpolationYaw);
            vehicle.setTurretXRotO(previousPitch);
            vehicle.setTurretYRot(nextYaw);
            vehicle.setTurretXRot(nextPitch);
            vehicle.setTurretYRotLock(Mth.wrapDegrees(nextYaw - interpolationYaw));
            break;
         case PASSENGER_WEAPON:
            vehicle.setGunYRotO(interpolationYaw);
            vehicle.setGunXRotO(previousPitch);
            vehicle.setGunYRot(nextYaw);
            vehicle.setGunXRot(nextPitch);
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private final Entity controller(VehicleEntity vehicle, VehicleAimChannel channel) {
      return switch (channel) {
         case TURRET -> vehicle.getNthEntity(vehicle.getTurretControllerIndex());
         case PASSENGER_WEAPON -> vehicle.getNthEntity(vehicle.getPassengerWeaponStationControllerIndex());
         default -> throw new NoWhenBranchMatchedException();
      };
   }

      private static final class Context {
      @NotNull
      private final UUID controllerId;
      private final int seatIndex;
      private final int selectedWeaponIndex;

      public Context(@NotNull UUID controllerId, int seatIndex, int selectedWeaponIndex) {
         Intrinsics.checkNotNullParameter(controllerId, "controllerId");
         super();
         this.controllerId = controllerId;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
      }

      @NotNull
      public final UUID getControllerId() {
         return this.controllerId;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final UUID component1() {
         return this.controllerId;
      }

      public final int component2() {
         return this.seatIndex;
      }

      public final int component3() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final VehicleAimPresentationController.Context copy(@NotNull UUID controllerId, int seatIndex, int selectedWeaponIndex) {
         Intrinsics.checkNotNullParameter(controllerId, "controllerId");
         return new VehicleAimPresentationController.Context(controllerId, seatIndex, selectedWeaponIndex);
      }

      // $VF: synthetic method
      public static VehicleAimPresentationController.Context copy$default(
         VehicleAimPresentationController.Context var0, UUID var1, int var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.controllerId;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.seatIndex;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.selectedWeaponIndex;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(controllerId=" + this.controllerId + ", seatIndex=" + this.seatIndex + ", selectedWeaponIndex=" + this.selectedWeaponIndex + ")";
      }

      @Override
      public int hashCode() {
         int result = this.controllerId.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         return result * 31 + Integer.hashCode(this.selectedWeaponIndex);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimPresentationController.Context var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controllerId, var2.controllerId)) {
            return false;
         } else {
            return this.seatIndex != var2.seatIndex ? false : this.selectedWeaponIndex == var2.selectedWeaponIndex;
         }
      }
   }

      private static final class State {
      @NotNull
      private final VehicleAimPresentationController.Context context;
      private float yaw;
      private float pitch;
      private boolean locked;

      public State(@NotNull VehicleAimPresentationController.Context context, float yaw, float pitch, boolean locked) {
         Intrinsics.checkNotNullParameter(context, "context");
         super();
         this.context = context;
         this.yaw = yaw;
         this.pitch = pitch;
         this.locked = locked;
      }

      @NotNull
      public final VehicleAimPresentationController.Context getContext() {
         return this.context;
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

      public final boolean getLocked() {
         return this.locked;
      }

      public final void setLocked(boolean var1) {
         this.locked = <set-?>;
      }

      @NotNull
      public final VehicleAimPresentationController.Context component1() {
         return this.context;
      }

      public final float component2() {
         return this.yaw;
      }

      public final float component3() {
         return this.pitch;
      }

      public final boolean component4() {
         return this.locked;
      }

      @NotNull
      public final VehicleAimPresentationController.State copy(
         @NotNull VehicleAimPresentationController.Context context, float yaw, float pitch, boolean locked
      ) {
         Intrinsics.checkNotNullParameter(context, "context");
         return new VehicleAimPresentationController.State(context, yaw, pitch, locked);
      }

      // $VF: synthetic method
      public static VehicleAimPresentationController.State copy$default(
         VehicleAimPresentationController.State var0,
         VehicleAimPresentationController.Context var1,
         float var2,
         float var3,
         boolean var4,
         int var5,
         Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.context;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.yaw;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.pitch;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.locked;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "State(context=" + this.context + ", yaw=" + this.yaw + ", pitch=" + this.pitch + ", locked=" + this.locked + ")";
      }

      @Override
      public int hashCode() {
         int result = this.context.hashCode();
         result = result * 31 + Float.hashCode(this.yaw);
         result = result * 31 + Float.hashCode(this.pitch);
         return result * 31 + Boolean.hashCode(this.locked);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAimPresentationController.State var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.context, var2.context)) {
            return false;
         } else if (Float.compare(this.yaw, var2.yaw) != 0) {
            return false;
         } else {
            return Float.compare(this.pitch, var2.pitch) != 0 ? false : this.locked == var2.locked;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleAimChannel.values().length];

         try {
            var0[VehicleAimChannel.TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleAimChannel.PASSENGER_WEAPON.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
