#version 150
#include "ink.glsl"
#include "traversal.glsl"
in vec2 uv;uniform float uTime;uniform vec2 uResolution;out vec4 fragColor;
void main(){fragColor=vec4(passage(uv,uResolution,uTime),1.);}
