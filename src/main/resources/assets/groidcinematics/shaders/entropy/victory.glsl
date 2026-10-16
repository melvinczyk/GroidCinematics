// Adapted from the supplied GoldenExcaliburScene/world.frag: crimson core,
// dark fractured shell, striped mantle, traveling filaments and contour shock.
vec3 fallenHeat(float heat){
 vec3 ink=vec3(.008,.0007,.003),red=vec3(1.9,.006,.032),scarlet=vec3(4.2,.09,.065),hot=vec3(8.,3.6,2.5);
 return heat<.32?mix(ink,red,smoothstep(.02,.32,heat)):heat<.77?mix(red,scarlet,smoothstep(.32,.77,heat)):mix(scarlet,hot,smoothstep(.77,1.,heat));
}
float victoryField(vec3 p){vec3 w=pow(abs(normalize(p+vec3(.001))),vec3(3.));w/=max(.001,w.x+w.y+w.z);
 return dot(vec3(texture(uFlow,p.yz*.35).r,texture(uFlow,p.xz*.35).g,texture(uFlow,p.xy*.35).b),w);}
vec4 victoryMaterial(int kind,vec3 p,vec2 uv,vec3 n,vec3 view,float age,float power,float seed){
 float time=floor(age*1.25)/25.,facing=abs(dot(n,view)),rim=pow(1.-facing,2.5),alpha=1.;vec3 color=vec3(0.);
 if(kind==20){float notch=pow(max(0.,sin(uv.x*PI*6.+sin(uv.y*7.-time*2.)*.12)),20.);color=mix(fallenHeat(.98),fallenHeat(.19),notch*.7);}
 else if(kind==21){
  vec2 q=vec2(uv.x*3.+.04*sin(uv.y*8.),uv.y*.84-time*.42);float f=texture(uFlow,q).r,g=texture(uFlow,q*vec2(1.7,2.5)+vec2(f*.15,-time*.12)).g;
  float tongue=.73*f+.27*g,ribbon=.5+.5*sin(uv.x*PI*10.+f*5.-uv.y*3.);
  alpha=smoothstep(.27,.38,tongue)*(1.-smoothstep(.94,1.,uv.y));color=fallenHeat(.21+.49*smoothstep(.39,.60,tongue)+.17*step(.79,ribbon));
 }else if(kind==22){float cut=pow(abs(sin(uv.x*PI*2.)),8.);float f=texture(uFlow,vec2(uv.y*4.-time*1.9,uv.x*1.2)).r;alpha=smoothstep(.23,.46,f)*(.23+.75*cut);color=mix(fallenHeat(.08),fallenHeat(.96),step(.54,f));
 }else{
  float f=victoryField(p*1.7+vec3(seed*.03,-time*.13,0.));float g=victoryField(p*3.6+f*.3-vec3(0.,time*.2,0.));
  float patches=smoothstep(.48,.57,f+.13*g);
  if(kind==23){float radial=sqrt(max(0.,1.-facing*facing));color=mix(vec3(9.,3.2,2.),vec3(3.,.015,.04),smoothstep(.25,.95,radial));color+=fallenHeat(.93)*pow(1.-radial,5.)*.23;}
  else if(kind==24){float seams=1.-smoothstep(.008,.025,abs(f+.13*g-.53)),vein=1.-smoothstep(.004,.014,abs(g+.08*f-.49));
   alpha=clamp(.74+.14*patches+.08*rim,.64,.96);color=mix(vec3(.007,.0006,.003),vec3(.055,.002,.008),patches);
   color+=fallenHeat(.65)*(seams*.21+rim*.65)+fallenHeat(.91)*vein*(.03+.15*power);
   color+=fallenHeat(.68)*pow(max(0.,1.-abs(p.y+.26)),18.)*(.14+power*.2);
  }else if(kind==25){float warp=fbm(p.xy*3.1+vec2(p.z*2.,time*.12));float wave=.5+.5*sin(p.y*6.+warp*9.-time*1.7);alpha=pow(rim,2.3)*(.30+.70*wave);color=fallenHeat(.66)+fallenHeat(.90)*pow(patches,5.)*.07;}
  else{float wisps=fbm(p.xz*3.8+vec2(time*.10,p.y*1.7))*.55+fbm(p.xy*4.6+vec2(p.z*1.3,-time*.17))*.45;
   float fire=smoothstep(.30,.75,wisps),seam=1.-smoothstep(.008,.045,abs(wisps+f*.18-.60));
   alpha=(.22+.62*fire)*(.48+.52*pow(rim,.7));color=mix(vec3(.055,.0006,.007),fallenHeat(.67),fire)+fallenHeat(.93)*seam*.21;
  }
 }
 return vec4(color,alpha);
}
