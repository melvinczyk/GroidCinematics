const float PI=3.14159265359;
const vec3 RUBY=vec3(1.0,.015,.075);
const vec3 GOLD=vec3(1.0,.49,.075);
const vec3 IVORY=vec3(1.0,.91,.66);
float hash21(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash21(i),hash21(i+vec2(1,0)),f.x),mix(hash21(i+vec2(0,1)),hash21(i+1.),f.x),f.y);}
float fbm(vec2 p){return noise(p)*.57+noise(p*2.04+8.3)*.29+noise(p*4.12-7.1)*.14;}
float line(float d,float w){float aa=max(fwidth(d),.001);return 1.-smoothstep(w,w+aa,abs(d));}
float disk(vec2 p,float r){return 1.-smoothstep(r-fwidth(length(p)),r+fwidth(length(p)),length(p));}
float segmentDistance(vec2 p,vec2 a,vec2 b){vec2 ab=b-a;return length(p-a-ab*clamp(dot(p-a,ab)/max(.0001,dot(ab,ab)),0.,1.));}
float box(vec2 p,vec2 b){vec2 q=abs(p)-b;return length(max(q,0.))+min(max(q.x,q.y),0.);}
mat2 rotate(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
float triangle(vec2 p,float width,float tip){return max(abs(p.x)-width*clamp((tip-p.y)/(tip+1.),0.,1.),abs(p.y)-tip);}
vec3 hot(float v){return mix(RUBY,GOLD,smoothstep(.1,.8,v))+IVORY*pow(max(v,0.),5.)*.5;}
