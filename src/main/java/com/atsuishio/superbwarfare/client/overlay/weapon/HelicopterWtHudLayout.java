package com.atsuishio.superbwarfare.client.overlay.weapon;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HelicopterWtHudLayout {
   @NotNull
   public static final HelicopterWtHudLayout.Companion Companion = new HelicopterWtHudLayout.Companion(null);
   private final int width;
   private final int height;
   private final double guiScale;
   private final float centerX;
   private final float centerY;
   private final float h;
   private final float stroke;
   private final float textScale;
   private final float aimRingRadius;
   private final float hardpointHalfHeight;
   private final float hardpointHalfWidth;
   private final float hardpointHalfGap;
   private final float crosshairSquare;
   private final float crosshairGap;
   private final float crosshairLine;
   private final float crosshairLineInner;
   private final float crosshairLineOuter;
   private final float arrowHead;
   private final float ladderX;
   private final float ladderHalfHeight;
   private final float ladderLongTick;
   private final float ladderShortTick;
   private final float ladderCaret;
   private final float blockRight;
   private final float blockLine;
   private final float blockLeft;
   private final float tapeY;
   private final float tapePixelsPerDegree;
   private final double tapeHalfSpanDegrees;
   private final float tapeLongTick;
   private final float tapeShortTick;
   private final float sightGap;
   private final float sightArm;
   private final float sightOuterStart;
   private final float sightOuterEnd;
   private final float sightDiagonalStart;
   private final float sightDiagonalEnd;
   private final float boxHalfWidth;
   private final float boxTop;
   private final float boxHeight;
   private final float boxCorner;
   private final float boxMarkHalfWidth;
   private final float boxMarkHalfHeight;
   private final float frameHalfWidth;
   private final float frameTop;
   private final float frameBottom;
   public static final float STROKE_SHARE = 0.0016F;
   public static final float TEXT_SHARE = 0.0165F;
   public static final float AIM_RING_RADIUS = 0.02F;
   public static final float HARDPOINT_HEIGHT = 0.04F;
   public static final float HARDPOINT_WIDTH = 0.02F;
   public static final float HARDPOINT_STROKE_GAP = 0.005F;
   public static final float CROSSHAIR_LINE = 0.06F;
   public static final float CROSSHAIR_SQUARE = 0.004F;
   public static final double CROSSHAIR_MIN_SQUARE_PIXELS = 3.0;
   public static final double ARROW_MAX = 0.12;
   public static final double ARROW_MIN_KMH = 1.0;
   public static final float ARROW_HEAD = 0.014F;
   public static final float LADDER_OFFSET = 0.3F;
   public static final float LADDER_HEIGHT = 0.15F;
   public static final int LADDER_TICKS = 17;
   public static final float LADDER_LONG_TICK = 0.024F;
   public static final float LADDER_SHORT_TICK = 0.011F;
   public static final float LADDER_CARET = 0.012F;
   public static final double LADDER_FULL_SCALE_MPS = 20.0;
   public static final float BLOCK_MARGIN_PIXELS = 8.0F;
   public static final float BLOCK_LINE_SHARE = 0.03F;
   public static final float BLOCK_WIDTH = 0.2F;
   public static final float TAPE_Y = 0.158F;
   public static final float TAPE_PIXELS_PER_DEGREE = 0.0077F;
   public static final double TAPE_HALF_SPAN_DEGREES = 13.5;
   public static final float TAPE_LONG_TICK = 0.016F;
   public static final float TAPE_SHORT_TICK = 0.009F;
   public static final float SIGHT_GAP = 0.013F;
   public static final float SIGHT_ARM = 0.048F;
   public static final float SIGHT_OUTER_START = 0.128F;
   public static final float SIGHT_OUTER_END = 0.232F;
   public static final float SIGHT_DIAGONAL_START = 0.05F;
   public static final float SIGHT_DIAGONAL_END = 0.085F;
   public static final float BOX_WIDTH = 0.28F;
   public static final float BOX_TOP = 0.763F;
   public static final float BOX_HEIGHT = 0.137F;
   public static final float BOX_CORNER = 0.055F;
   public static final float BOX_MARK_WIDTH = 0.045F;
   public static final float BOX_MARK_HEIGHT = 0.02F;
   public static final float FRAME_WIDTH = 0.854F;
   public static final float FRAME_TOP = 0.06F;
   public static final float FRAME_BOTTOM = 0.936F;

   public HelicopterWtHudLayout(int width, int height, double guiScale) {
      this.width = width;
      this.height = height;
      this.guiScale = guiScale;
      if (this.width <= 0 || this.height <= 0) {
         int $i$a$-require-HelicopterWtHudLayout$1 = 0;
         String var9 = "HUD layout: screen size " + this.width + "x" + this.height;
         throw new IllegalArgumentException(var9.toString());
      } else if (Double.isInfinite(guiScale) || Double.isNaN(guiScale) || !(guiScale > 0.0)) {
         int $i$a$-require-HelicopterWtHudLayout$2 = 0;
         String var7 = "HUD layout: GUI scale " + guiScale;
         throw new IllegalArgumentException(var7.toString());
      } else {
         this.centerX = this.width / 2.0F;
         this.centerY = this.height / 2.0F;
         this.h = this.height;
         this.stroke = Math.max(0.0016F * this.h, (float)(1.5 / this.guiScale));
         this.textScale = Math.max(0.0165F * this.h / 8.0F, 0.5F);
         this.aimRingRadius = 0.02F * this.h;
         this.hardpointHalfHeight = 0.04F * this.h / 2.0F;
         this.hardpointHalfWidth = 0.02F * this.h / 2.0F;
         this.hardpointHalfGap = 0.005F * this.h / 2.0F;
         this.crosshairSquare = Math.max(0.004F * this.h, (float)(3.0 / this.guiScale));
         this.crosshairGap = this.crosshairSquare;
         this.crosshairLine = 0.06F * this.h;
         this.crosshairLineInner = this.crosshairSquare / 2.0F + this.crosshairGap;
         this.crosshairLineOuter = this.crosshairLineInner + this.crosshairLine;
         this.arrowHead = 0.014F * this.h;
         this.ladderX = this.centerX + 0.3F * this.h;
         this.ladderHalfHeight = 0.15F * this.h / 2.0F;
         this.ladderLongTick = 0.024F * this.h;
         this.ladderShortTick = 0.011F * this.h;
         this.ladderCaret = 0.012F * this.h;
         this.blockRight = this.width - 8.0F;
         this.blockLine = 0.03F * this.h;
         this.blockLeft = this.blockRight - 0.2F * this.h;
         this.tapeY = 0.158F * this.h;
         this.tapePixelsPerDegree = 0.0077F * this.h;
         this.tapeHalfSpanDegrees = 13.5;
         this.tapeLongTick = 0.016F * this.h;
         this.tapeShortTick = 0.009F * this.h;
         this.sightGap = 0.013F * this.h;
         this.sightArm = 0.048F * this.h;
         this.sightOuterStart = 0.128F * this.h;
         this.sightOuterEnd = 0.232F * this.h;
         this.sightDiagonalStart = 0.05F * this.h;
         this.sightDiagonalEnd = 0.085F * this.h;
         this.boxHalfWidth = 0.28F * this.h / 2.0F;
         this.boxTop = 0.763F * this.h;
         this.boxHeight = 0.137F * this.h;
         this.boxCorner = 0.055F * this.h;
         this.boxMarkHalfWidth = 0.045F * this.h / 2.0F;
         this.boxMarkHalfHeight = 0.02F * this.h / 2.0F;
         this.frameHalfWidth = Math.min(0.854F * this.h / 2.0F, this.width / 2.0F - 2.0F);
         this.frameTop = 0.06F * this.h;
         this.frameBottom = 0.936F * this.h;
      }
   }

   public final int getWidth() {
      return this.width;
   }

   public final int getHeight() {
      return this.height;
   }

   public final double getGuiScale() {
      return this.guiScale;
   }

   public final float getCenterX() {
      return this.centerX;
   }

   public final float getCenterY() {
      return this.centerY;
   }

   public final float getStroke() {
      return this.stroke;
   }

   public final float getTextScale() {
      return this.textScale;
   }

   public final float getAimRingRadius() {
      return this.aimRingRadius;
   }

   public final float getHardpointHalfHeight() {
      return this.hardpointHalfHeight;
   }

   public final float getHardpointHalfWidth() {
      return this.hardpointHalfWidth;
   }

   public final float getHardpointHalfGap() {
      return this.hardpointHalfGap;
   }

   public final float getCrosshairSquare() {
      return this.crosshairSquare;
   }

   public final float getCrosshairGap() {
      return this.crosshairGap;
   }

   public final float getCrosshairLine() {
      return this.crosshairLine;
   }

   public final float getCrosshairLineInner() {
      return this.crosshairLineInner;
   }

   public final float getCrosshairLineOuter() {
      return this.crosshairLineOuter;
   }

   @NotNull
   public final HelicopterWtHudLayout.Arrow arrow(double forwardKmh, double rightKmh, double topSpeedKmh) {
      if (Double.isInfinite(forwardKmh) || Double.isNaN(forwardKmh) || Double.isInfinite(rightKmh) || Double.isNaN(rightKmh)) {
         int $i$a$-require-HelicopterWtHudLayout$arrow$1 = 0;
         String var12 = "HUD arrow: speed " + forwardKmh + ", " + rightKmh + " km/h";
         throw new IllegalArgumentException(var12.toString());
      } else if (Double.isInfinite(topSpeedKmh) || Double.isNaN(topSpeedKmh) || !(topSpeedKmh > 0.0)) {
         int $i$a$-require-HelicopterWtHudLayout$arrow$2 = 0;
         String var10 = "HUD arrow: top speed " + topSpeedKmh + " km/h";
         throw new IllegalArgumentException(var10.toString());
      } else {
         double speed = Math.hypot(forwardKmh, rightKmh);
         if (speed < 1.0) {
            return new HelicopterWtHudLayout.Arrow(false, 0.0F, 0.0F, 0.0F);
         } else {
            float length = (float)(Math.min(1.0, speed / topSpeedKmh) * 0.12 * this.h);
            return new HelicopterWtHudLayout.Arrow(true, (float)(rightKmh / speed * length), (float)(-forwardKmh / speed * length), length);
         }
      }
   }

   public final float getArrowHead() {
      return this.arrowHead;
   }

   public final float getLadderX() {
      return this.ladderX;
   }

   public final float getLadderHalfHeight() {
      return this.ladderHalfHeight;
   }

   public final float getLadderLongTick() {
      return this.ladderLongTick;
   }

   public final float getLadderShortTick() {
      return this.ladderShortTick;
   }

   public final float getLadderCaret() {
      return this.ladderCaret;
   }

   public final float ladderTickY(int index) {
      return this.centerY - this.ladderHalfHeight + 2.0F * this.ladderHalfHeight * index / 16;
   }

   public final boolean ladderTickLong(int index) {
      return index % 4 == 0;
   }

   public final float ladderCaretY(double verticalSpeedMps) {
      if (Double.isInfinite(verticalSpeedMps) || Double.isNaN(verticalSpeedMps)) {
         int $i$a$-require-HelicopterWtHudLayout$ladderCaretY$1 = 0;
         String var5 = "HUD ladder: vertical speed " + verticalSpeedMps + " m/s";
         throw new IllegalArgumentException(var5.toString());
      } else {
         double share = RangesKt.coerceIn(verticalSpeedMps / 20.0, -1.0, 1.0);
         return this.centerY - (float)(share * this.ladderHalfHeight);
      }
   }

   public final float getBlockRight() {
      return this.blockRight;
   }

   public final float getBlockLine() {
      return this.blockLine;
   }

   public final float getBlockLeft() {
      return this.blockLeft;
   }

   public final float blockLineY(int index, int topInset) {
      return Math.max((float)topInset, 0.0F) + 8.0F + this.blockLine * (index + 0.5F);
   }

   public final float getTapeY() {
      return this.tapeY;
   }

   public final float getTapePixelsPerDegree() {
      return this.tapePixelsPerDegree;
   }

   public final double getTapeHalfSpanDegrees() {
      return this.tapeHalfSpanDegrees;
   }

   public final float getTapeLongTick() {
      return this.tapeLongTick;
   }

   public final float getTapeShortTick() {
      return this.tapeShortTick;
   }

   @Nullable
   public final Float tapeX(double headingDegrees, double viewHeadingDegrees) {
      double offset = Companion.wrap(headingDegrees - viewHeadingDegrees);
      return !(offset < -this.tapeHalfSpanDegrees) && !(offset > this.tapeHalfSpanDegrees) ? this.centerX + (float)(offset * this.tapePixelsPerDegree) : null;
   }

   public final float getSightGap() {
      return this.sightGap;
   }

   public final float getSightArm() {
      return this.sightArm;
   }

   public final float getSightOuterStart() {
      return this.sightOuterStart;
   }

   public final float getSightOuterEnd() {
      return this.sightOuterEnd;
   }

   public final float getSightDiagonalStart() {
      return this.sightDiagonalStart;
   }

   public final float getSightDiagonalEnd() {
      return this.sightDiagonalEnd;
   }

   public final float getBoxHalfWidth() {
      return this.boxHalfWidth;
   }

   public final float getBoxTop() {
      return this.boxTop;
   }

   public final float getBoxHeight() {
      return this.boxHeight;
   }

   public final float getBoxCorner() {
      return this.boxCorner;
   }

   public final float getBoxMarkHalfWidth() {
      return this.boxMarkHalfWidth;
   }

   public final float getBoxMarkHalfHeight() {
      return this.boxMarkHalfHeight;
   }

   public final float getFrameHalfWidth() {
      return this.frameHalfWidth;
   }

   public final float getFrameTop() {
      return this.frameTop;
   }

   public final float getFrameBottom() {
      return this.frameBottom;
   }

   @NotNull
   public final HelicopterWtHudLayout.Point boxMark(double yaw, double pitch, double yawLimit, double pitchUp, double pitchDown) {
      if (Double.isInfinite(yaw) || Double.isNaN(yaw) || Double.isInfinite(pitch) || Double.isNaN(pitch)) {
         int $i$a$-require-HelicopterWtHudLayout$boxMark$1 = 0;
         String var19 = "HUD sight box: look " + yaw + ", " + pitch + " degrees";
         throw new IllegalArgumentException(var19.toString());
      } else if (!(yawLimit > 0.0) || !(pitchUp > 0.0) || !(pitchDown > 0.0)) {
         int $i$a$-require-HelicopterWtHudLayout$boxMark$2 = 0;
         String var17 = "HUD sight box: limits " + yawLimit + ", " + pitchUp + ", " + pitchDown;
         throw new IllegalArgumentException(var17.toString());
      } else {
         double horizontal = RangesKt.coerceIn(yaw / yawLimit, -1.0, 1.0);
         double vertical = RangesKt.coerceIn((pitch + pitchUp) / (pitchUp + pitchDown), 0.0, 1.0);
         float x = this.centerX + (float)(horizontal * (this.boxHalfWidth - this.boxMarkHalfWidth));
         float y = this.boxTop + this.boxMarkHalfHeight + (float)(vertical * (this.boxHeight - 2.0F * this.boxMarkHalfHeight));
         return new HelicopterWtHudLayout.Point(x, y);
      }
   }

   @JvmStatic
   @NotNull
   public static final String headingLabel(int degrees) {
      return Companion.headingLabel(degrees);
   }

   @JvmStatic
   public static final int whole(double value) {
      return Companion.whole(value);
   }

   @JvmStatic
   public static final int collectivePercent(double share) {
      return Companion.collectivePercent(share);
   }

      public static final class Arrow {
      private final boolean visible;
      private final float dx;
      private final float dy;
      private final float length;

      public Arrow(boolean visible, float dx, float dy, float length) {
         this.visible = visible;
         this.dx = dx;
         this.dy = dy;
         this.length = length;
      }

      public final boolean getVisible() {
         return this.visible;
      }

      public final float getDx() {
         return this.dx;
      }

      public final float getDy() {
         return this.dy;
      }

      public final float getLength() {
         return this.length;
      }

      public final boolean component1() {
         return this.visible;
      }

      public final float component2() {
         return this.dx;
      }

      public final float component3() {
         return this.dy;
      }

      public final float component4() {
         return this.length;
      }

      @NotNull
      public final HelicopterWtHudLayout.Arrow copy(boolean visible, float dx, float dy, float length) {
         return new HelicopterWtHudLayout.Arrow(visible, dx, dy, length);
      }

      // $VF: synthetic method
      public static HelicopterWtHudLayout.Arrow copy$default(
         HelicopterWtHudLayout.Arrow var0, boolean var1, float var2, float var3, float var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.visible;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.dx;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.dy;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.length;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Arrow(visible=" + this.visible + ", dx=" + this.dx + ", dy=" + this.dy + ", length=" + this.length + ")";
      }

      @Override
      public int hashCode() {
         int result = Boolean.hashCode(this.visible);
         result = result * 31 + Float.hashCode(this.dx);
         result = result * 31 + Float.hashCode(this.dy);
         return result * 31 + Float.hashCode(this.length);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HelicopterWtHudLayout.Arrow var2)) {
            return false;
         } else if (this.visible != var2.visible) {
            return false;
         } else if (Float.compare(this.dx, var2.dx) != 0) {
            return false;
         } else {
            return Float.compare(this.dy, var2.dy) != 0 ? false : Float.compare(this.length, var2.length) == 0;
         }
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final String headingLabel(int degrees) {
         return switch (Math.floorMod(degrees, 360)) {
            case 0 -> "N";
            case 90 -> "E";
            case 180 -> "S";
            case 270 -> "W";
            default -> String.valueOf(Math.floorMod(degrees, 360));
         };
      }

      @JvmStatic
      public final int whole(double value) {
         if (Double.isInfinite(value) || Double.isNaN(value)) {
            int $i$a$-require-HelicopterWtHudLayout$Companion$whole$1 = 0;
            String var5 = "HUD readout: " + value + " is not a number";
            throw new IllegalArgumentException(var5.toString());
         } else {
            return MathKt.roundToInt(value);
         }
      }

      @JvmStatic
      public final int collectivePercent(double share) {
         if (Double.isInfinite(share) || Double.isNaN(share)) {
            int $i$a$-require-HelicopterWtHudLayout$Companion$collectivePercent$1 = 0;
            String var5 = "HUD collective: " + share + " is not a number";
            throw new IllegalArgumentException(var5.toString());
         } else {
            double mark = 0.5;
            return share == mark
               ? 50
               : (share < mark ? (int)Math.min(49.0, Math.floor(share * 100.0 + 1.0E-9)) : (int)Math.max(51.0, Math.ceil(share * 100.0 - 1.0E-9)));
         }
      }

      private final double wrap(double degrees) {
         double wrapped = degrees % 360.0;
         if (wrapped >= 180.0) {
            wrapped -= 360.0;
         }

         if (wrapped < -180.0) {
            wrapped += 360.0;
         }

         return wrapped;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Point {
      private final float x;
      private final float y;

      public Point(float x, float y) {
         this.x = x;
         this.y = y;
      }

      public final float getX() {
         return this.x;
      }

      public final float getY() {
         return this.y;
      }

      public final float component1() {
         return this.x;
      }

      public final float component2() {
         return this.y;
      }

      @NotNull
      public final HelicopterWtHudLayout.Point copy(float x, float y) {
         return new HelicopterWtHudLayout.Point(x, y);
      }

      // $VF: synthetic method
      public static HelicopterWtHudLayout.Point copy$default(HelicopterWtHudLayout.Point var0, float var1, float var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.y;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Point(x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.x);
         return result * 31 + Float.hashCode(this.y);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HelicopterWtHudLayout.Point var2)) {
            return false;
         } else {
            return Float.compare(this.x, var2.x) != 0 ? false : Float.compare(this.y, var2.y) == 0;
         }
      }
   }
}
