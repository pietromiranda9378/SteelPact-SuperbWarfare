package com.atsuishio.superbwarfare.tools.blast;

import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileHitReceipts;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class StruckVehicles {
   @NotNull
   public static final StruckVehicles INSTANCE = new StruckVehicles();
   @NotNull
   private static final String KEY = "SbwStruckVehicles";
   private static final int MAX = 16;

   private StruckVehicles() {
   }

   @JvmStatic
   public static final void mark(@Nullable Entity munition, @Nullable Entity vehicle) {
      mark(munition, vehicle, Double.POSITIVE_INFINITY);
   }

   @JvmStatic
   public static final void mark(@Nullable Entity munition, @Nullable Entity vehicle, double damage) {
      if (munition != null && vehicle != null && !munition.level().isClientSide) {
         CompoundTag data = munition.getPersistentData();
         CompoundTag set = data.getCompound("SbwStruckVehicles");
         String key = vehicle.getStringUUID();
         if (set.contains(key) || set.size() < 16) {
            double amount = !Double.isNaN(damage) && !(damage < 0.0) ? damage : 0.0;
            double previous = set.contains(key) ? set.getDouble(key) : 0.0;
            set.putDouble(key, Math.max(previous, amount));
            data.put("SbwStruckVehicles", (Tag)set);
         }
      }
   }

   @JvmStatic
   public static final boolean struck(@Nullable Entity munition, @NotNull Entity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      return directDamage(munition, vehicle) != null;
   }

   @JvmStatic
   @Nullable
   public static final Double directDamage(@Nullable Entity munition, @NotNull Entity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (munition != null) {
         CompoundTag var10000 = munition.getPersistentData();
         if (var10000 != null) {
            CompoundTag data = var10000;
            if (data.contains("SbwStruckVehicles", 10)) {
               CompoundTag set = data.getCompound("SbwStruckVehicles");
               if (set.contains(vehicle.getStringUUID())) {
                  return set.getDouble(vehicle.getStringUUID());
               }
            }

            AircraftProjectileHitReceipts var4 = AircraftProjectileHitReceipts.INSTANCE;
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            if (var4.contains(data, var10002)) {
               return Double.POSITIVE_INFINITY;
            }

            return null;
         }
      }

      return null;
   }

   @JvmStatic
   public static final double remainingBlast(double blastDamage, @Nullable Double direct) {
      return direct == null ? blastDamage : Math.max(0.0, blastDamage - direct);
   }
}
