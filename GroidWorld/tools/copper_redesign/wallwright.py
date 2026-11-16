"""Wallwright (new, a stone beast): a hulking four-legged beast of mossy masonry. A towering brick shoulder hump with standing stones along its
spine, a lower rear, a heavy blocky head held low with a cobble muzzle, amber eyes under a brick brow and two curved stone horns, thick pillar
legs on wide cobble feet, a short tail of stones. It rears and stomps, and walls of brick rise round its prey."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from st import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 12, 0)), "head": ("body", (0, 15, 9)), "tail": ("body", (0, 15, -11)),
         "leg_fr": ("body", (5, 12, 5)), "leg_fl": ("body", (-5, 12, 5)), "leg_br": ("body", (5, 12, -7)), "leg_bl": ("body", (-5, 12, -7))}


def head_front():
    img = brick(8, 8, "front", 21, pitch=(4, 3), moss=0.2)
    img[1, :, :3] = STONE[8]; img[2, :, :3] = STONE[1]
    for x in (1, 6): img[3, x] = (*LUMEN[3], 2.0)
    for x in (2, 5): img[3, x] = (*LUMEN[1], 2.0)
    return img


def muzzle_front():
    img = cobble(5, 6, "front", 22, moss=0)
    img[1, 1, :3] = STONE[0]; img[1, 4, :3] = STONE[0]                # nostrils, a pixel between
    img[3, :, :3] = STONE[1]                                            # the mouth line
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-6, 10, -12), (6, 18, 0), "brick", 1, pitch=(6, 3), moss=0.25, tr=[((0, 18, 0), (-6, 0, 0))]))     # rear, tilted down behind
    P.append(B((-7, 8, -1), (7, 21, 9), "brick", 2, pitch=(7, 3), moss=0.35))                                       # shoulder hump
    for i, (z, h) in enumerate(((5, 5), (1, 6), (-4, 4), (-9, 3))):                                               # standing stones
        y0 = 21 if z > -1 else 18
        P.append(B((-1.5, y0, z - 1), (1.5, y0 + h, z + 2), "temple", 3 + i, d=1, tr=[((0, y0, z), (-10, 0, 0))]))
    group("head")
    t = make((-4, 10, 9), (4, 18, 16), "brick", 10, pitch=(4, 3), moss=0.3); t["front"] = head_front()
    P.append(dw._tag(part((-4, 10, 9), (4, 18, 16), t)))
    t = make((-3, 9, 16), (3, 14, 20), "cobble", 11, moss=0.1); t["front"] = muzzle_front()
    P.append(dw._tag(part((-3, 9, 16), (3, 14, 20), t)))
    for s in (1, -1):                                                   # horns: a thick root out to the side, a tip curving up and forward
        x0 = 4 if s > 0 else -7
        P.append(B((x0, 15, 11), (x0 + 3, 18, 14), "temple", 12 + s, d=1))
        P.append(B((5.5 * s - 1, 17, 11.5), (5.5 * s + 1, 23, 13.5), "temple", 14 + s, d=1, tr=[((5.5 * s, 17, 12.5), (-25, 0, -20 * s))]))
    group("tail")
    P.append(B((-1.5, 11, -15), (1.5, 15, -11), "cobble", 20, moss=0.3, tr=[((0, 15, -11), (30, 0, 0))]))
    for g, x0, z0 in (("leg_fr", 2.5, 3), ("leg_fl", -7.5, 3), ("leg_br", 2.5, -9.5), ("leg_bl", -7.5, -9.5)):
        group(g)
        P.append(B((x0, 3, z0), (x0 + 5, 13, z0 + 5), "brick", 30 + int(x0 + z0), d=-1, pitch=(5, 3), moss=0.15))
        P.append(B((x0 - 0.5, 0, z0 - 0.5), (x0 + 5.5, 3, z0 + 6.5), "cobble", 31 + int(x0 + z0), d=-1, moss=0.1))
    return P
