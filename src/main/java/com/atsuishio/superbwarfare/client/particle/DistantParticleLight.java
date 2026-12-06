package com.atsuishio.superbwarfare.client.particle;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DistantParticleLight {
   @Nullable
   private Integer previous;

   public final int sample(@NotNull ClientLevel level, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(level, "level");
      BlockPos position = BlockPos.containing(x, y, z);
      if (level.isLoaded(position)) {
         this.previous = LevelRenderer.getLightColor((BlockAndTintGetter)level, position);
      }

      return this.previous != null ? this.previous : (level.dimensionType().hasSkyLight() ? LightTexture.pack(0, 15) : LightTexture.pack(8, 0));
   }
}
