package com.atsuishio.superbwarfare.compat;

public final class PresenceSuppressionPolicy {
    private PresenceSuppressionPolicy() {
    }

    public static boolean blocksPacket(boolean mounted, String packetClass) {
        return mounted
            && ("com.tacz.presence.network.SuppressionPacket".equals(packetClass)
                || "com.tacz.presence.network.BulletImpactPacket".equals(packetClass));
    }

    public static boolean clearIfMounted(boolean mounted, Runnable clear) {
        if (!mounted) {
            return false;
        }
        clear.run();
        return true;
    }
}
