package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.flight.PilotIntentFlightStrategy;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentKey;
import com.atsuishio.superbwarfare.network.message.receive.FixedWingPilotIntentStateMessage;
import com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.UUID;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FixedWingPilotIntentClient {
   @NotNull
   public static final FixedWingPilotIntentClient INSTANCE = new FixedWingPilotIntentClient();
   @NotNull
   private static final FixedWingPilotIntentClientStream stream = new FixedWingPilotIntentClientStream();
   @Nullable
   private static ClientPacketListener connection;
   @Nullable
   private static ClientLevel level;
   @Nullable
   private static Player owner;
   @Nullable
   private static VehicleEntity vehicle;
   private static long clientTick;

   private FixedWingPilotIntentClient() {
   }

   @JvmStatic
   @Nullable
   public static final FixedWingPilotIntentClientStream.View activeView(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      return INSTANCE.observe(player) ? stream.view() : null;
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean offer(
      @NotNull Player player, double x, double y, double z, int manualMask, boolean centerAim, @Nullable Float screenRollInput, boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (!INSTANCE.observe(player)) {
         return false;
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.screen == null && minecraft.isWindowActive() && minecraft.mouseHandler.isMouseGrabbed()) {
            return stream.offer(x, y, z, manualMask, centerAim, screenRollInput, minecraft.options.getCameraType().isFirstPerson(), inversionRequested);
         } else {
            stream.releaseManual();
            return false;
         }
      }
   }

   // $VF: synthetic method
   public static boolean offer$default(
      Player var0, double var1, double var3, double var5, int var7, boolean var8, Float var9, boolean var10, int var11, Object var12
   ) {
      if ((var11 & 32) != 0) {
         var8 = false;
      }

      if ((var11 & 64) != 0) {
         var9 = null;
      }

      if ((var11 & 128) != 0) {
         var10 = false;
      }

      return offer(var0, var1, var3, var5, var7, var8, var9, var10);
   }

   @JvmStatic
   public static final void clearScreenGuidance(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (INSTANCE.observe(player)) {
         stream.clearScreenGuidance();
      }
   }

   @JvmStatic
   public static final void releaseManual(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (INSTANCE.observe(player)) {
         stream.releaseManual();
      }
   }

   @JvmStatic
   public static final void accept(@NotNull FixedWingPilotIntentStateMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      LocalPlayer var10000 = Minecraft.getInstance().player;
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (INSTANCE.observe((Player)player)) {
            stream.accept(message);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         int minecraft = (int)(clientTick++);
         Minecraft minecraftx = Minecraft.getInstance();
         LocalPlayer player = minecraftx.player;
         if (player == null) {
            this.observe(null);
         } else if (this.observe((Player)player)) {
            label33:
            if (minecraftx.screen == null && minecraftx.isWindowActive() && minecraftx.mouseHandler.isMouseGrabbed()) {
               if (player.getVehicle() instanceof VehicleEntity) {
                  Player var10000 = (Player)player;
                  Entity var10001 = player.getVehicle();
                  Intrinsics.checkNotNull(var10001, "null cannot be cast to non-null type com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
                  if (VehicleFreeCameraController.hasPresentation(var10000, (VehicleEntity)var10001)) {
                     stream.releaseManual();
                     break label33;
                  }
               }

               stream.setFirstPerson(minecraftx.options.getCameraType().isFirstPerson());
            } else {
               stream.releaseManual();
            }

            FixedWingPilotIntentMessage var7 = stream.nextMessage(clientTick);
            if (var7 != null) {
               Object p0 = var7;
               int $i$a$_let_FixedWingPilotIntentClient$tick$1 = 0;
               MinecraftUtil.sendPacketToServer(p0);
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_mount_2(@NotNull EntityMountEvent event) {
      INSTANCE.mount(event);
   }

   public final void mount(@NotNull EntityMountEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!event.isCanceled() && event.getEntityMounting() == Minecraft.getInstance().player) {
         stream.retire();
      }
   }

   private final boolean observe(Player player) {
      Minecraft minecraft = Minecraft.getInstance();
      if (connection != minecraft.getConnection()) {
         connection = minecraft.getConnection();
         stream.resetConnection();
         level = null;
         owner = null;
         vehicle = null;
         clientTick = 0L;
      }

      Entity eligible = player != null ? player.getVehicle() : null;
      VehicleEntity current = eligible instanceof VehicleEntity ? (VehicleEntity)eligible : null;
      boolean eligiblex = connection != null
         && player != null
         && player == minecraft.player
         && minecraft.level != null
         && ((LocalPlayer)player).level() == minecraft.level
         && ((LocalPlayer)player).isAlive()
         && !((LocalPlayer)player).isRemoved()
         && !((LocalPlayer)player).isSpectator()
         && current != null
         && !current.isRemoved()
         && !current.isWreck()
         && current.level() == minecraft.level
         && current.getSeatIndex((Entity)player) == 0
         && current.getNthEntity(0) == player
         && current.usesPilotIntentSteering()
         && current.resolveVehicleFlightStrategy() instanceof PilotIntentFlightStrategy;
      if (!eligiblex) {
         stream.bind(null);
         level = null;
         owner = null;
         vehicle = null;
         return false;
      } else {
         if (level != minecraft.level || owner != player || vehicle != current) {
            stream.retire();
         }

         level = minecraft.level;
         owner = player;
         vehicle = current;
         FixedWingPilotIntentClientStream var10000 = stream;
         Intrinsics.checkNotNull(player);
         UUID var10003 = ((LocalPlayer)player).getUUID();
         Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
         Intrinsics.checkNotNull(current);
         int var10004 = current.getId();
         UUID var10005 = current.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10005, "getUUID(...)");
         ResourceLocation var10006 = current.level().dimension().location();
         Intrinsics.checkNotNullExpressionValue(var10006, "location(...)");
         var10000.bind(new FixedWingPilotIntentKey(var10003, var10004, var10005, var10006));
         return true;
      }
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean offer(@NotNull Player player, double x, double y, double z, int manualMask, boolean centerAim, @Nullable Float screenRollInput) {
      Intrinsics.checkNotNullParameter(player, "player");
      return offer$default(player, x, y, z, manualMask, centerAim, screenRollInput, false, 128, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean offer(@NotNull Player player, double x, double y, double z, int manualMask, boolean centerAim) {
      Intrinsics.checkNotNullParameter(player, "player");
      return offer$default(player, x, y, z, manualMask, centerAim, null, false, 192, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean offer(@NotNull Player player, double x, double y, double z, int manualMask) {
      Intrinsics.checkNotNullParameter(player, "player");
      return offer$default(player, x, y, z, manualMask, false, null, false, 224, null);
   }
}
