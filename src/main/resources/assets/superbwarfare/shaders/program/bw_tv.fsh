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

    // Rec.709 luminance for realistic monochrome AH-64 TADS day TV camera
    float lum = dot(src, vec3(0.2126, 0.7152, 0.0722));
    // Slight CRT S-curve contrast and brightness lift
    lum = clamp((lum - 0.5) * 1.18 + 0.52, 0.0, 1.0);

    // Subtle analog TV sensor grain
    vec2 grainCoord = floor(texCoord * OutSize * 0.75) + vec2(fract(Time * 29.3) * 173.0, fract(Time * 43.7) * 127.0);
    float grain = (hash12(grainCoord) - 0.5) * 0.09;
    lum = clamp(lum + grain, 0.0, 1.0);

    // Subtle horizontal scanlines
    float scan = 0.94 + 0.06 * sin(texCoord.y * OutSize.y * 1.5);
    lum *= scan;

    // Gentle CRT edge darkening
    vec2 centered = texCoord * 2.0 - 1.0;
    float vig = clamp(1.0 - dot(centered, centered) * 0.22, 0.55, 1.0);
    lum *= vig;

    // Slightly cool monochrome phosphor tone
    fragColor = vec4(vec3(lum * 0.98, lum, lum * 0.99), 1.0);
}
