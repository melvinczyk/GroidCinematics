#version 150

in vec3 Position;
in vec4 Color;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec3 skyDirection;
out vec4 vertexColor;

void main() {
    skyDirection = Position;
    vertexColor = Color;
    vec4 clip = ProjMat * ModelViewMat * vec4(Position, 1.0);
    // 固定到远平面，不随低视距被裁掉，也不覆盖任何已经写入深度的地形。
    gl_Position = vec4(clip.xy, clip.w * 0.999999, clip.w);
}
