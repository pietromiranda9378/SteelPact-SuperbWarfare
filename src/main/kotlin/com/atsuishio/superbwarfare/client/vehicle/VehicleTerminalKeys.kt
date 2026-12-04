package com.atsuishio.superbwarfare.client.vehicle

import com.atsuishio.superbwarfare.client.input.VehicleControlBindings
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterKeyMappingsEvent
import net.minecraftforge.client.settings.IKeyConflictContext
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object VehicleTerminalKeys {
   private final val context: <unrepresentable> = IKeyConflictContext() {
      public boolean isActive() {
         return VehicleTerminalInput.INSTANCE.controlsActive()
      }

      public boolean conflicts(IKeyConflictContext other) {
         return other === this
      }
   }

   public final val OPEN: VehicleKeyMapping =
      VehicleControlBindings.register(
         VehicleKeyMapping("key.superbwarfare.vehicle_terminal", KeyModifier.NONE, Type.KEYSYM, 72, "key.categories.berts_vehicle_pack", context)
      )

   @SubscribeEvent
   public fun register(event: RegisterKeyMappingsEvent) {
      event.register(OPEN)
   }
}
