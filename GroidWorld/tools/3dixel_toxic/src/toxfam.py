"""The Toxic bestiary's shared kit: one design language for every grand miniboss (black plate, acid-green only in vents, seams and organs,
rusted containment collars, spiked keels). Built on the Sump Wyrm's parts (wyrm/model.py) and the void-dragon example's helpers (dragonkit.py)."""
import math, os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dragonkit as D
from dragonkit import unit, placed, skin_tex, crossed_spike, VOID, HORN, GLOW, FACES, face_size, to_rgb, hexc, light_tone, noise_field
from wyrm.model import glow_slab, rust_tex, joint_glow, SPIKE, RUST, seg, UP
from toxkit import BONE, veined
import geoview as G


def Rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def Ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def Rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def frm(yaw=0, pitch=0, roll=0):
    """Axes (U, Y, F) of a box turned by yaw about up, pitch (nose up positive), roll about its own heading."""
    R = Ry(math.radians(yaw)) @ Rx(-math.radians(pitch)) @ Rz(math.radians(roll))
    return R[:, 0], R[:, 1], R[:, 2]


def P_(*c):
    return [hexc(x) for x in c]


ROACH = P_("#0e0605", "#180a07", "#26100a", "#38170d", "#4d2010", "#662a14", "#823718", "#a04a1d", "#c26126", "#e08a3a")
ABYSS = P_("#05080d", "#0a111a", "#101a28", "#172538", "#20344a", "#2c4560", "#3c5a78", "#52708e", "#6c88a4", "#8aa3bb")
TOAD = P_("#15170a", "#1f220e", "#2c3213", "#3b4319", "#4d5820", "#626f28", "#798832", "#92a13f", "#adb953", "#c8d274")
LEATHER = P_("#120d12", "#1b141b", "#281c27", "#382737", "#4b3649", "#60475d", "#765b73", "#8e7189", "#a78aa1", "#c0a5ba")
STEEL = P_("#0b0d10", "#12161b", "#1a2027", "#242d37", "#313d4a", "#415161", "#546879", "#6c8296", "#8aa0b3", "#aebfce")
HAZARD = P_("#1a1604", "#2e2808", "#4a400c", "#6f6010", "#968016", "#c4a81d", "#e8cc2e", "#fff06a")
PINKFLESH = P_("#1d0a0c", "#32101a", "#4c1826", "#6a2434", "#8c3446", "#ae4a58", "#cc6a74", "#e69096")
YELLOWG = P_("#4a3f06", "#8a7410", "#c9ac18", "#f2d426", "#ffee55", "#fff7a0", "#fffde0")
REDG = P_("#3a0a0a", "#701414", "#b32020", "#e63a2a", "#ff6a4a", "#ffa890", "#ffe0d6")
GREENWHITE = P_("#0f4a0a", "#1d7a10", "#35b01a", "#58dd25", "#86ff45", "#d0ffb0", "#ffffff")
LIGHTNING = P_("#0b2a4a", "#145b8f", "#2a9ad6", "#5fd0ff", "#a8ecff", "#e0fbff", "#ffffff")
D.THEME.update(kind="plates", pal=VOID, spk=SPIKE, rust=RUST, glow=GLOW, flesh=D.FLESH)
LIGHT_OFF = {"top": 1, "front": 0, "left": 0, "right": -1, "back": -1, "bottom": -2}


def tex_kind(kind, pal, off=0, step=5.0):
    """Texture patterns that aren't the worm's plates: smooth ridged chitin, glossy scale, warty dome, wrinkled leather, panelled metal."""
    from kit import keeled_scales, domed_scales
    n = len(pal)

    def fn(f, t_, sd):
        tex = {}
        for i, face in enumerate(FACES):
            h, w = face_size(f, t_, face)
            seed = sd + i * 5
            if kind == "scale":
                idx, _ = keeled_scales(h, w, seed, n=n, step=4.2, direction="down")
            elif kind == "dome":
                idx, _ = domed_scales(h, w, seed, n=n, step=4.4, jitter=1.4)
            elif kind == "leather":
                idx, _ = domed_scales(h, w, seed, n=n, step=7.5, jitter=2.2)
                rr = np.arange(h)[:, None]
                idx = idx - ((rr % 11 == 0) & (noise_field(h, w, seed + 3, 3) > 0.45)).astype(int)
            elif kind == "chitin":
                L = D.face_light(face, h, w, seed)
                xs = np.arange(w)[None, :]
                ys = np.arange(h)[:, None]
                streak = 0.35 * np.sin(xs * 0.75 + 3.0 * noise_field(h, w, seed + 1, 5)) + np.where(ys % 9 == 0, -1.8, 0.0)
                gloss = 2.6 * np.exp(-(((xs - w * 0.26) / max(1.2, w * 0.05)) ** 2)) + 1.2 * np.exp(-(((ys - h * 0.2) / max(1.2, h * 0.07)) ** 2))
                idx = light_tone(np.clip(L * 0.9, 0, 1), streak * 0.7 + gloss, n)
            else:                                           # metal: bolted panels with a bevel, brushed
                L = D.face_light(face, h, w, seed, top=0.95, low=0.35)
                pw, ph = 11 + (sd % 3) * 2, 8 + (sd % 2) * 2
                ys, xs = np.mgrid[0:h, 0:w]
                ex = (xs % pw == 0) | (xs % pw == pw - 1)
                ey = (ys % ph == 0) | (ys % ph == ph - 1)
                d = np.where(ex | ey, -1.6, 0.0) + np.where((xs % pw == 1) | (ys % ph == 1), 0.9, 0.0)
                d = d + np.where(((xs % pw == 2) & (ys % ph == 2)) | ((xs % pw == pw - 3) & (ys % ph == ph - 3)), 1.8, 0.0)
                d = d + 0.35 * (noise_field(h, w, seed + 2, 2) - 0.5) * 3
                idx = light_tone(L, d, n)
            tex[face] = to_rgb(np.clip(idx + LIGHT_OFF[face] + off, 0, n - 1), pal)
        return tex
    return fn


def T(base=0.0, step=6.0, pal=None):
    th = D.THEME
    kind = th.get("kind", "plates")
    pal_ = pal if pal is not None else th.get("pal", VOID)
    if kind == "plates":
        return lambda f, t_, sd: skin_tex(f, t_, sd, base, step, pal_)
    return tex_kind(kind, pal_, int(round(base * 7)), step)


def theme(kind, pal, spk, rust=None, glow=None, flesh=None):
    D.THEME.update(kind=kind, pal=pal, spk=spk, rust=rust or RUST, glow=glow or GLOW, flesh=flesh or D.FLESH)


def P(O, size, tex, seed, yaw=0, pitch=0, roll=0):
    """A box whose base centre is O (extends up its own Y), turned by yaw/pitch/roll. tex: a texture function (f, t, seed)."""
    U, Y, F = frm(yaw, pitch, roll)
    sx, sy, sz = (max(1, int(round(v))) for v in size)
    O = np.asarray(O, float)
    f = (O[0] - sx / 2, O[1], O[2] - sz / 2)
    t_ = (O[0] + sx / 2, O[1] + sy, O[2] + sz / 2)
    return placed(O, U, Y, F, (sx, sy, sz), tex(f, t_, seed))


def limb(pts, ths, seed, tex=None, hint=None, extra=0.6):
    """A chain of rods through points, thickness ths[i] for the segment i (a tuple (across, deep) or a number); each segment's thickness faces
    whichever of up / outward / forward is most across it."""
    out = []
    for i in range(len(pts) - 1):
        a, b = np.asarray(pts[i], float), np.asarray(pts[i + 1], float)
        V = unit(b - a)
        cands = [np.array([0, 1.0, 0]), np.array([1.0, 0, 0]), np.array([0, 0, 1.0])] if hint is None else [np.asarray(hint, float)]
        o = max(cands, key=lambda c: np.linalg.norm(c - V * np.dot(c, V)))
        w = ths[i] if not isinstance(ths[i], tuple) else ths[i][0]
        d = ths[i] if not isinstance(ths[i], tuple) else ths[i][1]
        out.append(_seg_tex(a, b, o, w, d, seed + i * 3, tex or T(0.0, 5.0)))
    return out


def _seg_tex(p0, p1, o, wid, thk, seed, tex):
    V = unit(p1 - p0)
    W = unit(o - V * np.dot(o, V))
    U = unit(np.cross(V, W))
    Lr = float(np.linalg.norm(p1 - p0)) + 0.6
    f, t_ = (0, 0, 0), (wid, Lr, thk)
    return placed(p0 - V * 0.3, U, V, W, (wid, Lr, thk), tex(f, t_, seed))


def ball(c, r, tex, seed, parts=3):
    """A rounded knob from crossed boxes (the playbook's 'plus-shaped' ball)."""
    c = np.asarray(c, float)
    out = []
    for i, (sx, sy, sz) in enumerate(((2 * r, r * 1.2, r * 1.6), (r * 1.6, r * 1.2, 2 * r), (r * 1.2, 2 * r, r * 1.6))[:parts]):
        out.append(P(c - np.array([0, sy / 2, 0]), (sx, sy, sz), tex, seed + i))
    return out


def spike(base, d, w, h, seed, glow=3, pal=None):
    return crossed_spike(np.asarray(base, float), unit(d), max(3, int(w)), int(h), seed, glow, pal_=pal or D.THEME.get('spk', SPIKE))


SHIFT = [0.0]


def finish(parts):
    import render
    SHIFT[0] = -float(render.points(parts)[:, 1].min())
    return G.drop_to_ground(parts)


def shifted(bones):
    """Bone pivots (our coordinates, before the ground drop) moved with the model."""
    return {n: (par, (pv[0], pv[1] + SHIFT[0], pv[2])) for n, (par, pv) in bones.items()}


set_bone = D.set_bone


from wyrm.model import octa, axes  # noqa: E402


def pillar(base, th, height, seed, texfn=None, thickness=4.5, tilt=None):
    """An octagonal pillar rising from base (its axis along +Y, or along `tilt`)."""
    F = np.array([0.0, 1.0, 0.0]) if tilt is None else unit(np.asarray(tilt, float))
    U, Yv, F = axes(F)
    return octa(np.asarray(base, float), U, Yv, F, th, height, seed, texfn or T(0.0, 6.0), thickness=min(thickness, th / 3), core=0.7)


def collar(base, th, seed, L=5, tilt=None):
    F = np.array([0.0, 1.0, 0.0]) if tilt is None else unit(np.asarray(tilt, float))
    U, Yv, F = axes(F)
    return octa(np.asarray(base, float), U, Yv, F, th + 7, L, seed, rust_tex, thickness=3.5, core=0.0)[1:]
