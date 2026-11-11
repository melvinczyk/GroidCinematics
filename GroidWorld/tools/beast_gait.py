"""Ground speed of a beast's walk or run clip: how fast its planted foot slides back under it (blocks a second at the drawn size), for BeastGait.

    python tools/beast_gait.py um/anjanath animation.anjanath.walk 2.275      # model (under geo/), clip, drawn scale (renderer scale x BeastScale.K)

Poses the model like BeastRig (GeckoLib's sums), samples the clip, takes each foot's lowest stretch of the cycle as its stance and the median speed
there. Gallops (M3H runs) come out noisy: compare the fore and hind feet.
"""
import json, math, os, sys
import numpy as np
A=os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics') + '/'
def num(e):
    try: return float(e)
    except: return 0.0
def vec(e):
    if isinstance(e,list): return np.array([num(x) for x in e[:3]])
    if isinstance(e,dict):
        for k in ('vector','post','pre'):
            if k in e: return vec(e[k])
    f=num(e); return np.array([f,f,f])
def track(e):
    if isinstance(e,dict) and not any(k in e for k in ('vector','post','pre')):
        ks=[]
        for k,v in e.items():
            try: ks.append((float(k),vec(v)))
            except ValueError: pass
        ks.sort(key=lambda x:x[0])
        if ks: return ks
    return [(0.0,vec(e))]
def at(tr,t):
    if t<=tr[0][0] or len(tr)==1: return tr[0][1]
    for i in range(1,len(tr)):
        if t<tr[i][0]:
            k=(t-tr[i-1][0])/max(1e-4,tr[i][0]-tr[i-1][0]); return tr[i-1][1]*(1-k)+tr[i][1]*k
    return tr[-1][1]
def T(v):
    m=np.eye(4); m[:3,3]=v; return m
def R(axis,a):
    c,s=math.cos(a),math.sin(a); m=np.eye(4)
    if axis=='x': m[1,1]=c;m[1,2]=-s;m[2,1]=s;m[2,2]=c
    if axis=='y': m[0,0]=c;m[0,2]=s;m[2,0]=-s;m[2,2]=c
    if axis=='z': m[0,0]=c;m[0,1]=-s;m[1,0]=s;m[1,1]=c
    return m
def load(geo,anim):
    g=json.load(open(A+geo))['minecraft:geometry'][0]
    bones={}
    for b in g['bones']:
        p=vec(b.get('pivot',[0,0,0])); r=vec(b.get('rotation',[0,0,0]))
        bounds=None
        for c in b.get('cubes',[]):
            o=vec(c['origin']); s=vec(c['size'])
            cb=[-(o[0]+s[0])/16,o[1]/16,o[2]/16,-o[0]/16,(o[1]+s[1])/16,(o[2]+s[2])/16]
            if bounds is None: bounds=cb
            else: bounds=[min(bounds[i],cb[i]) for i in range(3)]+[max(bounds[i+3],cb[i+3]) for i in range(3)]
        bones[b['name']]=dict(parent=b.get('parent'),pivot=np.array([-p[0]/16,p[1]/16,p[2]/16]),rot=np.radians([-r[0],-r[1],r[2]]),bounds=bounds)
    anims={}
    for k,a in json.load(open(A+anim))['animations'].items():
        rot={};pos={}
        for bn,ch in a.get('bones',{}).items():
            if 'rotation' in ch:
                tr=track(ch['rotation']); rot[bn]=[(t,np.radians([-v[0],-v[1],v[2]])) for t,v in tr]
            if 'position' in ch: pos[bn]=track(ch['position'])
        anims[k]=(num(a.get('animation_length',0)),rot,pos)
    return bones,anims
def pose(bones,an,bn,t,memo):
    if bn in memo: return memo[bn]
    b=bones[bn]
    m=pose(bones,an,b['parent'],t,memo).copy() if b['parent'] in bones else np.eye(4)
    rot=b['rot'].copy()
    if an:
        if bn in an[1]: rot=rot+at(an[1][bn],t)
        if bn in an[2]:
            p=at(an[2][bn],t); m=m@T([-p[0]/16,p[1]/16,p[2]/16])
    m=m@T(b['pivot'])@R('z',rot[2])@R('y',rot[1])@R('x',rot[0])@T(-b['pivot'])
    memo[bn]=m; return m
def gait(geo,anim,clip,scale):
    bones,anims=load(geo,anim)
    an=anims[clip]; L=an[0]
    miny=min(b['bounds'][1] for b in bones.values() if b['bounds'])
    feet=[n for n,b in bones.items() if b['bounds'] and b['bounds'][1]<miny+0.3]
    N=200; res=[]
    for f in feet:
        b=bones[f]['bounds']; pt=np.array([(b[0]+b[3])/2,b[1],(b[2]+b[5])/2,1])
        P=[]
        for i in range(N+1):
            t=L*i/N; P.append((pose(bones,an,f,t,{})@pt)[:3]*scale)
        P=np.array(P); ys=P[:,1]; lo=ys.min(); hi=ys.max()
        st=ys<lo+max(0.08*scale,0.15*(hi-lo))
        dz=np.diff(P[:,2]); dt=L/N
        v=[dz[i]/dt for i in range(N) if st[i] and st[i+1]]
        span=P[:,2].max()-P[:,2].min()
        res.append((f,round(np.median(v),2) if v else None,round(span,2),round(hi-lo,2),round(100*st.mean())))
    return L,res


if __name__ == '__main__':
    m, clip, scale = sys.argv[1], sys.argv[2], float(sys.argv[3])
    print(gait('geo/' + m + '.geo.json', 'animations/' + m + '.animation.json', clip, scale))
