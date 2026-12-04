package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleShotTransaction {
   @NotNull
   public static final VehicleShotTransaction INSTANCE = new VehicleShotTransaction();

   private VehicleShotTransaction() {
   }

   @NotNull
   public final <Context> ShotResult execute(
      @Nullable String weaponName,
      boolean wrecked,
      boolean serverAuthority,
      @NotNull Function0<Boolean> allowsFire,
      @NotNull Function0<? extends Context> resolve,
      @NotNull Function1<? super Context, ShotResult> shoot,
      @NotNull Function1<? super Context, Unit> accepted
   ) {
      Intrinsics.checkNotNullParameter(allowsFire, "allowsFire");
      Intrinsics.checkNotNullParameter(resolve, "resolve");
      Intrinsics.checkNotNullParameter(shoot, "shoot");
      Intrinsics.checkNotNullParameter(accepted, "accepted");
      int $i$f$execute = 0;
      if (wrecked) {
         return ShotResult.Companion.rejected(ShotRejectionReason.WRECKED, weaponName);
      } else if (!serverAuthority) {
         return ShotResult.Companion.rejected(ShotRejectionReason.NOT_SERVER_AUTHORITY, weaponName);
      } else if (!(Boolean)((kotlin.jvm.functions.Function1)allowsFire).invoke()) {
         return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName);
      } else {
         Object var10000 = ((kotlin.jvm.functions.Function1)resolve).invoke();
         if (var10000 == null) {
            return ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, weaponName);
         } else {
            Object context = var10000;
            ShotResult result = (ShotResult)((kotlin.jvm.functions.Function1)shoot).invoke(context);
            if (result.isAccepted()) {
               ((kotlin.jvm.functions.Function1)accepted).invoke(context);
            }

            return result;
         }
      }
   }
}
