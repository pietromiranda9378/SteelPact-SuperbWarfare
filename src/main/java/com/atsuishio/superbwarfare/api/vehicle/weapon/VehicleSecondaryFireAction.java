package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.vehicle.action.VehicleAction;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionContext;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionState;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionStopReason;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionUpdate;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSecondaryFireAction extends VehicleAction {
   @NotNull
   private final VehicleEntity vehicle;
   private boolean held;
   @Nullable
   private UUID operatorId;
   private int seatIndex;
   @Nullable
   private String contextToken;

   public VehicleSecondaryFireAction(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
      this.seatIndex = -1;
   }

   @NotNull
   @Override
   public VehicleActionUpdate handleInput(@NotNull VehicleActionContext context, boolean held) {
      Intrinsics.checkNotNullParameter(context, "context");
      if (held && !this.bindOrValidate(context)) {
         this.held = false;
         return VehicleActionUpdate.COMPLETE_ROLLBACK;
      } else {
         this.held = held;
         this.update(context, held);
         return held ? VehicleActionUpdate.CONTINUE : VehicleActionUpdate.COMPLETE_COMMIT;
      }
   }

   @NotNull
   @Override
   public VehicleActionUpdate tick(@NotNull VehicleActionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      Player var10000 = context.operator();
      if (var10000 == null) {
         return VehicleActionUpdate.COMPLETE_ROLLBACK;
      } else {
         Player operator = var10000;
         if (!this.held) {
            return VehicleActionUpdate.COMPLETE_COMMIT;
         } else {
            if (Intrinsics.areEqual(operator.getUUID(), this.operatorId)) {
               LivingEntity var10001 = (LivingEntity)operator;
               if (this.contextToken == null) {
                  return VehicleActionUpdate.COMPLETE_ROLLBACK;
               }

               if (this.vehicle.isSecondaryWeaponContextValid(var10001, this.seatIndex, this.contextToken)) {
                  this.vehicle.updateSecondaryWeaponTrigger((LivingEntity)operator, true);
                  return VehicleActionUpdate.CONTINUE;
               }
            }

            this.vehicle.updateSecondaryWeaponTrigger((LivingEntity)operator, false);
            return VehicleActionUpdate.COMPLETE_ROLLBACK;
         }
      }
   }

   @NotNull
   @Override
   public VehicleActionState state(@NotNull VehicleActionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      return new VehicleActionState(VehicleWeaponActionIds.FIRE_SECONDARY, this.held ? 1 : 0, null, 4, null);
   }

   @Override
   public void onStopped(@NotNull VehicleActionContext context, @NotNull VehicleActionStopReason reason) {
      Intrinsics.checkNotNullParameter(context, "context");
      Intrinsics.checkNotNullParameter(reason, "reason");
      this.update(context, false);
      this.held = false;
      this.operatorId = null;
      this.seatIndex = -1;
      this.contextToken = null;
   }

   private final void update(VehicleActionContext context, boolean value) {
      Player var10000 = context.operator();
      if (var10000 != null) {
         Player it = var10000;
         int $i$a$_let_VehicleSecondaryFireAction$update$1 = 0;
         this.vehicle.updateSecondaryWeaponTrigger((LivingEntity)it, value);
      }
   }

   private final boolean bindOrValidate(VehicleActionContext context) {
      Player var10000 = context.operator();
      if (var10000 == null) {
         return false;
      } else {
         Player operator = var10000;
         int currentSeat = this.vehicle.getSeatIndex((Entity)operator);
         if (currentSeat >= 0 && this.vehicle.hasSecondaryWeapon(currentSeat)) {
            String currentToken = this.vehicle.secondaryWeaponContextToken(currentSeat);
            if (this.operatorId == null) {
               this.operatorId = operator.getUUID();
               this.seatIndex = currentSeat;
               this.contextToken = currentToken;
               return true;
            } else {
               return Intrinsics.areEqual(this.operatorId, operator.getUUID())
                  && this.seatIndex == currentSeat
                  && Intrinsics.areEqual(this.contextToken, currentToken)
                  && this.vehicle.isSecondaryWeaponContextValid((LivingEntity)operator, this.seatIndex, currentToken);
            }
         } else {
            return false;
         }
      }
   }
}
