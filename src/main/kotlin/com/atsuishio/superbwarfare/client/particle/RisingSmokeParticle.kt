package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.SimpleParticleType
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class RisingSmokeParticle protected constructor(world: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   vx: Double,
   vy: Double,
   vz: Double,
   spriteSet: SpriteSet
) : TextureSheetParticle(world, x, y, z) {
   private final val spriteSet: SpriteSet

   init {
      this.spriteSet = spriteSet
      this.scale(3.0F)
      this.setSize(0.25F, 0.25F)
      this.lifetime = this.random.nextInt(20) + 60
      this.gravity = -0.2F
      this.xd = vx * 0.8
      this.yd = vy * 0.8
      this.zd = vz * 0.8
      this.alpha = 0.7F
      this.setSpriteFromAge(this.spriteSet)
   }

   public open fun getRenderType(): ParticleRenderType {
      return SoftParticleRenderType.INSTANCE
   }

   public open fun tick() {
      super.tick()
      this.alpha *= 0.98F
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(Math.min(this.age / 2 + 1, 8), 8))
      }
   }

   public companion object {
      public fun provider(spriteSet: SpriteSet): com.atsuishio.superbwarfare.client.particle.RisingSmokeParticle.RisingSmokeParticleProvider {
         return RisingSmokeParticle.RisingSmokeParticleProvider(spriteSet)
      }
   }

   public class RisingSmokeParticleProvider(spriteSet: SpriteSet) : ParticleProvider<SimpleParticleType> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         typeIn: SimpleParticleType,
         worldIn: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return (RisingSmokeParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet)) as Particle
      }
   }
}
