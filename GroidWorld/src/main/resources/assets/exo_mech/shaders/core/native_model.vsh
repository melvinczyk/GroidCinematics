#version 150
in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 NormalMatrix;
uniform sampler2D Sampler2;
uniform vec2 PackedLight;
uniform float Emissive;
out vec2 texCoord0;
out vec4 vertexColor;
out float vertexDistance;
void main() {
    vec4 view = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * view;
    vertexDistance = length(view.xyz);
    texCoord0 = UV0;
    vec3 n = normalize(NormalMatrix * Normal);
    float shade = 0.65 + 0.25 * max(0.0, dot(n, normalize(vec3(0.3, 1.0, 0.5)))) + 0.1 * max(0.0, dot(n, normalize(vec3(-0.5, 0.3, -1.0))));
    vec3 light = texture(Sampler2, clamp(PackedLight + vec2(0.03125), vec2(0.03125), vec2(0.96875))).rgb;
    vertexColor = Color * vec4(mix(light * shade, vec3(1.0), Emissive), 1.0);
}
