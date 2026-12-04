package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.Arrays
import java.util.Locale
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

public object AircraftRearmClient {
   private final var state: com.atsuishio.superbwarfare.client.aircraft.AircraftRearmClient.HudState?

   @JvmStatic
   public fun receive(json: JsonObject) {
      val var10000: JsonObject = json.getAsJsonObject("Rearm")
      if (var10000 != null) {
         val var4: AircraftRearmClient = INSTANCE

         var `$this$receive_u24lambda_u240`: Any
         try {
            `$this$receive_u24lambda_u240` = Result.constructor-impl(UUID.fromString(json.get("Vehicle").getAsString()))
         } catch (var9: java.lang.Throwable) {
            `$this$receive_u24lambda_u240` = Result.constructor-impl(ResultKt.createFailure(var9))
         }

         val var11: UUID = (if (Result.isFailure-impl(`$this$receive_u24lambda_u240`)) null else `$this$receive_u24lambda_u240`) as UUID
         if (var11 != null) {
            val var12: JsonElement = json.get("EntityId")
            if (var12 != null) {
               val var13: JsonElement = if (var12.isJsonPrimitive() && var12.getAsJsonPrimitive().isNumber()) var12 else null
               if (var13 != null) {
                  val entityId: Int = var13.getAsInt()
                  val var14: AircraftRearmClient.HudState = new AircraftRearmClient.HudState
                  val var10004: JsonElement = var10000.get("ShowPrompt")
                  val var15: Boolean = var10004 != null && var10004.getAsBoolean()
                  val var10005: JsonElement = var10000.get("Active")
                  val var16: Boolean = var10005 != null && var10005.getAsBoolean()
                  val var10006: JsonElement = var10000.get("Partial")
                  val var17: Boolean = var10006 != null && var10006.getAsBoolean()
                  val var10007: JsonElement = var10000.get("TicksLeft")
                  val var18: Int = if (var10007 != null) var10007.getAsInt() else 0
                  val var10008: JsonElement = var10000.get("TotalTicks")
                  val var19: Int = RangesKt.coerceAtLeast(if (var10008 != null) var10008.getAsInt() else 300, 1)
                  val var10009: JsonElement = var10000.get("PartialPending")
                  val var20: Boolean = var10009 != null && var10009.getAsBoolean()
                  val var10010: JsonElement = var10000.get("Notice")
                  var var21: java.lang.String = if (var10010 != null) var10010.getAsString() else null
                  if (var21 == null) {
                     var21 = ""
                  }

                  val var10011: JsonElement = var10000.get("Missing")
                  var var22: java.lang.String = if (var10011 != null) var10011.getAsString() else null
                  if (var22 == null) {
                     var22 = ""
                  }

                  var14./* $VF: Unable to resugar constructor */<init>(
                     var11, entityId, var15, var16, var17, var18, var19, var20, var21, var22, System.currentTimeMillis()
                  )
                  state = var14
                  return
               }
            }
         }
      }
   }

   @JvmStatic
   public fun clear() {
      state = null
   }

   @JvmStatic
   public fun renderHud(graphics: GuiGraphics, vehicle: VehicleEntity, width: Int, height: Int) {
      if (state != null) {
         val current: AircraftRearmClient.HudState = state
         if (state.getVehicleId() == vehicle.getUUID() && current.getEntityId() == vehicle.getId()) {
            val font: Font = Minecraft.getInstance().font
            val cx: Int = width / 2
            val baseY: Int = height / 2 + 28
            val nextY: java.lang.CharSequence = AircraftArmamentKeys.REARM.getTranslatedKeyMessage().getString()
            val keyLabel: java.lang.String = (if (StringsKt.isBlank(nextY)) "F" else nextY) as java.lang.String
            if (current.getActive()) {
               val var25: Double = current.getTicksLeft() / 20.0
               val var30: Double = RangesKt.coerceIn(1.0 - current.getTicksLeft().toDouble() / current.getTotalTicks().toDouble(), 0.0, 1.0)
               val var32: java.lang.String = if (current.getPartial()) "PARTIAL RE-ARMING" else "RE-ARMING"
               val left: Locale = Locale.ROOT
               val barW: Array<Any> = new Object[]{var32, var25}
               val var38: java.lang.String = java.lang.String.format(left, "%s  %.1fs", Arrays.copyOf(barW, barW.length))
               val boxW: Int = Math.max(164, font.width(var38) + 20)
               val var33: Int = cx - boxW / 2
               val var34: Int = boxW - 16
               graphics.fill(var33, baseY, var33 + boxW, baseY + 26, -1206905830)
               graphics.fill(var33, baseY, var33 + boxW, baseY + 1, -1723308)
               graphics.fill(var33, baseY + 25, var33 + boxW, baseY + 26, 1726329940)
               graphics.drawCenteredString(font, var38, cx, baseY + 4, -8054)
               val barX: Int = var33 + 8
               val barY: Int = baseY + 16
               graphics.fill(barX, baseY + 16, barX + var34, baseY + 16 + 5, -1725551562)
               val fillW: Int = RangesKt.coerceIn((int)(var34.toDouble() * var30), 0, var34)
               val fillColor: Int = if (current.getPartial()) -1726148 else -10038918
               if (fillW > 0) {
                  graphics.fill(barX, barY, barX + fillW, barY + 5, fillColor)
               }
            } else {
               var var24: Int = baseY
               if (current.getShowPrompt()) {
                  val var26: java.lang.String = "[$keyLabel] Re-arm"
                  val color: Int = font.width(var26) + 10 * 2
                  val left: Int = cx - color / 2
                  graphics.fill(cx - color / 2, baseY, cx - color / 2 + color, baseY + 15, -1441786854)
                  graphics.fill(left, baseY, left + color, baseY + 1, -1723308)
                  graphics.fill(left, baseY + 14, left + color, baseY + 15, 1726329940)
                  graphics.drawCenteredString(font, var26, cx, baseY + 3, -8320)
                  var24 = baseY + 19
               }

               if (current.getPartialPending()) {
                  if (!StringsKt.isBlank(current.getMissing())) {
                     val var35: AircraftRearmClient = INSTANCE
                     INSTANCE.drawNoticePill(graphics, font, var35.clipText(font, current.getMissing(), width - 32), cx, var24, -20364)
                     var24 += 15
                  }

                  val var28: java.lang.String = "Partial re-arm possible. Press [$keyLabel] again to partially load your munitions."
                  val var36: AircraftRearmClient = INSTANCE
                  var36.drawNoticePill(graphics, font, INSTANCE.clipText(font, var28, width - 24), cx, var24, -6785)
               } else if (!StringsKt.isBlank(current.getNotice()) && System.currentTimeMillis() - current.getReceivedMs() < 7000L) {
                  val var31: Int = if (!StringsKt.startsWith$default(current.getNotice(), "Re-arm complete", false, 2, null)
                        && !StringsKt.startsWith$default(current.getNotice(), "Partial re-arm complete", false, 2, null))
                     (if (StringsKt.startsWith$default(current.getNotice(), "Re-arm cancelled", false, 2, null)) -30080 else -13960)
                     else
                     -8656756
                  val var37: AircraftRearmClient = INSTANCE
                  var37.drawNoticePill(graphics, font, INSTANCE.clipText(font, current.getNotice(), width - 24), cx, var24, var31)
               }
            }
         }
      }
   }

   private fun drawNoticePill(graphics: GuiGraphics, font: Font, text: String, cx: Int, y: Int, color: Int) {
      val w: Int = font.width(text) + 14
      graphics.fill(cx - w / 2, y, cx - w / 2 + w, y + 13, -1726999526)
      graphics.drawCenteredString(font, text, cx, y + 2, color)
   }

   private fun clipText(font: Font, text: String, maxWidth: Int): String {
      return if (maxWidth > 40 && font.width(text) > maxWidth) "${font.plainSubstrByWidth(text, maxWidth - font.width("..."))}..." else text
   }

   public data class HudState(vehicleId: UUID,
      entityId: Int,
      showPrompt: Boolean,
      active: Boolean,
      partial: Boolean,
      ticksLeft: Int,
      totalTicks: Int,
      partialPending: Boolean,
      notice: String,
      missing: String,
      receivedMs: Long
   ) {
      public final val vehicleId: UUID
      public final val entityId: Int
      public final val showPrompt: Boolean
      public final val active: Boolean
      public final val partial: Boolean
      public final val ticksLeft: Int
      public final val totalTicks: Int
      public final val partialPending: Boolean
      public final val notice: String
      public final val missing: String
      public final val receivedMs: Long

      init {
         this.vehicleId = vehicleId
         this.entityId = entityId
         this.showPrompt = showPrompt
         this.active = active
         this.partial = partial
         this.ticksLeft = ticksLeft
         this.totalTicks = totalTicks
         this.partialPending = partialPending
         this.notice = notice
         this.missing = missing
         this.receivedMs = receivedMs
      }

      public operator fun component1(): UUID {
         return this.vehicleId
      }

      public operator fun component2(): Int {
         return this.entityId
      }

      public operator fun component3(): Boolean {
         return this.showPrompt
      }

      public operator fun component4(): Boolean {
         return this.active
      }

      public operator fun component5(): Boolean {
         return this.partial
      }

      public operator fun component6(): Int {
         return this.ticksLeft
      }

      public operator fun component7(): Int {
         return this.totalTicks
      }

      public operator fun component8(): Boolean {
         return this.partialPending
      }

      public operator fun component9(): String {
         return this.notice
      }

      public operator fun component10(): String {
         return this.missing
      }

      public operator fun component11(): Long {
         return this.receivedMs
      }

      public fun copy(
         vehicleId: UUID = this.vehicleId,
         entityId: Int = this.entityId,
         showPrompt: Boolean = this.showPrompt,
         active: Boolean = this.active,
         partial: Boolean = this.partial,
         ticksLeft: Int = this.ticksLeft,
         totalTicks: Int = this.totalTicks,
         partialPending: Boolean = this.partialPending,
         notice: String = this.notice,
         missing: String = this.missing,
         receivedMs: Long = this.receivedMs
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftRearmClient.HudState {
         return AircraftRearmClient.HudState(
            vehicleId, entityId, showPrompt, active, partial, ticksLeft, totalTicks, partialPending, notice, missing, receivedMs
         )
      }

      public override fun toString(): String {
         return "HudState(vehicleId=${this.vehicleId}, entityId=${this.entityId}, showPrompt=${this.showPrompt}, active=${this.active}, partial=${this.partial}, ticksLeft=${this.ticksLeft}, totalTicks=${this.totalTicks}, partialPending=${this.partialPending}, notice=${this.notice}, missing=${this.missing}, receivedMs=${this.receivedMs})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (this.vehicleId.hashCode() * 31 + Integer.hashCode(this.entityId)) * 31
                                                                                    + java.lang.Boolean.hashCode(this.showPrompt)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Boolean.hashCode(this.active)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Boolean.hashCode(this.partial)
                                                            )
                                                            * 31
                                                         + Integer.hashCode(this.ticksLeft)
                                                   )
                                                   * 31
                                                + Integer.hashCode(this.totalTicks)
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.partialPending)
                                 )
                                 * 31
                              + this.notice.hashCode()
                        )
                        * 31
                     + this.missing.hashCode()
               )
               * 31
            + java.lang.Long.hashCode(this.receivedMs)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftRearmClient.HudState) {
            return false
         } else {
            val var2: AircraftRearmClient.HudState = other as AircraftRearmClient.HudState
            if (!(this.vehicleId == (other as AircraftRearmClient.HudState).vehicleId)) {
               return false
            } else if (this.entityId != var2.entityId) {
               return false
            } else if (this.showPrompt != var2.showPrompt) {
               return false
            } else if (this.active != var2.active) {
               return false
            } else if (this.partial != var2.partial) {
               return false
            } else if (this.ticksLeft != var2.ticksLeft) {
               return false
            } else if (this.totalTicks != var2.totalTicks) {
               return false
            } else if (this.partialPending != var2.partialPending) {
               return false
            } else if (!(this.notice == var2.notice)) {
               return false
            } else if (!(this.missing == var2.missing)) {
               return false
            } else {
               return this.receivedMs == var2.receivedMs
            }
         }
      }
   }
}
