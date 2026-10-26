#!/usr/bin/env python3
"""The Roaring Knight in Blockbench (MCP plugin live on :3000): its rig, texture and animations out of the mod's jar (libs/),
plus ours (assets/groidcinematics/animations/roaring_cine.json when it exists),
rendered as contact sheets so poses can be judged without the game.

  python tools/bb_helvar.py sheet <out.png> <anim>:<t> [<anim>:<t> ...]   e.g. animation.idle1:0 intro_animation:12.5
  python tools/bb_helvar.py list                                          the animations loaded
  python tools/bb_helvar.py save                                          tools/blockbench/roaring.bbmodel (editable)
View: VIEW env "x,y,z" (camera, model units; default a low three-quarter in front of him: he faces -Z in Blockbench).
"""
import json
import os
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'roaring').replace('\\', '/')
JAR = os.path.join(ROOT, 'libs', 'roaring-beta-0.3.jar')
BFB = 'assets/roaring/'
GEO = BFB + 'geo/roaring_knight.geo.json'
TEX = BFB + 'textures/entities/roaring_knight.png'
ANIM = BFB + 'animations/roaring_knight.animation.json'
OURS = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/roaring_cine.json').replace('\\', '/')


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


def open_knight():
    extract()
    if not os.environ.get('BB_KEEP'):
        ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'roaring', 'format': 'geckolib_model'}).splitlines()[0])
    bb_mcp.tool('from_geo_json', {'geojson': os.path.join(CACHE, GEO).replace('\\', '/')})
    png = os.path.join(CACHE, TEX).replace('\\', '/')
    w, h = Image.open(png).size
    bb_mcp.tool('create_texture', {'name': 'roaring_knight.png', 'data': png, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    print('animations', load_file(os.path.join(CACHE, ANIM).replace('\\', '/')))
    if os.path.exists(OURS):
        print('with ours', load_file(OURS))


def view(vid='roaring_view', w=420, h=520):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'roaring_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    ev('Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name == %s); '
       'if (!a) throw "no animation " + %s; a.select(); Timeline.setTime(%f); Animator.preview(); true'
       % (json.dumps(name), json.dumps(name), t))


def sheet(out, specs):
    open_knight()
    vid = view()
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '60,40,-110').split(';')]
    tgt = [0, float(os.environ.get('MID', '17')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        pose(name, float(t))
        for cam in cams:
            tiles.append(('%s %ss' % (name.replace('animation.roaring_knight.', ''), t), shot(vid, cam, tgt)))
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
        open_knight()
        print(ev('Animation.all.map(a => a.name + " " + a.length).join("\\n")'))
    elif cmd == 'save':
        open_knight()
        p = os.path.join(ROOT, 'tools', 'blockbench', 'roaring.bbmodel').replace('\\', '/')
        os.makedirs(os.path.dirname(p), exist_ok=True)
        ev('require("fs").writeFileSync(%s, Codecs.project.compile()); true' % json.dumps(p))
        print(p)
