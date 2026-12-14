#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 vOffset;
out float vMode;

void main() {
    vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
    // The original shader worked in view space and then rotated the ray back
    // by the camera yaw/pitch. The inverse camera rotation does that in one
    // step, which keeps the star sphere fixed in the world.
    vOffset = transpose(mat3(ModelViewMat)) * viewPos.xyz;
    // Variant selector written by the block entity renderer as vertex red.
    vMode = Color.r;
    gl_Position = ProjMat * viewPos;
}
