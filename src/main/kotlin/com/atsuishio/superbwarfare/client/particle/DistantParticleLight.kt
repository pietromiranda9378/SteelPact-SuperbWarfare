package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockAndTintGetter

public class DistantParticleLight {
   private final var previous: Int?

   public fun sample(level: ClientLevel, x: Double, y: Double, z: Double): Int {
      val position: BlockPos = BlockPos.containing(x, y, z)
      if (level.isLoaded(position)) {
         this.previous = LevelRenderer.getLightColor(level as BlockAndTintGetter, position)
      }

      return if (this.previous != null) this.previous else (if (level.dimensionType().hasSkyLight()) LightTexture.pack(0, 15) else LightTexture.pack(8, 0))
   }
}
