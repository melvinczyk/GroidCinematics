#!/usr/bin/env python3
"""Boss trophies: placeable statues of each boss, registered by Groid World (trophy/Trophies) from groid_trophies.json.
docs/TROPHIES.md walks through adding one. Commands:

  add <boss id> "<Name>" <tier> --geo <file.geo.json | jar!path> --tex <png | jar!path>   a new trophy from the boss's own model and texture,
  add <boss id> "<Name>" <tier> --java|--citadel <jar> <class> --tex <png in jar>[+<glow png>]   built in Blockbench (MCP on :3000) in its
        [--part <bone>] [--sound <id>] [--pitch <p>] [--particles "<a>|<b>"]   rest pose, exported as OBJ; --part keeps one bone and
        [--hide <bone>,..] [--rot <bone>:<x|y|z>:<deg>;..]   its children (the head, for most); --hide drops bones (Helvar's helmet),
                                   --rot sets a bone's rotation (a jaw modelled open, closed); --tex a+b lays b (glow, eyes) over a
  body <id> --geo|--java|--citadel ... --tex ... [--part <bone>]   the solo trophy as another body of the boss's rig (its last
                                   phase as other bones, as Ashlord's skull): <id>_solo.obj
  solos <file>                     the same for each line of a file: tools/trophy_solos.txt (its header: from=, pin=)
  solo <id> <tex> [<tex>...]       the solo trophy's look: the boss's second or final phase. Each <tex> (namespace:path under
                                   textures/, e.g. cataclysm:entity/ignis/ignis_soul_idle_0) is laid over the texture the trophy was
                                   cut from (found by matching its faces), then cut out the same way: <id>_solo.png
  grow <id> <k>                    both statues k times bigger (overhanging the block: Ashlord's long skull), its row's "grow";
                                   again after add or body rebuild it
  external <item id> <boss id> <tier>   another mod's trophy (Twilight Forest's): given and gilded by us, drawn by its own mod
  refresh                          every generated file again from the table (after editing it by hand: sound, particles, tier, head)
  pack <pack dir>                  one time, with the jar that has the trophies: the pack stops making and giving trophies

The table (GroidWorld/src/main/resources/groid_trophies.json) is the one place a trophy is described: id, boss, tier, collision box,
right-click sound and particles, solo layers, worn-on-head display. Everything else is generated from it and the model files
(assets/groidcinematics/models/block/trophy/<id>.obj, textures/block/trophy/<id>.png): blockstates (facing, solo), block models
(<id>, <id>_solo), item models (an inventory icon fitted to the statue), loot tables, lang, and the gold
glint (textures/misc/trophy_gold_glint.png). Never hand-edit those.
A statue fits a block: its wider side spans 16 px (at most 24 px tall), centered, feet on the floor, facing north as models are built
(the block turns it to face whoever places it).
"""
import glob
import io
import json
import math
import os
import re
import shutil
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources')
ASSETS = os.path.join(RES, 'assets/groidcinematics')
MODELS = os.path.join(ASSETS, 'models/block/trophy')
TEXTURES = os.path.join(ASSETS, 'textures/block/trophy')
TABLE = os.path.join(RES, 'groid_trophies.json')
LANG = os.path.join(ASSETS, 'lang/en_us.json')
PACK = os.environ.get('GROID_PACK', os.path.expanduser('~/Documents/curseforge/minecraft/Instances/Groid Pack OG'))
HEAD = {"rotation": [0, 0, 0], "translation": [0, 2.67, 0], "scale": [1.333, 1.333, 1.333]}
DISPLAY = {"ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
           "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
           "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
           "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
           "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
           "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}}
GUI_ROT = [30, 225, 0]
GUI_FILL = 15 / 16                      # of the slot the icon's longest side takes


# ---- the table ----

def slug(boss):
    return re.sub(r'[^a-z0-9]', '_', boss) + '_trophy'


def table():
    return json.load(open(TABLE)) if os.path.exists(TABLE) else []


def save_table(rows):
    rows.sort(key=lambda r: (-r['tier'], r['id']))
    with open(TABLE, 'w') as f:
        f.write('[\n' + ',\n'.join('  ' + json.dumps(r) for r in rows) + '\n]\n')


def put(row):
    save_table([r for r in table() if r['id'] != row['id']] + [row])


def row_of(tid):
    for r in table():
        if r['id'] == tid:
            return r
    raise SystemExit('no trophy ' + tid)


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        f.write(text)


# ---- generated files ----

def obj_bounds(tid):
    """The statue's own extent in block units (models may overhang their collision box)."""
    vs = [[float(x) for x in l.split()[1:4]] for l in open(os.path.join(MODELS, tid + '.obj')) if l.startswith('v ')]
    return [min(v[i] for v in vs) for i in range(3)], [max(v[i] for v in vs) for i in range(3)]


def gui_display(tid):
    """An inventory icon that fills its slot: the statue's corners turned as the GUI turns it, scaled to fit, recentred."""
    lo, hi = obj_bounds(tid)
    rx, ry = math.radians(GUI_ROT[0]), math.radians(GUI_ROT[1])
    pts = []
    for x in (lo[0], hi[0]):
        for y in (lo[1], hi[1]):
            for z in (lo[2], hi[2]):
                x0, y0, z0 = x - 0.5, y - 0.5, z - 0.5                   # the item is drawn about the block's centre
                x1, z1 = x0 * math.cos(ry) + z0 * math.sin(ry), -x0 * math.sin(ry) + z0 * math.cos(ry)
                y2 = y0 * math.cos(rx) - z1 * math.sin(rx)
                pts.append((x1, y2))
    w = max(p[0] for p in pts) - min(p[0] for p in pts)
    h = max(p[1] for p in pts) - min(p[1] for p in pts)
    s = round(GUI_FILL / max(w, h), 3)
    cx = (max(p[0] for p in pts) + min(p[0] for p in pts)) / 2
    cy = (max(p[1] for p in pts) + min(p[1] for p in pts)) / 2
    return {"rotation": GUI_ROT, "translation": [round(-cx * s * 16, 2), round(-cy * s * 16, 2), 0], "scale": [s, s, s]}


def materials(tid):
    return re.findall(r'^newmtl (\S+)\s+map_Kd \S+', open(os.path.join(MODELS, tid + '.mtl')).read(), re.M)


def mtl(tid, solo):
    """m0 is the trophy's own texture; any further material keeps its <id>_<n>.png. The solo one swaps m0 for <id>_solo."""
    out = []
    for m in materials(tid):
        tex = (tid + ('_solo' if solo else '')) if m == 'm0' else '%s_%s' % (tid, m[1:])
        out.append('newmtl %s\nmap_Kd groidcinematics:block/trophy/%s\n' % (m, tex))
    return '\n'.join(out)


def refresh_one(r):
    tid = r['id']
    has_solo = os.path.exists(os.path.join(TEXTURES, tid + '_solo.png'))
    base = {"loader": "forge:obj", "model": "groidcinematics:models/block/trophy/%s.obj" % tid, "flip_v": True, "automatic_culling": False,
            "shade_quads": True, "render_type": "minecraft:cutout", "textures": {"particle": "groidcinematics:block/trophy/" + tid}}
    write(os.path.join(MODELS, tid + '.mtl'), mtl(tid, False))
    write(os.path.join(MODELS, tid + '.json'), json.dumps(base))
    if has_solo:
        write(os.path.join(MODELS, tid + '_solo.mtl'), mtl(tid, True))
        own = os.path.exists(os.path.join(MODELS, tid + '_solo.obj'))       # its last phase is another body (Ashlord's bones)
        write(os.path.join(MODELS, tid + '_solo.json'), json.dumps(dict(base, mtl_override="groidcinematics:models/block/trophy/%s_solo.mtl" % tid,
                                                                         model="groidcinematics:models/block/trophy/%s.obj" % (tid + ('_solo' if own else '')),
                                                                         textures={"particle": "groidcinematics:block/trophy/%s_solo" % tid})))
    variants = {}
    for solo in ('false', 'true'):
        model = 'groidcinematics:block/trophy/' + tid + ('_solo' if solo == 'true' and has_solo else '')
        for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
            variants['facing=%s,solo=%s' % (facing, solo)] = dict({"model": model}, **({"y": y} if y else {}))
    write(os.path.join(ASSETS, 'blockstates', tid + '.json'), json.dumps({"variants": variants}))
    display = dict(DISPLAY, gui=gui_display(tid), head=r.get('head', HEAD))
    write(os.path.join(ASSETS, 'models/item', tid + '.json'), json.dumps(      # drawn by TrophyItemRenderer: a solo one is gilded
        {"parent": "builtin/entity", "gui_light": "side", "textures": {"particle": "groidcinematics:block/trophy/" + tid}, "display": display}))
    write(os.path.join(RES, 'data/groidcinematics/loot_tables/blocks', tid + '.json'), json.dumps({
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                                              "entries": [{"type": "minecraft:item", "name": "groidcinematics:" + tid}]}],   # a solo mark: TrophySoloLoot
        "random_sequence": "groidcinematics:blocks/" + tid}))


def gold_glint():
    """The solo trophies' glint: the enchantment glint's own pattern (misc/enchanted_glint_entity, from the game's jar), brighter, in gold."""
    from PIL import Image
    glint = asset('minecraft:misc/enchanted_glint_entity').convert('RGB')
    im = Image.new('RGB', glint.size)
    src, px = glint.load(), im.load()
    for y in range(glint.size[1]):
        for x in range(glint.size[0]):
            k = min(1.0, (max(src[x, y]) / 255) ** 0.6 * 1.9)        # brighter than the enchantment's: it must read on dark statues
            px[x, y] = (int(255 * k), int(195 * k), int(75 * k))
    out = os.path.join(ASSETS, 'textures/misc/trophy_gold_glint.png')
    os.makedirs(os.path.dirname(out), exist_ok=True)
    im.save(out)


def refresh():
    rows = table()
    names = json.load(open(LANG))
    for r in rows:
        if 'item' not in r:                                             # another mod's trophy: its own files
            refresh_one(r)
            if 'block.groidcinematics.' + r['id'] not in names and 'name' in r:
                names['block.groidcinematics.' + r['id']] = r['name'] + ' Trophy'
    with open(LANG, 'w') as f:
        json.dump(dict(sorted(names.items())), f, indent=2, ensure_ascii=False)
        f.write('\n')
    gold_glint()
    print('refreshed', len(rows))


# ---- solo looks: a boss's later phase, cut out the way its trophy texture was ----

_JARS = {}


def jars(ns):
    """The pack's mod jars that hold assets/<ns>/ (indexed once per run)."""
    if not _JARS:
        for j in glob.glob(os.path.join(PACK, 'mods', '*.jar')):
            try:
                with zipfile.ZipFile(j) as z:
                    for n in {n.split('/')[1] for n in z.namelist() if n.startswith('assets/') and n.count('/') > 1}:
                        _JARS.setdefault(n, []).append(j)
            except zipfile.BadZipFile:
                pass
    return _JARS.get(ns, [])


def asset(spec):
    """PIL image of namespace:path (under textures/, no .png): our own resources, else the pack's mod jars."""
    from PIL import Image
    ns, path = spec.split(':', 1)
    rel = 'assets/%s/textures/%s.png' % (ns, path)
    own = os.path.join(RES, rel)
    if os.path.exists(own):
        return Image.open(own).convert('RGBA')
    for j in jars(ns) + glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/*/client-extra.jar')):
        with zipfile.ZipFile(j) as z:
            if rel in z.namelist():
                return Image.open(io.BytesIO(z.read(rel))).convert('RGBA')
    raise SystemExit('texture not found: ' + spec)


def face_rects(tid, w, h):
    """Each OBJ face's rectangle on the m0 texture, in pixels."""
    vt, rects, mat = [], [], 'm0'
    for l in open(os.path.join(MODELS, tid + '.obj')):
        p = l.split()
        if not p:
            continue
        if p[0] == 'vt':
            vt.append((float(p[1]), float(p[2])))
        elif p[0] == 'usemtl':
            mat = p[1]
        elif p[0] == 'f' and mat == 'm0':
            uv = [vt[int(q.split('/')[1]) - 1] for q in p[1:]]
            xs, ys = [u * w for u, v in uv], [(1 - v) * h for u, v in uv]
            r = (round(min(xs)), round(min(ys)), round(max(xs)), round(max(ys)))
            if r[2] > r[0] and r[3] > r[1] and r not in rects:
                rects.append(r)
    return rects


def solo(tid, layers):
    src_spec = next((l[5:] for l in layers if l.startswith('from=')), None)
    pins = {}                                                           # pin=x,y:sx,sy: the packed face at x,y is the source's at sx,sy
    for l in layers:
        if l.startswith('pin='):
            a_, b_ = l[4:].split(':')
            pins[tuple(int(v) for v in a_.split(','))] = tuple(int(v) for v in b_.split(','))
    clears = [tuple(int(v) for v in l[6:].split(',')) for l in layers if l.startswith('clear=')]   # source pixels made clear: a part shed
    opts = [l for l in layers if '=' in l]
    layers = [l for l in layers if '=' not in l]
    import numpy as np
    from PIL import Image
    packed = np.array(Image.open(os.path.join(TEXTURES, tid + '.png')).convert('RGBA'))
    H, W = packed.shape[:2]
    rects = face_rects(tid, W, H)
    first = layers[0].split('@')[0]
    top = asset(first)
    ns = first.split(':')[0]
    folder = 'assets/%s/textures/%s/' % (ns, os.path.dirname(first.split(':', 1)[1]))

    def places(src, r):
        x0, y0, x1, y1 = r
        patch = packed[y0:y1, x0:x1]
        if patch.shape[0] > src.shape[0] or patch.shape[1] > src.shape[1]:
            return []
        win = np.lib.stride_tricks.sliding_window_view(src, patch.shape)[:, :, 0]
        return list(zip(*np.nonzero(np.all(win == patch, axis=(2, 3, 4)))))

    # the texture the trophy was cut from: same size as the first layer, in the same folder, matching the most faces
    import difflib
    best, best_hits = None, -1
    near = os.path.basename(first.split(':', 1)[1])
    pool = [(src_spec, asset(src_spec))] if src_spec else sorted(candidates(ns, folder, top.size), key=lambda c: -difflib.SequenceMatcher(None, os.path.basename(c[0]), near).ratio())
    for path, im in pool:
        src = np.array(im)
        hits = sum(1 for r in rects if places(src, r))
        if hits > best_hits:
            best, best_hits = (path, src), hits
        if hits == len(rects):                                          # every face found: this is it
            break
    if best is None or best_hits < len(rects) * 0.5:                    # a few faces may come from another texture: they stay as they are
        raise SystemExit('%s: no texture in %s matches its faces (%d/%d)' % (tid, folder, best_hits, len(rects)))
    look = Image.fromarray(best[1])
    solid = (best[1][:, :, 3] > 0).sum()
    for spec in layers:
        name, _, alpha = spec.partition('@')                            # tex@0.6: always laid over, at that strength (a ghost, an armor glow)
        layer = asset(name).resize(look.size, Image.NEAREST)                       # a layer may be drawn at another resolution
        if alpha:
            a = np.array(layer)
            a[:, :, 3] = (a[:, :, 3] * float(alpha)).astype(np.uint8)
            look.alpha_composite(Image.fromarray(a))
        elif (np.array(layer)[:, :, 3] > 0).sum() >= solid * 0.5:
            look = layer                                                # a whole phase texture: it replaces (its clear pixels hide parts, as armor shed)
        else:
            look.alpha_composite(layer)                                 # a glow or eyes: over it
    look = np.array(look)
    for x0, y0, x1, y1 in clears:
        look[y0:y1, x0:x1, 3] = 0
    out, last = packed.copy(), (0, 0)
    for r in rects:
        if (r[0], r[1]) in pins:
            x, y = pins[(r[0], r[1])]
        else:
            found = places(best[1], r)
            if not found:
                continue
            y, x = min(found, key=lambda p: abs(p[0] - last[0]) + abs(p[1] - last[1]))     # a uniform face matches many places: the nearest (or pin= it)
        last = (y, x)
        x0, y0, x1, y1 = r
        out[y0:y1, x0:x1] = look[y:y + (y1 - y0), x:x + (x1 - x0)]
    Image.fromarray(out).save(os.path.join(TEXTURES, tid + '_solo.png'))
    r = row_of(tid)
    r['solo'] = opts + layers
    put(r)
    refresh_one(r)
    print(tid, 'cut from', best[0], '%d/%d faces' % (best_hits, len(rects)))


def candidates(ns, folder, size):
    from PIL import Image
    seen = set()
    own = os.path.join(RES, folder)
    if os.path.isdir(own):
        for f in sorted(os.listdir(own)):
            if f.endswith('.png'):
                im = Image.open(os.path.join(own, f)).convert('RGBA')
                if im.size == size:
                    seen.add(folder + f)
                    yield folder + f, im
    for j in jars(ns):
        with zipfile.ZipFile(j) as z:
            for n in z.namelist():
                if n.startswith(folder) and n.endswith('.png') and n not in seen:
                    im = Image.open(io.BytesIO(z.read(n))).convert('RGBA')
                    if im.size == size:
                        seen.add(n)
                        yield n, im


# ---- new trophies from a boss's own model, through Blockbench ----

def bb():
    import bb_mcp
    return bb_mcp


def ev(code):
    out = bb().tool('risky_eval', {'code': code})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return json.loads(out)


def fresh(name, fmt):
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb().tool('create_project', {'name': name, 'format': fmt})


def decompiled(jar, cls, tid):
    """ForgeFlower's source of one class of a jar, cached under tools/.cache/trophy/<id>."""
    import subprocess
    cache = os.path.join(ROOT, 'tools/.cache/trophy', tid)
    dec = os.path.join(cache, 'dec')
    out = os.path.join(dec, cls.split('/')[-1] + '.java')
    if not os.path.exists(out):
        with zipfile.ZipFile(jar) as z:
            z.extract(cls + '.class', os.path.join(cache, 'classes'))
        ff = [f for f in glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar')) if f.endswith('.jar')]
        os.makedirs(dec, exist_ok=True)
        subprocess.run(['java', '-jar', ff[0], '-dgs=1', os.path.join(cache, 'classes', cls + '.class'), dec], check=True, capture_output=True)
    return open(out).read()


def load_java(jar, cls, tid):
    """A vanilla LayerDefinition model (createBodyLayer), rebuilt as bb_obliterator.py does."""
    import bb_obliterator as bo
    src = decompiled(jar, cls, tid)
    import re                                                         # a layer built with a CubeDeformation argument (Archaion's): the plain one
    src = re.sub(r'(createBodyLayer)\(CubeDeformation \w+\)', r'\1()', src)
    src = re.sub(r',\s*deform\)', ', new CubeDeformation(0.0F))', src)
    src = re.sub(r'\((int|float|double|MeshDefinition|PartDefinition)\)\s*', '', src)   # the decompiler's casts: (int)512, (float)-44.0f
    for k, v in bo.NAMES.items():
        src = src.replace(k, v)
    bo.model_source = lambda: src
    print('cubes', bo.load_model())


def load_citadel(jar, cls, tid):
    """A Citadel AdvancedEntityModel (setRotationPoint, setTextureOffset(..).addBox(..), addChild, setRotateAngle), parsed as
    bb_tremor.py parses Tremorzilla's."""
    import bb_obliterator as bo
    import bb_tremor as bt
    src = decompiled(jar, cls, tid)
    name = cls.split('/')[-1]
    tw = re.search(r'this\.(?:texWidth|textureWidth) = (\d+);', src)
    th = re.search(r'this\.(?:texHeight|textureHeight) = (\d+);', src)
    bt.source = lambda: src.replace('public %s()' % name, 'public TremorzillaModel()')
    parts = bt.parse()
    for bone, axis, v in re.findall(r'this\.(\w+)\.rotateAngle([XYZ]) = (-?[\d.]+)F;', src):     # MCreator sets the angles one by one
        for p in parts:
            if p[0] == bone:
                p[3][ord(axis) - ord('X')] = float(v)
    bo.parse_model = lambda: (parts, (int(tw.group(1)) if tw else 64, int(th.group(1)) if th else 64))
    print('cubes', bo.load_model())


def fit(obj_text, tid):
    """Rescales Blockbench's OBJ into a statue on the block floor and rewrites it in the trophy format; returns (obj, box)."""
    vs, vts, faces = [], [], []
    for line in obj_text.splitlines():
        p = line.split()
        if not p:
            continue
        if p[0] == 'v':
            vs.append([float(x) for x in p[1:4]])
        elif p[0] == 'vt':
            vts.append([float(x) for x in p[1:3]])
        elif p[0] == 'f':
            faces.append([tuple(int(i) for i in q.split('/')[:2]) for q in p[1:]])
    lo = [min(v[i] for v in vs) for i in range(3)]
    hi = [max(v[i] for v in vs) for i in range(3)]
    w, h, d = (hi[0] - lo[0]) * 16, (hi[1] - lo[1]) * 16, (hi[2] - lo[2]) * 16
    s = min(16 / max(w, d), 24 / h)
    cx, cz = (lo[0] + hi[0]) / 2, (lo[2] + hi[2]) / 2
    out = ['# generated by tools/gen_trophies.py', 'mtllib groidcinematics:models/block/trophy/%s.mtl' % tid, 'o layer0', 'usemtl m0']
    n = 0
    for f in faces:                                     # each face its own vertices, as the older trophies are written
        for vi, ti in f:
            v = vs[vi - 1]
            out.append('v %.5f %.5f %.5f' % (0.5 + (v[0] - cx) * s, (v[1] - lo[1]) * s, 0.5 + (v[2] - cz) * s))
        for vi, ti in f:
            out.append('vt %.6f %.6f' % tuple(vts[ti - 1]))
        out.append('f ' + ' '.join('%d/%d' % (n + k + 1, n + k + 1) for k in range(len(f))))
        n += len(f)
    box = [round(8 - w * s / 2, 2), 0.0, round(8 - d * s / 2, 2), round(8 + w * s / 2, 2), round(h * s, 2), round(8 + d * s / 2, 2)]
    return '\n'.join(out) + '\n', box


def stack(paths):
    """PNG bytes of these textures laid over one another (a skin, then its glow): each <jar>!<path>, a bare assets/ path (the jar
    before it), or a file."""
    from PIL import Image
    ims, jar = [], None
    for p in paths:
        if '!' in p:
            jar, p = p.split('!', 1)
        if p.startswith('assets/'):
            with zipfile.ZipFile(jar) as z:
                ims.append(Image.open(io.BytesIO(z.read(p))).convert('RGBA'))
        else:
            ims.append(Image.open(os.path.abspath(p)).convert('RGBA'))
    for im in ims[1:]:
        ims[0].alpha_composite(im.resize(ims[0].size, Image.NEAREST))
    out = io.BytesIO()
    ims[0].save(out, 'PNG')
    return out.getvalue()


def build(opt, tid, part):
    """The boss's model open in Blockbench, cut down to one bone and its children when {@code part} is given; returns its texture."""
    if 'geo' in opt:
        fresh(tid, 'bedrock')
        geo = opt['geo']
        if '!' in geo:                                                # <jar>!<path in jar>
            jar, inner = geo.split('!', 1)
            with zipfile.ZipFile(jar) as z:
                geo = os.path.join(ROOT, 'tools/.cache/trophy', tid, os.path.basename(inner))
                os.makedirs(os.path.dirname(geo), exist_ok=True)
                open(geo, 'wb').write(z.read(inner))
        print(bb().tool('from_geo_json', {'geojson': os.path.abspath(geo)}).splitlines()[0])
        texs = []
        for t in opt['tex'].split('+'):                               # each <png> or <jar>!<path in jar>
            if '!' in t:
                jar, inner = t.split('!', 1)
                with zipfile.ZipFile(jar) as z:
                    texs.append(z.read(inner))
            else:
                texs.append(open(os.path.abspath(t), 'rb').read())
    else:
        kind = 'citadel' if 'citadel' in opt else 'java'
        jar, cls = opt[kind]
        fresh(tid, 'modded_entity')
        (load_citadel if kind == 'citadel' else load_java)(jar, cls, tid)
        with zipfile.ZipFile(jar) as z:
            texs = [z.read(t) for t in opt['tex'].split('+')]
    from PIL import Image                                             # a+b: b (a glow, eyes) laid over a
    layers = [Image.open(io.BytesIO(t)).convert('RGBA') for t in texs]
    for l in layers[1:]:
        layers[0].alpha_composite(l.resize(layers[0].size, Image.NEAREST))
    out = io.BytesIO()
    layers[0].save(out, 'PNG')
    tex = out.getvalue()
    if part:                                                          # just this bone and what hangs off it
        print('kept', ev('var keep = Group.all.find(g => g.name.toLowerCase() === %s); '
                         'Cube.all.concat(Mesh.all).forEach(c => { var p = c.parent, ok = false; while (p && p !== "root") { if (p === keep) { ok = true; break; } p = p.parent; } '
                         'if (!ok) c.remove(); }); Canvas.updateAll(); Cube.all.length + Mesh.all.length' % json.dumps(part.lower())))
    for bone in filter(None, opt.get('hide', '').split(',')):        # bones the phase does not show (Helvar's helmet in his second)
        print('hid', bone, ev('var h = Group.all.find(g => g.name === %s), n = 0; Cube.all.concat(Mesh.all).forEach(c => { var p = c.parent; '
                              'while (p && p !== "root") { if (p === h) { c.remove(); n++; break; } p = p.parent; } }); n' % json.dumps(bone)))
    for r in filter(None, opt.get('rot', '').split(';')):            # bone:axis:degrees, its rest rotation replaced (a jaw closed)
        bone, axis, deg = r.split(':')
        ev('var b = Group.all.find(g => g.name === %s); b.rotation[%d] = %s; Canvas.updateAll(); true' % (json.dumps(bone), 'xyz'.index(axis), float(deg)))
    return tex


def add(args):
    boss, name, tier = args[0], args[1], int(args[2])
    opt, i = {}, 3
    while i < len(args):
        k = args[i].lstrip('-')
        n = 2 if k in ('java', 'citadel') else 1
        opt[k] = args[i + 1:i + 1 + n] if n > 1 else args[i + 1]
        i += 1 + n
    tid = slug(boss)
    tex = build(opt, tid, opt.get('part'))
    obj, box = fit(ev('Codecs.obj.compile()'), tid)
    for f in (tid + '_solo.obj', tid + '_solo.json', tid + '_solo.mtl'):    # a new model: its solo look has to be cut again
        if os.path.exists(os.path.join(MODELS, f)):
            os.remove(os.path.join(MODELS, f))
    write(os.path.join(MODELS, tid + '.obj'), obj)
    write(os.path.join(MODELS, tid + '.mtl'), 'newmtl m0\nmap_Kd groidcinematics:block/trophy/%s\n' % tid)
    os.makedirs(TEXTURES, exist_ok=True)
    open(os.path.join(TEXTURES, tid + '.png'), 'wb').write(tex)
    old = next((r for r in table() if r['id'] == tid), {})
    row = dict(old, id=tid, boss=boss, tier=tier, name=name, box=box, built=' '.join(a for a in args[3:] if not os.path.isabs(a)),
               sound=opt.get('sound', old.get('sound', '')), pitch=float(opt.get('pitch', old.get('pitch', 1.0))),
               particles=opt['particles'].split('|') if 'particles' in opt else old.get('particles', ['minecraft:poof', 'minecraft:crit']))
    row.pop('solo', None)                                            # a new model: its solo look has to be cut again
    if os.path.exists(os.path.join(TEXTURES, tid + '_solo.png')):
        os.remove(os.path.join(TEXTURES, tid + '_solo.png'))
    put(row)
    refresh()
    print(tid, box)


def body(args):
    """A solo trophy that is another body of the boss's rig (its last phase as other bones, as Ashlord's skull): <id>_solo.obj,
    with the rig's full texture as <id>_solo.png. Same options as add (--geo/--java/--citadel, --tex, --part, --hide, --rot);
    --like plain sizes and places it as the plain statue (when that one was not cut by fit: the Paladin's overhangs its block)."""
    tid, opt, i = args[0], {}, 1
    while i < len(args):
        k = args[i].lstrip('-')
        n = 2 if k in ('java', 'citadel') else 1
        opt[k] = args[i + 1:i + 1 + n] if n > 1 else args[i + 1]
        i += 1 + n
    tex = build(opt, tid, opt.get('part'))
    obj = fit(ev('Codecs.obj.compile()'), tid)[0]
    if opt.get('like') == 'plain':                  # the plain statue's size and place (it overhangs its block: the Paladin's plume)
        (plo, phi), lines = obj_bounds(tid), obj.splitlines()
        vs = [[float(x) for x in l.split()[1:4]] for l in lines if l.startswith('v ')]
        lo, hi = [min(v[i] for v in vs) for i in range(3)], [max(v[i] for v in vs) for i in range(3)]
        k = (phi[1] - plo[1]) / (hi[1] - lo[1])
        c = [(lo[i] + hi[i]) / 2 for i in range(3)]
        pc = [(plo[i] + phi[i]) / 2 for i in range(3)]
        obj = '\n'.join('v %.5f %.5f %.5f' % (pc[0] + (v[0] - c[0]) * k, plo[1] + (v[1] - lo[1]) * k, pc[2] + (v[2] - c[2]) * k)
                         if l.startswith('v ') else l for l, v in zip(lines, (
                             [float(x) for x in l.split()[1:4]] if l.startswith('v ') else None for l in lines))) + '\n'
    write(os.path.join(MODELS, tid + '_solo.obj'), obj)
    open(os.path.join(TEXTURES, tid + '_solo.png'), 'wb').write(tex)
    r = row_of(tid)
    r['solo'] = ['body=' + opt.get('part', '')]
    put(r)
    refresh_one(r)
    print(tid, 'solo body', opt.get('part'))


def grow(tid, k):
    """Both statues (plain and solo) k times their size about the middle of the floor, overhanging the block where they must (a long
    skull: Ashlord's). The collision box grows inside the block; the worn display shrinks back so it looks the same on a head.
    Recorded as the row's "grow"; run it again after add or body rebuild the statue."""
    k = float(k)
    for f in (tid + '.obj', tid + '_solo.obj'):
        p = os.path.join(MODELS, f)
        if os.path.exists(p):
            write(p, ''.join('v %.5f %.5f %.5f\n' % (0.5 + (v[0] - 0.5) * k, v[1] * k, 0.5 + (v[2] - 0.5) * k)
                             if l.startswith('v ') and (v := [float(x) for x in l.split()[1:4]]) else l
                             for l in open(p).read().splitlines(True)))
    r = row_of(tid)
    b = r['box']
    r['box'] = [round(max(0.0, 8 + (b[0] - 8) * k), 2), 0.0, round(max(0.0, 8 + (b[2] - 8) * k), 2),
                round(min(16.0, 8 + (b[3] - 8) * k), 2), round(min(24.0, b[4] * k), 2), round(min(16.0, 8 + (b[5] - 8) * k), 2)]
    h = dict(r.get('head', HEAD))                     # the display scales about the block's middle: the floor moves up by 8 px
    s = h['scale'][1]
    h['translation'] = [h['translation'][0], round(h['translation'][1] - 8 * s * (1 - 1 / k), 3), h['translation'][2]]
    h['scale'] = [round(x / k, 3) for x in h['scale']]
    r['head'] = h
    r['grow'] = round(r.get('grow', 1.0) * k, 3)
    put(r)
    refresh_one(r)
    print(tid, 'grown', r['grow'], r['box'])


def external(item, boss, tier):
    tid = item.split(':')[1] if item.split(':')[1].startswith(item.split(':')[0]) else item.replace(':', '_')
    put({'id': tid, 'item': item, 'boss': boss, 'tier': int(tier)})
    print(tid)


# ---- the pack's side, once ----

def pack(pack_dir):
    """The pack stops making trophies (startup_scripts/boss_trophies.js and its assets, server_scripts/trophy_effects.js) and stops
    giving them (boss_rewards.js); Groid World does all of it. Worlds lose the old kubejs:*_trophy items, which is expected."""
    kj = os.path.join(pack_dir, 'kubejs')
    br = os.path.join(kj, 'server_scripts/boss_rewards.js')
    s = open(br).read()
    i = s.find("// Item id for a boss's trophy")
    if i >= 0:
        j = s.index('\n}\n', s.index('function giveTrophy(')) + 3
        s = s[:i] + "// Trophies are Groid World's since 0.107.0: it gives them from the fight log (trophy/TrophyRewards).\n" + s[j:]
        s = s.replace('    giveTrophy(player, bossId)\n', '')
        assert 'giveTrophy' not in s and 'trophyItemId' not in s, 'boss_rewards.js still names giveTrophy'
        open(br, 'w').write(s)
    th = os.path.join(kj, 'server_scripts/trophy_heads.js')
    if os.path.exists(th):
        s = open(th).read().replace("  return id.indexOf('kubejs:') === 0 && id.slice(-7) === '_trophy'",
                                    "  return id.indexOf('groidcinematics:') === 0 && id.slice(-7) === '_trophy'")
        s = s.replace("(assets/kubejs/models/item/*_trophy.json)", "(Groid World's assets/groidcinematics/models/item/*_trophy.json)")
        open(th, 'w').write(s)
    sm = os.path.join(kj, 'SCRIPTS.md')
    if os.path.exists(sm):
        open(sm, 'w').write(open(sm).read().replace(
            "| `boss_trophies.js` | 66 placeable trophy blocks, one per boss (Twilight Forest excluded — it ships its own) |",
            "| ~~`boss_trophies.js`~~ | removed: trophies are Groid World's (docs/TROPHIES.md in GroidCinematics) |"))
    gone = []
    for rel in ['startup_scripts/boss_trophies.js', 'server_scripts/trophy_effects.js']:
        if os.path.exists(os.path.join(kj, rel)):
            os.remove(os.path.join(kj, rel))
            gone.append(rel)
    a = os.path.join(kj, 'assets/kubejs')
    for d in ['models/block', 'models/item', 'blockstates', 'textures/item']:
        for f in sorted(os.listdir(os.path.join(a, d))) if os.path.isdir(os.path.join(a, d)) else []:
            if re.match(r'.*_trophy(_\d+)?\.(json|obj|mtl|png)$', f):
                os.remove(os.path.join(a, d, f))
                gone.append(d + '/' + f)
    lang_file = os.path.join(a, 'lang/en_us.json')
    if os.path.exists(lang_file):
        d = json.load(open(lang_file))
        keep = {k: v for k, v in d.items() if not (k.startswith('block.kubejs.') and k.endswith('_trophy'))}
        with open(lang_file, 'w') as f:
            json.dump(keep, f, indent=1, ensure_ascii=False)
    print('pack: boss_rewards.js gives no trophies; removed %d files' % len(gone))


if __name__ == '__main__':
    cmd = sys.argv[1] if len(sys.argv) > 1 else ''
    if cmd == 'add':
        add(sys.argv[2:])
    elif cmd == 'solo':
        solo(sys.argv[2], sys.argv[3:])
    elif cmd == 'solos':                                              # a file of "<id> <tex> [<tex>...]" lines
        for line in open(sys.argv[2]):
            if line.split() and not line.startswith('#'):
                solo(line.split()[0], line.split()[1:])
    elif cmd == 'body':
        body(sys.argv[2:])
    elif cmd == 'grow':
        grow(sys.argv[2], sys.argv[3])
    elif cmd == 'external':
        external(*sys.argv[2:5])
    elif cmd == 'refresh':
        refresh()
    elif cmd == 'pack':
        pack(sys.argv[2])
    else:
        raise SystemExit(__doc__)
