"""Copper Works kit for 3dixel (the Copper Works redesign). Every face is a plan: copper laid in cut-copper courses (brick offset, a seam one
tone down with a lit lip under it), a stepped light map from the upper left, rivets only in the light, verdigris only where water would sit
(the low seams, under rivets). Hue-shifted ramps: copper shadows go to plum, lights to peach. The copper ramp is swapped by STAGE (the
Patina Warden's four weathering stages share one atlas layout: same parts, same order)."""
import math, os, sys
import numpy as np
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(os.path.dirname(HERE), "dwemer_redesign"))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from kit import FACES, face_size, part
import dw
from dw import group, euler, frame  # noqa: F401

def R(*c): return np.array(c, float) / 255

STAGES = [
    R((44, 20, 26), (82, 34, 34), (114, 48, 40), (144, 62, 46), (170, 80, 54), (194, 98, 64), (214, 118, 78), (232, 142, 96), (246, 176, 128), (255, 214, 170)),
    R((40, 24, 28), (76, 44, 42), (104, 64, 54), (130, 84, 66), (152, 102, 78), (170, 120, 92), (184, 138, 106), (198, 158, 122), (216, 184, 148), (234, 212, 182)),
    R((22, 34, 36), (40, 60, 56), (60, 86, 72), (80, 108, 86), (98, 128, 100), (114, 146, 114), (132, 164, 128), (154, 182, 146), (180, 204, 168), (212, 228, 198)),
    R((16, 38, 44), (26, 64, 66), (38, 92, 88), (52, 116, 104), (66, 138, 120), (80, 158, 136), (98, 176, 150), (122, 194, 166), (156, 214, 188), (196, 236, 214)),
]
STAGE = [0]
VERD = R((24, 70, 70), (44, 112, 102), (78, 158, 136), (134, 204, 176))
MATS = {
    "leather": R((26, 14, 12), (44, 24, 18), (64, 36, 24), (84, 50, 32), (104, 64, 40), (124, 80, 50), (144, 98, 62), (166, 120, 78)),
    "coat": R((20, 16, 20), (32, 24, 28), (46, 34, 36), (60, 44, 44), (76, 56, 52), (92, 70, 62), (110, 86, 74)),
    "skin": R((42, 46, 54), (62, 68, 76), (84, 90, 96), (104, 110, 114), (124, 130, 132), (146, 152, 150), (170, 174, 168)),
    "iron": R((20, 18, 24), (34, 32, 40), (52, 50, 60), (74, 72, 82), (98, 96, 106), (128, 126, 136), (164, 162, 170)),
    "stone": R((16, 16, 22), (26, 26, 34), (38, 38, 46), (50, 50, 58), (64, 64, 72), (80, 80, 88), (98, 98, 104)),
    "ceramic": R((70, 56, 54), (110, 92, 84), (150, 132, 116), (186, 170, 150), (214, 202, 182), (236, 228, 210)),
    "wood": R((28, 16, 14), (46, 26, 20), (68, 40, 28), (92, 56, 36), (116, 74, 46), (140, 94, 58)),
    "vine": R((14, 34, 22), (24, 56, 30), (40, 82, 38), (62, 110, 46), (96, 140, 58)),
}
ELEC = R((30, 80, 140), (60, 150, 220), (120, 210, 250), (200, 245, 255), (250, 255, 255))
EMBER = R((122, 42, 10), (204, 86, 22), (250, 146, 36), (255, 204, 92), (255, 246, 190))
EXTRA = {}                                                                  # more painters by name (mg.py adds galena, poles, fur)
BASE = {"top": 1, "front": 0, "back": -1, "right": 0, "left": 0, "bottom": -2}


def hsh(a, b, s):
    return ((a * 73856093) ^ (b * 19349663) ^ (s * 83492791)) % 997 / 997.0


def light(h, w):
    """+1 / 0 / -1 in three hard steps, lit from the upper left."""
    yy, xx = np.mgrid[0:h, 0:w]
    s = xx / max(w - 1, 1) * 0.5 + yy / max(h - 1, 1) * 0.5
    return np.where(s < 0.3, 1, np.where(s < 0.72, 0, -1))


def rgba(idx, ramp, alpha=1.0):
    out = np.ones(idx.shape + (4,)); out[..., :3] = ramp[np.clip(idx, 0, len(ramp) - 1)]; out[..., 3] = alpha
    return out


def copper(h, w, face, seed, pitch=(4, 4), d=0, rivets=True, verd=True, band=None, ramp=None):
    """Cut copper: courses of tiles, seams a tone down with a lit lip below, rivets at some crossings in the light, verdigris in low seams."""
    ramp = STAGES[STAGE[0]] if ramp is None else ramp
    base = 6 + BASE[face] + d
    idx = base + light(h, w)
    px, py = pitch
    if min(h, w) <= 2 and max(h, w) >= 4:                                   # rods: lit edge, ring every 4
        along_y = h >= w
        for y in range(h):
            for x in range(w):
                e, n, k = (x, w, y) if along_y else (y, h, x)
                if n >= 2 and e == 0: idx[y, x] += 1
                if k % 4 == 3: idx[y, x] -= 1
        return rgba(idx, ramp)
    seam = np.zeros((h, w), bool); cross = []
    rows = list(range(py, h - 1, py)) if h > py + 1 else []
    for r in rows: seam[r, :] = True
    bounds = [0] + rows + [h]
    for k in range(len(bounds) - 1):
        ya, yb = bounds[k], bounds[k + 1]; off = (k % 2) * (px // 2)
        for x in range(1, w - 1):
            if w > px + 1 and (x + off + seed) % px == 0:
                seam[ya:yb, x] = True
                if ya in rows: cross.append((ya, x))
    lip = np.zeros_like(seam); lip[1:, :] = seam[:-1, :] & ~seam[1:, :]
    idx[seam] -= 1 if min(h, w) < 8 else 2
    idx[lip] += 1 if min(h, w) >= 8 else 0
    if band is not None and 0 <= band < h - 1:                              # an engraved band: groove, raised ridge
        idx[band, :] -= 2; idx[band + 1, :] += 2
    img = rgba(idx, ramp)
    if rivets:
        for n, (y, x) in enumerate(cross):
            if 0 < y < h - 1 and 0 < x < w - 1 and n % 2 == 0 and (x / w + y / h) < 1.05:
                img[y, x, :3] = ramp[min(9, base + 3)]
                if y + 1 < h: img[y + 1, x, :3] = ramp[max(0, base - 2)]
    if verd and face not in ("top",):
        for y in range(h):
            for x in range(w):
                if seam[y, x] and (x / max(w, 1) + y / max(h, 1)) > 0.9 and hsh(x, y, seed) > 0.85:
                    img[y, x, :3] = VERD[1 + int(hsh(y, x, seed) > 0.7)]
                    if y + 1 < h and hsh(x, y + 1, seed) > 0.5: img[y + 1, x, :3] = VERD[0]
    return img


def oxid(h, w, face, seed, d=0):
    """Fully oxidized crust (the mite): verdigris tiles with raised crystal flecks on purpose (clustered, in the light)."""
    ramp = STAGES[3]; base = 6 + BASE[face] + d
    idx = base + light(h, w)
    for y in range(h):
        for x in range(w):
            if (x + 2 * (y // 3) + seed) % 5 == 0 and y % 3 == 2: idx[y, x] -= 2      # scale seams, offset per row
            if y % 3 == 0 and (x + y + seed) % 5 == 1 and x / max(w, 1) + y / max(h, 1) < 1.1: idx[y, x] += 2
    return rgba(idx, ramp)


def mat(h, w, face, seed, name, d=0):
    ramp = MATS[name]; n = len(ramp)
    base = n - 3 + BASE[face] + d
    idx = base + light(h, w)
    if name == "leather":                                                   # stitching inset one pixel, a crease now and then
        if h >= 5 and w >= 5:
            for x in range(1, w - 1):
                if x % 2: idx[1, x] += 2; idx[h - 2, x] += 1
            for y in range(1, h - 1):
                if y % 2: idx[y, 1] += 2; idx[y, w - 2] += 1
        for y in range(3, h - 2, 5): idx[y, 2:w - 2] -= 1
    elif name == "coat":                                                    # fold lines down the cloth
        for x in range(w):
            if (x + seed) % 3 == 0: idx[:, x] -= 1
        if h >= 4: idx[0, :] += 1
    elif name == "iron":
        if w >= 2: idx[:, 0] += 1; idx[:, -1] -= 1
        for y in range(h):
            if y % 4 == 3: idx[y, :] -= 1
    elif name == "stone":                                                   # deepslate tiles
        for y in range(h):
            for x in range(w):
                if y % 4 == 3 or (x + (y // 4) * 2) % 4 == 0: idx[y, x] -= 2
                elif y % 4 == 0 and (x + y) % 3 == 0: idx[y, x] += 1
    elif name == "ceramic":
        if h >= 2: idx[0, :] += 1; idx[-1, :] -= 1
        for x in range(w):
            if (x + seed) % 4 == 0: idx[:, x] += 1
    elif name == "wood":
        for x in range(w):
            if (x * 3 + seed) % 5 == 0: idx[:, x] -= 2
        for y in range(0, h, 6): idx[y, :] -= 1
    elif name == "skin":
        if h >= 6: idx[h // 3, :] -= 0
    return rgba(idx, ramp)


def glow(h, w, ramp, core=True):
    img = np.ones((h, w, 4)); img[..., 3] = 2.0
    for y in range(h):
        for x in range(w):
            r = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2) / max(1.0, min(h, w) / 2)
            k = 4 if r < 0.4 and core else 3 if r < 0.75 else 2 if r < 1.0 else 1
            img[y, x, :3] = ramp[k]
    return img


def grate(h, w):
    """Furnace grate: iron bars, ember between them (unlit)."""
    img = np.ones((h, w, 4))
    for y in range(h):
        for x in range(w):
            if x % 2 == 0 or y in (0, h - 1):
                img[y, x, :3] = MATS["iron"][4 if x == 0 or y == 0 else 2]
            else:
                img[y, x] = (*EMBER[3 if 0 < y < h - 2 else 1], 2.0)
                if y == h // 2: img[y, x, :3] = EMBER[4]
    return img


def lens(h, w, ramp=ELEC):
    img = glow(h, w, ramp)
    if h >= 2 and w >= 2: img[0, 0] = (*ramp[4], 2.0)
    return img


def make(f, t, m, seed=0, faces=None, **kw):
    out = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        mm = (faces or {}).get(face, m)
        if mm == "copper": out[face] = copper(h, w, face, seed * 7 + i, **kw)
        elif mm == "oxid": out[face] = oxid(h, w, face, seed * 7 + i, kw.get("d", 0))
        elif mm == "elec": out[face] = glow(h, w, ELEC)
        elif mm == "ember": out[face] = glow(h, w, EMBER)
        elif mm == "grate": out[face] = grate(h, w)
        elif mm == "lens": out[face] = lens(h, w)
        elif mm in EXTRA: out[face] = EXTRA[mm](h, w, face, seed * 7 + i, **kw)
        else: out[face] = mat(h, w, face, seed + i, mm, kw.get("d", 0))
    return out


def B(f, t, m, seed=0, tr=(), faces=None, **kw):
    return dw._tag(part(tuple(map(float, f)), tuple(map(float, t)), make(f, t, m, seed, faces, **kw), list(tr)))


def C(O, w, h, img, tr=(), axis="z"):
    """A double-sided card in the xy plane at O (axis z) or the zy plane (axis x, front toward +x)."""
    if axis == "z":
        p = part(tuple(O), (O[0] + w, O[1] + h, O[2]), {"front": img, "back": img[:, ::-1]}, list(tr))
    else:
        p = part(tuple(O), (O[0], O[1] + h, O[2] + w), {"right": img, "left": img[:, ::-1]}, list(tr))
    p["double"] = True
    return dw._tag(p)


def sprite(rows, pal):
    """ASCII sprite: '.' empty, digits index pal; '*' unlit (glow) top tone."""
    h, w = len(rows), len(rows[0]); img = np.zeros((h, w, 4))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c == ".": continue
            if c == "*": img[y, x] = (*pal[-1], 2.0)
            elif c in "abcde": img[y, x] = (*ELEC["abcde".index(c)], 2.0)
            else: img[y, x] = (*pal[int(c)], 1.0)
    return img
