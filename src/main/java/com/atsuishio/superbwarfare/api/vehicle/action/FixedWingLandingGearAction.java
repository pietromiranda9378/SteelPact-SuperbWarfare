package com.atsuishio.superbwarfare.api.vehicle.action;

import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightActionIds;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public final class FixedWingLandingGearAction extends VehicleAction {
   private final boolean requiresUnlockedControls = true;
   private boolean handled;

   @Override
   public boolean getRequiresUnlockedControls() {
      return this.requiresUnlockedControls;
   }

   @NotNull
   @Override
   public VehicleActionUpdate handleInput(@NotNull VehicleActionContext context, boolean held) {
      Intrinsics.checkNotNullParameter(context, "context");
      if (held && !this.handled) {
         this.handled = true;
         Player operator = context.operator();
         if (operator != null
            && !operator.isSpectator()
            && !operator.isRemoved()
            && !context.getVehicle().isRemoved()
            && context.getVehicle().getNthEntity(0) == operator) {
            context.getVehicle().requestFixedWingLandingGearToggle(operator);
         }
      }

      return VehicleActionUpdate.COMPLETE_COMMIT;
   }

   @NotNull
   @Override
   public VehicleActionUpdate tick(@NotNull VehicleActionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      return VehicleActionUpdate.COMPLETE_COMMIT;
   }

   @NotNull
   @Override
   public VehicleActionState state(@NotNull VehicleActionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      return new VehicleActionState(VehicleFlightActionIds.INSTANCE.getLANDING_GEAR(), 0, null);
   }
}
