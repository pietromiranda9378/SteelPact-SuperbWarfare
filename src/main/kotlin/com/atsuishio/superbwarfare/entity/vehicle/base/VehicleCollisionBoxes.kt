package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.tools.OBB

internal class VehicleCollisionBoxes {
   private final var source: List<OBBInfo>?
   private final var gearRetracted: Boolean
   private final var tracksOmitted: Boolean
   private final var selected: MutableList<OBB>?

   @JvmOverloads
   public fun select(boxes: List<OBBInfo>, hasLandingGear: Boolean, gearFraction: Float, omitTracks: Boolean = false): MutableList<OBB> {
      val retracted: Boolean = hasLandingGear && gearFraction == 1.0F
      if (this.source != boxes || this.gearRetracted != (hasLandingGear && gearFraction == 1.0F) || this.tracksOmitted != omitTracks || this.selected == null) {
         this.selected = SequencesKt.toMutableList(
            SequencesKt.map(
               SequencesKt.filter(
                  SequencesKt.filter(CollectionsKt.asSequence(boxes), VehicleCollisionBoxes::select$lambda$0), VehicleCollisionBoxes::select$lambda$1
               ),
               VehicleCollisionBoxes::select$lambda$2
            )
         )
         this.source = boxes
         this.gearRetracted = retracted
         this.tracksOmitted = omitTracks
      }

      val var10000: java.util.List = this.selected
      return var10000
   }

   @JvmOverloads
   fun select(boxes: MutableList<OBBInfo>, hasLandingGear: Boolean, gearFraction: Float): MutableList<OBB> {
      return select$default(this, boxes, hasLandingGear, gearFraction, false, 8, null)
   }

   @JvmStatic
   fun `select$lambda$0`(`$retracted`: Boolean, it: OBBInfo): Boolean {
      return !`$retracted` || !it.getLandingGear()
   }

   @JvmStatic
   fun `select$lambda$1`(`$omitTracks`: Boolean, it: OBBInfo): Boolean {
      return !`$omitTracks` || it.getPart() != OBB.Part.WHEEL_LEFT && it.getPart() != OBB.Part.WHEEL_RIGHT
   }

   @JvmStatic
   fun `select$lambda$2`(it: OBBInfo): OBB {
      return it.getOBB()
   }
}
