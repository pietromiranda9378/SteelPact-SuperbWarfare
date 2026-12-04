package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseProvider;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class TerrainSupportPose implements VehiclePoseProvider {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private List<? extends Pair<? extends Vec3, Double>> contacts;

   public TerrainSupportPose(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super();
      this.vehicle = vehicle;
      this.contacts = CollectionsKt.emptyList();
   }

   @NotNull
   public final List<Pair<Vec3, Double>> getContacts() {
      return (List<Pair<Vec3, Double>>)this.contacts;
   }

   public final void setContacts(@NotNull List<? extends Pair<? extends Vec3, Double>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.contacts = <set-?>;
   }

   @Override
   public boolean usesLegacyBasePose() {
      return true;
   }

   @NotNull
   @Override
   public VehiclePoseSnapshot updateVehiclePose(@NotNull VehiclePoseSnapshot previous) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      double bias = this.vehicle.onGround()
         ? TerrainSupportPlane.INSTANCE.groundBias(this.contacts, this.vehicle.getXRot(), this.vehicle.getRoll(), this.vehicle.getRotateOffsetHeight())
         : previous.getGroundBias() * 0.75;
      return VehiclePoseSnapshot.Companion.createComponents(0.0F, 0.0F, bias, 0.0, 0.0);
   }
}
