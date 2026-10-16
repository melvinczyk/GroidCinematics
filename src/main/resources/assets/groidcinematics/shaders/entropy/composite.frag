#version 150
#include "ink.glsl"
#include "traversal.glsl"
in vec2 uv;uniform sampler2D uScene,uEffects,uNearBloom,uFarBloom,uLighting;
uniform vec2 uInvResolution,uResolution;uniform float uVeil,uClock;out vec4 fragColor;
void main(){
 if(uVeil>=.9999){fragColor=vec4(passage(uv,uResolution,uClock),1.);return;}
 vec2 sampleUv=crossingUv(uv,uResolution,uClock,uVeil);
 vec4 scene=texture(uScene,sampleUv),fx=texture(uEffects,sampleUv);vec3 nearGlow=texture(uNearBloom,sampleUv).rgb,farGlow=texture(uFarBloom,sampleUv).rgb;
 // RGB separation belongs only to emissive highlights, never to the camera or world geometry.
 vec2 split=vec2(uInvResolution.x*1.1,0.);vec3 halo=vec3(texture(uNearBloom,uv+split).r,nearGlow.g,texture(uNearBloom,uv-split).b);
 vec3 streak=(texture(uFarBloom,uv+vec2(uInvResolution.x*9.,0)).rgb+texture(uFarBloom,uv-vec2(uInvResolution.x*9.,0)).rgb)*.04;
 vec3 light=texture(uLighting,sampleUv).rgb;
 vec3 emission=fx.rgb/(1.+fx.rgb*.19);
 vec3 world=(scene.rgb+light*(.18+scene.rgb*.8))*(1.-fx.a)+emission+halo*.25+farGlow*.31+streak;
 if(uVeil>.001)world=traverse(world,uv,uResolution,uClock,uVeil);
 fragColor=vec4(world,scene.a);
}
