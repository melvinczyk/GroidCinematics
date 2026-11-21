"""Pillar Sentinel (new): a coiling temple pillar that stands among the real ones. A stepped plinth, a thick shaft wound with a carved coil
(a groove spiralling up), a carved face half way up (a heavy brow, violet eyes), a stepped capital; round its middle a stone collar carries
the sweep arm: a stone beam ending in a spiked maul head, a short counterweight on the far side. It turns like a turnstile: jump the arm."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "pillar": ("root", (0, 0, 0)), "arm": ("pillar", (0, 11, 0))}
SPIKE = ["..8..", ".787.", "67776"]


def coil(h, w, face, seed, **_):
    """The shaft: smooth stone with a groove spiralling up (a dark line stepping one across per row, lit lip above it)."""
    img = temple(h, w, face, seed)
    off = {"front": 0, "right": w, "back": 2 * w, "left": 3 * w}.get(face, 0)
    for y in range(h):
        for x in range(w):
            if (x + off + y) % 8 == 0: img[y, x, :3] = STONE[3 + BASE[face]]
            elif (x + off + y) % 8 == 1: img[y, x, :3] = STONE[8 + BASE[face] if BASE[face] < 1 else 9]
    return mossify(img, face, seed, 0.12)


cu.EXTRA["coil"] = coil


def face_img():
    img = coil(8, 8, "front", 2)
    img[2, 1:7, :3] = STONE[8]; img[3, 1:7, :3] = STONE[2]
    for x in (2, 5): img[4, x] = (*UMBRA[3], 2.0)
    for x in (1, 6): img[4, x] = (*UMBRA[1], 2.0)
    img[6, 3:5, :3] = STONE[2]
    return img


def hcard(x0, x1, y, z0, z1, img):
    p = part((x0, y, z0), (x1, y, z1), {"top": img, "bottom": img[::-1]}); p["double"] = True
    return dw._tag(p)


def build_parts():
    P = []
    group("pillar")
    P.append(B((-6, 0, -6), (6, 2, 6), "temple", 1, d=-2))
    P.append(B((-5, 2, -5), (5, 4, 5), "temple", 2, d=-1))
    t = make((-4, 4, -4), (4, 32, 4), "coil", 3); t["front"][6:14] = face_img()
    P.append(dw._tag(part((-4, 4, -4), (4, 32, 4), t)))
    P.append(B((-5, 32, -5), (5, 34, 5), "temple", 4))
    P.append(B((-6, 34, -6), (6, 36, 6), "temple", 5, d=1))
    group("arm")
    P.append(B((-5.5, 9, -5.5), (5.5, 13, 5.5), "brick", 6, pitch=(11, 2), moss=0.1))
    P.append(B((5, 9.5, -2), (24, 12.5, 2), "brick", 7, pitch=(5, 9), moss=0.2))
    P.append(B((24, 8, -3.5), (31, 14, 3.5), "cobble", 8, d=1, moss=0.25))
    for z in (-3.5, 3.5):                                               # spikes on the maul's faces and tip
        P.append(hcard(25, 30, 11.01, z, z + (3 if z > 0 else -3), sprite(SPIKE, STONE)[::-1 if z < 0 else 1].transpose(1, 0, 2)))
    P.append(C((31, 9, 0), 3, 5, sprite(["7..", "87.", "987", "87.", "7.."], STONE), axis="x") if False else B((-11, 9.5, -2.5), (-5, 12.5, 2.5), "cobble", 9, moss=0.2))
    return P
