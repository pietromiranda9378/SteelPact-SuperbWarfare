package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.Collections
import java.util.HashSet
import java.util.Random
import kotlin.enums.EnumEntries
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent

internal object AirlinerFailures {
   private final val ALERT: SoundEvent = SoundEvent.createVariableRangeEvent(Mod.Companion.loc("airliner_aural_alert"))
   private const val SECOND: Long = 1000000000L
   private const val HYD_DRAIN: Long = 20000000000L
   private const val FUEL_DRAIN: Long = 120000000000L
   private final var vehicleId: Int = -1
   private final var state: com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.State = AirlinerFailures.State()

   public fun current(): com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.State {
      return state
   }

   public fun update(vehicle: VehicleEntity) {
      if (vehicle.getId() != vehicleId) {
         vehicleId = vehicle.getId()
         state = AirlinerFailures.State()
      }

      var var10000: AircraftDamageLayout = AircraftDamageSections.layout(vehicle)
      if (var10000 != null) {
         val layout: AircraftDamageLayout = var10000
         val now: Long = System.nanoTime()
         var anyBroken: Boolean = false

         for (AircraftDamageSurface surface : var10000.getSurfaces()) {
            if (m.getKind() == "WING") {
               val side: Int = if (m.getId() == "wing_left") 0 else 1
               var index: Int = 0

               for (int var10 = surface.getSections().size(); index < var10; index++) {
                  val id: ResourceLocation = AircraftDamageSections.moduleId(m.getId(), index)
                  val fraction: Double = AircraftDamageSections.fraction(vehicle, id)
                  val gone: Boolean = AircraftDamageSections.gone(vehicle, id)
                  if (gone) {
                     anyBroken = true
                  }

                  val key: java.lang.String = "${m.getId()}:$index"
                  if ((gone || fraction < 0.5) && state.getSeen().add(key)) {
                     this.start(side, index, gone, now, vehicle.getId())
                  } else if (gone && state.getSeen().add("$key:gone")) {
                     this.controls(side, now, Random(now))
                  }
               }
            }
         }

         var var16: Int = 0

         for (int var18 = var10000.getEngines().size(); index < var18; index++) {
            if (AircraftDamageSections.engineFraction(vehicle, var16) <= 0.0 && state.getSeen().add("engine:$var16")) {
               this.post("${if (layout.getEngines().get(var16).getExhaust().x >= 0.0) "L" else "R"} ENG SHUTDOWN", AirlinerFailures.Level.CAUTION, now)
            }
         }

         if (!anyBroken && !state.getMessages().isEmpty() && AircraftDamageSections.fuselageFraction(vehicle) >= 0.999) {
            state = AirlinerFailures.State()
         }

         val var21: java.util.Iterator = state.getMessages().iterator()
         val var17: java.util.Iterator = var21

         while (var17.hasNext()) {
            var10000 = (AircraftDamageLayout)var17.next()
            if ((var10000 as AirlinerFailures.Message).getLevel() === AirlinerFailures.Level.WARNING
               && now >= (var10000 as AirlinerFailures.Message).getAt()
               && state.getSounded().add((var10000 as AirlinerFailures.Message).getText())) {
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ALERT, 1.0F, 0.9F) as SoundInstance)
            }
         }
      }
   }

   private fun start(side: Int, index: Int, gone: Boolean, now: Long, seed: Int) {
      val rnd: Random = Random(now xor seed.toLong() shl 20 xor index)
      val picks: java.util.List = ArrayList()

      for (int k = 0; k < 4; k++) {
         if (rnd.nextDouble() < 0.55) {
            picks.add(k)
         }
      }

      if (picks.isEmpty()) {
         picks.add(rnd.nextInt(4))
      }

      if (gone && !picks.contains(2)) {
         picks.add(2)
      }

      val var12: java.util.Iterator = picks.iterator()

      while (var12.hasNext()) {
         switch (((java.lang.Number)var12.next()).intValue()) {
            case 0:
               this.hydraulics(side, now)
               break
            case 1:
               this.fuel(side, now)
               break
            case 2:
               this.controls(side, now, rnd)
               break
            case 3:
               this.bleed(side, now, rnd)
            default:
         }
      }
   }

   private fun s(side: Int): String {
      return if (side == 0) "L" else "R"
   }

   private fun hydraulics(side: Int, now: Long) {
      if (state.getHydLeak()[side] == 0L) {
         state.getHydLeak()[side] = now
         this.post("${this.s(side)} HYD SYS LEAK", AirlinerFailures.Level.CAUTION, now)
         this.post("${this.s(side)} HYD PRESS", AirlinerFailures.Level.CAUTION, now + 4000000000L)
      }
   }

   private fun fuel(side: Int, now: Long) {
      if (state.getFuelLeak()[side] == 0L) {
         state.getFuelLeak()[side] = now
         this.post("FUEL UNBALANCE", AirlinerFailures.Level.CAUTION, now + 8000000000L)
         this.post("${this.s(side)} FUEL LOW PRESS", AirlinerFailures.Level.CAUTION, now + 25000000000L)
      }
   }

   private fun controls(side: Int, now: Long, rnd: Random) {
      this.post("AUTOPILOT DISC", AirlinerFailures.Level.WARNING, now)
      val surfaces: java.util.List = CollectionsKt.mutableListOf(new java.lang.String[]{"TRAILING EDGE FLAPS", "LEADING EDGE SLATS", "SPOILERS"})
      Collections.shuffle(surfaces, rnd)
      var var8: Int = 0

      for (int var7 = 1 + rnd.nextInt(2); k < var7; k++) {
         this.post(surfaces.get(var8) as java.lang.String, AirlinerFailures.Level.CAUTION, now + (1 + var8).toLong() * 1000000000L)
      }
   }

   private fun bleed(side: Int, now: Long, rnd: Random) {
      this.post(if (rnd.nextBoolean()) "${this.s(side)} BLEED LEAK" else "WING OVERHEAT", AirlinerFailures.Level.WARNING, now + 2000000000L)
   }

   private fun post(text: String, level: com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.Level, at: Long) {
      val `$this$none$iv`: java.lang.Iterable = state.getMessages()
      var var10000: Boolean
      if (`$this$none$iv` is java.util.Collection && (`$this$none$iv` as java.util.Collection).isEmpty()) {
         var10000 = true
      } else {
         val var7: java.util.Iterator = `$this$none$iv`.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var10000 = true
               break
            }

            if ((var7.next() as AirlinerFailures.Message).getText() == text) {
               var10000 = false
               break
            }
         }
      }

      if (var10000) {
         state.getMessages().add(AirlinerFailures.Message(text, level, at))
      }
   }

   public fun shown(now: Long = System.nanoTime()): List<com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.Message> {
      val `$this$filter$iv`: java.lang.Iterable = state.getMessages()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (now >= (`element$iv$iv` as AirlinerFailures.Message).getAt()) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      return CollectionsKt.sortedWith(
         `destination$iv$iv` as java.util.List, new AirlinerFailures$shown$$inlined$thenByDescending$1(new AirlinerFailures$shown$$inlined$compareBy$1())
      )
   }

   public fun hydQuantity(side: Int, now: Long = System.nanoTime()): Double {
      val t: Long = state.getHydLeak()[side]
      return if (t == 0L) 1.0 else RangesKt.coerceIn(1.0 - (now - t).toDouble() / 20000000000L.toDouble(), 0.0, 1.0)
   }

   public fun fuelLeft(side: Int, now: Long = System.nanoTime()): Double {
      val t: Long = state.getFuelLeak()[side]
      return if (t == 0L) 1.0 else RangesKt.coerceIn(1.0 - (now - t).toDouble() / 120000000000L.toDouble(), 0.0, 1.0)
   }

   public fun masterWarning(now: Long = System.nanoTime()): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.shown(now)
      val var10000: Boolean
      if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
         var10000 = false
      } else {
         for (Object element$iv : $this$any$iv) {
            if ((`element$iv` as AirlinerFailures.Message).getLevel() === AirlinerFailures.Level.WARNING) {
               return true
            }
         }

         var10000 = false
      }

      return var10000
   }

   public enum class Level {
      WARNING,
      CAUTION,
      ADVISORY
      @JvmStatic
      fun getEntries(): EnumEntries<AirlinerFailures.Level> {
         return $ENTRIES;
      }
   }

   public class Message(text: String, level: com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.Level, at: Long) {
      public final val text: String
      public final val level: com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.Level
      public final val at: Long

      init {
         this.text = text
         this.level = level
         this.at = at
      }
   }

   public class State {
      public final val messages: ArrayList<com.atsuishio.superbwarfare.client.flightdisplay.AirlinerFailures.Message> = ArrayList()
      public final val hydLeak: LongArray = new long[]{0L, 0L}
      public final val fuelLeak: LongArray = new long[]{0L, 0L}
      public final val seen: HashSet<String> = HashSet()
      public final val sounded: HashSet<String> = HashSet()
   }
}
