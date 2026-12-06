package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightActionIds;
import com.atsuishio.superbwarfare.client.VehicleActionInputClient;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.client.event.ScreenEvent.Opening;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FixedWingLandingGearInput {
   @NotNull
   public static final FixedWingLandingGearInput INSTANCE = new FixedWingLandingGearInput();
   @Nullable
   private static FixedWingLandingGearInput.Context context;
   @NotNull
   private static final LandingGearPressEdge<Key> edge = new LandingGearPressEdge<>();

   private FixedWingLandingGearInput() {
   }

   private final FixedWingLandingGearInput.Context current() {
      Minecraft minecraft = Minecraft.getInstance();
      ClientPacketListener var10000 = minecraft.getConnection();
      if (var10000 == null) {
         return null;
      } else {
         ClientPacketListener connection = var10000;
         if (minecraft.player == null) {
            return null;
         } else {
            LocalPlayer player = minecraft.player;
            if (minecraft.level == null) {
               return null;
            } else {
               ClientLevel level = minecraft.level;
               Entity var7 = player.getVehicle();
               VehicleEntity var8 = var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null;
               if ((var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null) == null) {
                  return null;
               } else {
                  VehicleEntity vehicle = var8;
                  if (minecraft.screen == null
                     && minecraft.isWindowActive()
                     && minecraft.mouseHandler.isMouseGrabbed()
                     && player.isAlive()
                     && !player.isSpectator()
                     && !vehicle.isRemoved()
                     && !vehicle.isWreck()
                     && vehicle.level() == level
                     && player.level() == level
                     && vehicle.hasFixedWingLandingGear()
                     && vehicle.getSeatIndex((Entity)player) == 0
                     && vehicle.getNthEntity(0) == player
                     && !VehicleFreeCameraController.hasPresentation((Player)player, vehicle)) {
                     VehicleKeyMapping mapping = ModKeyMappings.FIXED_WING_LANDING_GEAR;
                     Player var10004 = (Player)player;
                     Key var10006 = mapping.getKey();
                     Intrinsics.checkNotNullExpressionValue(var10006, "getKey(...)");
                     KeyModifier var10007 = mapping.getKeyModifier();
                     Intrinsics.checkNotNullExpressionValue(var10007, "getKeyModifier(...)");
                     return new FixedWingLandingGearInput.Context(connection, level, var10004, vehicle, var10006, var10007);
                  } else {
                     return null;
                  }
               }
            }
         }
      }
   }

   private final void clear() {
      context = null;
      edge.clear();
      VehicleActionInputClient.clear(VehicleFlightActionIds.INSTANCE.getLANDING_GEAR());
   }

   private final void input(Key key, int action) {
      if (action == 0) {
         edge.release(key);
      } else if (action == 1) {
         FixedWingLandingGearInput.Context var10000 = this.current();
         if (var10000 == null) {
            FixedWingLandingGearInput $this$input_u24lambda_u240 = this;
            int $i$a$_run_FixedWingLandingGearInput$input$next$1 = 0;
            $this$input_u24lambda_u240.clear();
         } else {
            FixedWingLandingGearInput.Context next = var10000;
            if (!Intrinsics.areEqual(context, next)) {
               this.clear();
            }

            context = next;
            if (ModKeyMappings.FIXED_WING_LANDING_GEAR.isActiveAndMatches(key) && edge.press(key)) {
               VehicleActionInputClient.sync(next.getVehicle(), VehicleFlightActionIds.INSTANCE.getLANDING_GEAR(), true, "pilot:0");
               VehicleActionInputClient.sync(next.getVehicle(), VehicleFlightActionIds.INSTANCE.getLANDING_GEAR(), false, "pilot:0");
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_key_1(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      INSTANCE.key(event);
   }

   public final void key(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = InputConstants.getKey(event.getKey(), event.getScanCode());
      Intrinsics.checkNotNullExpressionValue(var10001, "getKey(...)");
      this.input(var10001, event.getAction());
   }

   @SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
   public static void __sub_mouse_2(@NotNull Pre event) {
      INSTANCE.mouse(event);
   }

   public final void mouse(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = Type.MOUSE.getOrCreate(event.getButton());
      Intrinsics.checkNotNullExpressionValue(var10001, "getOrCreate(...)");
      this.input(var10001, event.getAction());
   }

   @SubscribeEvent
   public static void __sub_tick_3(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !Intrinsics.areEqual(context, this.current())) {
         this.clear();
      }
   }

   @SubscribeEvent
   public static void __sub_screen_4(@NotNull Opening event) {
      INSTANCE.screen(event);
   }

   public final void screen(@NotNull Opening event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getNewScreen() != null) {
         this.clear();
      }
   }

      private static final class Context {
      @NotNull
      private final ClientPacketListener connection;
      @NotNull
      private final ClientLevel level;
      @NotNull
      private final Player player;
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final Key key;
      @NotNull
      private final KeyModifier modifier;

      public Context(
         @NotNull ClientPacketListener connection,
         @NotNull ClientLevel level,
         @NotNull Player player,
         @NotNull VehicleEntity vehicle,
         @NotNull Key key,
         @NotNull KeyModifier modifier
      ) {
         super();
         Intrinsics.checkNotNullParameter(connection, "connection");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         this.connection = connection;
         this.level = level;
         this.player = player;
         this.vehicle = vehicle;
         this.key = key;
         this.modifier = modifier;
      }

      @NotNull
      public final ClientPacketListener getConnection() {
         return this.connection;
      }

      @NotNull
      public final ClientLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final Player getPlayer() {
         return this.player;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final Key getKey() {
         return this.key;
      }

      @NotNull
      public final KeyModifier getModifier() {
         return this.modifier;
      }

      @NotNull
      public final ClientPacketListener component1() {
         return this.connection;
      }

      @NotNull
      public final ClientLevel component2() {
         return this.level;
      }

      @NotNull
      public final Player component3() {
         return this.player;
      }

      @NotNull
      public final VehicleEntity component4() {
         return this.vehicle;
      }

      @NotNull
      public final Key component5() {
         return this.key;
      }

      @NotNull
      public final KeyModifier component6() {
         return this.modifier;
      }

      @NotNull
      public final FixedWingLandingGearInput.Context copy(
         @NotNull ClientPacketListener connection,
         @NotNull ClientLevel level,
         @NotNull Player player,
         @NotNull VehicleEntity vehicle,
         @NotNull Key key,
         @NotNull KeyModifier modifier
      ) {
         Intrinsics.checkNotNullParameter(connection, "connection");
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         return new FixedWingLandingGearInput.Context(connection, level, player, vehicle, key, modifier);
      }

      // $VF: synthetic method
      public static FixedWingLandingGearInput.Context copy$default(
         FixedWingLandingGearInput.Context var0,
         ClientPacketListener var1,
         ClientLevel var2,
         Player var3,
         VehicleEntity var4,
         Key var5,
         KeyModifier var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.connection;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.level;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.player;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.vehicle;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.key;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.modifier;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(connection="
            + this.connection
            + ", level="
            + this.level
            + ", player="
            + this.player
            + ", vehicle="
            + this.vehicle
            + ", key="
            + this.key
            + ", modifier="
            + this.modifier
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.connection.hashCode();
         result = result * 31 + this.level.hashCode();
         result = result * 31 + this.player.hashCode();
         result = result * 31 + this.vehicle.hashCode();
         result = result * 31 + this.key.hashCode();
         return result * 31 + this.modifier.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingLandingGearInput.Context var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.connection, var2.connection)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.player, var2.player)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.key, var2.key) ? false : this.modifier == var2.modifier;
         }
      }
   }
}
