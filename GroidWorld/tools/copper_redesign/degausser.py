"""Degausser: a galena drone. A small block body hugged by an azure field coil with a lens set in its front, an iron mast with a two-blade
rotor (crossed blades, lit tips), four little iron claws below. Rig kept: body, propeller, cube_r1, blades, larm, rarm, rleg, lleg."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"body": (None, (0, 4, 0)), "propeller": ("body", (0, 6, 0)), "cube_r1": ("propeller", (0, 7, 0)), "blades": ("propeller", (0, 7, 0)),
         "larm": ("body", (1.5, 2, -2)), "rarm": ("body", (-1.5, 2, -2)), "rleg": ("body", (-1.5, 2, 2)), "lleg": ("body", (1.5, 2, 2))}
BLADE = [  # one blade of the rotor, 9 long, hub at the right; a lit leading edge, a dark trailing edge, an azure tip
    "**3445566.",
    "*234455661",
    "..12233440",
]


def hcard(x0, x1, y, z0, z1, img):
    """A horizontal double-sided card (xz plane) at height y."""
    p = part((x0, y, z0), (x1, y, z1), {"top": img, "bottom": img[::-1]}); p["double"] = True
    return dw._tag(p)


def blade_img(n):
    img = sprite(BLADE, GALENA[2:])
    for y in range(3):
        if img[y, 0, 3] > 1.5 or img[y, 1, 3] > 1.5: img[y, :2] = (*AZURE[5], 2.0) if img[y, 0, 3] else img[y, :2]
    return np.concatenate([img[:, :9], img[:, :9][:, ::-1]], 1)


def build_parts():
    P = []
    group("body")
    P.append(B((-2, 2, -2), (2, 6, 2), "galena", 1, pitch=(9, 9)))
    t = make((-3, 3, -3), (3, 5, 3), "azure", 2, tip=-1); f = t["front"]; f[:, 1:5] = glow(2, 4, ELEC); t["front"] = f
    P.append(dw._tag(part((-3, 3, -3), (3, 5, 3), t)))
    group("propeller"); P.append(B((-0.5, 6, -0.5), (0.5, 8, 0.5), "iron", 3))
    group("blades")                                                      # two solid blades, each a lit tip
    P.append(B((-9, 8, -1), (9, 9, 1), "galena", 30, d=1, faces={"right": "azure", "left": "azure"}))
    group("cube_r1")
    P.append(B((-1, 9, -9), (1, 10, 9), "galena", 31, d=1, faces={"front": "azure", "back": "azure"}))
    for g, x, z in (("larm", 1.5, -2), ("rarm", -1.5, -2), ("rleg", -1.5, 2), ("lleg", 1.5, 2)):
        group(g); P.append(B((x - 0.5, 0, z - 0.5), (x + 0.5, 2, z + 0.5), "iron", 4))
    return P
