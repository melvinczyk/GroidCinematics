"""Forge: author a Bestiary beast model (assets/bestiary/models/beast/<name>.json: bones with parent-relative pivots, box-UV parts) from boxes placed in ABSOLUTE
model space, with hand-painted faces. Model space is the file's own: x right, y DOWN (negative is up), z front is negative; a bone's absolute pivot is the sum of its chain.

    f = Forge('ember_heart', 512, 256, bones=[('body', None, (0, 1.5, 0)), ('head', 'body', (0, -32.7, -21.9)), ...])   # pivots as in the file (parent-relative)
    f.box('body', cx, cy, cz, w, h, d, kind='stone', rot=(rx, ry, rz), grow=0)            # a box centred at (cx, cy, cz) in absolute space, turned about its centre (radians)
    f.save(outdir)                                                                         # model.json, tex.png, glow.png

Faces are painted at one texel per unit, per box, by `kind` (see KINDS); a kind is a function (Face, rng) that fills the face's RGBA image and its glow image.
Rotations follow tools/bestiary_view.py / trophy_from_beast.py (x then y then z, applied to the corner offsets about the centre)."""
import json, math, os, random
import numpy as np
from PIL import Image


def hexc(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


class Face:
    """one painted face: .rgb (h, w, 3) floats, .a (h, w) alpha, .g (h, w) glow alpha, name in top/bottom/front/back/left/right; row 0 is the face's top edge for the four sides"""
    def __init__(self, name, w, h):
        self.name, self.w, self.h = name, w, h
        self.rgb = np.zeros((h, w, 3)); self.a = np.full((h, w), 255, np.uint8); self.g = np.zeros((h, w), np.uint8)
        self.glow = np.zeros((h, w, 3))

    def put(self, x, y, c, glow=False):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.rgb[y, x] = c
            if glow: self.g[y, x] = 255; self.glow[y, x] = c
            else: self.g[y, x] = 0


class Forge:
    def __init__(self, name, W, H, bones):
        self.name, self.W, self.H = name, W, H
        self.bones = [{'name': n, 'parent': p, 'pivot': list(pv)} for n, p, pv in bones]
        self.by = {b['name']: b for b in self.bones}
        self.items = []
        self.seed = 1

    def absp(self, bone):
        x = y = z = 0.0
        while bone:
            p = self.by[bone]['pivot']; x += p[0]; y += p[1]; z += p[2]; bone = self.by[bone]['parent']
        return x, y, z

    def box(self, bone, cx, cy, cz, w, h, d, kind='stone', rot=(0, 0, 0), grow=0.0, **kw):
        assert w >= 1 and h >= 1 and d >= 1 and w == int(w) and h == int(h) and d == int(d), (bone, w, h, d)
        ax, ay, az = self.absp(bone)
        self.items.append(dict(bone=bone, offset=[cx - ax, cy - ay, cz - az], rot=list(rot), origin=[-w / 2, -h / 2, -d / 2], size=[int(w), int(h), int(d)],
                               grow=[grow] * 3, kind=kind, kw=kw))

    def mirror(self, fn):
        """call fn(s) for s = -1 and +1"""
        for s in (-1, 1): fn(s)

    def pack(self):
        """shelf-pack every box footprint (2d+2w by d+h) into the atlas, tallest first"""
        order = sorted(range(len(self.items)), key=lambda i: -(self.items[i]['size'][2] + self.items[i]['size'][1]))
        x = y = shelf = 0
        for i in order:
            w, h, d = self.items[i]['size']; fw, fh = 2 * d + 2 * w, d + h
            if x + fw > self.W: x, y, shelf = 0, y + shelf, 0
            if y + fh > self.H: raise SystemExit('atlas full at box %d of %d (%dx%d): grow H' % (i, len(self.items), self.W, self.H))
            self.items[i]['uv'] = [x, y]; x += fw; shelf = max(shelf, fh)
        return y + shelf

    def save(self, out):
        used = self.pack()
        os.makedirs(out, exist_ok=True)
        col = np.zeros((self.H, self.W, 4), np.uint8); glo = np.zeros((self.H, self.W, 4), np.uint8)
        for n, it in enumerate(self.items):
            w, h, d = it['size']; u, v = it['uv']
            rng = random.Random(self.seed * 1000 + n)
            rects = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'left': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'right': (u + d + w, v + d, d, h),
                     'back': (u + 2 * d + w, v + d, w, h)}
            fn = KINDS[it['kind']]
            faces = {k: Face(k, r[2], r[3]) for k, r in rects.items()}
            fn(faces, (w, h, d), rng, **it['kw'])
            for k, r in rects.items():
                f = faces[k]
                col[r[1]:r[1] + r[3], r[0]:r[0] + r[2], :3] = np.clip(f.rgb, 0, 255).astype(np.uint8); col[r[1]:r[1] + r[3], r[0]:r[0] + r[2], 3] = f.a
                glo[r[1]:r[1] + r[3], r[0]:r[0] + r[2], :3] = np.clip(f.glow, 0, 255).astype(np.uint8); glo[r[1]:r[1] + r[3], r[0]:r[0] + r[2], 3] = f.g
        Image.fromarray(col).save(os.path.join(out, 'tex.png')); Image.fromarray(glo).save(os.path.join(out, 'glow.png'))
        parts = [{'bone': it['bone'], 'offset': [round(x, 4) for x in it['offset']], 'rot': [round(x, 5) for x in it['rot']], 'origin': it['origin'], 'size': it['size'],
                  'grow': it['grow'], 'uv': it['uv']} for it in self.items]
        json.dump({'name': self.name, 'tex': [self.W, self.H], 'glow': True, 'bones': self.bones, 'parts': parts}, open(os.path.join(out, 'model.json'), 'w'))
        print('%s: %d boxes, atlas used to row %d of %d' % (self.name, len(self.items), used, self.H))


# ---------------------------------------------------------------- painters (hand-placed structure, not noise)
def ramp(pal, t):
    t = min(max(t, 0), 0.999) * (len(pal) - 1); i = int(t); f = t - i
    return pal[i] if f < 0.5 else pal[min(i + 1, len(pal) - 1)]


def strata(face, pal, base, rng, band=(4, 7), joint=(6, 10), lift=1, seams=None, seamc=None, glow_seam=False):
    """masonry of big crust plates: horizontal bands with a lit top row and a dark bottom row, staggered vertical joints, an optional lava seam between some bands"""
    W, H = face.w, face.h
    y = 0; bi = 0
    while y < H:
        bh = rng.randint(*band) if H > 8 else H
        tone = min(max(base + rng.choice((-1, 0, 0, 1)), 0), len(pal) - 1)
        x = -rng.randint(0, joint[1]); xs = []
        while x < W:
            jw = rng.randint(*joint); xs.append((x, x + jw)); x += jw
        for (x0, x1) in xs:
            t2 = min(max(tone + rng.choice((-1, 0, 0, 0, 1)) * (1 if W > 6 else 0), 0), len(pal) - 1)
            for yy in range(y, min(H, y + bh)):
                for xx in range(max(0, x0), min(W, x1)):
                    k = t2
                    if yy == y and bh > 2: k = min(k + lift, len(pal) - 1)
                    elif yy == y + bh - 1 and bh > 2: k = max(k - 1, 0)
                    if xx == max(0, x0) and x0 > 0 and W > 6: k = max(k - 1, 0)
                    face.put(xx, yy, pal[k])
        if seams and bi in seams and y > 0:
            ln = rng.randint(max(2, W // 2), max(3, W - 1)); x0 = rng.randint(0, max(0, W - ln))
            for xx in range(x0, min(W, x0 + ln)):
                face.put(xx, y - 1 if y > 0 else y, seamc[1], glow=glow_seam)
                if rng.random() < 0.5: face.put(xx, y, seamc[0], glow=glow_seam)
        y += bh; bi += 1


def crack(face, rng, cols, x, y, n, dx=0, dy=1, branch=0.18, glow=True):
    """a lava crack: a wandering pixel-perfect line with a hot core and a darker rim; one step sideways at a time"""
    pts = []
    for _ in range(n):
        pts.append((x, y))
        if rng.random() < 0.45: x += rng.choice((-1, 1)) if dx == 0 else dx
        else: y += dy if dy else rng.choice((-1, 1))
        if rng.random() < branch * 0.3 and n > 5:
            crack(face, rng, cols, x, y, n // 2, dx=rng.choice((-1, 1)), dy=0 if rng.random() < 0.5 else 1, branch=0, glow=glow)
    for (px, py) in pts:
        face.put(px, py, cols[1], glow=glow)
    for i, (px, py) in enumerate(pts):
        if i % 3 == 0: face.put(px, py, cols[2], glow=glow)


def smooth(face, pal, base, ribs=0, keel=True):
    """calm armour: a soft cylinder shade (centre lighter, edges darker), a lit top row, a dark bottom row and `ribs` evenly spaced groove lines; no random joints"""
    W, H = face.w, face.h
    rows = sorted({int(round((i + 1) * H / (ribs + 1))) for i in range(ribs)}) if ribs else []
    for y in range(H):
        for x in range(W):
            t = base
            if W > 4:
                m = abs((x + 0.5) / W - 0.5) * 2                      # 0 at the centre, 1 at the edge
                t += 1 if m < 0.33 else (-1 if m > 0.8 else 0)
            if y == 0 and H > 2: t += 1
            if y == H - 1 and H > 2: t -= 1
            if y in rows: t -= 1
            elif y - 1 in rows: t += 1
            if keel and W > 6 and x == W // 2 and y not in rows: t += 0
            face.put(x, y, pal[min(max(t, 0), len(pal) - 1)])


def sheen(face, pal, base=2):
    """obsidian: smooth darks with one soft diagonal light band and a dark base"""
    W, H = face.w, face.h
    for y in range(H):
        for x in range(W):
            t = base + (1 if (x + y * 2) % (W + 8) < max(2, W // 4) else 0) + (1 if (x * 2 + y) % 11 == 0 and W > 5 else 0)
            if y == 0 and H > 2: t += 1
            if y == H - 1 and H > 2: t -= 1
            face.put(x, y, pal[min(max(t, 0), len(pal) - 1)])


def fill(face, c, glow=False):
    for y in range(face.h):
        for x in range(face.w): face.put(x, y, c, glow=glow)


def grad(face, pal, vert=True, flip=False, glow=False, rim=True):
    W, H = face.w, face.h
    for y in range(H):
        for x in range(W):
            t = (y / max(1, H - 1)) if vert else (x / max(1, W - 1))
            if flip: t = 1 - t
            face.put(x, y, ramp(pal, t), glow=glow)


KINDS = {}
