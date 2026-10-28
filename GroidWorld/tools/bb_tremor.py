#!/usr/bin/env python3
"""Alex's Caves' Tremorzilla in Blockbench (MCP plugin live on :3000), to design poses for it without the game.

Its model is Citadel's (AdvancedModelBox: setRotationPoint, setTextureOffset(..).addBox(..), addChild, setRotateAngle), decompiled
from libs/alexscaves-*.jar with ForgeFlower and rebuilt the way bb_obliterator.py rebuilds a vanilla model.

  python3 tools/bb_tremor.py <poses.json> <out.png>

poses.json: {"pose name": {"bone": {"rot": [x, y, z], "pos": [x, y, z]}, ...}, ...} in the numbers our Performance poses take
(engine:perform Pose on the model's bones, client/TremorActing): degrees added to the bone's rotation, model units added to its
rotation point (+y down). A pose may carry "_body": {"rot": [pitch, 0, roll], "pos": [x, y, z]}: the whole model turned about
its feet, as the renderer turns it. Cameras: VIEW ("x,y,z;..." model units), MID = target height.
"""
import glob
import json
import os
import re
import subprocess
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp
import bb_obliterator as bo

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'tremor')
CLS = 'com/github/alexmodguy/alexscaves/client/model/TremorzillaModel'
TEX = 'assets/alexscaves/textures/entity/tremorzilla/tremorzilla.png'


def jar():
    return sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'alexscaves-*.jar')))[-1]


def source():
    dec = os.path.join(CACHE, 'dec')
    out = os.path.join(dec, 'TremorzillaModel.java')
    if not os.path.exists(out):
        os.makedirs(dec, exist_ok=True)
        src = os.path.join(CACHE, 'classes')
        with zipfile.ZipFile(jar()) as z:
            z.extract(CLS + '.class', src)
        ff = [f for f in glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar')) if f.endswith('.jar')]
        if not ff:
            raise SystemExit('ForgeFlower not found in the Gradle cache (run a ./gradlew build once)')
        subprocess.run(['java', '-jar', ff[0], '-dgs=1', os.path.join(src, CLS + '.class'), dec], check=True, capture_output=True)
    return open(out).read()


NUM = r'(-?[\d.]+)F?'


def parse():
    """[(name, parent, pivot, rot radians, cubes)] in the order the constructor builds them."""
    s = source()
    s = s[s.index('public TremorzillaModel()'):]
    s = s[:s.index('\n   }\n')]
    pivot, rot, parent, cubes, order = {}, {}, {}, {}, []
    for line in s.splitlines():
        line = line.strip()
        m = re.match(r'this\.(\w+) = new \w+\(this(?:, "\w+")?\);', line)
        if m:
            order.append(m.group(1))
            cubes[m.group(1)] = []
            rot[m.group(1)] = [0, 0, 0]
            continue
        m = re.match(r'this\.(\w+)\.setRotationPoint\(%s, %s, %s\);' % (NUM, NUM, NUM), line)
        if m:
            pivot[m.group(1)] = [float(v) for v in m.groups()[1:]]
            continue
        m = re.match(r'this\.(\w+)\.addChild\(this\.(\w+)\);', line)
        if m:
            parent[m.group(2)] = m.group(1)
            continue
        m = re.match(r'this\.setRotateAngle\(this\.(\w+), %s, %s, %s\);' % (NUM, NUM, NUM), line)
        if m:
            rot[m.group(1)] = [float(v) for v in m.groups()[1:]]
            continue
        m = re.match(r'this\.(\w+)\.setTextureOffset\((\d+), (\d+)\)\.addBox\(%s, %s, %s, %s, %s, %s, %s, (true|false)\);' % ((NUM,) * 7), line)
        if m:
            g = m.groups()
            cubes[g[0]].append({'uv': (int(g[1]), int(g[2])), 'box': [float(v) for v in g[3:9]], 'inflate': float(g[9]), 'mirror': g[10] == 'true'})
    return [(n, parent.get(n, 'partdefinition' if n == 'root' else 'root'), pivot.get(n, [0, 0, 0]), rot[n], cubes[n]) for n in order]


def open_model():
    os.makedirs(CACHE, exist_ok=True)
    parts = parse()
    bo.parse_model = lambda: (parts, (512, 512))
    tex = os.path.join(CACHE, 'tex.png')
    if not os.path.exists(tex):
        with zipfile.ZipFile(jar()) as z:
            open(tex, 'wb').write(z.read(TEX))
    bo.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'tremorzilla', 'format': 'modded_entity'}).splitlines()[0])
    print('cubes', bo.load_model())
    bb_mcp.tool('create_texture', {'name': 'tremorzilla.png', 'data': tex, 'width': 512, 'height': 512})
    bo.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    if os.environ.get('GROUND', '1') == '1':
        # the ground it stands on (model y 0), to judge what touches it
        bo.ev('var g = new Cube({name: "ground", from: [-300, -1, -300], to: [300, 0, 300], box_uv: false}).addTo().init(); '
              'for (var f in g.faces) { g.faces[f].uv = [60, 60, 70, 70]; g.faces[f].texture = Texture.all[0].uuid; } '
              'g.preview_controller.updateAll(g); Canvas.updateAll(); Cube.all.length')


def main(path, out):
    poses = json.load(open(path))
    open_model()
    # our Pose numbers -> Blockbench keyframes: rotations as bb_obliterator converts Java ones, positions with y flipped (+y down here)
    for name, bones in poses.items():
        kf = {}
        for bone, v in bones.items():
            if bone == '_body':
                continue
            ch = {}
            if 'rot' in v:
                ch['rotation'] = [(0.0, v['rot'], 'linear')]
            if 'pos' in v:
                ch['position'] = [(0.0, [v['pos'][0], -v['pos'][1], v['pos'][2]], 'linear')]
            kf[bone] = ch
        body = bones.get('_body')
        if body:
            r = body.get('rot', [0, 0, 0])
            p = body.get('pos', [0, 0, 0])
            kf.setdefault('root', {})
            kf['root']['rotation'] = [(0.0, r, 'linear')]
            kf['root']['position'] = [(0.0, [p[0], -p[1], p[2]], 'linear')]
        bo.add_animation(name, 1.0, False, kf)
    vid = bo.view('tz_view', w=int(os.environ.get('W', 380)), h=int(os.environ.get('H', 380)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,60,-420;420,60,-60;300,260,300').split(';')]
    tgt = [0, float(os.environ.get('MID', '50')), 0]
    tiles = []
    for name in poses:
        bo.pose(name, 0.0)
        for cam in cams:
            tiles.append((name, bo.shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', len(cams)))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(t, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    main(*sys.argv[1:3])


def lows(name):
    """Each bone's lowest point (model units above the ground) in pose {name}: what lies on the ground, what sinks into it."""
    bo.ev('Modes.options.animate.select(); var a = Animation.all.find(a => a.name == %s); a.select(); Timeline.setTime(0); Animator.preview(); true' % json.dumps(name))
    return bo.ev('Animation.all.find(a => a.name == %s).select(); Animator.preview(); Project.model_3d.updateMatrixWorld(true); var R = {}; Cube.all.forEach(c => { if (c.name == "ground" || !c.mesh) return; '
                 'var b = new THREE.Box3().setFromObject(c.mesh); var k = c.parent && c.parent.name || c.name; '
                 'R[k] = Math.min(R[k] === undefined ? 1e9 : R[k], Math.round(b.min.y)); }); JSON.stringify(R)' % json.dumps(name))
