package com.atsuishio.superbwarfare.client.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.lang.reflect.Method;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehicleTerminalInput {
   @NotNull
   public static final VehicleTerminalInput INSTANCE = new VehicleTerminalInput();
   private static boolean warned;
   @NotNull
   private static final Lazy api$delegate = LazyKt.lazy(VehicleTerminalInput::api_delegate$lambda$0);

   private VehicleTerminalInput() {
   }

   private final void warn(Throwable failure) {
      if (!warned) {
         warned = true;
         Mod.LOGGER.warn("FFA vehicle terminal integration unavailable", failure);
      }
   }

   private final VehicleTerminalInput.Api getApi() {
      Lazy var1 = api$delegate;
      return (VehicleTerminalInput.Api)var1.getValue();
   }

   public final boolean controlsActive() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null) {
         return false;
      } else {
         LocalPlayer player = mc.player;
         if (mc.screen == null && mc.isWindowActive() && player.isAlive() && !player.isSpectator() && player.isPassenger()) {
            VehicleTerminalInput.Api var10000 = this.getApi();
            if (var10000 == null) {
               return player.getVehicle() instanceof com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity v
                  && com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar.hasRadar(v);
            } else {
               VehicleTerminalInput.Api bridge = var10000;

               boolean var4;
               try {
                  Method var9 = bridge.getCanOpen();
                  Object[] var8 = new Object[]{player};
                  var4 = Intrinsics.areEqual(var9.invoke(null, var8), true);
               } catch (ReflectiveOperationException var6) {
                  this.warn(var6);
                  var4 = false;
               } catch (LinkageError var7) {
                  this.warn(var7);
                  var4 = false;
               }

               return var4;
            }
         } else {
            return false;
         }
      }
   }

   private final boolean press(Key input, int action) {
      if (action == 1 && VehicleTerminalKeys.OPEN.isActiveAndMatches(input)) {
         VehicleTerminalInput.Api var10000 = this.getApi();
         if (var10000 == null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null && mc.player != null && mc.player.getVehicle() instanceof com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity v) {
               if (com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar.hasRadar(v)) {
                  mc.setScreen(new com.atsuishio.superbwarfare.client.screen.VehicleRadarScreen(v));
                  return true;
               }
            }
            return false;
         }
         boolean var3;
         try {
            Method var7 = var10000.getRequestOpen();
            if (var7 != null) {
               var7.invoke(null);
            }

            var3 = true;
         } catch (ReflectiveOperationException var5) {
            this.warn(var5);
            var3 = false;
         } catch (LinkageError var6) {
            this.warn(var6);
            var3 = false;
         }

         return var3;
      } else {
         return false;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_key_1(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      INSTANCE.key(event);
   }

   public final void key(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = InputConstants.getKey(event.getKey(), event.getScanCode());
      Intrinsics.checkNotNullExpressionValue(var10001, "getKey(...)");
      this.press(var10001, event.getAction());
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_mouse_2(@NotNull Pre event) {
      INSTANCE.mouse(event);
   }

   public final void mouse(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = Type.MOUSE.getOrCreate(event.getButton());
      Intrinsics.checkNotNullExpressionValue(var10001, "getOrCreate(...)");
      if (this.press(var10001, event.getAction())) {
         event.setCanceled(true);
      }
   }

   private static final VehicleTerminalInput.Api api_delegate$lambda$0() {
      VehicleTerminalInput.Api type;
      try {
         Class typex = Class.forName("dev.ballistics.client.VehicleTerminalClient");
         Class[] var2 = new Class[]{Player.class};
         Method var10002 = typex.getMethod("canOpen", var2);
         Intrinsics.checkNotNullExpressionValue(var10002, "getMethod(...)");
         Method var10003 = typex.getMethod("requestOpen");
         Intrinsics.checkNotNullExpressionValue(var10003, "getMethod(...)");
         type = new VehicleTerminalInput.Api(var10002, var10003);
      } catch (ClassNotFoundException var3) {
         type = null;
      } catch (ReflectiveOperationException var4) {
         INSTANCE.warn(var4);
         type = null;
      } catch (LinkageError var5) {
         INSTANCE.warn(var5);
         type = null;
      }

      return type;
   }

      private static final class Api {
      @NotNull
      private final Method canOpen;
      @NotNull
      private final Method requestOpen;

      public Api(@NotNull Method canOpen, @NotNull Method requestOpen) {
         super();
         Intrinsics.checkNotNullParameter(canOpen, "canOpen");
         Intrinsics.checkNotNullParameter(requestOpen, "requestOpen");
         this.canOpen = canOpen;
         this.requestOpen = requestOpen;
      }

      @NotNull
      public final Method getCanOpen() {
         return this.canOpen;
      }

      @NotNull
      public final Method getRequestOpen() {
         return this.requestOpen;
      }

      @NotNull
      public final Method component1() {
         return this.canOpen;
      }

      @NotNull
      public final Method component2() {
         return this.requestOpen;
      }

      @NotNull
      public final VehicleTerminalInput.Api copy(@NotNull Method canOpen, @NotNull Method requestOpen) {
         Intrinsics.checkNotNullParameter(canOpen, "canOpen");
         Intrinsics.checkNotNullParameter(requestOpen, "requestOpen");
         return new VehicleTerminalInput.Api(canOpen, requestOpen);
      }

      // $VF: synthetic method
      public static VehicleTerminalInput.Api copy$default(VehicleTerminalInput.Api var0, Method var1, Method var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.canOpen;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.requestOpen;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Api(canOpen=" + this.canOpen + ", requestOpen=" + this.requestOpen + ")";
      }

      @Override
      public int hashCode() {
         int result = this.canOpen.hashCode();
         return result * 31 + this.requestOpen.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleTerminalInput.Api var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.canOpen, var2.canOpen) ? false : Intrinsics.areEqual(this.requestOpen, var2.requestOpen);
         }
      }
   }
}
