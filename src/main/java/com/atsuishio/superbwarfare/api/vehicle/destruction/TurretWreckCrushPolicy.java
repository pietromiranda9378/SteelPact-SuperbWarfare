package com.atsuishio.superbwarfare.api.vehicle.destruction;

import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;

@FunctionalInterface
public interface TurretWreckCrushPolicy {
    void apply(TurretWreckEntity wreck);
}
