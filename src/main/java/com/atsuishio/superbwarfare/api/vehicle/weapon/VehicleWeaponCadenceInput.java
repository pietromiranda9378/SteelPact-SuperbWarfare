package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.data.gun.ProjectileBeltFamily;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponCadenceInput {
   @Nullable
   private final ProjectileBeltFamily family;
   @Nullable
   private final ResourceLocation roundId;

   public VehicleWeaponCadenceInput(@Nullable ProjectileBeltFamily family, @Nullable ResourceLocation roundId) {
      this.family = family;
      this.roundId = roundId;
   }

   @Nullable
   public final ProjectileBeltFamily getFamily() {
      return this.family;
   }

   @Nullable
   public final ResourceLocation getRoundId() {
      return this.roundId;
   }

   @Nullable
   public final ProjectileBeltFamily component1() {
      return this.family;
   }

   @Nullable
   public final ResourceLocation component2() {
      return this.roundId;
   }

   @NotNull
   public final VehicleWeaponCadenceInput copy(@Nullable ProjectileBeltFamily family, @Nullable ResourceLocation roundId) {
      return new VehicleWeaponCadenceInput(family, roundId);
   }

   // $VF: synthetic method
   public static VehicleWeaponCadenceInput copy$default(VehicleWeaponCadenceInput var0, ProjectileBeltFamily var1, ResourceLocation var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.family;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.roundId;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponCadenceInput(family=" + this.family + ", roundId=" + this.roundId + ")";
   }

   @Override
   public int hashCode() {
      int result = this.family == null ? 0 : this.family.hashCode();
      return result * 31 + (this.roundId == null ? 0 : this.roundId.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponCadenceInput var2)) {
         return false;
      } else {
         return this.family != var2.family ? false : Intrinsics.areEqual(this.roundId, var2.roundId);
      }
   }
}
