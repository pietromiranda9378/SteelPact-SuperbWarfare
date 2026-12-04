package com.atsuishio.superbwarfare.api.audio;

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.SpatialAudioMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SpatialAudio {
   @NotNull
   public static final SpatialAudio INSTANCE = new SpatialAudio();

   private SpatialAudio() {
   }

   private final boolean usable(SoundEvent $this$usable) {
      return $this$usable != null && !Intrinsics.areEqual($this$usable.getLocation(), SoundEvents.EMPTY.getLocation());
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(
      @NotNull ServerLevel level,
      @NotNull Vec3 pos,
      @NotNull SpatialAudio.Cue cue,
      float gain,
      float pitch,
      @Nullable Entity source,
      @Nullable Entity operator,
      @NotNull SpatialAudio.Category category,
      @Nullable String weapon,
      double minDistance
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      Intrinsics.checkNotNullParameter(category, "category");
      if (INSTANCE.usable(cue.getFirstPerson()) || INSTANCE.usable(cue.getNear()) || INSTANCE.usable(cue.getFar()) || INSTANCE.usable(cue.getVeryFar())) {
         double maxRange = pos.x;
         if (!Double.isInfinite(maxRange) && !Double.isNaN(maxRange)) {
            maxRange = pos.y;
            if (!Double.isInfinite(maxRange) && !Double.isNaN(maxRange)) {
               maxRange = pos.z;
               if (!Double.isInfinite(maxRange) && !Double.isNaN(maxRange)) {
                  float maxRangex = RangesKt.coerceIn(cue.getMaxRange(), 8.0F, 2048.0F);
                  float nearRange = RangesKt.coerceIn(cue.getNearRange(), 4.0F, maxRangex);
                  float farRange = RangesKt.coerceIn(cue.getFarRange(), nearRange, maxRangex);
                  SoundEvent var16 = cue.getFirstPerson();
                  int $i$a$_takeIf_SpatialAudio$emit$message$1 = 0;
                  SoundEvent var10000 = INSTANCE.usable(var16) ? var16 : null;
                  ResourceLocation var57 = var10000 != null ? var10000.getLocation() : null;
                  var16 = cue.getNear();
                  ResourceLocation var21 = var57;
                  $i$a$_takeIf_SpatialAudio$emit$message$1 = 0;
                  boolean var22 = INSTANCE.usable(var16);
                  ResourceLocation var10001 = (var22 ? var16 : null) != null ? (var22 ? var16 : null).getLocation() : null;
                  var16 = cue.getFar();
                  ResourceLocation var55 = var10001;
                  $i$a$_takeIf_SpatialAudio$emit$message$1 = 0;
                  boolean var23 = INSTANCE.usable(var16);
                  ResourceLocation var10002 = (var23 ? var16 : null) != null ? (var23 ? var16 : null).getLocation() : null;
                  var16 = cue.getVeryFar();
                  ResourceLocation var56 = var10002;
                  $i$a$_takeIf_SpatialAudio$emit$message$1 = 0;
                  boolean var24 = INSTANCE.usable(var16);
                  ResourceLocation var10003 = (var24 ? var16 : null) != null ? (var24 ? var16 : null).getLocation() : null;
                  double var10004 = pos.x;
                  double var10005 = pos.y;
                  double var10006 = pos.z;
                  float var10010 = RangesKt.coerceIn(gain, 0.0F, 4.0F);
                  float var10011 = RangesKt.coerceIn(pitch, 0.25F, 4.0F);
                  int var10012 = source != null ? source.getId() : -1;
                  int var10013 = operator != null ? operator.getId() : -1;
                  int var10014 = category.ordinal();
                  String var10015 = weapon != null ? StringsKt.take(weapon, 96) : null;
                  byte var25 = VehicleSettingsCategory.Companion.wireCodeOf(source);
                  String var26 = var10015;
                  int var27 = var10014;
                  int var28 = var10013;
                  int var29 = var10012;
                  float var30 = var10011;
                  float var31 = var10010;
                  double var35 = var10006;
                  double var37 = var10005;
                  double var39 = var10004;
                  ResourceLocation var41 = var10003;
                  SpatialAudioMessage message = new SpatialAudioMessage(
                     var21, var55, var56, var41, var39, var37, var35, nearRange, farRange, maxRangex, var31, var30, var29, var28, var27, var26, var25
                  );
                  double reach = (maxRangex + 16.0) * (maxRangex + 16.0);
                  int sent = 0;

                  for (ServerPlayer player : level.players()) {
                     boolean crew = source != null && (player.getVehicle() == source || player.getRootVehicle() == source);
                     if ((!(minDistance > 0.0) || !crew && player != operator && !(player.distanceToSqr(pos) < minDistance * minDistance))
                        && (player == operator || crew || player.distanceToSqr(pos) <= reach)) {
                        Intrinsics.checkNotNull(player);
                        MinecraftUtil.sendPacketTo((Player)player, message);
                        sent++;
                     }
                  }

                  NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "fx.spatial_audio", sent, sent, 0, 0, 0L, 56, null);
                  return;
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void emit$default(
      ServerLevel var0,
      Vec3 var1,
      SpatialAudio.Cue var2,
      float var3,
      float var4,
      Entity var5,
      Entity var6,
      SpatialAudio.Category var7,
      String var8,
      double var9,
      int var11,
      Object var12
   ) {
      if ((var11 & 8) != 0) {
         var3 = 1.0F;
      }

      if ((var11 & 16) != 0) {
         var4 = 1.0F;
      }

      if ((var11 & 32) != 0) {
         var5 = null;
      }

      if ((var11 & 64) != 0) {
         var6 = null;
      }

      if ((var11 & 128) != 0) {
         var7 = SpatialAudio.Category.WEAPON;
      }

      if ((var11 & 256) != 0) {
         var8 = null;
      }

      if ((var11 & 512) != 0) {
         var9 = 0.0;
      }

      emit(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   @JvmStatic
   @NotNull
   public static final SpatialAudio.Cue weaponCue(
      @Nullable SoundEvent firstPerson,
      @Nullable SoundEvent near,
      @Nullable SoundEvent far,
      @Nullable SoundEvent veryFar,
      float nearRadius,
      float farRadius,
      float veryFarRadius
   ) {
      float max = RangesKt.coerceAtLeast(Math.max(nearRadius, Math.max(farRadius, veryFarRadius)) * 16.0F, 32.0F);
      float nearEnd = RangesKt.coerceIn(nearRadius * 16.0F, 12.0F, max);
      float farEnd = RangesKt.coerceIn(farRadius * 16.0F, nearEnd, max);
      return new SpatialAudio.Cue(firstPerson, near, far, veryFar, nearEnd, farEnd, max);
   }

   @JvmStatic
   public static final void emitTo(
      @NotNull ServerPlayer player, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue, float gain, float pitch, @Nullable Entity source
   ) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      Player var10000 = (Player)player;
      SoundEvent var10003 = cue.getFirstPerson();
      ResourceLocation var6 = var10003 != null ? var10003.getLocation() : null;
      SoundEvent var10004 = cue.getNear();
      ResourceLocation var7 = var10004 != null ? var10004.getLocation() : null;
      SoundEvent var10005 = cue.getFar();
      ResourceLocation var8 = var10005 != null ? var10005.getLocation() : null;
      SoundEvent var10006 = cue.getVeryFar();
      MinecraftUtil.sendPacketTo(
         var10000,
         new SpatialAudioMessage(
            var6,
            var7,
            var8,
            var10006 != null ? var10006.getLocation() : null,
            pos.x,
            pos.y,
            pos.z,
            cue.getNearRange(),
            cue.getFarRange(),
            cue.getMaxRange(),
            gain,
            pitch,
            source != null ? source.getId() : -1,
            player.getId(),
            SpatialAudio.Category.MECHANICAL.ordinal(),
            null,
            VehicleSettingsCategory.Companion.wireCodeOf(source)
         )
      );
   }

   // $VF: synthetic method
   public static void emitTo$default(ServerPlayer var0, Vec3 var1, SpatialAudio.Cue var2, float var3, float var4, Entity var5, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var3 = 1.0F;
      }

      if ((var6 & 16) != 0) {
         var4 = 1.0F;
      }

      if ((var6 & 32) != 0) {
         var5 = null;
      }

      emitTo(var0, var1, var2, var3, var4, var5);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(
      @NotNull ServerLevel level,
      @NotNull Vec3 pos,
      @NotNull SpatialAudio.Cue cue,
      float gain,
      float pitch,
      @Nullable Entity source,
      @Nullable Entity operator,
      @NotNull SpatialAudio.Category category,
      @Nullable String weapon
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      Intrinsics.checkNotNullParameter(category, "category");
      emit$default(level, pos, cue, gain, pitch, source, operator, category, weapon, 0.0, 512, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(
      @NotNull ServerLevel level,
      @NotNull Vec3 pos,
      @NotNull SpatialAudio.Cue cue,
      float gain,
      float pitch,
      @Nullable Entity source,
      @Nullable Entity operator,
      @NotNull SpatialAudio.Category category
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      Intrinsics.checkNotNullParameter(category, "category");
      emit$default(level, pos, cue, gain, pitch, source, operator, category, null, 0.0, 768, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(
      @NotNull ServerLevel level, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue, float gain, float pitch, @Nullable Entity source, @Nullable Entity operator
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      emit$default(level, pos, cue, gain, pitch, source, operator, null, null, 0.0, 896, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(@NotNull ServerLevel level, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue, float gain, float pitch, @Nullable Entity source) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      emit$default(level, pos, cue, gain, pitch, source, null, null, null, 0.0, 960, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(@NotNull ServerLevel level, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue, float gain, float pitch) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      emit$default(level, pos, cue, gain, pitch, null, null, null, null, 0.0, 992, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(@NotNull ServerLevel level, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue, float gain) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      emit$default(level, pos, cue, gain, 0.0F, null, null, null, null, 0.0, 1008, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void emit(@NotNull ServerLevel level, @NotNull Vec3 pos, @NotNull SpatialAudio.Cue cue) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(cue, "cue");
      emit$default(level, pos, cue, 0.0F, 0.0F, null, null, null, null, 0.0, 1016, null);
   }

      public static enum Category {
      WEAPON(40),
      EXPLOSION(24),
      MECHANICAL(16);

      private final int cap;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Category(int cap) {
         this.cap = cap;
      }

      public final int getCap() {
         return this.cap;
      }

      @NotNull
      public static EnumEntries<SpatialAudio.Category> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final SpatialAudio.Category[] $values() {
         return new SpatialAudio.Category[]{WEAPON, EXPLOSION, MECHANICAL};
      }
   }

      public static final class Cue {
      @Nullable
      private final SoundEvent firstPerson;
      @Nullable
      private final SoundEvent near;
      @Nullable
      private final SoundEvent far;
      @Nullable
      private final SoundEvent veryFar;
      private final float nearRange;
      private final float farRange;
      private final float maxRange;

      public Cue(
         @Nullable SoundEvent firstPerson,
         @Nullable SoundEvent near,
         @Nullable SoundEvent far,
         @Nullable SoundEvent veryFar,
         float nearRange,
         float farRange,
         float maxRange
      ) {
         this.firstPerson = firstPerson;
         this.near = near;
         this.far = far;
         this.veryFar = veryFar;
         this.nearRange = nearRange;
         this.farRange = farRange;
         this.maxRange = maxRange;
      }

      @Nullable
      public final SoundEvent getFirstPerson() {
         return this.firstPerson;
      }

      @Nullable
      public final SoundEvent getNear() {
         return this.near;
      }

      @Nullable
      public final SoundEvent getFar() {
         return this.far;
      }

      @Nullable
      public final SoundEvent getVeryFar() {
         return this.veryFar;
      }

      public final float getNearRange() {
         return this.nearRange;
      }

      public final float getFarRange() {
         return this.farRange;
      }

      public final float getMaxRange() {
         return this.maxRange;
      }

      @Nullable
      public final SoundEvent component1() {
         return this.firstPerson;
      }

      @Nullable
      public final SoundEvent component2() {
         return this.near;
      }

      @Nullable
      public final SoundEvent component3() {
         return this.far;
      }

      @Nullable
      public final SoundEvent component4() {
         return this.veryFar;
      }

      public final float component5() {
         return this.nearRange;
      }

      public final float component6() {
         return this.farRange;
      }

      public final float component7() {
         return this.maxRange;
      }

      @NotNull
      public final SpatialAudio.Cue copy(
         @Nullable SoundEvent firstPerson,
         @Nullable SoundEvent near,
         @Nullable SoundEvent far,
         @Nullable SoundEvent veryFar,
         float nearRange,
         float farRange,
         float maxRange
      ) {
         return new SpatialAudio.Cue(firstPerson, near, far, veryFar, nearRange, farRange, maxRange);
      }

      // $VF: synthetic method
      public static SpatialAudio.Cue copy$default(
         SpatialAudio.Cue var0, SoundEvent var1, SoundEvent var2, SoundEvent var3, SoundEvent var4, float var5, float var6, float var7, int var8, Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.firstPerson;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.near;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.far;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.veryFar;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.nearRange;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.farRange;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.maxRange;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Cue(firstPerson="
            + this.firstPerson
            + ", near="
            + this.near
            + ", far="
            + this.far
            + ", veryFar="
            + this.veryFar
            + ", nearRange="
            + this.nearRange
            + ", farRange="
            + this.farRange
            + ", maxRange="
            + this.maxRange
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.firstPerson == null ? 0 : this.firstPerson.hashCode();
         result = result * 31 + (this.near == null ? 0 : this.near.hashCode());
         result = result * 31 + (this.far == null ? 0 : this.far.hashCode());
         result = result * 31 + (this.veryFar == null ? 0 : this.veryFar.hashCode());
         result = result * 31 + Float.hashCode(this.nearRange);
         result = result * 31 + Float.hashCode(this.farRange);
         return result * 31 + Float.hashCode(this.maxRange);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpatialAudio.Cue var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.firstPerson, var2.firstPerson)) {
            return false;
         } else if (!Intrinsics.areEqual(this.near, var2.near)) {
            return false;
         } else if (!Intrinsics.areEqual(this.far, var2.far)) {
            return false;
         } else if (!Intrinsics.areEqual(this.veryFar, var2.veryFar)) {
            return false;
         } else if (Float.compare(this.nearRange, var2.nearRange) != 0) {
            return false;
         } else {
            return Float.compare(this.farRange, var2.farRange) != 0 ? false : Float.compare(this.maxRange, var2.maxRange) == 0;
         }
      }
   }
}
