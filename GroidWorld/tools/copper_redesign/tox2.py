"""Toxic Caves kit, second pass (after the owner turned down the first: "too contrasty", "bland"). Painted the 3dixel examples' way: a face
light (top lit, sides darkening downward, a little noise), detail added as small offsets (folds, domes, crust bands) and mapped through a tight
twelve-tone ramp with light_tone, so neighbouring tones are close and nothing is one flat block. Palettes after Alex's Caves' toxic mobs:
dark olive-khaki (Tremorzilla), moss (Gammaroach), sludge brown (Radgill); acid green only as accents (#0c9800 to #72de28), unlit."""
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cu
from mg import *  # noqa: F401,F403
from kit import light_tone, noise_field, _domed, encrusted_shell


def ramp(*stops, n=12):
    c = np.array([R(s)[0] if not isinstance(s, np.ndarray) else s for s in stops])
    xs = np.linspace(0, len(c) - 1, n)
    return np.array([c[int(np.floor(x))] * (1 - (x % 1)) + c[min(len(c) - 1, int(np.floor(x)) + 1)] * (x % 1) for x in xs])


OLIVE = ramp((16, 17, 12), (38, 39, 26), (63, 55, 33), (87, 77, 47), (122, 112, 70), (150, 140, 92))
MOSS = ramp((12, 14, 9), (30, 34, 22), (46, 54, 30), (64, 74, 36), (84, 96, 46), (108, 120, 66))
SLUDGE = ramp((16, 12, 10), (34, 26, 25), (52, 38, 35), (72, 54, 46), (98, 76, 60), (128, 104, 82))
SULF = ramp((70, 52, 8), (150, 118, 14), (214, 180, 30), (240, 222, 90), (255, 248, 190), n=6)
ACID = ramp((6, 50, 4), (12, 152, 0), (60, 196, 28), (114, 222, 40), (190, 245, 120), (236, 255, 200), n=6)
BONE = ramp((60, 52, 40), (110, 100, 78), (160, 150, 120), (206, 198, 170), (234, 230, 210), n=6)


def face_light(face, h, w, seed, top=1.0, low=0.3):
    r = np.arange(h)[:, None] / max(h - 1, 1); c = np.arange(w)[None, :] / max(w - 1, 1)
    if face == "top": L = np.full((h, w), top) - 0.08 * (1 - r)
    elif face == "bottom": L = np.full((h, w), low * 0.6)
    else:
        L = top - (top - low) * r
        L = L + {"right": 0.06 * (1 - c) - 0.05, "left": 0.06 * c + 0.03, "back": -0.08}.get(face, 0)
        L = np.broadcast_to(L, (h, w)).copy()
    return np.clip(L + 0.1 * (noise_field(h, w, seed, 6) - 0.5), 0, 1)


def folds(h, w, seed, vertical=False, gap=(2, 4), seg=(6, 16), wob=0.6):
    if vertical: return folds(w, h, seed, False, gap, seg, wob).T
    rng = np.random.default_rng(seed); d = np.zeros((h, w)); y = rng.uniform(0.5, gap[0])
    while y < h:
        x0 = int(rng.integers(-3, max(1, w // 2))); x1 = x0 + int(rng.integers(seg[0], seg[1] + 1)); ph = rng.uniform(0, 6.28)
        for x in range(max(0, x0), min(w, x1)):
            yy = int(round(y + wob * np.sin(x * 0.55 + ph)))
            if 0 <= yy < h: d[yy, x] = -2.0
            if 0 <= yy - 1 < h and d[yy - 1, x] > -1: d[yy - 1, x] = 0.9
        y += rng.uniform(*gap)
    return d


def tone(face, h, w, seed, pal, fold=None, pebble=0.3, top=1.0, low=0.3, crust=False):
    L = face_light(face, h, w, seed, top, low); det = np.zeros((h, w))
    if fold is not None: det += folds(h, w, seed + 7, fold == "v")
    if pebble and h > 2 and w > 2: det += pebble * np.clip(_domed(h, w, seed + 3, 3.3, 0.9, L), -1.5, 1.5)
    if crust and h > 3 and w > 3:
        ys, xs = np.mgrid[0:h, 0:w]; k = (xs * 0.6 + ys + (noise_field(h, w, seed + 3, 6) - 0.5) * 3).astype(int) % 5
        det += np.where(k == 0, 1.2, np.where(k == 4, -1.6, 0))
    return rgba(light_tone(L, det, len(pal)), pal)


def painter(pal, **kw):
    def p(h, w, face, seed, d=0, **_):
        top = kw.get("top", 1.0) + 0.1 * d
        return tone(face, h, w, seed, pal, fold=kw.get("fold") if face != "top" else None, pebble=kw.get("pebble", 0.3), top=top,
                    low=kw.get("low", 0.3), crust=kw.get("crust", False))
    return p


cu.EXTRA.update({"olive": painter(OLIVE, fold="h"), "oshell": painter(OLIVE, crust=True, pebble=0.2), "tmoss": painter(MOSS, pebble=0.4),
                 "mshell": painter(MOSS, crust=True, pebble=0.15), "sludge": painter(SLUDGE, fold="h", pebble=0.35),
                 "sludgev": painter(SLUDGE, fold="v", pebble=0.35), "acid": lambda h, w, face, seed, **_: glow(h, w, ACID),
                 "sulf": lambda h, w, face, seed, **_: glow(h, w, SULF), "bone": painter(BONE, pebble=0.0, low=0.45)})


def crystal(h, pal=ACID, w=None):
    """A crystal shard card: a chevron spike, its two lightest tones unlit, a lit edge on the left, dark root."""
    w = w or max(3, h // 2 + 1)
    img = np.zeros((h, w, 4)); c = (w - 1) / 2
    for y in range(h):
        half = (y / max(h - 1, 1)) * (w / 2)
        for x in range(w):
            if abs(x - c) <= half + 0.01 or (y == 0 and abs(x - c) < 0.6):
                k = 4 if x < c else 3 if x == round(c) else 2
                if y > h * 0.75: k -= 1
                img[y, x] = (*pal[k], 2.0 if k >= 3 else 1.0)
    return img


def eye_glow(img, pts, pal=ACID):
    for (y, x) in pts: img[y, x] = (*pal[4], 2.0)
    return img
