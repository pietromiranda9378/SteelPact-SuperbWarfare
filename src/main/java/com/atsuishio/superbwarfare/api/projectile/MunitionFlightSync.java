package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.MunitionFlightMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class MunitionFlightSync {
   @NotNull
   public static final MunitionFlightSync INSTANCE = new MunitionFlightSync();
   @NotNull
   private static final Set<FastThrowableProjectile> pending;

   private MunitionFlightSync() {
   }

   @JvmStatic
   public static final void queue(@NotNull FastThrowableProjectile projectile) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      if (!projectile.isRemoved() && projectile.level() instanceof ServerLevel) {
         pending.add(projectile);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_tick_1(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !pending.isEmpty()) {
         MinecraftServer var10000 = ServerLifecycleHooks.getCurrentServer();
         if (var10000 != null) {
            int stamp = var10000.getTickCount();
            List batch = CollectionsKt.toList(pending);
            pending.clear();

            for (FastThrowableProjectile projectile : (java.lang.Iterable<FastThrowableProjectile>)(batch)) {
               if (!projectile.isRemoved() && projectile.level() instanceof ServerLevel) {
                  NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "projectile.flight_state", 0, 0, 0, 0, 0L, 62, null);
                  MinecraftUtil.sendPacketToTrackingThis((Entity)projectile, MunitionFlightMessage.Companion.of(projectile, stamp));
               }
            }
         }
      }
   }

   static {
      Set var10000 = Collections.newSetFromMap(new WeakHashMap());
      Intrinsics.checkNotNullExpressionValue(var10000, "newSetFromMap(...)");
      pending = var10000;
   }
}
