package com.atsuishio.superbwarfare.client.renderer.vehicle

import net.minecraft.util.Mth

public object RunningGearTrackEvaluator {
   private const val BASE_STRIDE: Int = 4

   @JvmStatic
   public fun normalizePhase(value: Float, wrapRange: Int): Float {
      return if (wrapRange <= 0) INSTANCE.wrap(value, 100.0F) else INSTANCE.wrap(value, wrapRange.toFloat()) * 100.0F / wrapRange
   }

   @JvmStatic
   public fun sample(profile: TrackRenderProfile, phase: Float): RunningGearTrackSample {
      return INSTANCE.sample(profile.getPath(), profile.getEvaluationLayout(), phase)
   }

   @JvmStatic
   public fun sample(profile: TrackRenderProfile, side: RunningGearSide, phase: Float): RunningGearTrackSample {
      return INSTANCE.sample(profile.path(side), profile.getEvaluationLayout(), phase)
   }

   @JvmStatic
   public fun sampleInto(profile: TrackRenderProfile, phase: Float, output: FloatArray, offset: Int) {
      if (offset < 0 || offset + 2 >= output.length) {
         throw IllegalArgumentException("Track sample output requires three floats".toString())
      } else {
         val path: TrackPathProfile = profile.getPath()
         val bounds: TrackBoundsProfile = profile.getEvaluationLayout()
         output[offset] = INSTANCE.sampleY(path, bounds, phase)
         output[offset + 1] = INSTANCE.sampleZ(path, bounds, phase)
         output[offset + 2] = INSTANCE.sampleRotation(path, phase)
      }
   }

   @JvmStatic
   public fun sampleInto(profile: TrackRenderProfile, side: RunningGearSide, phase: Float, output: FloatArray, offset: Int) {
      if (offset < 0 || offset + 2 >= output.length) {
         throw IllegalArgumentException("Track sample output requires three floats".toString())
      } else {
         val path: TrackPathProfile = profile.path(side)
         val bounds: TrackBoundsProfile = profile.getEvaluationLayout()
         output[offset] = INSTANCE.sampleY(path, bounds, phase)
         output[offset + 1] = INSTANCE.sampleZ(path, bounds, phase)
         output[offset + 2] = INSTANCE.sampleRotation(path, phase)
      }
   }

   @JvmStatic
   public fun linkPose(profile: TrackRenderProfile, linkIndex: Int, trackPhase: Float): RunningGearTrackLinkPose {
      val output: FloatArray = new float[4]
      linkPoseInto(profile, linkIndex, trackPhase, output, 0)
      return RunningGearTrackLinkPose(output[0], output[1], output[2], output[3])
   }

   @JvmStatic
   public fun linkPose(profile: TrackRenderProfile, side: RunningGearSide, linkIndex: Int, trackPhase: Float): RunningGearTrackLinkPose {
      val output: FloatArray = new float[4]
      linkPoseInto(profile, side, linkIndex, trackPhase, output, 0)
      return RunningGearTrackLinkPose(output[0], output[1], output[2], output[3])
   }

   @JvmStatic
   public fun linkPoseInto(profile: TrackRenderProfile, linkIndex: Int, trackPhase: Float, output: FloatArray, offset: Int) {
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
      )
   }

   @JvmStatic
   public fun linkPoseInto(profile: TrackRenderProfile, side: RunningGearSide, linkIndex: Int, trackPhase: Float, output: FloatArray, offset: Int) {
      val path: TrackPathProfile = profile.path(side)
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
         INSTANCE.baseTable(profile, if (side === RunningGearSide.LEFT) 1 else 2, path)
      )
   }

   private fun linkPoseInto(
      path: TrackPathProfile,
      bounds: TrackBoundsProfile,
      phaseDistance: Float,
      travelScale: Float,
      halfThickness: Float,
      linkFit: TrackLinkFit,
      linkIndex: Int,
      trackPhase: Float,
      output: FloatArray,
      offset: Int,
      bases: FloatArray? = null
   ) {
      if (offset < 0 || offset + 3 >= output.length) {
         throw IllegalArgumentException("Track link pose output requires four floats".toString())
      } else {
         val halfPhase: Float = phaseDistance * 0.5F
         val currentPhase: Float = this.wrap(trackPhase + phaseDistance * linkIndex.toFloat(), 100.0F)
         val var10000: FloatArray
         if (bases != null && linkIndex >= 0 && linkIndex * 4 < bases.length) {
            var10000 = bases
         } else {
            val b: FloatArray = new float[4]
            INSTANCE.baseInto(path, bounds, phaseDistance, linkFit, linkIndex, b, 0)
            var10000 = b
         }

         val var47: Int = if (var10000 === bases) linkIndex * 4 else 0
         if (linkFit === TrackLinkFit.RIGID_PATH) {
            val var48: Long = this.sampleYZ(path, bounds, currentPhase)
            output[offset] = this.unpackY(var48) - var10000[var47]
            output[offset + 1] = this.unpackZ(var48) - var10000[var47 + 1]
            output[offset + 2] = this.sampleRotation(path, currentPhase)
            output[offset + 3] = 1.0F
         } else {
            val baseMidY: Float = var10000[var47]
            val var49: Float = var10000[var47 + 1]
            val baseRotation: Float = var10000[var47 + 2]
            val baseLength: Float = var10000[var47 + 3]
            val currentStart: Long = this.sampleYZ(path, bounds, currentPhase - halfPhase)
            val currentEnd: Long = this.sampleYZ(path, bounds, currentPhase + halfPhase)
            val currentStartY: Float = this.unpackY(currentStart)
            val currentStartZ: Float = this.unpackZ(currentStart)
            val currentEndY: Float = this.unpackY(currentEnd)
            val currentEndZ: Float = this.unpackZ(currentEnd)
            val currentDeltaY: Float = currentEndY - currentStartY
            val currentDeltaZ: Float = currentEndZ - currentStartZ
            val currentLength: Float = Math.hypot.toFloat()(currentDeltaY.toDouble(), (currentEndZ - currentStartZ).toDouble())
            val currentRotation: Float = this.chordRotationDegrees(currentDeltaY, currentEndZ - currentStartZ)
            var startExtension: Float = 0.0F
            var endExtension: Float = 0.0F
            if (halfThickness > 0.0F && currentLength > 1.0E-6F) {
               val centerShift: Long = this.sampleYZ(path, bounds, currentPhase - 3.0F * halfPhase)
               val currentMidZ: Long = this.sampleYZ(path, bounds, currentPhase + 3.0F * halfPhase)
               val previousY: Float = this.unpackY(centerShift)
               val previousZ: Float = this.unpackZ(centerShift)
               val nextY: Float = this.unpackY(currentMidZ)
               val nextZ: Float = this.unpackZ(currentMidZ)
               val previousRotation: Float = this.chordRotationDegrees(currentStartY - previousY, currentStartZ - previousZ)
               val nextRotation: Float = this.chordRotationDegrees(nextY - currentEndY, nextZ - currentEndZ)
               startExtension = this.jointExtension(previousRotation, currentRotation, halfThickness)
               endExtension = this.jointExtension(currentRotation, nextRotation, halfThickness)
            }

            val currentMidY: Float = (currentStartY + currentEndY) * 0.5F
               + currentDeltaY * (if (currentLength > 1.0E-6F) (endExtension - startExtension) / (2.0F * currentLength) else 0.0F)
            val var51: Float = (currentStartZ + currentEndZ) * 0.5F
               + currentDeltaZ * (if (currentLength > 1.0E-6F) (endExtension - startExtension) / (2.0F * currentLength) else 0.0F)
            output[offset] = (currentMidY - baseMidY) * travelScale
            output[offset + 1] = (var51 - var49) * travelScale
            output[offset + 2] = baseRotation + Mth.wrapDegrees(currentRotation - baseRotation) * travelScale
            output[offset + 3] = Mth.lerp(travelScale, 1.0F, if (baseLength > 1.0E-6F) (currentLength + startExtension + endExtension) / baseLength else 1.0F)
         }
      }
   }

   private fun baseTable(profile: TrackRenderProfile, slot: Int, path: TrackPathProfile): FloatArray {
      val count: FloatArray = profile.getLinkBases$superbwarfare()[slot]
      if (count != null) {
         return count
      } else {
         val var8: Int = RangesKt.coerceIn(profile.getLinkCount(), 0, 4096)
         val table: FloatArray = new float[var8 * 4]

         for (int index = 0; index < count; index++) {
            this.baseInto(path, profile.getEvaluationLayout(), profile.getPhaseDistance(), profile.getLinkFit(), index, table, index * 4)
         }

         profile.getLinkBases$superbwarfare()[slot] = table
         return table
      }
   }

   private fun baseInto(
      path: TrackPathProfile,
      bounds: TrackBoundsProfile,
      phaseDistance: Float,
      linkFit: TrackLinkFit,
      linkIndex: Int,
      out: FloatArray,
      o: Int
   ) {
      val halfPhase: Float = phaseDistance * 0.5F
      val basePhase: Float = phaseDistance * linkIndex
      if (linkFit === TrackLinkFit.RIGID_PATH) {
         val var20: Long = this.sampleYZ(path, bounds, basePhase)
         out[o] = this.unpackY(var20)
         out[o + 1] = this.unpackZ(var20)
      } else {
         val start: Long = this.sampleYZ(path, bounds, basePhase - halfPhase)
         val end: Long = this.sampleYZ(path, bounds, basePhase + halfPhase)
         val baseStartY: Float = this.unpackY(start)
         val baseStartZ: Float = this.unpackZ(start)
         val baseEndY: Float = this.unpackY(end)
         val baseEndZ: Float = this.unpackZ(end)
         val baseDeltaY: Float = baseEndY - baseStartY
         val baseDeltaZ: Float = baseEndZ - baseStartZ
         out[o] = (baseStartY + baseEndY) * 0.5F
         out[o + 1] = (baseStartZ + baseEndZ) * 0.5F
         out[o + 2] = this.chordRotationDegrees(baseDeltaY, baseDeltaZ)
         out[o + 3] = Math.hypot.toFloat()(baseDeltaY.toDouble(), baseDeltaZ.toDouble())
      }
   }

   private fun sampleYZ(path: TrackPathProfile, bounds: TrackBoundsProfile, phase: Float): Long {
      if (!path.getSharedYZPhases$superbwarfare()) {
         return this.pack(this.sampleY(path, bounds, phase), this.sampleZ(path, bounds, phase))
      } else {
         val wrapped: Float = this.wrap(phase, 100.0F)
         val low: Int = this.segment$superbwarfare(path.getMoveY(), wrapped)
         return this.pack(
            this.scaleY(path, bounds, this.lerpAt(path.getMoveY(), low, wrapped)), this.scaleZ(path, bounds, this.lerpAt(path.getMoveZ(), low, wrapped))
         )
      }
   }

   private fun pack(y: Float, z: Float): Long {
      return java.lang.Float.floatToRawIntBits(y).toLong() shl 32 or java.lang.Float.floatToRawIntBits(z) and 4294967295L
   }

   private fun unpackY(packed: Long): Float {
      return java.lang.Float.intBitsToFloat((packed ushr 32).toInt())
   }

   private fun unpackZ(packed: Long): Float {
      return java.lang.Float.intBitsToFloat(packed.toInt())
   }

   private fun jointExtension(fromDegrees: Float, toDegrees: Float, halfThickness: Float): Float {
      return (float)(halfThickness * RangesKt.coerceAtMost(Math.tan(Math.toRadians(Math.abs.toDouble()(Mth.wrapDegrees(toDegrees - fromDegrees)) * 0.5)), 4.0))
   }

   private fun chordRotationDegrees(deltaY: Float, deltaZ: Float): Float {
      return Math.toDegrees.toFloat()(Math.atan2(-(deltaY.toDouble()), deltaZ.toDouble()))
   }

   private fun sample(path: TrackPathProfile, bounds: TrackBoundsProfile, phase: Float): RunningGearTrackSample {
      return RunningGearTrackSample(this.sampleY(path, bounds, phase), this.sampleZ(path, bounds, phase), this.sampleRotation(path, phase))
   }

   private fun sampleY(path: TrackPathProfile, bounds: TrackBoundsProfile, phase: Float): Float {
      return this.scaleY(path, bounds, this.interpolate(path.getMoveY(), phase))
   }

   private fun sampleZ(path: TrackPathProfile, bounds: TrackBoundsProfile, phase: Float): Float {
      return this.scaleZ(path, bounds, this.interpolate(path.getMoveZ(), phase))
   }

   private fun scaleY(path: TrackPathProfile, bounds: TrackBoundsProfile, value: Float): Float {
      val yBottom: Float = bounds.getYCenter() - bounds.getRadius()
      return yBottom + (value - path.getSourceYMin()) * ((bounds.getYCenter() + bounds.getRadius() - yBottom) / (path.getSourceYMax() - path.getSourceYMin()))
   }

   private fun scaleZ(path: TrackPathProfile, bounds: TrackBoundsProfile, value: Float): Float {
      return bounds.getZRear() + (value - path.getSourceZMin()) * ((bounds.getZFront() - bounds.getZRear()) / (path.getSourceZMax() - path.getSourceZMin()))
   }

   private fun sampleRotation(path: TrackPathProfile, phase: Float): Float {
      return -this.interpolate(path.getRotationX(), phase)
   }

   private fun interpolate(curve: List<TrackPathKeyframe>, phase: Float): Float {
      val wrapped: Float = this.wrap(phase, 100.0F)
      return this.lerpAt(curve, this.segment$superbwarfare(curve, wrapped), wrapped)
   }

   internal fun segment(curve: List<TrackPathKeyframe>, wrapped: Float): Int {
      val last: Int = CollectionsKt.getLastIndex(curve)
      if (last >= 1 && !java.lang.Float.isNaN(wrapped)) {
         val first: Float = (curve.get(0) as TrackPathKeyframe).getPhase()
         val span: Float = (curve.get(last) as TrackPathKeyframe).getPhase() - first
         if (!(span > 0.0F)) {
            return this.binarySegment$superbwarfare(curve, wrapped)
         } else {
            var index: Int = RangesKt.coerceIn((int)(Math.ceil.toFloat()((double)((wrapped - first) / span * last.toFloat()))), 1, last)

            while (index > 1 && wrapped <= ((TrackPathKeyframe)curve.get(index - 1)).getPhase()) {
               index--
            }

            while (index < last && wrapped > ((TrackPathKeyframe)curve.get(index)).getPhase()) {
               index++
            }

            return index
         }
      } else {
         return this.binarySegment$superbwarfare(curve, wrapped)
      }
   }

   internal fun binarySegment(curve: List<TrackPathKeyframe>, wrapped: Float): Int {
      var low: Int = 1
      var high: Int = CollectionsKt.getLastIndex(curve)

      while (low < high) {
         val middle: Int = low + high ushr 1
         if (wrapped <= (curve.get(low + high ushr 1) as TrackPathKeyframe).getPhase()) {
            high = middle
         } else {
            low = middle + 1
         }
      }

      return low
   }

   private fun lerpAt(curve: List<TrackPathKeyframe>, low: Int, wrapped: Float): Float {
      val from: TrackPathKeyframe = curve.get(low - 1) as TrackPathKeyframe
      val to: TrackPathKeyframe = curve.get(low) as TrackPathKeyframe
      return Mth.lerp((wrapped - from.getPhase()) / (to.getPhase() - from.getPhase()), from.getValue(), to.getValue())
   }

   private fun wrap(value: Float, range: Float): Float {
      return (value % range + range) % range
   }
}
