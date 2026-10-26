#!/usr/bin/env python3
"""The Ender Dragon (the bbv body) in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client): bbv's model and texture
(the pack's bbv-2.03 jar, through java_model_geo.py), bbv's own clips (read from our copy, dragon/client/model/DragonClips*.java) and ours
(assets/groidcinematics/animations/dragon_extra.json, from tools/gen_dragon_anims.py), rendered as contact sheets.

  python tools/bb_dragon.py list                                  the animations loaded (name, length)
  python tools/bb_dragon.py sheet <out.png> <anim>:<t> [...]      e.g. roar:1.2 flinch:0.3
  python tools/bb_dragon.py bedrock <out.json>                    bbv's clips as a Bedrock animation file
View: VIEW env "x,y,z;..." (cameras, model units; default a front three-quarter); MID = target height (default 80).

Axes: a Java clip's rotation (x, y, z) is Blockbench's (x, -y, -z); its position (x, y, z) is Blockbench's (-x, y, z) (the Java model is
mirrored in x when it becomes Bedrock geometry, java_model_geo.py). DragonExtraClips.java reads ours back the other way.
"""
import json
import os
import re
import subprocess
import sys

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'dragon')
JAR = os.environ.get('BBV_JAR', r'C:\Users\Nick\curseforge\minecraft\Instances\Groid Pack OG\mods\bbv-2.03-forge-1.20.1.jar')
TEX = os.environ.get('DRAGON_TEX', os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/textures/entity/end_dragon/body.png'))
CLIPS = [os.path.join(ROOT, 'GroidWorld/src/main/java/com/groid/cinematics/dragon/client/model', f) for f in
         ('DragonClips.java', 'DragonClipsWalk.java', 'DragonClipsLook.java')]
RS = [float(v) for v in os.environ.get('ROTSIGN', '1,-1,-1').split(',')]
PS = [float(v) for v in os.environ.get('POSSIGN', '-1,1,1').split(',')]
OURS = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/dragon_extra.json')

KEY = re.compile(r'new Keyframe\(([-\d.E]+)F, KeyframeAnimations\.(degreeVec|posVec|scaleVec)\(([-\d.E]+)F, ([-\d.E]+)F, ([-\d.E]+)F\), Interpolations\.(\w+)\)')
CHAN = re.compile(r'addAnimation\("(\w+)", new AnimationChannel\(Targets\.(\w+), new Keyframe\[\]\{(.*?)\}\)\)')
DEF = re.compile(r'public static final AnimationDefinition (\w+) = Builder\.withLength\(([-\d.E]+)F\)(\.looping\(\))?(.*?)\.build\(\);', re.S)


def bbv_clips():
    """bbv's clips as Bedrock animations (rotation (-x,-y,z), position (-x,y,z))."""
    anims = {}
    for f in CLIPS:
        src = open(f, encoding='utf8').read()
        for name, length, loop, body in DEF.findall(src):
            bones = {}
            for bone, target, keys in CHAN.findall(body):
                ch = {'ROTATION': 'rotation', 'POSITION': 'position', 'SCALE': 'scale'}[target]
                out = bones.setdefault(bone, {}).setdefault(ch, {})
                for t, kind, x, y, z, interp in KEY.findall(keys):
                    x, y, z = float(x), float(y), float(z)
                    v = [x * RS[0], y * RS[1], z * RS[2]] if ch == 'rotation' else [x * PS[0], y * PS[1], z * PS[2]] if ch == 'position' else [x, y, z]
                    out['%.4f' % float(t)] = {'post': v, 'lerp_mode': 'catmullrom'} if interp == 'CATMULLROM' else v
            anims[name] = {'loop': bool(loop), 'animation_length': float(length), 'bones': bones}
    return {'format_version': '1.8.0', 'animations': anims}


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def open_model():
    geo = os.path.join(CACHE, 'dragon.geo.json')
    if not os.path.exists(geo):
        os.makedirs(CACHE, exist_ok=True)
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'java_model_geo.py'), JAR, 'net.mcreator.bbv.client.model.ModelDragon', geo], check=True)
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'dragon', 'format': 'bedrock'}).splitlines()[0])
    ev('Codecs.bedrock.parse(%s, "dragon.geo.json"); Canvas.updateAll(); Group.all.length' % open(geo).read())
    w, h = Image.open(TEX).size
    bb_mcp.tool('create_texture', {'name': 'body.png', 'data': TEX, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    files = [('bbv.animation.json', json.dumps(bbv_clips()))]
    if os.path.exists(OURS):
        files.append(('dragon_extra.json', open(OURS).read()))
    for name, content in files:
        ev('Animator.loadFile({path: %s, name: %s, content: %s}); Animation.all.length' % (json.dumps(name), json.dumps(name), json.dumps(content)))


def view(vid='dr_view', w=480, h=360):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'dr_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    """{@code name}: one animation, or several joined by + played together (a stance and a clip laid over it: Groundidle+flinch)."""
    names = name.split('+')
    ev('Modes.options.animate.select(); Animation.all.forEach(a => { a.playing = false; }); var names = %s; '
       'var list = names.map(n => { var a = Animation.all.find(a => a.name == n); if (!a) throw "no animation " + n; return a; }); '
       'list[list.length - 1].select(); list.forEach(a => a.playing = true); Timeline.setTime(%f); Animator.preview(); true'
       % (json.dumps(names), t))


def sheet(out, specs):
    open_model()
    vid = view()
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '-420,160,-520').split(';')]
    tgt = [0, float(os.environ.get('MID', '80')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        pose(name, float(t))
        for cam in cams:
            tiles.append(('%s %ss' % (name, t), shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', min(len(tiles), 4)))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(t, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    os.makedirs(CACHE, exist_ok=True)
    os.environ.setdefault('BB_SID', os.path.join(CACHE, 'bb_mcp.sid'))
    os.environ.setdefault('BB_SHOTS', os.path.join(CACHE, 'shots'))
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'bedrock':
        json.dump(bbv_clips(), open(sys.argv[2], 'w'), indent=1)
        print(sys.argv[2])
    elif cmd == 'list':
        open_model()
        print(ev('Animation.all.map(a => a.name + " " + a.length).join("\\n")'))
