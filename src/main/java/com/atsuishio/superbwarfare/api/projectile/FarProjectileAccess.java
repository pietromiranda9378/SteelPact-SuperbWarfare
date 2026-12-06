package com.atsuishio.superbwarfare.api.projectile;

public interface FarProjectileAccess {
    int BULLET_TTL_TICKS = 160;

    double farProjectileExplosionRadius();

    default boolean farProjectileUsesBulletTtl() {
        return false;
    }

    default boolean farProjectileUsesLoadedFlight() {
        return false;
    }

    default double farProjectileCollisionPadding() {
        return 9.0;
    }

    default int farProjectileLookAheadTicks() {
        return 0;
    }

    default int farProjectileLifetimeTicks() {
        return 2400;
    }

    default int farProjectileMaximumLifetimeTicks() {
        return 140;
    }

    default boolean farProjectileTerminatesNextTick(int currentAge) {
        return false;
    }

    default String farProjectileAmmoId() {
        return null;
    }

    default String farProjectileWeaponId() {
        return null;
    }
}
