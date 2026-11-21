"""Coil Wisp: an allay cast in copper. A riveted helm-head with a dark visor and two lit eyes, a coil spike on the crown and a small coil disc
over each ear; a body wound with a copper coil above a lit spark bulb; thin arms with lit fingertips; wings of crackling light.
Rig kept: root, body, head, right/left arm, right/left wing (the allay's pivots)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cu import *
import numpy as np

BONES = {"root": (None, (0, 0.5, 0)), "body": ("root", (0, 4.5, 0)), "right_arm": ("body", (1.75, 4, 0)), "left_arm": ("body", (-1.75, 4, 0)),
         "right_wing": ("body", (0.5, 4.5, -0.6)), "left_wing": ("body", (-0.5, 4.5, -0.6)), "head": ("root", (0, 4.49, 0))}

WING = [
    "....cdc.",
    "..bccbdd",
    ".abbabcd",
    "aab..bcd",
    "....aab.",
]


def face_img():
    """The helm's face: copper, a dark visor band, two lit eyes, a lit brow lip above the visor."""
    img = copper(5, 5, "front", 3, pitch=(9, 9), rivets=False, verd=False)
    ramp = STAGES[0]
    for x in range(5):
        img[1, x, :3] = ramp[8]
        img[2, x, :3] = ramp[1]; img[3, x, :3] = ramp[2]
    for x in (1, 3):
        img[2, x] = (*ELEC[4], 2.0); img[3, x] = (*ELEC[2], 2.0)
    img[4, 2, :3] = ramp[4]
    return img


def build_parts():
    P = []
    group("head")
    tx = make((-2.5, 4.5, -2.5), (2.5, 9.5, 2.5), "copper", 1, pitch=(3, 3), verd=False)
    tx["front"] = face_img()
    P.append(dw._tag(part((-2.5, 4.5, -2.5), (2.5, 9.5, 2.5), tx)))
    P.append(B((-0.5, 9.5, -0.5), (0.5, 11.5, 0.5), "copper", 2, d=1))
    P.append(B((-0.5, 11.5, -0.5), (0.5, 12.5, 0.5), "elec", 3))
    for s in (1, -1):
        x0 = 2.5 if s > 0 else -3.5
        P.append(B((x0, 5.5, -1), (x0 + 1, 7.5, 1), "copper", 4, d=-1, band=0, rivets=False))
    group("body")
    P.append(B((-1.5, 1.5, -1), (1.5, 4.5, 1), "copper", 5, pitch=(9, 9)))
    P.append(B((-2, 2, -1.5), (2, 3, 1.5), "copper", 6, d=1, rivets=False, verd=False))
    P.append(B((-1, -0.5, -1), (1, 1.5, 1), "elec", 7))
    group("right_arm")
    P.append(B((1.5, 1.5, -0.5), (2.5, 4.5, 0.5), "copper", 8))
    P.append(B((1.5, 0.5, -0.5), (2.5, 1.5, 0.5), "elec", 9))
    group("left_arm")
    P.append(B((-2.5, 1.5, -0.5), (-1.5, 4.5, 0.5), "copper", 10))
    P.append(B((-2.5, 0.5, -0.5), (-1.5, 1.5, 0.5), "elec", 11))
    w = sprite(WING, ELEC)
    group("right_wing"); P.append(C((0.5, -0.5, -8.6), 8, 5, w, axis="x"))
    group("left_wing"); P.append(C((-0.5, -0.5, -8.6), 8, 5, w, axis="x"))
    return P
