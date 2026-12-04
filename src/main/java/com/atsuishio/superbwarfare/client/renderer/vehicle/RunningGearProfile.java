package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RunningGearProfile {
   @NotNull
   private final List<String> leftWheelBones;
   @NotNull
   private final List<String> rightWheelBones;
   @Nullable
   private final TrackRenderProfile trackRender;
   @NotNull
   private final List<WheelSteeringProfile> wheelSteering;

   @JvmOverloads
   public RunningGearProfile(
      @NotNull List<String> leftWheelBones,
      @NotNull List<String> rightWheelBones,
      @Nullable TrackRenderProfile trackRender,
      @NotNull List<WheelSteeringProfile> wheelSteering
   ) {
      super();
      Intrinsics.checkNotNullParameter(leftWheelBones, "leftWheelBones");
      Intrinsics.checkNotNullParameter(rightWheelBones, "rightWheelBones");
      Intrinsics.checkNotNullParameter(wheelSteering, "wheelSteering");
      this.leftWheelBones = leftWheelBones;
      this.rightWheelBones = rightWheelBones;
      this.trackRender = trackRender;
      this.wheelSteering = wheelSteering;
   }

   // $VF: synthetic method
   public RunningGearProfile(List var1, List var2, TrackRenderProfile var3, List var4, int var5, DefaultConstructorMarker var6) {
      if ((var5 & 8) != 0) {
         var4 = CollectionsKt.emptyList();
      }

      this(var1, var2, var3, var4);
   }

   @NotNull
   public final List<String> getLeftWheelBones() {
      return this.leftWheelBones;
   }

   @NotNull
   public final List<String> getRightWheelBones() {
      return this.rightWheelBones;
   }

   @Nullable
   public final TrackRenderProfile getTrackRender() {
      return this.trackRender;
   }

   @NotNull
   public final List<WheelSteeringProfile> getWheelSteering() {
      return this.wheelSteering;
   }

   @NotNull
   public final List<String> component1() {
      return this.leftWheelBones;
   }

   @NotNull
   public final List<String> component2() {
      return this.rightWheelBones;
   }

   @Nullable
   public final TrackRenderProfile component3() {
      return this.trackRender;
   }

   @NotNull
   public final List<WheelSteeringProfile> component4() {
      return this.wheelSteering;
   }

   @NotNull
   public final RunningGearProfile copy(
      @NotNull List<String> leftWheelBones,
      @NotNull List<String> rightWheelBones,
      @Nullable TrackRenderProfile trackRender,
      @NotNull List<WheelSteeringProfile> wheelSteering
   ) {
      Intrinsics.checkNotNullParameter(leftWheelBones, "leftWheelBones");
      Intrinsics.checkNotNullParameter(rightWheelBones, "rightWheelBones");
      Intrinsics.checkNotNullParameter(wheelSteering, "wheelSteering");
      return new RunningGearProfile(leftWheelBones, rightWheelBones, trackRender, wheelSteering);
   }

   // $VF: synthetic method
   public static RunningGearProfile copy$default(RunningGearProfile var0, List var1, List var2, TrackRenderProfile var3, List var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.leftWheelBones;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.rightWheelBones;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.trackRender;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.wheelSteering;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "RunningGearProfile(leftWheelBones="
         + this.leftWheelBones
         + ", rightWheelBones="
         + this.rightWheelBones
         + ", trackRender="
         + this.trackRender
         + ", wheelSteering="
         + this.wheelSteering
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.leftWheelBones.hashCode();
      result = result * 31 + this.rightWheelBones.hashCode();
      result = result * 31 + (this.trackRender == null ? 0 : this.trackRender.hashCode());
      return result * 31 + this.wheelSteering.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RunningGearProfile var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.leftWheelBones, var2.leftWheelBones)) {
         return false;
      } else if (!Intrinsics.areEqual(this.rightWheelBones, var2.rightWheelBones)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.trackRender, var2.trackRender) ? false : Intrinsics.areEqual(this.wheelSteering, var2.wheelSteering);
      }
   }

   @JvmOverloads
   public RunningGearProfile(@NotNull List<String> leftWheelBones, @NotNull List<String> rightWheelBones, @Nullable TrackRenderProfile trackRender) {
      this(leftWheelBones, rightWheelBones, trackRender, null, 8, null);
      Intrinsics.checkNotNullParameter(leftWheelBones, "leftWheelBones");
      Intrinsics.checkNotNullParameter(rightWheelBones, "rightWheelBones");
   }
}
