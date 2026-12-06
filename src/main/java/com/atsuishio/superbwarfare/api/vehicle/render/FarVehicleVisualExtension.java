package com.atsuishio.superbwarfare.api.vehicle.render;

import java.util.Map;
import org.jetbrains.annotations.NotNull;

public interface FarVehicleVisualExtension {
   @NotNull
   Map<String, String> captureFarRenderVisuals();

   void applyFarRenderVisuals(@NotNull Map<String, String> var1);
}
