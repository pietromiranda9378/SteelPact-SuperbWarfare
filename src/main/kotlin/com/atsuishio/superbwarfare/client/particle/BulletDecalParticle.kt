package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f

public class BulletDecalParticle @JvmOverloads  public constructor(level: ClientLevel,
   x: Double,
   y: Double,
   z: Double,
   direction: Direction,
   pos: BlockPos,
   rCol: Float = 0.0F,
   gCol: Float = 0.0F,
   bCol: Float = 0.0F
) : TextureSheetParticle(level, x, y, z) {
   private final val direction: Direction
   private final val pos: BlockPos
   private final var uOffset: Int
   private final var vOffset: Int
   private final var textureDensity: Float
   private final var attachedTo: BlockState?

   init {
      this.setSprite(this.getSprite(pos))
      this.direction = direction
      this.pos = pos
      this.lifetime = 200
      this.hasPhysics = false
      this.gravity = 0.0F
      this.quadSize = 0.05F
      if (this.shouldRemove()) {
         this.remove()
      }

      this.rCol = rCol
      this.gCol = gCol
      this.bCol = bCol
      this.alpha = 0.9F
   }

   protected open fun setSprite(sprite: TextureAtlasSprite) {
      super.setSprite(sprite)
      this.uOffset = this.random.nextInt(16)
      this.vOffset = this.random.nextInt(16)
      this.textureDensity = (sprite.getU1() - sprite.getU0()) / 16.0F
   }

   private fun getSprite(pos: BlockPos): TextureAtlasSprite {
      val clientLevel: ClientLevel = MinecraftUtil.getClientLevel()
      if (clientLevel != null) {
         val var4: TextureAtlasSprite = MinecraftUtil.getMc()
            .getBlockRenderer()
            .getBlockModelShaper()
            .getTexture(clientLevel.getBlockState(pos), clientLevel as Level, pos)
         return var4
      } else {
         val var10000: Any = MinecraftUtil.getMc().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MissingTextureAtlasSprite.getLocation())
         return var10000 as TextureAtlasSprite
      }
   }

   protected open fun getU0(): Float {
      return this.sprite.getU0() + this.uOffset * this.textureDensity
   }

   protected open fun getV0(): Float {
      return this.sprite.getV0() + this.vOffset * this.textureDensity
   }

   protected open fun getU1(): Float {
      return this.getU0() + this.textureDensity
   }

   protected open fun getV1(): Float {
      return this.getV0() + this.textureDensity
   }

   public open fun tick() {
      super.tick()
      if (this.shouldRemove()) {
         this.remove()
      }
   }

   public open fun render(buffer: VertexConsumer, renderInfo: Camera, partialTicks: Float) {
      val view: Vec3 = renderInfo.getPosition()
      val particleX: Float = (float)(Mth.lerp(partialTicks.toDouble(), this.xo, this.x) - view.x())
      val particleY: Float = (float)(Mth.lerp(partialTicks.toDouble(), this.yo, this.y) - view.y())
      val particleZ: Float = (float)(Mth.lerp(partialTicks.toDouble(), this.zo, this.z) - view.z())
      val quaternion: Quaternionf = this.direction.getRotation()
      val points: Array<Vector3f> = new Vector3f[]{
         Vector3f(-1.0F, 0.01F, -1.0F), Vector3f(-1.0F, 0.01F, 1.0F), Vector3f(1.0F, 0.01F, 1.0F), Vector3f(1.0F, 0.01F, -1.0F)
      }
      val var25: Float = this.getQuadSize(partialTicks)

      for (int i = 0; i < 4; i++) {
         val u1: Vector3f = points[u0]
         points[u0].rotate(quaternion as Quaternionfc)
         u1.mul(var25)
         u1.add(particleX, particleY, particleZ)
      }

      val var26: Float = this.getU0()
      val var27: Float = this.getU1()
      val v0: Float = this.getV0()
      val v1: Float = this.getV1()
      val light: Int = Math.max(15 - this.age / 2, 0)
      val colorPercent: Float = light / 15.0F
      val red: Float = this.rCol * (light / 15.0F)
      val green: Float = this.gCol * (light / 15.0F)
      val blue: Float = this.bCol * colorPercent
      val threshold: Double = 0.98 * this.lifetime
      val alphaFade: Float = this.alpha * (1.0F - (float)(Math.max(this.age.toDouble() - 0.98 * this.lifetime.toDouble(), 0.0) / (this.lifetime - threshold)))
      buffer.vertex(points.toDouble()[0].x(), points.toDouble()[0].y(), points.toDouble()[0].z())
         .uv(var27, v1)
         .color(red, green, blue, alphaFade)
         .uv2(15728880)
         .endVertex()
      buffer.vertex(points.toDouble()[1].x(), points.toDouble()[1].y(), points.toDouble()[1].z())
         .uv(var27, v0)
         .color(red, green, blue, alphaFade)
         .uv2(15728880)
         .endVertex()
      buffer.vertex(points.toDouble()[2].x(), points.toDouble()[2].y(), points.toDouble()[2].z())
         .uv(var26, v0)
         .color(red, green, blue, alphaFade)
         .uv2(15728880)
         .endVertex()
      buffer.vertex(points.toDouble()[3].x(), points.toDouble()[3].y(), points.toDouble()[3].z())
         .uv(var26, v1)
         .color(red, green, blue, alphaFade)
         .uv2(15728880)
         .endVertex()
   }

   private fun shouldRemove(): Boolean {
      val blockState: BlockState = this.level.getBlockState(this.pos)
      if (blockState === this.attachedTo) {
         return false
      } else if (blockState.isAir()) {
         return true
      } else {
         val shape: VoxelShape = blockState.getCollisionShape(this.level as BlockGetter, this.pos)
         if (shape.isEmpty()) {
            return true
         } else {
            val detached: Boolean = !shape.bounds()
               .move(this.pos)
               .intersects(this.x - 0.1, this.y - 0.1, this.z - 0.1, this.x + 0.1, this.y + 0.1, this.z + 0.1)
            if (!detached) {
               this.attachedTo = blockState
            }

            return detached
         }
      }
   }

   public open fun getRenderType(): ParticleRenderType {
      val var10000: ParticleRenderType = ParticleRenderType.TERRAIN_SHEET
      return var10000
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos, rCol: Float, gCol: Float) {
      this(level, x, y, z, direction, pos, rCol, gCol, 0.0F, 256, null)
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos, rCol: Float) {
      this(level, x, y, z, direction, pos, rCol, 0.0F, 0.0F, 384, null)
   }

   @JvmOverloads
   fun BulletDecalParticle(level: ClientLevel, x: Double, y: Double, z: Double, direction: Direction, pos: BlockPos) {
      this(level, x, y, z, direction, pos, 0.0F, 0.0F, 0.0F, 448, null)
   }

   @OnlyIn(Dist.CLIENT)
   public class Provider : ParticleProvider<BulletDecalOption> {
      public open fun createParticle(
         option: BulletDecalOption,
         world: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         pXSpeed: Double,
         pYSpeed: Double,
         pZSpeed: Double
      ): BulletDecalParticle {
         return BulletDecalParticle(world, x, y, z, option.getDirection(), option.getPos(), option.getRed(), option.getGreen(), option.getBlue())
      }
   }
}
