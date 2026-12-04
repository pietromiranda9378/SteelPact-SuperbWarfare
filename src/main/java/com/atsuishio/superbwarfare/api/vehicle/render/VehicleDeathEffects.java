package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor;
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleDeathEffects {
   @NotNull
   public static final VehicleDeathEffects INSTANCE = new VehicleDeathEffects();
   @NotNull
   private static final WeakHashMap<VehicleEntity, VehicleDeathEffects.Audience> audiences = new WeakHashMap<>();
   @NotNull
   private static final ThreadLocal<Set<UUID>> exclusions = new ThreadLocal<>();
   @NotNull
   private static final ThreadLocal<VehicleEntity> retained = new ThreadLocal<>();

   private VehicleDeathEffects() {
   }

   public final void capture(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Set nativeVal = vehicle.level();
      ServerLevel var10000 = nativeVal instanceof ServerLevel ? (ServerLevel)nativeVal : null;
      if ((nativeVal instanceof ServerLevel ? (ServerLevel)nativeVal : null) != null) {
         ServerLevel level;
         label59: {
            level = var10000;
            ChunkMap var32 = level.getChunkSource().chunkMap;
            Intrinsics.checkNotNull(var32, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor");
            nativeVal = (Set)((FarProjectileChunkMapAccessor)var32).sbw$trackedEntities().get(vehicle.getId());
            FarProjectileTrackedEntityAccessor tracked = nativeVal instanceof FarProjectileTrackedEntityAccessor
               ? (FarProjectileTrackedEntityAccessor)nativeVal
               : null;
            if (tracked != null) {
               Set var33 = tracked.sbw$seenBy();
               if (var33 != null) {
                  Iterable destination$iv = var33;
                  var destination$ivx = new HashSet();
                  int $i$f$mapTo = 0;

                  for (Object item$iv : destination$iv) {
                     ServerPlayerConnection var12 = (ServerPlayerConnection)item$iv;
                     int $i$a$_mapTo_VehicleDeathEffects$capture$nativeVal$1 = 0;
                     destination$ivx.add(var12.getPlayer().getUUID());
                  }

                  var10000 = (HashSet & Set)destination$ivx;
                  break label59;
               }
            }

            var10000 = SetsKt.emptySet();
         }

         nativeVal = var10000;
         List var35 = level.players();
         Intrinsics.checkNotNullExpressionValue(var35, "players(...)");
         Iterable $this$filter$iv = var35;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            ServerPlayer it = (ServerPlayer)element$iv$iv;
            int $i$a$_filter_VehicleDeathEffects$capture$excluded$1 = 0;
            FarTerrainServer var36 = FarTerrainServer.INSTANCE;
            Intrinsics.checkNotNull(it);
            if (var36.selected(it, vehicle) && !nativeVal.contains(it.getUUID())) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$filter$iv = (Iterable & List)destination$iv$iv;
         var var21 = new HashSet();
         int $i$f$mapTo = 0;

         for (Object item$iv : $this$filter$iv) {
            ServerPlayer var28 = (ServerPlayer)item$iv;
            int $i$a$_mapTo_VehicleDeathEffects$capture$excluded$2 = 0;
            var21.add(var28.getUUID());
         }

         HashSet excluded = var21;
         audiences.entrySet().removeIf(_a0 -> VehicleDeathEffects.capture$lambda$3(level, (Entry)_a0));
         audiences.put(vehicle, new VehicleDeathEffects.Audience(level.getGameTime(), excluded));
         Entity var37 = vehicle;
         Object[] var19 = new Object[]{"native", nativeVal.size(), "compact", excluded.size()};
         EliteDiagnostics.record(var37, "far_death", "AUDIENCE", var19);
      }
   }

   @NotNull
   public final Set<UUID> exclusionsFor(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.getVehicleType() != VehicleType.AIRPLANE && vehicle.getVehicleType() != VehicleType.HELICOPTER) {
         if (!audiences.containsKey(vehicle)) {
            this.capture(vehicle);
         }

         VehicleDeathEffects.Audience var10000 = audiences.get(vehicle);
         if (var10000 != null) {
            Set var2 = var10000.getExcluded();
            if (var2 != null) {
               return var2;
            }
         }

         return SetsKt.emptySet();
      } else {
         return SetsKt.emptySet();
      }
   }

   @JvmStatic
   public static final boolean allowsFullFx(@NotNull UUID player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Set var10000 = exclusions.get();
      if (var10000 == null) {
         var10000 = SetsKt.emptySet();
      }

      return !var10000.contains(player);
   }

   public final boolean retainedRecipient(@NotNull ServerPlayer player) {
      Intrinsics.checkNotNullParameter(player, "player");
      VehicleEntity var10000 = retained.get();
      boolean var4;
      if (var10000 != null) {
         VehicleEntity it = var10000;
         int $i$a$_let_VehicleDeathEffects$retainedRecipient$1 = 0;
         var4 = it.level() == player.level() && FarTerrainServer.INSTANCE.selected(player, it);
      } else {
         var4 = false;
      }

      return var4;
   }

   public final void withRetainedAircraft(@Nullable VehicleEntity vehicle, @NotNull Function0<Unit> action) {
      Intrinsics.checkNotNullParameter(action, "action");
      VehicleEntity previous = retained.get();
      VehicleEntity var10000;
      if (vehicle != null) {
         int $i$a$_takeIf_VehicleDeathEffects$withRetainedAircraft$aircraft$1 = 0;
         var10000 = vehicle.getVehicleType() == VehicleType.AIRPLANE || vehicle.getVehicleType() == VehicleType.HELICOPTER ? vehicle : null;
      } else {
         var10000 = null;
      }

      VehicleEntity aircraft = var10000;
      retained.set(aircraft);

      try {
         action.invoke();
      } finally {
         if (previous == null) {
            retained.remove();
         } else {
            retained.set(previous);
         }
      }
   }

   public final void withExclusions(@Nullable Set<UUID> excluded, @NotNull Function0<Unit> action) {
      Intrinsics.checkNotNullParameter(action, "action");
      Set previous = exclusions.get();
      exclusions.set(excluded);

      try {
         action.invoke();
      } finally {
         if (previous == null) {
            exclusions.remove();
         } else {
            exclusions.set(previous);
         }
      }
   }

   private static final boolean capture$lambda$3(ServerLevel $level, Entry it) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(it, "it");
      return ((VehicleEntity)it.getKey()).level() == $level && $level.getGameTime() - ((VehicleDeathEffects.Audience)it.getValue()).getTick() > 100L;
   }

   private static final boolean capture$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Audience {
      private final long tick;
      @NotNull
      private final Set<UUID> excluded;

      public Audience(long tick, @NotNull Set<UUID> excluded) {
         super();
         Intrinsics.checkNotNullParameter(excluded, "excluded");
         this.tick = tick;
         this.excluded = excluded;
      }

      public final long getTick() {
         return this.tick;
      }

      @NotNull
      public final Set<UUID> getExcluded() {
         return this.excluded;
      }

      public final long component1() {
         return this.tick;
      }

      @NotNull
      public final Set<UUID> component2() {
         return this.excluded;
      }

      @NotNull
      public final VehicleDeathEffects.Audience copy(long tick, @NotNull Set<UUID> excluded) {
         Intrinsics.checkNotNullParameter(excluded, "excluded");
         return new VehicleDeathEffects.Audience(tick, excluded);
      }

      // $VF: synthetic method
      public static VehicleDeathEffects.Audience copy$default(VehicleDeathEffects.Audience var0, long var1, Set var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.tick;
         }

         if ((var4 & 2) != 0) {
            var3 = var0.excluded;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Audience(tick=" + this.tick + ", excluded=" + this.excluded + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.tick);
         return result * 31 + this.excluded.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleDeathEffects.Audience var2)) {
            return false;
         } else {
            return this.tick != var2.tick ? false : Intrinsics.areEqual(this.excluded, var2.excluded);
         }
      }
   }
}
