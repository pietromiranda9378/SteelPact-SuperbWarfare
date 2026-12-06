package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.JvmField;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class VehicleWeaponActionIds {
   @NotNull
   public static final VehicleWeaponActionIds INSTANCE = new VehicleWeaponActionIds();
   @JvmField
   @NotNull
   public static final ResourceLocation FIRE_SECONDARY = new ResourceLocation("superbwarfare", "fire_secondary_weapon");

   private VehicleWeaponActionIds() {
   }
}
