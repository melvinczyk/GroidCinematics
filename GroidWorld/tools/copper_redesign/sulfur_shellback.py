"""Sulfur Shellback (second revamp): a squat crab-tortoise. A crusted olive shell widening to the ground like a skirt (a core plus four rim
plates turned out at the bottom), a crater on top ringed with sulfur crystals and lit yellow inside (where it fumes from), a small beaked head
poking out front with acid-lit pupils, long jointed forelegs with hooked claws, short stout hind legs, a tapering spiked tail.
Rig kept: roll, root, body, tail, r_arm, l_arm, r_leg, l_leg."""
from tox2 import *
import numpy as np
BONES = {"roll": (None, (0, 16, -1)), "root": ("roll", (0, 0, 0)), "body": ("root", (0, 13, 0)), "tail": ("body", (0, 14, -7)),
         "r_arm": ("root", (-3, 12, 2.5)), "l_arm": ("root", (3, 12, 2.5)), "r_leg": ("root", (-3, 10, -5.5)), "l_leg": ("root", (3, 10, -5.5))}
HOOK = ["32.", ".32", "..3", ".3."]
BEAK = ["44", "43", "3."]


def crater_top():
    img = tone("top", 6, 6, 3, OLIVE, pebble=0.0)
    yy, xx = np.mgrid[0:6, 0:6]; r = np.hypot(yy - 2.5, xx - 2.5)
    img[r < 2.2] = [(*SULF[2 + (r[y, x] < 1.2)], 2.0) for y, x in zip(*np.where(r < 2.2))]
    return img


def head_front():
    img = tone("front", 4, 4, 9, MOSS, pebble=0.2)
    eye_glow(img, ((1, 0), (1, 3)))
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-5, 7, -6), (5, 14, 5), "oshell", 1))
    for (f, t, rot) in (((-5, 5, 5), (5, 11, 6), (-22, 0, 0)), ((-5, 5, -7), (5, 11, -6), (22, 0, 0)),
                        ((5, 5, -6), (6, 11, 5), (0, 0, 22)), ((-6, 5, -6), (-5, 11, 5), (0, 0, -22))):
        piv = ((f[0] + t[0]) / 2, 11, (f[2] + t[2]) / 2)
        P.append(B(f, t, "oshell", 2, d=-1, tr=[(piv, rot)]))
    P.append(B((-4, 14, -5), (4, 15, 4), "oshell", 3, d=1))
    t = make((-2.5, 15, -2.5), (2.5, 17, 2.5), "oshell", 6, d=1); t["top"] = crater_top()[:5, :5]; P.append(dw._tag(part((-2.5, 15, -2.5), (2.5, 17, 2.5), t)))
    cr = crystal(5, SULF)
    for (x, z, a, lean) in ((2.5, 2.5, 20, 15), (-2.5, 2, -40, -15), (2, -2.5, 70, 12), (-2.5, -2.5, 110, -12), (0, 3, 0, 20)):
        P.append(C((x - cr.shape[1] / 2, 16, z), cr.shape[1], 5, cr, tr=[((x, 16, z), (lean, a, 0))]))
    t = make((-2, 6, 5), (2, 10, 9), "tmoss", 7, d=1); t["front"] = head_front(); P.append(dw._tag(part((-2, 6, 5), (2, 10, 9), t)))
    P.append(C((-1, 5.5, 9.2), 2, 3, sprite(BEAK, BONE)))
    group("tail")
    P.append(B((-1.5, 6, -12), (1.5, 9, -6), "oshell", 8, d=-1, tr=[((0, 9, -7), (14, 0, 0))]))
    P.append(B((-1, 5, -16), (1, 7, -11), "oshell", 9, d=-2, tr=[((0, 9, -7), (14, 0, 0))]))
    hook = sprite(HOOK, BONE)
    for g, s in (("r_arm", -1), ("l_arm", 1)):
        group(g)
        P.append(B((4 * s - 1, 8, 2), (4 * s + 1, 16, 4), "olive", 10, tr=[((4 * s, 8, 3), (0, 0, -55 * s))]))      # femur out and up
        kx = 4 * s + 6.5 * s
        P.append(B((kx - 1, 1, 1.5), (kx + 1, 13, 3.5), "olive", 11, d=-1, tr=[((kx, 13, 3), (0, 0, 15 * s))]))            # tibia down
        P.append(C((kx + 2 * s - 1.5, 0, 3.75), 3, 4, hook if s > 0 else hook[:, ::-1]))
    for g, s in (("r_leg", -1), ("l_leg", 1)):
        group(g)
        P.append(B((4 * s - 1.5, 2, -7), (4 * s + 1.5, 9, -4), "olive", 12, d=-1, tr=[((4 * s, 9, -5.5), (0, 0, -20 * s))]))
        P.append(B((6.5 * s - 2, 0, -7.5), (6.5 * s + 2, 2, -3.5), "olive", 13, d=-2))
    return P
