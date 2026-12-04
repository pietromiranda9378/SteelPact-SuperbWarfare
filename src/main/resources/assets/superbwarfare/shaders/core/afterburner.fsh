#version 150

// Volumetric 3D afterburner plasma shader (premultiplied alpha: ONE, ONE_MINUS_SRC_ALPHA).
// UV0.x encodes radial/Fresnel optical depth (0 or 1 = grazing/rim edge -> 0, 0.5 = full depth -> 1).
// UV0.y in [0, 1]: outer sheath / spine / chamber axial coordinate (0 = root, 1 = needle tip).
// UV0.y in [2, 3]: outer oblique-shock Mach diamond halo (soft feathered volumetric cone, zero hard kite edges).
// UV0.y in [4, 5]: inner incandescent Mach-disk focal spearhead (tight Gaussian-like hot core).

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float GameTime;

in float vertexDistance;
in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float u = clamp(texCoord0.x, 0.0, 1.0);
    float rawV = texCoord0.y;
    float t = GameTime * 24000.0 / 20.0;
    float mask;

    if (rawV >= 3.5) {
        // Inner incandescent Mach-disk focal core: broad radial glow filling the wide oblique-shock diamond.
        float d = clamp(rawV - 4.0, 0.0, 1.0);
        float radial = pow(max(sin(3.14159265 * u), 0.0), 2.20);
        float lead = pow(smoothstep(0.0, 0.24, d), 0.85);
        float trail = pow(1.0 - smoothstep(0.42, 1.0, d), 1.45);
        float resonance = 0.94 + 0.06 * sin(d * 18.0 - t * 95.0);
        mask = radial * lead * trail * resonance;
    } else if (rawV >= 1.5) {
        // Outer luminous oblique-shock Mach diamond halo: wide radial fill + smooth feathered Mach diamond profile.
        float d = clamp(rawV - 2.0, 0.0, 1.0);
        float radial = pow(max(sin(3.14159265 * u), 0.0), 1.62);
        float lead = pow(smoothstep(0.0, 0.26, d), 0.80);
        float trail = pow(1.0 - smoothstep(0.40, 1.0, d), 1.25);
        float machDisk = exp(-pow((d - 0.37) / 0.15, 2.0)) * 0.26;
        float streak = 0.92 + 0.08 * sin(u * 22.0 + d * 10.0 - t * 110.0);
        mask = radial * (lead * trail + machDisk * smoothstep(0.04, 0.20, d)) * streak;
    } else {
        float v = clamp(rawV, 0.0, 1.0);

        // Smooth Fresnel-like radial shell softening: zero at silhouette edges, seamless through the axis.
        float radial = sin(3.14159265 * u);
        radial = pow(max(radial, 0.0), 1.30);

        // Smooth root entry and wispy supersonic tail breakup along the jet axis.
        float rootFade = smoothstep(0.0, 0.05, v);
        float tipFade = 1.0 - smoothstep(0.65, 1.0, v);
        float axial = rootFade * tipFade;

        // Fast aft-streaming supersonic plasma shear, velocity filaments, and expansion-cell shimmer (GameTime = ticks / 24000).
        float shearMask = smoothstep(0.06, 0.24, v);
        float wavePrimary = sin(v * 22.0 - t * 68.0);
        float waveFast = sin(v * 46.0 + u * 12.56637 - t * 118.0);
        float waveCell = cos(v * 14.0 - u * 6.2831853 - t * 44.0);
        float streak = sin(u * 18.849556 + v * 9.0 - t * 82.0) * 0.5 + 0.5;
        float turbulence = 0.45 * wavePrimary + 0.35 * waveFast + 0.20 * waveCell;
        float flow = mix(0.95 + 0.05 * wavePrimary, 0.88 + 0.24 * turbulence + 0.14 * streak * smoothstep(0.18, 0.85, v), shearMask);
        // Wispy high-speed flicker near the trailing tip so the exhaust reads as streaming gas rather than a rigid cone.
        float tailBreakup = mix(1.0, 0.72 + 0.28 * (0.5 + 0.5 * waveFast), smoothstep(0.55, 0.96, v));

        mask = radial * axial * max(flow * tailBreakup, 0.0);
    }

    vec4 color = vec4(vertexColor.rgb * ColorModulator.rgb * mask, vertexColor.a * ColorModulator.a * mask);
    if (color.r + color.g + color.b + color.a < 0.002) {
        discard;
    }

    float fog = 0.0;
    if (vertexDistance > FogStart) {
        fog = (vertexDistance < FogEnd ? smoothstep(FogStart, FogEnd, vertexDistance) : 1.0) * FogColor.a;
    }
    fragColor = vec4(color.rgb * (1.0 - fog) + FogColor.rgb * color.a * fog, color.a);
}
