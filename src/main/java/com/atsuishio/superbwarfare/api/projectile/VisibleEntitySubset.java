package com.atsuishio.superbwarfare.api.projectile;

import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.Predicate;

public final class VisibleEntitySubset<T> {
   private final Int2ObjectMap<T> source;
   private final Predicate<T> include;
   private final Int2ObjectLinkedOpenHashMap<T> members = new Int2ObjectLinkedOpenHashMap();
   private final Iterable<T> view = Iterables.unmodifiableIterable(this.members.values());

   public VisibleEntitySubset(Int2ObjectMap<T> source, Predicate<T> include) {
      this.source = source;
      this.include = include;
      this.rebuild();
   }

   private void rebuild() {
      this.members.clear();
      ObjectIterator var1 = this.source.int2ObjectEntrySet().iterator();

      while (var1.hasNext()) {
         Entry<T> entry = (Entry<T>)var1.next();
         if (this.include.test((T)entry.getValue())) {
            this.members.put(entry.getIntKey(), entry.getValue());
         }
      }
   }

   public void put(int id, T previous, T entity) {
      if (previous != null) {
         this.rebuild();
      } else if (this.include.test(entity)) {
         this.members.put(id, entity);
      }
   }

   public void remove(int id) {
      this.members.remove(id);
   }

   public Iterable<T> values() {
      return this.view;
   }
}
