package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.network.VehicleDismountEdge;
import com.atsuishio.superbwarfare.network.VehicleDismountGesture;
import com.atsuishio.superbwarfare.network.VehicleDismountGestureResult;
import com.atsuishio.superbwarfare.network.message.send.PlayerStopRidingMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(Dist.CLIENT)
public final class VehicleDismountInput {
   @NotNull
   public static final VehicleDismountInput INSTANCE = new VehicleDismountInput();
   @Nullable
   private static ClientPacketListener connection;
   private static long sequence;
   @Nullable
   private static VehicleDismountInput.Context context;
   @NotNull
   private static final VehicleDismountGesture gesture = new VehicleDismountGesture();

   private VehicleDismountInput() {
   }

   @JvmStatic
   public static final void tick() {
      if (connection != MinecraftUtil.getMc().getConnection()) {
         context = null;
         gesture.clear();
         connection = MinecraftUtil.getMc().getConnection();
         sequence = 0L;
      }

      if (context != null) {
         VehicleDismountInput.Context active = context;
         if (!INSTANCE.valid(active) || gesture.expired(System.nanoTime())) {
            INSTANCE.cancel();
         }
      }
   }

   @JvmStatic
   public static final void handleInput(@NotNull Key input, int action) {
      Intrinsics.checkNotNullParameter(input, "input");
      tick();
      if (action == 0) {
         if (context != null) {
            VehicleDismountInput.Context active = context;
            if (Intrinsics.areEqual(input, active.getInput())) {
               if (gesture.accept(VehicleDismountEdge.RELEASE, System.nanoTime()) == VehicleDismountGestureResult.RELEASED) {
                  INSTANCE.send(active, VehicleDismountEdge.RELEASE);
               }
            }
         }
      } else if (action == 1 && ModKeyMappings.DISMOUNT.isActiveAndMatches(input)) {
         LocalPlayer var10000 = MinecraftUtil.getMc().player;
         if (var10000 != null) {
            LocalPlayer player = var10000;
            Entity var5 = player.getVehicle();
            VehicleEntity var7 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
            if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) != null) {
               VehicleEntity vehicle = var7;
               VehicleDismountInput.Context var8 = context;
               if (context == null) {
                  Player var10002 = (Player)player;
                  Level var10003 = player.level();
                  Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
                  UUID var10005 = vehicle.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
                  int var10006 = vehicle.getSeatIndex((Entity)player);
                  KeyModifier var10008 = ModKeyMappings.DISMOUNT.getKeyModifier();
                  Intrinsics.checkNotNullExpressionValue(var10008, "getKeyModifier(...)");
                  var8 = new VehicleDismountInput.Context(var10002, var10003, vehicle, var10005, var10006, input, var10008);
               }

               VehicleDismountInput.Context active = var8;
               if (INSTANCE.valid(active) && connection != null) {
                  context = active;
                  switch (gesture.accept(VehicleDismountEdge.PRESS, System.nanoTime())) {
                     case ARMED:
                        INSTANCE.send(active, VehicleDismountEdge.PRESS);
                        player.displayClientMessage((Component)Component.translatable("hud.superbwarfare.dismount_double_tap"), true);
                        break;
                     case COMPLETED:
                        INSTANCE.send(active, VehicleDismountEdge.PRESS);
                        ClientEventHandler.stopVehicleReloadSound((Player)player);
                        context = null;
                  }
               }
            }
         }
      }
   }

   private final boolean valid(VehicleDismountInput.Context active) {
      return !MinecraftUtil.getNotInGame()
         && MinecraftUtil.getMc().player == active.getPlayer()
         && MinecraftUtil.getMc().level == active.getLevel()
         && active.getPlayer().level() == active.getLevel()
         && ((LocalPlayer)active.getPlayer()).isAlive()
         && !((LocalPlayer)active.getPlayer()).isRemoved()
         && !((LocalPlayer)active.getPlayer()).isSpectator()
         && !active.getPlayer().hasEffect((MobEffect)ModMobEffects.SHOCK.get())
         && ((LocalPlayer)active.getPlayer()).getVehicle() == active.getVehicle()
         && !active.getVehicle().isRemoved()
         && Intrinsics.areEqual(active.getVehicle().getUUID(), active.getVehicleUuid())
         && active.getVehicle().level() == active.getLevel()
         && active.getSeat() >= 0
         && active.getVehicle().getSeatIndex((Entity)active.getPlayer()) == active.getSeat()
         && active.getVehicle().getNthEntity(active.getSeat()) == active.getPlayer()
         && Intrinsics.areEqual(ModKeyMappings.DISMOUNT.getKey(), active.getInput())
         && ModKeyMappings.DISMOUNT.getKeyModifier() == active.getModifier();
   }

   private final void send(VehicleDismountInput.Context active, VehicleDismountEdge edge) {
      if (connection == MinecraftUtil.getMc().getConnection() && connection != null && sequence != Long.MAX_VALUE) {
         int var10002 = active.getVehicle().getId();
         UUID var10003 = active.getVehicleUuid();
         ResourceLocation var10004 = active.getVehicle().level().dimension().location();
         Intrinsics.checkNotNullExpressionValue(var10004, "location(...)");
         int var10005 = active.getSeat();
         sequence++;
         MinecraftUtil.sendPacketToServer(new PlayerStopRidingMessage(var10002, var10003, var10004, var10005, edge, sequence));
      }
   }

   private final void cancel() {
      if (context != null) {
         VehicleDismountInput.Context it = context;
         int $i$a$_let_VehicleDismountInput$cancel$1 = 0;
         INSTANCE.send(it, VehicleDismountEdge.CANCEL);
      }

      context = null;
      gesture.clear();
   }

   @SubscribeEvent
   public static void __sub_mount_1(@NotNull EntityMountEvent event) {
      INSTANCE.mount(event);
   }

   public final void mount(@NotNull EntityMountEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getEntityMounting() == MinecraftUtil.getMc().player) {
         this.cancel();
      }
   }

      private static final class Context {
      @NotNull
      private final Player player;
      @NotNull
      private final Level level;
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final UUID vehicleUuid;
      private final int seat;
      @NotNull
      private final Key input;
      @NotNull
      private final KeyModifier modifier;

      public Context(
         @NotNull Player player,
         @NotNull Level level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seat,
         @NotNull Key input,
         @NotNull KeyModifier modifier
      ) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         this.player = player;
         this.level = level;
         this.vehicle = vehicle;
         this.vehicleUuid = vehicleUuid;
         this.seat = seat;
         this.input = input;
         this.modifier = modifier;
      }

      @NotNull
      public final Player getPlayer() {
         return this.player;
      }

      @NotNull
      public final Level getLevel() {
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

      public final int getSeat() {
         return this.seat;
      }

      @NotNull
      public final Key getInput() {
         return this.input;
      }

      @NotNull
      public final KeyModifier getModifier() {
         return this.modifier;
      }

      @NotNull
      public final Player component1() {
         return this.player;
      }

      @NotNull
      public final Level component2() {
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
         return this.seat;
      }

      @NotNull
      public final Key component6() {
         return this.input;
      }

      @NotNull
      public final KeyModifier component7() {
         return this.modifier;
      }

      @NotNull
      public final VehicleDismountInput.Context copy(
         @NotNull Player player,
         @NotNull Level level,
         @NotNull VehicleEntity vehicle,
         @NotNull UUID vehicleUuid,
         int seat,
         @NotNull Key input,
         @NotNull KeyModifier modifier
      ) {
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         return new VehicleDismountInput.Context(player, level, vehicle, vehicleUuid, seat, input, modifier);
      }

      // $VF: synthetic method
      public static VehicleDismountInput.Context copy$default(
         VehicleDismountInput.Context var0, Player var1, Level var2, VehicleEntity var3, UUID var4, int var5, Key var6, KeyModifier var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.player;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.vehicle;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.vehicleUuid;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.seat;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.input;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.modifier;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(player="
            + this.player
            + ", level="
            + this.level
            + ", vehicle="
            + this.vehicle
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seat="
            + this.seat
            + ", input="
            + this.input
            + ", modifier="
            + this.modifier
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.player.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.vehicle.hashCode();
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seat);
         result = result * 31 + this.input.hashCode();
         return result * 31 + this.modifier.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleDismountInput.Context var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.player, var2.player)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seat != var2.seat) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.input, var2.input) ? false : this.modifier == var2.modifier;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleDismountGestureResult.values().length];

         try {
            var0[VehicleDismountGestureResult.ARMED.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleDismountGestureResult.COMPLETED.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
