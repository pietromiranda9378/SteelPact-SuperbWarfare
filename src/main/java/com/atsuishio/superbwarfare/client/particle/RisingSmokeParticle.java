package com.atsuishio.superbwarfare.client.particle;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class RisingSmokeParticle extends TextureSheetParticle {
   @NotNull
   public static final RisingSmokeParticle.Companion Companion = new RisingSmokeParticle.Companion(null);
   @NotNull
   private final SpriteSet spriteSet;

   protected RisingSmokeParticle(@NotNull ClientLevel world, double x, double y, double z, double vx, double vy, double vz, @NotNull SpriteSet spriteSet) {
      super(world, x, y, z);
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
      this.spriteSet = spriteSet;
      this.scale(3.0F);
      this.setSize(0.25F, 0.25F);
      super.lifetime = super.random.nextInt(20) + 60;
      super.gravity = -0.2F;
      super.xd = vx * 0.8;
      super.yd = vy * 0.8;
      super.zd = vz * 0.8;
      super.alpha = 0.7F;
      this.setSpriteFromAge(this.spriteSet);
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return SoftParticleRenderType.INSTANCE;
   }

   public void tick() {
      super.tick();
      super.alpha *= 0.98F;
      if (!super.removed) {
         this.setSprite(this.spriteSet.get(Math.min(super.age / 2 + 1, 8), 8));
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final RisingSmokeParticle.RisingSmokeParticleProvider provider(@NotNull SpriteSet spriteSet) {
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         return new RisingSmokeParticle.RisingSmokeParticleProvider(spriteSet);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class RisingSmokeParticleProvider implements ParticleProvider<SimpleParticleType> {
      @NotNull
      private final SpriteSet spriteSet;

      public RisingSmokeParticleProvider(@NotNull SpriteSet spriteSet) {
         super();
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         this.spriteSet = spriteSet;
      }

      @NotNull
      public Particle createParticle(
         @NotNull SimpleParticleType typeIn, @NotNull ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(typeIn, "typeIn");
         Intrinsics.checkNotNullParameter(worldIn, "worldIn");
         return (Particle)(new RisingSmokeParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet));
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((SimpleParticleType)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
