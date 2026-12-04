package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.Mod
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.particles.SimpleParticleType
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object BlastSprites {
   public const val FIREBALL_FRAMES: Int = 8
   public const val SOOT_FRAMES: Int = 6
   public const val PUFF_FILL: Double = 1.35
   private final var fireballSet: SpriteSet?
   private final var sootSet: SpriteSet?
   private final var shockwaveSet: SpriteSet?
   private final var warned: Boolean
   private final val NONE: ParticleProvider<SimpleParticleType> = BlastSprites::NONE$lambda$0

   public fun fireball(set: SpriteSet): ParticleProvider<SimpleParticleType> {
      fireballSet = set
      return NONE
   }

   public fun soot(set: SpriteSet): ParticleProvider<SimpleParticleType> {
      sootSet = set
      return NONE
   }

   public fun shockwave(set: SpriteSet): ParticleProvider<SimpleParticleType> {
      shockwaveSet = set
      return NONE
   }

   public fun fireballFrames(): Array<TextureAtlasSprite>? {
      return this.frames(fireballSet, 8, "blast_fireball")
   }

   public fun sootFrames(): Array<TextureAtlasSprite>? {
      return this.frames(sootSet, 6, "blast_soot")
   }

   public fun glowSprites(): Array<TextureAtlasSprite>? {
      return this.frames(shockwaveSet, 2, "blast_shockwave")
   }

   private fun frames(set: SpriteSet?, count: Int, name: String): Array<TextureAtlasSprite>? {
      if (set == null) {
         if (!warned) {
            warned = true
            Mod.LOGGER.warn("TNT blast sprites '{}' are not registered; blast presentation skipped", name)
         }

         return null
      } else {
         val lifetime: Int = Math.max(1, count - 1)
         var var5: Int = 0

         val var6: Array<TextureAtlasSprite>
         for (var6 = arrayOfNulls<TextureAtlasSprite>(count); var5 < count; var5++) {
            val var10002: TextureAtlasSprite = set.get(var5, lifetime)
            var6[var5] = var10002
         }

         return var6
      }
   }

   @JvmStatic
   fun `NONE$lambda$0`(var0: SimpleParticleType, var1: ClientLevel, var2: Double, var4: Double, var6: Double, var8: Double, var10: Double, var12: Double): Particle {
      return null
   }
}
