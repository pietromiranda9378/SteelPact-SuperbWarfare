package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.Plz05Entity;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class Plz05Model extends VehicleModel<Plz05Entity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<Plz05Entity> collectTransform(@NotNull String boneName) {
      Intrinsics.checkNotNullParameter(boneName, "boneName");
      VehicleModel.TransformContext var10000;
      if (Intrinsics.areEqual(boneName, "titop1")) {
         var10000 = (_a0, _a1, _a2) -> Plz05Model.collectTransform$lambda$0((CoreGeoBone)_a0, (Plz05Entity)_a1, (AnimationState)_a2);
      } else {
         if (Intrinsics.areEqual(boneName, "barrel")) {
            return (_a0, _a1, _a2) -> Plz05Model.collectTransform$lambda$1(this, _a0, _a1, _a2);
         }

         var10000 = super.collectTransform(boneName);
      }

      return var10000;
   }

   @Override
   public float getBoneRotX(float t) {
      if (t <= 43.6667) {
         return 0.0F;
      } else if (t <= 44.3333) {
         return Mth.lerp((t - 43.6667F) / 0.6666031F, 0.0F, -45.0F);
      } else if (t <= 45.6667) {
         return Mth.lerp((t - 44.3333F) / 1.3333969F, -45.0F, -67.5F);
      } else if (t <= 46.3333) {
         return Mth.lerp((t - 45.6667F) / 0.6666031F, -67.5F, -90.0F);
      } else if (t <= 47.6667) {
         return -90.0F;
      } else if (t <= 48.3333) {
         return Mth.lerp((t - 47.6667F) / 0.6666031F, -90.0F, -135.0F);
      } else if (t <= 49.3333) {
         return Mth.lerp(t - 48.3333F, -135.0F, -145.0F);
      } else if (t <= 50.0F) {
         return Mth.lerp((t - 49.3333F) / 0.66669846F, -145.0F, -154.5F);
      } else if (t <= 54.6667) {
         return -154.5F;
      } else if (t <= 55.3333) {
         return Mth.lerp((t - 54.6667F) / 0.6666031F, -154.5F, -180.0F);
      } else if (t <= 86.4167) {
         return -180.0F;
      } else if (t <= 87.0833) {
         return Mth.lerp((t - 86.4167F) / 0.66659546F, -180.0F, -200.0F);
      } else if (t <= 95.0F) {
         return Mth.lerp((t - 87.0833F) / 7.9167023F, -200.0F, -210.0F);
      } else if (t <= 95.6667) {
         return Mth.lerp((t - 95.0F) / 0.6667023F, -210.0F, -225.0F);
      } else if (t <= 96.3333) {
         return Mth.lerp((t - 95.6667F) / 0.66659546F, -225.0F, -247.5F);
      } else if (t <= 97.0F) {
         return Mth.lerp((t - 96.3333F) / 0.6667023F, -247.5F, -270.0F);
      } else if (t <= 98.0F) {
         return Mth.lerp(t - 97.0F, -270.0F, -272.5F);
      } else if (t <= 98.6667) {
         return Mth.lerp((t - 98.0F) / 0.6667023F, -272.5F, -315.0F);
      } else if (t <= 99.6667) {
         return Mth.lerp(t - 98.6667F, -315.0F, -337.5F);
      } else {
         return t <= 99.9999 ? Mth.lerp((t - 99.6667F) / 0.33329773F, -337.5F, -360.0F) : 0.0F;
      }
   }

   @Override
   public float getBoneMoveY(float t) {
      if (t <= 44.0F) {
         return Mth.lerp(t / 44.0F, 0.0F, -0.6F);
      } else if (t <= 46.0F) {
         return Mth.lerp((t - 44.0F) / 2.0F, -0.6F, -4.13F);
      } else if (t <= 48.0F) {
         return Mth.lerp((t - 46.0F) / 2.0F, -4.13F, -9.565F);
      } else if (t <= 49.5833) {
         return Mth.lerp((t - 48.0F) / 1.5833015F, -9.565F, -12.32F);
      } else if (t <= 55.0F) {
         return Mth.lerp((t - 49.5833F) / 5.4166985F, -12.32F, -19.71F);
      } else if (t <= 86.75) {
         return Mth.lerp((t - 55.0F) / 31.75F, -19.71F, -19.67F);
      } else if (t <= 95.3333) {
         return Mth.lerp((t - 86.75F) / 8.583298F, -19.67F, -11.005F);
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 95.3333F) / 1.3334045F, -11.005F, -8.35F);
      } else {
         return t <= 98.3333 ? Mth.lerp((t - 96.6667F) / 1.6665955F, -8.35F, -3.285F) : Mth.lerp((t - 98.3333F) / 1.6667023F, -3.285F, 0.0F);
      }
   }

   @Override
   public float getBoneMoveZ(float t) {
      if (t <= 44.0F) {
         return Mth.lerp(t / 44.0F, 0.0F, 133.75F);
      } else if (t <= 46.0F) {
         return Mth.lerp((t - 44.0F) / 2.0F, 133.75F, 137.405F);
      } else if (t <= 48.0F) {
         return Mth.lerp((t - 46.0F) / 2.0F, 137.405F, 137.47F);
      } else if (t <= 49.5833) {
         return Mth.lerp((t - 48.0F) / 1.5833015F, 137.47F, 134.72F);
      } else if (t <= 55.0F) {
         return Mth.lerp((t - 49.5833F) / 5.4166985F, 134.72F, 119.36F);
      } else if (t <= 86.75) {
         return Mth.lerp((t - 55.0F) / 31.75F, 119.36F, 23.32F);
      } else if (t <= 95.3333) {
         return Mth.lerp((t - 86.75F) / 8.583298F, 23.32F, -0.695F);
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 95.3333F) / 1.3334045F, -0.695F, -3.205F);
      } else {
         return t <= 98.3333 ? Mth.lerp((t - 96.6667F) / 1.6665955F, -3.205F, -3.28F) : Mth.lerp((t - 98.3333F) / 1.6667023F, -3.28F, 0.0F);
      }
   }

   @Override
   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   private static final void collectTransform$lambda$0(CoreGeoBone bone, Plz05Entity vehicle, AnimationState var2) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var2, "<unused var>");
      bone.setHidden(
         vehicle.getNthEntity(vehicle.getTurretControllerIndex()) == MinecraftUtil.getLocalPlayer()
            && MinecraftUtil.getOptions().getCameraType() == CameraType.FIRST_PERSON
      );
   }

   private static final void collectTransform$lambda$1(Plz05Model this$0, CoreGeoBone bone, Plz05Entity vehicle, AnimationState var3) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(var3, "<unused var>");
      bone.setRotX(
         !vehicle.getLockTurret()
            ? Mth.clamp(-this$0.getTurretXRot(), vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0)
            : 0.02094395F
      );
   }
}
