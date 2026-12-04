package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.Locale;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DisplayPalette {
   @NotNull
   public static final DisplayPalette.Companion Companion = new DisplayPalette.Companion(null);
   @NotNull
   private final String id;
   private final boolean crt;
   private final boolean monochrome;
   private final int white;
   private final int black;
   private final int cyan;
   private final int green;
   private final int amber;
   private final int magenta;
   private final int red;
   private final int sky;
   private final int skyDeep;
   private final int ground;
   private final int groundDeep;
   private final int tape;
   private final int tapeDark;
   private final int frame;
   private final int bezelLine;
   private final int background;
   private final int dim;
   @JvmField
   @NotNull
   public static final DisplayPalette LCD = new DisplayPalette(
      "LCD",
      false,
      false,
      -1,
      -16777216,
      -13834497,
      -12714150,
      -19940,
      -45088,
      -50384,
      -14716975,
      -15182168,
      -8762850,
      -10602219,
      -12959929,
      -14539220,
      -6642771,
      -14012618,
      -16381941,
      -10853264
   );
   @JvmField
   @NotNull
   public static final DisplayPalette CRT_GREEN = new DisplayPalette(
      "CRT_GREEN",
      true,
      true,
      -6553680,
      -16510712,
      -10944636,
      -13041816,
      -6553680,
      -9371754,
      -3997744,
      -16045035,
      -16310257,
      -16377332,
      -16510200,
      -16178671,
      -16443894,
      -14108594,
      -15778532,
      -16510712,
      -15373526
   );
   @JvmField
   @NotNull
   public static final DisplayPalette CRT = CRT_GREEN;
   @JvmField
   @NotNull
   public static final DisplayPalette CRT_AMBER = new DisplayPalette(
      "CRT_AMBER",
      true,
      true,
      -8306,
      -15463678,
      -13734,
      -18384,
      -18384,
      -14254,
      -5978,
      -13230072,
      -14281211,
      -14412796,
      -15135229,
      -14018554,
      -14938365,
      -3635682,
      -12113144,
      -15463678,
      -9418734
   );
   @JvmField
   @NotNull
   public static final DisplayPalette MFD_GREEN = new DisplayPalette(
      "MFD_GREEN",
      false,
      true,
      -7012438,
      -16577274,
      -11339912,
      -13437604,
      -7798878,
      -9897334,
      -4653112,
      -16111341,
      -16377076,
      -16377589,
      -16510456,
      -16244721,
      -16444407,
      -14374842,
      -15911656,
      -16577274,
      -15374807
   );
   @JvmField
   @NotNull
   public static final DisplayPalette CRT_COLOR = new DisplayPalette(
      "CRT_COLOR",
      true,
      false,
      -854550,
      -16315895,
      -12132114,
      -11144596,
      -18872,
      -1021736,
      -42938,
      -13999450,
      -14594424,
      -9154518,
      -10863072,
      -13749704,
      -14934236,
      -7169374,
      -14341584,
      -16052467,
      -10984852
   );

   public DisplayPalette(
      @NotNull String id,
      boolean crt,
      boolean monochrome,
      int white,
      int black,
      int cyan,
      int green,
      int amber,
      int magenta,
      int red,
      int sky,
      int skyDeep,
      int ground,
      int groundDeep,
      int tape,
      int tapeDark,
      int frame,
      int bezelLine,
      int background,
      int dim
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      super();
      this.id = id;
      this.crt = crt;
      this.monochrome = monochrome;
      this.white = white;
      this.black = black;
      this.cyan = cyan;
      this.green = green;
      this.amber = amber;
      this.magenta = magenta;
      this.red = red;
      this.sky = sky;
      this.skyDeep = skyDeep;
      this.ground = ground;
      this.groundDeep = groundDeep;
      this.tape = tape;
      this.tapeDark = tapeDark;
      this.frame = frame;
      this.bezelLine = bezelLine;
      this.background = background;
      this.dim = dim;
   }

   @NotNull
   public final String getId() {
      return this.id;
   }

   public final boolean getCrt() {
      return this.crt;
   }

   public final boolean getMonochrome() {
      return this.monochrome;
   }

   public final int getWhite() {
      return this.white;
   }

   public final int getBlack() {
      return this.black;
   }

   public final int getCyan() {
      return this.cyan;
   }

   public final int getGreen() {
      return this.green;
   }

   public final int getAmber() {
      return this.amber;
   }

   public final int getMagenta() {
      return this.magenta;
   }

   public final int getRed() {
      return this.red;
   }

   public final int getSky() {
      return this.sky;
   }

   public final int getSkyDeep() {
      return this.skyDeep;
   }

   public final int getGround() {
      return this.ground;
   }

   public final int getGroundDeep() {
      return this.groundDeep;
   }

   public final int getTape() {
      return this.tape;
   }

   public final int getTapeDark() {
      return this.tapeDark;
   }

   public final int getFrame() {
      return this.frame;
   }

   public final int getBezelLine() {
      return this.bezelLine;
   }

   public final int getBackground() {
      return this.background;
   }

   public final int getDim() {
      return this.dim;
   }

   public final void finish(@NotNull GuiGraphics g, int size) {
      Intrinsics.checkNotNullParameter(g, "g");
      if (this.crt) {
         DisplayDraw this_$iv = DisplayDraw.INSTANCE;
         int $i$f$shapes = 0;
         DisplayDraw.Shapes s$iv = new DisplayDraw.Shapes(g);
         DisplayDraw.Shapes $this$finish_u24lambda_u240 = s$iv;
         int $i$a$-shapes-DisplayPalette$finish$1 = 0;
         float y = 0.0F;

         float sf;
         for (sf = size; y < sf; y += 3.0F) {
            $this$finish_u24lambda_u240.rect(0.0F, y, sf, y + 1.0F, 570425344);
         }

         for (int k = 0; k < 8; k++) {
            float inset = k * 6;
            int alpha = RangesKt.coerceAtLeast(48 - k * 6, 0);
            if (alpha == 0) {
               break;
            }

            int c = alpha << 24;
            $this$finish_u24lambda_u240.rect(inset, inset, sf - inset, inset + 6.0F, c);
            $this$finish_u24lambda_u240.rect(inset, sf - inset - 6.0F, sf - inset, sf - inset, c);
            $this$finish_u24lambda_u240.rect(inset, inset + 6.0F, inset + 6.0F, sf - inset - 6.0F, c);
            $this$finish_u24lambda_u240.rect(sf - inset - 6.0F, inset + 6.0F, sf - inset, sf - inset - 6.0F, c);
         }

         s$iv.draw();
      }
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final DisplayPalette of(@Nullable String style, boolean airlinerDefaultColorCrt) {
      return Companion.of(style, airlinerDefaultColorCrt);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final DisplayPalette of(@Nullable String style) {
      return Companion.of(style);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final DisplayPalette of(@Nullable String style, boolean airlinerDefaultColorCrt) {
         String var4;
         label43: {
            if (style != null) {
               var4 = StringsKt.trim(style).toString();
               if (var4 != null) {
                  var4 = var4.toUpperCase(Locale.ROOT);
                  Intrinsics.checkNotNullExpressionValue(var4, "toUpperCase(...)");
                  break label43;
               }
            }

            var4 = null;
         }

         String var3 = var4;
         if (var3 != null) {
            switch (var3.hashCode()) {
               case -1283809425:
                  if (var3.equals("MFD_GREEN")) {
                     return DisplayPalette.MFD_GREEN;
                  }
                  break;
               case 67013:
                  if (var3.equals("CRT")) {
                     return airlinerDefaultColorCrt ? DisplayPalette.CRT_COLOR : DisplayPalette.CRT_GREEN;
                  }
                  break;
               case 359217609:
                  if (var3.equals("CRT_AMBER")) {
                     return DisplayPalette.CRT_AMBER;
                  }
                  break;
               case 361134153:
                  if (var3.equals("CRT_COLOR")) {
                     return DisplayPalette.CRT_COLOR;
                  }
                  break;
               case 364910569:
                  if (var3.equals("CRT_GREEN")) {
                     return DisplayPalette.CRT_GREEN;
                  }
            }
         }

         return DisplayPalette.LCD;
      }

      // $VF: synthetic method
      public static DisplayPalette of$default(DisplayPalette.Companion var0, String var1, boolean var2, int var3, Object var4) {
         if ((var3 & 2) != 0) {
            var2 = false;
         }

         return var0.of(var1, var2);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final DisplayPalette of(@Nullable String style) {
         return of$default(this, style, false, 2, null);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
