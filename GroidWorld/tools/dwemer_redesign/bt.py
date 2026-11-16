"""Structured Dwemer brass textures (v3). Every face is a plan, not noise: riveted plates laid in courses (brick offset), engraved seams with a lit lip
under them, a stepped diagonal light map from the upper left, one sheen dash per plate, verdigris only where water would run (the low seams),
an optional engraved meander band. Palette: Mebahel's brass ramp (dw.RAMP) plus his steel and verdigris."""
import math
import numpy as np
from dw import RAMP, STEEL, VERD, FACE_BASE, lens, ramp_img, hsh
from kit import FACES, face_size

MEANDER = ["111110", "100010", "101110", "101000", "101111", "100001"]   # a stepped Dwemer key, 6 x 6, 1 = groove
BAYER = np.array([[0, 2], [3, 1]]) / 4.0


def _light(h, w, face):
    """Light offset +1 / 0 / -1: lit upper left, three hard steps (no dither, no deep shadows: the skill keeps contrast to one tone)."""
    out = np.zeros((h, w), int)
    for y in range(h):
        for x in range(w):
            s = x / max(w - 1, 1) * 0.5 + y / max(h - 1, 1) * 0.5
            out[y, x] = 1 if s < 0.3 else 0 if s < 0.7 else -1
    return out


def plate(h, w, face, seed, pitch=(5, 5), band=False, base=None, rivets=True, patina=False, vcols=None):
    """Calm plate: three light steps, seams one tone darker on a plan (courses with brick offset), a rivet at some seam crossings only in the light."""
    base = (FACE_BASE[face] if base is None else base)
    px, py = pitch
    idx = base + _light(h, w, face)
    thin = min(h, w) <= 3 and max(h, w) >= 6
    if thin:                                         # rods and spokes: lit edge, shaded edge, a ring groove every fourth unit along the length
        along_y = h >= w
        for y in range(h):
            for x in range(w):
                e = x if along_y else y; n = w if along_y else h; d = y if along_y else x
                if n >= 2 and e == 0: idx[y, x] += 1
                elif n >= 2 and e == n - 1: idx[y, x] -= 1
                if d % 4 == 3: idx[y, x] -= 1
        return ramp_img(np.clip(idx, 0, 9), RAMP)
    seam = np.zeros((h, w), bool); cross = []
    rows = list(range(py, h - 1, py)) if h > py + 1 else []
    for r in rows: seam[r, :] = True
    bounds = [0] + rows + [h]
    for k in range(len(bounds) - 1):
        ya, yb = bounds[k], bounds[k + 1]
        off = (k % 2) * (px // 2)
        for x in range(2, w - 2):
            if (vcols is not None and x in vcols) or (vcols is None and w > px + 1 and (x + off) % px == 0):
                seam[ya:yb, x] = True
                if ya in rows: cross.append((ya, x))
                if yb in rows: cross.append((yb, x))
    idx[seam] -= 2 if base > 3 else 1
    img = ramp_img(np.clip(idx, 0, 9), RAMP)
    if rivets:
        for n, (y, x) in enumerate(cross):
            if 0 < y < h - 1 and 0 < x < w - 1 and n % 2 == 0 and (x / w + y / h) < 1.0:
                img[y, x, :3] = RAMP[min(9, base + 2)]
    return img


def steel(h, w, face, seed):
    """Brushed steel rod/piston: a lit left edge, a shaded right edge, rings every 4 rows with a lit lip, bolt head at the end."""
    n = len(STEEL) - 1; b = n - 2 + (1 if face == "top" else 0) - (2 if face == "bottom" else 0)
    idx = np.full((h, w), b, int)
    for y in range(h):
        if y % 4 == 3: idx[y, :] -= 2
        elif y % 4 == 0 and y > 0: idx[y, :] += 1
    if w >= 2: idx[:, 0] += 1; idx[:, -1] -= 1
    if w >= 4: idx[:, 1] += 1 if h > 3 else 0
    if h >= 3 and w >= 3: idx[0, :] = max(0, b - 2); idx[0, w // 2] = n
    return ramp_img(np.clip(idx, 0, n), STEEL)


def make(f, t, role, seed=0, pitch=(5, 5), band=False, base_d=0, vcols=None):
    out = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        if role == "lens": out[face] = lens(h, w)
        elif role == "steel": out[face] = steel(h, w, face, seed + i)
        else: out[face] = plate(h, w, face, seed * 7 + i, pitch, band, FACE_BASE[face] + base_d, vcols=(vcols if face in ('top', 'bottom', 'front', 'back') else None))
    return out
