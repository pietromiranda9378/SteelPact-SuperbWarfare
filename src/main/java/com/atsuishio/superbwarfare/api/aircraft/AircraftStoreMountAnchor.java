package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class AircraftStoreMountAnchor {
   @NotNull
   public static final AircraftStoreMountAnchor INSTANCE = new AircraftStoreMountAnchor();
   @NotNull
   public static final String KEY = "MountAnchor";
   public static final double MAX_LENGTH_BLOCKS = 8.0;

   private AircraftStoreMountAnchor() {
   }

   public final void validate(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("MountAnchor");
      if (var10000 != null) {
         JsonElement raw = var10000;
         Vec3 var10 = AircraftArmamentRegistry.INSTANCE.vector(raw);
         if (var10 == null) {
            int $i$a$_requireNotNull_AircraftStoreMountAnchor$validate$anchor$1 = 0;
            String var9 = "MountAnchor must be a finite [x, y, z]";
            throw new IllegalArgumentException(var9.toString());
         } else {
            Vec3 anchor = var10;
            if (!store.has("Model")) {
               int $i$a$_require_AircraftStoreMountAnchor$validate$1 = 0;
               String var7 = "MountAnchor describes an authored model";
               throw new IllegalArgumentException(var7.toString());
            } else if (!(anchor.length() <= 8.0)) {
               int $i$a$_require_AircraftStoreMountAnchor$validate$2 = 0;
               String var5 = "MountAnchor is outside the store model";
               throw new IllegalArgumentException(var5.toString());
            }
         }
      }
   }

   @NotNull
   public final Vec3 read(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("MountAnchor");
      if (var10000 != null) {
         JsonElement it = var10000;
         int $i$a$_let_AircraftStoreMountAnchor$read$1 = 0;
         Vec3 var4 = AircraftArmamentRegistry.INSTANCE.vector(it);
         if (var4 != null) {
            return var4;
         }
      }

      Vec3 var5 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      return var5;
   }
}
