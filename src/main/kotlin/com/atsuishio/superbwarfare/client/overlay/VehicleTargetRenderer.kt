package com.atsuishio.superbwarfare.client.overlay

import net.minecraft.client.gui.GuiGraphics
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public fun interface VehicleTargetRenderer {
   public abstract fun render(snapshot: VehicleTargetSnapshot, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int): Boolean {
   }
}
