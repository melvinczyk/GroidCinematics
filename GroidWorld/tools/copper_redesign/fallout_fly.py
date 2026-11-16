"""Fallout Fly (revamp): a bloated olive fly hauling a leaking waste drum. A banded chitin thorax and abdomen, a head with two big waste-lit
compound eyes and a proboscis, three pairs of jointed legs, veined wings, and behind it a rusted drum strapped on with a hazard band, a lit
waste window and a drip. Rig kept: all, body, legs (legs1-3), wings (left/right), sac (the drum)."""
from tx import *
import numpy as np
BONES = {"all": (None, (0, 0, 0)), "body": ("all", (0, 7, 0)), "legs": ("body", (0, 8, -1)), "legs1": ("legs", (0, 4, 2)), "legs2": ("legs", (0, 4, 0)),
         "legs3": ("legs", (0, 4, -2)), "wings": ("body", (0, 8, -1)), "leftwing": ("wings", (3.5, 10, 1)), "rightwing": ("wings", (-3.5, 10, 1)), "sac": ("body", (0, 7, -5))}
LEG = ["4...", ".3..", ".3..", "..2.", "..21"]
WING = ["..5555..", ".566665.", "56556665", "56565665", "5656565.", ".56565..", "..5555..", "...55..."]
DRIP = ["2", "3", ".", "4"]


def eye_front():
    img = chitin(4, 5, "front", 3, d=-1)
    for (y, x) in ((1, 0), (2, 0), (1, 1), (1, 3), (1, 4), (2, 4), (2, 1), (2, 3)): img[y, x] = (*WASTE[2 + (x in (0, 4))], 2.0)
    return img


def build_parts():
    P = []
    group("body")
    P.append(B((-3.5, 4, -2), (3.5, 10, 4), "chitin", 1))
    t = make((-2.5, 5, 4), (2.5, 9, 7), "chitin", 2, d=1); t["front"] = eye_front(); P.append(dw._tag(part((-2.5, 5, 4), (2.5, 9, 7), t)))
    P.append(C((-0.5, 2, 7), 1, 3, sprite(["2", "2", "1"], CHIT)))
    P.append(B((-3, 4.5, -5), (3, 9.5, -2), "chitin", 3, d=-1))
    leg = sprite(LEG, CHIT)
    for g, z in (("legs1", 2), ("legs2", 0), ("legs3", -2)):
        group(g)
        P.append(C((3.5, 0, z), 4, 5, leg))
        P.append(C((-7.5, 0, z), 4, 5, leg[:, ::-1]))
    wpal = R((40, 50, 40), (60, 70, 56), (80, 92, 74), (100, 112, 92), (120, 132, 110), (90, 104, 86), (180, 196, 176))
    wimg = sprite(WING, wpal); wimg[..., 3] = np.where(wimg[..., 3] > 0, 0.75, 0)
    def wcard(x0, s):
        p = part((x0, 10, -7), (x0 + 8 * s if s > 0 else x0, 10, 1), {"top": wimg, "bottom": wimg[::-1]}) if s > 0 else part((x0 - 8, 10, -7), (x0, 10, 1), {"top": wimg[:, ::-1], "bottom": wimg[::-1, ::-1]})
        p["double"] = True; p["tr"] = [((3.5 * s, 10, 1), (0, 0, -18 * s))]; return dw._tag(p)
    group("leftwing"); P.append(wcard(3.5, 1))
    group("rightwing"); P.append(wcard(-3.5, -1))
    group("sac")                                                         # the waste drum
    t = make((-3, 3, -12), (3, 9, -6), "rust", 10, stripe=1)
    t["right"][2:4, 1:4] = glow(2, 3, WASTE); t["left"][2:4, 2:5] = glow(2, 3, WASTE)
    P.append(dw._tag(part((-3, 3, -12), (3, 9, -6), t)))
    P.append(B((-3.5, 8.5, -11.5), (3.5, 9.5, -6.5), "rust", 11, d=1))
    P.append(B((-0.5, 3, -6), (0.5, 9, -5), "leather", 12))
    P.append(C((-0.5, 0, -9), 1, 3, sprite(DRIP[:3], WASTE)))
    return P
