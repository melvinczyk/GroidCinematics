"""Structured Dwemer textures: brass plates with seams, bevels, rivets, bands, grilles, pipes and lenses, shaded like the Mebahel automatons
(a top-lit sheen, no random noise). Used by tools/bb_dwemer.py.

A part's paint is "<material>/<style>": materials brass, dark, steel, copper, glow, ember; styles plate (default), band, grille, pipe, vent,
lens, glyph, gear, smooth. Every box-UV slot is painted face by face; glow pixels are also written to a glowmask (GeckoLib's
AutoGlowingGeoLayer reads <texture>_glowmask.png)."""
from PIL import Image

# five tones each: highlight, light, mid, shade, deep
MAT = {
    'brass': [(255, 222, 128), (243, 186, 66), (219, 148, 34), (170, 102, 18), (104, 58, 10)],
    'dark': [(196, 136, 58), (150, 98, 36), (116, 72, 24), (84, 50, 16), (48, 28, 8)],
    'steel': [(222, 218, 204), (178, 174, 160), (138, 134, 122), (100, 96, 88), (60, 58, 54)],
    'copper': [(250, 170, 120), (214, 120, 76), (178, 88, 52), (128, 58, 34), (78, 34, 20)],
    'glow': [(236, 255, 255), (160, 246, 255), (86, 214, 246), (40, 160, 220), (18, 96, 166)],
    'ember': [(255, 246, 190), (255, 204, 92), (250, 146, 36), (204, 86, 22), (122, 42, 10)],
}
GLOWING = ('glow', 'ember')
BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


class Face:
    def __init__(self, painter, x0, y0, w, h, mat, side):
        self.p, self.x0, self.y0, self.w, self.h, self.mat, self.side = painter, x0, y0, w, h, mat, side
        self.pal = MAT[mat]

    def put(self, x, y, tone):
        if 0 <= x < self.w and 0 <= y < self.h:
            c = self.pal[max(0, min(4, tone))]
            self.p.px[self.x0 + x, self.y0 + y] = c + (255,)
            if self.mat in GLOWING:
                self.p.gx[self.x0 + x, self.y0 + y] = c + (255,)

    def put_rgb(self, x, y, mat, tone):
        if 0 <= x < self.w and 0 <= y < self.h:
            c = MAT[mat][tone]
            self.p.px[self.x0 + x, self.y0 + y] = c + (255,)
            if mat in GLOWING:
                self.p.gx[self.x0 + x, self.y0 + y] = c + (255,)

    def sheen(self, y0=0, y1=None, lo=1.0, hi=3.0):
        """Top-lit gradient from tone lo (top) to hi (bottom), ordered-dithered between neighbours."""
        y1 = self.h if y1 is None else y1
        span = max(1, y1 - y0 - 1)
        for y in range(y0, y1):
            level = lo + (hi - lo) * (y - y0) / span if self.side else (lo + hi) / 2
            base, frac = int(level), level - int(level)
            for x in range(self.w):
                t = base + (1 if frac * 16 > BAYER[y % 4][x % 4] else 0)
                self.put(x, y, t)

    def bevel(self, x0, y0, x1, y1, raised=True):
        """A panel's rim: lit top/left, shaded bottom/right (the other way when sunk)."""
        a, b = (1, 4) if raised else (4, 1)
        for x in range(x0, x1):
            self.put(x, y0, a)
            self.put(x, y1 - 1, b)
        for y in range(y0, y1):
            self.put(x0, y, a)
            self.put(x1 - 1, y, b)

    def rivet(self, x, y):
        self.put(x, y, 0)
        self.put(x, y + 1, 4)

    def mirror(self):
        """Left half copied onto the right: every face is symmetric about its vertical centre line."""
        for y in range(self.h):
            for x in range(self.w // 2):
                for img in (self.p.px, self.p.gx):
                    img[self.x0 + self.w - 1 - x, self.y0 + y] = img[self.x0 + x, self.y0 + y]

    # ---- styles ----
    def plate(self, glyph=False):
        """Large plates: a face bevel, seams every 9-12 pixels (a sunk line lit below), rivets along the seams and in the corners."""
        self.sheen()
        self.bevel(0, 0, self.w, self.h)
        if self.w >= 6 and self.h >= 6:
            for rx, ry in ((1, 1), (self.w - 3, 1), (1, self.h - 3), (self.w - 3, self.h - 3)):
                self.rivet(rx, ry)
        nx = self.w // 10 + 1 if self.w >= 14 else 1
        ny = self.h // 10 + 1 if self.h >= 14 else 1
        for i in range(1, nx):
            x = round(i * self.w / nx)
            for y in range(1, self.h - 1):
                self.put(x, y, 4)
                self.put(x + 1, y, 1)
            for y in range(3, self.h - 3, 4):
                self.put(x - 2, y, 0)
                self.put(x + 3, y, 0)
        for j in range(1, ny):
            y = round(j * self.h / ny)
            for x in range(1, self.w - 1):
                self.put(x, y, 4)
                self.put(x, y + 1, 1)
            for x in range(3, self.w - 3, 4):
                self.put(x, y - 2, 0)
                self.put(x, y + 3, 0)
        if glyph and self.w >= 8 and self.h >= 8:
            self.glyph_mark(self.w // 2, self.h // 2)

    def glyph_mark(self, cx, cy):
        """An engraved Dwemer mark: a spine with a half-ring over it (sunk lines, lit on their lower edge)."""
        r = max(2, min(self.w, self.h) // 4)
        for y in range(cy - r, cy + r + 1):
            self.put(cx, y, 4)
            self.put(cx + 1, y, 1)
        for x in range(cx - r, cx + r + 1):
            dy = int(round((r * r - (x - cx) ** 2) ** 0.5))
            self.put(x, cy - dy, 4)
            self.put(x, cy - dy + 1, 1)

    def band(self):
        self.sheen()
        self.bevel(0, 0, self.w, self.h)
        if self.h >= 4:
            m = self.h // 2
            for x in range(1, self.w - 1):
                self.put(x, m - 1, 4)
                self.put(x, m, 3)
                self.put(x, m + 1, 1)
            for x in range(2, self.w - 2, 3):
                self.put(x, m, 0)

    def grille(self):
        self.sheen(lo=2, hi=3)
        self.bevel(0, 0, self.w, self.h)
        for x in range(2, self.w - 2, 2):
            for y in range(1, self.h - 1):
                self.put(x, y, 4)
            self.put(x, 1, 3)

    def vent(self):
        self.sheen(lo=2, hi=3)
        self.bevel(0, 0, self.w, self.h)
        for y in range(2, self.h - 1, 2):
            for x in range(1, self.w - 1):
                self.put(x, y, 4)
                self.put(x, y - 1, 1)

    def pipe(self):
        """Round stock: lit down its middle, shaded at the edges, ringed every 4 pixels."""
        horizontal = self.w >= self.h
        n = self.h if horizontal else self.w
        for y in range(self.h):
            for x in range(self.w):
                k = (y if horizontal else x)
                rel = abs((k + 0.5) / max(1, n) - 0.4)
                self.put(x, y, 0 if rel < 0.12 else 1 if rel < 0.25 else 2 if rel < 0.4 else 3)
        L = self.w if horizontal else self.h
        for i in range(3, L - 1, 4):
            for k in range(n):
                if horizontal:
                    self.put(i, k, 4)
                    self.put(i + 1, k, 1)
                else:
                    self.put(k, i, 4)
                    self.put(k, i + 1, 1)

    def lens(self):
        """A glowing lens in a dark brass rim: white core, bright ring, deeper edge."""
        cx, cy = (self.w - 1) / 2, (self.h - 1) / 2
        rmax = max(0.5, min(self.w, self.h) / 2)
        for y in range(self.h):
            for x in range(self.w):
                d = (((x - cx) ** 2 + (y - cy) ** 2) ** 0.5) / rmax
                if self.w >= 3 and self.h >= 3 and (x in (0, self.w - 1) or y in (0, self.h - 1)):
                    self.put_rgb(x, y, 'dark', 3)
                else:
                    self.put(x, y, 0 if d < 0.35 else 1 if d < 0.7 else 2)

    def gear(self):
        self.sheen()
        for x in range(self.w):
            t = 4 if x % 2 else 1
            self.put(x, 0, t)
            self.put(x, self.h - 1, t)
        for y in range(self.h):
            t = 4 if y % 2 else 1
            self.put(0, y, t)
            self.put(self.w - 1, y, t)
        if self.w >= 5 and self.h >= 5:
            self.rivet(self.w // 2 - 1, self.h // 2 - 1)

    def smooth(self):
        if self.mat in GLOWING:
            for y in range(self.h):
                for x in range(self.w):
                    self.put(x, y, 0 if 0 < x < self.w - 1 and 0 < y < self.h - 1 else 1)
            return
        self.sheen()
        self.bevel(0, 0, self.w, self.h)


# ---------------------------------------------------------------- hand-painted faces, sampled from Mebahel ----------------------------------------------------------------
# Never a flat fill: every brass face is a face Mebahel's artist painted (cropped to size, never scaled), so it keeps their curved sheen,
# fretwork and glyphs. Dark iron, steel and copper are the same paintings re-shaded on smooth eight-step ramps. Lenses are soft radial ramps.
import json as _json
import os as _os
import zlib as _zlib

_MEB = _os.path.join(_os.path.dirname(_os.path.dirname(_os.path.abspath(__file__))), 'src', 'main', 'resources', 'assets', 'mebahelcreaturesdwarven')
_SOURCES = [('geo/dwarven_centurion.geo.json', 'textures/entity/dwarven_centurion/dwarven_centurion_new.png'),
            ('geo/dwarven_sphere.geo.json', 'textures/entity/dwarven_sphere/dwarven_sphere_texture.png'),
            ('geo/dwarven_spider_guardian.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png')]
_LIB = None


def _ramp(a, b, n=8):
    return [tuple(round(a[k] + (b[k] - a[k]) * i / (n - 1)) for k in range(3)) for i in range(n)]


RAMPS = {   # dark to light, eight even steps
    'dark': _ramp((38, 22, 8), (176, 118, 52)),
    'steel': _ramp((72, 70, 66), (204, 200, 188)),
    'copper': _ramp((96, 44, 22), (226, 146, 92)),
    'glow': _ramp((120, 58, 10), (255, 250, 214)),   # the aether light: warm, inside the brass's own family
    'ember': _ramp((110, 36, 8), (255, 246, 190)),
}


def _library():
    global _LIB
    if _LIB is None:
        _LIB = []
        for geo, tex in _SOURCES:
            im = Image.open(_os.path.join(_MEB, tex)).convert('RGBA')
            g = _json.load(open(_os.path.join(_MEB, geo)))['minecraft:geometry'][0]
            for b in g['bones']:
                for c in b.get('cubes', []):
                    uv = c.get('uv')
                    if not isinstance(uv, list):
                        continue
                    w, h, d = [int(round(v)) for v in c['size']]
                    u, v = int(uv[0]), int(uv[1])
                    for fx, fy, fw, fh in ((u + d, v + d, w, h), (u + 2 * d + w, v + d, w, h), (u, v + d, d, h), (u + d, v, w, d)):
                        if fw < 3 or fh < 3:
                            continue
                        crop = im.crop((fx, fy, fx + fw, fy + fh))
                        if min(px[3] for px in crop.getdata()) < 255:
                            continue
                        _LIB.append(crop)
    return _LIB


def _detail(f):
    px = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in f.getdata()]
    m = sum(px) / len(px)
    return sum((v - m) ** 2 for v in px) / len(px)


def _slice(f, w, h):
    """Fit a painted face to w x h keeping its painted rims: the left/right halves and top/bottom halves come from the source's own edges."""
    hw, hh = (w + 1) // 2, (h + 1) // 2
    out = Image.new('RGBA', (w, h))
    out.paste(f.crop((0, 0, hw, hh)), (0, 0))
    out.paste(f.crop((f.width - (w - hw), 0, f.width, hh)), (hw, 0))
    out.paste(f.crop((0, f.height - (h - hh), hw, f.height)), (0, hh))
    out.paste(f.crop((f.width - (w - hw), f.height - (h - hh), f.width, f.height)), (hw, hh))
    return out


def _pick(w, h, salt):
    """A painted face at least w x h, among the most detailed of similar size, sliced to fit; a face larger than any is tiled mirrored."""
    lib = _library()
    fits = [f for f in lib if f.width >= w and f.height >= h]
    if fits:
        fits.sort(key=lambda f: f.width * f.height)
        near = fits[:8]
        near.sort(key=_detail, reverse=True)
        f = near[salt % min(3, len(near))]
        return _slice(f, w, h)
    big = max(lib, key=lambda f: f.width * f.height)
    out = Image.new('RGBA', (w, h))
    for ty in range(0, h, big.height):
        for tx in range(0, w, big.width):
            t = big
            if (tx // big.width) % 2:
                t = t.transpose(Image.FLIP_LEFT_RIGHT)
            if (ty // big.height) % 2:
                t = t.transpose(Image.FLIP_TOP_BOTTOM)
            out.paste(t, (tx, ty))
    return out


def _reshade(img, mat):
    if mat == 'brass':
        return img
    ramp = RAMPS[mat]
    px = list(img.getdata())
    lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in px]
    lo, hi = min(lum), max(lum)
    out = Image.new('RGBA', img.size)
    out.putdata([ramp[1 + min(5, int((l - lo) / max(1, hi - lo) * 5.999))] + (255,) for l in lum])   # the middle six steps: no black, no white
    return out


class Painter:
    """Grows a base texture downwards (or starts a fresh one) and hands out box-UV slots in the new rows, each painted with its spec."""

    def __init__(self, base_png=None, extra_rows=64, width=128):
        if base_png:
            b = Image.open(base_png).convert('RGBA')
            self.w, self.top = b.width, b.height
            self.img = Image.new('RGBA', (b.width, b.height + extra_rows), (0, 0, 0, 0))
            self.img.paste(b, (0, 0))
        else:
            self.w, self.top = width, 0
            self.img = Image.new('RGBA', (width, extra_rows), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', self.img.size, (0, 0, 0, 0))
        self.px, self.gx = self.img.load(), self.glow.load()
        self.x, self.y, self.row_h = 0, self.top, 0

    def slot(self, size, spec):
        w, h, d = [max(1, int(round(s))) for s in size]
        bw, bh = 2 * (w + d), d + h
        if self.x + bw > self.w:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        if v + bh > self.img.height or bw > self.w:
            raise RuntimeError('texture full (%s at %d,%d): add rows' % (size, u, v))
        self.x += bw
        self.row_h = max(self.row_h, bh)
        mat, _, style = spec.partition('/')
        faces = [(u + d, v, w, d, 'top'), (u + d + w, v, w, d, 'bottom'), (u, v + d, d, h, 'east'),
                 (u + d, v + d, w, h, 'north'), (u + d + w, v + d, d, h, 'west'), (u + 2 * d + w, v + d, w, h, 'south')]
        salt = _zlib.crc32(('%s %s %s' % (spec, size, self.y)).encode())
        for fx, fy, fw, fh, name in faces:
            if fw <= 0 or fh <= 0:
                continue
            if mat in GLOWING and (style == 'lens' or name in ('north', 'south')):
                self.lens_face(fx, fy, fw, fh, mat)
                continue
            m = 'dark' if mat in GLOWING else mat
            face = _reshade(_pick(fw, fh, salt), m)
            half = face.crop((0, 0, (fw + 1) // 2, fh))                  # symmetric about its centre line
            face.paste(half.transpose(Image.FLIP_LEFT_RIGHT), (fw - half.width, 0))
            self.img.paste(face, (fx, fy))
        return [u, v]

    def lens_face(self, x0, y0, w, h, mat):
        """A lens: a painted face re-shaded onto the upper glow ramp (so it keeps the painter's strokes), brighter towards the middle, in a
        dark painted rim when there is room. Only the lit pixels go to the glowmask."""
        ramp = RAMPS[mat]
        f = _pick(max(w, 3), max(h, 3), w * 31 + h).crop((0, 0, w, h))
        px = list(f.getdata())
        lum = [0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2] for p in px]
        lo, hi = min(lum), max(lum)
        cx, cy = (w - 1) / 2, (h - 1) / 2
        r = max(0.5, min(w, h) / 2)
        rim = w >= 4 and h >= 4
        for y in range(h):
            for x in range(w):
                if rim and (x in (0, w - 1) or y in (0, h - 1)):
                    k = 1 + int((lum[y * w + x] - lo) / max(1, hi - lo) * 2.999)
                    self.px[x0 + x, y0 + y] = RAMPS['dark'][k] + (255,)
                    continue
                dd = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5 / r
                k = 3 + int((lum[y * w + x] - lo) / max(1, hi - lo) * 2.999) + (1 if dd < 0.5 else 0)
                c = ramp[min(7, k)]
                self.px[x0 + x, y0 + y] = c + (255,)
                if mat in GLOWING:
                    self.gx[x0 + x, y0 + y] = c + (255,)
        for y in range(h):                                   # symmetric about the centre line
            for x in range(w // 2):
                for img in (self.px, self.gx):
                    img[x0 + w - 1 - x, y0 + y] = img[x0 + x, y0 + y]

    def crop(self):
        """Trim unused rows at the bottom (kept a multiple of 16)."""
        used = self.y + self.row_h
        h = max(16, -(-used // 16) * 16)
        self.img = self.img.crop((0, 0, self.w, h))
        self.glow = self.glow.crop((0, 0, self.w, h))
        return self.img.height
