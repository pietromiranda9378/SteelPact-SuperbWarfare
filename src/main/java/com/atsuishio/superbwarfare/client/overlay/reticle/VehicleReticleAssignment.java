package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleReticleAssignment {
   @NotNull
   private final String vehicleId;
   @NotNull
   private final Map<Integer, VehicleReticleSeat> seats;

   public VehicleReticleAssignment(@NotNull String vehicleId, @NotNull Map<Integer, VehicleReticleSeat> seats) {
      super();
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      Intrinsics.checkNotNullParameter(seats, "seats");
      this.vehicleId = vehicleId;
      this.seats = seats;
   }

   @NotNull
   public final String getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final Map<Integer, VehicleReticleSeat> getSeats() {
      return this.seats;
   }

   @Nullable
   public final ReticleSight resolve(int seat, @NotNull String weapon) {
      Intrinsics.checkNotNullParameter(weapon, "weapon");
      VehicleReticleSeat var10000 = this.seats.get(seat);
      return var10000 != null ? var10000.sightFor(weapon) : null;
   }

   @NotNull
   public final Set<String> families() {
      Iterable $this$flatMap$iv = this.seats.values();
      int $i$f$flatMap = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$flatMapTo = 0;

      for (Object element$iv$iv : $this$flatMap$iv) {
         VehicleReticleSeat s = (VehicleReticleSeat)element$iv$iv;
         int $i$a$_flatMap_VehicleReticleAssignment$families$1 = 0;
         Collection var10000 = CollectionsKt.listOf(s.getSight().getFamily());
         Iterable $this$map$iv = s.getWeapons().values();
         Collection var11 = var10000;
         int $i$f$map = 0;
         var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            ReticleSight it = (ReticleSight)item$iv$iv;
            int $i$a$_map_VehicleReticleAssignment$families$1$1 = 0;
            destination$iv$ivx.add(it.getFamily());
         }

         Iterable list$iv$iv = CollectionsKt.plus(var11, (Iterable & List)destination$iv$ivx);
         CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
      }

      return CollectionsKt.toSet((Iterable & List)destination$iv$iv);
   }

   @NotNull
   public final String component1() {
      return this.vehicleId;
   }

   @NotNull
   public final Map<Integer, VehicleReticleSeat> component2() {
      return this.seats;
   }

   @NotNull
   public final VehicleReticleAssignment copy(@NotNull String vehicleId, @NotNull Map<Integer, VehicleReticleSeat> seats) {
      Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
      Intrinsics.checkNotNullParameter(seats, "seats");
      return new VehicleReticleAssignment(vehicleId, seats);
   }

   // $VF: synthetic method
   public static VehicleReticleAssignment copy$default(VehicleReticleAssignment var0, String var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.seats;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleReticleAssignment(vehicleId=" + this.vehicleId + ", seats=" + this.seats + ")";
   }

   @Override
   public int hashCode() {
      int result = this.vehicleId.hashCode();
      return result * 31 + this.seats.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleReticleAssignment var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.vehicleId, var2.vehicleId) ? false : Intrinsics.areEqual(this.seats, var2.seats);
      }
   }
}
