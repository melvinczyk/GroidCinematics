// Shared continuous-clock crossing: opaque cathedral ribs, bevels, inlays and volumetric edge light.
float hexagon(vec2 p){p=abs(p);return max(p.y,p.x*.8660254+p.y*.5);}
vec2 passageField(vec3 point){
 vec3 p=point;p.xy=rotate(p.z*.027+sin(p.z*.045)*.08)*p.xy;
 float h=hexagon(p.xy),z=abs(mod(p.z+3.,6.)-3.);
 float rib=max(abs(h-3.12)-.22,z-.24);
 float wall=abs(h-3.91)-.055;
 float angle=atan(p.y,p.x),rad=length(p.xy);
 float fin=max(max(abs(rad-3.15)-.58,abs(sin(angle*3.))*rad-.075),z-.58);
 float thorn=max(max(abs(rad-(2.94+.21*sin(p.z*.23)))-.21,abs(sin(angle*3.+.38*sin(p.z*.3)))*rad-.065),abs(mod(p.z+1.5,6.)-3.)-.74);
 fin=min(fin,thorn);
 float d=min(rib,fin);return d<wall?vec2(d,1.):vec2(wall,2.);
}
vec3 passageNormal(vec3 p){vec2 e=vec2(.006,0.);return normalize(vec3(passageField(p+e.xyy).x-passageField(p-e.xyy).x,passageField(p+e.yxy).x-passageField(p-e.yxy).x,passageField(p+e.yyx).x-passageField(p-e.yyx).x));}
vec3 passage(vec2 coord,vec2 resolution,float clock){
 vec2 q=(coord-.5)*vec2(resolution.x/resolution.y,1.)*2.;float time=clock*.45;
 vec3 eye=vec3(sin(time*.57)*.14,cos(time*.42)*.09,time*5.4);
 vec3 ray=normalize(vec3(q,1.48));float travel=.02,glow=0.,material=0.;bool hit=false;vec3 point=eye;
 for(int i=0;i<48;i++){
  point=eye+ray*travel;vec2 field=passageField(point);
  glow+=exp(-abs(field.x)*17.)*exp(-travel*.035)*.012;
  if(field.x<.006){hit=true;material=field.y;break;}
  travel+=max(.012,field.x*.78);if(travel>72.)break;
 }
 float r=length(q),a=atan(q.y,q.x);vec3 color=vec3(.006,.001,.013)+RUBY*exp(-r*4.)*.12;
 if(hit){
  vec3 n=passageNormal(point),local=point;local.xy=rotate(local.z*.027+sin(local.z*.045)*.08)*local.xy;
  float h=hexagon(local.xy),z=abs(mod(local.z+3.,6.)-3.),angle=atan(local.y,local.x);
  vec3 light=normalize(vec3(-local.x,-local.y,9.));float diffuse=.18+.82*max(0.,dot(n,light));
  float grain=fbm(vec2(angle*19.,local.z*2.4));
  float edgeDistance=abs(n.z)>.7?abs(abs(h-3.12)-.22):abs(z-.24);
  float bevel=(1.-smoothstep(.012,.048,edgeDistance))*step(abs(h-3.12),.29)*step(z,.30);
  float glyph=pow(max(0.,sin(angle*43.+floor(local.z/6.)*1.7)),12.)*line(h-3.10,.065)*step(z,.26);
  float seams=line(sin(angle*18.+floor(local.z*.21)*.7),.035)*line(z-.04,.035);
  vec3 stone=mix(vec3(.027,.011,.037),vec3(.09,.035,.047),grain)*diffuse;
  float reflection=pow(max(0.,dot(reflect(-light,n),-ray)),26.);
  color=stone+vec3(1.5,.065,.095)*(bevel*.65+glyph*.62)+RUBY*seams*.6+vec3(.12,.22,.62)*reflection*.3;
  color=mix(color,vec3(.10,.004,.026),1.-exp(-travel*.013));
  if(material>1.5)color*=.72;
 }
 color+=(vec3(.5,.02,.09)+RUBY*.42)*glow;
 float eclipse=line(r-.092,.005),corona=exp(-abs(r-.10)*38.);
 float iris=length(q/vec2(.14,.07)),pupil=length(q/vec2(.008,.049));
 float irisRays=pow(max(0.,sin(a*53.+r*130.-time*.08)),7.);
 color+=vec3(1.7,.06,.12)*line(iris-1.,.035)*.5+RUBY*corona*.6;
 if(iris<1.)color=mix(vec3(.0001,0.,.002),RUBY*(.11+irisRays*.55),smoothstep(.8,1.1,pupil));
 color+=RUBY*eclipse*.08;
 // Dust flies through successive depth shells; its projection changes with distance.
 for(int i=0;i<4;i++){
  float z=2.+fract(float(i)*.25-time*.19)*28.;vec3 p=eye+ray*(z/max(ray.z,.01));
  float dust=pow(noise(p.xy*18.+vec2(floor(p.z*3.)*9.)),34.);
  color+=GOLD*dust*.55*exp(-z*.06);
 }
 return color/(1.+color*.18);
}
vec2 crossingUv(vec2 coord,vec2 resolution,float clock,float veil){
 if(veil<.001||veil>.995)return coord;
 vec2 q=(coord-.5)*vec2(resolution.x/resolution.y,1.)*2.;float a=atan(q.y,q.x),r=length(q);
 float sector=floor((a+PI)*9.),band=floor(r*6.);
 float shard=hash21(vec2(sector,band));float bend=sin(veil*PI)*veil;
 vec2 outward=normalize(q+vec2(.0001));vec2 tangent=vec2(-outward.y,outward.x);
 vec2 displacement=(outward*(.012+shard*.035)+tangent*(shard-.5)*.025)*bend;
 return clamp(coord+displacement,vec2(.001),vec2(.999));
}
vec3 traverse(vec3 world,vec2 coord,vec2 resolution,float clock,float veil){
 vec2 q=(coord-.5)*vec2(resolution.x/resolution.y,1.)*2.;float a=atan(q.y,q.x),r=length(q);
 float cut=(1.-veil)*2.7,tear=(noise(vec2(a*9.,clock*.18))-.5)*.09*(1.-veil);
 tear+=sin(a*6.+r*.5)*.025*sin(veil*PI);
 float coverage=smoothstep(cut-.10,cut+.035,r+tear);coverage=max(coverage,smoothstep(.85,1.,veil));
 vec3 tunnel=passage(coord,resolution,clock);
 float hotEdge=exp(-abs(r+tear-cut)*95.)*(1.-smoothstep(.95,1.,veil));
 float seams=line(sin(a*28.+floor(r*6.)*1.3)*r,.003)*sin(veil*PI)*veil;
 return mix(world,tunnel,coverage)+IVORY*hotEdge*.75+RUBY*hotEdge*.55+GOLD*seams*.13*(1.-coverage);
}
