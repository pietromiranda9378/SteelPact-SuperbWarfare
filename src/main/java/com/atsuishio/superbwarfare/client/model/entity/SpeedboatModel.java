package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.SpeedboatEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class SpeedboatModel extends VehicleModel<SpeedboatEntity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<SpeedboatEntity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      if (Intrinsics.areEqual(boneName, "propeller")) {
         return SpeedboatModel::collectTransform$lambda$0;
      } else if (Intrinsics.areEqual(boneName, "turret")) {
         return (_a0, _a1, _a2) -> SpeedboatModel.collectTransform$lambda$1(this, _a0, _a1, _a2);
      } else if (Intrinsics.areEqual(boneName, "propeller2")) {
         return SpeedboatModel::collectTransform$lambda$2;
      } else if (Intrinsics.areEqual(boneName, "control")) {
         return SpeedboatModel::collectTransform$lambda$3;
      } else {
         return Intrinsics.areEqual(boneName, "rudder") ? SpeedboatModel::collectTransform$lambda$4 : super.collectTransform(boneName);
      }
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, SpeedboatEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
   }

   private static final void collectTransform$lambda$1(SpeedboatModel this$0, CoreGeoBone bone, SpeedboatEntity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotY(this$0.getTurretYRot() * (float) (Math.PI / 180.0));
      bone.setHidden(vehicle.getNthEntity(vehicle.getTurretControllerIndex()) == MinecraftUtil.getLocalPlayer() && ClientEventHandler.zoomVehicle);
   }

   private static final void collectTransform$lambda$2(CoreGeoBone bone, SpeedboatEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
   }

   private static final void collectTransform$lambda$3(CoreGeoBone bone, SpeedboatEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(-4 * Mth.lerp(state.getPartialTick(), vehicle.getRudderRotO(), vehicle.getRudderRot()));
   }

   private static final void collectTransform$lambda$4(CoreGeoBone bone, SpeedboatEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotY(Mth.lerp(state.getPartialTick(), vehicle.getRudderRotO(), vehicle.getRudderRot()));
   }
}
