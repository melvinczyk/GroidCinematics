#version 150
#moj_import <fog.glsl>
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float HitFlash;
in vec2 texCoord0;
in vec4 vertexColor;
in float vertexDistance;
out vec4 fragColor;
void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < 0.1) discard;
    color.rgb = mix(color.rgb, vec3(1.0, 0.82, 0.62), clamp(HitFlash * 0.6, 0.0, 0.6));
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
