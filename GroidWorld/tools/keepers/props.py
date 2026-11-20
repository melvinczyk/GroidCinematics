"""Keeper attack props (docs/delve/KEEPERS.md, "Props"): the 3D things the Dungeon Guardians' signature attacks raise, throw or plant, one small
geo + painted texture per kind, built with the 3dixel kit (cubes, crossed cards, hand-painted tones) and exported for `KeeperProp`.

  python tools/keepers/props.py <kind|all> [--preview]    run from GroidWorld/

Writes assets/groidcinematics/geo/keeper/<kind>.geo.json + textures/entity/keeper/<kind>.png (+ _glowmask.png) and, with --preview, a
three-view sheet in docs/delve/keepers/props/<kind>.png. Units are 1/16 block, ground at y = 0, centred on x = z = 0.
Tones are index ramps dark -> light; alpha 2 marks a glowing texel (it goes to the glowmask)."""
import math, os, sys
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
sys.path.insert(0, os.path.join(ROOT, "tools", "3dixel_toxic", "src"))
from kit import hexc, part  # noqa: E402
import render  # noqa: E402
import export_geo  # noqa: E402

RES = os.path.join(ROOT, "src", "main", "resources", "assets", "groidcinematics")
PREV = os.path.join(ROOT, "docs", "delve", "keepers", "props")


def P(*h):
    return [hexc(x) for x in h]


# ---- ramps (dark -> light, hue shifts toward blue in shadow, warm in light) ----
ICE = P("#1d3a63", "#2a5a8f", "#3f86bd", "#65b2dc", "#96d6ee", "#c6f0fa", "#eefcff")
BONE = P("#2b2430", "#4d4147", "#74665c", "#a09078", "#c9b894", "#e6dcbd", "#f8f1da")
SOIL = P("#1c1a22", "#2c2a33", "#403c44", "#58525a", "#766f72")
MOLTEN = P("#3a1410", "#7a2410", "#c04a10", "#f08418", "#ffb844", "#ffe08a", "#fff6cc")
CRUST = P("#1c1416", "#2c1e1e", "#43302a", "#5e463a")
COPPER = P("#2a1a1c", "#52302a", "#7f4a34", "#b0673e", "#d88a54", "#f2b27a")
VERDI = P("#14312f", "#1f5148", "#2f7a66", "#4ba58a", "#7ad2ae", "#b5f0d4")
BRASS = P("#2a2014", "#4e3a1c", "#7c5e26", "#aa8636", "#d2ae52", "#f1d684", "#fff3b8")
SAND = P("#4a3a2c", "#7a6444", "#a68a58", "#cdb078", "#e6cf98", "#f6e6b8")
GOLD = P("#5a3a10", "#946416", "#cf9a22", "#f2c84a", "#fff0a0")
STONE = P("#1f2428", "#333c3c", "#4c5650", "#68746a", "#8a968a", "#aab4a8")
MOSS = P("#1c3318", "#2c5524", "#43803a", "#68ac52", "#98d078")
LEAD = P("#16181f", "#262a38", "#3c4254", "#575f74", "#7a8398", "#a2abbd")
RED = P("#3a0e18", "#74182c", "#b4263c", "#e0425a", "#ff8a9a")
BLUE = P("#0e1c46", "#1a3a8a", "#2c62d0", "#5a92ff", "#a8c8ff")
SCULK = P("#05161c", "#0a2a30", "#0f4448", "#16686a", "#22a0a0", "#58e0d0", "#b8fff0")
CANDLE = P("#241f2e", "#3e3748", "#625a6e", "#8f8798", "#bdb6c0", "#e8e4e2")
SOUL = P("#0a3a48", "#12708a", "#22b0c8", "#62e0ee", "#b8faff", "#f0ffff")
BRONZE = P("#2a1810", "#523018", "#7c4c20", "#aa7030", "#d49a46", "#f2c874")
FIRE = P("#7a1408", "#c8380c", "#f07a14", "#ffb02c", "#ffe27a", "#fffbd0")

# face light: top lit, front/left lit, right/back dark, bottom darkest
FACE_LIGHT = {"top": 1, "front": 0, "left": 0, "right": -1, "back": -1, "bottom": -2}


def rgba(idx, pal, glow_from=None, alpha=None):
    idx = np.clip(idx, 0, len(pal) - 1)
    img = np.concatenate([np.array(pal)[idx], np.ones(idx.shape + (1,))], -1)
    if glow_from is not None:
        img[..., 3] = np.where(idx >= glow_from, 2.0, 1.0)
    if alpha is not None:
        img[..., 3] = np.where(alpha, img[..., 3], 0.0)
    return img


def hash2(y, x, s=0):
    return ((y * 73856093) ^ (x * 19349663) ^ (s * 83492791)) & 0xFFFF


# ---------------------------------------------------------------- face painters: (h, w, face) -> tone index array


def strata(h, w, face, n, seed=0, band=5, step=2):
    """Layered rock: bands that step by one tone, offset every band by a broken seam."""
    y, x = np.mgrid[0:h, 0:w]
    k = (y + (x // max(3, w // 3)) * step + seed) // band
    wob = np.where(((y + (x // 3) * step + seed) % band == 0), -1, 0)
    base = n // 2 + FACE_LIGHT[face] + wob + np.where(k % 2 == 0, 0, 1)
    if face in ("front", "left", "back", "right"):
        base = base - (y * 2 // max(h, 1)) + 1                                  # darker toward the foot
    base = base + np.where(x == 0, 1, 0) * (face in ("front", "left"))          # lit corner
    return base


def plates(h, w, face, n, pw=6, ph=5, seed=0):
    """Riveted plates: rectangles with a dark seam, a lit top-left edge, a rivet in each corner."""
    y, x = np.mgrid[0:h, 0:w]
    row = y // ph
    xo = x + (row % 2) * (pw // 2)
    px, py = xo % pw, y % ph
    base = np.full((h, w), n // 2 + FACE_LIGHT[face])
    base = np.where(py == 0, base + 1, base)
    base = np.where(px == 0, base + 1, base)
    base = np.where(py == ph - 1, base - 1, base)
    base = np.where(px == pw - 1, base - 1, base)
    rivet = ((px == 1) & (py == 1))
    return np.where(rivet, base + 2, base) + ((row * 7 + (xo // pw) * 3 + seed) % 3 == 0)


def ridge(h, w, face, n, base=None):
    y, x = np.mgrid[0:h, 0:w]
    b = (n // 2 if base is None else base) + FACE_LIGHT[face]
    return np.where(x == 0, b + 1, np.where(x == w - 1, b - 1, b)) - (y * 2 // max(h, 1)) * (face in ("front", "left", "back", "right"))


def faces(f, t, pal, fn, glow_from=None, **kw):
    tex = {}
    for face in ("front", "back", "right", "left", "top", "bottom"):
        d = np.subtract(t, f)
        w, h = {"front": (d[0], d[1]), "back": (d[0], d[1]), "right": (d[2], d[1]), "left": (d[2], d[1]), "top": (d[0], d[2]), "bottom": (d[0], d[2])}[face]
        w, h = max(1, round(w)), max(1, round(h))
        tex[face] = rgba(fn(h, w, face, len(pal), **kw), pal, glow_from)
    return tex


def cube(f, t, pal, fn=strata, tr=(), glow_from=None, **kw):
    return dict(part(tuple(f), tuple(t), faces(f, t, pal, fn, glow_from, **kw), tr), bone="root")


def rotated(f, t, pal, fn, rot, pivot=None, **kw):
    """A cube turned about its own centre (or `pivot`)."""
    c = pivot if pivot is not None else tuple((np.array(f) + np.array(t)) / 2)
    return cube(f, t, pal, fn, tr=[(c, rot)], **kw)


# ---------------------------------------------------------------- cards (zero-thickness planes, drawn from both sides)


def spans(h, w, tip=1, drift=0.0, bulge=0.0, foot=0):
    """Row spans top -> bottom for a pointed shape: full width at the foot narrowing to `tip` wide at the top, drifting sideways `drift`
    pixels over the height and swelling by `bulge` in the middle."""
    out = []
    c = (w - 1) / 2
    for r in range(h):
        u = 1 - r / max(h - 1, 1)                                               # 0 at the top, 1 at the foot
        half = (tip / 2) + (w / 2 - tip / 2) * (u ** 1.15) + bulge * math.sin(u * math.pi)
        cc = c + drift * (1 - u) * (1 - u)
        a = int(round(cc - half + 0.5)); b = int(round(cc + half - 0.5))
        out.append((max(0, a), min(w - 1, max(a, b))))
    return out


def card_tex(rows, w, pal, glow_from=None, facets=7, flip=False, tone_shift=0):
    """A pointed sprite lit from the left: light edge, facets that step in bands, a dark right flank, lit tip."""
    h = len(rows)
    idx = np.zeros((h, w), int)
    al = np.zeros((h, w), bool)
    n = len(pal)
    for r, (a, b) in enumerate(rows):
        for c in range(a, b + 1):
            tt = (c - a) / max(b - a, 1)
            v = n - 3 - int(tt * 3.4)                                           # left light -> right dark
            band = (r + (c - a) * 2) // facets
            v += (band % 3 == 1) - (band % 5 == 3)
            if c == a:
                v += 2
            elif c == b:
                v -= 1
            v += tone_shift + (1 if r < 3 else 0)                               # a lit tip
            idx[r, c] = v
            al[r, c] = True
    img = rgba(idx, pal, glow_from, al)
    return img[:, ::-1] if flip else img


def card(rows, w, pal, base_y, yaw=0, lean=(0, 0), z=0, glow_from=None, facets=7, flip=False, tone_shift=0, ox=0, oz=0):
    """A card standing on y = base_y, `w` wide, as tall as `rows`, turned `yaw` degrees about y and leaning `lean` = (about x, about z)."""
    h = len(rows)
    img = card_tex(rows, w, pal, glow_from, facets, flip, tone_shift)
    back = img[:, ::-1]
    f = (ox - w / 2, base_y, oz); t = (ox + w / 2, base_y + h, oz)
    pv = (ox, base_y, oz)
    tr = []
    if lean[0] or lean[1]:
        tr.append((pv, (lean[0], 0, lean[1])))
    if yaw:
        tr.append((pv, (0, yaw, 0)))
    p = part(f, t, {"front": img, "back": back}, tr)
    p["bone"] = "root"
    return p


def crossed(rows, w, pal, base_y=0, yaw=0, lean=(0, 0), **kw):
    """Two cards at right angles: a point that reads from every side (3dixel rule: every sharp thing is a card)."""
    kw2 = dict(kw)
    kw2["tone_shift"] = kw.get("tone_shift", 0) - 1
    a = card(rows, w, pal, base_y, yaw, lean, **kw)
    b = card(rows, w, pal, base_y, yaw + 90, lean, **kw2)
    return [a, b]


# ---------------------------------------------------------------- props


def ice_spike():
    """Frozen: a spire of glacial ice thrust out of the floor, a cluster of leaning shards and snow-capped chunks at its foot."""
    out = []
    out += crossed(spans(60, 15, 1, 2, 1), 15, ICE, 0, yaw=20, glow_from=5, facets=6)
    for i, (yaw, lean, h, w) in enumerate(((0, 24, 34, 9), (72, -26, 28, 8), (140, 28, 38, 10), (215, -22, 30, 8), (290, 26, 26, 8))):
        out += crossed(spans(h, w, 1, -1.5 if i % 2 else 1.5, 0), w, ICE, 0, yaw=yaw + 8, lean=(0, lean), ox=0, glow_from=5, facets=5 + i % 3, tone_shift=-(i % 2))
    for i, (x, z, sx, sy, sz, ry) in enumerate(((6, 4, 8, 6, 8, 25), (-7, 3, 7, 5, 7, -20), (2, -8, 8, 5, 6, 40), (-4, -6, 6, 4, 6, 10))):
        out.append(rotated((x - sx / 2, 0, z - sz / 2), (x + sx / 2, sy, z + sz / 2), ICE, strata, (0, ry, 0), seed=i * 2, band=3, step=1))
        top = (x - sx / 2, sy, z - sz / 2), (x + sx / 2, sy + 1, z + sz / 2)                            # snow cap: a thin lighter slab
        out.append(rotated(top[0], top[1], P("#9fc4d8", "#cfe6f0", "#eef8fc", "#ffffff"), lambda h, w, f, n, **k: np.where(((np.mgrid[0:h, 0:w][1] + np.mgrid[0:h, 0:w][0]) % 3 == 0), 1, 2) + (f == "top"), (0, ry, 0)))
    return out


def bone_spike():
    """Draugr: a curved tusk of old bone breaking out of a frost-heaved mound with a skull and ribs."""
    out = []
    out += crossed(spans(58, 13, 1, 9, 2), 15, BONE, 0, yaw=8, glow_from=None, facets=8)
    out += crossed(spans(34, 9, 1, -7, 1), 11, BONE, 0, yaw=130, lean=(0, 22), ox=0, facets=6, tone_shift=-1)
    out += crossed(spans(30, 8, 1, 6, 1), 10, BONE, 0, yaw=250, lean=(0, -20), facets=6, tone_shift=-1)
    for i, (x, z, sx, sy, sz, ry) in enumerate(((0, 0, 20, 5, 20, 12), (6, -7, 9, 4, 9, 35), (-8, 5, 8, 4, 8, -15))):
        out.append(rotated((x - sx / 2, 0, z - sz / 2), (x + sx / 2, sy, z + sz / 2), SOIL, strata, (0, ry, 0), seed=i, band=2, step=1))
    skull = cube((-10, 3, 5), (-3, 10, 12), BONE, lambda h, w, f, n, **k: skull_face(h, w, f, n))     # a skull half buried in the mound
    skull["tr"] = [((-6.5, 3, 8.5), (0, 20, 14))]
    out.append(skull)
    return out


def skull_face(h, w, face, n):
    base = np.full((h, w), n - 3 + FACE_LIGHT[face])
    y, x = np.mgrid[0:h, 0:w]
    if face == "front":
        eye = ((y == h // 2) & ((x == 1) | (x == w - 2))) | ((y == h // 2 + 1) & ((x == 1) | (x == w - 2)))
        nose = (y == h - 3) & (x == w // 2)
        teeth = (y == h - 1) & (x % 2 == 0)
        base = np.where(eye | nose, 0, base)
        base = np.where(teeth, base - 2, base)
    base = base - (y * 2 // max(h, 1))
    return np.where(x == 0, base + 1, base)


def copper_glob():
    """Copper: a thrown lump of molten copper, a crust cracking over the glow, drips under it. Centred on y = 8 so the entity can fly it."""
    out = []
    out.append(rotated((-5, 3, -5), (5, 13, 5), MOLTEN, molten, (25, 35, 10), glow_from=3, crust=True))
    out.append(rotated((-8, 6, -3), (-1, 12, 4), MOLTEN, molten, (-20, 10, 30), glow_from=3, crust=False))
    out.append(rotated((2, 5, -7), (9, 11, -1), MOLTEN, molten, (15, -30, 5), glow_from=3, crust=True))
    out.append(rotated((-3, 8, 2), (3, 14, 8), MOLTEN, molten, (5, 20, -25), glow_from=3, crust=False))
    for i, (x, h, w) in enumerate(((-2, 9, 5), (4, 7, 4), (-6, 6, 4))):
        rows = spans(h, w, 1, 0, 0)
        rows = rows[::-1]                                                          # a drip hangs: wide at the top, pointed below
        out.append(card(rows, w, MOLTEN, 3 - h + 3, yaw=i * 55, glow_from=3, ox=x * 0.4, facets=4))
    return out


def molten(h, w, face, n, crust=False):
    y, x = np.mgrid[0:h, 0:w]
    flow = (np.sin(y * 0.9 + x * 0.55) + np.sin(x * 1.3 - y * 0.4)) * 0.9
    base = n - 3 + np.round(flow).astype(int) + (1 if face == "top" else 0) - (1 if face == "bottom" else 0)
    if crust:
        plate = ((x * 2 + y) % 7 < 3) & ((x // 2 + y // 2) % 3 == 0)
        base = np.where(plate, 0 + ((x + y) % 2), base)
    return base


def copper_pool():
    """Copper: a spreading puddle of molten copper with a crusted rim, flat on the floor."""
    out = []
    out.append(rotated((-14, 0, -14), (14, 1, 14), MOLTEN, molten, (0, 22.5, 0), glow_from=3, crust=False))
    out.append(rotated((-14, 0, -14), (14, 1, 14), MOLTEN, molten, (0, 67.5, 0), glow_from=3, crust=False))
    out.append(rotated((-8, 1, -8), (8, 1.5, 8), MOLTEN, molten, (0, 45, 0), glow_from=3, crust=True))
    for i in range(8):
        a = i * math.pi / 4
        x, z = math.cos(a) * 14.5, math.sin(a) * 14.5
        out.append(rotated((x - 3, 0, z - 2), (x + 3, 3, z + 2), CRUST, strata, (0, -math.degrees(a), 0), band=2, step=1, seed=i))
    return out


def copper_rod():
    """Copper: a lightning rod rising from the floor, verdigris on the copper, a glowing spark at the tip."""
    out = []
    out.append(cube((-2, 0, -2), (2, 44, 2), COPPER, lambda h, w, f, n, **k: np.clip(plates(h, w, f, n, 4, 6) - (np.mgrid[0:h, 0:w][0] < h * 0.45) * 0 + (np.mgrid[0:h, 0:w][0] > h * 0.5) * 0, 0, n - 1)))
    out[-1]["tex"] = faces((-2, 0, -2), (2, 44, 2), VERDI, lambda h, w, f, n, **k: plates(h, w, f, n, 4, 6, 1))
    out.append(cube((-3.5, 36, -3.5), (3.5, 38, 3.5), COPPER, plates, pw=7, ph=2))
    out.append(cube((-3.5, 18, -3.5), (3.5, 20, 3.5), COPPER, plates, pw=7, ph=2))
    out.append(cube((-6, 0, -6), (6, 4, 6), COPPER, plates, pw=6, ph=4))
    out.append(cube((-1, 44, -1), (1, 52, 1), COPPER, ridge))
    out += crossed(spans(10, 8, 1, 0, 0), 8, MOLTEN, 52, glow_from=2, facets=3)
    return out


def pipe_vent():
    """Dwemer: a brass pipe thrust up through the floor, flanged and riveted, with a valve wheel, a gauge and a slotted cap the steam shoots out of."""
    out = []
    for ry in (0, 45):
        out.append(rotated((-5, 0, -5), (5, 38, 5), BRASS, plates, (0, ry, 0), pw=5, ph=6))
    for y, w in ((0, 8), (17, 7.5), (30, 7.5)):
        for ry in (0, 45):
            out.append(rotated((-w, y, -w), (w, y + 3, w), BRASS, plates, (0, ry, 0), pw=5, ph=3, seed=y))
    out.append(rotated((-6, 38, -6), (6, 42, 6), BRASS, plates, (0, 22.5, 0), pw=4, ph=4))
    out.append(rotated((-6, 38, -6), (6, 42, 6), BRASS, plates, (0, 67.5, 0), pw=4, ph=4))
    out.append(cube((-4, 42, -4), (4, 44, 4), BRASS, vent_slots, glow_from=6))
    wheel = np.zeros((12, 12, 4))
    yy, xx = np.mgrid[0:12, 0:12]
    d = np.hypot(yy - 5.5, xx - 5.5)
    ring = (d > 3.6) & (d < 5.8)
    spoke = ((xx == 5) | (xx == 6) | (yy == 5) | (yy == 6)) & (d < 5.8)
    hub = d < 1.8
    idx = np.where(ring | spoke, 3 + ((xx + yy) % 2), 2) + hub * 2
    wheel = rgba(idx, BRASS, None, ring | spoke | hub)
    w = part((-6, 22, 8), (6, 34, 8), {"front": wheel, "back": wheel[:, ::-1]}, [])
    w["bone"] = "root"
    out.append(w)
    out.append(cube((-1, 27, 5), (1, 29, 8), BRASS, ridge))
    gauge = np.zeros((7, 7, 4))
    yy, xx = np.mgrid[0:7, 0:7]
    d = np.hypot(yy - 3, xx - 3)
    gi = np.where(d < 2.4, 5, 3)
    needle = (xx == 3) & (yy <= 3) | (xx == 4) & (yy <= 2)
    gi = np.where(needle, 0, gi)
    g = part((-3.5, 8, -8), (3.5, 15, -8), {"front": rgba(gi, BRASS, None, d < 3.5), "back": rgba(gi, BRASS, None, d < 3.5)}, [])
    g["bone"] = "root"
    out.append(g)
    return out


def vent_slots(h, w, face, n, **k):
    y, x = np.mgrid[0:h, 0:w]
    base = np.full((h, w), n - 3 + FACE_LIGHT[face])
    if face == "top":
        base = np.where((x % 2 == 1) & (y > 0) & (y < h - 1), n - 1, base)
    return base


def sand_spire():
    """Tomb: a gilded obelisk of carved sandstone with a hieroglyph band, bursting from heaped sand."""
    out = []
    body = cube((-5, 0, -5), (5, 46, 5), SAND, glyphs)
    out.append(body)
    out += crossed(spans(15, 12, 1, 0, 0), 12, GOLD, 46, glow_from=None, facets=4)
    for i, (x, z, sx, sy, sz, ry) in enumerate(((0, 0, 20, 5, 20, 8), (7, -6, 10, 4, 9, 35), (-8, 6, 9, 3, 9, -20), (-6, -8, 7, 3, 7, 12))):
        out.append(rotated((x - sx / 2, 0, z - sz / 2), (x + sx / 2, sy, z + sz / 2), SAND, strata, (0, ry, 0), seed=i * 3, band=3, step=1))
    return out


def glyphs(h, w, face, n, **k):
    """Sandstone courses with a band of carved marks (ankh, eye, wave) that run across the faces."""
    base = strata(h, w, face, n, 1, 6, 1)
    y, x = np.mgrid[0:h, 0:w]
    for y0 in (h // 5, h // 2, h * 3 // 4):
        for gx in range(1, w - 1, 4):
            kind = (gx // 4 + y0) % 3
            cells = {0: [(0, 1), (1, 0), (1, 1), (1, 2), (2, 1), (3, 1)], 1: [(1, 0), (0, 1), (1, 1), (1, 2), (2, 1)], 2: [(0, 0), (1, 1), (0, 2), (2, 0), (2, 2)]}[kind]
            for dy, dx in cells:
                if 0 <= y0 + dy < h and gx + dx < w:
                    base[y0 + dy, gx + dx] = 1
    return base


def stone_ridge():
    """Stone Labyrinth: a mossy standing slab with fallen chunks round its foot."""
    out = []
    out.append(cube((-8, 0, -3), (8, 34, 3), STONE, lambda h, w, f, n, **k: mossy(h, w, f, n)))
    out.append(rotated((-10, 0, -4), (-4, 11, 3), STONE, mossy_fn, (0, 20, 8)))
    out.append(rotated((5, 0, -5), (12, 8, 2), STONE, mossy_fn, (0, -25, -6)))
    out.append(rotated((-3, 0, 4), (4, 6, 10), STONE, mossy_fn, (0, 35, 0)))
    out += crossed(spans(9, 9, 1, 0, 1), 9, MOSS, 34, ox=-3, facets=3)
    return out


def mossy_fn(h, w, f, n, **k):
    return mossy(h, w, f, n)


def mossy(h, w, face, n):
    base = strata(h, w, face, 6, 3, 6, 1)
    y, x = np.mgrid[0:h, 0:w]
    moss = (y < (np.sin(x * 0.9) * 2 + 4 + (h > 12) * 2)) & (face != "bottom")
    out = np.where(moss, 100 + np.clip(2 + FACE_LIGHT[face] + (x + y) % 2, 0, 4), base)
    return out


def galena(kind):
    pal = RED if kind == "red" else BLUE

    def f():
        out = []
        out += crossed(spans(54, 14, 1, 0, 2), 14, LEAD, 0, yaw=15, facets=7)
        out += crossed(spans(30, 9, 1, 3, 1), 9, LEAD, 0, yaw=100, lean=(0, 18), facets=5, tone_shift=-1)
        out += crossed(spans(26, 8, 1, -3, 1), 8, LEAD, 0, yaw=220, lean=(0, -16), facets=5, tone_shift=-1)
        out.append(cube((-3, 24, -3), (3, 30, 3), pal, lambda h, w, f, n, **k: np.clip(n - 3 + FACE_LIGHT[f] + (np.mgrid[0:h, 0:w][0] + np.mgrid[0:h, 0:w][1]) % 2, 0, n - 1), glow_from=4))
        out.append(rotated((-8, 0, -8), (8, 4, 8), LEAD, strata, (0, 20, 0), band=2, step=1))
        return out
    return f


def sculk_tendril():
    """Ancient Keep: a sensor tendril curling out of a sculk mound, a glowing bulb at its tip and veins in the mound."""
    out = []
    out += crossed(spans(46, 8, 3, 12, 1), 14, SCULK, 0, yaw=30, facets=6)
    out += crossed(spans(28, 6, 2, -8, 1), 12, SCULK, 0, yaw=150, lean=(0, 16), facets=5, tone_shift=-1)
    out += crossed(spans(22, 6, 2, 7, 1), 10, SCULK, 0, yaw=260, lean=(0, -14), facets=5, tone_shift=-1)
    out.append(cube((2.5, 40, -3), (8.5, 46, 3), SCULK, bulb, glow_from=5))
    out.append(rotated((-9, 0, -9), (9, 5, 9), SCULK, veins, (0, 18, 0), glow_from=5))
    out.append(rotated((-5, 0, 3), (4, 3, 12), SCULK, veins, (0, -20, 0), glow_from=5))
    return out


def bulb(h, w, face, n, **k):
    y, x = np.mgrid[0:h, 0:w]
    d = np.hypot(y - (h - 1) / 2, x - (w - 1) / 2)
    return np.where(d < 1.5, n - 1, np.where(d < 2.6, n - 2, n - 4)) + (face == "top")


def veins(h, w, face, n, **k):
    y, x = np.mgrid[0:h, 0:w]
    base = np.full((h, w), 1 + (face == "top"))
    vein = ((x + y * 2) % 7 == 0) | ((x * 2 - y) % 9 == 0)
    return np.where(vein & (face in ("top", "front", "left")), n - 2, base)


def soul_candle():
    """Soul Sanctum: a tall slate-wax candle with drips and a flame of soul fire on a dark dish."""
    out = []
    out.append(cube((-3, 2, -3), (3, 30, 3), CANDLE, lambda h, w, f, n, **k: wax(h, w, f, n)))
    out.append(cube((-7, 0, -7), (7, 2, 7), CANDLE, plates, pw=7, ph=2))
    out.append(cube((-4.5, 0, -4.5), (4.5, 3, 4.5), STONE, plates, pw=9, ph=3))
    out += crossed(spans(16, 7, 1, 0, 1), 7, SOUL, 30, glow_from=2, facets=3)
    out += crossed(spans(8, 3, 1, 0, 0), 3, SOUL, 30, yaw=45, glow_from=1, facets=3, tone_shift=1)
    return out


def wax(h, w, face, n):
    y, x = np.mgrid[0:h, 0:w]
    base = np.full((h, w), n - 2 + FACE_LIGHT[face])
    drip = (y < 7 + ((x * 5) % 4) * 3) & (y > 2)
    base = np.where((y > 2) & drip & ((x + 1) % 3 == 0), base + 1, base)
    return np.where(x == 0, base + 1, np.where(x == w - 1, base - 1, base))


def greek_brazier():
    """Asterion: a bronze brazier of Greek fire on a tripod, riveted bowl and a tall flame."""
    out = []
    out.append(rotated((-8, 16, -8), (8, 24, 8), BRONZE, plates, (0, 22.5, 0), pw=5, ph=4))
    out.append(rotated((-8, 16, -8), (8, 24, 8), BRONZE, plates, (0, 67.5, 0), pw=5, ph=4))
    out.append(rotated((-6, 13, -6), (6, 16, 6), BRONZE, plates, (0, 45, 0), pw=4, ph=3))
    out.append(cube((-2, 4, -2), (2, 14, 2), BRONZE, ridge))
    for i in range(3):
        a = math.radians(i * 120 + 30)
        out.append(rotated((math.cos(a) * 4 - 1.5, 0, math.sin(a) * 4 - 1.5), (math.cos(a) * 4 + 1.5, 15, math.sin(a) * 4 + 1.5), BRONZE, ridge,
                           (math.degrees(math.sin(a)) * 0.3, 0, -math.degrees(math.cos(a)) * 0.3), pivot=(math.cos(a) * 4, 14, math.sin(a) * 4)))
    out.append(cube((-6, 24, -6), (6, 25, 6), FIRE, lambda h, w, f, n, **k: np.clip(n - 3 + (np.mgrid[0:h, 0:w][0] + np.mgrid[0:h, 0:w][1]) % 3, 0, n - 1), glow_from=2))
    out += crossed(spans(26, 12, 1, 3, 2), 12, FIRE, 24, yaw=10, glow_from=2, facets=5)
    out += crossed(spans(16, 8, 1, -2, 1), 8, FIRE, 24, yaw=55, glow_from=2, facets=4, tone_shift=1)
    return out


def icicle():
    """Frozen: a long icicle hanging point-down, the kind that drops from the ceiling."""
    out = []
    rows = spans(46, 13, 1, 0, 1)[::-1]
    out += crossed(rows, 13, ICE, 0, glow_from=5, facets=6)
    out += crossed(spans(24, 7, 1, 0, 0)[::-1], 7, ICE, 20, yaw=45, ox=3, glow_from=5, facets=5, tone_shift=-1)
    return out


def boulder():
    """Stone Labyrinth: a rolling boulder of mossy cut stone, chipped and cracked, lumpy so the tumble reads."""
    out = []
    out.append(rotated((-9, 0, -9), (9, 18, 9), STONE, mossy_fn, (20, 30, 10)))
    out.append(rotated((-11, 3, -5), (-3, 13, 5), STONE, mossy_fn, (-15, 10, 40)))
    out.append(rotated((3, 2, -11), (12, 12, -1), STONE, mossy_fn, (10, -35, 5)))
    out.append(rotated((-4, 10, 3), (6, 19, 12), STONE, mossy_fn, (30, 20, -20)))
    out.append(rotated((-3, 7, -12), (5, 14, -4), STONE, mossy_fn, (-20, 50, 15)))
    return out


def magnet():
    """Magnetic: an upright horseshoe magnet on a plate: a scarlet arm and an azure arm, silver between, a spark arcing across the gap."""
    out = []
    def arm(x, pal, tipcol):
        def fn(h, w, face, n, **k):
            y, xx = np.mgrid[0:h, 0:w]
            base = np.where(y < h * 0.42, 100 + np.clip(2 + FACE_LIGHT[face] + (xx == 0), 0, 4), 3 + FACE_LIGHT[face] + (xx == 0) - (y * 2 // max(h, 1)) * 0)
            return base
        return fn
    def horseshoe_arm(x0, pal):
        w = 6
        tex = {}
        for face in ("front", "back", "right", "left", "top", "bottom"):
            d = {"front": (w, 34), "back": (w, 34), "right": (6, 34), "left": (6, 34), "top": (w, 6), "bottom": (w, 6)}[face]
            ww, hh = d
            y, x = np.mgrid[0:hh, 0:ww]
            pole = (y < 13) & (face not in ("top", "bottom")) | (face == "top")
            steel = np.clip(3 + FACE_LIGHT[face] + (x == 0) - (x == ww - 1) + ((y // 4) % 2 == 0) * (face not in ("top", "bottom")), 0, len(LEAD) - 1)
            img = rgba(steel, LEAD)
            col = np.clip(3 + FACE_LIGHT[face] + (x == 0) - (x == ww - 1) + (y % 5 == 0), 0, len(pal) - 1)
            pimg = rgba(col, pal, 3)
            img = np.where(pole[..., None], pimg, img)
            tex[face] = img
        return dict(part((x0, 8, -3), (x0 + w, 42, 3), tex, []), bone="root")
    out.append(horseshoe_arm(-13, RED))
    out.append(horseshoe_arm(7, BLUE))
    out.append(cube((-13, 2, -3), (13, 8, 3), LEAD, plates, pw=6, ph=3))
    out.append(rotated((-14, 6, -3.5), (-8, 12, 3.5), LEAD, plates, (0, 0, 40), pw=3, ph=3))
    out.append(rotated((8, 6, -3.5), (14, 12, 3.5), LEAD, plates, (0, 0, -40), pw=3, ph=3))
    out.append(cube((-14, 0, -6), (14, 2, 6), STONE, plates, pw=7, ph=2))
    # a spark arcing across the gap: a glowing zig-zag card
    spark = np.zeros((9, 14, 4))
    pts = [(0, 6), (1, 7), (2, 6), (3, 5), (4, 6), (5, 7), (6, 6), (7, 5), (8, 6)]
    for r, c in pts:
        spark[r, c] = [*np.array(P("#d8f0ff")[0]), 2.0]
        spark[r, c - 1 if c > 0 else c, :3] = P("#7ab8ff")[0]
        spark[r, c - 1 if c > 0 else c, 3] = 2.0
    pl = part((-7, 36, 0), (7, 45, 0), {"front": spark, "back": spark[:, ::-1]}, [])
    pl["bone"] = "root"
    out.append(pl)
    return out


def soul_wisp():
    """Sanctum: a small hunting soul: a pale head with dark eyes and a tail of soul-fire trailing behind (up the model's +y, the renderer turns it)."""
    out = []
    def head(h, w, face, n, **k):
        y, x = np.mgrid[0:h, 0:w]
        base = np.full((h, w), n - 3 + (face == "top"))
        if face == "front":
            base = np.where(((y == 2) & ((x == 1) | (x == w - 2))), 0, base)
            base = np.where((y == 4) & (x > 1) & (x < w - 2), 1, base)
        return base
    out.append(cube((-3, 4, -3), (3, 10, 3), SOUL, head, glow_from=2))
    out += crossed(spans(18, 8, 1, 0, 1)[::-1], 8, SOUL, 10, glow_from=1, facets=3, tone_shift=0)
    out += crossed(spans(11, 5, 1, 2, 0)[::-1], 5, SOUL, 10, yaw=45, glow_from=1, facets=3, tone_shift=1)
    return out


PROPS = {"ice_spike": ice_spike, "bone_spike": bone_spike, "copper_glob": copper_glob, "copper_pool": copper_pool, "copper_rod": copper_rod, "pipe_vent": pipe_vent,
         "sand_spire": sand_spire, "stone_ridge": stone_ridge, "galena_red": galena("red"), "galena_blue": galena("blue"), "sculk_tendril": sculk_tendril,
         "soul_candle": soul_candle, "greek_brazier": greek_brazier, "icicle": icicle, "boulder": boulder, "magnet": magnet, "soul_wisp": soul_wisp}


NE = ('soul_candle', 'soul_wisp')


def check(parts):
    lo = render.points(parts)[:, 1].min()
    return lo


def build(kind, preview):
    if kind in NE:                                                          # the Sanctum's props are the Nether Expansion's own art
        import ne_port
        ne_port.build(kind)
        return
    parts = PROPS[kind]()
    lo = check(parts)
    print(kind, len(parts), "parts, lowest y", round(float(lo), 2))
    gdir, tdir = os.path.join(RES, "geo", "keeper"), os.path.join(RES, "textures", "entity", "keeper")
    os.makedirs(gdir, exist_ok=True); os.makedirs(tdir, exist_ok=True)
    gp, tp = export_geo.export(parts, {"root": (None, (0, 0, 0))}, tdir, kind)
    os.replace(gp, os.path.join(gdir, kind + ".geo.json"))
    if preview:
        os.makedirs(PREV, exist_ok=True)
        render.preview(parts, PREV, kind)


if __name__ == "__main__":
    kinds = [a for a in sys.argv[1:] if not a.startswith("--")] or ["all"]
    if kinds == ["all"]:
        kinds = list(PROPS)
    for k in kinds:
        build(k, "--preview" in sys.argv)
