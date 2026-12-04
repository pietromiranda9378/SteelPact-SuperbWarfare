package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.List;
import java.util.function.Function;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSeatingStateOwner<T> {
   @NotNull
   private final List<T> slots;
   private boolean resizing;

   public VehicleSeatingStateOwner(@NotNull List<T> slots) {
      super();
      Intrinsics.checkNotNullParameter(slots, "slots");
      this.slots = slots;
   }

   @NotNull
   public final List<T> getSlots() {
      return this.slots;
   }

   public final void ensureSize(int target, @NotNull Function1<? super T, Unit> detach) {
      Intrinsics.checkNotNullParameter(detach, "detach");
      if (target < 0) {
         int $i$a$_require_VehicleSeatingStateOwner$ensureSize$1 = 0;
         String var10 = "Seat count must not be negative";
         throw new IllegalArgumentException(var10.toString());
      } else if (!this.resizing && target != this.slots.size()) {
         this.resizing = true;

         try {
            if (target < this.slots.size()) {
               Iterable $this$forEach$iv = CollectionsKt.filterNotNull(CollectionsKt.drop(this.slots, target));
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  ((kotlin.jvm.functions.Function1)detach).invoke(element$iv);
               }
            }

            while (this.slots.size() > target) {
               CollectionsKt.removeLast(this.slots);
            }

            while (this.slots.size() < target) {
               this.slots.add(null);
            }
         } finally {
            this.resizing = false;
         }
      }
   }

   @Nullable
   public final T first() {
      return (T)CollectionsKt.firstOrNull(this.slots);
   }

   @Nullable
   public final T at(int index) {
      return (T)CollectionsKt.getOrNull(this.slots, index);
   }

   public final int indexOf(@Nullable T entity) {
      return entity == null ? -1 : this.slots.indexOf(entity);
   }

   public final int insert(@NotNull T entity, @Nullable Function<T, Integer> indexOverride) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int existing = this.slots.indexOf(entity);
      if (existing >= 0) {
         return existing;
      } else {
         int var13;
         label53: {
            if (indexOverride != null) {
               Integer var10000 = (Integer)indexOverride.apply(entity);
               if (var10000 != null) {
                  var13 = var10000;
                  break label53;
               }
            }

            var13 = -1;
         }

         int requested = var13;
         label48:
         if (requested == -1) {
            List $this$indexOfFirst$iv = this.slots;
            int $i$f$indexOfFirst = 0;
            int index$iv = 0;

            for (Object item$iv : $this$indexOfFirst$iv) {
               int $i$a$_indexOfFirst_VehicleSeatingStateOwner$insert$index$1 = 0;
               if (item$iv == null) {
                  var13 = index$iv;
                  break label48;
               }

               index$iv++;
            }

            var13 = -1;
         } else {
            var13 = requested;
         }

         int index = var13;
         if ((0 <= index ? index < this.slots.size() : false) && this.slots.get(index) == null) {
            this.slots.set(index, (T)entity);
            return index;
         } else {
            return -1;
         }
      }
   }

   public final int remove(@NotNull T entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = this.slots.indexOf(entity);
      if (index < 0) {
         return -1;
      } else {
         this.slots.set(index, null);
         return index;
      }
   }

   public final boolean move(@NotNull T entity, int targetIndex) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if ((0 <= targetIndex ? targetIndex < this.slots.size() : false) && this.slots.get(targetIndex) == null) {
         int previousIndex = this.slots.indexOf(entity);
         if (previousIndex < 0) {
            return false;
         } else {
            this.slots.set(previousIndex, null);
            this.slots.set(targetIndex, (T)entity);
            return true;
         }
      } else {
         return false;
      }
   }
}
