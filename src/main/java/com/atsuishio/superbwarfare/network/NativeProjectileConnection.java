package com.atsuishio.superbwarfare.network;

public interface NativeProjectileConnection {
    void sbw$queueProjectileEvent(NativeProjectileTick tick, ClientPacketPayload payload);

    void sbw$finishProjectileTick();
}
