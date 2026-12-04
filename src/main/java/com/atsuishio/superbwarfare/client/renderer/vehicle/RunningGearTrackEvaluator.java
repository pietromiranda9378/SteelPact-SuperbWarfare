package com.atsuishio.superbwarfare.client.renderer.vehicle;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public final class RunningGearTrackEvaluator {
   @NotNull
   public static final RunningGearTrackEvaluator INSTANCE = new RunningGearTrackEvaluator();
   private static final int BASE_STRIDE = 4;

   private RunningGearTrackEvaluator() {
   }

   @JvmStatic
   public static final float normalizePhase(float value, int wrapRange) {
      return wrapRange <= 0 ? INSTANCE.wrap(value, 100.0F) : INSTANCE.wrap(value, wrapRange) * 100.0F / wrapRange;
   }

   @JvmStatic
   @NotNull
   public static final RunningGearTrackSample sample(@NotNull TrackRenderProfile profile, float phase) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      return INSTANCE.sample(profile.getPath(), profile.getEvaluationLayout(), phase);
   }

   @JvmStatic
   @NotNull
   public static final RunningGearTrackSample sample(@NotNull TrackRenderProfile profile, @NotNull RunningGearSide side, float phase) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(side, "side");
      return INSTANCE.sample(profile.path(side), profile.getEvaluationLayout(), phase);
   }

   @JvmStatic
   public static final void sampleInto(@NotNull TrackRenderProfile profile, float phase, @NotNull float[] output, int offset) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(output, "output");
      if (offset < 0 || offset + 2 >= output.length) {
         int $i$a$-require-RunningGearTrackEvaluator$sampleInto$1 = 0;
         String var7 = "Track sample output requires three floats";
         throw new IllegalArgumentException(var7.toString());
      } else {
         TrackPathProfile path = profile.getPath();
         TrackBoundsProfile bounds = profile.getEvaluationLayout();
         output[offset] = INSTANCE.sampleY(path, bounds, phase);
         output[offset + 1] = INSTANCE.sampleZ(path, bounds, phase);
         output[offset + 2] = INSTANCE.sampleRotation(path, phase);
      }
   }

   @JvmStatic
   public static final void sampleInto(@NotNull TrackRenderProfile profile, @NotNull RunningGearSide side, float phase, @NotNull float[] output, int offset) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(side, "side");
      Intrinsics.checkNotNullParameter(output, "output");
      if (offset < 0 || offset + 2 >= output.length) {
         int $i$a$-require-RunningGearTrackEvaluator$sampleInto$2 = 0;
         String var8 = "Track sample output requires three floats";
         throw new IllegalArgumentException(var8.toString());
      } else {
         TrackPathProfile path = profile.path(side);
         TrackBoundsProfile bounds = profile.getEvaluationLayout();
         output[offset] = INSTANCE.sampleY(path, bounds, phase);
         output[offset + 1] = INSTANCE.sampleZ(path, bounds, phase);
         output[offset + 2] = INSTANCE.sampleRotation(path, phase);
      }
   }

   @JvmStatic
   @NotNull
   public static final RunningGearTrackLinkPose linkPose(@NotNull TrackRenderProfile profile, int linkIndex, float trackPhase) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      float[] output = new float[4];
      linkPoseInto(profile, linkIndex, trackPhase, output, 0);
      return new RunningGearTrackLinkPose(output[0], output[1], output[2], output[3]);
   }

   @JvmStatic
   @NotNull
   public static final RunningGearTrackLinkPose linkPose(@NotNull TrackRenderProfile profile, @NotNull RunningGearSide side, int linkIndex, float trackPhase) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(side, "side");
      float[] output = new float[4];
      linkPoseInto(profile, side, linkIndex, trackPhase, output, 0);
      return new RunningGearTrackLinkPose(output[0], output[1], output[2], output[3]);
   }

   @JvmStatic
   public static final void linkPoseInto(@NotNull TrackRenderProfile profile, int linkIndex, float trackPhase, @NotNull float[] output, int offset) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(output, "output");
      INSTANCE.linkPoseInto(
         profile.getPath(),
         profile.getEvaluationLayout(),
         profile.getPhaseDistance(),
         profile.getTravelScale(),
         profile.getLinkHalfThickness(),
         profile.getLinkFit(),
         linkIndex,
         trackPhase,
         output,
         offset,
         INSTANCE.baseTable(profile, 0, profile.getPath())
      );
   }

   @JvmStatic
   public static final void linkPoseInto(
      @NotNull TrackRenderProfile profile, @NotNull RunningGearSide side, int linkIndex, float trackPhase, @NotNull float[] output, int offset
   ) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      Intrinsics.checkNotNullParameter(side, "side");
      Intrinsics.checkNotNullParameter(output, "output");
      TrackPathProfile path = profile.path(side);
      INSTANCE.linkPoseInto(
         path,
         profile.getEvaluationLayout(),
         profile.getPhaseDistance(),
         profile.getTravelScale(),
         profile.getLinkHalfThickness(),
         profile.getLinkFit(),
         linkIndex,
         trackPhase,
         output,
         offset,
         INSTANCE.baseTable(profile, side == RunningGearSide.LEFT ? 1 : 2, path)
      );
   }

   private final void linkPoseInto(
      TrackPathProfile path,
      TrackBoundsProfile bounds,
      float phaseDistance,
      float travelScale,
      float halfThickness,
      TrackLinkFit linkFit,
      int linkIndex,
      float trackPhase,
      float[] output,
      int offset,
      float[] bases
   ) {
      if (offset < 0 || offset + 3 >= output.length) {
         int $i$a$-require-RunningGearTrackEvaluator$linkPoseInto$1 = 0;
         String var46 = "Track link pose output requires four floats";
         throw new IllegalArgumentException(var46.toString());
      } else {
         float halfPhase = phaseDistance * 0.5F;
         float basePhase = phaseDistance * linkIndex;
         float currentPhase = this.wrap(trackPhase + basePhase, 100.0F);
         float[] var10000;
         if (bases != null && linkIndex >= 0 && linkIndex * 4 < bases.length) {
            var10000 = bases;
         } else {
            float[] b = new float[4];
            int $i$a$-also-RunningGearTrackEvaluator$linkPoseInto$base$1 = 0;
            INSTANCE.baseInto(path, bounds, phaseDistance, linkFit, linkIndex, b, 0);
            var10000 = b;
         }

         float[] base = var10000;
         int b = base == bases ? linkIndex * 4 : 0;
         if (linkFit == TrackLinkFit.RIGID_PATH) {
            long current = this.sampleYZ(path, bounds, currentPhase);
            output[offset] = this.unpackY(current) - base[b];
            output[offset + 1] = this.unpackZ(current) - base[b + 1];
            output[offset + 2] = this.sampleRotation(path, currentPhase);
            output[offset + 3] = 1.0F;
         } else {
            float baseMidY = base[b];
            float baseMidZ = base[b + 1];
            float baseRotation = base[b + 2];
            float baseLength = base[b + 3];
            long currentStart = this.sampleYZ(path, bounds, currentPhase - halfPhase);
            long currentEnd = this.sampleYZ(path, bounds, currentPhase + halfPhase);
            float currentStartY = this.unpackY(currentStart);
            float currentStartZ = this.unpackZ(currentStart);
            float currentEndY = this.unpackY(currentEnd);
            float currentEndZ = this.unpackZ(currentEnd);
            float currentDeltaY = currentEndY - currentStartY;
            float currentDeltaZ = currentEndZ - currentStartZ;
            float currentLength = (float)Math.hypot(currentDeltaY, currentDeltaZ);
            float currentRotation = this.chordRotationDegrees(currentDeltaY, currentDeltaZ);
            float startExtension = 0.0F;
            float endExtension = 0.0F;
            if (halfThickness > 0.0F && currentLength > 1.0E-6F) {
               long previous = this.sampleYZ(path, bounds, currentPhase - 3.0F * halfPhase);
               long next = this.sampleYZ(path, bounds, currentPhase + 3.0F * halfPhase);
               float previousY = this.unpackY(previous);
               float previousZ = this.unpackZ(previous);
               float nextY = this.unpackY(next);
               float nextZ = this.unpackZ(next);
               float previousRotation = this.chordRotationDegrees(currentStartY - previousY, currentStartZ - previousZ);
               float nextRotation = this.chordRotationDegrees(nextY - currentEndY, nextZ - currentEndZ);
               startExtension = this.jointExtension(previousRotation, currentRotation, halfThickness);
               endExtension = this.jointExtension(currentRotation, nextRotation, halfThickness);
            }

            float centerShift = currentLength > 1.0E-6F ? (endExtension - startExtension) / (2.0F * currentLength) : 0.0F;
            float currentMidY = (currentStartY + currentEndY) * 0.5F + currentDeltaY * centerShift;
            float currentMidZ = (currentStartZ + currentEndZ) * 0.5F + currentDeltaZ * centerShift;
            output[offset] = (currentMidY - baseMidY) * travelScale;
            output[offset + 1] = (currentMidZ - baseMidZ) * travelScale;
            output[offset + 2] = baseRotation + Mth.wrapDegrees(currentRotation - baseRotation) * travelScale;
            float fittedScale = baseLength > 1.0E-6F ? (currentLength + startExtension + endExtension) / baseLength : 1.0F;
            output[offset + 3] = Mth.lerp(travelScale, 1.0F, fittedScale);
         }
      }
   }

   // $VF: synthetic method
   static void linkPoseInto$default(
      RunningGearTrackEvaluator var0,
      TrackPathProfile var1,
      TrackBoundsProfile var2,
      float var3,
      float var4,
      float var5,
      TrackLinkFit var6,
      int var7,
      float var8,
      float[] var9,
      int var10,
      float[] var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 1024) != 0) {
         var11 = null;
      }

      var0.linkPoseInto(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
   }

   private final float[] baseTable(TrackRenderProfile profile, int slot, TrackPathProfile path) {
      float[] count = profile.getLinkBases$superbwarfare()[slot];
      if (count != null) {
         int $i$a$-let-RunningGearTrackEvaluator$baseTable$1 = 0;
         return count;
      } else {
         int countx = RangesKt.coerceIn(profile.getLinkCount(), 0, 4096);
         float[] table = new float[countx * 4];

         for (int index = 0; index < countx; index++) {
            this.baseInto(path, profile.getEvaluationLayout(), profile.getPhaseDistance(), profile.getLinkFit(), index, table, index * 4);
         }

         profile.getLinkBases$superbwarfare()[slot] = table;
         return table;
      }
   }

   private final void baseInto(TrackPathProfile path, TrackBoundsProfile bounds, float phaseDistance, TrackLinkFit linkFit, int linkIndex, float[] out, int o) {
      float halfPhase = phaseDistance * 0.5F;
      float basePhase = phaseDistance * linkIndex;
      if (linkFit == TrackLinkFit.RIGID_PATH) {
         long point = this.sampleYZ(path, bounds, basePhase);
         out[o] = this.unpackY(point);
         out[o + 1] = this.unpackZ(point);
      } else {
         long start = this.sampleYZ(path, bounds, basePhase - halfPhase);
         long end = this.sampleYZ(path, bounds, basePhase + halfPhase);
         float baseStartY = this.unpackY(start);
         float baseStartZ = this.unpackZ(start);
         float baseEndY = this.unpackY(end);
         float baseEndZ = this.unpackZ(end);
         float baseDeltaY = baseEndY - baseStartY;
         float baseDeltaZ = baseEndZ - baseStartZ;
         out[o] = (baseStartY + baseEndY) * 0.5F;
         out[o + 1] = (baseStartZ + baseEndZ) * 0.5F;
         out[o + 2] = this.chordRotationDegrees(baseDeltaY, baseDeltaZ);
         out[o + 3] = (float)Math.hypot(baseDeltaY, baseDeltaZ);
      }
   }

   private final long sampleYZ(TrackPathProfile path, TrackBoundsProfile bounds, float phase) {
      if (!path.getSharedYZPhases$superbwarfare()) {
         return this.pack(this.sampleY(path, bounds, phase), this.sampleZ(path, bounds, phase));
      } else {
         float wrapped = this.wrap(phase, 100.0F);
         int low = this.segment$superbwarfare(path.getMoveY(), wrapped);
         return this.pack(
            this.scaleY(path, bounds, this.lerpAt(path.getMoveY(), low, wrapped)), this.scaleZ(path, bounds, this.lerpAt(path.getMoveZ(), low, wrapped))
         );
      }
   }

   private final long pack(float y, float z) {
      return (long)Float.floatToRawIntBits(y) << 32 | Float.floatToRawIntBits(z) & 4294967295L;
   }

   private final float unpackY(long packed) {
      return Float.intBitsToFloat((int)(packed >>> 32));
   }

   private final float unpackZ(long packed) {
      return Float.intBitsToFloat((int)packed);
   }

   private final float jointExtension(float fromDegrees, float toDegrees, float halfThickness) {
      double halfAngle = Math.toRadians(Math.abs(Mth.wrapDegrees(toDegrees - fromDegrees)) * 0.5);
      return (float)(halfThickness * RangesKt.coerceAtMost(Math.tan(halfAngle), 4.0));
   }

   private final float chordRotationDegrees(float deltaY, float deltaZ) {
      return (float)Math.toDegrees(Math.atan2(-deltaY, deltaZ));
   }

   private final RunningGearTrackSample sample(TrackPathProfile path, TrackBoundsProfile bounds, float phase) {
      return new RunningGearTrackSample(this.sampleY(path, bounds, phase), this.sampleZ(path, bounds, phase), this.sampleRotation(path, phase));
   }

   private final float sampleY(TrackPathProfile path, TrackBoundsProfile bounds, float phase) {
      return this.scaleY(path, bounds, this.interpolate(path.getMoveY(), phase));
   }

   private final float sampleZ(TrackPathProfile path, TrackBoundsProfile bounds, float phase) {
      return this.scaleZ(path, bounds, this.interpolate(path.getMoveZ(), phase));
   }

   private final float scaleY(TrackPathProfile path, TrackBoundsProfile bounds, float value) {
      float yBottom = bounds.getYCenter() - bounds.getRadius();
      float yTop = bounds.getYCenter() + bounds.getRadius();
      float yScale = (yTop - yBottom) / (path.getSourceYMax() - path.getSourceYMin());
      return yBottom + (value - path.getSourceYMin()) * yScale;
   }

   private final float scaleZ(TrackPathProfile path, TrackBoundsProfile bounds, float value) {
      float zScale = (bounds.getZFront() - bounds.getZRear()) / (path.getSourceZMax() - path.getSourceZMin());
      return bounds.getZRear() + (value - path.getSourceZMin()) * zScale;
   }

   private final float sampleRotation(TrackPathProfile path, float phase) {
      return -this.interpolate(path.getRotationX(), phase);
   }

   private final float interpolate(List<TrackPathKeyframe> curve, float phase) {
      float wrapped = this.wrap(phase, 100.0F);
      return this.lerpAt(curve, this.segment$superbwarfare(curve, wrapped), wrapped);
   }

   public final int segment$superbwarfare(@NotNull List<TrackPathKeyframe> curve, float wrapped) {
      Intrinsics.checkNotNullParameter(curve, "curve");
      int last = CollectionsKt.getLastIndex(curve);
      if (last >= 1 && !Float.isNaN(wrapped)) {
         float first = ((TrackPathKeyframe)curve.get(0)).getPhase();
         float span = ((TrackPathKeyframe)curve.get(last)).getPhase() - first;
         if (!(span > 0.0F)) {
            return this.binarySegment$superbwarfare(curve, wrapped);
         } else {
            int index = RangesKt.coerceIn((int)((float)Math.ceil((wrapped - first) / span * last)), 1, last);

            while (index > 1 && wrapped <= ((TrackPathKeyframe)curve.get(index - 1)).getPhase()) {
               index--;
            }

            while (index < last && wrapped > ((TrackPathKeyframe)curve.get(index)).getPhase()) {
               index++;
            }

            return index;
         }
      } else {
         return this.binarySegment$superbwarfare(curve, wrapped);
      }
   }

   public final int binarySegment$superbwarfare(@NotNull List<TrackPathKeyframe> curve, float wrapped) {
      Intrinsics.checkNotNullParameter(curve, "curve");
      int low = 1;
      int high = CollectionsKt.getLastIndex(curve);

      while (low < high) {
         int middle = low + high >>> 1;
         if (wrapped <= ((TrackPathKeyframe)curve.get(middle)).getPhase()) {
            high = middle;
         } else {
            low = middle + 1;
         }
      }

      return low;
   }

   private final float lerpAt(List<TrackPathKeyframe> curve, int low, float wrapped) {
      TrackPathKeyframe from = (TrackPathKeyframe)curve.get(low - 1);
      TrackPathKeyframe to = (TrackPathKeyframe)curve.get(low);
      float amount = (wrapped - from.getPhase()) / (to.getPhase() - from.getPhase());
      return Mth.lerp(amount, from.getValue(), to.getValue());
   }

   private final float wrap(float value, float range) {
      return (value % range + range) % range;
   }
}
