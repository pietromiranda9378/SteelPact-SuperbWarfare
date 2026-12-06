package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.Bmp2Entity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;

public final class Bmp2Model extends VehicleModel<Bmp2Entity> {
   @Nullable
   @Override
   public VehicleModel.TransformContext<Bmp2Entity> collectTransform(@NotNull String boneName) {
      label18: {
         Intrinsics.checkNotNullParameter(boneName, "boneName");
         switch (boneName.hashCode()) {
            case -1781848959:
               if (boneName.equals("TrackL")) {
                  break label18;
               }
               break;
            case -1781848953:
               if (boneName.equals("TrackR")) {
                  break label18;
               }
               break;
            case 3016401:
               if (boneName.equals("base")) {
                  break label18;
               }
         }

         return super.collectTransform(boneName);
      }

      VehicleModel.TransformContext baseTransform = super.collectTransform(boneName);
      return (_a0, _a1, _a2) -> Bmp2Model.collectTransform$lambda$0(baseTransform, _a0, _a1, _a2);
   }

   @Override
   public float getBoneRotX(float t) {
      if (t <= 37.6667) {
         return 0.0F;
      } else if (t <= 38.5833) {
         return Mth.lerp((t - 37.6667F) / 0.9166031F, 0.0F, -45.0F);
      } else if (t <= 39.75) {
         return -45.0F;
      } else if (t <= 40.6667) {
         return Mth.lerp((t - 39.75F) / 0.91669846F, -45.0F, -90.0F);
      } else if (t <= 41.6667) {
         return -90.0F;
      } else if (t <= 42.5) {
         return -90.0F;
      } else if (t <= 43.5) {
         return Mth.lerp(t - 42.5F, -90.0F, -135.0F);
      } else if (t <= 44.5833) {
         return -135.0F;
      } else if (t <= 45.0833) {
         return Mth.lerp((t - 44.5833F) / 0.5F, -135.0F, -150.0F);
      } else if (t <= 52.25) {
         return -150.0F;
      } else if (t <= 52.75) {
         return Mth.lerp((t - 52.25F) / 0.5F, -150.0F, -180.0F);
      } else if (t <= 84.3333) {
         return -180.0F;
      } else if (t <= 84.9167) {
         return Mth.lerp((t - 84.3333F) / 0.58340454F, -180.0F, -210.0F);
      } else if (t <= 92.5833) {
         return -210.0F;
      } else if (t <= 93.4167) {
         return Mth.lerp((t - 92.5833F) / 0.83340454F, -210.0F, -220.0F);
      } else if (t <= 94.25) {
         return -220.0F;
      } else if (t <= 94.9167) {
         return Mth.lerp((t - 94.25F) / 0.6667023F, -220.0F, -243.33F);
      } else if (t <= 95.75) {
         return Mth.lerp((t - 94.9167F) / 0.8332977F, -243.33F, -270.0F);
      } else if (t <= 96.8333) {
         return -270.0F;
      } else if (t <= 97.5833) {
         return Mth.lerp((t - 96.8333F) / 0.75F, -270.0F, -315.0F);
      } else if (t <= 98.8333) {
         return -315.0F;
      } else {
         return t <= 99.5833 ? Mth.lerp((t - 98.8333F) / 0.75F, -315.0F, -360.0F) : 0.0F;
      }
   }

   @Override
   public float getBoneMoveY(float t) {
      if (t <= 37.6667) {
         return 0.0F;
      } else if (t <= 38.5833) {
         return Mth.lerp((t - 37.6667F) / 0.9166031F, 0.0F, -1.8F);
      } else if (t <= 40.3333) {
         return Mth.lerp((t - 38.5833F) / 1.75F, -1.8F, -4.1F);
      } else if (t <= 42.9167) {
         return Mth.lerp((t - 40.3333F) / 2.583397F, -4.1F, -10.3F);
      } else if (t <= 44.25) {
         return Mth.lerp((t - 42.9167F) / 1.3333015F, -10.3F, -12.9F);
      } else if (t <= 52.4167) {
         return Mth.lerp((t - 44.25F) / 8.166698F, -12.9F, -23.96F);
      } else if (t <= 84.5833) {
         return -23.96F;
      } else if (t <= 93.0F) {
         return Mth.lerp((t - 84.5833F) / 8.416702F, -23.96F, -12.93F);
      } else if (t <= 95.25) {
         return Mth.lerp((t - 93.0F) / 2.25F, -12.93F, -10.085F);
      } else if (t <= 97.5) {
         return Mth.lerp((t - 95.25F) / 2.25F, -10.085F, -4.585F);
      } else if (t <= 98.8333) {
         return Mth.lerp((t - 97.5F) / 1.3332977F, -4.585F, -1.165F);
      } else {
         return t <= 99.25 ? Mth.lerp((t - 98.8333F) / 0.41670227F, -1.165F, -0.25F) : Mth.lerp((t - 99.25F) / 0.75F, -0.25F, 0.0F);
      }
   }

   @Override
   public float getBoneMoveZ(float t) {
      if (t <= 37.6667) {
         return Mth.lerp(t / 37.6667F, 0.0F, 111.6F);
      } else if (t <= 38.5833) {
         return Mth.lerp((t - 37.6667F) / 0.9166031F, 111.6F, 113.25F);
      } else if (t <= 40.3333) {
         return Mth.lerp((t - 38.5833F) / 1.75F, 113.25F, 116.0F);
      } else if (t <= 42.9167) {
         return 116.0F;
      } else if (t <= 44.25) {
         return Mth.lerp((t - 42.9167F) / 1.3333015F, 116.0F, 113.5F);
      } else if (t <= 52.4167) {
         return Mth.lerp((t - 44.25F) / 8.166698F, 113.5F, 96.25F);
      } else if (t <= 84.5833) {
         return Mth.lerp((t - 52.4167F) / 32.1666F, 96.25F, 14.095F);
      } else if (t <= 93.0F) {
         return Mth.lerp((t - 84.5833F) / 8.416702F, 14.095F, -3.565F);
      } else if (t <= 95.25) {
         return Mth.lerp((t - 93.0F) / 2.25F, -3.565F, -6.35F);
      } else if (t <= 97.5) {
         return Mth.lerp((t - 95.25F) / 2.25F, -6.35F, -6.39F);
      } else if (t <= 98.8333) {
         return Mth.lerp((t - 97.5F) / 1.3332977F, -6.39F, -3.03F);
      } else {
         return t <= 99.25 ? Mth.lerp((t - 98.8333F) / 0.41670227F, -3.03F, -1.95F) : Mth.lerp((t - 99.25F) / 0.75F, -1.95F, 0.0F);
      }
   }

   private static final void collectTransform$lambda$0(VehicleModel.TransformContext $baseTransform, CoreGeoBone bone, Bmp2Entity vehicle, AnimationState state) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      bone.setHidden(
         player != null
            && vehicle == player.getVehicle()
            && vehicle.getFirstPassenger() != player
            && (MinecraftUtil.getOptions().getCameraType() == CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
      );
      if ($baseTransform != null) {
         $baseTransform.transform(bone, vehicle, state);
      }
   }
}
