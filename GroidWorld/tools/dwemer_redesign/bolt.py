"""Bolt-Thrower (Dwemer Ruin ward): a Dwemer siege crossbow on four piston legs."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dw import *
import dw

LEG = {(1, 1): "fr", (-1, 1): "fl", (1, -1): "br", (-1, -1): "bl"}
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 10, 0)), "sight": ("body", (0, 15, 8)), "shield": ("body", (0, 12, 9)), "rack": ("body", (0, 13, -7)),
         "swivel": ("body", (0, 14, 0)), "ballista": ("swivel", (0, 20, 0)), "prod_r": ("ballista", (4, 22.5, 10.5)), "prod_l": ("ballista", (-4, 22.5, 10.5)),
         "bolt": ("ballista", (0, 24, 2)), "gear_r": ("ballista", (5.1, 22.5, -5.5)), "gear_l": ("ballista", (-5.1, 22.5, -5.5)), "crank": ("ballista", (0, 23, -16))}
for (sx, sz), n in LEG.items():
    BONES["leg_" + n] = ("body", (sx * 7, 10.5, sz * 5)); BONES["shin_" + n] = ("leg_" + n, (sx * 13, 13, sz * 8.5))


def build_parts():
    P = []
    group("body")
    P.append(box((-6, 8, -7), (6, 13, 7), "brass", 1, motif="fret"))
    P.append(box((-8, 9, -5), (8, 12, 5), "brass", 2))
    P.append(box((0, 12, -6), (7, 14, 6), "brass", 3, tr=[((0, 13, 0), (0, 0, -14))]))
    P.append(box((-7, 12, -6), (0, 14, 6), "brass", 3, tr=[((0, 13, 0), (0, 0, 14))]))
    group("sight")
    P.append(box((-1, 13, 7), (1, 17, 9), "steel", 75, framed=False))
    P.append(box((-3, 14, 8.5), (3, 18, 10.5), "lens", 76))
    group("shield"); P.append(box((-5, 12, 9), (5, 14, 11), "dark", 77, tr=[((0, 12, 9), (-18, 0, 0))], motif="key"))
    group("rack")
    for x in (-3, 0, 3):
        P.append(box((x - 1, 13, -11), (x + 1, 14, -3), "steel", 73, framed=False))
        P.append(box((x - 1, 13, -3), (x + 1, 14, -1), "brass", 74, framed=False))
    for (sx, sz), tag in LEG.items():
        hip = (sx * 7, 10.5, sz * 5); knee = (sx * 13, 13, sz * 8.5); foot = (sx * 16, 1.5, sz * 11); s = 20 + (sz < 0)
        group("leg_" + tag)
        P.append(beam(hip, knee, 4, 4, "brass", s, hint=(0, 0, 1)))
        P.append(box((knee[0] - 2, knee[1] - 2, knee[2] - 2), (knee[0] + 2, knee[1] + 2, knee[2] + 2), "dark", 30, motif="key"))
        group("shin_" + tag)
        P.append(beam(knee, foot, 3, 3, "brass", s + 4, hint=(0, 0, 1)))
        P.append(beam((knee[0] + sx * 1.5, knee[1] - 1, knee[2] + sz * 1.5), (foot[0] + sx * 1.5, foot[1] + 2, foot[2] + sz * 1.5), 1, 1, "steel", 25, hint=(0, 0, 1)))
        P.append(box((sx * 16 - 2, 0, sz * 11 - 2), (sx * 16 + 2, 2, sz * 11 + 2), "brass", s + 8))
    group("swivel")
    P.append(box((-2, 14, -2), (2, 17, 2), "steel", 40, framed=False))
    P.append(box((-5, 16, -5), (5, 18, 5), "dark", 41, motif="spiral"))
    group("ballista")
    P.append(box((-4, 18, -9), (4, 21, 9), "brass", 42, motif="fret"))
    P.append(box((-2, 21, -11), (2, 23, 14), "brass", 43))
    for z in (-8, -1, 6, 11):
        P.append(box((-3, 20.5, z), (3, 23.5, z + 1), "dark", 44, framed=False))
    P.append(box((-1, 23, -9), (1, 24, 13), "steel", 45, framed=False))
    P.append(box((-4, 20, 8), (4, 25, 13), "brass", 50, motif="spiral"))
    P.append(box((-5, 20, -16), (5, 25, -12), "brass", 70, motif="key"))
    group("crank")
    P.append(beam((0, 23, -16), (0, 23, -20), 2, 2, "steel", 71, hint=(1, 0, 0)))
    P.append(box((-3, 22, -22), (3, 24, -20), "brass", 72))
    for sx in (1, -1):
        group("gear_r" if sx > 0 else "gear_l")
        P.append(card((sx * 5.1, 18.5, -9.5), 8, 8, spoked(8, seed=4), [((sx * 5.1, 18.5, -9.5), (0, -90, 0))]))
        group("prod_r" if sx > 0 else "prod_l")
        P.append(card((sx * 4.1, 19.5, 6.5), 6, 6, spoked(6, seed=3), [((sx * 4.1, 19.5, 6.5), (0, -90, 0))]))
        P.append(beam((sx * 4, 22.5, 10.5), (sx * 9.5, 22.5, 9.5), 4, 4, "brass", 51, hint=(0, 1, 0)))
        P.append(beam((sx * 9.5, 22.5, 9.5), (sx * 14.5, 22.5, 6.5), 3, 3, "brass", 52, hint=(0, 1, 0)))
        P.append(beam((sx * 14.5, 22.5, 6.5), (sx * 17, 22.5, 3), 2, 2, "brass", 53, hint=(0, 1, 0)))
        P.append(box((min(sx * 16, sx * 18), 21.5, 2), (max(sx * 16, sx * 18), 23.5, 4), "steel", 54, framed=False))
        P.append(beam((sx * 17.5, 22.5, 2.5), (0.5 * sx, 23.5, -2), 1, 1, "iron", 55, hint=(0, 1, 0)))
    group("bolt")
    P.append(box((-1, 24, -4), (1, 26, 16), "steel", 60, framed=False))
    P.append(box((-2, 23.5, -5), (2, 26.5, -3), "brass", 61))
    P.append(box((-2, 24, 16), (2, 26, 19), "brass", 62, framed=False))
    P.append(box((-1, 24.5, 19), (1, 25.5, 22), "ember", 63))
    return P
