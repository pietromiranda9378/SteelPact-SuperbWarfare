package com.atsuishio.superbwarfare.api.weapon;

import com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FlightRoundReplayInbox {
   private final int capacity;
   @NotNull
   private final LinkedHashMap<UUID, FlightRoundReplayInbox.Entry> active;
   @NotNull
   private final LinkedHashMap<UUID, List<FlightRoundStateMessage>> pending;

   public FlightRoundReplayInbox(int capacity) {
      this.capacity = capacity;
      this.active = new LinkedHashMap<>();
      this.pending = new LinkedHashMap<>();
      int var2 = this.capacity;
      if (1 <= var2 ? var2 >= 4097 : true) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      }
   }

   // $VF: synthetic method
   public FlightRoundReplayInbox(int var1, int var2, DefaultConstructorMarker var3) {
      if ((var2 & 1) != 0) {
         var1 = 4096;
      }

      this(var1);
   }

   @NotNull
   public final FlightRoundReplay launch(@NotNull FlightRoundLaunch launch) {
      Intrinsics.checkNotNullParameter(launch, "launch");
      FlightRoundReplayInbox.Entry replay = this.active.get(launch.getProjectileId());
      if (replay != null) {
         int $i$a$-let-FlightRoundReplayInbox$launch$1 = 0;
         return replay.getReplay();
      } else {
         FlightRoundReplay replayx = new FlightRoundReplay(
            launch.getLaunchServerTick(), launch.getPosition(), launch.getVelocity(), launch.getGravity(), launch.getLifetime(), launch.getFastThrowable()
         );
         replayx.setClipSource(launch.getSourceId());
         FlightRoundReplayInbox.Entry entry = new FlightRoundReplayInbox.Entry(launch.getSourceId(), replayx);
         this.active.put(launch.getProjectileId(), entry);
         List var10000 = this.pending.remove(launch.getProjectileId());
         if (var10000 != null) {
            Iterable $this$forEach$iv = var10000;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               FlightRoundStateMessage it = (FlightRoundStateMessage)element$iv;
               int $i$a$-forEach-FlightRoundReplayInbox$launch$2 = 0;
               this.apply(entry, it);
            }
         }

         this.trim(this.active);
         return replayx;
      }
   }

   public final void accept(@NotNull FlightRoundStateMessage state) {
      Intrinsics.checkNotNullParameter(state, "state");
      FlightRoundReplayInbox.Entry list = this.active.get(state.getProjectileId());
      if (list != null) {
         int $i$a$-let-FlightRoundReplayInbox$accept$1 = 0;
         this.apply(list, state);
      } else {
         Map $this$getOrPut$iv = this.pending;
         Object key$iv = state.getProjectileId();
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(key$iv);
         Object var10000;
         if (value$iv == null) {
            int $i$a$-getOrPut-FlightRoundReplayInbox$accept$list$1 = 0;
            Object answer$iv = new ArrayList();
            $this$getOrPut$iv.put(key$iv, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         List listx = (List)var10000;
         if (listx.size() < 64) {
            listx.add(state);
         } else if (state.getTerminal()) {
            listx.clear();
            listx.add(state);
         }

         this.trim(this.pending);
      }
   }

   public final void remove(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.active.remove(id);
      this.pending.remove(id);
   }

   public final void clear() {
      this.active.clear();
      this.pending.clear();
   }

   public final int activeCount() {
      return this.active.size();
   }

   public final int pendingCount() {
      return this.pending.size();
   }

   private final void apply(FlightRoundReplayInbox.Entry entry, FlightRoundStateMessage state) {
      if (Intrinsics.areEqual(entry.getSource(), state.getSourceId())) {
         entry.getReplay()
            .accept(
               state.getServerTime(),
               state.getPosition(),
               state.getVelocity(),
               state.getTerminal(),
               state.getHeld(),
               state.getSimulationAge(),
               state.getImpact()
            );
      }
   }

   private final void trim(Map<?, ?> map) {
      while (map.size() > this.capacity) {
         Iterator iterator = map.keySet().iterator();
         iterator.next();
         iterator.remove();
      }
   }

   public FlightRoundReplayInbox() {
      this(0, 1, null);
   }

      private static final class Entry {
      @NotNull
      private final UUID source;
      @NotNull
      private final FlightRoundReplay replay;

      public Entry(@NotNull UUID source, @NotNull FlightRoundReplay replay) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(replay, "replay");
         super();
         this.source = source;
         this.replay = replay;
      }

      @NotNull
      public final UUID getSource() {
         return this.source;
      }

      @NotNull
      public final FlightRoundReplay getReplay() {
         return this.replay;
      }

      @NotNull
      public final UUID component1() {
         return this.source;
      }

      @NotNull
      public final FlightRoundReplay component2() {
         return this.replay;
      }

      @NotNull
      public final FlightRoundReplayInbox.Entry copy(@NotNull UUID source, @NotNull FlightRoundReplay replay) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(replay, "replay");
         return new FlightRoundReplayInbox.Entry(source, replay);
      }

      // $VF: synthetic method
      public static FlightRoundReplayInbox.Entry copy$default(FlightRoundReplayInbox.Entry var0, UUID var1, FlightRoundReplay var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.source;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.replay;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(source=" + this.source + ", replay=" + this.replay + ")";
      }

      @Override
      public int hashCode() {
         int result = this.source.hashCode();
         return result * 31 + this.replay.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FlightRoundReplayInbox.Entry var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.source, var2.source) ? false : Intrinsics.areEqual(this.replay, var2.replay);
         }
      }
   }
}
