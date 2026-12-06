package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.send.CycleVehicleWeaponSlotMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.UUID;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleWeaponSlotCycleClient {
   @NotNull
   public static final VehicleWeaponSlotCycleClient INSTANCE = new VehicleWeaponSlotCycleClient();
   @Nullable
   private static ClientPacketListener observedConnection;
   private static long nextSequence;

   private VehicleWeaponSlotCycleClient() {
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean request(@NotNull VehicleWeaponSlot slot, int direction) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      if (direction != -1 && direction != 1) {
         return false;
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player == null) {
            return false;
         } else {
            LocalPlayer player = minecraft.player;
            Entity seatIndex = player.getVehicle();
            VehicleEntity var10000 = seatIndex instanceof VehicleEntity ? (VehicleEntity)seatIndex : null;
            if ((seatIndex instanceof VehicleEntity ? (VehicleEntity)seatIndex : null) == null) {
               return false;
            } else {
               VehicleEntity vehicle = var10000;
               ClientPacketListener var8 = minecraft.getConnection();
               if (var8 == null) {
                  return false;
               } else {
                  ClientPacketListener connection = var8;
                  int seatIndexx = vehicle.getSeatIndex((Entity)player);
                  if (player.isAlive()
                     && !player.isSpectator()
                     && !player.isRemoved()
                     && !vehicle.isRemoved()
                     && !vehicle.isWreck()
                     && vehicle.level() == player.level()
                     && seatIndexx >= 0
                     && vehicle.getNthEntity(seatIndexx) == player) {
                     if (observedConnection != connection) {
                        observedConnection = connection;
                        nextSequence = 0L;
                     }

                     if (nextSequence == Long.MAX_VALUE) {
                        return false;
                     } else {
                        nextSequence++;
                        int var10002 = vehicle.getId();
                        UUID var10003 = vehicle.getUUID();
                        Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
                        ResourceLocation var10004 = vehicle.level().dimension().location();
                        Intrinsics.checkNotNullExpressionValue(var10004, "location(...)");
                        MinecraftUtil.sendPacketToServer(
                           new CycleVehicleWeaponSlotMessage(var10002, var10003, var10004, seatIndexx, slot, nextSequence, direction)
                        );
                        return true;
                     }
                  } else {
                     return false;
                  }
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static boolean request$default(VehicleWeaponSlot var0, int var1, int var2, Object var3) {
      if ((var2 & 2) != 0) {
         var1 = 1;
      }

      return request(var0, var1);
   }

   @JvmStatic
   public static final void clear() {
      observedConnection = null;
      nextSequence = 0L;
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean request(@NotNull VehicleWeaponSlot slot) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      return request$default(slot, 0, 2, null);
   }
}
