package com.atsuishio.superbwarfare.api.effect;

public record TransientLightSpec(int luminance, int lifetimeTicks) {
    public TransientLightSpec(int luminance, int lifetimeTicks) {
        luminance = Math.max(0, Math.min(15, luminance));
        lifetimeTicks = Math.max(1, lifetimeTicks);
        this.luminance = luminance;
        this.lifetimeTicks = lifetimeTicks;
    }
}
