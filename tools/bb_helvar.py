#!/usr/bin/env python3
"""Helvar in Blockbench (MCP plugin live on :3000; Papon's tools/bb_mcp.py client): his rig, texture and animations out of
Block Factory's Bosses' jar (libs/), plus our cutscene animations (assets/groidcinematics/animations/helvar_cine.json),
rendered as contact sheets so poses can be judged without the game.

  python tools/bb_helvar.py sheet <out.png> <anim>:<t> [<anim>:<t> ...]   e.g. animation.idle1:0 intro_animation:12.5
  python tools/bb_helvar.py list                                          the animations loaded
  python tools/bb_helvar.py save                                          tools/blockbench/helvar.bbmodel (editable)
View: VIEW env "x,y,z" (camera, model units; default a low three-quarter in front of him: he faces -Z in Blockbench).
"""
import json
import os
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'helvar').replace('\\', '/')
JAR = os.path.join(ROOT, 'libs', 'block_factorys_bosses-2.1.2.jar')
BFB = 'assets/block_factorys_bosses/'
GEO = BFB + 'geo/entity/knight_boss.geo.json'
TEX = BFB + 'textures/entity/knight_boss.png'
ANIM = BFB + 'anim_bosses_rise/entity/knight_boss.animation.json'
OURS = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/helvar_cine.json').replace('\\', '/')


def extract():
    with zipfile.ZipFile(JAR) as z:
        for p in (GEO, TEX, ANIM):
            out = os.path.join(CACHE, p)
            if not os.path.exists(out):
                os.makedirs(os.path.dirname(out), exist_ok=True)
                open(out, 'wb').write(z.read(p))


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def load_file(path):
    # Blockbench reads big files itself (a 3.6 MB animation file through the MCP call would take it down)
    return ev('Animator.loadFile({path: %s, content: require("fs").readFileSync(%s, "utf8")}); Animation.all.length'
              % (json.dumps(path), json.dumps(path)))


def open_helvar():
    extract()
    # open projects are left alone (closing them can lose unsaved work); BB_CLOSE=1 closes them first
    if os.environ.get('BB_CLOSE'):
        ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'helvar', 'format': 'geckolib_model'}).splitlines()[0])
    bb_mcp.tool('from_geo_json', {'geojson': os.path.join(CACHE, GEO).replace('\\', '/')})
    png = os.path.join(CACHE, TEX).replace('\\', '/')
    w, h = Image.open(png).size
    bb_mcp.tool('create_texture', {'name': 'knight_boss.png', 'data': png, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    print('animations', load_file(os.path.join(CACHE, ANIM).replace('\\', '/')))
    if os.path.exists(OURS):
        print('with ours', load_file(OURS))


def view(vid='helvar_view', w=420, h=520):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'helvar_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    # in Animate mode: in Edit mode the frame is drawn in its rest pose again before the screenshot (only t=0 of some clips came out)
    ev('if (Modes.selected.id != "animate") Modes.options.animate.select(); '
       'Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name == %s); '
       'if (!a) throw "no animation " + %s; var o = Animation.all.find(x => x != a); if (o) o.select(); '
       # (a clip selected again is drawn in its rest pose: another one first)
       'a.select(); Timeline.setTime(%f); Animator.preview(); true'
       % (json.dumps(name), json.dumps(name), t))


def sheet(out, specs):
    open_helvar()
    vid = view()
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '150,100,-260').split(';')]
    tgt = [0, float(os.environ.get('MID', '60')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        pose(name, float(t))
        for cam in cams:
            tiles.append(('%s %ss' % (name.replace('animation.', '').replace('helvar.', ''), t), shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', min(len(tiles), 6)))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(t, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    os.environ.setdefault('BB_SID', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_mcp.sid'))
    os.environ.setdefault('BB_SHOTS', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_shots'))
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        open_helvar()
        print(ev('Animation.all.map(a => a.name + " " + a.length).join("\\n")'))
    elif cmd == 'save':
        open_helvar()
        p = os.path.join(ROOT, 'tools', 'blockbench', 'helvar.bbmodel').replace('\\', '/')
        os.makedirs(os.path.dirname(p), exist_ok=True)
        ev('require("fs").writeFileSync(%s, Codecs.project.compile()); true' % json.dumps(p))
        print(p)
