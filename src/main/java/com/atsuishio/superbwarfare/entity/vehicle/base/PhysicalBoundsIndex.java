package com.atsuishio.superbwarfare.entity.vehicle.base;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PhysicalBoundsIndex<T> {
   @NotNull
   private final WeakHashMap<T, PhysicalBoundsIndex.Entry<T>> entries = new WeakHashMap<>();
   @NotNull
   private final Long2ObjectOpenHashMap<Set<PhysicalBoundsIndex.Entry<T>>> sections = new Long2ObjectOpenHashMap();
   @NotNull
   private final HashSet<PhysicalBoundsIndex.Entry<T>> oversized = new HashSet<>();

   public final void update(@NotNull T owner, @NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(owner, "owner");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Set cells = this.cells(bounds);
      PhysicalBoundsIndex.Entry old = this.entries.get(owner);
      if (old != null && Intrinsics.areEqual(old.getCells(), cells)) {
         old.setBounds(bounds);
      } else {
         this.remove((T)owner);
         PhysicalBoundsIndex.Entry entry = new PhysicalBoundsIndex.Entry<>(owner, bounds, cells);
         this.entries.put((T)owner, entry);
         if (cells == null) {
            this.oversized.add(entry);
         } else {
            Iterator var6 = cells.iterator();

            while (var6.hasNext()) {
               long cell = ((Number)var6.next()).longValue();
               Set var10000 = (Set)this.sections.get(cell);
               if (var10000 == null) {
                  HashSet var11 = new HashSet();
                  int $i$a$_also_PhysicalBoundsIndex$update$1 = 0;
                  this.sections.put(cell, var11);
                  var10000 = var11;
               }

               var10000.add(entry);
            }
         }
      }
   }

   public final void remove(@NotNull T owner) {
      Intrinsics.checkNotNullParameter(owner, "owner");
      PhysicalBoundsIndex.Entry var10000 = this.entries.remove(owner);
      if (var10000 != null) {
         PhysicalBoundsIndex.Entry entry = var10000;
         if (entry.getCells() == null) {
            this.oversized.remove(entry);
         } else {
            Iterator var3 = entry.getCells().iterator();

            while (var3.hasNext()) {
               long cell = ((Number)var3.next()).longValue();
               Set var10 = (Set)this.sections.get(cell);
               if (var10 != null) {
                  Set occupants = var10;
                  int $i$a$_let_PhysicalBoundsIndex$remove$1 = 0;
                  occupants.remove(entry);
                  if (occupants.isEmpty()) {
                     this.sections.remove(cell);
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final List<T> query(@NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      if (this.entries.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         int minX = Mth.floor(bounds.minX) >> 4;
         int maxX = Mth.floor(bounds.maxX) >> 4;
         int minY = Mth.floor(bounds.minY) >> 4;
         int maxY = Mth.floor(bounds.maxY) >> 4;
         int minZ = Mth.floor(bounds.minZ) >> 4;
         int maxZ = Mth.floor(bounds.maxZ) >> 4;
         long nx = (long)maxX - minX + 1L;
         long ny = (long)maxY - minY + 1L;
         long nz = (long)maxZ - minZ + 1L;
         ObjectRef out = new ObjectRef();
         ObjectRef seen = new ObjectRef();
         if (nx <= 4096L && ny <= 4096L && nz <= 4096L && nx * ny * nz <= 4096L) {
            Iterator var27 = this.oversized.iterator();
            Intrinsics.checkNotNullExpressionValue(var27, "iterator(...)");
            Iterator var23 = var27;

            while (var23.hasNext()) {
               var27 = (Iterator)var23.next();
               Intrinsics.checkNotNullExpressionValue(var27, "next(...)");
               PhysicalBoundsIndex.Entry entry = (PhysicalBoundsIndex.Entry)var27;
               query$offer(bounds, seen, out, entry);
            }

            int x = minX;
            if (minX <= maxX) {
               while (true) {
                  int y = minY;
                  if (minY <= maxY) {
                     while (true) {
                        int z = minZ;
                        if (minZ <= maxZ) {
                           while (true) {
                              Set var29 = (Set)this.sections.get(SectionPos.asLong(x, y, z));
                              if (var29 != null) {
                                 Set cell = var29;
                                 int $i$a$_let_PhysicalBoundsIndex$query$1 = 0;

                                 for (PhysicalBoundsIndex.Entry entry : (java.util.List<PhysicalBoundsIndex.Entry>)(cell)) {
                                    query$offer(bounds, seen, out, entry);
                                 }
                              }

                              if (z == maxZ) {
                                 break;
                              }

                              z++;
                           }
                        }

                        if (y == maxY) {
                           break;
                        }

                        y++;
                     }
                  }

                  if (x == maxX) {
                     break;
                  }

                  x++;
               }
            }
         } else {
            Collection var10000 = this.entries.values();
            Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");

            for (PhysicalBoundsIndex.Entry entry : CollectionsKt.toList(var10000)) {
               Intrinsics.checkNotNull(entry);
               query$offer(bounds, seen, out, entry);
            }
         }

         return (List<T>)((ArrayList)out.element != null ? (ArrayList)out.element : CollectionsKt.emptyList());
      }
   }

   private final Set<Long> cells(AABB bounds) {
      int minX = Mth.floor(bounds.minX) >> 4;
      int maxX = Mth.floor(bounds.maxX) >> 4;
      int minY = Mth.floor(bounds.minY) >> 4;
      int maxY = Mth.floor(bounds.maxY) >> 4;
      int minZ = Mth.floor(bounds.minZ) >> 4;
      int maxZ = Mth.floor(bounds.maxZ) >> 4;
      long nx = (long)maxX - minX + 1L;
      long ny = (long)maxY - minY + 1L;
      long nz = (long)maxZ - minZ + 1L;
      if (nx <= 4096L && ny <= 4096L && nz <= 4096L) {
         long count = nx * ny * nz;
         if (count > 4096L) {
            return null;
         } else {
            Set var16 = SetsKt.createSetBuilder();
            Set $this$cells_u24lambda_u245 = var16;
            int $i$a$_buildSet_PhysicalBoundsIndex$cells$1 = 0;
            int x = minX;
            if (minX <= maxX) {
               while (true) {
                  int y = minY;
                  if (minY <= maxY) {
                     while (true) {
                        int z = minZ;
                        if (minZ <= maxZ) {
                           while (true) {
                              $this$cells_u24lambda_u245.add(SectionPos.asLong(x, y, z));
                              if (z == maxZ) {
                                 break;
                              }

                              z++;
                           }
                        }

                        if (y == maxY) {
                           break;
                        }

                        y++;
                     }
                  }

                  if (x == maxX) {
                     break;
                  }

                  x++;
               }
            }

            return SetsKt.build(var16);
         }
      } else {
         return null;
      }
   }

   private static final <T> void query$offer(
      AABB $bounds, ObjectRef<HashSet<PhysicalBoundsIndex.Entry<T>>> seen, ObjectRef<ArrayList<T>> out, PhysicalBoundsIndex.Entry<T> entry
   ) {
      ArrayList var10000 = (ArrayList)entry.getOwner().get();
      if (var10000 != null) {
         Object owner = var10000;
         if (entry.getBounds().intersects($bounds)) {
            var10000 = (HashSet)seen.element;
            if ((HashSet)seen.element == null) {
               HashSet var6 = new HashSet();
               int $i$a$_also_PhysicalBoundsIndex$query$offer$unique$1 = 0;
               seen.element = var6;
               var10000 = var6;
            }

            HashSet unique = (HashSet)var10000;
            if (unique.add(entry)) {
               var10000 = (ArrayList)out.element;
               if ((ArrayList)out.element == null) {
                  ArrayList var9 = new ArrayList();
                  int $i$a$_also_PhysicalBoundsIndex$query$offer$1 = 0;
                  out.element = var9;
                  var10000 = var9;
               }

               var10000.add(owner);
            }
         }
      }
   }

      private static final class Entry<T> {
      @NotNull
      private AABB bounds;
      @Nullable
      private final Set<Long> cells;
      @NotNull
      private final WeakReference<T> owner;

      public Entry(@NotNull T owner, @NotNull AABB bounds, @Nullable Set<Long> cells) {
         super();
         Intrinsics.checkNotNullParameter(owner, "owner");
         Intrinsics.checkNotNullParameter(bounds, "bounds");
         this.bounds = bounds;
         this.cells = cells;
         this.owner = new WeakReference<>((T)owner);
      }

      @NotNull
      public final AABB getBounds() {
         return this.bounds;
      }

      public final void setBounds(@NotNull AABB var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.bounds = var1;
      }

      @Nullable
      public final Set<Long> getCells() {
         return this.cells;
      }

      @NotNull
      public final WeakReference<T> getOwner() {
         return this.owner;
      }
   }
}
