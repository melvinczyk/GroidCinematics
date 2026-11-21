#!/usr/bin/env python3
"""The Mech Monstrosity in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client): its GeckoLib model and animations opened from the
mod's own resources, rendered as contact sheets so poses and attacks can be judged without the game.

  python3 tools/bb_mech.py sheet <out.png> <anim>:<t> [<anim>:<t> ...]    e.g. A03:0.5 laser:1.2
  python3 tools/bb_mech.py bones <out.png>                                 each bone group lit in turn (to learn what moves what)
View: VIEW env "x,y,z;..." (cameras, model units); MID = target height (default 28); W/H tile size.
Animations are read from GroidWorld's mechbehemoth.animation.json as they are on disk (regenerate them with tools/gen_mech_anims.py first).
"""
import json
import os
import sys

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
GEO = os.path.join(RES, 'geo', 'mechmonstrosity', 'mechbehemoth.geo.json')
ANIM = os.environ.get('MECH_ANIM') or os.path.join(RES, 'animations', 'mechmonstrosity', 'mechbehemoth.animation.json')
TEX = os.path.join(RES, 'textures', 'mechmonstrosity', 'entities', 'mechbehemoth.png')


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def open_model():
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': 'mech', 'format': 'geckolib_model'})
    g = json.load(open(GEO))['minecraft:geometry'][0]
    ev("""var g = %s; var Gs = {};
Project.texture_width = g.description.texture_width; Project.texture_height = g.description.texture_height;
g.bones.forEach(b => { var grp = new Group({name: b.name, origin: b.pivot || [0,0,0], rotation: b.rotation || [0,0,0]}); grp.init(); Gs[b.name] = grp;
  if (b.parent && Gs[b.parent]) grp.addTo(Gs[b.parent]);
  (b.cubes || []).forEach(c => { var o = {name: b.name + '_c', from: c.origin, to: [c.origin[0] + c.size[0], c.origin[1] + c.size[1], c.origin[2] + c.size[2]], inflate: c.inflate || 0, mirror_uv: !!c.mirror};
    if (c.uv && !Array.isArray(c.uv)) { o.box_uv = false; } else { o.box_uv = true; o.uv_offset = c.uv || [0,0]; }
    if (c.rotation) { o.rotation = c.rotation; o.origin = c.pivot; }
    var cu = new Cube(o); cu.addTo(grp).init(); }); });
Canvas.updateAll(); Cube.all.length""" % json.dumps(g))
    w, h = Image.open(TEX).size
    bb_mcp.tool('create_texture', {'name': 'mechbehemoth.png', 'data': TEX, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})


def load_animations(names=None):
    """The animations of the file on disk, as Blockbench animations (keyframes copied as written)."""
    data = json.load(open(ANIM))['animations']
    for name, a in data.items():
        if names and name not in names:
            continue
        kfs = {}
        for bone, chans in a.get('bones', {}).items():
            for ch in ('rotation', 'position', 'scale'):
                v = chans.get(ch)
                if v is None:
                    continue
                if isinstance(v, list):
                    v = {'0': v}
                elif 'vector' in v:
                    v = {'0': v['vector']}
                for t, k in v.items():
                    if t in ('lerp_mode', 'easing'):
                        continue
                    vec = k['vector'] if isinstance(k, dict) and 'vector' in k else k.get('post') if isinstance(k, dict) and 'post' in k else k
                    if not isinstance(vec, list):
                        continue
                    vec = [0 if isinstance(x, str) else x for x in vec]
                    if ch == 'rotation':                      # GeckoLib turns x and y the other way in game (seen: a gun raised with +x pointed behind the boss)
                        vec = [-vec[0], -vec[1], vec[2]]
                    kfs.setdefault(bone, []).append({'channel': ch, 'time': float(t), 'interpolation': 'linear',
                                                     'data_points': [{'x': vec[0], 'y': vec[1], 'z': vec[2]}]})
        ev('var a = new Animation({name: %s, length: %s, loop: %s}).add(); var K = %s; '
           'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
           'K[b].forEach(k => an.addKeyframe(k)); } true'
           % (json.dumps(name), a.get('animation_length', 1), json.dumps('loop' if a.get('loop') is True else 'once'), json.dumps(kfs)))


def view(vid='mech_view', w=420, h=420):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'mech_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    ev('var a = Animation.all.find(a => a.name == %s); if (a) { a.select(); Timeline.setTime(%s); Animator.preview(); } true' % (json.dumps(name), t))


def sheet(out, specs):
    names = sorted({s.split(':')[0] for s in specs})
    open_model()
    load_animations(names)
    vid = view(w=int(os.environ.get('W', 380)), h=int(os.environ.get('H', 380)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,35,-150;150,35,-40').split(';')]
    tgt = [0, float(os.environ.get('MID', '28')), 0]
    tiles = []
    for s in specs:
        n, t = s.split(':')
        pose(n, float(t))
        for cam in cams:
            tiles.append((s, shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', len(cams) * 2))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, tile) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(tile, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


def bones(out, names):
    """Each named bone (with its children) alone, from the front and the side: to learn what each part is."""
    open_model()
    vid = view(w=int(os.environ.get('W', 380)), h=int(os.environ.get('H', 380)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,35,-110;110,35,-30').split(';')]
    tgt = [0, float(os.environ.get('MID', '28')), 0]
    tiles = []
    for n in names:
        ev("""var root = Group.all.find(g => g.name == %s); var keep = new Set(); (function w(g){ g.children.forEach(c => { if (c instanceof Cube) keep.add(c.uuid); else w(c); }); })(root);
Cube.all.forEach(c => { c.visibility = keep.has(c.uuid); }); Canvas.updateAll(); true""" % json.dumps(n))
        for cam in cams:
            tiles.append((n, shot(vid, cam, tgt)))
    ev('Cube.all.forEach(c => c.visibility = true); Canvas.updateAll(); true')
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', len(cams) * 3))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, tile) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(tile, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    if sys.argv[1] == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif sys.argv[1] == 'bones':
        bones(sys.argv[2], sys.argv[3:])


def centers(groups, anim=None, t=0.0):
    """World centre of each group's cubes (model units, Blockbench's axes: x right of the model = -x in game terms? use differences only) at an animation time."""
    if anim:
        pose(anim, t)
    return json.loads(json.loads(ev("""JSON.stringify(%s.map(n => { var g = Group.all.find(g => g.name == n); var box = new THREE.Box3(); 
(function w(x){ x.children.forEach(c => { if (c instanceof Cube && c.mesh) box.expandByObject(c.mesh); else if (c.children) w(c); }); })(g);
var c = new THREE.Vector3(); box.getCenter(c); return [n, c.x, c.y, c.z]; }))""" % json.dumps(groups))))


def tips(groups, anim=None, t=0.0):
    """[(name, pivot xyz, tip xyz)]: each group's pivot in the world and the point of its cubes farthest from it (where the part ends)."""
    if anim:
        pose(anim, t)
    return json.loads(json.loads(ev("""JSON.stringify(%s.map(n => { var g = Group.all.find(g => g.name == n); var p = new THREE.Vector3(); g.mesh.getWorldPosition(p);
var best = null, bd = -1; (function w(x){ x.children.forEach(c => { if (c instanceof Cube && c.mesh) { var b = new THREE.Box3().expandByObject(c.mesh);
 [b.min, b.max].forEach(m => { for (var i = 0; i < 8; i++) { var q = new THREE.Vector3(i & 1 ? b.max.x : b.min.x, i & 2 ? b.max.y : b.min.y, i & 4 ? b.max.z : b.min.z); var d = q.distanceTo(p); if (d > bd) { bd = d; best = q; } } }); } else if (c.children) w(c); }); })(g);
return [n, [p.x, p.y, p.z], [best.x, best.y, best.z]]; }))""" % json.dumps(groups))))
