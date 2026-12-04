package com.atsuishio.superbwarfare.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ChaffBurstParticle extends TextureSheetParticle {
   @NotNull
   public static final ChaffBurstParticle.Companion Companion = new ChaffBurstParticle.Companion(null);
   private final float phase;
   private final Vector3f fan;
   private float strength;
   @NotNull
   private static final Pair<Float, Float>[] CORNERS;

   public ChaffBurstParticle(@NotNull ClientLevel level, double x, double y, double z, double vx, double vy, double vz, @NotNull SpriteSet sprites) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(sprites, "sprites");
      super(level, x, y, z);
      this.phase = super.random.nextFloat() * (float) (Math.PI * 2);
      Vector3f it = new Vector3f((float)vx, (float)vy, (float)vz);
      int $i$a$-let-ChaffBurstParticle$fan$1 = 0;
      this.fan = it.lengthSquared() < 1.0E-4F ? it.set(1.0F, 0.0F, 0.0F) : it.normalize();
      this.strength = 1.0F;
      super.lifetime = 54;
      super.hasPhysics = false;
      super.xd = vx;
      super.yd = vy;
      super.zd = vz;
      super.friction = 0.93F;
      super.gravity = 0.018F;
      this.setSize(9.0F, 9.0F);
      this.pickSprite(sprites);
   }

   public final float getStrength() {
      return this.strength;
   }

   public final void setStrength(float var1) {
      this.strength = <set-?>;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return SoftParticleRenderType.INSTANCE;
   }

   public void render(@NotNull VertexConsumer buffer, @NotNull Camera camera, float partialTicks) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      Intrinsics.checkNotNullParameter(camera, "camera");
      float t = super.age + partialTicks;
      float progress = RangesKt.coerceIn(t / super.lifetime, 0.0F, 1.0F);
      float spread = (1.0F - (float)Math.exp(-t * 0.1F)) * (2.0F + this.strength * 1.6F);
      Vector3f center = new Vector3f(
         (float)(Mth.lerp(partialTicks, super.xo, super.x) - camera.getPosition().x),
         (float)(Mth.lerp(partialTicks, super.yo, super.y) - camera.getPosition().y),
         (float)(Mth.lerp(partialTicks, super.zo, super.z) - camera.getPosition().z)
      );
      float fade = (float)Math.pow(1.0F - progress, 1.15F);
      float u = (this.getU0() + this.getU1()) * 0.5F;
      float v = (this.getV0() + this.getV1()) * 0.5F;
      byte var11 = 32;

      for (int var12 = 0; var12 < var11; var12++) {
         int $i$a$-repeat-ChaffBurstParticle$render$1 = 0;
         float angle = this.phase + var12 * 2.399963F;
         float radial = 0.22F + var12 % 8 / 8.5F;
         Vector3f offset = new Vector3f(
               (float)Math.cos(angle) * spread * radial, (float)Math.sin(angle) * spread * radial, (float)Math.sin(angle * 1.7F) * spread * 0.65F
            )
            .add((Vector3fc)new Vector3f((Vector3fc)this.fan).mul(spread * 0.75F))
            .add((Vector3fc)center);
         float tumble = this.phase + var12 * 1.1F + t * (0.16F + var12 % 5 * 0.04F);
         float glint = 0.52F + 0.48F * Math.abs((float)Math.sin(tumble * 2.1F));
         float width = 0.024F + 0.046F * Math.abs((float)Math.cos(tumble));
         float length = 0.2F + var12 % 6 * 0.05F;
         Quaternionf rotation = new Quaternionf((Quaternionfc)camera.rotation()).rotateZ(tumble);
         Pair[] var23 = CORNERS;
         int var24 = 0;

         for (int var25 = var23.length; var24 < var25; var24++) {
            Pair var26 = var23[var24];
            float sx = ((Number)var26.component1()).floatValue();
            float sy = ((Number)var26.component2()).floatValue();
            Vector3f point = new Vector3f(sx * width, sy * length, 0.0F).rotate((Quaternionfc)rotation).add((Vector3fc)offset);
            buffer.vertex(point.x, point.y, point.z).uv(u, v).color(0.88F * glint, 0.91F * glint, 0.95F * glint, fade).uv2(15728880).endVertex();
         }
      }
   }

   static {
      Pair[] var0 = new Pair[]{TuplesKt.to(-1.0F, -1.0F), TuplesKt.to(-1.0F, 1.0F), TuplesKt.to(1.0F, 1.0F), TuplesKt.to(1.0F, -1.0F)};
      CORNERS = var0;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Provider implements ParticleProvider<SimpleParticleType> {
      @NotNull
      private final SpriteSet sprites;

      public Provider(@NotNull SpriteSet sprites) {
         Intrinsics.checkNotNullParameter(sprites, "sprites");
         super();
         this.sprites = sprites;
      }

      @NotNull
      public Particle createParticle(
         @NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double vx, double vy, double vz
      ) {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(level, "level");
         return (Particle)(new ChaffBurstParticle(level, x, y, z, vx, vy, vz, this.sprites));
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((SimpleParticleType)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
