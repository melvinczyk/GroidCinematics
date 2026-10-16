#version 150
in vec2 uv;uniform sampler2D uDepth;uniform mat4 uInvVP;
uniform vec4 uLights[32],uColors[32];uniform int uCount;out vec4 fragColor;
void main(){
 float depth=texture(uDepth,uv).r;if(depth>.999999){fragColor=vec4(0.);return;}
 vec4 h=uInvVP*vec4(uv*2.-1.,depth*2.-1.,1.);vec3 point=h.xyz/h.w;
 vec3 n=normalize(cross(dFdx(point),dFdy(point)));if(dot(n,-point)<0.)n=-n;vec3 light=vec3(0.);
 for(int i=0;i<32;i++){if(i>=uCount)break;vec3 delta=uLights[i].xyz-point;float r=uLights[i].w,d=length(delta),fall=max(0.,1.-d/r);fall*=fall;
  float lambert=.22+.78*max(0.,dot(n,delta/max(d,.01)));light+=uColors[i].rgb*fall*lambert*.65;
 }
 fragColor=vec4(light,0.);
}
