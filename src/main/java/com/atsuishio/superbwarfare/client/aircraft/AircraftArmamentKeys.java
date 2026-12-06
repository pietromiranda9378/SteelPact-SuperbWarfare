package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class AircraftArmamentKeys {
   @NotNull
   public static final AircraftArmamentKeys INSTANCE = new AircraftArmamentKeys();
   @NotNull
   private static final IKeyConflictContext context = new IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.controlsActive();
      }

      public boolean conflicts(IKeyConflictContext other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return other == this;
      }
   };
   @NotNull
   private static final IKeyConflictContext legacyStoreContext = new IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.legacyStoreControlsActive();
      }

      public boolean conflicts(IKeyConflictContext other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return other == this;
      }
   };
   @NotNull
   private static final IKeyConflictContext rearmContext = new IKeyConflictContext() {
      public boolean isActive() {
         return AircraftArmamentClient.INSTANCE.rearmControlsActive();
      }

      public boolean conflicts(IKeyConflictContext other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return other == this;
      }
   };
   @JvmField
   @NotNull
   public static final VehicleKeyMapping OPEN = key$default(INSTANCE, "loadout", 73, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping REARM = INSTANCE.key("rearm", 70, rearmContext);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping POD = key$default(INSTANCE, "pod", 80, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping STABILIZE = key$default(INSTANCE, "pod_stabilize", 79, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DESIGNATE = VehicleControlBindings.register(
      new VehicleKeyMapping("key.superbwarfare.aircraft_designate", KeyModifier.NONE, Type.MOUSE, 2, "key.categories.berts_vehicle_pack.plane", context)
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping CLEAR = key$default(INSTANCE, "clear_designation", 85, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping CLEAR_EXTRA = key$default(INSTANCE, "clear_extra_designations", 74, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIRE = INSTANCE.key("fire_store", 76, legacyStoreContext);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping CYCLE = INSTANCE.key("cycle_store", 93, legacyStoreContext);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping COMMAND_LEFT = key$default(INSTANCE, "command_left", 263, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping COMMAND_RIGHT = key$default(INSTANCE, "command_right", 262, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping COMMAND_UP = key$default(INSTANCE, "command_up", 265, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping COMMAND_DOWN = key$default(INSTANCE, "command_down", 264, null, 4, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping POD_PITCH_DOWN = ModKeyMappings.FIXED_WING_PITCH_DOWN;
   @JvmField
   @NotNull
   public static final VehicleKeyMapping POD_PITCH_UP = ModKeyMappings.FIXED_WING_PITCH_UP;
   @JvmField
   @NotNull
   public static final VehicleKeyMapping POD_ROLL_LEFT = ModKeyMappings.FIXED_WING_ROLL_LEFT;
   @JvmField
   @NotNull
   public static final VehicleKeyMapping POD_ROLL_RIGHT = ModKeyMappings.FIXED_WING_ROLL_RIGHT;
   @JvmField
   @NotNull
   public static final VehicleKeyMapping[] flightMappings;
   @NotNull
   private static final VehicleKeyMapping[] all;

   private AircraftArmamentKeys() {
   }

   private final VehicleKeyMapping key(String name, int code, IKeyConflictContext keyContext) {
      return VehicleControlBindings.register(
         new VehicleKeyMapping("key.superbwarfare.aircraft_" + name, KeyModifier.NONE, Type.KEYSYM, code, "key.categories.berts_vehicle_pack.plane", keyContext)
      );
   }

   // $VF: synthetic method
   static VehicleKeyMapping key$default(AircraftArmamentKeys var0, String var1, int var2, IKeyConflictContext var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = context;
      }

      return var0.key(var1, var2, var3);
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterKeyMappingsEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterKeyMappingsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Object[] $this$forEach$iv = all;
      int $i$f$forEach = 0;
      int var4 = 0;

      for (int var5 = $this$forEach$iv.length; var4 < var5; var4++) {
         Object element$iv = $this$forEach$iv[var4];
         KeyMapping p0 = (KeyMapping)element$iv;
         int $i$a$_forEach_AircraftArmamentKeys$register$1 = 0;
         event.register(p0);
      }
   }

   @SubscribeEvent
   public static void __sub_reload_2(@NotNull RegisterClientReloadListenersEvent event) {
      INSTANCE.reload(event);
   }

   public final void reload(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> AircraftArmamentKeys.reload$lambda$1((ResourceManager)_a0)));
   }

   @SubscribeEvent
   public static void __sub_overlays_3(@NotNull RegisterGuiOverlaysEvent event) {
      INSTANCE.overlays(event);
   }

   public final void overlays(@NotNull RegisterGuiOverlaysEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerAboveAll("aircraft_armament", AircraftArmamentKeys::overlays$lambda$2);
   }

   private static final void reload$lambda$1$lambda$0() {
      AircraftStoreItemRenderer.clear();
      AircraftSeekerHud.INSTANCE.reset();
   }

   private static final void reload$lambda$1(ResourceManager it) {
      Minecraft.getInstance().execute(AircraftArmamentKeys::reload$lambda$1$lambda$0);
   }

   private static final void overlays$lambda$2(ForgeGui var0, GuiGraphics graphics, float partial, int width, int height) {
      AircraftArmamentClient var10000 = AircraftArmamentClient.INSTANCE;
      Intrinsics.checkNotNull(graphics);
      var10000.renderHud(graphics, partial, width, height);
   }

   static {
      VehicleKeyMapping[] var0 = new VehicleKeyMapping[]{POD_PITCH_DOWN, POD_PITCH_UP, POD_ROLL_LEFT, POD_ROLL_RIGHT};
      flightMappings = var0;
      var0 = new VehicleKeyMapping[]{
         OPEN, REARM, POD, STABILIZE, DESIGNATE, CLEAR, CLEAR_EXTRA, FIRE, CYCLE, COMMAND_LEFT, COMMAND_RIGHT, COMMAND_UP, COMMAND_DOWN
      };
      all = var0;
   }
}
