package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.MunitionFlightPlayback;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class MunitionFlightClient {
   @NotNull
   public static final MunitionFlightClient INSTANCE = new MunitionFlightClient();
   @NotNull
   private static final WeakHashMap<FastThrowableProjectile, MunitionFlightPlayback> flights = new WeakHashMap<>();

   private MunitionFlightClient() {
   }

   public final void accept(@NotNull FastThrowableProjectile entity, @NotNull MunitionFlightPlayback.Sample sample) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(sample, "sample");
      if (!ClientProjectileTerrainImpacts.ended((Entity)entity)) {
         Map $this$getOrPut$iv = flights;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(entity);
         Object var10000;
         if (value$iv == null) {
            int $i$a$_getOrPut_MunitionFlightClient$accept$1 = 0;
            Object answer$iv = new MunitionFlightPlayback();
            $this$getOrPut$iv.put(entity, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         ((MunitionFlightPlayback)var10000).offer(sample);
      }
   }

   @JvmStatic
   public static final boolean playing(@NotNull FastThrowableProjectile entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      MunitionFlightPlayback var10000 = flights.get(entity);
      return var10000 != null ? var10000.active() : false;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !flights.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level == null) {
            flights.clear();
         } else if (!mc.isPaused()) {
            Iterator iterator = flights.entrySet().iterator();

            while (iterator.hasNext()) {
               Object var10000 = iterator.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               Entry var5 = (Entry)var10000;
               FastThrowableProjectile entity = (FastThrowableProjectile)var5.getKey();
               MunitionFlightPlayback playback = (MunitionFlightPlayback)var5.getValue();
               if (!entity.isRemoved() && entity.level() == level) {
                  Intrinsics.checkNotNull(entity);
                  if (!ClientProjectileTerrainImpacts.ended((Entity)entity)) {
                     if (FarProjectilePlayback.pausedVelocity((Entity)entity) != null) {
                        playback.reset();
                     } else {
                        var10000 = playback.advance();
                        if (var10000 != null) {
                           MunitionFlightPlayback.State state = (MunitionFlightPlayback.State)var10000;
                           entity.setPos(state.getPosition());
                           entity.setDeltaMovement(state.getVelocity());
                           entity.setYRot(state.getYRot());
                           entity.setXRot(state.getXRot());
                           ClientProjectileTerrainImpacts.presented((Entity)entity);
                        }
                     }
                     continue;
                  }
               }

               iterator.remove();
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_left_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.left(event);
   }

   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel().isClientSide) {
         Entity var2 = event.getEntity();
         FastThrowableProjectile var10000 = var2 instanceof FastThrowableProjectile ? (FastThrowableProjectile)var2 : null;
         if ((var2 instanceof FastThrowableProjectile ? (FastThrowableProjectile)var2 : null) != null) {
            FastThrowableProjectile var6 = var10000;
            WeakHashMap var3 = flights;
            int $i$a$_let_MunitionFlightClient$left$1 = 0;
            MunitionFlightPlayback var7 = (MunitionFlightPlayback)var3.remove(var6);
         }
      }
   }
}
