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
public open class CannonMuzzleFlareParticle protected constructor(world: ClientLevel,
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
   fade: Float,
   animationSpeed: Int,
   sizeAdd: Float
) : TextureSheetParticle(world, x, y, z) {
   private final val spriteSet: SpriteSet

   public final var fade: Float
      internal set

   public final var animationSpeed: Int
      internal set

   public final var sizeAdd: Float
      internal set

   init {
      this.spriteSet = spriteSet
      FxLights.flash(x, y, z, 9.0, 13.0, 3.0)
      this.setSize(0.35F, 0.35F)
      this.quadSize *= 11.0F
      this.lifetime = Math.max(1, life + this.random.nextInt(1))
      this.gravity = -0.05F
      this.hasPhysics = false
      this.xd = vx * 0.6
      this.yd = vy * 0.6
      this.zd = vz * 0.6
      this.setSpriteFromAge(this.spriteSet)
      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.roll = Math.random().toFloat() * 0.03141593F
      this.fade = fade
      this.animationSpeed = animationSpeed
      this.sizeAdd = sizeAdd
   }

   public open fun getLightColor(partialTick: Float): Int {
      return 15728880
   }

   public open fun getRenderType(): ParticleRenderType {
      return SoftParticleRenderType.INSTANCE
   }

   public open fun tick() {
      super.tick()
      if (!this.removed) {
         this.setSprite(this.spriteSet.get(RangesKt.coerceIn(this.age / this.animationSpeed % 12 + 1, 0, 12), 12))
      }

      this.quadSize = this.quadSize + this.sizeAdd
      this.alpha = this.alpha * this.fade
      this.rCol *= 0.93F
      this.gCol *= 0.93F
      this.bCol *= 0.93F
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider(spriteSet: SpriteSet) : ParticleProvider<CannonMuzzleFlareOption> {
      private final val spriteSet: SpriteSet

      init {
         this.spriteSet = spriteSet
      }

      public open fun createParticle(
         pType: CannonMuzzleFlareOption,
         pLevel: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle {
         return (
            CannonMuzzleFlareParticle(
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
               pType.getFade(),
               pType.getAnimationSpeed(),
               pType.getSizeAdd()
            )
         ) as Particle
      }
   }
}
