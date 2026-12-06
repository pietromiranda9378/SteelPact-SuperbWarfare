package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface SmoothedBallisticProjectile {
   boolean smoothsBallisticFlight();

   @NotNull
   Vec3 ballisticStep(@NotNull Vec3 var1);

   @NotNull
   default Vec3 ballisticStepAt(int var1, @NotNull Vec3 var2) { return DefaultImpls.ballisticStepAt(this, var1, var2); }

   default double contactPassVelocityFactor(@NotNull Entity var1, @NotNull Vec3 var2, @NotNull Vec3 var3, @NotNull Vec3 var4) { return DefaultImpls.contactPassVelocityFactor(this, var1, var2, var3, var4); }

   default boolean bodiesPassOnStep(int var1) { return DefaultImpls.bodiesPassOnStep(this, var1); }

   default int passedBodyExcludedOn(int var1) { return DefaultImpls.passedBodyExcludedOn(this, var1); }

   @NotNull
   default Vec3 ballisticStepThrough(@NotNull Vec3 var1, @NotNull Vec3 var2, @NotNull Vec3 var3, int var4, boolean var5) { return DefaultImpls.ballisticStepThrough(this, var1, var2, var3, var4, var5); }

   default boolean touchesWaterAt(@NotNull Vec3 var1) { return DefaultImpls.touchesWaterAt(this, var1); }

   void acceptBallisticState(int var1, @NotNull Vec3 var2, @NotNull Vec3 var3);

   default double clientPresentedSteps() { return DefaultImpls.clientPresentedSteps(this); }

   default double clientPresentedSteps(float var1) { return DefaultImpls.clientPresentedSteps(this, var1); }

   @Nullable
   default Vec3 clientImpactPoint() { return DefaultImpls.clientImpactPoint(this); }

   default boolean clientImpactConfirmed() { return DefaultImpls.clientImpactConfirmed(this); }

   default void acceptImpactPoint(@NotNull Vec3 var1) { DefaultImpls.acceptImpactPoint(this, var1); }

   default void acceptImpactPoint(@NotNull Vec3 var1, int var2) { DefaultImpls.acceptImpactPoint(this, var1, var2); }

   default boolean clientImpactPending() { return DefaultImpls.clientImpactPending(this); }

   default int clientImpactPendingStep() { return DefaultImpls.clientImpactPendingStep(this); }

   default double clientImpactPendingAt() { return DefaultImpls.clientImpactPendingAt(this); }

   default double clientImpactAt() { return DefaultImpls.clientImpactAt(this); }

   default void clientRebaseFlight(int var1, @NotNull Vec3 var2, @NotNull Vec3 var3) { DefaultImpls.clientRebaseFlight(this, var1, var2, var3); }

   default void clientFarFlightPaused(boolean var1) { DefaultImpls.clientFarFlightPaused(this, var1); }

   default boolean clientFarFlightPaused() { return DefaultImpls.clientFarFlightPaused(this); }

   @Nullable
   default ContactEase.Stop clientContactStop() { return DefaultImpls.clientContactStop(this); }

   @Nullable
   default Integer clientServerStep() { return DefaultImpls.clientServerStep(this); }

   default void acceptPredictedContact(int var1, @NotNull Vec3 var2) { DefaultImpls.acceptPredictedContact(this, var1, var2); }

   default void withdrawPredictedContact(int var1) { DefaultImpls.withdrawPredictedContact(this, var1); }

   default boolean clientStallHeld() { return DefaultImpls.clientStallHeld(this); }

   @Nullable
   default Integer clientShooterId() { return DefaultImpls.clientShooterId(this); }

   @Nullable
   default Integer clientShooterRootVehicleId() { return DefaultImpls.clientShooterRootVehicleId(this); }

      public static final class DefaultImpls {
      @NotNull
      public static Vec3 ballisticStepAt(@NotNull SmoothedBallisticProjectile $this, int tick, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return $this.ballisticStep(velocity);
      }

      public static double contactPassVelocityFactor(
         @NotNull SmoothedBallisticProjectile $this, @NotNull Entity body, @NotNull Vec3 point, @NotNull Vec3 stepStart, @NotNull Vec3 velocity
      ) {
         Intrinsics.checkNotNullParameter(body, "body");
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(stepStart, "stepStart");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return 1.0;
      }

      public static boolean bodiesPassOnStep(@NotNull SmoothedBallisticProjectile $this, int step) {
         return false;
      }

      public static int passedBodyExcludedOn(@NotNull SmoothedBallisticProjectile $this, int step) {
         return -1;
      }

      @NotNull
      public static Vec3 ballisticStepThrough(
         @NotNull SmoothedBallisticProjectile $this, @NotNull Vec3 from, @NotNull Vec3 to, @NotNull Vec3 velocity, int tick, boolean startsInWater
      ) {
         Intrinsics.checkNotNullParameter(from, "from");
         Intrinsics.checkNotNullParameter(to, "to");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return $this.ballisticStepAt(tick, velocity);
      }

      public static boolean touchesWaterAt(@NotNull SmoothedBallisticProjectile $this, @NotNull Vec3 position) {
         Intrinsics.checkNotNullParameter(position, "position");
         return false;
      }

      public static double clientPresentedSteps(@NotNull SmoothedBallisticProjectile $this) {
         return Double.NaN;
      }

      public static double clientPresentedSteps(@NotNull SmoothedBallisticProjectile $this, float partialTick) {
         return Double.NaN;
      }

      @Nullable
      public static Vec3 clientImpactPoint(@NotNull SmoothedBallisticProjectile $this) {
         return null;
      }

      public static boolean clientImpactConfirmed(@NotNull SmoothedBallisticProjectile $this) {
         return false;
      }

      public static void acceptImpactPoint(@NotNull SmoothedBallisticProjectile $this, @NotNull Vec3 point) {
         Intrinsics.checkNotNullParameter(point, "point");
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present server impact points");
      }

      public static void acceptImpactPoint(@NotNull SmoothedBallisticProjectile $this, @NotNull Vec3 point, int step) {
         Intrinsics.checkNotNullParameter(point, "point");
         $this.acceptImpactPoint(point);
      }

      public static boolean clientImpactPending(@NotNull SmoothedBallisticProjectile $this) {
         return false;
      }

      public static int clientImpactPendingStep(@NotNull SmoothedBallisticProjectile $this) {
         return Integer.MIN_VALUE;
      }

      public static double clientImpactPendingAt(@NotNull SmoothedBallisticProjectile $this) {
         return Double.NaN;
      }

      public static double clientImpactAt(@NotNull SmoothedBallisticProjectile $this) {
         return Double.NaN;
      }

      public static void clientRebaseFlight(@NotNull SmoothedBallisticProjectile $this, int step, @NotNull Vec3 position, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present client-flown rounds");
      }

      public static void clientFarFlightPaused(@NotNull SmoothedBallisticProjectile $this, boolean paused) {
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present client-flown rounds");
      }

      public static boolean clientFarFlightPaused(@NotNull SmoothedBallisticProjectile $this) {
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present client-flown rounds");
      }

      @Nullable
      public static ContactEase.Stop clientContactStop(@NotNull SmoothedBallisticProjectile $this) {
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present client-flown rounds");
      }

      @Nullable
      public static Integer clientServerStep(@NotNull SmoothedBallisticProjectile $this) {
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present client-flown rounds");
      }

      public static void acceptPredictedContact(@NotNull SmoothedBallisticProjectile $this, int step, @NotNull Vec3 point) {
         Intrinsics.checkNotNullParameter(point, "point");
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present predicted contacts");
      }

      public static void withdrawPredictedContact(@NotNull SmoothedBallisticProjectile $this, int step) {
         throw new UnsupportedOperationException($this.getClass().getName() + " does not present predicted contacts");
      }

      public static boolean clientStallHeld(@NotNull SmoothedBallisticProjectile $this) {
         return false;
      }

      @Nullable
      public static Integer clientShooterId(@NotNull SmoothedBallisticProjectile $this) {
         return null;
      }

      @Nullable
      public static Integer clientShooterRootVehicleId(@NotNull SmoothedBallisticProjectile $this) {
         return null;
      }
   }
}
