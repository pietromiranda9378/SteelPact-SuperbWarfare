package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

public final class VehicleComponentHealthPersistenceKt {
   public static final float componentHealthOrDefault(@NotNull CompoundTag tag, @NotNull String healthKey, @NotNull String damagedKey, float maximum) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(healthKey, "healthKey");
      Intrinsics.checkNotNullParameter(damagedKey, "damagedKey");
      return tag.contains(healthKey) ? tag.getFloat(healthKey) : (tag.getBoolean(damagedKey) ? 0.0F : maximum);
   }
}
