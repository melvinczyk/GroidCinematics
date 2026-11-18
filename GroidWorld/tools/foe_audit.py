#!/usr/bin/env python3
"""The Delve enemy audit: every entity in every pack jar (and Groid World's own ports), read from its bytecode and assets.

  python tools/foe_audit.py            (from GroidWorld/; run ./gradlew build first so build/classes holds the ports)

For each entity id (from the jar's en_us entity names) it finds the entity class (the registry's Class::new, else the name), then reads:
the vanilla base it extends, its goals (and its in-jar ancestors' and inner classes'), whether it targets players, a boss bar, its attribute
defaults (createAttributes: health, damage, armour, speed), GeckoLib, its MobCategory, the Groid Tags tier, and its texture's palette.
Output: tools/.cache/foe_audit/audit.json and audit.tsv (gitignored). docs/delve/ENEMY_AUDIT.md is written from it by hand review.
"""
import glob, io, json, os, re, struct, sys, zipfile
from collections import defaultdict

GW = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
PACK = r'C:\Users\Nick\curseforge\minecraft\Instances\Groid Pack OG'
OUT = os.path.join(GW, 'tools', '.cache', 'foe_audit')
TAGS = os.path.join(PACK, 'global_packs', 'required_data', 'Groid Tags.zip')
SRG = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_user_repo/de/oceanlabs/mcp/mcp_config/*/srg_to_official_1.20.1.tsrg'))
OLD = re.compile(r'skarrier_mobs-1\.1\.2|notsoshrimple-2\.1\.2|windblown-forge-1\.0\.5|Windy_Forge-1\.20\.1-v1\.2\.1\.jar|Essential_1-5-1|groidworld-')

# ---------------------------------------------------------------- class files
class CF:
    __slots__ = ('name', 'sup', 'ifaces', 'classes', 'strings', 'fields', 'methods', 'access')


def u2(b, o): return struct.unpack_from('>H', b, o)[0]
def u4(b, o): return struct.unpack_from('>I', b, o)[0]


def parse(b):
    if b[:4] != b'\xca\xfe\xba\xbe': return None
    n = u2(b, 8); o = 10; cp = [None] * n; i = 1
    while i < n:
        t = b[o]
        if t == 1:
            ln = u2(b, o + 1); cp[i] = ('utf', b[o + 3:o + 3 + ln].decode('utf-8', 'replace')); o += 3 + ln
        elif t in (3, 4): cp[i] = ('f' if t == 4 else 'i', struct.unpack_from('>f' if t == 4 else '>i', b, o + 1)[0]); o += 5
        elif t in (5, 6): cp[i] = ('d' if t == 6 else 'l', struct.unpack_from('>d' if t == 6 else '>q', b, o + 1)[0]); o += 9; i += 1
        elif t == 7: cp[i] = ('class', u2(b, o + 1)); o += 3
        elif t == 8: cp[i] = ('str', u2(b, o + 1)); o += 3
        elif t in (9, 10, 11): cp[i] = ('ref', u2(b, o + 1), u2(b, o + 3)); o += 5
        elif t == 12: cp[i] = ('nat', u2(b, o + 1), u2(b, o + 3)); o += 5
        elif t == 15: cp[i] = ('mh', b[o + 1], u2(b, o + 2)); o += 4
        elif t == 16: cp[i] = ('mt', u2(b, o + 1)); o += 3
        elif t in (17, 18): cp[i] = ('indy', u2(b, o + 1), u2(b, o + 3)); o += 5
        elif t in (19, 20): cp[i] = ('mod', u2(b, o + 1)); o += 3
        else: return None
        i += 1
    def utf(k): return cp[k][1] if k and cp[k] and cp[k][0] == 'utf' else ''
    def cls(k): return utf(cp[k][1]) if k and cp[k] and cp[k][0] == 'class' else ''
    def ref(k):
        e = cp[k]
        if not e or e[0] != 'ref': return ('', '', '')
        nat = cp[e[2]]; return (cls(e[1]), utf(nat[1]), utf(nat[2]))
    c = CF(); c.access = u2(b, o); c.name = cls(u2(b, o + 2)); c.sup = cls(u2(b, o + 4)); o += 6
    ni = u2(b, o); o += 2; c.ifaces = [cls(u2(b, o + 2 * k)) for k in range(ni)]; o += 2 * ni
    c.classes = {cls(k) for k in range(1, n) if cp[k] and cp[k][0] == 'class'}
    c.strings = [utf(cp[k][1]) for k in range(1, n) if cp[k] and cp[k][0] == 'str']
    nf = u2(b, o); o += 2; c.fields = []
    for _ in range(nf):
        c.fields.append((utf(u2(b, o + 2)), utf(u2(b, o + 4)))); na = u2(b, o + 6); o += 8
        for _ in range(na): o += 6 + u4(b, o + 2)
    nm = u2(b, o); o += 2; methods = []
    for _ in range(nm):
        mname, mdesc = utf(u2(b, o + 2)), utf(u2(b, o + 4)); na = u2(b, o + 6); o += 8; code = None
        for _ in range(na):
            an, al = utf(u2(b, o)), u4(b, o + 2)
            if an == 'Code': code = b[o + 14:o + 14 + u4(b, o + 10)]
            o += 6 + al
        methods.append((mname, mdesc, code))
    # bootstrap methods
    bsm = []
    na = u2(b, o); o += 2
    for _ in range(na):
        an, al = utf(u2(b, o)), u4(b, o + 2)
        if an == 'BootstrapMethods':
            p = o + 6; k = u2(b, p); p += 2
            for _ in range(k):
                ref_, nargs = u2(b, p), u2(b, p + 2); args = [u2(b, p + 4 + 2 * j) for j in range(nargs)]; p += 4 + 2 * nargs
                hs = []
                for a in args:
                    if cp[a] and cp[a][0] == 'mh': hs.append(ref(cp[a][2]))
                bsm.append(hs)
        o += 6 + al
    c.methods = []
    for mname, mdesc, code in methods:
        ops = []
        if code: ops = walk(code, cp, ref, cls, utf, bsm)
        c.methods.append((mname, mdesc, ops))
    return c


LEN = {}
for k in list(range(0x00, 0x10)) + list(range(0x1a, 0x36)) + list(range(0x3b, 0x84)) + list(range(0x85, 0x99)) + list(range(0xac, 0xb2)) + [0xbe, 0xbf, 0xc2, 0xc3]:
    LEN[k] = 1
for k in (0x10, 0x12, 0x15, 0x16, 0x17, 0x18, 0x19, 0x36, 0x37, 0x38, 0x39, 0x3a, 0xa9, 0xbc): LEN[k] = 2
for k in (0x11, 0x13, 0x14, 0x84) + tuple(range(0x99, 0xa9)) + (0xb2, 0xb3, 0xb4, 0xb5, 0xb6, 0xb7, 0xb8, 0xbb, 0xbd, 0xc0, 0xc1, 0xc6, 0xc7): LEN[k] = 3
LEN[0xc5] = 4; LEN[0xb9] = 5; LEN[0xba] = 5; LEN[0xc8] = 5; LEN[0xc9] = 5


def walk(code, cp, ref, cls, utf, bsm):
    """A coarse op list: ('str', s) ('num', v) ('get', owner, name) ('call', owner, name) ('new', cls) ('indy', [handles])."""
    out = []; p = 0; n = len(code)
    while p < n:
        op = code[p]
        if op == 0xaa:  # tableswitch
            q = (p + 4) & ~3; lo, hi = struct.unpack_from('>ii', code, q + 4); p = q + 12 + 4 * (hi - lo + 1); continue
        if op == 0xab:
            q = (p + 4) & ~3; np_ = struct.unpack_from('>i', code, q + 4)[0]; p = q + 8 + 8 * np_; continue
        if op == 0xc4:
            p += 6 if code[p + 1] == 0x84 else 4; continue
        ln = LEN.get(op)
        if ln is None: break
        if op in (0x12, 0x13, 0x14):
            k = code[p + 1] if op == 0x12 else u2(code, p + 1); e = cp[k]
            if e:
                if e[0] == 'str': out.append(('str', utf(e[1])))
                elif e[0] in ('d', 'f', 'i', 'l'): out.append(('num', e[1]))
                elif e[0] == 'class': out.append(('new', cls(k)))
        elif op in (0x0e, 0x0f): out.append(('num', float(op - 0x0e)))
        elif op in (0x0b, 0x0c, 0x0d): out.append(('num', float(op - 0x0b)))
        elif 0x02 <= op <= 0x08: out.append(('num', op - 0x03))
        elif op == 0x10: out.append(('num', struct.unpack_from('>b', code, p + 1)[0]))
        elif op == 0x11: out.append(('num', struct.unpack_from('>h', code, p + 1)[0]))
        elif op in (0xb2, 0xb4): r = ref(u2(code, p + 1)); out.append(('get', r[0], r[1]))
        elif op in (0xb6, 0xb7, 0xb8, 0xb9): r = ref(u2(code, p + 1)); out.append(('call', r[0], r[1]))
        elif op == 0xbb: out.append(('new', cls(u2(code, p + 1))))
        elif op == 0xba:
            e = cp[u2(code, p + 1)]
            hs = bsm[e[1]] if e and e[1] < len(bsm) else []
            out.append(('indy', hs))
        p += ln
    return out


# ---------------------------------------------------------------- mappings
def srg_names():
    m = {}
    if not SRG: return m
    for line in open(SRG[0], encoding='utf-8'):
        if line.startswith('\t') and not line.startswith('\t\t'):
            parts = line.split()
            if len(parts) == 2: m[parts[0]] = parts[1]
            elif len(parts) == 3: m[parts[0]] = parts[2]
    return m


SN = srg_names()
def nm(s): return SN.get(s, s)


VANILLA_HOSTILE = {'Monster', 'Zombie', 'AbstractSkeleton', 'Skeleton', 'Spider', 'CaveSpider', 'Creeper', 'Blaze', 'EnderMan', 'Endermite',
                   'Silverfish', 'Witch', 'Vex', 'Ghast', 'Slime', 'MagmaCube', 'Phantom', 'Guardian', 'ElderGuardian', 'Shulker', 'Raider',
                   'PatrollingMonster', 'AbstractIllager', 'SpellcasterIllager', 'Vindicator', 'Pillager', 'Evoker', 'Illusioner', 'Ravager',
                   'Husk', 'Drowned', 'Stray', 'WitherSkeleton', 'ZombieVillager', 'ZombifiedPiglin', 'AbstractPiglin', 'Piglin', 'PiglinBrute',
                   'Hoglin', 'Zoglin', 'Warden', 'FlyingMob', 'WitherBoss', 'EnderDragon', 'Giant'}
VANILLA_NEUTRAL = {'Animal', 'TamableAnimal', 'AgeableMob', 'PathfinderMob', 'Mob', 'WaterAnimal', 'AbstractFish', 'AbstractGolem', 'IronGolem',
                   'SnowGolem', 'AbstractHorse', 'AbstractVillager', 'Villager', 'Wolf', 'PolarBear', 'Bee', 'Llama', 'Panda', 'Fox', 'Cat',
                   'Squid', 'GlowSquid', 'Dolphin', 'Bat', 'AmbientCreature', 'Axolotl', 'Frog', 'Goat', 'Camel', 'Sniffer', 'Allay',
                   'ShoulderRidingEntity', 'Turtle', 'Parrot', 'Chicken', 'Cow', 'Pig', 'Sheep', 'Rabbit', 'Ocelot', 'Strider', 'Tadpole',
                   'AbstractSchoolingFish', 'LivingEntity', 'Entity', 'AbstractChestedHorse', 'Horse', 'Mule', 'Donkey', 'MushroomCow'}
ATTR = {'MAX_HEALTH': 'hp', 'ATTACK_DAMAGE': 'dmg', 'ARMOR': 'arm', 'MOVEMENT_SPEED': 'spd', 'FLYING_SPEED': 'fly', 'ARMOR_TOUGHNESS': 'tough',
        'KNOCKBACK_RESISTANCE': 'kbr', 'FOLLOW_RANGE': 'range', 'ATTACK_KNOCKBACK': 'akb'}
MEBAHEL = {'draugr': 'Draugr', 'draugr_archer': 'Draugr Archer', 'draugr_wight': 'Draugr Wight', 'draugr_scourge': 'Draugr Scourge',
           'draugr_overlord': 'Draugr Overlord', 'infernal_draugr': 'Infernal Draugr', 'flame_atronach': 'Flame Atronach',
           'skeleton_warrior': 'Skeleton Warrior', 'dwarven_sphere': 'Dwarven Sphere', 'dwarven_spider': 'Dwarven Spider',
           'dwarven_spider_guardian': 'Dwarven Spider Guardian', 'dwarven_centurion': 'Dwarven Centurion'}
GOAL_KEEP =re.compile(r'Goal$|Goal\$|Behavior|Task$|Brain')


def norm(s):
    s = s.rsplit('/', 1)[-1].lower()
    s = re.sub(r'\.(png|json|class)$', '', s)
    s = re.sub(r'(entity|mob|model|renderer)$', '', s.replace('.geo', ''))
    return re.sub(r'[^a-z0-9]', '', s)


def jar_classes(z):
    out = {}
    for n in z.namelist():
        if n.endswith('.class') and not n.startswith('META-INF'):
            try:
                c = parse(z.read(n))
            except Exception:
                c = None
            if c and c.name: out[c.name] = c
    return out


def ancestors(cname, classes):
    chain = []; seen = set()
    while cname and cname not in seen:
        seen.add(cname); chain.append(cname)
        c = classes.get(cname)
        if not c: break
        cname = c.sup
    return chain


def registry_pairs(classes):
    """{entity id: class} from registry code: a string id and the nearest Class::new (through lambdas) in the same method."""
    pairs = {}
    cats = {}
    def targets(owner, mname, depth=0):
        c = classes.get(owner)
        if not c or depth > 3: return []
        res = []
        for nm_, _, ops in c.methods:
            if nm_ != mname: continue
            for o in ops:
                if o[0] == 'indy':
                    for h in o[1]:
                        if h[1] == '<init>': res.append(h[0])
                        elif h[0] == owner and h[1].startswith('lambda$'): res += targets(owner, h[1], depth + 1)
                elif o[0] == 'new' and o[1] in classes and o[1] != owner: pass
        return res
    for cn, c in classes.items():
        if 'EntityType' not in ' '.join(c.classes) and not any('EntityType' in x for x in c.classes): continue
        for mname, _, ops in c.methods:
            toks = []
            for o in ops:
                if o[0] == 'str': toks.append(('s', o[1]))
                elif o[0] == 'indy':
                    for h in o[1]:
                        if h[1] == '<init>': toks.append(('c', h[0]))
                        elif h[0] == cn and h[1].startswith('lambda$'):
                            for t in targets(cn, h[1]): toks.append(('c', t))
                elif o[0] == 'get' and o[1].endswith('MobCategory'): toks.append(('m', nm(o[2])))
                elif o[0] == 'call' and o[2:] and False: pass
            for k, t in enumerate(toks):
                if t[0] != 's' or not re.match(r'^[a-z0-9_]+$', t[1]): continue
                for kind, store in (('c', pairs), ('m', cats)):
                    if t[1] in store: continue
                    for d in range(1, 8):
                        hit = None
                        for j in (k + d, k - d):
                            if 0 <= j < len(toks) and toks[j][0] == kind: hit = toks[j][1]; break
                            if 0 <= j < len(toks) and toks[j][0] == 's' and j != k and d > 1: pass
                        if hit: store[t[1]] = hit; break
    return pairs, cats


def attributes(chain, classes):
    out = {}
    for cn in chain:
        c = classes.get(cn)
        if not c: continue
        for mname, mdesc, ops in c.methods:
            if 'AttributeSupplier$Builder' not in mdesc.split(')')[-1]: continue
            last = None
            for o in ops:
                if o[0] == 'get' and o[1].endswith('ai/attributes/Attributes'): last = ATTR.get(nm(o[2])); val = None
                elif o[0] == 'num' and last:
                    if last not in out: out[last] = round(float(o[1]), 3)
                    last = None
            if out: return out
    return out


def palette(png):
    from PIL import Image
    try:
        im = Image.open(io.BytesIO(png)).convert('RGBA')
    except Exception:
        return None
    px = [p for p in im.getdata() if p[3] > 128]
    if not px: return None
    q = Image.new('RGB', (len(px), 1)); q.putdata([p[:3] for p in px])
    q = q.quantize(colors=5)
    pal = q.getpalette()[:15]; cnt = sorted(q.getcolors(), reverse=True)
    return ['#%02x%02x%02x' % tuple(pal[3 * i:3 * i + 3]) for _, i in cnt[:5]]


def hue_word(hexes):
    if not hexes: return ''
    import colorsys
    words = []
    for h in hexes[:3]:
        r, g, b = (int(h[i:i + 2], 16) / 255 for i in (1, 3, 5))
        hh, ll, ss = colorsys.rgb_to_hls(r, g, b)
        if ll < 0.12: w = 'black'
        elif ll > 0.88: w = 'white'
        elif ss < 0.15: w = 'grey'
        else:
            d = hh * 360
            w = ('red' if d < 15 or d >= 345 else 'orange' if d < 40 else 'yellow' if d < 65 else 'lime' if d < 90 else 'green' if d < 150
                 else 'teal' if d < 185 else 'cyan' if d < 200 else 'blue' if d < 250 else 'purple' if d < 290 else 'magenta')
            if w in ('orange', 'red', 'yellow') and ll < 0.4 and ss < 0.6: w = 'brown'
            if w in ('orange', 'yellow') and ss < 0.35: w = 'tan'
            if ll < 0.3 and w not in ('brown', 'black'): w = 'dark ' + w
        if w not in words: words.append(w)
    return '/'.join(words)


def tags():
    out = {}
    try:
        z = zipfile.ZipFile(TAGS)
    except Exception:
        return out
    for n in z.namelist():
        m = re.search(r'data/groid/tags/entity_types/(.+)\.json$', n)
        if not m: continue
        try: vals = json.loads(z.read(n))['values']
        except Exception: continue
        for v in vals:
            v = v['id'] if isinstance(v, dict) else v
            out.setdefault(v, []).append(m.group(1))
    return out


def ports_jar():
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
    tg = tags()
    jars = [j for j in sorted(glob.glob(os.path.join(PACK, 'mods', '*.jar'))) if not OLD.search(os.path.basename(j))] + [ports_jar()]
    rows = []; jars_seen = []
    for jar in jars:
        z = zipfile.ZipFile(jar); names = z.namelist()
        lang = {}
        for n in names:
            if re.match(r'assets/[^/]+/lang/en_us\.json$', n):
                try: d = json.loads(z.read(n).decode('utf-8', 'ignore'))
                except Exception: continue
                for k, v in d.items():
                    m = re.match(r'entity\.([^.]+)\.([^.]+)$', k)
                    if m: lang[(m.group(1), m.group(2))] = v
        if jar.endswith('groidworld_ports.jar'):                     # Mebahel's ports have no en_us names of ours
            for n, label in MEBAHEL.items(): lang.setdefault(('groidcinematics', 'mb_' + n), label)
        jars_seen.append((os.path.basename(jar), len(lang)))
        if not lang: continue
        classes = jar_classes(z)
        pairs, cats = registry_pairs(classes)
        bynorm = {}
        for cn in classes:
            ch = ancestors(cn, classes)
            if any(x.startswith('net/minecraft/world/entity/') for x in ch[1:]):
                bynorm.setdefault(norm(cn), cn)
        pngs = [n for n in names if n.endswith('.png') and '/textures/' in n and re.search(r'/textures/(entity|entities|mob|mobs)/', n)
                and not re.search(r'(glow|emissive|_e\.png|eyes|overlay|armor|saddle|_layer|outer|charge)', n)]
        texn = defaultdict(list)
        for p in pngs: texn[norm(p)].append(p)
        geos = {norm(n) for n in names if n.endswith('.geo.json')}
        anims = [n for n in names if n.endswith('.animation.json')]
        for (ns, name), label in sorted(lang.items()):
            eid = ns + ':' + name
            cn = pairs.get(name)
            bare = name.split('_', 1)[1] if ns == 'groidcinematics' and '_' in name else name     # sm_, mb_, kotm_, m3h_...: the port's prefix
            if not cn or cn not in classes:
                cn = pairs.get(bare) if pairs.get(bare) in classes else None
            if not cn:
                cn = bynorm.get(norm(name)) or bynorm.get(norm(bare)) or bynorm.get(norm(bare) + 'entity')
            chain = ancestors(cn, classes) if cn else []
            van = next((x.rsplit('/', 1)[-1] for x in chain if x.startswith('net/minecraft/')), '')
            allc = set()
            for a in chain:
                c = classes.get(a)
                if not c: continue
                allc |= c.classes
                for inner in classes:
                    if inner.startswith(a + '$'): allc |= classes[inner].classes
            goals = sorted({x.rsplit('/', 1)[-1] for x in allc if GOAL_KEEP.search(x.rsplit('/', 1)[-1]) and '/' in x})
            strs = set()
            for a in chain:
                c = classes.get(a)
                if c: strs |= set(c.strings)
            targets_player = any(x.endswith('NearestAttackableTargetGoal') for x in allc) and any(x.endswith('/Player') for x in allc)
            boss = any(x.endswith('ServerBossEvent') for x in allc)
            geo = any(x.endswith('GeoEntity') or x.endswith('IAnimatable') for a in chain if classes.get(a) for x in classes[a].ifaces) or \
                  any('geckolib' in x for a in chain if classes.get(a) for x in classes[a].ifaces)
            proj = sorted({x.rsplit('/', 1)[-1] for x in allc if re.search(r'(Arrow|Projectile|Fireball|Bullet|Spit|Bolt|Orb|Shot|Missile|Spear|Bomb)$', x.rsplit('/', 1)[-1])
                           and not x.startswith('java')})[:6]
            k = norm(name); tex = None
            for key in (k, k.replace('entity', '')):
                if key in texn: tex = texn[key][0]; break
            if not tex:
                for key, lst in texn.items():
                    if key.startswith(k) or (len(k) > 4 and k in key): tex = lst[0]; break
            pal = palette(z.read(tex)) if tex else None
            sup = cats.get(name, '')
            hostile = (van in VANILLA_HOSTILE or sup == 'MONSTER' or targets_player)
            rows.append({'id': eid, 'name': label, 'jar': os.path.basename(jar), 'class': (cn or '').rsplit('/', 1)[-1], 'vanilla': van,
                         'category': sup, 'hostile': hostile, 'targets_player': targets_player, 'bossbar': boss, 'geckolib': geo,
                         'geo': k in geos, 'attrs': attributes(chain, classes) if chain else {}, 'goals': goals, 'projectiles': proj,
                         'tags': tg.get(eid, []), 'texture': tex, 'palette': pal, 'colour': hue_word(pal)})
        print('%-60s %4d entities' % (os.path.basename(jar)[:60], len(lang)), flush=True)
    json.dump(rows, open(os.path.join(OUT, 'audit.json'), 'w'), indent=0)
    json.dump(jars_seen, open(os.path.join(OUT, 'jars.json'), 'w'))
    with open(os.path.join(OUT, 'audit.tsv'), 'w', encoding='utf-8') as f:
        for r in rows:
            a = r['attrs']
            f.write('\t'.join(str(x) for x in (r['id'], r['name'], r['vanilla'], r['category'], 'H' if r['hostile'] else '-', 'B' if r['bossbar'] else '',
                                               ','.join(r['tags']), a.get('hp', ''), a.get('dmg', ''), a.get('arm', ''), a.get('spd', ''), r['colour'],
                                               ' '.join(g.replace('Goal', '') for g in r['goals'])[:200], ' '.join(r['projectiles']))) + '\n')
    print(len(rows), 'entities in', sum(1 for _, n in jars_seen if n), 'jars of', len(jars_seen))


if __name__ == '__main__':
    main()
