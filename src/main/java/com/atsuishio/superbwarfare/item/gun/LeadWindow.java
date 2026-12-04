package com.atsuishio.superbwarfare.item.gun;

import java.util.HashMap;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LeadWindow<K> {
   private long tick = Long.MIN_VALUE;
   @NotNull
   private HashMap<K, LeadWindow.Group> current = new HashMap<>();
   @NotNull
   private HashMap<K, LeadWindow.Group> previous = new HashMap<>();

   public final boolean getEmpty() {
      return this.current.isEmpty() && this.previous.isEmpty();
   }

   public final void advance(long now) {
      if (now != this.tick) {
         this.previous.clear();
         if (this.tick != Long.MIN_VALUE && now - this.tick == 1L) {
            HashMap reuse = this.previous;
            this.previous = this.current;
            this.current = reuse;
         } else {
            this.current.clear();
         }

         this.tick = now;
      }
   }

   @Nullable
   public final LeadWindow.Group lead(K key, int limit) {
      LeadWindow.Group var10000 = this.current.get(key);
      if (var10000 == null) {
         var10000 = this.previous.get(key);
      }

      if (var10000 != null) {
         LeadWindow.Group var3 = var10000;
         int $i$a$-takeIf-LeadWindow$lead$1 = 0;
         var10000 = var3.getLimit() == limit ? var3 : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public final void remember(K key, @Nullable LeadWindow.Group group) {
      this.previous.remove(key);
      if (group == null) {
         this.current.remove(key);
      } else {
         this.current.put((K)key, group);
      }
   }

   public final void appended(K key, @NotNull LeadWindow.Group group) {
      Intrinsics.checkNotNullParameter(group, "group");
      this.remember((K)key, group.accept() ? group : null);
   }

      public static final class Group {
      @NotNull
      private final UUID id;
      private final int limit;
      private int paid;

      public Group(@NotNull UUID id, int limit) {
         Intrinsics.checkNotNullParameter(id, "id");
         super();
         this.id = id;
         this.limit = limit;
         this.paid = 1;
      }

      @NotNull
      public final UUID getId() {
         return this.id;
      }

      public final int getLimit() {
         return this.limit;
      }

      public final boolean accept() {
         int var1 = this.paid++;
         return this.paid < this.limit;
      }
   }
}
