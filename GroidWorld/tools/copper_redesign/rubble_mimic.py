"""Rubble Mimic (new): a heap of mossy cobble boulders lying in a corner of the maze. Up close the top boulders lift on a hinge at the back:
a stone maw under them (teeth as cards, amber eyes in the dark), and two boulder arms that come out of the heap to grab."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 0, 0)), "lid": ("body", (0, 5, -5)), "arm_r": ("body", (7, 3, 3)), "arm_l": ("body", (-7, 3, 3))}
TEETH = ["5.5..5.5..5.5", "656.656.6566.", "7676767676767"]


def maw_top(h, w):
    """Dark stone gullet (top row = the back), ridges, two amber eyes near the back, a paler lip at the front."""
    idx = np.full((h, w), 1)
    for y in range(h):
        for x in range(w):
            if (x + y) % 4 == 0: idx[y, x] = 0
    idx[-2:, :] = 4; idx[-1, :] = 5
    img = rgba(idx, STONE)
    for x in (4, 9): img[3, x] = (*LUMEN[3], 2.0); img[3, x + (1 if x == 4 else -1)] = (*LUMEN[1], 2.0)
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-7, 0, -6), (7, 5, 7), "cobble", 1, d=-1, moss=0.3))
    t = make((-7, 0, -6), (7, 5, 7), "cobble", 1, d=-1, moss=0.3); t["top"] = maw_top(13, 14)       # the maw is the base's top, under the lid
    P[-1] = dw._tag(part((-7, 0, -6), (7, 5, 7), t))
    P.append(C((-6.5, 5, 6.5), 13, 3, sprite(TEETH, STONE)))
    group("lid")
    P.append(B((-7, 5, -5), (-1, 11, 1), "cobble", 3, moss=0.45))
    P.append(B((0, 5, -6), (6, 10, 0), "cobble", 4, d=-1, moss=0.45))
    P.append(B((-4, 5, 1), (4, 9, 6), "cobble", 5, d=1, moss=0.35))
    P.append(C((-4, 2, 6.5), 8, 3, sprite(TEETH, STONE)[::-1, :8]))
    for g, s in (("arm_r", 1), ("arm_l", -1)):
        group(g)
        x0 = 6 if s > 0 else -9
        P.append(B((x0, 1, 0), (x0 + 3, 4, 8), "cobble", 6 + s, moss=0.2))
        P.append(B((x0 - 0.5, 0, 8), (x0 + 3.5, 4, 11), "cobble", 8 + s, d=1, moss=0.1))
    return P
