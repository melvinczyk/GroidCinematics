"""Rubble Mimic (new): a heap of mossy cobble boulders lying in a corner of the maze. Up close the top boulders lift on a hinge at the back:
a stone maw under them (teeth as cards, amber eyes in the dark), and two boulder arms that come out of the heap to grab."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 0, 0)), "lid": ("body", (0, 5, -5)), "arm_r": ("body", (7, 3, 3)), "arm_l": ("body", (-7, 3, 3))}
TEETH = ["5.5..5.5..5.5", "656.656.6566.", "7676767676767"]


def build_parts():
    P = []
    group("body")
    P.append(B((-7, 0, -6), (7, 5, 7), "cobble", 1, d=-1, moss=0.3))
    t = make((-4, 4, 0), (4, 7, 5), "cobble", 2, d=-3, moss=0); f = t["front"]; eyes(f, 1, (1, 6), LUMEN); t["front"] = f
    P.append(dw._tag(part((-4, 4, 0), (4, 7, 5), t)))
    P.append(C((-6.5, 5, 6.5), 13, 3, sprite(TEETH, STONE)))
    group("lid")
    P.append(B((-7, 5, -5), (0, 11, 2), "cobble", 3, moss=0.45))
    P.append(B((0, 5, -6), (6, 10, 1), "cobble", 4, d=-1, moss=0.45))
    P.append(B((-4, 5, 1), (4, 9, 6), "cobble", 5, d=1, moss=0.35))
    P.append(C((-4, 2, 6.5), 8, 3, sprite(TEETH, STONE)[::-1, :8]))
    for g, s in (("arm_r", 1), ("arm_l", -1)):
        group(g)
        x0 = 6 if s > 0 else -9
        P.append(B((x0, 1, 0), (x0 + 3, 4, 8), "cobble", 6 + s, moss=0.2))
        P.append(B((x0 - 0.5, 0, 8), (x0 + 3.5, 4, 11), "cobble", 8 + s, d=1, moss=0.1))
    return P
