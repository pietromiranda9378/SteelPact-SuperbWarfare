package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.init.ModTags;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class ArmorPlateOverlay extends CommonOverlay {
   @NotNull
   public static final ArmorPlateOverlay INSTANCE = new ArmorPlateOverlay();
   @NotNull
   private static final ResourceLocation ICON = Mod.Companion.loc("textures/overlay/armor_plate/icon.png");
   @NotNull
   private static final ResourceLocation BAR_1 = Mod.Companion.loc("textures/overlay/armor_plate/bar_1.png");
   @NotNull
   private static final ResourceLocation BAR_2 = Mod.Companion.loc("textures/overlay/armor_plate/bar_2.png");
   @NotNull
   private static final ResourceLocation BAR_3 = Mod.Companion.loc("textures/overlay/armor_plate/bar_3.png");
   @NotNull
   private static final ResourceLocation BAR_FRAME_1 = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_1.png");
   @NotNull
   private static final ResourceLocation BAR_FRAME_2 = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_2.png");
   @NotNull
   private static final ResourceLocation BAR_FRAME_3 = Mod.Companion.loc("textures/overlay/armor_plate/bar_frame_3.png");

   private ArmorPlateOverlay() {
      super("armor_plate");
   }

   @Override
   public boolean shouldRender() {
      return super.shouldRender() && (Boolean)DisplayConfig.ARMOR_PLATE_HUD.get();
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      ItemStack stack = $this$render.getPlayer().getItemBySlot(EquipmentSlot.CHEST);
      if (!Intrinsics.areEqual(stack, ItemStack.EMPTY)) {
         if (stack.getTag() != null) {
            CompoundTag var10000 = stack.getTag();
            Intrinsics.checkNotNull(var10000);
            if (var10000.contains("ArmorPlate")) {
               Integer armorLevel = (Integer)MiscConfig.DEFAULT_ARMOR_LEVEL.get();
               if (stack.is(ModTags.Items.MILITARY_ARMOR)) {
                  armorLevel = (Integer)MiscConfig.MILITARY_ARMOR_LEVEL.get();
               } else if (stack.is(ModTags.Items.MILITARY_ARMOR_HEAVY)) {
                  armorLevel = (Integer)MiscConfig.HEAVY_MILITARY_ARMOR_LEVEL.get();
               }

               int var13 = armorLevel;
               CompoundTag var10001 = (CompoundTag)MiscConfig.ARMOR_POINT_PER_LEVEL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               int max = var13 * ((Number)var10001).intValue();
               double var14 = 60;
               var10001 = stack.getTag();
               Intrinsics.checkNotNull(var10001);
               double amount = var14 * (var10001.getDouble("ArmorPlate") / max);
               byte var9 = 2;
               ResourceLocation var15;
               if (armorLevel != null && armorLevel == var9) {
                  var15 = BAR_2;
               } else {
                  var9 = 3;
                  var15 = armorLevel != null && armorLevel == var9 ? BAR_3 : BAR_1;
               }

               ResourceLocation texture = var15;
               byte var10 = 2;
               ResourceLocation var16;
               if (armorLevel != null && armorLevel == var10) {
                  var16 = BAR_FRAME_2;
               } else {
                  var10 = 3;
                  var16 = armorLevel != null && armorLevel == var10 ? BAR_FRAME_3 : BAR_FRAME_1;
               }

               ResourceLocation frame = var16;
               $this$render.getGuiGraphics().pose().pushPose();
               $this$render.getGuiGraphics().blit(ICON, 10, $this$render.getScreenHeight() - 13, 0.0F, 0.0F, 8, 8, 8, 8);
               $this$render.getGuiGraphics().blit(frame, 20, $this$render.getScreenHeight() - 12, 0.0F, 0.0F, 60, 6, 60, 6);
               $this$render.getGuiGraphics().blit(texture, 20, $this$render.getScreenHeight() - 12, 0.0F, 0.0F, (int)amount, 6, 60, 6);
               $this$render.getGuiGraphics().pose().popPose();
               return;
            }
         }
      }
   }
}
