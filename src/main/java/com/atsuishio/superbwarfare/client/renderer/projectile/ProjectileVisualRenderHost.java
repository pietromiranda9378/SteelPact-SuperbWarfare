package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScales;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class ProjectileVisualRenderHost {
   @NotNull
   private final Context context;
   @NotNull
   private final HashMap<ResourceLocation, ProjectileVisualProvider> providers;

   public ProjectileVisualRenderHost(@NotNull Context context) {
      Intrinsics.checkNotNullParameter(context, "context");
      super();
      this.context = context;
      this.providers = new HashMap<>();
   }

   public final boolean render(
      @NotNull Entity entity, float yaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      ResolvedProjectileProfile var10000 = ProjectileModelScales.presentationProfile(entity);
      if (var10000 != null) {
         ResourceLocation var15 = var10000.getVisualProfileId();
         if (var15 != null) {
            ResourceLocation visualId = var15;
            ProjectileVisualProviderFactory var16 = ProjectileVisualProviders.INSTANCE.factory$superbwarfare(visualId);
            if (var16 == null) {
               return false;
            }

            ProjectileVisualProviderFactory factory = var16;
            Map $this$getOrPut$iv = this.providers;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(visualId);
            Object var17;
            if (value$iv == null) {
               int $i$a$_getOrPut_ProjectileVisualRenderHost$render$provider$1 = 0;
               Object answer$iv = factory.create(this.context);
               $this$getOrPut$iv.put(visualId, answer$iv);
               var17 = answer$iv;
            } else {
               var17 = value$iv;
            }

            ProjectileVisualProvider provider = (ProjectileVisualProvider)var17;
            return provider.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
         }
      }

      return false;
   }
}
