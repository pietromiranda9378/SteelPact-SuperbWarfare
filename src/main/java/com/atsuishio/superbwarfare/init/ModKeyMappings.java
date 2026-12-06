package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.client.input.DroneKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.FixedWingLandingGearKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.FixedWingPilotKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.FixedWingWingSweepKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.HelicopterPilotKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.LandVehicleKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.NonVehicleKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.PlanePilotKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.VehicleControlBindings;
import com.atsuishio.superbwarfare.client.input.VehicleKeyConflictContext;
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping;
import com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionKeyContext;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public final class ModKeyMappings {
   @NotNull
   public static final ModKeyMappings INSTANCE = new ModKeyMappings();
   @NotNull
   public static final String CATEGORY = "key.categories.superbwarfare";
   @NotNull
   public static final String VEHICLE_CATEGORY = "key.categories.berts_vehicle_pack";
   @NotNull
   private static final List<KeyMapping> KEYS = new ArrayList<>();
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_FORWARD = registerVehicleKey$default(
      INSTANCE, "move_forward", 87, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_BACKWARD = registerVehicleKey$default(
      INSTANCE, "move_backward", 83, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_LEFT = registerVehicleKey$default(
      INSTANCE, "move_left", 65, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_RIGHT = registerVehicleKey$default(
      INSTANCE, "move_right", 68, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_FIRE_SECONDARY = registerVehicleKey$default(
      INSTANCE, "vehicle_fire_secondary", 32, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FLIGHT_RECENTER = registerVehicleKey$default(
      INSTANCE, "flight_recenter", 268, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FLIGHT_THROTTLE_UP = registerVehicleKey$default(
      INSTANCE, "flight_throttle_up", 340, null, null, PlanePilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FLIGHT_THROTTLE_DOWN = registerVehicleKey$default(
      INSTANCE, "flight_throttle_down", 341, null, null, PlanePilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping FLIGHT_AIRBRAKE = new KeyMapping("key.superbwarfare.flight_airbrake", -1, "key.categories.berts_vehicle_pack.plane");
   @JvmField
   @NotNull
   public static final KeyMapping FLIGHT_RUDDER_LEFT = new KeyMapping("key.superbwarfare.flight_rudder_left", -1, "key.categories.berts_vehicle_pack.plane");
   @JvmField
   @NotNull
   public static final KeyMapping FLIGHT_RUDDER_RIGHT = new KeyMapping("key.superbwarfare.flight_rudder_right", -1, "key.categories.berts_vehicle_pack.plane");
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_PITCH_DOWN = registerVehicleKey$default(
      INSTANCE, "fixed_wing_pitch_down", 87, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_PITCH_UP = registerVehicleKey$default(
      INSTANCE, "fixed_wing_pitch_up", 83, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_ROLL_LEFT = registerVehicleKey$default(
      INSTANCE, "fixed_wing_roll_left", 65, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_ROLL_RIGHT = registerVehicleKey$default(
      INSTANCE, "fixed_wing_roll_right", 68, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping FIXED_WING_AIRBRAKE = new KeyMapping("key.superbwarfare.fixed_wing_airbrake", -1, "key.categories.berts_vehicle_pack.plane");
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_LANDING_GEAR = registerVehicleKey$default(
      INSTANCE, "fixed_wing_landing_gear", 71, null, null, FixedWingLandingGearKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_WING_SWEEP = registerVehicleKey$default(
      INSTANCE, "fixed_wing_wing_sweep", 81, null, null, FixedWingWingSweepKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FIXED_WING_AOA_LIMIT_OVERRIDE = registerVehicleKey$default(
      INSTANCE, "fixed_wing_aoa_limit_override", 89, null, null, FixedWingPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.plane", 12, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping FLIGHT_LEGACY_BOOST = new KeyMapping("key.superbwarfare.flight_legacy_boost", -1, "key.categories.berts_vehicle_pack.plane");
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_COLLECTIVE_UP = registerVehicleKey$default(
      INSTANCE,
      "helicopter_collective_up",
      87,
      null,
      null,
      HelicopterPilotKeyConflictContext.INSTANCE,
      "key.categories.berts_vehicle_pack.helicopter",
      12,
      null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_COLLECTIVE_DOWN = registerVehicleKey$default(
      INSTANCE,
      "helicopter_collective_down",
      83,
      null,
      null,
      HelicopterPilotKeyConflictContext.INSTANCE,
      "key.categories.berts_vehicle_pack.helicopter",
      12,
      null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_ROLL_LEFT = registerVehicleKey$default(
      INSTANCE, "helicopter_roll_left", 65, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_ROLL_RIGHT = registerVehicleKey$default(
      INSTANCE, "helicopter_roll_right", 68, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_THRUST_UP = registerVehicleKey$default(
      INSTANCE, "helicopter_thrust_up", 340, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_THRUST_DOWN = registerVehicleKey$default(
      INSTANCE, "helicopter_thrust_down", 341, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_HOVER = registerVehicleKey$default(
      INSTANCE, "helicopter_hover", 72, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_YAW_LEFT = registerVehicleKey$default(
      INSTANCE, "helicopter_yaw_left", 81, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping HELICOPTER_YAW_RIGHT = registerVehicleKey$default(
      INSTANCE, "helicopter_yaw_right", 69, null, null, HelicopterPilotKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.helicopter", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_FORWARD = registerVehicleKey$default(
      INSTANCE, "drone_forward", 87, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_BACKWARD = registerVehicleKey$default(
      INSTANCE, "drone_backward", 83, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_LEFT = registerVehicleKey$default(
      INSTANCE, "drone_left", 65, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_RIGHT = registerVehicleKey$default(
      INSTANCE, "drone_right", 68, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_ASCEND = registerVehicleKey$default(
      INSTANCE, "drone_ascend", 32, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DRONE_DESCEND = registerVehicleKey$default(
      INSTANCE, "drone_descend", 340, null, null, DroneKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.drone", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_SWITCH_PRIMARY = registerVehicleKey$default(
      INSTANCE, "vehicle_switch_primary", 90, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_SWITCH_SECONDARY = registerVehicleKey$default(
      INSTANCE, "vehicle_cycle_secondary", -1, null, null, VehicleWeaponSelectionKeyContext.INSTANCE, null, 44, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_CYCLE_SIGHT_ZERO = registerVehicleKey$default(
      INSTANCE, "vehicle_cycle_sight_zero", 71, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_SHIFT = registerVehicleKey$default(
      INSTANCE, "move_shift", 340, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MOVE_CTRL = registerVehicleKey$default(
      INSTANCE, "move_ctrl", 341, null, null, LandVehicleKeyConflictContext.INSTANCE, "key.categories.berts_vehicle_pack.land", 12, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping RELOAD = registerKey$default(INSTANCE, "reload", 82, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_RELOAD = registerVehicleKey$default(INSTANCE, "vehicle_reload", 82, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final KeyMapping FIRE_MODE = registerKey$default(INSTANCE, "fire_mode", 78, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_CYCLE_AMMO = registerVehicleKey$default(INSTANCE, "vehicle_cycle_ammo", 78, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_BELT_MENU = registerVehicleKey$default(INSTANCE, "vehicle_belt_menu", -1, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final KeyMapping SENSITIVITY_INCREASE = registerKey$default(INSTANCE, "sensitivity_increase", 266, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final KeyMapping SENSITIVITY_REDUCE = registerKey$default(INSTANCE, "sensitivity_reduce", 267, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final KeyMapping INTERACT = registerKey$default(INSTANCE, "interact", 88, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping DISMOUNT = registerVehicleKey$default(INSTANCE, "dismount", 342, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final KeyMapping BREATH = registerKey$default(INSTANCE, "breath", 341, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final KeyMapping CONFIG = registerKey$default(
      INSTANCE, "config", 79, (IKeyConflictContext)KeyConflictContext.IN_GAME, KeyModifier.ALT, null, 16, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping EDIT_MODE = registerKey$default(INSTANCE, "edit_mode", 72, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final KeyMapping CHANGE_AMMO_FORWARD = registerKey$default(
      INSTANCE, "change_ammo_forward", 263, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_CHANGE_AMMO_FORWARD = registerVehicleKey$default(
      INSTANCE, "vehicle_change_ammo_forward", 263, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping CHANGE_AMMO_BACKWARD = registerKey$default(
      INSTANCE, "change_ammo_backward", 262, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_CHANGE_AMMO_BACKWARD = registerVehicleKey$default(
      INSTANCE, "vehicle_change_ammo_backward", 262, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping CHANGE_FIRE_MODE_FORWARD = registerKey$default(
      INSTANCE, "change_fire_mode_forward", 265, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping CHANGE_FIRE_MODE_BACKWARD = registerKey$default(
      INSTANCE, "change_fire_mode_backward", 264, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping UNLOAD = registerKey$default(INSTANCE, "unload", InputConstants.UNKNOWN.getValue(), null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final KeyMapping FIRE = registerKey$default(INSTANCE, "fire", 0, NonVehicleKeyConflictContext.INSTANCE, null, Type.MOUSE, 8, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_FIRE = registerVehicleKey$default(INSTANCE, "vehicle_fire", 0, null, Type.MOUSE, null, null, 52, null);
   @JvmField
   @NotNull
   public static final KeyMapping HOLD_ZOOM = registerKey$default(INSTANCE, "hold_zoom", 1, NonVehicleKeyConflictContext.INSTANCE, null, Type.MOUSE, 8, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_HOLD_ZOOM = registerVehicleKey$default(
      INSTANCE, "vehicle_hold_zoom", 1, null, Type.MOUSE, null, null, 52, null
   );
   @JvmField
   @NotNull
   public static final KeyMapping SWITCH_ZOOM = registerKey$default(INSTANCE, "switch_zoom", -1, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_SWITCH_ZOOM = registerVehicleKey$default(INSTANCE, "vehicle_switch_zoom", -1, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping RELEASE_DECOY = registerVehicleKey$default(INSTANCE, "release_decoy", 86, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping RELEASE_CHAFF = registerVehicleKey$default(INSTANCE, "release_chaff", 66, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping CYCLE_COUNTERMEASURE_PROGRAM = registerVehicleKey$default(
      INSTANCE, "cycle_countermeasure_program", 77, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MFD_CYCLE_LEFT = registerVehicleKey$default(INSTANCE, "mfd_cycle_left", 91, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping MFD_CYCLE_RIGHT = registerVehicleKey$default(INSTANCE, "mfd_cycle_right", 93, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping RADAR_CYCLE_RANGE = registerVehicleKey$default(INSTANCE, "radar_cycle_range", 59, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping AIRCRAFT_JETTISON_STORES = registerVehicleKey$default(
      INSTANCE, "aircraft_jettison_stores", 92, null, null, null, null, 60, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping FREE_CAMERA = registerVehicleKey$default(INSTANCE, "free_camera", 67, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final KeyMapping MELEE = registerKey$default(INSTANCE, "melee", 86, null, null, null, 28, null);
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_SEEK = registerVehicleKey$default(INSTANCE, "vehicle_seek", 88, null, null, null, null, 60, null);
   @JvmField
   @NotNull
   public static final KeyMapping MARK = registerKey$default(INSTANCE, "mark", 2, null, null, Type.MOUSE, 12, null);
   @JvmField
   @NotNull
   public static final KeyMapping ACTIVE_THERMAL_IMAGING = registerKey$default(
      INSTANCE, "active_thermal_imaging", 75, NonVehicleKeyConflictContext.INSTANCE, null, null, 24, null
   );
   @JvmField
   @NotNull
   public static final VehicleKeyMapping VEHICLE_ACTIVE_THERMAL_IMAGING = registerVehicleKey$default(
      INSTANCE, "vehicle_active_thermal_imaging", 75, null, null, null, null, 60, null
   );

   private ModKeyMappings() {
   }

   private final KeyMapping registerKey(String name, int code, IKeyConflictContext conflictContext, KeyModifier modifier, Type type) {
      KeyMapping key = new KeyMapping("key.superbwarfare." + name, conflictContext, modifier, type, code, "key.categories.superbwarfare");
      KEYS.add(key);
      return key;
   }

   // $VF: synthetic method
   static KeyMapping registerKey$default(
      ModKeyMappings var0, String var1, int var2, IKeyConflictContext var3, KeyModifier var4, Type var5, int var6, Object var7
   ) {
      if ((var6 & 4) != 0) {
         var3 = (IKeyConflictContext)KeyConflictContext.IN_GAME;
      }

      if ((var6 & 8) != 0) {
         var4 = KeyModifier.NONE;
      }

      if ((var6 & 16) != 0) {
         var5 = Type.KEYSYM;
      }

      return var0.registerKey(var1, var2, var3, var4, var5);
   }

   private final VehicleKeyMapping registerVehicleKey(String name, int code, KeyModifier modifier, Type type, IKeyConflictContext context, String category) {
      VehicleKeyMapping key = VehicleControlBindings.register(new VehicleKeyMapping("key.superbwarfare." + name, modifier, type, code, category, context));
      KEYS.add(key);
      return key;
   }

   // $VF: synthetic method
   static VehicleKeyMapping registerVehicleKey$default(
      ModKeyMappings var0, String var1, int var2, KeyModifier var3, Type var4, IKeyConflictContext var5, String var6, int var7, Object var8
   ) {
      if ((var7 & 4) != 0) {
         var3 = KeyModifier.NONE;
      }

      if ((var7 & 8) != 0) {
         var4 = Type.KEYSYM;
      }

      if ((var7 & 16) != 0) {
         var5 = VehicleKeyConflictContext.INSTANCE;
      }

      if ((var7 & 32) != 0) {
         var6 = "key.categories.berts_vehicle_pack";
      }

      return var0.registerVehicleKey(var1, var2, var3, var4, var5, var6);
   }

   @SubscribeEvent
   public static void __sub_registerKeyMappings_1(@NotNull RegisterKeyMappingsEvent event) {
      INSTANCE.registerKeyMappings(event);
   }

   public final void registerKeyMappings(@NotNull RegisterKeyMappingsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Iterable $this$forEach$iv = KEYS;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         KeyMapping it = (KeyMapping)element$iv;
         int $i$a$_forEach_ModKeyMappings$registerKeyMappings$1 = 0;
         event.register(it);
      }
   }
}
