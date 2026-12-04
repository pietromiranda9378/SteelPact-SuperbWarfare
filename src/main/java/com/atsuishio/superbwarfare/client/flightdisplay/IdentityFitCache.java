package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.IdentityHashMap;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class IdentityFitCache<K, V> {
   @NotNull
   private final Function1<K, V> build;
   @NotNull
   private final IdentityHashMap<K, V> entries;

   public IdentityFitCache(@NotNull Function1<? super K, ? extends V> build) {
      super();
      Intrinsics.checkNotNullParameter(build, "build");
      this.build = (Function1<K,V>)(Object)(Function1<K,V>)(Object)(build);
      this.entries = new IdentityHashMap<>();
   }

   @Nullable
   public final V get(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      if (!this.entries.containsKey(key)) {
         this.entries.put((K)key, (V)this.build.invoke(key));
      }

      return this.entries.get(key);
   }

   public final void clear() {
      this.entries.clear();
   }

   public final int getSize$superbwarfare() {
      return this.entries.size();
   }
}
