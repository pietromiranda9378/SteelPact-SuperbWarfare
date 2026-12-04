package com.atsuishio.superbwarfare.client.renderer.vehicle;

import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackSideProfile {
   @NotNull
   private final RunningGearSide side;
   private final int direction;
   @NotNull
   private final String trackBone;
   @NotNull
   private final String brokenBone;
   @NotNull
   private final String fallbackBone;
   @NotNull
   private final String linkMovePrefix;
   @NotNull
   private final String linkRotationPrefix;
   @NotNull
   private final String legacyFramePrefix;
   @Nullable
   private final TrackPathProfile path;

   public TrackSideProfile(
      @NotNull RunningGearSide side,
      int direction,
      @NotNull String trackBone,
      @NotNull String brokenBone,
      @NotNull String fallbackBone,
      @NotNull String linkMovePrefix,
      @NotNull String linkRotationPrefix,
      @NotNull String legacyFramePrefix,
      @Nullable TrackPathProfile path
   ) {
      Intrinsics.checkNotNullParameter(side, "side");
      Intrinsics.checkNotNullParameter(trackBone, "trackBone");
      Intrinsics.checkNotNullParameter(brokenBone, "brokenBone");
      Intrinsics.checkNotNullParameter(fallbackBone, "fallbackBone");
      Intrinsics.checkNotNullParameter(linkMovePrefix, "linkMovePrefix");
      Intrinsics.checkNotNullParameter(linkRotationPrefix, "linkRotationPrefix");
      Intrinsics.checkNotNullParameter(legacyFramePrefix, "legacyFramePrefix");
      super();
      this.side = side;
      this.direction = direction;
      this.trackBone = trackBone;
      this.brokenBone = brokenBone;
      this.fallbackBone = fallbackBone;
      this.linkMovePrefix = linkMovePrefix;
      this.linkRotationPrefix = linkRotationPrefix;
      this.legacyFramePrefix = legacyFramePrefix;
      this.path = path;
   }

   @NotNull
   public final RunningGearSide getSide() {
      return this.side;
   }

   public final int getDirection() {
      return this.direction;
   }

   @NotNull
   public final String getTrackBone() {
      return this.trackBone;
   }

   @NotNull
   public final String getBrokenBone() {
      return this.brokenBone;
   }

   @NotNull
   public final String getFallbackBone() {
      return this.fallbackBone;
   }

   @NotNull
   public final String getLinkMovePrefix() {
      return this.linkMovePrefix;
   }

   @NotNull
   public final String getLinkRotationPrefix() {
      return this.linkRotationPrefix;
   }

   @NotNull
   public final String getLegacyFramePrefix() {
      return this.legacyFramePrefix;
   }

   @Nullable
   public final TrackPathProfile getPath() {
      return this.path;
   }

   @NotNull
   public final RunningGearSide component1() {
      return this.side;
   }

   public final int component2() {
      return this.direction;
   }

   @NotNull
   public final String component3() {
      return this.trackBone;
   }

   @NotNull
   public final String component4() {
      return this.brokenBone;
   }

   @NotNull
   public final String component5() {
      return this.fallbackBone;
   }

   @NotNull
   public final String component6() {
      return this.linkMovePrefix;
   }

   @NotNull
   public final String component7() {
      return this.linkRotationPrefix;
   }

   @NotNull
   public final String component8() {
      return this.legacyFramePrefix;
   }

   @Nullable
   public final TrackPathProfile component9() {
      return this.path;
   }

   @NotNull
   public final TrackSideProfile copy(
      @NotNull RunningGearSide side,
      int direction,
      @NotNull String trackBone,
      @NotNull String brokenBone,
      @NotNull String fallbackBone,
      @NotNull String linkMovePrefix,
      @NotNull String linkRotationPrefix,
      @NotNull String legacyFramePrefix,
      @Nullable TrackPathProfile path
   ) {
      Intrinsics.checkNotNullParameter(side, "side");
      Intrinsics.checkNotNullParameter(trackBone, "trackBone");
      Intrinsics.checkNotNullParameter(brokenBone, "brokenBone");
      Intrinsics.checkNotNullParameter(fallbackBone, "fallbackBone");
      Intrinsics.checkNotNullParameter(linkMovePrefix, "linkMovePrefix");
      Intrinsics.checkNotNullParameter(linkRotationPrefix, "linkRotationPrefix");
      Intrinsics.checkNotNullParameter(legacyFramePrefix, "legacyFramePrefix");
      return new TrackSideProfile(side, direction, trackBone, brokenBone, fallbackBone, linkMovePrefix, linkRotationPrefix, legacyFramePrefix, path);
   }

   // $VF: synthetic method
   public static TrackSideProfile copy$default(
      TrackSideProfile var0,
      RunningGearSide var1,
      int var2,
      String var3,
      String var4,
      String var5,
      String var6,
      String var7,
      String var8,
      TrackPathProfile var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 1) != 0) {
         var1 = var0.side;
      }

      if ((var10 & 2) != 0) {
         var2 = var0.direction;
      }

      if ((var10 & 4) != 0) {
         var3 = var0.trackBone;
      }

      if ((var10 & 8) != 0) {
         var4 = var0.brokenBone;
      }

      if ((var10 & 16) != 0) {
         var5 = var0.fallbackBone;
      }

      if ((var10 & 32) != 0) {
         var6 = var0.linkMovePrefix;
      }

      if ((var10 & 64) != 0) {
         var7 = var0.linkRotationPrefix;
      }

      if ((var10 & 128) != 0) {
         var8 = var0.legacyFramePrefix;
      }

      if ((var10 & 256) != 0) {
         var9 = var0.path;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackSideProfile(side="
         + this.side
         + ", direction="
         + this.direction
         + ", trackBone="
         + this.trackBone
         + ", brokenBone="
         + this.brokenBone
         + ", fallbackBone="
         + this.fallbackBone
         + ", linkMovePrefix="
         + this.linkMovePrefix
         + ", linkRotationPrefix="
         + this.linkRotationPrefix
         + ", legacyFramePrefix="
         + this.legacyFramePrefix
         + ", path="
         + this.path
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.side.hashCode();
      result = result * 31 + Integer.hashCode(this.direction);
      result = result * 31 + this.trackBone.hashCode();
      result = result * 31 + this.brokenBone.hashCode();
      result = result * 31 + this.fallbackBone.hashCode();
      result = result * 31 + this.linkMovePrefix.hashCode();
      result = result * 31 + this.linkRotationPrefix.hashCode();
      result = result * 31 + this.legacyFramePrefix.hashCode();
      return result * 31 + (this.path == null ? 0 : this.path.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackSideProfile var2)) {
         return false;
      } else if (this.side != var2.side) {
         return false;
      } else if (this.direction != var2.direction) {
         return false;
      } else if (!Intrinsics.areEqual(this.trackBone, var2.trackBone)) {
         return false;
      } else if (!Intrinsics.areEqual(this.brokenBone, var2.brokenBone)) {
         return false;
      } else if (!Intrinsics.areEqual(this.fallbackBone, var2.fallbackBone)) {
         return false;
      } else if (!Intrinsics.areEqual(this.linkMovePrefix, var2.linkMovePrefix)) {
         return false;
      } else if (!Intrinsics.areEqual(this.linkRotationPrefix, var2.linkRotationPrefix)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.legacyFramePrefix, var2.legacyFramePrefix) ? false : Intrinsics.areEqual(this.path, var2.path);
      }
   }
}
