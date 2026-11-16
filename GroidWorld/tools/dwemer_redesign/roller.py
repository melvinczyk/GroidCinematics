"""Brass Roller (Dwemer Ruin): a brass ball between two spoked gear-wheels on four piston feet. Rolls, rams, and plants for a wall."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dw import *
import dw

LEGS = {(1, 1): "leg_fr", (-1, 1): "leg_fl", (1, -1): "leg_br", (-1, -1): "leg_bl"}
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 10, 0)), "core": ("body", (0, 10, 8)), "wall_r": ("body", (9, 10, 0)), "wall_l": ("body", (-9, 10, 0)),
         "wall_top": ("body", (0, 17, -1)), "shell_top": ("body", (3, 15, -6))}
for (sx, sz), n in LEGS.items(): BONES[n] = ("root", (sx * 4.5, 4, sz * 4.5))


def wheel(sgn, seed):
    P = []
    x0 = 7.5 if sgn > 0 else -10.5
    img = spoked(14, seed=seed)
    for k, ang in enumerate((0, 45)):
        f, t = (x0, 3, -7), (x0 + 3, 17, 7)
        tx = tex(f, t, "brass", seed + k, framed=False, seams=False)
        tx["right"] = img; tx["left"] = img[:, ::-1]
        P.append(dw._tag(part(f, t, tx, [((x0 + 1.5, 10, 0), (ang, 0, 0))])))
    return P


def build_parts():
    P = []
    group("body")
    P.append(box((-7, 3, -4), (7, 17, 4), "brass", 1))
    P.append(box((-7, 6, -7), (7, 14, 7), "brass", 2))
    P.append(box((-4, 3, -7), (4, 17, 7), "brass", 3, motif="spiral"))
    P.append(box((-7.5, 9, -7.5), (7.5, 11, 7.5), "iron", 4, framed=False))
    P.append(box((-4, 7, 7), (4, 14, 8), "dark", 5))
    P.append(box((-11, 9, -1), (11, 11, 1), "steel", 7, framed=False))
    group("core"); P.append(box((-3, 8, 8), (3, 13, 9), "lens", 6))
    group("wall_r"); P += wheel(1, 11)
    group("wall_l"); P += wheel(-1, 12)
    group("wall_top")
    P.append(box((-1, 17, -5), (1, 22, 3), "brass", 8, framed=False))
    P.append(box((-1, 22, -3), (1, 24, 1), "dark", 9, framed=False))
    group("shell_top")
    P.append(beam((2, 15, -6), (3, 22, -9), 2, 2, "steel", 10))
    P.append(box((2, 22, -10), (4, 24, -8), "iron", 11, framed=False))
    for (sx, sz), n in LEGS.items():
        group(n); cx, cz = sx * 4.5, sz * 4.5
        P.append(box((cx - 1, 1, cz - 1), (cx + 1, 4, cz + 1), "steel", 13 + sx + sz, framed=False))
        P.append(box((cx - 2, 0, cz - 2), (cx + 2, 1, cz + 2), "brass", 17 + sx + sz))
    return P
