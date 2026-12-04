package com.atsuishio.superbwarfare.client.overlay.reticle;

import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public sealed interface ReticleMark permits ReticleMark.Stroke, ReticleMark.Text, ReticleMark.Triangle {
   @Nullable
   Integer getInk();

   @NotNull
   ReticleAnchor getAnchor();

      public static final class Circle implements ReticleMark.Stroke {
      private final double cx;
      private final double cy;
      private final double radius;
      private final double weight;
      @Nullable
      private final Integer ink;
      @NotNull
      private final ReticleAnchor anchor;

      public Circle(double cx, double cy, double radius, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.cx = cx;
         this.cy = cy;
         this.radius = radius;
         this.weight = weight;
         this.ink = ink;
         this.anchor = anchor;
      }

      public final double getCx() {
         return this.cx;
      }

      public final double getCy() {
         return this.cy;
      }

      public final double getRadius() {
         return this.radius;
      }

      @Override
      public double getWeight() {
         return this.weight;
      }

      @Nullable
      @Override
      public Integer getInk() {
         return this.ink;
      }

      @NotNull
      @Override
      public ReticleAnchor getAnchor() {
         return this.anchor;
      }

      public final double component1() {
         return this.cx;
      }

      public final double component2() {
         return this.cy;
      }

      public final double component3() {
         return this.radius;
      }

      public final double component4() {
         return this.weight;
      }

      @Nullable
      public final Integer component5() {
         return this.ink;
      }

      @NotNull
      public final ReticleAnchor component6() {
         return this.anchor;
      }

      @NotNull
      public final ReticleMark.Circle copy(double cx, double cy, double radius, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new ReticleMark.Circle(cx, cy, radius, weight, ink, anchor);
      }

      // $VF: synthetic method
      public static ReticleMark.Circle copy$default(
         ReticleMark.Circle var0, double var1, double var3, double var5, double var7, Integer var9, ReticleAnchor var10, int var11, Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.cx;
         }

         if ((var11 & 2) != 0) {
            var3 = var0.cy;
         }

         if ((var11 & 4) != 0) {
            var5 = var0.radius;
         }

         if ((var11 & 8) != 0) {
            var7 = var0.weight;
         }

         if ((var11 & 16) != 0) {
            var9 = var0.ink;
         }

         if ((var11 & 32) != 0) {
            var10 = var0.anchor;
         }

         return var0.copy(var1, var3, var5, var7, var9, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "Circle(cx="
            + this.cx
            + ", cy="
            + this.cy
            + ", radius="
            + this.radius
            + ", weight="
            + this.weight
            + ", ink="
            + this.ink
            + ", anchor="
            + this.anchor
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.cx);
         result = result * 31 + Double.hashCode(this.cy);
         result = result * 31 + Double.hashCode(this.radius);
         result = result * 31 + Double.hashCode(this.weight);
         result = result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
         return result * 31 + this.anchor.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleMark.Circle var2)) {
            return false;
         } else if (Double.compare(this.cx, var2.cx) != 0) {
            return false;
         } else if (Double.compare(this.cy, var2.cy) != 0) {
            return false;
         } else if (Double.compare(this.radius, var2.radius) != 0) {
            return false;
         } else if (Double.compare(this.weight, var2.weight) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ink, var2.ink) ? false : this.anchor == var2.anchor;
         }
      }
   }

      public static final class Line implements ReticleMark.Stroke {
      private final double x0;
      private final double y0;
      private final double x1;
      private final double y1;
      private final double weight;
      @Nullable
      private final Integer ink;
      @NotNull
      private final ReticleAnchor anchor;

      public Line(double x0, double y0, double x1, double y1, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.x0 = x0;
         this.y0 = y0;
         this.x1 = x1;
         this.y1 = y1;
         this.weight = weight;
         this.ink = ink;
         this.anchor = anchor;
      }

      public final double getX0() {
         return this.x0;
      }

      public final double getY0() {
         return this.y0;
      }

      public final double getX1() {
         return this.x1;
      }

      public final double getY1() {
         return this.y1;
      }

      @Override
      public double getWeight() {
         return this.weight;
      }

      @Nullable
      @Override
      public Integer getInk() {
         return this.ink;
      }

      @NotNull
      @Override
      public ReticleAnchor getAnchor() {
         return this.anchor;
      }

      public final double component1() {
         return this.x0;
      }

      public final double component2() {
         return this.y0;
      }

      public final double component3() {
         return this.x1;
      }

      public final double component4() {
         return this.y1;
      }

      public final double component5() {
         return this.weight;
      }

      @Nullable
      public final Integer component6() {
         return this.ink;
      }

      @NotNull
      public final ReticleAnchor component7() {
         return this.anchor;
      }

      @NotNull
      public final ReticleMark.Line copy(double x0, double y0, double x1, double y1, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new ReticleMark.Line(x0, y0, x1, y1, weight, ink, anchor);
      }

      // $VF: synthetic method
      public static ReticleMark.Line copy$default(
         ReticleMark.Line var0, double var1, double var3, double var5, double var7, double var9, Integer var11, ReticleAnchor var12, int var13, Object var14
      ) {
         if ((var13 & 1) != 0) {
            var1 = var0.x0;
         }

         if ((var13 & 2) != 0) {
            var3 = var0.y0;
         }

         if ((var13 & 4) != 0) {
            var5 = var0.x1;
         }

         if ((var13 & 8) != 0) {
            var7 = var0.y1;
         }

         if ((var13 & 16) != 0) {
            var9 = var0.weight;
         }

         if ((var13 & 32) != 0) {
            var11 = var0.ink;
         }

         if ((var13 & 64) != 0) {
            var12 = var0.anchor;
         }

         return var0.copy(var1, var3, var5, var7, var9, var11, var12);
      }

      @NotNull
      @Override
      public String toString() {
         return "Line(x0="
            + this.x0
            + ", y0="
            + this.y0
            + ", x1="
            + this.x1
            + ", y1="
            + this.y1
            + ", weight="
            + this.weight
            + ", ink="
            + this.ink
            + ", anchor="
            + this.anchor
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.x0);
         result = result * 31 + Double.hashCode(this.y0);
         result = result * 31 + Double.hashCode(this.x1);
         result = result * 31 + Double.hashCode(this.y1);
         result = result * 31 + Double.hashCode(this.weight);
         result = result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
         return result * 31 + this.anchor.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleMark.Line var2)) {
            return false;
         } else if (Double.compare(this.x0, var2.x0) != 0) {
            return false;
         } else if (Double.compare(this.y0, var2.y0) != 0) {
            return false;
         } else if (Double.compare(this.x1, var2.x1) != 0) {
            return false;
         } else if (Double.compare(this.y1, var2.y1) != 0) {
            return false;
         } else if (Double.compare(this.weight, var2.weight) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ink, var2.ink) ? false : this.anchor == var2.anchor;
         }
      }
   }

      public static final class Path implements ReticleMark.Stroke {
      @NotNull
      private final List<Double> points;
      private final double weight;
      @Nullable
      private final Integer ink;
      @NotNull
      private final ReticleAnchor anchor;

      public Path(@NotNull List<Double> points, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.points = points;
         this.weight = weight;
         this.ink = ink;
         this.anchor = anchor;
      }

      @NotNull
      public final List<Double> getPoints() {
         return this.points;
      }

      @Override
      public double getWeight() {
         return this.weight;
      }

      @Nullable
      @Override
      public Integer getInk() {
         return this.ink;
      }

      @NotNull
      @Override
      public ReticleAnchor getAnchor() {
         return this.anchor;
      }

      @NotNull
      public final List<Double> component1() {
         return this.points;
      }

      public final double component2() {
         return this.weight;
      }

      @Nullable
      public final Integer component3() {
         return this.ink;
      }

      @NotNull
      public final ReticleAnchor component4() {
         return this.anchor;
      }

      @NotNull
      public final ReticleMark.Path copy(@NotNull List<Double> points, double weight, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new ReticleMark.Path(points, weight, ink, anchor);
      }

      // $VF: synthetic method
      public static ReticleMark.Path copy$default(ReticleMark.Path var0, List var1, double var2, Integer var4, ReticleAnchor var5, int var6, Object var7) {
         if ((var6 & 1) != 0) {
            var1 = var0.points;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.weight;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.ink;
         }

         if ((var6 & 8) != 0) {
            var5 = var0.anchor;
         }

         return var0.copy(var1, var2, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Path(points=" + this.points + ", weight=" + this.weight + ", ink=" + this.ink + ", anchor=" + this.anchor + ")";
      }

      @Override
      public int hashCode() {
         int result = this.points.hashCode();
         result = result * 31 + Double.hashCode(this.weight);
         result = result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
         return result * 31 + this.anchor.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleMark.Path var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.points, var2.points)) {
            return false;
         } else if (Double.compare(this.weight, var2.weight) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ink, var2.ink) ? false : this.anchor == var2.anchor;
         }
      }
   }

      public sealed interface Stroke extends ReticleMark permits ReticleMark.Circle, ReticleMark.Line, ReticleMark.Path {
      double getWeight();
   }

      public static final class Text implements ReticleMark {
      @NotNull
      private final String text;
      private final double x;
      private final double y;
      private final double size;
      @NotNull
      private final ReticleTextAlign align;
      @Nullable
      private final Integer ink;
      @NotNull
      private final ReticleAnchor anchor;

      public Text(@NotNull String text, double x, double y, double size, @NotNull ReticleTextAlign align, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(text, "text");
         Intrinsics.checkNotNullParameter(align, "align");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.text = text;
         this.x = x;
         this.y = y;
         this.size = size;
         this.align = align;
         this.ink = ink;
         this.anchor = anchor;
      }

      @NotNull
      public final String getText() {
         return this.text;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      public final double getSize() {
         return this.size;
      }

      @NotNull
      public final ReticleTextAlign getAlign() {
         return this.align;
      }

      @Nullable
      @Override
      public Integer getInk() {
         return this.ink;
      }

      @NotNull
      @Override
      public ReticleAnchor getAnchor() {
         return this.anchor;
      }

      @NotNull
      public final String component1() {
         return this.text;
      }

      public final double component2() {
         return this.x;
      }

      public final double component3() {
         return this.y;
      }

      public final double component4() {
         return this.size;
      }

      @NotNull
      public final ReticleTextAlign component5() {
         return this.align;
      }

      @Nullable
      public final Integer component6() {
         return this.ink;
      }

      @NotNull
      public final ReticleAnchor component7() {
         return this.anchor;
      }

      @NotNull
      public final ReticleMark.Text copy(
         @NotNull String text, double x, double y, double size, @NotNull ReticleTextAlign align, @Nullable Integer ink, @NotNull ReticleAnchor anchor
      ) {
         Intrinsics.checkNotNullParameter(text, "text");
         Intrinsics.checkNotNullParameter(align, "align");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new ReticleMark.Text(text, x, y, size, align, ink, anchor);
      }

      // $VF: synthetic method
      public static ReticleMark.Text copy$default(
         ReticleMark.Text var0,
         String var1,
         double var2,
         double var4,
         double var6,
         ReticleTextAlign var8,
         Integer var9,
         ReticleAnchor var10,
         int var11,
         Object var12
      ) {
         if ((var11 & 1) != 0) {
            var1 = var0.text;
         }

         if ((var11 & 2) != 0) {
            var2 = var0.x;
         }

         if ((var11 & 4) != 0) {
            var4 = var0.y;
         }

         if ((var11 & 8) != 0) {
            var6 = var0.size;
         }

         if ((var11 & 16) != 0) {
            var8 = var0.align;
         }

         if ((var11 & 32) != 0) {
            var9 = var0.ink;
         }

         if ((var11 & 64) != 0) {
            var10 = var0.anchor;
         }

         return var0.copy(var1, var2, var4, var6, var8, var9, var10);
      }

      @NotNull
      @Override
      public String toString() {
         return "Text(text="
            + this.text
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", size="
            + this.size
            + ", align="
            + this.align
            + ", ink="
            + this.ink
            + ", anchor="
            + this.anchor
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.text.hashCode();
         result = result * 31 + Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         result = result * 31 + Double.hashCode(this.size);
         result = result * 31 + this.align.hashCode();
         result = result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
         return result * 31 + this.anchor.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleMark.Text var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.text, var2.text)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else if (Double.compare(this.y, var2.y) != 0) {
            return false;
         } else if (Double.compare(this.size, var2.size) != 0) {
            return false;
         } else if (this.align != var2.align) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ink, var2.ink) ? false : this.anchor == var2.anchor;
         }
      }
   }

      public static final class Triangle implements ReticleMark {
      @NotNull
      private final List<Double> points;
      @Nullable
      private final Integer ink;
      @NotNull
      private final ReticleAnchor anchor;

      public Triangle(@NotNull List<Double> points, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.points = points;
         this.ink = ink;
         this.anchor = anchor;
      }

      @NotNull
      public final List<Double> getPoints() {
         return this.points;
      }

      @Nullable
      @Override
      public Integer getInk() {
         return this.ink;
      }

      @NotNull
      @Override
      public ReticleAnchor getAnchor() {
         return this.anchor;
      }

      @NotNull
      public final List<Double> component1() {
         return this.points;
      }

      @Nullable
      public final Integer component2() {
         return this.ink;
      }

      @NotNull
      public final ReticleAnchor component3() {
         return this.anchor;
      }

      @NotNull
      public final ReticleMark.Triangle copy(@NotNull List<Double> points, @Nullable Integer ink, @NotNull ReticleAnchor anchor) {
         Intrinsics.checkNotNullParameter(points, "points");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new ReticleMark.Triangle(points, ink, anchor);
      }

      // $VF: synthetic method
      public static ReticleMark.Triangle copy$default(ReticleMark.Triangle var0, List var1, Integer var2, ReticleAnchor var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.points;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.ink;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.anchor;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Triangle(points=" + this.points + ", ink=" + this.ink + ", anchor=" + this.anchor + ")";
      }

      @Override
      public int hashCode() {
         int result = this.points.hashCode();
         result = result * 31 + (this.ink == null ? 0 : this.ink.hashCode());
         return result * 31 + this.anchor.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ReticleMark.Triangle var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.points, var2.points)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.ink, var2.ink) ? false : this.anchor == var2.anchor;
         }
      }
   }
}
