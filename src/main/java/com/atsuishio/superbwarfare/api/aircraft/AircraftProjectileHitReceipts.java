package com.atsuishio.superbwarfare.api.aircraft;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;

public final class AircraftProjectileHitReceipts {
   @NotNull
   public static final AircraftProjectileHitReceipts INSTANCE = new AircraftProjectileHitReceipts();
   @NotNull
   public static final String KEY = "SBWAircraftProjectileHits";
   public static final int MAX_TARGETS = 64;

   private AircraftProjectileHitReceipts() {
   }

   public final boolean contains(@NotNull CompoundTag data, @NotNull UUID target) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(target, "target");
      if (!data.contains("SBWAircraftProjectileHits")) {
         return false;
      } else if (!data.contains("SBWAircraftProjectileHits", 10)) {
         return true;
      } else {
         CompoundTag receipts = data.getCompound("SBWAircraftProjectileHits");
         return receipts.contains(target.toString()) || receipts.size() >= 64;
      }
   }

   public final boolean claim(@NotNull CompoundTag data, @NotNull UUID target) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(target, "target");
      if (this.contains(data, target)) {
         return false;
      } else {
         CompoundTag receipts = data.getCompound("SBWAircraftProjectileHits");
         receipts.putBoolean(target.toString(), true);
         data.put("SBWAircraftProjectileHits", (Tag)receipts);
         return true;
      }
   }
}
