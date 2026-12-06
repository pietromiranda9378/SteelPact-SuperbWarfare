package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.client.overlay.weapon.FixedWingHudMetrics;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleWeaponRuntimeKt;
import java.util.Collection;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftLandingGearWarningClient {
   @NotNull
   public static final AircraftLandingGearWarningClient INSTANCE = new AircraftLandingGearWarningClient();
   @NotNull
   private static final AircraftLandingGearWarningPolicy policy = new AircraftLandingGearWarningPolicy();
   @Nullable
   private static Object level;
   @Nullable
   private static VehicleEntity vehicle;

   private AircraftLandingGearWarningClient() {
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
         VehicleEntity var10000;
         if (player == null) {
            var10000 = null;
         } else {
            Entity var6 = player.getVehicle();
            var10000 = var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null;
            if ((var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null) != null) {
               boolean var20 = false;
               label96: {
                  VehicleEntity _veh = var10000;
                  VehicleEntity it = _veh;
                  int $i$a$_takeIf_AircraftLandingGearWarningClient$tick$current$1 = 0;
                  if (player.isAlive()
                     && !player.isSpectator()
                     && _veh.isAlive()
                     && !_veh.isRemoved()
                     && !_veh.isWreck()
                     && _veh.level() == mc.level
                     && _veh.getSeatIndex((Entity)player) == 0
                     && _veh.getNthEntity(0) == player
                     && _veh.hasFixedWingLandingGear()) {
                     var $this$any$iv = _veh.getWeaponIds(0);
                     int $i$f$any = 0;
                     boolean var19;
                     if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                        var19 = false;
                     } else {
                        label111: {
                           for (Object element$iv : $this$any$iv) {
                              String id = (String)element$iv;
                              int $i$a$_any_AircraftLandingGearWarningClient$tick$current$1$1 = 0;
                              GunData var18 = it.getGunData(id);
                              if (var18 != null ? var18.get(GunProp.REQUIRES_RETRACTED_LANDING_GEAR) : false) {
                                 var19 = true;
                                 break label111;
                              }
                           }

                           var19 = false;
                        }
                     }

                     if (var19) {
                        var20 = true;
                        break label96;
                     }
                  }

                  var20 = false;
               }

               var10000 = var20 ? var10000 : null;
            } else {
               var10000 = null;
            }
         }

         VehicleEntity current = var10000;
         if (level != mc.level || vehicle != current) {
            policy.reset();
            level = mc.level;
            vehicle = current;
         }

         if (current != null && player != null && !mc.isPaused()) {
            Double var21 = FixedWingHudMetrics.INSTANCE.speedKmh(current.getVehicleFlightPresentationSnapshot(1.0F));
            double speed = var21 != null ? var21 : current.getAbsoluteSpeed() * 72.0;
            boolean retracted = VehicleWeaponRuntimeKt.permitsLandingGearShot(true, current.getGearUp(), current.getSynchedGearRot());
            if (policy.update(current, retracted, speed)) {
               player.displayClientMessage((Component)Component.literal("Warning: gear down! You cannot fire until the gear is retracted!"), true);
               mc.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 1.0F));
            }
         }
      }
   }
}
