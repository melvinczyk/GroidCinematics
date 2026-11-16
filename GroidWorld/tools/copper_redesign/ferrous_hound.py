"""Ferrous Hound: a wolf in galena fur. A shaggy chest and lean rear, a long head with a dark muzzle and azure eyes, iron filings standing up
along its back (drawn to the magnet it wears), a horseshoe magnet hung round its neck (scarlet pole right, azure pole left), heavy paws, a
bushy tail. Rig kept: the wolf's (wolf, body, mane, head, four legs, tail; the old bone tilts are baked into the parts)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"wolf": (None, (0, 0, 0)), "body": ("wolf", (0, 10, -2)), "mane": ("wolf", (1, 10, 3)), "head": ("wolf", (1, 10.5, 7)),
         "leg_rh": ("wolf", (2.5, 8, -7)), "leg_lh": ("wolf", (-0.5, 8, -7)), "leg_rf": ("wolf", (2.5, 8, 4)), "leg_lf": ("wolf", (-0.5, 8, 4)),
         "tail": ("wolf", (1, 12, -8))}
SPIKE = ["5...", ".5..", ".64.", "4763"]                       # an iron filing tuft, its tip swept back
EAR = [".5.", "54.", "643"]


def face():
    """6 x 6 head front: brow dark, azure eyes with a lit glint, the muzzle under it darker."""
    img = fur(6, 6, "front", 3)
    for x in range(6): img[1, x, :3] = FUR[2]
    for x in (1, 4): img[2, x, :3] = AZURE[5]
    img[2, 1, :3] = AZURE[6]
    for x in (0, 5): img[2, x, :3] = FUR[1]
    return img


def snout():
    img = fur(3, 4, "front", 4, d=-1)
    img[0, 1:3, :3] = FUR[0]; img[0, 1, :3] = FUR[6]                # the nose, its glint
    img[2, :, :3] = FUR[1]
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-3, 7, -8.5), (3, 13, 0.5), "fur", 1, d=-1))
    sp = sprite(SPIKE, GALENA[1:])
    for z in (-6, -2):
        P.append(C((0, 13.5, z), 4, 4, sp, axis="x"))
    group("mane")
    P.append(B((-4, 6.5, 0), (4, 13.5, 7), "fur", 2, d=1))
    P.append(C((0, 14, 2.5), 4, 4, sp, axis="x"))
    group("head")
    t = make((-3, 8, 5), (3, 14, 10), "fur", 3); t["front"] = face()
    P.append(dw._tag(part((-3, 8, 5), (3, 14, 10), t)))
    t = make((-2, 8, 10), (2, 11, 14), "fur", 4, d=-1); t["front"] = snout()
    P.append(dw._tag(part((-2, 8, 10), (2, 11, 14), t)))
    e = sprite(EAR, FUR)
    P.append(C((0, 14, 6.6), 3, 3, e))
    P.append(C((-3, 14, 6.6), 3, 3, e[:, ::-1]))
    group("wolf")                                                       # the horseshoe magnet round the neck
    P.append(B((-5, 14, 4), (5, 15, 6), "galena", 5, d=1))
    for s, pole in ((1, "scarlet"), (-1, "azure")):
        x0 = 4 if s > 0 else -5
        P.append(B((x0, 9, 4), (x0 + 1, 14, 6), "galena", 6 + s))
        P.append(B((x0, 6, 4), (x0 + 1, 9, 6), pole, 8 + s, tip=2))
    for g, x0, z in (("leg_rh", 0.5, -7), ("leg_lh", -2.5, -7), ("leg_rf", 0.5, 4), ("leg_lf", -2.5, 4)):
        group(g)
        P.append(B((x0, 2, z - 1), (x0 + 2, 8, z + 1), "fur", 10 + int(z), d=-1))
        P.append(B((x0 - 0.5, 0, z - 1.5), (x0 + 2.5, 2, z + 2.5), "fur", 12 + int(z), d=-2))
    group("tail")
    P.append(B((-1.5, 4, -9.5), (1.5, 12, -6.5), "fur", 20, tr=[((0, 12, -8), (36, 0, 0))]))
    return P
