package com.atsuishio.superbwarfare.mixins;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GameRenderer.class)
public interface AircraftSensorGameRendererAccess {
   @Mutable
   @Accessor("mainCamera")
   void sbw$setSensorCamera(Camera var1);

   @Accessor("renderDistance")
   void sbw$setSensorRenderDistance(float var1);
}
