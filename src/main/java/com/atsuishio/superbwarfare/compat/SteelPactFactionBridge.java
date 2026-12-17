package com.atsuishio.superbwarfare.compat;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.UUID;

/**
 * Reflection bridge to SteelPact-Mod (MapFrontiers) faction & alliance APIs
 * for IFF, Radar, RWR, FarVehiclePublisher, and friendly-fire lock-on checks.
 */
public final class SteelPactFactionBridge {
    private static boolean initialized = false;
    private static boolean available = false;

    private static Method serverGetFactionOfPlayer;
    private static Method serverAreAllied;
    private static Class<?> soldierBotClass;
    private static Method soldierGetFactionId;

    private static Method clientGetFactionOf;
    private static Method clientAreAllied;

    private SteelPactFactionBridge() {}

    private static void init() {
        if (initialized) return;
        initialized = true;
        try {
            Class<?> api = Class.forName("com.steelpact.mapfrontiers.faction.SteelPactFactionAPI");
            serverGetFactionOfPlayer = findMethod(api, "getFactionOfPlayer", Player.class);
            if (serverGetFactionOfPlayer == null) {
                serverGetFactionOfPlayer = findMethod(api, "getFactionOf", UUID.class);
            }
            for (Method m : api.getMethods()) {
                if ("areAllied".equals(m.getName()) && m.getParameterCount() == 2) {
                    serverAreAllied = m;
                    break;
                }
            }
            available = (serverGetFactionOfPlayer != null);
        } catch (Throwable ignored) {
        }

        try {
            soldierBotClass = Class.forName("com.steelpact.mapfrontiers.entity.EntitySoldierBot");
            soldierGetFactionId = findMethod(soldierBotClass, "getFactionId");
        } catch (Throwable ignored) {
        }

        try {
            Class<?> cStore = Class.forName("com.steelpact.mapfrontiers.client.ClientFactionStore");
            clientGetFactionOf = findMethod(cStore, "getFactionOf", UUID.class);
            Class<?> aStore = Class.forName("com.steelpact.mapfrontiers.client.ClientAllianceStore");
            for (Method m : aStore.getMethods()) {
                if (("areAllied".equals(m.getName()) || "isAllied".equals(m.getName())) && m.getParameterCount() == 2) {
                    clientAreAllied = m;
                    break;
                }
            }
            if (clientGetFactionOf != null) {
                available = true;
            }
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        try {
            return cls.getMethod(name, params);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isAvailable() {
        init();
        return available;
    }

    @Nullable
    public static Object resolveFactionId(@Nullable Entity entity) {
        if (entity == null) return null;
        init();
        if (!available) return null;

        if (entity instanceof VehicleEntity vehicle) {
            for (Entity p : vehicle.getPassengers()) {
                Object f = resolveFactionId(p);
                if (f != null) return f;
            }
            Entity driver = EntityFindUtil.findEntity(vehicle.level(), vehicle.getLastDriverUUID());
            if (driver != null && driver != vehicle) {
                Object f = resolveFactionId(driver);
                if (f != null) return f;
            }
            return null;
        }

        if (entity instanceof OwnableEntity ownable && ownable.getOwner() != null) {
            Object f = resolveFactionId(ownable.getOwner());
            if (f != null) return f;
        }

        if (soldierBotClass != null && soldierBotClass.isInstance(entity) && soldierGetFactionId != null) {
            try {
                Object f = soldierGetFactionId.invoke(entity);
                if (f != null && !String.valueOf(f).isEmpty()) return f;
            } catch (Throwable ignored) {}
        }

        if (entity instanceof Player player) {
            if (!entity.level().isClientSide && serverGetFactionOfPlayer != null) {
                try {
                    Object arg = serverGetFactionOfPlayer.getParameterTypes()[0] == UUID.class ? player.getUUID() : player;
                    return serverGetFactionOfPlayer.invoke(null, arg);
                } catch (Throwable ignored) {}
            }
            if (entity.level().isClientSide && clientGetFactionOf != null) {
                try {
                    return clientGetFactionOf.invoke(null, player.getUUID());
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    public static boolean areFriendly(@Nullable Entity a, @Nullable Entity b) {
        if (a == null || b == null) return false;
        if (a == b) return true;
        init();
        if (!available) return false;

        Object fa = resolveFactionId(a);
        Object fb = resolveFactionId(b);
        if (fa == null || fb == null) return false;
        if (Objects.equals(fa, fb)) return true;

        boolean clientSide = a.level().isClientSide || b.level().isClientSide;
        Method alliedMethod = clientSide ? clientAreAllied : serverAreAllied;
        if (alliedMethod != null) {
            try {
                Object res = alliedMethod.invoke(null, fa, fb);
                if (res instanceof Boolean bool) return bool;
            } catch (Throwable ignored) {}
        }
        return false;
    }
}
