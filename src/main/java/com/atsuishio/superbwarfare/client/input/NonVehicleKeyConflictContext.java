package com.atsuishio.superbwarfare.client.input;

import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.jetbrains.annotations.NotNull;

public final class NonVehicleKeyConflictContext implements IKeyConflictContext {
   @NotNull
   public static final NonVehicleKeyConflictContext INSTANCE = new NonVehicleKeyConflictContext();

   private NonVehicleKeyConflictContext() {
   }

   public boolean isActive() {
      return KeyConflictContext.IN_GAME.isActive() && !VehicleKeyConflictContext.INSTANCE.isActive();
   }

   public boolean conflicts(@NotNull IKeyConflictContext other) {
      Intrinsics.checkNotNullParameter(other, "other");
      return other == this || other == KeyConflictContext.IN_GAME;
   }
}
