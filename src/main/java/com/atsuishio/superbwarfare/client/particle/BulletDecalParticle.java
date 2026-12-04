package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class BulletDecalParticle extends TextureSheetParticle {
   @NotNull
   private final Direction direction;
   @NotNull
   private final BlockPos pos;
   private int uOffset;
   private int vOffset;
   private float textureDensity;
   @Nullable
   private BlockState attachedTo;

   @JvmOverloads
   public BulletDecalParticle(
      @NotNull ClientLevel level, double x, double y, double z, @NotNull Direction direction, @NotNull BlockPos pos, float rCol, float gCol, float bCol
   ) {
      super(level, x, y, z);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.setSprite(this.getSprite(pos));
      this.direction = direction;
      this.pos = pos;
      super.lifetime = 200;
      super.hasPhysics = false;
      super.gravity = 0.0F;
      super.quadSize = 0.05F;
      if (this.shouldRemove()) {
         this.remove();
      }

      super.rCol = rCol;
      super.gCol = gCol;
      super.bCol = bCol;
      super.alpha = 0.9F;
   }

   // $VF: synthetic method
   public BulletDecalParticle(
      ClientLevel var1,
      double var2,
      double var4,
      double var6,
      Direction var8,
      BlockPos var9,
      float var10,
      float var11,
      float var12,
      int var13,
      DefaultConstructorMarker var14
   ) {
      if ((var13 & 64) != 0) {
         var10 = 0.0F;
      }

      if ((var13 & 128) != 0) {
         var11 = 0.0F;
      }

      if ((var13 & 256) != 0) {
         var12 = 0.0F;
      }

      this(var1, var2, var4, var6, var8, var9, var10, var11, var12);
   }

   protected void setSprite(@NotNull TextureAtlasSprite sprite) {
      Intrinsics.checkNotNullParameter(sprite, "sprite");
      super.setSprite(sprite);
      this.uOffset = super.random.nextInt(16);
      this.vOffset = super.random.nextInt(16);
      this.textureDensity = (sprite.getU1() - sprite.getU0()) / 16.0F;
   }

   private final TextureAtlasSprite getSprite(BlockPos pos) {
      ClientLevel clientLevel = MinecraftUtil.getClientLevel();
      if (clientLevel != null) {
         BlockState state = clientLevel.getBlockState(pos);
         TextureAtlasSprite var4 = MinecraftUtil.getMc().getBlockRenderer().getBlockModelShaper().getTexture(state, (Level)clientLevel, pos);
         Intrinsics.checkNotNullExpressionValue(var4, "getTexture(...)");
         return var4;
      } else {
         Object var10000 = MinecraftUtil.getMc().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MissingTextureAtlasSprite.getLocation());
         Intrinsics.checkNotNullExpressionValue(var10000, "apply(...)");
         return (TextureAtlasSprite)var10000;
      }
   }

   protected float getU0() {
      return super.sprite.getU0() + this.uOffset * this.textureDensity;
   }

   protected float getV0() {
      return super.sprite.getV0() + this.vOffset * this.textureDensity;
   }

   protected float getU1() {
      return this.getU0() + this.textureDensity;
   }

   protected float getV1() {
      return this.getV0() + this.textureDensity;
   }

   public void tick() {
      super.tick();
      if (this.shouldRemove()) {
         this.remove();
      }
   }

   public void render(@NotNull VertexConsumer buffer, @NotNull Camera renderInfo, float partialTicks) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      Intrinsics.checkNotNullParameter(renderInfo, "renderInfo");
      Vec3 view = renderInfo.getPosition();
      float particleX = (float)(Mth.lerp(partialTicks, super.xo, super.x) - view.x());
      float particleY = (float)(Mth.lerp(partialTicks, super.yo, super.y) - view.y());
      float particleZ = (float)(Mth.lerp(partialTicks, super.zo, super.z) - view.z());
      Quaternionf quaternion = this.direction.getRotation();
      Vector3f[] scale = new Vector3f[]{
         new Vector3f(-1.0F, 0.01F, -1.0F), new Vector3f(-1.0F, 0.01F, 1.0F), new Vector3f(1.0F, 0.01F, 1.0F), new Vector3f(1.0F, 0.01F, -1.0F)
      };
      Vector3f[] points = scale;
      float scalex = this.getQuadSize(partialTicks);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = points[i];
         vector3f.rotate((Quaternionfc)quaternion);
         vector3f.mul(scalex);
         vector3f.add(particleX, particleY, particleZ);
      }

      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      int light = Math.max(15 - super.age / 2, 0);
      int lightColor = 15728880;
      float colorPercent = light / 15.0F;
      float red = super.rCol * colorPercent;
      float green = super.gCol * colorPercent;
      float blue = super.bCol * colorPercent;
      double threshold = 0.98 * super.lifetime;
      float fade = 1.0F - (float)(Math.max(super.age - threshold, 0.0) / (super.lifetime - threshold));
      float alphaFade = super.alpha * fade;
      buffer.vertex(points[0].x(), points[0].y(), points[0].z()).uv(u1, v1).color(red, green, blue, alphaFade).uv2(lightColor).endVertex();
      buffer.vertex(points[1].x(), points[1].y(), points[1].z()).uv(u1, v0).color(red, green, blue, alphaFade).uv2(lightColor).endVertex();
      buffer.vertex(points[2].x(), points[2].y(), points[2].z()).uv(u0, v0).color(red, green, blue, alphaFade).uv2(lightColor).endVertex();
      buffer.vertex(points[3].x(), points[3].y(), points[3].z()).uv(u0, v1).color(red, green, blue, alphaFade).uv2(lightColor).endVertex();
   }

   private final boolean shouldRemove() {
      BlockState blockState = super.level.getBlockState(this.pos);
      if (blockState == this.attachedTo) {
         return false;
      } else if (blockState.isAir()) {
         return true;
      } else {
         VoxelShape shape = blockState.getCollisionShape((BlockGetter)super.level, this.pos);
         if (shape.isEmpty()) {
            return true;
         } else {
            AABB baseBlockBoundingBox = shape.bounds();
            AABB blockBoundingBox = baseBlockBoundingBox.move(this.pos);
            boolean detached = !blockBoundingBox.intersects(super.x - 0.1, super.y - 0.1, super.z - 0.1, super.x + 0.1, super.y + 0.1, super.z + 0.1);
            if (!detached) {
               this.attachedTo = blockState;
            }

            return detached;
         }
      }
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      ParticleRenderType var10000 = ParticleRenderType.TERRAIN_SHEET;
      Intrinsics.checkNotNullExpressionValue(ParticleRenderType.TERRAIN_SHEET, "TERRAIN_SHEET");
      return var10000;
   }

   @JvmOverloads
   public BulletDecalParticle(
      @NotNull ClientLevel level, double x, double y, double z, @NotNull Direction direction, @NotNull BlockPos pos, float rCol, float gCol
   ) {
      this(level, x, y, z, direction, pos, rCol, gCol, 0.0F, 256, null);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(pos, "pos");
   }

   @JvmOverloads
   public BulletDecalParticle(@NotNull ClientLevel level, double x, double y, double z, @NotNull Direction direction, @NotNull BlockPos pos, float rCol) {
      this(level, x, y, z, direction, pos, rCol, 0.0F, 0.0F, 384, null);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(pos, "pos");
   }

   @JvmOverloads
   public BulletDecalParticle(@NotNull ClientLevel level, double x, double y, double z, @NotNull Direction direction, @NotNull BlockPos pos) {
      this(level, x, y, z, direction, pos, 0.0F, 0.0F, 0.0F, 448, null);
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Intrinsics.checkNotNullParameter(pos, "pos");
   }

   @OnlyIn(Dist.CLIENT)
      public static final class Provider implements ParticleProvider<BulletDecalOption> {
      @NotNull
      public BulletDecalParticle createParticle(
         @NotNull BulletDecalOption option, @NotNull ClientLevel world, double x, double y, double z, double pXSpeed, double pYSpeed, double pZSpeed
      ) {
         Intrinsics.checkNotNullParameter(option, "option");
         Intrinsics.checkNotNullParameter(world, "world");
         return new BulletDecalParticle(world, x, y, z, option.getDirection(), option.getPos(), option.getRed(), option.getGreen(), option.getBlue());
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return (Particle)this.createParticle((BulletDecalOption)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
