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
public open class CustomCloudParticle protected constructor(world: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   vx: Double,
   vy: Double,
   vz: Double,
   spriteSet: SpriteSet,
   rCol: Float,
   gCol: Float,
   bCol: Float,
   life: Int,
   size: Float,
   gravity: Float,
   cooldown: Boolean,
   light: Boolean
) : TextureSheetParticle(world, x, y, z) {
   private final val spriteSet: SpriteSet

   protected final var cooldown: Boolean
      internal set

   protected final var light: Boolean
      internal set

   private final val distantLight: DistantParticleLight

   init {
      this.spriteSet = spriteSet
      this.distantLight = DistantParticleLight()
      this.setSize(0.4F, 0.4F)
      this.quadSize *= size
      this.lifetime = Math.max(1, life + (this.random.nextInt(life) - (int)(0.1 * life.toDouble())))
      this.gravity = gravity
      this.hasPhysics = false
      this.xd = vx * 0.01
      this.yd = vy * 0.01
      this.zd = vz * 0.01
      this.setSpriteFromAge(this.spriteSet)
      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.cooldown = cooldown
      this.light = light
   }

   public open fun getLightColor(partialTick: Float): Int {
      val var10000: DistantParticleLight = this.distantLight
      val var10001: ClientLevel = this.level
      return if (this.light) 15728880 else var10000.sample(var10001, this.x, this.y + 1.toDouble(), this.z)
   }

   public open fun getRenderType(): ParticleRenderType {
      return if (this.light) SoftGlowParticleRenderType.INSTANCE else SoftParticleRenderType.INSTANCE
   }

   public open fun tick() {
      super.tick()
      if (this.cooldown) {
         this.rCol *= 0.985F
         this.gCol *= 0.985F
         this.bCol *= 0.985F
      }

      if (!this.removed) {
         this.setSprite(this.spriteSet.get(Math.min(this.age / 8 + 1, 8), 8))
      }

      if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
         this.alpha = 1 - this.age.toFloat() / this.lifetime
      } else {
         this.remove()
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<CustomCloudOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CustomCloudOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return (
            CustomCloudParticle(
               pLevel,
               x,
               y,
               z,
               xSpeed,
               ySpeed,
               zSpeed,
               this.spriteSet,
               pType.getRed(),
               pType.getGreen(),
               pType.getBlue(),
               pType.getLife(),
               pType.getSize(),
               pType.getGravity(),
               pType.getCooldown(),
               pType.getLight()
            )
         ) as Particle
      }
   }
}
