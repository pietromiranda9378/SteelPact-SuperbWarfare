package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.Hpj11Entity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class Hpj11Model extends VehicleModel<Hpj11Entity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<Hpj11Entity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      switch (boneName.hashCode()) {
         case -1574304970:
            if (boneName.equals("paoguanroll")) {
               return Hpj11Model::collectTransform$lambda$2;
            }
            break;
         case -938586644:
            if (boneName.equals("radar2")) {
               return Hpj11Model::collectTransform$lambda$0;
            }
            break;
         case 112768:
            if (boneName.equals("rdr")) {
               return (_a0, _a1, _a2) -> Hpj11Model.collectTransform$lambda$1(this, _a0, _a1, _a2);
            }
            break;
         case 3495858:
            if (boneName.equals("rdr2")) {
               return (_a0, _a1, _a2) -> Hpj11Model.collectTransform$lambda$1(this, _a0, _a1, _a2);
            }
            break;
         case 97513422:
            if (boneName.equals("flare")) {
               return Hpj11Model::collectTransform$lambda$3;
            }
      }

      return super.collectTransform(boneName);
   }

   @Override
   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, Hpj11Entity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      bone.setHidden(
         vehicle.getNthEntity(vehicle.getTurretControllerIndex()) == MinecraftUtil.getLocalPlayer()
            && (MinecraftUtil.getOptions().getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
      );
   }

   private static final void collectTransform$lambda$1(Hpj11Model this$0, CoreGeoBone bone, Hpj11Entity var2, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotX(this$0.getAnimationProcessor().getBone("barrel").getRotX());
   }

   private static final void collectTransform$lambda$2(CoreGeoBone bone, Hpj11Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getPrevBarrelRoll(), vehicle.getBarrelRoll()));
   }

   private static final void collectTransform$lambda$3(CoreGeoBone bone, Hpj11Entity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      GunData gunData = vehicle.getGunData(0);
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
