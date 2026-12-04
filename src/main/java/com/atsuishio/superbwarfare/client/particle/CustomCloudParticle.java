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
public class CustomCloudParticle extends TextureSheetParticle {
   @NotNull
   private final SpriteSet spriteSet;
   private boolean cooldown;
   private boolean light;
   @NotNull
   private final DistantParticleLight distantLight;

   protected CustomCloudParticle(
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
      float size,
      float gravity,
      boolean cooldown,
      boolean light
   ) {
      Intrinsics.checkNotNullParameter(world, "world");
      Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
      super(world, x, y, z);
      this.spriteSet = spriteSet;
      this.distantLight = new DistantParticleLight();
      this.setSize(0.4F, 0.4F);
      super.quadSize *= size;
      super.lifetime = Math.max(1, life + (super.random.nextInt(life) - (int)(0.1 * life)));
      super.gravity = gravity;
      super.hasPhysics = false;
      super.xd = vx * 0.01;
      super.yd = vy * 0.01;
      super.zd = vz * 0.01;
      this.setSpriteFromAge(this.spriteSet);
      super.rCol = rCol;
      super.gCol = gCol;
      super.bCol = bCol;
      this.cooldown = cooldown;
      this.light = light;
   }

   protected final boolean getCooldown() {
      return this.cooldown;
   }

   protected final void setCooldown(boolean var1) {
      this.cooldown = <set-?>;
   }

   protected final boolean getLight() {
      return this.light;
   }

   protected final void setLight(boolean var1) {
      this.light = <set-?>;
   }

   public int getLightColor(float partialTick) {
      DistantParticleLight var10000 = this.distantLight;
      ClientLevel var10001 = super.level;
      Intrinsics.checkNotNullExpressionValue(super.level, "level");
      int lightLevel = var10000.sample(var10001, super.x, super.y + 1, super.z);
      return this.light ? 15728880 : lightLevel;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return this.light ? SoftGlowParticleRenderType.INSTANCE : SoftParticleRenderType.INSTANCE;
   }

   public void tick() {
      super.tick();
      if (this.cooldown) {
         super.rCol *= 0.985F;
         super.gCol *= 0.985F;
         super.bCol *= 0.985F;
      }

      if (!super.removed) {
         this.setSprite(this.spriteSet.get(Math.min(super.age / 8 + 1, 8), 8));
      }

      int var1 = super.age++;
      if (var1 < super.lifetime && !(super.alpha <= 0.0F)) {
         super.alpha = 1 - (float)super.age / super.lifetime;
      } else {
         this.remove();
      }
   }

   @OnlyIn(Dist.CLIENT)
      public static final class Provider implements ParticleProvider<CustomCloudOption> {
      @NotNull
      private final SpriteSet spriteSet;

      public Provider(@NotNull SpriteSet spriteSet) {
         Intrinsics.checkNotNullParameter(spriteSet, "spriteSet");
         super();
         this.spriteSet = spriteSet;
      }

      @NotNull
      public Particle createParticle(
         @NotNull CustomCloudOption pType, @NotNull ClientLevel pLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(pType, "pType");
         Intrinsics.checkNotNullParameter(pLevel, "pLevel");
         return (Particle)(
            new CustomCloudParticle(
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
         );
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((CustomCloudOption)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
