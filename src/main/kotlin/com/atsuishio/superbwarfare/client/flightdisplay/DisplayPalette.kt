package com.atsuishio.superbwarfare.client.flightdisplay

import java.util.Locale
import net.minecraft.client.gui.GuiGraphics

internal class DisplayPalette(id: String,
   crt: Boolean,
   monochrome: Boolean,
   white: Int,
   black: Int,
   cyan: Int,
   green: Int,
   amber: Int,
   magenta: Int,
   red: Int,
   sky: Int,
   skyDeep: Int,
   ground: Int,
   groundDeep: Int,
   tape: Int,
   tapeDark: Int,
   frame: Int,
   bezelLine: Int,
   background: Int,
   dim: Int
) {
   public final val id: String
   public final val crt: Boolean
   public final val monochrome: Boolean
   public final val white: Int
   public final val black: Int
   public final val cyan: Int
   public final val green: Int
   public final val amber: Int
   public final val magenta: Int
   public final val red: Int
   public final val sky: Int
   public final val skyDeep: Int
   public final val ground: Int
   public final val groundDeep: Int
   public final val tape: Int
   public final val tapeDark: Int
   public final val frame: Int
   public final val bezelLine: Int
   public final val background: Int
   public final val dim: Int

   init {
      this.id = id
      this.crt = crt
      this.monochrome = monochrome
      this.white = white
      this.black = black
      this.cyan = cyan
      this.green = green
      this.amber = amber
      this.magenta = magenta
      this.red = red
      this.sky = sky
      this.skyDeep = skyDeep
      this.ground = ground
      this.groundDeep = groundDeep
      this.tape = tape
      this.tapeDark = tapeDark
      this.frame = frame
      this.bezelLine = bezelLine
      this.background = background
      this.dim = dim
   }

   public fun finish(g: GuiGraphics, size: Int) {
      if (this.crt) {
         val `this_$iv`: DisplayDraw = DisplayDraw.INSTANCE
         val `s$iv`: DisplayDraw.Shapes = DisplayDraw.Shapes(g)
         val `$this$finish_u24lambda_u240`: DisplayDraw.Shapes = `s$iv`
         var y: Float = 0.0F

         val sf: Float
         for (sf = size; y < sf; y += 3.0F) {
            `$this$finish_u24lambda_u240`.rect(0.0F, y, sf, y + 1.0F, 570425344)
         }

         for (int k = 0; k < 8; k++) {
            val inset: Float = k * 6
            val alpha: Int = RangesKt.coerceAtLeast(48 - k * 6, 0)
            if (alpha == 0) {
               break
            }

            val c: Int = alpha shl 24
            `$this$finish_u24lambda_u240`.rect(inset, inset, sf - inset, inset + 6.0F, alpha shl 24)
            `$this$finish_u24lambda_u240`.rect(inset, sf - inset - 6.0F, sf - inset, sf - inset, c)
            `$this$finish_u24lambda_u240`.rect(inset, inset + 6.0F, inset + 6.0F, sf - inset - 6.0F, c)
            `$this$finish_u24lambda_u240`.rect(sf - inset - 6.0F, inset + 6.0F, sf - inset, sf - inset - 6.0F, c)
         }

         `s$iv`.draw()
      }
   }

   public companion object {
      public final val LCD: DisplayPalette
      public final val CRT_GREEN: DisplayPalette
      public final val CRT: DisplayPalette
      public final val CRT_AMBER: DisplayPalette
      public final val MFD_GREEN: DisplayPalette
      public final val CRT_COLOR: DisplayPalette

      @JvmOverloads
      public fun of(style: String?, airlinerDefaultColorCrt: Boolean = false): DisplayPalette {
         var var4: java.lang.String
         run label43@{
            if (style != null) {
               var4 = StringsKt.trim(style).toString()
               if (var4 != null) {
                  var4 = var4.toUpperCase(Locale.ROOT)
                  return@label43
               }
            }

            var4 = null
         }

         if (var4 != null) {
            switch (var4.hashCode()) {
               case -1283809425:
                  if (var4.equals("MFD_GREEN")) {
                     return DisplayPalette.MFD_GREEN
                  }
                  break
               case 67013:
                  if (var4.equals("CRT")) {
                     return if (airlinerDefaultColorCrt) DisplayPalette.CRT_COLOR else DisplayPalette.CRT_GREEN
                  }
                  break
               case 359217609:
                  if (var4.equals("CRT_AMBER")) {
                     return DisplayPalette.CRT_AMBER
                  }
                  break
               case 361134153:
                  if (var4.equals("CRT_COLOR")) {
                     return DisplayPalette.CRT_COLOR
                  }
                  break
               case 364910569:
                  if (var4.equals("CRT_GREEN")) {
                     return DisplayPalette.CRT_GREEN
                  }
               default:
            }
         }

         return DisplayPalette.LCD
      }

      @JvmOverloads
      fun of(style: java.lang.String?): DisplayPalette {
         return of$default(this, style, false, 2, null)
      }
   }
}
