#!/usr/bin/env python3
"""Textured preview of a Bestiary beast (assets/bestiary/models/beast/<name>.json, or Skarrn's rig) in rest pose: a z-buffered orthographic render from several yaws.

    python3 tools/bestiary_view.py <out.png> <beast> [<beast> ...] [--yaws 35,125,215,305] [--pitch 18] [--size 520] [--bg 22,24,32] [--pose 'bone=rx,ry,rz;bone=...']
    python3 tools/bestiary_view.py <out.png> --model <model.json> --tex <tex.png> ...      a model file outside the assets (a redesign draft)

Same box-UV and bone maths as tools/trophy_from_beast.py. Bone-level rest rotations are ignored (the files carry pivots only); part rotations apply."""
import json, math, os, sys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
BEAST = os.path.join(HERE, '..', 'src/main/resources/assets/bestiary')


def rotzyx(v, r):
    x, y, z = v
    c, s = math.cos(r[0]), math.sin(r[0]); y, z = y * c - z * s, y * s + z * c
    c, s = math.cos(r[1]), math.sin(r[1]); x, z = x * c + z * s, -x * s + z * c
    c, s = math.cos(r[2]), math.sin(r[2]); x, y = x * c - y * s, x * s + y * c
    return (x, y, z)


def load(name, model=None, tex=None):
    """-> (model dict {tex, bones, parts}, texture file)"""
    if model:
        return json.load(open(model)), tex
    rig = os.path.join(BEAST, 'rigs', name + '.json')
    if os.path.exists(rig):
        r = json.load(open(rig)); m = {'tex': r['texture'], 'bones': [], 'parts': []}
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
        return m, os.path.join(BEAST, 'textures/entity', name + '.png')
    return json.load(open(os.path.join(BEAST, 'models/beast', name + '.json'))), os.path.join(BEAST, 'textures/entity/beast', name + '.png')


def rotm(r):
    """rotation matrix for (rx, ry, rz) applied x then y then z like rotzyx"""
    out = []
    for v in ((1, 0, 0), (0, 1, 0), (0, 0, 1)): out.append(rotzyx(v, r))
    return np.array(out).T


def quads(m, pose=None):
    """world quads: [(4 points (x, y, z) y-up, 4 uv pixels, bone)]"""
    W, H = m['tex']
    bones = {b['name']: b for b in m['bones']}
    pose = pose or {}
    cache = {}
    def frame(b):
        """(R, pivot position) of a bone in model space with the pose applied (rotations about each bone's pivot, parents first)"""
        if b in cache: return cache[b]
        bo = bones[b]; par = bo['parent']
        if par: Rp, pp = frame(par)
        else: Rp, pp = np.eye(3), np.zeros(3)
        pw = pp + Rp @ np.array(bo['pivot'])
        R = Rp @ rotm(pose[b]) if b in pose else Rp
        cache[b] = (R, pw); return cache[b]
    out = []
    for part in m['parts']:
        R, bo = frame(part['bone'])
        o, s, g = part['origin'], part['size'], part.get('grow', [0, 0, 0])
        x0, y0, z0 = o[0] - g[0], o[1] - g[1], o[2] - g[2]
        x1, y1, z1 = o[0] + s[0] + g[0], o[1] + s[1] + g[1], o[2] + s[2] + g[2]
        w, h, d = s; u, v = part['uv']
        u1, u2, u3, u4, u5 = u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
        P = [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]
        polys = [((5, 4, 0, 1), (u1, v, u2, v + d)), ((2, 3, 7, 6), (u2, v + d, u3, v)), ((0, 4, 7, 3), (u, v + d, u1, v + d + h)),
                 ((1, 0, 3, 2), (u1, v + d, u2, v + d + h)), ((5, 1, 2, 6), (u2, v + d, u4, v + d + h)), ((4, 5, 6, 7), (u4, v + d, u5, v + d + h))]
        T = []
        for p in P:
            q = rotzyx(p, part.get('rot', [0, 0, 0])); off = part.get('offset', [0, 0, 0])
            w = bo + R @ np.array([q[0] + off[0], q[1] + off[1], q[2] + off[2]])
            T.append((-w[0] / 16, -w[1] / 16, w[2] / 16))
        for idx, (a, b, c, dd) in polys:
            out.append(([(T[i][0], T[i][1], T[i][2]) for i in idx], [(c, b), (a, b), (a, dd), (c, dd)], part['bone']))
    return out


def render(m, texfile, yaw, pitch=18, size=520, bg=(22, 24, 32), scale=None, center=None, pose=None):
    tex = np.array(Image.open(texfile).convert('RGBA'))
    glowf = texfile.replace('.png', '_glow.png')
    glow = np.array(Image.open(glowf).convert('RGBA')) if os.path.exists(glowf) else None
    W, H = m['tex']
    qs = quads(m, pose)
    ya, pa = math.radians(yaw), math.radians(pitch)
    def proj(p):
        x, y, z = p
        x, z = x * math.cos(ya) + z * math.sin(ya), -x * math.sin(ya) + z * math.cos(ya)
        y, z = y * math.cos(pa) - z * math.sin(pa), y * math.sin(pa) + z * math.cos(pa)
        return x, y, z
    pts = np.array([proj(p) for q in qs for p in q[0]])
    if center is None: center = ((pts[:, 0].min() + pts[:, 0].max()) / 2, (pts[:, 1].min() + pts[:, 1].max()) / 2)
    if scale is None: scale = 0.9 * size / max(pts[:, 0].max() - pts[:, 0].min(), pts[:, 1].max() - pts[:, 1].min(), 1e-6)
    img = np.zeros((size, size, 3), float); img[:] = bg
    zb = np.full((size, size), -1e9)
    light = np.array([-0.35, 0.8, 0.5]); light /= np.linalg.norm(light)
    for P, uv, bone in qs:
        Q = [proj(p) for p in P]
        n = np.cross(np.subtract(Q[1], Q[0]), np.subtract(Q[2], Q[0]))
        ln = np.linalg.norm(n)
        if ln < 1e-9: continue
        n = n / ln
        if n[2] < 0: n = -n                                                     # two-sided: face the camera
        shade = 0.45 + 0.55 * max(0.0, float(np.dot(n, np.array([-0.3, 0.7, 0.65]))))
        S = [((q[0] - center[0]) * scale + size / 2, size / 2 - (q[1] - center[1]) * scale, q[2]) for q in Q]
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = (S[i] for i in tri); ta, tb, tc = (uv[i] for i in tri)
            xs = [a[0], b[0], c[0]]; ys = [a[1], b[1], c[1]]
            x0, x1 = max(0, int(min(xs))), min(size - 1, int(max(xs)) + 1); y0, y1 = max(0, int(min(ys))), min(size - 1, int(max(ys)) + 1)
            if x1 < x0 or y1 < y0: continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(den) < 1e-9: continue
            l1 = ((b[1] - c[1]) * (gx - c[0]) + (c[0] - b[0]) * (gy - c[1])) / den
            l2 = ((c[1] - a[1]) * (gx - c[0]) + (a[0] - c[0]) * (gy - c[1])) / den
            l3 = 1 - l1 - l2
            ins = (l1 >= -0.001) & (l2 >= -0.001) & (l3 >= -0.001)
            if not ins.any(): continue
            z = l1 * a[2] + l2 * b[2] + l3 * c[2]
            uu = l1 * ta[0] + l2 * tb[0] + l3 * tc[0]; vv = l1 * ta[1] + l2 * tb[1] + l3 * tc[1]
            ix = np.clip(np.floor(uu * tex.shape[1] / W - 1e-4).astype(int), 0, tex.shape[1] - 1)
            iy = np.clip(np.floor(vv * tex.shape[0] / H - 1e-4).astype(int), 0, tex.shape[0] - 1)
            col = tex[iy, ix]
            ok = ins & (col[..., 3] > 40) & (z > zb[y0:y1 + 1, x0:x1 + 1])
            if not ok.any(): continue
            rgb = col[..., :3].astype(float) * shade
            if glow is not None:
                gc = glow[np.clip(iy, 0, glow.shape[0] - 1), np.clip(ix, 0, glow.shape[1] - 1)]
                on = gc[..., 3] > 40
                rgb = np.where(on[..., None], np.maximum(rgb, gc[..., :3].astype(float)), rgb)
            sub = img[y0:y1 + 1, x0:x1 + 1]; sub[ok] = rgb[ok]
            zb[y0:y1 + 1, x0:x1 + 1][ok] = z[ok]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)), center, scale


def main():
    a = sys.argv[1:]
    if len(a) < 2: sys.exit(__doc__)
    out = a[0]; names = []; yaws = [35, 125, 215, 305]; pitch = 18; size = 520; bg = (22, 24, 32); model = tex = None; pose = {}
    i = 1
    while i < len(a):
        if a[i] == '--yaws': yaws = [float(x) for x in a[i + 1].split(',')]; i += 2
        elif a[i] == '--pitch': pitch = float(a[i + 1]); i += 2
        elif a[i] == '--size': size = int(a[i + 1]); i += 2
        elif a[i] == '--bg': bg = tuple(int(x) for x in a[i + 1].split(',')); i += 2
        elif a[i] == '--model': model = a[i + 1]; i += 2
        elif a[i] == '--tex': tex = a[i + 1]; i += 2
        elif a[i] == '--pose':
            for it in a[i + 1].split(';'):
                k, v = it.split('='); pose[k] = tuple(float(x) for x in v.split(','))
            i += 2
        else: names.append(a[i]); i += 1
    rows = []
    for n in (names or ['model']):
        m, tf = load(n, model, tex)
        row = []
        # one framing for every yaw of a beast so the views are comparable
        _, c0, s0 = render(m, tf, yaws[0], pitch, size, bg, pose=pose)
        for y in yaws:
            im, _, _ = render(m, tf, y, pitch, size, bg, scale=s0 * 0.92, pose=pose)
            row.append(im)
        rows.append(row)
    sheet = Image.new('RGB', (size * len(yaws), size * len(rows)), bg)
    for r, row in enumerate(rows):
        for c, im in enumerate(row): sheet.paste(im, (c * size, r * size))
    sheet.save(out); print('wrote', out, sheet.size)


if __name__ == '__main__':
    main()
