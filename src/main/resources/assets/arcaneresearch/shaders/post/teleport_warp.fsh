#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

const float RAMP_IN_MS = 150.0;
const float HOLD_MS = 900.0;
const float RAMP_OUT_MS = 700.0;
const float TOTAL_MS = RAMP_IN_MS + HOLD_MS + RAMP_OUT_MS;

float warpStrengthAt(float cycleMs) {
    float value;
    if (cycleMs <= RAMP_IN_MS) {
        value = cycleMs / RAMP_IN_MS;
    } else if (cycleMs <= RAMP_IN_MS + HOLD_MS) {
        value = 1.0;
    } else {
        value = 1.0 - (cycleMs - RAMP_IN_MS - HOLD_MS) / RAMP_OUT_MS;
    }
    value = clamp(value, 0.0, 1.0);
    return value * value * (3.0 - 2.0 * value);
}

void main() {
    float cycleMs = mod(GameTime * 1200000.0, TOTAL_MS);
    float warpStrength = warpStrengthAt(cycleMs);
    float warpTime = GameTime * 1200.0;
    float aspect = InSize.x / max(InSize.y, 1.0);
    vec2 centered = texCoord - vec2(0.5);
    centered.x *= aspect;

    float r = length(centered);
    float ang = atan(centered.y, centered.x);
    vec2 dir = (r > 1e-5) ? (centered / r) : vec2(0.0);

    float spin = (1.0 + 0.22 * sin(warpTime * 2.6)) * (1.0 - r) * r * 2.0;
    ang += spin * warpStrength * (0.35 + 0.65 * r);

    float pulse = sin(warpTime * 3.1 + r * 14.0);
    float rr = r + 0.05 * warpStrength * pulse;

    float wave = 0.045 * warpStrength * sin(warpTime * 4.0 + r * 22.0 - ang * 2.0);
    rr += wave;

    vec2 warped = vec2(cos(ang), sin(ang)) * rr;
    warped.x /= aspect;
    vec2 uv = clamp(warped + vec2(0.5), vec2(0.0), vec2(1.0));

    float chroma = 0.006 * warpStrength * sin(warpTime * 5.0 + r * 10.0);
    vec2 uvR = clamp(uv + dir * chroma, vec2(0.0), vec2(1.0));
    vec2 uvB = clamp(uv - dir * chroma, vec2(0.0), vec2(1.0));
    vec3 col = vec3(
        texture(InSampler, uvR).r,
        texture(InSampler, uv).g,
        texture(InSampler, uvB).b
    );

    float vign = 1.0 - smoothstep(0.35, 1.45, r);
    float ring = clamp(1.0 - abs(r - (0.55 + 0.08 * sin(warpTime * 2.0))) * 4.0, 0.0, 1.0);
    float tintAmt = clamp(warpStrength * (0.35 + 0.65 * ring) * (1.0 - vign * 0.7), 0.0, 1.0);
    col = mix(col, col * vec3(0.72, 0.5, 1.05) + vec3(0.08, 0.02, 0.16), tintAmt);

    col *= mix(1.0, vign, warpStrength * 0.85);

    fragColor = vec4(col, 1.0);
}
