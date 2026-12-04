package com.atsuishio.superbwarfare.client.overlay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public interface VehicleTargetRenderer {
   boolean render(@NotNull VehicleTargetSnapshot var1, @NotNull GuiGraphics var2, float var3, int var4, int var5);
}
