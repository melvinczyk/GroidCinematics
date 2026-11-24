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
import time

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
TEXNAME = {'kc/gumpzilla': 'grumpzilla', 'kc/kinghog': 'kinghog', 'kc/oxuwar': 'jet_jag', 'kc/anguirus_fish': 'snifferous', 'kc/fish_nectra': 'nectra_queen',
           'kc/nostarioncompletecherry': 'nostarion', 'kc/lucimus': 'lucitex_fixed', 'kc/vissiyah': 'des_four', 'kc/vissiyah_one': 'des_one',
           'kc/vissiyah_two': 'des_twotex', 'kc/vissiyah_three': 'des_three', 'sharp/thedragan': 'dragan', 'sharp/nectra': 'nectra', 'grug/grugantuar': 'grugantuar',
           'earth/anglopine': 'the_anglopine', 'earth/titanosalmon': 'titansalmon'}


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def paths(model):
    sub, name = model.split('/')
    geo = os.path.join(RES, 'geo', 'kotm', sub, name + '.geo.json')
    anim = os.path.join(RES, 'animations', 'kotm', sub, os.environ.get('ANIM', name) + '.animation.json')
    tname = os.environ.get('TEX') or TEXNAME.get(model, name)
    tex = os.path.join(RES, 'textures', 'kotm', sub, 'entities', tname + '.png')
    if sub == 'prop':        # the attack props (tools/gen_kotm_props.py) keep their texture beside nothing else
        tex = os.path.join(RES, 'textures', 'kotm', 'prop', tname + '.png')
    return geo, anim, tex


def open_model(model, anims=True):
    geo, anim, tex = paths(model)
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': model.replace('/', '_'), 'format': 'bedrock'})
    # files are read by Blockbench itself from disk: inlining them in the eval string crashed its renderer (Node string handling) on big files
    ev('Codecs.bedrock.parse(JSON.parse(require("fs").readFileSync(%s, "utf8")), %s); Canvas.updateAll(); Cube.all.length' % (json.dumps(os.path.abspath(geo)), json.dumps(geo)))
    if os.path.exists(tex):
        w, h = Image.open(tex).size
        bb_mcp.tool('create_texture', {'name': os.path.basename(tex), 'data': tex, 'width': w, 'height': h})
        ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})
    if anims and os.path.exists(anim):
        if isinstance(anims, (list, tuple, set)):        # only these clips (and idle): a small file in the shots folder
            data = json.load(open(anim))
            keep = {k: v for k, v in data['animations'].items() if k in anims or k == 'idle'}
            anim = os.path.join(bb_mcp.SHOTS, 'bb_clips.animation.json')
            os.makedirs(bb_mcp.SHOTS, exist_ok=True)
            json.dump({'format_version': data.get('format_version', '1.8.0'), 'animations': keep}, open(anim, 'w'), separators=(',', ':'))
        ev('var p = %s; Animator.loadFile({path: p, content: require("fs").readFileSync(p, "utf8")}); Animation.all.length' % json.dumps(os.path.abspath(anim)))
    if os.environ.get('HIDE'):        # HIDE=bone,bone: those bones' cubes hidden (to see what they cover)
        ev("""var hide = new Set(); %s.forEach(n => { var g = Group.all.find(g => g.name == n); if (g) (function w(g){ g.children.forEach(c => { if (c instanceof Cube) hide.add(c.uuid); else w(c); }); })(g); });
Cube.all.forEach(c => { c.visibility = !hide.has(c.uuid); }); Canvas.updateAll(); true""" % json.dumps(os.environ['HIDE'].split(',')))


def extent():
    """[min xyz, max xyz] of the model at rest (model units). Effect cubes (a breath's, a beam's) sit far off the body and are hidden in game: cubes named like
    them, and any cube whose centre is far from the body's (more than 2.5x the median distance from the median centre), do not count, so the camera frames the body."""
    return json.loads(json.loads(ev("""var cs = []; Cube.all.forEach(c => { if (c.mesh && !/breath|beam|laser|fx|flame|smoke|particle/i.test(c.name)) { var b = new THREE.Box3().expandByObject(c.mesh); cs.push({b: b, c: b.getCenter(new THREE.Vector3())}); } });
function med(a) { a = a.slice().sort((x, y) => x - y); return a[Math.floor(a.length / 2)]; }
var m = new THREE.Vector3(med(cs.map(o => o.c.x)), med(cs.map(o => o.c.y)), med(cs.map(o => o.c.z)));
var md = med(cs.map(o => o.c.distanceTo(m))), lim = Math.max(md * 2.5, 1);
var b = new THREE.Box3(); cs.forEach(o => { if (o.c.distanceTo(m) <= lim) b.union(o.b); });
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
    open_model(model, anims=[anim])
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


def gif(out, model, anims, fps=12, loops=1):
    """Each clip played through at fps from one camera (CAM), one GIF per clip: <out>/<clip>.gif. A ground line is drawn at the feet."""
    open_model(model, anims=list(anims))
    vid = view(w=int(os.environ.get('W', 360)), h=int(os.environ.get('H', 270)))
    pose('__rest__', 0)
    cs, mid = cams(extent())
    os.makedirs(out, exist_ok=True)
    for anim in anims:
        for tries in range(5):          # the file loads asynchronously now and then: wait for the clip
            got = json.loads(ev('var a = Animation.all.find(a => a.name == %s); a ? a.length : -1' % json.dumps(anim)))
            if float(got) >= 0:
                break
            time.sleep(1.0)
        length = float(got)
        n = max(2, int(round(length * fps)))
        frames, full = [], []
        for i in range(n + 1):
            t = round(min(length, i / fps), 3)
            pose(anim, t)
            time.sleep(float(os.environ.get('PACE', 0.12)))          # let Blockbench breathe between captures
            im = shot(vid, cs[int(os.environ.get('CAM', 0)) % len(cs)], mid)
            bg = Image.new('RGBA', im.size, (28, 28, 34, 255))
            bg.alpha_composite(im)
            d = ImageDraw.Draw(bg)
            d.text((8, 6), '%s  %.2f / %.2f s' % (anim, t, length), fill=(255, 210, 90, 255))
            full.append(bg)
            frames.append(bg.convert('P', palette=Image.ADAPTIVE, colors=128))
        # every frame, in pages of PAGE (default 12) tiles, to look at one by one
        per = int(os.environ.get('PAGE', 12))
        for pg in range(0, len(full), per):
            chunk = full[pg:pg + per]
            tw, th = chunk[0].size
            cols = 4
            sheet_im = Image.new('RGBA', (tw * cols, th * ((len(chunk) + cols - 1) // cols)), (28, 28, 34, 255))
            for j, fr in enumerate(chunk):
                sheet_im.alpha_composite(fr, ((j % cols) * tw, (j // cols) * th))
            sheet_im.save(os.path.join(out, '%s_p%d.png' % (anim, pg // per + 1)))
        p = os.path.join(out, anim + '.gif')
        frames[0].save(p, save_all=True, append_images=frames[1:] * loops, duration=int(1000 / fps), loop=0, disposal=2)
        print(p)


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
    elif cmd == 'gif':
        gif(sys.argv[2], sys.argv[3], sys.argv[4:], fps=int(os.environ.get('FPS', 12)))
