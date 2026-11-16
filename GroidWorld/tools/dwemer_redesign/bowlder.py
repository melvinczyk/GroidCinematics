"""Brass Bowlder (Dwemer Ruin brute): a hunched Dwemer armadillo-engine: banded back plates, steam stacks, furnace belly, piston arms."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dw import *
import dw

BONES = {"root": (None, (0, 0, 0)), "torso": ("root", (0, 14, 0)), "head": ("torso", (0, 28, 4)), "belly": ("torso", (0, 17, 6)),
         "plate_0": ("torso", (0, 29, -6)), "plate_1": ("torso", (0, 26, -6)), "plate_2": ("torso", (0, 23, -6)), "plate_3": ("torso", (0, 20, -6)),
         "stack_r": ("torso", (5, 28, -7)), "stack_l": ("torso", (-5, 28, -7)),
         "arm_r": ("torso", (11, 26, 0)), "arm_l": ("torso", (-11, 26, 0)), "fore_r": ("arm_r", (12, 12, 0)), "fore_l": ("arm_l", (-12, 12, 0)),
         "gear_r": ("arm_r", (14.1, 26, 0)), "gear_l": ("arm_l", (-14.1, 26, 0)), "leg_r": ("root", (5, 14, -1)), "leg_l": ("root", (-5, 14, -1))}


def build_parts():
    P = []
    lean = [((0, 14, 0), (10, 0, 0))]
    group("torso")
    P.append(box((-5, 14, -5), (5, 21, 5), "brass", 1, tr=lean))
    P.append(box((-8, 20, -7), (8, 28, 7), "brass", 2, motif="spiral", tr=lean))
    P.append(box((-6, 20, -9), (6, 28, 9), "brass", 3, tr=lean))
    P.append(box((-5.5, 17, -5.5), (5.5, 19, 5.5), "dark", 4, tr=lean) if False else box((-6, 17, -6), (6, 19, 6), "dark", 4, tr=lean))
    group("belly")
    P.append(box((-4, 15, 5), (4, 20, 6), "dark", 5, tr=lean))
    P.append(box((-3, 16, 6), (3, 19, 7), "ember", 6, tr=lean))
    for i, (y, rx) in enumerate(((25, -4), (22, -9), (19, -14), (16, -19))):
        group("plate_%d" % i)
        P.append(box((-8 + i // 2, y, -10), (8 - i // 2, y + 4, -5), "brass", 10 + i, tr=[((0, y + 4, -6), (rx, 0, 0))] + lean, motif="fret"))
    for sx in (1, -1):
        group("stack_r" if sx > 0 else "stack_l")
        P.append(beam((sx * 4, 28, -6), (sx * 6, 35, -10), 3, 3, "steel", 20 + (sx > 0), hint=(0, 0, 1)))
        P.append(box((min(sx * 3, sx * 8), 34, -12), (max(sx * 3, sx * 8), 36, -8), "dark", 22, framed=False))
        P.append(box((sx * 6 - 1, 36, -11), (sx * 6 + 1, 37, -9), "ember", 23))
    group("head")
    P.append(box((-4, 26, 4), (4, 32, 10), "brass", 30, tr=[((0, 28, 4), (14, 0, 0))], motif="key"))
    P.append(box((-3, 28, 10), (3, 30, 11), "lens", 31, tr=[((0, 28, 4), (14, 0, 0))]))
    P.append(box((-1, 32, 2), (1, 36, 9), "brass", 32, tr=[((0, 32, 2), (14, 0, 0))]))
    P.append(box((-5, 30, 5), (5, 33, 9), "dark", 33, tr=[((0, 32, 5), (14, 0, 0))]))
    for sx in (1, -1):
        sfx = "_r" if sx > 0 else "_l"
        group("arm" + sfx)
        s0, s1 = (min(sx * 8, sx * 14), max(sx * 8, sx * 14))
        P.append(box((s0, 22, -5), (s1, 30, 5), "brass", 40, motif="fret", tr=[((sx * 8, 26, 0), (0, 0, sx * -14))]))
        a0, a1 = (min(sx * 9, sx * 15), max(sx * 9, sx * 15))
        P.append(box((a0, 11, -3), (a1, 22, 3), "brass", 41, motif="spiral", tr=[((sx * 12, 22, 0), (-12, 0, 0))]))
        P.append(box((min(sx * 13, sx * 15), 12, 3), (max(sx * 13, sx * 15), 21, 5), "steel", 43, framed=False, tr=[((sx * 12, 22, 0), (-12, 0, 0))]))
        group("gear" + sfx)
        P.append(card((sx * 14.1, 22, -4), 8, 8, spoked(8, seed=2), [((sx * 14.1, 22, -4), (0, -90, 0))]))
        group("fore" + sfx)
        P.append(box((a0 - (sx < 0), 3, 1), (a1 + (sx > 0), 12, 9), "brass", 44, motif="fret"))
        P.append(box((a0 - 1 * (sx < 0), 0, 4), (a1 + 1 * (sx > 0), 6, 12), "brass", 45, motif="spiral"))
        P.append(box((a0 - 1 * (sx < 0), 5, 4), (a1 + 1 * (sx > 0), 7, 12), "dark", 46, framed=False))
        group("leg" + sfx)
        P.append(box((sx * 5 - 3, 5, -4), (sx * 5 + 3, 15, 2), "brass", 50, motif="key"))
        P.append(box((sx * 5 - 4, 0, -6), (sx * 5 + 4, 5, 4), "dark", 51, motif="key"))
    return P
