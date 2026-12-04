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
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class FireStarParticle extends TextureSheetParticle {
   @NotNull
   public static final FireStarParticle.Companion Companion = new FireStarParticle.Companion(null);
   @NotNull
   private final SpriteSet spriteSet;

   protected FireStarParticle(@NotNull ClientLevel world, double x, double y, double z, double vx, double vy, double vz, @NotNull SpriteSet spriteSet) {
      super(world, x, y, z);
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
      this.spriteSet = spriteSet;
      this.setSize(0.35F, 0.35F);
      super.quadSize *= 0.75F;
      super.lifetime = Math.max(1, 40 + (super.random.nextInt(40) - 20));
      super.gravity = 1.0F;
      super.hasPhysics = true;
      super.xd = vx * 0.98;
      super.yd = vy * 0.98;
      super.zd = vz * 0.98;
      this.setSpriteFromAge(this.spriteSet);
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      ParticleRenderType var10000 = ParticleRenderType.PARTICLE_SHEET_LIT;
      Intrinsics.checkNotNullExpressionValue(ParticleRenderType.PARTICLE_SHEET_LIT, "PARTICLE_SHEET_LIT");
      return var10000;
   }

   public void tick() {
      super.tick();
      if (!super.removed) {
         this.setSprite(this.spriteSet.get(super.age / 2 % 8 + 1, 8));
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final FireStarParticle.FireStarParticleProvider provider(@NotNull SpriteSet spriteSet) {
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         return new FireStarParticle.FireStarParticleProvider(spriteSet);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class FireStarParticleProvider implements ParticleProvider<SimpleParticleType> {
      @NotNull
      private final SpriteSet spriteSet;

      public FireStarParticleProvider(@NotNull SpriteSet spriteSet) {
         super();
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         this.spriteSet = spriteSet;
      }

      @Nullable
      public Particle createParticle(
         @NotNull SimpleParticleType typeIn, @NotNull ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(typeIn, "typeIn");
         Intrinsics.checkNotNullParameter(worldIn, "worldIn");
         return null;
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((SimpleParticleType)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
