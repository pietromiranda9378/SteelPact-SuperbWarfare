package com.atsuishio.superbwarfare.item.misc;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class FiringParametersItemKt {
   @NotNull
   public static final FiringParametersItem.Parameters getFiringParameters(@NotNull ItemStack $this$firingParameters) {
      Intrinsics.checkNotNullParameter($this$firingParameters, "<this>");
      CompoundTag var10000 = $this$firingParameters.getTag();
      if (var10000 == null) {
         return new FiringParametersItem.Parameters(null, 1, null);
      } else {
         CompoundTag tag = var10000;
         int x = tag.getInt("TargetX");
         int y = tag.getInt("TargetY");
         int z = tag.getInt("TargetZ");
         int radius = tag.getInt("Radius");
         boolean isDepressed = tag.getBoolean("IsDepressed");
         return new FiringParametersItem.Parameters(new BlockPos(x, y, z), radius, isDepressed);
      }
   }

   public static final void setFiringParameters(@NotNull ItemStack $this$firingParameters, @NotNull FiringParametersItem.Parameters value) {
      Intrinsics.checkNotNullParameter($this$firingParameters, "<this>");
      Intrinsics.checkNotNullParameter(value, "value");
      CompoundTag tag = $this$firingParameters.getOrCreateTag();
      tag.putInt("TargetX", value.pos().getX());
      tag.putInt("TargetY", value.pos().getY());
      tag.putInt("TargetZ", value.pos().getZ());
      tag.putInt("Radius", value.radius());
      tag.putBoolean("IsDepressed", value.isDepressed());
   }
}
