package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Collection;
import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ThirdPersonHudAttitude {
   @NotNull
   public static final ThirdPersonHudAttitude INSTANCE = new ThirdPersonHudAttitude();

   private ThirdPersonHudAttitude() {
   }

   @Nullable
   public final Double bankDegrees(double noseX, double noseY, double noseDepth, double rightX, double rightY, double rightDepth) {
      Double[] dx = new Double[]{noseX, noseY, noseDepth, rightX, rightY, rightDepth};
      var $this$all$iv = CollectionsKt.listOf(dx);
      int $i$f$all = 0;
      boolean var10000;
      if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
         var10000 = true;
      } else {
         Iterator dy = $this$all$iv.iterator();

         while (true) {
            if (!dy.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = dy.next();
            double it = ((Number)element$iv).doubleValue();
            int $i$a$-all-ThirdPersonHudAttitude$bankDegrees$1 = 0;
            if (Double.isInfinite(it) || Double.isNaN(it)) {
               var10000 = false;
               break;
            }
         }
      }

      if (var10000 && !(noseDepth <= 1.0E-4) && !(rightDepth <= 1.0E-4)) {
         double dxx = rightX - noseX;
         double dy = rightY - noseY;
         return dxx * dxx + dy * dy < 1.0E-12 ? null : Math.toDegrees(Math.atan2(dy, dxx));
      } else {
         return null;
      }
   }
}
