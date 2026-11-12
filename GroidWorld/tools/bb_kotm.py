#!/usr/bin/env python3
"""The KOTM mobs in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client): a mob's GeckoLib model, texture and animations opened from GroidWorld's
own resources through Blockbench's own codecs (so poses read exactly as the game plays them), rendered as contact sheets to judge poses and motion.

  python3 tools/bb_kotm.py sheet <out.png> <sub>/<model> <anim>:<t> [<anim>:<t> ...]     a frame of each, from two sides
  python3 tools/bb_kotm.py strip <out.png> <sub>/<model> <anim> [frames]                 one animation, frames evenly through it, from the side
  python3 tools/bb_kotm.py bones <out.png> <sub>/<model> <bone> [<bone> ...]              each bone alone (what moves what)

<sub>/<model> as under geo/kotm/, e.g. kc/gumpzilla (animation file of the same name; ANIM=<name> for another; TEX=<texture name> under
textures/kotm/<sub>/entities/, default the model's name). Views: VIEW env "x,y,z;..." relative to the model's size (default front three-quarter and side).
"""
import json
import os
import sys

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
TEXNAME = {'kc/gumpzilla': 'grumpzilla', 'kc/kinghog': 'kinghog', 'kc/oxuwar': 'jet_jag', 'kc/anguirus_fish': 'snifferous', 'kc/fish_nectra': 'nectra_queen',
           'kc/nostarioncompletecherry': 'nostarion', 'kc/lucimus': 'lucitex_fixed', 'kc/vissiyah': 'des_four', 'kc/vissiyah_one': 'des_one',
           'kc/vissiyah_two': 'des_twotex', 'kc/vissiyah_three': 'des_three', 'sharp/thedragan': 'dragan', 'sharp/nectra': 'nectra', 'grug/grugantuar': 'grugantuar',
           'earth/anglopine': 'anglopine', 'earth/titanosalmon': 'titansalmon'}


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def paths(model):
    if model.startswith('fx:'):      # a beast's attack prop (tools/port_kotm_props.py)
        kind = model[3:]
        return (os.path.join(RES, 'geo', 'kotm_fx', kind + '.geo.json'), os.path.join(RES, 'animations', 'kotm_fx', kind + '.animation.json'),
                os.path.join(RES, 'textures', 'kotm', 'fx', kind + '.png'))
    sub, name = model.split('/')
    geo = os.path.join(RES, 'geo', 'kotm', sub, name + '.geo.json')
    anim = os.path.join(RES, 'animations', 'kotm', sub, os.environ.get('ANIM', name) + '.animation.json')
    tname = os.environ.get('TEX') or TEXNAME.get(model, name)
    tex = os.path.join(RES, 'textures', 'kotm', sub, 'entities', tname + '.png')
    return geo, anim, tex


def open_model(model, anims=True):
    geo, anim, tex = paths(model)
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': model.replace('/', '_'), 'format': 'bedrock'})
    ev('Codecs.bedrock.parse(%s, %s); Canvas.updateAll(); Cube.all.length' % (open(geo).read(), json.dumps(geo)))
    if os.path.exists(tex):
        w, h = Image.open(tex).size
        bb_mcp.tool('create_texture', {'name': os.path.basename(tex), 'data': tex, 'width': w, 'height': h})
        ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})
    if anims and os.path.exists(anim):
        ev('Animator.loadFile({path: %s, content: %s}); Animation.all.length' % (json.dumps(anim), json.dumps(open(anim).read())))


def extent():
    """[min xyz, max xyz] of the model at rest (model units)."""
    return json.loads(json.loads(ev("""var b = new THREE.Box3(); Cube.all.forEach(c => { if (c.mesh) b.expandByObject(c.mesh); });
JSON.stringify([[b.min.x, b.min.y, b.min.z], [b.max.x, b.max.y, b.max.z]])""")))


def view(vid='kotm_view', w=400, h=400):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': True, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'kotm_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    ev('var a = Animation.all.find(a => a.name == %s); if (a) { a.select(); Timeline.setTime(%s); Animator.preview(); } else { Animator.showDefaultPose(); } true'
       % (json.dumps(name), t))


def cams(ext):
    (x0, y0, z0), (x1, y1, z1) = ext
    size = max(x1 - x0, y1 - y0, z1 - z0)
    mid = [(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2]
    k = float(os.environ.get("ZOOM", 2.2)) * size
    spec = os.environ.get('VIEW', '0.8,0.35,1;1,0.25,0')
    out = []
    for v in spec.split(';'):
        a = [float(x) for x in v.split(',')]
        out.append([mid[0] + a[0] * k, mid[1] + a[1] * k, mid[2] + a[2] * k])
    return out, mid


def save_tiles(out, tiles, cols):
    tw, th = tiles[0][1].size
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (28, 28, 34, 255))
    d = ImageDraw.Draw(im)
    for i, (label, tile) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(tile, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


def sheet(out, model, specs):
    open_model(model)
    vid = view(w=int(os.environ.get('W', 360)), h=int(os.environ.get('H', 360)))
    pose('__rest__', 0)
    cs, mid = cams(extent())
    tiles = []
    for s in specs:
        n, t = s.rsplit(':', 1)
        pose(n, float(t))
        for c in cs:
            tiles.append((s, shot(vid, c, mid)))
    save_tiles(out, tiles, int(os.environ.get('COLS', len(cs) * 3)))


def strip(out, model, anim, frames=8):
    open_model(model)
    vid = view(w=int(os.environ.get('W', 300)), h=int(os.environ.get('H', 300)))
    pose('__rest__', 0)
    cs, mid = cams(extent())
    length = float(json.loads(ev('Animation.all.find(a => a.name == %s).length' % json.dumps(anim))))
    tiles = []
    for i in range(frames):
        t = round(length * i / max(1, frames - 1), 3)
        pose(anim, t)
        tiles.append(('%s %.2f' % (anim, t), shot(vid, cs[int(os.environ.get('CAM', 1)) % len(cs)], mid)))
    save_tiles(out, tiles, int(os.environ.get('COLS', 8)))


def bones(out, model, names):
    open_model(model, anims=False)
    vid = view(w=int(os.environ.get('W', 300)), h=int(os.environ.get('H', 300)))
    cs, mid = cams(extent())
    tiles = []
    for n in names:
        ev("""var root = Group.all.find(g => g.name == %s); var keep = new Set(); (function w(g){ g.children.forEach(c => { if (c instanceof Cube) keep.add(c.uuid); else w(c); }); })(root);
Cube.all.forEach(c => { c.visibility = keep.has(c.uuid); }); Canvas.updateAll(); true""" % json.dumps(n))
        tiles.append((n, shot(vid, cs[0], mid)))
    ev('Cube.all.forEach(c => c.visibility = true); Canvas.updateAll(); true')
    save_tiles(out, tiles, int(os.environ.get('COLS', 6)))


if __name__ == '__main__':
    os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3], sys.argv[4:])
    elif cmd == 'strip':
        strip(sys.argv[2], sys.argv[3], sys.argv[4], int(sys.argv[5]) if len(sys.argv) > 5 else 8)
    elif cmd == 'bones':
        bones(sys.argv[2], sys.argv[3], sys.argv[4:])
