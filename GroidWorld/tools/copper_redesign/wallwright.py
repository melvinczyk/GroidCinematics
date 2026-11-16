"""Wallwright (new): a mason construct of mossy stone brick. Broad brick shoulders under capstone slabs, a narrower waist on a carved stone
belt, a keystone set in its chest with an amber rune, a sunk head under a heavy brow with amber slit eyes, thick brick arms with cobble
fists (a big trowel in the right, a brick in the left), a mortar bucket at its hip, short cobble legs, and a timber hod of bricks strapped to
its back. It raises stone walls across the maze."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 8, 0)), "head": ("body", (0, 21, 1)), "arm_r": ("body", (9, 20, 0)),
         "arm_l": ("body", (-9, 20, 0)), "leg_r": ("root", (3, 8, 0)), "leg_l": ("root", (-3, 8, 0)), "hod": ("body", (0, 14, -5))}
TROWEL = ["...9...", "..898..", ".78887.", "6788876", ".67776.", "..666..", "...5...", "...4...", "...4..."]


def keystone():
    img = temple(5, 4, "front", 3)
    for y, x in ((1, 1), (1, 2), (2, 2), (3, 1), (3, 2)): img[y, x] = (*LUMEN[3 if y == 2 else 2], 2.0)
    return img


def head_front():
    img = brick(6, 7, "front", 11, pitch=(4, 3), moss=0.25)
    img[1, :, :3] = STONE[7]; img[2, :, :3] = STONE[1]                   # the brow, its shadow
    for x in (1, 2, 4, 5): img[3, x] = (*LUMEN[3 if x in (2, 4) else 2], 2.0)
    img[5, 2:5, :3] = STONE[2]
    return img


def build_parts():
    P = []
    for g, x0 in (("leg_r", 1), ("leg_l", -5)):
        group(g)
        P.append(B((x0, 2, -2), (x0 + 4, 9, 2), "cobble", 1 + x0, d=-1, moss=0.1))
        P.append(B((x0 - 0.5, 0, -2.5), (x0 + 4.5, 2, 3.5), "brick", 2 + x0, d=-2, moss=0))
    group("body")
    P.append(B((-5, 8, -3), (5, 13, 3), "cobble", 3, d=-1, moss=0.2))               # waist
    P.append(B((-5.5, 12, -3.5), (5.5, 14, 3.5), "temple", 4, d=-1))                # carved belt
    t = make((-7, 14, -4), (7, 23, 4), "brick", 5, pitch=(5, 3)); t["front"][2:7, 5:9] = keystone(); P.append(dw._tag(part((-7, 14, -4), (7, 23, 4), t)))
    for s in (1, -1):
        x0 = 5 if s > 0 else -11
        P.append(B((x0, 22, -4.5), (x0 + 6, 24, 4.5), "temple", 6 + s, d=1, tr=[((8 * s, 23, 0), (0, 0, -12 * s))]))   # capstones
    P.append(B((5, 9, -1), (8, 12, 2), "wood", 8)); P.append(B((5.5, 11.5, -0.5), (7.5, 12.5, 1.5), "stone", 9))      # mortar bucket
    group("hod")
    P.append(B((-5, 12, -9), (5, 22, -5), "wood", 10))
    P.append(B((-5.5, 21, -9.5), (5.5, 22, -4.5), "wood", 11, d=1))
    for i, (x, y, z) in enumerate(((-4, 22, -8.5), (0, 22, -8), (-2, 24, -8.5), (2, 24, -7.5))):
        P.append(B((x, y, z), (x + 3, y + 2, z + 2), "brick", 12 + i, moss=0, pitch=(9, 9)))
    for s in (3, -4): P.append(B((s, 14, -5), (s + 1, 23, -4), "leather", 16))
    group("head")
    t = make((-3.5, 21, -2), (3.5, 27, 4), "brick", 20, pitch=(4, 3), moss=0.35); t["front"] = head_front()
    P.append(dw._tag(part((-3.5, 21, -2), (3.5, 27, 4), t)))
    for g, s in (("arm_r", 1), ("arm_l", -1)):
        group(g)
        x0 = 7 if s > 0 else -12
        P.append(B((x0, 12, -2.5), (x0 + 5, 22, 2.5), "brick", 21 + s, d=-1, pitch=(5, 3), moss=0.15))
        P.append(B((x0 - 0.5, 7, -3), (x0 + 5.5, 12, 3), "cobble", 23 + s, moss=0.05))
    group("arm_r"); P.append(C((9.5, 0.5, 3), 7, 9, sprite(TROWEL, STONE), axis="x"))
    group("arm_l"); P.append(B((-11.5, 5, -1.5), (-7.5, 7, 2.5), "brick", 26, moss=0, pitch=(9, 9)))
    return P
