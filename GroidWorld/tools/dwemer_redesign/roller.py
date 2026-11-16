"""Brass Roller (Dwemer Ruin): an octagonal brass drum between two gear wheels on four piston feet. The wheels roll it, and to make a wall
they swing forward and grow into two solid shields side by side (no other parts: the drum stays put behind them).
Built so no two visible faces share a plane: neighbouring parts differ in thickness or offset (tools/zcheck.py proves it)."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dw import *
import dw, bt

LEGS = {(1, 1): "leg_fr", (-1, 1): "leg_fl", (1, -1): "leg_br", (-1, -1): "leg_bl"}
CX = 10.0          # wheel axle x (both sides mirrored)
CY = 10
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, CY, 0)), "core": ("body", (0, CY, 8)), "wall_r": ("body", (CX, CY, 0)), "wall_l": ("body", (-CX, CY, 0))}
for (sx, sz), n in LEGS.items(): BONES[n] = ("root", (sx * 4.5, 4, sz * 4.5))


def B(f, t, role, seed, tr=(), **kw):
    return dw._tag(part(tuple(f), tuple(t), bt.make(f, t, role, seed, **kw), list(tr)))


def x_rng(a, b, sgn):
    return (a, b) if sgn > 0 else (-b, -a)


def ring(cx, sgn, r_in, r_out, length, h_even, h_odd, seed, pitch, vc=None):
    """An octagon ring about the x axle: 8 segments, even ones thicker (gear teeth)."""
    P = []; mid = (r_in + r_out) / 2
    for k in range(8):
        h = h_even if k % 2 == 0 else h_odd
        P.append(B((cx - h, CY + r_in, -length / 2), (cx + h, CY + r_out, length / 2), "brass", seed + k, tr=[((cx, CY, 0), (k * 45, 0, 0))], pitch=pitch, vcols=(vc[k % 2] if vc else None)))
    return P


def wheel(sgn, seed):
    """Solid gear wheel: ring (4/3 thick), cross backing plate that closes every gap, 4 spokes, hub, axle stud. Two thicknesses per layer."""
    P = []; cx = CX * sgn
    P += ring(cx, sgn, 5.5, 7.5, 6, 2, 1.5, seed, (3, 2))
    P.append(B((cx - 0.5, CY - 6, -4), (cx + 0.5, CY + 6, 4), "brass", seed + 20, pitch=(4, 4), base_d=-2))
    P.append(B((cx - 1, CY - 4, -6), (cx + 1, CY + 4, 6), "brass", seed + 21, pitch=(4, 4), base_d=-1))
    for k in range(2):
        P.append(B((cx - 2, CY - 5.5, -1), (cx + 2, CY + 5.5, 1), "brass", seed + 22 + k, tr=[((cx, CY, 0), (k * 90, 0, 0))], pitch=(2, 4)))
    for k in range(2):
        P.append(B((cx - 1.5, CY - 5.5, -1), (cx + 1.5, CY + 5.5, 1), "brass", seed + 24 + k, tr=[((cx, CY, 0), (45 + k * 90, 0, 0))], pitch=(2, 4)))
    P.append(B((cx - 2.5, CY - 2.5, -2.5), (cx + 2.5, CY + 2.5, 2.5), "steel", seed + 26, tr=[((cx, CY, 0), (45, 0, 0))]))
    P.append(B((cx - 3, CY - 1, -1), (cx + 3, CY + 1, 1), "brass", seed + 27, pitch=(2, 2), base_d=-2))
    return P


def build_parts():
    P = []
    group("body")
    P += ring(0, 1, 4, 7, 6, 7.5, 7, 1, (6, 6), vc=([3, 11], [3, 10]))                      # the drum: 8 plates, even ones 15 long, odd ones 14
    for sgn in (1, -1):                                              # end caps: two crossed plates that close the octagon
        a = x_rng(6.5, 7.5, sgn); b = x_rng(5.5, 6.5, sgn)
        P.append(B((a[0], CY - 4, -3), (a[1], CY + 4, 3), "brass", 30 + sgn, pitch=(3, 3), base_d=-1))
        P.append(B((b[0], CY - 3, -4), (b[1], CY + 3, 4), "brass", 32 + sgn, pitch=(3, 3), base_d=-2))
        c = x_rng(7, 10, sgn)
        P.append(B((c[0], CY - 1.5, -1.5), (c[1], CY + 1.5, 1.5), "steel", 34 + sgn))   # axle
    P.append(B((-4, 7, 7), (4, 14, 8), "brass", 40, pitch=(4, 4)))                       # lens bezel on the front plate
    group("core"); P.append(B((-3, 8, 8), (3, 13, 9), "lens", 41))
    group("wall_r"); P += wheel(1, 11)
    group("wall_l"); P += wheel(-1, 12)
    for (sx, sz), n in LEGS.items():
        group(n); cx, cz = sx * 4.5, sz * 4.5
        P.append(B((cx - 1, 1, cz - 1), (cx + 1, 4, cz + 1), "steel", 50 + sx + sz))
        P.append(B((cx - 2, 0, cz - 2), (cx + 2, 1, cz + 2), "brass", 60 + sx + sz, pitch=(4, 4)))
    return P
