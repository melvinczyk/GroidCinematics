#!/usr/bin/env python3
"""Generates the boss armor sets' GeckoLib models, textures, glow layers and item icons.

  python tools/gen_armor.py roaring|paladin|helvar|ouros|boros|nameless|realm|all

Writes (under GroidWorld/src/main/resources/assets/groidcinematics/):
  geo/armor/<set>.geo.json, animations/armor/<set>.animation.json, textures/models/armor/<set>[_glow].png,
  textures/item/<set>_<piece>.png, models/item/<set>_<piece>.json

The Harbinger set is a hand-made model and is not generated here.

Model space is Bedrock's (y up, feet at 0, front is -z). Each set is a function that adds cubes to the eight armor bones that
GeckoLib's GeoArmorRenderer looks for (armorHead/Body/RightArm/LeftArm/RightLeg/LeftLeg/RightBoot/LeftBoot). Every face of every
cube gets its own patch of the atlas at the set's texel density, painted by its material: designed pixel art (outlines, bevels,
lames, rivets, stamped motifs) in a palette sampled from the boss, or a patch of the boss's own texture for its signature pieces
(cape, plume, tatters). Boss textures are read from the pack jars in libs/ (compile-only, gitignored), so the art always matches
the boss it comes from. Faces that paint identically share one atlas patch.
"""
import io
import json
import math
import os
import random
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
LIBS = os.path.join(ROOT, '..', 'libs')
PIECES = ('helmet', 'chestplate', 'leggings', 'boots')
FACES = ('north', 'south', 'east', 'west', 'up', 'down')

BONES = {  # name: pivot (the biped part each armor bone follows)
    'Head': (0, 24, 0), 'Body': (0, 24, 0), 'RightArm': (-5, 22, 0), 'LeftArm': (5, 22, 0),
    'RightLeg': (-2, 12, 0), 'LeftLeg': (2, 12, 0), 'RightBoot': (-2, 12, 0), 'LeftBoot': (2, 12, 0),
}


# ---------------------------------------------------------------- colour
def clamp(c):
    return tuple(max(0, min(255, int(round(v)))) for v in c[:3])


def mix(a, b, t):
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))


def rgba(c, a=255):
    return clamp(c) + (a,)


def boss_texture(jar, path):
    """A texture out of a pack jar in libs/ (the newest version if several match the jar prefix)."""
    jars = sorted(f for f in os.listdir(LIBS) if f.startswith(jar) and f.endswith('.jar'))
    if not jars:
        raise SystemExit(f'missing libs/{jar}*.jar (copy it from the pack)')
    return Image.open(io.BytesIO(zipfile.ZipFile(os.path.join(LIBS, jars[-1])).read(path))).convert('RGBA')


# ---------------------------------------------------------------- faces
class Face:
    """One cube face's pixels (w*h at the set's density) plus its emissive pixels. x right, y down as seen from outside."""

    def __init__(self, name, w, h, rng):
        self.name, self.w, self.h, self.rng = name, w, h, rng
        self.img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', (w, h), (0, 0, 0, 0))

    @property
    def side(self):
        return self.name not in ('up', 'down')

    def put(self, x, y, c, glow=False, a=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((x, y), rgba(c, a))
            if glow:
                self.glow.putpixel((x, y), rgba(c))

    def get(self, x, y):
        return self.img.getpixel((x, y))[:3]

    def fill(self, c, glow=False):
        self.rect(0, 0, self.w - 1, self.h - 1, c, glow)

    def rect(self, x0, y0, x1, y1, c, glow=False):
        for y in range(max(0, y0), min(self.h - 1, y1) + 1):
            for x in range(max(0, x0), min(self.w - 1, x1) + 1):
                self.put(x, y, c, glow)

    def hline(self, y, c, x0=0, x1=None, glow=False):
        self.rect(x0, y, self.w - 1 if x1 is None else x1, y, c, glow)

    def vline(self, x, c, y0=0, y1=None, glow=False):
        self.rect(x, y0, x, self.h - 1 if y1 is None else y1, c, glow)

    def clear(self, x, y):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((x, y), (0, 0, 0, 0))
            self.glow.putpixel((x, y), (0, 0, 0, 0))

    def stamp(self, rows, colours, x0=None, y0=None, glows=''):
        """Draw a pixel bitmap: rows of chars, '.' transparent (leave), others looked up in colours. Centred when x0/y0 is None."""
        bw, bh = max(len(r) for r in rows), len(rows)
        x0 = (self.w - bw) // 2 if x0 is None else x0
        y0 = (self.h - bh) // 2 if y0 is None else y0
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch == '.':
                    continue
                if ch == ' ':
                    self.clear(x0 + i, y0 + j)
                    continue
                self.put(x0 + i, y0 + j, colours[ch], ch in glows)

    def paste(self, src, glow=None):
        """Fill the face with an image (resized to fit, nearest), glow from a matching emissive image."""
        s = src.resize((self.w, self.h), Image.NEAREST)
        self.img.alpha_composite(s)
        if glow is not None:
            self.glow.alpha_composite(glow.resize((self.w, self.h), Image.NEAREST))


def layers(*mats):
    def m(f):
        for mat in mats:
            if mat:
                mat(f)
    return m


def only(faces, mat, other=None):
    """mat on the named faces, other (if any) on the rest."""
    def m(f):
        if f.name in faces:
            mat(f)
        elif other:
            other(f)
    return m


# ---------------------------------------------------------------- materials
class Pal:
    """A metal or cloth: base, highlight, shadow, and the outline/groove colour."""

    def __init__(self, base, hi, lo, line):
        self.base, self.hi, self.lo, self.line = base, hi, lo, line


def plate(p, speck=0.05, edge=True, rim=True):
    """Painted plate: soft top light, a few hand-placed-looking flecks, bright top/left rim and a dark bottom/right edge."""
    def m(f):
        rng = f.rng
        for y in range(f.h):
            t = y / max(1, f.h - 1)
            for x in range(f.w):
                c = p.base
                if f.side:
                    c = mix(c, p.hi, 0.22 * (1 - t) ** 2) if t < 0.5 else mix(c, p.lo, 0.35 * ((t - 0.5) * 2) ** 2)
                elif f.name == 'up':
                    c = mix(c, p.hi, 0.25)
                else:
                    c = mix(c, p.lo, 0.5)
                r = rng.random()
                if r < speck:
                    c = mix(c, p.hi, 0.35)
                elif r < speck * 2:
                    c = mix(c, p.lo, 0.45)
                f.put(x, y, c)
        if rim and f.w > 2 and f.h > 2:
            f.hline(0, mix(p.hi, p.base, 0.15))
            f.vline(0, mix(p.hi, p.base, 0.45), 1)
        if edge and f.w > 2 and f.h > 2:
            f.hline(f.h - 1, p.line)
            f.vline(f.w - 1, mix(p.lo, p.line, 0.5), 1)
    return m


def lames(p, every, start=0, groove=None, light=True):
    """Horizontal plate lames on the side faces: a dark groove line with a lit row under it, every `every` pixels."""
    def m(f):
        if not f.side:
            return
        for y in range(start, f.h - 1, every):
            if y <= 0:
                continue
            f.hline(y, groove or p.line, 1, f.w - 2)
            if light and y + 1 < f.h - 1:
                f.hline(y + 1, mix(p.base, p.hi, 0.5), 1, f.w - 2)
    return m


def rivets(p, xs, ys, faces=('north', 'south', 'east', 'west')):
    def m(f):
        if f.name not in faces:
            return
        for y in ys:
            for x in xs:
                xx = x if x >= 0 else f.w + x
                yy = y if y >= 0 else f.h + y
                f.put(xx, yy, p.hi)
                f.put(xx + 1, yy + 1, p.line)
    return m


def outline(fill, line, glow=True, width=1, faces=FACES):
    """The Roaring Knight's look: flat black with a thin lit outline round every face."""
    def m(f):
        if f.name not in faces:
            return
        f.fill(fill)
        for k in range(width):
            f.hline(k, line, glow=glow)
            f.hline(f.h - 1 - k, line, glow=glow)
            f.vline(k, line, glow=glow)
            f.vline(f.w - 1 - k, line, glow=glow)
    return m


def patch(src, box, glow=None, faces=None, flip=False, rot=0):
    """A patch of a boss texture (box = x0, y0, x1, y1 in its pixels) stretched over the face."""
    def m(f):
        if faces and f.name not in faces:
            return
        s = src.crop(box)
        g = glow.crop(box) if glow is not None else None
        if flip:
            s = s.transpose(Image.FLIP_LEFT_RIGHT)
            g = g.transpose(Image.FLIP_LEFT_RIGHT) if g is not None else None
        if rot:
            s = s.rotate(rot, expand=True)
            g = g.rotate(rot, expand=True) if g is not None else None
        f.paste(s, g)
    return m


def tile(src, box, faces=None, dx=0, dy=0):
    """A boss texture patch repeated at its own scale across the face."""
    def m(f):
        if faces and f.name not in faces:
            return
        s = src.crop(box)
        for y in range(f.h):
            for x in range(f.w):
                px = s.getpixel(((x + dx) % s.size[0], (y + dy) % s.size[1]))
                if px[3]:
                    f.put(x, y, px[:3], a=px[3])
    return m


def drip(c, depth, rng_seed=3, faces=('north', 'south', 'east', 'west')):
    """Tattered bottom edge: ragged transparent cuts, darkened tips."""
    def m(f):
        if f.name not in faces:
            return
        rng = random.Random(rng_seed + f.w * 31 + f.h)
        x = 0
        while x < f.w:
            w = rng.choice((1, 1, 2, 2, 3))
            d = rng.randint(0, depth)
            for xx in range(x, min(f.w, x + w)):
                for k in range(d):
                    f.clear(xx, f.h - 1 - k)
                if f.h - 1 - d >= 0:
                    f.put(xx, f.h - 1 - d, c)
            x += w
    return m


# ---------------------------------------------------------------- designed painters (the layered sets)
def bevel(p, inset=1, w=1):
    """A raised panel: lit top/left and dark bottom/right lines inset from the face's edge."""
    def m(f):
        if f.w < 2 * inset + 3 or f.h < 2 * inset + 3:
            return
        x0, y0, x1, y1 = inset, inset, f.w - 1 - inset, f.h - 1 - inset
        for k in range(w):
            f.hline(y0 + k, mix(p.hi, p.base, 0.3), x0 + k, x1 - k)
            f.vline(x0 + k, mix(p.hi, p.base, 0.55), y0 + k, y1 - k)
            f.hline(y1 - k, p.line, x0 + k, x1 - k)
            f.vline(x1 - k, mix(p.lo, p.line, 0.5), y0 + k, y1 - k)
    return m


def edge_lit(c, sides='tblr', glow=True, w=1, faces=FACES):
    """A thin (emissive) line along the named edges of the face: t(op) b(ottom) l(eft) r(ight)."""
    def m(f):
        if f.name not in faces:
            return
        for k in range(w):
            if 't' in sides:
                f.hline(k, c, glow=glow)
            if 'b' in sides:
                f.hline(f.h - 1 - k, c, glow=glow)
            if 'l' in sides:
                f.vline(k, c, glow=glow)
            if 'r' in sides:
                f.vline(f.w - 1 - k, c, glow=glow)
    return m


def seams(c, xs=(), ys=(), glow=False, faces=('north', 'south', 'east', 'west'), x0=0, x1=None, y0=0, y1=None):
    """Lines at fractions of the face (xs vertical, ys horizontal)."""
    def m(f):
        if f.name not in faces:
            return
        for x in xs:
            f.vline(min(f.w - 1, int(x * f.w)), c, y0, y1, glow=glow)
        for y in ys:
            f.hline(min(f.h - 1, int(y * f.h)), c, x0, x1, glow=glow)
    return m


def cracks(c, n=3, glow=True, length=9, seed=1, faces=('north', 'south', 'east', 'west')):
    """Jagged hairline cracks wandering down the face from random points on its upper part."""
    def m(f):
        if f.name not in faces or f.w < 5 or f.h < 6:
            return
        rng = random.Random(seed * 7919 + f.w * 13 + f.h)
        for _ in range(n):
            x, y = rng.randint(1, f.w - 2), rng.randint(0, max(0, f.h // 3))
            for _ in range(length):
                f.put(x, y, c, glow)
                y += 1
                x += rng.choice((-1, 0, 0, 1))
                if rng.random() < 0.25:
                    x += rng.choice((-1, 1))
                    f.put(x, y, mix(c, (0, 0, 0), 0.35), glow)
                if not (0 <= x < f.w and 0 <= y < f.h):
                    break
    return m


def quilt(p, step=4, faces=('north', 'south', 'east', 'west')):
    """Stitched diamond padding: a lighter diamond lattice over the base, a dark stitch at each crossing."""
    def m(f):
        if f.name not in faces:
            return
        for y in range(f.h):
            for x in range(f.w):
                d = (x + y) % step == 0 or (x - y) % step == 0
                if d:
                    f.put(x, y, mix(f.get(x, y), p.hi, 0.35))
                if (x % step == 0) and (y % step == 0):
                    f.put(x, y, p.line)
    return m


def cloth(p, period=5, strength=0.4, faces=('north', 'south', 'east', 'west')):
    """Hanging cloth: vertical folds (a sine of light across the face) that darken toward the hem."""
    def m(f):
        if f.name not in faces:
            return
        ph = f.rng.random() * 6
        for y in range(f.h):
            t = y / max(1, f.h - 1)
            for x in range(f.w):
                v = math.sin(x * 6.2832 / period + ph + math.sin(y * 0.35) * 0.6)
                c = mix(p.base, p.hi if v > 0 else p.lo, abs(v) * strength)
                f.put(x, y, mix(c, p.lo, t * 0.35))
    return m


def sash(c, hi, lo, width=4, slope=1.0, off=0.0, faces=('north',), glow=False):
    """A diagonal band across the face (slope in px per px; off shifts it), lit on its upper edge, dark on its lower."""
    def m(f):
        if f.name not in faces:
            return
        for y in range(f.h):
            for x in range(f.w):
                d = (y - (x * slope + off * f.h))
                if 0 <= d < width:
                    f.put(x, y, hi if d < 1 else lo if d >= width - 1 else c, glow)
    return m


def point(direction='down', frac=0.3, faces=('north', 'south', 'east', 'west')):
    """Cut the face to a blade tip: the last `frac` of its length narrows to a point (direction down/up/left/right)."""
    def m(f):
        if f.name not in faces:
            return
        if direction in ('down', 'up'):
            n = max(1, int(f.h * frac))
            for i in range(n):
                y = f.h - 1 - i if direction == 'down' else i
                keep = max(1, round(f.w * (i + 1) / n / 2) * 2 - (f.w % 2 == 0))
                cut = (f.w - min(f.w, keep)) / 2
                for x in range(f.w):
                    if x < cut - 1e-6 or x > f.w - 1 - cut + 1e-6:
                        f.clear(x, y)
        else:
            n = max(1, int(f.w * frac))
            for i in range(n):
                x = f.w - 1 - i if direction == 'right' else i
                keep = max(1, round(f.h * (i + 1) / n / 2) * 2 - (f.h % 2 == 0))
                cut = (f.h - min(f.h, keep)) / 2
                for y in range(f.h):
                    if y < cut - 1e-6 or y > f.h - 1 - cut + 1e-6:
                        f.clear(x, y)
    return m


def saw(side='r', period=3, depth=1, faces=('north', 'south')):
    """A serrated edge (feather blades): every other `period` rows bites `depth` pixels off the side."""
    def m(f):
        if f.name not in faces:
            return
        for y in range(f.h):
            if (y // period) % 2 == 0:
                for k in range(depth):
                    f.clear(f.w - 1 - k if side == 'r' else k, y)
    return m


def emblem(rows, colours, faces=('north',), glows='', x0=None, y0=None):
    """A pixel bitmap stamped (centred unless x0/y0 given) on the named faces."""
    def m(f):
        if f.name in faces:
            f.stamp(rows, colours, x0, y0, glows)
    return m


def fill(c, glow=False, faces=FACES):
    def m(f):
        if f.name in faces:
            f.fill(c, glow)
    return m


def vgrad(top, bottom, faces=FACES):
    def m(f):
        if f.name not in faces:
            return
        for y in range(f.h):
            f.hline(y, mix(top, bottom, y / max(1, f.h - 1)))
    return m


# ---------------------------------------------------------------- model
def _mm(a, b):
    return tuple(tuple(sum(a[r][k] * b[k][c] for k in range(3)) for c in range(3)) for r in range(3))


class Boss:
    """A boss model out of its pack jar: geometry, texture and emissive, for transplanting its parts onto armor."""

    def __init__(self, name, jar, geo, tex, glow=None):
        self.name = name
        jars = sorted(f for f in os.listdir(LIBS) if f.startswith(jar) and f.endswith('.jar'))
        if not jars:
            raise SystemExit(f'missing libs/{jar}*.jar (copy it from the pack)')
        z = zipfile.ZipFile(os.path.join(LIBS, jars[-1]))
        if os.path.isabs(geo):  # a model converted from Java code (java_model_geo.py), not in the jar
            g = json.load(open(geo))['minecraft:geometry'][0]
        else:
            g = json.loads(z.read(geo))['minecraft:geometry'][0]
        self.bones = g['bones']
        self.children = {}
        for b in self.bones:
            self.children.setdefault(b.get('parent'), []).append(b['name'])
        # a texture of ours (an absolute path: the Tremorzilla's charred skin) or one out of the jar
        read = lambda t: Image.open(t if os.path.isabs(t) else io.BytesIO(z.read(t))).convert('RGBA')
        self.tex = read(tex)
        self.glow = read(glow) if glow else Image.new('RGBA', self.tex.size)
        if self.glow.size != self.tex.size:
            self.glow = self.glow.resize(self.tex.size, Image.NEAREST)
        self.k = self.tex.size[0] / g['description']['texture_width']

    def _rot(self, r):
        """Bedrock rotation (degrees) as the 3x3 matrix Blockbench uses: x and y negated, applied Z.Y.X."""
        x, y, z = (math.radians(-r[0]), math.radians(-r[1]), math.radians(r[2]))
        cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
        rx = ((1, 0, 0), (0, cx, -sx), (0, sx, cx))
        ry = ((cy, 0, sy), (0, 1, 0), (-sy, 0, cy))
        rz = ((cz, -sz, 0), (sz, cz, 0), (0, 0, 1))
        return _mm(rz, _mm(ry, rx))

    def world(self, names, cubes=None, flat=False, retex=None):
        """The named bones' cubes baked into model space at rest: [(origin, size, inflate, faces)]. Only cubes whose rest
        rotations cancel out (the boss's lying-down rig) can be baked; others are skipped. `flat` drops every rest rotation
        instead, standing each cube up where it was modelled (posed parts made upright); `retex` as in Model.transplant."""
        by = {b['name']: b for b in self.bones}
        out = []
        for name in names:
            b = by[name]
            for i, c in enumerate(b.get('cubes', [])):
                if cubes and name in cubes and i not in cubes[name]:
                    continue
                o, sz = c['origin'], c['size']
                pts = [(o[0] + dx * sz[0], o[1] + dy * sz[1], o[2] + dz * sz[2]) for dx in (0, 1) for dy in (0, 1) for dz in (0, 1)]
                net = ((1, 0, 0), (0, 1, 0), (0, 0, 1))
                steps = []
                if flat:
                    pass
                elif c.get('rotation') and any(c['rotation']):
                    steps.append((self._rot(c['rotation']), c.get('pivot', [0, 0, 0])))
                bb = None if flat else b
                while bb:
                    if bb.get('rotation') and any(bb['rotation']):
                        steps.append((self._rot(bb['rotation']), bb.get('pivot', [0, 0, 0])))
                    bb = by.get(bb.get('parent'))
                for m_, pv in steps:
                    pts = [tuple(sum(m_[r][k] * (p_[k] - pv[k]) for k in range(3)) + pv[r] for r in range(3)) for p_ in pts]
                    net = _mm(m_, net)
                if any(abs(net[r][k] - (1 if r == k else 0)) > 0.02 for r in range(3) for k in range(3)):
                    print(f'  skip {self.name}:{name}#{i} (rotated at rest)')
                    continue
                lo = [min(p_[k] for p_ in pts) for k in range(3)]
                hi = [max(p_[k] for p_ in pts) for k in range(3)]
                fdict = self.faces(c)
                if retex and (name, i) in retex:
                    fdict = retex[(name, i)](fdict)
                out.append((lo, [hi[k] - lo[k] for k in range(3)], c.get('inflate', 0), fdict))
        return out

    def _crop(self, u, v, w, h):
        """The pixels a face samples. A region that starts or ends part-way through a texel (the boss's fine details) is
        taken at 5x so the partly-covered texels keep their exact share of the face."""
        k = self.k
        x0, x1 = sorted((u * k, (u + w) * k))
        y0, y1 = sorted((v * k, (v + h) * k))
        frac = any(abs(t - round(t)) > 1e-3 for t in (x0, x1, y0, y1))
        sup = 5 if frac and (x1 - x0) >= 1 and (y1 - y0) >= 1 else 1
        out = []
        for src in (self.tex, self.glow):
            if sup > 1:
                src = src.resize((src.size[0] * sup, src.size[1] * sup), Image.NEAREST)
            bx0, by0 = int(round(x0 * sup)), int(round(y0 * sup))
            c = src.crop((bx0, by0, max(bx0 + 1, int(round(x1 * sup))), max(by0 + 1, int(round(y1 * sup)))))
            if w < 0:
                c = c.transpose(Image.FLIP_LEFT_RIGHT)
            if h < 0:
                c = c.transpose(Image.FLIP_TOP_BOTTOM)
            out.append(c)
        return out

    def faces(self, c):
        """{face: (pixels, emissive)} as Bedrock maps them onto the cube."""
        uv = c['uv']
        out = {}
        if isinstance(uv, dict):
            for f, d in uv.items():
                if f not in FACES or 'uv' not in d:
                    continue
                w, h = d.get('uv_size', [0, 0])
                if abs(w) < 1e-6 or abs(h) < 1e-6:
                    continue
                img, glow = self._crop(d['uv'][0], d['uv'][1], w, h)
                rot = d.get('uv_rotation', 0)
                if rot:
                    img, glow = img.rotate(-rot, expand=True), glow.rotate(-rot, expand=True)
                out[f] = (img, glow)
            return out
        u, v = uv
        w, h, d = [math.floor(abs(x)) if abs(x) >= 1 else abs(x) for x in c['size']]
        rects = {'east': (u, v + d, d, h), 'north': (u + d, v + d, w, h), 'west': (u + d + w, v + d, d, h),
                 'south': (u + d + w + d, v + d, w, h), 'up': (u + d + w, v + d, -w, -d), 'down': (u + d + 2 * w, v, -w, d)}
        if c.get('mirror'):
            rects = {f: (r[0] + r[2], r[1], -r[2], r[3]) for f, r in rects.items()}
            rects['east'], rects['west'] = rects['west'], rects['east']
        for f, (fu, fv, fw, fh) in rects.items():
            if abs(fw) < 1e-6 or abs(fh) < 1e-6:
                continue
            out[f] = tuple(self._crop(fu, fv, fw, fh))
        return out


class Model:
    def __init__(self, den=2, seed=7):
        self.den = den
        self.cubes = {b: [] for b in BONES}
        self.faces = []  # (cube face dict, Face)
        self.rng = random.Random(seed)
        self.extra = []  # transplanted boss bones (children of the armor bones)
        self.subs = {}  # extra bones of our own, by name: (armor bone it hangs from, pivot), e.g. a cape the renderer swings

    def sub(self, name, parent, pivot, rot=None):
        """A bone of our own under an armor bone; box/graft into it by name."""
        self.cubes[name] = []
        self.subs[name] = (parent, pivot, rot)

    def box(self, bone, x, y, z, w, h, d, mat, inflate=0.0, rot=None, pivot=None, den=None, hide=()):
        den = den or self.den
        faces = {}
        dims = {'north': (w, h), 'south': (w, h), 'east': (d, h), 'west': (d, h), 'up': (w, d), 'down': (w, d)}
        for name in FACES:
            if name in hide:
                continue
            fw, fh = dims[name]
            if fw <= 0 or fh <= 0:
                continue
            px, py = max(1, round(fw * den)), max(1, round(fh * den))
            face = Face(name, px, py, random.Random(self.rng.random()))
            mat(face)
            entry = {'uv': [0, 0], 'uv_size': [px, py]}
            if name in ('up', 'down'):  # Bedrock draws up/down faces flipped relative to the side faces
                entry['uv_size'] = [px, py]
            faces[name] = entry
            self.faces.append((entry, face))
        cube = {'origin': [round(v, 4) for v in (x, y, z)], 'size': [round(v, 4) for v in (w, h, d)], 'uv': faces}
        if inflate:
            cube['inflate'] = inflate
        if rot:
            cube['rotation'] = [round(v, 3) for v in rot]
            cube['pivot'] = [round(v, 4) for v in (pivot or (x + w / 2, y, z + d / 2))]
        self.cubes[bone].append(cube)

    def mirror(self, bone, bone2, x, y, z, w, h, d, mat, inflate=0.0, rot=None, pivot=None, den=None, hide=()):
        """The same cube on the opposite side (x mirrored about the body's centre line), in another bone."""
        nx = -(x + w)
        r = None if rot is None else (rot[0], -rot[1], -rot[2])
        p = None if pivot is None else (-pivot[0], pivot[1], pivot[2])
        if rot is not None and pivot is None:
            p = (nx + w / 2, y, z + d / 2)
        hide = tuple({'east': 'west', 'west': 'east'}.get(h_, h_) for h_ in hide)
        self.box(bone2, nx, y, z, w, h, d, mat, inflate, r, p, den, hide)

    def pair(self, bone_r, bone_l, x, y, z, w, h, d, mat, inflate=0.0, rot=None, pivot=None, den=None, hide=()):
        """A cube and its mirror: given on the right side (negative x)."""
        self.box(bone_r, x, y, z, w, h, d, mat, inflate, rot, pivot, den, hide)
        self.mirror(bone_r, bone_l, x, y, z, w, h, d, mat, inflate, rot, pivot, den, hide)

    def chain(self, bone, pts, t, mat, den=None):
        """Small cubes stepping along a polyline (y, z fixed per point): stair-stepped horns and blades."""
        for (x0, y0, z0), (x1, y1, z1) in zip(pts, pts[1:]):
            n = max(1, int(math.ceil(max(abs(x1 - x0), abs(y1 - y0), abs(z1 - z0)) / (t * 0.9))))
            for i in range(n):
                k = i / n
                cx, cy, cz = x0 + (x1 - x0) * k, y0 + (y1 - y0) * k, z0 + (z1 - z0) * k
                self.box(bone, cx - t / 2, cy - t / 2, cz - t / 2, t, t, t, mat, den=den)
        x, y, z = pts[-1]
        self.box(bone, x - t / 2, y - t / 2, z - t / 2, t, t, t, mat, den=den)

    def transplant(self, boss, roots, target, src, dst, scale, mirror=False, skip=(), cubes=None, rot=None, tag='', flat=None, crot=None, retex=None):
        """Graft boss bones (each root with its whole subtree) onto an armor bone, keeping the boss's rest rotations.

        Positions are scaled by `scale` about the boss point `src`, which lands on the player point `dst`. `mirror` flips the
        piece across x (a right pauldron made from the boss's left one). `skip` names bones to leave out (with their subtrees);
        `cubes` maps a bone name to the indices of the cubes to keep. `rot` tilts the whole graft about `dst`. `flat` maps a bone
        name to the cube indices (None: all) whose rest rotation is dropped, standing a posed part up straight. `crot` maps
        (bone, index) to a replacement cube rotation; `retex` maps (bone, index) to a function that edits the face dict
        {face: (pixels, emissive)} before it is copied. Every face is a
        copy of the boss's own texture (and emissive) pixels, so the piece keeps the boss's art exactly."""
        sx = -1 if mirror else 1
        k = scale if isinstance(scale, (tuple, list)) else (scale, scale, scale)

        def pt(p):
            return [round(dst[0] + sx * (p[0] - src[0]) * k[0], 4), round(dst[1] + (p[1] - src[1]) * k[1], 4),
                    round(dst[2] + (p[2] - src[2]) * k[2], 4)]

        def rt(r):
            return [round(r[0], 4), round(-r[1] if mirror else r[1], 4), round(-r[2] if mirror else r[2], 4)]

        self.ntag = getattr(self, 'ntag', 0) + 1
        prefix = f'{boss.name}{tag or self.ntag}_{target}_'
        top = 'armor' + target
        if rot:
            top = prefix + 'graft'
            self.extra.append({'name': top, 'parent': 'armor' + target, 'pivot': list(dst), 'rotation': list(rot)})
        want = set()

        def collect(n):
            if n in skip:
                return
            want.add(n)
            for c in boss.children.get(n, ()):
                collect(c)

        for r in roots:
            if cubes:  # a cube pick takes just the named bones, not their children
                want.add(r)
            else:
                collect(r)
        for b in boss.bones:
            if b['name'] not in want:
                continue
            parent = b.get('parent')
            nb = {'name': prefix + b['name'], 'parent': prefix + parent if parent in want else top, 'pivot': pt(b.get('pivot', [0, 0, 0]))}
            if b.get('rotation') and any(b['rotation']):
                nb['rotation'] = rt(b['rotation'])
            out = []
            for i, c in enumerate(b.get('cubes', [])):
                if cubes and b['name'] in cubes and i not in cubes[b['name']]:
                    continue
                size = [v * k[i] for i, v in enumerate(c['size'])]
                origin = pt(c['origin'])
                if mirror:
                    origin[0] = round(origin[0] - size[0], 4)
                cube = {'origin': origin, 'size': [round(v, 4) for v in size], 'uv': {}}
                if c.get('inflate'):
                    cube['inflate'] = round(c['inflate'] * min(k), 4)
                straight = flat is not None and b['name'] in flat and (flat[b['name']] is None or i in flat[b['name']])
                r = (crot or {}).get((b['name'], i), c.get('rotation'))
                if r and any(r) and not straight:
                    cube['rotation'] = rt(r)
                    cube['pivot'] = pt(c.get('pivot', [0, 0, 0]))
                fdict = boss.faces(c)
                if retex and (b['name'], i) in retex:
                    fdict = retex[(b['name'], i)](fdict)
                for fname, (img, glow) in fdict.items():
                    if mirror:
                        fname = {'east': 'west', 'west': 'east'}.get(fname, fname)
                        img = img.transpose(Image.FLIP_LEFT_RIGHT)
                        glow = glow.transpose(Image.FLIP_LEFT_RIGHT)
                    face = Face(fname, img.size[0], img.size[1], self.rng)
                    face.img, face.glow = img, glow
                    entry = {'uv': [0, 0], 'uv_size': [img.size[0], img.size[1]]}
                    cube['uv'][fname] = entry
                    self.faces.append((entry, face))
                if cube['uv']:
                    out.append(cube)
            if out:
                nb['cubes'] = out
            self.extra.append(nb)

    def graft(self, boss, names, target, dst, cubes=None, mirror=False, cut=None, grow=0.0, src=None, flat=False, retex=None):
        """Boss cubes (baked to model space) fitted into a box on the player: the selection's bounds (or `src`) are stretched
        onto dst = (x0, y0, z0, x1, y1, z1). `cut` = (lo, hi) keeps only that height band of the selection, as fractions from
        the bottom, cropping the side faces to match (the boss's long legs split into greave and boot). `mirror` flips across x
        for the other side. `grow` adds inflate. `flat`/`retex` as in Boss.world. Faces keep the boss's own pixels."""
        parts = boss.world(names, cubes, flat, retex)
        if not parts:
            return
        lo = [min(p[0][k] for p in parts) for k in range(3)]
        hi = [max(p[0][k] + p[1][k] for p in parts) for k in range(3)]
        if src:
            lo, hi = list(src[:3]), list(src[3:])
        if cut:
            h = hi[1] - lo[1]
            lo[1], hi[1] = lo[1] + h * cut[0], lo[1] + h * cut[1]
        k = [(dst[3 + i] - dst[i]) / max(1e-6, hi[i] - lo[i]) for i in range(3)]
        for o, sz, infl, faces in parts:
            y0, y1 = o[1], o[1] + sz[1]
            if cut:
                c0, c1 = max(y0, lo[1]), min(y1, hi[1])
                if c1 - c0 < 1e-4:
                    continue
            else:
                c0, c1 = y0, y1
            new = {}
            for fname, (img, glow) in faces.items():
                if fname in ('north', 'south', 'east', 'west') and (c0 > y0 or c1 < y1) and sz[1] > 0:
                    t0 = int(round((y1 - c1) / sz[1] * img.size[1]))
                    t1 = max(t0 + 1, int(round((y1 - c0) / sz[1] * img.size[1])))
                    img, glow = img.crop((0, t0, img.size[0], t1)), glow.crop((0, t0, glow.size[0], t1))
                elif fname == 'up' and c1 < y1 - 1e-4 or fname == 'down' and c0 > y0 + 1e-4:
                    continue
                if mirror:
                    fname = {'east': 'west', 'west': 'east'}.get(fname, fname)
                    img, glow = img.transpose(Image.FLIP_LEFT_RIGHT), glow.transpose(Image.FLIP_LEFT_RIGHT)
                new[fname] = (img, glow)
            ox = [dst[0] + (o[0] - lo[0]) * k[0], dst[1] + (c0 - lo[1]) * k[1], dst[2] + (o[2] - lo[2]) * k[2]]
            size = [sz[0] * k[0], (c1 - c0) * k[1], sz[2] * k[2]]
            if mirror:
                ox[0] = -(ox[0] + size[0])
            cube = {'origin': [round(v, 4) for v in ox], 'size': [round(v, 4) for v in size], 'uv': {}}
            inflate = infl * min(k) + grow
            if inflate:
                cube['inflate'] = round(inflate, 4)
            for fname, (img, glow) in new.items():
                face = Face(fname, img.size[0], img.size[1], self.rng)
                face.img, face.glow = img, glow
                entry = {'uv': [0, 0], 'uv_size': [img.size[0], img.size[1]]}
                cube['uv'][fname] = entry
                self.faces.append((entry, face))
            if cube['uv']:
                self.cubes[target].append(cube)

    def pack(self):
        """Shelf-pack the unique faces, tallest first; identical faces share a patch."""
        uniq = {}
        for entry, face in self.faces:
            key = (face.w, face.h, face.img.tobytes(), face.glow.tobytes())
            uniq.setdefault(key, (face, []))[1].append(entry)
        items = sorted(uniq.values(), key=lambda it: (-it[0].h, -it[0].w))
        size = 128
        while True:
            pos, x, y, row, ok = [], 0, 0, 0, True
            for face, _ in items:
                if x + face.w > size:
                    x, y, row = 0, y + row, 0
                if face.w > size or y + face.h > size:
                    ok = False
                    break
                pos.append((x, y))
                x += face.w
                row = max(row, face.h)
            if ok:
                break
            size *= 2
        img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
        glow = Image.new('RGBA', (size, size), (0, 0, 0, 0))
        for (face, entries), (x, y) in zip(items, pos):
            img.paste(face.img, (x, y))
            glow.paste(face.glow, (x, y))
            for e in entries:
                e['uv'] = [x, y]
        return size, img, glow, len(items), len(self.faces)

    def write(self, name):
        if os.environ.get('ARMOR_STEVE'):  # preview only: a grey player inside the armor, written as <name>_dbg
            skin = plate(Pal((150, 120, 100), (180, 150, 130), (110, 90, 80), (80, 60, 50)), speck=0)
            # and the skin's second layer (hat +0.5, jacket/sleeves/pants +0.25) a shade lighter: armor has to clear it too
            outer = plate(Pal((185, 160, 135), (205, 185, 160), (150, 125, 105), (110, 90, 75)), speck=0)
            if os.environ['ARMOR_STEVE'] == 'loud':  # the second layer in magenta, so anything it pokes through stands out
                outer = plate(Pal((230, 0, 200), (255, 60, 230), (170, 0, 150), (120, 0, 100)), speck=0)
            for bone, box in (('Head', (-4, 24, -4, 8, 8, 8)), ('Body', (-4, 12, -2, 8, 12, 4)), ('RightArm', (-8, 12, -2, 4, 12, 4)),
                              ('LeftArm', (4, 12, -2, 4, 12, 4)), ('RightLeg', (-4, 0, -2, 4, 12, 4)), ('LeftLeg', (0, 0, -2, 4, 12, 4))):
                self.box(bone, *box, skin, den=1)
                self.box(bone, *box, outer, inflate=0.5 if bone == 'Head' else 0.25, den=1)
            name += '_dbg'
        size, img, glow, nuniq, nfaces = self.pack()
        bones = []
        for b, pivot in BONES.items():
            parent = 'biped' + ('Head' if b == 'Head' else 'Body' if b == 'Body' else b.replace('Boot', 'Leg'))
            if not any(bb['name'] == parent for bb in bones):
                bones.append({'name': parent, 'pivot': list(BONES[parent[5:]] if parent[5:] in BONES else pivot)})
            bones.append({'name': 'armor' + b, 'parent': parent, 'pivot': list(pivot), 'cubes': self.cubes[b]})
        for sname, (parent, pivot, rot) in self.subs.items():
            bones.append({'name': sname, 'parent': 'armor' + parent, 'pivot': list(pivot), 'cubes': self.cubes[sname]})
            if rot:
                bones[-1]['rotation'] = list(rot)
        bones += self.extra
        geo = {'format_version': '1.12.0', 'minecraft:geometry': [{
            'description': {'identifier': 'geometry.groidcinematics.' + name, 'texture_width': size, 'texture_height': size,
                            'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.5, 0]},
            'bones': bones}]}
        for sub in ('geo/armor', 'animations/armor', 'textures/models/armor'):
            os.makedirs(os.path.join(RES, sub), exist_ok=True)
        json.dump(geo, open(os.path.join(RES, 'geo/armor', name + '.geo.json'), 'w'), indent=1)
        json.dump({'format_version': '1.8.0', 'animations': {'idle': {'loop': True, 'animation_length': 1.0, 'bones': {}}}},
                  open(os.path.join(RES, 'animations/armor', name + '.animation.json'), 'w'), indent=1)
        img.save(os.path.join(RES, 'textures/models/armor', name + '.png'))
        print(f'{name}: {sum(len(c) for c in self.cubes.values())} cubes, {nuniq}/{nfaces} unique faces, {size}px atlas')
        glow_path = os.path.join(RES, 'textures/models/armor', name + '_glow.png')
        if glow.getbbox():
            glow.save(glow_path)
            return True
        if os.path.exists(glow_path):
            os.remove(glow_path)
        return False


# ---------------------------------------------------------------- icons
def icon(name, piece, rows, colours, outline_c):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    top = (16 - len(rows)) // 2
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                img.putpixel((x, top + y), rgba(colours[ch]))
    px = img.load()
    out = img.copy()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3]
                                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), rgba(outline_c))
    out.save(os.path.join(RES, 'textures/item', f'{name}_{piece}.png'))
    os.makedirs(os.path.join(RES, 'models/item'), exist_ok=True)
    json.dump({'parent': 'item/generated', 'textures': {'layer0': f'groidcinematics:item/{name}_{piece}'}},
              open(os.path.join(RES, 'models/item', f'{name}_{piece}.json'), 'w'), indent=2)


# ================================================================ Roaring Knight
def roaring():
    """The Roaring Knight's own parts on the player: its tilted cube head with the visor and the forked horns, the blade wings
    off its shoulders, the diamond torso under crossed blades, its outlined limbs and gauntlets. All of it the boss's geometry and
    texture, so the thin white outlines are its own (and glow, as on the boss)."""
    rk = Boss('rk', 'roaring', 'assets/roaring/geo/roaring_knight.geo.json', 'assets/roaring/textures/entities/roaring_knight.png',
              'assets/roaring/textures/entities/roaring_knight_glow.png')
    m = Model(den=4)
    blk, wht = (12, 12, 15), (250, 250, 255)
    shell = outline(blk, wht)
    hood = outline(blk, blk, glow=False)

    # ---- head: the boss's cube head stood up straight, its visor slit (drawn round the corner the boss tilts forward) joined
    # across the front, and its forked horns as a mirrored pair
    def visor(faces):
        n, e = faces['north'], faces['east']
        # the slit runs from the north face round the corner onto the east one: trim the blank column each half has at the
        # shared edge and join them, thick ends together in the middle and the thin tips pointing out to the sides
        w0, h0 = n[0].size
        er, nl = e[0].crop((1, 0, e[0].size[0], h0)), n[0].crop((0, 0, w0 - 1, h0))
        front = Image.new('RGBA', (er.size[0] + nl.size[0], h0))
        glow = Image.new('RGBA', front.size)
        front.paste(er, (0, 0)); front.paste(nl, (er.size[0], 0))
        glow.paste(e[1].crop((1, 0, e[1].size[0], h0)), (0, 0)); glow.paste(n[1].crop((0, 0, w0 - 1, h0)), (er.size[0], 0))
        black = n[0].crop((0, 0, 2, 2)).resize((4, 4), Image.NEAREST)
        dark = Image.new('RGBA', (4, 4))
        return {'north': (front, glow), **{f: (black, dark) for f in ('south', 'east', 'west', 'up', 'down')}}

    head = (0.5, 25.71, -1.17), (0, 23.4, 0), 2.3   # outline edges: the boss's, less the lone front-right upright (cube 9)
    m.transplant(rk, ['head'], 'Head', *head, skip=('second_face',), cubes={'head': [2, 3, 4, 5, 6, 7, 8, 10, 11, 12], 'first_face': [0]},
                 flat={'head': None, 'first_face': None}, retex={('first_face', 0): visor})
    m.transplant(rk, ['first_face'], 'Head', *head, flat={'first_face': None}, retex={('first_face', 0): visor})
    for mir in (False, True):
        m.transplant(rk, ['head'], 'Head', (0.5, 29.71, -1.17), (0, 32.4, 0), 1.35, cubes={'head': [1]}, crot={('head', 1): (73.83, 0, -6.12)},
                     mirror=mir)

    # ---- chest: plate, the diamond torso and the crossed blades over its eye
    m.box('Body', -4.2, 11.7, -2.4, 8.4, 12.4, 4.8, shell)
    m.transplant(rk, ['body'], 'Body', (0, 21.5, 0), (0, 18.6, 0), (1.45, 1.45, 1.0), cubes={'body': list(range(6, 19))})
    m.transplant(rk, ['chest'], 'Body', (0, 21.5, -3.0), (0, 18.8, -2.6), 1.25, cubes={'chest': list(range(8))})   # crossed blades
    m.transplant(rk, ['chest'], 'Body', (0, 21.81, -3.0), (0, 19.19, -2.75), 1.75, cubes={'chest': [8]})   # its eye, out to the blade tips

    # ---- arms: outlined sleeves kept clear of the torso, the blade wings at the shoulder, flared gauntlets
    for bone, sx in (('RightArm', -1), ('LeftArm', 1)):
        m.transplant(rk, ['left_arm'], bone, (5, 25, 0), (6.35 * sx, 24.1, 0), (2.1, 2.0, 2.2), skip=('left_arm2',), mirror=sx < 0)
        # the boss's left shoulder blade-wing (its two feather planes and the guard between), mirrored for the right
        m.transplant(rk, ['body'], bone, (3.18, 23.72, 0), (7.4 * sx, 24.4, 0), 1.6, cubes={'body': [0, 1, 2]}, mirror=sx < 0)
        m.transplant(rk, ['left_arm2'], bone, (5, 14, 0), (6.35 * sx, 17.0, 0), (2.15, 1.65, 1.9),
                     cubes={'left_arm2': [1, 2, 3] + list(range(4, 16))}, mirror=sx < 0)

    # ---- legs: outlined thighs with the boss's crystal leg-spike down the shin; outlined boots with its blade-wings as calf fins
    for bone, boot, sx in (('RightLeg', 'RightBoot', -1), ('LeftLeg', 'LeftBoot', 1)):
        m.transplant(rk, ['left_leg'], bone, (1.5, 14, 0), (2.1 * sx, 12.1, 0), (2.1, 1.15, 2.25), skip=('left_leg2',), mirror=sx < 0)
        m.box(boot, -4.3 if sx < 0 else 0.1, 0.0, -2.4, 4.2, 5.4, 4.8, shell)
        m.transplant(rk, ['left_leg2'], bone, (1.5, 8, 0), (2.1 * sx, 11.6, -2.6), (2.5, 1.24, 1.7), mirror=sx < 0)   # hip to foot
        m.transplant(rk, ['body'], boot, (3.18, 23.72, 0), (3.6 * sx, 4.2, 1.4), 0.75, cubes={'body': [0, 1, 2]}, mirror=sx < 0,
                     rot=(0, -35 * sx, 0))
    glow = m.write('roaring')
    rk_c = {'X': blk, 'W': wht}
    icon('roaring', 'helmet', ['..W........W....', '.W.W......W.W...', '..WW......WW....', '...W..WW..W.....', '....WWXXWW......',
                               '...WXXXXXXW.....', '..WXWWXXWWXW....', '...WXXWWXXW.....', '....WXXXXW......', '......WW........'], rk_c, (60, 60, 70))
    icon('roaring', 'chestplate', ['WWW.WWWWW.WWW', 'WXXWXXWXXWXXW', 'WXXXWXWXWXXXW', '.WXXXWXWXXXW.', '.WXXWXWXWXXW.', '.WXWXXWXXWXW.',
                                   '.WWXXXXXXXWW.', '.WXXXXXXXXXW.', '.WWWWWWWWWWW.'], rk_c, (60, 60, 70))
    icon('roaring', 'leggings', ['WWWWWWWWWWWW', 'WXXXXXXXXXXW', 'WXXXWWWWXXXW', 'WXXW....WXXW', 'WXXW....WXXW', 'WXXW....WXXW',
                                 'WXXW....WXXW', 'WXXW....WXXW', 'WWWW....WWWW'], rk_c, (60, 60, 70))
    icon('roaring', 'boots', ['WWWW....WWWW', 'WXXW....WXXW', 'WXXW....WXXW', 'WXXW....WXXW', '.WXW....WXW.', '..W......W..'], rk_c, (60, 60, 70))
    return glow


def grad(top, bottom, line=None, faces=FACES):
    """Vertical gradient (bone spikes, horns): lit tip fading down, optional dark outline on the sides."""
    def m(f):
        if f.name not in faces:
            return
        for y in range(f.h):
            c = mix(top, bottom, y / max(1, f.h - 1)) if f.side else (top if f.name == 'up' else bottom)
            f.hline(y, c)
        if line and f.side and f.w > 2:
            f.vline(f.w - 1, line)
    return m


def ring(c_hi, c_lo, faces=('north', 'south', 'east', 'west', 'up'), inset=1):
    """A carved ring sigil centred on the face: lit upper-left arc, shadowed lower-right, a stud in the middle."""
    def m(f):
        if f.name not in faces:
            return
        r = (min(f.w, f.h) - 2 * inset) / 2 - 0.5
        if r < 2:
            return
        cx, cy = (f.w - 1) / 2, (f.h - 1) / 2
        for y in range(f.h):
            for x in range(f.w):
                d = math.hypot(x - cx, y - cy)
                if abs(d - r) < 0.55:
                    f.put(x, y, c_hi if (x - cx) + (y - cy) < 0 else c_lo)
                elif abs(d - (r - 1)) < 0.55:
                    f.put(x, y, c_lo if (x - cx) + (y - cy) < 0 else c_hi)
                elif d < 1.0:
                    f.put(x, y, c_hi)
    return m


# ================================================================ Underworld Knight (Helvar)
def fit(boss, names, k, anchor, at, cubes=None):
    """A dst box for Model.graft: the selection's bounds scaled by k = (kx, ky, kz) so that boss point `anchor` lands on `at`."""
    parts = boss.world(names, cubes)
    lo = [min(p[0][i] for p in parts) for i in range(3)]
    hi = [max(p[0][i] + p[1][i] for p in parts) for i in range(3)]
    return tuple(at[i] + (lo[i] - anchor[i]) * k[i] for i in range(3)) + tuple(at[i] + (hi[i] - anchor[i]) * k[i] for i in range(3))


def helvar():
    """Helvar, the Underworld Knight, built from his own model: the tall helm with its bone crown and four cyan eyes, the
    breastplate under his teal drape, the great horned pauldron on his left shoulder and the plain one on his right, fringed sleeves, his plated legs split into
    greaves and sabatons, the front cloth and his cape. Every face is his texture (eyes glow from his emissive map)."""
    uk = Boss('uk', 'block_factorys_bosses', 'assets/block_factorys_bosses/geo/entity/knight_boss.geo.json',
              'assets/block_factorys_bosses/textures/entity/knight_boss.png',
              'assets/block_factorys_bosses/textures/entity/knight_boss_emissive.png')
    m = Model()
    helm = ['helmet', 'phase0_eyes', 'head', 'head_under', 'jaw']
    # ---- helm: centred on the head, the crown rising above it
    # as wide as clears the hat layer, but squat: the crown kept low over the head
    k = 0.66
    m.graft(uk, helm, 'Head', fit(uk, helm, (k, k * 0.79, k), (0, 98, -0.3), (0, 23.4, 0)), cubes={'head': [0, 1, 2, 3]})
    # ---- chest: breastplate + drape + abdomen fitted over the torso, cape behind, cloth in front
    under = plate(Pal((22, 26, 28), (40, 46, 50), (12, 14, 15), (6, 7, 8)), speck=0.02)
    m.box('Body', -4.35, 11.4, -2.4, 8.7, 12.6, 4.8, under)   # clears the jacket layer
    m.graft(uk, ['chest'], 'Body', (-4.5, 15.6, -2.7, 4.5, 24.4, 2.7), src=(-18, 67, -9, 18, 97, 9))
    m.graft(uk, ['body'], 'Body', (-3.9, 11.3, -2.45, 3.9, 16.4, 2.45), cubes={'body': [0]})   # his ribbed waist, full width
    m.sub('cape', 'Body', (0, 24, 3.0))   # hung from the shoulders; GroidArmorRenderer swings it like the vanilla cape
    m.graft(uk, ['cape'], 'cape', (-4.3, 8.4, 2.9, 4.3, 23.6, 3.2))
    m.graft(uk, ['cape_002'], 'Body', (-2.2, 3.8, -3.2, 2.2, 11.4, -3.2))
    # ---- arms: his horned pauldron on the left shoulder only (his right shoulder is plain, as on him); arm, fringed band, gauntlet cuff
    for bone, x0 in (('RightArm', -8.35), ('LeftArm', 3.65)):
        m.box(bone, x0, 12.0, -2.35, 4.7, 9.0, 4.7, under)   # under-sleeve (clears the sleeve layer): no skin between his arm plates
    m.graft(uk, ['arm_L'], 'LeftArm', (4.0, 19.6, -3.5, 9.6, 25.4, 3.5), cubes={'arm_L': [0, 1, 2]}, src=(23, 79, -10, 39, 101, 10))
    m.graft(uk, ['arm_L'], 'LeftArm', (4.3, 11.8, -2.3, 8.5, 21.2, 2.3), cubes={'arm_L': [3, 4, 5]}, src=(20, 56, -6, 32, 82, 6))
    m.graft(uk, ['left_hand'], 'LeftArm', (4.05, 11.2, -2.55, 8.75, 14.4, 2.55), cubes={'left_hand': [0]})   # gauntlet cuff
    m.graft(uk, ['arm_R'], 'RightArm', (-8.9, 20.0, -2.9, -3.7, 25.0, 2.9), cubes={'arm_R': [2]})   # his plain right shoulder
    m.graft(uk, ['arm_R'], 'RightArm', (-8.5, 11.8, -2.3, -4.3, 21.2, 2.3), cubes={'arm_R': [0, 1]}, src=(-32, 56, -6, -20, 82, 6))
    m.graft(uk, ['right_hand'], 'RightArm', (-8.75, 11.2, -2.55, -4.05, 14.4, 2.55), cubes={'right_hand': [0]})
    # ---- legs: his carved knee plates over the thighs, his pale-cuffed sabatons as boots (overlapping, so no gap)
    for leg, bone, boot, sx in (('leg_R', 'RightLeg', 'RightBoot', -1), ('leg_L', 'LeftLeg', 'LeftBoot', 1)):
        x0, x1 = (-4.4, 0.0) if sx < 0 else (0.0, 4.4)
        m.box(bone, x0, 3.6, -2.35, x1 - x0, 8.6, 4.7, under)   # backing, so no skin shows through his leg plates
        m.graft(uk, [leg], bone, (x0, 4.6, -2.4, x1, 12.0, 2.4), cut=(0.36, 0.8))
        m.graft(uk, [leg], boot, (x0 - 0.15, 0.0, -2.55, x1 + 0.15, 5.4, 2.55), cut=(0.0, 0.2))
    glow = m.write('helvar')
    slate, teal, bone_c, cyan = (32, 37, 40), (40, 100, 96), (200, 216, 210), (73, 224, 212)
    hv = {'X': slate, 'H': (70, 80, 84), 'T': teal, 'B': bone_c, 'C': cyan}
    icon('helvar', 'helmet', ['...B.B.B.B......', '..XBXBXBXBX.....', '..XXXXXXXXX.....', '..XCCXXXCCX.....', '..XXXXXXXXX.....',
                              '..XXHXXXHXX.....', '..XXXXXXXXX.....', '...XXXXXXX......'], hv, (6, 8, 9))
    icon('helvar', 'chestplate', ['BXXX....XXXB', 'XXXXXXXXXXXX', 'XXXXHXXHXXXX', 'TTTTTXXTTTTT', 'T.TTXXXXTT.T',
                                  '..XXXXXXXX..', '..XXHXXHXX..', '..TTTTTTTT..', '..XXXXXXXX..'], hv, (6, 8, 9))
    icon('helvar', 'leggings', ['XXXXXXXXXXXX', 'XHXXXTTXXXHX', 'XXXX.TT.XXXX', 'XHXX....XXHX', 'XXXX....XXXX', 'TTTT....TTTT',
                                'XXXX....XXXX', 'XXXX....XXXX'], hv, (6, 8, 9))
    icon('helvar', 'boots', ['TTTT....TTTT', 'XXXX....XXXX', 'XHXX....XXHX', 'XXXXX..XXXXX', 'BBBBB..BBBBB'], hv, (6, 8, 9))
    return glow


# ================================================================ Possessed Paladin (Orion)
LM = 'assets/legendary_monsters/textures/entity/posessed_paladin/'
SILVER = Pal((166, 177, 181), (222, 232, 236), (99, 108, 111), (54, 56, 60))
GOLD = Pal((220, 150, 20), (252, 245, 95), (178, 100, 17), (119, 39, 2))
PLUM = Pal((74, 40, 64), (104, 64, 92), (54, 28, 41), (35, 16, 18))
CYAN = (63, 227, 237)


# his three bodies and their wings, all on the one model: (texture, wing layer, emissive mask (None: his cyan picked out of the texture))
PALADIN_LOOKS = {
    'paladin': ('new_posessed_paladin.png', 'layer/possessed_paladin_wings_layer.png', None),
    'orion': ('new_posessed_paladin_p2.png', 'layer/possessed_paladin_wings_red_layer.png', 'posessed_paladin_glow_p2.png'),
    'holy': ('paladin_of_justice.png', 'layer/possessed_paladin_wings_justice.png', 'posessed_paladin_glow.png'),
}


def paladin_boss(look='paladin'):
    """The Possessed Paladin's model (converted from the mod's Java model class on first use) with his texture, and the wing layer."""
    tex, wing, mask = PALADIN_LOOKS[look]
    geo = os.path.join(ROOT, 'tools', '.cache', 'paladin', 'paladin.geo.json')
    if not os.path.exists(geo):
        import subprocess
        os.makedirs(os.path.dirname(geo), exist_ok=True)
        jar = sorted(f for f in os.listdir(LIBS) if f.startswith('legendarymonsters') and f.endswith('.jar'))[-1]
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'java_model_geo.py'), os.path.join(LIBS, jar),
                        'net.miauczel.legendary_monsters.entity.client.Model.NewPossessedPaladinModel', geo], check=True)
    pb = Boss('pb', 'legendarymonsters', geo, LM + tex, LM + mask if mask else None)
    pw = Boss('pw', 'legendarymonsters', geo, LM + wing)
    # his cyan (runes, cloth highlights) glows; the whole wing layer does
    if mask:
        pw.glow = pw.tex.copy()
        return pb, pw
    g = pb.tex.copy()
    px = g.load()
    for y in range(g.size[1]):
        for x in range(g.size[0]):
            r, gg, b, a = px[x, y]
            if not (a > 200 and b > 180 and gg > 190 and r < 120):
                px[x, y] = (0, 0, 0, 0)
    pb.glow = g
    pw.glow = pw.tex.copy()
    return pb, pw


def heal(f):
    """retex: the boss's own black holes (the collar and arm openings his plates hide) filled from the plate pixels next to them."""
    out = {}
    for name, (img, glow) in f.items():
        img = img.copy()
        px = img.load()
        for x in range(img.size[0]):
            for y in range(img.size[1]):
                if px[x, y][3] > 200 and sum(px[x, y][:3]) < 12:
                    for yy in list(range(y + 1, img.size[1])) + list(range(y - 1, -1, -1)):
                        if px[x, yy][3] > 200 and sum(px[x, yy][:3]) >= 12:
                            px[x, y] = px[x, yy]
                            break
        out[name] = (img, glow)
    return out


def wing_chain(m, pw, side, sx, root, edge):
    """One wing of his, cut into strips across its length and hung as a chain of bones (each strip a crop of the wing's own texture), so
    the idle can bend it along its length like cloth instead of hinging it in two. Bones: wg<side> (tilt), wr<side> (root, his wing angle),
    ws<side>1.. (the later strips, each a child of the one before)."""
    by = {b['name']: b for b in pw.bones}
    s, src, dst = 0.34, (0.0, 19.5, 3.0), (0.0, 21.6, 3.3)
    top = f'wg{side}'
    m.extra.append({'name': top, 'parent': 'armorBody', 'pivot': list(dst), 'rotation': [0, 0, -16 * sx]})
    pieces = []   # (z0, z1, cube, strip x-range as fractions of the cube)
    for nm, cuts in ((root, 3), (edge, 4)):
        c = by[nm]['cubes'][0]
        z0, ln = c['origin'][2], c['size'][2]
        for k in range(cuts):
            pieces.append((z0 + ln * k / cuts, z0 + ln * (k + 1) / cuts, c, z0, ln, k / cuts, (k + 1) / cuts))
    parent = top
    for i, (za, zb, c, z0, ln, f0, f1) in enumerate(pieces):
        name = f'wr{side}' if i == 0 else f'ws{side}{i}'
        piv = [dst[0], dst[1], round(dst[2] + (za - src[2]) * s, 4)]
        bone = {'name': name, 'parent': parent, 'pivot': piv}
        if i == 0:
            bone['pivot'] = list(dst)
            bone['rotation'] = [0, 64 * sx, 0]
        cube = {'origin': [dst[0], round(dst[1] + (c['origin'][1] - src[1]) * s, 4), round(dst[2] + (za - src[2]) * s, 4)],
                'size': [0, round(c['size'][1] * s, 4), round((zb - za) * s, 4)], 'uv': {}}
        for fname, (img, glow) in pw.faces(c).items():
            w = img.size[0]
            x0, x1 = (f0, f1) if fname == 'west' else (1 - f1, 1 - f0)
            box = (int(round(x0 * w)), 0, max(int(round(x1 * w)), int(round(x0 * w)) + 1), img.size[1])
            face = Face(fname, box[2] - box[0], img.size[1], m.rng)
            face.img, face.glow = img.crop(box), glow.crop(box)
            entry = {'uv': [0, 0], 'uv_size': [face.w, face.h]}
            cube['uv'][fname] = entry
            m.faces.append((entry, face))
        bone['cubes'] = [cube]
        m.extra.append(bone)
        parent = name


def paladin(look='paladin'):
    """Orion's armor: a scaled-down Possessed Paladin. Every cube is the boss's own (his turned great helm and single cyan crest, black
    inner head, silver cuirass over his torso and hip plates, shoulder cops, vambraces and elbow rings, cuisses, knee plates, greaves,
    the cyan cloak in two halves and his spectral wings), kept upright, with every face his own texture pixels: nothing is painted
    here. The cape and wings carry his own idle/flap motion (see tools/paladin_anims.py)."""
    pb, pw = paladin_boss(look)
    m = Model(den=4)

    def tp(boss, roots, target, src, dst, scale, tag, keep=(), **kw):
        """Model.transplant with the boss's posed (rest) rotations dropped, except for the bones named in keep."""
        m.transplant(boss, roots, target, src, dst, scale, tag=tag, **kw)
        prefix = f'{boss.name}{tag}_{target}_'
        for b in m.extra:
            if b['name'].startswith(prefix) and b['name'][len(prefix):] not in keep + ('graft',):
                b.pop('rotation', None)

    # ---- head: his black inner head, the great helm turned square (the visor he shows across a corner joined across the front), his one crest
    def helm_faces(f):
        n, e = f['north'][0], f['east'][0]
        w, h = n.size
        front = Image.new('RGBA', (w, h))
        v = int(os.environ.get('HELM', '0'))
        if v == 0:
            front.paste(e.crop((w // 2, 0, w, h)), (0, 0))
            front.paste(n.crop((0, 0, w // 2, h)), (w // 2, 0))
        elif v == 1:
            front.paste(n.crop((w // 2, 0, w, h)), (0, 0))
            front.paste(e.crop((0, 0, w // 2, h)), (w // 2, 0))
        else:
            front = n
        return {'north': (front, Image.new('RGBA', (w, h))), 'south': f['south'], 'east': f['west'], 'west': f['south'], 'up': f['up']}

    tp(pb, ['cube_r12'], 'Head', (-0.5, 29.5, -0.5), (0, 28.1, 0), (1.72, 1.2, 1.72), 'void', cubes={'cube_r12': [0]})
    tp(pb, ['cube_r12'], 'Head', (-0.5, 29.5, -0.5), (0, 28.1, 0), (1.26, 0.98, 1.26), 'helm', cubes={'cube_r12': [1, 2, 3]},
       retex={('cube_r12', 3): helm_faces})
    tp(pb, ['cube_r13'], 'Head', (0.77, 36.5, 0.38), (0, float(os.environ.get('PL_Y', '32.9')), float(os.environ.get('PL_Z', '9.5'))), 0.7, 'crest', keep=('cube_r13',), rot=(0, float(os.environ.get('PL_ROT', '180')), 0))
    for b in m.extra:   # seated by hand in Blockbench: the crest plane lifted and slid back one unit in its own frame
        if b['name'] == 'pbcrest_Head_cube_r13':
            b['cubes'][0]['origin'][1] += 1.0
            b['cubes'][0]['origin'][2] += 1.0
    # ---- torso: his body and cuirass (the hip plates he wears are left off: they only lie flat in his pose), cape in two halves, wings
    tp(pb, ['lowerbody'], 'Body', (0, 18, 0), (0, 17.8, 0), (1.08, 1.04, 1.15), 'torso', cubes={'lowerbody': [0]})
    tp(pb, ['upper_r1'], 'Body', (0, 22.5, 0.5), (0, 21.0, -0.1), (0.9, 1.15, 0.75), 'cuirass', retex={('upper_r1', 0): heal})
    m.sub('cape', 'Body', (0, 24, 3.0))
    tp(pb, ['cape_r1'], 'Body', (0, 23.8, 4.93), (0, 24.0, 3.15), (0.88, 1.0, 1.0), 'cape1')
    tp(pb, ['lower_r1'], 'Body', (0, 11.7, 4.93), (0, 12.2, 3.15), (0.88, 1.0, 1.0), 'cape2')   # hangs straight; the idle moves it
    for b in m.extra:
        if b['name'] == 'pbcape1_Body_cape_r1':
            b['parent'] = 'cape'
        if b['name'] == 'pbcape2_Body_lower_r1':
            b['parent'] = 'cape'
            b['name'] = 'lower'
            b['pivot'] = [0, 12.2, 3.15]
    for side, sx, root, edge in (('L', -1, 'LeftWing', 'LeftWingEdge'), ('R', 1, 'RightWing', 'RightWingEdge')):
        wing_chain(m, pw, side, sx, root, edge)
    # ---- arms (boss +x is the player's left): his plated arm as he wears it, upright: cop on the shoulder, two vambraces round an elbow ring
    for target, sx, up, cop, fore, elb in (('LeftArm', 1, 'rightArm', 'rightArm_r1', 'lowerarm2', 'leftArm_r1'),
                                           ('RightArm', -1, 'leftArm', 'leftArm_r2', 'lowerarm', 'rightArm_r2')):
        tp(pb, [fore], target, (7.0 * sx, 15.5, -1.0), (6.0 * sx, 20.1, 0), (1.15, 0.8, 1.15), 'upper' + target, cubes={fore: [0]})
        tp(pb, [fore], target, (7.0 * sx, 15.5, -1.0), (6.0 * sx, 14.7, 0), (1.15, 0.8, 1.15), 'fore' + target, cubes={fore: [0]})
        tp(pb, [elb], target, (8.1 * sx, 15.97, -1.0), (6.0 * sx, 17.6, 0), (1.25, 1.2, 1.25), 'elb' + target, cubes={elb: [0]}, keep=(elb,))
        tp(pb, [cop], target, (7.5 * sx, 23.5, -1.0), (6.4 * sx, 23.0, 0), (1.45, 1.3, 1.45), 'cop' + target, cubes={cop: [0]}, keep=(cop,))
    # ---- legs (boss +x leg = player's left): cuisse and knee plate in the leg (his shin cube is the knee's twin, left off), greave and sabaton in the boot
    for leg, boot, sx, th, kn, low in (('LeftLeg', 'LeftBoot', 1, 'upper_r2', 'mid_r1', 'lowerlegright'), ('RightLeg', 'RightBoot', -1, 'upper_r3', 'mid_r2', 'lowerleg')):
        tp(pb, [th], leg, (2.9 * sx, 11.2, -0.15), (2.1 * sx, 9.9, 0), (1.15, 1.0, 1.0), 'thigh' + leg, cubes={th: [0]})
        tp(pb, [kn], leg, (3.0 * sx, 7.3, -0.8), (2.1 * sx, 5.8, -0.2), (1.1, 1.15, 1.2), 'knee' + leg, cubes={kn: [0]})
        tp(pb, [low], boot, (2.9 * sx, 0.0, -0.5), (2.1 * sx, 0.0, 0.0), (1.12, 1.08, 1.15), 'boot' + boot, cubes={low: [0, 1]})
    # the skin's second layer (hat 0.5, jacket/sleeves/pants 0.25) must not poke through: grow the body-hugging cubes past it
    for b in m.extra:
        grow = 0.3 if b['name'].startswith('pbhelm_Head') else 0.25 if b['name'].startswith(('pbtorso_', 'pbupper', 'pbfore', 'pbthigh')) else 0
        if grow:
            for c in b.get('cubes', []):
                c['inflate'] = round(c.get('inflate', 0) + grow, 4)
    # liners: the boss's plates are cut-out textures, so where a pixel is empty the skin (and its second layer) showed through, most of all
    # under the feet, round the ends of the hands and between the thighs. Just outside the second layer, his own under-suit fills them:
    # the pixels of his leg and arm base cubes, lifted straight from his texture (nothing painted)
    def own(u, v, size, mirror):
        fs = pb.faces({'uv': [u, v], 'size': size, 'mirror': mirror})

        def mat(face):
            img = fs[face.name][0].resize((face.w, face.h), Image.NEAREST)
            px = [q for q in img.getdata() if q[3] > 200]
            fill = tuple(sum(q[i] for q in px) // len(px) for i in range(3)) + (255,) if px else (40, 40, 44, 255)
            for y in range(face.h):
                for x in range(face.w):
                    q = img.getpixel((x, y))
                    face.img.putpixel((x, y), q if q[3] > 200 else fill)
        return mat

    leg_l, leg_r, arm_l, arm_r = own(58, 55, [4, 5, 4], True), own(58, 55, [4, 5, 4], False), own(56, 35, [4, 7, 4], True), own(56, 35, [4, 7, 4], False)
    for bone, x0, y0, h, mat in (('LeftBoot', 0.0, 0.0, 5.4, leg_l), ('RightBoot', -4.0, 0.0, 5.4, leg_r), ('LeftLeg', 0.0, 2.9, 9.5, leg_l),
                                 ('RightLeg', -4.0, 2.9, 9.5, leg_r), ('LeftArm', 4.0, 11.9, 5.6, arm_l), ('RightArm', -8.0, 11.9, 5.6, arm_r)):
        m.box(bone, x0, y0, -2.0, 4.0, h, 4.0, mat, inflate=0.27, den=4)
    glow = m.write(look)

    # his motion: each wing beats about its shoulder and the strips down its length follow in a travelling wave, so it flows
    import math

    def trk(pts):
        return {'rotation': {str(round(t, 4)): {'vector': [round(x, 3) for x in v], 'easing': 'easeInOutSine'} for t, v in pts}}

    bones = {}
    period, n = 2.4, 16
    for side, sx in (('L', -1), ('R', 1)):
        ph = lambda k, lag=0.0: 2 * math.pi * k / n - lag
        bones[f'wg{side}'] = trk([(period * k / n, (0, 0, sx * -(17 * math.sin(ph(k)) + 3))) for k in range(n + 1)])
        bones[f'wr{side}'] = trk([(period * k / n, (0, sx * 2 * math.sin(ph(k, 0.15)), 0)) for k in range(n + 1)])
        for i in range(1, 7):
            bones[f'ws{side}{i}'] = trk([(period * k / n, (0, sx * (1.2 + 0.5 * i) * math.sin(ph(k, 0.15 + 0.2 * i)), 0)) for k in range(n + 1)])
    json.dump({'format_version': '1.8.0', 'animations': {'idle': {'loop': True, 'animation_length': period, 'bones': bones}}},
              open(os.path.join(RES, f'animations/armor/{look}.animation.json'), 'w'), indent=1)
    pal = {'S': SILVER.base, 'H': SILVER.hi, 'D': SILVER.lo, 'K': (30, 28, 34), 'P': (60, 60, 66), 'C': CYAN, 'T': (52, 153, 158)}
    icon(look, 'helmet', ['.......TT.......', '......TCT.......', '..SSSSSSSS......', '..SHHHHHHS......', '..SHSSSSHD......', '..SKKKCKKD......',
                               '..SKKKCKKD......', '..SSKKCKSD......', '..SDSSSSDD......', '...DDDDDD.......'], pal, (28, 30, 36))
    icon(look, 'chestplate', ['SSS.TTTT.SSS', 'SHHSSSSSSHHS', 'SHSSSKKSSSHS', '.SSSSKCKSSS.', '.SSDSSSSDSS.', '.DSSPKKPSSD.',
                                   '..SSPPPPSS..', '..SSSTTSSS..', '..SSDDDDSS..'], pal, (28, 30, 36))
    icon(look, 'leggings', ['SSSSSSSSSSSS', 'SHHSSPPSSHHS', 'SHSSSPPSSSHS', 'SSDS....SDSS', 'SSHS....SHSS', 'DDDD....DDDD',
                                 'SSSS....SSSS', 'SDDS....SDDS'], pal, (28, 30, 36))
    icon(look, 'boots', ['PPPP....PPPP', 'SHHS....SHHS', 'SHSS....SSHS', 'SSDSS..SSDSS', 'DDDDD..DDDDD'], pal, (28, 30, 36))
    return glow


# ================================================================ Serpent Golem (Fairkeepers Ouros + Boros)
FK = 'assets/dungeonnowloading/textures/entity/'


def fairkeeper(name, model, kind, part):
    """One of the Fairkeepers' model parts (converted from the mod's Java model, tools/.cache/fk) with its own texture and emissive."""
    geo = os.path.join(ROOT, 'tools', '.cache', 'fk', f'{model}.geo.json')
    if not os.path.exists(geo):
        import subprocess
        os.makedirs(os.path.dirname(geo), exist_ok=True)
        jar = sorted(f for f in os.listdir(LIBS) if f.startswith('dungeonnowloading') and f.endswith('.jar'))[-1]
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'java_model_geo.py'), os.path.join(LIBS, jar),
                        f'dev.hexnowloading.dungeonnowloading.entity.client.model.{model}', geo], check=True)
    t = f'{FK}fairkeeper_{kind}/fairkeeper_{kind}_{part}'
    return Boss(name, 'dungeonnowloading', geo, t + '.png', t + '_emissive.png')


def serpent_helm(who):
    """A Fairkeeper's head worn as a helm (Ouros's or Boros's own, each dropped by its serpent): the upper jaw over the brow and
    the lower jaw under the chin, the face showing between the teeth, the rest of the head guarded behind. The whole head is the
    serpent's own geometry and texture scaled evenly to a third: nothing stretched, nothing painted but the nape guard, which
    tiles the serpent's own brick. Ouros keeps his two crystal horns, Boros his stone helm and exhaust pipes."""
    boss = fairkeeper('oh', 'FairkeeperOurosModel', 'ouros', 'head') if who == 'ouros' else         fairkeeper('bh', 'FairkeeperBorosModel', 'boros', 'head')
    jaw = [b for b in boss.bones if b['name'] == 'upper_jaw'][0]['cubes'][1 if who == 'ouros' else 0]
    brick = boss.faces(jaw)['north'][0]

    def nape(f):
        for y in range(f.h):
            for x in range(f.w):
                f.put(x, y, brick.getpixel((x % brick.size[0], y % brick.size[1]))[:3])

    m = Model(den=3 * boss.k)  # the guard's texels match the scaled head's
    s, z = 1 / 3, -0.8
    upper_skip = ('fang_sheath', 'center', 'left_side_horn', 'right_side_horn') if who == 'ouros' else ()
    m.transplant(boss, ['upper_jaw'], 'Head', (0, 7, 0), (0, 29.0, z), s, skip=upper_skip, tag='u')
    m.transplant(boss, ['lower_jaw'], 'Head', (0, 7, 0), (0, 25.2, z), s, skip=('tongue', 'tongue_sheath', 'glottis'), tag='l')
    m.box('Head', -4.7, 25.1, 1.2, 9.4, 4.0, 3.6, nape)
    m.box('Head', -4.65, 29.0, -4.65, 9.3, 3.65, 9.3, nape)  # a liner in the upper jaw (clearing the skin's hat layer): its top plates leave gaps the boss's body hides
    if who == 'ouros':  # the upper jaw's rear cheek walls are its mouth lining: a black slab beside the face
        for b in m.extra:
            if b['name'].endswith('_Head_upper_jaw'):
                gone = [b['cubes'][i] for i in (6, 13)]
                b['cubes'] = [c for c in b['cubes'] if all(c is not x for x in gone)]
                m.faces = [(e, f) for e, f in m.faces if all(e is not v for x in gone for v in x['uv'].values())]
    glow = m.write(who)
    pal = {'S': (122, 122, 122), 'H': (149, 149, 149), 'D': (74, 74, 79), 'K': (34, 28, 30), 'T': (196, 194, 184),
           'R': (230, 32, 8), 'r': (148, 20, 0), 'E': (230, 32, 8), 'P': (105, 105, 105)}
    if who == 'ouros':
        rows = ['..R.......R..', '..Rr.....rR..', '...Rr...rR...', '.SSSSSSSSSSS.', 'SHHHHHHHHHHHS', 'SHSSSSSSSSSHS', 'SErSSSSSSSrES',
                'SSSSSSSSSSSSS', 'SDKTKTKTKTKDS', 'SDKKKKKKKKKDS', 'SSTSTSTSTSTSS', '.DDDDDDDDDDD.']
    else:
        rows = ['.PPP.....PPP.', '.PKP.....PKP.', '..P.......P..', '.DDDDDDDDDDD.', 'DSSSSSSSSSSSD', 'DSHHSSSSSHHSD', 'DKKSSSSSSSKKD',
                'DSSSSSSSSSSSD', 'DKKTKTKTKTKKD', 'DKKKKKKKKKKKD', 'DDTDTDTDTDTDD', '.DDDDDDDDDDD.']
    icon(who, 'helmet', rows, pal, (24, 24, 28))
    return glow


def ouros():
    return serpent_helm('ouros')


def boros():
    return serpent_helm('boros')


# ================================================================ EEEAB's Mobs (Nameless Guardian, Realm Warden)
EB = 'assets/eeeabsmobs/textures/entity/'


def eeeab(name, model, tex):
    """One of EEEAB's Mobs' bosses (converted from the mod's Java model on first use, tools/.cache/eeeab) with its texture and glow."""
    geo = os.path.join(ROOT, 'tools', '.cache', 'eeeab', f'{model}.geo.json')
    if not os.path.exists(geo):
        import subprocess
        os.makedirs(os.path.dirname(geo), exist_ok=True)
        jar = sorted(f for f in os.listdir(LIBS) if f.startswith('eeeabsmobs') and f.endswith('.jar'))[-1]
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'java_model_geo.py'), os.path.join(LIBS, jar),
                        f'com.eeeab.eeeabsmobs.client.model.entity.{model}', geo], check=True)
    return Boss(name, 'eeeabsmobs', geo, EB + tex + '.png', EB + tex + '_glow.png')


def corner(a, b, at, side=None):
    """retex for a cube the boss wears turned 45 degrees (its face is the corner between faces a and b): the halves either side of
    that corner joined across a new front, `at` pixels from it on each side; the sides become `side` (a face name), mirrored on one."""
    def r(f):
        ia, ga = f[a]
        ib, gb = f[b]
        w, h = ia.size
        front, glow = Image.new('RGBA', (2 * at, h)), Image.new('RGBA', (2 * at, h))
        front.paste(ia.crop((w - at, 0, w, h)), (0, 0)); front.paste(ib.crop((0, 0, at, h)), (at, 0))
        glow.paste(ga.crop((w - at, 0, w, h)), (0, 0)); glow.paste(gb.crop((0, 0, at, h)), (at, 0))
        out = dict(f)
        out['north'] = (front, glow)
        if side:
            si, sg = f[side]
            out['east'], out['west'] = (si, sg), (si.transpose(Image.FLIP_LEFT_RIGHT), sg.transpose(Image.FLIP_LEFT_RIGHT))
        return out
    return r


def nameless():
    """The Nameless Guardian's own stone on the player, every face his own texture, his parts kept as he wears them: his hood as the
    helm (squared up, the T-slit he shows across a corner joined across the front, and open, so the wearer's face looks out through
    it where his eyes were) with his tusks splayed forward under it; his carved visage leaning out over the ribs with the Guardian
    Core glowing in its socket; his great tilted pauldrons with their rims over pale bone arms; stone gauntlets with his pale fists;
    pale thighs; his stone shins with their toe plates as boots."""
    ng = eeeab('ng', 'ModelNamelessGuardian', 'nameless_guardian')
    m = Model()

    def tp(roots, target, src, dst, scale, tag, drop=(), **kw):
        """Model.transplant, with the named bones' own rest rotations dropped (stood up straight)."""
        m.transplant(ng, roots, target, src, dst, scale, tag=tag, **kw)
        prefix = f'ng{tag}_{target}_'
        for b in m.extra:
            if b['name'].startswith(prefix) and b['name'][len(prefix):] in drop:
                b.pop('rotation', None)

    # ---- helm: the hood squared up and open behind its slit, the tusks splayed forward under it as on him
    m.graft(ng, ['cube_r1'], 'Head', (-4.95, 22.6, -4.95, 4.95, 34.4, 4.95), flat=True, grow=0.37, retex={('cube_r1', 0): corner('north', 'west', 6, 'east')})
    tp(['tooth'], 'Head', (0, 51.65, -17.87), (0, 24.0, -5.1), (0.5, 0.75, 0.75), 'tusk', drop=('tooth',))

    def band(f):
        # the hood's solid upper band (above the slit) on every side
        img, glow = f['east']
        top = (img.crop((0, 0, img.size[0], 6)), glow.crop((0, 0, glow.size[0], 6)))
        return {**f, **{k: top for k in ('north', 'south', 'east', 'west')}}

    # his head is that hood turned 45 degrees, a corner forward: kept as a band round the brow, its corners standing out of the helm
    tp(['cube_r1'], 'Head', (-0.256, 59.1, -11.16), (0, 30.6, 0), (0.92, 0.17, 0.92), 'brow', drop=('cube_r1',), retex={('cube_r1', 0): band})
    # ---- chest: his ribbed torso as the shell, then his torso as he holds it, the visage leaning out with the core in its socket
    m.graft(ng, ['body'], 'Body', (-4.3, 11.3, -2.35, 4.3, 24.1, 2.35), cubes={'body': [0]}, flat=True)
    tp(['body'], 'Body', (0, 25.3, -2.0), (0, 11.2, 0.0), (0.31, 0.41, 0.4), 'torso', skip=('rightArm', 'leftArm'), drop=('body',))
    # ---- arms (his +x side is the player's left): pale bone sleeve, the tilted pauldron and its rim, the gauntlet and fist
    for bone, sx, above, up, under_arm in (('LeftArm', 1, 'rightArmAbove', 'cube_r7', 'rightArmUnder'),
                                           ('RightArm', -1, 'leftArmAbove', 'cube_r14', 'leftArmUnder')):
        x0, x1 = (3.65, 8.35) if sx > 0 else (-8.35, -3.65)
        m.graft(ng, [up], bone, (x0, 11.8, -2.35, x1, 24.2, 2.35), flat=True)
        tp([above], bone, (17.3 * sx, 51.0, -1.0), (7.2 * sx, 23.0, 0.0), 0.4, 'pa' + bone, drop=(up,), skip=(up,))
        tp([under_arm], bone, (20.7 * sx, 30.3, 0.9), (6.1 * sx, 14.4, 0.0), (0.38, 0.43, 0.43), 'ga' + bone, skip=('axe',), drop=(under_arm, 'cube_r8', 'cube_r15'))
    # ---- legs: bone thighs; the stone shins with their toe plates as boots
    for bone, boot, sx, above, shin in (('LeftLeg', 'LeftBoot', 1, 'rightLegAbove', 'cube_r16'), ('RightLeg', 'RightBoot', -1, 'leftLegAbove', 'cube_r17')):
        x0, x1 = (0.0, 4.4) if sx > 0 else (-4.4, 0.0)
        m.graft(ng, [above], bone, (x0, 4.6, -2.35, x1, 12.4, 2.35), flat=True)
        tp([shin], boot, (7.36 * sx, 0.57, -0.15), (2.15 * sx, 0.0, 0.1), (0.37, 0.43, 0.43), 'sh' + boot, drop=(shin,))
    glow = m.write('nameless')
    st, sh, pale, ph, core = (40, 40, 43), (64, 64, 68), (150, 150, 152), (190, 190, 192), (80, 200, 235)
    p = {'X': st, 'H': sh, 'P': pale, 'Q': ph, 'C': core, 'K': (8, 8, 10)}
    icon('nameless', 'helmet', ['.....XXXXXX.....', '....XHHHHHHX....', '...XHXXXXXXHX...', '...XKKCKKCKKX...', '...XXXKKKKXXX...',
                                '...XHXXKKXXHX...', '...XXXXKKXXXX...', '....QXXXXXXQ....', '....Q......Q....'], p, (6, 6, 8))
    icon('nameless', 'chestplate', ['XXXX....XXXX', 'XHHXXXXXXHHX', 'XXXXHXXHXXXX', '.PXXXCCXXXP.', '.PXXCQQCXXP.', '..XXXCCXXX..',
                                    '..XHXXXXHX..', '..PPPPPPPP..', '..XXXXXXXX..'], p, (6, 6, 8))
    icon('nameless', 'leggings', ['XXXXXXXXXXXX', 'PPPPXXXXPPPP', 'PQPP....PPQP', 'PPPP....PPPP', 'PQPP....PPQP', 'PPPP....PPPP',
                                  'PPPP....PPPP', 'PPPP....PPPP'], p, (6, 6, 8))
    icon('nameless', 'boots', ['XXXX....XXXX', 'XHHX....XHHX', 'XXXX....XXXX', 'XHHXX..XXHHX', 'PPPPP..PPPPP'], p, (6, 6, 8))
    return glow


def realm():
    """The Realm Warden's own machine on the player, built like the Harbinger's: a shell of its plating with its mechanisms standing
    off it, every face its own texture. The helm is its U-visor head with its shoulder screws bolted on as ear sensors; the chest its
    barrel torso as it holds it (tilted chest plate, angled pec plates, diamond abdomen, waist and codpiece, hydraulic pistons) with its
    cyan seams glowing, and on the back its main booster carrying the twin-bladed axe, blades spread like wings; the arms its tilted
    vented pauldrons and screws over plated sleeves, and its gauntlets (knuckle ribs, the exhaust up the back) on the forearms; the legs
    its thigh plates, knees and outer calf pistons; the boots its shins, ankle cuffs, toe caps and heel claws."""
    rw = eeeab('rw', 'ModelRealmWarden', 'realm_warden')
    m = Model()

    def visor(f):
        # it wears its head tipped 45 degrees forward, so its face is the cube's top: that face turned to the front
        img, glow = f['up']
        return {**f, 'north': (img, glow), 'up': f['north']}

    def tp(roots, target, src, dst, scale, tag, drop=(), **kw):
        """Model.transplant, with the named bones' own rest rotations dropped (stood up straight)."""
        m.transplant(rw, roots, target, src, dst, scale, tag=tag, **kw)
        prefix = f'rw{tag}_{target}_'
        for b in m.extra:
            if b['name'].startswith(prefix) and b['name'][len(prefix):] in drop:
                b.pop('rotation', None)

    # ---- helm: the visor head, its shoulder screws bolted on either side as ear sensors
    m.graft(rw, ['cube_r8'], 'Head', (-4.8, 23.4, -4.8, 4.8, 33.0, 4.8), flat=True, grow=1.12, retex={('cube_r8', 0): visor})
    for sx, scr in ((1, 'rightScrew1'), (-1, 'leftScrew1')):
        tp([scr], 'Head', (22.6 * sx, 58.5, 1.1), (6.15 * sx, 27.6, 0.4), 0.45, 'ear' + str(sx))
    # ---- chest: its waist plating as the shell, then its torso as it holds it
    m.graft(rw, ['waist'], 'Body', (-4.3, 11.3, -2.35, 4.3, 24.1, 2.35), cubes={'waist': [0]}, flat=True)
    torso = (0, 32.0, 0.0), (0, 13.4, -0.3), (0.42, 0.4, 0.34)
    tp(['cube_r2', 'cube_r3', 'waist', 'hydraumatic'], 'Body', *torso, 'torso')
    tp(['cube_r4', 'cube_r5'], 'Body', torso[0], (0, 12.75, 0.55), torso[2], 'pecs')
    # ---- back: the booster carrying the axe
    tp(['mainBooster'], 'Body', (0.0, 53.94, 4.55), (0, 21.6, 2.3), 0.44, 'pack', skip=('join3',))
    # ---- arms (its +x side is the player's left): plated sleeve, tilted pauldron with its screw, the gauntlet and exhaust
    for bone, sx, pa, scr, glove, exhaust in (('LeftArm', 1, 'rightPauldron', 'rightScrew1', 'rightGlove', 'exhaust3'),
                                              ('RightArm', -1, 'leftPauldron', 'leftScrew1', 'leftGlove', 'exhaust2')):
        x0, x1 = (3.65, 8.35) if sx > 0 else (-8.35, -3.65)
        m.graft(rw, ['rightArmUnder' if sx > 0 else 'leftArmUnder'], bone, (x0, 11.8, -2.35, x1, 24.2, 2.35), flat=True)
        tp([pa], bone, (13.67 * sx, 59.5, 0.26), (6.8 * sx, 24.6, 0.2), 0.4, 'pa' + bone)
        tp([scr], bone, (22.6 * sx, 58.5, 1.1), (8.2 * sx, 26.0, 0.2), 0.4, 'sc' + bone)
        tp([glove], bone, (20.7 * sx, 1.1, 3.5), (6.3 * sx, 10.6, 0.0), (0.32, 0.24, 0.36), 'gl' + bone, drop=(glove,), skip=(exhaust,))
        tp([exhaust], bone, (20.62 * sx, 35.2, 10.1), (6.0 * sx, 17.2, 2.7), 0.34, 'ex' + bone)
    # ---- legs (its +x leg is the player's left): thigh plating as the shell, its thigh plates, knee and outer calf piston over it
    for bone, boot, sx, th, th2, kn, pis, calf, cuff, shin, foot in (
            ('LeftLeg', 'LeftBoot', 1, 'cube_r40', 'cube_r41', 'cube_r39', 'cube_r42', 'cube_r45', 'cube_r44', 'cube_r46', 'rightFoot'),
            ('RightLeg', 'RightBoot', -1, 'cube_r29', 'cube_r30', 'cube_r28', 'cube_r31', 'cube_r33', 'cube_r34', 'cube_r35', 'leftFoot')):
        x0, x1 = (0.0, 4.4) if sx > 0 else (-4.4, 0.0)
        m.graft(rw, [th2], bone, (x0, 4.4, -2.35, x1, 12.2, 2.35), flat=True)
        leg = (9.2 * sx, 37.0, 0.0), (2.1 * sx, 12.6, 0.0), (0.5, 0.38, 0.38)
        tp([th, kn, calf], bone, *leg, 'leg' + bone)
        tp([pis], bone, *leg, 'pis' + bone, cubes={pis: [0]})
        m.graft(rw, [shin], boot, (x0 - 0.2, 1.4, -2.6, x1 + 0.2, 7.0, 2.6), flat=True)
        m.graft(rw, [cuff], boot, (x0 - 0.4, 4.6, -2.85, x1 + 0.4, 5.8, 2.85), flat=True)
        tp([foot], boot, (9.2 * sx, 0.0, 0.0), (2.2 * sx, 0.0, -0.2), (0.42, 0.45, 0.42), 'ft' + boot)
    glow = m.write('realm')
    p = {'X': (30, 31, 34), 'H': (60, 62, 66), 'S': (150, 152, 156), 'T': (190, 192, 196), 'C': (70, 180, 230), 'K': (10, 10, 12)}
    icon('realm', 'helmet', ['...SS.KKK.SS....', '...ST.KKK.TS....', '...SS.KKK.SS....', '..CSS.KKK.SSC...', '...SS.KKK.SS....',
                             '...SSSSSSSSS....', '...HSSSSSSSH....', '....XXXXXXX.....'], p, (6, 6, 8))
    icon('realm', 'chestplate', ['SSS......SSS', 'STSSXXXXSSTS', 'SSXXCXXCXXSS', '.SXXCXXCXXS.', '.XXHXXXXHXX.', '..XXXCCXXX..',
                                 '..XXHHHHXX..', '..XXXXXXXX..', '..SSSSSSSS..'], p, (6, 6, 8))
    icon('realm', 'leggings', ['XXXXXXXXXXXX', 'XSSXXCCXXSSX', 'XHXX....XXHX', 'XCXX....XXCX', 'SSSS....SSSS', 'XXXX....XXXX',
                               'XHXX....XXHX', 'XXXX....XXXX'], p, (6, 6, 8))
    icon('realm', 'boots', ['XXXX....XXXX', 'XCHX....XHCX', 'XXXX....XXXX', 'SSSSS..SSSSS', 'TSTST..TSTST'], p, (6, 6, 8))
    return glow


# ================================================================ Alex's Caves (Tremorzilla)
def tremorzilla(look='tremor'):
    """Alex's Caves' Tremorzilla: its Citadel model (rebuilt from the jar by bb_tremor.parse, converted the way java_model_geo converts a
    vanilla one) with its own skin and glow; the charred look is our phase-2 skin of it (textures/entity/tremorzilla/tremorzilla_ash)."""
    geo = os.path.join(ROOT, 'tools', '.cache', 'tremor', 'tremorzilla.geo.json')
    if not os.path.exists(geo):
        sys.path.insert(0, os.path.join(ROOT, 'tools'))
        import bb_tremor
        import java_model_geo
        parts = [{'name': n, 'parent': None if par == 'partdefinition' else par, 'pose': piv + rot,
                  'cubes': [{'box': c['box'], 'grow': c['inflate'], 'uv': c['uv'], 'mirror': c['mirror']} for c in cs]}
                 for n, par, piv, rot, cs in bb_tremor.parse()]
        os.makedirs(os.path.dirname(geo), exist_ok=True)
        json.dump(java_model_geo.geo(parts, (512, 512), 'geometry.tremorzilla'), open(geo, 'w'), indent=1)
    if look == 'tremor_ash':
        ours = os.path.join(RES, 'textures', 'entity', 'tremorzilla', 'tremorzilla_ash')
        return Boss('tz', 'alexscaves', geo, ours + '.png', ours + '_glow.png')
    t = 'assets/alexscaves/textures/entity/tremorzilla/tremorzilla'
    return Boss('tz', 'alexscaves', geo, t + '.png', t + '_glow.png')


def even(m, boss, names, target, s, at, cubes=None, cut=None, depth=None, mirror=False, flat=True, hide=(), retex=None):
    """Boss cubes baked to model space and set on the player at one even scale `s` (nothing stretched): the selection's centre-x,
    bottom and front land on `at`. `cut` = (lo, hi) keeps that height band (fractions from the bottom) and `depth` only the front
    `depth` units of each cube; both cut the faces to match, as a saw would, never squeeze them. `mirror` flips across x; `hide`
    names faces to leave off (a nape ring open at the front, where the face is); `retex` as in Boss.world."""
    parts = boss.world(names, cubes, flat, retex)
    lo = [min(p[0][k] for p in parts) for k in range(3)]
    hi = [max(p[0][k] + p[1][k] for p in parts) for k in range(3)]
    if cut:
        h = hi[1] - lo[1]
        lo[1], hi[1] = lo[1] + h * cut[0], lo[1] + h * cut[1]
    zmax = lo[2] + depth / s if depth else hi[2]
    cx = (lo[0] + hi[0]) / 2
    for o, sz, infl, faces in parts:
        y0, y1, z0, z1 = o[1], o[1] + sz[1], o[2], o[2] + sz[2]
        c0, c1 = max(y0, lo[1]), min(y1, hi[1])
        d1 = min(z1, zmax)
        if c1 - c0 < 1e-4 and sz[1] > 0 or d1 - z0 < 1e-4 and sz[2] > 0:  # a flat plane (the Twisted Warden's tendrils) is kept
            continue
        new = {}
        for fname, (img, glow) in faces.items():
            if fname in hide:
                continue  # a sawn top or bottom keeps the part's own top or bottom face as its cap
            W, H = img.size
            box = [0, 0, W, H]
            if fname in ('north', 'south', 'east', 'west') and sz[1] > 0:  # rows: top is +y
                box[1], box[3] = int(round((y1 - c1) / sz[1] * H)), int(round((y1 - c0) / sz[1] * H))
            if fname in ('east', 'west', 'up', 'down') and sz[2] > 0 and d1 < z1 - 1e-4:  # the depth cut
                if fname == 'east':  # seen from +x the front (-z) is on the right
                    box[0] = int(round((z1 - d1) / sz[2] * W))
                elif fname == 'west':
                    box[2] = int(round((d1 - z0) / sz[2] * W))
                elif fname == 'up':  # seen from above the front is at the top
                    box[3] = int(round((d1 - z0) / sz[2] * H))
                else:
                    box[1] = int(round((z1 - d1) / sz[2] * H))
            box[2], box[3] = max(box[0] + 1, box[2]), max(box[1] + 1, box[3])
            img, glow = img.crop(box), glow.crop(box)
            if mirror:
                fname = {'east': 'west', 'west': 'east'}.get(fname, fname)
                img, glow = img.transpose(Image.FLIP_LEFT_RIGHT), glow.transpose(Image.FLIP_LEFT_RIGHT)
            new[fname] = (img, glow)
        ox = [at[0] + (o[0] - cx) * s, at[1] + (c0 - lo[1]) * s, at[2] + (z0 - lo[2]) * s]
        size = [sz[0] * s, (c1 - c0) * s, (d1 - z0) * s]
        if mirror:
            ox[0] = 2 * at[0] - (ox[0] + size[0])
        cube = {'origin': [round(v, 4) for v in ox], 'size': [round(v, 4) for v in size], 'uv': {}}
        if infl:
            cube['inflate'] = round(infl * s, 4)
        for fname, (img, glow) in new.items():
            face = Face(fname, img.size[0], img.size[1], m.rng)
            face.img, face.glow = img, glow
            entry = {'uv': [0, 0], 'uv_size': [img.size[0], img.size[1]]}
            cube['uv'][fname] = entry
            m.faces.append((entry, face))
        if cube['uv']:
            m.cubes[target].append(cube)


def seal(faces=FACES):
    """retex: the named faces' see-through pixels filled from the cube's own most solid face, tiled (the boss leaves the faces it
    never shows empty: the back of its head where the neck joins, the soles and backs of its claws)."""
    def r(f):
        best = max(f.values(), key=lambda fg: sum(1 for p in fg[0].getdata() if p[3]))
        src = best[0]
        out = dict(f)
        for name in faces:
            if name not in f:
                continue
            img, glow = f[name]
            img = img.copy()
            for y in range(img.size[1]):
                for x in range(img.size[0]):
                    if img.getpixel((x, y))[3] < 255:
                        sp = src.getpixel((x % src.size[0], y % src.size[1]))
                        if sp[3]:
                            img.putpixel((x, y), sp[:3] + (255,))
            out[name] = (img, glow)
        return out
    return r


def both(f):
    """retex for a boss's flat spine plate: it paints one side only (the other is empty, and culled in game, so the plate vanished from
    behind); the painted side on both, mirrored on the back so the root stays at the same edge."""
    side = max(('east', 'west'), key=lambda n: f[n][0].getbbox() is not None if n in f else False)
    img, glow = f[side]
    flip = (img.transpose(Image.FLIP_LEFT_RIGHT), glow.transpose(Image.FLIP_LEFT_RIGHT))
    return {**f, side: (img, glow), ('west' if side == 'east' else 'east'): flip}


def spine(m, boss, bone, target, s, base, rot, name, cube=0, root='front'):
    """One of the boss's spine plates (a flat cube whose art grows from its glowing root to the tips) stood up at one even scale with
    the root edge sunk into the body: its middle at `base`, the plate turned by `rot` about it (x lifts the tips, y swings them out to
    the side, z leans the plate). The back's and neck's plates are rooted on their front edge (the art grows backwards), the tail's on
    their bottom edge (it grows up). Painted on both sides (`both`)."""
    c = [b for b in boss.bones if b['name'] == bone][0]['cubes'][cube]
    h, d = c['size'][1] * s, c['size'][2] * s
    at = (base[0], base[1] - h / 2, base[2]) if root == 'front' else (base[0], base[1], base[2] - d / 2)
    m.sub('armorPlate' + name, target, base, rot=rot)
    even(m, boss, [bone], 'armorPlate' + name, s, at, cubes={bone: [cube]}, retex={(bone, cube): both})


def tremor(look='tremor'):
    """The Tremorzilla on the player, built from its own parts standing off the body, every face its own skin (and glow), each part at
    one even scale; faces it leaves empty (where its neck joins its head, the soles of its claws) closed with its own skin. The helm
    is its head with the jaw hung open on its own hinge, the wearer's face right behind the teeth, its neck spines rising behind as
    a crest; the jaw opens wide when the beam fires (GroidArmorRenderer, bone `armorJaw`). The chest is its chest plate and belly,
    its dorsal spines rooted down the spine and rising over the shoulders, a spine plate on each shoulder. The arms are its scaled
    neck skin, its clawed hand and thumbs turned down over the fist, the claws hanging. The legs are its hide; the boots its great feet, toe claws in front. Its whole tail hangs from the leggings (bone `armorTail`, under the
    body so it follows the hips; the renderer shows it with the leggings and swings it), curving down to the ground."""
    tz = tremorzilla(look)
    m = Model()
    hs = 0.36
    sides = ('east', 'west')
    # ---- helm: the head over the brow, the upper teeth over the eyes, the face right behind them
    m.transplant(tz, ['head'], 'Head', (0, 156.2346, -23.9184), (0, 29.3, 6.69), hs, skip=('jaw',), tag='h',
                 retex={('head', 0): seal(('down', 'south', 'east', 'west')), ('head', 1): seal(sides), ('head', 5): seal(('east', 'west', 'south', 'down'))})
    # the jaw on its own hinge, hung open: its hinge block round the cheeks, the teeth (their side walls closed) and the mouth's floor
    m.sub('armorJaw', 'Head', (0, 31.0, 5.95), rot=(25, 0, 0))
    even(m, tz, ['jaw'], 'armorJaw', hs, (0, 27.2, -7.0), cubes={'jaw': [1, 2]}, cut=(0.3, 1.0), retex={('jaw', 1): seal(sides)})
    even(m, tz, ['jaw'], 'armorJaw', hs, (0, 24.18, 1.62), cubes={'jaw': [0]})
    # under the skull behind the jaw: a ring of its neck round the head, open at the face
    even(m, tz, ['neck'], 'Head', hs, (0, 23.4, -4.4), cut=(0.0, 0.33), depth=10.9, hide=('north',))
    spine(m, tz, 'neckSpikes', 'Head', 0.15, (0, 29.6, 6.3), (25, 0, 0), 'Crest')
    for sx, k in ((-1, 1), (1, 2)):
        spine(m, tz, 'neckSpikes', 'Head', 0.11, (1.3 * sx, 28.4, 6.2), (20, 0, -14 * sx), 'Crest' + str(k), cube=k)
    # ---- chest: its chest plate (the reactor glowing in it) over its belly
    even(m, tz, ['cube_r6'], 'Body', 0.215, (0, 15.0, -3.0), cut=(0.2, 0.9), depth=5.8)
    even(m, tz, ['torso'], 'Body', 0.165, (0, 11.0, -2.65), cut=(0.0, 0.5), depth=5.3)
    # the dorsal spines down the spine, their glowing roots sunk into the back, the tips rising: the great middle row and a splayed row
    # either side, smaller towards the waist
    spine(m, tz, 'chestSpike1', 'Body', 0.19, (0, 19.6, 2.3), (35, 0, 0), 'Back1')
    spine(m, tz, 'torsoSpike1', 'Body', 0.13, (0, 13.6, 2.2), (30, 0, 0), 'Back2')
    for sx, side, low in ((-1, 'chestSpike2', 'torsoSpike2'), (1, 'chestSpike3', 'torsoSpike3')):
        spine(m, tz, side, 'Body', 0.15, (1.6 * sx, 18.6, 2.2), (30, 0, -22 * sx), 'BackSide' + side)
        spine(m, tz, low, 'Body', 0.1, (1.4 * sx, 13.2, 2.1), (28, 0, -22 * sx), 'BackLow' + low)
    for bone, sx in (('RightArm', -1), ('LeftArm', 1)):
        # its scaled neck skin (with its glowing seams) as the sleeve, its clawed hand turned down over the fist, claws hanging
        even(m, tz, ['neck'], bone, 0.2, (6.2 * sx, 11.4, -2.6), depth=5.2, mirror=sx < 0, retex={('neck', 0): seal()})
        # the shoulder: a slice of its tail's root over the top of the sleeve, a spine plate rising from it, leaning out
        even(m, tz, ['tail1'], bone, 0.2, (6.3 * sx, 21.4, -3.1), cut=(0.45, 1.0), depth=6.2, retex={('tail1', 0): seal()})
        spine(m, tz, 'tail1Spike1', bone, 0.1, (6.6 * sx, 24.6, 0.0), (0, 55 * sx, -16 * sx), 'Shoulder' + bone, root='bottom')
        arm, thumb = ('rightArm', 'rightThumb') if sx > 0 else ('leftArm', 'leftThumb')
        hand = 'armorHand' + bone
        m.sub(hand, bone, (6.2 * sx, 13.2, 0), rot=(90, 0, 0))
        even(m, tz, [arm, thumb], hand, 0.25, (6.2 * sx, 11.7, -2.8), cubes={arm: [0, 1]}, depth=4.0,
             retex={(arm, 0): seal(), (arm, 1): seal(('down', 'south', 'up')), (thumb, 0): seal(), (thumb, 1): seal(('down', 'south', 'up', 'east', 'west'))})
    # ---- legs: its hide; boots: its great feet, the toe claws ahead of them
    for bone, boot, sx in (('RightLeg', 'RightBoot', -1), ('LeftLeg', 'LeftBoot', 1)):
        even(m, tz, ['rightLeg'], bone, 0.165, (2 * sx, 3.2, -2.8), cubes={'rightLeg': [2]}, cut=(0.22, 1.0), mirror=sx < 0, retex={('rightLeg', 2): seal()})
        even(m, tz, ['rightLeg'], boot, 0.185, (2.55 * sx, -0.35, -3.9), cubes={'rightLeg': [2]}, cut=(0.0, 0.32), mirror=sx < 0, retex={('rightLeg', 2): seal()})
        even(m, tz, ['rightLeg'], boot, 0.185, (2.55 * sx, -0.35, -5.4), cubes={'rightLeg': [0, 1]}, mirror=sx < 0,
             retex={('rightLeg', 0): seal(), ('rightLeg', 1): seal(('south', 'down', 'up'))})
    # ---- the tail, its whole length with its spine plates, from the small of the back, each segment bending down to the ground
    m.sub('armorTail', 'Body', (0, 12.0, 2.2))
    m.transplant(tz, ['tail1'], 'Tail', (0, 42.0, 10.0), (0, 13.0, 1.6), 0.14, tag='t',
                 retex={('tail1', 0): seal(('north',)), **{(b, 0): both for b in ('tail1Spikes', 'tail1Spike1', 'tail1Spike2', 'tail2Spikes', 'tail3Spikes')}})
    for b in m.extra:
        bend = {'tzt_Tail_tail1': 6, 'tzt_Tail_tail2': -12, 'tzt_Tail_tail3': -14, 'tzt_Tail_tail4': -10}.get(b['name'])
        if bend:
            b['rotation'] = [bend, 0, 0]
    return m.write(look)

SETS = {'roaring': roaring, 'helvar': helvar, 'paladin': paladin, 'orion': lambda: paladin('orion'), 'holy': lambda: paladin('holy'), 'ouros': ouros, 'boros': boros, 'nameless': nameless, 'realm': realm, 'tremor': tremor, 'tremor_ash': lambda: tremor('tremor_ash')}

if __name__ == '__main__':
    want = sys.argv[1:] or ['all']
    for n in (SETS if 'all' in want else want):
        print(n, 'glow layer' if SETS[n]() else 'no glow')
    import gen_icons  # gen_icons' item icons override the flat ones above
    for n in gen_icons.SETS:
        if 'all' in want or n in want:
            gen_icons.build(n)
