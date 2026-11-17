import math
import os
import sys
import numpy as np

sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import render
from kit import FACES, hexc, face_size, to_rgb, part, mirror, light_tone, noise_field, _voronoi


def pal(*c):
    return [hexc(x) for x in c]


VOID = pal("#070b0a", "#0c1312", "#111b19", "#17251f", "#1e2f27", "#273a2e", "#314736", "#3d553f", "#4b6548", "#5c7853")
HORN = pal("#14160d", "#1f2214", "#2c301b", "#3b4023", "#4c522b", "#5f6633", "#757c3d", "#8c9448", "#a5ad57")
MEM = pal("#0e0518", "#170827", "#220c38", "#2e114b", "#3b175f", "#4a1e75", "#5b268c", "#6e30a3", "#833dba")
GLOW = pal("#0f4a0a", "#1d7a10", "#35b01a", "#58dd25", "#86ff45", "#b9ff85", "#e6ffc4")
FLESH = pal("#0f1608", "#1a2410", "#26331a", "#344525", "#465b30")
NV = len(VOID)


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


def euler(R):
    b = math.asin(max(-1.0, min(1.0, R[0, 2])))
    if abs(R[0, 2]) > 0.99999:
        c = 0.0
        a = math.atan2(R[2, 1], R[1, 1])
    else:
        c = math.atan2(-R[0, 1], R[0, 0])
        a = math.atan2(-R[1, 2], R[2, 2])
    return (math.degrees(a), math.degrees(b), math.degrees(c))


def frame(V, hint):
    V = unit(V)
    h = np.asarray(hint, float)
    W = h - np.dot(h, V) * V
    if np.linalg.norm(W) < 1e-6:
        W = np.array([0.0, 0.0, 1.0]) - V[2] * V
    W = unit(W)
    U = np.cross(V, W)
    return U, V, W


THEME = {}
CUR_BONE = ['body']


def set_bone(name):
    CUR_BONE[0] = name


def placed(O, U, V, W, size, tex, center=True):
    size = tuple(v if v == 0 else max(1, int(round(v))) for v in size)
    sx, sy, sz = size
    O = np.asarray(O, float)
    if center:
        f = (O[0] - sx / 2, O[1], O[2] - sz / 2)
        t = (O[0] + sx / 2, O[1] + sy, O[2] + sz / 2)
    else:
        f = tuple(O)
        t = (O[0] + sx, O[1] + sy, O[2] + sz)
    R = np.column_stack([U, V, W])
    p = part(f, t, tex, [(tuple(O), euler(R))])
    p['bone'] = CUR_BONE[0]
    return p


def face_light(face, h, w, seed, top=0.95, low=0.3):
    r = np.arange(h)[:, None] / max(h - 1, 1)
    c = np.arange(w)[None, :] / max(w - 1, 1)
    if face == "top":
        L = np.full((h, w), top) - 0.1 * r
    elif face == "bottom":
        L = np.full((h, w), low * 0.7)
    else:
        L = np.broadcast_to(top - (top - low) * r, (h, w)).copy()
        L = L + (0.06 * (1 - c) if face in ("front", "left") else -0.06 * c)
        if face == "back":
            L = L - 0.08
    L = L + 0.14 * (noise_field(h, w, seed, 6) - 0.5)
    return np.clip(L, 0, 1)


def plates_detail(h, w, seed, step=6.0, jitter=1.6):
    if h < 3 or w < 3:
        return np.zeros((h, w))
    rng = np.random.default_rng(seed)
    pts = []
    for r, y in enumerate(np.arange(-step, h + step, step * 0.85)):
        off = (r % 2) * step / 2
        for x in np.arange(-step + off, w + step, step):
            pts.append((y + rng.uniform(-jitter, jitter), x + rng.uniform(-jitter, jitter)))
    pts = np.array(pts)
    ys, xs, i1, edge = _voronoi(h, w, pts)
    dy = (ys - pts[i1, 0]) / (step / 2)
    dx = (xs - pts[i1, 1]) / (step / 2)
    lean = -(dx * 0.6 + dy * 0.8)
    d = np.clip(lean, -1, 1) * 0.6
    rim = (edge >= 1.0) & (edge < 2.0)
    d = np.where(rim & (lean > 0.1), d + 1.3, d)
    d = np.where(rim & (lean < -0.3), d - 0.7, d)
    return np.where(edge < 1.0, -2.2, d)


def skin_tex(f, t, seed, base=0.0, step=6.0, pal_=VOID):
    tex = {}
    n = len(pal_)
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        L = face_light(face, h, w, seed + i)
        idx = light_tone(np.clip(L * 0.85 + base, 0, 1), plates_detail(h, w, seed + i * 7, step), n)
        tex[face] = to_rgb(idx, pal_)
    return tex


def joint_tex(f, t, seed):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        L = face_light(face, h, w, seed + i) * 0.6
        rows = np.zeros((h, w))
        rows[1::2] = -1.4
        rows[::2] = 0.4
        tex[face] = to_rgb(light_tone(L, rows, NV) - 1, VOID)
    return tex


def beam(p0, p1, sx, sz, hint, seed, extra=1, tex=None, base=0.0, step=6.0):
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    U, V, W = frame(p1 - p0, hint)
    L = max(1, int(math.ceil(np.linalg.norm(p1 - p0) - 1e-4)) + extra)
    O = p0 - V * extra / 2
    f = (O[0] - sx / 2, O[1], O[2] - sz / 2)
    t = (O[0] + sx / 2, O[1] + L, O[2] + sz / 2)
    tx = tex(f, t, seed) if tex else skin_tex(f, t, seed, base, step)
    return placed(O, U, V, W, (sx, L, sz), tx)


def horn_tex(f, t, seed, glow_tip=2):
    tex = {}
    for face in FACES:
        h, w = face_size(f, t, face)
        if face in ("top", "bottom"):
            tex[face] = to_rgb(np.full((h, w), 2 if face == "top" else 1), HORN)
            continue
        r = np.arange(h)[:, None]
        along = 1 - r / max(h - 1, 1)
        idx = np.round(1.5 + along * 4.5).astype(int) + np.zeros((h, w), int)
        idx[:, -1:] -= 1
        if w > 1 and face in ("front", "left"):
            idx[:, :1] += 1
        idx[h - 2: h - 1] -= 2
        rgb = to_rgb(idx, HORN)
        a = np.ones((h, w))
        if glow_tip and face in ("front", "back", "left", "right"):
            k = min(glow_tip, h)
            gi = np.clip(np.arange(k)[::-1] + 3, 0, len(GLOW) - 1)
            rgb[:k] = np.array([GLOW[g] for g in gi])[:, None, :]
            a[:k] = 2.0
        tex[face] = np.concatenate([rgb, a[..., None]], -1)
    return tex


def sprite_card(O, U, V, cells, w, h, double=True):
    img = np.zeros((h, w, 4))
    for (x, y), (rgb, a) in cells.items():
        if 0 <= x < w and 0 <= y < h:
            img[h - 1 - y, x, :3] = rgb
            img[h - 1 - y, x, 3] = a
    W = np.cross(U, V)
    p = placed(O, unit(U), unit(V), unit(W), (w, h, 0), {"front": img}, center=False)
    p["double"] = double
    return p


def spike_cells(w, h, lean=0.0, glow=2, pal_=HORN, root=3):
    cells = {}
    for y in range(h):
        u = y / max(h - 1, 1)
        half = (w / 2) * (1 - u) + 0.5 * u
        cx = (w - 1) / 2 + lean * y
        for x in range(w):
            if abs(x - cx) <= half - 0.01 or (half < 0.75 and int(round(cx)) == x):
                side = 1 if x <= cx else -1
                tone = int(np.clip(round(root + u * 3 + side * 0.6), 0, len(pal_) - 1))
                if y >= h - glow:
                    _g = THEME.get('glow', GLOW)
                    cells[(x, y)] = (_g[min(len(_g) - 1, 3 + (y - (h - glow)))], 2.0)
                else:
                    cells[(x, y)] = (pal_[tone], 1.0)
    return cells


def crossed_spike(base, direction, w, h, seed=0, glow=2, pal_=None):
    d = unit(direction)
    U1, V1, W1 = frame(d, (0, 0, 1) if abs(d[2]) < 0.9 else (0, 1, 0))
    out = []
    for U in (U1, W1):
        O = np.asarray(base, float) - U * w / 2
        out.append(sprite_card(O, U, d, spike_cells(w, h, 0, glow, pal_ or HORN), w, h))
    return out


def claw(base, direction, seed, length=4):
    return crossed_spike(base, direction, 2, length, seed, glow=1)


MEMREF = {}


