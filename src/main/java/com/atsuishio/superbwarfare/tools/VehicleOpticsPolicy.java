package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Locale;
import java.util.Set;

/**
 * Policy for vehicle optics: separates vehicles with true thermal imaging from
 * Cold War / legacy vehicles that should only have night vision (NVG).
 */
public final class VehicleOpticsPolicy {
    private static final Set<String> NON_THERMAL_VEHICLES = Set.of(
        "bmp_2", "bmp2", "bmp_1am", "bmd_1",
        "btr_60pb", "btr_70", "btr80a", "brdm_2",
        "pt76b", "type_63", "lav_150",
        "t_62a", "t55a_2_0", "t55am_1",
        "t64a", "t64b_obr1976", "t64bv",
        "t72a", "t72b", "t80b_obr1976",
        "m48a3_elite", "m60a1", "zsu23_4"
    );

    private VehicleOpticsPolicy() {}

    public static boolean seatHasThermal(VehicleEntity vehicle, SeatInfo seat) {
        if (vehicle == null || seat == null || !seat.hasThermalImaging) {
            return false;
        }
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).getPath().toLowerCase(Locale.ROOT);
        return !NON_THERMAL_VEHICLES.contains(path);
    }

    public static boolean vehicleHasNvd(VehicleEntity vehicle) {
        return vehicle != null;
    }
}
