package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface VehicleModuleStateAccess {
   boolean isClientSide();

   @Nullable
   VehicleModuleDefinition providedDefinition(@NotNull ResourceLocation var1);

   @Nullable
   VehicleModuleDefinition definition(@NotNull ResourceLocation var1);

   @Nullable
   VehicleModuleState state(@NotNull ResourceLocation var1);

   @Nullable
   VehicleModuleState setState(@NotNull ResourceLocation var1, double var2, boolean var4);

   float legacyMaximum(@NotNull VehicleModuleAdapter var1);

   @NotNull
   LegacyVehicleModuleState legacyState(@NotNull VehicleModuleAdapter var1);

   void writeLegacyState(@NotNull VehicleModuleAdapter var1, float var2, boolean var3);

   @NotNull
   String snapshot();

   void publishSnapshot(@NotNull String var1);
}
