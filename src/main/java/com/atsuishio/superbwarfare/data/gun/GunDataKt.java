package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.item.gun.GunItem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GunDataKt {
   public static final boolean isGunItem(@NotNull ItemStack $this$isGunItem) {
      Intrinsics.checkNotNullParameter($this$isGunItem, "<this>");
      return $this$isGunItem.getItem() instanceof GunItem;
   }

   @Nullable
   public static final GunData toGunData(@NotNull ItemStack $this$toGunData) {
      Intrinsics.checkNotNullParameter($this$toGunData, "<this>");
      return isGunItem($this$toGunData) ? GunData.Companion.from$default(GunData.Companion, $this$toGunData, null, 2, null) : null;
   }
}
