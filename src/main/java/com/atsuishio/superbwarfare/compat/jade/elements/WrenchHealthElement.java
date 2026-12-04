package com.atsuishio.superbwarfare.compat.jade.elements;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Identifiers;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.Element;
import snownee.jade.impl.config.PluginConfig;
import snownee.jade.overlay.DisplayHelper;
import snownee.jade.overlay.OverlayRenderer;

public final class WrenchHealthElement extends Element {
   @NotNull
   public static final WrenchHealthElement.Companion Companion = new WrenchHealthElement.Companion(null);
   @NotNull
   private final String text;
   @NotNull
   private static final ResourceLocation WRENCH_ICON = Mod.Companion.loc("textures/overlay/vehicle/jade/vehicle_health.png");

   public WrenchHealthElement(float maxHealth, float health) {
      float maxHealthx = maxHealth;
      float healthx = health;
      if (!PluginConfig.INSTANCE.get(Identifiers.MC_ENTITY_HEALTH_SHOW_FRACTIONS)) {
         maxHealthx = (float)Math.ceil(maxHealth);
         healthx = (float)Math.ceil(health);
      }

      this.text = "  " + DisplayHelper.dfCommas.format(healthx) + "/" + DisplayHelper.dfCommas.format(maxHealthx);
   }

   @NotNull
   public Vec2 getSize() {
      Font font = Minecraft.getInstance().font;
      return new Vec2(8.0F + font.width(this.text), 10.0F);
   }

   public void render(@Nullable GuiGraphics guiGraphics, float x, float y, float maxX, float maxY) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, OverlayRenderer.alpha);
      RenderSystem.setShaderTexture(0, WRENCH_ICON);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderHelper.preciseBlit(guiGraphics, WRENCH_ICON, x + 2, y, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F);
      DisplayHelper.INSTANCE.drawText(guiGraphics, this.text, x + 6, y, IThemeHelper.get().getNormalColor());
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
