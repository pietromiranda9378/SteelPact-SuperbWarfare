package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.NotNull;

public final class VehicleItemDurableState {
   @NotNull
   public static final VehicleItemDurableState INSTANCE = new VehicleItemDurableState();
   @NotNull
   public static final String INITIAL_BOARDING_APPLIED = "InitialPassengerReloadProgressApplied";
   @NotNull
   private static final Set<String> keys;

   private VehicleItemDurableState() {
   }

   @NotNull
   public final Set<String> getKeys() {
      return keys;
   }

   public final boolean validBoardingMarker(@NotNull CompoundTag state) {
      Intrinsics.checkNotNullParameter(state, "state");
      Tag var10000 = state.get("InitialPassengerReloadProgressApplied");
      if (var10000 == null) {
         return true;
      } else {
         Tag marker = var10000;
         if (marker instanceof ByteTag) {
            byte var3 = ((ByteTag)marker).getAsByte();
            if (0 <= var3 ? var3 < 2 : false) {
               return true;
            }
         }

         return false;
      }
   }

   @NotNull
   public final CompoundTag project(@NotNull CompoundTag state) {
      Intrinsics.checkNotNullParameter(state, "state");
      CompoundTag var2 = new CompoundTag();
      CompoundTag durable = var2;
      int $i$a$_also_VehicleItemDurableState$project$1 = 0;

      for (String key : keys) {
         Tag var10000 = state.get(key);
         if (var10000 != null) {
            Tag it = var10000;
            int $i$a$_let_VehicleItemDurableState$project$1$1 = 0;
            durable.put(key, it.copy());
         }
      }

      return var2;
   }

   @NotNull
   public final CompoundTag forRestore(@NotNull CompoundTag validatedState, boolean armsOnFirstBoarding) {
      Intrinsics.checkNotNullParameter(validatedState, "validatedState");
      CompoundTag var3 = this.project(validatedState);
      int $i$a$_also_VehicleItemDurableState$forRestore$1 = 0;
      if (armsOnFirstBoarding && !var3.contains("InitialPassengerReloadProgressApplied")) {
         var3.putBoolean("InitialPassengerReloadProgressApplied", true);
      }

      return var3;
   }

   static {
      String[] var0 = new String[]{
         "Override",
         "Health",
         "WeaponState",
         "InitialPassengerReloadProgressApplied",
         "TurretHealth",
         "LeftWheelHealth",
         "RightWheelHealth",
         "MainEngineHealth",
         "SubEngineHealth",
         "TurretDamaged",
         "LeftWheelDamaged",
         "RightWheelDamaged",
         "MainEngineDamaged",
         "SubEngineDamaged",
         "SBWModuleStates",
         "DogTagIcon",
         "SelectedWeapon",
         "SecondaryWeapon",
         "Energy",
         "Inventory",
         "BvpSpentEraBricks"
      };
      keys = SetsKt.setOf(var0);
   }
}
