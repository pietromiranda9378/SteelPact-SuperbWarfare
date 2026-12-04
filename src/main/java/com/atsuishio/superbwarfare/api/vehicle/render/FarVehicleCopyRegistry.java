package com.atsuishio.superbwarfare.api.vehicle.render;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarVehicleCopyRegistry<K, V> {
   private final int capacity;
   @NotNull
   private final IdentityHashMap<K, V> entries;

   public FarVehicleCopyRegistry(int capacity) {
      this.capacity = capacity;
      this.entries = new IdentityHashMap<>();
      if (this.capacity <= 0) {
         String var2 = "Failed requirement.";
         throw new IllegalArgumentException(var2.toString());
      }
   }

   public final synchronized boolean contains(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      return this.entries.containsKey(key);
   }

   @Nullable
   public final synchronized V get(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      return this.entries.get(key);
   }

   public final synchronized int size() {
      return this.entries.size();
   }

   public final synchronized void register(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      if (!this.entries.containsKey(key) && this.entries.size() >= this.capacity) {
         int $i$a$_check_FarVehicleCopyRegistry$register$1 = 0;
         String var3 = "Far vehicle copy capacity exceeded";
         throw new IllegalStateException(var3.toString());
      } else {
         this.entries.put((K)key, null);
      }
   }

   public final synchronized void update(@NotNull K key, @NotNull V value) {
      Intrinsics.checkNotNullParameter(key, "key");
      Intrinsics.checkNotNullParameter(value, "value");
      if (!this.entries.containsKey(key)) {
         int $i$a$_check_FarVehicleCopyRegistry$update$1 = 0;
         String var4 = "Unregistered far vehicle copy";
         throw new IllegalStateException(var4.toString());
      } else {
         this.entries.put((K)key, (V)value);
      }
   }

   public final synchronized void remove(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      this.entries.remove(key);
   }

   public final synchronized void clear() {
      this.entries.clear();
   }

   @Nullable
   public final synchronized K find(@NotNull Function1<? super K, Boolean> predicate) {
      Intrinsics.checkNotNullParameter(predicate, "predicate");
      Set var10000 = this.entries.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
      Iterable $this$firstOrNull$iv = var10000;
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (var4.hasNext()) {
            Object element$iv = var4.next();
            if (!(Boolean)((kotlin.jvm.functions.Function1)predicate).invoke(element$iv)) {
               continue;
            }

            var10000 = (Set)element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      return (K)var10000;
   }
}
