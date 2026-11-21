"""Where every pack mob was meant to live: biome modifiers, worldgen biome spawners, structure spawn overrides and the entity ids inside structure .nbt files, for every pack jar.

  python tools/foe_spawns.py     (from GroidWorld/) -> tools/.cache/foe_audit/spawns.json (read by tools/foe_research.py)
"""
import zipfile,glob,json,re,os,gzip,io,sys
from collections import defaultdict
PACK='C:/Users/Nick/curseforge/minecraft/Instances/Groid Pack OG/mods'
TEST='C:/Users/Nick/curseforge/minecraft/Instances/Test modpack/mods'
jars=sorted(glob.glob(PACK+'/*.jar'))+[TEST+'/specialmobs-1.20.1-4.1.25.jar']+glob.glob(TEST+'/mebahel-creatures-*.jar')
bio=defaultdict(set); struct=defaultdict(set); nbt=defaultdict(set)
idre=re.compile(rb'([a-z0-9_]{3,30}:[a-z0-9_]{3,40})')
def short(b):
    if isinstance(b,list): return ','.join(short(x) for x in b)
    return str(b).replace('minecraft:','').replace('forge:','f:')
for j in jars:
    try: z=zipfile.ZipFile(j)
    except Exception: continue
    for n in z.namelist():
        try:
            if re.search(r'data/[^/]+/forge/biome_modifier/.*\.json$',n):
                d=json.loads(z.read(n))
                if 'spawn' in str(d.get('type','')):
                    sp=d.get('spawners',[]); sp=sp if isinstance(sp,list) else [sp]
                    for s in sp: bio[s.get('type')].add(short(d.get('biomes'))+' w%s'%s.get('weight'))
            elif re.search(r'data/[^/]+/worldgen/biome/.*\.json$',n):
                d=json.loads(z.read(n)); b=n.split('/')[1]+':'+os.path.basename(n)[:-5]
                for cat,lst in d.get('spawners',{}).items():
                    for s in lst: bio[s.get('type')].add(b+' w%s'%s.get('weight'))
            elif re.search(r'data/[^/]+/worldgen/structure/.*\.json$',n):
                d=json.loads(z.read(n)); b=n.split('/')[1]+':'+os.path.basename(n)[:-5]
                for cat,o in (d.get('spawn_overrides') or {}).items():
                    for s in o.get('spawns',[]): struct[s.get('type')].add(b)
            elif n.endswith('.nbt') and '/structures/' in n:
                raw=z.read(n)
                try: raw=gzip.decompress(raw)
                except Exception: pass
                if b'EntityTag' not in raw and b'SpawnData' not in raw and b'entities' not in raw: continue
                top=n.split('/structures/')[1].split('/')[0]
                for m in set(idre.findall(raw)):
                    nbt[m.decode()].add(n.split('/')[1]+':'+top.replace('.nbt',''))
        except Exception as e: pass
r=json.load(open('tools/.cache/foe_audit/audit.json')); ids={x['id'] for x in r}
out={}
for i in sorted(ids|set(bio)|set(struct)):
    if i is None: continue
    e={}
    if bio.get(i): e['biomes']=sorted(bio[i])
    if struct.get(i): e['struct']=sorted(struct[i])
    if i in nbt and i in ids: e['nbt']=sorted(nbt[i])[:12]
    if e: out[i]=e
json.dump(out,open('tools/.cache/foe_audit/spawns.json','w'),indent=0)
print(len(out),'entities with spawn data', sum(1 for v in out.values() if 'biomes' in v), sum(1 for v in out.values() if 'struct' in v), sum(1 for v in out.values() if 'nbt' in v))
