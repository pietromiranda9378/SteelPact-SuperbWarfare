package com.atsuishio.superbwarfare.api.projectile;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ProjectileProfilePolicy {
   @Nullable
   ProjectilePresentationPatch presentation(@NotNull ProjectilePresentationInput var1);

   boolean roundMatches(@NotNull ProjectileRoundQuery var1, @NotNull ResourceLocation var2);

   @NotNull
   ProjectileTerrainDecision terrain(@NotNull ProjectileTerrainInput var1);
}
