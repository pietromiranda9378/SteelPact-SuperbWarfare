package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleCollisionBoxes {
   @Nullable
   private List<OBBInfo> source;
   private boolean gearRetracted;
   private boolean tracksOmitted;
   @Nullable
   private List<OBB> selected;

   @JvmOverloads
   @NotNull
   public final List<OBB> select(@NotNull List<OBBInfo> boxes, boolean hasLandingGear, float gearFraction, boolean omitTracks) {
      Intrinsics.checkNotNullParameter(boxes, "boxes");
      boolean retracted = hasLandingGear && gearFraction == 1.0F;
      if (this.source != boxes || this.gearRetracted != retracted || this.tracksOmitted != omitTracks || this.selected == null) {
         this.selected = SequencesKt.toMutableList(
            SequencesKt.map(
               SequencesKt.filter(
                  SequencesKt.filter(CollectionsKt.asSequence(boxes), _a0 -> VehicleCollisionBoxes.select$lambda$0(retracted, _a0)), _a0 -> VehicleCollisionBoxes.select$lambda$1(omitTracks, _a0)
               ),
               VehicleCollisionBoxes::select$lambda$2
            )
         );
         this.source = boxes;
         this.gearRetracted = retracted;
         this.tracksOmitted = omitTracks;
      }

      List var10000 = this.selected;
      Intrinsics.checkNotNull(this.selected);
      return var10000;
   }

   // $VF: synthetic method
   public static List select$default(VehicleCollisionBoxes var0, List var1, boolean var2, float var3, boolean var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = false;
      }

      return var0.select(var1, var2, var3, var4);
   }

   @JvmOverloads
   @NotNull
   public final List<OBB> select(@NotNull List<OBBInfo> boxes, boolean hasLandingGear, float gearFraction) {
      Intrinsics.checkNotNullParameter(boxes, "boxes");
      return select$default(this, boxes, hasLandingGear, gearFraction, false, 8, null);
   }

   private static final boolean select$lambda$0(boolean $retracted, OBBInfo it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return !$retracted || !it.getLandingGear();
   }

   private static final boolean select$lambda$1(boolean $omitTracks, OBBInfo it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return !$omitTracks || it.getPart() != OBB.Part.WHEEL_LEFT && it.getPart() != OBB.Part.WHEEL_RIGHT;
   }

   private static final OBB select$lambda$2(OBBInfo it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getOBB();
   }
}
