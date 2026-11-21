"""Stone Labyrinth kit (on top of cu.py/mg.py): stone bricks in courses with cracks and moss where damp sits (low seams, top edges), round
cobble, moss, smooth temple stone with a border, and the Temple of Duality's two lights (lumen: warm gold; umbra: violet). Registered as
cu.EXTRA painters."""
import numpy as np
import cu
from mg import *  # noqa: F401,F403

STONE = R((22, 22, 30), (36, 36, 44), (52, 52, 60), (68, 68, 74), (86, 86, 90), (104, 104, 106), (124, 123, 120), (146, 144, 138),
          (170, 167, 158), (198, 194, 182))
MOSS = R((18, 34, 20), (30, 54, 26), (46, 78, 32), (68, 104, 40), (96, 130, 52), (134, 158, 70))
LUMEN = R((120, 70, 20), (200, 130, 40), (244, 190, 80), (255, 230, 150), (255, 250, 220))
UMBRA = R((40, 16, 70), (80, 34, 130), (130, 70, 200), (180, 130, 240), (230, 200, 255))
WOOD = cu.MATS["wood"]


def mossify(img, face, seed, amount=0.25):
    """Moss where damp sits: on top faces in clumps, on sides along the top edge and in the low seams; tones follow the light map."""
    h, w = img.shape[:2]; L = light(h, w)
    for y in range(h):
        for x in range(w):
            r = hsh(x, y, seed)
            if face == "top": hit = r < amount * 1.6
            elif face == "bottom": hit = False
            else: hit = (y == 0 and r < amount * 2.2) or (y == 1 and r < amount * 0.8) or (y > h * 0.6 and r < amount * 0.35)
            if hit: img[y, x, :3] = MOSS[int(np.clip(3 + L[y, x] + (r > amount * 0.8), 0, 5))]
    return img


def brick(h, w, face, seed, pitch=(6, 3), d=0, moss=0.2, band=None, **_):
    """Stone bricks: courses, seams a tone down, a crack now and then (a stepped dark line), moss where damp sits."""
    img = copper(h, w, face, seed, pitch=pitch, d=d, rivets=False, verd=False, band=band, ramp=STONE)
    if min(h, w) >= 5 and hsh(seed, 7, 3) > 0.5:
        x = 1 + int(hsh(seed, 1, 1) * (w - 2)); y = 0
        while y < h - 1 and 0 < x < w - 1:
            img[y, x, :3] = STONE[max(0, 4 + BASE[face] + d - 2)]
            y += 1; x += 1 if hsh(x, y, seed) > 0.5 else 0
            if y > h * 0.6: break
    return mossify(img, face, seed, moss) if moss else img


def cobble(h, w, face, seed, d=0, moss=0.15, **_):
    """Cobble: rounded stones (lit upper-left, dark lower-right rim) set in dark mortar."""
    base = 5 + BASE[face] + d; L = light(h, w)
    idx = np.full((h, w), base - 2)
    for cy in range(-1, h + 2, 3):
        for cx in range(-1 + (cy // 3) % 2 * 2, w + 2, 4):
            for y in range(cy, cy + 3):
                for x in range(cx, cx + 3):
                    if 0 <= y < h and 0 <= x < w and not (y == cy + 2 and x == cx + 2):
                        idx[y, x] = base + (1 if (y == cy and x < cx + 2) else -1 if (y == cy + 2 or x == cx + 2) else 0) + int(hsh(cx, cy, seed) > 0.7)
    img = rgba(np.clip(idx + L, 0, 9), STONE)
    return mossify(img, face, seed, moss) if moss else img


def moss(h, w, face, seed, d=0, **_):
    base = 3 + BASE[face] + d; idx = base + light(h, w)
    for y in range(h):
        for x in range(w):
            if (x + 2 * y + seed) % 5 == 0: idx[y, x] -= 1
            elif (x * 3 + y + seed) % 7 == 0: idx[y, x] += 1
    return rgba(np.clip(idx, 0, 5), MOSS)


def temple(h, w, face, seed, d=0, **_):
    """Smooth temple stone: one lit border line inside the edge, a dark line inside that (a frieze), quiet middle."""
    base = 7 + BASE[face] + d; idx = base + light(h, w)
    if min(h, w) >= 5:
        idx[1, 1:w - 1] += 1; idx[1:h - 1, 1] += 1; idx[h - 2, 1:w - 1] -= 1; idx[1:h - 1, w - 2] -= 1
    return rgba(np.clip(idx, 0, 9), STONE)


cu.EXTRA.update({"brick": brick, "cobble": cobble, "moss": moss, "temple": temple,
                 "lumen": lambda h, w, face, seed, **_: glow(h, w, LUMEN), "umbra": lambda h, w, face, seed, **_: glow(h, w, UMBRA)})


def eyes(img, row, xs, ramp):
    for x in xs: img[row, x] = (*ramp[3], 2.0)
    return img
