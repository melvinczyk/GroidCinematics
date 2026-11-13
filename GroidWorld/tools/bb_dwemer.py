#!/usr/bin/env python3
"""The Dwemer constructs in Blockbench (MCP plugin on :3000; tools/bb_mcp.py client). Models: tools/dwemer_models.py; paint:
tools/dwemer_paint.py; animations: tools/dwemer_anims.py.

Each model is imported into Blockbench as bedrock geometry, textured, its animations built there (a base model's own animations
imported first, then ours added as Blockbench keyframes), rendered, and exported from Blockbench with the GeckoLib plugin.

  python3 tools/bb_dwemer.py sheet <id> <out.png>                 four views of the model
  python3 tools/bb_dwemer.py anims <id> <out.png> [anim ...]      frames from each animation (all of ours when none named)
  python3 tools/bb_dwemer.py export <id>|all                      geo, animations, texture and glowmask into assets/groidcinematics
"""
import json
import os
import sys
import time

from PIL import Image, ImageDraw

import bb_mcp
import dwemer_models as M

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
OUT = {'geo': os.path.join(ASSETS, 'geo', 'delve'), 'anim': os.path.join(ASSETS, 'animations', 'delve'),
       'tex': os.path.join(ASSETS, 'textures', 'entity', 'delve')}
TMP = os.environ.get('DWEMER_TMP', '/tmp/bb_dwemer')
os.makedirs(TMP, exist_ok=True)

# camera: (target height, distance, the side the model faces in Blockbench)
FRAME = {'sphere_prime': (26, 70, 1), 'spider_queen': (16, 75, -1), 'steam_ballista': (11, 55, -1), 'arbiter': (36, 110, -1),
         'aether_gyro': (14, 55, -1), 'kit_gyro': (14, 55, -1), 'brass_roller': (9, 48, -1), 'clockwork_hound': (9, 42, -1), 'steam_sentry': (10, 45, -1),
         'bellows_tender': (11, 42, -1), 'arc_walker': (22, 75, -1)}


def ev(js):
    time.sleep(0.15)                                  # Blockbench falls over when calls arrive back to back
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def load(vid):
    make, bounds = M.MODELS[vid]
    b = make()
    gp, tp = b.finish(vid, TMP, bounds)
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': vid, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': gp})
    time.sleep(0.5)
    w, h = Image.open(tp).size
    bb_mcp.tool('create_texture', {'name': vid + '.png', 'data': tp, 'width': w, 'height': h})
    ev('Project.texture_width = %d; Project.texture_height = %d; Texture.all.forEach(t => { t.use_as_default = true; }); '
       'Cube.all.forEach(c => c.applyTexture(Texture.all[0], true)); Canvas.updateAll(); true' % (w, h))
    return b, gp, tp


def load_anims(vid, b):
    import dwemer_anims as A
    if b.base:
        path = os.path.join(M.MEB, M.BASES[b.base][2])
        ev('Animator.loadFile({path: %s, content: %s}); true' % (json.dumps(path), json.dumps(open(path).read())))
    for name, length, loop, bones in A.ANIMS[vid]():
        ev('var a = new Animation({name: %s, length: %s, loop: %s, snapping: 20}).add(); var K = %s; '
           'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
           'K[b].forEach(k => an.addKeyframe(k)); } true' % (json.dumps(name), length, json.dumps(loop), json.dumps(A.blockbench(bones))))


def pose(name, t):
    ev('var a = Animation.all.find(a => a.name == %s); if (a) { a.select(); Timeline.setTime(%s); Animator.preview(); } true' % (json.dumps(name), t))


def view(vid='dw', w=520, h=520):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': True, 'copy_view': 'none'})
    return vid


def shot(pos, target, vid='dw'):
    os.environ['SHOT'] = 'dwemer_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective', 'fov': 40})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def cams(vid):
    mid, d, f = FRAME[vid]
    return mid, [(0, mid + 0.1 * d, f * d * 1.05), (0.75 * d, mid + 0.3 * d, f * 0.75 * d), (-d * 1.05, mid + 0.15 * d, 0),
                 (-0.6 * d, mid + 0.45 * d, -f * 0.8 * d)]


def grid(tiles, cols, out, title=''):
    tw, th = tiles[0][1].size
    rows = (len(tiles) + cols - 1) // cols
    im = Image.new('RGBA', (tw * cols, th * rows + 28), (34, 30, 28, 255))
    d = ImageDraw.Draw(im)
    d.text((10, 8), title, fill=(255, 214, 110, 255))
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th + 28
        im.alpha_composite(t, (x, y))
        d.text((x + 8, y + 6), label, fill=(255, 214, 110, 255))
    im.save(out)


def close():
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': 'dw'})
    except Exception:
        pass
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')


def sheet(vid, out):
    load(vid)
    view('dw', 380, 380)
    mid, cs = cams(vid)
    tiles = []
    for c in cs:
        tiles.append(('', shot(list(c), [0, mid, 0])))
        time.sleep(0.3)
    grid(tiles, 4, out, vid)
    close()


def anims(vid, out, names):
    import dwemer_anims as A
    b, _, _ = load(vid)
    load_anims(vid, b)
    view('dw', 260, 260)
    mid, cs = cams(vid)
    cam = list(cs[1])
    ours = {a[0]: a[1] for a in A.ANIMS[vid]()}
    tiles = []
    for n in names or list(ours):
        L = ours.get(n, 1.0)
        for k in range(4):
            t = round(L * (k + 0.5) / 4, 3)
            pose(n, t)
            tiles.append(('%s %.2f' % (n, t), shot(cam, [0, mid, 0])))
            time.sleep(0.25)
    grid(tiles, 8, out, vid)
    close()


def export(vid):
    b, gp, tp = load(vid)
    load_anims(vid, b)
    for k in OUT.values():
        os.makedirs(k, exist_ok=True)
    print(vid, bb_mcp.tool('geckolib_export_model', {'mode': 'compile', 'path': os.path.join(OUT['geo'], vid + '.geo.json'), 'overwrite': True,
                                                      'max_content_length': 0})[:120])
    print(vid, bb_mcp.tool('geckolib_export_animations', {'mode': 'compile', 'path': os.path.join(OUT['anim'], vid + '.animation.json'),
                                                           'overwrite': True, 'max_content_length': 0})[:120])
    Image.open(tp).save(os.path.join(OUT['tex'], vid + '.png'))
    g = Image.open(os.path.join(TMP, vid + '_glowmask.png'))
    if g.getbbox():
        g.save(os.path.join(OUT['tex'], vid + '_glowmask.png'))
    close()


def main():
    cmd, vid = sys.argv[1], sys.argv[2]
    if cmd == 'sheet':
        sheet(vid, sys.argv[3])
    elif cmd == 'anims':
        anims(vid, sys.argv[3], sys.argv[4:])
    elif cmd == 'export':
        for v in (M.MODELS if vid == 'all' else [vid]):
            export(v)


if __name__ == '__main__':
    main()
