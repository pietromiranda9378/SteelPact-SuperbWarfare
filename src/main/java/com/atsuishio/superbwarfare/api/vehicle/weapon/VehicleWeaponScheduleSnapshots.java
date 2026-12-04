package com.atsuishio.superbwarfare.api.vehicle.weapon;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponScheduleSnapshots {
   @NotNull
   public static final VehicleWeaponScheduleSnapshots INSTANCE = new VehicleWeaponScheduleSnapshots();

   private VehicleWeaponScheduleSnapshots() {
   }

   @JvmStatic
   @NotNull
   public static final String encode(@NotNull Collection<VehicleWeaponScheduleSnapshot> snapshots) {
      Intrinsics.checkNotNullParameter(snapshots, "snapshots");
      if (snapshots.isEmpty()) {
         return "";
      } else {
         int var1 = snapshots.size() * 96;
         StringBuilder var2 = new StringBuilder(var1);
         StringBuilder $this$encode_u24lambda_u240 = var2;
         int $i$a$_buildString_VehicleWeaponScheduleSnapshots$encode$1 = 0;
         boolean first = true;

         for (VehicleWeaponScheduleSnapshot snapshot : snapshots) {
            if (first) {
               first = false;
            } else {
               $this$encode_u24lambda_u240.append(';');
            }

            $this$encode_u24lambda_u240.append(snapshot.getProfileId()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getSeatIndex()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getWeaponIndex()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getTriggerHeld() ? 1 : 0).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getVisualStage()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getCurrentRpm()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getMaxRpm()).append(',');
            $this$encode_u24lambda_u240.append(MathKt.roundToInt(snapshot.getShotCredits() * 1000.0)).append(',');
            $this$encode_u24lambda_u240.append(MathKt.roundToInt(snapshot.getHeatFraction() * 1000.0)).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getOverheatTicks()).append(',');
            $this$encode_u24lambda_u240.append(snapshot.getAcceptedSequence()).append(',');
            $this$encode_u24lambda_u240.append(
               StringsKt.replace$default(StringsKt.replace$default(snapshot.getLastDecision(), ',', '_', false, 4, null), ';', '_', false, 4, null)
            );
         }

         String var10000 = var2.toString();
         Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
         return var10000;
      }
   }

   @JvmStatic
   @NotNull
   public static final List<VehicleWeaponScheduleSnapshot> decode(@Nullable String payload) {
      CharSequence $this$mapNotNull$iv = payload;
      if ($this$mapNotNull$iv == null || StringsKt.isBlank($this$mapNotNull$iv)) {
         return CollectionsKt.emptyList();
      } else {
         CharSequence var10000 = payload;
         char[] var17 = new char[]{';'};
         Iterable var18 = StringsKt.split$default(var10000, var17, false, 0, 6, null);
         VehicleWeaponScheduleSnapshots var2 = INSTANCE;
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : var18) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            String p0 = (String)element$iv$iv$iv;
            int $i$a$_mapNotNull_VehicleWeaponScheduleSnapshots$decode$1 = 0;
            VehicleWeaponScheduleSnapshot var19 = var2.decodeEntry(p0);
            if (var19 != null) {
               Object it$iv$iv = var19;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         return (List<VehicleWeaponScheduleSnapshot>)destination$iv$iv;
      }
   }

   private final VehicleWeaponScheduleSnapshot decodeEntry(String entry) {
      CharSequence var10000 = entry;
      char[] profileId = new char[]{','};
      List values = StringsKt.split$default(var10000, profileId, false, 12, 2, null);
      if (values.size() != 12) {
         return null;
      } else {
         ResourceLocation var10 = ResourceLocation.tryParse((String)values.get(0));
         if (var10 == null) {
            return null;
         } else {
            ResourceLocation profileIdx = var10;
            VehicleWeaponScheduleSnapshots var4 = this;

            VehicleWeaponScheduleSnapshots $this$decodeEntry_u24lambda_u241;
            try {
               $this$decodeEntry_u24lambda_u241 = var4;
               int $i$a$_runCatching_VehicleWeaponScheduleSnapshots$decodeEntry$1 = 0;
               $this$decodeEntry_u24lambda_u241 = (VehicleWeaponScheduleSnapshots)Result.constructor-impl(
                  new VehicleWeaponScheduleSnapshot(
                     profileIdx,
                     Integer.parseInt((String)values.get(1)),
                     Integer.parseInt((String)values.get(2)),
                     Intrinsics.areEqual(values.get(3), "1"),
                     Integer.parseInt((String)values.get(4)),
                     Integer.parseInt((String)values.get(5)),
                     Integer.parseInt((String)values.get(6)),
                     Integer.parseInt((String)values.get(7)) / 1000.0,
                     Integer.parseInt((String)values.get(8)) / 1000.0,
                     Integer.parseInt((String)values.get(9)),
                     Long.parseLong((String)values.get(10)),
                     (String)values.get(11)
                  )
               );
            } catch (Throwable var7) {
               $this$decodeEntry_u24lambda_u241 = (VehicleWeaponScheduleSnapshots)Result.constructor-impl(ResultKt.createFailure(var7));
            }

            return (VehicleWeaponScheduleSnapshot)(Result.isFailure-impl($this$decodeEntry_u24lambda_u241) ? null : $this$decodeEntry_u24lambda_u241);
         }
      }
   }
}
