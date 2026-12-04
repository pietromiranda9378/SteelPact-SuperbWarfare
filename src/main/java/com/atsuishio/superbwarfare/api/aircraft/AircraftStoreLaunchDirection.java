package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStoreLaunchDirection {
   @NotNull
   public static final AircraftStoreLaunchDirection INSTANCE = new AircraftStoreLaunchDirection();
   @NotNull
   public static final String KEY = "LaunchDirection";

   private AircraftStoreLaunchDirection() {
   }

   @Nullable
   public final Vec3 read(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("LaunchDirection");
      if (var10000 == null) {
         return new Vec3(0.0, 0.0, 1.0);
      } else {
         JsonElement raw = var10000;
         Vec3 var6 = AircraftArmamentRegistry.INSTANCE.vector(raw);
         if (var6 == null) {
            return null;
         } else {
            Vec3 direction = var6;
            double var4 = direction.lengthSqr();
            return (0.99 <= var4 ? !(var4 <= 1.01) : true) ? null : direction.normalize();
         }
      }
   }

   public final void validateStore(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      if (store.has("LaunchDirection")) {
         String[] var2 = new String[]{"COMMAND_GUIDED", "LASER_GUIDED"};
         Iterable var10000 = SetsKt.setOf(var2);
         JsonElement var10001 = store.get("Category");
         if (!CollectionsKt.contains(var10000, var10001 != null ? var10001.getAsString() : null)) {
            int $i$a$-require-AircraftStoreLaunchDirection$validateStore$1 = 0;
            String var6 = "LaunchDirection belongs to a store released through its authored rail/tube launcher";
            throw new IllegalArgumentException(var6.toString());
         } else if (this.read(store) == null) {
            int $i$a$-require-AircraftStoreLaunchDirection$validateStore$2 = 0;
            String var4 = "LaunchDirection must be a finite near-unit hull-local axis";
            throw new IllegalArgumentException(var4.toString());
         }
      }
   }
}
