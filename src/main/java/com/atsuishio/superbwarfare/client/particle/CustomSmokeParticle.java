package com.atsuishio.superbwarfare.client.particle;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class CustomSmokeParticle extends TextureSheetParticle {
   @NotNull
   private final SpriteSet spriteSet;

   protected CustomSmokeParticle(
      @NotNull ClientLevel level,
      double x,
      double y,
      double z,
      double vx,
      double vy,
      double vz,
      @NotNull SpriteSet spriteSet,
      float rCol,
      float gCol,
      float bCol
   ) {
      super(level, x, y, z);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
      this.spriteSet = spriteSet;
      this.setSize(0.4F, 0.4F);
      super.quadSize *= 10.0F;
      super.lifetime = super.random.nextInt(200) + 600;
      super.gravity = 0.001F;
      super.hasPhysics = true;
      super.xd = vx * 0.5;
      super.yd = vy * 0.5;
      super.zd = vz * 0.5;
      this.setSpriteFromAge(this.spriteSet);
      super.rCol = rCol;
      super.gCol = gCol;
      super.bCol = bCol;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return SoftParticleRenderType.INSTANCE;
   }

   public void tick() {
      super.tick();
      if (!super.removed) {
         this.setSprite(this.spriteSet.get(Math.min(super.age / 8 + 1, 8), 8));
      }

      int var1 = super.age++;
      if (var1 >= super.lifetime || super.alpha <= 0.0F) {
         this.remove();
      } else if (super.age >= super.lifetime - 60 && super.alpha > 0.01F) {
         super.alpha -= 0.015F;
      }
   }

   @OnlyIn(Dist.CLIENT)
      public static final class Provider implements ParticleProvider<CustomSmokeOption> {
      @NotNull
      private final SpriteSet spriteSet;

      public Provider(@NotNull SpriteSet spriteSet) {
         super();
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         this.spriteSet = spriteSet;
      }

      @NotNull
      public Particle createParticle(
         @NotNull CustomSmokeOption pType, @NotNull ClientLevel pLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(pType, "pType");
         Intrinsics.checkNotNullParameter(pLevel, "pLevel");
         return (Particle)(new CustomSmokeParticle(pLevel, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet, pType.getRed(), pType.getGreen(), pType.getBlue()));
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((CustomSmokeOption)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
