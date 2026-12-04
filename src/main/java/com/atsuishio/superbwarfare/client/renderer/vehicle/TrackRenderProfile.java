package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.Map;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackRenderProfile {
   @NotNull
   private final TrackRenderMode mode;
   private final int linkCount;
   private final float phaseDistance;
   private final float travelScale;
   @NotNull
   private final TrackBoundsProfile evaluationLayout;
   @NotNull
   private final Map<RunningGearSide, TrackSideProfile> sides;
   @NotNull
   private final TrackPathProfile path;
   private final float linkHalfThickness;
   @NotNull
   private final TrackLinkFit linkFit;
   @NotNull
   private final TrackAutoProfile auto;
   @Nullable
   private final TrackSideProfile leftSide;
   @Nullable
   private final TrackSideProfile rightSide;
   @NotNull
   private final float[][] linkBases;

   @JvmOverloads
   public TrackRenderProfile(
      @NotNull TrackRenderMode mode,
      int linkCount,
      float phaseDistance,
      float travelScale,
      @NotNull TrackBoundsProfile evaluationLayout,
      @NotNull Map<RunningGearSide, TrackSideProfile> sides,
      @NotNull TrackPathProfile path,
      float linkHalfThickness,
      @NotNull TrackLinkFit linkFit,
      @NotNull TrackAutoProfile auto
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(evaluationLayout, "evaluationLayout");
      Intrinsics.checkNotNullParameter(sides, "sides");
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(linkFit, "linkFit");
      Intrinsics.checkNotNullParameter(auto, "auto");
      super();
      this.mode = mode;
      this.linkCount = linkCount;
      this.phaseDistance = phaseDistance;
      this.travelScale = travelScale;
      this.evaluationLayout = evaluationLayout;
      this.sides = sides;
      this.path = path;
      this.linkHalfThickness = linkHalfThickness;
      this.linkFit = linkFit;
      this.auto = auto;
      this.leftSide = this.sides.get(RunningGearSide.LEFT);
      this.rightSide = this.sides.get(RunningGearSide.RIGHT);
      this.linkBases = new float[3][];
   }

   // $VF: synthetic method
   public TrackRenderProfile(
      TrackRenderMode var1,
      int var2,
      float var3,
      float var4,
      TrackBoundsProfile var5,
      Map var6,
      TrackPathProfile var7,
      float var8,
      TrackLinkFit var9,
      TrackAutoProfile var10,
      int var11,
      DefaultConstructorMarker var12
   ) {
      if ((var11 & 128) != 0) {
         var8 = 0.0F;
      }

      if ((var11 & 256) != 0) {
         var9 = TrackLinkFit.CONTACT_INTERVAL;
      }

      if ((var11 & 512) != 0) {
         var10 = TrackAutoProfile.DEFAULT;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   @NotNull
   public final TrackRenderMode getMode() {
      return this.mode;
   }

   public final int getLinkCount() {
      return this.linkCount;
   }

   public final float getPhaseDistance() {
      return this.phaseDistance;
   }

   public final float getTravelScale() {
      return this.travelScale;
   }

   @NotNull
   public final TrackBoundsProfile getEvaluationLayout() {
      return this.evaluationLayout;
   }

   @NotNull
   public final Map<RunningGearSide, TrackSideProfile> getSides() {
      return this.sides;
   }

   @NotNull
   public final TrackPathProfile getPath() {
      return this.path;
   }

   public final float getLinkHalfThickness() {
      return this.linkHalfThickness;
   }

   @NotNull
   public final TrackLinkFit getLinkFit() {
      return this.linkFit;
   }

   @NotNull
   public final TrackAutoProfile getAuto() {
      return this.auto;
   }

   @NotNull
   public final float[][] getLinkBases$superbwarfare() {
      return this.linkBases;
   }

   @NotNull
   public final TrackSideProfile side(@NotNull RunningGearSide side) {
      Intrinsics.checkNotNullParameter(side, "side");
      TrackSideProfile var10000 = side == RunningGearSide.LEFT ? this.leftSide : this.rightSide;
      if ((side == RunningGearSide.LEFT ? this.leftSide : this.rightSide) == null) {
         String var2 = "Required value was null.";
         throw new IllegalArgumentException(var2.toString());
      } else {
         return var10000;
      }
   }

   @NotNull
   public final TrackPathProfile path(@NotNull RunningGearSide side) {
      Intrinsics.checkNotNullParameter(side, "side");
      TrackPathProfile var10000 = this.side(side).getPath();
      if (var10000 == null) {
         var10000 = this.path;
      }

      return var10000;
   }

   @NotNull
   public final TrackRenderMode component1() {
      return this.mode;
   }

   public final int component2() {
      return this.linkCount;
   }

   public final float component3() {
      return this.phaseDistance;
   }

   public final float component4() {
      return this.travelScale;
   }

   @NotNull
   public final TrackBoundsProfile component5() {
      return this.evaluationLayout;
   }

   @NotNull
   public final Map<RunningGearSide, TrackSideProfile> component6() {
      return this.sides;
   }

   @NotNull
   public final TrackPathProfile component7() {
      return this.path;
   }

   public final float component8() {
      return this.linkHalfThickness;
   }

   @NotNull
   public final TrackLinkFit component9() {
      return this.linkFit;
   }

   @NotNull
   public final TrackAutoProfile component10() {
      return this.auto;
   }

   @NotNull
   public final TrackRenderProfile copy(
      @NotNull TrackRenderMode mode,
      int linkCount,
      float phaseDistance,
      float travelScale,
      @NotNull TrackBoundsProfile evaluationLayout,
      @NotNull Map<RunningGearSide, TrackSideProfile> sides,
      @NotNull TrackPathProfile path,
      float linkHalfThickness,
      @NotNull TrackLinkFit linkFit,
      @NotNull TrackAutoProfile auto
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(evaluationLayout, "evaluationLayout");
      Intrinsics.checkNotNullParameter(sides, "sides");
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(linkFit, "linkFit");
      Intrinsics.checkNotNullParameter(auto, "auto");
      return new TrackRenderProfile(mode, linkCount, phaseDistance, travelScale, evaluationLayout, sides, path, linkHalfThickness, linkFit, auto);
   }

   // $VF: synthetic method
   public static TrackRenderProfile copy$default(
      TrackRenderProfile var0,
      TrackRenderMode var1,
      int var2,
      float var3,
      float var4,
      TrackBoundsProfile var5,
      Map var6,
      TrackPathProfile var7,
      float var8,
      TrackLinkFit var9,
      TrackAutoProfile var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 1) != 0) {
         var1 = var0.mode;
      }

      if ((var11 & 2) != 0) {
         var2 = var0.linkCount;
      }

      if ((var11 & 4) != 0) {
         var3 = var0.phaseDistance;
      }

      if ((var11 & 8) != 0) {
         var4 = var0.travelScale;
      }

      if ((var11 & 16) != 0) {
         var5 = var0.evaluationLayout;
      }

      if ((var11 & 32) != 0) {
         var6 = var0.sides;
      }

      if ((var11 & 64) != 0) {
         var7 = var0.path;
      }

      if ((var11 & 128) != 0) {
         var8 = var0.linkHalfThickness;
      }

      if ((var11 & 256) != 0) {
         var9 = var0.linkFit;
      }

      if ((var11 & 512) != 0) {
         var10 = var0.auto;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackRenderProfile(mode="
         + this.mode
         + ", linkCount="
         + this.linkCount
         + ", phaseDistance="
         + this.phaseDistance
         + ", travelScale="
         + this.travelScale
         + ", evaluationLayout="
         + this.evaluationLayout
         + ", sides="
         + this.sides
         + ", path="
         + this.path
         + ", linkHalfThickness="
         + this.linkHalfThickness
         + ", linkFit="
         + this.linkFit
         + ", auto="
         + this.auto
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.mode.hashCode();
      result = result * 31 + Integer.hashCode(this.linkCount);
      result = result * 31 + Float.hashCode(this.phaseDistance);
      result = result * 31 + Float.hashCode(this.travelScale);
      result = result * 31 + this.evaluationLayout.hashCode();
      result = result * 31 + this.sides.hashCode();
      result = result * 31 + this.path.hashCode();
      result = result * 31 + Float.hashCode(this.linkHalfThickness);
      result = result * 31 + this.linkFit.hashCode();
      return result * 31 + this.auto.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackRenderProfile var2)) {
         return false;
      } else if (this.mode != var2.mode) {
         return false;
      } else if (this.linkCount != var2.linkCount) {
         return false;
      } else if (Float.compare(this.phaseDistance, var2.phaseDistance) != 0) {
         return false;
      } else if (Float.compare(this.travelScale, var2.travelScale) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.evaluationLayout, var2.evaluationLayout)) {
         return false;
      } else if (!Intrinsics.areEqual(this.sides, var2.sides)) {
         return false;
      } else if (!Intrinsics.areEqual(this.path, var2.path)) {
         return false;
      } else if (Float.compare(this.linkHalfThickness, var2.linkHalfThickness) != 0) {
         return false;
      } else {
         return this.linkFit != var2.linkFit ? false : Intrinsics.areEqual(this.auto, var2.auto);
      }
   }

   @JvmOverloads
   public TrackRenderProfile(
      @NotNull TrackRenderMode mode,
      int linkCount,
      float phaseDistance,
      float travelScale,
      @NotNull TrackBoundsProfile evaluationLayout,
      @NotNull Map<RunningGearSide, TrackSideProfile> sides,
      @NotNull TrackPathProfile path,
      float linkHalfThickness,
      @NotNull TrackLinkFit linkFit
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(evaluationLayout, "evaluationLayout");
      Intrinsics.checkNotNullParameter(sides, "sides");
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(linkFit, "linkFit");
      this(mode, linkCount, phaseDistance, travelScale, evaluationLayout, sides, path, linkHalfThickness, linkFit, null, 512, null);
   }

   @JvmOverloads
   public TrackRenderProfile(
      @NotNull TrackRenderMode mode,
      int linkCount,
      float phaseDistance,
      float travelScale,
      @NotNull TrackBoundsProfile evaluationLayout,
      @NotNull Map<RunningGearSide, TrackSideProfile> sides,
      @NotNull TrackPathProfile path,
      float linkHalfThickness
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(evaluationLayout, "evaluationLayout");
      Intrinsics.checkNotNullParameter(sides, "sides");
      Intrinsics.checkNotNullParameter(path, "path");
      this(mode, linkCount, phaseDistance, travelScale, evaluationLayout, sides, path, linkHalfThickness, null, null, 768, null);
   }

   @JvmOverloads
   public TrackRenderProfile(
      @NotNull TrackRenderMode mode,
      int linkCount,
      float phaseDistance,
      float travelScale,
      @NotNull TrackBoundsProfile evaluationLayout,
      @NotNull Map<RunningGearSide, TrackSideProfile> sides,
      @NotNull TrackPathProfile path
   ) {
      Intrinsics.checkNotNullParameter(mode, "mode");
      Intrinsics.checkNotNullParameter(evaluationLayout, "evaluationLayout");
      Intrinsics.checkNotNullParameter(sides, "sides");
      Intrinsics.checkNotNullParameter(path, "path");
      this(mode, linkCount, phaseDistance, travelScale, evaluationLayout, sides, path, 0.0F, null, null, 896, null);
   }
}
