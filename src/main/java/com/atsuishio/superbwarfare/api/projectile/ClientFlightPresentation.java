package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ClientFlightPresentation {
   @NotNull
   private final PresentationClock clock;
   @NotNull
   private Vec3 physical;
   @NotNull
   private Vec3 drawn;
   private boolean serverPaused;
   private boolean farFlightHeld;
   @Nullable
   private Pair<Integer, ? extends Vec3> stopAhead;

   public ClientFlightPresentation(int spawnStep, @NotNull Vec3 spawnPosition) {
      super();
      Intrinsics.checkNotNullParameter(spawnPosition, "spawnPosition");
      this.clock = new PresentationClock(spawnStep, spawnPosition);
      this.physical = spawnPosition;
      this.drawn = spawnPosition;
   }

   @NotNull
   public final PresentationClock getClock() {
      return this.clock;
   }

   @NotNull
   public final Vec3 getPhysical() {
      return this.physical;
   }

   @NotNull
   public final Vec3 getDrawn() {
      return this.drawn;
   }

   public final boolean getServerPaused() {
      return this.serverPaused;
   }

   public final void setServerPaused(boolean var1) {
      this.serverPaused = var1;
   }

   public final boolean getFarFlightHeld() {
      return this.farFlightHeld;
   }

   @Nullable
   public final Pair<Integer, Vec3> getStopAhead() {
      return (Pair<Integer,Vec3>)(Object)((Pair<Integer,Vec3>)(Object)(this.stopAhead));
   }

   public final void setStopAhead(@Nullable Pair<Integer, ? extends Vec3> var1) {
      this.stopAhead = var1;
   }

   public final void tick(
      @NotNull PresentedRound round,
      @Nullable Double serverSmoothed,
      @Nullable Integer serverNewest,
      double rate,
      int eagerStep,
      @NotNull Function0<String> label
   ) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(label, "label");
      Vec3 start = round.position();
      double previous = this.clock.getPresented();
      if (!Intrinsics.areEqual(start, this.drawn)) {
         PresentationReport.INSTANCE.movedBetweenTicks$superbwarfare(start.distanceTo(this.drawn), label);
      }

      round.setSteps(round.getSteps() - 1);
      round.setPosition(this.physical);
      boolean completed = false;

      try {
         if (this.serverPaused) {
            this.clock.hold();
         } else {
            this.clock.advance(serverSmoothed, serverNewest, rate);
         }

         this.farFlightHeld = this.serverPaused && this.clock.getHeld();
         int needed = Math.min(Math.max(this.clock.neededStep(), eagerStep), this.clock.oldestNeededStep() + 64 - 2);

         while (!round.getRemoved() && round.getSteps() < needed) {
            round.setSteps(round.getSteps() + 1);
            round.step();
            this.clock.record(round.getSteps(), round.position());
         }

         completed = !round.getRemoved();
         if (completed) {
            Vec3 contact = this.clock.getContactPoint();
            if (contact != null && !this.clock.getReachedContact()) {
               this.clock.approach(this.clock.getContactStep(), contact, previous);
            } else if (this.stopAhead != null) {
               Pair var14 = this.stopAhead;
               int $i$a$_let_ClientFlightPresentation$tick$1 = 0;
               int step = ((Number)var14.component1()).intValue();
               Vec3 point = (Vec3)var14.component2();
               this.clock.approach(step, point, previous);
            }
         }
      } finally {
         this.physical = round.position();
         Vec3 var10001;
         if (completed) {
            var10001 = this.clock.point();
         } else {
            var10001 = this.clock.pointOrNull();
            if (var10001 == null) {
               var10001 = this.physical;
            }
         }

         this.drawn = var10001;
         round.setPosition(this.drawn);
      }
   }

   public final void stopOnTakenStep(@NotNull PresentedRound round, int step, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(point, "point");
      Vec3 var10000;
      if (this.clock.getContactStep() == step) {
         var10000 = this.clock.getContactSegmentEnd();
         Intrinsics.checkNotNull(var10000);
      } else {
         var10000 = this.clock.positionAt(step);
         if (var10000 == null) {
            ClientFlightPresentation $this$stopOnTakenStep_u24lambda_u241 = this;
            int $i$a$_run_ClientFlightPresentation$stopOnTakenStep$segmentEnd$1 = 0;
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] Contact on step {}: copy position after that step is not kept (copy at step {}, presented {}); resting at contact point",
                  step,
                  round.getSteps(),
                  $this$stopOnTakenStep_u24lambda_u241.clock.getPresented()
               );
            var10000 = point;
         }
      }

      Vec3 segmentEnd = var10000;
      this.clock.contact(step, point, segmentEnd);
      this.physical = point;
      this.repaint(round);
   }

   @Nullable
   public final Vec3 resume(@NotNull PresentedRound round, @NotNull Function1<? super Integer, ? extends Vec3> pathAt) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(pathAt, "pathAt");
      int k0 = this.clock.oldestNeededStep();
      double f = this.clock.getPresented() - k0;
      Vec3 var10000 = (Vec3)pathAt.invoke(k0);
      if (var10000 == null) {
         return null;
      } else {
         Vec3 from = var10000;
         if (f == 0.0) {
            var10000 = from;
         } else {
            Vec3 var10001 = (Vec3)pathAt.invoke(k0 + 1);
            if (var10001 == null) {
               return null;
            }

            var10000 = from.lerp(var10001, f);
         }

         Vec3 serverHere = var10000;
         Vec3 offset = this.drawn.subtract(serverHere);
         int last = Math.max(round.getSteps(), k0);
         ArrayList shifted = new ArrayList(last - k0 + 1);
         int k = k0;
         if (k0 <= last) {
            while (true) {
               Vec3 var17 = (Vec3)pathAt.invoke(k);
               if (var17 == null) {
                  return null;
               }

               shifted.add(var17.add(offset));
               if (k == last) {
                  break;
               }

               k++;
            }
         }

         this.clock.clearContact();
         Iterator var15 = shifted.iterator();
         int var12 = 0;

         while (var15.hasNext()) {
            int i = var12++;
            Vec3 position = (Vec3)var15.next();
            this.clock.record(k0 + i, position);
         }

         Vec3 var18 = this.clock.positionAt(round.getSteps());
         if (var18 == null) {
            var18 = (Vec3)CollectionsKt.last(shifted);
         }

         this.physical = var18;
         return offset;
      }
   }

   public final void snap(@NotNull PresentedRound round, @NotNull Function1<? super Integer, ? extends Vec3> pathAt, @NotNull Vec3 at) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(pathAt, "pathAt");
      Intrinsics.checkNotNullParameter(at, "at");
      int k0 = this.clock.oldestNeededStep();
      this.clock.clearContact();
      int k = k0;
      int var6 = Math.max(round.getSteps(), k0 + 1);
      if (k0 <= var6) {
         while (true) {
            PresentationClock var10000 = this.clock;
            Vec3 var10002 = (Vec3)pathAt.invoke(k);
            if (var10002 == null) {
               var10002 = at;
            }

            var10000.record(k, var10002);
            if (k == var6) {
               break;
            }

            k++;
         }
      }

      Vec3 var10001 = this.clock.positionAt(round.getSteps());
      if (var10001 == null) {
         var10001 = at;
      }

      this.physical = var10001;
      this.drawn = this.clock.point();
      round.setPosition(this.drawn);
   }

   public final void rebase(@NotNull PresentedRound round, int step, @NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(round, "round");
      Intrinsics.checkNotNullParameter(position, "position");
      this.clock.rebase(step, position);
      this.physical = position;
      this.drawn = position;
      round.setPosition(position);
   }

   public final void repaint(@NotNull PresentedRound round) {
      Intrinsics.checkNotNullParameter(round, "round");
      Vec3 point = this.clock.point();
      if (!Intrinsics.areEqual(point, this.drawn)) {
         this.drawn = point;
         round.setPosition(point);
      }
   }

   public final double presentedAt(float partialTick) {
      return this.clock.presentedAt(partialTick);
   }
}
