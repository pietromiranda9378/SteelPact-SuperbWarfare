package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.client.animation.AnimationCurves;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class BulletOriginEase {
   @NotNull
   public static final BulletOriginEase INSTANCE = new BulletOriginEase();
   public static final double TICKS = 5.0;

   private BulletOriginEase() {
   }

   @NotNull
   public final Vec3 offset(@NotNull Vec3 origin, @NotNull Vec3 position, double age) {
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(position, "position");
      if (Double.isInfinite(age) || Double.isNaN(age)) {
         int $i$a$_require_BulletOriginEase$offset$1 = 0;
         String var7 = "Muzzle ease at a non-finite flight age " + age;
         throw new IllegalArgumentException(var7.toString());
      } else if (age >= 5.0) {
         Vec3 var8 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         return var8;
      } else {
         Object var10001 = AnimationCurves.EASE_OUT_CIRC.apply(Math.min(1.0, Math.max(0.0, age) / 5.0));
         Intrinsics.checkNotNullExpressionValue(var10001, "apply(...)");
         double rate = 1.0 - ((Number)var10001).doubleValue();
         Vec3 var10000 = origin.subtract(position).scale(rate);
         Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
         return var10000;
      }
   }
}
