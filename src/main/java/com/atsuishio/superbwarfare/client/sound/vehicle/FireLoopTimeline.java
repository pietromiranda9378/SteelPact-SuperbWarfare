package com.atsuishio.superbwarfare.client.sound.vehicle;

import java.util.ArrayList;
import java.util.List;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FireLoopTimeline {
   @NotNull
   public static final FireLoopTimeline.Companion Companion = new FireLoopTimeline.Companion(null);
   private final int startTicks;
   private final int releaseGraceTicks;
   private long startAt;
   private long loopAt;
   private long stopAt;
   private boolean started;
   private boolean looping;
   private boolean wasFiring;
   public static final int RELEASE_GRACE_TICKS = 2;
   public static final double JOIN_OVERLAP_MILLIS = 35.0;

   public FireLoopTimeline(int startTicks, int releaseGraceTicks) {
      this.startTicks = startTicks;
      this.releaseGraceTicks = releaseGraceTicks;
      this.startAt = Long.MAX_VALUE;
      this.loopAt = Long.MAX_VALUE;
      this.stopAt = Long.MAX_VALUE;
   }

   // $VF: synthetic method
   public FireLoopTimeline(int var1, int var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 2) != 0) {
         var2 = 2;
      }

      this(var1, var2);
   }

   @NotNull
   public final List<FireLoopTimeline.Cue> tick(boolean firing, long now, int lag, int joinTicks) {
      if (firing && !this.wasFiring) {
         if (!this.started && this.startAt == Long.MAX_VALUE) {
            this.startAt = now + lag;
         } else {
            this.stopAt = Long.MAX_VALUE;
         }
      } else if (!firing && this.wasFiring) {
         this.stopAt = now + lag + this.releaseGraceTicks;
      }

      this.wasFiring = firing;
      ArrayList cues = new ArrayList(2);
      if (!this.started && now >= this.startAt) {
         this.started = true;
         this.loopAt = this.startAt + RangesKt.coerceIn(joinTicks, 0, this.startTicks);
         cues.add(FireLoopTimeline.Cue.START);
      }

      if (now >= this.stopAt) {
         cues.add(FireLoopTimeline.Cue.STOP);
         this.started = false;
         this.looping = false;
         this.startAt = Long.MAX_VALUE;
         this.loopAt = Long.MAX_VALUE;
         this.stopAt = Long.MAX_VALUE;
      } else if (this.started && !this.looping && now >= this.loopAt) {
         this.looping = true;
         cues.add(FireLoopTimeline.Cue.LOOP);
      }

      return cues;
   }

   // $VF: synthetic method
   public static List tick$default(FireLoopTimeline var0, boolean var1, long var2, int var4, int var5, int var6, Object var7) {
      if ((var6 & 8) != 0) {
         var5 = var0.startTicks;
      }

      return var0.tick(var1, var2, var4, var5);
   }

   public final boolean getActive() {
      return this.wasFiring || this.startAt != Long.MAX_VALUE;
   }

   @JvmStatic
   public static final int joinTicks(int startTicks, @Nullable Double clipMillis) {
      return Companion.joinTicks(startTicks, clipMillis);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final int joinTicks(int startTicks, @Nullable Double clipMillis) {
         if (clipMillis != null) {
            double fit = clipMillis;
            if (!Double.isInfinite(fit) && !Double.isNaN(fit)) {
               int fitx = (int)Math.floor((clipMillis - 35.0) / 50.0);
               return RangesKt.coerceIn(fitx, 0, Math.max(startTicks, 0));
            }
         }

         return startTicks;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static enum Cue {
      START,
      LOOP,
      STOP;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<FireLoopTimeline.Cue> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final FireLoopTimeline.Cue[] $values() {
         return new FireLoopTimeline.Cue[]{START, LOOP, STOP};
      }
   }
}
