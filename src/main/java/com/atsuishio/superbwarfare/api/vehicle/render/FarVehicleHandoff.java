package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehicleHandoff {
   @NotNull
   public static final FarVehicleHandoff.Companion Companion = new FarVehicleHandoff.Companion(null);
   @NotNull
   private final LinkedHashMap<UUID, FarVehicleHandoff.State> states = new LinkedHashMap<>(16, 0.75F, true);
   public static final double BLEND_TICKS = 6.0;
   private static final double MAX_CORRECTION_SQUARED = 64.0;
   private static final double LEGACY_POSITION_TICKS = 10.0;

   public final int getSize$superbwarfare() {
      return this.states.size();
   }

   public final void clear() {
      this.states.clear();
   }

   public final void forget(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.states.remove(id);
   }

   @NotNull
   public final VehicleChassisPresentation sample(
      @NotNull UUID id,
      @NotNull String identity,
      boolean copy,
      double tick,
      @NotNull VehicleChassisPresentation input,
      @Nullable FarVehicleHandoff.ClockOverlap overlap
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(identity, "identity");
      Intrinsics.checkNotNullParameter(input, "input");
      if (!Double.isInfinite(tick) && !Double.isNaN(tick) && this.finite(input.getAnchor())) {
         float _initYaw = input.getChassisYawDegrees();
         if (!Float.isInfinite(_initYaw) && !Float.isNaN(_initYaw)) {
            Vec3 var37 = null;
            FarVehicleHandoff.State var10000 = this.states.get(id);
            if (var10000 != null) {
               FarVehicleHandoff.State yawOffset = var10000;
               int $i$a$_takeIf_FarVehicleHandoff$sample$old$1 = 0;
               var10000 = Intrinsics.areEqual(yawOffset.getIdentity(), identity)
                     && tick >= yawOffset.getTick()
                     && tick - yawOffset.getTick() <= 2.0
                     && input.getMode() != VehicleChassisPresentation.Mode.DISCONTINUITY
                  ? yawOffset
                  : null;
            } else {
               var10000 = null;
            }

            FarVehicleHandoff.State old = null;
            label161: {
               old = var10000;
               if (old != null) {
                  var37 = old.getOffset();
                  if (var37 != null) {
                     break label161;
                  }
               }

               var37 = Vec3.ZERO;
            }

            Vec3 offset = var37;
            float yawOffset = old != null ? old.getYawOffset() : 0.0F;
            double started = old != null ? old.getStarted() : Double.NEGATIVE_INFINITY;
            if (old != null && old.getCopy() != copy) {
               boolean var40 = false;
               Vec3 var39 = null;
               Vec3 correction;
               float angle;
               FarVehicleHandoff.ClockOverlap incoming;
               label151: {
                  Vec3 expected = old.getAnchor().add(old.getVelocity().scale(RangesKt.coerceAtMost(tick - old.getTick(), 1.0)));
                  correction = expected.subtract(input.getAnchor());
                  angle = Mth.wrapDegrees(old.getYaw() - input.getChassisYawDegrees());
                  incoming = copy ? old.getOverlap() : null;
                  if (incoming != null) {
                     Vec3 var38 = incoming.getFarAnchor();
                     if (var38 != null) {
                        var39 = var38.add(old.getVelocity().scale(RangesKt.coerceAtMost(tick - old.getTick(), 1.0)));
                        break label151;
                     }
                  }

                  var39 = null;
               }

               label197: {
                  Vec3 incomingExpected = var39;
                  label144:
                  if (!(correction.lengthSqr() <= 64.0)) {
                     if (incoming != null && incomingExpected != null && incomingExpected.distanceToSqr(input.getAnchor()) <= 64.0) {
                        Intrinsics.checkNotNull(correction);
                        if (this.explainedByLegacyClock(correction, old.getVelocity())
                           && Math.abs(Mth.wrapDegrees(incoming.getFarYaw() - input.getChassisYawDegrees())) <= 45.0F) {
                           break label144;
                        }
                     }

                     var40 = false;
                     break label197;
                  }

                  var40 = true;
               }

               boolean bounded = var40;
               if (bounded && Math.abs(angle) <= 45.0F) {
                  offset = correction;
                  yawOffset = angle;
                  started = tick;
               } else {
                  offset = Vec3.ZERO;
                  yawOffset = 0.0F;
               }
            }

            double progress = RangesKt.coerceIn((tick - started) / 6.0, 0.0, 1.0);
            double weight = 1.0 - progress * progress * (3.0 - 2.0 * progress);
            Vec3 anchor = input.getAnchor().add(offset.scale(weight));
            float yaw = input.getChassisYawDegrees() + yawOffset * (float)weight;
            double dt = old == null ? 0.0 : tick - old.getTick();
            Vec3 var41;
            if (old != null && dt > 1.0E-6) {
               Vec3 it = anchor.subtract(old.getAnchor()).scale(1.0 / dt);
               int $i$a$_let_FarVehicleHandoff$sample$velocity$1 = 0;
               var41 = it.lengthSqr() <= 64.0 ? it : Vec3.ZERO;
            } else {
               label202: {
                  if (old != null) {
                     var41 = old.getVelocity();
                     if (var41 != null) {
                        break label202;
                     }
                  }

                  var41 = Vec3.ZERO;
               }
            }

            Vec3 velocity = var41;
            FarVehicleHandoff.ClockOverlap var43;
            if (overlap != null) {
               boolean var42 = false;
               label118: {
                  int $i$a$_takeIf_FarVehicleHandoff$sample$admittedOverlap$1 = 0;
                  if (!copy && input.getMode() == VehicleChassisPresentation.Mode.LEGACY && this.finite(overlap.getFarAnchor())) {
                     float var26 = overlap.getFarYaw();
                     if (!Float.isInfinite(var26)
                        && !Float.isNaN(var26)
                        && this.finite(overlap.getFarAuthority())
                        && this.finite(overlap.getTrackedAuthority())
                        && overlap.getFarAuthority().distanceToSqr(overlap.getTrackedAuthority()) <= 64.0) {
                        var42 = true;
                        break label118;
                     }
                  }

                  var42 = false;
               }

               var43 = var42 ? overlap : null;
            } else {
               var43 = null;
            }

            FarVehicleHandoff.ClockOverlap admittedOverlap = var43;
            Map var33 = this.states;
            Intrinsics.checkNotNull(anchor);
            Intrinsics.checkNotNull(velocity);
            Intrinsics.checkNotNull(offset);
            FarVehicleHandoff.State var34 = new FarVehicleHandoff.State(
               identity, copy, tick, anchor, yaw, velocity, offset, yawOffset, started, admittedOverlap
            );
            var33.put(id, var34);

            while (this.states.size() > 256) {
               LinkedHashMap var44 = this.states;
               Set var10001 = this.states.keySet();
               Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
               var44.remove(CollectionsKt.first(var10001));
            }

            VehiclePoseSnapshot var35 = (input.getPose()).copy(input.getPose().getSequence(), input.getPose().getServerTick(), yaw, input.getPose().getBasePitchDegrees(), input.getPose().getBaseRollDegrees(), input.getPose().getPitchDegrees(), input.getPose().getRollDegrees(), input.getPose().getGroundBias(), input.getPose().getCollisionStepOffset(), input.getPose().getCollisionStepVelocity(), anchor);
            return input.copy(var35, anchor, yaw, input.getPresentationServerTick(), input.getAlpha(), input.getLowerSequence(), input.getUpperSequence(), input.getBufferDepth(), input.getMode(), input.getLocalHorizontalCorrection(), input.getLocalComposedYCorrection(), input.getLocalYawCorrection());
         }
      }

      this.forget(id);
      return input;
   }

   // $VF: synthetic method
   public static VehicleChassisPresentation sample$default(
      FarVehicleHandoff var0,
      UUID var1,
      String var2,
      boolean var3,
      double var4,
      VehicleChassisPresentation var6,
      FarVehicleHandoff.ClockOverlap var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 32) != 0) {
         var7 = null;
      }

      return var0.sample(var1, var2, var3, var4, var6, var7);
   }

   private final boolean explainedByLegacyClock(Vec3 correction, Vec3 velocity) {
      double speedSquared = velocity.lengthSqr();
      double phaseTicks = speedSquared > 1.0E-6 ? correction.dot(velocity) / speedSquared : 0.0;
      Vec3 measuredPhase = velocity.scale(RangesKt.coerceIn(phaseTicks, -10.0, 10.0));
      return correction.subtract(measuredPhase).lengthSqr() <= 64.0;
   }

   private final boolean finite(Vec3 point) {
      double var2 = point.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = point.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = point.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

      public static final class ClockOverlap {
      @NotNull
      private final Vec3 farAnchor;
      private final float farYaw;
      @NotNull
      private final Vec3 farAuthority;
      @NotNull
      private final Vec3 trackedAuthority;

      public ClockOverlap(@NotNull Vec3 farAnchor, float farYaw, @NotNull Vec3 farAuthority, @NotNull Vec3 trackedAuthority) {
         super();
         Intrinsics.checkNotNullParameter(farAnchor, "farAnchor");
         Intrinsics.checkNotNullParameter(farAuthority, "farAuthority");
         Intrinsics.checkNotNullParameter(trackedAuthority, "trackedAuthority");
         this.farAnchor = farAnchor;
         this.farYaw = farYaw;
         this.farAuthority = farAuthority;
         this.trackedAuthority = trackedAuthority;
      }

      @NotNull
      public final Vec3 getFarAnchor() {
         return this.farAnchor;
      }

      public final float getFarYaw() {
         return this.farYaw;
      }

      @NotNull
      public final Vec3 getFarAuthority() {
         return this.farAuthority;
      }

      @NotNull
      public final Vec3 getTrackedAuthority() {
         return this.trackedAuthority;
      }

      @NotNull
      public final Vec3 component1() {
         return this.farAnchor;
      }

      public final float component2() {
         return this.farYaw;
      }

      @NotNull
      public final Vec3 component3() {
         return this.farAuthority;
      }

      @NotNull
      public final Vec3 component4() {
         return this.trackedAuthority;
      }

      @NotNull
      public final FarVehicleHandoff.ClockOverlap copy(@NotNull Vec3 farAnchor, float farYaw, @NotNull Vec3 farAuthority, @NotNull Vec3 trackedAuthority) {
         Intrinsics.checkNotNullParameter(farAnchor, "farAnchor");
         Intrinsics.checkNotNullParameter(farAuthority, "farAuthority");
         Intrinsics.checkNotNullParameter(trackedAuthority, "trackedAuthority");
         return new FarVehicleHandoff.ClockOverlap(farAnchor, farYaw, farAuthority, trackedAuthority);
      }

      // $VF: synthetic method
      public static FarVehicleHandoff.ClockOverlap copy$default(
         FarVehicleHandoff.ClockOverlap var0, Vec3 var1, float var2, Vec3 var3, Vec3 var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.farAnchor;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.farYaw;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.farAuthority;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.trackedAuthority;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "ClockOverlap(farAnchor="
            + this.farAnchor
            + ", farYaw="
            + this.farYaw
            + ", farAuthority="
            + this.farAuthority
            + ", trackedAuthority="
            + this.trackedAuthority
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.farAnchor.hashCode();
         result = result * 31 + Float.hashCode(this.farYaw);
         result = result * 31 + this.farAuthority.hashCode();
         return result * 31 + this.trackedAuthority.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleHandoff.ClockOverlap var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.farAnchor, var2.farAnchor)) {
            return false;
         } else if (Float.compare(this.farYaw, var2.farYaw) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.farAuthority, var2.farAuthority) ? false : Intrinsics.areEqual(this.trackedAuthority, var2.trackedAuthority);
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class State {
      @NotNull
      private final String identity;
      private final boolean copy;
      private final double tick;
      @NotNull
      private final Vec3 anchor;
      private final float yaw;
      @NotNull
      private final Vec3 velocity;
      @NotNull
      private final Vec3 offset;
      private final float yawOffset;
      private final double started;
      @Nullable
      private final FarVehicleHandoff.ClockOverlap overlap;

      public State(
         @NotNull String identity,
         boolean copy,
         double tick,
         @NotNull Vec3 anchor,
         float yaw,
         @NotNull Vec3 velocity,
         @NotNull Vec3 offset,
         float yawOffset,
         double started,
         @Nullable FarVehicleHandoff.ClockOverlap overlap
      ) {
         super();
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(offset, "offset");
         this.identity = identity;
         this.copy = copy;
         this.tick = tick;
         this.anchor = anchor;
         this.yaw = yaw;
         this.velocity = velocity;
         this.offset = offset;
         this.yawOffset = yawOffset;
         this.started = started;
         this.overlap = overlap;
      }

      // $VF: synthetic method
      public State(
         String var1,
         boolean var2,
         double var3,
         Vec3 var5,
         float var6,
         Vec3 var7,
         Vec3 var8,
         float var9,
         double var10,
         FarVehicleHandoff.ClockOverlap var12,
         int var13,
         DefaultConstructorMarker var14
      ) {
      this(var1, var2, var3, var5, var6, var7, ((var13 & 64) != 0 ? (Vec3.ZERO) : var8), ((var13 & 128) != 0 ? (0.0F) : var9), ((var13 & 256) != 0 ? (Double.NEGATIVE_INFINITY) : var10), ((var13 & 512) != 0 ? (null) : var12));
   }

      @NotNull
      public final String getIdentity() {
         return this.identity;
      }

      public final boolean getCopy() {
         return this.copy;
      }

      public final double getTick() {
         return this.tick;
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.anchor;
      }

      public final float getYaw() {
         return this.yaw;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      @NotNull
      public final Vec3 getOffset() {
         return this.offset;
      }

      public final float getYawOffset() {
         return this.yawOffset;
      }

      public final double getStarted() {
         return this.started;
      }

      @Nullable
      public final FarVehicleHandoff.ClockOverlap getOverlap() {
         return this.overlap;
      }

      @NotNull
      public final String component1() {
         return this.identity;
      }

      public final boolean component2() {
         return this.copy;
      }

      public final double component3() {
         return this.tick;
      }

      @NotNull
      public final Vec3 component4() {
         return this.anchor;
      }

      public final float component5() {
         return this.yaw;
      }

      @NotNull
      public final Vec3 component6() {
         return this.velocity;
      }

      @NotNull
      public final Vec3 component7() {
         return this.offset;
      }

      public final float component8() {
         return this.yawOffset;
      }

      public final double component9() {
         return this.started;
      }

      @Nullable
      public final FarVehicleHandoff.ClockOverlap component10() {
         return this.overlap;
      }

      @NotNull
      public final FarVehicleHandoff.State copy(
         @NotNull String identity,
         boolean copy,
         double tick,
         @NotNull Vec3 anchor,
         float yaw,
         @NotNull Vec3 velocity,
         @NotNull Vec3 offset,
         float yawOffset,
         double started,
         @Nullable FarVehicleHandoff.ClockOverlap overlap
      ) {
         Intrinsics.checkNotNullParameter(identity, "identity");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(offset, "offset");
         return new FarVehicleHandoff.State(identity, copy, tick, anchor, yaw, velocity, offset, yawOffset, started, overlap);
      }

      // $VF: synthetic method
      public static FarVehicleHandoff.State copy$default(
         FarVehicleHandoff.State var0,
         String var1,
         boolean var2,
         double var3,
         Vec3 var5,
         float var6,
         Vec3 var7,
         Vec3 var8,
         float var9,
         double var10,
         FarVehicleHandoff.ClockOverlap var12,
         int var13,
         Object var14
      ) {
         if ((var13 & 1) != 0) {
            var1 = var0.identity;
         }

         if ((var13 & 2) != 0) {
            var2 = var0.copy;
         }

         if ((var13 & 4) != 0) {
            var3 = var0.tick;
         }

         if ((var13 & 8) != 0) {
            var5 = var0.anchor;
         }

         if ((var13 & 16) != 0) {
            var6 = var0.yaw;
         }

         if ((var13 & 32) != 0) {
            var7 = var0.velocity;
         }

         if ((var13 & 64) != 0) {
            var8 = var0.offset;
         }

         if ((var13 & 128) != 0) {
            var9 = var0.yawOffset;
         }

         if ((var13 & 256) != 0) {
            var10 = var0.started;
         }

         if ((var13 & 512) != 0) {
            var12 = var0.overlap;
         }

         return var0.copy(var1, var2, var3, var5, var6, var7, var8, var9, var10, var12);
      }

      @NotNull
      @Override
      public String toString() {
         return "State(identity="
            + this.identity
            + ", copy="
            + this.copy
            + ", tick="
            + this.tick
            + ", anchor="
            + this.anchor
            + ", yaw="
            + this.yaw
            + ", velocity="
            + this.velocity
            + ", offset="
            + this.offset
            + ", yawOffset="
            + this.yawOffset
            + ", started="
            + this.started
            + ", overlap="
            + this.overlap
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.identity.hashCode();
         result = result * 31 + Boolean.hashCode(this.copy);
         result = result * 31 + Double.hashCode(this.tick);
         result = result * 31 + this.anchor.hashCode();
         result = result * 31 + Float.hashCode(this.yaw);
         result = result * 31 + this.velocity.hashCode();
         result = result * 31 + this.offset.hashCode();
         result = result * 31 + Float.hashCode(this.yawOffset);
         result = result * 31 + Double.hashCode(this.started);
         return result * 31 + (this.overlap == null ? 0 : this.overlap.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarVehicleHandoff.State var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.identity, var2.identity)) {
            return false;
         } else if (this.copy != var2.copy) {
            return false;
         } else if (Double.compare(this.tick, var2.tick) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.anchor, var2.anchor)) {
            return false;
         } else if (Float.compare(this.yaw, var2.yaw) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.velocity, var2.velocity)) {
            return false;
         } else if (!Intrinsics.areEqual(this.offset, var2.offset)) {
            return false;
         } else if (Float.compare(this.yawOffset, var2.yawOffset) != 0) {
            return false;
         } else {
            return Double.compare(this.started, var2.started) != 0 ? false : Intrinsics.areEqual(this.overlap, var2.overlap);
         }
      }
   }
}
