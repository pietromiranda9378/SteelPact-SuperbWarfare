package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class CustomSmokeParticle protected constructor(level: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   vx: Double,
   vy: Double,
   vz: Double,
   spriteSet: SpriteSet,
   rCol: Float,
   gCol: Float,
   bCol: Float
) : TextureSheetParticle(level, x, y, z) {
   private final val spriteSet: SpriteSet

   init {
      this.spriteSet = spriteSet
      this.setSize(0.4F, 0.4F)
      this.quadSize *= 10.0F
      this.lifetime = this.random.nextInt(200) + 600
      this.gravity = 0.001F
      this.hasPhysics = true
      this.xd = vx * 0.5
      this.yd = vy * 0.5
      this.zd = vz * 0.5
      this.setSpriteFromAge(this.spriteSet)
      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
   }

   public open fun getRenderType(): ParticleRenderType {
      return SoftParticleRenderType.INSTANCE
   }

   public open fun tick() {
      super.tick()
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(Math.min(this.age / 8 + 1, 8), 8))
      }

      if (this.age++ >= this.lifetime || this.alpha <= 0.0F) {
         this.remove()
      } else if (this.age >= this.lifetime - 60 && this.alpha > 0.01F) {
         this.alpha -= 0.015F
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<CustomSmokeOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CustomSmokeOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return (CustomSmokeParticle(pLevel, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet, pType.getRed(), pType.getGreen(), pType.getBlue())) as Particle
      }
   }
}
