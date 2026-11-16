"""Arc Spider (Dwemer Ruin disruptor): a six-legged Dwemer engine carrying a brass tesla coil and a lit arc sphere."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dw import *
import dw

LEGS = [(sx, k) for sx in (1, -1) for k in range(3)]
BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 10, 0)), "head": ("body", (0, 10, 2)), "eye_r": ("head", (2, 10, 7)), "eye_l": ("head", (-2, 10, 7)),
         "mast": ("body", (0, 13, -4)), "arc": ("mast", (0, 31, -4)), "fin_r": ("mast", (1, 24, -4)), "fin_l": ("mast", (-1, 24, -4))}
for sx, k in LEGS:
    n = ("r" if sx > 0 else "l") + str(k)
    z = (-6, -1.5, 3)[k]
    BONES["leg_" + n] = ("body", (sx * 5, 10.5, z)); BONES["shin_" + n] = ("leg_" + n, (sx * 11, 13.5 - k * 0.5, z + (k - 1) * 3))


def build_parts():
    P = []
    group("body")
    P.append(box((-5, 8, -9), (5, 13, 2), "brass", 1, motif="fret"))
    P.append(box((-3, 7, -11), (3, 11, -9), "dark", 5))
    group("head")
    P.append(box((-4, 8, 2), (4, 12, 7), "brass", 2, tr=[((0, 10, 2), (8, 0, 0))]))
    P.append(box((-4, 11, 6), (4, 12, 8), "dark", 3))
    for sx in (1, -1):
        group("eye_r" if sx > 0 else "eye_l")
        lo, hi = (1, 3) if sx > 0 else (-3, -1)
        P.append(box((lo, 9, 7), (hi, 11, 8), "lens", 4))
    for sx, k in LEGS:
        n = ("r" if sx > 0 else "l") + str(k); z = (-6, -1.5, 3)[k]
        hip = (sx * 5, 10.5, z); knee = (sx * 11, 13.5 - k * 0.5, z + (k - 1) * 3); foot = (sx * 15, 1.5, z + (k - 1) * 5)
        group("leg_" + n)
        P.append(beam(hip, knee, 3, 3, "brass", 10 + k, hint=(0, 0, 1)))
        P.append(box((knee[0] - 2, knee[1] - 2, knee[2] - 2), (knee[0] + 2, knee[1] + 2, knee[2] + 2), "dark", 20))
        group("shin_" + n)
        P.append(beam(knee, foot, 3, 3, "brass", 14 + k, hint=(0, 0, 1)))
        P.append(beam((knee[0] + sx * 1.5, knee[1] - 1, knee[2] + 1.5), (foot[0] + sx * 1.5, foot[1] + 2, foot[2] + 1.5), 1, 1, "steel", 17, hint=(0, 0, 1)))
        P.append(box((foot[0] - 2, 0, foot[2] - 2), (foot[0] + 2, 2, foot[2] + 2), "brass", 18))
    group("mast")
    P.append(box((-3, 13, -7), (3, 15, -1), "dark", 30))
    for i, y in enumerate(range(15, 23, 2)):
        w = 6 - i // 2
        P.append(box((-w / 2, y, -4 - w / 2), (w / 2, y + 2, -4 + w / 2), "brass" if i % 2 == 0 else "iron", 31 + i, framed=(i % 2 == 0)))
    P.append(box((-1, 23, -5), (1, 29, -3), "steel", 40, framed=False))
    for sx in (1, -1):
        group("fin_r" if sx > 0 else "fin_l")
        P.append(beam((sx * 1, 24, -4), (sx * 5, 28, -4), 1, 2, "steel", 41, hint=(0, 0, 1)))
        P.append(box((min(sx * 4, sx * 6), 28, -5), (max(sx * 4, sx * 6), 30, -3), "dark", 42, framed=False))
    group("arc")
    P.append(box((-3, 28, -7), (3, 34, -1), "ember", 43))
    P.append(box((-2, 29, -8), (2, 33, 0), "ember", 44))
    P.append(box((-2, 29, -6), (2, 33, -2), "ember", 45))
    P.append(box((-3, 34, -5), (3, 35, -3), "steel", 46, framed=False))
    return P
