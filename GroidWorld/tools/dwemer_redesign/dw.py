"""Dwemer kit v2 for 3dixel. Mebahel's real brass palette (read off his textures: 145,88,0 / 167,101,0 / 190,115,0 / 211,128,0 / 231,148,22 /
255,172,44 / 255,206,129 / 255,237,134), hand-painted face by face: soft horizontal sheen streaks, a diagonal light map, engraved seams,
framed plates with rivets, stepped glyphs, verdigris in the lowest seams. Never noise, never a mosaic of crops."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from kit import FACES, face_size, part, mirror

RAMP = np.array([(58, 34, 12), (112, 66, 6), (145, 88, 0), (167, 101, 0), (190, 115, 0), (211, 128, 0), (231, 148, 22), (255, 172, 44), (255, 206, 129), (255, 237, 134)]) / 255
# index guide: 0 pit, 1 deep seam, 2 shadow, 3 low, 4 shade, 5 mid, 6 body, 7 lit, 8 sheen, 9 spark
STEEL = np.array([(34, 32, 40), (62, 60, 70), (92, 90, 100), (124, 122, 132), (158, 156, 166), (196, 194, 202)]) / 255
IRON = np.array([(26, 17, 11), (46, 30, 17), (72, 46, 22), (104, 68, 30), (140, 94, 40)]) / 255
EMBER = np.array([(122, 42, 10), (204, 86, 22), (250, 146, 36), (255, 204, 92), (255, 246, 190)]) / 255
VERD = np.array([(16, 57, 58), (29, 96, 92), (63, 148, 135), (143, 216, 189)]) / 255

GLYPH = {  # stepped Dwemer ornaments, 1 = groove, 2 = ridge
    "spiral": ["111111111", "100000001", "101111101", "101000101", "101020101", "101000101", "101111101", "100000001", "111111111"],
    "cross": ["000020000", "000010000", "000010000", "000010000", "122212221" if False else "111121111", "000010000", "000010000", "000010000", "000020000"],
    "fret": ["1111111", "1000001", "1011101", "1010001", "1010111", "1000001", "1111111"],
    "key": ["11111", "10001", "10101", "10001", "11111"],
}


def hsh(a, b, s):
    return ((a * 73856093) ^ (b * 19349663) ^ (s * 83492791)) % 997 / 997.0


def paint_idx(h, w, seed, base, seams=True, framed=True, motif=None, sheen=True, face="front"):
    rng = np.random.default_rng(seed)
    idx = np.full((h, w), base, int)
    # soft horizontal sheen streaks, coupled between rows (Mebahel's mottling)
    prev = np.zeros(w, int)
    for y in range(h):
        row = np.zeros(w, int); x = 0
        while x < w:
            L = int(rng.integers(3, 9)); d = int(rng.choice([-1, 0, 0, 0, 1, 1]))
            if rng.random() < 0.45 and y > 0: d = prev[min(x, w - 1)]
            row[x:x + L] = d; x += L
        idx[y] += row; prev = row
    yy, xx = np.mgrid[0:h, 0:w]
    s = (xx / max(w - 1, 1) + yy / max(h - 1, 1))
    idx += (s < 0.5).astype(int) * 0 + (s < 0.35).astype(int) - (s > 1.2).astype(int) - (s > 1.55).astype(int)    # light map: lit upper-left
    if sheen and h >= 6 and w >= 5:                                                                               # one soft highlight band
        y0 = max(1, h // 4)
        for x in range(1, w - 1):
            idx[y0, x] += 1 if (x + seed) % 5 else 0
            if h >= 10 and 2 < x < w - 3: idx[y0 + 1, x] += 1
    if seams and h >= 12:                                                                                         # horizontal engraved seams
        for y in range(h // 2, h - 3, max(8, h)):
            idx[y, 1:w - 1] = 2 if base > 3 else 1
            idx[y + 1, 1:w - 1] += 1
    if seams and w >= 18:
        for x in range(w // 2, w - 3, max(10, w)):
            idx[1:h - 1, x] = 2 if base > 3 else 1
            idx[1:h - 1, x + 1] += 1
    if motif and h >= 11 and w >= 11:                                                                             # engraved ornament
        g = GLYPH[motif]; gh, gw = len(g), len(g[0]); oy, ox = (h - gh) // 2, (w - gw) // 2
        for j in range(gh):
            for i in range(gw):
                c = g[j][i]
                if c == "1": idx[oy + j, ox + i] = 2
                elif c == "2": idx[oy + j, ox + i] = 8
        for j in range(gh):
            for i in range(gw):
                if g[j][i] == "1" and (i + 1 >= gw or g[j][i + 1] == "0"): idx[oy + j, min(ox + i + 1, w - 1)] += 1
    if framed and h >= 5 and w >= 5:                                                                              # dark outer rim, lit inner edge, rivets
        idx[0, :] = base - 3; idx[-1, :] = base - 3; idx[:, 0] = base - 3; idx[:, -1] = base - 3
        idx[1, 1:w - 1] = np.maximum(idx[1, 1:w - 1], base + 1); idx[1:h - 1, 1] = np.maximum(idx[1:h - 1, 1], base + 1)
        idx[h - 2, 1:w - 1] -= 1; idx[1:h - 1, w - 2] -= 1
        for (y, x) in ((2, 2), (2, w - 3), (h - 3, 2), (h - 3, w - 3)):
            if 0 <= y < h and 0 <= x < w:
                idx[y, x] = 9
                if y + 1 < h and x + 1 < w: idx[y + 1, x + 1] = 2
    return idx


def ramp_img(idx, ramp):
    out = np.ones(idx.shape + (4,))
    out[..., :3] = ramp[np.clip(idx, 0, len(ramp) - 1)]
    return out


FACE_BASE = {"top": 7, "front": 6, "back": 5, "right": 6, "left": 6, "bottom": 4}


def lens(h, w):
    out = np.zeros((h, w, 4)); out[..., 3] = 1
    for y in range(h):
        for x in range(w):
            r = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2); R = min(h, w) / 2
            if r < R * 0.34: out[y, x] = (*EMBER[4], 2.0)
            elif r < R * 0.68: out[y, x] = (*EMBER[3], 2.0)
            elif r < R * 0.92: out[y, x] = (*EMBER[2 if (x + y) % 2 else 1], 2.0)
            else: out[y, x] = (*RAMP[3 if x + y < (h + w) / 2 else 2], 1)
    return out


def tex(f, t, kind="brass", seed=0, d=0, framed=True, motif=None, seams=True):
    out = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        if kind == "lens": out[face] = lens(h, w); continue
        if kind == "ember":
            img = np.ones((h, w, 4)); img[..., 3] = 2.0
            for y in range(h):
                for x in range(w):
                    k = 3 + int(math.hypot(x - (w - 1) / 2, y - (h - 1) / 2) < 1.2) - int(y > h * 0.7) - int(x in (0, w - 1))
                    img[y, x, :3] = EMBER[max(0, min(4, k))]
            out[face] = img; continue
        base = FACE_BASE[face] + d
        if kind == "dark": base -= 1
        if kind == "brass":
            idx = paint_idx(h, w, seed * 7 + i, base, seams, framed, motif if face in ("front", "back", "left", "right") else None, face=face)
            img = ramp_img(idx, RAMP)
            if h >= 4 and w >= 4 and face not in ("top", "bottom"):                       # verdigris stains in the lowest seam row
                for x in range(w):
                    if hsh(x, h, seed + i) > 0.82: img[h - 1, x, :3] = VERD[1 + int(hsh(x, 3, seed) > 0.6)]
            out[face] = img
        elif kind == "dark":
            idx = paint_idx(h, w, seed * 7 + i, base, seams, framed, motif if face in ("front", "back", "left", "right") else None, face=face)
            out[face] = ramp_img(idx, RAMP)
        elif kind in ("steel", "iron"):
            ramp = STEEL if kind == "steel" else IRON
            n = len(ramp) - 1; b = n - 2 + (1 if face == "top" else 0) - (2 if face == "bottom" else 0)
            idx = np.full((h, w), b, int)
            rng = np.random.default_rng(seed * 5 + i)
            for x in range(w):                                                          # brushed streaks along the length
                idx[:, x] += int(rng.choice([0, 0, 0, 1]))
            if w >= 2: idx[:, 0] += 1; idx[:, -1] -= 1                                  # lit left edge, shaded right edge
            if h >= 9 and w >= 3:
                idx[h // 2, :] -= 1                                                      # one ring groove
            out[face] = ramp_img(idx, ramp)
    return out


CUR = [None]


def group(name):
    CUR[0] = name


def _tag(p):
    if CUR[0]: p["g"] = CUR[0]
    return p


def box(f, t, kind="brass", seed=0, tr=(), **kw):
    return _tag(part(tuple(f), tuple(t), tex(f, t, kind, seed, **kw), list(tr)))


def _unit(v):
    v = np.asarray(v, float); return v / np.linalg.norm(v)


def euler(R):
    b = math.asin(max(-1.0, min(1.0, R[0, 2])))
    if abs(R[0, 2]) > 0.99999:
        return (math.degrees(math.atan2(R[2, 1], R[1, 1])), math.degrees(b), 0.0)
    return (math.degrees(math.atan2(-R[1, 2], R[2, 2])), math.degrees(b), math.degrees(math.atan2(-R[0, 1], R[0, 0])))


def frame(V, hint=(0, 0, 1)):
    V = _unit(V); h = np.asarray(hint, float)
    W = h - np.dot(h, V) * V
    if np.linalg.norm(W) < 1e-6: W = np.array([1.0, 0, 0]) - V[0] * V
    W = _unit(W)
    return np.cross(V, W), V, W


def beam(p0, p1, sx, sz, kind="brass", seed=0, hint=(0, 0, 1), **kw):
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    U, V, W = frame(p1 - p0, hint)
    L = max(1, int(math.ceil(np.linalg.norm(p1 - p0) - 1e-4)))
    f = (p0[0] - sx / 2, p0[1], p0[2] - sz / 2); t = (p0[0] + sx / 2, p0[1] + L, p0[2] + sz / 2)
    return _tag(part(f, t, tex(f, t, kind, seed, **kw), [(tuple(p0), euler(np.column_stack([U, V, W])))]))


def card(O, w, h, img, tr=(), back=None):
    p = part(tuple(O), (O[0] + w, O[1] + h, O[2]), {"front": img, "back": back if back is not None else img[:, ::-1]}, list(tr))
    p["double"] = True
    return _tag(p)


def spoked(n, seed=0, spokes=8, fill=True):
    """A gear/wheel sprite: toothed rim, bevelled ring, spokes, domed hub, dark iron between the spokes; lit from the upper left."""
    img = np.zeros((n, n, 4)); c = (n - 1) / 2; R = n / 2
    for y in range(n):
        for x in range(n):
            r = math.hypot(x - c, y - c); ang = math.atan2(y - c, x - c)
            lit = 1 if (x + y) < n else 0
            tooth = int(math.floor((ang + math.pi) / (math.pi / spokes))) % 2 == 0
            if r < R * 0.2: img[y, x] = (*RAMP[9 if (x, y) == (int(c), int(c)) else 8 - (1 - lit)], 1)
            elif r < R * 0.34: img[y, x] = (*RAMP[3 + lit], 1)
            elif r < R * 0.66:
                near = abs(((ang * spokes / math.pi) % 2) - 1) < 0.28 or abs(((ang * spokes / math.pi) % 2) - 1) > 1.72
                spoke = min(abs(((ang * 4 / math.pi) % 1) - 0.0), 1 - abs(((ang * 4 / math.pi) % 1))) < 0.16
                img[y, x] = (*RAMP[6 + lit], 1) if spoke else (*IRON[1 + (x + y) % 2], 1)
            elif r < R * 0.82: img[y, x] = (*RAMP[7 if lit else 4], 1)
            elif r < R * 0.9: img[y, x] = (*RAMP[5 if lit else 3], 1)
            elif r < R * 1.0 and tooth: img[y, x] = (*RAMP[8 if lit else 5], 1)
            elif fill and r < R * 1.0: img[y, x] = (*RAMP[2], 1)
    return img
