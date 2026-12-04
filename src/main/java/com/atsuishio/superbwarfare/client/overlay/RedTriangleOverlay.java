package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class RedTriangleOverlay extends CommonOverlay {
   @NotNull
   public static final RedTriangleOverlay INSTANCE = new RedTriangleOverlay();
   @NotNull
   private static final ResourceLocation TRIANGLE = Mod.Companion.loc("textures/overlay/rpg/red_triangle.png");

   private RedTriangleOverlay() {
      super("red_triangle");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      Entity vehicle = $this$render.getPlayer().getVehicle();
      if (!(vehicle instanceof VehicleEntity) || !((VehicleEntity)vehicle).banHand((LivingEntity)$this$render.getPlayer())) {
         ItemStack stack = $this$render.getPlayer().getMainHandItem();
         if (stack.is((Item)ModItems.RPG.get())) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            if (GunData.Companion.from$default(var10000, stack, null, 2, null).selectedAmmoType.get() == 0) {
               Entity var12 = SeekTool.seekLivingEntity((Entity)$this$render.getPlayer(), 128.0, 6.0);
               if (var12 == null) {
                  return;
               }

               Entity idf = var12;
               double distance = idf.position().distanceTo($this$render.getCameraPos());
               Vec3 pos = new Vec3(
                  Mth.lerp($this$render.getPartialTick(), idf.xo, idf.getX()),
                  Mth.lerp($this$render.getPartialTick(), idf.yo + idf.getEyeHeight() + 0.5 + 0.07 * distance, idf.getEyeY() + 0.5 + 0.07 * distance),
                  Mth.lerp($this$render.getPartialTick(), idf.zo, idf.getZ())
               );
               Vec3 point = VectorToolKt.worldToScreen(pos);
               poseStack.pushPose();
               float x = (float)point.x;
               float y = (float)point.y;
               RenderHelper.blit(poseStack, TRIANGLE, x - 4, y - 4, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F, -65536);
               RenderSystem.depthMask(true);
               RenderSystem.defaultBlendFunc();
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               poseStack.popPose();
            }
         }
      }
   }
}
