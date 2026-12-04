package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehicleStore {
   @NotNull
   public static final FarVehicleStore.Companion Companion = new FarVehicleStore.Companion(null);
   @NotNull
   private final LinkedHashMap<Integer, FarVehicleStore.Entry> entries = new LinkedHashMap<>();
   @Nullable
   private FarVehicleStore.Pending pending;
   @Nullable
   private String session;
   private long sequence = -1L;
   private int rangeBlocks = 2048;
   private long revision;
   public static final int PER_PACKET = 16;
   public static final int MAX_VEHICLES = 256;
   public static final int MAX_PARTS = 16;
   public static final long EXPIRY_TICKS = 60L;
   public static final int MAX_SEGMENTS = 4;
   public static final int BUFFER_INTERVALS = 2;
   private static final double MAX_CLOCK_ADJUSTMENT = 0.125;

   public final int getRangeBlocks() {
      return this.rangeBlocks;
   }

   @NotNull
   public final Collection<FarVehicleStore.Entry> values() {
      Collection var10000 = this.entries.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      return var10000;
   }

   public final long getRevision() {
      return this.revision;
   }

   public final boolean contains(int id) {
      return this.entries.containsKey(id);
   }

   @Nullable
   public final FarVehicleStore.Entry get(int id) {
      return this.entries.get(id);
   }

   public final void clear() {
      this.entries.clear();
      int var1 = this.revision++;
      this.pending = null;
      this.session = null;
      this.sequence = -1L;
   }

   public final void expire(long now) {
      boolean var10000;
      if (this.pending != null) {
         FarVehicleStore.Pending it = this.pending;
         int $i$a$-let-FarVehicleStore$expire$1 = 0;
         var10000 = now - it.getStartedTick() > 60L;
      } else {
         var10000 = false;
      }

      if (var10000) {
         this.pending = null;
      }
   }

   public final boolean accept(
      @NotNull String sessionId,
      long frame,
      long serverTick,
      int interval,
      int range,
      int index,
      int count,
      @NotNull List<FarVehicleSnapshot> snapshots,
      long now
   ) {
      Intrinsics.checkNotNullParameter(sessionId, "sessionId");
      Intrinsics.checkNotNullParameter(snapshots, "snapshots");
      if (sessionId.length() == 36
         && frame >= 0L
         && serverTick >= 0L
         && (2 <= interval ? interval < 21 : false)
         && (64 <= range ? range < 8193 : false)
         && (1 <= count ? count < 17 : false)
         && (0 <= index ? index < count : false)
         && snapshots.size() <= 16) {
         var $this$any$iv = snapshots;
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            label328: {
               for (Object element$iv : $this$any$iv) {
                  FarVehicleSnapshot it = (FarVehicleSnapshot)element$iv;
                  int $i$a$-any-FarVehicleStore$accept$1 = 0;
                  if (!it.valid()) {
                     var10000 = true;
                     break label328;
                  }
               }

               var10000 = false;
            }
         }

         if (!var10000) {
            FarVehicleStore var45 = this;

            try {
               FarVehicleStore $this$accept_u24lambda_u242 = var45;
               int $i$a$-runCatching-FarVehicleStore$accept$2 = 0;
               var49 = Result.constructor-impl(UUID.fromString(sessionId).toString());
            } catch (Throwable var44) {
               var49 = Result.constructor-impl(ResultKt.createFailure(var44));
            }

            if (!Intrinsics.areEqual(Result.isFailure-impl(var49) ? null : var49, sessionId)) {
               return false;
            }

            $this$any$iv = snapshots;
            $i$f$any = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$any$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$any$iv) {
               FarVehicleSnapshot discontinuity = (FarVehicleSnapshot)item$iv$iv;
               int $i$a$-map-FarVehicleStore$accept$3 = 0;
               destination$iv$iv.add(discontinuity.getId());
            }

            if (CollectionsKt.toSet((Iterable & List)destination$iv$iv).size() != snapshots.size()) {
               return false;
            }

            $this$any$iv = snapshots;
            $i$f$any = 0;
            destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$any$iv, 10));
            $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$any$iv) {
               FarVehicleSnapshot var84 = (FarVehicleSnapshot)item$iv$iv;
               int $i$a$-map-FarVehicleStore$accept$4 = 0;
               destination$iv$iv.add(var84.getUuid());
            }

            if (CollectionsKt.toSet((Iterable & List)destination$iv$iv).size() != snapshots.size()) {
               return false;
            }

            if (this.session != null && !Intrinsics.areEqual(this.session, sessionId)) {
               return false;
            }

            if (frame <= this.sequence) {
               return false;
            }

            this.session = sessionId;
            FarVehicleStore.Pending oldPending = this.pending;
            if (oldPending != null && frame < oldPending.getSequence()) {
               return false;
            }

            FarVehicleStore.Pending var109;
            if (oldPending != null ? oldPending.getSequence() == frame : false) {
               var109 = oldPending;
            } else {
               FarVehicleStore.Pending var55 = new FarVehicleStore.Pending(frame, count, now, serverTick, interval, range, null, 64, null);
               $i$f$mapTo = 0;
               this.pending = var55;
               var109 = var55;
            }

            FarVehicleStore.Pending p = var109;
            if (p.getPartCount() == count && p.getServerTick() == serverTick && p.getInterval() == interval && p.getRange() == range) {
               if (p.getParts().containsKey(index)) {
                  return false;
               }

               Map var56 = p.getParts();
               Integer var60 = index;
               Iterable $this$map$iv = snapshots;
               int $i$f$map = 0;
               var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTox = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  FarVehicleSnapshot depleted = (FarVehicleSnapshot)item$iv$iv;
                  int $i$a$-map-FarVehicleStore$accept$5 = 0;
                  destination$iv$ivx.add(
                     FarVehicleSnapshot.copy$default(
                        depleted,
                        0,
                        null,
                        null,
                        0.0,
                        0.0,
                        0.0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0,
                        null,
                        null,
                        null,
                        0.0F,
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        0.0F,
                        0.0F,
                        CollectionsKt.toList(depleted.getFlaps()),
                        CollectionsKt.toList(depleted.getSelectedWeapons()),
                        0.0F,
                        false,
                        false,
                        false,
                        false,
                        null,
                        MapsKt.toMap(depleted.getVisualData()),
                        0L,
                        0,
                        0.0F,
                        0.0F,
                        0.0F,
                        0L,
                        false,
                        -271581185,
                        15,
                        null
                     )
                  );
               }

               List var69 = (List)destination$iv$ivx;
               var56.put(var60, var69);
               if (p.getParts().size() != count) {
                  return false;
               }

               Iterable $this$flatMap$iv = (Iterable)RangesKt.until(0, count);
               $i$f$mapTo = 0;
               var destination$iv$ivxx = new ArrayList();
               int $i$f$flatMapTo = 0;
               Iterator var92 = $this$flatMap$iv.iterator();

               while (var92.hasNext()) {
                  int element$iv$iv = ((IntIterator)var92).nextInt();
                  int $i$a$-flatMap-FarVehicleStore$accept$complete$1 = 0;
                  Iterable list$iv$iv = (Iterable)MapsKt.getValue(p.getParts(), element$iv$iv);
                  CollectionsKt.addAll(destination$iv$ivxx, list$iv$iv);
               }

               List complete = (List)destination$iv$ivxx;
               if (complete.size() <= 256) {
                  Iterable $this$map$ivx = complete;
                  $i$f$mapTo = 0;
                  destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                  int $i$f$mapToxx = 0;

                  for (Object item$iv$iv : $this$map$ivx) {
                     FarVehicleSnapshot var101 = (FarVehicleSnapshot)item$iv$iv;
                     int $i$a$-map-FarVehicleStore$accept$6 = 0;
                     destination$iv$ivxx.add(var101.getId());
                  }

                  if (CollectionsKt.toSet((Iterable & List)destination$iv$ivxx).size() == complete.size()) {
                     Iterable $this$map$ivxx = complete;
                     $i$f$mapTo = 0;
                     destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivxx, 10));
                     int $i$f$mapToxxx = 0;

                     for (Object item$iv$iv : $this$map$ivxx) {
                        FarVehicleSnapshot var102 = (FarVehicleSnapshot)item$iv$iv;
                        int $i$a$-map-FarVehicleStore$accept$7 = 0;
                        destination$iv$ivxx.add(var102.getUuid());
                     }

                     if (CollectionsKt.toSet((Iterable & List)destination$iv$ivxx).size() == complete.size()) {
                        LinkedHashMap next = new LinkedHashMap();

                        for (FarVehicleSnapshot snapshot : complete) {
                           destination$iv$ivxx = this.entries.get(snapshot.getId());
                           boolean discontinuity = destination$iv$ivxx == null
                              || !destination$iv$ivxx.getCurrent().sameIdentity(snapshot)
                              || snapshot.distanceSquared(
                                    destination$iv$ivxx.getCurrent().getX(), destination$iv$ivxx.getCurrent().getY(), destination$iv$ivxx.getCurrent().getZ()
                                 )
                                 > 4096.0
                              || destination$iv$ivxx.getInterval() != interval
                              || serverTick <= destination$iv$ivxx.getSourceTick()
                              || serverTick - destination$iv$ivxx.getSourceTick() > 60L
                              || now - destination$iv$ivxx.getReceivedTick() > 60L;
                           FarVehicleSnapshot var110;
                           if (discontinuity) {
                              var110 = snapshot;
                           } else {
                              Intrinsics.checkNotNull(destination$iv$ivxx);
                              var110 = destination$iv$ivxx.getCurrent();
                           }

                           double delay;
                           label203: {
                              previous = var110;
                              delay = (double)2 * interval;
                              if (!discontinuity) {
                                 Intrinsics.checkNotNull(destination$iv$ivxx);
                                 if (destination$iv$ivxx.getEndTick() < now) {
                                    var10000 = true;
                                    break label203;
                                 }
                              }

                              var10000 = false;
                           }

                           boolean depleted = var10000;
                           double observedOffset = (double)now - serverTick;
                           double var112;
                           if (!discontinuity && !depleted) {
                              Intrinsics.checkNotNull(destination$iv$ivxx);
                              var112 = Math.min(destination$iv$ivxx.getClockOffset$superbwarfare(), observedOffset);
                           } else {
                              var112 = observedOffset;
                           }

                           double offset = var112;
                           double var113;
                           if (discontinuity) {
                              var113 = now + delay;
                           } else {
                              Intrinsics.checkNotNull(destination$iv$ivxx);
                              var113 = Math.max(destination$iv$ivxx.getEndTick(), (double)now);
                           }

                           double start = var113;
                           double var114;
                           if (discontinuity) {
                              var114 = 0.0;
                           } else {
                              Intrinsics.checkNotNull(destination$iv$ivxx);
                              var114 = serverTick - destination$iv$ivxx.getSourceTick();
                           }

                           double span = var114;
                           double expectedEnd = start + span;
                           double correction = !discontinuity && !depleted
                              ? RangesKt.coerceIn(serverTick + offset + delay - expectedEnd, -span * 0.125, span * 0.125)
                              : 0.0;
                           ArrayList earlier = new ArrayList(4);
                           FarVehicleSnapshot segmentPrevious = previous;
                           double segmentStart = start;
                           if (!discontinuity) {
                              Intrinsics.checkNotNull(destination$iv$ivxx);

                              for (FarVehicleStore.Entry entry : destination$iv$ivxx.getEarlierSegments$superbwarfare()) {
                                 if (entry.getEndTick() > now) {
                                    earlier.add(entry);
                                 }
                              }

                              if (destination$iv$ivxx.getEndTick() > now) {
                                 earlier.add(
                                    FarVehicleStore.Entry.copy$default(
                                       destination$iv$ivxx, null, null, null, null, 0L, 0, 0L, 0.0, 0.0, 0.0, CollectionsKt.emptyList(), 1023, null
                                    )
                                 );
                              }

                              if (earlier.size() == 4) {
                                 Object var115 = earlier.remove(CollectionsKt.getLastIndex(earlier));
                                 Intrinsics.checkNotNullExpressionValue(var115, "removeAt(...)");
                                 FarVehicleStore.Entry future = (FarVehicleStore.Entry)var115;
                                 segmentPrevious = future.getPrevious();
                                 segmentStart = future.getStartTick();
                              }
                           }

                           Map var116 = next;
                           Integer var10001 = snapshot.getId();
                           VehiclePoseSnapshot var10006 = VehiclePoseSnapshot.Companion.decode(segmentPrevious.getPose());
                           Intrinsics.checkNotNull(var10006);
                           VehiclePoseSnapshot var10007 = VehiclePoseSnapshot.Companion.decode(snapshot.getPose());
                           Intrinsics.checkNotNull(var10007);
                           var116.put(
                              var10001,
                              new FarVehicleStore.Entry(
                                 segmentPrevious,
                                 snapshot,
                                 var10006,
                                 var10007,
                                 now,
                                 interval,
                                 serverTick,
                                 segmentStart,
                                 expectedEnd + correction,
                                 offset,
                                 CollectionsKt.toList(earlier)
                              )
                           );
                        }

                        this.entries.clear();
                        this.entries.putAll(next);
                        $i$f$mapTo = this.revision++;
                        this.rangeBlocks = range;
                        this.sequence = frame;
                        this.pending = null;
                        return true;
                     }
                  }
               }

               this.pending = null;
               return false;
            }

            return false;
         }
      }

      return false;
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final FarVehicleStore.Entry segment(@NotNull FarVehicleStore.Entry entry, double tick) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         int index = 0;

         while (index < entry.getEarlierSegments$superbwarfare().size()) {
            FarVehicleStore.Entry earlier = entry.getEarlierSegments$superbwarfare().get(index++);
            if (tick <= earlier.getEndTick()) {
               return earlier;
            }
         }

         return entry;
      }

      public final float alpha(@NotNull FarVehicleStore.Entry entry, double tick) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         return !Double.isInfinite(tick) && !Double.isNaN(tick) && !(entry.getEndTick() <= entry.getStartTick())
            ? RangesKt.coerceIn((float)((tick - entry.getStartTick()) / (entry.getEndTick() - entry.getStartTick())), 0.0F, 1.0F)
            : 1.0F;
      }

      @Nullable
      public final FarFixedWingVisualState fixedWingControls(@NotNull FarVehicleStore.Entry entry, @NotNull FarVehicleStore.Entry segment, float alpha) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         Intrinsics.checkNotNullParameter(segment, "segment");
         FarFixedWingVisualState var10000 = entry.getCurrentFixedWingControls();
         if (var10000 == null) {
            return null;
         } else {
            FarFixedWingVisualState latest = var10000;
            var10000 = segment.getCurrentFixedWingControls();
            if (var10000 == null) {
               return null;
            } else {
               FarFixedWingVisualState sampled = var10000;
               return latest.getServerTick() >= sampled.getServerTick() && latest.getSequence() - sampled.getSequence() >= 0
                  ? FarFixedWingVisualState.Companion.interpolate(segment.getPreviousFixedWingControls(), sampled, alpha)
                  : latest;
            }
         }
      }

      @JvmOverloads
      @NotNull
      public final FarVehicleSnapshot interpolate(@NotNull FarVehicleStore.Entry entry, float alpha, @NotNull FarVehicleSnapshot latest) {
         float a;
         FarVehicleSnapshot old;
         FarVehicleSnapshot value;
         VehicleRenderPartSnapshot p;
         VehicleRenderPartSnapshot q;
         RunningGearRenderState g;
         RunningGearRenderState h;
         float var10000;
         label54: {
            Intrinsics.checkNotNullParameter(entry, "entry");
            Intrinsics.checkNotNullParameter(latest, "latest");
            a = RangesKt.coerceIn(alpha, 0.0F, 1.0F);
            old = entry.getPrevious();
            value = entry.getCurrent();
            p = old.getParts();
            q = value.getParts();
            g = old.getRunningGear();
            h = value.getRunningGear();
            float var12 = old.getPropeller();
            if (0.0F <= var12 ? var12 <= 360.0F : false) {
               var12 = value.getPropeller();
               if ((0.0F <= var12 ? var12 <= 360.0F : false) && value.getPropeller() - old.getPropeller() < -180.0F) {
                  var10000 = Mth.positiveModulo(interpolate$linear(a, old.getPropeller(), value.getPropeller() + 360.0F), 360.0F);
                  break label54;
               }
            }

            var10000 = interpolate$linear(a, old.getPropeller(), value.getPropeller());
         }

         float propeller = var10000;
         double var37 = Mth.lerp(a, old.getX(), value.getX());
         double var14 = Mth.lerp(a, old.getY(), value.getY());
         double var16 = Mth.lerp(a, old.getZ(), value.getZ());
         float var18 = interpolate$angle(a, old.getYaw(), value.getYaw());
         float var19 = interpolate$angle(a, old.getPitch(), value.getPitch());
         float var20 = interpolate$angle(a, old.getRoll(), value.getRoll());
         float var21 = interpolate$linear(a, old.getGear(), value.getGear());
         Iterable $this$mapIndexed$iv = value.getFlaps();
         int $i$f$mapIndexed = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var31 = index$iv$iv++;
            if (var31 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            float f = ((Number)item$iv$iv).floatValue();
            int $i$a$-mapIndexed-FarVehicleStore$Companion$interpolate$1 = 0;
            destination$iv$iv.add(interpolate$linear(a, old.getFlaps().get(var31).floatValue(), f));
         }

         List var22 = (List)destination$iv$iv;
         VehicleRenderPartSnapshot var38 = VehicleRenderPartSnapshot.copy$default(
            latest.getParts(),
            interpolate$angle(a, p.getInterpolatedHullYawDegrees(), q.getInterpolatedHullYawDegrees()),
            interpolate$angle(a, p.getHullPitchDegrees(), q.getHullPitchDegrees()),
            interpolate$angle(a, p.getHullRollDegrees(), q.getHullRollDegrees()),
            interpolate$angle(a, p.getTurretWorldYawDegrees(), q.getTurretWorldYawDegrees()),
            interpolate$linear(a, p.getTurretPitchDegrees(), q.getTurretPitchDegrees()),
            interpolate$angle(a, p.getTurretYawFromRenderedHullDegrees(), q.getTurretYawFromRenderedHullDegrees()),
            interpolate$linear(a, p.getBarrelPitchDegrees(), q.getBarrelPitchDegrees()),
            interpolate$angle(a, p.getStationYawRelativeToTurretDegrees(), q.getStationYawRelativeToTurretDegrees()),
            interpolate$angle(a, p.getStationYawFromRenderedHullDegrees(), q.getStationYawFromRenderedHullDegrees()),
            interpolate$linear(a, p.getStationPitchDegrees(), q.getStationPitchDegrees()),
            interpolate$linear(a, p.getStationPitchRadians(), q.getStationPitchRadians()),
            latest.getParts().getAgs30PitchDegrees() == null
               ? null
               : (
                  p.getAgs30PitchDegrees() != null && q.getAgs30PitchDegrees() != null
                     ? interpolate$linear(a, p.getAgs30PitchDegrees(), q.getAgs30PitchDegrees())
                     : q.getAgs30PitchDegrees()
               ),
            interpolate$linear(a, p.getRecoilShake(), q.getRecoilShake()),
            0,
            0.0F,
            false,
            false,
            false,
            253952,
            null
         );
         RunningGearRenderState var39 = RunningGearRenderState.copy$default(
            latest.getRunningGear(),
            interpolate$linear(a, g.getLeftWheelRotation(), h.getLeftWheelRotation()),
            interpolate$linear(a, g.getRightWheelRotation(), h.getRightWheelRotation()),
            interpolate$linear(a, g.getLeftTrackPhase(), h.getLeftTrackPhase()),
            interpolate$linear(a, g.getRightTrackPhase(), h.getRightTrackPhase()),
            interpolate$linear(a, g.getRudderRotation(), h.getRudderRotation()),
            0,
            32,
            null
         );
         return FarVehicleSnapshot.copy$default(
            latest,
            0,
            null,
            null,
            var37,
            var14,
            var16,
            var18,
            var19,
            var20,
            0,
            null,
            var38,
            var39,
            0.0F,
            0.0,
            0.0,
            0.0,
            0.0,
            propeller,
            var21,
            var22,
            null,
            0.0F,
            false,
            false,
            false,
            false,
            null,
            null,
            0L,
            0,
            0.0F,
            0.0F,
            0.0F,
            0L,
            false,
            -1841657,
            15,
            null
         );
      }

      // $VF: synthetic method
      public static FarVehicleSnapshot interpolate$default(
         FarVehicleStore.Companion var0, FarVehicleStore.Entry var1, float var2, FarVehicleSnapshot var3, int var4, Object var5
      ) {
         if ((var4 & 4) != 0) {
            var3 = var1.getCurrent();
         }

         return var0.interpolate(var1, var2, var3);
      }

      @JvmOverloads
      @NotNull
      public final FarVehicleSnapshot interpolate(@NotNull FarVehicleStore.Entry entry, float alpha) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         return interpolate$default(this, entry, alpha, null, 4, null);
      }

      private static final float interpolate$linear(float a, float x, float y) {
         return Mth.lerp(a, x, y);
      }

      private static final float interpolate$angle(float a, float x, float y) {
         return Mth.rotLerp(a, x, y);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Entry {
      @NotNull
      private final FarVehicleSnapshot previous;
      @NotNull
      private final FarVehicleSnapshot current;
      @NotNull
      private final VehiclePoseSnapshot previousPose;
      @NotNull
      private final VehiclePoseSnapshot currentPose;
      private final long receivedTick;
      private final int interval;
      private final long sourceTick;
      private final double startTick;
      private final double endTick;
      private final double clockOffset;
      @NotNull
      private final List<FarVehicleStore.Entry> earlierSegments;
      @Nullable
      private final FarFixedWingVisualState previousFixedWingControls;
      @Nullable
      private final FarFixedWingVisualState currentFixedWingControls;

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick,
         double startTick,
         double endTick,
         double clockOffset,
         @NotNull List<FarVehicleStore.Entry> earlierSegments
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         Intrinsics.checkNotNullParameter(earlierSegments, "earlierSegments");
         super();
         this.previous = previous;
         this.current = current;
         this.previousPose = previousPose;
         this.currentPose = currentPose;
         this.receivedTick = receivedTick;
         this.interval = interval;
         this.sourceTick = sourceTick;
         this.startTick = startTick;
         this.endTick = endTick;
         this.clockOffset = clockOffset;
         this.earlierSegments = earlierSegments;
         this.previousFixedWingControls = this.previous.getWreck()
            ? null
            : FarFixedWingVisualState.Companion.decode(this.previous.getVisualData().get("sbw.fixed_wing_controls_v1"));
         this.currentFixedWingControls = this.current.getWreck()
            ? null
            : FarFixedWingVisualState.Companion.decode(this.current.getVisualData().get("sbw.fixed_wing_controls_v1"));
      }

      // $VF: synthetic method
      public Entry(
         FarVehicleSnapshot var1,
         FarVehicleSnapshot var2,
         VehiclePoseSnapshot var3,
         VehiclePoseSnapshot var4,
         long var5,
         int var7,
         long var8,
         double var10,
         double var12,
         double var14,
         List var16,
         int var17,
         DefaultConstructorMarker var18
      ) {
         if ((var17 & 64) != 0) {
            var8 = 0L;
         }

         if ((var17 & 128) != 0) {
            var10 = var5;
         }

         if ((var17 & 256) != 0) {
            var12 = (double)var5 + var7;
         }

         if ((var17 & 512) != 0) {
            var14 = 0.0;
         }

         if ((var17 & 1024) != 0) {
            var16 = CollectionsKt.emptyList();
         }

         this(var1, var2, var3, var4, var5, var7, var8, var10, var12, var14, var16);
      }

      @NotNull
      public final FarVehicleSnapshot getPrevious() {
         return this.previous;
      }

      @NotNull
      public final FarVehicleSnapshot getCurrent() {
         return this.current;
      }

      @NotNull
      public final VehiclePoseSnapshot getPreviousPose() {
         return this.previousPose;
      }

      @NotNull
      public final VehiclePoseSnapshot getCurrentPose() {
         return this.currentPose;
      }

      public final long getReceivedTick() {
         return this.receivedTick;
      }

      public final int getInterval() {
         return this.interval;
      }

      public final long getSourceTick() {
         return this.sourceTick;
      }

      public final double getStartTick() {
         return this.startTick;
      }

      public final double getEndTick() {
         return this.endTick;
      }

      public final double getClockOffset$superbwarfare() {
         return this.clockOffset;
      }

      @NotNull
      public final List<FarVehicleStore.Entry> getEarlierSegments$superbwarfare() {
         return this.earlierSegments;
      }

      @Nullable
      public final FarFixedWingVisualState getPreviousFixedWingControls() {
         return this.previousFixedWingControls;
      }

      @Nullable
      public final FarFixedWingVisualState getCurrentFixedWingControls() {
         return this.currentFixedWingControls;
      }

      @NotNull
      public final FarVehicleSnapshot component1() {
         return this.previous;
      }

      @NotNull
      public final FarVehicleSnapshot component2() {
         return this.current;
      }

      @NotNull
      public final VehiclePoseSnapshot component3() {
         return this.previousPose;
      }

      @NotNull
      public final VehiclePoseSnapshot component4() {
         return this.currentPose;
      }

      public final long component5() {
         return this.receivedTick;
      }

      public final int component6() {
         return this.interval;
      }

      public final long component7() {
         return this.sourceTick;
      }

      public final double component8() {
         return this.startTick;
      }

      public final double component9() {
         return this.endTick;
      }

      public final double component10$superbwarfare() {
         return this.clockOffset;
      }

      @NotNull
      public final List<FarVehicleStore.Entry> component11$superbwarfare() {
         return this.earlierSegments;
      }

      @NotNull
      public final FarVehicleStore.Entry copy(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick,
         double startTick,
         double endTick,
         double clockOffset,
         @NotNull List<FarVehicleStore.Entry> earlierSegments
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         Intrinsics.checkNotNullParameter(earlierSegments, "earlierSegments");
         return new FarVehicleStore.Entry(
            previous, current, previousPose, currentPose, receivedTick, interval, sourceTick, startTick, endTick, clockOffset, earlierSegments
         );
      }

      // $VF: synthetic method
      public static FarVehicleStore.Entry copy$default(
         FarVehicleStore.Entry var0,
         FarVehicleSnapshot var1,
         FarVehicleSnapshot var2,
         VehiclePoseSnapshot var3,
         VehiclePoseSnapshot var4,
         long var5,
         int var7,
         long var8,
         double var10,
         double var12,
         double var14,
         List var16,
         int var17,
         Object var18
      ) {
         if ((var17 & 1) != 0) {
            var1 = var0.previous;
         }

         if ((var17 & 2) != 0) {
            var2 = var0.current;
         }

         if ((var17 & 4) != 0) {
            var3 = var0.previousPose;
         }

         if ((var17 & 8) != 0) {
            var4 = var0.currentPose;
         }

         if ((var17 & 16) != 0) {
            var5 = var0.receivedTick;
         }

         if ((var17 & 32) != 0) {
            var7 = var0.interval;
         }

         if ((var17 & 64) != 0) {
            var8 = var0.sourceTick;
         }

         if ((var17 & 128) != 0) {
            var10 = var0.startTick;
         }

         if ((var17 & 256) != 0) {
            var12 = var0.endTick;
         }

         if ((var17 & 512) != 0) {
            var14 = var0.clockOffset;
         }

         if ((var17 & 1024) != 0) {
            var16 = var0.earlierSegments;
         }

         return var0.copy(var1, var2, var3, var4, var5, var7, var8, var10, var12, var14, var16);
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(previous="
            + this.previous
            + ", current="
            + this.current
            + ", previousPose="
            + this.previousPose
            + ", currentPose="
            + this.currentPose
            + ", receivedTick="
            + this.receivedTick
            + ", interval="
            + this.interval
            + ", sourceTick="
            + this.sourceTick
            + ", startTick="
            + this.startTick
            + ", endTick="
            + this.endTick
            + ", clockOffset="
            + this.clockOffset
            + ", earlierSegments="
            + this.earlierSegments
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.previous.hashCode();
         result = result * 31 + this.current.hashCode();
         result = result * 31 + this.previousPose.hashCode();
         result = result * 31 + this.currentPose.hashCode();
         result = result * 31 + Long.hashCode(this.receivedTick);
         result = result * 31 + Integer.hashCode(this.interval);
         result = result * 31 + Long.hashCode(this.sourceTick);
         result = result * 31 + Double.hashCode(this.startTick);
         result = result * 31 + Double.hashCode(this.endTick);
         result = result * 31 + Double.hashCode(this.clockOffset);
         return result * 31 + this.earlierSegments.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleStore.Entry var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.previous, var2.previous)) {
            return false;
         } else if (!Intrinsics.areEqual(this.current, var2.current)) {
            return false;
         } else if (!Intrinsics.areEqual(this.previousPose, var2.previousPose)) {
            return false;
         } else if (!Intrinsics.areEqual(this.currentPose, var2.currentPose)) {
            return false;
         } else if (this.receivedTick != var2.receivedTick) {
            return false;
         } else if (this.interval != var2.interval) {
            return false;
         } else if (this.sourceTick != var2.sourceTick) {
            return false;
         } else if (Double.compare(this.startTick, var2.startTick) != 0) {
            return false;
         } else if (Double.compare(this.endTick, var2.endTick) != 0) {
            return false;
         } else {
            return Double.compare(this.clockOffset, var2.clockOffset) != 0 ? false : Intrinsics.areEqual(this.earlierSegments, var2.earlierSegments);
         }
      }

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick,
         double startTick,
         double endTick,
         double clockOffset
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         this(previous, current, previousPose, currentPose, receivedTick, interval, sourceTick, startTick, endTick, clockOffset, null, 1024, null);
      }

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick,
         double startTick,
         double endTick
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         this(previous, current, previousPose, currentPose, receivedTick, interval, sourceTick, startTick, endTick, 0.0, null, 1536, null);
      }

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick,
         double startTick
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         this(previous, current, previousPose, currentPose, receivedTick, interval, sourceTick, startTick, 0.0, 0.0, null, 1792, null);
      }

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval,
         long sourceTick
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         this(previous, current, previousPose, currentPose, receivedTick, interval, sourceTick, 0.0, 0.0, 0.0, null, 1920, null);
      }

      @JvmOverloads
      public Entry(
         @NotNull FarVehicleSnapshot previous,
         @NotNull FarVehicleSnapshot current,
         @NotNull VehiclePoseSnapshot previousPose,
         @NotNull VehiclePoseSnapshot currentPose,
         long receivedTick,
         int interval
      ) {
         Intrinsics.checkNotNullParameter(previous, "previous");
         Intrinsics.checkNotNullParameter(current, "current");
         Intrinsics.checkNotNullParameter(previousPose, "previousPose");
         Intrinsics.checkNotNullParameter(currentPose, "currentPose");
         this(previous, current, previousPose, currentPose, receivedTick, interval, 0L, 0.0, 0.0, 0.0, null, 1984, null);
      }
   }

      private static final class Pending {
      private final long sequence;
      private final int partCount;
      private final long startedTick;
      private final long serverTick;
      private final int interval;
      private final int range;
      @NotNull
      private final Map<Integer, List<FarVehicleSnapshot>> parts;

      public Pending(
         long sequence, int partCount, long startedTick, long serverTick, int interval, int range, @NotNull Map<Integer, List<FarVehicleSnapshot>> parts
      ) {
         Intrinsics.checkNotNullParameter(parts, "parts");
         super();
         this.sequence = sequence;
         this.partCount = partCount;
         this.startedTick = startedTick;
         this.serverTick = serverTick;
         this.interval = interval;
         this.range = range;
         this.parts = parts;
      }

      // $VF: synthetic method
      public Pending(long var1, int var3, long var4, long var6, int var8, int var9, Map var10, int var11, DefaultConstructorMarker var12) {
         if ((var11 & 64) != 0) {
            var10 = new HashMap();
         }

         this(var1, var3, var4, var6, var8, var9, var10);
      }

      public final long getSequence() {
         return this.sequence;
      }

      public final int getPartCount() {
         return this.partCount;
      }

      public final long getStartedTick() {
         return this.startedTick;
      }

      public final long getServerTick() {
         return this.serverTick;
      }

      public final int getInterval() {
         return this.interval;
      }

      public final int getRange() {
         return this.range;
      }

      @NotNull
      public final Map<Integer, List<FarVehicleSnapshot>> getParts() {
         return this.parts;
      }

      public final long component1() {
         return this.sequence;
      }

      public final int component2() {
         return this.partCount;
      }

      public final long component3() {
         return this.startedTick;
      }

      public final long component4() {
         return this.serverTick;
      }

      public final int component5() {
         return this.interval;
      }

      public final int component6() {
         return this.range;
      }

      @NotNull
      public final Map<Integer, List<FarVehicleSnapshot>> component7() {
         return this.parts;
      }

      @NotNull
      public final FarVehicleStore.Pending copy(
         long sequence, int partCount, long startedTick, long serverTick, int interval, int range, @NotNull Map<Integer, List<FarVehicleSnapshot>> parts
      ) {
         Intrinsics.checkNotNullParameter(parts, "parts");
         return new FarVehicleStore.Pending(sequence, partCount, startedTick, serverTick, interval, range, parts);
      }

      // $VF: synthetic method
      public static FarVehicleStore.Pending copy$default(
         FarVehicleStore.Pending var0, long var1, int var3, long var4, long var6, int var8, int var9, Map var10, int var11, Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.sequence;
         }

         if ((var11 & 2) != 0) {
            var3 = var0.partCount;
         }

         if ((var11 & 4) != 0) {
            var4 = var0.startedTick;
         }

         if ((var11 & 8) != 0) {
            var6 = var0.serverTick;
         }

         if ((var11 & 16) != 0) {
            var8 = var0.interval;
         }

         if ((var11 & 32) != 0) {
            var9 = var0.range;
         }

         if ((var11 & 64) != 0) {
            var10 = var0.parts;
         }

         return var0.copy(var1, var3, var4, var6, var8, var9, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "Pending(sequence="
            + this.sequence
            + ", partCount="
            + this.partCount
            + ", startedTick="
            + this.startedTick
            + ", serverTick="
            + this.serverTick
            + ", interval="
            + this.interval
            + ", range="
            + this.range
            + ", parts="
            + this.parts
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.sequence);
         result = result * 31 + Integer.hashCode(this.partCount);
         result = result * 31 + Long.hashCode(this.startedTick);
         result = result * 31 + Long.hashCode(this.serverTick);
         result = result * 31 + Integer.hashCode(this.interval);
         result = result * 31 + Integer.hashCode(this.range);
         return result * 31 + this.parts.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleStore.Pending var2)) {
            return false;
         } else if (this.sequence != var2.sequence) {
            return false;
         } else if (this.partCount != var2.partCount) {
            return false;
         } else if (this.startedTick != var2.startedTick) {
            return false;
         } else if (this.serverTick != var2.serverTick) {
            return false;
         } else if (this.interval != var2.interval) {
            return false;
         } else {
            return this.range != var2.range ? false : Intrinsics.areEqual(this.parts, var2.parts);
         }
      }
   }
}
