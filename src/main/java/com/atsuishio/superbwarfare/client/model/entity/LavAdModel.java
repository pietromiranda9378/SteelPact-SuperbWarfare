package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.LavAdEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class LavAdModel extends VehicleModel<LavAdEntity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<LavAdEntity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      return Intrinsics.areEqual(boneName, "rot_barrel")
         ? LavAdModel::collectTransform$lambda$0
         : (Intrinsics.areEqual(boneName, "flare") ? LavAdModel::collectTransform$lambda$1 : super.collectTransform(boneName));
   }

   @Override
   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, LavAdEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getBarrelSpinO(), vehicle.getBarrelSpin()));
   }

   private static final void collectTransform$lambda$1(CoreGeoBone bone, LavAdEntity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      GunData gunData = vehicle.getGunData(0, 0);
      if (gunData != null) {
         bone.setHidden(gunData.shootTimer.get() <= 2);
      } else {
         bone.setHidden(true);
      }

      bone.setScaleX((float)(2 + 0.8 * (Math.random() - 0.5)));
      bone.setScaleY((float)(2 + 0.8 * (Math.random() - 0.5)));
      bone.setRotZ((float)(0.5 * (Math.random() - 0.5)));
   }
}
