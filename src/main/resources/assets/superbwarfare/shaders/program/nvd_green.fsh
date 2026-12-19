#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 OutSize;
uniform float Time;

in vec2 texCoord;

out vec4 fragColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

void main() {
    vec3 src = texture(DiffuseSampler, texCoord).rgb;

    // Slight green-channel weighted luminance with night-vision amplification
    float lum = dot(src, vec3(0.22, 0.70, 0.08));
    float amp = pow(clamp(lum * 2.15 + 0.055, 0.0, 1.0), 0.72);

    // Subtle film/sensor grain (finer pixel lattice, animated over Time)
    vec2 grainCoord = floor(texCoord * OutSize * 0.65) + vec2(fract(Time * 31.7) * 197.0, fract(Time * 47.3) * 131.0);
    float grain = (hash12(grainCoord) - 0.5) * 0.15;
    float fineNoise = (hash12(texCoord * OutSize + fract(Time * 73.1) * 91.0) - 0.5) * 0.06;
    amp = clamp(amp + grain + fineNoise, 0.0, 1.0);

    // Subtle phosphor tube scanlines
    float scan = 0.96 + 0.04 * sin(texCoord.y * OutSize.y * 1.4);
    amp *= scan;

    // Gentle edge vignette
    vec2 centered = texCoord * 2.0 - 1.0;
    float distSq = dot(centered, centered);
    float vig = clamp(1.0 - distSq * 0.28, 0.45, 1.0);
    amp *= vig;

    // Classic P43 green phosphor tint (bright highlights shift slightly pale green)
    vec3 darkGreen = vec3(0.03, 0.26, 0.06);
    vec3 midGreen = vec3(0.20, 0.92, 0.28);
    vec3 hotGreen = vec3(0.76, 1.00, 0.74);

    vec3 nvdColor = amp < 0.65
        ? mix(darkGreen, midGreen, amp / 0.65)
        : mix(midGreen, hotGreen, (amp - 0.65) / 0.35);

    fragColor = vec4(nvdColor, 1.0);
}
