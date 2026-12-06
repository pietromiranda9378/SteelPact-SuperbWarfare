package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.A10Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;

public final class A10Model extends VehicleModel<A10Entity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<A10Entity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      switch (boneName.hashCode()) {
         case -1206803509:
            if (boneName.equals("missile1")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$14(this, _a0, _a1, _a2);
            }
            break;
         case -1206803508:
            if (boneName.equals("missile2")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$15(this, _a0, _a1, _a2);
            }
            break;
         case -1206803507:
            if (boneName.equals("missile3")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$16(this, _a0, _a1, _a2);
            }
            break;
         case -1206803506:
            if (boneName.equals("missile4")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$17(this, _a0, _a1, _a2);
            }
            break;
         case -791575039:
            if (boneName.equals("weiyiL")) {
               return A10Model::collectTransform$lambda$7;
            }
            break;
         case -791575033:
            if (boneName.equals("weiyiR")) {
               return A10Model::collectTransform$lambda$7;
            }
            break;
         case -787750207:
            if (boneName.equals("wingLB")) {
               return A10Model::collectTransform$lambda$5;
            }
            break;
         case -787750191:
            if (boneName.equals("wingLR")) {
               return A10Model::collectTransform$lambda$1;
            }
            break;
         case -787750021:
            if (boneName.equals("wingRB")) {
               return A10Model::collectTransform$lambda$6;
            }
            break;
         case -787750005:
            if (boneName.equals("wingRR")) {
               return A10Model::collectTransform$lambda$2;
            }
            break;
         case -613804039:
            if (boneName.equals("qianzhou2")) {
               return A10Model::collectTransform$lambda$9;
            }
            break;
         case 3168655:
            if (boneName.equals("gear")) {
               return A10Model::collectTransform$lambda$8;
            }
            break;
         case 3506402:
            if (boneName.equals("root")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$0(this, _a0, _a1, _a2);
            }
            break;
         case 93919695:
            if (boneName.equals("bomb1")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$11(this, _a0, _a1, _a2);
            }
            break;
         case 93919696:
            if (boneName.equals("bomb2")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$12(this, _a0, _a1, _a2);
            }
            break;
         case 93919697:
            if (boneName.equals("bomb3")) {
               return (_a0, _a1, _a2) -> A10Model.collectTransform$lambda$13(this, _a0, _a1, _a2);
            }
            break;
         case 98228355:
            if (boneName.equals("gear2")) {
               return A10Model::collectTransform$lambda$8;
            }
            break;
         case 98228356:
            if (boneName.equals("gear3")) {
               return A10Model::collectTransform$lambda$8;
            }
            break;
         case 831030503:
            if (boneName.equals("maingun")) {
               return A10Model::collectTransform$lambda$10;
            }
            break;
         case 950031193:
            if (boneName.equals("qianzhou")) {
               return A10Model::collectTransform$lambda$9;
            }
            break;
         case 1349547905:
            if (boneName.equals("wingLR2")) {
               return A10Model::collectTransform$lambda$3;
            }
            break;
         case 1349553671:
            if (boneName.equals("wingRR2")) {
               return A10Model::collectTransform$lambda$4;
            }
      }

      return null;
   }

   public final boolean shouldHideBomb(@NotNull VehicleEntity vehicle, int ammo) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GunData var10000 = vehicle.getGunData("Bomb");
      if (var10000 == null) {
         return false;
      } else {
         GunData gunData = var10000;
         return gunData.ammo.get() < ammo;
      }
   }

   public final boolean shouldHideMissile(@NotNull VehicleEntity vehicle, int ammo) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      GunData var10000 = vehicle.getGunData("Missile");
      if (var10000 == null) {
         return false;
      } else {
         GunData gunData = var10000;
         return gunData.ammo.get() < ammo;
      }
   }

   private static final void collectTransform$lambda$0(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.getHideForTurretControllerWhileZooming() && vehicle.getWeaponIndex(0) == 2);
   }

   private static final void collectTransform$lambda$1(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1LRotO(), vehicle.getFlap1LRot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$2(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1RRotO(), vehicle.getFlap1RRot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$3(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1L2RotO(), vehicle.getFlap1L2Rot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$4(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(1.5F * Mth.lerp(state.getPartialTick(), vehicle.getFlap1R2RotO(), vehicle.getFlap1R2Rot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$5(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(Mth.lerp(state.getPartialTick(), vehicle.getFlap2LRotO(), vehicle.getFlap2LRot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$6(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(Mth.lerp(state.getPartialTick(), vehicle.getFlap2RRotO(), vehicle.getFlap2RRot()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$7(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotY(Mth.clamp(Mth.lerp(state.getPartialTick(), vehicle.getFlap3RotO(), vehicle.getFlap3Rot()), -20.0F, 20.0F) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$8(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotX(vehicle.gearRot(state.getPartialTick()) * (float) (Math.PI / 180.0));
   }

   private static final void collectTransform$lambda$9(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      bone.setRotZ(Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
   }

   private static final void collectTransform$lambda$10(CoreGeoBone bone, A10Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      BoneSnapshot var10000 = bone.getInitialSnapshot();
      float baseRotZ = var10000 != null ? var10000.getRotZ() : 0.0F;
      bone.setRotZ(baseRotZ + Mth.lerp(state.getPartialTick(), vehicle.getPrevBarrelRoll(), vehicle.getBarrelRoll()));
   }

   private static final void collectTransform$lambda$11(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideBomb(vehicle, 3));
   }

   private static final void collectTransform$lambda$12(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideBomb(vehicle, 2));
   }

   private static final void collectTransform$lambda$13(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideBomb(vehicle, 1));
   }

   private static final void collectTransform$lambda$14(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideMissile(vehicle, 4));
   }

   private static final void collectTransform$lambda$15(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideMissile(vehicle, 3));
   }

   private static final void collectTransform$lambda$16(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideMissile(vehicle, 2));
   }

   private static final void collectTransform$lambda$17(A10Model this$0, CoreGeoBone bone, A10Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setHidden(this$0.shouldHideMissile(vehicle, 1));
   }
}
