#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:projection.glsl>
#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;
layout(location = 5) in vec3 Normal;

layout(location = 0) out vec4 vertexColor;
layout(location = 1) out float vBand;
layout(location = 2) out float vSlice;
layout(location = 3) out float vAmount;
layout(location = 4) out float vTime;

void main() {
    uint amountBits = uint(UV1.x) & 0xFFFFu;
    uint timeBits = (uint(UV2.y) << 16) | (uint(UV2.x) & 0xFFFFu);
    float glitchAmount = float(amountBits) / 65535.0;
    float glitchTime = float(timeBits) / 1000.0;
    float slice = floor(Position.y * 9.0 - glitchTime * 5.0);
    float h = fract(sin(slice * 91.1734) * 43758.5453);
    float gate = step(1.0 - glitchAmount * 0.8, h);
    vec3 pos = Position;
    pos.x += gate * (h - 0.5) * 0.55 * glitchAmount;
    pos.z += gate * (fract(h * 7.31) - 0.5) * 0.35 * glitchAmount;
    pos.y += gate * (fract(h * 3.77) - 0.5) * 0.08 * glitchAmount;
    pos += Normal * 0.006;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);
    vertexColor = Color;
    vBand = fract(Position.y * 2.5 - glitchTime * 3.0);
    vSlice = h;
    vAmount = glitchAmount;
    vTime = glitchTime;
}
