#version 150
in vec3 aPosition,aNormal;in vec2 aUv;
uniform mat4 uVP;
uniform vec4 uOrigin[32],uU[32],uV[32],uW[32],uParams[32],uExtra[32];
out vec2 vUv;out vec3 vWorld,vLocal,vNormal,vLocalNormal;
flat out vec4 vParams,vExtra;flat out float vSeed;flat out int vKind,vMove,vGem;
void main(){
 int i=gl_InstanceID;vKind=int(uOrigin[i].w+.5);vMove=int(uV[i].w+.5);vGem=vMove>=128?2:vMove>=64?1:0;vMove-=vGem*64;vSeed=uU[i].w;vParams=uParams[i];vExtra=uExtra[i];
 vec3 p=aPosition;float t=vParams.x*.05,seed=fract(vSeed*.01373);
 // Real cylindrical mantle: the disturbance runs along an actual curved surface.
 if(vKind==2||vKind==5||vKind==9||vKind==8||vKind==17||vKind==18){
  float along=(p.y+1.)*.5,angle=atan(p.z,p.x),end=smoothstep(0.,.08,along)*(1.-smoothstep(.92,1.,along));
  float flow=sin(along*35.-t*11.+seed*20.)*.07+sin(angle*5.+along*19.+t*4.)*.045;
  float radius=vKind==2?.34:vKind==5?.12:vKind==9?max(.025,(1.-along)*.68):.44;
  p.xz*=max(.015,radius*(.8+flow));
  if(vKind==18){
   float helix=along*3.14159265*5.-t*2.4+seed*6.;vec2 center=vec2(cos(helix),sin(helix))*.43;
   p.xz=aPosition.xz*.018+center;
  }
  if(vKind==5){p.x+=sin(along*47.+seed*17.)*.25*end;p.z+=cos(along*39.+seed*13.)*.25*end;}
  if(vKind==9){p.x+=sin(along*9.-t*2.+seed)*.15*along;p.z+=cos(along*11.+t*3.)*.14*along;}
  if(vKind==8){p.xz*=.65+.35*sin(along*17.-t*6.+angle*3.);}
 }
 if(vKind==20||vKind==21||vKind==22){
  float along=(p.y+1.)*.5,angle=atan(p.z,p.x),wave=sin(along*17.-t*4.+seed*8.)*.09;
  if(vKind==20)p.xz*=.92+.05*sin(along*13.-t*3.);
  if(vKind==21){p.xz*=.82+wave+.16*sin(angle*7.+along*9.-t*2.);p.xz+=vec2(sin(along*13.-t*3.),cos(along*11.+t*2.))*.08;}
  if(vKind==22){float a=along*9.+seed*6.2831853-t*1.4;float r=.58+.23*sin(along*7.+seed*7.+t);p.xz=vec2(cos(a),sin(a))*r+aPosition.xz*.028;}
 }
 if(vKind==24||vKind==25||vKind==26){float f=sin(p.x*9.+t*2.)*sin(p.y*7.-t*1.3)*sin(p.z*11.+t);p*=1.+f*(vKind==26?.085:.012);}
 vLocal=p;vUv=aUv;vLocalNormal=aNormal;
 vec3 u=uU[i].xyz,v=uV[i].xyz,w=uW[i].xyz;
 vWorld=uOrigin[i].xyz+p.x*u+p.y*v+p.z*w;
 vNormal=normalize(aNormal.x*cross(v,w)+aNormal.y*cross(w,u)+aNormal.z*cross(u,v));
 gl_Position=uVP*vec4(vWorld,1.);
}
