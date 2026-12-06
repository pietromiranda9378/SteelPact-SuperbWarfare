package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleHudScaleController {
   @NotNull
   public static final VehicleHudScaleController INSTANCE = new VehicleHudScaleController();
   private static boolean owned;
   private static boolean manualOverride;
   private static int forcedScale = 2;
   @Nullable
   private static UUID sessionPlayer;
   @Nullable
   private static UUID sessionVehicle;
   @Nullable
   private static Object sessionLevel;
   private static boolean sessionEntryWasOne;

   private VehicleHudScaleController() {
   }

   public final void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player == null) {
         this.reset();
      } else {
         this.sync((Player)player);
      }
   }

   public final void sync(@Nullable Player player) {
      Minecraft minecraft = Minecraft.getInstance();
      Entity eligible = player != null ? player.getVehicle() : null;
      VehicleEntity vehicle = eligible instanceof VehicleEntity ? (VehicleEntity)eligible : null;
      boolean eligiblex = player != null && !player.isSpectator() && !player.isDeadOrDying() && vehicle != null;
      if (!eligiblex) {
         this.reset();
      } else {
         Level level;
         boolean var11;
         label82: {
            label81: {
               Intrinsics.checkNotNull(player);
               level = player.level();
               if (sessionPlayer != null) {
                  if (!Intrinsics.areEqual(sessionPlayer, player.getUUID())) {
                     break label81;
                  }

                  UUID var10000 = sessionVehicle;
                  Intrinsics.checkNotNull(vehicle);
                  if (!Intrinsics.areEqual(var10000, vehicle.getUUID()) || sessionLevel != level) {
                     break label81;
                  }
               }

               var11 = false;
               break label82;
            }

            var11 = true;
         }

         boolean contextChanged = var11;
         if (contextChanged) {
            Intrinsics.checkNotNull(minecraft);
            this.release(minecraft);
            manualOverride = false;
            sessionPlayer = null;
            sessionVehicle = null;
            sessionLevel = null;
            sessionEntryWasOne = false;
         }

         if (sessionPlayer == null) {
            sessionPlayer = player.getUUID();
            Intrinsics.checkNotNull(vehicle);
            sessionVehicle = vehicle.getUUID();
            sessionLevel = level;
            Integer var12 = (Integer)minecraft.options.guiScale().get();
            byte var7 = 1;
            sessionEntryWasOne = var12 != null && var12 == var7;
         }

         if (!owned) {
            if (sessionEntryWasOne && !manualOverride) {
               Integer var15 = (Integer)minecraft.options.guiScale().get();
               byte var10 = 1;
               if (var15 != null && var15 == var10) {
                  forcedScale = 2;
                  minecraft.options.guiScale().set(forcedScale);
                  owned = true;
               } else {
                  manualOverride = true;
               }
            }
         } else {
            Integer var14 = (Integer)minecraft.options.guiScale().get();
            int var9 = forcedScale;
            if (var14 == null || var14 != var9) {
               owned = false;
               manualOverride = true;
            }
         }
      }
   }

   public final void reset() {
      Minecraft var10001 = Minecraft.getInstance();
      Intrinsics.checkNotNullExpressionValue(var10001, "getInstance(...)");
      this.release(var10001);
      owned = false;
      manualOverride = false;
      sessionPlayer = null;
      sessionVehicle = null;
      sessionLevel = null;
      sessionEntryWasOne = false;
   }

   private final void release(Minecraft minecraft) {
      if (owned) {
         Integer var10000 = (Integer)minecraft.options.guiScale().get();
         int var2 = forcedScale;
         if (var10000 != null && var10000 == var2) {
            minecraft.options.guiScale().set(1);
         }
      }

      owned = false;
   }
}
