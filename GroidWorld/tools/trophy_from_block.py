#!/usr/bin/env python3
"""A trophy from a Java block model (an Animated Java rig's bone, as Lothric's head), for gen_trophies.py: its textures packed side by side into one
atlas, its elements (rotations and face UV rotations kept) written as an OBJ, then fitted and registered as `add` does.

    python3 tools/trophy_from_block.py <boss id> "<Name>" <tier> <model json path>      e.g. groidcinematics:lothric "Lothric" 4 \
        src/main/resources/assets/groidcinematics/models/cinder/aj_rig/head.json
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_trophies as g
from PIL import Image

FACES = {  # corners TL, TR, BR, BL seen from outside, from (a) and to (b)
    'north': lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])],
    'south': lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])],
    'west': lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])],
    'east': lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])],
    'up': lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])],
    'down': lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])],
}


def rot(p, r):
    if not r or not r.get('angle'): return p
    o, t = r['origin'], math.radians(r['angle'])
    x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    c, s = math.cos(t), math.sin(t)
    if r['axis'] == 'x': y, z = y * c - z * s, y * s + z * c
    elif r['axis'] == 'y': x, z = x * c + z * s, -x * s + z * c
    else: x, y = x * c - y * s, x * s + y * c
    return (x + o[0], y + o[1], z + o[2])


def tex_path(ref):
    ns, path = ref.split(':', 1) if ':' in ref else ('minecraft', ref)
    return os.path.join(g.RES, 'assets', ns, 'textures', path + '.png')


def main(boss, name, tier, model):
    m = json.load(open(model))
    keys = list(m['textures'])
    ims = [Image.open(tex_path(m['textures'][k])).convert('RGBA') for k in keys]
    W, H = sum(i.size[0] for i in ims), max(i.size[1] for i in ims)
    atlas, x0 = Image.new('RGBA', (W, H)), {}
    x = 0
    for k, im in zip(keys, ims):
        atlas.paste(im, (x, 0)); x0[k] = (x, im.size[0], im.size[1]); x += im.size[0]
    vs, vts, faces = [], [], []
    for e in m['elements']:
        for side, f in e.get('faces', {}).items():
            k = f['texture'].lstrip('#')
            if k not in x0: continue
            ox, w, h = x0[k]
            u1, v1, u2, v2 = f['uv']
            uv = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
            turn = int(f.get('rotation', 0)) // 90
            uv = uv[-turn:] + uv[:-turn] if turn else uv
            corners = [rot(p, e.get('rotation')) for p in FACES[side](e['from'], e['to'])]
            idx = []
            for p, (u, v) in zip(corners, uv):
                vs.append(tuple(c / 16 for c in p))
                vts.append(((ox + u / 16 * w) / W, 1 - (v / 16 * h) / H))
                idx.append(len(vs))
            faces.append([idx[0], idx[3], idx[2], idx[1]])             # TL BL BR TR: counter-clockwise from outside
    text = '\n'.join(['v %f %f %f' % v for v in vs] + ['vt %f %f' % t for t in vts] + ['f ' + ' '.join('%d/%d' % (i, i) for i in f) for f in faces])
    tid = g.slug(boss)
    obj, box = g.fit(text, tid)
    g.write(os.path.join(g.MODELS, tid + '.obj'), obj)
    g.write(os.path.join(g.MODELS, tid + '.mtl'), 'newmtl m0\nmap_Kd groidcinematics:block/trophy/%s\n' % tid)
    os.makedirs(g.TEXTURES, exist_ok=True)
    atlas.save(os.path.join(g.TEXTURES, tid + '.png'))
    old = next((r for r in g.table() if r['id'] == tid), {})
    row = dict(old, id=tid, boss=boss, tier=int(tier), name=name, box=box, built='block ' + os.path.relpath(model, g.ROOT),
               sound=old.get('sound', ''), pitch=old.get('pitch', 1.0), particles=old.get('particles', ['minecraft:poof', 'minecraft:crit']))
    g.put(row)
    g.refresh()
    print(tid, box, len(faces), 'faces')


if __name__ == '__main__':
    main(*sys.argv[1:5])
