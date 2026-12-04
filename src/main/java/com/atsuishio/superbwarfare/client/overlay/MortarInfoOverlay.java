package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.client.overlay.components.AnchorPoint;
import com.atsuishio.superbwarfare.client.overlay.components.AnchorPointKt;
import com.atsuishio.superbwarfare.client.overlay.components.BaseComponent;
import com.atsuishio.superbwarfare.client.overlay.components.StringComponent;
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class MortarInfoOverlay extends CommonOverlay {
   @NotNull
   public static final MortarInfoOverlay INSTANCE = new MortarInfoOverlay();
   @NotNull
   private static final AnchorPoint BASE_POINT = AnchorPointKt.getCENTER().offset(-90.0F, -26.0F);
   @NotNull
   private static final StringComponent PITCH = new StringComponent(BASE_POINT, null, null, null, 0, false, 62, null);
   @NotNull
   private static final StringComponent YAW = new StringComponent(BASE_POINT.offsetY(10.0F), null, null, null, 0, false, 62, null);
   @NotNull
   private static final StringComponent RANGE = new StringComponent(BASE_POINT.offsetY(20.0F), null, null, null, 0, false, 62, null);
   @Nullable
   private static MortarEntity mortar;

   private MortarInfoOverlay() {
      super("mortar_info");
   }

   @NotNull
   public final AnchorPoint getBASE_POINT() {
      return BASE_POINT;
   }

   @NotNull
   public final StringComponent getPITCH() {
      return PITCH;
   }

   @NotNull
   public final StringComponent getYAW() {
      return YAW;
   }

   @NotNull
   public final StringComponent getRANGE() {
      return RANGE;
   }

   @Nullable
   public final MortarEntity getMortar() {
      return mortar;
   }

   public final void setMortar(@Nullable MortarEntity var1) {
      mortar = <set-?>;
   }

   @Override
   public boolean shouldRender() {
      if (!super.shouldRender()) {
         return false;
      } else {
         Entity var1 = TraceTool.findLookingEntity((Entity)MinecraftUtil.getLocalPlayer(), 6.0);
         MortarEntity var10000 = var1 instanceof MortarEntity ? (MortarEntity)var1 : null;
         if ((var1 instanceof MortarEntity ? (MortarEntity)var1 : null) == null) {
            return false;
         } else {
            mortar = var10000;
            return true;
         }
      }
   }

   @Override
   public void preRender(@NotNull RenderContext $this$preRender) {
      Intrinsics.checkNotNullParameter($this$preRender, "<this>");
      if (MortarInfoOverlay.mortar != null) {
         MortarEntity mortar = MortarInfoOverlay.mortar;
         StringComponent var10000 = PITCH;
         MutableComponent var10001 = Component.translatable("tips.superbwarfare.mortar.pitch");
         Intrinsics.checkNotNullExpressionValue(var10001, "translatable(...)");
         var10000.setComponent(MinecraftUtil.plus(var10001, FormatTool.format1D(-mortar.getXRot(), "°")));
         var10000 = YAW;
         var10001 = Component.translatable("tips.superbwarfare.mortar.yaw");
         Intrinsics.checkNotNullExpressionValue(var10001, "translatable(...)");
         var10000.setComponent(MinecraftUtil.plus(var10001, FormatTool.format1D(mortar.getYRot(), "°")));
         var10000 = RANGE;
         var10001 = Component.translatable("tips.superbwarfare.mortar.range");
         Intrinsics.checkNotNullExpressionValue(var10001, "translatable(...)");
         var10000.setComponent(
            MinecraftUtil.plus(
               var10001,
               FormatTool.format1D((int)RangeTool.getRange(-mortar.getXRot(), mortar.getProjectileVelocity("Main"), mortar.getProjectileGravity("Main")), "m")
            )
         );
      }
   }

   static {
      MortarInfoOverlay var10000 = INSTANCE;
      BaseComponent[] var0 = new BaseComponent[]{PITCH, YAW, RANGE};
      var10000.registerComponents(var0);
   }
}
