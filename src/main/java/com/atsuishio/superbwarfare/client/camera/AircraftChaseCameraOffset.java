package com.atsuishio.superbwarfare.client.camera;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftChaseCameraOffset {
   @NotNull
   public static final AircraftChaseCameraOffset INSTANCE = new AircraftChaseCameraOffset();
   public static final double FIXED_WING_DISTANCE_SCALE = 1.4;
   public static final double HELICOPTER_DISTANCE_SCALE = 1.45;
   public static final double HELICOPTER_EXTRA_HEIGHT_BLOCKS = 1.5;
   public static final double HELICOPTER_LEFT_PER_BACK = 0.0;
   public static final double HELICOPTER_FREELOOK_MIN = -3.0;
   public static final double HELICOPTER_FREELOOK_MAX = 48.0;
   public static final double HELICOPTER_FREELOOK_STEP = 2.0;
   public static final double DEFAULT_FREELOOK_MIN = -3.0;
   public static final double DEFAULT_FREELOOK_MAX = 8.0;

   private AircraftChaseCameraOffset() {
   }

   public final double freeLookDistance(@Nullable VehicleType type, double current, double delta) {
      return type == VehicleType.HELICOPTER ? RangesKt.coerceIn(current - delta * 2.0, -3.0, 48.0) : RangesKt.coerceIn(current - delta, -3.0, 8.0);
   }

   @NotNull
   public final Vec3 chase(@Nullable VehicleType type, @NotNull Vec3 authored) {
      Intrinsics.checkNotNullParameter(authored, "authored");
      Vec3 var10000;
      switch (type == null ? -1 : AircraftChaseCameraOffset.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)type).ordinal()]) {
         case 1:
            var10000 = authored.scale(1.4);
            Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
            break;
         case 2:
            double back = -authored.z * 1.45;
            var10000 = new Vec3(authored.x + 0.0 * RangesKt.coerceAtLeast(back, 0.0), authored.y * 1.45 + 1.5, -back);
            break;
         default:
            var10000 = authored;
      }

      return var10000;
   }

   @NotNull
   public final Vec3 thirdPerson(@Nullable VehicleType type, @NotNull Vec3 authored) {
      Intrinsics.checkNotNullParameter(authored, "authored");
      Vec3 chase = this.chase(type, new Vec3(authored.x, authored.y, -authored.z));
      return new Vec3(chase.x, chase.y, -chase.z);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleType.values().length];

         try {
            var0[VehicleType.AIRPLANE.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleType.HELICOPTER.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
