package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock;
import com.atsuishio.superbwarfare.api.projectile.ContactEase;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public final class ProjectileDrawReport {
   @NotNull
   public static final ProjectileDrawReport INSTANCE = new ProjectileDrawReport();
   private static final long ERROR_EVERY_NS = 10000000000L;
   private static final long INFO_EVERY_NS = 30000000000L;
   public static final long STALL_WINDOW_NS = 1000000000L;
   @NotNull
   private static final DrawTracker tracker = new DrawTracker(0, 1, null);
   private static long lastErrorNs = Long.MIN_VALUE;
   private static long lastStallNs = Long.MIN_VALUE;
   private static long lastInfoNs = Long.MIN_VALUE;
   private static int shownLate;
   private static int shownPartway;
   private static int originLate;
   @NotNull
   private static final EnumMap<ContactEase.Kind, Long> lastEasedNs = new EnumMap<>(ContactEase.Kind.class);

   private ProjectileDrawReport() {
   }

   public final void drawn(@NotNull Entity entity, @NotNull Vec3 drawn, boolean replay) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(drawn, "drawn");
      if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
         long nowNs = System.nanoTime();
         long stallEndNs = ClientServerClock.getLastLongGapEndNs();
         boolean clockStale = ClientServerClock.stale(nowNs);
         DrawTracker var10000 = tracker;
         UUID var10001 = entity.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
         Vec3 var10003 = entity.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10003, "getDeltaMovement(...)");
         double back = var10000.note(var10001, drawn, var10003, replay, nowNs, stallEndNs, clockStale, () -> ProjectileDrawReport.drawn$lambda$0(entity));
         if (back > 0.05) {
            Logger var13 = Mod.LOGGER;
            String var11 = "%.3f";
            Object[] var12 = new Object[]{back};
            String var10002 = String.format(var11, Arrays.copyOf(var12, var12.length));
            Intrinsics.checkNotNullExpressionValue(var10002, "format(...)");
            var13.debug(
               "[SBW PROJECTILE] Drawn back {} blocks: {} {} client tick {} at {} ns via {}; newest server stall ended {}",
               var10002,
               EntityType.getKey(entity.getType()),
               entity.getStringUUID(),
               entity.tickCount,
               nowNs,
               replay ? "replay sample" : "entity",
               stallEndNs == Long.MIN_VALUE ? "never" : (nowNs - stallEndNs) / 1000000 + " ms before"
            );
         }
      }
   }

   public final void expectEase(@NotNull UUID id, @NotNull ContactEase.Allowance allowance, long nowNs) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(allowance, "allowance");
      tracker.expect(id, allowance, nowNs);
   }

   public final void originAfterFirstDraw() {
      int var1 = originLate++;
   }

   public final void firstShown(double age) {
      if (age >= 5.0) {
         int var3 = shownLate++;
      } else if (age >= 1.0) {
         int var4 = shownPartway++;
      }
   }

   @JvmStatic
   public static final void tick(long nowNs) {
      if (tracker.getBack().getFrames() > 0 && (lastErrorNs == Long.MIN_VALUE || nowNs - lastErrorNs > 10000000000L)) {
         lastErrorNs = nowNs;
         INSTANCE.logBack("");
      }

      if (tracker.getStallOvershoot().getFrames() > 0 && (lastStallNs == Long.MIN_VALUE || nowNs - lastStallNs > 10000000000L)) {
         lastStallNs = nowNs;
         INSTANCE.logStallOvershoot("");
      }

      for (Entry var3 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)tracker.getEased().entrySet()) {
         ContactEase.Kind kind = (ContactEase.Kind)var3.getKey();
         DrawTracker.Counts counts = (DrawTracker.Counts)var3.getValue();
         Long last = lastEasedNs.get(kind);
         if (counts.getFrames() > 0 && (last == null || nowNs - last > 10000000000L)) {
            Long var7 = nowNs;
            lastEasedNs.put(kind, var7);
            INSTANCE.logEased(kind, counts, "");
         }
      }

      if (shownLate + shownPartway + originLate > 0 && (lastInfoNs == Long.MIN_VALUE || nowNs - lastInfoNs > 30000000000L)) {
         lastInfoNs = nowNs;
         INSTANCE.logShown("");
      }
   }

   @JvmStatic
   public static final void flush() {
      if (tracker.getBack().getFrames() > 0) {
         INSTANCE.logBack(" (logged at disconnect)");
      }

      if (tracker.getStallOvershoot().getFrames() > 0) {
         INSTANCE.logStallOvershoot(" (logged at disconnect)");
      }

      for (Entry var1 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)tracker.getEased().entrySet()) {
         ContactEase.Kind kind = (ContactEase.Kind)var1.getKey();
         DrawTracker.Counts counts = (DrawTracker.Counts)var1.getValue();
         if (counts.getFrames() > 0) {
            INSTANCE.logEased(kind, counts, " (logged at disconnect)");
         }
      }

      lastEasedNs.clear();
      if (shownLate + shownPartway + originLate > 0) {
         INSTANCE.logShown(" (logged at disconnect)");
      }

      tracker.clear();
   }

   private final void logEased(ContactEase.Kind kind, DrawTracker.Counts c, String suffix) {
      Logger var10000 = Mod.LOGGER;
      String var10002 = kind.getWarning();
      Integer var10003 = c.getFrames();
      Integer var10004 = c.getRounds();
      String var4 = "%.3f";
      Object[] var5 = new Object[]{c.getWorst()};
      String var10005 = String.format(var4, Arrays.copyOf(var5, var5.length));
      Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
      var10000.warn("[SBW PROJECTILE] {}: {} frame(s) on {} round(s), worst {} blocks: {}{}", var10002, var10003, var10004, var10005, c.getWorstLabel(), suffix);
      c.reset();
   }

   private final void logBack(String suffix) {
      DrawTracker.Counts b = tracker.getBack();
      Logger var10000 = Mod.LOGGER;
      Integer var10002 = b.getFrames();
      Integer var10003 = b.getRounds();
      Integer var10004 = b.getFrames() - b.getFramesReplay();
      Integer var10005 = b.getFramesReplay();
      String var3 = "%.2f";
      Object[] var4 = new Object[]{b.getWorst()};
      String var10006 = String.format(var3, Arrays.copyOf(var4, var4.length));
      Intrinsics.checkNotNullExpressionValue(var10006, "format(...)");
      var10000.error(
         "[SBW PROJECTILE] Drawn rounds moved back along their flight: {} frame(s) on {} round(s) ({} drawn from the entity, {} from a replay sample), worst {} blocks: {}{}",
         var10002,
         var10003,
         var10004,
         var10005,
         var10006,
         b.getWorstLabel(),
         suffix
      );
      b.reset();
   }

   private final void logStallOvershoot(String suffix) {
      DrawTracker.Counts s = tracker.getStallOvershoot();
      Logger var10000 = Mod.LOGGER;
      Integer var10002 = s.getRounds();
      String var3 = "%.2f";
      Object[] var4 = new Object[]{s.getWorst()};
      String var10003 = String.format(var3, Arrays.copyOf(var4, var4.length));
      Intrinsics.checkNotNullExpressionValue(var10003, "format(...)");
      var10000.warn(
         "[SBW PROJECTILE] Stall overshoot corrected: {} round(s) moved back up to {} blocks right after a server stall ({} frame(s); they flew on up to {} steps ahead while the server stopped and then met their real contact behind): {}{}",
         var10002,
         var10003,
         s.getFrames(),
         8,
         s.getWorstLabel(),
         suffix
      );
      s.reset();
   }

   private final void logShown(String suffix) {
      Mod.LOGGER
         .info(
            "[SBW PROJECTILE] Muzzle ease: {} round(s) first shown after the {}-tick window (drawn on their flight, no ease), {} first shown partway (ease continued from their flight age), {} whose muzzle arrived after they were first drawn (kept on their flight, no ease){}",
            shownLate,
            5,
            shownPartway,
            originLate,
            suffix
         );
      shownLate = 0;
      shownPartway = 0;
      originLate = 0;
   }

   private static final String drawn$lambda$0(Entity $entity) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      return EntityType.getKey($entity.getType()) + " " + $entity.getStringUUID() + " (client tick " + $entity.tickCount + ")";
   }
}
