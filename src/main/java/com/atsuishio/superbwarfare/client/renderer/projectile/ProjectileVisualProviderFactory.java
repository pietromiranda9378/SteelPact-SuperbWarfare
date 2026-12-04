package com.atsuishio.superbwarfare.client.renderer.projectile;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.jetbrains.annotations.NotNull;

public interface ProjectileVisualProviderFactory {
   @NotNull
   ProjectileVisualProvider create(@NotNull Context var1);
}
