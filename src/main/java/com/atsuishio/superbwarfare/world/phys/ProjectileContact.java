package com.atsuishio.superbwarfare.world.phys;

import com.atsuishio.superbwarfare.tools.OBB;

import java.util.UUID;

public record ProjectileContact(UUID target, long tick, OBB.Part part) {
    public OBB.Part partFor(UUID damagedTarget, long damageTick, boolean explosion) {
        return !explosion && this.tick == damageTick && this.target.equals(damagedTarget) ? this.part : OBB.Part.EMPTY;
    }
}
