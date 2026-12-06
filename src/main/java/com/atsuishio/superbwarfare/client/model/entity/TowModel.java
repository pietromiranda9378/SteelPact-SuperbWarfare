package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.TowEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class TowModel extends VehicleModel<TowEntity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<TowEntity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      return Intrinsics.areEqual(boneName, "guanmiao")
         ? TowModel::collectTransform$lambda$0
         : (Intrinsics.areEqual(boneName, "missile") ? TowModel::collectTransform$lambda$1 : super.collectTransform(boneName));
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, TowEntity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      bone.setHidden(
         vehicle.getFirstPassenger() == MinecraftUtil.getLocalPlayer()
            && (MinecraftUtil.getOptions().getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
      );
   }

   private static final void collectTransform$lambda$1(CoreGeoBone bone, TowEntity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      bone.setHidden(!(Boolean)vehicle.getEntityData().get(TowEntity.LOADED));
   }
}
