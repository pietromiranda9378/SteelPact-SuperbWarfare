package com.atsuishio.superbwarfare.client.vehicle;

import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class VehicleTerminalKeys {
   @NotNull
   public static final VehicleTerminalKeys INSTANCE = new VehicleTerminalKeys();
   @NotNull
   private static final IKeyConflictContext context = new IKeyConflictContext() {
      public boolean isActive() {
         return VehicleTerminalInput.INSTANCE.controlsActive();
      }

      public boolean conflicts(IKeyConflictContext other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return other == this;
      }
   };
   @JvmField
   @NotNull
   public static final VehicleKeyMapping OPEN = VehicleControlBindings.register(
      new VehicleKeyMapping("key.superbwarfare.vehicle_terminal", KeyModifier.NONE, Type.KEYSYM, 72, "key.categories.berts_vehicle_pack", context)
   );

   private VehicleTerminalKeys() {
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterKeyMappingsEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterKeyMappingsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.register(OPEN);
   }
}
