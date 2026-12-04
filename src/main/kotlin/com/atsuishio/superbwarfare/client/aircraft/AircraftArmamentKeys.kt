package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.client.input.VehicleControlBindings
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.event.RegisterKeyMappingsEvent
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.settings.IKeyConflictContext
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object AircraftArmamentKeys {
   private final val context: <unrepresentable> = IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.controlsActive()
      }

      public boolean conflicts(IKeyConflictContext other) {
         return other === this
      }
   }

   private final val legacyStoreContext: <unrepresentable> = IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.legacyStoreControlsActive()
      }

      public boolean conflicts(IKeyConflictContext other) {
         return other === this
      }
   }

   private final val rearmContext: <unrepresentable> = IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.rearmControlsActive()
      }

      public boolean conflicts(IKeyConflictContext other) {
         return other === this
      }
   }

   public final val OPEN: VehicleKeyMapping = key$default(INSTANCE, "loadout", 73, null, 4, null)
   public final val REARM: VehicleKeyMapping = INSTANCE.key("rearm", 70, rearmContext)
   public final val POD: VehicleKeyMapping = key$default(INSTANCE, "pod", 80, null, 4, null)
   public final val STABILIZE: VehicleKeyMapping = key$default(INSTANCE, "pod_stabilize", 79, null, 4, null)
   public final val DESIGNATE: VehicleKeyMapping =
      VehicleControlBindings.register(
         VehicleKeyMapping("key.superbwarfare.aircraft_designate", KeyModifier.NONE, Type.MOUSE, 2, "key.categories.berts_vehicle_pack.plane", context)
      )
      public final val CLEAR: VehicleKeyMapping = key$default(INSTANCE, "clear_designation", 85, null, 4, null)
   public final val CLEAR_EXTRA: VehicleKeyMapping = key$default(INSTANCE, "clear_extra_designations", 74, null, 4, null)
   public final val FIRE: VehicleKeyMapping = INSTANCE.key("fire_store", 76, legacyStoreContext)
   public final val CYCLE: VehicleKeyMapping = INSTANCE.key("cycle_store", 93, legacyStoreContext)
   public final val COMMAND_LEFT: VehicleKeyMapping = key$default(INSTANCE, "command_left", 263, null, 4, null)
   public final val COMMAND_RIGHT: VehicleKeyMapping = key$default(INSTANCE, "command_right", 262, null, 4, null)
   public final val COMMAND_UP: VehicleKeyMapping = key$default(INSTANCE, "command_up", 265, null, 4, null)
   public final val COMMAND_DOWN: VehicleKeyMapping = key$default(INSTANCE, "command_down", 264, null, 4, null)
   public final val POD_PITCH_DOWN: VehicleKeyMapping = ModKeyMappings.FIXED_WING_PITCH_DOWN
   public final val POD_PITCH_UP: VehicleKeyMapping = ModKeyMappings.FIXED_WING_PITCH_UP
   public final val POD_ROLL_LEFT: VehicleKeyMapping = ModKeyMappings.FIXED_WING_ROLL_LEFT
   public final val POD_ROLL_RIGHT: VehicleKeyMapping = ModKeyMappings.FIXED_WING_ROLL_RIGHT
   public final val flightMappings: Array<VehicleKeyMapping>
   private final val all: Array<VehicleKeyMapping>

   private fun key(name: String, code: Int, keyContext: IKeyConflictContext = context as IKeyConflictContext): VehicleKeyMapping {
      return VehicleControlBindings.register(
         VehicleKeyMapping("key.superbwarfare.aircraft_$name", KeyModifier.NONE, Type.KEYSYM, code, "key.categories.berts_vehicle_pack.plane", keyContext)
      )
   }

   @SubscribeEvent
   public fun register(event: RegisterKeyMappingsEvent) {
      val `$this$forEach$iv`: Any
      for (Object element$iv : $this$forEach$iv) {
         event.register(`element$iv` as KeyMapping)
      }
   }

   @SubscribeEvent
   public fun reload(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((AircraftArmamentKeys::reload$lambda$1) as PreparableReloadListener)
   }

   @SubscribeEvent
   public fun overlays(event: RegisterGuiOverlaysEvent) {
      event.registerAboveAll("aircraft_armament", AircraftArmamentKeys::overlays$lambda$2)
   }

   @JvmStatic
   fun `reload$lambda$1$lambda$0`() {
      AircraftStoreItemRenderer.clear()
      AircraftSeekerHud.INSTANCE.reset()
   }

   @JvmStatic
   fun `reload$lambda$1`(it: ResourceManager) {
      Minecraft.getInstance().execute(AircraftArmamentKeys::reload$lambda$1$lambda$0)
   }

   @JvmStatic
   fun `overlays$lambda$2`(var0: ForgeGui, graphics: GuiGraphics, partial: Float, width: Int, height: Int) {
      val var10000: AircraftArmamentClient = AircraftArmamentClient.INSTANCE
      var10000.renderHud(graphics, partial, width, height)
   }
}
