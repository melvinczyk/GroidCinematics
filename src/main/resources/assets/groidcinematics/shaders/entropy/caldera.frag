#version 150
#include "ink.glsl"
in vec2 uv;uniform sampler2D uScene,uDepth,uFlow,uBasalt;uniform mat4 uInvVP,uVP;
uniform vec3 uCamera;uniform float uTime;uniform int uRealm;out vec4 fragColor;
// All terrain coordinates are relative to the encounter cell, never to the eye.
vec2 volcanoCenter(int i){float a=float(i)*2.3999632+.5;return vec2(cos(a),sin(a))*(222.+float(i%3)*43.);}
float volcanicHeight(vec2 p){
 float r=length(p);if(r<104.)return 0.;
 float a=atan(p.y,p.x),n=fbm(p*.021);
 float basin=-23.+n*5.;
 float wall=smoothstep(164.,240.,r)*(29.+32.*fbm(p*.014));
 float ridges=pow(max(0.,1.-abs(noise(p*.012+17.)*2.-1.)),3.)*42.*smoothstep(220.,340.,r);
 float height=basin+wall+ridges;
 for(int i=0;i<6;i++){
  vec2 local=p-volcanoCenter(i);float d=length(local),angle=atan(local.y,local.x);
  float size=86.+float(i%3)*17.,peak=99.+float(i%3)*28.;
  if(d>size*1.45)continue;
  float eroded=d*(1.+.13*sin(angle*5.+float(i))+.05*sin(angle*13.+d*.04));
  float flank=pow(max(0.,1.-eroded/size),1.55);
  float shoulders=pow(max(0.,sin(angle*9.+float(i))),4.)*sin(clamp(d/size,0.,1.)*PI)*12.;
  float mountain=-18.+peak*min(.85,flank)+shoulders-27.*exp(-d*d/105.);
  mountain+=fbm(p*.064)*1.2+sin(mountain*.34+n*3.)*.35;
  height=max(height,mountain);
 }
 // The arena is a level obsidian shelf, with a visible cliff into the caldera.
 return mix(0.,height,smoothstep(104.,121.,r));
}
// A Voronoi edge distance makes broken crust plates instead of uniform stripes.
vec2 crustCell(vec2 p){
 vec2 cell=floor(p),f=fract(p);float first=10.,second=10.,id=0.;
 for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){
  vec2 o=vec2(x,y),h=vec2(hash21(cell+o),hash21(cell+o+57.3));
  float d=length(o+.18+h*.64-f);
  if(d<first){second=first;first=d;id=h.x;}else second=min(second,d);
 }
 return vec2(second-first,id);
}
vec3 sky(vec3 ray){
 float haze=exp(-abs(ray.y)*4.2);
 vec3 color=mix(vec3(.017,.022,.038),vec3(.29,.051,.045),haze);
 vec3 sun=normalize(vec3(.16,.36,-.92)),right=normalize(cross(sun,vec3(0,1,0))),up=cross(right,sun);
 vec2 q=vec2(dot(ray,right),dot(ray,up));float front=smoothstep(.4,.75,dot(ray,sun));
 float r=length(q),a=atan(q.y,q.x),radius=.178;
 float cloud=fbm(q*15.+vec2(uTime*.006,0.));
 float nebula=pow(fbm(q*7.+vec2(uTime*.003,0.)),3.);
 float aura=exp(-r*r*9.);color+=vec3(.42,.024,.034)*aura*front;
 // A tilted river of light passes behind the black disk. Unequal stream speeds
 // and bright knots borrow the visual rhythm of an accretion disk, not GR physics.
 vec2 diskQ=rotate(-.13)*q;float elliptical=length(diskQ/vec2(.48,.055));
 float swirl=atan(diskQ.y*.48,diskQ.x*.055);
 float stream=pow(clamp(fbm(vec2(swirl*14.-uTime*.06,elliptical*78.+swirl*1.5))*1.4,0.,1.),3.);
 float band=exp(-abs(elliptical-1.)*9.)+exp(-abs(elliptical-.83)*23.)*.5;
 float knots=.35+.65*fbm(vec2(atan(diskQ.y*.48,diskQ.x*.055)*6.+uTime*.055,elliptical*11.));
 color+=vec3(1.9,.37,.14)*band*(.18+stream*.36)*knots*front;
 // Corona: a single strong silhouette, finely combed radial streamers and
 // luminous turbulent seams. The center stays black, with no flat eye decal.
 float warped=r-radius+(cloud-.5)*.004;
 float ring=exp(-abs(warped)*800.);
 float threads=pow(.5+.5*sin(a*123.+noise(vec2(a*11.,r*27.-uTime*.02))*9.),10.);
 float corona=exp(-max(0.,r-radius)*63.)*smoothstep(radius-.002,radius+.009,r);
 color+=front*(vec3(3.6,1.25,.51)*ring+vec3(1.18,.075,.035)*corona*(.12+threads*.35));
 color+=vec3(.30,.036,.045)*nebula*exp(-abs(r-.31)*8.)*front;
 float rimMask=smoothstep(radius-.004,radius+.001,r);
 color=mix(vec3(.0025,.003,.008)+vec3(.005,.001,.003)*cloud,color,mix(1.,rimMask,front));
 // A broken, very fine outer orbit anchors the scale without filling the sky.
 float orbit=line(r-.276,.00065)*smoothstep(.25,.65,sin(a*3.+.4));
 color+=vec3(.35,.105,.07)*orbit*front*.12;
 float stars=pow(noise(ray.xz/max(.18,abs(ray.y))*170.),46.)*smoothstep(.2,.7,ray.y);
 color+=vec3(.33,.26,.24)*stars;
 float wisps=pow(fbm(ray.xz*7.+vec2(ray.y*6.,uTime*.002)),4.);
 color+=vec3(.09,.025,.055)*wisps*smoothstep(.12,.9,ray.y);
 return color;
}
float cloudDensity(vec3 p){
 float height=smoothstep(105.,132.,p.y)*(1.-smoothstep(211.,260.,p.y));
 float eye=smoothstep(95.,210.,length(p.xz));
 vec2 xz=rotate(uTime*.001)*p.xz*.011,wind=vec2(uTime*.004,-uTime*.001);
 float broad=fbm(xz*.43+wind*.4),billow=noise(p.xy*.012+vec2(p.z*.004)+wind);
 float detail=textureLod(uFlow,xz*.6+vec2(p.y*.002)+wind,3.).r;
 return smoothstep(.36,.62,broad*.68+billow*.25+detail*.07)*height*eye;
}
vec3 storm(vec3 ray,float visibleDistance,vec3 behind){
 float begin=0.,end=visibleDistance;
 if(abs(ray.y)<.001){if(uCamera.y<105.||uCamera.y>260.)return behind;}
 else{float low=(105.-uCamera.y)/ray.y,high=(260.-uCamera.y)/ray.y;begin=max(0.,min(low,high));end=min(end,max(low,high));}
 end=min(end,1100.);if(end<=begin)return behind;
 float stepLength=(end-begin)/16.,transmission=1.;vec3 scattering=vec3(0.);
 vec3 sun=normalize(vec3(.16,.36,-.92));float silver=pow(max(0.,dot(ray,sun)),18.);
 for(int i=0;i<16;i++){
  float distance=begin+(float(i)+.5)*stepLength;vec3 point=uCamera+ray*distance;
  float density=cloudDensity(point),shadow=cloudDensity(point+sun*16.);
  float light=.16+.84*exp(-shadow*3.1);
  vec3 tint=mix(vec3(.018,.020,.032),vec3(.24,.095,.095),light)+vec3(.76,.22,.105)*silver*.6;
  float opacity=1.-exp(-density*stepLength*.007);
  float silhouette=1.-.85*(1.-smoothstep(.16,.20,length(ray-sun)));
  scattering+=transmission*opacity*tint*silhouette;transmission*=1.-opacity;
  if(transmission<.02)break;
 }
 return behind*transmission+scattering;
}
vec3 terrain(vec3 point,vec3 ray,float distance){
 vec2 p=point.xz;float r=length(p);vec3 flow=texture(uBasalt,p*.021).rgb,grain=texture(uBasalt,p*.19).rgb;
 vec3 normal=normalize(vec3(volcanicHeight(p-vec2(.35,0))-volcanicHeight(p+vec2(.35,0)),.70,volcanicHeight(p-vec2(0,.35))-volcanicHeight(p+vec2(0,.35))));
 float light=.33+.67*max(0.,dot(normal,normalize(vec3(.16,.65,-.73))));
 vec2 cell=crustCell(p*.29);float seam=1.-smoothstep(.007,.025,cell.x);
 vec3 weights=pow(abs(normal),vec3(4.));weights/=max(.001,weights.x+weights.y+weights.z);
 flow=texture(uBasalt,point.yz*.021).rgb*weights.x+flow*weights.y+texture(uBasalt,point.xy*.021).rgb*weights.z;
 float strata=.96+.04*smoothstep(.1,.8,sin(point.y*1.35+flow.r*3.));
 vec3 basalt=mix(vec3(.042,.044,.061),vec3(.17,.139,.151),flow.r)*light*strata;
 basalt*=1.-seam*.32;basalt+=grain.b*.012;basalt*=.75+grain.r*.50;
 // Down-dropped lake: moving crust rafts, narrow incandescent sutures, flow fronts.
 vec2 moltenCell=crustCell(p*.075+vec2(uTime*.002,-uTime*.001));
 float hotSeam=(1.-smoothstep(.003,.056,moltenCell.x))*(.63+.37*noise(p*.17+uTime*.01));
 float mantle=.5+.5*sin(p.x*.13+p.y*.09+flow.r*5.-uTime*.25);
 vec3 lava=mix(vec3(.12,.021,.018),vec3(2.5,.40,.06),hotSeam);
 lava+=vec3(.65,.05,.008)*pow(mantle,5.)*(.25+hotSeam);
 float lake=smoothstep(116.,128.,r)*(1.-smoothstep(-15.,-9.,point.y));
 float channel=lake;
 for(int i=0;i<6;i++){
  vec2 local=p-volcanoCenter(i);float d=length(local),a=atan(local.y,local.x);
  float crater=1.-smoothstep(7.,12.,d);
  float path=sin(a*2.+point.y*.022+fbm(local*.022)*1.4+float(i)*1.7);
  float width=mix(.055,.018,smoothstep(5.,95.,point.y));
  float river=(1.-smoothstep(width,width+.022,abs(path)))*smoothstep(12.,21.,d)*(1.-smoothstep(83.,99.,d))*smoothstep(3.,15.,point.y);
  channel=max(channel,max(crater,river));
 }
 vec3 color=mix(basalt,lava,channel);
 // Gentle molten bounce exposes the cliff faces, not the entire fight floor.
 color+=vec3(.32,.035,.013)*smoothstep(95.,130.,r)*exp(-max(point.y,0.)*.035)*(1.-channel);
 vec3 micro=normalize(normal+vec3((grain.r-.5)*.085,0.,(grain.b-.5)*.085));
 vec3 reflection=reflect(ray,micro),sun=normalize(vec3(.16,.36,-.92));
 float fresnel=.03+.24*pow(1.-max(0.,dot(-ray,micro)),5.);
 float sheen=exp(-abs(length(reflection-sun)-.178)*19.);
 color+=vec3(.84,.17,.065)*sheen*fresnel+vec3(.045,.05,.08)*fresnel;
 // Worn basalt slabs and hairline gold funerary inlays; no glowing grid.
 float a=atan(p.y,p.x),rim=line(r-64.,.045)*step(-.28,sin(a*16.));
 float worn=texture(uFlow,p*.12).b;
 float etch=line(r-58.,.025)*smoothstep(.35,.7,worn);
 float flagstone=line(mod(r+4.,8.)-4.,.03)*smoothstep(38.,54.,r)*(1.-smoothstep(63.,68.,r));
 color+=vec3(.66,.18,.09)*(rim*.35+etch*.09)+vec3(.12,.08,.06)*flagstone;
 // Air perspective separates successive mountain ranges; low mist catches lava light.
 float fog=1.-exp(-distance*.0016);vec3 air=vec3(.18,.041,.049);
 color=mix(color,air,fog);
 float lowMist=exp(-max(point.y,0.)*.075)*(1.-exp(-distance*.0009));
 color+=vec3(.16,.028,.017)*lowMist;
 return color;
}
void main(){
 vec4 original=texture(uScene,uv);vec3 color=original.rgb;float depth=texture(uDepth,uv).r;gl_FragDepth=depth;
 if(uRealm==1){
  vec4 v=uInvVP*vec4(uv*2.-1.,1.,1.);vec3 ray=normalize(v.xyz/v.w);
  vec4 object4=uInvVP*vec4(uv*2.-1.,depth*2.-1.,1.);float objectDistance=depth>.999999?1e6:length(object4.xyz/object4.w);
  float travel=.1;bool hit=false;vec3 point=uCamera;
  float horizontal=dot(ray.xz,ray.xz),inside=dot(uCamera.xz,uCamera.xz)-104.*104.;
  if(horizontal>.00001&&inside<0.){float b=dot(uCamera.xz,ray.xz);travel=max(.1,(-b+sqrt(max(0.,b*b-horizontal*inside)))/horizontal-.25);}
  float previous=travel;
  for(int i=0;i<80;i++){
   point=uCamera+ray*travel;float h=point.y-volcanicHeight(point.xz);
   if(h<.06){hit=true;break;}previous=travel;travel+=max(.55,min(24.,h*.28));if(travel>1450.)break;
  }
  if(hit){for(int i=0;i<8;i++){float mid=(previous+travel)*.5;vec3 p=uCamera+ray*mid;if(p.y<volcanicHeight(p.xz))travel=mid;else previous=mid;}point=uCamera+ray*travel;}
  if(ray.y<-.00001){float d=-uCamera.y/ray.y;vec3 floor=uCamera+ray*d;if(d>0.&&length(floor.xz)<104.&&(!hit||d<travel)){point=floor;travel=d;hit=true;}}
  if(hit&&travel<objectDistance-.02){
   color=terrain(point,ray,travel);vec4 clip=uVP*vec4(point-uCamera,1.);gl_FragDepth=clamp(clip.z/clip.w*.5+.5,0.,1.);
  }else if(depth>.999999)color=sky(ray);
  float visibleDistance=hit?min(travel,objectDistance):objectDistance;
  color=storm(ray,visibleDistance,color);
 }
 fragColor=vec4(max(color,vec3(0.)),original.a);
}
