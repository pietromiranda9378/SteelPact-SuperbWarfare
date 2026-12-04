package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import org.jetbrains.annotations.NotNull;

public interface ProjectileTrailProvider {
   boolean emit(@NotNull FastThrowableProjectile var1, @NotNull ProjectileTrailKind var2);
}
