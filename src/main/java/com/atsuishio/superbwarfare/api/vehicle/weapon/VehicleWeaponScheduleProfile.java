package com.atsuishio.superbwarfare.api.vehicle.weapon;

import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponScheduleProfile {
   @NotNull
   public static final VehicleWeaponScheduleProfile.Companion Companion = new VehicleWeaponScheduleProfile.Companion(null);
   @NotNull
   private final ResourceLocation id;
   private final int bulletRpm;
   private final int eventRpm;
   private final int projectilesPerEvent;
   private final int soundIntervalProjectiles;
   @Nullable
   private final VehicleWeaponHeatPolicy heatPolicy;
   private final boolean repeatWhileHeld;
   private final boolean preserveAcceptedCadenceAcrossPresses;
   private final int releaseGraceTicks;
   private final int maxCatchUpEvents;
   private final float halfHeatPitch;
   private final float threeQuarterHeatPitch;
   private final float nineTenthsHeatPitch;
   private final boolean emitNativeSound;
   private final int roundWeight;
   private final int spinUpTicks;

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch,
      float nineTenthsHeatPitch,
      boolean emitNativeSound,
      int roundWeight,
      int spinUpTicks
   ) {
      super();
      Intrinsics.checkNotNullParameter(id, "id");
      this.id = id;
      this.bulletRpm = bulletRpm;
      this.eventRpm = eventRpm;
      this.projectilesPerEvent = projectilesPerEvent;
      this.soundIntervalProjectiles = soundIntervalProjectiles;
      this.heatPolicy = heatPolicy;
      this.repeatWhileHeld = repeatWhileHeld;
      this.preserveAcceptedCadenceAcrossPresses = preserveAcceptedCadenceAcrossPresses;
      this.releaseGraceTicks = releaseGraceTicks;
      this.maxCatchUpEvents = maxCatchUpEvents;
      this.halfHeatPitch = halfHeatPitch;
      this.threeQuarterHeatPitch = threeQuarterHeatPitch;
      this.nineTenthsHeatPitch = nineTenthsHeatPitch;
      this.emitNativeSound = emitNativeSound;
      this.roundWeight = roundWeight;
      this.spinUpTicks = spinUpTicks;
      if (this.bulletRpm <= 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$1 = 0;
         String var33 = "bulletRpm must be positive";
         throw new IllegalArgumentException(var33.toString());
      } else if (this.eventRpm <= 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$2 = 0;
         String var31 = "eventRpm must be positive";
         throw new IllegalArgumentException(var31.toString());
      } else if (this.projectilesPerEvent <= 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$3 = 0;
         String var29 = "projectilesPerEvent must be positive";
         throw new IllegalArgumentException(var29.toString());
      } else if (this.soundIntervalProjectiles <= 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$4 = 0;
         String var27 = "soundIntervalProjectiles must be positive";
         throw new IllegalArgumentException(var27.toString());
      } else if (this.releaseGraceTicks < 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$5 = 0;
         String var25 = "releaseGraceTicks cannot be negative";
         throw new IllegalArgumentException(var25.toString());
      } else if (this.maxCatchUpEvents <= 0) {
         int $i$a$_require_VehicleWeaponScheduleProfile$6 = 0;
         String var23 = "maxCatchUpEvents must be positive";
         throw new IllegalArgumentException(var23.toString());
      } else {
         int var17 = this.roundWeight;
         if (1 <= var17 ? var17 >= 3 : true) {
            int $i$a$_require_VehicleWeaponScheduleProfile$7 = 0;
            String var21 = "roundWeight out of range";
            throw new IllegalArgumentException(var21.toString());
         } else if (this.spinUpTicks < 0) {
            int $i$a$_require_VehicleWeaponScheduleProfile$8 = 0;
            String var19 = "spinUpTicks cannot be negative";
            throw new IllegalArgumentException(var19.toString());
         }
      }
   }

   // $VF: synthetic method
   public VehicleWeaponScheduleProfile(
      ResourceLocation var1,
      int var2,
      int var3,
      int var4,
      int var5,
      VehicleWeaponHeatPolicy var6,
      boolean var7,
      boolean var8,
      int var9,
      int var10,
      float var11,
      float var12,
      float var13,
      boolean var14,
      int var15,
      int var16,
      int var17,
      DefaultConstructorMarker var18
   ) {
      if ((var17 & 32) != 0) {
         var6 = null;
      }

      if ((var17 & 64) != 0) {
         var7 = true;
      }

      if ((var17 & 128) != 0) {
         var8 = false;
      }

      if ((var17 & 256) != 0) {
         var9 = 4;
      }

      if ((var17 & 512) != 0) {
         var10 = 2;
      }

      if ((var17 & 1024) != 0) {
         var11 = 0.84F;
      }

      if ((var17 & 2048) != 0) {
         var12 = 0.68F;
      }

      if ((var17 & 4096) != 0) {
         var13 = 0.5F;
      }

      if ((var17 & 8192) != 0) {
         var14 = true;
      }

      if ((var17 & 16384) != 0) {
         var15 = 1;
      }

      if ((var17 & 32768) != 0) {
         var16 = 0;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   @NotNull
   public final ResourceLocation getId() {
      return this.id;
   }

   public final int getBulletRpm() {
      return this.bulletRpm;
   }

   public final int getEventRpm() {
      return this.eventRpm;
   }

   public final int getProjectilesPerEvent() {
      return this.projectilesPerEvent;
   }

   public final int getSoundIntervalProjectiles() {
      return this.soundIntervalProjectiles;
   }

   @Nullable
   public final VehicleWeaponHeatPolicy getHeatPolicy() {
      return this.heatPolicy;
   }

   public final boolean getRepeatWhileHeld() {
      return this.repeatWhileHeld;
   }

   public final boolean getPreserveAcceptedCadenceAcrossPresses() {
      return this.preserveAcceptedCadenceAcrossPresses;
   }

   public final int getReleaseGraceTicks() {
      return this.releaseGraceTicks;
   }

   public final int getMaxCatchUpEvents() {
      return this.maxCatchUpEvents;
   }

   public final float getHalfHeatPitch() {
      return this.halfHeatPitch;
   }

   public final float getThreeQuarterHeatPitch() {
      return this.threeQuarterHeatPitch;
   }

   public final float getNineTenthsHeatPitch() {
      return this.nineTenthsHeatPitch;
   }

   public final boolean getEmitNativeSound() {
      return this.emitNativeSound;
   }

   public final int getRoundWeight() {
      return this.roundWeight;
   }

   public final int getSpinUpTicks() {
      return this.spinUpTicks;
   }

   public final int getRoundsPerEvent() {
      return this.projectilesPerEvent * this.roundWeight;
   }

   @NotNull
   public final VehicleWeaponScheduleProfile consolidated(int weight) {
      int span = RangesKt.coerceIn(weight, 1, 2);
      if (span != 1 && this.roundWeight == 1) {
         int rate = AircraftRoundConsolidation.eventRpm(this.eventRpm, span);
         int capacity = (int)(((long)rate + 1199) / 1200);
         int var5 = Math.max((this.maxCatchUpEvents + span - 1) / span, Math.max(capacity, 1));
         return copy$default(this, null, 0, rate, 0, 0, null, false, false, 0, var5, 0.0F, 0.0F, 0.0F, false, span, 0, 48635, null);
      } else {
         return this;
      }
   }

   public final float soundPitch(double heatFraction) {
      return heatFraction >= 0.9
         ? this.nineTenthsHeatPitch
         : (heatFraction >= 0.75 ? this.threeQuarterHeatPitch : (heatFraction >= 0.5 ? this.halfHeatPitch : 1.0F));
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.id;
   }

   public final int component2() {
      return this.bulletRpm;
   }

   public final int component3() {
      return this.eventRpm;
   }

   public final int component4() {
      return this.projectilesPerEvent;
   }

   public final int component5() {
      return this.soundIntervalProjectiles;
   }

   @Nullable
   public final VehicleWeaponHeatPolicy component6() {
      return this.heatPolicy;
   }

   public final boolean component7() {
      return this.repeatWhileHeld;
   }

   public final boolean component8() {
      return this.preserveAcceptedCadenceAcrossPresses;
   }

   public final int component9() {
      return this.releaseGraceTicks;
   }

   public final int component10() {
      return this.maxCatchUpEvents;
   }

   public final float component11() {
      return this.halfHeatPitch;
   }

   public final float component12() {
      return this.threeQuarterHeatPitch;
   }

   public final float component13() {
      return this.nineTenthsHeatPitch;
   }

   public final boolean component14() {
      return this.emitNativeSound;
   }

   public final int component15() {
      return this.roundWeight;
   }

   public final int component16() {
      return this.spinUpTicks;
   }

   @NotNull
   public final VehicleWeaponScheduleProfile copy(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch,
      float nineTenthsHeatPitch,
      boolean emitNativeSound,
      int roundWeight,
      int spinUpTicks
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      return new VehicleWeaponScheduleProfile(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         threeQuarterHeatPitch,
         nineTenthsHeatPitch,
         emitNativeSound,
         roundWeight,
         spinUpTicks
      );
   }

   // $VF: synthetic method
   public static VehicleWeaponScheduleProfile copy$default(
      VehicleWeaponScheduleProfile var0,
      ResourceLocation var1,
      int var2,
      int var3,
      int var4,
      int var5,
      VehicleWeaponHeatPolicy var6,
      boolean var7,
      boolean var8,
      int var9,
      int var10,
      float var11,
      float var12,
      float var13,
      boolean var14,
      int var15,
      int var16,
      int var17,
      Object var18
   ) {
      if ((var17 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var17 & 2) != 0) {
         var2 = var0.bulletRpm;
      }

      if ((var17 & 4) != 0) {
         var3 = var0.eventRpm;
      }

      if ((var17 & 8) != 0) {
         var4 = var0.projectilesPerEvent;
      }

      if ((var17 & 16) != 0) {
         var5 = var0.soundIntervalProjectiles;
      }

      if ((var17 & 32) != 0) {
         var6 = var0.heatPolicy;
      }

      if ((var17 & 64) != 0) {
         var7 = var0.repeatWhileHeld;
      }

      if ((var17 & 128) != 0) {
         var8 = var0.preserveAcceptedCadenceAcrossPresses;
      }

      if ((var17 & 256) != 0) {
         var9 = var0.releaseGraceTicks;
      }

      if ((var17 & 512) != 0) {
         var10 = var0.maxCatchUpEvents;
      }

      if ((var17 & 1024) != 0) {
         var11 = var0.halfHeatPitch;
      }

      if ((var17 & 2048) != 0) {
         var12 = var0.threeQuarterHeatPitch;
      }

      if ((var17 & 4096) != 0) {
         var13 = var0.nineTenthsHeatPitch;
      }

      if ((var17 & 8192) != 0) {
         var14 = var0.emitNativeSound;
      }

      if ((var17 & 16384) != 0) {
         var15 = var0.roundWeight;
      }

      if ((var17 & 32768) != 0) {
         var16 = var0.spinUpTicks;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponScheduleProfile(id="
         + this.id
         + ", bulletRpm="
         + this.bulletRpm
         + ", eventRpm="
         + this.eventRpm
         + ", projectilesPerEvent="
         + this.projectilesPerEvent
         + ", soundIntervalProjectiles="
         + this.soundIntervalProjectiles
         + ", heatPolicy="
         + this.heatPolicy
         + ", repeatWhileHeld="
         + this.repeatWhileHeld
         + ", preserveAcceptedCadenceAcrossPresses="
         + this.preserveAcceptedCadenceAcrossPresses
         + ", releaseGraceTicks="
         + this.releaseGraceTicks
         + ", maxCatchUpEvents="
         + this.maxCatchUpEvents
         + ", halfHeatPitch="
         + this.halfHeatPitch
         + ", threeQuarterHeatPitch="
         + this.threeQuarterHeatPitch
         + ", nineTenthsHeatPitch="
         + this.nineTenthsHeatPitch
         + ", emitNativeSound="
         + this.emitNativeSound
         + ", roundWeight="
         + this.roundWeight
         + ", spinUpTicks="
         + this.spinUpTicks
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + Integer.hashCode(this.bulletRpm);
      result = result * 31 + Integer.hashCode(this.eventRpm);
      result = result * 31 + Integer.hashCode(this.projectilesPerEvent);
      result = result * 31 + Integer.hashCode(this.soundIntervalProjectiles);
      result = result * 31 + (this.heatPolicy == null ? 0 : this.heatPolicy.hashCode());
      result = result * 31 + Boolean.hashCode(this.repeatWhileHeld);
      result = result * 31 + Boolean.hashCode(this.preserveAcceptedCadenceAcrossPresses);
      result = result * 31 + Integer.hashCode(this.releaseGraceTicks);
      result = result * 31 + Integer.hashCode(this.maxCatchUpEvents);
      result = result * 31 + Float.hashCode(this.halfHeatPitch);
      result = result * 31 + Float.hashCode(this.threeQuarterHeatPitch);
      result = result * 31 + Float.hashCode(this.nineTenthsHeatPitch);
      result = result * 31 + Boolean.hashCode(this.emitNativeSound);
      result = result * 31 + Integer.hashCode(this.roundWeight);
      return result * 31 + Integer.hashCode(this.spinUpTicks);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponScheduleProfile var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (this.bulletRpm != var2.bulletRpm) {
         return false;
      } else if (this.eventRpm != var2.eventRpm) {
         return false;
      } else if (this.projectilesPerEvent != var2.projectilesPerEvent) {
         return false;
      } else if (this.soundIntervalProjectiles != var2.soundIntervalProjectiles) {
         return false;
      } else if (!Intrinsics.areEqual(this.heatPolicy, var2.heatPolicy)) {
         return false;
      } else if (this.repeatWhileHeld != var2.repeatWhileHeld) {
         return false;
      } else if (this.preserveAcceptedCadenceAcrossPresses != var2.preserveAcceptedCadenceAcrossPresses) {
         return false;
      } else if (this.releaseGraceTicks != var2.releaseGraceTicks) {
         return false;
      } else if (this.maxCatchUpEvents != var2.maxCatchUpEvents) {
         return false;
      } else if (Float.compare(this.halfHeatPitch, var2.halfHeatPitch) != 0) {
         return false;
      } else if (Float.compare(this.threeQuarterHeatPitch, var2.threeQuarterHeatPitch) != 0) {
         return false;
      } else if (Float.compare(this.nineTenthsHeatPitch, var2.nineTenthsHeatPitch) != 0) {
         return false;
      } else if (this.emitNativeSound != var2.emitNativeSound) {
         return false;
      } else {
         return this.roundWeight != var2.roundWeight ? false : this.spinUpTicks == var2.spinUpTicks;
      }
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch,
      float nineTenthsHeatPitch,
      boolean emitNativeSound,
      int roundWeight
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         threeQuarterHeatPitch,
         nineTenthsHeatPitch,
         emitNativeSound,
         roundWeight,
         0,
         32768,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch,
      float nineTenthsHeatPitch,
      boolean emitNativeSound
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         threeQuarterHeatPitch,
         nineTenthsHeatPitch,
         emitNativeSound,
         0,
         0,
         49152,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch,
      float nineTenthsHeatPitch
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         threeQuarterHeatPitch,
         nineTenthsHeatPitch,
         false,
         0,
         0,
         57344,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch,
      float threeQuarterHeatPitch
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         threeQuarterHeatPitch,
         0.0F,
         false,
         0,
         0,
         61440,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents,
      float halfHeatPitch
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         halfHeatPitch,
         0.0F,
         0.0F,
         false,
         0,
         0,
         63488,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks,
      int maxCatchUpEvents
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         maxCatchUpEvents,
         0.0F,
         0.0F,
         0.0F,
         false,
         0,
         0,
         64512,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses,
      int releaseGraceTicks
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         releaseGraceTicks,
         0,
         0.0F,
         0.0F,
         0.0F,
         false,
         0,
         0,
         65024,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld,
      boolean preserveAcceptedCadenceAcrossPresses
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         preserveAcceptedCadenceAcrossPresses,
         0,
         0,
         0.0F,
         0.0F,
         0.0F,
         false,
         0,
         0,
         65280,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy,
      boolean repeatWhileHeld
   ) {
      this(
         id,
         bulletRpm,
         eventRpm,
         projectilesPerEvent,
         soundIntervalProjectiles,
         heatPolicy,
         repeatWhileHeld,
         false,
         0,
         0,
         0.0F,
         0.0F,
         0.0F,
         false,
         0,
         0,
         65408,
         null
      );
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      @Nullable VehicleWeaponHeatPolicy heatPolicy
   ) {
      this(id, bulletRpm, eventRpm, projectilesPerEvent, soundIntervalProjectiles, heatPolicy, false, false, 0, 0, 0.0F, 0.0F, 0.0F, false, 0, 0, 65472, null);
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmOverloads
   public VehicleWeaponScheduleProfile(@NotNull ResourceLocation id, int bulletRpm, int eventRpm, int projectilesPerEvent, int soundIntervalProjectiles) {
      this(id, bulletRpm, eventRpm, projectilesPerEvent, soundIntervalProjectiles, null, false, false, 0, 0, 0.0F, 0.0F, 0.0F, false, 0, 0, 65504, null);
      Intrinsics.checkNotNullParameter(id, "id");
   }

   @JvmStatic
   @NotNull
   public static final VehicleWeaponScheduleProfile fixedWindow(
      @NotNull ResourceLocation id,
      int bulletRpm,
      int eventRpm,
      int projectilesPerEvent,
      int soundIntervalProjectiles,
      int overheatProjectiles,
      int overheatWindowTicks,
      int cooldownTicks,
      boolean emitNativeSound
   ) {
      return Companion.fixedWindow(
         id, bulletRpm, eventRpm, projectilesPerEvent, soundIntervalProjectiles, overheatProjectiles, overheatWindowTicks, cooldownTicks, emitNativeSound
      );
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final VehicleWeaponScheduleProfile fixedWindow(
         @NotNull ResourceLocation id,
         int bulletRpm,
         int eventRpm,
         int projectilesPerEvent,
         int soundIntervalProjectiles,
         int overheatProjectiles,
         int overheatWindowTicks,
         int cooldownTicks,
         boolean emitNativeSound
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new VehicleWeaponScheduleProfile(
            id,
            bulletRpm,
            eventRpm,
            projectilesPerEvent,
            soundIntervalProjectiles,
            new VehicleWeaponHeatPolicy(overheatProjectiles, overheatWindowTicks, cooldownTicks, 0, 8, null),
            false,
            false,
            0,
            0,
            0.0F,
            0.0F,
            0.0F,
            emitNativeSound,
            0,
            0,
            57280,
            null
         );
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
