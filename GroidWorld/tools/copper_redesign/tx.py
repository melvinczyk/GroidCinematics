"""Toxic Caves kit (on top of cu.py/mg.py): rusted drum steel (plates, rivets, rust runs down from seams), hazmat suit cloth (yellow, folds,
grime at hems), black rubber, radrock (dark green-grey rock with glinting crystal), sickly hide (veins toward the boils), olive chitin (bands),
waste glow (acid green) and translucent gel."""
import os, sys
T = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, T)
import numpy as np
import cu
from mg import *  # noqa: F401,F403
from st import cobble

RUST = R((24, 12, 14), (44, 20, 18), (66, 30, 22), (88, 40, 26), (110, 52, 30), (132, 66, 36), (150, 82, 44), (168, 100, 56), (186, 122, 74), (206, 150, 100))
SUIT = R((60, 34, 10), (104, 62, 14), (150, 96, 18), (192, 134, 26), (222, 168, 40), (242, 198, 70), (252, 224, 120))
RUBBER = R((10, 12, 14), (20, 22, 26), (32, 34, 40), (46, 50, 56), (62, 68, 74), (84, 90, 96))
RAD = R((14, 20, 16), (24, 32, 26), (36, 46, 36), (50, 62, 48), (66, 80, 60), (84, 100, 74), (104, 120, 90), (128, 142, 108))
HIDE = R((54, 26, 34), (88, 46, 52), (120, 70, 70), (150, 98, 90), (176, 126, 110), (198, 154, 132), (218, 184, 160))
CHIT = R((16, 18, 10), (28, 32, 16), (42, 48, 22), (58, 66, 30), (76, 86, 38), (98, 108, 50), (124, 132, 66))
WASTE = R((30, 90, 20), (60, 160, 30), (110, 220, 50), (180, 250, 110), (230, 255, 190))
HAZ = R((30, 26, 10), (230, 190, 30))


def _ramped(ramp, h, w, face, d, top=None):
    n = len(ramp); base = (n - 3 if top is None else top) + BASE[face] + d
    return base + light(h, w), n


def rust(h, w, face, seed, d=0, pitch=(5, 4), stripe=None, **_):
    """Drum steel: plates and rivets (the copper painter on a rust ramp), runs of rust down from the seams, a hazard band if asked."""
    img = copper(h, w, face, seed, pitch=pitch, d=d, rivets=True, verd=False, ramp=RUST)
    for x in range(w):
        if hsh(x, 3, seed) > 0.72:
            for y in range(int(hsh(x, 5, seed) * h * 0.6), h):
                if hsh(x, y, seed) > 0.35: img[y, x, :3] = RUST[max(0, 3 + BASE[face] + d - (y % 2))]
    if stripe is not None and face not in ("top", "bottom"):
        for y in range(stripe, min(h, stripe + 2)):
            for x in range(w): img[y, x, :3] = HAZ[(x + y) // 2 % 2] * (0.8 + 0.2 * (BASE[face] + 1) / 2)
    return img


def suit(h, w, face, seed, d=0, **_):
    idx, n = _ramped(SUIT, h, w, face, d)
    for x in range(w):
        if (x + seed) % 4 == 0: idx[:, x] -= 1
    if h >= 4: idx[-1, :] -= 2; idx[-2, ::2] -= 1                      # grime at the hem
    return rgba(np.clip(idx, 0, n - 1), SUIT)


def rubber(h, w, face, seed, d=0, **_):
    idx, n = _ramped(RUBBER, h, w, face, d)
    for y in range(0, h, 2): idx[y, :] += (1 if face != "bottom" else 0) * (y % 4 == 0)
    return rgba(np.clip(idx, 0, n - 1), RUBBER)


def radrock(h, w, face, seed, d=0, glint=True, **_):
    """Radrock: big blocks (the brick painter's courses on the rad ramp, one tone of contrast), a few crystal veins of waste on big faces only."""
    img = copper(h, w, face, seed, pitch=(5, 4), d=d - 1, rivets=False, verd=False, ramp=np.concatenate([RAD, RAD[-1:], RAD[-1:]]))
    if glint and min(h, w) >= 6:
        x = 1 + int(hsh(seed, 2, 2) * (w - 3)); y = 1 + int(hsh(seed, 4, 4) * (h - 3))
        for k in range(3):
            if 0 <= y + k < h and 0 <= x + k // 2 < w: img[y + k, x + k // 2] = (*WASTE[2 + (k == 0)], 2.0)
    return img


def hide(h, w, face, seed, d=0, **_):
    idx, n = _ramped(HIDE, h, w, face, d)
    for y in range(2, h, 4): idx[y, :] -= 1                              # folds of skin, one tone
    img = rgba(np.clip(idx, 0, n - 1), HIDE)
    if min(h, w) >= 6:                                                  # one vein, stepping down a face
        x = 1 + int(hsh(seed, 1, 3) * (w - 2))
        for y in range(1, h - 1):
            img[y, x, :3] = HIDE[2]; x += (1 if hsh(x, y, seed) > 0.6 else 0) if x < w - 2 else 0
    return img


def chitin(h, w, face, seed, d=0, **_):
    idx, n = _ramped(CHIT, h, w, face, d)
    for y in range(h):
        if y % 3 == 2: idx[y, :] -= 1
        if y % 3 == 0: idx[y, ::2] += 1
    return rgba(np.clip(idx, 0, n - 1), CHIT)


def gel(h, w, face, seed, d=0, **_):
    img = np.zeros((h, w, 4)); L = light(h, w)
    for y in range(h):
        for x in range(w):
            k = 2 + L[y, x]
            img[y, x] = (*WASTE[int(np.clip(k, 0, 4))], 0.7)
    if face != "bottom": img[0, :, 3] = 0.85; img[:, 0, 3] = 0.85
    if h > 2 and w > 2: img[1, 1] = (*WASTE[4], 0.95)
    return img


cu.EXTRA.update({"rust": rust, "suit": suit, "rubber": rubber, "radrock": radrock, "hide": hide, "chitin": chitin, "gel": gel,
                 "waste": lambda h, w, face, seed, **_: glow(h, w, WASTE)})


SLICK = R((10, 18, 12), (16, 30, 18), (24, 44, 24), (34, 60, 30), (48, 80, 40), (70, 108, 54), (110, 150, 80))
RATFUR = R((24, 18, 18), (38, 30, 28), (54, 44, 40), (72, 60, 52), (92, 78, 66), (114, 98, 82), (138, 122, 102))
PINK = R((90, 50, 56), (130, 76, 80), (170, 108, 106), (200, 140, 130))


def slick(h, w, face, seed, d=0, **_):
    """Leech skin: dark wet green, a glossy streak in the light, ring folds every two rows, a few lit waste spots on big faces."""
    idx, n = _ramped(SLICK, h, w, face, d, top=3)
    for y in range(h):
        if y % 2 == 1: idx[y, :] -= 1
    if face != "bottom" and h >= 3 and w >= 3: idx[1, 1:max(2, w // 2)] += 2
    img = rgba(np.clip(idx, 0, n - 1), SLICK)
    if min(h, w) >= 4 and face in ("top", "right", "left"):
        y, x = 1 + int(hsh(seed, 0, 1) * (h - 2)), 1 + int(hsh(seed, 0, 2) * (w - 2)); img[y, x] = (*WASTE[1], 2.0)
    return img


def ratfur(h, w, face, seed, d=0, **_):
    idx, n = _ramped(RATFUR, h, w, face, d)
    for y in range(h):
        for x in range(w):
            k = (y + (x // 2) * 2 + seed) % 4
            if k == 3: idx[y, x] -= 1
    return rgba(np.clip(idx, 0, n - 1), RATFUR)


cu.EXTRA.update({"slick": slick, "ratfur": ratfur})
