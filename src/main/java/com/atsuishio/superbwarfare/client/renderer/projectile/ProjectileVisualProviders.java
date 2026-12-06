package com.atsuishio.superbwarfare.client.renderer.projectile;

import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileVisualProviders {
   @NotNull
   public static final ProjectileVisualProviders INSTANCE = new ProjectileVisualProviders();
   @NotNull
   private static final ConcurrentHashMap<ResourceLocation, ProjectileVisualProviderFactory> factories = new ConcurrentHashMap<>();

   private ProjectileVisualProviders() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull ProjectileVisualProviderFactory factory) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(factory, "factory");
      factories.put(id, factory);
   }

   @JvmStatic
   public static final void unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      factories.remove(id);
   }

   @Nullable
   public final ProjectileVisualProviderFactory factory$superbwarfare(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return factories.get(id);
   }
}
