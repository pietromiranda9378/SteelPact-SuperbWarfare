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
public open class FireStarParticle protected constructor(world: ClientLevel,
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
      this.setSize(0.35F, 0.35F)
      this.quadSize *= 0.75F
      this.lifetime = Math.max(1, 40 + (this.random.nextInt(40) - 20))
      this.gravity = 1.0F
      this.hasPhysics = true
      this.xd = vx * 0.98
      this.yd = vy * 0.98
      this.zd = vz * 0.98
      this.setSpriteFromAge(this.spriteSet)
   }

   public open fun getLightColor(partialTick: Float): Int {
      return 15728880
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_LIT
      return var10000
   }

   public open fun tick() {
      super.tick()
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(this.age / 2 % 8 + 1, 8))
      }
   }

   public companion object {
      public fun provider(spriteSet: SpriteSet): com.atsuishio.superbwarfare.client.particle.FireStarParticle.FireStarParticleProvider {
         return FireStarParticle.FireStarParticleProvider(spriteSet)
      }
   }

   public class FireStarParticleProvider(spriteSet: SpriteSet) : ParticleProvider<SimpleParticleType> {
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
      ): Particle? {
         return null
      }
   }
}
