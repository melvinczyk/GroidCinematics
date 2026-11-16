"""Lodestone Maneater (own rig, blocky): a squat galena trap-crab. A heavy carapace with two magnet horns on its back (scarlet, azure), a big
two-part jaw held open in front (upper jaw hinged at the back of the head, lower jaw under it), fangs as cards on both jaws, a dark maw with an
azure lure on its tongue, and six thick legs (a femur rising to a knee above the back, a tibia down to an iron claw)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

LEGS = [("l1", -1, 3), ("l2", -1, -2), ("l3", -1, -7), ("r1", 1, 3), ("r2", 1, -2), ("r3", 1, -7)]
KX, KY = 13, 18                                                     # the knee
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 9, 0)), "jaw_upper": ("body", (0, 13, 4)), "jaw_lower": ("body", (0, 8, 4))}
YAW = {3: 28, -2: 0, -7: -28}                                       # front legs fan forward, hind legs back
import math


def knee(s, z):
    a = math.radians(YAW[z] * s)                                    # yaw about y at the hip (7s, z): the knee swings round it
    dx = (KX - 7) * s
    return (7 * s + dx * math.cos(a), KY, z - dx * math.sin(a))


for n, s, z in LEGS:
    BONES["leg_" + n] = ("body", (7 * s, 9, z))
    BONES["shin_" + n] = ("leg_" + n, tuple(round(v, 3) for v in knee(s, z)))
FANG = ["7.", "7.", "65", "65", "54"]


def fangs(w, down):
    rows = ["".join(r[i % 2] if (i // 2) % 2 == 0 else "." for i in range(w)) for r in FANG]
    img = sprite(rows, GALENA)
    return img[::-1] if down else img


def maw(h, w):
    idx = np.full((h, w), 1) + (light(h, w) > 0)
    for y in range(h):
        for x in range(w):
            if (x + y) % 5 == 0: idx[y, x] -= 1
    return rgba(idx, GALENA)


def build_parts():
    P = []
    group("body")
    P.append(B((-8, 6, -10), (8, 14, 4), "galena", 1, pitch=(5, 4)))
    P.append(B((-7, 14, -9), (7, 16, 2), "galena", 2, d=1, pitch=(7, 9)))
    P.append(B((-6, 5, -9), (6, 6, 3), "iron", 3))
    for s, pole in ((1, "scarlet"), (-1, "azure")):
        x = 4 * s
        P.append(B((x - 2, 16, -7), (x + 2, 19, -3), "galena", 4 + s, d=1, pitch=(9, 9)))
        P.append(B((x - 1, 19, -6), (x + 1, 24, -4), pole, 6 + s, tip=0))
    up = [((0, 13, 4), (-22, 0, 0))]; dn = [((0, 8, 4), (14, 0, 0))]
    group("jaw_upper")
    t = make((-8.5, 10, 4), (8.5, 16, 15), "galena", 10, d=1, pitch=(4, 9)); t["bottom"] = maw(11, 17)
    P.append(dw._tag(part((-8.5, 10, 4), (8.5, 16, 15), t, up)))
    P.append(C((-8, 5, 15.5), 16, 5, fangs(16, True), tr=up))
    for x in (8.8, -8.8): P.append(C((x, 5, 6), 9, 5, fangs(9, True), axis="x", tr=up))
    group("jaw_lower")
    t = make((-7, 4, 4), (7, 8, 14), "galena", 11, d=-1, pitch=(4, 9)); t["top"] = maw(10, 14)
    P.append(dw._tag(part((-7, 4, 4), (7, 8, 14), t, dn)))
    P.append(C((-7, 8, 14.5), 14, 5, fangs(14, False), tr=dn))
    for x in (7.5, -7.5): P.append(C((x, 8, 6), 8, 5, fangs(8, False), axis="x", tr=dn))
    t = make((-2, 8, 6), (2, 10, 10), "galena", 12); t["front"] = glow(2, 4, ELEC); t["top"] = glow(4, 4, ELEC)
    P.append(dw._tag(part((-2, 8, 6), (2, 10, 10), t, dn)))
    for n, s, z in LEGS:
        group("leg_" + n)
        x0, x1 = (7, 17) if s > 0 else (-17, -7)
        yw = ((7 * s, 9.5, z), (0, YAW[z] * s, 0))
        P.append(B((x0, 8, z - 1.5), (x1, 11, z + 1.5), "galena", 20 + z + 3 * s, d=1, pitch=(4, 9), tr=[((7 * s, 9.5, z), (0, 0, 50 * s)), yw]))
        group("shin_" + n)
        k = [((KX * s, KY, z), (0, 0, 22 * s)), yw]
        P.append(B((KX * s - 1, 3, z - 1), (KX * s + 1, KY - 1, z + 1), "galena", 30 + z + 3 * s, d=-1, pitch=(9, 4), tr=k))
        P.append(B((KX * s - 1.5, KY - 2, z - 2), (KX * s + 1.5, KY + 1, z + 2), "azure", 40 + z, tr=k))
        P.append(B((KX * s - 1, 0, z - 1), (KX * s + 1, 3, z + 1), "iron", 50 + z, tr=k))
    return P
