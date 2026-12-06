package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleReticleFamily {
   @NotNull
   private final String id;
   @NotNull
   private final String title;
   @NotNull
   private final ReticleScale scale;
   private final double stroke;
   @NotNull
   private final ReticleColors day;
   @NotNull
   private final ReticleColors thermal;
   @NotNull
   private final List<ReticleMark> marks;
   @NotNull
   private final List<ReticleMark> dayMarks;
   @NotNull
   private final List<ReticleMark> thermalMarks;
   @NotNull
   private final List<ReticleReadout> readouts;

   public VehicleReticleFamily(
      @NotNull String id,
      @NotNull String title,
      @NotNull ReticleScale scale,
      double stroke,
      @NotNull ReticleColors day,
      @NotNull ReticleColors thermal,
      @NotNull List<? extends ReticleMark> marks,
      @NotNull List<? extends ReticleMark> dayMarks,
      @NotNull List<? extends ReticleMark> thermalMarks,
      @NotNull List<ReticleReadout> readouts
   ) {
      super();
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(title, "title");
      Intrinsics.checkNotNullParameter(scale, "scale");
      Intrinsics.checkNotNullParameter(day, "day");
      Intrinsics.checkNotNullParameter(thermal, "thermal");
      Intrinsics.checkNotNullParameter(marks, "marks");
      Intrinsics.checkNotNullParameter(dayMarks, "dayMarks");
      Intrinsics.checkNotNullParameter(thermalMarks, "thermalMarks");
      Intrinsics.checkNotNullParameter(readouts, "readouts");
      this.id = id;
      this.title = title;
      this.scale = scale;
      this.stroke = stroke;
      this.day = day;
      this.thermal = thermal;
      this.marks = (List<ReticleMark>)(Object)(List<ReticleMark>)(Object)(marks);
      this.dayMarks = (List<ReticleMark>)(Object)(List<ReticleMark>)(Object)(dayMarks);
      this.thermalMarks = (List<ReticleMark>)(Object)(List<ReticleMark>)(Object)(thermalMarks);
      this.readouts = readouts;
   }

   @NotNull
   public final String getId() {
      return this.id;
   }

   @NotNull
   public final String getTitle() {
      return this.title;
   }

   @NotNull
   public final ReticleScale getScale() {
      return this.scale;
   }

   public final double getStroke() {
      return this.stroke;
   }

   @NotNull
   public final ReticleColors getDay() {
      return this.day;
   }

   @NotNull
   public final ReticleColors getThermal() {
      return this.thermal;
   }

   @NotNull
   public final List<ReticleMark> getMarks() {
      return this.marks;
   }

   @NotNull
   public final List<ReticleMark> getDayMarks() {
      return this.dayMarks;
   }

   @NotNull
   public final List<ReticleMark> getThermalMarks() {
      return this.thermalMarks;
   }

   @NotNull
   public final List<ReticleReadout> getReadouts() {
      return this.readouts;
   }

   @NotNull
   public final ReticleColors colors(@NotNull ReticleChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel == ReticleChannel.DAY ? this.day : this.thermal;
   }

   @NotNull
   public final List<ReticleMark> marks(@NotNull ReticleChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return CollectionsKt.plus(this.marks, channel == ReticleChannel.DAY ? this.dayMarks : this.thermalMarks);
   }

   @NotNull
   public final String component1() {
      return this.id;
   }

   @NotNull
   public final String component2() {
      return this.title;
   }

   @NotNull
   public final ReticleScale component3() {
      return this.scale;
   }

   public final double component4() {
      return this.stroke;
   }

   @NotNull
   public final ReticleColors component5() {
      return this.day;
   }

   @NotNull
   public final ReticleColors component6() {
      return this.thermal;
   }

   @NotNull
   public final List<ReticleMark> component7() {
      return this.marks;
   }

   @NotNull
   public final List<ReticleMark> component8() {
      return this.dayMarks;
   }

   @NotNull
   public final List<ReticleMark> component9() {
      return this.thermalMarks;
   }

   @NotNull
   public final List<ReticleReadout> component10() {
      return this.readouts;
   }

   @NotNull
   public final VehicleReticleFamily copy(
      @NotNull String id,
      @NotNull String title,
      @NotNull ReticleScale scale,
      double stroke,
      @NotNull ReticleColors day,
      @NotNull ReticleColors thermal,
      @NotNull List<? extends ReticleMark> marks,
      @NotNull List<? extends ReticleMark> dayMarks,
      @NotNull List<? extends ReticleMark> thermalMarks,
      @NotNull List<ReticleReadout> readouts
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(title, "title");
      Intrinsics.checkNotNullParameter(scale, "scale");
      Intrinsics.checkNotNullParameter(day, "day");
      Intrinsics.checkNotNullParameter(thermal, "thermal");
      Intrinsics.checkNotNullParameter(marks, "marks");
      Intrinsics.checkNotNullParameter(dayMarks, "dayMarks");
      Intrinsics.checkNotNullParameter(thermalMarks, "thermalMarks");
      Intrinsics.checkNotNullParameter(readouts, "readouts");
      return new VehicleReticleFamily(id, title, scale, stroke, day, thermal, marks, dayMarks, thermalMarks, readouts);
   }

   // $VF: synthetic method
   public static VehicleReticleFamily copy$default(
      VehicleReticleFamily var0,
      String var1,
      String var2,
      ReticleScale var3,
      double var4,
      ReticleColors var6,
      ReticleColors var7,
      List var8,
      List var9,
      List var10,
      List var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var12 & 2) != 0) {
         var2 = var0.title;
      }

      if ((var12 & 4) != 0) {
         var3 = var0.scale;
      }

      if ((var12 & 8) != 0) {
         var4 = var0.stroke;
      }

      if ((var12 & 16) != 0) {
         var6 = var0.day;
      }

      if ((var12 & 32) != 0) {
         var7 = var0.thermal;
      }

      if ((var12 & 64) != 0) {
         var8 = var0.marks;
      }

      if ((var12 & 128) != 0) {
         var9 = var0.dayMarks;
      }

      if ((var12 & 256) != 0) {
         var10 = var0.thermalMarks;
      }

      if ((var12 & 512) != 0) {
         var11 = var0.readouts;
      }

      return var0.copy(var1, var2, var3, var4, var6, var7, var8, var9, var10, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleReticleFamily(id="
         + this.id
         + ", title="
         + this.title
         + ", scale="
         + this.scale
         + ", stroke="
         + this.stroke
         + ", day="
         + this.day
         + ", thermal="
         + this.thermal
         + ", marks="
         + this.marks
         + ", dayMarks="
         + this.dayMarks
         + ", thermalMarks="
         + this.thermalMarks
         + ", readouts="
         + this.readouts
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + this.title.hashCode();
      result = result * 31 + this.scale.hashCode();
      result = result * 31 + Double.hashCode(this.stroke);
      result = result * 31 + this.day.hashCode();
      result = result * 31 + this.thermal.hashCode();
      result = result * 31 + this.marks.hashCode();
      result = result * 31 + this.dayMarks.hashCode();
      result = result * 31 + this.thermalMarks.hashCode();
      return result * 31 + this.readouts.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleReticleFamily var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.title, var2.title)) {
         return false;
      } else if (!Intrinsics.areEqual(this.scale, var2.scale)) {
         return false;
      } else if (Double.compare(this.stroke, var2.stroke) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.day, var2.day)) {
         return false;
      } else if (!Intrinsics.areEqual(this.thermal, var2.thermal)) {
         return false;
      } else if (!Intrinsics.areEqual(this.marks, var2.marks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dayMarks, var2.dayMarks)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.thermalMarks, var2.thermalMarks) ? false : Intrinsics.areEqual(this.readouts, var2.readouts);
      }
   }
}
