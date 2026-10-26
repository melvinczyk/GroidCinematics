#!/usr/bin/env python3
"""The Divine Chariot in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client): Cult of Azazel's own GeckoLib model and
texture (libs/cultofazazelforge-1.1.4.12.jar), with the mod's animations and ours (assets/groidcinematics/animations/azazel_cine.json,
from tools/gen_azazel_anims.py), rendered as contact sheets so the cutscene poses can be judged without the game.

  python tools/bb_azazel.py list                                  the animations that are loaded (name, length)
  python tools/bb_azazel.py sheet <out.png> <anim>:<t> [...]      e.g. azazel.unfurl:0.5 azazel.speak:1 cinematic_death:4
View: VIEW env "x,y,z;..." (cameras, model units; default a front three-quarter); MID = target height (default 40).
"""
import json
import os
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'azazel')
JAR = os.path.join(ROOT, 'libs', 'cultofazazelforge-1.1.4.12.jar')
OURS = os.environ.get('ANIMS', os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/azazel_cine.json'))
GEO = os.environ.get('GEO', 'azazel')  # azazel or azazel_lowhp
TEX = os.environ.get('TEX', 'azazel')  # azazel, azazel_damaged, azazel_gold, azazel_pray
ANIMJAR = os.environ.get('ANIMJAR', 'azazel.animation.json')  # the True Azazel: GEO=azazel_human TEX=azazel_human ANIMJAR=azazel_human.animation.json


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def extract():
    os.makedirs(CACHE, exist_ok=True)
    with zipfile.ZipFile(JAR) as z:
        geo = z.read('assets/netherman/geo/%s.geo.json' % GEO).decode()
        anim = z.read('assets/netherman/animations/' + ANIMJAR).decode()
        tex = os.path.join(CACHE, TEX + '.png')
        open(tex, 'wb').write(z.read('assets/netherman/textures/entity/%s.png' % TEX))
    return geo, anim, tex


def open_model():
    geo, anim, tex = extract()
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'azazel', 'format': 'bedrock'}).splitlines()[0])
    ev('Codecs.bedrock.parse(%s, "azazel.geo.json"); Canvas.updateAll(); Group.all.length' % geo)
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': TEX + '.png', 'data': tex, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    files = [(ANIMJAR, anim)]
    if os.path.exists(OURS):
        files.append(('azazel_cine.json', open(OURS).read()))
    for name, content in files:
        ev('Animator.loadFile({path: %s, name: %s, content: %s}); Animation.all.length' % (json.dumps(name), json.dumps(name), json.dumps(content)))


def view(vid='az_view', w=480, h=400):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'az_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    ev('Modes.options.animate.select(); Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name == %s); '
       'if (!a) throw "no animation " + %s; a.select(); Timeline.setTime(%f); Animator.showDefaultPose(); for (var u in a.animators) a.animators[u].displayFrame(1); true'
       % (json.dumps(name), json.dumps(name), t))


def sheet(out, specs):
    open_model()
    vid = view()
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '-150,70,-260').split(';')]
    tgt = [0, float(os.environ.get('MID', '40')), 0]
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
    os.environ.setdefault('BB_SID', os.path.join(CACHE, 'bb_mcp.sid'))
    os.environ.setdefault('BB_SHOTS', os.path.join(CACHE, 'shots'))
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        open_model()
        print(ev('Animation.all.map(a => a.name + " " + a.length).join("\\n")'))
