"""The keepers' shared kit (docs/delve/KEEPERS.md): Zaevorath's own geo plus a set's added parts, and the painted tiles they use.

A keeper's parts are cubes and crossed cards added to Zaevorath's own bones (so every clip carries them), textured from tiles painted in the free right half of
his 1024 atlas (x >= 640). One tile is 32 x 32 (cube faces: a window of it, one texel a unit) or 16 x 32 (a pointed card: `sprite`). Painters follow the
3dixel and codixel rules: hue-shifted ramps (dark toward blue-violet, light toward warm), light from the upper left, structure not speckle (bevels, courses,
folds, one tone of contrast at a seam), every face detailed at the one-unit scale.

    kit = Kit('tomb')                       # reads the base geo and textures/entity/dungeon_guardian/tomb.png
    kit.tile('gold', hammered, GOLD)        # paint a tile
    kit.add('Head', kit.box(...))           # cubes onto a bone
    kit.save(out_dir)                       # <set>.geo.json and <set>.png
"""
import json
import math
import os
import random

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets')
GEO = os.path.join(RES, 'traveloptics', 'geo', 'zaevorath.geo.json')
SKINS = os.path.join(RES, 'groidcinematics', 'textures', 'entity', 'dungeon_guardian')
OUT_GEO = os.path.join(RES, 'groidcinematics', 'geo', 'dungeon_guardian')

TX = 640          # the free half of the atlas starts here
T = 32            # a cube tile
SW, SH = 16, 32   # a card sprite


def rgb(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def ramp(*anchors, n=6):
    """n colours dark to light through the anchors (hex), piecewise linear: pick the anchors with the hue shift already in them."""
    a = [rgb(x)[:3] for x in anchors]
    out = []
    for i in range(n):
        t = i / (n - 1) * (len(a) - 1)
        k = min(int(t), len(a) - 2)
        f = t - k
        out.append(tuple(int(a[k][c] + (a[k + 1][c] - a[k][c]) * f) for c in range(3)) + (255,))
    return out


def hh(*a):
    return int.from_bytes(__import__('hashlib').md5(repr(a).encode()).digest()[:4], 'big') / 0xFFFFFFFF


def vnoise(x, y, cell, seed=1):
    """Smooth 2D value noise 0..1."""
    fx, fy = x / cell, y / cell
    ix, iy = math.floor(fx), math.floor(fy)
    tx, ty = fx - ix, fy - iy
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    c = lambda a, b: hh(ix + a, iy + b, seed)
    top = c(0, 0) + (c(1, 0) - c(0, 0)) * tx
    bot = c(0, 1) + (c(1, 1) - c(0, 1)) * tx
    return top + (bot - top) * ty


def pick(r, t):
    return r[max(0, min(len(r) - 1, int(t * (len(r) - 1) + 0.5)))]


# ---- tile painters: fn(put, w, h, ramp, seed). put(x, y, colour). ----

def facet(put, w, h, r, seed):
    """Ice, crystal, glass: broad diagonal bands, stepped facet edges one tone up, a seam one tone down."""
    n = len(r)
    for y in range(h):
        for x in range(w):
            t = 0.25 + 0.55 * (1 - (x + y) / (w + h))
            band = int(t * (n - 1) + 0.5)
            if (x - y) % 11 == 0: band += 1
            if (x * 3 + y * 2) % 29 == 0: band -= 1
            put(x, y, r[max(0, min(n - 1, band))])


def plate(put, w, h, r, seed, grime=True):
    """Riveted panels (16): a lit top-left bevel, a dark bottom-right, a rivet in each corner and a drip of grime under it."""
    n = len(r)
    for y in range(h):
        for x in range(w):
            px, py = x % 16, y % 16
            t = 0.5 + 0.08 * (vnoise(x, y, 9, seed) - 0.5) * 4
            if px == 0 or py == 0: t = 0.78
            elif px == 15 or py == 15: t = 0.22
            elif px == 1 or py == 1: t = 0.62
            elif px == 14 or py == 14: t = 0.36
            if (px, py) in ((3, 3), (12, 3), (3, 12), (12, 12)): t = 0.9
            elif (px, py) in ((4, 4), (13, 4), (4, 13), (13, 13)): t = 0.12
            elif grime and px in (3, 12) and 4 <= py <= 4 + int(hh(x // 16, y // 16, px, seed) * 7): t = min(t, 0.36)
            put(x, y, pick(r, t))


def brick(put, w, h, r, seed):
    """Courses of bricks 8 x 4 with offset joints, each brick one calm tone, a lit top edge, a chipped corner now and then."""
    for y in range(h):
        for x in range(w):
            row = y // 4
            xo = (x + (4 if row % 2 else 0)) % 8
            bx = (x + (4 if row % 2 else 0)) // 8
            t = 0.45 + (hh(bx, row, seed) - 0.5) * 0.3 + (vnoise(x, y, 14, seed) - 0.5) * 0.25
            if y % 4 == 3 or xo == 7: t = 0.12
            elif y % 4 == 0: t += 0.16
            elif xo == 0: t += 0.08
            if y % 4 == 1 and xo == 1 and hh(bx, row, seed, 3) > 0.8: t -= 0.2
            put(x, y, pick(r, t))


def stone(put, w, h, r, seed):
    """Hewn stone: two octaves of smooth noise cut into flat bands (dither only in a thin strip), a crack or two as one-tone lines."""
    n = len(r)
    for y in range(h):
        for x in range(w):
            v = 0.62 * vnoise(x, y, 11, seed) + 0.38 * vnoise(x, y, 5, seed + 1)
            v = 0.15 + 0.7 * (1 - (x + y) / (w + h)) * 0.5 + v * 0.55
            f = v * (n - 1)
            b = int(f)
            if f - b > 0.8 and (x + y) % 2 == 0: b += 1
            if abs((x * 2 + y * 3) % 37 - 18) == 0 and vnoise(x, y, 8, seed + 2) > 0.45: b -= 1
            put(x, y, r[max(0, min(n - 1, b))])


def hammered(put, w, h, r, seed):
    """Beaten metal: cells of about 6 each a flat tone, a lit upper-left rim and a dark lower-right rim on every cell."""
    cells = [(hh(i, seed) * w, hh(i, seed, 9) * h) for i in range(int(w * h / 30))]
    for y in range(h):
        for x in range(w):
            best, d1, d2 = 0, 1e9, 1e9
            for i, (cx, cy) in enumerate(cells):
                d = min((x - cx) ** 2, (x - cx + w) ** 2, (x - cx - w) ** 2) + min((y - cy) ** 2, (y - cy + h) ** 2, (y - cy - h) ** 2)
                if d < d1: d2, d1, best = d1, d, i
                elif d < d2: d2 = d
            t = 0.5 + (hh(best, seed, 4) - 0.5) * 0.3 + 0.1 * (1 - (x + y) / (w + h))
            cx, cy = cells[best]
            if d2 ** .5 - d1 ** .5 < 1.1: t = 0.18
            elif x < cx and y < cy and d1 > 6: t += 0.14
            put(x, y, pick(r, t))


def wrap(put, w, h, r, seed):
    """Linen wrap: diagonal bands 5 wide, a fold line along each, a slight shade toward the bottom, a stitched edge."""
    for y in range(h):
        for x in range(w):
            u = (x + y) % 10
            t = 0.58 - 0.18 * y / h + (0.1 if u < 5 else 0)
            if u in (0, 5): t -= 0.2
            if u == 1: t += 0.1
            t += (vnoise(x, y, 8, seed) - 0.5) * 0.14
            put(x, y, pick(r, t))


def moss(put, w, h, r, seed, base=None):
    """Moss on stone: smooth noise thresholded into broad patches, a lighter lip on each patch's lit edge."""
    base = base or r
    for y in range(h):
        for x in range(w):
            v = 0.6 * vnoise(x, y, 10, seed) + 0.4 * vnoise(x, y, 4, seed + 1)
            t = 0.3 + 0.35 * (1 - (x + y) / (w + h)) + (vnoise(x, y, 6, seed + 3) - 0.5) * 0.2
            if v > 0.55:
                t = 0.45 + (0.18 if vnoise(x + 1, y + 1, 10, seed) < 0.55 else 0) + (vnoise(x, y, 3, seed + 5) - 0.5) * 0.12
                put(x, y, pick(r, t))
            else:
                put(x, y, pick(base, t))


def bands(put, w, h, r, seed):
    """Rings (a jar, a stack): horizontal bands, a lit left side, a dark rim line between bands."""
    for y in range(h):
        for x in range(w):
            t = 0.55 + 0.25 * (1 - x / w) - 0.2 * (x / w) ** 2
            k = y % 8
            if k == 0: t -= 0.28
            elif k == 1: t += 0.1
            t += (vnoise(x, y, 7, seed) - 0.5) * 0.12
            put(x, y, pick(r, t))


# ---- card sprites: fn(put, w, h, ramp). Tip at the top, the root at the bottom. ----

def spike(put, w, h, r):
    """A pointed card in his own manner (his horn cards are ragged and faceted): a broken outline (a notch every few rows, never the same on both sides),
    three facets (lit left, a ridge, a dark right), a darker rim, the root dark where it grows out of the body."""
    for y in range(h):
        u = y / (h - 1.0)
        half = max(0.5, (w / 2 - 0.5) * u ** 0.85)
        jl = 1 if hh(y // 3, w, 1) > 0.72 else 0
        jr = 1 if hh(y // 3, w, 2) > 0.72 else 0
        for x in range(w):
            dx = x - (w / 2 - 0.5)
            if dx < -half + jl or dx > half - jr: continue
            side = dx / half
            t = 0.74 - 0.38 * (side + 1) / 2 - 0.16 * u
            if abs(side) < 0.22: t += 0.16                         # the ridge
            if side > 0.35: t -= 0.06 * (1 + (y // 4) % 2)         # the shadow facet steps
            if abs(abs(dx) - half) < 1.0: t -= 0.12                # a dark rim
            if y > h - 4: t -= 0.2                                  # the root, in shadow
            if (x * 5 + y * 3) % 23 == 0 and abs(side) < 0.7: t += 0.1   # a nick of light
            put(x, y, pick(r, t))


def blade(put, w, h, r):
    """A leaf or blade card: widest at 40 %, a midrib one tone up, the lit half lighter, a dark rim, the tip drawn as a stepped point."""
    for y in range(h):
        u = y / (h - 1.0)
        half = (w / 2 - 0.5) * math.sin(math.pi * min(1, u * 1.15 + 0.05) ** 0.8) if u < 0.87 else 0
        half = max(half, 0.5) if u < 0.97 else 0
        for x in range(w):
            dx = x - (w / 2 - 0.5)
            if abs(dx) > half: continue
            t = 0.7 - 0.3 * (dx / max(half, 1) + 1) / 2 - 0.1 * u
            if abs(abs(dx) - half) < 1: t -= 0.14
            if abs(dx) < 0.6: t += 0.16
            put(x, y, pick(r, t))


def tendril(put, w, h, r):
    """A hanging tendril: a 2 wide stem that curls to one side, thinning to a point; lit edge, a darker underside."""
    for y in range(h):
        u = y / (h - 1.0)
        cx = w / 2 - 0.5 + math.sin(u * math.pi * 1.4) * (w / 4)
        half = max(0.6, 1.6 * u ** 0.7)
        for x in range(w):
            if abs(x - cx) > half: continue
            t = 0.7 - 0.3 * ((x - cx) / half + 1) / 2 - 0.1 * u
            put(x, y, pick(r, t))


class Kit:
    def __init__(self, sid):
        self.sid = sid
        self.geo = json.load(open(GEO))
        g = self.geo['minecraft:geometry'][0]
        self.bones = {b['name']: b for b in g['bones']}
        self.img = Image.open(os.path.join(SKINS, sid + '.png')).convert('RGBA')
        self.base = self.img.copy()                       # the fitted skin before any tile is painted
        self.tiles, self.sprites = {}, {}
        self.nt = 0
        self.ns = 0
        self.rnd = random.Random(7)

    # tiles: 12 across (x 640..1023), cube tiles from y 0, sprites from y 512
    def tile(self, name, painter, r, seed=1):
        ox, oy = TX + (self.nt % 12) * T, (self.nt // 12) * T
        self.nt += 1
        self.tiles[name] = (ox, oy)
        painter(lambda x, y, c: self.img.putpixel((ox + x, oy + y), c), T, T, r, seed)
        return name

    def windows(self):
        """The base skin's 32 x 32 windows (x < 512), fully opaque, richest in detail first (the std of the luminance)."""
        import numpy as np
        if hasattr(self, '_win'): return self._win
        a = np.asarray(self.base.convert('RGBA'), float)
        lum = a[:, :, :3] @ np.array([0.299, 0.587, 0.114])
        out = []
        for y in range(0, 512 - T, 8):
            for x in range(0, 512 - T, 8):
                if (a[y:y + T, x:x + T, 3] > 0).mean() < 0.9: continue
                out.append((float(lum[y:y + T, x:x + T].std()), x, y))
        out.sort(reverse=True)
        pick_, taken = [], []
        for sd, x, y in out:
            if all(abs(x - tx) > 24 or abs(y - ty) > 24 for tx, ty in taken):
                pick_.append((x, y)); taken.append((x, y))
            if len(pick_) >= 12: break
        self._win = pick_
        return pick_

    def skin_tile(self, name, r, window=0, flip=False, lift=0.0, gain=1.25):
        """A tile cut from his own skin (so it carries his pixel density and shading), its luminance mapped through the ramp `r`: a plate, a hide, a bone."""
        import numpy as np
        x0, y0 = self.windows()[window % len(self.windows())]
        ox, oy = TX + (self.nt % 12) * T, (self.nt // 12) * T
        self.nt += 1
        self.tiles[name] = (ox, oy)
        crop = np.asarray(self.base.convert('RGBA').crop((x0, y0, x0 + T, y0 + T)), float)
        lum = crop[:, :, :3] @ np.array([0.299, 0.587, 0.114])
        lum = np.where(crop[:, :, 3] > 0, lum, lum[crop[:, :, 3] > 0].mean())      # a gap in his atlas: the window's mean
        lo, hi = lum.min(), lum.max()
        for y in range(T):
            for x in range(T):
                t = (lum[y, x] - lo) / max(hi - lo, 1)
                t = min(1, max(0, 0.5 + (t - 0.5) * gain + lift))
                self.img.putpixel((ox + (T - 1 - x if flip else x), oy + y), pick(r, t))
        return name

    def sprite(self, name, painter, r, w=SW, h=SH):
        ox, oy = TX + (self.ns % 24) * SW, 512 + (self.ns // 24) * SH
        self.ns += 1
        self.sprites[name] = (ox, oy, w, h)
        for y in range(h):
            for x in range(w):
                self.img.putpixel((ox + x, oy + y), (0, 0, 0, 0))
        painter(lambda x, y, c: self.img.putpixel((ox + x, oy + y), c), w, h, r)
        return name

    def add(self, bone, cubes):
        self.bones[bone].setdefault('cubes', []).extend(cubes if isinstance(cubes, list) else [cubes])

    def _faces(self, tile, size):
        ox, oy = self.tiles[tile]
        sx, sy, sz = size
        dims = {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}
        out = {}
        for f, (a, b) in dims.items():
            out[f] = {'uv': [ox, oy], 'uv_size': [max(1, min(T, round(a))), max(1, min(T, round(b)))]}
        return out

    def box(self, o, s, tile, pivot=None, rot=None):
        c = {'origin': [float(v) for v in o], 'size': [float(v) for v in s], 'uv': self._faces(tile, s)}
        if rot:
            c['pivot'] = [float(v) for v in (pivot if pivot else [o[0] + s[0] / 2, o[1] + s[1] / 2, o[2] + s[2] / 2])]
            c['rotation'] = [float(v) for v in rot]
        return c

    def card(self, base, h, w, lean, sprite, yaw=0):
        """A pointed card pair (crossed planes, tip up), root centred on `base`, leaning by lean=(x, z) degrees; yaw turns the pair about y."""
        ox, oy, sw, sh = self.sprites[sprite]
        bx, by, bz = base
        uv = {'uv': [ox, oy], 'uv_size': [sw, sh]}
        zc = {'origin': [bx - w / 2, by, bz], 'size': [float(w), float(h), 0.0], 'uv': {'north': dict(uv), 'south': dict(uv)},
              'pivot': [bx, by, bz], 'rotation': [lean[0], yaw, lean[1]]}
        xc = {'origin': [bx, by, bz - w / 2], 'size': [0.0, float(h), float(w)], 'uv': {'east': dict(uv), 'west': dict(uv)},
              'pivot': [bx, by, bz], 'rotation': [lean[0], yaw, lean[1]]}
        return [zc, xc]

    def rod(self, p0, p1, th, tile, plane='yz'):
        """A box between two points lying in one plane: 'yz' (turned about x) or 'xy' (turned about z). Bedrock's +x turns +y toward -z."""
        (x0, y0, z0), (x1, y1, z1) = p0, p1
        if plane == 'yz':
            dy, dz = y1 - y0, z1 - z0
            ang = math.degrees(math.atan2(-dz, dy))
            L = math.hypot(dy, dz)
            cx, cy, cz = x0, (y0 + y1) / 2, (z0 + z1) / 2
            return self.box([cx - th / 2, cy - L / 2, cz - th / 2], [th, L, th], tile, [cx, cy, cz], [ang, 0, 0])
        dx, dy = x1 - x0, y1 - y0
        ang = math.degrees(math.atan2(dx, dy))                 # +z turns +y toward -x in Bedrock
        L = math.hypot(dx, dy)
        cx, cy, cz = (x0 + x1) / 2, (y0 + y1) / 2, z0
        return self.box([cx - th / 2, cy - L / 2, cz - th / 2], [th, L, th], tile, [cx, cy, cz], [0, 0, ang])

    def curve(self, pts, th0, th1, tile, plane='yz'):
        """A horn or tendril: rods between the points, thinning from th0 to th1."""
        out = []
        for i in range(len(pts) - 1):
            th = th0 + (th1 - th0) * i / max(1, len(pts) - 2)
            out.append(self.rod(pts[i], pts[i + 1], round(th * 2) / 2 or 1, tile, plane))
        return out

    def save(self, out_dir=None):
        geo_dir, tex_dir = (out_dir, out_dir) if out_dir else (OUT_GEO, SKINS)       # default: straight into the mod's assets
        os.makedirs(geo_dir, exist_ok=True)
        json.dump(self.geo, open(os.path.join(geo_dir, self.sid + '.geo.json'), 'w'))
        self.img.save(os.path.join(tex_dir, self.sid + '.png'))
        n = sum(len(b.get('cubes', [])) for b in self.bones.values())
        print(self.sid, 'cubes in the geo:', n, 'tiles', self.nt, 'sprites', self.ns)
