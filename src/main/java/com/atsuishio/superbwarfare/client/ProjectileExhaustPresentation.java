package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileExhaustPresentation {
   @NotNull
   public static final ProjectileExhaustPresentation INSTANCE = new ProjectileExhaustPresentation();

   private ProjectileExhaustPresentation() {
   }

   @JvmStatic
   @Nullable
   public static final ProjectileExhaustPresentation.Segment segment(
      @NotNull FlightRoundClientSample previous, @NotNull FlightRoundClientSample current, double centerHeight, @NotNull Vec3 localOffset
   ) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      Intrinsics.checkNotNullParameter(current, "current");
      Intrinsics.checkNotNullParameter(localOffset, "localOffset");
      return previous.getStatus() == FlightRoundSampleStatus.ACTIVE
            && current.getStatus() == FlightRoundSampleStatus.ACTIVE
            && !(previous.getSimulationAge() > current.getSimulationAge())
            && !Double.isInfinite(centerHeight)
            && !Double.isNaN(centerHeight)
         ? new ProjectileExhaustPresentation.Segment(
            anchor(previous, centerHeight, localOffset),
            anchor(current, centerHeight, localOffset),
            current.getVelocity(),
            previous.getSimulationAge(),
            current.getSimulationAge()
         )
         : null;
   }

   @JvmStatic
   @NotNull
   public static final Vec3 anchor(@NotNull FlightRoundClientSample sample, double centerHeight, @NotNull Vec3 localOffset) {
      Intrinsics.checkNotNullParameter(sample, "sample");
      Intrinsics.checkNotNullParameter(localOffset, "localOffset");
      Vec3 forward = sample.getVelocity().normalize();
      Vec3 reference = Math.abs(forward.y) < 0.95 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
      Vec3 right = reference.cross(forward).normalize();
      Vec3 up = forward.cross(right).normalize();
      Vec3 var10000 = sample.getPosition()
         .add(0.0, centerHeight, 0.0)
         .add(right.scale(localOffset.x))
         .add(up.scale(localOffset.y))
         .add(forward.scale(localOffset.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

      public static final class Segment {
      @NotNull
      private final Vec3 start;
      @NotNull
      private final Vec3 end;
      @NotNull
      private final Vec3 velocity;
      private final double previousAge;
      private final double age;

      public Segment(@NotNull Vec3 start, @NotNull Vec3 end, @NotNull Vec3 velocity, double previousAge, double age) {
         super();
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         this.start = start;
         this.end = end;
         this.velocity = velocity;
         this.previousAge = previousAge;
         this.age = age;
      }

      @NotNull
      public final Vec3 getStart() {
         return this.start;
      }

      @NotNull
      public final Vec3 getEnd() {
         return this.end;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final double getPreviousAge() {
         return this.previousAge;
      }

      public final double getAge() {
         return this.age;
      }

      public final double ageAt(double fraction) {
         return this.previousAge + (this.age - this.previousAge) * RangesKt.coerceIn(fraction, 0.0, 1.0);
      }

      @NotNull
      public final Vec3 component1() {
         return this.start;
      }

      @NotNull
      public final Vec3 component2() {
         return this.end;
      }

      @NotNull
      public final Vec3 component3() {
         return this.velocity;
      }

      public final double component4() {
         return this.previousAge;
      }

      public final double component5() {
         return this.age;
      }

      @NotNull
      public final ProjectileExhaustPresentation.Segment copy(@NotNull Vec3 start, @NotNull Vec3 end, @NotNull Vec3 velocity, double previousAge, double age) {
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return new ProjectileExhaustPresentation.Segment(start, end, velocity, previousAge, age);
      }

      // $VF: synthetic method
      public static ProjectileExhaustPresentation.Segment copy$default(
         ProjectileExhaustPresentation.Segment var0, Vec3 var1, Vec3 var2, Vec3 var3, double var4, double var6, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.start;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.end;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.velocity;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.previousAge;
         }

         if ((var8 & 16) != 0) {
            var6 = var0.age;
         }

         return var0.copy(var1, var2, var3, var4, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Segment(start="
            + this.start
            + ", end="
            + this.end
            + ", velocity="
            + this.velocity
            + ", previousAge="
            + this.previousAge
            + ", age="
            + this.age
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.start.hashCode();
         result = result * 31 + this.end.hashCode();
         result = result * 31 + this.velocity.hashCode();
         result = result * 31 + Double.hashCode(this.previousAge);
         return result * 31 + Double.hashCode(this.age);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ProjectileExhaustPresentation.Segment var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.start, var2.start)) {
            return false;
         } else if (!Intrinsics.areEqual(this.end, var2.end)) {
            return false;
         } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
            return false;
         } else {
            return Double.compare(this.previousAge, var2.previousAge) != 0 ? false : Double.compare(this.age, var2.age) == 0;
         }
      }
   }
}
