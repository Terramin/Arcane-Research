#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;

layout(location = 0) out vec3 vOffset;
layout(location = 1) out float vMode;

void main() {
    vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
    vOffset = transpose(mat3(ModelViewMat)) * viewPos.xyz;
    vMode = Color.r;
    gl_Position = ProjMat * viewPos;
}
