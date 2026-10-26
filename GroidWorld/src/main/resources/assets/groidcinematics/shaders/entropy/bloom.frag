#version 150
in vec2 uv;
uniform sampler2D uInput,uRealmColor;
uniform int uRealmGlow;
uniform vec2 uStep;
uniform int uPrefilter;
out vec4 fragColor;
vec3 sampleGlow(vec2 at){
 vec3 c=texture(uInput,at).rgb;
 if(uPrefilter==1){float v=max(c.r,max(c.g,c.b));c*=smoothstep(.65,1.35,v);
  if(uRealmGlow==1){vec3 world=texture(uRealmColor,at).rgb;float brightness=max(world.r,max(world.g,world.b));c+=world*smoothstep(.95,1.8,brightness)*.45;}
 }
 return c;
}
void main(){
    vec3 c=sampleGlow(uv)*.25;
    c+=(sampleGlow(uv+uStep*vec2(-1,-1))+sampleGlow(uv+uStep*vec2(1,-1))+sampleGlow(uv+uStep*vec2(-1,1))+sampleGlow(uv+uStep*vec2(1,1)))*.125;
    c+=(sampleGlow(uv+uStep*vec2(-2,0))+sampleGlow(uv+uStep*vec2(2,0))+sampleGlow(uv+uStep*vec2(0,-2))+sampleGlow(uv+uStep*vec2(0,2)))*.0625;
    fragColor=vec4(c,0.);
}
