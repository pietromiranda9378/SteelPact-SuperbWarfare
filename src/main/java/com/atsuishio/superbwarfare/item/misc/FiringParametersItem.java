package com.atsuishio.superbwarfare.item.misc;

import com.atsuishio.superbwarfare.client.TooltipTool;
import com.atsuishio.superbwarfare.client.screens.FiringParametersScreen;
import com.atsuishio.superbwarfare.item.ItemScreenProvider;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FiringParametersItem extends Item implements ItemScreenProvider {
   public FiringParametersItem() {
      super(new Properties().stacksTo(1));
   }

   @NotNull
   public InteractionResult useOn(@NotNull UseOnContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      Player var10000 = context.getPlayer();
      if (var10000 == null) {
         return InteractionResult.PASS;
      } else {
         Player player = var10000;
         ItemStack stack = context.getItemInHand();
         BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
         if (player.isShiftKeyDown()) {
            Intrinsics.checkNotNull(stack);
            FiringParametersItem.Parameters var10001 = FiringParametersItemKt.getFiringParameters(stack);
            Intrinsics.checkNotNull(pos);
            FiringParametersItemKt.setFiringParameters(stack, FiringParametersItem.Parameters.copy$default(var10001, pos, 0, false, 6, null));
         }

         return InteractionResult.SUCCESS;
      }
   }

   public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag isAdvanced) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(tooltipComponents, "tooltipComponents");
      Intrinsics.checkNotNullParameter(isAdvanced, "isAdvanced");
      TooltipTool.addScreenProviderText(tooltipComponents);
      FiringParametersItem.Parameters var5 = FiringParametersItemKt.getFiringParameters(stack);
      BlockPos pos = var5.component1();
      int radius = var5.component2();
      boolean isDepressed = var5.component3();
      int x = MinecraftUtil.component1(pos);
      int y = MinecraftUtil.component2(pos);
      int z = MinecraftUtil.component3(pos);
      MutableComponent var10001 = Component.translatable("tips.superbwarfare.mortar.target_pos")
         .withStyle(ChatFormatting.GRAY)
         .append((Component)Component.literal("[" + x + ", " + y + ", " + z + "]"));
      Intrinsics.checkNotNullExpressionValue(var10001, "append(...)");
      tooltipComponents.add(var10001);
      Object[] var12 = new Object[]{radius};
      var10001 = Component.translatable("tips.superbwarfare.mortar.target_pos.radius", var12).withStyle(ChatFormatting.GRAY);
      Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
      tooltipComponents.add(var10001);
      var10001 = Component.translatable(
            isDepressed ? "tips.superbwarfare.mortar.target_pos.depressed_trajectory" : "tips.superbwarfare.mortar.target_pos.lofted_trajectory"
         )
         .withStyle(ChatFormatting.GRAY);
      Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
      tooltipComponents.add(var10001);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   @Override
   public Screen getItemScreen(@NotNull ItemStack stack, @NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      return new FiringParametersScreen(stack, hand);
   }

      public record Parameters(@NotNull BlockPos pos, int radius, boolean isDepressed) {
      public Parameters(@NotNull BlockPos pos, int radius, boolean isDepressed) {
         super();
         Intrinsics.checkNotNullParameter(pos, "pos");
         this.pos = pos;
         this.radius = radius;
         this.isDepressed = isDepressed;
      }

      public Parameters(@NotNull BlockPos pos, boolean isDepressed) {
         this(pos, 0, isDepressed);
         Intrinsics.checkNotNullParameter(pos, "pos");
      }

      @JvmOverloads
      public Parameters(@NotNull BlockPos pos) {
         this(pos, 0, false);
         Intrinsics.checkNotNullParameter(pos, "pos");
      }

      // $VF: synthetic method
      public Parameters(BlockPos var1, int var2, DefaultConstructorMarker var3) {
         if ((var2 & 1) != 0) {
            var1 = new BlockPos(0, 0, 0);
         }

         this(var1);
      }

      @NotNull
      public final BlockPos component1() {
         return this.pos;
      }

      public final int component2() {
         return this.radius;
      }

      public final boolean component3() {
         return this.isDepressed;
      }

      @NotNull
      public final FiringParametersItem.Parameters copy(@NotNull BlockPos pos, int radius, boolean isDepressed) {
         Intrinsics.checkNotNullParameter(pos, "pos");
         return new FiringParametersItem.Parameters(pos, radius, isDepressed);
      }

      // $VF: synthetic method
      public static FiringParametersItem.Parameters copy$default(
         FiringParametersItem.Parameters var0, BlockPos var1, int var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.pos;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.radius;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.isDepressed;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Parameters(pos=" + this.pos + ", radius=" + this.radius + ", isDepressed=" + this.isDepressed + ")";
      }

      @Override
      public int hashCode() {
         int result = this.pos.hashCode();
         result = result * 31 + Integer.hashCode(this.radius);
         return result * 31 + Boolean.hashCode(this.isDepressed);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FiringParametersItem.Parameters var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pos, var2.pos)) {
            return false;
         } else {
            return this.radius != var2.radius ? false : this.isDepressed == var2.isDepressed;
         }
      }

      @JvmOverloads
      public Parameters() {
         this(null, 1, null);
      }
   }
}
