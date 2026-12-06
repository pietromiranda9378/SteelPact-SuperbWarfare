package com.atsuishio.superbwarfare.client.model.entity;

import com.atsuishio.superbwarfare.entity.vehicle.T90aEntity;
import net.minecraft.util.Mth;

public final class T90aModel extends VehicleModel<T90aEntity> {
   @Override
   public float getBoneRotX(float t) {
      if (t <= 42.3333) {
         return -1.25F;
      } else if (t <= 47.6667) {
         return Mth.lerp((t - 42.3333F) / 5.333397F, -1.25F, -135.0F);
      } else if (t <= 48.6667) {
         return -135.0F;
      } else if (t <= 49.3333) {
         return Mth.lerp((t - 48.6667F) / 0.6666031F, -135.0F, -145.4F);
      } else if (t <= 50.0F) {
         return Mth.lerp((t - 49.3333F) / 0.66669846F, -145.4F, -155.0F);
      } else if (t <= 54.0F) {
         return -155.0F;
      } else if (t <= 56.6667) {
         return Mth.lerp((t - 54.0F) / 2.6666985F, -155.0F, -180.0F);
      } else if (t <= 87.0F) {
         return -180.0F;
      } else if (t <= 88.6667) {
         return Mth.lerp((t - 87.0F) / 1.6667023F, -180.0F, -216.0F);
      } else if (t <= 93.8333) {
         return -216.0F;
      } else if (t <= 94.1667) {
         return Mth.lerp((t - 93.8333F) / 0.33340454F, -216.0F, -218.5F);
      } else if (t <= 94.5) {
         return Mth.lerp((t - 94.1667F) / 0.33329773F, -218.5F, -221.0F);
      } else if (t <= 95.5) {
         return -221.0F;
      } else {
         return t <= 100.0F ? Mth.lerp((t - 95.5F) / 4.5F, -221.0F, -360.0F) : 0.0F;
      }
   }

   @Override
   public float getBoneMoveY(float t) {
      if (t <= 43.0F) {
         return Mth.lerp(t / 43.0F, 0.1F, -2.35F);
      } else if (t <= 44.0F) {
         return Mth.lerp(t - 43.0F, -2.35F, -3.46F);
      } else if (t <= 44.8333) {
         return Mth.lerp((t - 44.0F) / 0.83330154F, -3.46F, -5.665F);
      } else if (t <= 45.75) {
         return Mth.lerp((t - 44.8333F) / 0.91669846F, -5.665F, -7.72F);
      } else if (t <= 46.75) {
         return Mth.lerp(t - 45.75F, -7.72F, -9.965F);
      } else if (t <= 48.0F) {
         return Mth.lerp((t - 46.75F) / 1.25F, -9.965F, -12.62F);
      } else if (t <= 49.25) {
         return Mth.lerp((t - 48.0F) / 1.25F, -12.62F, -14.57F);
      } else if (t <= 54.0F) {
         return Mth.lerp((t - 49.25F) / 4.75F, -14.57F, -19.92F);
      } else if (t <= 55.1667) {
         return Mth.lerp((t - 54.0F) / 1.1666985F, -19.92F, -20.81F);
      } else if (t <= 56.6667) {
         return Mth.lerp((t - 55.1667F) / 1.5F, -20.81F, -20.92F);
      } else if (t <= 86.6667) {
         return Mth.lerp((t - 56.6667F) / 30.000004F, -20.92F, -21.02F);
      } else if (t <= 87.1667) {
         return Mth.lerp((t - 86.6667F) / 0.5F, -21.02F, -21.05F);
      } else if (t <= 87.75) {
         return Mth.lerp((t - 87.1667F) / 0.5832977F, -21.05F, -20.77F);
      } else if (t <= 88.3333) {
         return Mth.lerp((t - 87.75F) / 0.5832977F, -20.77F, -20.09F);
      } else if (t <= 88.8333) {
         return Mth.lerp((t - 88.3333F) / 0.5F, -20.09F, -19.32F);
      } else if (t <= 94.0833) {
         return Mth.lerp((t - 88.8333F) / 5.25F, -19.32F, -11.055F);
      } else if (t <= 95.0833) {
         return Mth.lerp(t - 94.0833F, -11.055F, -9.71F);
      } else if (t <= 96.0F) {
         return Mth.lerp((t - 95.0833F) / 0.9167023F, -9.71F, -8.1F);
      } else if (t <= 96.9167) {
         return Mth.lerp((t - 96.0F) / 0.9167023F, -8.1F, -5.56F);
      } else if (t <= 97.75) {
         return Mth.lerp((t - 96.9167F) / 0.8332977F, -5.56F, -3.26F);
      } else {
         return t <= 99.0F ? Mth.lerp((t - 97.75F) / 1.25F, -3.26F, -1.24F) : Mth.lerp(t - 99.0F, -1.24F, 0.1F);
      }
   }

   @Override
   public float getBoneMoveZ(float t) {
      if (t <= 43.0F) {
         return Mth.lerp(t / 43.0F, -3.0F, 112.75F);
      } else if (t <= 44.0F) {
         return Mth.lerp(t - 43.0F, 112.75F, 114.53F);
      } else if (t <= 44.8333) {
         return Mth.lerp((t - 44.0F) / 0.83330154F, 114.53F, 116.005F);
      } else if (t <= 45.75) {
         return Mth.lerp((t - 44.8333F) / 0.91669846F, 116.005F, 116.49F);
      } else if (t <= 46.75) {
         return Mth.lerp(t - 45.75F, 116.49F, 115.97F);
      } else if (t <= 48.0F) {
         return Mth.lerp((t - 46.75F) / 1.25F, 115.97F, 113.97F);
      } else if (t <= 49.25) {
         return Mth.lerp((t - 48.0F) / 1.25F, 113.97F, 111.47F);
      } else if (t <= 54.0F) {
         return Mth.lerp((t - 49.25F) / 4.75F, 111.47F, 100.1F);
      } else if (t <= 55.1667) {
         return Mth.lerp((t - 54.0F) / 1.1666985F, 100.1F, 97.31F);
      } else if (t <= 56.6667) {
         return Mth.lerp((t - 55.1667F) / 1.5F, 97.31F, 93.31F);
      } else if (t <= 86.6667) {
         return Mth.lerp((t - 56.6667F) / 30.000004F, 93.31F, 13.36F);
      } else if (t <= 87.1667) {
         return Mth.lerp((t - 86.6667F) / 0.5F, 13.36F, 12.03F);
      } else if (t <= 87.75) {
         return Mth.lerp((t - 87.1667F) / 0.5832977F, 12.03F, 10.47F);
      } else if (t <= 88.3333) {
         return Mth.lerp((t - 87.75F) / 0.5832977F, 10.47F, 8.96F);
      } else if (t <= 88.8333) {
         return Mth.lerp((t - 88.3333F) / 0.5F, 8.96F, 7.67F);
      } else if (t <= 94.0833) {
         return Mth.lerp((t - 88.8333F) / 5.25F, 7.67F, -3.395F);
      } else if (t <= 95.0833) {
         return Mth.lerp(t - 94.0833F, -3.395F, -5.05F);
      } else if (t <= 96.0F) {
         return Mth.lerp((t - 95.0833F) / 0.9167023F, -5.05F, -6.17F);
      } else if (t <= 96.9167) {
         return Mth.lerp((t - 96.0F) / 0.9167023F, -6.17F, -6.64F);
      } else if (t <= 97.75) {
         return Mth.lerp((t - 96.9167F) / 0.8332977F, -6.64F, -6.25F);
      } else {
         return t <= 99.0F ? Mth.lerp((t - 97.75F) / 1.25F, -6.25F, -4.99F) : Mth.lerp(t - 99.0F, -4.99F, -3.0F);
      }
   }

   @Override
   public float getTrackDistance() {
      return 2.25F;
   }
}
