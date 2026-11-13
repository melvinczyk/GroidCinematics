#!/usr/bin/env python3
"""Hand-painted pixel textures for props (owner's rule, 2026-11-12: never a flat painter). A face is painted the way a texture artist works a
face in Blockbench: a value field (light from above and the front, a darker underside), short brush strokes laid along the surface's flow, worn
specks, a lit top edge and an occluded bottom edge; then it is read through a colour ramp of many close tones (`ramp`) so neighbouring pixels
step one shade at a time (no hard bands). Use a `Brush` as the `paint` of `Tex.put` / `Tex.cube` (gen_kotm_props), or `glow=brush.glow`.

    gold = Brush(ramp([(0, '#3a1f08'), (0.35, '#9a5a14'), (0.7, '#e2a634'), (1, '#fff1b8')], 12), seed=3, flow='down')
    t.put(origin, size, gold, glow=gold.glow_above(0.85))
"""
import math
import random

LIGHT = {'up': 0.92, 'north': 0.74, 'south': 0.66, 'east': 0.6, 'west': 0.7, 'down': 0.38}


def _hex(c):
    if isinstance(c, str):
        c = c.lstrip('#')
        return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + ((int(c[6:8], 16),) if len(c) == 8 else (255,))
    return tuple(c) + ((255,) if len(c) == 3 else ())


def _lin(v):
    v /= 255.0
    return v / 12.92 if v <= 0.04045 else ((v + 0.055) / 1.055) ** 2.4


def _srgb(v):
    v = v * 12.92 if v <= 0.0031308 else 1.055 * v ** (1 / 2.4) - 0.055
    return max(0, min(255, int(round(v * 255))))


def ramp(stops, n):
    """n tones through the stops [(pos 0..1, colour)], blended in linear light so the middle tones stay rich. Alpha blends too."""
    st = [(p, _hex(c)) for p, c in stops]
    out = []
    for i in range(n):
        u = i / max(1, n - 1)
        for (p0, c0), (p1, c1) in zip(st, st[1:]):
            if p0 <= u <= p1:
                k = 0 if p1 == p0 else (u - p0) / (p1 - p0)
                k = k * k * (3 - 2 * k)
                rgb = tuple(_srgb(_lin(c0[j]) + (_lin(c1[j]) - _lin(c0[j])) * k) for j in range(3))
                out.append(rgb + (int(round(c0[3] + (c1[3] - c0[3]) * k)),))
                break
    return out


class Brush:
    """A face painter. ramp: the tones, dark to light. flow: which way strokes run ('down' along a face's height, 'across', 'radial', 'any').
    base/contrast: where the face's light sits on the ramp and how far light spreads it. strokes: stroke density. wear: highlight specks.
    fade: (from, to) along the face's height (0 top .. 1 bottom), alpha falls to 0 with a ragged edge (flames, mist). heat: (lo, hi) along
    the height raises the value toward the bottom (a flame's hot root) instead of light from above."""

    def __init__(self, tones, seed=0, flow='down', base=0.55, contrast=0.9, strokes=0.45, wear=0.02, edge=1.0, fade=None, heat=None, grain=0.25,
                 spec=None, cracks=0):
        self.tones, self.seed, self.flow, self.base, self.contrast = tones, seed, flow, base, contrast
        self.strokes, self.wear, self.edge, self.fade, self.heat, self.grain = strokes, wear, edge, fade, heat, grain
        self.spec, self.cracks = spec, cracks
        self.n = len(tones)
        self._face, self._key, self._count = None, None, 0

    def _paint_face(self, f, w, h):
        rnd = random.Random(self.seed * 7919 + self._count * 104729 + hash(f) % 1000)
        n = self.n
        v = [[0.0] * w for _ in range(h)]
        lit = LIGHT.get(f, 0.6)
        for y in range(h):
            for x in range(w):
                if self.heat:
                    lo, hi = self.heat
                    u = y / max(1, h - 1) if f not in ('up', 'down') else 0.5
                    val = lo + (hi - lo) * u
                else:
                    top = (1 - y / max(1, h - 1)) if f not in ('up', 'down') else 0.5
                    val = self.base + (lit - 0.65) * self.contrast + (top - 0.5) * 0.35 * self.contrast
                    if self.spec:          # a soft specular band (metal, ice): (where 0 top..1 bottom, width, strength in tones/n)
                        p0, wd, st = self.spec
                        yy = y / max(1, h - 1) if f not in ('up', 'down') else 0.3
                        val += st * math.exp(-((yy - p0) / wd) ** 2)
                v[y][x] = val * (n - 1)
        # soft low-frequency mottling (paint pooling)
        cells = [[rnd.uniform(-1, 1) for _ in range(w // 4 + 3)] for _ in range(h // 4 + 3)]
        for y in range(h):
            for x in range(w):
                gx, gy = x / 4.0, y / 4.0
                x0, y0 = int(gx), int(gy)
                fx, fy = gx - x0, gy - y0
                a = cells[y0][x0] * (1 - fx) + cells[y0][x0 + 1] * fx
                b = cells[y0 + 1][x0] * (1 - fx) + cells[y0 + 1][x0 + 1] * fx
                v[y][x] += (a * (1 - fy) + b * fy) * self.grain * 1.6
        # brush strokes: short runs one tone up or down, along the flow, tapering
        count = int(w * h * self.strokes / 4) + 1
        for _ in range(count):
            x, y = rnd.uniform(0, w), rnd.uniform(0, h)
            if self.flow == 'down':
                ang = math.pi / 2 + rnd.uniform(-0.35, 0.35)
            elif self.flow == 'across':
                ang = rnd.uniform(-0.35, 0.35)
            elif self.flow == 'radial':
                ang = math.atan2(y - h / 2, x - w / 2) + rnd.uniform(-0.3, 0.3)
            else:
                ang = rnd.uniform(0, math.pi)
            length = rnd.randint(3, 8) if self.flow in ('down', 'across') else rnd.randint(2, 6)
            d = rnd.choice((-1, -1, 1, 1, 1)) * rnd.uniform(0.6, 1.1)
            for s in range(length):
                px, py = int(x + math.cos(ang) * s), int(y + math.sin(ang) * s)
                if 0 <= px < w and 0 <= py < h:
                    v[py][px] += d * (1 - s / (length + 1) * 0.6)
        # cracks: thin dark wandering lines (rock, old metal)
        for _ in range(self.cracks):
            x, y = rnd.uniform(0, w), rnd.uniform(0, h)
            ang = rnd.uniform(0, math.pi * 2)
            for s in range(rnd.randint(4, 10)):
                ang += rnd.uniform(-0.6, 0.6)
                x, y = x + math.cos(ang), y + math.sin(ang)
                if 0 <= int(x) < w and 0 <= int(y) < h:
                    v[int(y)][int(x)] -= 2.2
                    if 0 <= int(y) - 1:
                        v[int(y) - 1][int(x)] += 0.5
        # lit top edge, occluded bottom, a softer side
        for x in range(w):
            v[0][x] += 0.9 * self.edge
            if h > 2:
                v[h - 1][x] -= 1.0 * self.edge
        for y in range(h):
            v[y][0] += 0.4 * self.edge
            if w > 2:
                v[y][w - 1] -= 0.5 * self.edge
        # worn highlight specks
        for _ in range(int(w * h * self.wear) + (1 if self.wear else 0)):
            px, py = rnd.randrange(w), rnd.randrange(h)
            v[py][px] += 1.6
        # quantise, then relax so no neighbours are more than one tone apart (no drastic steps)
        q = [[max(0, min(n - 1, int(round(v[y][x])))) for x in range(w)] for y in range(h)]
        for _ in range(3):
            for y in range(h):
                for x in range(w):
                    for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                        if 0 <= nx < w and 0 <= ny < h and abs(q[y][x] - q[ny][nx]) > 1:
                            q[y][x] += 1 if q[ny][nx] > q[y][x] else -1
        out = [[self.tones[q[y][x]] for x in range(w)] for y in range(h)]
        if self.fade:
            a0, a1 = self.fade
            for y in range(h):
                for x in range(w):
                    u = y / max(1, h - 1) if f not in ('up', 'down') else 1.0
                    u = 1 - u                                   # from the top
                    ragged = (math.sin(x * 1.7 + self.seed + self._count) * 0.5 + rnd.uniform(-0.5, 0.5)) * 0.12
                    k = (u + ragged - a0) / max(1e-6, a1 - a0)
                    if k > 0:
                        c = out[y][x]
                        alpha = int(c[3] * max(0.0, 1 - k))
                        out[y][x] = c[:3] + (0 if alpha < 40 else alpha,)
        return out, q

    def _face_at(self, f, x, y, w, h, new=False):
        """The face being painted: a new one starts at its (0, 0) on a paint call (Tex.cube asks paint, then glow, pixel by pixel)."""
        if (new and x == 0 and y == 0) or self._face is None or self._key != (f, w, h):
            self._count += 1
            self._face, self._q = self._paint_face(f, w, h)
            self._key = (f, w, h)
        return self._face, self._q

    def __call__(self, f, x, y, w, h):
        face, _ = self._face_at(f, x, y, w, h, new=True)
        return face[y][x]

    def glow_above(self, k, dim=1.0):
        """A glow paint: the face's own pixels lit wherever their tone is at or above k of the ramp (hot seams, a core), else none."""
        def g(f, x, y, w, h):
            face, q = self._face_at(f, x, y, w, h)
            if q[y][x] >= k * (self.n - 1) and face[y][x][3] > 0:
                c = face[y][x]
                return (int(c[0] * dim), int(c[1] * dim), int(c[2] * dim), c[3])
            return None
        return g

    def glow_all(self):
        def g(f, x, y, w, h):
            face, _ = self._face_at(f, x, y, w, h)
            return face[y][x] if face[y][x][3] > 0 else None
        return g


# a few tone sets the props share (dark to light, hue-shifted: shadows cool, lights warm)
GOLD = [(0, '#2a1606'), (0.25, '#6e3e10'), (0.5, '#b57a1e'), (0.75, '#e8b545'), (0.92, '#fbe08c'), (1, '#fff6d2')]
SILVER = [(0, '#3a3a4e'), (0.35, '#7c7f96'), (0.7, '#c3c6d6'), (1, '#f6f6fb')]
FIRE = [(0, '#5a0d06'), (0.2, '#a3240b'), (0.42, '#e0561a'), (0.62, '#f79a2c'), (0.8, '#ffd25c'), (0.93, '#fff1a8'), (1, '#fffbe6')]
ROCK = [(0, '#1e1916'), (0.3, '#46392f'), (0.6, '#76665a'), (0.85, '#a59482'), (1, '#c9baa6')]
EMBER = [(0, '#3a0a04'), (0.4, '#9c2a08'), (0.7, '#f07a1e'), (1, '#ffe39a')]
ICE = [(0, '#1d3552'), (0.3, '#3f6f9e'), (0.6, '#79aee0'), (0.85, '#bfe2fb'), (1, '#f4fbff')]
STEAM = [(0, '#8e98a6'), (0.5, '#c8cfd8'), (1, '#f6f8fb')]
LIGHTNING = [(0, '#6b4a10'), (0.4, '#e2b03c'), (0.75, '#fff0a0'), (1, '#ffffff')]
