#!/usr/bin/env python3
"""A trophy from a Bestiary beast model (assets/bestiary/models/beast/<name>.json: bones with parent-relative pivots, box-UV parts), for gen_trophies.py.
Keeps one bone and its children (`--part`, default all) in rest pose, written as OBJ and registered as `add` does.

    python3 tools/trophy_from_beast.py <boss id> "<Name>" <tier> <beast name> [bone,bone..|bone+]   e.g. groidcinematics:bs_sand_maw "The Sand Maw" 3 sand_maw head+
A trailing + keeps the bone's children too. Several bones: comma list.
"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_trophies as g
from PIL import Image

BEAST = os.path.join(g.ASSETS, '..', 'bestiary')


def rotzyx(v, r):
    x, y, z = v
    c, s = math.cos(r[0]), math.sin(r[0]); y, z = y * c - z * s, y * s + z * c          # x
    c, s = math.cos(r[1]), math.sin(r[1]); x, z = x * c + z * s, -x * s + z * c         # y
    c, s = math.cos(r[2]), math.sin(r[2]); x, y = x * c - y * s, x * s + y * c          # z
    return (x, y, z)


def cube(part, W, H):
    o, s, g_ = part['origin'], part['size'], part['grow']
    x0, y0, z0 = o[0] - g_[0], o[1] - g_[1], o[2] - g_[2]
    x1, y1, z1 = o[0] + s[0] + g_[0], o[1] + s[1] + g_[1], o[2] + s[2] + g_[2]
    w, h, d = s
    u, v = part['uv']
    u1, u2, u3, u4, u5 = u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
    P = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
    polys = [((5, 4, 0, 1), (u1, v, u2, v + d)), ((2, 3, 7, 6), (u2, v + d, u3, v)), ((0, 4, 7, 3), (u, v + d, u1, v + d + h)),
             ((1, 0, 3, 2), (u1, v + d, u2, v + d + h)), ((5, 1, 2, 6), (u2, v + d, u4, v + d + h)), ((4, 5, 6, 7), (u4, v + d, u5, v + d + h))]
    return P, polys


def main(boss, name, tier, beast, keep=''):
    rig = os.path.join(BEAST, 'rigs', beast + '.json')
    if os.path.exists(rig):                      # Skarrn's rig: absolute y-up pivots, only ear/antler rest rotations kept
        r = json.load(open(rig))
        m = {'tex': r['texture'], 'bones': [], 'parts': []}
        for b in r['bones']:
            px, py, pz = b['pivot']
            par = next((x for x in r['bones'] if x['name'] == b['parent']), None)
            ax, ay, az = par['pivot'] if par else (0, 0, 0)
            m['bones'].append({'name': b['name'], 'parent': b['parent'], 'pivot': [px - ax, -(py - ay), -(pz - az)]})
            rr = b.get('rot', [0, 0, 0]) if b['name'].startswith(('ear', 'antler')) else [0, 0, 0]
            for c in b['cubes']:
                w, h, d = c['size']
                m['parts'].append({'bone': b['name'], 'offset': [0, 0, 0], 'rot': [math.radians(-rr[0]), math.radians(rr[1]), math.radians(-rr[2])],
                                   'origin': [c['from'][0] - px, -(c['from'][1] + h - py), -(c['from'][2] + d - pz)], 'size': c['size'],
                                   'grow': [c.get('inflate', 0)] * 3, 'uv': c['uv']})
        tex_file = os.path.join(BEAST, 'textures/entity', beast + '.png')
    else:
        m = json.load(open(os.path.join(BEAST, 'models/beast', beast + '.json')))
        tex_file = os.path.join(BEAST, 'textures/entity/beast', beast + '.png')
    W, H = m['tex']
    bones = {b['name']: b for b in m['bones']}
    def chain(n):
        out = []
        while n: out.append(n); n = bones[n]['parent']
        return out
    toks = [k for k in keep.split(',') if k]
    names = [k.rstrip('+') for k in toks if not k.endswith('+')]
    subtree = [k.rstrip('+') for k in toks if k.endswith('+')]
    def kept(b):
        return not toks or b in names or any(x in chain(b) for x in subtree)
    def origin_of(b):
        x = y = z = 0.0
        for n in chain(b):
            p = bones[n]['pivot']; x += p[0]; y += p[1]; z += p[2]
        return (x, y, z)
    vs, vts, faces = [], [], []
    for part in m['parts']:
        if not kept(part['bone']): continue
        bo = origin_of(part['bone'])
        P, polys = cube(part, W, H)
        T = []
        for p in P:
            q = rotzyx((p[0], p[1], p[2]), part['rot'])
            T.append((q[0] + part['offset'][0] + bo[0], q[1] + part['offset'][1] + bo[1], q[2] + part['offset'][2] + bo[2]))
        cen = [sum(t[i] for t in T) / 8 for i in range(3)]
        for idx, (a, b, c, d) in polys:
            quad = [T[i] for i in idx]
            uvs = [(c, b), (a, b), (a, d), (c, d)]                                       # vertex 0..3: (u2,v1) (u1,v1) (u1,v2) (u2,v2)
            uvs = [(c, b), (a, b), (a, d), (c, d)]
            ids = []
            for p, (uu, vv) in zip(quad, uvs):
                vs.append((-p[0] / 16, -p[1] / 16, p[2] / 16))                             # the renderer's scale(-1,-1,1)
                vts.append((uu / W, 1 - vv / H)); ids.append(len(vs))
            pts = [vs[i - 1] for i in ids]
            n = [(pts[1][1] - pts[0][1]) * (pts[2][2] - pts[0][2]) - (pts[1][2] - pts[0][2]) * (pts[2][1] - pts[0][1]),
                 (pts[1][2] - pts[0][2]) * (pts[2][0] - pts[0][0]) - (pts[1][0] - pts[0][0]) * (pts[2][2] - pts[0][2]),
                 (pts[1][0] - pts[0][0]) * (pts[2][1] - pts[0][1]) - (pts[1][1] - pts[0][1]) * (pts[2][0] - pts[0][0])]
            fc = [sum(p[i] for p in pts) / 4 + 0 for i in range(3)]
            out = [fc[0] + cen[0] / 16, fc[1] - cen[1] / 16, fc[2] - cen[2] / 16]          # outward = face - cube centre (centre is in model space: flip x,y)
            out = [fc[0] - (-cen[0] / 16), fc[1] - (-cen[1] / 16), fc[2] - cen[2] / 16]
            if sum(a * b for a, b in zip(n, out)) < 0: ids.reverse()
            faces.append(ids)
    if not faces: sys.exit('no parts kept')
    text = '\n'.join(['v %f %f %f' % v for v in vs] + ['vt %f %f' % t for t in vts] + ['f ' + ' '.join('%d/%d' % (i, i) for i in f) for f in faces])
    tid = g.slug(boss)
    obj, box = g.fit(text, tid)
    g.write(os.path.join(g.MODELS, tid + '.obj'), obj)
    g.write(os.path.join(g.MODELS, tid + '.mtl'), 'newmtl m0\nmap_Kd groidcinematics:block/trophy/%s\n' % tid)
    os.makedirs(g.TEXTURES, exist_ok=True)
    tex = Image.open(tex_file).convert('RGBA')
    tex.save(os.path.join(g.TEXTURES, tid + '.png'))
    old = next((r for r in g.table() if r['id'] == tid), {})
    row = dict(old, id=tid, boss=boss, tier=int(tier), name=name, box=box, built='beast %s %s' % (beast, keep),
               sound=old.get('sound', ''), pitch=old.get('pitch', 1.0), particles=old.get('particles', ['minecraft:poof', 'minecraft:crit']))
    g.put(row); g.refresh()
    print(tid, box, len(faces), 'faces')


if __name__ == '__main__':
    main(*sys.argv[1:6])
