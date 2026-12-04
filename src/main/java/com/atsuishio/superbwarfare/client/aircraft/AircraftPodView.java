package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftPodView {
   @NotNull
   private final Vec3 position;
   private final float yawLimit;
   private final float pitchMin;
   private final float pitchMax;
   @NotNull
   private final String source;
   private final double maxZoom;
   private final double range;
   @Nullable
   private final String mount;
   private final int mountPosition;

   public AircraftPodView(
      @NotNull Vec3 position,
      float yawLimit,
      float pitchMin,
      float pitchMax,
      @NotNull String source,
      double maxZoom,
      double range,
      @Nullable String mount,
      int mountPosition
   ) {
      super();
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(source, "source");
      this.position = position;
      this.yawLimit = yawLimit;
      this.pitchMin = pitchMin;
      this.pitchMax = pitchMax;
      this.source = source;
      this.maxZoom = maxZoom;
      this.range = range;
      this.mount = mount;
      this.mountPosition = mountPosition;
   }

   // $VF: synthetic method
   public AircraftPodView(
      Vec3 var1, float var2, float var3, float var4, String var5, double var6, double var8, String var10, int var11, int var12, DefaultConstructorMarker var13
   ) {
      if ((var12 & 32) != 0) {
         var6 = 24.0;
      }

      if ((var12 & 64) != 0) {
         var8 = 8192.0;
      }

      if ((var12 & 128) != 0) {
         var10 = null;
      }

      if ((var12 & 256) != 0) {
         var11 = 0;
      }

      this(var1, var2, var3, var4, var5, var6, var8, var10, var11);
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   public final float getYawLimit() {
      return this.yawLimit;
   }

   public final float getPitchMin() {
      return this.pitchMin;
   }

   public final float getPitchMax() {
      return this.pitchMax;
   }

   @NotNull
   public final String getSource() {
      return this.source;
   }

   public final double getMaxZoom() {
      return this.maxZoom;
   }

   public final double getRange() {
      return this.range;
   }

   @Nullable
   public final String getMount() {
      return this.mount;
   }

   public final int getMountPosition() {
      return this.mountPosition;
   }

   @NotNull
   public final Vec3 component1() {
      return this.position;
   }

   public final float component2() {
      return this.yawLimit;
   }

   public final float component3() {
      return this.pitchMin;
   }

   public final float component4() {
      return this.pitchMax;
   }

   @NotNull
   public final String component5() {
      return this.source;
   }

   public final double component6() {
      return this.maxZoom;
   }

   public final double component7() {
      return this.range;
   }

   @Nullable
   public final String component8() {
      return this.mount;
   }

   public final int component9() {
      return this.mountPosition;
   }

   @NotNull
   public final AircraftPodView copy(
      @NotNull Vec3 position,
      float yawLimit,
      float pitchMin,
      float pitchMax,
      @NotNull String source,
      double maxZoom,
      double range,
      @Nullable String mount,
      int mountPosition
   ) {
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(source, "source");
      return new AircraftPodView(position, yawLimit, pitchMin, pitchMax, source, maxZoom, range, mount, mountPosition);
   }

   // $VF: synthetic method
   public static AircraftPodView copy$default(
      AircraftPodView var0,
      Vec3 var1,
      float var2,
      float var3,
      float var4,
      String var5,
      double var6,
      double var8,
      String var10,
      int var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var12 & 2) != 0) {
         var2 = var0.yawLimit;
      }

      if ((var12 & 4) != 0) {
         var3 = var0.pitchMin;
      }

      if ((var12 & 8) != 0) {
         var4 = var0.pitchMax;
      }

      if ((var12 & 16) != 0) {
         var5 = var0.source;
      }

      if ((var12 & 32) != 0) {
         var6 = var0.maxZoom;
      }

      if ((var12 & 64) != 0) {
         var8 = var0.range;
      }

      if ((var12 & 128) != 0) {
         var10 = var0.mount;
      }

      if ((var12 & 256) != 0) {
         var11 = var0.mountPosition;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var8, var10, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftPodView(position="
         + this.position
         + ", yawLimit="
         + this.yawLimit
         + ", pitchMin="
         + this.pitchMin
         + ", pitchMax="
         + this.pitchMax
         + ", source="
         + this.source
         + ", maxZoom="
         + this.maxZoom
         + ", range="
         + this.range
         + ", mount="
         + this.mount
         + ", mountPosition="
         + this.mountPosition
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + Float.hashCode(this.yawLimit);
      result = result * 31 + Float.hashCode(this.pitchMin);
      result = result * 31 + Float.hashCode(this.pitchMax);
      result = result * 31 + this.source.hashCode();
      result = result * 31 + Double.hashCode(this.maxZoom);
      result = result * 31 + Double.hashCode(this.range);
      result = result * 31 + (this.mount == null ? 0 : this.mount.hashCode());
      return result * 31 + Integer.hashCode(this.mountPosition);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftPodView var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (Float.compare(this.yawLimit, var2.yawLimit) != 0) {
         return false;
      } else if (Float.compare(this.pitchMin, var2.pitchMin) != 0) {
         return false;
      } else if (Float.compare(this.pitchMax, var2.pitchMax) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.source, var2.source)) {
         return false;
      } else if (Double.compare(this.maxZoom, var2.maxZoom) != 0) {
         return false;
      } else if (Double.compare(this.range, var2.range) != 0) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.mount, var2.mount) ? false : this.mountPosition == var2.mountPosition;
      }
   }
}
