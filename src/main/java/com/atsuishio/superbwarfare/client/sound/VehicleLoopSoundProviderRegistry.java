package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundMode;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleLoopSoundProviderRegistry {
   @NotNull
   public static final VehicleLoopSoundProviderRegistry INSTANCE = new VehicleLoopSoundProviderRegistry();
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleLoopSoundProvider> providers = new OrderedProviderRegistry<>();
   @NotNull
   private static volatile List<VehicleLoopSoundProviderRegistry.PrefixEntry> prefixProviders = CollectionsKt.emptyList();
   @NotNull
   private static final LinkedHashMap<ResourceLocation, VehicleLoopSoundMaintenance> maintenance = new LinkedHashMap<>();

   private VehicleLoopSoundProviderRegistry() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation profileId, @NotNull VehicleLoopSoundProvider provider) {
      Intrinsics.checkNotNullParameter(profileId, "profileId");
      Intrinsics.checkNotNullParameter(provider, "provider");
      providers.register(profileId, provider);
   }

   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation profileId) {
      Intrinsics.checkNotNullParameter(profileId, "profileId");
      return providers.unregister(profileId);
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void registerPathPrefix(@NotNull String namespace, @NotNull String pathPrefix, @NotNull VehicleLoopSoundProvider provider) {
      Intrinsics.checkNotNullParameter(namespace, "namespace");
      Intrinsics.checkNotNullParameter(pathPrefix, "pathPrefix");
      Intrinsics.checkNotNullParameter(provider, "provider");
      if (StringsKt.isBlank(namespace) || pathPrefix.length() <= 0) {
         String var16 = "Failed requirement.";
         throw new IllegalArgumentException(var16.toString());
      } else {
         VehicleLoopSoundProviderRegistry var3 = INSTANCE;
         synchronized (var3) {
            int $i$a$_synchronized_VehicleLoopSoundProviderRegistry$registerPathPrefix$1 = 0;
            VehicleLoopSoundProviderRegistry.PrefixKey key = new VehicleLoopSoundProviderRegistry.PrefixKey(namespace, pathPrefix);
            Iterable $this$filterNot$iv = prefixProviders;
            int $i$f$filterNot = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterNotTo = 0;

            for (Object element$iv$iv : $this$filterNot$iv) {
               VehicleLoopSoundProviderRegistry.PrefixEntry it = (VehicleLoopSoundProviderRegistry.PrefixEntry)element$iv$iv;
               int $i$a$_filterNot_VehicleLoopSoundProviderRegistry$registerPathPrefix$1$1 = 0;
               if (!Intrinsics.areEqual(it.getKey(), key)) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            prefixProviders = CollectionsKt.plus((Collection & List)destination$iv$iv, new VehicleLoopSoundProviderRegistry.PrefixEntry(key, provider));
            Unit var17 = Unit.INSTANCE;
         }
      }
   }

   @JvmStatic
   public static final void registerMaintenance(@NotNull ResourceLocation profileId, @NotNull VehicleLoopSoundMaintenance hook) {
      Intrinsics.checkNotNullParameter(profileId, "profileId");
      Intrinsics.checkNotNullParameter(hook, "hook");
      maintenance.put(profileId, hook);
   }

   @JvmStatic
   public static final void tick(@NotNull Minecraft minecraft) {
      Intrinsics.checkNotNullParameter(minecraft, "minecraft");

      for (Object var10000 : maintenance.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         VehicleLoopSoundMaintenance hook = (VehicleLoopSoundMaintenance)var10000;
         hook.tick(minecraft);
      }
   }

   @JvmStatic
   public static final boolean tickLoop(@NotNull VehicleEntity vehicle, @NotNull VehicleLoopSoundChannel channel) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");

      VehicleLoopSoundMode mode = switch (channel) {
         case ENGINE -> vehicle.computed().getEngineSoundMode();
         case TRACK -> vehicle.computed().getTrackSoundMode();
         default -> throw new NoWhenBranchMatchedException();
      };
      if (mode != VehicleLoopSoundMode.CUSTOM) {
         return false;
      } else {
         ResourceLocation var7 = vehicle.computed().getCustomSoundProfileId();
         if (var7 == null) {
            return false;
         } else {
            ResourceLocation profileId = var7;
            VehicleLoopSoundProvider var8 = providers.get(profileId);
            if (var8 == null) {
               Sequence $this$sortedByDescending$iv = SequencesKt.filter(
                  CollectionsKt.asSequence(prefixProviders), _a0 -> VehicleLoopSoundProviderRegistry.tickLoop$lambda$2(profileId, _a0)
               );
               int $i$f$sortedByDescending = 0;
               var8 = (VehicleLoopSoundProvider)SequencesKt.firstOrNull(
                  SequencesKt.map(
                     SequencesKt.sortedWith((Sequence<VehicleLoopSoundProviderRegistry.PrefixEntry>)$this$sortedByDescending$iv, java.util.Comparator.comparingInt((VehicleLoopSoundProviderRegistry.PrefixEntry it) -> -it.getKey().getPathPrefix().length())),
                     VehicleLoopSoundProviderRegistry::tickLoop$lambda$4
                  )
               );
               if (var8 == null) {
                  return false;
               }
            }

            VehicleLoopSoundProvider provider = var8;
            provider.tickLoop(vehicle, channel, profileId);
            return true;
         }
      }
   }

   private static final boolean tickLoop$lambda$2(ResourceLocation $profileId, VehicleLoopSoundProviderRegistry.PrefixEntry it) {
      Intrinsics.checkNotNullParameter($profileId, "$profileId");
      Intrinsics.checkNotNullParameter(it, "it");
      if (Intrinsics.areEqual(it.getKey().getNamespace(), $profileId.getNamespace())) {
         String var10000 = $profileId.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (StringsKt.startsWith(var10000, it.getKey().getPathPrefix(), false)) {
            return true;
         }
      }

      return false;
   }

   private static final VehicleLoopSoundProvider tickLoop$lambda$4(VehicleLoopSoundProviderRegistry.PrefixEntry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getProvider();
   }

      private static final class PrefixEntry {
      @NotNull
      private final VehicleLoopSoundProviderRegistry.PrefixKey key;
      @NotNull
      private final VehicleLoopSoundProvider provider;

      public PrefixEntry(@NotNull VehicleLoopSoundProviderRegistry.PrefixKey key, @NotNull VehicleLoopSoundProvider provider) {
         super();
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(provider, "provider");
         this.key = key;
         this.provider = provider;
      }

      @NotNull
      public final VehicleLoopSoundProviderRegistry.PrefixKey getKey() {
         return this.key;
      }

      @NotNull
      public final VehicleLoopSoundProvider getProvider() {
         return this.provider;
      }

      @NotNull
      public final VehicleLoopSoundProviderRegistry.PrefixKey component1() {
         return this.key;
      }

      @NotNull
      public final VehicleLoopSoundProvider component2() {
         return this.provider;
      }

      @NotNull
      public final VehicleLoopSoundProviderRegistry.PrefixEntry copy(
         @NotNull VehicleLoopSoundProviderRegistry.PrefixKey key, @NotNull VehicleLoopSoundProvider provider
      ) {
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(provider, "provider");
         return new VehicleLoopSoundProviderRegistry.PrefixEntry(key, provider);
      }

      // $VF: synthetic method
      public static VehicleLoopSoundProviderRegistry.PrefixEntry copy$default(
         VehicleLoopSoundProviderRegistry.PrefixEntry var0,
         VehicleLoopSoundProviderRegistry.PrefixKey var1,
         VehicleLoopSoundProvider var2,
         int var3,
         Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.key;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.provider;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "PrefixEntry(key=" + this.key + ", provider=" + this.provider + ")";
      }

      @Override
      public int hashCode() {
         int result = this.key.hashCode();
         return result * 31 + this.provider.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleLoopSoundProviderRegistry.PrefixEntry var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.key, var2.key) ? false : Intrinsics.areEqual(this.provider, var2.provider);
         }
      }
   }

      private static final class PrefixKey {
      @NotNull
      private final String namespace;
      @NotNull
      private final String pathPrefix;

      public PrefixKey(@NotNull String namespace, @NotNull String pathPrefix) {
         super();
         Intrinsics.checkNotNullParameter(namespace, "namespace");
         Intrinsics.checkNotNullParameter(pathPrefix, "pathPrefix");
         this.namespace = namespace;
         this.pathPrefix = pathPrefix;
      }

      @NotNull
      public final String getNamespace() {
         return this.namespace;
      }

      @NotNull
      public final String getPathPrefix() {
         return this.pathPrefix;
      }

      @NotNull
      public final String component1() {
         return this.namespace;
      }

      @NotNull
      public final String component2() {
         return this.pathPrefix;
      }

      @NotNull
      public final VehicleLoopSoundProviderRegistry.PrefixKey copy(@NotNull String namespace, @NotNull String pathPrefix) {
         Intrinsics.checkNotNullParameter(namespace, "namespace");
         Intrinsics.checkNotNullParameter(pathPrefix, "pathPrefix");
         return new VehicleLoopSoundProviderRegistry.PrefixKey(namespace, pathPrefix);
      }

      // $VF: synthetic method
      public static VehicleLoopSoundProviderRegistry.PrefixKey copy$default(
         VehicleLoopSoundProviderRegistry.PrefixKey var0, String var1, String var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.namespace;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.pathPrefix;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "PrefixKey(namespace=" + this.namespace + ", pathPrefix=" + this.pathPrefix + ")";
      }

      @Override
      public int hashCode() {
         int result = this.namespace.hashCode();
         return result * 31 + this.pathPrefix.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleLoopSoundProviderRegistry.PrefixKey var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.namespace, var2.namespace) ? false : Intrinsics.areEqual(this.pathPrefix, var2.pathPrefix);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleLoopSoundChannel.values().length];

         try {
            var0[VehicleLoopSoundChannel.ENGINE.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleLoopSoundChannel.TRACK.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
