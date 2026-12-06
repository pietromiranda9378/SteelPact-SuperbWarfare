package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.Mod;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public final class ModProperties {
   @NotNull
   public static final ModProperties INSTANCE = new ModProperties();

   private ModProperties() {
   }

   @SubscribeEvent
   public static void __sub_propertyOverrideRegistry_1(@NotNull FMLClientSetupEvent event) {
      INSTANCE.propertyOverrideRegistry(event);
   }

   public final void propertyOverrideRegistry(@NotNull FMLClientSetupEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.enqueueWork(ModProperties::propertyOverrideRegistry$lambda$1);
      event.enqueueWork(ModProperties::propertyOverrideRegistry$lambda$3);
   }

   private static final float propertyOverrideRegistry$lambda$1$lambda$0(ItemStack itemStack, ClientLevel var1, LivingEntity var2, int var3) {
      if (itemStack.getTag() != null) {
         CompoundTag var10000 = itemStack.getTag();
         Intrinsics.checkNotNull(var10000);
         if (var10000.getBoolean("Linked")) {
            return 1.0F;
         }
      }

      return 0.0F;
   }

   private static final void propertyOverrideRegistry$lambda$1() {
      ItemProperties.register((Item)ModItems.MONITOR.get(), Mod.Companion.loc("monitor_linked"), ModProperties::propertyOverrideRegistry$lambda$1$lambda$0);
   }

   private static final float propertyOverrideRegistry$lambda$3$lambda$2(ItemStack itemStack, ClientLevel var1, LivingEntity var2, int var3) {
      if (itemStack.getTag() != null) {
         CompoundTag var10000 = itemStack.getTag();
         Intrinsics.checkNotNull(var10000);
         if (var10000.getBoolean("Infinite")) {
            return 1.0F;
         }
      }

      return 0.0F;
   }

   private static final void propertyOverrideRegistry$lambda$3() {
      ItemProperties.register(
         (Item)ModItems.ARMOR_PLATE.get(), Mod.Companion.loc("armor_plate_infinite"), ModProperties::propertyOverrideRegistry$lambda$3$lambda$2
      );
   }
}
