"""Isotope Beetle (new): a heavy dung beetle of glossy dark olive. Its wing cases sit parted down the middle, and through the gap a cluster of
uranium crystals glows on its back; a broad thorax, a head with bone mandibles, acid pupils and two antennae, six jointed legs. Everyone near
it soaks up its glow (a meter fills while you stand in the light and bursts at full)."""
from tox2 import *
import numpy as np
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 7, 0)), "head": ("body", (0, 7, 7)), "elytra_l": ("body", (-0.5, 12, 3)),
         "elytra_r": ("body", (0.5, 12, 3)), "core": ("body", (0, 11, -3)), "legs_l": ("body", (-4, 6, 0)), "legs_r": ("body", (4, 6, 0))}
MAND = ["44..", ".43.", "..32", "..2."]
ANT = ["...4", "..3.", ".3..", "3..."]
LEG = ["44...", "..3..", "..3..", "...2.", "...2.", "....2"]


def build_parts():
    P = []
    group("body")
    P.append(B((-5, 4, -8), (5, 11, 2), "tmoss", 1, d=-1))
    P.append(B((-3.5, 5, 2), (3.5, 10, 7), "oshell", 2, d=1))
    group("core")
    for (x, z, a, lean, h) in ((0, -3, 0, 0, 9), (-1, -1, 50, -18, 6), (1, -5, 120, 18, 7), (0.5, -1.5, 200, 22, 5), (-0.5, -6, 300, -12, 6)):
        img = crystal(h)
        for k in (0, 90): P.append(C((x - img.shape[1] / 2, 11, z), img.shape[1], h, img, tr=[((x, 11, z), (lean, a + k, 0))]))
    for g, s in (("elytra_l", -1), ("elytra_r", 1)):
        group(g)
        x0 = -6.5 if s < 0 else 0.5
        P.append(B((x0, 10, -9 - (s > 0) * 0.5), (x0 + 6, 12, 3 - (s > 0) * 0.5), "oshell", 3 + s, d=1, tr=[((0.5 * s, 12, 3), (0, 0, -16 * s))]))
    group("head")
    t = make((-2.5, 5, 7), (2.5, 9, 10), "oshell", 5); t["front"] = eye_glow(t["front"], ((1, 0), (1, 4))); P.append(dw._tag(part((-2.5, 5, 7), (2.5, 9, 10), t)))
    m = sprite(MAND, BONE)
    P.append(C((0.5, 4, 10.2), 4, 4, m)); P.append(C((-4.5, 4, 10.2), 4, 4, m[:, ::-1]))
    a = sprite(ANT, OLIVE[4:])
    P.append(C((1, 9, 9), 4, 4, a, tr=[((1, 9, 9), (0, -30, 0))])); P.append(C((-5, 9, 9), 4, 4, a[:, ::-1], tr=[((-1, 9, 9), (0, 30, 0))]))
    leg = sprite(LEG, OLIVE[3:])
    for g, s in (("legs_l", -1), ("legs_r", 1)):
        group(g)
        for z, yaw in ((4, 30), (0, 0), (-4, -30)):
            P.append(C((4 * s if s > 0 else 4 * s - 5, 0, z), 5, 6, leg if s > 0 else leg[:, ::-1], tr=[((4 * s, 6, z), (0, yaw * s, 0))]))
    return P
