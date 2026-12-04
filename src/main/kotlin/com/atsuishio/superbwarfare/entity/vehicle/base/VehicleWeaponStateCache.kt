package com.atsuishio.superbwarfare.entity.vehicle.base

internal class VehicleWeaponStateCache<T> {
   private final var snapshotOwner: Map<String, Any>?
   private final var configurationOwner: Any?
   private final var live: Map<String, Any> = MapsKt.emptyMap()

   public fun resolve(snapshot: Map<String, Any>, configuration: Any, materialize: (Map<String, Any>) -> Map<String, Any>): Map<String, Any> {
      if (this.snapshotOwner === snapshot && this.configurationOwner === configuration) {
         return (java.util.Map<java.lang.String, T>)this.live
      } else {
         val next: java.util.Map = materialize.invoke(this.live) as java.util.Map
         this.snapshotOwner = snapshot
         this.configurationOwner = configuration
         this.live = next
         return next
      }
   }

   public fun published(snapshot: Map<String, Any>) {
      this.snapshotOwner = snapshot
   }

   public fun invalidateConfiguration() {
      this.configurationOwner = null
   }

   public fun clear() {
      this.snapshotOwner = null
      this.configurationOwner = null
      this.live = MapsKt.emptyMap()
   }
}
