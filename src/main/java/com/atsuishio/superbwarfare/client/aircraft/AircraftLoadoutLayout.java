package com.atsuishio.superbwarfare.client.aircraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntProgression;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutLayout {
   @NotNull
   public static final AircraftLoadoutLayout INSTANCE = new AircraftLoadoutLayout();
   public static final int BUTTON_WIDTH = 20;
   public static final int BUTTON_HEIGHT = 14;
   public static final int HOTBAR_CLEARANCE = 48;

   private AircraftLoadoutLayout() {
   }

   @NotNull
   public final List<AircraftLoadoutLayout.Placement> place(
      @NotNull List<AircraftLoadoutLayout.Anchor> anchors, int width, int height, int bayRows, int bottomClearance, int leftClearance
   ) {
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      int left = RangesKt.coerceIn(leftClearance, 2, RangesKt.coerceAtLeast(width - 20 - 2, 2));
      int right = RangesKt.coerceAtLeast(width - 20 - 2, left);
      int bottom = RangesKt.coerceAtLeast(height - bottomClearance - 14 - bayRows * 23, 52);
      ArrayList assigned = new ArrayList();
      Iterable $this$sortedBy$iv = anchors;
      int $i$f$sortedBy = 0;

      for (AircraftLoadoutLayout.Anchor anchor : CollectionsKt.sortedWith($this$sortedBy$iv, new AircraftLoadoutLayout$place$$inlined$sortedBy$1())) {
         Pair preferred = TuplesKt.to(RangesKt.coerceIn(anchor.getX() - 10, left, right), RangesKt.coerceIn(anchor.getY() + 12, 52, bottom));
         Collection var10000 = CollectionsKt.listOf(preferred);
         Iterable position = (Iterable)RangesKt.step((IntProgression)(new IntRange(52, bottom)), 18);
         Collection var36 = var10000;
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;
         Iterator minElem$iv = position.iterator();

         while (minElem$iv.hasNext()) {
            int element$iv$iv = ((IntIterator)minElem$iv).nextInt();
            int y = element$iv$iv;
            int $i$a$-flatMap-AircraftLoadoutLayout$place$candidates$1 = 0;
            Iterable $this$map$iv = (Iterable)RangesKt.step((IntProgression)(new IntRange(left, right)), 24);
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;
            Iterator $i$f$none = $this$map$iv.iterator();

            while ($i$f$none.hasNext()) {
               int item$iv$iv = ((IntIterator)$i$f$none).nextInt();
               int $i$a$-map-AircraftLoadoutLayout$place$candidates$1$1 = 0;
               destination$iv$ivx.add(TuplesKt.to(item$iv$iv, y));
            }

            var list$iv$iv = (Iterable & List)destination$iv$ivx;
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         List candidates = CollectionsKt.plus(var36, (Iterable & List)destination$iv$iv);
         Iterable $this$filter$iv = candidates;
         int $i$f$filter = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Pair var57 = (Pair)element$iv$iv;
            int $i$a$-filter-AircraftLoadoutLayout$place$position$1 = 0;
            int x = ((Number)var57.component1()).intValue();
            int y = ((Number)var57.component2()).intValue();
            var $this$none$iv = assigned;
            int $i$f$none = 0;
            boolean var68;
            if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
               var68 = true;
            } else {
               Iterator var66 = $this$none$iv.iterator();

               while (true) {
                  if (!var66.hasNext()) {
                     var68 = true;
                     break;
                  }

                  Object element$iv = var66.next();
                  AircraftLoadoutLayout.Placement it = (AircraftLoadoutLayout.Placement)element$iv;
                  int $i$a$-none-AircraftLoadoutLayout$place$position$1$1 = 0;
                  if (x < it.getX() + 20 + 3 && x + 20 + 3 > it.getX() && y < it.getY() + 14 + 3 && y + 14 + 3 > it.getY()) {
                     var68 = false;
                     break;
                  }
               }
            }

            if (var68) {
               destination$iv$ivx.add(element$iv$iv);
            }
         }

         $this$filter$iv = (Iterable & List)destination$iv$ivx;
         int $i$f$minByOrNull = 0;
         Iterator iterator$iv = $this$filter$iv.iterator();
         if (!iterator$iv.hasNext()) {
            var10000 = null;
         } else {
            destination$iv$ivx = (Collection)iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               var10000 = destination$iv$ivx;
            } else {
               Pair var47 = (Pair)destination$iv$ivx;
               int $i$a$-minByOrNull-AircraftLoadoutLayout$place$position$2 = 0;
               int xx = ((Number)var47.component1()).intValue();
               int yx = ((Number)var47.component2()).intValue();
               double minValue$iv = Math.pow(xx - ((Number)preferred.getFirst()).intValue(), 2) + Math.pow(yx - ((Number)preferred.getSecond()).intValue(), 2);

               do {
                  Object e$iv = iterator$iv.next();
                  Pair var55 = (Pair)e$iv;
                  yx = 0;
                  int xxx = ((Number)var55.component1()).intValue();
                  int yxx = ((Number)var55.component2()).intValue();
                  double v$iv = Math.pow(xxx - ((Number)preferred.getFirst()).intValue(), 2) + Math.pow(yxx - ((Number)preferred.getSecond()).intValue(), 2);
                  if (Double.compare(minValue$iv, v$iv) > 0) {
                     destination$iv$ivx = (Collection)e$iv;
                     minValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               var10000 = destination$iv$ivx;
            }
         }

         Pair var70 = (Pair)var10000;
         if ((Pair)var10000 == null) {
            var70 = preferred;
         }

         Pair positionx = var70;
         assigned.add(new AircraftLoadoutLayout.Placement(anchor, ((Number)positionx.getFirst()).intValue(), ((Number)positionx.getSecond()).intValue()));
      }

      return assigned;
   }

   // $VF: synthetic method
   public static List place$default(AircraftLoadoutLayout var0, List var1, int var2, int var3, int var4, int var5, int var6, int var7, Object var8) {
      if ((var7 & 16) != 0) {
         var5 = 48;
      }

      if ((var7 & 32) != 0) {
         var6 = 2;
      }

      return var0.place(var1, var2, var3, var4, var5, var6);
   }

      public static final class Anchor {
      @NotNull
      private final String id;
      @NotNull
      private final String name;
      private final int x;
      private final int y;

      public Anchor(@NotNull String id, @NotNull String name, int x, int y) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(name, "name");
         super();
         this.id = id;
         this.name = name;
         this.x = x;
         this.y = y;
      }

      @NotNull
      public final String getId() {
         return this.id;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      @NotNull
      public final String component1() {
         return this.id;
      }

      @NotNull
      public final String component2() {
         return this.name;
      }

      public final int component3() {
         return this.x;
      }

      public final int component4() {
         return this.y;
      }

      @NotNull
      public final AircraftLoadoutLayout.Anchor copy(@NotNull String id, @NotNull String name, int x, int y) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(name, "name");
         return new AircraftLoadoutLayout.Anchor(id, name, x, y);
      }

      // $VF: synthetic method
      public static AircraftLoadoutLayout.Anchor copy$default(
         AircraftLoadoutLayout.Anchor var0, String var1, String var2, int var3, int var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.name;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.x;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.y;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Anchor(id=" + this.id + ", name=" + this.name + ", x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + this.name.hashCode();
         result = result * 31 + Integer.hashCode(this.x);
         return result * 31 + Integer.hashCode(this.y);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutLayout.Anchor var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (!Intrinsics.areEqual(this.name, var2.name)) {
            return false;
         } else {
            return this.x != var2.x ? false : this.y == var2.y;
         }
      }
   }

      public static final class Placement {
      @NotNull
      private final AircraftLoadoutLayout.Anchor anchor;
      private final int x;
      private final int y;

      public Placement(@NotNull AircraftLoadoutLayout.Anchor anchor, int x, int y) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         super();
         this.anchor = anchor;
         this.x = x;
         this.y = y;
      }

      @NotNull
      public final AircraftLoadoutLayout.Anchor getAnchor() {
         return this.anchor;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      @NotNull
      public final AircraftLoadoutLayout.Anchor component1() {
         return this.anchor;
      }

      public final int component2() {
         return this.x;
      }

      public final int component3() {
         return this.y;
      }

      @NotNull
      public final AircraftLoadoutLayout.Placement copy(@NotNull AircraftLoadoutLayout.Anchor anchor, int x, int y) {
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         return new AircraftLoadoutLayout.Placement(anchor, x, y);
      }

      // $VF: synthetic method
      public static AircraftLoadoutLayout.Placement copy$default(
         AircraftLoadoutLayout.Placement var0, AircraftLoadoutLayout.Anchor var1, int var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.anchor;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.x;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.y;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Placement(anchor=" + this.anchor + ", x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int result = this.anchor.hashCode();
         result = result * 31 + Integer.hashCode(this.x);
         return result * 31 + Integer.hashCode(this.y);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutLayout.Placement var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.anchor, var2.anchor)) {
            return false;
         } else {
            return this.x != var2.x ? false : this.y == var2.y;
         }
      }
   }
}
