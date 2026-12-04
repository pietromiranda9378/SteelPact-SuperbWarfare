package com.atsuishio.superbwarfare.api.projectile.impact;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class DronePayloadImpacts {
   private static final Map<String, DronePayloadImpacts.Handler> HANDLERS = new ConcurrentSkipListMap<>();

   private DronePayloadImpacts() {
   }

   public static void register(ResourceLocation id, DronePayloadImpacts.Handler handler) {
      HANDLERS.put(Objects.requireNonNull(id).toString(), Objects.requireNonNull(handler));
   }

   public static DronePayloadImpacts.Decision resolve(Entity drone, Entity payload, Entity owner, Entity target, Vec3 point, Vec3 velocity) {
      if (!drone.level().isClientSide() && payload != null) {
         for (DronePayloadImpacts.Handler handler : HANDLERS.values()) {
            DronePayloadImpacts.Decision decision = handler.resolve(drone, payload, owner, target, point, velocity);
            if (decision != DronePayloadImpacts.Decision.UNCLAIMED) {
               return decision;
            }
         }

         return DronePayloadImpacts.Decision.UNCLAIMED;
      } else {
         return DronePayloadImpacts.Decision.UNCLAIMED;
      }
   }

   public static enum Decision {
      UNCLAIMED,
      MISS,
      CONSUMED;

      // $VF: synthetic method
      private static DronePayloadImpacts.Decision[] $values() {
         return new DronePayloadImpacts.Decision[]{UNCLAIMED, MISS, CONSUMED};
      }
   }

   @FunctionalInterface
   public interface Handler {
      DronePayloadImpacts.Decision resolve(Entity var1, Entity var2, Entity var3, Entity var4, Vec3 var5, Vec3 var6);
   }
}
