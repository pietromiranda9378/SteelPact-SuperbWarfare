package com.atsuishio.superbwarfare.mixins;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface AircraftSensorMinecraftAccess {
   @Mutable
   @Accessor("mainRenderTarget")
   void sbw$setSensorRenderTarget(RenderTarget var1);
}
