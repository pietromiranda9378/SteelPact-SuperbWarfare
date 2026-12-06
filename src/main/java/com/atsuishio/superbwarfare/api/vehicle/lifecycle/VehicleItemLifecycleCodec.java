package com.atsuishio.superbwarfare.api.vehicle.lifecycle;

import org.jetbrains.annotations.NotNull;

public final class VehicleItemLifecycleCodec {
   @NotNull
   public static final VehicleItemLifecycleCodec INSTANCE = new VehicleItemLifecycleCodec();
   @NotNull
   public static final String SCHEMA_TAG = "Schema";
   @NotNull
   public static final String ENTITY_TYPE_TAG = "EntityType";
   public static final int SCHEMA_VERSION = 1;

   private VehicleItemLifecycleCodec() {
   }
}
