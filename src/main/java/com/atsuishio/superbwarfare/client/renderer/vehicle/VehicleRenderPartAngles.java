package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class VehicleRenderPartAngles {
   @NotNull
   public static final VehicleRenderPartAngles INSTANCE = new VehicleRenderPartAngles();

   private VehicleRenderPartAngles() {
   }

   public final float yaw(float previous, float current, float partialTick) {
      return this.sample(previous, current, partialTick, true);
   }

   public final float pitch(float previous, float current, float partialTick) {
      return this.sample(previous, current, partialTick, false);
   }

   private final float sample(float previous, float current, float partialTick, boolean angular) {
      if (!Float.isInfinite(previous)
         && !Float.isNaN(previous)
         && !Float.isInfinite(current)
         && !Float.isNaN(current)
         && !Float.isInfinite(partialTick)
         && !Float.isNaN(partialTick)) {
         float alpha = RangesKt.coerceIn(partialTick, 0.0F, 1.0F);
         return angular ? Mth.rotLerp(alpha, previous, current) : Mth.lerp(alpha, previous, current);
      } else {
         Float var6 = current;
         float p0 = var6.floatValue();
         int $i$a$-takeIf-VehicleRenderPartAngles$sample$1 = 0;
         Float var10000 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var6 : null;
         float var13;
         if (var10000 != null) {
            var13 = var10000;
         } else {
            Float var11 = previous;
            float p0x = var11.floatValue();
            int $i$a$-takeIf-VehicleRenderPartAngles$sample$2 = 0;
            Float var14 = !Float.isInfinite(p0x) && !Float.isNaN(p0x) ? var11 : null;
            var13 = var14 != null ? var14 : 0.0F;
         }

         return var13;
      }
   }
}
