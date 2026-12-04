package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class TurretWreckVisualHost {
   @NotNull
   private final HashMap<ResourceLocation, TurretWreckVisualProvider> instances = new HashMap<>();
   @NotNull
   private final HashSet<ResourceLocation> failed = new HashSet<>();
   private int observedGeneration = -1;

   public final boolean render(@NotNull TurretWreckVisualContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      this.refreshIfNeeded();
      Iterator var2 = TurretWreckVisualProviders.INSTANCE.snapshot$superbwarfare().iterator();

      while (true) {
         ResourceLocation providerId;
         TurretWreckVisualProvider var10000;
         while (true) {
            if (!var2.hasNext()) {
               return false;
            }

            Entry var3 = (Entry)var2.next();
            providerId = (ResourceLocation)var3.getKey();
            TurretWreckVisualProviderFactory factory = (TurretWreckVisualProviderFactory)var3.getValue();
            if (!this.failed.contains(providerId)) {
               var10000 = this.instances.get(providerId);
               if (var10000 != null) {
                  break;
               }

               TurretWreckVisualProvider var17;
               try {
                  var17 = factory.create();
                  int $i$a$_also_TurretWreckVisualHost$render$provider$1 = 0;
                  this.instances.put(providerId, var17);
                  var17 = var17;
               } catch (RuntimeException var16) {
                  this.failed.add(providerId);
                  Mod.LOGGER.warn("Turret-wreck visual provider {} failed to initialize", providerId, var16);
                  continue;
               }

               var10000 = var17;
               break;
            }
         }

         TurretWreckVisualProvider provider = var10000;
         context.getPoseStack().pushPose();

         boolean var18;
         try {
            var18 = provider.render(context);
         } catch (RuntimeException var14) {
            this.failed.add(providerId);
            Mod.LOGGER.warn("Turret-wreck visual provider {} failed for {}", providerId, context.getWreckEntity(), var14);
            var18 = false;
         } finally {
            context.getPoseStack().popPose();
         }

         if (var18) {
            return true;
         }
      }
   }

   private final void refreshIfNeeded() {
      int currentGeneration = TurretWreckVisualProviders.INSTANCE.generation$superbwarfare();
      if (currentGeneration != this.observedGeneration) {
         this.observedGeneration = currentGeneration;
         this.instances.clear();
         this.failed.clear();
      }
   }
}
