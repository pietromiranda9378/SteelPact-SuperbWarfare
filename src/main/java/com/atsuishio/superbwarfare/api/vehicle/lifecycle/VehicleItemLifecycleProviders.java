package com.atsuishio.superbwarfare.api.vehicle.lifecycle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleItemLifecycleProviders {
   @NotNull
   public static final VehicleItemLifecycleProviders INSTANCE = new VehicleItemLifecycleProviders();
   @NotNull
   private static final OrderedProviderRegistry<ResourceLocation, VehicleItemLifecycleProvider> providers = new OrderedProviderRegistry<>();

   private VehicleItemLifecycleProviders() {
   }

   @JvmStatic
   public static final void register(@NotNull ResourceLocation id, @NotNull VehicleItemLifecycleProvider provider) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(provider, "provider");
      providers.register(id, provider);
   }

   @JvmStatic
   public static final boolean unregister(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return providers.unregister(id);
   }

   @JvmStatic
   @Nullable
   public static final ItemStack createFromEntity(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");

      for (Entry var2 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)providers.snapshot().entrySet()) {
         ResourceLocation id = (ResourceLocation)var2.getKey();
         VehicleItemLifecycleProvider provider = (VehicleItemLifecycleProvider)var2.getValue();

         try {
            ItemStack var10000 = provider.createFromEntity(vehicle);
            if (var10000 != null) {
               ItemStack stack = var10000;
               return !stack.isEmpty() && stack.getCount() == 1 ? stack : ItemStack.EMPTY;
            }
         } catch (RuntimeException var7) {
            Mod.LOGGER.warn("Vehicle item provider {} failed to recover {}", id, vehicle, var7);
            return ItemStack.EMPTY;
         }
      }

      return null;
   }

   @JvmStatic
   @Nullable
   public static final VehicleEntity createFromType(@NotNull ResourceLocation providerId, @NotNull EntityType<?> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(providerId, "providerId");
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      VehicleItemLifecycleProvider var10000 = providers.get(providerId);
      if (var10000 == null) {
         return null;
      } else {
         VehicleItemLifecycleProvider provider = var10000;

         VehicleEntity var4;
         try {
            var4 = provider.createFromType(type, level);
         } catch (RuntimeException var6) {
            Mod.LOGGER.warn("Vehicle item provider {} failed to create {}", providerId, type, var6);
            var4 = null;
         }

         return var4;
      }
   }

   @JvmStatic
   public static final boolean restorePlacementState(@NotNull ResourceLocation providerId, @NotNull VehicleEntity vehicle, @NotNull CompoundTag state) {
      Intrinsics.checkNotNullParameter(providerId, "providerId");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(state, "state");
      VehicleItemLifecycleProvider var10000 = providers.get(providerId);
      if (var10000 == null) {
         return false;
      } else {
         VehicleItemLifecycleProvider provider = var10000;

         boolean var4;
         try {
            var4 = provider.restorePlacementState(vehicle, state);
         } catch (RuntimeException var6) {
            Mod.LOGGER.warn("Vehicle item provider {} failed to restore {}", providerId, vehicle, var6);
            var4 = false;
         }

         return var4;
      }
   }
}
