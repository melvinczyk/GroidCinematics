"""Sump Wyrm: huge ringed waste-worm reared out of its coil. Rings of black plate with glowing joints, flank vents, a back of spikes,
rusted containment collars, a lamprey maw. Faces +z (head toward the viewer's default camera)."""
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


PATH = [(-120, 0, -130), (-92, 0, -96), (-52, 0, -86), (-14, 0, -108), (30, 0, -104), (66, 0, -66), (72, 0, -14), (52, 0, 34), (12, 0, 52),
        (-10, 8, 62), (-16, 40, 80), (-12, 84, 100), (-4, 126, 120), (0, 156, 146), (0, 168, 178)]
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
    L = th * 0.85
    gap = th * 0.2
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
    D.set_bone('ring0')
    t0 = pos(0.0)
    parts += crossed_spike(t0 + np.array([0, 4, 0]), unit(pos(0) - pos(18)), 9, 30, 950, 4, pal_=SPIKE)
    parts += maw(pos(s), pos(TOTAL) - pos(s), thick(s / TOTAL))
    import render
    SH[0] = -float(render.points(parts)[:, 1].min())
    return G.drop_to_ground(parts)


def ANIMS():
    """Sump Wyrm clips, in the manner of Bosses Rise's sandworm: whole-body travelling waves (every ring a phase later), a root that sinks
    under the floor (dive, submerged) and bursts back out (emerge), rear-and-lunge attacks. Editor degrees and pixels; ring0 is the chain's root."""
    sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..")))
    from dwemer_anims import A, wave, pose
    Z = [0, 0, 0]
    K = sum(1 for n in BONES_RAW if n.startswith("ring"))
    NECK = list(range(K - 6, K))
    DEEP = -240

    def ring_of(fn):
        return {"ring%d" % k: fn(k, k in NECK, (k - (K - 6)) / 5.0 if k in NECK else 0.0) for k in range(K)}

    def petals(fn):
        return {"petal%d" % n: {"rotation": fn(-oy, ox, n)} for n, (ox, oy, oz) in PETAL_O.items()}

    # ---- loops
    idle = ring_of(lambda k, nk, f: {"rotation": wave([4.5 if nk else 1.5, 4 if nk else 2, 2.5 if nk else 1], 5.0, 1, k * 0.55)})
    idle["ring0"]["position"] = wave([0, 3, 0], 5.0, 1)
    idle["head"] = {"rotation": wave([7, 14, 3], 5.0, 1, K * 0.55 + 0.8)}
    idle.update(petals(lambda lx, lz, n: wave([9 * lx, 0, 9 * lz], 2.5, 2, n * 0.5)))
    crawl = ring_of(lambda k, nk, f: {"rotation": wave([5 if nk else 3, 9 if nk else 7, 3], 2.2, 1, k * 0.8)})
    crawl["ring0"]["position"] = wave([0, 5, 0], 1.1, 2)
    crawl["head"] = {"rotation": wave([9, 22, 4], 2.2, 1, K * 0.8 + 0.6)}
    crawl.update(petals(lambda lx, lz, n: wave([14 * lx, 0, 14 * lz], 1.1, 2, n * 0.7)))
    sub = ring_of(lambda k, nk, f: {"rotation": wave([2, 6, 0], 2.0, 1, k * 0.6)})
    sub["ring0"]["position"] = [(0, [0, DEEP, 0]), (2.0, [0, DEEP, 0])]
    # ---- the attack: coil tightens and the neck draws back, holds, lunges, drops
    strike = {}
    for k in range(K):
        f = (k - (K - 6)) / 5.0 if k in NECK else 0.0
        a = 5 if k in NECK else 1.5
        strike["ring%d" % k] = {"rotation": pose((0, Z), (0.7, [a * 1.0, 0, 0]), (1.0, [a * 1.15, 3 * f, 0]), (1.18, [-a * 1.9, 0, 0]), (1.45, [-a * 1.3, 0, 0]), (2.4, Z))}
    strike["ring0"]["position"] = pose((0, Z), (1.0, [0, 6, -8]), (1.18, [0, 0, 36]), (1.5, [0, 0, 24]), (2.4, Z))
    strike["head"] = {"rotation": pose((0, Z), (1.0, [22, 0, 0]), (1.18, [-34, 0, 0]), (1.5, [-12, 0, 0]), (2.4, Z))}
    strike.update(petals(lambda lx, lz, n: pose((0, Z), (0.9, [26 * lx, 0, 26 * lz]), (1.12, [38 * lx, 0, 38 * lz]), (1.22, [-8 * lx, 0, -8 * lz]), (1.5, [6 * lx, 0, 6 * lz]), (2.4, Z))))
    # ---- spew: draw back and swell, shudder, jerk forward as it spits
    spew = {}
    for k in range(K):
        a = 4 if k in NECK else 1
        spew["ring%d" % k] = {"rotation": pose((0, Z), (0.7, [a, 0, 0]), (1.3, [a * 1.2, 2.5, 0]), (1.7, [-a * 1.3, 0, 0]), (2.2, [-a * 0.4, 0, 0]), (3.0, Z))}
    spew["ring0"]["position"] = pose((0, Z), (1.3, [0, 8, -10]), (1.7, [0, 0, 18]), (3.0, Z))
    spew["head"] = {"rotation": pose((0, Z), (0.7, [20, 0, 0]), (1.3, [26, 0, 0]), (1.7, [-26, 0, 0]), (2.2, [-8, 0, 0]), (3.0, Z))}
    spew.update(petals(lambda lx, lz, n: pose((0, Z), (0.7, [14 * lx, 0, 14 * lz]), (1.3, [36 * lx, 0, 36 * lz]), (1.7, [-10 * lx, 0, -10 * lz]), (2.2, [4 * lx, 0, 4 * lz]), (3.0, Z))))
    # ---- shriek: rear to full height, flare, shake
    shriek = {}
    for k in range(K):
        a = 3 if k in NECK else 0
        shriek["ring%d" % k] = {}
        shriek["ring%d" % k]["rotation"] = pose((0, Z), (0.8, [a, 0, 0]), (1.0, [a, 5, 0]), (1.2, [a, -5, 0]), (1.4, [a, 5, 0]), (1.6, [a, -5, 0]), (1.8, [a, 5, 0]), (2.0, [a, -5, 0]), (2.2, [a, 4, 0]), (2.4, [a, 0, 0]), (3.2, Z))
    shriek["ring0"]["position"] = pose((0, Z), (0.8, [0, 14, 0]), (2.4, [0, 14, 0]), (3.2, Z))
    shriek["head"] = {"rotation": pose((0, Z), (0.8, [30, 0, 0]), (1.2, [34, 10, 0]), (1.6, [30, -10, 0]), (2.0, [34, 10, 0]), (2.4, [30, 0, 0]), (3.2, Z))}
    shriek.update(petals(lambda lx, lz, n: pose((0, Z), (0.8, [40 * lx, 0, 40 * lz]), (1.2, [48 * lx, 0, 48 * lz]), (2.4, [44 * lx, 0, 44 * lz]), (3.2, Z))))
    # ---- dive: rear, arch over, the head goes first and the whole body follows under the floor
    dive = {}
    for k in range(K):
        a = 6 if k in NECK else 0
        dive["ring%d" % k] = {"rotation": pose((0, Z), (0.5, [a * 1.4, 0, 0]), (1.0, [-a * 2.4, 0, 0]), (1.9, [-a * 2.0, 0, 0]), (2.0, [-a * 2.0, 0, 0]))}
    dive["ring0"]["position"] = pose((0, Z), (0.5, [0, 10, -6]), (1.0, [0, 0, 14]), (1.9, [0, DEEP, 22]), (2.0, [0, DEEP, 22]))
    dive["head"] = {"rotation": pose((0, Z), (0.5, [16, 0, 0]), (1.0, [-30, 0, 0]), (2.0, [-30, 0, 0]))}
    dive.update(petals(lambda lx, lz, n: pose((0, Z), (0.5, [24 * lx, 0, 24 * lz]), (1.0, [-12 * lx, 0, -12 * lz]), (2.0, [-12 * lx, 0, -12 * lz]))))
    # ---- emerge: from under the floor, bursting past full height, then settling
    emerge = {}
    for k in range(K):
        a = 6 if k in NECK else 0
        emerge["ring%d" % k] = {"rotation": pose((0, [-a * 2.0, 0, 0]), (0.8, [-a * 2.0, 0, 0]), (1.3, [a * 1.6, 0, 0]), (1.7, [-a * 0.8, 0, 0]), (2.3, Z))}
    emerge["ring0"]["position"] = pose((0, [0, DEEP, 22]), (0.8, [0, DEEP * 0.5, 14]), (1.3, [0, 26, 0]), (1.7, [0, -4, 0]), (2.3, Z))
    emerge["head"] = {"rotation": pose((0, [-30, 0, 0]), (0.8, [-30, 0, 0]), (1.3, [26, 0, 0]), (1.7, [-8, 0, 0]), (2.3, Z))}
    emerge.update(petals(lambda lx, lz, n: pose((0, [-12 * lx, 0, -12 * lz]), (1.0, [-12 * lx, 0, -12 * lz]), (1.35, [46 * lx, 0, 46 * lz]), (1.9, [10 * lx, 0, 10 * lz]), (2.3, Z))))
    # ---- death: thrashes, the neck sags, the whole worm slumps and sinks
    death = {}
    for k in range(K):
        a = 4 if k in NECK else 1.5
        death["ring%d" % k] = {"rotation": pose((0, Z), (0.4, [a * 1.2, 8, 0]), (0.9, [-a * 1.5, -9, 0]), (1.4, [a, 7, 0]), (2.2, [-a * 3.0, 0, 0]), (3.5, [-a * 4.0, 4, 0]))}
    death["ring0"]["position"] = pose((0, Z), (1.4, [0, 6, 0]), (3.5, [0, -60, 10]))
    death["head"] = {"rotation": pose((0, Z), (0.9, [-14, 18, 0]), (2.2, [-50, 0, 0]), (3.5, [-70, 0, 0]))}
    death.update(petals(lambda lx, lz, n: pose((0, Z), (0.5, [30 * lx, 0, 30 * lz]), (1.5, [18 * lx, 0, 18 * lz]), (3.5, [-30 * lx, 0, -30 * lz]))))
    return [A("idle", 5.0, True, idle), A("crawl", 2.2, True, crawl), A("submerged", 2.0, True, sub), A("strike", 2.4, False, strike), A("spew", 3.0, False, spew),
            A("shriek", 3.2, False, shriek), A("dive", 2.0, "hold", dive), A("emerge", 2.3, False, emerge), A("death", 3.5, "hold", death)]
