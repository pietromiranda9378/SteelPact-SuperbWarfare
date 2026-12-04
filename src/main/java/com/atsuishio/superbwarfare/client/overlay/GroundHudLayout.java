package com.atsuishio.superbwarfare.client.overlay;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundHudLayout {
   @NotNull
   public static final GroundHudLayout.Companion Companion = new GroundHudLayout.Companion(null);
   private final int width;
   private final int height;
   private final int systemCount;
   private final int slotWidth;
   private final int slotHeight;
   private final int panelRight;
   private final int shellWidth;
   private final int perRow;
   private final int rows;
   private final int firstRowTop;
   private final int amberLineY;
   private final int shellCenterX;

   public GroundHudLayout(int width, int height, int systemCount) {
      this.width = width;
      this.height = height;
      this.systemCount = systemCount;
      this.slotWidth = 40;
      this.slotHeight = 38;
      this.panelRight = this.width - 12;
      this.shellWidth = RangesKt.coerceIn(this.width - 136, 64, 220);
      this.perRow = RangesKt.coerceIn((this.shellWidth + 4) / 44, 1, 6);
      this.rows = (RangesKt.coerceAtLeast(this.systemCount, 1) + this.perRow - 1) / this.perRow;
      this.firstRowTop = this.height - 58 - (this.rows - 1) * 76;
      this.amberLineY = this.firstRowTop - 47;
      this.shellCenterX = this.panelRight - this.shellWidth / 2;
   }

   public final int getWidth() {
      return this.width;
   }

   public final int getHeight() {
      return this.height;
   }

   public final int getSystemCount() {
      return this.systemCount;
   }

   public final int getSlotWidth() {
      return this.slotWidth;
   }

   public final int getSlotHeight() {
      return this.slotHeight;
   }

   public final int getPanelRight() {
      return this.panelRight;
   }

   public final int getShellWidth() {
      return this.shellWidth;
   }

   public final int getPerRow() {
      return this.perRow;
   }

   public final int getRows() {
      return this.rows;
   }

   public final int getFirstRowTop() {
      return this.firstRowTop;
   }

   public final int getAmberLineY() {
      return this.amberLineY;
   }

   public final int getShellCenterX() {
      return this.shellCenterX;
   }

   public final int slotLeft(int index) {
      int count = Math.min(this.perRow, this.systemCount - index / this.perRow * this.perRow);
      return this.panelRight - count * 44 + 4 + index % this.perRow * 44;
   }

   public final int slotTop(int index) {
      return this.firstRowTop + index / this.perRow * 76;
   }

   public final int component1() {
      return this.width;
   }

   public final int component2() {
      return this.height;
   }

   public final int component3() {
      return this.systemCount;
   }

   @NotNull
   public final GroundHudLayout copy(int width, int height, int systemCount) {
      return new GroundHudLayout(width, height, systemCount);
   }

   // $VF: synthetic method
   public static GroundHudLayout copy$default(GroundHudLayout var0, int var1, int var2, int var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.width;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.height;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.systemCount;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "GroundHudLayout(width=" + this.width + ", height=" + this.height + ", systemCount=" + this.systemCount + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.width);
      result = result * 31 + Integer.hashCode(this.height);
      return result * 31 + Integer.hashCode(this.systemCount);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GroundHudLayout var2)) {
         return false;
      } else if (this.width != var2.width) {
         return false;
      } else {
         return this.height != var2.height ? false : this.systemCount == var2.systemCount;
      }
   }

   @JvmStatic
   public static final int passengerRowY(int height, int reverseIndex) {
      return Companion.passengerRowY(height, reverseIndex);
   }

   @JvmStatic
   public static final int alertLeft(int height, int passengerCount, int top, int bottom, int fontHeight) {
      return Companion.alertLeft(height, passengerCount, top, bottom, fontHeight);
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final int passengerRowY(int height, int reverseIndex) {
         return height - 82 - RangesKt.coerceIn((int)(height * 0.18F), 52, 84) - reverseIndex * 12;
      }

      @JvmStatic
      public final int alertLeft(int height, int passengerCount, int top, int bottom, int fontHeight) {
         if (passengerCount == 0) {
            return 12;
         } else {
            int rosterTop = this.passengerRowY(height, passengerCount - 1);
            int rosterBottom = this.passengerRowY(height, 0) + fontHeight;
            return top < rosterBottom && bottom > rosterTop ? 124 : 12;
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
