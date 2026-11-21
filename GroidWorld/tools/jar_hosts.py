"""GeckoLib hosts read straight from a pack mod's jar (docs/MOB_ART.md: kit-bash from the source): its geo, its texture, its animations,
extracted once into tools/.cache/hosts/<name>.*. Used by variant_kit.HOSTS entries of kind 'jar'.

    python3 tools/jar_hosts.py            lists every candidate with its texture and size
"""
import glob
import io
import json
import os
import sys
import zipfile

TOOLS = os.path.dirname(os.path.abspath(__file__))
CACHE = os.path.join(TOOLS, '.cache', 'hosts')
MODS = os.environ.get('GROID_MODS', os.path.expanduser('~/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods'))

# a model whose animation file has another name
ANIM_NAMES = {'giant_crab': 'crab', 'petrifiedtroll': 'troll'}

# name: (jar glob, geo, texture, animations or None)
JAR_HOSTS = {}


def find(jar_glob, name, tex_hint=None):
    """The geo, texture and animation paths in the newest jar matching jar_glob for a model called name."""
    jar = sorted(glob.glob(os.path.join(MODS, jar_glob)))[-1]
    with zipfile.ZipFile(jar) as z:
        files = z.namelist()
    geo = next(f for f in files if f.endswith('/geo/%s.geo.json' % name) or f.endswith('/geo/%s.json' % name))
    texs = [f for f in files if '/textures/' in f and f.endswith('.png') and (tex_hint or name) in f.rsplit('/', 1)[-1]
            and not any(w in f for w in ('glow', 'emissive', 'armor', '/item', '_e.png', 'eyes', 'overlay', '_layer'))]
    texs.sort(key=lambda f: (len(f.rsplit('/', 1)[-1]), f))
    an = ANIM_NAMES.get(name, name)
    anim = next((f for f in files if '/animations/' in f and f.rsplit('/', 1)[-1] in (an + '.animation.json', an + '.json')), None)
    return jar, geo, texs[0] if texs else None, anim


def files(name):
    """Extracted geo, texture and animation file paths for a jar host (cached)."""
    jar_glob, geo, tex, anim = JAR_HOSTS[name]
    os.makedirs(CACHE, exist_ok=True)
    jar = sorted(glob.glob(os.path.join(MODS, jar_glob)))[-1]
    out = [os.path.join(CACHE, name + '.geo.json'), os.path.join(CACHE, name + '.png'), os.path.join(CACHE, name + '.animation.json') if anim else None]
    with zipfile.ZipFile(jar) as z:
        for src, dst in ((geo, out[0]), (tex, out[1]), (anim, out[2])):
            if src and not os.path.exists(dst):
                data = z.read(src)
                if dst.endswith('.png'):
                    from PIL import Image
                    Image.open(io.BytesIO(data)).convert('RGBA').save(dst)
                else:
                    open(dst, 'wb').write(data)
    return out


def add(name, jar_glob, model=None, tex_hint=None):
    jar, geo, tex, anim = find(jar_glob, model or name, tex_hint)
    JAR_HOSTS[name] = (os.path.basename(jar) if '*' not in jar_glob else jar_glob, geo, tex, anim)


CANDIDATES = [
    ('crayfish', 'notsoshrimple-forge*.jar', None, None), ('giant_crab', 'notsoshrimple-forge*.jar', None, 'crab'),
    ('maneater_shell', 'notsoshrimple-forge*.jar', None, 'maneater'),     ('bulldrogioth', 'fromtheshadows*.jar', None, None), ('nehemoth', 'fromtheshadows*.jar', None, 'nehemoth_retexture'),
    ('incarnation', 'metus_oblita*.jar', None, None), ('brutehound', 'metus_oblita*.jar', None, None), ('arataurus', 'metus_oblita*.jar', None, None),
    ('gorespawn_knight', 'metus_oblita*.jar', None, 'gorespawn'), ('curatrix', 'metus_oblita*.jar', None, None), ('flayer', 'metus_oblita*.jar', None, 'flayer.png'),
    ('servus_colossus', 'metus_oblita*.jar', 'servus_colossus_adult', 'servus_colossus_adult'),
    ('carnager', 'skarrier_mobs-1.1.3*.jar', None, None), ('bowlder', 'skarrier_mobs-1.1.3*.jar', None, None), ('dragger', 'skarrier_mobs-1.1.3*.jar', None, None),
    ('petrifiedtroll', 'EnemyExpansion*.jar', None, 'troll'), ('silverqueen', 'EnemyExpansion*.jar', None, None), ('reaver', 'EnemyExpansion*.jar', None, None),
    ('gladius', 'EnemyExpansion*.jar', None, None),
    ('eater', 'skarrier_mobs-1.1.3*.jar', None, None), ('blare', 'skarrier_mobs-1.1.3*.jar', None, None),
    ('homunculus', 'metus_oblita*.jar', None, None), ('effigy_of_decay', 'metus_oblita*.jar', None, 'effigy'),
    ('purgeraux', 'EnemyExpansion*.jar', None, None), ('grog', 'EnemyExpansion*.jar', None, None), ('huntsman', 'EnemyExpansion*.jar', None, None),
    ('meature', 'EnemyExpansion*.jar', None, None), ('imp_guard', 'realmrpg_imps*.jar', None, None),
    ('lich', 'The_Graveyard*.jar', None, None), ('revenant', 'The_Graveyard*.jar', None, None), ('reaper', 'The_Graveyard*.jar', None, None),
]


def load_candidates():
    for n, j, m, hint in CANDIDATES:
        if n in JAR_HOSTS:
            continue
        try:
            add(n, j, m, hint)
        except Exception as e:
            print('skip', n, e, file=sys.stderr)


if __name__ == '__main__':
    load_candidates()
    for n, (j, g, t, a) in JAR_HOSTS.items():
        gp, tp, ap = files(n)
        geo = json.load(open(gp))
        gg = geo['minecraft:geometry'][0] if 'minecraft:geometry' in geo else None
        cubes = sum(len(b.get('cubes', [])) for b in gg['bones']) if gg else '?'
        print('%-16s %-28s tex %-60s anim %s cubes %s' % (n, j[:28], (t or '-')[-60:], 'y' if a else '-', cubes))
