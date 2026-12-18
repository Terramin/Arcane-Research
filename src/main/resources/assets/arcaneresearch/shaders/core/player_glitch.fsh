#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in float vBand;
layout(location = 2) in float vSlice;
layout(location = 3) in float vAmount;
layout(location = 4) in float vTime;

layout(location = 0) out vec4 fragColor;

void main() {
    float t = vTime;
    float glitchAmount = vAmount;

    float band = step(0.90, fract(vBand * 9.0 + t * 4.0));

    vec3 mag = vec3(1.00, 0.10, 0.85);
    vec3 cyn = vec3(0.15, 0.90, 1.00);
    float mixv = fract(t * 0.9 + vSlice * 13.7);
    vec3 col = mix(mag, cyn, step(0.5, mixv));

    float flash = 0.55 + 0.45 * sin(t * 42.0 + vSlice * 97.0);
    col = mix(col, vec3(1.0), band * flash * 0.35);

    float cut = step(0.12, vSlice);
    float alpha = glitchAmount * cut * (0.30 + 0.55 * band) * flash;
    alpha = clamp(alpha, 0.0, 0.9);

    fragColor = vec4(col, alpha) * ColorModulator;
}
