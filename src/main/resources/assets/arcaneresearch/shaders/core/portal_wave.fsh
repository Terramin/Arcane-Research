#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 vLocal;
layout(location = 1) in vec2 vDir;
layout(location = 2) in float vScale;

layout(location = 0) out vec4 fragColor;

const float CYCLE = 1.0;
const float MAX_R = 2.0;
const float WAVE_WIDTH = 0.45;
const float WAVE_STRENGTH = 1.6;
const float SWIRL = 0.22;
const float ALPHA_GAIN = 3.0;

void main() {
    float time = TextureMat[3].y;
    float r = length(vLocal);

    vec2 dir = vDir * 2.0 - 1.0;
    if (dot(dir, dir) < 1.0e-4) {
        dir = vec2(0.0, 1.0);
    }
    dir = normalize(dir);
    vec2 tangent = vec2(-dir.y, dir.x);
    vec2 bent = normalize(dir + tangent * SWIRL);

    float t = fract(time / CYCLE);
    float d = t * MAX_R - r;
    float wave = exp(-d * d / (2.0 * WAVE_WIDTH * WAVE_WIDTH)) * pow(1.0 - t, 3.0);

    float amp = wave * WAVE_STRENGTH;
    vec2 offset = bent * (amp * vScale);

    vec2 portalUv = vLocal * 0.35 + vec2(0.5) + offset * 0.25;
    vec4 tex = texture(Sampler0, portalUv);

    vec3 col = tex.rgb * vec3(0.78, 0.42, 1.15) + vec3(0.06, 0.015, 0.12);
    float alpha = clamp(wave * ALPHA_GAIN, 0.0, 1.0) * max(tex.a, 0.25);
    fragColor = vec4(col, alpha);
}
