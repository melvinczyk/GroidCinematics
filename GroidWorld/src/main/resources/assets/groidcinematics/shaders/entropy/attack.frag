#version 150
#include "ink.glsl"
#include "palette.glsl"
in vec2 vUv;in vec3 vWorld,vLocal,vNormal,vLocalNormal;
flat in vec4 vParams,vExtra;flat in float vSeed;flat in int vKind,vMove,vGem;
uniform sampler2D uDepth,uFlow;
uniform mat4 uInvVP;uniform vec2 uResolution;uniform int uSolidPass;
out vec4 fragColor;
#include "victory.glsl"
void main(){
 float age=vParams.x,t=age*.05,p=vParams.y,opacity=vParams.z,seed=fract(vSeed*.01373);
 bool solid=vKind==3||vKind==4||vKind==10||vKind==15||vKind==16||vKind==17||vKind==19||vKind==20||vKind==23||vKind==27||vKind==28||vKind==29;
 if((uSolidPass==1)!=(vExtra.w>.5))discard;
 vec3 n=normalize(vNormal),view=normalize(-vWorld);float facing=abs(dot(n,view)),rim=pow(1.-facing,2.4);
 vec2 uv=vUv;vec3 tex=texture(uFlow,uv*vec2(2.1,3.)+vec2(seed,t*-.07)).rgb;
 vec3 fine=texture(uFlow,uv*vec2(7.,14.)+seed).rgb;
 float cracks=smoothstep(.36,.84,tex.g),engraved=smoothstep(.39,.82,fine.b);
 vec3 main=blood(vMove),edge=edgeColor(vMove),hot=vec3(1.,.94,.79),cold=vec3(.10,.42,1.);
 float lambert=.18+.62*max(0.,dot(n,normalize(vec3(-.35,.75,.5))));
 float spec=pow(max(0.,dot(reflect(-normalize(vec3(-.35,.75,.5)),n),view)),42.);
 vec3 color=vec3(0.);float alpha=0.;
 if(vKind==28||vKind==29){
  // Realm stone is quiet and heavy; combat materials retain their own brightness.
  vec3 local=vLocal*vec3(9.,31.,9.);float mineral=fbm(local.xy*.21+local.zy*.13+seed*13.);vec3 rock=vec3(mineral,noise(local.zy*.31+seed),mineral);
  float strata=.94+.06*smoothstep(-.4,.6,sin(local.y*.7+rock.r*4.));
  float vein=(1.-smoothstep(.003,.012,abs(rock.g-.53)))*smoothstep(.57,.68,rock.r);
  color=mix(vec3(.045,.046,.064),vec3(.16,.115,.13),rock.r)*(.55+lambert)*strata;
  color+=vec3(.11,.016,.01)*vein+vec3(.09,.06,.08)*pow(rim,3.);
  color=mix(color,vec3(.18,.039,.045),1.-exp(-length(vWorld)*.0013));
  if(vKind==29){
   float a=atan(vLocal.y,vLocal.x),gap=fract((a+PI)*.95+seed*.3);
   if(gap<.12||gap>.94)discard;
   color+=vec3(.52,.11,.045)*line(length(vLocal.xy)-.9,.005)*step(.91,sin(a*91.));
  }
  alpha=1.;
 }else if(vKind==27){
  float a=atan(vLocal.y,vLocal.x),gap=fract((a+PI)*1.91+seed*.7);
  if(gap<.14||gap>.89)discard;
  float fissure=1.-smoothstep(.009,.027,abs(tex.g-.52));float edge=pow(rim,.75);
  color=mix(vec3(.025,.004,.017),vec3(.10,.025,.035),tex.r)*(.4+lambert)+vec3(.32,.005,.021)*(fissure*.42+edge*.16);
  color+=vec3(.48,.018,.04)*line(length(vLocal.xy)-.9,.005)*step(.87,sin(a*83.+seed));alpha=1.;
 }else if(vKind>=20&&vKind<=26){vec4 material=victoryMaterial(vKind,vLocal,vUv,n,view,age,p,seed);color=material.rgb;alpha=material.a;}else if(vKind==3){
  // Obsidian diamond cross-section, etched fuller, illuminated bevel and small metal guard.
  float fuller=1.-smoothstep(.028,.07,abs(vLocal.x));float bevel=pow(abs(normalize(vLocalNormal).x),2.4);
  float rune=line(abs(vLocal.x)-.16,.009)*step(-.44,vLocal.y)*step(vLocal.y,.52)*(0.35+.65*pow(max(0.,sin(vLocal.y*61.+seed*7.)),14.));
  color=mix(vec3(.055,.009,.027),vec3(.19,.055,.038),lambert)*lambert*(.65+tex.b*.8);
  color*=1.-fuller*.72;color+=main*(bevel*.8+cracks*.18)+edge*(engraved*.23+rune*2.3)+hot*(spec*.85+rim*.5);
  color+=cold*pow(rim,3.)*.23;alpha=1.;
 }else if(vKind==4){
  float flow=texture(uFlow,uv*vec2(3.,2.)+vec2(t*.09,-t*.045)).r;
  float fissure=smoothstep(.66,.88,texture(uFlow,uv*3.+flow*.15).g);
  float underGlass=texture(uFlow,uv*vec2(7.,4.)+vec2(t*.016,-t*.023)).b;
  color=vec3(.014,.003,.018)*(.45+lambert)+main*(rim*2.2+fissure*.75+underGlass*.028)+edge*(pow(rim,3.)*2.+engraved*.022)+hot*spec*.5;
  if(vMove==2)color+=hot*(.18+tex.r*.3)+main*cracks*.7;
  color+=edge*line(sin(uv.y*45.+tex.r*3.-t*2.),.05)*rim*.35;alpha=1.;
 }else if(vKind==2||vKind==5){
  float along=uv.y,end=smoothstep(0.,.04,along)*(1.-smoothstep(.96,1.,along));
  float strand=pow(max(0.,sin(uv.x*PI*12.+uv.y*34.-t*7.+tex.r*4.)),12.);
  float core=pow(facing,22.);color=main*(.16+tex.r*.50)+edge*(strand*1.35+engraved*.12)+hot*core*.85+cold*rim*.13;
  if(vKind==5)color=hot*2.8+edge*strand*2.;alpha=end*(.32+.55*tex.r);
 }else if(vKind==17){color=hot*2.1+edge*engraved*.7;alpha=1.;
 }else if(vKind==18){color=edge*1.7+cold*.2+hot*tex.r*.35;alpha=.78;
 }else if(vKind==0){
  float border=pow(abs(uv.y-.5)*2.,9.);float striae=pow(max(0.,sin(uv.x*270.-t*14.+tex.r*3.)),18.);
  color=main*(.3+tex.r*.6)+edge*(border*1.2+striae*.45)+hot*border*2.6+cold*rim*.18;alpha=.78;
  if(int(vParams.w+.5)==0){color*=.42;alpha*=.55;}
 }else if(vKind==1||vKind==7){
  float r=length(vLocal.xy),a=atan(vLocal.y,vLocal.x),spin=t*.055+seed*PI;
  float ring=line(r-.76,.009)+line(r-.85,.004)+line(r-.53,.003);
  float glyph=pow(max(0.,cos(a*37.+spin)),11.)*line(r-(.66+.025*sin(floor(a*13.)*3.1)),.02);
  float ray=line(sin(a*12.-spin)*r,.011)*smoothstep(.49,.57,r)*(1.-smoothstep(.70,.75,r));
  float etch=engraved*.16+cracks*.12;
  color=vec3(.025,.003,.012)*lambert+main*(ring+etch)+edge*(glyph*1.6+ray*.8)+hot*ring*.6+cold*rim*.09;
  alpha=clamp(.10+ring*.7+glyph*.65+ray*.5,0.,.88);
 }else if(vKind==6||vKind==13){
  float a=atan(vLocal.x,vLocal.y),safe=1.-smoothstep(.39,.43,abs(a));
  float lattice=pow(max(0.,sin(uv.x*PI*80.-t*5.+tex.r*3.)),8.);
  float waveEnergy=vKind==13&&age>=24?1.:vKind==13?.36:1.;
  if(vKind==13&&safe>.97)discard;
  color=(main*(.8+cracks*.9)+edge*lattice*1.8+hot*pow(facing,3.)*1.7)*waveEnergy;
  alpha=vKind==13&&age<24?.66:.72;
 }else if(vKind==8||vKind==9){
  float flame=texture(uFlow,uv*vec2(3.,2.)+vec2(seed,-t*.5)).r;
  float filaments=pow(max(0.,sin(uv.x*PI*18.+uv.y*31.-t*6.+flame*5.)),9.);
  float tip=1.-smoothstep(.65,1.,uv.y);
  color=main*(.5+flame*1.2)+edge*filaments*2.3+hot*pow(facing,7.)*.8;alpha=(.16+flame*.58)*tip;
 }else if(vKind==10){color=main*.5+edge*(.45+engraved*.7)+hot*(rim*.8+spec*1.4);alpha=1.;
 }else if(vKind==11){
  float smoke=texture(uFlow,uv*2.+vec2(t*.04,seed)).r;float edgeFade=smoothstep(.05,.4,facing);
  color=mix(vec3(.055,.009,.027),main*.12,smoke)+edge*rim*.07;alpha=smoothstep(.2,.65,smoke)*edgeFade*.23;
 }else if(vKind==12||vKind==14){
  float x=vLocal.x,y=vLocal.y,end=1.-smoothstep(.96,1.,abs(y));
  float sides=line(abs(x)-.96,.018),chevron=line(abs(fract(y*12.-t*.5)-.5)*.7-abs(x)*.3,.022);
  color=(edge*sides*1.6+main*(chevron*.5+cracks*.2)+vec3(.055,.002,.01))*end;
  alpha=end*(.12+sides*.65+chevron*.12);
 }else if(vKind==16){float ignition=smoothstep(.55,1.2,age);color=mix(vec3(.002,.001,.006),hot*4.+edge*rim*2.,ignition);alpha=1.;
 }else if(vKind==19){float crust=smoothstep(.35,.72,tex.r);color=mix(vec3(.06,.012,.009),vec3(1.6,.22,.018),crust)+GOLD*cracks*.8+hot*pow(cracks,4.)*.55;alpha=1.;
 }else if(vKind==15){color=vec3(.025,.012,.02)*lambert+main*cracks*.7+edge*engraved*.16;alpha=1.;}
 // The rasterized mesh owns its curved surface and actual depth; no billboard sphere approximation.
 float sceneDepth=texture(uDepth,gl_FragCoord.xy/uResolution).r;
 if(gl_FragCoord.z>sceneDepth+.000002)discard;
 float soft=1.;if(!solid&&sceneDepth<.999999){
  vec2 screen=gl_FragCoord.xy/uResolution;vec4 point=uInvVP*vec4(screen*2.-1.,sceneDepth*2.-1.,1.);
  soft=clamp((length(point.xyz/point.w)-length(vWorld))/.18,0.,1.);
 }
 color=max(color,vec3(0.));
 // GROID: his second shape's workings in the colours of gem dust (Apotheosis's: indigo, periwinkle, blush, pale pink), the brightness kept
 if(vGem==1){float L=dot(color,vec3(.3,.59,.11));
  vec3 g=mix(vec3(.11,.10,.47),vec3(.35,.34,.69),smoothstep(0.,.35,L));g=mix(g,vec3(.54,.51,.76),smoothstep(.35,.8,L));
  g=mix(g,vec3(.83,.65,.64),smoothstep(.8,1.6,L));g=mix(g,vec3(1.,.89,.93),smoothstep(1.6,3.,L));
  color=g*(L/max(.001,dot(g,vec3(.3,.59,.11))));}
 // GROID: the Divine Chariot's workings (vGem 2: Azazel's, on Paimon's meshes) in his gold, the brightness kept
 else if(vGem==2){float L=dot(color,vec3(.3,.59,.11));
  vec3 g=mix(vec3(.20,.07,.01),vec3(.62,.30,.03),smoothstep(0.,.35,L));g=mix(g,vec3(1.,.66,.16),smoothstep(.35,.9,L));
  g=mix(g,vec3(1.,.84,.42),smoothstep(.9,1.7,L));g=mix(g,vec3(1.,.97,.82),smoothstep(1.7,3.,L));
  color=g*(L/max(.001,dot(g,vec3(.3,.59,.11))));}
 alpha=clamp(alpha*opacity*soft,0.,1.);color=max(color,vec3(0.));
 if(alpha<.001&&dot(color,color)<.00001)discard;
 fragColor=vec4(color*alpha,alpha);
}
