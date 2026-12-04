package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class SodayoRocketInfoOverlay extends CommonOverlay {
   @NotNull
   public static final SodayoRocketInfoOverlay INSTANCE = new SodayoRocketInfoOverlay();
   @NotNull
   private static final ItemStack AP = new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_AP.get());
   @NotNull
   private static final ItemStack HE = new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_HE.get());
   @NotNull
   private static final ItemStack CM = new ItemStack((ItemLike)ModItems.MEDIUM_ROCKET_CM.get());

   private SodayoRocketInfoOverlay() {
      super("sodayo_rocket_info");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      PoseStack poseStack = $this$render.getGuiGraphics().pose();
      Entity lookingEntity = TraceTool.findLookingEntity((Entity)$this$render.getPlayer(), $this$render.getPlayer().getEntityReach());
      if (lookingEntity instanceof SodayoPickUpRocketEntity) {
         List items = (List)((SodayoPickUpRocketEntity)lookingEntity).getEntityData().get(SodayoPickUpRocketEntity.LOADED_AMMO);
         int i = 0;

         for (int var6 = ((SodayoPickUpRocketEntity)lookingEntity).barrel.length; i < var6; i++) {
            if (OBB.Companion.getLookingObb((Player)$this$render.getPlayer(), $this$render.getPlayer().getEntityReach())
               == ((SodayoPickUpRocketEntity)lookingEntity).barrel[i]) {
               Object var10000;
               Intrinsics.checkNotNull(var10000);
               int type = ((Number)var10000).intValue();

               items.get(i);
               ItemStack stack = switch (type) {
                  case 0 -> AP;
                  case 1 -> HE;
                  case 2 -> CM;
                  default -> ItemStack.EMPTY;
               };
               Vec3 pos = OBB.Companion.vector3dToVec3(((SodayoPickUpRocketEntity)lookingEntity).barrel[i].center);
               Vec3 point = VectorToolKt.worldToScreen(pos);
               poseStack.pushPose();
               float x = (float)point.x;
               float y = (float)point.y;
               Component component = stack.getHoverName();
               if (stack.isEmpty()) {
                  component = (Component)Component.translatable("tips.superbwarfare.barrel_empty");
                  int width = Minecraft.getInstance().font.width((FormattedText)component);
                  poseStack.translate(x - width / 2.0F, y, 0.0F);
                  $this$render.getGuiGraphics().drawString(Minecraft.getInstance().font, component, 0, 0, -1, false);
               } else {
                  int width = Minecraft.getInstance().font.width((FormattedText)component) + 20;
                  poseStack.pushPose();
                  poseStack.translate(x - width / 2.0F, y, 0.0F);
                  $this$render.getGuiGraphics().renderFakeItem(stack, 0, 0);
                  poseStack.translate(20.0F, 4.0F, 0.0F);
                  $this$render.getGuiGraphics().drawString(Minecraft.getInstance().font, component, 0, 0, -1, false);
               }

               poseStack.popPose();
            }
         }
      }
   }
}
