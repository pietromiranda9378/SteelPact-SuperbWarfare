package com.atsuishio.superbwarfare.client.renderer.vehicle;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.jetbrains.annotations.NotNull;

public interface VehicleRenderBackendProvider {
   @NotNull
   VehicleRenderBackend create(@NotNull Context var1);
}
