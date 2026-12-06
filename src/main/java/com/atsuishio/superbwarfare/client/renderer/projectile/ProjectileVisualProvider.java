package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface ProjectileVisualProvider {
   boolean render(@NotNull Entity var1, float var2, float var3, @NotNull PoseStack var4, @NotNull MultiBufferSource var5, int var6);
}
