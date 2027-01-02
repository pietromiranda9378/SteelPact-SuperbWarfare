package com.atsuishio.superbwarfare.client.radar;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Native client-side vehicle radar detector & scanner (zero dependency on the missing ballistics mod).
 * Reads radar capabilities directly from VehiclePack resource JSONs (aircraft_armaments & ground_sams)
 * and tracks loaded VehicleEntities plus FarVehicleStore snapshots.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientVehicleRadar {
    public static final double[] SCALES = new double[]{250.0, 500.0, 1000.0, 2000.0, 4000.0};

    private static final Map<ResourceLocation, Integer> RADAR_RANGE_CACHE = new HashMap<>();
    private static int rangeIndex = 2; // default 1000 m
    private static boolean modeTws = false;
    private static long lastScanTick = -1L;
    private static int lastScanVehicleId = -1;
    private static List<Contact> cachedContacts = List.of();

    private ClientVehicleRadar() {
    }

    public static final class Contact {
        public final double distance;
        public final double bearingDeg; // absolute compass bearing (0 = south/0 yaw or north)
        public final double relAzDeg;   // relative to vehicle nose (-180..+180, + = right)
        public final double altDiff;
        public final String kind;       // AIR, HELI, SAM, GND
        public final String label;
        public final boolean isAir;

        public Contact(double distance, double bearingDeg, double relAzDeg, double altDiff, String kind, String label, boolean isAir) {
            this.distance = distance;
            this.bearingDeg = bearingDeg;
            this.relAzDeg = relAzDeg;
            this.altDiff = altDiff;
            this.kind = kind;
            this.label = label;
            this.isAir = isAir;
        }
    }

    public static void clearCache() {
        RADAR_RANGE_CACHE.clear();
        cachedContacts = List.of();
        lastScanTick = -1L;
        lastScanVehicleId = -1;
    }

    public static int getMaxRadarRange(VehicleEntity vehicle) {
        if (vehicle == null || vehicle.isWreck()) {
            return 0;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
        if (id == null) {
            return 0;
        }
        Integer cached = RADAR_RANGE_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        int detected = lookupRadarRange(id, vehicle);
        RADAR_RANGE_CACHE.put(id, detected);
        return detected;
    }

    public static boolean hasRadar(VehicleEntity vehicle) {
        return getMaxRadarRange(vehicle) > 0;
    }

    public static double getActiveScale(VehicleEntity vehicle) {
        int max = getMaxRadarRange(vehicle);
        double selected = SCALES[Math.max(0, Math.min(rangeIndex, SCALES.length - 1))];
        if (max > 0 && selected > max) {
            return max;
        }
        return selected;
    }

    public static String getModeLabel() {
        return modeTws ? "TWS" : "RWS";
    }

    public static void cycleRange() {
        rangeIndex = (rangeIndex + 1) % SCALES.length;
        lastScanTick = -1L;
    }

    public static void toggleMode() {
        modeTws = !modeTws;
    }

    public static String formatScale(double meters) {
        if (meters >= 1000.0) {
            double km = meters / 1000.0;
            return km == Math.rint(km) ? ((int) km + "km") : String.format(java.util.Locale.ROOT, "%.1fkm", km);
        }
        return ((int) Math.rint(meters)) + "m";
    }

    public static double sweepAngleDeg() {
        return ((System.currentTimeMillis() % 2400L) / 2400.0) * 360.0;
    }

    public static List<Contact> scan(VehicleEntity self, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || self == null || self.isWreck()) {
            return List.of();
        }
        long tick = mc.level.getGameTime();
        if (tick == lastScanTick && self.getId() == lastScanVehicleId) {
            return cachedContacts;
        }
        double scale = getActiveScale(self);
        double scaleSq = scale * scale;
        Vec3 selfPos = self.getPosition(partialTick);
        float yaw = self.getResolvedChassisYaw(partialTick);
        Vec3 fwd = Vec3.directionFromRotation(0.0F, yaw);
        double fx = fwd.x;
        double fz = fwd.z;
        double flen = Math.hypot(fx, fz);
        if (flen < 1.0E-5) {
            fx = 0.0;
            fz = 1.0;
        } else {
            fx /= flen;
            fz /= flen;
        }
        // Right vector in XZ plane (yaw + 90 deg)
        double rx = -fz;
        double rz = fx;

        List<Contact> out = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        seen.add(self.getUUID());

        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof VehicleEntity v) || v == self || v.isRemoved() || v.isWreck()) {
                continue;
            }
            seen.add(v.getUUID());
            Vec3 pos = v.getPosition(partialTick);
            double dx = pos.x - selfPos.x;
            double dy = pos.y - selfPos.y;
            double dz = pos.z - selfPos.z;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > scaleSq || distSq < 4.0) {
                continue;
            }
            double dist = Math.sqrt(distSq);
            double forwardProj = dx * fx + dz * fz;
            double rightProj = dx * rx + dz * rz;
            double relAz = Math.toDegrees(Math.atan2(rightProj, forwardProj));
            double absBrg = (Math.toDegrees(Math.atan2(-dx, dz)) + 360.0) % 360.0;
            VehicleType vt = v.getVehicleType();
            boolean isAir = vt == VehicleType.AIRPLANE || vt == VehicleType.HELICOPTER || v.isFixedWingFlightVehicle();
            String kind = (vt == VehicleType.AIRPLANE || v.isFixedWingFlightVehicle()) ? "AIR"
                : (vt == VehicleType.HELICOPTER ? "HELI"
                : (vt == VehicleType.AA ? "SAM" : "GND"));
            String name = v.getName().getString();
            out.add(new Contact(dist, absBrg, relAz, dy, kind, name, isAir));
        }

        // Include far-range rendered/replicated vehicle snapshots if available
        try {
            if (FarVehicleClient.INSTANCE.currentLevel() == mc.level) {
                for (FarVehicleStore.Entry entry : FarVehicleClient.INSTANCE.getStore().values()) {
                    FarVehicleSnapshot snap = entry.getCurrent();
                    if (snap == null || snap.getWreck() || seen.contains(snap.getUuid())) {
                        continue;
                    }
                    try {
                        seen.add(UUID.fromString(snap.getUuid()));
                    } catch (Throwable ignored) {
                    }
                    double dx = snap.getX() - selfPos.x;
                    double dy = snap.getY() - selfPos.y;
                    double dz = snap.getZ() - selfPos.z;
                    double distSq = dx * dx + dy * dy + dz * dz;
                    if (distSq > scaleSq || distSq < 4.0) {
                        continue;
                    }
                    double dist = Math.sqrt(distSq);
                    double forwardProj = dx * fx + dz * fz;
                    double rightProj = dx * rx + dz * rz;
                    double relAz = Math.toDegrees(Math.atan2(rightProj, forwardProj));
                    double absBrg = (Math.toDegrees(Math.atan2(-dx, dz)) + 360.0) % 360.0;
                    boolean isAir = !snap.getGrounded();
                    String kind = isAir ? "AIR" : "GND";
                    out.add(new Contact(dist, absBrg, relAz, dy, kind, "CONTACT", isAir));
                }
            }
        } catch (Throwable ignored) {
        }

        out.sort(Comparator.comparingDouble(c -> c.distance));
        cachedContacts = out;
        lastScanTick = tick;
        lastScanVehicleId = self.getId();
        return out;
    }

    private static int lookupRadarRange(ResourceLocation id, VehicleEntity vehicle) {
        Minecraft mc = Minecraft.getInstance();
        String ns = id.getNamespace();
        String path = id.getPath();

        // Check aircraft_armaments/<id>.json (data or assets fallback)
        int range = readRadarFromResource(mc, new ResourceLocation(ns, "sbw/aircraft_armaments/" + path + ".json"));
        if (range > 0) {
            return range;
        }
        range = readRadarFromResource(mc, new ResourceLocation(ns, "sbw/ground_sams/" + path + ".json"));
        if (range > 0) {
            return range;
        }
        // Check default vehicle resource fallback by type
        VehicleType vt = vehicle.getVehicleType();
        if (vt == VehicleType.AA || path.contains("tunguska") || path.contains("gepard")
            || path.contains("hq_6") || path.contains("pgz_95") || path.contains("amx_30_dca")
            || path.contains("type_87") || path.contains("m142_mml") || path.contains("strela")) {
            return 2000;
        }
        try {
            if (VehicleResource.getDefault(vehicle) != null
                && (vehicle.isFixedWingFlightVehicle() || path.contains("ka_52") || path.contains("mi_28") || path.contains("ka_31"))) {
                // Modern fighters & radar helis always carry at least a 2000 m radar if JSON lacks explicit block
                if (path.matches(".*(f_14|f_15|f_16|f_18|f_22|f_35|f_4|su_15|su_24|su_27|su_30|su_33|su_34|su_35|su_37|su_39|su_57|mig_21|mig_23|mig_25|mig_29|mig_31|mig_35|rafale|tornado|eurofighter|typhoon|gripen|saab_35|saab_37|mirage|j_8|j_10|j_11|j_15|j_16|j_20|jh_7|kfir|harrier|phantom|ka_52|ka_31|ka_27|mi_28|rah_66|wildcat).*")) {
                    return 3000;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int readRadarFromResource(Minecraft mc, ResourceLocation loc) {
        // Load directly from classpath /data/... so multiplayer clients always resolve VehiclePack JSONs
        String cpPath = "/data/" + loc.getNamespace() + "/" + loc.getPath();
        try (InputStream is = ClientVehicleRadar.class.getResourceAsStream(cpPath)) {
            if (is == null) {
                return 0;
            }
            try (InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) {
                    return 0;
                }
                JsonObject obj = parsed.getAsJsonObject();
                if (!obj.has("Radar") || !obj.get("Radar").isJsonObject()) {
                    return 0;
                }
                JsonObject radar = obj.getAsJsonObject("Radar");
                if (radar.has("Enabled") && !radar.get("Enabled").getAsBoolean()) {
                    return 0;
                }
                if (radar.has("Range") && radar.get("Range").isJsonPrimitive()) {
                    return Math.max(250, radar.get("Range").getAsInt());
                }
                return 2000;
            }
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
