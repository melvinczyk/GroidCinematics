"""Sludge Toad (new): a squat toad of warty moss-dark hide, a wide flat head with domed eyes on top (acid pupils), a slack mouth line, a throat
sac that glows acid green, four glowing pustules on its back, big folded hind legs and thin forelegs. It swells its sac and bursts a cloud of
toxic gas round itself."""
from tox2 import *
import numpy as np
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 5, 0)), "head": ("body", (0, 8, 4)), "throat": ("head", (0, 5, 7)),
         "leg_fl": ("body", (-4, 5, 4)), "leg_fr": ("body", (4, 5, 4)), "leg_bl": ("body", (-5, 6, -4)), "leg_br": ("body", (5, 6, -4))}
TOE = ["3.3.3", "2.2.2"]


def head_front():
    img = tone("front", 4, 10, 5, MOSS, pebble=0.2)
    img[2, 1:9, :3] = MOSS[1]; img[3, 1:9, :3] = MOSS[4]
    return img


def eye(x0, s):
    t = make((x0, 10, 5), (x0 + 3, 12, 8), "tmoss", 8, d=1)
    for k in ("front", "right" if s > 0 else "left"):
        f = t[k]; f[0, 1:f.shape[1] - 1] = (*ACID[4], 2.0); f[1, 1:f.shape[1] - 1] = (*ACID[2], 2.0); f[0, 1] = (*ACID[5], 2.0)
    return dw._tag(part((x0, 10, 5), (x0 + 3, 12, 8), t))


def build_parts():
    P = []
    group("body")
    P.append(B((-6, 3, -6), (6, 10, 4), "tmoss", 1, tr=[((0, 3, 4), (-10, 0, 0))]))
    for (x, z) in ((-2.5, -3), (2.5, -2), (-1, -5), (3, -5)):
        P.append(B((x - 1, 10, z - 1), (x + 1, 11, z + 1), "acid", 2, tr=[((0, 3, 4), (-10, 0, 0))]))
    group("head")
    t = make((-5, 6, 3), (5, 10, 9), "tmoss", 3, d=1); t["front"] = head_front(); P.append(dw._tag(part((-5, 6, 3), (5, 10, 9), t)))
    P.append(eye(-4.5, -1)); P.append(eye(1.5, 1))
    group("throat")
    t = make((-3, 3, 6), (3, 7, 10), "tmoss", 4, d=-1); t["front"] = glow(4, 6, ACID); t["bottom"] = glow(3, 6, ACID)
    P.append(dw._tag(part((-3, 3, 6), (3, 7, 10), t)))
    for g, s in (("leg_fl", -1), ("leg_fr", 1)):
        group(g)
        P.append(B((4 * s - 1, 0, 4), (4 * s + 1, 6, 6), "tmoss", 5, d=-1, tr=[((4 * s, 6, 5), (12, 0, 10 * s))]))
        P.append(C((4 * s + 1.2 * s - 2.5, 0.5, 6.5), 5, 2, sprite(TOE, MOSS[2:]), tr=[((4 * s, 0.5, 6.5), (80, 0, 0))]))
    for g, s in (("leg_bl", -1), ("leg_br", 1)):
        group(g)
        P.append(B((5 * s - 2.5, 2, -7), (5 * s + 2.5, 8, 0), "tmoss", 6, tr=[((5 * s, 6, -4), (0, 0, 8 * s))]))
        P.append(B((6 * s - 2, 0, -3), (6 * s + 2, 1, 4), "tmoss", 7, d=-2))
    return P
