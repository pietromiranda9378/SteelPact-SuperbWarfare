package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference0;
import kotlin.jvm.internal.MutablePropertyReference0Impl;
import kotlin.jvm.internal.Reflection;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class RenderContext {
   @NotNull
   private ForgeGui gui;
   @NotNull
   private GuiGraphics guiGraphics;
   private float partialTick;
   private int screenWidth;
   private int screenHeight;

   public RenderContext(@NotNull ForgeGui gui, @NotNull GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
      Intrinsics.checkNotNullParameter(gui, "gui");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      super();
      this.gui = gui;
      this.guiGraphics = guiGraphics;
      this.partialTick = partialTick;
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
   }

   @NotNull
   public final ForgeGui getGui() {
      return this.gui;
   }

   public final void setGui(@NotNull ForgeGui var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.gui = <set-?>;
   }

   @NotNull
   public final GuiGraphics getGuiGraphics() {
      return this.guiGraphics;
   }

   public final void setGuiGraphics(@NotNull GuiGraphics var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.guiGraphics = <set-?>;
   }

   public final float getPartialTick() {
      return this.partialTick;
   }

   public final void setPartialTick(float var1) {
      this.partialTick = <set-?>;
   }

   public final int getScreenWidth() {
      return this.screenWidth;
   }

   public final void setScreenWidth(int var1) {
      this.screenWidth = <set-?>;
   }

   public final int getScreenHeight() {
      return this.screenHeight;
   }

   public final void setScreenHeight(int var1) {
      this.screenHeight = <set-?>;
   }

   public final int getW() {
      return this.screenWidth;
   }

   private static Object getW$delegate(RenderContext var0) {
      return Reflection.mutableProperty0(
         (MutablePropertyReference0)(new MutablePropertyReference0Impl(<this>, RenderContext.class, "screenWidth", "getScreenWidth()I", 0))
      );
   }

   public final int getH() {
      return this.screenHeight;
   }

   private static Object getH$delegate(RenderContext var0) {
      return Reflection.mutableProperty0(
         (MutablePropertyReference0)(new MutablePropertyReference0Impl(<this>, RenderContext.class, "screenHeight", "getScreenHeight()I", 0))
      );
   }

   @NotNull
   public final LocalPlayer getPlayer() {
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      Intrinsics.checkNotNull(var10000);
      return var10000;
   }

   @NotNull
   public final Minecraft getMc() {
      return MinecraftUtil.getMc();
   }

   @NotNull
   public final Camera getCamera() {
      Camera var10000 = this.getMc().gameRenderer.getMainCamera();
      Intrinsics.checkNotNullExpressionValue(var10000, "getMainCamera(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 getCameraPos() {
      Vec3 var10000 = this.getCamera().getPosition();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPosition(...)");
      return var10000;
   }

   public final boolean isFirstPerson() {
      return MinecraftUtil.getOptions().getCameraType().isFirstPerson();
   }

   public final float getDeltaFrame() {
      return this.partialTick;
   }

   private static Object getDeltaFrame$delegate(RenderContext var0) {
      return Reflection.mutableProperty0(
         (MutablePropertyReference0)(new MutablePropertyReference0Impl(<this>, RenderContext.class, "partialTick", "getPartialTick()F", 0))
      );
   }
}
