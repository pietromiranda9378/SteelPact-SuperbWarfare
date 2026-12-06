package com.atsuishio.superbwarfare.client.renderer.special;

import com.atsuishio.superbwarfare.block.ContainerBlock;
import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity;
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class ContainerBlockPreview {
   @NotNull
   public static final ContainerBlockPreview INSTANCE = new ContainerBlockPreview();

   private ContainerBlockPreview() {
   }

   @SubscribeEvent
   public static void __sub_render_1(@NotNull RenderLevelStageEvent event) {
      INSTANCE.render(event);
   }

   public final void render(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_TRANSLUCENT_BLOCKS)) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            ItemStack item = player.getMainHandItem();
            if (item.is(ModTags.Items.TOOLS_CROWBAR)) {
               Level level = player.level();
               Vec3 look = player.getLookAngle();
               int distance = 32;
               Vec3 start = player.position().add(0.0, player.getEyeHeight(), 0.0);
               Vec3 end = player.position().add(look.x * distance, look.y * distance + player.getEyeHeight(), look.z * distance);
               ClipContext context = new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, (Entity)player);
               BlockHitResult result = player.level().clip(context);
               if (result.getType() != Type.MISS) {
                  BlockEntity blockEntity = level.getBlockEntity(result.getBlockPos());
                  if (blockEntity instanceof ContainerBlockEntity) {
                     if (((ContainerBlockEntity)blockEntity).entityType != null) {
                        EntityType entityType = ((ContainerBlockEntity)blockEntity).entityType;
                        CompoundTag entityTag = ((ContainerBlockEntity)blockEntity).entityTag;
                        Entity entity = entityType.create(level);
                        if (entity != null && entityTag != null) {
                           entity.load(entityTag);
                        }

                        int w = (int)(entityType.getDimensions().width / 2 + 1);
                        int h = (int)(entityType.getDimensions().height + 1);
                        if (entity != null) {
                           w = (int)(entity.getType().getDimensions().width / 2 + 1);
                           h = (int)(entity.getType().getDimensions().height + 1);
                        }

                        if (w != 0 && h != 0) {
                           PoseStack poseStack = event.getPoseStack();
                           poseStack.pushPose();
                           BlockPos pos = ((ContainerBlockEntity)blockEntity).getBlockPos();
                           Vec3 view = MinecraftUtil.getMc().gameRenderer.getMainCamera().getPosition();
                           poseStack.translate(pos.getX() - view.x, pos.getY() - view.y + 1, pos.getZ() - view.z);
                           AABB aabb = new AABB(pos).inflate(w, 0.0, w).expandTowards(0.0, h - 1, 0.0).move(0.0, -1.0, 0.0);
                           float startX = (float)aabb.minX - 0.001F - pos.getX();
                           float startY = (float)aabb.minY - 0.001F - pos.getY();
                           float startZ = (float)aabb.minZ - 0.001F - pos.getZ();
                           float endX = (float)aabb.maxX + 0.001F - pos.getX();
                           float endY = (float)aabb.maxY + 0.001F - pos.getY();
                           float endZ = (float)aabb.maxZ + 0.001F - pos.getZ();
                           ContainerBlock.Companion var34 = ContainerBlock.Companion;
                           Intrinsics.checkNotNull(level);
                           Intrinsics.checkNotNull(pos);
                           boolean hasEnoughSpace = var34.canOpen(level, pos, entityType, entityTag);
                           int red = hasEnoughSpace ? 0 : 1;
                           int green = 1 - red;
                           float blue = 0.0F;
                           float alpha = 0.2F;
                           VertexConsumer builder = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(ModRenderTypes.BLOCK_OVERLAY);
                           Matrix4f m4f = poseStack.last().pose();
                           builder.vertex(m4f, startX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, endY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, startZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, endX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           builder.vertex(m4f, startX, startY, endZ).color(red, green, blue, alpha).endVertex();
                           poseStack.popPose();
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
