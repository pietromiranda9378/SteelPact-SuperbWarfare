package com.atsuishio.superbwarfare.client.input;

import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.client.settings.IKeyConflictContext;
import org.jetbrains.annotations.NotNull;

public final class VehicleWeaponSelectionKeyContext implements IKeyConflictContext {
   @NotNull
   public static final VehicleWeaponSelectionKeyContext INSTANCE = new VehicleWeaponSelectionKeyContext();

   private VehicleWeaponSelectionKeyContext() {
   }

   public boolean isActive() {
      return VehicleWeaponSelectionInput.eligible() && !VehicleWeaponSelectionInput.seatModifierDown();
   }

   public boolean conflicts(@NotNull IKeyConflictContext other) {
      Intrinsics.checkNotNullParameter(other, "other");
      return other == this;
   }
}
