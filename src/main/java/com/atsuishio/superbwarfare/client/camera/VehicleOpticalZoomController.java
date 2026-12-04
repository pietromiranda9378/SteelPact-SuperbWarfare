package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClickEventHandler;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.EnumMap;
import java.util.Set;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleOpticalZoomController {
   @NotNull
   public static final VehicleOpticalZoomController INSTANCE = new VehicleOpticalZoomController();
   @NotNull
   private static final EnumMap<VehicleOpticalZoomProfile, Double> magnifications;
   @Nullable
   private static VehicleOpticalZoomController.HoldSession session;
   private static final double ZOOM_STEP = 0.5;
   @NotNull
   private static final Set<VehicleType> ARMORED_GROUND_TYPES;

   private VehicleOpticalZoomController() {
   }

   @JvmStatic
   public static final void beginHold(@NotNull Player player, @NotNull Key input) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(input, "input");
      if (session == null && !MinecraftUtil.getNotInGame() && ClientEventHandler.zoomVehicle) {
         if (ModKeyMappings.VEHICLE_HOLD_ZOOM.isActiveAndMatches(input)) {
            VehicleOpticalZoomController.Context var10000 = INSTANCE.resolveContext(player);
            if (var10000 != null) {
               VehicleOpticalZoomController.Context context = var10000;
               ClientLevel var4 = MinecraftUtil.getMc().level;
               if (var4 != null) {
                  ClientLevel level = var4;
                  UUID var10002 = player.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
                  VehicleEntity var10004 = context.getVehicle();
                  UUID var10005 = context.getVehicle().getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
                  session = new VehicleOpticalZoomController.HoldSession(
                     var10002, level, var10004, var10005, context.getSeatIndex(), context.getProfile(), input, 0.0, 128, null
                  );
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void releaseHold(@NotNull Key input) {
      Intrinsics.checkNotNullParameter(input, "input");
      if (session != null) {
         VehicleOpticalZoomController.HoldSession active = session;
         if (Intrinsics.areEqual(active.getPressedInput(), input)) {
            INSTANCE.clearHold(active);
         }
      }
   }

   @JvmStatic
   public static final void tick(@Nullable LocalPlayer player) {
      if (session != null) {
         VehicleOpticalZoomController.HoldSession active = session;
         boolean contextMatches = INSTANCE.contextMatches(active, (Player)player);
         boolean bindingMatches = Intrinsics.areEqual(ModKeyMappings.VEHICLE_HOLD_ZOOM.getKey(), active.getPressedInput());
         if (!contextMatches || !bindingMatches || MinecraftUtil.getNotInGame() || !ClientEventHandler.zoomVehicle) {
            INSTANCE.clearHold(active);
         }
      }
   }

   @JvmStatic
   public static final boolean adjustFromScroll(@NotNull Player player, double scrollDelta) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (!Double.isInfinite(scrollDelta)
         && !Double.isNaN(scrollDelta)
         && scrollDelta != 0.0
         && !MinecraftUtil.getNotInGame()
         && !VehicleFreeCameraController.isActive(player)) {
         VehicleOpticalZoomController.HoldSession var10000 = INSTANCE.activeSession(player);
         if (var10000 == null) {
            return false;
         } else {
            VehicleOpticalZoomController.HoldSession active = var10000;
            VehicleOpticalZoomProfile profile = active.getProfile();
            VehicleOpticalZoomController.Context var7 = INSTANCE.resolveContext(player);
            if (var7 != null) {
               ZoomBounds var8 = var7.getBounds();
               if (var8 != null) {
                  ZoomBounds bounds = var8;
                  active.setScrollRemainder(active.getScrollRemainder() + scrollDelta);
                  int wholeNotches = (int)active.getScrollRemainder();
                  if (wholeNotches != 0) {
                     active.setScrollRemainder(active.getScrollRemainder() - wholeNotches);
                     magnifications.put(profile, RangesKt.coerceIn(INSTANCE.selected(profile, bounds) + wholeNotches * 0.5, bounds.getMin(), bounds.getMax()));
                  }

                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleOpticalZoomView currentView(@Nullable Player player) {
      if (player == null) {
         return null;
      } else {
         VehicleOpticalZoomController.Context var10000 = INSTANCE.resolveContext(player);
         if (var10000 == null) {
            return null;
         } else {
            VehicleOpticalZoomController.Context context = var10000;
            VehicleOpticalZoomController.HoldSession var4 = INSTANCE.activeSession(player);
            boolean active = (var4 != null ? var4.getProfile() : null) == context.getProfile();
            return INSTANCE.view(context.getProfile(), context.getBounds(), active);
         }
      }
   }

   // $VF: synthetic method
   public static VehicleOpticalZoomView currentView$default(Player var0, int var1, Object var2) {
      if ((var1 & 1) != 0) {
         var0 = (Player)MinecraftUtil.getMc().player;
      }

      return currentView(var0);
   }

   @JvmStatic
   @Nullable
   public static final VehicleOpticalZoomView activeView(@Nullable Player player) {
      if (player == null) {
         return null;
      } else if (INSTANCE.activeSession(player) == null) {
         return null;
      } else {
         VehicleOpticalZoomController.Context var10000 = INSTANCE.resolveContext(player);
         if (var10000 == null) {
            return null;
         } else {
            VehicleOpticalZoomController.Context context = var10000;
            return INSTANCE.view(context.getProfile(), context.getBounds(), true);
         }
      }
   }

   // $VF: synthetic method
   public static VehicleOpticalZoomView activeView$default(Player var0, int var1, Object var2) {
      if ((var1 & 1) != 0) {
         var0 = (Player)MinecraftUtil.getMc().player;
      }

      return activeView(var0);
   }

   private final VehicleOpticalZoomView view(VehicleOpticalZoomProfile $this$view, ZoomBounds bounds, boolean heldActive) {
      return new VehicleOpticalZoomView($this$view, this.selected($this$view, bounds), bounds.getMin(), bounds.getMax(), heldActive);
   }

   private final double selected(VehicleOpticalZoomProfile profile, ZoomBounds bounds) {
      Double var10000 = magnifications.get(profile);
      double remembered = var10000 != null ? var10000 : profile.getDefaultMagnification();
      Double var8 = remembered;
      double it = var8.doubleValue();
      int $i$a$_takeIf_VehicleOpticalZoomController$selected$finite$1 = 0;
      var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var8 : null;
      double finite = var10000 != null ? var10000 : profile.getDefaultMagnification();
      double clamped = RangesKt.coerceIn(finite, bounds.getMin(), bounds.getMax());
      Double var10 = clamped;
      magnifications.put(profile, var10);
      return clamped;
   }

   private final VehicleOpticalZoomController.HoldSession activeSession(Player player) {
      if (session == null) {
         return null;
      } else {
         VehicleOpticalZoomController.HoldSession active = session;
         if (this.contextMatches(active, player)
            && Intrinsics.areEqual(ModKeyMappings.VEHICLE_HOLD_ZOOM.getKey(), active.getPressedInput())
            && !MinecraftUtil.getNotInGame()
            && ClientEventHandler.zoomVehicle) {
            return active;
         } else {
            this.clearHold(active);
            return null;
         }
      }
   }

   private final void clearHold(VehicleOpticalZoomController.HoldSession active) {
      if (session == active) {
         session = null;
         if (!ClickEventHandler.switchZoom) {
            ClientEventHandler.zoomVehicle = false;
         }
      }
   }

   private final boolean contextMatches(VehicleOpticalZoomController.HoldSession active, Player player) {
      if (player != null && !player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         if (MinecraftUtil.getMc().level == active.getLevel()
            && player.level() == active.getLevel()
            && Intrinsics.areEqual(player.getUUID(), active.getPlayerUuid())) {
            VehicleOpticalZoomController.Context var10000 = this.resolveContext(player);
            if (var10000 == null) {
               return false;
            } else {
               VehicleOpticalZoomController.Context context = var10000;
               return context.getVehicle() == active.getVehicle()
                  && Intrinsics.areEqual(context.getVehicle().getUUID(), active.getVehicleUuid())
                  && context.getSeatIndex() == active.getSeatIndex()
                  && context.getProfile() == active.getProfile();
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private final VehicleOpticalZoomController.Context resolveContext(Player player) {
      if (!player.isSpectator() && player.isAlive() && !player.isRemoved()) {
         Entity profile = player.getVehicle();
         VehicleEntity var10000 = profile instanceof VehicleEntity ? (VehicleEntity)profile : null;
         if ((profile instanceof VehicleEntity ? (VehicleEntity)profile : null) == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            int seatIndex = vehicle.getSeatIndex((Entity)player);
            if (seatIndex >= 0 && vehicle.banHand((LivingEntity)player) && (vehicle.hasWeapon(seatIndex) || vehicle.isFixedWingFlightVehicle())) {
               VehicleOpticalZoomProfile var7;
               if (vehicle.isFixedWingFlightVehicle() && seatIndex == 0) {
                  var7 = VehicleOpticalZoomProfile.FIXED_WING_PILOT;
               } else {
                  if (vehicle.getVehicleType() == VehicleType.HELICOPTER) {
                     var7 = seatIndex == 0 ? VehicleOpticalZoomProfile.HELICOPTER_PILOT : VehicleOpticalZoomProfile.HELICOPTER_GUNNER;
                  } else {
                     if (!CollectionsKt.contains(ARMORED_GROUND_TYPES, vehicle.getVehicleType())) {
                        return null;
                     }

                     var7 = seatIndex == vehicle.getTurretControllerIndex()
                        ? VehicleOpticalZoomProfile.TANK_PRIMARY
                        : (
                           vehicle.isPassengerWeaponStationHeavyMachineGun(seatIndex, vehicle.getPrimaryWeaponIndex(seatIndex))
                              ? VehicleOpticalZoomProfile.TANK_PASSENGER_HMG
                              : null
                        );
                  }

                  if (var7 == null) {
                     return null;
                  }
               }

               VehicleOpticalZoomProfile profilex = var7;
               ZoomBounds bounds = profilex == VehicleOpticalZoomProfile.TANK_PRIMARY
                  ? this.authoredGroundBounds(vehicle, this.fallbackBounds(profilex))
                  : this.fallbackBounds(profilex);
               return new VehicleOpticalZoomController.Context(vehicle, seatIndex, profilex, bounds);
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private final ZoomBounds fallbackBounds(VehicleOpticalZoomProfile $this$fallbackBounds) {
      return new ZoomBounds($this$fallbackBounds.getMinMagnification(), $this$fallbackBounds.getMaxMagnification());
   }

   private final ZoomBounds authoredGroundBounds(VehicleEntity vehicle, ZoomBounds fallback) {
      VehicleOpticalZoomController var5 = this;

      VehicleOpticalZoomController $this$authoredGroundBounds_u24lambda_u243;
      try {
         $this$authoredGroundBounds_u24lambda_u243 = var5;
         int $i$a$_runCatching_VehicleOpticalZoomController$authoredGroundBounds$range$1 = 0;
         $this$authoredGroundBounds_u24lambda_u243 = (VehicleOpticalZoomController)Result.constructor-impl(vehicle.computed().getOpticalZoomRange());
      } catch (Throwable var10) {
         $this$authoredGroundBounds_u24lambda_u243 = (VehicleOpticalZoomController)Result.constructor-impl(ResultKt.createFailure(var10));
      }

      Vec2 var10000 = (Vec2)(Result.isFailure-impl($this$authoredGroundBounds_u24lambda_u243) ? null : $this$authoredGroundBounds_u24lambda_u243);
      if (var10000 == null) {
         return fallback;
      } else {
         Vec2 range = var10000;
         double min = range.x;
         double max = range.y;
         return !Double.isInfinite(min) && !Double.isNaN(min) && !Double.isInfinite(max) && !Double.isNaN(max) && min > 0.0 && max > min
            ? new ZoomBounds(min, max)
            : fallback;
      }
   }

   static {
      EnumMap var0 = new EnumMap<>(VehicleOpticalZoomProfile.class);
      EnumMap $this$magnifications_u24lambda_u241 = var0;
      int $i$a$_apply_VehicleOpticalZoomController$magnifications$1 = 0;
      Iterable $this$forEach$iv = (Iterable)VehicleOpticalZoomProfile.getEntries();
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         VehicleOpticalZoomProfile it = (VehicleOpticalZoomProfile)element$iv;
         int $i$a$_forEach_VehicleOpticalZoomController$magnifications$1$1 = 0;
         $this$magnifications_u24lambda_u241.put(it, it.getDefaultMagnification());
      }

      magnifications = var0;
      VehicleType[] var9 = new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.DEFENSE};
      ARMORED_GROUND_TYPES = SetsKt.setOf(var9);
   }

      private static final class Context {
      @NotNull
      private final VehicleEntity vehicle;
      private final int seatIndex;
      @NotNull
      private final VehicleOpticalZoomProfile profile;
      @NotNull
      private final ZoomBounds bounds;

      public Context(@NotNull VehicleEntity vehicle, int seatIndex, @NotNull VehicleOpticalZoomProfile profile, @NotNull ZoomBounds bounds) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(profile, "profile");
         Intrinsics.checkNotNullParameter(bounds, "bounds");
         super();
         this.vehicle = vehicle;
         this.seatIndex = seatIndex;
         this.profile = profile;
         this.bounds = bounds;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      @NotNull
      public final VehicleOpticalZoomProfile getProfile() {
         return this.profile;
      }

      @NotNull
      public final ZoomBounds getBounds() {
         return this.bounds;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      public final int component2() {
         return this.seatIndex;
      }

      @NotNull
      public final VehicleOpticalZoomProfile component3() {
         return this.profile;
      }

      @NotNull
      public final ZoomBounds component4() {
         return this.bounds;
      }

      @NotNull
      public final VehicleOpticalZoomController.Context copy(
         @NotNull VehicleEntity vehicle, int seatIndex, @NotNull VehicleOpticalZoomProfile profile, @NotNull ZoomBounds bounds
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(profile, "profile");
         Intrinsics.checkNotNullParameter(bounds, "bounds");
         return new VehicleOpticalZoomController.Context(vehicle, seatIndex, profile, bounds);
      }

      // $VF: synthetic method
      public static VehicleOpticalZoomController.Context copy$default(
         VehicleOpticalZoomController.Context var0, VehicleEntity var1, int var2, VehicleOpticalZoomProfile var3, ZoomBounds var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.seatIndex;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.profile;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.bounds;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(vehicle=" + this.vehicle + ", seatIndex=" + this.seatIndex + ", profile=" + this.profile + ", bounds=" + this.bounds + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + this.profile.hashCode();
         return result * 31 + this.bounds.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleOpticalZoomController.Context var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else {
            return this.profile != var2.profile ? false : Intrinsics.areEqual(this.bounds, var2.bounds);
         }
      }
   }

      private static final class HoldSession {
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
      private final VehicleOpticalZoomProfile profile;
      @NotNull
      private final Key pressedInput;
      private double scrollRemainder;

      public HoldSession(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         @NotNull VehicleOpticalZoomProfile profile,
         @NotNull Key pressedInput,
         double scrollRemainder
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(profile, "profile");
         Intrinsics.checkNotNullParameter(pressedInput, "pressedInput");
         super();
         this.playerUuid = playerUuid;
         this.level = level;
         this.vehicle = vehicle;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.profile = profile;
         this.pressedInput = pressedInput;
         this.scrollRemainder = scrollRemainder;
      }

      // $VF: synthetic method
      public HoldSession(
         UUID var1,
         Object var2,
         VehicleEntity var3,
         UUID var4,
         int var5,
         VehicleOpticalZoomProfile var6,
         Key var7,
         double var8,
         int var10,
         DefaultConstructorMarker var11
      ) {
         if ((var10 & 128) != 0) {
            var8 = 0.0;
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

      @NotNull
      public final VehicleOpticalZoomProfile getProfile() {
         return this.profile;
      }

      @NotNull
      public final Key getPressedInput() {
         return this.pressedInput;
      }

      public final double getScrollRemainder() {
         return this.scrollRemainder;
      }

      public final void setScrollRemainder(double var1) {
         this.scrollRemainder = <set-?>;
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
      public final VehicleOpticalZoomProfile component6() {
         return this.profile;
      }

      @NotNull
      public final Key component7() {
         return this.pressedInput;
      }

      public final double component8() {
         return this.scrollRemainder;
      }

      @NotNull
      public final VehicleOpticalZoomController.HoldSession copy(
         @NotNull UUID playerUuid,
         @NotNull Object level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         @NotNull VehicleOpticalZoomProfile profile,
         @NotNull Key pressedInput,
         double scrollRemainder
      ) {
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(profile, "profile");
         Intrinsics.checkNotNullParameter(pressedInput, "pressedInput");
         return new VehicleOpticalZoomController.HoldSession(playerUuid, level, vehicle, vehicleUuid, seatIndex, profile, pressedInput, scrollRemainder);
      }

      // $VF: synthetic method
      public static VehicleOpticalZoomController.HoldSession copy$default(
         VehicleOpticalZoomController.HoldSession var0,
         UUID var1,
         Object var2,
         VehicleEntity var3,
         UUID var4,
         int var5,
         VehicleOpticalZoomProfile var6,
         Key var7,
         double var8,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.playerUuid;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.vehicle;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.seatIndex;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.profile;
         }

         if ((var10 & 64) != 0) {
            var7 = var0.pressedInput;
         }

         if ((var10 & 128) != 0) {
            var8 = var0.scrollRemainder;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "HoldSession(playerUuid="
            + this.playerUuid
            + ", level="
            + this.level
            + ", vehicle="
            + this.vehicle
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", profile="
            + this.profile
            + ", pressedInput="
            + this.pressedInput
            + ", scrollRemainder="
            + this.scrollRemainder
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.playerUuid.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.vehicle.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + this.profile.hashCode();
         result = result * 31 + this.pressedInput.hashCode();
         return result * 31 + Double.hashCode(this.scrollRemainder);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleOpticalZoomController.HoldSession var2)) {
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
         } else if (this.profile != var2.profile) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.pressedInput, var2.pressedInput) ? false : Double.compare(this.scrollRemainder, var2.scrollRemainder) == 0;
         }
      }
   }
}
