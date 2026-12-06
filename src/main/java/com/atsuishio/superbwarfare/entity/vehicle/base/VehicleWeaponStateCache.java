package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.Map;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponStateCache<T> {
   @Nullable
   private Map<String, ? extends T> snapshotOwner;
   @Nullable
   private Object configurationOwner;
   @NotNull
   private Map<String, ? extends T> live = MapsKt.emptyMap();

   @NotNull
   public final Map<String, T> resolve(
      @NotNull Map<String, ? extends T> snapshot,
      @NotNull Object configuration,
      @NotNull Function1<? super Map<String, ? extends T>, ? extends Map<String, ? extends T>> materialize
   ) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(configuration, "configuration");
      Intrinsics.checkNotNullParameter(materialize, "materialize");
      if (this.snapshotOwner == snapshot && this.configurationOwner == configuration) {
         return (Map<String, T>)this.live;
      } else {
         Map next = (Map)materialize.invoke(this.live);
         this.snapshotOwner = snapshot;
         this.configurationOwner = configuration;
         this.live = next;
         return next;
      }
   }

   public final void published(@NotNull Map<String, ? extends T> snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      this.snapshotOwner = snapshot;
   }

   public final void invalidateConfiguration() {
      this.configurationOwner = null;
   }

   public final void clear() {
      this.snapshotOwner = null;
      this.configurationOwner = null;
      this.live = MapsKt.emptyMap();
   }
}
