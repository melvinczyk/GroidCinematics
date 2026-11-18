"""Sump Wyrm: huge ringed waste-worm, a column bursting out of the floor (the tail stays buried, as Bosses Rise's sandworm). Rings of black
plate with glowing joints, flank vents, a back of spikes, rusted containment collars, a lamprey maw. Faces +z."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import dragonkit as D
from dragonkit import unit, frame, placed, skin_tex, joint_tex, crossed_spike, VOID, HORN, GLOW, FACES, face_size, to_rgb, hexc, light_tone, noise_field
import geoview as G
from toxkit import BONE, veined

SPIKE = [hexc(c) for c in ('#0a100d', '#101a15', '#18271f', '#223629', '#2d4733', '#3b5b40', '#4d7250', '#648a5f')]
RUST = [hexc(c) for c in ("#1a0d07", "#2c150b", "#43200f", "#5e2f14", "#7d4018", "#a0561f", "#c4722a", "#e0913f")]
UP = np.array([0.0, 1.0, 0.0])


def catmull(pts, per=24):
    P = [pts[0]] + list(pts) + [pts[-1]]
    out = []
    for i in range(1, len(P) - 2):
        p0, p1, p2, p3 = (np.array(P[i + k], float) for k in (-1, 0, 1, 2))
        for j in range(per):
            u = j / per
            out.append(0.5 * ((2 * p1) + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (-p0 + 3 * p1 - 3 * p2 + p3) * u ** 3))
    out.append(np.array(pts[-1], float))
    return np.array(out)


PATH = [(0, -80, 0), (0, -20, 0), (0, 40, 0), (0, 100, 4), (0, 150, 16), (0, 184, 40), (0, 200, 70), (0, 204, 100)]
LINE = catmull(PATH)
SEG = np.linalg.norm(np.diff(LINE, axis=0), axis=1)
CUM = np.concatenate([[0], np.cumsum(SEG)])
TOTAL = CUM[-1]


def pos(s):
    s = min(max(s, 0), TOTAL - 1e-6)
    i = np.searchsorted(CUM, s) - 1
    i = max(i, 0)
    f = (s - CUM[i]) / max(SEG[i], 1e-9)
    return LINE[i] * (1 - f) + LINE[i + 1] * f


def thick(u):
    sm = lambda x: x * x * (3 - 2 * x)
    if u < 0.34:
        return 18 + 26 * sm(u / 0.34)
    if u < 0.72:
        return 44
    return 44 - 6 * sm((u - 0.72) / 0.28)


def rows_glow(h, w, seed, lit_rows=(0.5,), width=1):
    img = np.zeros((h, w, 4))
    return img


def joint_glow(f, t, seed):
    """The soft tissue between two rings: dark, ribbed, one lit seam round its middle."""
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        L = D.face_light(face, h, w, seed + i) * 0.55
        rows = np.zeros((h, w))
        rows[1::2] = -1.2
        _p = D.THEME.get('pal', VOID)
        idx = light_tone(L, rows, len(_p)) - 1
        img = np.concatenate([to_rgb(np.clip(idx, 0, len(_p) - 1), _p), np.ones((h, w, 1))], -1)
        if face in ("front", "back", "left", "right") and h >= 3:
            mid = h // 2
            for x in range(w):
                tone = 2 + (1 if (x + seed) % 3 else 0) + (1 if (x % 5 == 2) else 0)
                img[mid, x, :3] = D.THEME.get('glow', GLOW)[min(tone, 4)]
                img[mid, x, 3] = 2.0
        tex[face] = img
    return tex


def glow_slab(f, t, seed, along="h"):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        yy, xx = np.mgrid[0:h, 0:w]
        d = np.hypot((yy - (h - 1) / 2) / max(h / 2, 1), (xx - (w - 1) / 2) / max(w / 2, 1))
        idx = np.clip(np.round(5.4 - d * 4.2 + 0.5 * (noise_field(h, w, seed + i, 3) - 0.5) * 2), 1, 6).astype(int)
        img = np.concatenate([to_rgb(idx, D.THEME.get('glow', GLOW)), np.full((h, w, 1), 2.0)], -1)
        tex[face] = img
    return tex


def rust_tex(f, t, seed):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        L = D.face_light(face, h, w, seed + i, top=0.9, low=0.35)
        rr = np.arange(h)[:, None]
        cc = np.arange(w)[None, :]
        d = np.where((rr % 5 == 0), -0.9, 0.0) + 0.5 * (noise_field(h, w, seed + 40 + i, 2) - 0.5) * 3
        _R = D.THEME.get('rust', RUST)
        idx = light_tone(L, d + np.zeros((h, w)), len(_R))
        if face in ("front", "back", "left", "right", "top") and h >= 4 and w >= 4:
            for x in range(2, w - 1, 6):               # bolts: a lit head with a dark shadow
                idx[h // 2, x] = min(7, idx[h // 2, x] + 3)
                idx[min(h - 1, h // 2 + 1), x] = max(0, idx[min(h - 1, h // 2 + 1), x] - 2)
        tex[face] = to_rgb(idx, _R)
    return tex



def axes(F):
    """Right-handed (U lateral, Y up, F forward) along a heading; a near-vertical heading takes its up from the back (-z)."""
    F = unit(F)
    hint = UP if abs(F[1]) < 0.75 else np.array([0.0, 0.0, -1.0])
    Yv = hint - np.dot(hint, F) * F
    Yv = unit(Yv)
    U = unit(np.cross(Yv, F))
    return U, Yv, F


def box(S, U, Y, F, size, texfn, seed, dx=0, dy=0, dz=0):
    """A box in the (U, Y, F) frame: size (across, up, along), its base centre at S + dx U + dy Y + dz F (dz = middle along the heading)."""
    O = S + U * dx + Y * dy + F * dz
    sx, sy, sz = size
    f = (O[0] - sx / 2, O[1], O[2] - sz / 2)
    t_ = (O[0] + sx / 2, O[1] + sy, O[2] + sz / 2)
    return placed(O, U, Y, F, size, texfn(f, t_, seed))


def octa(S, U, Y, F, th, L, seed, texfn, thickness=4.5, core=0.7, rust=False):
    """A ring of eight slabs round a dark core: an octagon, so the ring reads round, not a crate. S is the axis at the ring's start."""
    out = []
    mid = L / 2
    out.append(box(S - Y * (th * core / 2), U, Y, F, (th * core, th * core, L - 2), joint_glow if False else (lambda f, t_, sd: skin_tex(f, t_, sd, -0.1, 6.0, VOID)), seed, dz=mid))
    a = th / 2
    side = th * 0.4143
    for n, phi in enumerate(range(0, 360, 45)):
        c, s_ = math.cos(math.radians(phi)), math.sin(math.radians(phi))
        nrm = U * c + Y * s_
        lat = -(-U * s_ + Y * c)
        # slab: local x = lat, y = nrm (thickness outward), z = F
        O = S + F * mid + nrm * (a - thickness)
        sx = side + 1.6
        f = (O[0] - sx / 2, O[1], O[2] - L / 2)
        t_ = (O[0] + sx / 2, O[1] + thickness, O[2] + L / 2)
        out.append(placed(O, lat, nrm, F, (sx, thickness, L), texfn(f, t_, seed + 10 + n)))
    return out


BONES_RAW = {}


def ring(k, s0, th):
    D.set_bone('ring%d' % k)
    L = th * 0.5
    gap = th * 0.12
    S = pos(s0)
    BONES_RAW['ring%d' % k] = ('ring%d' % (k - 1) if k else None, (float(S[0]), float(S[1]), float(S[2])))
    U, Y, F = axes(pos(s0 + L) - S)
    out = []
    tone = (-0.06, 0.04, 0.0, 0.08, -0.03)[k % 5]
    plate = lambda f, t_, sd: skin_tex(f, t_, sd, tone, 6.5 + (k % 3) * 0.5, VOID)
    if k % 4 == 2:                                   # a cracked ring: acid shows through the plate
        plate = lambda f, t_, sd: veined(skin_tex(f, t_, sd, tone, 6.0, VOID), f, t_, sd + 3, 0.9, faces=("front", "back", "left", "right", "top"))
    out += octa(S, U, Y, F, th, L, 100 + k * 17, plate)
    if k % 5 == 3:                                   # a wound: raw acid weeping through a frame of broken plate
        sg = 1 if k % 2 else -1
        out.append(box(S, U, Y, F, (4, th * 0.46, L * 0.7), lambda f, t_, sd: skin_tex(f, t_, sd, 0.02, 4.0, VOID), 800 + k, dx=sg * (th / 2 + 0.2), dy=th * 0.04 - th * 0.23, dz=L * 0.5))
        out.append(box(S, U, Y, F, (2, th * 0.32, L * 0.5), lambda f, t_, sd: glow_slab(f, t_, sd), 810 + k, dx=sg * (th / 2 + 3.2), dy=-th * 0.16, dz=L * 0.5))
    # keel crest: a raised plate down the back, with the spike on it
    out.append(box(S, U, Y, F, (th * 0.26, 5, L * 0.78), lambda f, t_, sd: skin_tex(f, t_, sd, 0.14, 4.5, SPIKE), 200 + k, dy=th / 2 - 1, dz=L / 2))
    # flank vents: a lit slit set in each side plate, ringed in a frame of plate
    for sgn in (-1, 1):
        out.append(box(S, U, Y, F, (3.2, th * 0.3, L * 0.5), lambda f, t_, sd: skin_tex(f, t_, sd, 0.05, 4.0, VOID), 300 + k * 3 + sgn, dx=sgn * (th / 2 + 0.3), dy=-th * 0.15, dz=L * 0.5))
        out.append(box(S, U, Y, F, (1.5, th * 0.2, L * 0.34), lambda f, t_, sd: glow_slab(f, t_, sd), 400 + k * 3 + sgn, dx=sgn * (th / 2 + 2.6), dy=-th * 0.1, dz=L * 0.5))
    # the soft joint to the next ring: dark, ribbed, a lit seam round it
    out.append(box(S, U, Y, F, (th * 0.62, th * 0.62, gap + 2), joint_glow, 500 + k, dy=-th * 0.31, dz=L + gap / 2))
    out += octa(S + F * (L - 3), U, Y, F, th + 4, 3.5, 650 + k, lambda f, t_, sd: skin_tex(f, t_, sd, 0.1, 4.0, SPIKE), thickness=3, core=0.0)[1:]
    if k % 3 == 1:                                   # a rusted containment collar (the lab's, grown into her)
        out += octa(S + F * (L * 0.18), U, Y, F, th + 7, 4.5, 600 + k, rust_tex, thickness=3.5, core=0.0)[1:]
    sp_h = int(round(th * (0.8, 0.55, 0.68, 0.5, 0.74)[k % 5]))
    sp_w = max(5, int(round(th * 0.26)))
    out += crossed_spike(S + Y * (th / 2 + 4) + F * (L * 0.5), unit(Y * 1.0 - F * 0.3), sp_w, sp_h, 700 + k, 3, pal_=SPIKE)
    return out, L + gap


def seg(p0, p1, o, wid, thk, seed, pal=VOID, step=5.5, base=0.05):
    """A box between two points, thickness turned toward o (right-handed frame)."""
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    V = unit(p1 - p0)
    W = o - V * np.dot(o, V)
    W = unit(W)
    U = unit(np.cross(V, W))
    Lr = float(np.linalg.norm(p1 - p0)) + 0.6
    return placed(p0 - V * 0.3, U, V, W, (wid, Lr, thk), skin_tex((0, 0, 0), (wid, Lr, thk), seed, base, step, pal))


def horn(p0, dirs, lens, ws, o, seed):
    out = []
    p = np.asarray(p0, float)
    for i, (d, ln, w) in enumerate(zip(dirs, lens, ws)):
        q = p + unit(d) * ln
        out.append(seg(p, q, o, w, w, seed + i, HORN if False else VOID, 4.5, 0.1))
        p = q
    out += crossed_spike(p, unit(dirs[-1]), max(6, int(ws[-1] + 3)), 20, seed + 9, 4, pal_=SPIKE)
    q = np.asarray(p0, float) + unit(dirs[0]) * lens[0] * 0.9
    for j, (side, ln2) in enumerate(((1, 16), (-1, 12))):
        out += crossed_spike(q + o * (ws[0] * 0.3), unit(o * 0.6 + dirs[1] * 0.5 + np.array([0, side * 0.5, 0])), 6, ln2, seed + 20 + j, 2, pal_=SPIKE)
    return out


LAST = ['ring0']
PETAL_O = {}


def maw(S, Fdir, th):
    """The head: a skull ring, six petal-jaws curved out round an open throat, teeth down their insides, four horns swept back behind."""
    U, Y, F = axes(Fdir)
    D.set_bone('head')
    BONES_RAW['head'] = (LAST[0], (float(S[0]), float(S[1]), float(S[2])))
    hw = th * 1.25
    L = th * 1.1
    out = octa(S, U, Y, F, hw, L, 1000, lambda f, t_, sd: skin_tex(f, t_, sd, 0.04, 7.0, VOID), thickness=6, core=0.72)
    out.append(box(S, U, Y, F, (hw * 0.3, 7, L * 0.8), lambda f, t_, sd: skin_tex(f, t_, sd, 0.14, 5.0, SPIKE), 1010, dy=hw / 2 - 1, dz=L * 0.5))
    front = S + F * L
    cen = front - Y * 0.0
    # the throat: three lit discs sinking into the dark
    for i, (sz, dz) in enumerate(((0.62, L - 1.5), (0.44, L - 6), (0.26, L - 11))):
        out.append(box(S - Y * (hw * sz * 0.5), U, Y, F, (hw * sz, hw * sz, 2.5), lambda f, t_, sd: glow_slab(f, t_, sd), 1020 + i, dz=dz))
    r0 = hw * 0.4
    n_pet = 6
    for n in range(n_pet):
        a = math.radians(90 + n * 360 / n_pet)
        o = unit(U * math.cos(a) + Y * math.sin(a))
        D.set_bone('petal%d' % n)
        BONES_RAW['petal%d' % n] = ('head', tuple(float(v) for v in (front + o * r0 - F * 2)))
        PETAL_O[n] = (float(o[0]), float(o[1]), float(o[2]))
        Lp = th * 1.2
        w0 = hw * 0.52
        b0 = front + o * r0 - F * 2
        p1 = b0 + F * (Lp * 0.42) + o * (Lp * 0.42 * math.tan(math.radians(20)))
        p2 = p1 + F * (Lp * 0.36) + o * (Lp * 0.36 * math.tan(math.radians(40)))
        p3 = p2 + F * (Lp * 0.26) - o * (Lp * 0.26 * math.tan(math.radians(35)))
        out.append(seg(b0, p1, o, w0, 9, 1100 + n * 13, VOID, 6.0, 0.05))
        out.append(seg(p1 - unit(p1 - b0) * 0.5, p2, o, w0 * 0.66, 6, 1150 + n * 13, VOID, 5.0, 0.1))
        out.append(seg(p2 - unit(p2 - p1) * 0.5, p3, o, w0 * 0.4, 4, 1180 + n * 13, VOID, 4.0, 0.14))
        lat = unit(np.cross(unit(p2 - p1), o))
        for j, (f_, ha) in enumerate(((-0.28, 11), (0.0, 14), (0.28, 11))):          # two rows of teeth along the inside, long in the middle
            for row, (frac, base_pt, vdir) in enumerate(((0.55, b0, unit(p1 - b0)), (0.4, p1, unit(p2 - p1)))):
                bp = base_pt + vdir * (Lp * 0.5 * frac) + lat * (f_ * w0) - o * (4.5 if row == 0 else 3)
                out += crossed_spike(bp, unit(-o * 0.75 + F * 0.65), 4, ha - 2 * row, 1200 + n * 20 + j * 3 + row, 0, pal_=BONE)
    for sgn in (-1, 1):                                    # horns: the upper pair long and swept back, the lower pair short
        for k, (up, ln) in enumerate(((0.55, 1.0), (-0.32, 0.7))):
            o = unit(U * sgn * 0.7 + Y * up)
            p0 = S + U * sgn * hw * 0.36 + Y * up * hw * 0.36 + F * L * 0.35
            dirs = (unit(o * 1.0 - F * 0.15), unit(o * 0.65 - F * 0.75 + Y * 0.15 * up), unit(o * 0.15 - F * 1.0 + Y * 0.3 * up))
            out += horn(p0, dirs, (28 * ln, 32 * ln, 30 * ln), (17 * ln + 2, 13 * ln + 2, 9 * ln + 1), o, 1500 + k * 40 + (sgn + 1) * 7)
    for sgn in (-1, 1):                                    # sensory pits above the jaws
        out.append(box(S, U, Y, F, (7, 6, 2.5), lambda f, t_, sd: glow_slab(f, t_, sd), 1700 + sgn, dx=sgn * hw * 0.27, dy=hw * 0.28, dz=L - 0.8))
    return out


SH = [0.0]


def bones():
    return {n: (par, (pv[0], pv[1] + SH[0], pv[2])) for n, (par, pv) in BONES_RAW.items()}


def build_parts():
    BONES_RAW.clear()
    parts = []
    s = 0.0
    k = 0
    while True:
        th = thick(s / TOTAL)
        if s + th * 1.05 > TOTAL - 62:
            break
        out, adv = ring(k, s, th)
        parts += out
        s += adv
        k += 1
        LAST[0] = 'ring%d' % (k - 1)
    parts += maw(pos(s), pos(TOTAL) - pos(s), thick(s / TOTAL))
    SH[0] = 0.0                                    # the floor is y 0: the tail stays buried, like the sandworm's
    return parts


def ANIMS():
    """Sandworm-style clips: the whole column bends (every ring takes a share, so the arc is the sum), waves travel up it from the floor,
    the root (ring0) sinks under the floor to dive and bursts out to emerge. Editor degrees and pixels; -x bends the head forward (+z)."""
    sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..")))
    from dwemer_anims import A, wave, pose
    Z = [0, 0, 0]
    K = sum(1 for n in BONES_RAW if n.startswith("ring"))
    DEEP = -330
    V0 = min(k for k in range(K) if BONES_RAW["ring%d" % k][1][1] > -15)     # the first ring above the floor: buried rings never bend
    U = lambda k: max(0.0, (k - V0) / (K - 1 - V0))

    def body(keys, head=None, root=None, mouth=None):
        """keys: [(t, fn(u) -> [x, y, z])] with u 0 (floor) .. 1 (neck); head/root/mouth: key lists."""
        out = {}
        for k in range(V0, K):
            u = U(k)
            out["ring%d" % k] = {"rotation": [(t, [round(v, 2) for v in fn(u)]) for t, fn in keys]}
        out.setdefault("ring0", {})
        if head:
            out["head"] = {"rotation": head}
        if root:
            out["ring0"]["position"] = root
        if mouth:
            for n, (ox, oy, oz) in PETAL_O.items():
                out["petal%d" % n] = {"rotation": [(t, [round(-oy * a, 2), 0, round(ox * a, 2)]) for t, a in mouth]}
        return out

    def travel(amp_x, amp_z, length, cycles, lag, grow=1.0):
        """A wave climbing the body: each ring a phase later, bigger toward the head."""
        out = {}
        out["ring0"] = {}
        for k in range(V0, K):
            u = U(k)
            g = (0.35 + 0.65 * u) ** grow
            out["ring%d" % k] = {"rotation": wave([amp_x * g, 0, amp_z * g], length, cycles, -k * lag)}
        return out

    def mouth_wave(base, amp, length, cycles):
        return {"petal%d" % n: {"rotation": wave([-oy * amp, 0, ox * amp], length, cycles, n * 0.4, [-oy * base, 0, ox * base])}
                for n, (ox, oy, oz) in PETAL_O.items()}

    # ---- idle: a big slow sway climbing the column, the head hunting, the maw breathing
    idle = travel(5, 7, 4.0, 1, 0.55)
    idle["ring0"]["position"] = wave([0, 6, 0], 4.0, 2)
    idle["head"] = {"rotation": wave([10, 28, 6], 4.0, 1, -K * 0.55 - 0.6)}
    idle.update(mouth_wave(10, 10, 2.0, 2))
    # ---- crawl (moving surfaced): half sunk, ploughing, a fast S travelling up it, head low and forward
    crawl = travel(6, 13, 1.2, 1, 0.75)
    for k in range(V0, K):
        crawl["ring%d" % k]["rotation"] = [(t, [v[0] - 2.5, v[1], v[2]]) for t, v in crawl["ring%d" % k]["rotation"]]
    crawl["ring0"]["position"] = wave([0, 10, 0], 1.2, 2, 0, [0, -120, 0])
    crawl["head"] = {"rotation": wave([8, 20, 0], 1.2, 1, -K * 0.75, [-10, 0, 0])}
    crawl.update(mouth_wave(14, 14, 0.6, 1))
    # ---- submerged: under the floor, hidden
    sub = {"ring0": {"position": [(0, [0, DEEP, 0]), (2.0, [0, DEEP, 0])]}}
    # ---- strike: coil back into an S, hold quivering, whip forward and down, bite, recoil
    S = lambda u: [14 * (1 - u) - 18 * u, 0, 0]          # rest of the coil: base leans back, neck hooks forward (an S)
    strike = body([(0, lambda u: Z), (0.55, lambda u: [4 + 4 * u, 0, 0]), (0.8, lambda u: [5 + 5 * u, 2 * u, 0]),
                   (0.9, lambda u: [5 + 5 * u, -2 * u, 0]), (1.05, lambda u: [-3 - 6 * u, 0, 0]), (1.25, lambda u: [-2 - 5 * u, 0, 0]),
                   (1.6, lambda u: [2 * u, 0, 0]), (2.2, lambda u: Z)],
                  head=pose((0, Z), (0.55, [34, 0, 0]), (0.9, [40, 0, 0]), (1.05, [-30, 0, 0]), (1.25, [-18, 0, 0]), (1.6, [6, 0, 0]), (2.2, Z)),
                  root=pose((0, Z), (0.55, [0, 18, -14]), (0.9, [0, 22, -16]), (1.05, [0, -10, 40]), (1.25, [0, -14, 46]), (1.7, [0, 0, 10]), (2.2, Z)),
                  mouth=[(0, 0), (0.5, 30), (0.9, 52), (1.02, 60), (1.1, -10), (1.3, 6), (2.2, 0)])
    # ---- spew: rear tall, swell and lean back, three jerking spits forward and down
    sp = [(0, lambda u: Z), (0.8, lambda u: [3 + 3 * u, 0, 0]), (1.6, lambda u: [4 + 4 * u, 0, 0])]
    for i, t0 in enumerate((1.7, 2.0, 2.3)):
        sp += [(t0, lambda u, i=i: [-2 - 4 * u, (i - 1) * 4 * u, 0]), (t0 + 0.15, lambda u: [3 + 2 * u, 0, 0])]
    sp += [(3.0, lambda u: Z)]
    head_sp = [(0, Z), (0.8, [26, 0, 0]), (1.6, [32, 0, 0])]
    mouth_sp = [(0, 0), (0.8, 20), (1.6, 40)]
    for t0 in (1.7, 2.0, 2.3):
        head_sp += [(t0, [-28, 0, 0]), (t0 + 0.15, [14, 0, 0])]
        mouth_sp += [(t0, 64), (t0 + 0.15, 18)]
    head_sp += [(3.0, Z)]
    mouth_sp += [(3.0, 0)]
    spew = body(sp, head=head_sp, root=pose((0, Z), (0.8, [0, 26, -10]), (1.6, [0, 30, -14]), (2.4, [0, 24, 0]), (3.0, Z)), mouth=mouth_sp)
    # ---- shriek: thrust to full height, head thrown up, maw flared wide, the whole column shuddering side to side
    sh = [(0, lambda u: Z), (0.6, lambda u: [10 * u, 0, 0])]
    for i in range(10):
        sh.append((0.75 + i * 0.17, lambda u, s=(1 if i % 2 else -1): [10 * u, 0, s * 4 * (0.4 + u)]))
    sh += [(2.6, lambda u: [6 * u, 0, 0]), (3.2, lambda u: Z)]
    shriek = body(sh, head=pose((0, Z), (0.6, [46, 0, 0]), (1.6, [52, 12, 0]), (2.5, [48, -10, 0]), (3.2, Z)),
                  root=pose((0, Z), (0.6, [0, 48, 0]), (2.5, [0, 44, 0]), (3.2, Z)),
                  mouth=[(0, 0), (0.6, 60), (0.8, 72), (2.5, 66), (3.2, 0)])
    # ---- dive: rise, arch right over (the arc runs up the body), head first into the floor ahead, the column pours in after it
    dive = body([(0, lambda u: Z), (0.45, lambda u: [6 * u, 0, 0]), (0.85, lambda u: [-9 - 9 * u, 0, 0]), (1.25, lambda u: [-14 - 12 * u, 0, 0]),
                 (2.0, lambda u: [-14 - 12 * u, 0, 0])],
                head=pose((0, Z), (0.45, [24, 0, 0]), (0.85, [-30, 0, 0]), (2.0, [-40, 0, 0])),
                root=pose((0, Z), (0.45, [0, 34, -8]), (0.85, [0, 20, 30]), (1.25, [0, -110, 70]), (1.8, [0, DEEP, 90]), (2.0, [0, DEEP, 90])),
                mouth=[(0, 0), (0.45, 40), (0.85, -12), (2.0, -12)])
    # ---- emerge: bursts straight up from under the floor past full height, maw blown open, whips down and settles
    emerge = body([(0, lambda u: [4 * u, 0, 0]), (0.5, lambda u: [4 * u, 0, 0]), (1.0, lambda u: [5 * u, 0, 0]), (1.3, lambda u: [-6 - 8 * u, 0, 0]),
                   (1.6, lambda u: [4 + 3 * u, 0, 0]), (1.9, lambda u: [-2 * u, 0, 0]), (2.3, lambda u: Z)],
                  head=pose((0, [30, 0, 0]), (1.0, [44, 0, 0]), (1.3, [-24, 0, 0]), (1.6, [10, 0, 0]), (2.3, Z)),
                  root=pose((0, [0, DEEP, 0]), (0.5, [0, DEEP * 0.6, 0]), (1.0, [0, 64, 0]), (1.3, [0, 36, 10]), (1.6, [0, -6, 0]), (2.3, Z)),
                  mouth=[(0, -10), (0.85, 30), (1.05, 70), (1.3, 40), (1.6, 12), (2.3, 0)])
    # ---- death: thrashes, shrieks, topples sideways (the bend climbs the column) and crashes along the floor, then sinks
    death = body([(0, lambda u: Z), (0.35, lambda u: [6 * u, 0, 10 * u]), (0.7, lambda u: [-4 * u, 0, -12 * u]), (1.05, lambda u: [6 * u, 0, 10 * u]),
                  (1.4, lambda u: [4 * u, 0, -2 * u]), (2.2, lambda u: [-2, 0, -9 - 4 * u]), (2.5, lambda u: [-1, 0, -8 - 3 * u]),
                  (3.5, lambda u: [-2, 0, -9 - 4 * u])],
                 head=pose((0, Z), (0.35, [30, 20, 0]), (0.7, [20, -24, 0]), (1.4, [50, 0, 0]), (2.2, [-20, 0, -20]), (3.5, [-30, 0, -24])),
                 root=pose((0, Z), (1.4, [0, 20, 0]), (2.2, [0, -6, 0]), (2.5, [0, 2, 0]), (3.5, [0, -40, 0])),
                 mouth=[(0, 0), (0.35, 50), (0.7, 20), (1.4, 70), (2.2, 30), (3.5, -15)])
    return [A("idle", 4.0, True, idle), A("crawl", 1.2, True, crawl), A("submerged", 2.0, True, sub), A("strike", 2.2, False, strike),
            A("spew", 3.0, False, spew), A("shriek", 3.2, False, shriek), A("dive", 2.0, "hold", dive), A("emerge", 2.3, False, emerge),
            A("death", 3.5, "hold", death)]
