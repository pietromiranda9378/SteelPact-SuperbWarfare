package com.atsuishio.superbwarfare.api.vehicle.weapon;

import java.util.UUID;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponTarget {
   @Nullable
   private final UUID entityUuid;
   @Nullable
   private final Vec3 position;

   public VehicleWeaponTarget(@Nullable UUID entityUuid, @Nullable Vec3 position) {
      this.entityUuid = entityUuid;
      this.position = position;
   }

   // $VF: synthetic method
   public VehicleWeaponTarget(UUID var1, Vec3 var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 1) != 0) {
         var1 = null;
      }

      if ((var3 & 2) != 0) {
         var2 = null;
      }

      this(var1, var2);
   }

   @Nullable
   public final UUID getEntityUuid() {
      return this.entityUuid;
   }

   @Nullable
   public final Vec3 getPosition() {
      return this.position;
   }

   @Nullable
   public final UUID component1() {
      return this.entityUuid;
   }

   @Nullable
   public final Vec3 component2() {
      return this.position;
   }

   @NotNull
   public final VehicleWeaponTarget copy(@Nullable UUID entityUuid, @Nullable Vec3 position) {
      return new VehicleWeaponTarget(entityUuid, position);
   }

   // $VF: synthetic method
   public static VehicleWeaponTarget copy$default(VehicleWeaponTarget var0, UUID var1, Vec3 var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.entityUuid;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.position;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponTarget(entityUuid=" + this.entityUuid + ", position=" + this.position + ")";
   }

   @Override
   public int hashCode() {
      int result = this.entityUuid == null ? 0 : this.entityUuid.hashCode();
      return result * 31 + (this.position == null ? 0 : this.position.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponTarget var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.entityUuid, var2.entityUuid) ? false : Intrinsics.areEqual(this.position, var2.position);
      }
   }

   public VehicleWeaponTarget() {
      this(null, null, 3, null);
   }
}
