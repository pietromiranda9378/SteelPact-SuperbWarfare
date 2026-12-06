package com.atsuishio.superbwarfare.client.decorator;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.IItemDecorator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class ContainerItemDecorator implements IItemDecorator {
   @NotNull
   public static final ContainerItemDecorator.Companion Companion = new ContainerItemDecorator.Companion(null);
   @NotNull
   private static final HashMap<String, ResourceLocation> icons = new HashMap<>();

   public boolean render(@NotNull GuiGraphics guiGraphics, @Nullable Font font, @NotNull ItemStack stack, int xOffset, int yOffset) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Intrinsics.checkNotNullParameter(stack, "stack");
      if (!(stack.getItem() instanceof ContainerBlockItem)) {
         return false;
      } else {
         CompoundTag var10000 = BlockItem.getBlockEntityData(stack);
         if (var10000 == null) {
            return false;
         } else {
            CompoundTag tag = var10000;
            ResourceLocation icon = null;
            if (tag.contains("EntityType")) {
               String typeString = tag.getString("EntityType");
               if (icons.containsKey(typeString)) {
                  icon = icons.get(typeString);
               } else {
                  EntityType var13 = (EntityType)EntityType.byString(typeString).orElse(null);
                  if (var13 == null) {
                     return false;
                  }

                  EntityType entityType = var13;
                  ClientLevel var14 = MinecraftUtil.getClientLevel();
                  if (var14 == null) {
                     return false;
                  }

                  ClientLevel level = var14;
                  Entity entity = entityType.create((Level)level);
                  if (!(entity instanceof VehicleEntity)) {
                     return false;
                  }

                  icon = ((VehicleEntity)entity).getVehicleItemIcon();
                  icons.put(typeString, icon);
               }
            }

            if (icon == null) {
               return false;
            } else {
               PoseStack pose = guiGraphics.pose();
               pose.pushPose();
               RenderHelper.preciseBlit(guiGraphics, icon, xOffset, yOffset, 200.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F);
               pose.popPose();
               return true;
            }
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
