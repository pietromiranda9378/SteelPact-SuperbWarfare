package com.atsuishio.superbwarfare.client.aircraft;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStoreItemRenderer {
   @NotNull
   public static final AircraftStoreItemRenderer INSTANCE = new AircraftStoreItemRenderer();
   @NotNull
   private static final LinkedHashMap<ResourceLocation, AircraftStoreItemRenderer.Asset> assets = new LinkedHashMap<>();

   private AircraftStoreItemRenderer() {
   }

   @JvmStatic
   public static final boolean resourceExists(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return Minecraft.getInstance().getResourceManager().getResource(id).isPresent();
   }

   @JvmStatic
   public static final void clear() {
      assets.clear();
   }

   @JvmStatic
   public static final boolean render(@NotNull ResourceLocation id, @NotNull PoseStack pose, @NotNull MultiBufferSource buffers, int light) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(pose, "pose");
      Intrinsics.checkNotNullParameter(buffers, "buffers");
      Minecraft mc = Minecraft.getInstance();
      if (!assets.containsKey(id)) {
         if (assets.size() >= 64) {
            return false;
         }

         Item item = (Item)ForgeRegistries.ITEMS.getValue(id);
         ItemStack stack = item != null && item != Items.AIR ? new ItemStack((ItemLike)item) : ItemStack.EMPTY;
         BakedModel model = stack.isEmpty() ? null : mc.getItemRenderer().getModel(stack, (Level)mc.level, null, 0);
         Map var10000 = assets;
         AircraftStoreItemRenderer.Asset var10002;
         if (model != null && !model.isCustomRenderer()) {
            Intrinsics.checkNotNull(stack);
            var10002 = new AircraftStoreItemRenderer.Asset(stack, model);
         } else {
            var10002 = null;
         }

         var10000.put(id, var10002);
      }

      AircraftStoreItemRenderer.Asset var9 = assets.get(id);
      if (var9 == null) {
         return false;
      } else {
         AircraftStoreItemRenderer.Asset asset = var9;
         mc.getItemRenderer().render(asset.getStack(), ItemDisplayContext.FIXED, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, asset.getModel());
         return true;
      }
   }

      private static final class Asset {
      @NotNull
      private final ItemStack stack;
      @NotNull
      private final BakedModel model;

      public Asset(@NotNull ItemStack stack, @NotNull BakedModel model) {
         super();
         Intrinsics.checkNotNullParameter(stack, "stack");
         Intrinsics.checkNotNullParameter(model, "model");
         this.stack = stack;
         this.model = model;
      }

      @NotNull
      public final ItemStack getStack() {
         return this.stack;
      }

      @NotNull
      public final BakedModel getModel() {
         return this.model;
      }

      @NotNull
      public final ItemStack component1() {
         return this.stack;
      }

      @NotNull
      public final BakedModel component2() {
         return this.model;
      }

      @NotNull
      public final AircraftStoreItemRenderer.Asset copy(@NotNull ItemStack stack, @NotNull BakedModel model) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         Intrinsics.checkNotNullParameter(model, "model");
         return new AircraftStoreItemRenderer.Asset(stack, model);
      }

      // $VF: synthetic method
      public static AircraftStoreItemRenderer.Asset copy$default(AircraftStoreItemRenderer.Asset var0, ItemStack var1, BakedModel var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.stack;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.model;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Asset(stack=" + this.stack + ", model=" + this.model + ")";
      }

      @Override
      public int hashCode() {
         int result = this.stack.hashCode();
         return result * 31 + this.model.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreItemRenderer.Asset var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.stack, var2.stack) ? false : Intrinsics.areEqual(this.model, var2.model);
         }
      }
   }
}
