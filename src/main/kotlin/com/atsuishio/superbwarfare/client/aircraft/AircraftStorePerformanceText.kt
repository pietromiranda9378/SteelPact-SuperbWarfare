package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance.Figure
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance.Stats
import java.util.Arrays
import java.util.Locale
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

internal object AircraftStorePerformanceText {
   private const val STANDARD_GRAVITY: Double = 9.80665
   private const val TICKS: Double = 20.0

   public fun lines(stats: Stats): List<com.atsuishio.superbwarfare.client.aircraft.AircraftStorePerformanceText.Line> {
      var var2: Array<AircraftStorePerformanceText.Line> = new AircraftStorePerformanceText.Line[]{
         this.line("Turn rate", stats.getTurnRateDegreesPerSecond(), AircraftStorePerformanceText::lines$lambda$0),
         this.line("Explosive mass", stats.getExplosiveKgTnt(), AircraftStorePerformanceText::lines$lambda$1),
         this.line("Acceleration", stats.getAccelerationBlocksPerTickSquared(), AircraftStorePerformanceText::lines$lambda$2),
         null
      }
      var var10000: Array<AircraftStorePerformanceText.Line> = var2
      var var10001: Byte = 3
      val var10002: java.lang.Double = stats.getTopSpeedMach()
      val var21: AircraftStorePerformanceText.Line
      if (var10002 != null) {
         val var9: AircraftStorePerformanceText.Line = AircraftStorePerformanceText.Line(
            "Top speed", "Mach ${INSTANCE.number(var10002.doubleValue())}", true, "tips.superbwarfare.aircraft_store.top_speed_mach"
         )
         var10000 = var2
         var10001 = 3
         var21 = var9
      } else {
         var21 = this.line("Top speed", stats.getTopSpeedBlocksPerTick(), AircraftStorePerformanceText::lines$lambda$4)
      }

      var10000[var10001] = var21
      val var18: java.util.Collection = CollectionsKt.listOf(var2)
      var2 = new AircraftStorePerformanceText.Line[2]
      var var19: Array<AircraftStorePerformanceText.Line> = var2
      var var22: Byte = 0
      var var10003: java.lang.Double = stats.getMaxLoadFactorG()
      val var24: AircraftStorePerformanceText.Line
      if (var10003 != null) {
         val var10: AircraftStorePerformanceText.Line = AircraftStorePerformanceText.Line(
            "Max load", "${INSTANCE.number(var10003.doubleValue())} G", true, "tips.superbwarfare.aircraft_store.max_load"
         )
         var19 = var2
         var22 = 0
         var24 = var10
      } else {
         var24 = null
      }

      var19[var22] = var24
      var var20: Array<AircraftStorePerformanceText.Line> = var2
      var var23: Byte = 1
      var10003 = stats.getMotorBurnSeconds()
      val var26: AircraftStorePerformanceText.Line
      if (var10003 != null) {
         val var17: AircraftStorePerformanceText.Line = AircraftStorePerformanceText.Line(
            "Motor burn", "${INSTANCE.number(var10003.doubleValue())} s", true, "tips.superbwarfare.aircraft_store.motor_burn"
         )
         var20 = var2
         var23 = 1
         var26 = var17
      } else {
         var26 = null
      }

      var20[var23] = var26
      return CollectionsKt.plus(var18, CollectionsKt.listOfNotNull(var2))
   }

   private fun line(label: String, figure: Figure, format: (Double) -> String): com.atsuishio.superbwarfare.client.aircraft.AircraftStorePerformanceText.Line {
      val var10000: java.lang.Double = figure.getValue()
      val var7: AircraftStorePerformanceText.Line
      if (var10000 != null) {
         var7 = AircraftStorePerformanceText.Line(label, format.invoke(var10000.doubleValue()) as java.lang.String, true, null, 8, null)
      } else {
         var7 = new AircraftStorePerformanceText.Line
         var var10003: java.lang.String = figure.getReason()
         if (var10003 == null) {
            var10003 = "Unknown"
         }

         var7./* $VF: Unable to resugar constructor */<init>(label, var10003, false, null, 8, null)
      }

      return var7
   }

   public fun number(value: Double): String {
      var var10000: java.lang.String
      if (value >= 100.0) {
         val var4: Locale = Locale.ROOT
         val var6: Array<Any> = new Object[]{value}
         var10000 = java.lang.String.format(var4, "%.0f", Arrays.copyOf(var6, var6.length))
      } else if (value >= 10.0) {
         val var7: Locale = Locale.ROOT
         val var11: Array<Any> = new Object[]{value}
         var10000 = java.lang.String.format(var7, "%.1f", Arrays.copyOf(var11, var11.length))
         var10000 = StringsKt.removeSuffix(var10000, ".0")
      } else {
         val var8: Locale = Locale.ROOT
         val var12: Array<Any> = new Object[]{value}
         var10000 = java.lang.String.format(var8, "%.2f", Arrays.copyOf(var12, var12.length))
         var10000 = StringsKt.removeSuffix(StringsKt.trimEnd(var10000, new char[]{'0'}), ".")
      }

      return var10000
   }

   @JvmStatic
   fun `lines$lambda$0`(it: Double): java.lang.String {
      return "${INSTANCE.number(it)}°/s"
   }

   @JvmStatic
   fun `lines$lambda$1`(it: Double): java.lang.String {
      return "${INSTANCE.number(it)} kg TNT"
   }

   @JvmStatic
   fun `lines$lambda$2`(it: Double): java.lang.String {
      return "${INSTANCE.number(it * 20.0 * 20.0)} m/s² (${INSTANCE.number(it * 20.0 * 20.0 / 9.80665)} g)"
   }

   @JvmStatic
   fun `lines$lambda$4`(it: Double): java.lang.String {
      return "${INSTANCE.number(it * 20.0)} m/s (${INSTANCE.number(it * 20.0 * 3.6)} km/h)"
   }

      public data class Line(label: String, value: String, known: Boolean, langKey: String? = null) {
      public final val label: String
      public final val value: String
      public final val known: Boolean
      public final val langKey: String?

      init {
         this.label = label
         this.value = value
         this.known = known
         this.langKey = langKey
      }

      public override fun toString(): String {
         return "${this.label}: ${this.value}"
      }

      public fun component(): Component {
         if (this.langKey != null) {
            val var10000: MutableComponent = Component.translatable(this.langKey, new Object[]{this.value})
            if (var10000 != null) {
               return var10000 as Component
            }
         }

         val var4: MutableComponent = Component.literal(this.toString())
         return var4 as Component
      }

      public operator fun component1(): String {
         return this.label
      }

      public operator fun component2(): String {
         return this.value
      }

      public operator fun component3(): Boolean {
         return this.known
      }

      public operator fun component4(): String? {
         return this.langKey
      }

      public fun copy(label: String = this.label, value: String = this.value, known: Boolean = this.known, langKey: String? = this.langKey): com.atsuishio.superbwarfare.client.aircraft.AircraftStorePerformanceText.Line {
         return AircraftStorePerformanceText.Line(label, value, known, langKey)
      }

      public override fun hashCode(): Int {
         return ((this.label.hashCode() * 31 + this.value.hashCode()) * 31 + java.lang.Boolean.hashCode(this.known)) * 31
            + (if (this.langKey == null) 0 else this.langKey.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftStorePerformanceText.Line) {
            return false
         } else {
            val var2: AircraftStorePerformanceText.Line = other as AircraftStorePerformanceText.Line
            if (!(this.label == (other as AircraftStorePerformanceText.Line).label)) {
               return false
            } else if (!(this.value == var2.value)) {
               return false
            } else if (this.known != var2.known) {
               return false
            } else {
               return this.langKey == var2.langKey
            }
         }
      }
   }
}
