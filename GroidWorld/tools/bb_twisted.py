#!/usr/bin/env python3
"""The Twisted Warden in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client), rebuilt from Yazz's Dungeons: The Sequel's jar:
its model is Java (a LayerDefinition), its animations are vanilla keyframe definitions, decompiled with ForgeFlower (Gradle cache) and
opened the way bb_obliterator.py opens the Obliterator. Our own clips for its new moves (tools/twisted_anims.json) load beside its own,
drawn the way the game plays them: ADDED to its idle pose (its first idle frame is under every clip here), so they can be judged without the game.

  python3 tools/bb_twisted.py list                                 its animations (name, length) and ours
  python3 tools/bb_twisted.py sheet <out.png> <anim>:<t> [...]      e.g. TWSWIPE1:1.3 pounce:0.9 (ours are lower case)
View: VIEW env "x,y,z;..." (cameras, model units; default three-quarter front), MID = target height (default 90).
"""
import glob
import json
import os
import re
import subprocess
import sys
import zipfile

import bb_mcp
import bb_obliterator as o

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'twisted')
JAR = sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'ydtwo-*.jar')))[-1]
TEX = 'assets/ydtwo/textures/entity/twisted_warden/twisted_warden.png'
CLIPS = os.path.join(ROOT, 'tools', 'twisted_anims.json')
FILES = ('TwistedWardenKeyframeAnimations1', 'TwistedWardenKeyframeAnimations2')


def decompile():
    dec = os.path.join(CACHE, 'dec')
    if os.path.exists(os.path.join(dec, 'TwistedWardenModel.java')):
        return dec
    os.makedirs(dec, exist_ok=True)
    src = os.path.join(CACHE, 'classes')
    with zipfile.ZipFile(JAR) as z:
        for n in z.namelist():
            if n == 'com/yd2/client/model/boss/TwistedWardenModel.class' or (n.startswith('com/yd2/client/anim/entity/boss/TwistedWardenKeyframeAnimations') and n.endswith('.class')):
                z.extract(n, src)
    ff = [f for f in glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar')) if f.endswith('.jar')]
    if not ff:
        raise SystemExit('ForgeFlower not found in the Gradle cache (run a ./gradlew build once)')
    for d in ('com/yd2/client/model/boss', 'com/yd2/client/anim/entity/boss'):
        subprocess.run(['java', '-jar', ff[0], '-dgs=1', os.path.join(src, d), dec], check=True, capture_output=True)
    return dec


def model_source():
    s = open(os.path.join(decompile(), 'TwistedWardenModel.java')).read()
    for k, v in o.NAMES.items():
        s = s.replace(k, v)
    return s


def its_animations():
    """{name: (length, loop, {bone: {channel: [(t, [x, y, z], interp)]}})} for every one of its own."""
    out = {}
    for f in FILES:
        s = open(os.path.join(decompile(), f + '.java')).read()
        for m in re.finditer(r'public static final AnimationDefinition (\w+) =', s):
            out[m.group(1)] = o.parse_animation(f, m.group(1))
    return out


def our_clips():
    """Our clips (twisted_anims.json): {name: (length, False, {bone: {"rotation"|"position": [(t, [x, y, z], interp)]}})}, the idle's first frame added."""
    if not os.path.exists(CLIPS):
        return {}
    idle = its_animations()['TWIDLE'][2]
    out = {}
    for name, c in json.load(open(CLIPS)).items():
        if name.startswith('_'):
            continue
        bones = {}
        for b, chans in c['bones'].items():
            for ch, pts in chans.items():
                base = [0, 0, 0]
                if b in idle and ch in idle[b] and idle[b][ch]:
                    base = idle[b][ch][0][1]
                bones.setdefault(b, {})[ch] = [(float(t), [v[i] + base[i] for i in range(3)], 'catmullrom') for t, v in pts]
        out[name] = (float(c['length']), False, bones)
    return out


def open_model(names):
    tex = os.path.join(CACHE, 'tex.png')
    if not os.path.exists(tex):
        with zipfile.ZipFile(JAR) as z:
            open(tex, 'wb').write(z.read(TEX))
    o.model_source = model_source
    o.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'twisted_warden', 'format': 'modded_entity'}).splitlines()[0])
    print('cubes', o.load_model())
    from PIL import Image
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': 'twisted_warden.png', 'data': tex, 'width': w, 'height': h})
    o.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    every = {**its_animations(), **our_clips()}
    for n in names:
        length, loop, bones = every[n]
        o.add_animation(n, length, loop, bones)


def sheet(out, specs):
    names = sorted({s.rsplit(':', 1)[0] for s in specs})
    open_model(names)
    vid = o.view('tw_view', int(os.environ.get('W', 360)), int(os.environ.get('H', 360)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '-330,170,-420').split(';')]
    tgt = [0, float(os.environ.get('MID', '90')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        o.pose(name, float(t))
        for cam in cams:
            tiles.append(('%s %ss' % (name, t), o.shot(vid, cam, tgt)))
    from PIL import Image, ImageDraw
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', min(len(tiles), 5)))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(t, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    bb_mcp.SID_FILE = os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    bb_mcp.SHOTS = os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    o.decompile = decompile
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        for n, (length, loop, bones) in sorted({**its_animations(), **our_clips()}.items()):
            print(n, length, 'loop' if loop else '', ' '.join(sorted(b for b in bones if 'tendril' not in b.lower() and 'mouth' not in b.lower())))
