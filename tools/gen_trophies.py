#!/usr/bin/env python3
"""Boss trophies: placeable statues of each boss, registered by Groid World (trophy/Trophies) from groid_trophies.json.

  python3 tools/gen_trophies.py migrate <pack dir>      one time: the kubejs trophies (startup_scripts/boss_trophies.js, assets/kubejs,
                                                       server_scripts/trophy_effects.js) moved into the mod, same ids in our namespace
  python3 tools/gen_trophies.py pack <pack dir>         the pack's side of the move, applied once WITH the jar that has the trophies
                                                       (a world opened between the two loses every trophy it holds): boss_rewards.js
                                                       gives groidcinematics:<id> (a soloist's with their name and time),
                                                       trophy_heads.js knows the new ids, and boss_trophies.js, trophy_effects.js and
                                                       assets/kubejs trophy files go to kubejs/.trophies_moved/ (the mod does all three now)
  python3 tools/gen_trophies.py add <boss id> "<Name>" <tier> --geo <file.geo.json> --tex <png> [--part <bone>] [--sound <id>
                                                       --pitch <p>] [--particles <a>|<b>]
  python3 tools/gen_trophies.py add <boss id> "<Name>" <tier> --java|--citadel <jar> <model class> --tex <png in jar> ...
                                                       a new trophy from the boss's own model and texture, built in Blockbench
                                                       (MCP plugin on :3000) and exported as OBJ, in its rest pose; --part keeps one
                                                       bone and its children (the head, as for Paimon, Tremorzilla, Evolved Dagonzilla)

A statue fits a block: its wider side spans 16 px (at most 24 px tall), centered, feet on the floor, facing north as the models are
built (the block turns it to face whoever places it). Outputs, all under GroidWorld/src/main/resources:
  groid_trophies.json                                  id, boss, tier, collision box, right-click sound and particles
  assets/groidcinematics/{blockstates,models/item}/<id>.json, models/block/trophy/<id>.{obj,mtl,json}, textures/block/trophy/<id>.png
  data/groidcinematics/loot_tables/blocks/<id>.json    drops itself, keeping a solo trophy's soloist and time
  lang en_us block.groidcinematics.<id>
Never hand-edit the outputs.
"""
import json
import os
import re
import shutil
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'GroidWorld/src/main/resources')
ASSETS = os.path.join(RES, 'assets/groidcinematics')
TABLE = os.path.join(RES, 'groid_trophies.json')
LANG = os.path.join(ASSETS, 'lang/en_us.json')
DISPLAY = {"gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]},
           "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
           "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
           "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
           "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
           "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
           "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
           "head": {"rotation": [0, 0, 0], "translation": [0, 2.67, 0], "scale": [1.333, 1.333, 1.333]}}


def slug(boss):
    return re.sub(r'[^a-z0-9]', '_', boss) + '_trophy'


def table():
    return json.load(open(TABLE)) if os.path.exists(TABLE) else []


def save_table(rows):
    rows.sort(key=lambda r: (-r['tier'], r['id']))
    with open(TABLE, 'w') as f:
        f.write('[\n' + ',\n'.join('  ' + json.dumps(r) for r in rows) + '\n]\n')


def lang(entries):
    d = json.load(open(LANG))
    d.update(entries)
    with open(LANG, 'w') as f:
        json.dump(dict(sorted(d.items())), f, indent=2, ensure_ascii=False)
        f.write('\n')


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        f.write(text)


def block_files(tid, display, obj_text, tex_src):
    """Everything one trophy needs besides its row; obj_text already in block space, material m0."""
    model = 'groidcinematics:block/trophy/' + tid
    write(os.path.join(ASSETS, 'models/block/trophy', tid + '.obj'), obj_text)
    write(os.path.join(ASSETS, 'models/block/trophy', tid + '.mtl'), 'newmtl m0\nmap_Kd groidcinematics:block/trophy/%s\n' % tid)
    write(os.path.join(ASSETS, 'models/block/trophy', tid + '.json'), json.dumps(
        {"loader": "forge:obj", "model": "groidcinematics:models/block/trophy/%s.obj" % tid, "flip_v": True, "automatic_culling": False,
         "shade_quads": True, "render_type": "minecraft:cutout", "textures": {"particle": "groidcinematics:block/trophy/" + tid}}))
    write(os.path.join(ASSETS, 'blockstates', tid + '.json'), json.dumps({"variants": {
        "facing=north": {"model": model}, "facing=east": {"model": model, "y": 90},
        "facing=south": {"model": model, "y": 180}, "facing=west": {"model": model, "y": 270}}}))
    write(os.path.join(ASSETS, 'models/item', tid + '.json'), json.dumps(      # drawn by TrophyItemRenderer: a solo one glints gold
        {"parent": "builtin/entity", "gui_light": "side", "textures": {"particle": "groidcinematics:block/trophy/" + tid}, "display": display}))
    tex = os.path.join(ASSETS, 'textures/block/trophy', tid + '.png')
    os.makedirs(os.path.dirname(tex), exist_ok=True)
    if isinstance(tex_src, bytes):
        open(tex, 'wb').write(tex_src)
    else:
        shutil.copyfile(tex_src, tex)
    write(os.path.join(RES, 'data/groidcinematics/loot_tables/blocks', tid + '.json'), json.dumps({
        "type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                                              "entries": [{"type": "minecraft:item", "name": "groidcinematics:" + tid, "functions": [
                                                  {"function": "minecraft:copy_nbt", "source": "block_entity", "ops": [
                                                      {"source": "Soloist", "target": "BlockEntityTag.Soloist", "op": "replace"},
                                                      {"source": "SoloMs", "target": "BlockEntityTag.SoloMs", "op": "replace"}]}]}]}],
        "random_sequence": "groidcinematics:blocks/" + tid}))


def gold_glint():
    """The solo trophies' glint (textures/misc/trophy_gold_glint.png): soft diagonal gold bands on black (the glint adds, black is none)."""
    from PIL import Image
    import math
    n = 128
    im = Image.new('RGB', (n, n))
    px = im.load()
    for y in range(n):
        for x in range(n):
            t = (x + y) / n * 2 * math.pi * 2
            k = max(0.0, math.sin(t)) ** 3 * 0.85 + max(0.0, math.sin(t * 3 + 1.3)) ** 6 * 0.35
            k = min(1.0, k)
            px[x, y] = (int(255 * k), int(185 * k), int(55 * k))
    out = os.path.join(ASSETS, 'textures/misc/trophy_gold_glint.png')
    os.makedirs(os.path.dirname(out), exist_ok=True)
    im.save(out)


def migrate(pack):
    kj = os.path.join(pack, 'kubejs')
    js = open(os.path.join(kj, 'startup_scripts/boss_trophies.js')).read()
    fx = open(os.path.join(kj, 'server_scripts/trophy_effects.js')).read()
    effects = {m.group(1): (m.group(2), float(m.group(3)), [m.group(4), m.group(5)]) for m in re.finditer(
        r"(\w+_trophy):\s*\{ s: '([^']+)', pitch: ([\d.]+), p: \['([^']+)', '([^']+)'\] \}", fx)}
    names = json.load(open(os.path.join(kj, 'assets/kubejs/lang/en_us.json')))
    rows, entries = [], {}
    rebuilt = {r['id'] for r in table() if 'built' in r}              # rebuilt here with add: never overwritten by the kubejs copy
    for m in re.finditer(r"'(\w+_trophy)': \{ tier: (\d), boss: '([^']+)', box: \[([^\]]+)\] \}", js):
        tid, tier, boss, box = m.group(1), int(m.group(2)), m.group(3), [float(v) for v in m.group(4).split(',')]
        if tid in rebuilt:
            continue
        a = os.path.join(kj, 'assets/kubejs')
        obj = open(os.path.join(a, 'models/block', tid + '.obj')).read()
        obj = obj.replace('kubejs:models/block/%s.mtl' % tid, 'groidcinematics:models/block/trophy/%s.mtl' % tid)
        obj = obj.replace('# generated by trophy_tools/export_blocks.py', '# generated by trophy_tools/export_blocks.py; moved by tools/gen_trophies.py')
        display = json.load(open(os.path.join(a, 'models/item', tid + '.json')))['display']
        block_files(tid, display, obj, os.path.join(a, 'textures/item', tid + '.png'))
        mtl = open(os.path.join(a, 'models/block', tid + '.mtl')).read()                  # some carry a second material (tid_1.png)
        write(os.path.join(ASSETS, 'models/block/trophy', tid + '.mtl'), mtl.replace('kubejs:item/', 'groidcinematics:block/trophy/'))
        for extra in re.findall(r'kubejs:item/(%s_\d+)' % tid, mtl):
            shutil.copyfile(os.path.join(a, 'textures/item', extra + '.png'), os.path.join(ASSETS, 'textures/block/trophy', extra + '.png'))
        s, pitch, parts = effects.get(tid, ('', 1.0, ['minecraft:poof', 'minecraft:crit']))
        rows.append({'id': tid, 'boss': boss, 'tier': tier, 'box': box, 'sound': s, 'pitch': pitch, 'particles': parts})
        entries['block.groidcinematics.' + tid] = names['block.kubejs.' + tid]
    have = {r['id'] for r in rows}
    save_table([r for r in table() if r['id'] not in have] + rows)
    lang(entries)
    print('migrated', len(rows))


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


def load_java(jar, cls, tid):
    """A vanilla LayerDefinition model (createBodyLayer), rebuilt as bb_obliterator.py does."""
    import bb_obliterator as bo
    src = decompiled(jar, cls, tid)
    for k, v in bo.NAMES.items():
        src = src.replace(k, v)
    bo.model_source = lambda: src
    print('cubes', bo.load_model())


def decompiled(jar, cls, tid):
    """ForgeFlower's source of one class of a jar, cached under tools/.cache/trophy/<id>."""
    import glob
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


def export_obj():
    """The open project as OBJ text in block units (1 = 16 px), one material."""
    return ev('Codecs.obj.compile()')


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
    for f in faces:                                     # each face its own vertices, as the existing trophies are written
        for vi, ti in f:
            v = vs[vi - 1]
            out.append('v %.5f %.5f %.5f' % (0.5 + (v[0] - cx) * s, (v[1] - lo[1]) * s, 0.5 + (v[2] - cz) * s))
        for vi, ti in f:
            out.append('vt %.6f %.6f' % tuple(vts[ti - 1]))
        out.append('f ' + ' '.join('%d/%d' % (n + k + 1, n + k + 1) for k in range(len(f))))
        n += len(f)
    box = [round(8 - w * s / 2, 2), 0.0, round(8 - d * s / 2, 2), round(8 + w * s / 2, 2), round(h * s, 2), round(8 + d * s / 2, 2)]
    return '\n'.join(out) + '\n', box


def add(args):
    boss, name, tier = args[0], args[1], int(args[2])
    opt = {}
    i = 3
    while i < len(args):
        k = args[i].lstrip('-')
        n = 2 if k in ('java', 'citadel') else 1
        opt[k] = args[i + 1:i + 1 + n] if n > 1 else args[i + 1]
        i += 1 + n
    tid = slug(boss)
    if 'geo' in opt:
        fresh(tid, 'bedrock')
        print(bb().tool('from_geo_json', {'geojson': os.path.abspath(opt['geo'])}).splitlines()[0])
        tex = os.path.abspath(opt['tex'])
    else:
        kind = 'citadel' if 'citadel' in opt else 'java'
        jar, cls = opt[kind]
        fresh(tid, 'modded_entity')
        (load_citadel if kind == 'citadel' else load_java)(jar, cls, tid)
        with zipfile.ZipFile(jar) as z:
            tex = z.read(opt['tex'])
    if 'part' in opt:                                                # just this bone and what hangs off it (a head, for most)
        print('kept', ev('var keep = Group.all.find(g => g.name.toLowerCase() === %s); '
                         'Cube.all.slice().forEach(c => { var p = c.parent, ok = false; while (p && p !== "root") { if (p === keep) { ok = true; break; } p = p.parent; } '
                         'if (!ok) c.remove(); }); Canvas.updateAll(); Cube.all.length' % json.dumps(opt['part'].lower())))
    obj, box = fit(export_obj(), tid)
    block_files(tid, DISPLAY, obj, tex)
    row = {'id': tid, 'boss': boss, 'tier': tier, 'box': box, 'built': ' '.join(a for a in args[3:] if not os.path.isabs(a)), 'sound': opt.get('sound', ''), 'pitch': float(opt.get('pitch', 1.0)),
           'particles': opt.get('particles', 'minecraft:poof|minecraft:crit').split('|')}
    save_table([r for r in table() if r['id'] != tid] + [row])
    lang({'block.groidcinematics.' + tid: name + ' Trophy'})
    print(tid, box)


def edit(path, pairs):
    s = open(path).read()
    for a, b in pairs:
        if b in s and a not in s:
            continue                                            # already applied
        assert s.count(a) == 1, (path, a[:80])
        s = s.replace(a, b)
    open(path, 'w').write(s)


def pack(pack_dir):
    kj = os.path.join(pack_dir, 'kubejs')
    edit(os.path.join(kj, 'server_scripts/boss_rewards.js'), [
        ("""// Item id for a boss's trophy, matching the slug export_blocks.py writes:
// '<mod>_<entity>_trophy' in the kubejs namespace.
function trophyItemId(bossId) {
  return 'kubejs:' + bossId.replace(/[^a-z0-9]/g, '_') + '_trophy'
}""", """// Item id for a boss's trophy: '<mod>_<entity>_trophy', registered by Groid World
// (trophy/Trophies; tools/gen_trophies.py) since 0.105.0, KubeJS's before that.
function trophyItemId(bossId) {
  return 'groidcinematics:' + bossId.replace(/[^a-z0-9]/g, '_') + '_trophy'
}"""),
        ("""function giveTrophy(player, bossId) {""", """// solo: {name, ms} for a soloist's trophy, which keeps both (BlockEntityTag) and glints.
function giveTrophy(player, bossId, solo) {"""),
        ("""    var stack = Item.of(id)
""", """    var stack = solo
      ? Item.of(id, '{BlockEntityTag:{Soloist:"' + solo.name + '"' + (solo.ms != null ? ',SoloMs:' + solo.ms + 'L' : '') + '}}')
      : Item.of(id)
"""),
        ("""          'startup_scripts/boss_trophies.js loaded? (warned once)')""", """          'Groid World 0.105.0+ installed? (warned once)')"""),
        ("""    giveTrophy(player, bossId)
    if (isFinisher && share >= SOLO_SHARE) soloists.push(player)""", """    // a soloist's trophy is given below, once the fight's time is known
    if (isFinisher && share >= SOLO_SHARE) soloists.push(player)
    else giveTrophy(player, bossId)"""),
        ("""  soloists.forEach(function (sp) {
    try {
      sp.give(Item.of('kubejs:solo_sigil'""", """  soloists.forEach(function (sp) {
    giveTrophy(sp, bossId, { name: sp.profile.name, ms: durationMs })
    try {
      sp.give(Item.of('kubejs:solo_sigil'"""),
    ])
    edit(os.path.join(kj, 'server_scripts/trophy_heads.js'), [
        ("""  return id.indexOf('kubejs:') === 0 && id.slice(-7) === '_trophy'""",
         """  return (id.indexOf('groidcinematics:') === 0 || id.indexOf('kubejs:') === 0) && id.slice(-7) === '_trophy'"""),
        ("""// trophy item model's display.head (assets/kubejs/models/item/*_trophy.json).""",
         """// trophy item model's display.head (Groid World's assets/groidcinematics/models/item/*_trophy.json)."""),
    ])
    edit(os.path.join(kj, 'SCRIPTS.md'), [
        ("| `boss_trophies.js` | 66 placeable trophy blocks, one per boss (Twilight Forest excluded — it ships its own) |",
         "| ~~`boss_trophies.js`~~ | moved into Groid World 0.105.0 (trophy/Trophies, tools/gen_trophies.py); the old files are in `.trophies_moved/` |"),
    ])
    moved = os.path.join(kj, '.trophies_moved')
    rows = table()
    for rel in ['startup_scripts/boss_trophies.js', 'server_scripts/trophy_effects.js']:
        if os.path.exists(os.path.join(kj, rel)):
            os.makedirs(os.path.join(moved, os.path.dirname(rel)), exist_ok=True)
            shutil.move(os.path.join(kj, rel), os.path.join(moved, rel))
    a = os.path.join(kj, 'assets/kubejs')
    for d in ['models/block', 'models/item', 'blockstates', 'textures/item']:
        for f in sorted(os.listdir(os.path.join(a, d))) if os.path.isdir(os.path.join(a, d)) else []:
            if any(f.startswith(r['id']) for r in rows):
                os.makedirs(os.path.join(moved, 'assets/kubejs', d), exist_ok=True)
                shutil.move(os.path.join(a, d, f), os.path.join(moved, 'assets/kubejs', d, f))
    lang_file = os.path.join(a, 'lang/en_us.json')
    if os.path.exists(lang_file):
        d = json.load(open(lang_file))
        keep = {k: v for k, v in d.items() if not (k.startswith('block.kubejs.') and k.endswith('_trophy'))}
        if len(keep) != len(d):
            os.makedirs(os.path.join(moved, 'assets/kubejs/lang'), exist_ok=True)
            shutil.copyfile(lang_file, os.path.join(moved, 'assets/kubejs/lang/en_us.json'))
            with open(lang_file, 'w') as f:
                json.dump(keep, f, indent=1, ensure_ascii=False)
    print('pack switched; old files in', moved)


if __name__ == '__main__':
    if sys.argv[1] == 'migrate':
        migrate(sys.argv[2])
        gold_glint()
    elif sys.argv[1] == 'pack':
        pack(sys.argv[2])
    elif sys.argv[1] == 'add':
        add(sys.argv[2:])
    else:
        raise SystemExit(__doc__)
