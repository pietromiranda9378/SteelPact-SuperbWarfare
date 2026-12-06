package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import java.util.Arrays;
import java.util.Locale;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FarFlightPauseReport {
   @NotNull
   public static final FarFlightPauseReport INSTANCE = new FarFlightPauseReport();
   private static final long EVERY_NS = 10000000000L;
   private static int moved;
   private static int back;
   private static int inside;
   private static double worstBack;
   @NotNull
   private static String worstLabel = "";
   private static int inPlace;
   private static long lastNs = Long.MIN_VALUE;

   private FarFlightPauseReport() {
   }

   @JvmStatic
   public static final void paused(@NotNull Entity entity, @NotNull Vec3 from, @NotNull Vec3 to, @NotNull Vec3 velocity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      double distance = from.distanceTo(to);
      if (distance < 1.0E-6) {
         int var22 = inPlace++;
      } else {
         boolean backwards = to.subtract(from).dot(velocity) < 0.0;
         Minecraft minecraft = Minecraft.getInstance();
         Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
         double cameraDistance = camera.distanceTo(from);
         double renderBlocks = minecraft.options.getEffectiveRenderDistance() * 16.0;
         double dx = from.x - camera.x;
         double dz = from.z - camera.z;
         boolean insideRender = Math.sqrt(dx * dx + dz * dz) <= renderBlocks;
         String var10000 = EntityType.getKey(entity.getType()).toString();
         Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
         String type = var10000;
         int now = moved++;
         if (insideRender) {
            now = inside++;
         }

         if (backwards) {
            now = back++;
            if (distance >= worstBack) {
               worstBack = distance;
               String var10001 = entity.getStringUUID();
               String var25 = "%.1f";
               Locale var20 = Locale.ROOT;
               Object[] var21 = new Object[]{cameraDistance};
               String var10002 = String.format(var20, var25, Arrays.copyOf(var21, var21.length));
               Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
               worstLabel = type + " " + var10001 + " " + var10002 + " blocks from the camera";
            }
         }

         Logger var33 = Mod.LOGGER;
         Integer var34 = entity.getId();
         String var10003 = entity.getStringUUID();
         String var26 = "%.3f";
         Locale var29 = Locale.ROOT;
         Object[] var31 = new Object[]{distance};
         String var10005 = String.format(var29, var26, Arrays.copyOf(var31, var31.length));
         Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
         Boolean var10006 = backwards;
         String var27 = "%.1f";
         var29 = Locale.ROOT;
         var31 = new Object[]{cameraDistance};
         String var10007 = String.format(var29, var27, Arrays.copyOf(var31, var31.length));
         Intrinsics.checkNotNullExpressionValue(var10007, "format(...)");
         var33.debug(
            "[SBW PROJECTILE] Far-flight pause move: id={} uuid={} type={} moved={} backwards={} camera_distance={} inside_render_distance={} render_blocks={} game_time={} ns={}",
            var34,
            var10003,
            type,
            var10005,
            var10006,
            var10007,
            insideRender,
            renderBlocks,
            entity.level().getGameTime(),
            System.nanoTime()
         );
         long nowx = System.nanoTime();
         if (lastNs == Long.MIN_VALUE || nowx - lastNs >= 10000000000L) {
            INSTANCE.log(nowx, "");
         }
      }
   }

   private final void log(long now, String suffix) {
      lastNs = now;
      Logger var10000 = Mod.LOGGER;
      String var10001 = "[SBW PROJECTILE] Far-flight pause moved {} client round(s) to the server's held state ({} back along their flight, max {} blocks: {}; {} inside the render distance); {} paused where they were{}";
      Integer var10002 = moved;
      Integer var10003 = back;
      String var4 = "%.2f";
      Locale var5 = Locale.ROOT;
      Object[] var6 = new Object[]{Math.max(0.0, worstBack)};
      String var10004 = String.format(var5, var4, Arrays.copyOf(var6, var6.length));
      Intrinsics.checkNotNullExpressionValue(var10004, "format(...)");
      CharSequence var13 = worstLabel;
      Object var10005;
      if (var13.length() == 0) {
         String var11 = var10004;
         Integer var10 = var10003;
         Integer var9 = var10002;
         String var8 = "[SBW PROJECTILE] Far-flight pause moved {} client round(s) to the server's held state ({} back along their flight, max {} blocks: {}; {} inside the render distance); {} paused where they were{}";
         Logger var7 = var10000;
         int $i$a$_ifEmpty_FarFlightPauseReport$log$1 = 0;
         String var12 = "none";
         var10000 = var7;
         var10001 = var8;
         var10002 = var9;
         var10003 = var10;
         var10004 = var11;
         var10005 = var12;
      } else {
         var10005 = var13;
      }

      var10000.warn(var10001, var10002, var10003, var10004, var10005, inside, inPlace, suffix);
      moved = 0;
      back = 0;
      inside = 0;
      worstBack = 0.0;
      worstLabel = "";
      inPlace = 0;
   }

   @SubscribeEvent
   public static void __sub_loggedOut_1(@NotNull LoggingOut event) {
      INSTANCE.loggedOut(event);
   }

   public final void loggedOut(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (moved > 0 || inPlace > 0) {
         this.log(System.nanoTime(), " (logged at disconnect)");
      }

      lastNs = Long.MIN_VALUE;
   }
}
