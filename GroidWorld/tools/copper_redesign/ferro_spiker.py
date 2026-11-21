"""Ferro Spiker (new): a crawling pool of ferrofluid. A low glossy black mound, a dome on it with an azure core showing through, and a crown
of ferrofluid spikes (crossed cards, each a black spike with a lit edge) that stand up as it charges. It sinks into the floor, slides under
you as a black stain and erupts as a spike column."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 0, 0)), "crown": ("body", (0, 7, 0)), "core": ("body", (0, 6, 0))}
SPIKE = ["...7.", "...6.", "..56.", "..45.", ".345.", ".234.", "12334"]


def spike(x, z, h, a):
    img = sprite(SPIKE, FERRO)
    if h != 7: img = img[7 - h:]
    w = 5
    return [C((x - w / 2, 7, z), w, h, img, tr=[((x, 7, z), (0, a + k, 0))]) for k in (0, 90)]


def build_parts():
    P = []
    group("body")
    P.append(B((-7, 0.5, -7), (7, 3.5, 7), "ferro", 1, d=-1))
    P.append(B((-9, 0, -5), (9, 1, 5), "ferro", 2, d=-2))
    P.append(B((-5, 0.25, -9), (5, 1.25, 9), "ferro", 3, d=-2))
    t = make((-5, 3.5, -5), (5, 7.5, 5), "ferro", 4)
    f = t["front"]; f[1:3, 3:7] = glow(2, 4, ELEC); t["front"] = f
    P.append(dw._tag(part((-5, 3.5, -5), (5, 7.5, 5), t)))
    group("crown")
    P += spike(0, 0, 7, 0)
    for i, (x, z) in enumerate(((3, 3), (-3, 3), (3, -3), (-3, -3))):
        P += spike(x, z, 5, 45 * (i % 2))
    group("core")
    P.append(B((-1, 7, -1), (1, 8, 1), "elec", 5))
    return P
