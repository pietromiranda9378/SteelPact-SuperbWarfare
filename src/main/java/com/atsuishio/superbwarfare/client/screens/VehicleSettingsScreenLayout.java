package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSettingsScreenLayout {
   @NotNull
   public static final VehicleSettingsScreenLayout INSTANCE = new VehicleSettingsScreenLayout();

   private VehicleSettingsScreenLayout() {
   }

   public final int top(int height) {
      return Math.max(32, height / 6);
   }

   @NotNull
   public final VehicleSettingsScreenLayout.Layout place(int width, int height, int panelLines, boolean ready) {
      int left = width / 2 - 155;
      int right = width / 2 + 5;
      int y = 0;
      y = this.top(height) + (panelLines == 0 ? 0 : panelLines * 10 + 6);
      VehicleSettingsMenuLayout.Box var10000;
      if (ready) {
         var10000 = null;
      } else {
         VehicleSettingsMenuLayout.Box levels = place$box(left, y, 310);
         int $i$a$_also_VehicleSettingsScreenLayout$place$action$1 = 0;
         y += 28;
         var10000 = levels;
      }

      VehicleSettingsMenuLayout.Box action = var10000;
      ArrayList levels = new ArrayList();
      VehicleSettingsMenuLayout.Box effects = null;
      if (ready) {
         int var17 = VehicleSettingsCategory.getEntries().size();

         for (int var12 = 0; var12 < var17; var12++) {
            int $i$a$_repeat_VehicleSettingsScreenLayout$place$1 = 0;
            levels.add(TuplesKt.to(place$box(left, y, 150), place$box(right, y, 150)));
            y += 24;
         }

         effects = place$box(left, y, 310);
         y += 30;
      }

      Triple plane = ready ? new Triple(place$box(left, y, 150), place$box(right, y, 150), place$box(left, y + 24, 310)) : null;
      return new VehicleSettingsScreenLayout.Layout(action, levels, effects, plane, place$box(width / 2 - 100, height - 27, 200));
   }

   private static final VehicleSettingsMenuLayout.Box place$box(int x, int y, int w) {
      return new VehicleSettingsMenuLayout.Box(x, y, w, 20);
   }

         public static final class Layout {
      @Nullable
      private final VehicleSettingsMenuLayout.Box action;
      @NotNull
      private final List<Pair<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box>> levels;
      @Nullable
      private final VehicleSettingsMenuLayout.Box effects;
      @Nullable
      private final Triple<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box> plane;
      @NotNull
      private final VehicleSettingsMenuLayout.Box done;

      public Layout(
         @Nullable VehicleSettingsMenuLayout.Box action,
         @NotNull List<Pair<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box>> levels,
         @Nullable VehicleSettingsMenuLayout.Box effects,
         @Nullable Triple<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box> plane,
         @NotNull VehicleSettingsMenuLayout.Box done
      ) {
         super();
         Intrinsics.checkNotNullParameter(levels, "levels");
         Intrinsics.checkNotNullParameter(done, "done");
         this.action = action;
         this.levels = levels;
         this.effects = effects;
         this.plane = plane;
         this.done = done;
      }

      @Nullable
      public final VehicleSettingsMenuLayout.Box getAction() {
         return this.action;
      }

      @NotNull
      public final List<Pair<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box>> getLevels() {
         return this.levels;
      }

      @Nullable
      public final VehicleSettingsMenuLayout.Box getEffects() {
         return this.effects;
      }

      @Nullable
      public final Triple<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box> getPlane() {
         return this.plane;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Box getDone() {
         return this.done;
      }

      @NotNull
      public final List<VehicleSettingsMenuLayout.Box> getAll() {
         VehicleSettingsMenuLayout.Box[] $this$flatMap$iv = new VehicleSettingsMenuLayout.Box[]{this.action, this.effects, this.done};
         Collection var10000 = CollectionsKt.listOfNotNull($this$flatMap$iv);
         Iterable var12 = this.levels;
         Collection var11 = var10000;
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : var12) {
            Pair it = (Pair)element$iv$iv;
            int $i$a$_flatMap_VehicleSettingsScreenLayout$Layout$all$1 = 0;
            VehicleSettingsMenuLayout.Box[] var10 = new VehicleSettingsMenuLayout.Box[]{
               (VehicleSettingsMenuLayout.Box)it.getFirst(), (VehicleSettingsMenuLayout.Box)it.getSecond()
            };
            Iterable list$iv$iv = CollectionsKt.listOf(var10);
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         var10000 = CollectionsKt.plus(var11, (Iterable & List)destination$iv$iv);
         $this$flatMap$iv = new VehicleSettingsMenuLayout.Box[]{
            this.plane != null ? (VehicleSettingsMenuLayout.Box)this.plane.getFirst() : null,
            this.plane != null ? (VehicleSettingsMenuLayout.Box)this.plane.getSecond() : null,
            this.plane != null ? (VehicleSettingsMenuLayout.Box)this.plane.getThird() : null
         };
         return CollectionsKt.plus(var10000, CollectionsKt.listOfNotNull($this$flatMap$iv));
      }

      @Nullable
      public final VehicleSettingsMenuLayout.Box component1() {
         return this.action;
      }

      @NotNull
      public final List<Pair<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box>> component2() {
         return this.levels;
      }

      @Nullable
      public final VehicleSettingsMenuLayout.Box component3() {
         return this.effects;
      }

      @Nullable
      public final Triple<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box> component4() {
         return this.plane;
      }

      @NotNull
      public final VehicleSettingsMenuLayout.Box component5() {
         return this.done;
      }

      @NotNull
      public final VehicleSettingsScreenLayout.Layout copy(
         @Nullable VehicleSettingsMenuLayout.Box action,
         @NotNull List<Pair<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box>> levels,
         @Nullable VehicleSettingsMenuLayout.Box effects,
         @Nullable Triple<VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box, VehicleSettingsMenuLayout.Box> plane,
         @NotNull VehicleSettingsMenuLayout.Box done
      ) {
         Intrinsics.checkNotNullParameter(levels, "levels");
         Intrinsics.checkNotNullParameter(done, "done");
         return new VehicleSettingsScreenLayout.Layout(action, levels, effects, plane, done);
      }

      // $VF: synthetic method
      public static VehicleSettingsScreenLayout.Layout copy$default(
         VehicleSettingsScreenLayout.Layout var0,
         VehicleSettingsMenuLayout.Box var1,
         List var2,
         VehicleSettingsMenuLayout.Box var3,
         Triple var4,
         VehicleSettingsMenuLayout.Box var5,
         int var6,
         Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.action;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.levels;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.effects;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.plane;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.done;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Layout(action="
            + this.action
            + ", levels="
            + this.levels
            + ", effects="
            + this.effects
            + ", plane="
            + this.plane
            + ", done="
            + this.done
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.action == null ? 0 : this.action.hashCode();
         result = result * 31 + this.levels.hashCode();
         result = result * 31 + (this.effects == null ? 0 : this.effects.hashCode());
         result = result * 31 + (this.plane == null ? 0 : this.plane.hashCode());
         return result * 31 + this.done.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleSettingsScreenLayout.Layout var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.action, var2.action)) {
            return false;
         } else if (!Intrinsics.areEqual(this.levels, var2.levels)) {
            return false;
         } else if (!Intrinsics.areEqual(this.effects, var2.effects)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.plane, var2.plane) ? false : Intrinsics.areEqual(this.done, var2.done);
         }
      }
   }
}
