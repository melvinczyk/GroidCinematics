"""Shock Cube: a living capacitor. A cage of iron edge bars on galena corner blocks (each corner a pole: scarlet on top, azure below), pale
glass panes, a floating azure core and arcs crackling from the core to the corners. Four textures share one layout (cu.STAGE): stage 0 calm
(the arcs out), 1..3 the crackle frames (arcs in three shapes). Rig kept: root1."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"root1": (None, (0, 8, 0))}
ARCS = [
    ["c.......", ".c......", ".bc.....", "...c....", "...cb...", ".....c..", "......c.", ".......d"],
    ["c.......", ".c......", "..c.....", "..bc....", "....c...", "....bc..", "......c.", ".......d"],
    ["c.......", "cb......", "..c.....", "...c....", "...b.c..", ".....c..", "......cb", ".......d"],
]


def arc():
    k = STAGE[0]
    if k == 0: return np.zeros((8, 8, 4))
    return sprite(ARCS[k - 1], AZURE)


def build_parts():
    P = []
    group("root1")
    for sx in (-1, 1):
        for sy in (0, 1):
            for sz in (-1, 1):
                x0, y0, z0 = (5 if sx > 0 else -8), (13 if sy else 0), (5 if sz > 0 else -8)
                P.append(B((x0, y0, z0), (x0 + 3, y0 + 3, z0 + 3), "galena", 1 + sx + 2 * sy + 4 * sz, d=1 if sy else -1,
                           faces={"top": "scarlet"} if sy else {"bottom": "azure"}))
    for a in (-1, 1):                                                    # edge bars between the corners
        for b in (-1, 1):
            p, q = (6 if a > 0 else -7), (6 if b > 0 else -7)
            P.append(B((p - 0.5, 3, q - 0.5), (p + 1.5, 13, q + 1.5), "iron", 10 + a + 2 * b))
            P.append(B((-5, 0.5 if b < 0 else 13.5, p - 0.5), (5, 2.5 if b < 0 else 15.5, p + 1.5), "iron", 14 + a + 2 * b))
            P.append(B((p - 0.5, 0.5 if b < 0 else 13.5, -5), (p + 1.5, 2.5 if b < 0 else 15.5, 5), "iron", 18 + a + 2 * b))
    for f, t in (((-6, 2, 6.5), (6, 14, 6.5)), ((-6, 2, -6.5), (6, 14, -6.5))):
        P.append(B(f, (t[0], t[1], t[2] + 0.0), "glass", 30) if False else C(f, 12, 12, glass(12, 12, "front", 0)))
    for x in (-6.5, 6.5):
        P.append(C((x, 2, -6), 12, 12, glass(12, 12, "front", 0), axis="x"))
    P.append(B((-2, 6, -2), (2, 10, 2), "elec", 40))
    a = arc()
    for ry in (45, -45):
        P.append(C((-4, 8, 0), 8, 8, a, tr=[((0, 8, 0), (0, ry, 0))]))
        P.append(C((-4, 0, 0), 8, 8, a[::-1], tr=[((0, 8, 0), (0, ry, 0))]))
    return P
