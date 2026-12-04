package com.atsuishio.superbwarfare.client.particle;

import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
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
public class CannonMuzzleFlareParticle extends TextureSheetParticle {
   @NotNull
   private final SpriteSet spriteSet;
   private float fade;
   private int animationSpeed;
   private float sizeAdd;

   protected CannonMuzzleFlareParticle(
      @NotNull ClientLevel world,
      double x,
      double y,
      double z,
      double vx,
      double vy,
      double vz,
      @NotNull SpriteSet spriteSet,
      float rCol,
      float gCol,
      float bCol,
      int life,
      float fade,
      int animationSpeed,
      float sizeAdd
   ) {
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      FxLights.flash(x, y, z, 9.0, 13.0, 3.0);
      this.setSize(0.35F, 0.35F);
      super.quadSize *= 11.0F;
      super.lifetime = Math.max(1, life + super.random.nextInt(1));
      super.gravity = -0.05F;
      super.hasPhysics = false;
      super.xd = vx * 0.6;
      super.yd = vy * 0.6;
      super.zd = vz * 0.6;
      this.setSpriteFromAge(this.spriteSet);
      super.rCol = rCol;
      super.gCol = gCol;
      super.bCol = bCol;
      super.roll = (float)Math.random() * 0.03141593F;
      this.fade = fade;
      this.animationSpeed = animationSpeed;
      this.sizeAdd = sizeAdd;
   }

   public final float getFade() {
      return this.fade;
   }

   public final void setFade(float var1) {
      this.fade = <set-?>;
   }

   public final int getAnimationSpeed() {
      return this.animationSpeed;
   }

   public final void setAnimationSpeed(int var1) {
      this.animationSpeed = <set-?>;
   }

   public final float getSizeAdd() {
      return this.sizeAdd;
   }

   public final void setSizeAdd(float var1) {
      this.sizeAdd = <set-?>;
   }

   public int getLightColor(float partialTick) {
      return 15728880;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return SoftParticleRenderType.INSTANCE;
   }

   public void tick() {
      super.tick();
      if (!super.removed) {
         this.setSprite(this.spriteSet.get(RangesKt.coerceIn(super.age / this.animationSpeed % 12 + 1, 0, 12), 12));
      }

      super.quadSize = super.quadSize + this.sizeAdd;
      super.alpha = super.alpha * this.fade;
      super.rCol *= 0.93F;
      super.gCol *= 0.93F;
      super.bCol *= 0.93F;
   }

   @OnlyIn(Dist.CLIENT)
      public static final class Provider implements ParticleProvider<CannonMuzzleFlareOption> {
      @NotNull
      private final SpriteSet spriteSet;

      public Provider(@NotNull SpriteSet spriteSet) {
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         super();
         this.spriteSet = spriteSet;
      }

      @NotNull
      public Particle createParticle(
         @NotNull CannonMuzzleFlareOption pType, @NotNull ClientLevel pLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(pType, "pType");
         Intrinsics.checkNotNullParameter(pLevel, "pLevel");
         return (Particle)(
            new CannonMuzzleFlareParticle(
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
         );
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((CannonMuzzleFlareOption)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
