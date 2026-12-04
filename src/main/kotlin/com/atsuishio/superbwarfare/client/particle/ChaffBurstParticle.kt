package com.atsuishio.superbwarfare.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.util.Mth
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f
import org.joml.Vector3fc

public class ChaffBurstParticle(level: ClientLevel, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double, sprites: SpriteSet) : TextureSheetParticle(
      level, x, y, z
   ) {
   private final val phase: Float = this.random.nextFloat() * (Math.PI * 2).toFloat()
   private final val fan: Vector3f

   public final var strength: Float
      internal set

   init {
      val it: Vector3f = Vector3f(vx.toFloat(), vy.toFloat(), vz.toFloat())
      this.fan = if (it.lengthSquared() < 1.0E-4F) it.set(1.0F, 0.0F, 0.0F) else it.normalize()
      this.strength = 1.0F
      this.lifetime = 54
      this.hasPhysics = false
      this.xd = vx
      this.yd = vy
      this.zd = vz
      this.friction = 0.93F
      this.gravity = 0.018F
      this.setSize(9.0F, 9.0F)
      this.pickSprite(sprites)
   }

   public open fun getRenderType(): ParticleRenderType {
      return SoftParticleRenderType.INSTANCE
   }

   public open fun render(buffer: VertexConsumer, camera: Camera, partialTicks: Float) {
      val t: Float = this.age + partialTicks
      val progress: Float = RangesKt.coerceIn((this.age.toFloat() + partialTicks) / this.lifetime.toFloat(), 0.0F, 1.0F)
      val spread: Float = (1.0F - Math.exp.toFloat()((-t * 0.1F).toDouble())) * (2.0F + this.strength * 1.6F)
      val center: Vector3f = Vector3f(
         (float)(Mth.lerp(partialTicks.toDouble(), this.xo, this.x) - camera.getPosition().x),
         (float)(Mth.lerp(partialTicks.toDouble(), this.yo, this.y) - camera.getPosition().y),
         (float)(Mth.lerp(partialTicks.toDouble(), this.zo, this.z) - camera.getPosition().z)
      )
      val fade: Float = Math.pow.toFloat()((1.0F - progress).toDouble(), 1.15F.toDouble())
      val u: Float = (this.getU0() + this.getU1()) * 0.5F
      val v: Float = (this.getV0() + this.getV1()) * 0.5F
      val var11: Byte = 32

      for (int var12 = 0; var12 < var11; var12++) {
         val angle: Float = this.phase + var12 * 2.399963F
         val offset: Vector3f = Vector3f(
               Math.cos.toFloat()((double)(this.phase + var12.toFloat() * 2.399963F)) * spread * (0.22F + (var12 % 8).toFloat() / 8.5F),
               Math.sin.toFloat()(angle.toDouble()) * spread * (0.22F + (var12 % 8).toFloat() / 8.5F),
               Math.sin.toFloat()((angle * 1.7F).toDouble()) * spread * 0.65F
            )
            .add(Vector3f(this.fan as Vector3fc).mul(spread * 0.75F) as Vector3fc)
            .add(center as Vector3fc)
         val tumble: Float = this.phase + var12 * 1.1F + t * (0.16F + var12 % 5 * 0.04F)
         val glint: Float = 0.52F
            + 0.48F * Math.abs(Math.sin.toFloat()((double)((this.phase + var12.toFloat() * 1.1F + t * (0.16F + (var12 % 5).toFloat() * 0.04F)) * 2.1F)))
         val width: Float = 0.024F + 0.046F * Math.abs(Math.cos.toFloat()(tumble.toDouble()))
         val length: Float = 0.2F + var12 % 6 * 0.05F
         val rotation: Quaternionf = Quaternionf(camera.rotation() as Quaternionfc).rotateZ(tumble)

         for (Pair var26 : CORNERS) {
            val point: Vector3f = Vector3f(
                  (var26.component1() as java.lang.Number).floatValue() * width, (var26.component2() as java.lang.Number).floatValue() * length, 0.0F
               )
               .rotate(rotation as Quaternionfc)
               .add(offset as Vector3fc)
            buffer.vertex(point.x.toDouble(), point.y.toDouble(), point.z.toDouble())
               .uv(u, v)
               .color(0.88F * glint, 0.91F * glint, 0.95F * glint, fade)
               .uv2(15728880)
               .endVertex()
         }
      }
   }

   public companion object {
      private final val CORNERS: Array<Pair<Float, Float>>
   }

   public class Provider(sprites: SpriteSet) : ParticleProvider<SimpleParticleType> {
      private final val sprites: SpriteSet

      init {
         this.sprites = sprites
      }

      public open fun createParticle(type: SimpleParticleType, level: ClientLevel, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double): Particle {
         return (ChaffBurstParticle(level, x, y, z, vx, vy, vz, this.sprites)) as Particle
      }
   }
}
