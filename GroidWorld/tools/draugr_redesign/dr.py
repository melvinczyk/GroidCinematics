"""Draugr kit (3dixel): calm, hue-shifted materials for the barrow dead. The skill's rules: one pixel = one unit, three light steps, contrast one tone,
patterns on a plan (wrap strips, lock fur rows, plate seams), organic blotches only as smooth low-frequency fields, nothing random per pixel.
Core frame: y up, front +z. Every part carries a bone group `g` (dw.group)."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "dwemer_redesign"))
from kit import FACES, face_size, part, mirror
from dw import group, _tag, frame, euler


def _p(*c): return np.array(c, float) / 255
PAL = {
    "skin": [_p(24, 28, 30), _p(40, 46, 48), _p(58, 66, 64), _p(80, 90, 84), _p(104, 114, 102), _p(130, 140, 122)],
    "wrap": [_p(40, 32, 26), _p(66, 56, 44), _p(94, 82, 64), _p(124, 110, 86), _p(154, 138, 108), _p(184, 168, 134)],
    "iron": [_p(20, 22, 27), _p(34, 38, 46), _p(52, 58, 68), _p(74, 82, 94), _p(100, 110, 122), _p(132, 142, 154)],
    "fur": [_p(28, 24, 24), _p(48, 42, 40), _p(70, 62, 56), _p(96, 86, 76), _p(124, 112, 98), _p(152, 140, 124)],
    "leather": [_p(24, 17, 14), _p(42, 30, 22), _p(64, 46, 33), _p(88, 64, 45), _p(114, 86, 60), _p(140, 108, 76)],
    "bone": [_p(56, 48, 42), _p(96, 86, 72), _p(136, 124, 104), _p(172, 160, 136), _p(204, 192, 166), _p(228, 218, 192)],
    "gold": [_p(56, 40, 14), _p(100, 74, 22), _p(144, 108, 34), _p(184, 146, 54), _p(220, 186, 92), _p(244, 220, 140)],
    "frost": [_p(62, 84, 108), _p(98, 130, 156), _p(144, 178, 200), _p(196, 222, 236), _p(232, 244, 250), _p(250, 254, 255)],
    "wood": [_p(28, 20, 14), _p(48, 34, 22), _p(70, 50, 32), _p(94, 68, 44), _p(120, 90, 58), _p(146, 112, 74)],
    "rune": [_p(30, 60, 90), _p(60, 120, 170), _p(120, 190, 235), _p(190, 230, 255), _p(240, 252, 255), _p(255, 255, 255)],
}
BASE = {"cloth": 2, "skin": 2, "wrap": 2, "iron": 2, "fur": 2, "leather": 2, "bone": 3, "gold": 2, "frost": 2, "wood": 2, "rune": 2}
FLIGHT = {"top": 1, "front": 0, "left": 0, "right": -1, "back": -1, "bottom": -1}


def _hash(a, b, s): return ((a * 73856093) ^ (b * 19349663) ^ (s * 83492791)) % 997 / 997.0


def blotch(h, w, seed, cell=4):
    """A smooth low-frequency field in -1..1 (bilinear value noise): organic mottling without per-pixel noise."""
    gh, gw = h // cell + 2, w // cell + 2
    g = np.array([[_hash(i, j, seed) * 2 - 1 for j in range(gw)] for i in range(gh)])
    out = np.zeros((h, w))
    for y in range(h):
        for x in range(w):
            fy, fx = y / cell, x / cell; i, j = int(fy), int(fx); ty, tx = fy - i, fx - j
            ty = ty * ty * (3 - 2 * ty); tx = tx * tx * (3 - 2 * tx)
            out[y, x] = (g[i, j] * (1 - tx) + g[i, j + 1] * tx) * (1 - ty) + (g[i + 1, j] * (1 - tx) + g[i + 1, j + 1] * tx) * ty
    return out


def light(h, w, face):
    """Three vertical steps plus the face's own offset: top third +1, middle 0, bottom third -1."""
    L = np.zeros((h, w), int)
    for y in range(h):
        L[y, :] = (1 if y < h * 0.3 else 0 if y < h * 0.72 else -1) + FLIGHT[face]
    return L


def to_img(idx, kind, alpha=None):
    pal = np.array(PAL[kind]); img = np.ones(idx.shape + (4,)); img[..., :3] = pal[np.clip(idx, 0, len(pal) - 1)]
    if alpha is not None: img[..., 3] = alpha
    return img


def paint(kind, h, w, face, seed, d=0, **kw):
    base = BASE[kind] + d
    idx = base + light(h, w, face)
    bl = blotch(h, w, seed, 4)
    idx = idx + (bl > 0.45).astype(int) - (bl < -0.45).astype(int)                       # smooth patches of wear and grime
    alpha = None
    if kind == "wrap":                                                                  # strips laid on diagonally, a shadow line under each edge
        sw = kw.get("strip", 3)
        for y in range(h):
            for x in range(w):
                q = (x + y + seed % 3) % (sw * 2)
                if q >= sw: idx[y, x] -= 1
                if q == sw or q == 0: idx[y, x] -= 1 if q == sw else 0
    elif kind == "fur":                                                                 # rows of locks: dark root, light tip, each row shifted
        row = 3
        for y in range(h):
            r = y % row; k = y // row
            for x in range(w):
                idx[y, x] += (-1, 0, 1)[r]
                if (x + k) % 3 == 0: idx[y, x] -= 1
    elif kind == "iron":                                                                # one engraved line across a broad plate, two rivets in the light
        if h >= 6 and w >= 5: idx[h // 2, 1:w - 1] -= 1
        if h >= 6 and w >= 6:
            for (y, x) in ((1, 1), (1, w - 2)):
                if y + x < 6: idx[y, x] += 2
    elif kind == "leather":                                                             # a stitched seam along the lower edge
        if h >= 4 and w >= 4:
            for x in range(1, w - 1, 2): idx[h - 2, x] += 1
    elif kind == "bone":                                                                # long streaks down the length, a lit tip
        for x in range(w):
            if _hash(x, 1, seed) > 0.6: idx[:, x] -= 1
    elif kind == "wood":                                                                # grain along the length
        for y in range(h):
            if (y + seed) % 4 == 0: idx[y, :] -= 1
    elif kind == "cloth":
        pass
    if kw.get("hem") and h >= 5:                                                        # ragged hem: see-through teeth along the bottom
        alpha = np.ones((h, w))
        prof = [int(1 + 2 * _hash(x // 2, 3, seed)) for x in range(w)]
        for x in range(w):
            for j in range(prof[x]): alpha[h - 1 - j, x] = 0
    return to_img(idx, "wrap" if kind == "cloth" else kind, alpha)


def skull_face(h, w, seed, glow=True):
    """An 8x8 desiccated face under a helm: brow shadow row, two sunken sockets with one lit pixel, a nose hole, a toothy gap for a mouth."""
    img = paint("skin", h, w, "front", seed)
    pal = PAL["skin"]; dk = pal[0]; mid = pal[1]
    for x in range(w): img[min(2, h - 1), x, :3] = pal[1]
    sx = max(1, w // 4)
    for ex in (1, w - 3):
        for y in (3, 4):
            for x in (ex, ex + 1):
                if 0 <= x < w and y < h: img[y, x, :3] = dk
        if h > 3: img[3, ex + (1 if ex < w // 2 else 0), :3] = PAL["rune"][3]; img[3, ex + (1 if ex < w // 2 else 0), 3] = 2.0   # lit pupil
    if h > 5: img[5, w // 2 - 1:w // 2 + 1, :3] = dk                                   # nose
    if h > 6:
        for x in range(2, w - 2): img[6, x, :3] = PAL["bone"][2 if x % 2 else 3]       # teeth
        img[min(7, h - 1), 2:w - 2, :3] = dk
    return img


def make(f, t, kind, seed=0, d=0, **kw):
    out = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        if kind == "face" and face == "front": out[face] = skull_face(h, w, seed)
        elif kind == "face": out[face] = paint("skin", h, w, face, seed + i)
        else: out[face] = paint(kind, h, w, face, seed * 7 + i, d, **kw)
    return out


def B(f, t, kind, seed=0, tr=(), d=0, **kw):
    return _tag(part(tuple(f), tuple(t), make(f, t, kind, seed, d, **kw), list(tr)))


def rod(p0, p1, sx, sz, kind, seed=0, hint=(0, 0, 1), d=0, **kw):
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    U, V, W = frame(p1 - p0, hint)
    L = max(1, int(math.ceil(np.linalg.norm(p1 - p0) - 1e-4)))
    f = (p0[0] - sx / 2, p0[1], p0[2] - sz / 2); t = (p0[0] + sx / 2, p0[1] + L, p0[2] + sz / 2)
    return _tag(part(f, t, make(f, t, kind, seed, d, **kw), [(tuple(p0), euler(np.column_stack([U, V, W])))]))
