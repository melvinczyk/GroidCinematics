"""Quillback (new): a mutated cave porcupine. A long low body of moss-dark hide with a high haunch, a low blunt head (bone incisors, acid eyes,
a lit nose), a fan of crystallised-waste quills over the back that stands up when it bristles, a club tail of sludge studded with acid
crystal. It bristles, then looses a fan of quills down five lanes; up close it whips round with the club."""
from tox2 import *
import numpy as np
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 7, 0)), "head": ("body", (0, 7, 8)), "quills": ("body", (0, 11, -2)),
         "tail": ("body", (0, 8, -10)), "leg_fl": ("body", (-4, 6, 5)), "leg_fr": ("body", (4, 6, 5)), "leg_bl": ("body", (-4, 7, -6)),
         "leg_br": ("body", (4, 7, -6))}
TOOTH = ["4", "3", "2"]
CLAW = ["3.3.3", "2.2.2"]


def snout_front():
    img = tone("front", 3, 4, 31, MOSS, pebble=0.1)
    img[0, 1:3] = (*ACID[4], 2.0)
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-5, 4, -10), (5, 12, 0), "tmoss", 1, tr=[((0, 8, 0), (-6, 0, 0))]))            # haunch, high
    P.append(B((-4, 4, -1), (4, 10, 8), "tmoss", 2, d=-1, tr=[((0, 7, 0), (6, 0, 0))]))          # chest, lower and forward
    P.append(B((-3, 3, -8), (3, 4, 6), "sludge", 3, d=-2))                                        # belly
    group("head")
    t = make((-3, 4, 7), (3, 9, 12), "tmoss", 4, d=1)
    t["front"] = eye_glow(t["front"], ((1, 1), (1, 4)))
    P.append(dw._tag(part((-3, 4, 7), (3, 9, 12), t, [((0, 7, 8), (12, 0, 0))])))
    t = make((-2, 4, 12), (2, 7, 16), "tmoss", 5)
    t["front"] = snout_front()
    P.append(dw._tag(part((-2, 4, 12), (2, 7, 16), t, [((0, 7, 8), (12, 0, 0))])))
    tooth = sprite(TOOTH, BONE)
    for x in (-1, 0):
        P.append(C((x, 1.5, 15.2), 1, 3, tooth, tr=[((0, 7, 8), (12, 0, 0))]))
    group("quills")
    # rows of crystal shards over the back, longest over the haunch, fanned out to the sides; tips unlit acid
    for r, z in enumerate((-9, -6, -3, 0, 3)):
        y = 11.5 if z < 1 else 10
        for k, x in enumerate((-4, -2, 0, 2, 4)):
            if z > 1 and abs(x) > 2:
                continue
            h = (9, 11, 12, 10, 7)[r] - (abs(x) // 2)
            img = crystal(h, ACID if (r + k) % 4 == 0 else np.array([MOSS[3], MOSS[5], MOSS[7], MOSS[9], ACID[4]]), w=3)
            P.append(C((x - 1.5, y, z + 0.2 * k), 3, h, img, tr=[((x, y, z), (-55 + r * 6, 0, -x * 7))]))
    group("tail")
    P.append(B((-1.5, 6, -15), (1.5, 9, -9), "tmoss", 6, tr=[((0, 8, -10), (-14, 0, 0))]))
    P.append(B((-3, 4, -20), (3, 9, -15), "sludge", 7, tr=[((0, 8, -10), (-14, 0, 0))]))
    for i, (x, y, rz) in enumerate(((0, 9, 0), (-3, 6.5, 70), (3, 6.5, -70), (0, 4, 180))):
        P.append(C((x - 1, y, -17.5), 2, 4, crystal(4, ACID, w=2), tr=[((0, 8, -10), (-14, 0, 0)), ((x, y, -17.5), (0, 0, rz))]))
    claw = sprite(CLAW, BONE)
    for g, s, z0 in (("leg_fl", -1, 5), ("leg_fr", 1, 5)):
        group(g)
        P.append(B((4 * s - 1.5, 1, z0 - 1.5), (4 * s + 1.5, 7, z0 + 1.5), "tmoss", 8, d=-1))
        P.append(B((4 * s - 2, 0, z0 - 2), (4 * s + 2, 1, z0 + 3), "sludge", 9, d=-2))
        P.append(C((4 * s - 2.5, 0, z0 + 3.3), 5, 2, claw))
    for g, s, z0 in (("leg_bl", -1, -6), ("leg_br", 1, -6)):
        group(g)
        P.append(B((4.5 * s - 2, 3, z0 - 2.5), (4.5 * s + 2, 9, z0 + 2.5), "tmoss", 10, tr=[((4.5 * s, 7, z0), (-12, 0, 0))]))
        P.append(B((4.5 * s - 1.5, 1, z0 - 1), (4.5 * s + 1.5, 4, z0 + 2), "tmoss", 11, d=-1))
        P.append(B((4.5 * s - 2, 0, z0 - 1), (4.5 * s + 2, 1, z0 + 4), "sludge", 12, d=-2))
    return P
