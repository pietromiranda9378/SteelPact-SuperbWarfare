package com.atsuishio.superbwarfare.client.screens;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSettingsMenuLayout {
   @NotNull
   public static final VehicleSettingsMenuLayout INSTANCE = new VehicleSettingsMenuLayout();
   public static final int WIDTH = 310;
   public static final int HEIGHT = 20;

   private VehicleSettingsMenuLayout() {
   }

   @NotNull
   public final VehicleSettingsMenuLayout.Placement place(int screenWidth, int screenHeight, @NotNull List<VehicleSettingsMenuLayout.Box> widgets) {
      Intrinsics.checkNotNullParameter(widgets, "widgets");
      ArrayList problems = new ArrayList();
      int x = screenWidth / 2 - 155;
      int var10000;
      if (widgets.isEmpty()) {
         problems.add("no vanilla widgets to place against");
         var10000 = screenHeight / 6 - 12 + 29;
      } else {
         Iterator widget = widgets.iterator();
         if (!widget.hasNext()) {
            throw new NoSuchElementException();
         }

         VehicleSettingsMenuLayout.Box it = (VehicleSettingsMenuLayout.Box)widget.next();
         int $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 = 0;
         int var24 = it.getY();

         while (widget.hasNext()) {
            VehicleSettingsMenuLayout.Box itx = (VehicleSettingsMenuLayout.Box)widget.next();
            int $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1x = 0;
            $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 = itx.getY();
            if (var24 > $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1) {
               var24 = $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1;
            }
         }

         int topRow = var24;
         Iterable $this$filter$iv = widgets;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            VehicleSettingsMenuLayout.Box itx = (VehicleSettingsMenuLayout.Box)element$iv$iv;
            int $i$a$_filter_VehicleSettingsMenuLayout$place$y$topBottom$1 = 0;
            if (itx.getY() == topRow) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         Iterator var26 = ((List)destination$iv$iv).iterator();
         if (!var26.hasNext()) {
            throw new NoSuchElementException();
         }

         VehicleSettingsMenuLayout.Box itx = (VehicleSettingsMenuLayout.Box)var26.next();
         int $i$a$_maxOf_VehicleSettingsMenuLayout$place$y$topBottom$2 = 0;
         $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 = itx.getY() + itx.getHeight();

         while (var26.hasNext()) {
            VehicleSettingsMenuLayout.Box itxx = (VehicleSettingsMenuLayout.Box)var26.next();
            $i$f$filterTo = 0;
            int var37 = itxx.getY() + itxx.getHeight();
            if ($i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 < var37) {
               $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 = var37;
            }
         }

         int topBottom = $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1;
         Iterable $this$filter$ivx = widgets;
         $i$a$_minOf_VehicleSettingsMenuLayout$place$y$topRow$1 = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTox = 0;

         for (Object element$iv$ivx : $this$filter$ivx) {
            VehicleSettingsMenuLayout.Box itxx = (VehicleSettingsMenuLayout.Box)element$iv$ivx;
            int $i$a$_filter_VehicleSettingsMenuLayout$place$y$next$1 = 0;
            if (itxx.getY() >= topBottom) {
               destination$iv$ivx.add(element$iv$ivx);
            }
         }

         Iterator var33 = ((List)destination$iv$ivx).iterator();
         Comparable var50;
         if (!var33.hasNext()) {
            var50 = null;
         } else {
            VehicleSettingsMenuLayout.Box itxx = (VehicleSettingsMenuLayout.Box)var33.next();
            $i$f$filterTo = 0;
            Comparable var39 = itxx.getY();

            while (var33.hasNext()) {
               VehicleSettingsMenuLayout.Box itxxx = (VehicleSettingsMenuLayout.Box)var33.next();
               $i$f$filterTox = 0;
               Comparable var44 = itxxx.getY();
               if (var39.compareTo(var44) > 0) {
                  var39 = var44;
               }
            }

            var50 = var39;
         }

         Integer next = (Integer)var50;
         if (next == null) {
            problems.add("no row below the FOV row");
            var10000 = topBottom + 4;
         } else {
            var10000 = topBottom + (next - topBottom - 20) / 2;
         }
      }

      int y = var10000;
      VehicleSettingsMenuLayout.Box box = new VehicleSettingsMenuLayout.Box(x, y, 310, 20);

      for (VehicleSettingsMenuLayout.Box widgetx : widgets) {
         if (box.intersects(widgetx)) {
            problems.add("overlaps a widget at " + widgetx);
         }
      }

      if (box.getX() < 0 || box.getY() < 0 || box.getX() + box.getWidth() > screenWidth || box.getY() + box.getHeight() > screenHeight) {
         problems.add("outside the " + screenWidth + "x" + screenHeight + " screen at " + box);
      }

      return new VehicleSettingsMenuLayout.Placement(box, problems);
   }

      public static final class Box {
      private final int x;
      private final int y;
      private final int width;
      private final int height;

      public Box(int x, int y, int width, int height) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      public final boolean intersects(@NotNull VehicleSettingsMenuLayout.Box other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return this.x < other.x + other.width && other.x < this.x + this.width && this.y < other.y + other.height && other.y < this.y + this.height;
      }

      public final int component1() {
         return this.x;
      }

      public final int component2() {
         return this.y;
      }

      public final int component3() {
         return this.width;
      }

      public final int component4() {
         return this.height;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Box copy(int x, int y, int width, int height) {
         return new VehicleSettingsMenuLayout.Box(x, y, width, height);
      }

      // $VF: synthetic method
      public static VehicleSettingsMenuLayout.Box copy$default(
         VehicleSettingsMenuLayout.Box var0, int var1, int var2, int var3, int var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.x;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.y;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.width;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.height;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Box(x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.x);
         result = result * 31 + Integer.hashCode(this.y);
         result = result * 31 + Integer.hashCode(this.width);
         return result * 31 + Integer.hashCode(this.height);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleSettingsMenuLayout.Box var2)) {
            return false;
         } else if (this.x != var2.x) {
            return false;
         } else if (this.y != var2.y) {
            return false;
         } else {
            return this.width != var2.width ? false : this.height == var2.height;
         }
      }
   }

      public static final class Placement {
      @NotNull
      private final VehicleSettingsMenuLayout.Box box;
      @NotNull
      private final List<String> problems;

      public Placement(@NotNull VehicleSettingsMenuLayout.Box box, @NotNull List<String> problems) {
         Intrinsics.checkNotNullParameter(box, "box");
         Intrinsics.checkNotNullParameter(problems, "problems");
         super();
         this.box = box;
         this.problems = problems;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Box getBox() {
         return this.box;
      }

      @NotNull
      public final List<String> getProblems() {
         return this.problems;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Box component1() {
         return this.box;
      }

      @NotNull
      public final List<String> component2() {
         return this.problems;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Placement copy(@NotNull VehicleSettingsMenuLayout.Box box, @NotNull List<String> problems) {
         Intrinsics.checkNotNullParameter(box, "box");
         Intrinsics.checkNotNullParameter(problems, "problems");
         return new VehicleSettingsMenuLayout.Placement(box, problems);
      }

      // $VF: synthetic method
      public static VehicleSettingsMenuLayout.Placement copy$default(
         VehicleSettingsMenuLayout.Placement var0, VehicleSettingsMenuLayout.Box var1, List var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.box;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.problems;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Placement(box=" + this.box + ", problems=" + this.problems + ")";
      }

      @Override
      public int hashCode() {
         int result = this.box.hashCode();
         return result * 31 + this.problems.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleSettingsMenuLayout.Placement var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.box, var2.box) ? false : Intrinsics.areEqual(this.problems, var2.problems);
         }
      }
   }
}
