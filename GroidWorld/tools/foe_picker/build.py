#!/usr/bin/env python3
"""Builds the Delve foe picker's data: every hostile, non-boss mob in the pack, Groid World's own ports and Special Mobs, each as Bedrock
geometry plus its skin, for the picker page (index.html) to draw with three.js. The owner ticks which Delve sets each one lives in.

  python tools/foe_picker/build.py            (from GroidWorld/; Blockbench with its MCP plugin and CEM Template Loader open on :3000)

Where a mob's model comes from, in order:
  1. its mod's GeckoLib/Bedrock geo file (matched by name);
  2. its Java model (a LayerDefinition in createBodyLayer), converted from bytecode by tools/java_model_geo.py;
  3. a vanilla body (zombie, skeleton, creeper, spider...) from Blockbench's CEM templates, exported as Bedrock geo once per body.
Hostile: registered with MobCategory.MONSTER (read from the registry bytecode, or Groid World's source). Bosses and minibosses (the Groid Tags
datapack's groid:all_bosses) are left out. Output: tools/.cache/foe_picker/ (gitignored: third-party art), one bundle per mod.
"""
import base64, glob, io, json, os, re, subprocess, sys, zipfile
from collections import defaultdict

HERE = os.path.dirname(os.path.abspath(__file__))
GW = os.path.normpath(os.path.join(HERE, '..', '..'))
sys.path.insert(0, os.path.join(GW, 'tools'))
OUT = os.path.join(GW, 'tools', '.cache', 'foe_picker')
PACK = r'C:\Users\Nick\curseforge\minecraft\Instances\Groid Pack OG'
EXTRA = [r'C:\Users\Nick\curseforge\minecraft\Instances\Test modpack\mods\specialmobs-1.20.1-4.1.25.jar']
TAGS = os.path.join(PACK, 'global_packs', 'required_data', 'Groid Tags.zip')
SKIP_JARS = re.compile(r'groidworld|cinematicengine|Aquaculture|BiomesOPlenty|Farmers|exoticbirds|walking crops|simplyswords|summonerscrolls|supplementaries|'
                       r'geckolib|lootr|artifacts|dummm|oddaccessories|starcatcher|spelunkers|Apotheosis|MARRelics|unusualfish|skarrier_mobs-1\.1\.2|'
                       r'notsoshrimple-2\.1\.2|windblown-forge-1\.0\.5|Windy_Forge-1\.20\.1-v1\.2\.1\.jar|roaring-beta')
NOT_MOB = re.compile(r'(arrow|bolt|ball|bullet|projectile|spear|dagger|bomb|shard|missile|laser|beam|spike|block|wave|blast|portal|rift|orb|'
                     r'charge|pellet|cloud|effect|marker|dummy|spawner|segment|_part|tentacle|vortex|meteor|potion|egg|item|bobber|boat|'
                     r'minecart|knot|shake|camera|explo|strike|storm|slash|hook|trap$|totem|seat|chair|pearl|skull$|smoke|area|fang|cannon)')
VANILLA = [('skeleton', 'skeleton'), ('stray', 'skeleton'), ('wither_skeleton', 'skeleton'), ('witherskeleton', 'skeleton'), ('husk', 'zombie'),
           ('drowned', 'drowned'), ('zombifiedpiglin', 'piglin'), ('piglin', 'piglin'), ('zombie', 'zombie'), ('creeper', 'creeper'),
           ('cavespider', 'spider'), ('spider', 'spider'), ('enderman', 'enderman'), ('blaze', 'blaze'), ('magmacube', 'magma_cube'),
           ('slime', 'slime'), ('ghast', 'ghast'), ('silverfish', 'silverfish'), ('witch', 'witch'), ('vex', 'vex'), ('wex', 'vex'),
           ('pillager', 'pillager'), ('vindicator', 'illager'), ('evoker', 'illager'), ('illusioner', 'illusioner'), ('illager', 'illager'),
           ('golem', 'iron_golem'), ('phantom', 'phantom'), ('ravager', 'ravager')]
PASSIVE = {'deer', 'boar', 'bighorn_sheep', 'penguin', 'squirrel', 'dwarf_rabbit', 'tiny_bird', 'raven', 'quest_ram', 'loyal_zombie',
           'spider_pig', 'creeper_minion', 'skull_spirit', 'endersoul_clone', 'surrendered'}
SM_VANILLA = {'blaze', 'cavespider', 'creeper', 'drowned', 'enderman', 'ghast', 'magmacube', 'silverfish', 'skeleton', 'slime', 'spider', 'witch',
              'witherskeleton', 'zombie', 'zombifiedpiglin'}
FF = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar'))
SETS = ['archaion', 'asterion', 'toxic', 'tomb', 'copper', 'frozen', 'stone_labyrinth', 'magnetic', 'sanctum', 'dwemer', 'draugr']


def norm(s):
    s = os.path.basename(s).lower()
    s = re.sub(r'\.(png|geo\.json|json|class)$', '', s)
    s = re.sub(r'(entity|model|texture|renderer|_layer|default)', '', s)
    return re.sub(r'[^a-z0-9]', '', s)


def bosses():
    z = zipfile.ZipFile(TAGS)
    tags = {}
    for n in z.namelist():
        m = re.match(r'data/([^/]+)/tags/entity_types/(.+)\.json$', n)
        if m: tags[m.group(1) + ':' + m.group(2)] = [v['id'] if isinstance(v, dict) else v for v in json.loads(z.read(n))['values']]
    out, seen = set(), set()
    def walk(t):
        if t in seen: return
        seen.add(t)
        for v in tags.get(t, []):
            if v.startswith('#'): walk(v[1:])
            else: out.add(v)
    walk('groid:all_bosses')
    return out


def javap(cp, classes):
    r = subprocess.run(['javap', '-c', '-p', '-cp', cp] + classes, capture_output=True, text=True, errors='ignore')
    return r.stdout


def categories(jar, names, ids):
    """{entity id: category} from the registry bytecode: each MobCategory.X with the nearest entity-id string in the same method."""
    z = zipfile.ZipFile(jar)
    cand = [n for n in names if n.endswith('.class') and b'MobCategory' in z.read(n)]
    out = {}
    for i in range(0, len(cand), 40):
        txt = javap(jar, [c[:-6].replace('/', '.') for c in cand[i:i + 40]])
        for meth in re.split(r'\n\n', txt):
            toks = []
            for line in meth.split('\n'):
                m = re.search(r'// String (\S+)', line)
                if m: toks.append(('s', m.group(1).split(':')[-1]))
                m = re.search(r'Field net/minecraft/world/entity/MobCategory\.(\w+)', line)
                if m: toks.append(('c', m.group(1)))
            for k, (kind, v) in enumerate(toks):
                if kind != 'c': continue
                best = None
                for d in range(1, 12):
                    for j in (k - d, k + d):
                        if 0 <= j < len(toks) and toks[j][0] == 's' and toks[j][1] in ids and toks[j][1] not in out:
                            best = toks[j][1]; break
                    if best: break
                if best: out[best] = v
    return out


def java_models(jar, names):
    """{normalized name: model class} for every class with a createBodyLayer."""
    z = zipfile.ZipFile(jar)
    out = {}
    for n in names:
        if n.endswith('.class') and '$' not in n and 'model' in os.path.basename(n).lower():
            if b'LayerDefinition' in z.read(n): out.setdefault(norm(n), n[:-6].replace('/', '.'))
    return out


def citadel_models(jar, names):
    """{normalized name: decompiled .java path} for every Citadel-style model (AdvancedModelBox parts) in the jar."""
    z = zipfile.ZipFile(jar)
    cls = [n for n in names if n.endswith('.class') and 'model' in os.path.basename(n).lower() and '$' not in n and b'AdvancedModelBox' in z.read(n)]
    if not cls or not FF: return {}
    d = os.path.join(OUT, 'citadel', re.sub(r'[^a-z0-9]+', '_', os.path.basename(jar).lower())[:30])
    src, dec = os.path.join(d, 'cls'), os.path.join(d, 'dec')
    if not os.path.isdir(dec):
        for n in cls: z.extract(n, src)
        os.makedirs(dec, exist_ok=True)
        dirs = sorted({os.path.dirname(os.path.join(src, n)) for n in cls})
        for dd in dirs: subprocess.run(['java', '-jar', FF[0], '-dgs=1', dd, dec], capture_output=True)
    out = {}
    for f in glob.glob(os.path.join(dec, '**', '*.java'), recursive=True): out[norm(f)] = f
    return out


def match(nid, pool):
    """The best key of pool for entity name nid: exact, then containment."""
    if nid in pool: return nid
    best = None
    for k in pool:
        if not k: continue
        if k.startswith(nid) or nid.startswith(k) or (len(nid) >= 4 and nid in k) or (len(k) >= 5 and k in nid):
            s = abs(len(k) - len(nid))
            if best is None or s < best[0]: best = (s, k)
    return best[1] if best else None


def vanilla_of(name):
    n = name.replace('_', '')
    for k, v in VANILLA:
        if k.replace('_', '') in n: return v
    return None


CEM = {}


def cem_geo(model):
    """A vanilla body from Blockbench's CEM templates, as Bedrock geo (cached per body)."""
    if model in CEM: return CEM[model]
    import bb_mcp
    p = os.path.join(OUT, 'cem', model + '.geo.json')
    if not os.path.exists(p):
        os.makedirs(os.path.dirname(p), exist_ok=True)
        url = '["https:","","cdn.jsdelivr.net","gh","ewanhowell5195","wynem","src","assets","json","cem_template_models.json"].join("/")'
        bb_mcp.tool('risky_eval', {'code': '(async()=>{if(!window.__cem){const r=await fetch(%s);window.__cem=await r.json()}return 1})()' % url})
        r = bb_mcp.tool('risky_eval', {'code': 'newProject(Formats.optifine_entity); Formats.optifine_entity.codec.parse(JSON.parse(window.__cem.models["%s"].model), ""); '
                                               'Codecs.bedrock.compile()' % model})
        try:
            g = json.loads(json.loads(r))
            open(p, 'w').write(json.dumps(g))
        except Exception:
            print('cem failed', model, r[:120]); CEM[model] = None; return None
    CEM[model] = json.load(open(p))
    return CEM[model]


def b64(data): return 'data:image/png;base64,' + base64.b64encode(data).decode()


def ports_jar():
    """Groid World's own ports as one jar for the same reading: compiled classes (categories, Java models) and every asset namespace."""
    out = os.path.join(OUT, 'groidworld_ports.jar')
    cls, res = os.path.join(GW, 'build', 'classes', 'java', 'main'), os.path.join(GW, 'src', 'main', 'resources')
    with zipfile.ZipFile(out, 'w', zipfile.ZIP_STORED) as z:
        for root, sub in ((cls, 'com'), (res, 'assets')):
            for d, _, fs in os.walk(os.path.join(root, sub)):
                for f in fs:
                    if sub == 'com' and not f.endswith('.class'): continue
                    if sub == 'assets' and not re.search(r'\.(png|json)$', f): continue
                    full = os.path.join(d, f); z.write(full, os.path.relpath(full, root).replace(os.sep, '/'))
    return out


def main():
    os.makedirs(OUT, exist_ok=True)
    skip = bosses()
    jars = [j for j in sorted(glob.glob(os.path.join(PACK, 'mods', '*.jar'))) if not SKIP_JARS.search(os.path.basename(j))] + EXTRA + [ports_jar()]
    manifest, total = [], 0
    for jar in jars:
        z = zipfile.ZipFile(jar)
        names = z.namelist()
        lang = {}
        for n in names:
            if re.match(r'assets/[^/]+/lang/en_us\.json$', n):
                try: d = json.loads(z.read(n).decode('utf-8', 'ignore'))
                except Exception: continue
                for k, v in d.items():
                    m = re.match(r'entity\.([^.]+)\.([^.]+)$', k)
                    if m: lang[(m.group(1), m.group(2))] = v
        if not lang: continue
        ids = {n for _, n in lang}
        sm = 'specialmobs' in jar.lower()
        cats = categories(jar, names, ids) if not sm else {n: 'MONSTER' for n in ids if n not in SM_VANILLA}
        blind = not any(v == 'MONSTER' for v in cats.values())          # the registry hides its categories: every mob with a model, minus the passive
        geos = {norm(n): n for n in names if n.endswith('.geo.json')}
        pngs = [n for n in names if n.endswith('.png') and '/textures/' in n and re.search(r'/textures/(entity|entities|mob|mobs)/', n)
                and not re.search(r'(glow|emissive|_e\.png|eyes|overlay|armor|saddle|_layer|outer|charge)', n)]
        texn = defaultdict(list)
        for p in pngs: texn[norm(p)].append(p)
        jm = cm = None
        bundle = []
        for (ns, name), label in sorted(lang.items()):
            eid = ns + ':' + name
            if eid in skip or NOT_MOB.search(name) or name in PASSIVE: continue
            if cats.get(name) != 'MONSTER' and not (blind and name not in cats): continue
            nid = norm(name)
            if sm:                                   # Special Mobs: species under a family texture folder
                fam = vanilla_of(name)
                cands = [p for p in pngs if norm(p) and (norm(p) in nid or nid in norm(p))]
                body = fam
            else:
                cands, body = [], None
            k = match(nid, texn)
            tex = cands[0] if cands else (texn[k][0] if k else None)
            geo, src = None, ''
            if not body:
                g = match(nid, geos)
                if g:
                    try: geo, src = json.loads(z.read(geos[g])), 'geckolib'
                    except Exception: geo = None
                if geo is None:
                    if jm is None: jm = java_models(jar, names)
                    c = match(nid, jm)
                    if c:
                        tmp = os.path.join(OUT, 'java', ns, name + '.geo.json')
                        r = subprocess.run([sys.executable, os.path.join(GW, 'tools', 'java_model_geo.py'), jar, jm[c], tmp], capture_output=True, text=True)
                        if r.returncode == 0: geo, src = json.load(open(tmp)), 'java'
                if geo is None:
                    if cm is None: cm = citadel_models(jar, names)
                    c = match(nid, cm)
                    if c:
                        tmp = os.path.join(OUT, 'java', ns, name + '.geo.json')
                        r = subprocess.run([sys.executable, os.path.join(GW, 'tools', 'citadel_model_geo.py'), cm[c], tmp], capture_output=True, text=True)
                        if r.returncode == 0: geo, src = json.load(open(tmp)), 'citadel'
                if geo is None: body = vanilla_of(name) or ('illager' if 'IllagerInvasion' in jar else None)
            if body and geo is None:
                geo = cem_geo(body); src = 'vanilla ' + body if geo else ''
            e = {'id': eid, 'name': label, 'mod': os.path.basename(jar), 'src': src}
            if geo: e['geo'] = geo
            if tex: e['tex'] = b64(z.read(tex))
            bundle.append(e)
        if bundle:
            key = re.sub(r'[^a-z0-9]+', '_', os.path.basename(jar).lower())[:40].strip('_')
            json.dump(bundle, open(os.path.join(OUT, key + '.json'), 'w'))
            manifest.append({'key': key, 'mod': os.path.basename(jar), 'count': len(bundle)})
            total += len(bundle)
            print('%-46s %3d (%d geo)' % (os.path.basename(jar)[:46], len(bundle), sum(1 for b in bundle if 'geo' in b)))
    json.dump({'sets': SETS, 'bundles': manifest}, open(os.path.join(OUT, 'manifest.json'), 'w'), indent=1)
    print(total, 'mobs')


if __name__ == '__main__':
    main()
