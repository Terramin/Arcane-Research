#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:projection.glsl>
#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;

layout(location = 0) out vec2 vLocal;
layout(location = 1) out vec2 vDir;
layout(location = 2) out float vScale;

const float SCALE_PROBE_STEP = 0.25;
const float MAX_SCALE_PACKED = 2.0;

void main() {
    vec4 clip0 = ProjMat * ModelViewMat * vec4(Position, 1.0);
    gl_Position = clip0;

    // Color.rgb carries the world-space radial direction of this corner, encoded to 0..1.
    vec3 worldDir = Color.rgb * 2.0 - 1.0;

    vec4 clipDir = ProjMat * (ModelViewMat * vec4(worldDir, 0.0));
    vec2 dir = vec2(0.0, 1.0);
    if (abs(clipDir.w) > 1.0e-4) {
        dir = clipDir.xy / clipDir.w;
        float len = length(dir);
        if (len > 1.0e-5) {
            dir /= len;
        } else {
            dir = vec2(0.0, 1.0);
        }
    }

    vec4 clip1 = ProjMat * ModelViewMat * vec4(Position + worldDir * SCALE_PROBE_STEP, 1.0);
    float scale = 0.0;
    if (clip0.w > 1.0e-4 && clip1.w > 1.0e-4) {
        vec2 ndc0 = clip0.xy / clip0.w;
        vec2 ndc1 = clip1.xy / clip1.w;
        scale = length(ndc1 - ndc0) / SCALE_PROBE_STEP;
    }

    vLocal = UV0;
    vDir = dir * 0.5 + 0.5;
    vScale = clamp(scale, 0.0, MAX_SCALE_PACKED);
}
