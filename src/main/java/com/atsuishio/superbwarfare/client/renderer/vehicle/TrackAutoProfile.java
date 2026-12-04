package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackAutoProfile {
   @NotNull
   public static final TrackAutoProfile.Companion Companion = new TrackAutoProfile.Companion(null);
   private final boolean enabled;
   private final float offsetX;
   private final float offsetY;
   @NotNull
   private final Map<String, Float> radii;
   @NotNull
   private final List<String> leftOrder;
   @NotNull
   private final List<String> rightOrder;
   private final float farLinksBlocks;
   @JvmField
   @NotNull
   public static final TrackAutoProfile DEFAULT = new TrackAutoProfile(false, 0.0F, 0.0F, null, null, null, 0.0F, 127, null);

   @JvmOverloads
   public TrackAutoProfile(
      boolean enabled,
      float offsetX,
      float offsetY,
      @NotNull Map<String, Float> radii,
      @NotNull List<String> leftOrder,
      @NotNull List<String> rightOrder,
      float farLinksBlocks
   ) {
      Intrinsics.checkNotNullParameter(radii, "radii");
      Intrinsics.checkNotNullParameter(leftOrder, "leftOrder");
      Intrinsics.checkNotNullParameter(rightOrder, "rightOrder");
      super();
      this.enabled = enabled;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.radii = radii;
      this.leftOrder = leftOrder;
      this.rightOrder = rightOrder;
      this.farLinksBlocks = farLinksBlocks;
   }

   // $VF: synthetic method
   public TrackAutoProfile(boolean var1, float var2, float var3, Map var4, List var5, List var6, float var7, int var8, DefaultConstructorMarker var9) {
      if ((var8 & 1) != 0) {
         var1 = true;
      }

      if ((var8 & 2) != 0) {
         var2 = 0.0F;
      }

      if ((var8 & 4) != 0) {
         var3 = 0.0F;
      }

      if ((var8 & 8) != 0) {
         var4 = MapsKt.emptyMap();
      }

      if ((var8 & 16) != 0) {
         var5 = CollectionsKt.emptyList();
      }

      if ((var8 & 32) != 0) {
         var6 = CollectionsKt.emptyList();
      }

      if ((var8 & 64) != 0) {
         var7 = 96.0F;
      }

      this(var1, var2, var3, var4, var5, var6, var7);
   }

   public final boolean getEnabled() {
      return this.enabled;
   }

   public final float getOffsetX() {
      return this.offsetX;
   }

   public final float getOffsetY() {
      return this.offsetY;
   }

   @NotNull
   public final Map<String, Float> getRadii() {
      return this.radii;
   }

   @NotNull
   public final List<String> getLeftOrder() {
      return this.leftOrder;
   }

   @NotNull
   public final List<String> getRightOrder() {
      return this.rightOrder;
   }

   public final float getFarLinksBlocks() {
      return this.farLinksBlocks;
   }

   @NotNull
   public final List<String> order(@NotNull RunningGearSide side) {
      Intrinsics.checkNotNullParameter(side, "side");
      return side == RunningGearSide.LEFT ? this.leftOrder : this.rightOrder;
   }

   public final boolean component1() {
      return this.enabled;
   }

   public final float component2() {
      return this.offsetX;
   }

   public final float component3() {
      return this.offsetY;
   }

   @NotNull
   public final Map<String, Float> component4() {
      return this.radii;
   }

   @NotNull
   public final List<String> component5() {
      return this.leftOrder;
   }

   @NotNull
   public final List<String> component6() {
      return this.rightOrder;
   }

   public final float component7() {
      return this.farLinksBlocks;
   }

   @NotNull
   public final TrackAutoProfile copy(
      boolean enabled,
      float offsetX,
      float offsetY,
      @NotNull Map<String, Float> radii,
      @NotNull List<String> leftOrder,
      @NotNull List<String> rightOrder,
      float farLinksBlocks
   ) {
      Intrinsics.checkNotNullParameter(radii, "radii");
      Intrinsics.checkNotNullParameter(leftOrder, "leftOrder");
      Intrinsics.checkNotNullParameter(rightOrder, "rightOrder");
      return new TrackAutoProfile(enabled, offsetX, offsetY, radii, leftOrder, rightOrder, farLinksBlocks);
   }

   // $VF: synthetic method
   public static TrackAutoProfile copy$default(
      TrackAutoProfile var0, boolean var1, float var2, float var3, Map var4, List var5, List var6, float var7, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.enabled;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.offsetX;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.offsetY;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.radii;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.leftOrder;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.rightOrder;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.farLinksBlocks;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackAutoProfile(enabled="
         + this.enabled
         + ", offsetX="
         + this.offsetX
         + ", offsetY="
         + this.offsetY
         + ", radii="
         + this.radii
         + ", leftOrder="
         + this.leftOrder
         + ", rightOrder="
         + this.rightOrder
         + ", farLinksBlocks="
         + this.farLinksBlocks
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Boolean.hashCode(this.enabled);
      result = result * 31 + Float.hashCode(this.offsetX);
      result = result * 31 + Float.hashCode(this.offsetY);
      result = result * 31 + this.radii.hashCode();
      result = result * 31 + this.leftOrder.hashCode();
      result = result * 31 + this.rightOrder.hashCode();
      return result * 31 + Float.hashCode(this.farLinksBlocks);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackAutoProfile var2)) {
         return false;
      } else if (this.enabled != var2.enabled) {
         return false;
      } else if (Float.compare(this.offsetX, var2.offsetX) != 0) {
         return false;
      } else if (Float.compare(this.offsetY, var2.offsetY) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.radii, var2.radii)) {
         return false;
      } else if (!Intrinsics.areEqual(this.leftOrder, var2.leftOrder)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.rightOrder, var2.rightOrder) ? false : Float.compare(this.farLinksBlocks, var2.farLinksBlocks) == 0;
      }
   }

   @JvmOverloads
   public TrackAutoProfile(
      boolean enabled, float offsetX, float offsetY, @NotNull Map<String, Float> radii, @NotNull List<String> leftOrder, @NotNull List<String> rightOrder
   ) {
      Intrinsics.checkNotNullParameter(radii, "radii");
      Intrinsics.checkNotNullParameter(leftOrder, "leftOrder");
      Intrinsics.checkNotNullParameter(rightOrder, "rightOrder");
      this(enabled, offsetX, offsetY, radii, leftOrder, rightOrder, 0.0F, 64, null);
   }

   @JvmOverloads
   public TrackAutoProfile(boolean enabled, float offsetX, float offsetY, @NotNull Map<String, Float> radii, @NotNull List<String> leftOrder) {
      Intrinsics.checkNotNullParameter(radii, "radii");
      Intrinsics.checkNotNullParameter(leftOrder, "leftOrder");
      this(enabled, offsetX, offsetY, radii, leftOrder, null, 0.0F, 96, null);
   }

   @JvmOverloads
   public TrackAutoProfile(boolean enabled, float offsetX, float offsetY, @NotNull Map<String, Float> radii) {
      Intrinsics.checkNotNullParameter(radii, "radii");
      this(enabled, offsetX, offsetY, radii, null, null, 0.0F, 112, null);
   }

   @JvmOverloads
   public TrackAutoProfile(boolean enabled, float offsetX, float offsetY) {
      this(enabled, offsetX, offsetY, null, null, null, 0.0F, 120, null);
   }

   @JvmOverloads
   public TrackAutoProfile(boolean enabled, float offsetX) {
      this(enabled, offsetX, 0.0F, null, null, null, 0.0F, 124, null);
   }

   @JvmOverloads
   public TrackAutoProfile(boolean enabled) {
      this(enabled, 0.0F, 0.0F, null, null, null, 0.0F, 126, null);
   }

   @JvmOverloads
   public TrackAutoProfile() {
      this(false, 0.0F, 0.0F, null, null, null, 0.0F, 127, null);
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
