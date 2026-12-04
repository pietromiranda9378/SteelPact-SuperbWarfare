package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleHudAimRay {
   @NotNull
   private final Vec3 origin;
   @NotNull
   private final Vec3 direction;

   public VehicleHudAimRay(@NotNull Vec3 origin, @NotNull Vec3 direction) {
      boolean var10000;
      label91: {
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         super();
         this.origin = origin;
         this.direction = direction;
         double var3 = this.origin.x;
         if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
            var3 = this.origin.y;
            if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
               var3 = this.origin.z;
               if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                  var10000 = true;
                  break label91;
               }
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         int $i$a$_require_VehicleHudAimRay$1 = 0;
         String var14 = "HUD aim origin must be finite";
         throw new IllegalArgumentException(var14.toString());
      } else {
         label69: {
            double var7 = this.direction.x;
            if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
               var7 = this.direction.y;
               if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
                  var7 = this.direction.z;
                  if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
                     var10000 = true;
                     break label69;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            int $i$a$_require_VehicleHudAimRay$2 = 0;
            String var12 = "HUD aim direction must be finite";
            throw new IllegalArgumentException(var12.toString());
         } else if (!(this.direction.lengthSqr() > 1.0E-12)) {
            int $i$a$_require_VehicleHudAimRay$3 = 0;
            String var10 = "HUD aim direction must be non-zero";
            throw new IllegalArgumentException(var10.toString());
         }
      }
   }

   @NotNull
   public final Vec3 getOrigin() {
      return this.origin;
   }

   @NotNull
   public final Vec3 getDirection() {
      return this.direction;
   }

   @NotNull
   public final Vec3 component1() {
      return this.origin;
   }

   @NotNull
   public final Vec3 component2() {
      return this.direction;
   }

   @NotNull
   public final VehicleHudAimRay copy(@NotNull Vec3 origin, @NotNull Vec3 direction) {
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(direction, "direction");
      return new VehicleHudAimRay(origin, direction);
   }

   // $VF: synthetic method
   public static VehicleHudAimRay copy$default(VehicleHudAimRay var0, Vec3 var1, Vec3 var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.origin;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.direction;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleHudAimRay(origin=" + this.origin + ", direction=" + this.direction + ")";
   }

   @Override
   public int hashCode() {
      int result = this.origin.hashCode();
      return result * 31 + this.direction.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleHudAimRay var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.origin, var2.origin) ? false : Intrinsics.areEqual(this.direction, var2.direction);
      }
   }
}
