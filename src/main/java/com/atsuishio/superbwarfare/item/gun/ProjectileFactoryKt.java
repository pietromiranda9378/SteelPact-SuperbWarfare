package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileFactoryKt {
   @Nullable
   public static final ResourceLocation resolvedProfileId(@NotNull ProjectileInfo $this$resolvedProfileId) {
      Intrinsics.checkNotNullParameter($this$resolvedProfileId, "<this>");
      ResourceLocation var10000 = $this$resolvedProfileId.getProfile();
      if (var10000 == null) {
         ProjectileInfo var1 = CustomData.LAUNCHABLE_ENTITY.get(StringsKt.trim($this$resolvedProfileId.getItemId()).toString());
         var10000 = var1 != null ? var1.getProfile() : null;
      }

      return var10000;
   }
}
