package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import org.jetbrains.annotations.NotNull;

public interface VehicleDamageAccess<Source, Destruction> {
   boolean isServerAuthority();

   boolean isWreck();

   boolean isAlive();

   float getHealth();

   float getMaxHealth();

   boolean acceptsSource(@NotNull Source var1);

   void reportDebug(@NotNull Source var1, float var2);

   float computeAfterModifiers(@NotNull Source var1, float var2);

   void commit(@NotNull Source var1, float var2, @NotNull ResolvedVehicleModulePolicy var3, boolean var4);

   boolean invokeVanillaHurt(@NotNull Source var1, float var2);

   @NotNull
   Destruction defaultDestructionContext();

   void destroy(@NotNull Destruction var1);
}
