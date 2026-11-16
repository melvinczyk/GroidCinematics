"""Rod Sentry: a lightning rod on a cut-copper pedestal. A deepslate plinth, a pedestal with four buttress fins, an iron socket, a shaft with
three ceramic insulators, a crown of four prongs round a small caged spark. Rig kept: sentry (root), rod (pivot y 12)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cu import *
import numpy as np

BONES = {"sentry": (None, (0, 0, 0)), "rod": ("sentry", (0, 12, 0))}

CROWN = [  # one prong pair, crossed twice: horns curling out round the spark
    "3.......3",
    "4.......4",
    "34.....43",
    ".3.....3.",
    ".34...43.",
    "..3...3..",
    "..34.43..",
    "...333...",
]


def build_parts():
    P = []
    group("sentry")
    P.append(B((-7, 0, -7), (7, 2, 7), "stone", 1))
    P.append(B((-6, 2, -6), (6, 4, 6), "copper", 2, d=-1, pitch=(4, 9)))
    P.append(B((-5, 4, -5), (5, 10, 5), "copper", 3, pitch=(5, 3)))
    for k in range(4):                                                  # buttress fins, one per side, sloped
        P.append(B((-1, 3, 4), (1, 10, 6), "copper", 10 + k, d=-1, tr=[((0, 10, 5), (-24, 0, 0)), ((0, 0, 0), (0, 90 * k, 0))]))
    P.append(B((-6, 10, -6), (6, 12, 6), "copper", 4, d=1, pitch=(6, 9)))
    group("rod")
    P.append(B((-2, 12, -2), (2, 15, 2), "iron", 5))
    P.append(B((-1, 15, -1), (1, 28, 1), "copper", 6))
    for i, y in enumerate((17, 20, 23)):
        P.append(B((-2.5, y, -2.5), (2.5, y + 1, 2.5), "ceramic", 7 + i))
    P.append(B((-1.5, 28, -1.5), (1.5, 30, 1.5), "copper", 20, d=1))
    P.append(B((-1, 30.5, -1), (1, 32.5, 1), "elec", 21))
    img = sprite(CROWN, STAGES[0][4:])
    for a in (45, -45):
        P.append(C((-4.5, 29, 0), 9, 8, img, tr=[((0, 29, 0), (0, a, 0))]))
    return P
