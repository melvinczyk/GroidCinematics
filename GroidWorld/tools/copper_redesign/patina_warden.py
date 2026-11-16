"""Patina Warden: an iron golem cast in cut copper. A broad riveted chest round a glowing furnace grate, a plated waist and loin band,
big domed pauldrons, a heavy head with a brow ridge, a crest and ember eyes in deep sockets, upper arms over heavy gauntlets and fists,
plated legs on broad feet, vines draped over a shoulder and the chest, and a lightning rod on its back (clamp, insulators, crown, spark).
Four weathering stages share one atlas (cu.STAGE). Rig kept: the golem's (golem, body, head, arms, rod, legs)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cu import *
import numpy as np

BONES = {"golem": (None, (0, 0, 0)), "body": ("golem", (0, 31, 0)), "head": ("body", (0, 31, 2)), "right_arm": ("body", (11, 31, 0)),
         "left_arm": ("body", (-11, 31, 0)), "rod": ("body", (0, 33, -5)), "right_leg": ("golem", (4, 16, 0)), "left_leg": ("golem", (-5, 16, 0))}

CROWN = ["3.......3", "4.......4", "34.....43", ".3.....3.", ".34...43.", "..3...3..", "..34.43..", "...333..."]
VINE = [  # hanging vine, drawn on purpose: a stem with leaves
    ".43.",
    "324.",
    ".3..",
    ".32.",
    "234.",
    ".3..",
    ".34.",
    "43..",
    ".3..",
    ".2..",
]


def face():
    """8 x 10 head front: copper, a brow ridge, deep sockets, ember eyes, a seam down to the nose."""
    img = copper(10, 8, "front", 5, pitch=(9, 5), rivets=False, verd=False)
    r = STAGES[STAGE[0]]
    for x in range(8):
        img[3, x, :3] = r[8 if x < 4 else 7]
        img[4, x, :3] = r[2]
    for x in (1, 2, 5, 6):
        img[5, x, :3] = r[0]
    img[5, 2] = (*EMBER[4], 2.0); img[5, 5] = (*EMBER[4], 2.0)
    img[5, 1] = (*EMBER[2], 2.0); img[5, 6] = (*EMBER[2], 2.0)
    for y in (6, 7): img[y, 2, :3] = r[3]; img[y, 5, :3] = r[3]
    return img


def chest_front():
    return copper(12, 18, "front", 9, pitch=(9, 6))


def arm(sgn):
    x = lambda a, b: (a, b) if sgn > 0 else (-b, -a)
    a = x(9, 13); g = x(8, 14); f = x(8.5, 13.5); p = x(7, 15)
    P = [B((a[0], 20, -3), (a[1], 33, 3), "copper", 30 + sgn, d=-2, pitch=(9, 4)),
         B((g[0], 8, -3.5), (g[1], 20, 3.5), "copper", 32 + sgn, d=1, pitch=(7, 6), band=1),
         B((f[0], 3, -3), (f[1], 8, 3), "copper", 34 + sgn, d=-1, pitch=(9, 2))]
    P.append(B((p[0], 30, -4), (p[1], 36, 4), "copper", 36 + sgn, d=1, pitch=(9, 3), tr=[((11 * sgn, 33, 0), (0, 0, -16 * sgn))]))
    return P


def build_parts():
    P = []
    group("body")
    tx = make((-9, 21, -5), (9, 33, 6), "copper", 1, pitch=(9, 6)); tx["front"] = chest_front()
    P.append(dw._tag(part((-9, 21, -5), (9, 33, 6), tx)))
    tg = make((-3.5, 24, 6), (3.5, 30, 7), "iron", 2); tg["front"] = grate(6, 7)
    P.append(dw._tag(part((-3.5, 24, 6), (3.5, 30, 7), tg)))
    P.append(B((-5, 15, -3.5), (5, 21, 3.5), "copper", 3, d=-3, pitch=(11, 2)))
    P.append(B((-6, 14, -4.5), (6, 17, 4.5), "copper", 4, pitch=(4, 9), band=1))
    v = sprite(VINE, MATS["vine"])
    P.append(C((-8, 22, 6.02), 4, 10, v))
    P.append(C((4, 25, 6.02), 4, 10, v[:, ::-1]))
    group("head")
    th = make((-4, 33, -0.5), (4, 43, 7.5), "copper", 5, pitch=(9, 5)); th["front"] = face()
    P.append(dw._tag(part((-4, 33, -0.5), (4, 43, 7.5), th)))
    P.append(B((-1, 32, 7.5), (1, 36, 9.5), "copper", 6, d=1, rivets=False))
    P.append(B((-1, 43, 0), (1, 45, 7), "copper", 7, d=1, pitch=(3, 9)))
    P.append(B((-4.5, 38, 6.5), (4.5, 40, 8.5), "copper", 8, d=1, pitch=(9, 9), tr=[((0, 39, 7.5), (-12, 0, 0))]))
    group("right_arm"); P += arm(1)
    P.append(C((9.5, 18, 3.02), 4, 10, v))
    group("left_arm"); P += arm(-1)
    group("rod")
    P.append(B((-2.5, 25, -8.5), (2.5, 29, -4.5), "iron", 10))
    P.append(B((-1, 29, -7.5), (1, 46, -5.5), "copper", 11))
    for i, y in enumerate((33, 37, 41)):
        P.append(B((-2.5, y, -9), (2.5, y + 1, -4), "ceramic", 12 + i))
    P.append(B((-1, 46.5, -7.5), (1, 48.5, -5.5), "elec", 15))
    cimg = sprite(CROWN, STAGES[STAGE[0]][4:])
    for a in (45, -45):
        P.append(C((-4.5, 45, -6.5), 9, 8, cimg, tr=[((0, 45, -6.5), (0, a, 0))]))
    for g, (x0, x1) in (("right_leg", (1.5, 7.5)), ("left_leg", (-7.5, -1.5))):
        group(g)
        P.append(B((x0, 4, -2), (x1, 16, 3), "copper", 20 + int(x0), d=-1, pitch=(7, 4)))
        P.append(B((x0 - 0.5, 0, -3), (x1 + 0.5, 4, 4), "copper", 22 + int(x0), d=-1, pitch=(7, 9), band=1))
    return P
