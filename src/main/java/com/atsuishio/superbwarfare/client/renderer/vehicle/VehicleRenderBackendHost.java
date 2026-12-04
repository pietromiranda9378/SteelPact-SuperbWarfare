package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

public final class VehicleRenderBackendHost {
   @NotNull
   private static final VehicleRenderBackendHost.Companion Companion = new VehicleRenderBackendHost.Companion(null);
   @NotNull
   private final Context rendererContext;
   @NotNull
   private final HashMap<ResourceLocation, VehicleRenderBackend> instances;
   @NotNull
   private final HashSet<ResourceLocation> unavailable;
   @NotNull
   private final WeakHashMap<VehicleEntity, Map<ResourceLocation, Integer>> renderFailures;
   private int observedGeneration;
   @Deprecated
   public static final int MAX_ENTITY_RENDER_FAILURES = 3;

   public VehicleRenderBackendHost(@NotNull Context rendererContext) {
      Intrinsics.checkNotNullParameter(rendererContext, "rendererContext");
      super();
      this.rendererContext = rendererContext;
      this.instances = new HashMap<>();
      this.unavailable = new HashSet<>();
      this.renderFailures = new WeakHashMap<>();
      this.observedGeneration = -1;
   }

   public final boolean render(@NotNull VehicleRenderBackendContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      this.refreshIfNeeded();
      if (this.unavailable.contains(context.getBackendId())) {
         return false;
      } else {
         int var24;
         label115: {
            Map var10000 = this.renderFailures.get(context.getVehicle());
            if (var10000 != null) {
               Integer var23 = (Integer)var10000.get(context.getBackendId());
               if (var23 != null) {
                  var24 = var23;
                  break label115;
               }
            }

            var24 = 0;
         }

         if (var24 >= 3) {
            return false;
         } else {
            VehicleRenderBackend backend = this.instances.get(context.getBackendId());
            if (backend == null) {
               VehicleRenderBackendProvider provider = VehicleRenderBackends.INSTANCE.provider$superbwarfare(context.getBackendId());
               if (provider == null) {
                  this.unavailable.add(context.getBackendId());
                  Mod.LOGGER
                     .error(
                        "Vehicle render backend {} is not registered for {}; required geometry is unavailable",
                        context.getBackendId(),
                        EntityType.getKey(context.getVehicle().getType())
                     );
                  return false;
               }

               VehicleRenderBackend exception;
               try {
                  exception = provider.create(this.rendererContext);
               } catch (RuntimeException var14) {
                  this.unavailable.add(context.getBackendId());
                  Mod.LOGGER
                     .error(
                        "Vehicle render backend {} failed to initialize for {}",
                        context.getBackendId(),
                        EntityType.getKey(context.getVehicle().getType()),
                        var14
                     );
                  return false;
               }

               backend = exception;
               this.instances.put(context.getBackendId(), exception);
            }

            context.getPoseStack().pushPose();

            boolean var17;
            try {
               var17 = backend.render(context);
               int $i$a$_also_VehicleRenderBackendHost$render$1 = 0;
               if (var17) {
                  Map var27 = this.renderFailures.get(context.getVehicle());
                  if (var27 != null) {
                     Integer var28 = (Integer)var27.remove(context.getBackendId());
                  }
               }

               var17 = var17;
            } catch (RuntimeException var15) {
               Map failures = this.renderFailures;
               Object key$iv = context.getVehicle();
               int $i$f$getOrPut = 0;
               Object value$iv = failures.get(key$iv);
               Object var25;
               if (value$iv == null) {
                  int $i$a$_getOrPut_VehicleRenderBackendHost$render$vehicleFailures$1 = 0;
                  Object answer$iv = new HashMap();
                  failures.put(key$iv, answer$iv);
                  var25 = answer$iv;
               } else {
                  var25 = value$iv;
               }

               Map vehicleFailures = (Map)var25;
               Integer var26 = (Integer)vehicleFailures.get(context.getBackendId());
               int failuresx = (var26 != null ? var26 : 0) + 1;
               value$iv = failuresx;
               vehicleFailures.put(context.getBackendId(), value$iv);
               switch (failuresx) {
                  case 1:
                  case 3:
                     Mod.LOGGER
                        .error(
                           "Vehicle render backend {} failed for {} entity {} ({}/{}); required geometry is unavailable",
                           context.getBackendId(),
                           EntityType.getKey(context.getVehicle().getType()),
                           context.getVehicle(),
                           failuresx,
                           3,
                           var15
                        );
                  case 2:
                  default:
                     var17 = false;
               }
            } finally {
               context.getPoseStack().popPose();
            }

            return var17;
         }
      }
   }

   private final void refreshIfNeeded() {
      int currentGeneration = VehicleRenderBackends.INSTANCE.generation$superbwarfare();
      if (currentGeneration != this.observedGeneration) {
         this.observedGeneration = currentGeneration;
         this.instances.clear();
         this.unavailable.clear();
         this.renderFailures.clear();
      }
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
