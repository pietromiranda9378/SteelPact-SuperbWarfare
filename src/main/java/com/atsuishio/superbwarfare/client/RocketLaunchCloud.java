package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RocketLaunchCloud {
   @NotNull
   public static final RocketLaunchCloud INSTANCE = new RocketLaunchCloud();

   private RocketLaunchCloud() {
   }

   @NotNull
   public final List<RocketLaunchCloud.Particle> particles(
      @NotNull FlightRoundClientSample due, @NotNull FlightRoundClientSample previousStep, @NotNull Function0<Double> gaussian
   ) {
      Intrinsics.checkNotNullParameter(due, "due");
      Intrinsics.checkNotNullParameter(previousStep, "previousStep");
      Intrinsics.checkNotNullParameter(gaussian, "gaussian");
      if (due.getStatus() == FlightRoundSampleStatus.ACTIVE
         && previousStep.getStatus() == FlightRoundSampleStatus.ACTIVE
         && due.getSimulationAge() == 3.0
         && previousStep.getSimulationAge() == 2.0) {
         byte var4 = 25;
         ArrayList var5 = new ArrayList(var4);

         for (int var6 = 0; var6 < var4; var6++) {
            int $i$a$_List_RocketLaunchCloud$particles$1 = 0;
            boolean var10002 = var6 >= 15;
            Vec3 var10003 = previousStep.getPosition()
               .add(
                  ((Number)gaussian.invoke()).doubleValue() * 0.8,
                  ((Number)gaussian.invoke()).doubleValue() * 0.8,
                  ((Number)gaussian.invoke()).doubleValue() * 0.8
               );
            Intrinsics.checkNotNullExpressionValue(var10003, "add(...)");
            var5.add(
               new RocketLaunchCloud.Particle(
                  var10002,
                  var10003,
                  new Vec3(
                     ((Number)gaussian.invoke()).doubleValue() * 0.01,
                     ((Number)gaussian.invoke()).doubleValue() * 0.01,
                     ((Number)gaussian.invoke()).doubleValue() * 0.01
                  )
               )
            );
         }

         return var5;
      } else {
         return CollectionsKt.emptyList();
      }
   }

      public static final class Particle {
      private final boolean campfire;
      @NotNull
      private final Vec3 position;
      @NotNull
      private final Vec3 velocity;

      public Particle(boolean campfire, @NotNull Vec3 position, @NotNull Vec3 velocity) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         this.campfire = campfire;
         this.position = position;
         this.velocity = velocity;
      }

      public final boolean getCampfire() {
         return this.campfire;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final boolean component1() {
         return this.campfire;
      }

      @NotNull
      public final Vec3 component2() {
         return this.position;
      }

      @NotNull
      public final Vec3 component3() {
         return this.velocity;
      }

      @NotNull
      public final RocketLaunchCloud.Particle copy(boolean campfire, @NotNull Vec3 position, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return new RocketLaunchCloud.Particle(campfire, position, velocity);
      }

      // $VF: synthetic method
      public static RocketLaunchCloud.Particle copy$default(RocketLaunchCloud.Particle var0, boolean var1, Vec3 var2, Vec3 var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.campfire;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.position;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.velocity;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Particle(campfire=" + this.campfire + ", position=" + this.position + ", velocity=" + this.velocity + ")";
      }

      @Override
      public int hashCode() {
         int result = Boolean.hashCode(this.campfire);
         result = result * 31 + this.position.hashCode();
         return result * 31 + this.velocity.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RocketLaunchCloud.Particle var2)) {
            return false;
         } else if (this.campfire != var2.campfire) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.position, var2.position) ? false : Intrinsics.areEqual(this.velocity, var2.velocity);
         }
      }
   }
}
