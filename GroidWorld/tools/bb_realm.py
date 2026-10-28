#!/usr/bin/env python3
"""The Realm Warden in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client), rebuilt from EEEAB's jar: its model is Java
(a LayerDefinition), its animations are EEEAB's keyframe definitions (vanilla's format), decompiled with ForgeFlower (Gradle cache)
and opened the way bb_obliterator.py opens the Obliterator. Our own clips for its new moves (tools/realm_anims.json, the same
format) load beside its own, so they can be judged against its animations without the game.

  python3 tools/bb_realm.py list                                 its animations (name, length) and ours
  python3 tools/bb_realm.py sheet <out.png> <anim>:<t> [...]      e.g. DOUBLE_FIST_SLAM:0.6 beam:1.2
View: VIEW env "x,y,z;..." (cameras, model units; default three-quarter front), MID = target height (default 40).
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
CACHE = os.path.join(ROOT, 'tools', '.cache', 'realm')
JAR = sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'eeeabsmobs-*.jar')))[-1]
PKG = 'com/eeeab/eeeabsmobs/client/model/'
TEX = 'assets/eeeabsmobs/textures/entity/realm_warden.png'
CLIPS = os.path.join(ROOT, 'tools', 'realm_anims.json')


def decompile():
    dec = os.path.join(CACHE, 'dec')
    if os.path.exists(os.path.join(dec, 'ModelRealmWarden.java')):
        return dec
    os.makedirs(dec, exist_ok=True)
    src = os.path.join(CACHE, 'classes')
    with zipfile.ZipFile(JAR) as z:
        for n in z.namelist():
            if n == PKG + 'entity/ModelRealmWarden.class' or (n.startswith(PKG + 'animation/AnimationRealmWarden') and n.endswith('.class')):
                z.extract(n, src)
    ff = [f for f in glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar')) if f.endswith('.jar')]
    if not ff:
        raise SystemExit('ForgeFlower not found in the Gradle cache (run a ./gradlew build once)')
    for d in (PKG + 'entity', PKG + 'animation'):
        subprocess.run(['java', '-jar', ff[0], '-dgs=1', os.path.join(src, d), dec], check=True, capture_output=True)
    return dec


def model_source():
    s = open(os.path.join(decompile(), 'ModelRealmWarden.java')).read()
    for k, v in o.NAMES.items():
        s = s.replace(k, v)
    return s


KF = re.compile(r'new Keyframe\(([-\d.E]+)F, KeyframeAnimations\.(\w+)\(([-\d.E]+)[FD], ([-\d.E]+)[FD], ([-\d.E]+)[FD]\), Interpolations\.(\w+)\)')
CH = re.compile(r'addAnimation\("(\w+)", new AnimationChannel\(Targets\.(\w+), new Keyframe\[\]\{(.*?)\}\)\)', re.S)


def its_animations():
    """{name: (length, loop, {bone: {channel: [(t, [x, y, z], interp)]}})} for every one of its own."""
    out = {}
    for f in ('AnimationRealmWarden.java', 'AnimationRealmWarden2.java'):
        s = open(os.path.join(decompile(), f)).read()
        for m in re.finditer(r'public static final AnimationDefinition (\w+) = (.*?);\n', s, re.S):
            name, body = m.groups()
            length = float(re.search(r'withLength\(([-\d.E]+)F\)', body).group(1))
            bones = {}
            for bone, target, kfs in CH.findall(body):
                chan = {'POSITION': 'position', 'ROTATION': 'rotation', 'SCALE': 'scale'}[target]
                pts = [(float(t), [float(x), float(y), float(z)], 'catmullrom' if it == 'CATMULLROM' else 'linear') for t, _, x, y, z, it in KF.findall(kfs)]
                bones.setdefault(bone, {}).setdefault(chan, []).extend(pts)
            out[name] = (length, 'looping()' in body, bones)
    return out


def our_clips():
    """Our clips (realm_anims.json): {name: {"length": s, "bones": {bone: {"rotation"|"position": [[t, [x, y, z]], ...]}}}}."""
    if not os.path.exists(CLIPS):
        return {}
    out = {}
    for name, c in json.load(open(CLIPS)).items():
        if name.startswith('_'):
            continue
        bones = {b: {ch: [(float(t), v, 'catmullrom') for t, v in pts] for ch, pts in chans.items()} for b, chans in c['bones'].items()}
        out[name] = (float(c['length']), False, bones)
    return out


def open_model(names):
    tex = os.path.join(CACHE, 'tex.png')
    if not os.path.exists(tex):
        with zipfile.ZipFile(JAR) as z:
            open(tex, 'wb').write(z.read(TEX))
    o.model_source = model_source
    o.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'realm_warden', 'format': 'modded_entity'}).splitlines()[0])
    print('cubes', o.load_model())
    from PIL import Image
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': 'realm_warden.png', 'data': tex, 'width': w, 'height': h})
    o.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    every = {**its_animations(), **our_clips()}
    for n in names:
        length, loop, bones = every[n]
        o.add_animation(n, length, loop, bones)


def sheet(out, specs):
    names = sorted({s.rsplit(':', 1)[0] for s in specs})
    open_model(names)
    vid = o.view('realm_view', int(os.environ.get('W', 340)), int(os.environ.get('H', 340)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '-150,60,-200').split(';')]
    tgt = [0, float(os.environ.get('MID', '40')), 0]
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
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        for n, (length, loop, bones) in sorted({**its_animations(), **our_clips()}.items()):
            print(n, length, 'loop' if loop else '', ' '.join(sorted(bones)))
