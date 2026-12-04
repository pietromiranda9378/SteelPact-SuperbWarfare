package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import java.util.ArrayList
import java.util.NoSuchElementException
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object IncomingMissileOverlay : CommonOverlay("incoming_missile") {
   private const val RED: Int = -46518
   private const val WHITE: Int = -1380364
   private const val GREY: Int = -8551024
   private const val AMBER: Int = -12443
   private const val GREEN: Int = -11731094
   private const val GREEN_FILL: Int = -1339852234
   private const val PANEL: Int = -1944378320
   private const val PAD: Int = 3
   private const val GAP: Int = 4
   private const val TOP_FRACTION: Float = 0.1F
   private const val WARNING_FRACTION: Float = 0.2F
   private const val WARNING_SCALE: Float = 2.0F
   private const val PANEL_MARGIN: Int = 8
   private const val ROW_HEIGHT: Int = 13
   private final var warningSince: Long

   public fun panelBottom(vehicle: VehicleEntity): Int {
      val var10000: AircraftCountermeasureDefinition = AircraftCountermeasures.Companion.definition(vehicle)
      if (var10000 == null) {
         return 0
      } else {
         val rows: Int = (if (var10000.getFlares()) 1 else 0) + (if (var10000.getChaff()) 1 else 0)
         return if (rows == 0) 0 else 8 + (rows + 1) * 13 + 1
      }
   }

   public override fun RenderContext.render() {
      val equipment: Entity = `$this$render`.getPlayer().getVehicle()
      val var10000: VehicleEntity = equipment as? VehicleEntity
      if ((equipment as? VehicleEntity) != null) {
         val flags: Int = var10000.getIncomingMissileWarning()
         val var25: AircraftCountermeasureDefinition = AircraftCountermeasures.Companion.definition(var10000)
         if (var25 != null) {
            this.aircraft(`$this$render`, var10000, flags, var25.getFlares(), var25.getChaff())
         } else {
            warningSince = 0L
            if ((flags and 1) != 0) {
               val font: Font = `$this$render`.getMc().font
               val g: GuiGraphics = `$this$render`.getGuiGraphics()
               val decoyKey: java.lang.String = ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString()
               val buttons: ArrayList = ArrayList(2)
               val missing: ArrayList = ArrayList(2)
               val needsSmoke: Boolean = (flags and 2) != 0
               if (var10000.hasDecoy()) {
                  buttons.add(
                     IncomingMissileOverlay.Button(
                        "SMOKE [$decoyKey]", if (var10000.getDecoyReady()) "READY" else "RELOAD", var10000.getDecoyReady(), needsSmoke
                     )
                  )
               } else if (needsSmoke) {
                  missing.add("NO SMOKE")
               }

               if ((flags and 4) != 0) {
                  missing.add("NO FLARES")
               }

               if ((flags and 8) != 0) {
                  missing.add("NO CHAFF")
               }

               if (missing.isEmpty()) {
                  val title: java.lang.Iterable = buttons
                  var var40: Boolean
                  if (buttons is java.util.Collection && (buttons as java.util.Collection).isEmpty()) {
                     var40 = true
                  } else {
                     val note: java.util.Iterator = title.iterator()

                     while (true) {
                        if (!note.hasNext()) {
                           var40 = true
                           break
                        }

                        if ((note.next() as IncomingMissileOverlay.Button).getEffective()) {
                           var40 = false
                           break
                        }
                     }
                  }

                  if (var40) {
                     missing.add("DECOYS INEFFECTIVE")
                  }
               }

               val var26: java.lang.String = "MISSILE"
               val var27: ArrayList = ArrayList()
               var27.add(TuplesKt.to(font.width("MISSILE") + 6, null))
               val var41: java.util.Iterator = buttons.iterator()
               val var28: java.util.Iterator = var41

               while (var28.hasNext()) {
                  val var42: Any = var28.next()
                  var27.add(
                     TuplesKt.to(
                        font.width("${(var42 as IncomingMissileOverlay.Button).getText()} ${(var42 as IncomingMissileOverlay.Button).getStatus()}") + 6,
                        var42 as IncomingMissileOverlay.Button
                     )
                  )
               }

               val var29: java.lang.String = CollectionsKt.joinToString$default(missing, "  ", null, null, 0, null, null, 62, null)
               val var32: java.lang.Iterable = var27
               var var34: Int = 0

               for (Object pulse : var32) {
                  var34 += ((pulse as Pair).getFirst() as java.lang.Number).intValue()
               }

               val var31: Int = var34 + 4 * (var27.size() - 1) + (if (var29.length() == 0) 0 else 4 + font.width(var29))
               val var33: Int = font.lineHeight + 6 - 1
               var34 = (int)(`$this$render`.getH() * 0.1F)
               var var36: Int = `$this$render`.getW() / 2 - var31 / 2
               val var37: Float = 0.5F + 0.5F * Math.sin.toFloat()(System.currentTimeMillis().toDouble() / 1000.0 * Math.PI * 2.0)
               val var43: java.util.Iterator = var27.iterator()
               val var38: java.util.Iterator = var43

               while (var38.hasNext()) {
                  val var44: Any = var38.next()
                  val width: Int = ((var44 as Pair).component1() as java.lang.Number).intValue()
                  val button: IncomingMissileOverlay.Button = (var44 as Pair).component2() as IncomingMissileOverlay.Button
                  g.fill(var36, var34, var36 + width, var34 + var33, -1944378320)
                  if (button == null) {
                     this.outline(g, var36, var34, width, var33, this.blend(-46518, -7722454, 1.0F - var37))
                     g.drawString(font, var26, var36 + 3, var34 + 3, -46518, false)
                  } else {
                     this.outline(g, var36, var34, width, var33, if (button.getEffective()) -46518 else -8551024)
                     g.drawString(font, button.getText(), var36 + 3, var34 + 3, if (button.getEffective()) -1380364 else -8551024, false)
                     g.drawString(
                        font, button.getStatus(), var36 + 3 + font.width("${button.getText()} "), var34 + 3, if (button.getReady()) -1380364 else -12443, false
                     )
                  }

                  var36 += width + 4
               }

               if (var29.length() > 0) {
                  g.drawString(font, var29, var36, var34 + 3, -46518, true)
               }
            }
         }
      }
   }

   private fun RenderContext.aircraft(vehicle: VehicleEntity, flags: Int, flares: Boolean, chaff: Boolean) {
      val threat: Int = vehicle.getAircraftThreatLevel()
      val radarLock: Boolean = threat > 0
      val incoming: Boolean = AircraftCountermeasureHud.INSTANCE.incoming(flags, threat)
      val now: Long = System.currentTimeMillis()
      if (!radarLock && !incoming) {
         warningSince = 0L
      } else if (warningSince == 0L) {
         warningSince = now
      }

      val font: Font = `$this$aircraft`.getMc().font
      val g: GuiGraphics = `$this$aircraft`.getGuiGraphics()
      val unlimited: Boolean = AircraftCountermeasures.Companion.hasUnlimitedSupply(vehicle, `$this$aircraft`.getPlayer() as Player)
      val cartridges: Pair = vehicle.getCountermeasureCartridges()
      val var10000: AircraftCountermeasureHud = AircraftCountermeasureHud.INSTANCE
      val var10003: Int
      if (!flares) {
         var10003 = 0
      } else if (cartridges != null) {
         var10003 = (cartridges.getFirst() as java.lang.Number).intValue()
      } else {
         val var10005: Any = ModItems.FLARE_AMMUNITION.get()
         var10003 = this.stock(vehicle, var10005 as Item)
      }

      val var10004: Int
      if (!chaff) {
         var10004 = 0
      } else if (cartridges != null) {
         var10004 = (cartridges.getSecond() as java.lang.Number).intValue()
      } else {
         val var10006: Any = ModItems.CHAFF_AMMUNITION.get()
         var10004 = this.stock(vehicle, var10006 as Item)
      }

      val var56: Int = vehicle.getFlareCooldownTicks()
      val var10007: Int = vehicle.getChaffCooldownTicks()
      val var10008: Boolean = vehicle.isChaffEmitting()
      val var10009: java.lang.String = ModKeyMappings.RELEASE_DECOY.getTranslatedKeyMessage().getString()
      val var10010: java.lang.String = ModKeyMappings.RELEASE_CHAFF.getTranslatedKeyMessage().getString()
      val rows: java.util.List = AircraftCountermeasureHud.rows$default(
         var10000,
         flares,
         chaff,
         var10003,
         var10004,
         unlimited,
         var56,
         var10007,
         var10008,
         var10009,
         var10010,
         incoming && AircraftCountermeasureHud.INSTANCE.respondFlare(flags),
         incoming && AircraftCountermeasureHud.INSTANCE.respondChaff(flags, threat),
         if (cartridges != null) 1 else 2,
         0,
         8192,
         null
      )
      if (!rows.isEmpty()) {
         val textWidth: java.util.Iterator = rows.iterator()
         if (!textWidth.hasNext()) {
            throw NoSuchElementException()
         }

         val cx: AircraftCountermeasureHud.Row = textWidth.next() as AircraftCountermeasureHud.Row
         var var35: Int = font.width(aircraft$left(cx)) + 12 + font.width(aircraft$right(cx))

         while (textWidth.hasNext()) {
            val itx: AircraftCountermeasureHud.Row = textWidth.next() as AircraftCountermeasureHud.Row
            val var39: Int = font.width(aircraft$left(itx)) + 12 + font.width(aircraft$right(itx))
            if (var35 < var39) {
               var35 = var39
            }
         }

         val text: Int = var35 + 6
         val color: Int = `$this$aircraft`.getW() - 8
         val var33: Int = color - text
         val var36: Boolean = AircraftCountermeasureHud.INSTANCE.flashOn(now)
         val var40: java.util.Iterator = rows.iterator()
         var var43: Int = 0

         while (var40.hasNext()) {
            val missing: Int = var43++
            val progY1: AircraftCountermeasureHud.Row = var40.next() as AircraftCountermeasureHud.Row
            val `$this$aircraft_u24lambda_u243`: Int = 8 + missing * 13
            val var25: Int = 8 + missing * 13 + 13 - 1
            val progColor: Boolean = progY1.getRespond() && var36
            g.fill(var33, `$this$aircraft_u24lambda_u243`, color, var25, if (progColor) -1339852234 else -1944378320)
            if (progY1.getRespond()) {
               this.outline(g, var33, `$this$aircraft_u24lambda_u243`, text, var25 - `$this$aircraft_u24lambda_u243`, -11731094)
            }

            val textY: Int = `$this$aircraft_u24lambda_u243` + (12 - font.lineHeight) / 2 + 1
            g.drawString(font, progY1.getLabel(), var33 + 3, textY, if (progY1.getRespond()) -11731094 else -1380364, true)
            g.drawString(font, " [${progY1.getKeyLabel()}]", var33 + 3 + font.width(progY1.getLabel()), textY, if (progColor) -1380364 else -8551024, true)
            var var54: java.lang.String = progY1.getCooldown()
            if (var54 == null) {
               var54 = progY1.getStatus()
            }

            val statusColor: Int = if (progY1.getStatus() == "ACTIVE")
               -11731094
               else
               (if (progY1.getCooldown() == null && progY1.getStatus() == "READY") -1380364 else -12443)
            val statusX: Int = color - 3 - font.width(var54)
            g.drawString(font, var54, statusX, textY, statusColor, true)
            g.drawString(font, progY1.getAmmo(), statusX - 8 - font.width(progY1.getAmmo()), textY, -1380364, true)
         }

         val var41: AircraftCountermeasures.Program = vehicle.getCountermeasureProgram()
         val var44: java.lang.String = ModKeyMappings.CYCLE_COUNTERMEASURE_PROGRAM.getTranslatedKeyMessage().getString()
         val var46: Int = 8 + rows.size() * 13
         val var48: Int = var46 + 13 - 1
         val var50: Int = var46 + (12 - font.lineHeight) / 2 + 1
         g.fill(var33, var46, color, var48, -1944378320)
         g.drawString(font, "CM", var33 + 3, var50, -8551024, true)
         g.drawString(font, " [$var44]", var33 + 3 + font.width("CM"), var50, -8551024, true)
         val var51: java.lang.String = var41.getShortLabel()
         val var53: Int = if (var41 === AircraftCountermeasures.Program.SINGLE) -1380364 else -12443
         g.drawString(font, var51, color - 3 - font.width(var51), var50, var53, true)
      }

      val var55: java.lang.String = AircraftCountermeasureHud.INSTANCE.warning(radarLock, incoming, now - warningSince)
      if (var55 != null) {
         val var32: Int = if (var55 == "INCOMING") -46518 else -12443
         val var34: Float = font.width(var55) * 2.0F
         val var37: Float = `$this$aircraft`.getW() / 2.0F
         val var42: Float = `$this$aircraft`.getH() * 0.2F
         g.pose().pushPose()
         g.pose().translate(var37 - var34 / 2.toFloat(), var42, 0.0F)
         g.pose().scale(2.0F, 2.0F, 1.0F)
         val var45: Int = font.width(var55) + 6
         g.fill(-3, -3, var45 - 3, font.lineHeight + 3 - 1, -1944378320)
         this.outline(g, -3, -3, var45, font.lineHeight + 6 - 1, var32)
         g.drawString(font, var55, 0, 0, var32, true)
         g.pose().popPose()
         val var49: java.util.List = CollectionsKt.createListBuilder()
         if (incoming && AircraftCountermeasureHud.INSTANCE.respondFlare(flags) && !flares) {
            var49.add("NO FLARES")
         }

         if (incoming && AircraftCountermeasureHud.INSTANCE.respondChaff(flags, threat) && !chaff) {
            var49.add("NO CHAFF")
         }

         val var47: java.lang.String = CollectionsKt.joinToString$default(CollectionsKt.build(var49), "  ", null, null, 0, null, null, 62, null)
         if (var47.length() > 0) {
            g.drawString(
               font, var47, (int)(var37 - font.width(var47).toFloat() / 2.0F), (int)(var42 + (font.lineHeight + 3).toFloat() * 2.0F + 3.toFloat()), -46518, true
            )
         }
      }
   }

   private fun stock(vehicle: VehicleEntity, item: Item): Int {
      val var3: java.lang.Iterable = RangesKt.until(0, vehicle.getInventory().getSlots()) as java.lang.Iterable
      var var4: Int = 0
      val var5: java.util.Iterator = var3.iterator()

      while (var5.hasNext()) {
         val var9: ItemStack = vehicle.getInventory().getStackInSlot((var5 as IntIterator).nextInt())
         val var10000: ItemStack = if (var9.is(item)) var9 else null
         var4 += if (var10000 != null) var10000.getCount() else 0
      }

      return var4
   }

   private fun outline(g: GuiGraphics, x: Int, y: Int, width: Int, height: Int, color: Int) {
      g.fill(x, y, x + width, y + 1, color)
      g.fill(x, y + height - 1, x + width, y + height, color)
      g.fill(x, y, x + 1, y + height, color)
      g.fill(x + width - 1, y, x + width, y + height, color)
   }

   private fun blend(a: Int, b: Int, t: Float): Int {
      return blend$channel(a, b, t, 24) or blend$channel(a, b, t, 16) or blend$channel(a, b, t, 8) or blend$channel(a, b, t, 0)
   }

   @JvmStatic
   fun `aircraft$left`(row: AircraftCountermeasureHud.Row): java.lang.String {
      return "${row.getLabel()} [${row.getKeyLabel()}]"
   }

   @JvmStatic
   fun `aircraft$right`(row: AircraftCountermeasureHud.Row): java.lang.String {
      val var10000: java.lang.String = row.getAmmo()
      var var10001: java.lang.String = row.getCooldown()
      if (var10001 == null) {
         var10001 = row.getStatus()
      }

      return "$var10000  $var10001"
   }

   @JvmStatic
   fun `blend$channel`(`$a`: Int, `$b`: Int, `$t`: Float, shift: Int): Int {
      return RangesKt.coerceIn((int)((`$a` ushr shift and 255).toFloat() + (float)((`$b` ushr shift and 255) - (`$a` ushr shift and 255)) * `$t`), 0, 255) shl shift
   }

   private class Button(text: String, status: String, ready: Boolean, effective: Boolean) {
      public final val text: String
      public final val status: String
      public final val ready: Boolean
      public final val effective: Boolean

      init {
         this.text = text
         this.status = status
         this.ready = ready
         this.effective = effective
      }
   }
}
