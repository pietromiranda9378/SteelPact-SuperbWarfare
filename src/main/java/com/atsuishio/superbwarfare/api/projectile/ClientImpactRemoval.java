package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundReplay;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
import com.atsuishio.superbwarfare.client.ContactEaseClient;
import com.atsuishio.superbwarfare.client.ProjectileDrawReport;
import com.atsuishio.superbwarfare.network.message.receive.ThrottledCount;
import com.atsuishio.superbwarfare.network.message.receive.UnmatchedImpactPoints;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class ClientImpactRemoval {
   @NotNull
   public static final ClientImpactRemoval INSTANCE = new ClientImpactRemoval();
   @NotNull
   private static final DeferredRemovals<ClientImpactRemoval.Pending> removals = new DeferredRemovals<>(
      System::nanoTime, ClientImpactRemoval::removals$lambda$0
   );
   private static boolean removing;
   private static int stalls;
   private static long stallEpisode = Long.MIN_VALUE;
   private static int stalledRemovals;
   private static long longestStall;
   private static long lastStallReport = Long.MIN_VALUE;
   @NotNull
   private static final ThrottledCount heldLongReports = new ThrottledCount(10000000000L, ClientImpactRemoval::heldLongReports$lambda$5);
   public static final long LONG_HOLD_TICKS = 600L;
   public static final int LOST_REMOVAL_TICKS = 100;
   private static final long LOST_REPORT_INTERVAL_NS = 10000000000L;
   private static int lostCount;
   @NotNull
   private static String lostExample = "";
   private static long lastLostReport = Long.MIN_VALUE;

   private ClientImpactRemoval() {
   }

   private final DeferredRemovals.RoundTimes roundTimes(ClientImpactRemoval.Pending item) {
      if (item.getLevel() != Minecraft.getInstance().level) {
         return null;
      } else {
         Entity var10000 = item.getLevel().getEntity(item.getId());
         if (var10000 == null) {
            return null;
         } else {
            Entity entity = var10000;
            if (!(entity instanceof SmoothedBallisticProjectile)) {
               return new DeferredRemovals.RoundTimes(Double.NaN, Double.NaN, Double.NaN);
            } else {
               double due = ((SmoothedBallisticProjectile)entity).clientImpactPending()
                  ? ((SmoothedBallisticProjectile)entity).clientImpactPendingAt()
                  : ((SmoothedBallisticProjectile)entity).clientImpactAt();
               return new DeferredRemovals.RoundTimes(
                  ((SmoothedBallisticProjectile)entity).clientPresentedSteps(), ((SmoothedBallisticProjectile)entity).clientPresentedSteps(0.0F), due
               );
            }
         }
      }
   }

   @JvmStatic
   public static final boolean defer(@NotNull ClientLevel level, int id, @NotNull RemovalReason reason) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (removing) {
         return false;
      } else {
         Entity var10000 = level.getEntity(id);
         if (var10000 == null) {
            return false;
         } else {
            Entity entity = var10000;
            if (ClientProjectileTerrainImpacts.ended(entity)) {
               return false;
            } else if (!(entity instanceof SmoothedBallisticProjectile) || !((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
               return false;
            } else if (entity instanceof ClientFlownImpact
               && ((ClientFlownImpact)entity).clientFinalImpactKnown()
               && ((SmoothedBallisticProjectile)entity).clientImpactPending()) {
               double remaining = ((SmoothedBallisticProjectile)entity).clientImpactPendingAt() - ((SmoothedBallisticProjectile)entity).clientPresentedSteps();
               removals.defer(
                  new ClientImpactRemoval.Pending(level, id, reason),
                  DeferredRemovals.Companion.flyingDeadlineTicks(remaining, ServerTimeEstimate.rate()),
                  true
               );
               return true;
            } else if (!((SmoothedBallisticProjectile)entity).clientImpactConfirmed()) {
               return false;
            } else {
               Vec3 var9 = ((SmoothedBallisticProjectile)entity).clientImpactPoint();
               if (var9 == null) {
                  ClientImpactRemoval $this$defer_u24lambda_u242 = INSTANCE;
                  int $i$a$_run_ClientImpactRemoval$defer$point$1 = 0;
                  Mod.LOGGER.error("[SBW PROJECTILE] Round {} has a confirmed impact without a point; allowing immediate removal", entity.getUUID());
                  return false;
               } else {
                  Vec3 point = var9;
                  if (INSTANCE.atRest(entity, point)) {
                     return false;
                  } else {
                     removals.defer(new ClientImpactRemoval.Pending(level, id, reason), 2L, false);
                     return true;
                  }
               }
            }
         }
      }
   }

   private final boolean atRest(Entity entity, Vec3 point) {
      return entity.getX() == point.x
         && entity.getY() == point.y
         && entity.getZ() == point.z
         && entity.xo == point.x
         && entity.yo == point.y
         && entity.zo == point.z;
   }

   private final boolean ready(ClientImpactRemoval.Pending item) {
      Entity var10000 = item.getLevel().getEntity(item.getId());
      if (var10000 == null) {
         return true;
      } else {
         Entity entity = var10000;
         if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).clientImpactConfirmed()) {
            Vec3 var4 = ((SmoothedBallisticProjectile)entity).clientImpactPoint();
            if (var4 == null) {
               return false;
            } else {
               Vec3 point = var4;
               return this.atRest(entity, point);
            }
         } else {
            return false;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_frameEnded_1(@NotNull RenderTickEvent event) {
      INSTANCE.frameEnded(event);
   }

   public final void frameEnded(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         ClientLevel current = Minecraft.getInstance().level;
         List done = removals.frameEnded(_a0 -> ClientImpactRemoval.frameEnded$lambda$3(current, _a0));
         if (!done.isEmpty()) {
            this.removeAll(done);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_clientTick_2(@NotNull ClientTickEvent event) {
      INSTANCE.clientTick(event);
   }

   public final void clientTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      long now = System.nanoTime();
      if (event.phase == Phase.END) {
         StallHoldReport.tick(now);
         ProjectileDrawReport.tick(now);
      } else {
         ServerTimeEstimate.tick(now);
         this.reportLost(now);
         heldLongReports.tick(now);
         UnmatchedImpactPoints.tick(now);
         DeferredRemovals.Late late = removals.tickStarted();
         if (!late.getStalled().isEmpty()) {
            if (late.getStallStartedAt() != stallEpisode) {
               stallEpisode = late.getStallStartedAt();
               int var5 = stalls++;
            }

            stalledRemovals = stalledRemovals + late.getStalled().size();
            longestStall = Math.max(longestStall, late.getLongestStallTicks());
         }

         this.reportStalls(now, false);
         if (!late.getFaulty().isEmpty()) {
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] {} impacting round removal(s) waited past their deadline with frames rendered, none showing the round at rest on the impact point ({} still flying to a point that arrived while they were behind; one: due at rest at presented step {}, presented step {} at its deadline, {} frame(s) rendered since it was due); removed without it",
                  late.getFaulty().size(),
                  late.getFaultyFlying(),
                  this.step(late.getFaultyDueAtRest()),
                  this.step(late.getFaultyPresented()),
                  late.getFaultyFramesSinceDue()
               );
         }

         if (!late.getOverdue().isEmpty()) {
            Mod.LOGGER
               .error(
                  "[SBW PROJECTILE] {} impacting round removal(s) waited {} ms, past the wall bound of {} ms ({} client ticks at 20 TPS, the lost-removal bound), without a frame showing the round at rest on the impact point ({} still flying to it; one: due at rest at presented step {}, presented step {}, {} frame(s) rendered since it was due); removed without it",
                  late.getOverdue().size(),
                  late.getOverdueWaitedNs() / 1000000L,
                  5000L,
                  100,
                  late.getOverdueFlying(),
                  this.step(late.getOverdueDueAtRest()),
                  this.step(late.getOverduePresented()),
                  late.getOverdueFramesSinceDue()
               );
         }

         if (!late.isEmpty()) {
            this.removeAll(CollectionsKt.plus(CollectionsKt.plus(CollectionsKt.plus(late.getStalled(), late.getFaulty()), late.getOverdue()), late.getGone()));
         }
      }
   }

   private final String step(double value) {
      String var10000;
      if (Double.isNaN(value)) {
         var10000 = "unknown";
      } else {
         String var3 = "%.2f";
         Locale var4 = Locale.ROOT;
         Object[] var5 = new Object[]{value};
         var10000 = String.format(var4, var3, Arrays.copyOf(var5, var5.length));
         Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      }

      return var10000;
   }

   private final void reportStalls(long now, boolean force) {
      if (stalledRemovals != 0) {
         if (force || lastStallReport == Long.MIN_VALUE || now - lastStallReport > 10000000000L) {
            lastStallReport = now;
            Mod.LOGGER
               .warn(
                  "[SBW PROJECTILE] {} impacting round removal(s) removed during a client frame stall (no frame rendered for up to {} client ticks; {} stall(s)); not shown at their impact point because no frame was drawn{}",
                  stalledRemovals,
                  longestStall,
                  stalls,
                  force ? " (logged at disconnect)" : ""
               );
            stalledRemovals = 0;
            stalls = 0;
            longestStall = 0L;
         }
      }
   }

   @SubscribeEvent
   public static void __sub_loggedOut_3(@NotNull LoggingOut event) {
      INSTANCE.loggedOut(event);
   }

   public final void loggedOut(@NotNull LoggingOut event) {
      Intrinsics.checkNotNullParameter(event, "event");
      StallHoldReport.flush();
      PresentationReport.flush();
      if (lostCount > 0) {
         this.logLost(" (logged at disconnect)");
      }

      heldLongReports.flush();
      UnmatchedImpactPoints.flush();
      ProjectileDrawReport.flush();
      ContactEaseClient.clear();
      this.reportStalls(System.nanoTime(), true);
      lastStallReport = Long.MIN_VALUE;
      stallEpisode = Long.MIN_VALUE;
      ClientServerClock.reset();
      removals.clear();
   }

   @JvmStatic
   public static final boolean removalDeferred(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Level level = entity.level();
      int id = entity.getId();
      return removals.any(_a0 -> ClientImpactRemoval.removalDeferred$lambda$4(level, id, _a0));
   }

   @JvmStatic
   public static final void heldLong(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      heldLongReports.add(EntityType.getKey(entity.getType()) + " " + entity.getStringUUID() + " at " + entity.position(), System.nanoTime());
   }

   @JvmStatic
   public static final void removeLost(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Level var3 = entity.level();
      ClientLevel var10000 = var3 instanceof ClientLevel ? (ClientLevel)var3 : null;
      if ((var3 instanceof ClientLevel ? (ClientLevel)var3 : null) == null) {
         throw new IllegalStateException(("removeLost on a non-client level for " + entity.getUUID()).toString());
      } else {
         ClientLevel level = var10000;
         int var2 = lostCount++;
         lostExample = EntityType.getKey(entity.getType()) + " " + entity.getStringUUID() + " at " + entity.position();
         INSTANCE.reportLost(System.nanoTime());
         removing = true;

         try {
            level.removeEntity(entity.getId(), RemovalReason.DISCARDED);
         } finally {
            removing = false;
         }
      }
   }

   private final void reportLost(long now) {
      if (lostCount != 0) {
         if (lastLostReport == Long.MIN_VALUE || now - lastLostReport > 10000000000L) {
            lastLostReport = now;
            this.logLost("");
         }
      }
   }

   private final void logLost(String suffix) {
      Mod.LOGGER
         .error(
            "[SBW PROJECTILE] {} client-flown round(s) waited {} ticks for a server removal that never came; removed on the client (last: {}){}",
            lostCount,
            100,
            lostExample,
            suffix
         );
      lostCount = 0;
   }

   private final void removeAll(List<ClientImpactRemoval.Pending> items) {
      ClientLevel current = Minecraft.getInstance().level;
      removing = true;

      try {
         for (ClientImpactRemoval.Pending item : items) {
            if (item.getLevel() == current) {
               item.getLevel().removeEntity(item.getId(), item.getReason());
            }
         }
      } finally {
         removing = false;
      }
   }

   private final Vec3 replayContact(Vec3 from, Vec3 to, UUID source) {
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return null;
      } else {
         ClientLevel level = var10000;
         ClientImpactClip.Contact var5 = ClientImpactClip.INSTANCE.clip((Level)level, null, from, to, _a0 -> ClientImpactRemoval.replayContact$lambda$6(source, _a0), _a0 -> ClientImpactRemoval.replayContact$lambda$7(level, _a0), ClientImpactClip.BodyTest.SHELL, null, null);
         return var5 != null ? var5.getPoint() : null;
      }
   }

   private static final DeferredRemovals.RoundTimes removals$lambda$0(ClientImpactRemoval.Pending it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.roundTimes(it);
   }

   private static final Vec3 _init_$lambda$1(Vec3 from, Vec3 to, UUID source) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      return INSTANCE.replayContact(from, to, source);
   }

   private static final boolean frameEnded$lambda$3(ClientLevel $current, ClientImpactRemoval.Pending it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getLevel() != $current || INSTANCE.ready(it);
   }

   private static final boolean removalDeferred$lambda$4(Level $level, int $id, ClientImpactRemoval.Pending it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getLevel() == $level && it.getId() == $id;
   }

   private static final Unit heldLongReports$lambda$5(int count, String example, String suffix) {
      Intrinsics.checkNotNullParameter(example, "example");
      Intrinsics.checkNotNullParameter(suffix, "suffix");
      Mod.LOGGER
         .error(
            "[SBW PROJECTILE] {} client-flown round(s) at rest on a contact were held for far flight by the server for more than {} server ticks ({} s, the server's own long-hold ERROR interval) with no state; kept, still waiting for the server's removal (last: {}){}",
            count,
            600L,
            30L,
            example,
            suffix
         );
      return Unit.INSTANCE;
   }

   private static final boolean replayContact$lambda$6(UUID $source, Entity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return $source != null && (Intrinsics.areEqual(it.getUUID(), $source) || Intrinsics.areEqual(it.getRootVehicle().getUUID(), $source));
   }

   private static final BlockHitResult replayContact$lambda$7(ClientLevel $level, ClipContext context) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(context, "context");
      BlockHitResult var10000 = $level.clip(context);
      Intrinsics.checkNotNullExpressionValue(var10000, "clip(...)");
      return var10000;
   }

   static {
      FlightRoundReplay.Companion.setClipper(ClientImpactRemoval::_init_$lambda$1);
      FlightRoundReplay.Companion.setClock(new FlightRoundReplay.ServerClock() {
         @Override
         public Long latest() {
            Long var1 = ClientServerClock.getLatest();
            long it = var1.longValue();
            int $i$a$_takeIf_ClientImpactRemoval$2$latest$1 = 0;
            return ClientServerClock.getReceived() > 0L ? var1 : null;
         }

         @Override
         public boolean stale() {
            return ClientServerClock.stale(System.nanoTime());
         }
      });
   }

      private static final class Pending {
      @NotNull
      private final ClientLevel level;
      private final int id;
      @NotNull
      private final RemovalReason reason;

      public Pending(@NotNull ClientLevel level, int id, @NotNull RemovalReason reason) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(reason, "reason");
         this.level = level;
         this.id = id;
         this.reason = reason;
      }

      @NotNull
      public final ClientLevel getLevel() {
         return this.level;
      }

      public final int getId() {
         return this.id;
      }

      @NotNull
      public final RemovalReason getReason() {
         return this.reason;
      }
   }
}
