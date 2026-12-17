package com.atsuishio.superbwarfare.api.vehicle.render;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot;
import com.atsuishio.superbwarfare.config.server.FarRenderConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.FarVehicleFrameMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = "superbwarfare")
public final class FarVehiclePublisher {
   @NotNull
   public static final FarVehiclePublisher INSTANCE = new FarVehiclePublisher();
   private static final int MAX_REGISTERED_VEHICLES = 4096;
   @NotNull
   private static final FarVehicleRegistry<VehicleEntity> vehicles = new FarVehicleRegistry<>(
      4096, FarVehiclePublisher::vehicles$lambda$0, FarVehiclePublisher::vehicles$lambda$1
   );
   private static final Logger logger = LoggerFactory.getLogger(FarVehiclePublisher.class);
   private static long lastCaptureWarning = -1200L;
   @NotNull
   private static String session;
   private static long sequence;

   private FarVehiclePublisher() {
   }

   @SubscribeEvent
   public static void __sub_loaded_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.loaded(event);
   }

   public final void loaded(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var3 = event.getEntity();
      VehicleEntity var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
      if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) != null) {
         VehicleEntity vehicle = var10000;
         if (!event.getLevel().isClientSide) {
            vehicles.joined(vehicle);
            FarTerrainServer.INSTANCE.remember(vehicle);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_unloaded_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.unloaded(event);
   }

   public final void unloaded(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var3 = event.getEntity();
      VehicleEntity var10000 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
      if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) != null) {
         VehicleEntity vehicle = var10000;
         if (!event.getLevel().isClientSide) {
            FarTerrainServer.INSTANCE.departed(vehicle);
            vehicles.left(vehicle);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_3(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      FarTerrainServer.INSTANCE.clear();
   }

   @SubscribeEvent
   public static void __sub_stopped_4(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      vehicles.clear();
      FarTerrainServer.INSTANCE.clear();
      session = UUID.randomUUID().toString();
      sequence = 0L;
   }

   @SubscribeEvent
   public static void __sub_tick_5(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         MinecraftServer var10000 = ServerLifecycleHooks.getCurrentServer();
         if (var10000 != null) {
            MinecraftServer server = var10000;
            int interval = (int)(sequence++);
            Integer intervalx = (Integer)FarRenderConfig.INTERVAL.get();
            Integer limit = (Integer)FarRenderConfig.MAX_VEHICLES.get();
            boolean publishing = Math.floorMod(sequence, (long)intervalx.intValue()) == 0L;
            List var30;
            if (FarTerrainServer.INSTANCE.needsVehicleVisibility$superbwarfare(publishing)) {
               var30 = vehicles.visible();
            } else {
               vehicles.prune();
               var30 = CollectionsKt.emptyList();
            }

            List visible = var30;
            FarTerrainServer.INSTANCE.tick(server, visible);
            if (publishing) {
               Lazy byId$delegate = LazyKt.lazy(LazyThreadSafetyMode.NONE, () -> FarVehiclePublisher.tick$lambda$3(visible));
               IdentityHashMap captured = new IdentityHashMap();

               for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                  ServerLevel level = player.serverLevel();
                  FarTerrainServer var31 = FarTerrainServer.INSTANCE;
                  Intrinsics.checkNotNull(player);
                  int range = var31.radius(player);
                  if (range != 0) {
                     List var32;
                     if (!(Boolean)FarRenderConfig.ENABLED.get()) {
                        var32 = CollectionsKt.emptyList();
                     } else {
                        Sequence var33 = SequencesKt.filter(
                           SequencesKt.mapNotNull(CollectionsKt.asSequence(FarTerrainServer.INSTANCE.selectedIds(player)), _a0 -> FarVehiclePublisher.tick$lambda$5(byId$delegate, _a0)),
                           _a0 -> FarVehiclePublisher.tick$lambda$6(level, _a0)
                        );
                        Comparator<VehicleEntity> selected = (a, b) -> {
                           int c = Double.compare(a.distanceToSqr((Entity)player), b.distanceToSqr((Entity)player));
                           return c != 0 ? c : Integer.compare(a.getId(), b.getId());
                        };
                        Sequence var34 = SequencesKt.sortedWith(var33, selected);
                        Intrinsics.checkNotNull(limit);
                        var32 = SequencesKt.toList(SequencesKt.mapNotNull(SequencesKt.take(var34, limit), _a0 -> FarVehiclePublisher.tick$lambda$10(player, captured, ((VehicleEntity)_a0))));
                     }

                     List updates = var32;
                     List selected = FarTerrainServer.INSTANCE.frame(player, updates);
                     Collection $this$forEachIndexed$iv = CollectionsKt.chunked(selected, 16);
                     List parts;
                     if ($this$forEachIndexed$iv.isEmpty()) {
                        int $i$a$_ifEmpty_FarVehiclePublisher$tick$parts$1 = 0;
                        parts = CollectionsKt.listOf(CollectionsKt.emptyList());
                     } else {
                        parts = (List)$this$forEachIndexed$iv;
                     }
                     Entity var36 = (Entity)player;
                     Object[] var27 = new Object[16];
                     var27[0] = "sequence";
                     var27[1] = sequence;
                     var27[2] = "vehicles";
                     var27[3] = selected.size();
                     var27[4] = "parts";
                     var27[5] = parts.size();
                     var27[6] = "range";
                     var27[7] = range;
                     var27[8] = "farthest_squared";
                     FarVehicleSnapshot var10005 = (FarVehicleSnapshot)CollectionsKt.lastOrNull(selected);
                     var27[9] = var10005 != null ? var10005.distanceSquared(player.getX(), player.getY(), player.getZ()) : null;
                     var27[10] = "registered";
                     var27[11] = vehicles.getSize();
                     var27[12] = "updated";
                     var27[13] = updates.size();
                     var27[14] = "retained_without_capture";
                     var27[15] = selected.size() - updates.size();
                     EliteDiagnostics.record(var36, "far_render", "FRAME_PUBLISHED", var27);
                     Iterable $this$forEachIndexed$ivx = parts;
                     int $i$f$forEachIndexed = 0;
                     int index$iv = 0;

                     for (Object item$iv : $this$forEachIndexed$ivx) {
                        int var21 = index$iv++;
                        if (var21 < 0) {
                           CollectionsKt.throwIndexOverflow();
                        }

                        List part = (List)item$iv;
                        int $i$a$_forEachIndexed_FarVehiclePublisher$tick$1 = 0;
                        Player var38 = (Player)player;
                        String var10003 = session;
                        String var10004 = level.dimension().location().toString();
                        Intrinsics.checkNotNullExpressionValue(var10004, "toString(...)");
                        long var39 = sequence;
                        long var10006 = level.getGameTime();
                        Intrinsics.checkNotNull(intervalx);
                        MinecraftUtil.sendPacketTo(
                           var38,
                           new FarVehicleFrameMessage(
                              var10003,
                              var10004,
                              var39,
                              var10006,
                              intervalx,
                              range,
                              var21,
                              parts.size(),
                              part,
                              FarTerrainServer.INSTANCE.token(player),
                              FarTerrainServer.INSTANCE.revision(player)
                           )
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private final FarVehicleSnapshot redactForViewer(FarVehicleSnapshot snapshot, VehicleEntity vehicle, ServerPlayer viewer) {
      return this.isAlliedObserver(vehicle, viewer) ? snapshot : this.redactNonAlly$superbwarfare(snapshot, vehicle.getMaxHealth());
   }

   private final boolean isAlliedObserver(VehicleEntity vehicle, ServerPlayer viewer) {
      if (viewer.getRootVehicle() == vehicle) {
         return true;
      } else if (com.atsuishio.superbwarfare.compat.SteelPactFactionBridge.areFriendly(viewer, vehicle)) {
         return true;
      } else {
         Team var10000 = viewer.getTeam();
         if (var10000 == null) {
            return false;
         } else {
            Team viewerTeam = var10000;
            if (vehicle.getTeam() == viewerTeam) {
               return true;
            } else {
               ImmutableList var10 = vehicle.passengers;
               Intrinsics.checkNotNullExpressionValue(vehicle.passengers, "passengers");
               Iterable $this$any$iv = (Iterable)var10;
               int $i$f$any = 0;
               boolean var11;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var11 = false;
               } else {
                  Iterator var6 = $this$any$iv.iterator();

                  while (true) {
                     if (!var6.hasNext()) {
                        var11 = false;
                        break;
                     }

                     Object element$iv = var6.next();
                     Entity it = (Entity)element$iv;
                     int $i$a$_any_FarVehiclePublisher$isAlliedObserver$1 = 0;
                     if (it == viewer || it.getTeam() == viewerTeam) {
                        var11 = true;
                        break;
                     }
                  }
               }

               return var11;
            }
         }
      }
   }

   @NotNull
   public final FarVehicleSnapshot redactNonAlly$superbwarfare(@NotNull FarVehicleSnapshot snapshot, float maxHealth) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      int var3 = snapshot.getSelectedWeapons().size();
      Object var37 = null;
      float var36 = 0.0F;
      float var35 = 0.0F;
      double var33 = 0.0;
      double var31 = 0.0;
      double var29 = 0.0;
      double var27 = 0.0;
      float var26 = 0.0F;
      Object var25 = null;
      Object var24 = null;
      Object var23 = null;
      byte var22 = 0;
      float var21 = 0.0F;
      float var20 = 0.0F;
      float var19 = 0.0F;
      double var17 = 0.0;
      double var15 = 0.0;
      double var13 = 0.0;
      Object var12 = null;
      Object var11 = null;
      byte var10 = 0;
      ArrayList var4 = new ArrayList(var3);

      for (int var5 = 0; var5 < var3; var5++) {
         int $i$a$_List_FarVehiclePublisher$redactNonAlly$1 = 0;
         var4.add(0);
      }

      List var38 = var4;
      return snapshot.copy(snapshot.getId(), snapshot.getUuid(), snapshot.getType(), snapshot.getX(), snapshot.getY(), snapshot.getZ(), snapshot.getYaw(), snapshot.getPitch(), snapshot.getRoll(), snapshot.getAge(), snapshot.getPose(), snapshot.getParts(), snapshot.getRunningGear(), snapshot.getPower(), snapshot.getTargetSpeed(), snapshot.getMotionX(), snapshot.getMotionY(), snapshot.getMotionZ(), snapshot.getPropeller(), snapshot.getGear(), snapshot.getFlaps(), var38, snapshot.getWreck() ? 0.0F : maxHealth, snapshot.getWreck(), snapshot.getTurretEjected(), snapshot.getTurretBurned(), false, snapshot.getOverrideData(), snapshot.getVisualData(), snapshot.getAircraftWreckStart(), snapshot.getAircraftWreckWings(), snapshot.getAircraftWreckMotionX(), snapshot.getAircraftWreckMotionY(), snapshot.getAircraftWreckMotionZ(), snapshot.getAircraftWreckImpactTime(), snapshot.getGrounded());
   }

   private static final boolean vehicles$lambda$0(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.isRemoved();
   }

   private static final boolean vehicles$lambda$1(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.level().getEntity(it.getId()) == it;
   }

   private static final Map tick$lambda$3(List $visible) {
      Intrinsics.checkNotNullParameter($visible, "$visible");
      Iterable $this$associateBy$iv = $visible;
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         VehicleEntity it = (VehicleEntity)element$iv$iv;
         int $i$a$_associateBy_FarVehiclePublisher$tick$byId$2$1 = 0;
         destination$iv$iv.put(it.getUUID(), element$iv$iv);
      }

      return destination$iv$iv;
   }

   private static final Map<UUID, VehicleEntity> tick$lambda$4(Lazy<? extends Map<UUID, ? extends VehicleEntity>> $byId$delegate) {
      return (Map<UUID, VehicleEntity>)$byId$delegate.getValue();
   }

   private static final VehicleEntity tick$lambda$5(Lazy $byId$delegate, UUID it) {
      Intrinsics.checkNotNullParameter($byId$delegate, "$byId$delegate");
      Intrinsics.checkNotNullParameter(it, "it");
      return (VehicleEntity)tick$lambda$4($byId$delegate).get(it);
   }

   private static final boolean tick$lambda$6(ServerLevel $level, VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.level() == $level && !it.isRemoved() && !it.isInvisible();
   }

   private static final FarVehicleSnapshot tick$lambda$10(ServerPlayer $player, IdentityHashMap $captured, VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter($captured, "$captured");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftArmamentManager var10000 = AircraftArmamentManager.INSTANCE;
      Intrinsics.checkNotNull($player);
      var10000.publishFarIfChanged($player, vehicle);
      if (!$captured.containsKey(vehicle)) {
         FarVehicleSimulationPolicy.INSTANCE.resumeLoadedFlight(vehicle);
         Map snap = $captured;

         FarVehicleSnapshot var4;
         try {
            var4 = FarVehicleCopies.INSTANCE.capture(vehicle);
            int $i$a$_takeIf_FarVehiclePublisher$tick$updates$5$1 = 0;
            var4 = var4.valid() ? var4 : null;
         } catch (RuntimeException var7) {
            if (sequence - lastCaptureWarning >= 1200L) {
               lastCaptureWarning = sequence;
               logger.warn("Unable to capture far vehicle {}", vehicle.getType(), var7);
            }

            var4 = null;
         }

         snap.put(vehicle, var4);
      }

      FarVehicleSnapshot var10 = (FarVehicleSnapshot)$captured.get(vehicle);
      if (var10 == null) {
         return null;
      } else {
         FarVehicleSnapshot snap = var10;
         return INSTANCE.redactForViewer(snap, vehicle, $player);
      }
   }

   static {
      String var10000 = UUID.randomUUID().toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      session = var10000;
   }
}
