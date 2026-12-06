package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TrackPathProfile {
   private final float sourceYMin;
   private final float sourceYMax;
   private final float sourceZMin;
   private final float sourceZMax;
   @NotNull
   private final List<TrackPathKeyframe> moveY;
   @NotNull
   private final List<TrackPathKeyframe> moveZ;
   @NotNull
   private final List<TrackPathKeyframe> rotationX;
   private final boolean sharedYZPhases;

   public TrackPathProfile(
      float sourceYMin,
      float sourceYMax,
      float sourceZMin,
      float sourceZMax,
      @NotNull List<TrackPathKeyframe> moveY,
      @NotNull List<TrackPathKeyframe> moveZ,
      @NotNull List<TrackPathKeyframe> rotationX
   ) {
      super();
      TrackPathProfile var10000;
      boolean var10001;
      label37: {
         Intrinsics.checkNotNullParameter(moveY, "moveY");
         Intrinsics.checkNotNullParameter(moveZ, "moveZ");
         Intrinsics.checkNotNullParameter(rotationX, "rotationX");
         
         this.sourceYMin = sourceYMin;
         this.sourceYMax = sourceYMax;
         this.sourceZMin = sourceZMin;
         this.sourceZMax = sourceZMax;
         this.moveY = moveY;
         this.moveZ = moveZ;
         this.rotationX = rotationX;
         var10000 = this;
         if (this.moveY.size() == this.moveZ.size()) {
            Iterable $this$all$iv = (Iterable)CollectionsKt.getIndices(this.moveY);
            int $i$f$all = 0;
            boolean var16;
            if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
               var16 = true;
            } else {
               label42: {
                  Iterator var10 = $this$all$iv.iterator();

                  while (var10.hasNext()) {
                     int element$iv = ((IntIterator)var10).nextInt();
                     int $i$a$_all_TrackPathProfile$sharedYZPhases$1 = 0;
                     if (this.moveY.get(element$iv).getPhase() != this.moveZ.get(element$iv).getPhase()) {
                        var16 = false;
                        break label42;
                     }
                  }

                  var16 = true;
               }
            }

            boolean var15 = var16;
            var10000 = this;
            if (var15) {
               var10001 = true;
               break label37;
            }
         }

         var10001 = false;
      }

      this.sharedYZPhases = var10001;
   }

   public final float getSourceYMin() {
      return this.sourceYMin;
   }

   public final float getSourceYMax() {
      return this.sourceYMax;
   }

   public final float getSourceZMin() {
      return this.sourceZMin;
   }

   public final float getSourceZMax() {
      return this.sourceZMax;
   }

   @NotNull
   public final List<TrackPathKeyframe> getMoveY() {
      return this.moveY;
   }

   @NotNull
   public final List<TrackPathKeyframe> getMoveZ() {
      return this.moveZ;
   }

   @NotNull
   public final List<TrackPathKeyframe> getRotationX() {
      return this.rotationX;
   }

   public final boolean getSharedYZPhases$superbwarfare() {
      return this.sharedYZPhases;
   }

   public final float component1() {
      return this.sourceYMin;
   }

   public final float component2() {
      return this.sourceYMax;
   }

   public final float component3() {
      return this.sourceZMin;
   }

   public final float component4() {
      return this.sourceZMax;
   }

   @NotNull
   public final List<TrackPathKeyframe> component5() {
      return this.moveY;
   }

   @NotNull
   public final List<TrackPathKeyframe> component6() {
      return this.moveZ;
   }

   @NotNull
   public final List<TrackPathKeyframe> component7() {
      return this.rotationX;
   }

   @NotNull
   public final TrackPathProfile copy(
      float sourceYMin,
      float sourceYMax,
      float sourceZMin,
      float sourceZMax,
      @NotNull List<TrackPathKeyframe> moveY,
      @NotNull List<TrackPathKeyframe> moveZ,
      @NotNull List<TrackPathKeyframe> rotationX
   ) {
      Intrinsics.checkNotNullParameter(moveY, "moveY");
      Intrinsics.checkNotNullParameter(moveZ, "moveZ");
      Intrinsics.checkNotNullParameter(rotationX, "rotationX");
      return new TrackPathProfile(sourceYMin, sourceYMax, sourceZMin, sourceZMax, moveY, moveZ, rotationX);
   }

   // $VF: synthetic method
   public static TrackPathProfile copy$default(
      TrackPathProfile var0, float var1, float var2, float var3, float var4, List var5, List var6, List var7, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.sourceYMin;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.sourceYMax;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.sourceZMin;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.sourceZMax;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.moveY;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.moveZ;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.rotationX;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "TrackPathProfile(sourceYMin="
         + this.sourceYMin
         + ", sourceYMax="
         + this.sourceYMax
         + ", sourceZMin="
         + this.sourceZMin
         + ", sourceZMax="
         + this.sourceZMax
         + ", moveY="
         + this.moveY
         + ", moveZ="
         + this.moveZ
         + ", rotationX="
         + this.rotationX
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.sourceYMin);
      result = result * 31 + Float.hashCode(this.sourceYMax);
      result = result * 31 + Float.hashCode(this.sourceZMin);
      result = result * 31 + Float.hashCode(this.sourceZMax);
      result = result * 31 + this.moveY.hashCode();
      result = result * 31 + this.moveZ.hashCode();
      return result * 31 + this.rotationX.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TrackPathProfile var2)) {
         return false;
      } else if (Float.compare(this.sourceYMin, var2.sourceYMin) != 0) {
         return false;
      } else if (Float.compare(this.sourceYMax, var2.sourceYMax) != 0) {
         return false;
      } else if (Float.compare(this.sourceZMin, var2.sourceZMin) != 0) {
         return false;
      } else if (Float.compare(this.sourceZMax, var2.sourceZMax) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.moveY, var2.moveY)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.moveZ, var2.moveZ) ? false : Intrinsics.areEqual(this.rotationX, var2.rotationX);
      }
   }
}
