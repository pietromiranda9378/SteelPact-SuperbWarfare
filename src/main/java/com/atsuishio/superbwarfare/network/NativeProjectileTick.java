package com.atsuishio.superbwarfare.network;

public interface NativeProjectileTick {
    boolean sbw$collectingProjectileEvents();

    void sbw$finishWith(NativeProjectileConnection connection);

    double sbw$averageProjectileServerTickMillis();
}
