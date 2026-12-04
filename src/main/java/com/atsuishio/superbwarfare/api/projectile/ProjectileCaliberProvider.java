package com.atsuishio.superbwarfare.api.projectile;

import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ProjectileCaliberProvider {
   @Nullable
   Double caliberMillimetres(@NotNull Projectile var1);
}
