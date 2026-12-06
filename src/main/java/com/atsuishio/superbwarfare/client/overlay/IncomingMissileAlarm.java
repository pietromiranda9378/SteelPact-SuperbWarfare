package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class IncomingMissileAlarm {
   @NotNull
   public static final IncomingMissileAlarm INSTANCE = new IncomingMissileAlarm();
   private static final int BEEP_TICKS = 20;
   private static final float VOLUME = 0.35F;
   private static int ticks;

   private IncomingMissileAlarm() {
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         Entity var5 = player != null ? player.getVehicle() : null;
         VehicleEntity vehicle = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
         if (!mc.isPaused() && player != null && vehicle != null && player.isAlive() && (vehicle.getIncomingMissileWarning() & 1) != 0) {
            if (ticks % 20 == 0) {
               mc.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)ModSounds.MISSILE_WARNING.get(), 1.15F, 0.35F));
            }

            int var6 = ticks++;
         } else {
            ticks = 0;
         }
      }
   }
}
