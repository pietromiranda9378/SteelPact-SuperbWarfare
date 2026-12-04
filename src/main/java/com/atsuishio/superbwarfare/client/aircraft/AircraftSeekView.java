package com.atsuishio.superbwarfare.client.aircraft;

import java.util.List;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftSeekView {
   private final long revision;
   @NotNull
   private final String weaponId;
   @Nullable
   private final UUID target;
   @Nullable
   private final Vec3 position;
   private final double progress;
   private final boolean ready;
   @NotNull
   private final String status;
   @NotNull
   private final String category;
   @NotNull
   private final String guidanceMode;
   private final double coneDegrees;
   private final double range;
   private final int lockTicks;
   @NotNull
   private final String slot;
   @NotNull
   private final List<AircraftTargetReach.Reach> reach;
   private final double fovDegrees;

   public AircraftSeekView(
      long revision,
      @NotNull String weaponId,
      @Nullable UUID target,
      @Nullable Vec3 position,
      double progress,
      boolean ready,
      @NotNull String status,
      @NotNull String category,
      @NotNull String guidanceMode,
      double coneDegrees,
      double range,
      int lockTicks,
      @NotNull String slot,
      @NotNull List<AircraftTargetReach.Reach> reach,
      double fovDegrees
   ) {
      super();
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Intrinsics.checkNotNullParameter(status, "status");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(guidanceMode, "guidanceMode");
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(reach, "reach");
      this.revision = revision;
      this.weaponId = weaponId;
      this.target = target;
      this.position = position;
      this.progress = progress;
      this.ready = ready;
      this.status = status;
      this.category = category;
      this.guidanceMode = guidanceMode;
      this.coneDegrees = coneDegrees;
      this.range = range;
      this.lockTicks = lockTicks;
      this.slot = slot;
      this.reach = reach;
      this.fovDegrees = fovDegrees;
   }

   // $VF: synthetic method
   public AircraftSeekView(
      long var1,
      String var3,
      UUID var4,
      Vec3 var5,
      double var6,
      boolean var8,
      String var9,
      String var10,
      String var11,
      double var12,
      double var14,
      int var16,
      String var17,
      List var18,
      double var19,
      int var21,
      DefaultConstructorMarker var22
   ) {
      if ((var21 & 128) != 0) {
         var10 = "";
      }

      if ((var21 & 256) != 0) {
         var11 = "";
      }

      if ((var21 & 512) != 0) {
         var12 = 0.0;
      }

      if ((var21 & 1024) != 0) {
         var14 = 0.0;
      }

      if ((var21 & 2048) != 0) {
         var16 = 0;
      }

      if ((var21 & 4096) != 0) {
         var17 = "";
      }

      if ((var21 & 8192) != 0) {
         var18 = CollectionsKt.emptyList();
      }

      if ((var21 & 16384) != 0) {
         var19 = 0.0;
      }

      this(var1, var3, var4, var5, var6, var8, var9, var10, var11, var12, var14, var16, var17, var18, var19);
   }

   public final long getRevision() {
      return this.revision;
   }

   @NotNull
   public final String getWeaponId() {
      return this.weaponId;
   }

   @Nullable
   public final UUID getTarget() {
      return this.target;
   }

   @Nullable
   public final Vec3 getPosition() {
      return this.position;
   }

   public final double getProgress() {
      return this.progress;
   }

   public final boolean getReady() {
      return this.ready;
   }

   @NotNull
   public final String getStatus() {
      return this.status;
   }

   @NotNull
   public final String getCategory() {
      return this.category;
   }

   @NotNull
   public final String getGuidanceMode() {
      return this.guidanceMode;
   }

   public final double getConeDegrees() {
      return this.coneDegrees;
   }

   public final double getRange() {
      return this.range;
   }

   public final int getLockTicks() {
      return this.lockTicks;
   }

   @NotNull
   public final String getSlot() {
      return this.slot;
   }

   @NotNull
   public final List<AircraftTargetReach.Reach> getReach() {
      return this.reach;
   }

   public final double getFovDegrees() {
      return this.fovDegrees;
   }

   public final boolean getActiveAam() {
      String[] var1 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "BOMB"};
      if (SetsKt.setOf(var1).contains(this.category) && !StringsKt.isBlank(this.weaponId)) {
         var1 = new String[]{"INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "ANTI_RADIATION", "GROUND_INFRARED"};
         if (SetsKt.setOf(var1).contains(this.guidanceMode)) {
            double var4 = this.coneDegrees;
            if (1.0 <= var4 ? var4 <= 120.0 : false) {
               double var5 = this.range;
               if ((16.0 <= var5 ? var5 <= 5000.0 : false) && !Intrinsics.areEqual(this.status, "UNAVAILABLE")) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public final long component1() {
      return this.revision;
   }

   @NotNull
   public final String component2() {
      return this.weaponId;
   }

   @Nullable
   public final UUID component3() {
      return this.target;
   }

   @Nullable
   public final Vec3 component4() {
      return this.position;
   }

   public final double component5() {
      return this.progress;
   }

   public final boolean component6() {
      return this.ready;
   }

   @NotNull
   public final String component7() {
      return this.status;
   }

   @NotNull
   public final String component8() {
      return this.category;
   }

   @NotNull
   public final String component9() {
      return this.guidanceMode;
   }

   public final double component10() {
      return this.coneDegrees;
   }

   public final double component11() {
      return this.range;
   }

   public final int component12() {
      return this.lockTicks;
   }

   @NotNull
   public final String component13() {
      return this.slot;
   }

   @NotNull
   public final List<AircraftTargetReach.Reach> component14() {
      return this.reach;
   }

   public final double component15() {
      return this.fovDegrees;
   }

   @NotNull
   public final AircraftSeekView copy(
      long revision,
      @NotNull String weaponId,
      @Nullable UUID target,
      @Nullable Vec3 position,
      double progress,
      boolean ready,
      @NotNull String status,
      @NotNull String category,
      @NotNull String guidanceMode,
      double coneDegrees,
      double range,
      int lockTicks,
      @NotNull String slot,
      @NotNull List<AircraftTargetReach.Reach> reach,
      double fovDegrees
   ) {
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Intrinsics.checkNotNullParameter(status, "status");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(guidanceMode, "guidanceMode");
      Intrinsics.checkNotNullParameter(slot, "slot");
      Intrinsics.checkNotNullParameter(reach, "reach");
      return new AircraftSeekView(
         revision, weaponId, target, position, progress, ready, status, category, guidanceMode, coneDegrees, range, lockTicks, slot, reach, fovDegrees
      );
   }

   // $VF: synthetic method
   public static AircraftSeekView copy$default(
      AircraftSeekView var0,
      long var1,
      String var3,
      UUID var4,
      Vec3 var5,
      double var6,
      boolean var8,
      String var9,
      String var10,
      String var11,
      double var12,
      double var14,
      int var16,
      String var17,
      List var18,
      double var19,
      int var21,
      Object var22
   ) {
      if ((var21 & 1) != 0) {
         var1 = var0.revision;
      }

      if ((var21 & 2) != 0) {
         var3 = var0.weaponId;
      }

      if ((var21 & 4) != 0) {
         var4 = var0.target;
      }

      if ((var21 & 8) != 0) {
         var5 = var0.position;
      }

      if ((var21 & 16) != 0) {
         var6 = var0.progress;
      }

      if ((var21 & 32) != 0) {
         var8 = var0.ready;
      }

      if ((var21 & 64) != 0) {
         var9 = var0.status;
      }

      if ((var21 & 128) != 0) {
         var10 = var0.category;
      }

      if ((var21 & 256) != 0) {
         var11 = var0.guidanceMode;
      }

      if ((var21 & 512) != 0) {
         var12 = var0.coneDegrees;
      }

      if ((var21 & 1024) != 0) {
         var14 = var0.range;
      }

      if ((var21 & 2048) != 0) {
         var16 = var0.lockTicks;
      }

      if ((var21 & 4096) != 0) {
         var17 = var0.slot;
      }

      if ((var21 & 8192) != 0) {
         var18 = var0.reach;
      }

      if ((var21 & 16384) != 0) {
         var19 = var0.fovDegrees;
      }

      return var0.copy(var1, var3, var4, var5, var6, var8, var9, var10, var11, var12, var14, var16, var17, var18, var19);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftSeekView(revision="
         + this.revision
         + ", weaponId="
         + this.weaponId
         + ", target="
         + this.target
         + ", position="
         + this.position
         + ", progress="
         + this.progress
         + ", ready="
         + this.ready
         + ", status="
         + this.status
         + ", category="
         + this.category
         + ", guidanceMode="
         + this.guidanceMode
         + ", coneDegrees="
         + this.coneDegrees
         + ", range="
         + this.range
         + ", lockTicks="
         + this.lockTicks
         + ", slot="
         + this.slot
         + ", reach="
         + this.reach
         + ", fovDegrees="
         + this.fovDegrees
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Long.hashCode(this.revision);
      result = result * 31 + this.weaponId.hashCode();
      result = result * 31 + (this.target == null ? 0 : this.target.hashCode());
      result = result * 31 + (this.position == null ? 0 : this.position.hashCode());
      result = result * 31 + Double.hashCode(this.progress);
      result = result * 31 + Boolean.hashCode(this.ready);
      result = result * 31 + this.status.hashCode();
      result = result * 31 + this.category.hashCode();
      result = result * 31 + this.guidanceMode.hashCode();
      result = result * 31 + Double.hashCode(this.coneDegrees);
      result = result * 31 + Double.hashCode(this.range);
      result = result * 31 + Integer.hashCode(this.lockTicks);
      result = result * 31 + this.slot.hashCode();
      result = result * 31 + this.reach.hashCode();
      return result * 31 + Double.hashCode(this.fovDegrees);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftSeekView var2)) {
         return false;
      } else if (this.revision != var2.revision) {
         return false;
      } else if (!Intrinsics.areEqual(this.weaponId, var2.weaponId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.target, var2.target)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else if (Double.compare(this.progress, var2.progress) != 0) {
         return false;
      } else if (this.ready != var2.ready) {
         return false;
      } else if (!Intrinsics.areEqual(this.status, var2.status)) {
         return false;
      } else if (!Intrinsics.areEqual(this.category, var2.category)) {
         return false;
      } else if (!Intrinsics.areEqual(this.guidanceMode, var2.guidanceMode)) {
         return false;
      } else if (Double.compare(this.coneDegrees, var2.coneDegrees) != 0) {
         return false;
      } else if (Double.compare(this.range, var2.range) != 0) {
         return false;
      } else if (this.lockTicks != var2.lockTicks) {
         return false;
      } else if (!Intrinsics.areEqual(this.slot, var2.slot)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.reach, var2.reach) ? false : Double.compare(this.fovDegrees, var2.fovDegrees) == 0;
      }
   }
}
