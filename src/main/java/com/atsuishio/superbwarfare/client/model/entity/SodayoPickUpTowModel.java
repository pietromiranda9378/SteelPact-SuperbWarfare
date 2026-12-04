package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class SodayoPickUpTowModel extends VehicleModel<SodayoPickUpTowEntity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<SodayoPickUpTowEntity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      if (Intrinsics.areEqual(boneName, "control")) {
         return SodayoPickUpTowModel::collectTransform$lambda$0;
      } else if (Intrinsics.areEqual(boneName, "head")) {
         return SodayoPickUpTowModel::collectTransform$lambda$1;
      } else {
         return Intrinsics.areEqual(boneName, "guanmiao") ? SodayoPickUpTowModel::collectTransform$lambda$2 : super.collectTransform(boneName);
      }
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, SodayoPickUpTowEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(8 * Mth.lerp(state.getPartialTick(), vehicle.getRudderRotO(), vehicle.getRudderRot()));
   }

   private static final void collectTransform$lambda$1(CoreGeoBone bone, SodayoPickUpTowEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(
         bone.getRotZ()
            + (float)(
               0.2F * Mth.lerp(state.getPartialTick(), vehicle.getRudderRotO(), vehicle.getRudderRot()) * vehicle.getDeltaMovement().horizontalDistance()
            )
      );
      bone.setRotZ(bone.getRotZ() * 0.8F);
      bone.setRotX(bone.getRotX() + -2.0F * (float)vehicle.getAcceleration());
      bone.setRotX(bone.getRotX() * 0.8F);
   }

   private static final void collectTransform$lambda$2(CoreGeoBone bone, SodayoPickUpTowEntity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setHidden(
         vehicle.getTurretControllerIndex() == vehicle.getSeatIndex((Entity)MinecraftUtil.getLocalPlayer())
            && (MinecraftUtil.getOptions().getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
      );
   }
}
