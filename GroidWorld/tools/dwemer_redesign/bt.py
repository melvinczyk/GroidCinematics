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
    """Per-pixel light offset (+1 .. -2): lit upper left, stepped bands whose borders are dithered one pixel wide."""
    out = np.zeros((h, w), int)
    for y in range(h):
        for x in range(w):
            s = (x / max(w - 1, 1) * 0.5 + y / max(h - 1, 1) * 0.5) + 0.0
            out[y, x] = 1 if s < 0.26 else 0 if s < 0.58 else -1 if s < 0.86 else -2
    return out


def plate(h, w, face, seed, pitch=(5, 5), band=False, base=None, rivets=True, patina=True, vcols=None):
    base = (FACE_BASE[face] if base is None else base)
    px, py = pitch
    idx = base + _light(h, w, face)
    seam = np.zeros((h, w), bool); cross = []
    rows = list(range(py, h - 1, py)) if h > py + 1 else []
    bounds = [0] + rows + [h]
    band_rows = None
    if band and h >= 9 and w >= 12:                                  # an engraved meander across the middle of the face
        y0 = (h - 6) // 2; band_rows = (y0, y0 + 6)
        rows = [r for r in rows if not (y0 - py < r < y0 + 6 + py // 2)] + [y0 - 1 if y0 - 1 > 0 else y0, y0 + 6]
        rows = sorted(set(r for r in rows if 0 < r < h - 1))
    for r in rows: seam[r, :] = True
    bounds = [0] + rows + [h]
    for k in range(len(bounds) - 1):
        ya, yb = bounds[k], bounds[k + 1]
        if band_rows and band_rows[0] <= ya < band_rows[1]: continue
        off = (k % 2) * (px // 2) + (seed % 2)
        for x in range(1, w - 1):
            if (vcols is not None and x in vcols) or (vcols is None and w > px + 1 and (x + off) % px == 0 and x > 1 and x < w - 2):
                seam[ya:yb, x] = True
                if ya in rows: cross.append((ya, x))
                if yb in rows: cross.append((yb, x))
    for y in range(h):                                              # lit lip under / right of a seam, shaded lip above / left of it
        for x in range(w):
            if seam[y, x]: continue
            if (y > 0 and seam[y - 1, x]) or (x > 0 and seam[y, x - 1]): idx[y, x] += 1
            elif (y < h - 1 and seam[y + 1, x]) or (x < w - 1 and seam[y, x + 1]): idx[y, x] -= 1
    for k in range(len(bounds) - 1):                                # one sheen dash per plate, high and left
        ya, yb = bounds[k], bounds[k + 1]
        if band_rows and band_rows[0] <= ya < band_rows[1]: continue
        if yb - ya >= 5 and w >= 12:
            for xa in range(1, w - 3, px):
                if not seam[ya + 2, xa] and not seam[ya + 2, min(xa + 1, w - 1)]:
                    idx[ya + 2, xa:xa + 2] += 1
    base_seam = max(1, base - 3)
    idx[seam] = base_seam
    if band_rows:
        y0 = band_rows[0]
        for j in range(6):
            for x in range(1, w - 1):
                if MEANDER[j][(x - 1) % 6] == "1":
                    idx[y0 + j, x] = base_seam + 1
                    if y0 + j + 1 < h and MEANDER[(j + 1) % 6][(x - 1) % 6] == "0": idx[y0 + j + 1, x] = max(idx[y0 + j + 1, x], base + 1)
    img = ramp_img(np.clip(idx, 0, 9), RAMP)
    if rivets and w >= 12 and h >= 5:                                  # a row of bolts along both long edges, every third pixel, never on a seam
        for y in (1, h - 2):
            for x in range(2, w - 2, 3):
                if not seam[y, x]:
                    img[y, x, :3] = RAMP[min(9, base + 3)]
                    if y + 1 < h and x + 1 < w and not seam[y + 1, x + 1] and y == 1: img[y + 1, x + 1, :3] = RAMP[max(0, base - 3)]
    if rivets:
        for (y, x) in cross:
            if 0 < y < h - 1 and 0 < x < w - 1:
                img[y, x, :3] = RAMP[min(9, base + 3)]
                if y + 1 < h and x + 1 < w and not seam[y + 1, x + 1]: img[y + 1, x + 1, :3] = RAMP[max(0, base - 3)]
    if patina and face not in ("top", "bottom") and h >= 10:       # verdigris drips from the low seams
        for (y, x) in cross:
            if y > h * 0.55 and hsh(x, y, seed) > 0.35:
                for j in range(1, 3 + int(hsh(y, x, seed) * 2)):
                    if y + j < h and seam[y + j, x]: img[y + j, x, :3] = VERD[1 + (j == 1)]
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
