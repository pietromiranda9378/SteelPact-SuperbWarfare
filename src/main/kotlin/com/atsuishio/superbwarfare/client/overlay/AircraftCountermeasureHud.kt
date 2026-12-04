package com.atsuishio.superbwarfare.client.overlay

import java.util.Arrays
import java.util.Locale

internal object AircraftCountermeasureHud {
   public const val RADAR_LOCK: String = "RADAR LOCK"
   public const val INCOMING: String = "INCOMING"
   public const val CYCLE_MILLIS: Long = 700L
   public const val FLASH_MILLIS: Long = 500L

   public fun rows(
      flares: Boolean,
      chaff: Boolean,
      flareStock: Int,
      chaffStock: Int,
      unlimited: Boolean,
      flareCooldown: Int,
      chaffCooldown: Int,
      chaffActive: Boolean,
      flareKey: String,
      chaffKey: String,
      respondFlare: Boolean = false,
      respondChaff: Boolean = false,
      flareNeeded: Int = 2,
      chaffNeeded: Int = 1
   ): List<com.atsuishio.superbwarfare.client.overlay.AircraftCountermeasureHud.Row> {
      val var15: java.util.List = CollectionsKt.createListBuilder()
      if (flares) {
         var15.add(rows$lambda$2$row(unlimited, "FLARES", flareStock, flareNeeded, flareCooldown, false, flareKey, respondFlare))
      }

      if (chaff) {
         var15.add(rows$lambda$2$row(unlimited, "CHAFF", chaffStock, chaffNeeded, chaffCooldown, chaffActive, chaffKey, respondChaff))
      }

      return CollectionsKt.build(var15)
   }

   public fun respondFlare(flags: Int): Boolean {
      return (flags and 6) != 0
   }

   public fun respondChaff(flags: Int, threat: Int): Boolean {
      return (flags and 8) != 0 || threat >= 2
   }

   public fun incoming(flags: Int, threat: Int): Boolean {
      return (flags and 1) != 0 || threat >= 2
   }

   public fun warning(radarLock: Boolean, incoming: Boolean, elapsedMillis: Long): String? {
      return if (radarLock && incoming)
         (if (RangesKt.coerceAtLeast(elapsedMillis, 0L) / 700L % 2L == 0L) "RADAR LOCK" else "INCOMING")
         else
         (if (incoming) "INCOMING" else (if (radarLock) "RADAR LOCK" else null))
   }

   public fun flashOn(millis: Long): Boolean {
      return Math.floorMod(millis, 500L) < 300L
   }

   @JvmStatic
   fun `rows$lambda$2$row`(
      `$unlimited`: Boolean, label: java.lang.String, count: Int, needed: Int, ticks: Int, active: Boolean, key: java.lang.String, respond: Boolean
   ): AircraftCountermeasureHud.Row {
      var var10001: java.lang.String = if (`$unlimited`) "∞" else java.lang.String.valueOf(RangesKt.coerceAtLeast(count, 0))
      val var8: Int = ticks
      val var17: Boolean = var8.intValue() > 0
      var var10000: java.lang.String = label
      var10001 = var10001
      var var10002: java.lang.String = key
      val var10003: Int = if (var17) var8 else null
      val var29: java.lang.String
      if ((if (var17) var8 else null) != null) {
         val var24: Int = var10003.intValue()
         val var11: Locale = Locale.ROOT
         val var13: Array<Any> = new Object[]{var24.toDouble() / 20.0}
         var10000 = java.lang.String.format(var11, "%.1fs", Arrays.copyOf(var13, var13.length))
         var10000 = label
         var10001 = var10001
         var10002 = key
         var29 = var10000
      } else {
         var29 = null
      }

      return AircraftCountermeasureHud.Row(
         var10000, var10001, var10002, var29, if (active) "ACTIVE" else (if (!`$unlimited` && count < needed) "LOAD $needed" else "READY"), respond
      )
   }

   public data class Row(label: String, ammo: String, keyLabel: String, cooldown: String?, status: String, respond: Boolean = false) {
      public final val label: String
      public final val ammo: String
      public final val keyLabel: String
      public final val cooldown: String?
      public final val status: String
      public final val respond: Boolean

      public final val ready: Boolean
         public final get() {
            return this.status == "READY" && this.cooldown == null
         }


      init {
         this.label = label
         this.ammo = ammo
         this.keyLabel = keyLabel
         this.cooldown = cooldown
         this.status = status
         this.respond = respond
      }

      public operator fun component1(): String {
         return this.label
      }

      public operator fun component2(): String {
         return this.ammo
      }

      public operator fun component3(): String {
         return this.keyLabel
      }

      public operator fun component4(): String? {
         return this.cooldown
      }

      public operator fun component5(): String {
         return this.status
      }

      public operator fun component6(): Boolean {
         return this.respond
      }

      public fun copy(
         label: String = this.label,
         ammo: String = this.ammo,
         keyLabel: String = this.keyLabel,
         cooldown: String? = this.cooldown,
         status: String = this.status,
         respond: Boolean = this.respond
      ): com.atsuishio.superbwarfare.client.overlay.AircraftCountermeasureHud.Row {
         return AircraftCountermeasureHud.Row(label, ammo, keyLabel, cooldown, status, respond)
      }

      public override fun toString(): String {
         return "Row(label=${this.label}, ammo=${this.ammo}, keyLabel=${this.keyLabel}, cooldown=${this.cooldown}, status=${this.status}, respond=${this.respond})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((this.label.hashCode() * 31 + this.ammo.hashCode()) * 31 + this.keyLabel.hashCode()) * 31
                              + (if (this.cooldown == null) 0 else this.cooldown.hashCode())
                        )
                        * 31
                     + this.status.hashCode()
               )
               * 31
            + java.lang.Boolean.hashCode(this.respond)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftCountermeasureHud.Row) {
            return false
         } else {
            val var2: AircraftCountermeasureHud.Row = other as AircraftCountermeasureHud.Row
            if (!(this.label == (other as AircraftCountermeasureHud.Row).label)) {
               return false
            } else if (!(this.ammo == var2.ammo)) {
               return false
            } else if (!(this.keyLabel == var2.keyLabel)) {
               return false
            } else if (!(this.cooldown == var2.cooldown)) {
               return false
            } else if (!(this.status == var2.status)) {
               return false
            } else {
               return this.respond == var2.respond
            }
         }
      }
   }
}
