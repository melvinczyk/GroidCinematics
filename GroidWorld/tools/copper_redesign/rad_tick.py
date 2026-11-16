"""Rad Tick (new): a tick swollen with waste. A dark olive shield plate over its front half, a fat moss-dark abdomen behind whose ringed top
glows acid green between the folds, a small head with bone chelicerae, eight arched legs (femur up to a knee, tibia down). It latches onto
you and drains you until you shake it off."""
from tox2 import *
import numpy as np
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 3, 0)), "head": ("body", (0, 3, 3)), "legs_l": ("body", (-3, 3, 0)), "legs_r": ("body", (3, 3, 0))}
LEG = ["..33..", ".3..3.", "3....3", ".....2", ".....2"]
CHEL = ["4", "3", "2"]


def abdomen_top():
    img = tone("top", 8, 8, 4, MOSS, pebble=0.3)
    for y in (2, 5): img[y, 2:6] = [(*ACID[1 + (x in (3, 4))], 2.0) for x in range(2, 6)]
    return img


def build_parts():
    P = []
    group("body")
    t = make((-4, 1, -7), (4, 6, 1), "tmoss", 1, d=-1); t["top"] = abdomen_top(); P.append(dw._tag(part((-4, 1, -7), (4, 6, 1), t)))
    P.append(B((-3, 2, 0), (3, 7, 3), "olive", 2, d=1))
    for (f, t_, rot, pv) in (((-5, 1, -6), (-4, 5, 0), (0, 0, -15), (-4.5, 5, -3)), ((4, 1, -6), (5, 5, 0), (0, 0, 15), (4.5, 5, -3)),
                            ((-3, 1, -8), (3, 5, -7), (15, 0, 0), (0, 5, -7.5))):
        P.append(B(f, t_, "tmoss", 5, d=-1, tr=[(pv, rot)]))
    group("head")
    t = make((-1.5, 2, 3), (1.5, 4, 5), "olive", 3); t["front"] = eye_glow(t["front"], ((0, 0), (0, 2))); P.append(dw._tag(part((-1.5, 2, 3), (1.5, 4, 5), t)))
    ch = sprite(CHEL, BONE)
    P.append(C((-1, 0, 5.2), 1, 3, ch)); P.append(C((0, 0, 5.2), 1, 3, ch))
    leg = sprite(LEG, OLIVE[3:])
    for g, s in (("legs_l", -1), ("legs_r", 1)):
        group(g)
        for k, (z, yaw) in enumerate(((2.5, 35), (0.5, 10), (-1.5, -12), (-3.5, -35))):
            P.append(C((3 * s if s > 0 else 3 * s - 6, 0, z), 6, 5, leg if s > 0 else leg[:, ::-1], tr=[((3 * s, 3, z), (0, yaw * s, 0))]))
    return P
