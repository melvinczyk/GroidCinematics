"""Magpie Drone (new): a little galena thief. A lensed body with a hood ridge, two rotor arms (spinning discs with lit rims), a two-feather
tail (scarlet and azure), and a horseshoe magnet hanging under it as its grab claw: it snatches your weapon out of your hand."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 8, 0)), "rotor_l": ("body", (-6, 11, 0)), "rotor_r": ("body", (6, 11, 0)),
         "claw": ("body", (0, 6, 0)), "tail": ("body", (0, 9, -3))}
DISC = [".4444.", "455554", "45**54", "45**54", "455554", ".4444."]
FEATHER = ["..3", ".44", ".45", "456", "45.", "4.."]


def hcard(x0, x1, y, z0, z1, img):
    p = part((x0, y, z0), (x1, y, z1), {"top": img, "bottom": img[::-1]}); p["double"] = True
    return dw._tag(p)


def build_parts():
    P = []
    group("body")
    t = make((-3, 6, -3), (3, 11, 3), "galena", 1, pitch=(9, 9))
    f = t["front"]; f[1:3, 1:5] = lensimg(2, 4, AZURE); f[1, 2] = (*AZURE[6], 2.0); f[2, 3] = (*AZURE[4], 2.0); t["front"] = f
    P.append(dw._tag(part((-3, 6, -3), (3, 11, 3), t)))
    P.append(B((-1, 11, -3), (1, 12, 3), "galena", 2, d=1))               # the hood ridge
    P.append(B((-3.5, 5.5, -3.5), (3.5, 6.5, 3.5), "iron", 3))
    for s in (1, -1):
        x0 = 3 if s > 0 else -6
        P.append(B((x0, 9, -1), (x0 + 3, 10, 1), "iron", 4 + s))
    disc = sprite(DISC, [GALENA[i] for i in range(10)])
    disc[2:4, 2:4] = (*AZURE[5], 2.0)
    for g, cx in (("rotor_l", -6), ("rotor_r", 6)):                    # a hub and two crossed solid blades, lit tips
        group(g)
        P.append(B((cx - 0.5, 10, -0.5), (cx + 0.5, 12, 0.5), "iron", 6))
        P.append(B((cx - 4, 12, -0.5), (cx + 4, 13, 0.5), "galena", 7, d=1, faces={"right": "azure", "left": "azure"}))
        P.append(B((cx - 0.5, 13, -4), (cx + 0.5, 14, 4), "galena", 8, d=1, faces={"front": "azure", "back": "azure"}))
    group("tail")
    P.append(
             C((0.5, 8, -6), 3, 6, sprite(FEATHER, SCARLET), axis="x", tr=[((0.5, 9, -3), (0, 12, 0))]))
    P.append(C((-0.5, 8, -6), 3, 6, sprite(FEATHER, AZURE), axis="x", tr=[((-0.5, 9, -3), (0, -12, 0))]))
    group("claw")
    P.append(B((-2, 4, -1), (2, 6, 1), "galena", 8, d=1))
    P.append(B((-2, 1, -1), (-1, 4, 1), "azure", 9, tip=2))
    P.append(B((1, 1, -1), (2, 4, 1), "scarlet", 10, tip=2))
    return P
