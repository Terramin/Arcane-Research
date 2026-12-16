#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec3 vOffset;
layout(location = 1) in float vMode;

layout(location = 0) out vec4 fragColor;

#define M_PI 3.1415926535897932384626433832795

mat4 rotationMatrix(vec3 axis, float angle) {
    axis = normalize(axis);
    float s = sin(angle);
    float c = cos(angle);
    float oc = 1.0 - c;
    return mat4(oc * axis.x * axis.x + c,          oc * axis.x * axis.y - axis.z * s, oc * axis.z * axis.x + axis.y * s, 0.0,
                oc * axis.x * axis.y + axis.z * s,  oc * axis.y * axis.y + c,          oc * axis.y * axis.z - axis.x * s, 0.0,
                oc * axis.z * axis.x - axis.y * s,  oc * axis.y * axis.z + axis.x * s,  oc * axis.z * axis.z + c,          0.0,
                0.0,                              0.0,                              0.0,                              1.0);
}

void main() {
    float Time = TextureMat[3].y * 10000.0;
    float mode = vMode;

    vec4 col;
    if (mode < 0.5) {
        col = vec4(0.044, 0.036, 0.063, 1.0);
    } else if (mode < 1.5) {
        col = vec4(0.064, 0.036, 0.063, 1.0);
    } else {
        col = vec4(0.069, 0.025, 0.095, 1.0);
    }

    vec3 dir = normalize(-vOffset);

    for (int i = 0; i < 16; i++) {
        int mult = 16 - i;

        int j = i + 7;
        float rand1 = float(j * j * 4321 + j * 8) * 2.0;
        int k = j + 1;
        float rand2 = float(k * k * k * 239 + k * 37) * 3.6;
        float rand3 = rand1 * 347.4 + rand2 * 63.4;

        vec3 axis = normalize(vec3(sin(rand1), sin(rand2), cos(rand3)));
        vec4 ray = vec4(dir, 0.0) * rotationMatrix(axis, mod(rand3, 2.0 * M_PI));

        float u = 0.5 + atan(ray.z, ray.x) / (2.0 * M_PI);
        float v = 0.5 + asin(ray.y) / M_PI;

        float scale = (float(mult) * 0.5 + 2.75);
        float timeScale = mode > 1.5 ? 0.0001 : 0.00006;
        vec2 tex = vec2(u * scale, (v + Time * timeScale) * scale * 0.6);

        vec4 tcol = texture(Sampler0, tex);
        float fade = 1.0 - smoothstep(0.15, 0.48, abs(v - 0.5));

        float a;
        vec4 mixCol;
        if (mode < 0.5) {
            a = tcol.r * (0.05 + (1.0 / float(mult)) * 0.65) * fade;
            mixCol = vec4(mod(rand1, 29.0) / 29.0 * 0.5 + 0.1,
                          mod(rand2, 35.0) / 35.0 * 0.5 + 0.4,
                          mod(rand1, 17.0) / 17.0 * 0.5 + 0.5, 1.0);
        } else if (mode < 1.5) {
            a = tcol.r * 4.0 * (0.05 + (1.0 / float(mult)) * 0.65) * fade;
            mixCol = vec4(tcol.r, tcol.g, tcol.b, 1.0);
        } else {
            a = tcol.r * (0.15 + 1.0 / float(mult)) * fade;
            mixCol = vec4(mod(rand1, 21.0) / 21.0 * 0.5 + 0.1,
                          mod(rand2, 25.0) / 35.0 * 0.5 + 0.4,
                          mod(rand1, 17.0) / 17.0 * 0.5 + 0.5, 1.0);
        }

        col = col * (1.0 - a) + mixCol * a;
    }

    fragColor = vec4(col.rgb, 1.0);
}
