"""Arc Spider clips: idle, walk (tripod gait), attack (jab), charge (arcing), death."""
from acore import *
import math

LEG = [(s, k, ("r" if s > 0 else "l") + str(k)) for s in (1, -1) for k in range(3)]
TRI = {"r0": 0.0, "l1": 0.0, "r2": 0.0, "l0": 0.5, "r1": 0.5, "l2": 0.5}


def idle():
    n = 3.0; b = {}
    b["body"] = bone(pos=vec(0, sin(n, 2, 0.4), 0), rot=vec(sin(n, 2, 1.2), sin(n, 1, 2), sin(n, 1, 1.2, 0.25)))
    b["head"] = bone(rot=vec(sin(n, 2, 3, 0.25), K([(0, 0), (0.9, 0), (1.2, 22), (1.9, 22), (2.2, -18), (2.7, -18), (3.0, 0)]), 0))
    b["mast"] = bone(rot=vec(sin(n, 2, 2, 0.3), 0, sin(n, 1, 2.5)))
    b["arc"] = bone(scale=lambda t: 1 + 0.1 * math.sin(TAU * 3 * t / n) + 0.05 * math.sin(TAU * 7 * t / n), pos=vec(sin(n, 5, 0.25), sin(n, 4, 0.3), sin(n, 6, 0.25)))
    b["fin_r"] = bone(rot=vec(0, 0, sin(n, 3, 6, 0.1))); b["fin_l"] = bone(rot=vec(0, 0, sin(n, 3, -6, 0.1)))
    for s, k, nm in LEG:
        ph = k * 0.33 + (0 if s > 0 else 0.17)
        b["leg_" + nm] = bone(rot=vec(0, sin(n, 2, 2.5, ph), s * (1 + sin(n, 2, 1.5, ph))))
        b["shin_" + nm] = bone(rot=vec(0, 0, s * sin(n, 2, 2, ph + 0.2)))
    for e in ("eye_r", "eye_l"):
        b[e] = bone(scale=lambda t: 1 + 0.12 * math.sin(TAU * 2 * t / n))
    return clip(n, True, b)


def walk():
    n = 0.6667; b = {}
    b["body"] = bone(pos=vec(0, pulse(n, 2, 0.6, 0.0, -0.2, 1), 0), rot=vec(sin(n, 2, 1.2), sin(n, 1, 3), sin(n, 2, 1.8, 0.25)))
    b["head"] = bone(rot=vec(sin(n, 2, 3, 0.2), sin(n, 1, 4, 0.1), 0))
    b["mast"] = bone(rot=vec(sin(n, 2, 3.5, 0.3), 0, sin(n, 1, 4, 0.25)))
    b["arc"] = bone(scale=lambda t: 1 + 0.12 * math.sin(TAU * 4 * t / n), pos=vec(0, sin(n, 2, 0.5, 0.1), 0))
    for s, k, nm in LEG:
        ph = TRI[nm]
        b["leg_" + nm] = bone(rot=vec(0, lambda t, ph=ph, k=k: 22 * math.cos(TAU * (t / n + ph)) * (1 if k == 1 else -1 if False else 1), lambda t, ph=ph, s=s: s * 16 * max(0, math.sin(TAU * (t / n + ph)))))
        b["shin_" + nm] = bone(rot=vec(0, 0, lambda t, ph=ph, s=s: s * 12 * max(0, math.sin(TAU * (t / n + ph)))))
    return clip(n, True, b)


def attack():
    n = 0.75; b = {}
    th = K([(0, 0), (0.22, -4), (0.34, 7), (0.5, 3), (0.75, 0)], ease=[smooth, in_quad, smooth, smooth])
    b["body"] = bone(pos=vec(0, K([(0, 0), (0.22, -1.2), (0.34, 0.6), (0.75, 0)]), th), rot=vec(K([(0, 0), (0.22, -8), (0.34, 14), (0.75, 0)]), 0, 0))
    b["head"] = bone(rot=vec(K([(0, 0), (0.22, -22), (0.34, 24), (0.5, 10), (0.75, 0)]), 0, 0), pos=vec(0, 0, K([(0, 0), (0.22, -1), (0.34, 3), (0.75, 0)])))
    for s, k, nm in LEG:
        if k == 0:
            b["leg_" + nm] = bone(rot=vec(0, lambda t, s=s: s * K([(0, 0), (0.22, -25), (0.34, 38), (0.75, 0)])(t) * 0 + K([(0, 0), (0.22, 30), (0.34, -42), (0.5, -20), (0.75, 0)])(t), s * K([(0, 0), (0.22, 30), (0.34, 12), (0.75, 0)])(0)))
            b["leg_" + nm]["rot"] = vec(0, K([(0, 0), (0.22, 32), (0.34, -46), (0.5, -18), (0.75, 0)]), lambda t, s=s: s * K([(0, 0), (0.22, 34), (0.34, 8), (0.75, 0)])(t))
            b["shin_" + nm] = bone(rot=vec(0, 0, lambda t, s=s: s * K([(0, 0), (0.22, 20), (0.34, -10), (0.75, 0)])(t)))
    b["mast"] = bone(rot=vec(K([(0, 0), (0.22, 10), (0.34, -14), (0.55, 5), (0.75, 0)]), 0, 0))
    b["arc"] = bone(scale=lambda t: K([(0, 1), (0.22, 1.2), (0.34, 1.55), (0.75, 1)])(t))
    return clip(n, None, b)


def charge():
    n = 1.0; b = {}
    jit = lambda f, a: Cv(lambda t: a * math.sin(TAU * f * t / n + f))
    b["body"] = bone(pos=vec(jit(9, 0.18), -1.8 + jit(7, 0.12), jit(11, 0.15)) if False else vec(jit(9, 0.18), sin(n, 7, 0.12, 0, -1.8), jit(11, 0.15)), rot=vec(-4, jit(5, 1.5), jit(6, 1.2)))
    b["head"] = bone(rot=vec(-8, sin(n, 2, 6), 0))
    b["mast"] = bone(rot=vec(jit(8, 2), 0, jit(10, 2)), scale=lambda t: (1, 1 + 0.06 * math.sin(TAU * 6 * t / n), 1))
    b["arc"] = bone(scale=lambda t: 1.35 + 0.35 * math.sin(TAU * 6 * t / n) + 0.15 * math.sin(TAU * 17 * t / n), pos=vec(jit(13, 0.5), jit(9, 0.5), jit(15, 0.5)))
    b["fin_r"] = bone(rot=vec(0, 0, lambda t: 26 + 8 * math.sin(TAU * 12 * t / n)), scale=lambda t: (1, 1.2, 1))
    b["fin_l"] = bone(rot=vec(0, 0, lambda t: -26 - 8 * math.sin(TAU * 12 * t / n)), scale=lambda t: (1, 1.2, 1))
    for s, k, nm in LEG:
        b["leg_" + nm] = bone(rot=vec(0, 0, s * (7 + 0 * k)) if False else vec(0, jit(10 + k, 1.2), lambda t, s=s: s * (8 + 2 * math.sin(TAU * 10 * t / n))))
        b["shin_" + nm] = bone(rot=vec(0, 0, s * 10))
    for e in ("eye_r", "eye_l"): b[e] = bone(scale=lambda t: 1.3 + 0.3 * math.sin(TAU * 6 * t / n))
    return clip(n, True, b)


def death():
    n = 1.4; b = {}
    d = lambda t: smooth(t / 1.0)
    b["body"] = bone(pos=vec(0, lambda t: -5.5 * d(t), 0), rot=vec(lambda t: -6 * d(t), 0, lambda t: 16 * out_back(t / 0.8, 1.3)))
    b["head"] = bone(rot=vec(lambda t: 24 * d(t), lambda t: 18 * d(t), 0))
    b["mast"] = bone(rot=vec(lambda t: 18 * d(t), 0, lambda t: -38 * out_back(t / 0.9, 1.5)))
    b["arc"] = bone(scale=lambda t: 1 - 0.85 * smooth((t - 0.3) / 0.9) + (0.5 * math.sin(TAU * 9 * t) * (1 - d(t))))
    b["fin_r"] = bone(rot=vec(0, 0, lambda t: 40 * d(t))); b["fin_l"] = bone(rot=vec(0, 0, lambda t: -40 * d(t)))
    for s, k, nm in LEG:
        b["leg_" + nm] = bone(rot=vec(0, lambda t, k=k: (k - 1) * -14 * d(t), lambda t, s=s: s * -34 * d(t)))
        b["shin_" + nm] = bone(rot=vec(0, 0, lambda t, s=s: s * -48 * d(t)))
    for e in ("eye_r", "eye_l"): b[e] = bone(scale=lambda t: 1 - 0.95 * smooth((t - 0.4) / 0.6))
    return clip(n, "hold_on_last_frame", b)


def clips():
    return {"idle": idle(), "walk": walk(), "attack": attack(), "charge": charge(), "death": death()}
