"""Verdigris Mite: a silverfish gone to oxidized copper. Seven carapace plates in verdigris scale crust, wider in the middle, clusters of
verdigris crystal growing out of three of them, hooked copper mandibles, antennae, three pairs of jointed legs, two tail cerci.
Rig kept: mite, segment0..6, layer0..2 (the silverfish pivots; the layers carry the crystals)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cu import *
import numpy as np

BONES = {"mite": (None, (0, 0, 0)), "segment0": ("mite", (0, 2, 3.5)), "segment1": ("mite", (0, 3, 1.5)), "layer2": ("segment1", (0, 5, 1.5)),
         "segment2": ("mite", (0, 4, -1)), "layer0": ("segment2", (0, 8, -1)), "segment3": ("mite", (0, 3, -4)), "segment4": ("mite", (0, 2, -7)),
         "layer1": ("segment4", (0, 4, -7)), "segment5": ("mite", (0, 1, -9.5)), "segment6": ("mite", (0, 1, -11.5))}

OX = STAGES[3]
CRYSTAL = [
    "..9..",
    ".989.",
    ".878.",
    "87678",
    "65456",
]
MANDIBLE = [".87", "65."]                                     # a hook, root at the left (the head)
ANTENNA = ["...7", "..6.", ".5..", "4..."]
LEG = ["556", "..5", "..4"]                                   # out from the body, a knee, down to the floor
CERCUS = ["...5", "..5.", "45.."]


def plate(f, t, seed, d=0):
    """A carapace plate: oxidized crust on top and sides, its belly a darker copper."""
    return B(f, t, "oxid", seed, faces={"bottom": "copper"}, d=d - 1)


def crystals(cx, y, cz, s=1.0):
    img = sprite(CRYSTAL, OX)
    w, h = 5, 5
    return [C((cx - w / 2, y - 1, cz), w, h, img, tr=[((cx, y, cz), (0, a, 0))]) for a in (40, -50)]


def build_parts():
    P = []
    group("segment0")
    P.append(plate((-2, 0, 2.5), (2, 2, 5.5), 1, d=-1))
    mand = sprite(MANDIBLE, STAGES[0])
    for s in (1, -1):
        P.append(C((1.5 * s, 0, 5.5), 3, 2, mand, tr=[((1.5 * s, 0, 5.5), (0, -20 * s, 0))], axis="x"))
        P.append(C((0.5 * s, 1.5, 4.5), 4, 4, sprite(ANTENNA, OX), tr=[((0.5 * s, 1.5, 4.5), (0, -30 * s, 0))], axis="x"))
    group("segment1"); P.append(plate((-2.5, 0, 0.5), (2.5, 3, 2.5), 2))
    group("segment2"); P.append(plate((-3.5, 0, -2.5), (3.5, 4, 0.5), 3, d=1))
    group("segment3"); P.append(plate((-3, 0, -5.5), (3, 3, -2.5), 4))
    group("segment4"); P.append(plate((-2, 0, -8.5), (2, 2, -5.5), 5))
    group("segment5"); P.append(plate((-1.5, 0, -10.5), (1.5, 1, -8.5), 6, d=-1))
    group("segment6"); P.append(plate((-1, 0, -12.5), (1, 1, -10.5), 7, d=-1))
    cer = sprite(CERCUS, OX)
    for s in (1, -1):
        P.append(C((0.5 * s, 0, -15.5), 3, 3, cer[:, ::-1], tr=[((0.5 * s, 0, -12.5), (0, 20 * s, 0))], axis="x"))
    leg = sprite(LEG, [OX[i] for i in (0, 1, 1, 2, 2, 3, 4)])
    for g, z, x in (("segment1", 1.5, 2.5), ("segment2", -1, 3.5), ("segment3", -4, 3)):
        group(g)
        P.append(C((x, 0, z), 3, 3, leg, tr=[((x, 0, z), (0, -15, 0))]))
        P.append(C((-x - 3, 0, z), 3, 3, leg[:, ::-1], tr=[((-x, 0, z), (0, 15, 0))]))
    group("layer0"); P += crystals(-1, 4, -1)
    group("layer1"); P += crystals(0.5, 2, -7)
    return P
