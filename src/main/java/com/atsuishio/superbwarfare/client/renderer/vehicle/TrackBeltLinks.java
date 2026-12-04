package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;

public final class TrackBeltLinks {
   @NotNull
   public static final TrackBeltLinks.Companion Companion = new TrackBeltLinks.Companion(null);
   @NotNull
   private final TrackBeltPath path;
   private final int count;
   private final float pitch;
   private final float halfThickness;
   private final float spacing;
   @NotNull
   private final float[] scratch;

   public TrackBeltLinks(@NotNull TrackBeltPath path, int count, float pitch, float halfThickness) {
      Intrinsics.checkNotNullParameter(path, "path");
      super();
      this.path = path;
      this.count = count;
      this.pitch = pitch;
      this.halfThickness = halfThickness;
      this.spacing = this.path.getLength() / this.count;
      this.scratch = new float[8];
   }

   @NotNull
   public final TrackBeltPath getPath() {
      return this.path;
   }

   public final int getCount() {
      return this.count;
   }

   public final float getSpacing() {
      return this.spacing;
   }

   public final void linkInto(int index, float travel, @NotNull float[] out, int offset) {
      Intrinsics.checkNotNullParameter(out, "out");
      float s = index * this.spacing + travel;
      float h = this.spacing * 0.5F;
      this.path.pointInto(s - h, this.scratch, 0);
      this.path.pointInto(s + h, this.scratch, 2);
      this.path.pointInto(s - 3.0F * h, this.scratch, 4);
      this.path.pointInto(s + 3.0F * h, this.scratch, 6);
      float sz = this.scratch[0];
      float sy = this.scratch[1];
      float ez = this.scratch[2];
      float ey = this.scratch[3];
      float dz = ez - sz;
      float dy = ey - sy;
      float chord = (float)Math.hypot(dz, dy);
      float rotation = this.chordDegrees(dy, dz);
      float startExt = 0.0F;
      float endExt = 0.0F;
      if (this.halfThickness > 0.0F && chord > 1.0E-6F) {
         startExt = this.joint(this.chordDegrees(sy - this.scratch[5], sz - this.scratch[4]), rotation);
         endExt = this.joint(rotation, this.chordDegrees(this.scratch[7] - ey, this.scratch[6] - ez));
      }

      float shift = chord > 1.0E-6F ? (endExt - startExt) / (2.0F * chord) : 0.0F;
      out[offset] = (sz + ez) * 0.5F + dz * shift;
      out[offset + 1] = (sy + ey) * 0.5F + dy * shift;
      out[offset + 2] = rotation;
      out[offset + 3] = this.pitch > 1.0E-6F ? (chord + startExt + endExt) / this.pitch : 1.0F;
   }

   private final float joint(float fromDegrees, float toDegrees) {
      float delta = (toDegrees - fromDegrees) % 360.0F;
      if (delta > 180.0F) {
         delta -= 360.0F;
      }

      if (delta < -180.0F) {
         delta += 360.0F;
      }

      double half = Math.toRadians(Math.abs(delta) * 0.5);
      return (float)(this.halfThickness * RangesKt.coerceAtMost(Math.tan(half), 4.0));
   }

   private final float chordDegrees(float deltaY, float deltaZ) {
      return (float)Math.toDegrees(Math.atan2(-deltaY, deltaZ));
   }

   @JvmStatic
   public static final int countFor(float length, float pitch, int available) {
      return Companion.countFor(length, pitch, available);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final int countFor(float length, float pitch, int available) {
         return pitch > 0.0F && available > 0 ? RangesKt.coerceIn(Math.round(length / pitch), 3, available) : RangesKt.coerceAtLeast(available, 0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
