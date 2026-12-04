package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock
import com.atsuishio.superbwarfare.api.projectile.ContactEase
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.api.projectile.ContactEase.Allowance
import com.atsuishio.superbwarfare.api.projectile.ContactEase.Kind
import com.atsuishio.superbwarfare.client.DrawTracker.Counts
import java.util.Arrays
import java.util.EnumMap
import java.util.UUID
import java.util.Map.Entry
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3
import org.apache.logging.log4j.Logger

internal object ProjectileDrawReport {
   private const val ERROR_EVERY_NS: Long = 10000000000L
   private const val INFO_EVERY_NS: Long = 30000000000L
   public const val STALL_WINDOW_NS: Long = 1000000000L
   private final val tracker: DrawTracker = DrawTracker(0, 1, null)
   private final var lastErrorNs: Long = java.lang.Long.MIN_VALUE
   private final var lastStallNs: Long = java.lang.Long.MIN_VALUE
   private final var lastInfoNs: Long = java.lang.Long.MIN_VALUE
   private final var shownLate: Int
   private final var shownPartway: Int
   private final var originLate: Int
   private final val lastEasedNs: EnumMap<Kind, Long> = EnumMap(ContactEase.Kind::class.java)

   public fun drawn(entity: Entity, drawn: Vec3, replay: Boolean) {
      if (entity is SmoothedBallisticProjectile && (entity as SmoothedBallisticProjectile).smoothsBallisticFlight()) {
         val nowNs: Long = System.nanoTime()
         val stallEndNs: Long = ClientServerClock.getLastLongGapEndNs()
         val clockStale: Boolean = ClientServerClock.stale(nowNs)
         val var10000: DrawTracker = tracker
         val var10001: UUID = entity.getUUID()
         val var10003: Vec3 = entity.getDeltaMovement()
         val back: Double = var10000.note(var10001, drawn, var10003, replay, nowNs, stallEndNs, clockStale, ProjectileDrawReport::drawn$lambda$0)
         if (back > 0.05) {
            val var13: Logger = Mod.LOGGER
            val var12: Array<Any> = new Object[]{back}
            val var10002: java.lang.String = java.lang.String.format("%.3f", Arrays.copyOf(var12, var12.length))
            var13.debug(
               "[SBW PROJECTILE] Drawn back {} blocks: {} {} client tick {} at {} ns via {}; newest server stall ended {}",
               var10002,
               EntityType.getKey(entity.getType()),
               entity.getStringUUID(),
               entity.tickCount,
               nowNs,
               if (replay) "replay sample" else "entity",
               if (stallEndNs == java.lang.Long.MIN_VALUE) "never" else "${(nowNs - stallEndNs) / 1000000.toLong()} ms before"
            )
         }
      }
   }

   public fun expectEase(id: UUID, allowance: Allowance, nowNs: Long) {
      tracker.expect(id, allowance, nowNs)
   }

   public fun originAfterFirstDraw() {
      val var1: Int = originLate++
   }

   public fun firstShown(age: Double) {
      if (age >= 5.0) {
         val var3: Int = shownLate++
      } else if (age >= 1.0) {
         val var4: Int = shownPartway++
      }
   }

   @JvmStatic
   public fun tick(nowNs: Long) {
      if (tracker.getBack().getFrames() > 0 && (lastErrorNs == java.lang.Long.MIN_VALUE || nowNs - lastErrorNs > 10000000000L)) {
         lastErrorNs = nowNs
         INSTANCE.logBack("")
      }

      if (tracker.getStallOvershoot().getFrames() > 0 && (lastStallNs == java.lang.Long.MIN_VALUE || nowNs - lastStallNs > 10000000000L)) {
         lastStallNs = nowNs
         INSTANCE.logStallOvershoot("")
      }

      for (Entry var3 : tracker.getEased().entrySet()) {
         val kind: ContactEase.Kind = var3.getKey() as ContactEase.Kind
         val counts: DrawTracker.Counts = var3.getValue() as DrawTracker.Counts
         val last: java.lang.Long = lastEasedNs.get(kind)
         if (counts.getFrames() > 0 && (last == null || nowNs - last > 10000000000L)) {
            lastEasedNs.put(kind, nowNs)
            INSTANCE.logEased(kind, counts, "")
         }
      }

      if (shownLate + shownPartway + originLate > 0 && (lastInfoNs == java.lang.Long.MIN_VALUE || nowNs - lastInfoNs > 30000000000L)) {
         lastInfoNs = nowNs
         INSTANCE.logShown("")
      }
   }

   @JvmStatic
   public fun flush() {
      if (tracker.getBack().getFrames() > 0) {
         INSTANCE.logBack(" (logged at disconnect)")
      }

      if (tracker.getStallOvershoot().getFrames() > 0) {
         INSTANCE.logStallOvershoot(" (logged at disconnect)")
      }

      for (Entry var1 : tracker.getEased().entrySet()) {
         val kind: ContactEase.Kind = var1.getKey() as ContactEase.Kind
         val counts: DrawTracker.Counts = var1.getValue() as DrawTracker.Counts
         if (counts.getFrames() > 0) {
            INSTANCE.logEased(kind, counts, " (logged at disconnect)")
         }
      }

      lastEasedNs.clear()
      if (shownLate + shownPartway + originLate > 0) {
         INSTANCE.logShown(" (logged at disconnect)")
      }

      tracker.clear()
   }

   private fun logEased(kind: Kind, c: Counts, suffix: String) {
      val var10000: Logger = Mod.LOGGER
      val var10002: java.lang.String = kind.warning
      val var10003: Int = c.getFrames()
      val var10004: Int = c.getRounds()
      val var5: Array<Any> = new Object[]{c.getWorst()}
      val var10005: java.lang.String = java.lang.String.format("%.3f", Arrays.copyOf(var5, var5.length))
      var10000.warn("[SBW PROJECTILE] {}: {} frame(s) on {} round(s), worst {} blocks: {}{}", var10002, var10003, var10004, var10005, c.getWorstLabel(), suffix)
      c.reset()
   }

   private fun logBack(suffix: String) {
      val b: DrawTracker.Counts = tracker.getBack()
      val var10000: Logger = Mod.LOGGER
      val var10002: Int = b.getFrames()
      val var10003: Int = b.getRounds()
      val var10004: Int = b.getFrames() - b.getFramesReplay()
      val var10005: Int = b.getFramesReplay()
      val var4: Array<Any> = new Object[]{b.getWorst()}
      val var10006: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var4, var4.length))
      var10000.error(
         "[SBW PROJECTILE] Drawn rounds moved back along their flight: {} frame(s) on {} round(s) ({} drawn from the entity, {} from a replay sample), worst {} blocks: {}{}",
         var10002,
         var10003,
         var10004,
         var10005,
         var10006,
         b.getWorstLabel(),
         suffix
      )
      b.reset()
   }

   private fun logStallOvershoot(suffix: String) {
      val s: DrawTracker.Counts = tracker.getStallOvershoot()
      val var10000: Logger = Mod.LOGGER
      val var10002: Int = s.getRounds()
      val var4: Array<Any> = new Object[]{s.getWorst()}
      val var10003: java.lang.String = java.lang.String.format("%.2f", Arrays.copyOf(var4, var4.length))
      var10000.warn(
         "[SBW PROJECTILE] Stall overshoot corrected: {} round(s) moved back up to {} blocks right after a server stall ({} frame(s); they flew on up to {} steps ahead while the server stopped and then met their real contact behind): {}{}",
         var10002,
         var10003,
         s.getFrames(),
         8,
         s.getWorstLabel(),
         suffix
      )
      s.reset()
   }

   private fun logShown(suffix: String) {
      Mod.LOGGER
         .info(
            "[SBW PROJECTILE] Muzzle ease: {} round(s) first shown after the {}-tick window (drawn on their flight, no ease), {} first shown partway (ease continued from their flight age), {} whose muzzle arrived after they were first drawn (kept on their flight, no ease){}",
            shownLate,
            5,
            shownPartway,
            originLate,
            suffix
         )
      shownLate = 0
      shownPartway = 0
      originLate = 0
   }

   @JvmStatic
   fun `drawn$lambda$0`(`$entity`: Entity): java.lang.String {
      return "${EntityType.getKey(`$entity`.getType())} ${`$entity`.getStringUUID()} (client tick ${`$entity`.tickCount})"
   }
}
