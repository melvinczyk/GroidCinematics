"""Bronze Cicada (Labyrinth bronze support): a Dwemer song-engine. Tymbal drums, an organ-pipe rack, a flared resonator horn, glass wings, a cog."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from dw import *
import dw

BONES = {"root": (None, (0, 0, 0)), "body": ("root", (0, 12, 0)), "head": ("body", (0, 12, 4)), "ant_r": ("head", (2.5, 15, 7.5)), "ant_l": ("head", (-2.5, 15, 7.5)),
         "jaw": ("head", (0, 11, 7)), "eye_r": ("head", (3, 12.5, 6.5)), "eye_l": ("head", (-3, 12.5, 6.5)), "cog": ("body", (0, 16.5, 0)),
         "tail": ("body", (0, 10, -4)), "drum_r": ("tail", (3.1, 10, -9)), "drum_l": ("tail", (-3.1, 10, -9)), "pipes_r": ("tail", (1.2, 12, -8.5)), "pipes_l": ("tail", (-1.2, 12, -8.5)),
         "horn": ("tail", (0, 10, -17)), "wing_r": ("body", (3, 14, -3)), "wing_l": ("body", (-3, 14, -3)),
         "arm_r": ("body", (4, 8, 1)), "arm_l": ("body", (-4, 8, 1)), "fore_r": ("arm_r", (4, 6.6, 5)), "fore_l": ("arm_l", (-4, 6.6, 5))}


def wing_tex(w, h, flip=False):
    img = np.zeros((h, w, 4))
    for y in range(h):
        for x in range(w):
            u = x / (w - 1); low = h * (0.95 - 0.6 * u)
            if y > low: continue
            if y == 0 or y >= low - 1 or x == 0 or (u > 0.85 and y > (1 - u) * h * 2):
                img[y, x] = (*RAMP[8 if (y == 0 or x == 0) else 6], 1)
            elif (x - 2 * y) % 6 == 0 or x == 1:
                img[y, x] = (*RAMP[5], 1)
            else:
                g = 1 + int(((x * 31 + y * 17) % 7) > 5) + int(x < w * 0.3)
                img[y, x] = (*VERD[min(g, 3)], 1)
    return img[:, ::-1] if flip else img


def fork():
    a = np.zeros((9, 5, 4))
    for y in range(9):
        a[y, 1] = a[y, 3] = (*RAMP[5 + (y < 4) + (y < 2)], 1)
        a[y, 2] = (*RAMP[6], 1) if y > 5 else (0, 0, 0, 0)
    a[0, 1] = a[0, 3] = (*EMBER[4], 2.0)
    a[8, 1:4] = (*RAMP[8], 1)
    return a


def build_parts():
    P = []
    tail_tr = [((0, 10, -4), (-12, 0, 0))]
    group("tail")
    P.append(box((-3, 7, -13), (3, 13, -4), "brass", 1, tr=tail_tr))
    for i, (lo, hi, w) in enumerate(((-17, -13, 2), (-20, -17, 4), (-22, -20, 6))):
        group("horn"); P.append(box((-w / 2, 10 - w / 2, lo), (w / 2, 10 + w / 2, hi), "brass" if i < 2 else "dark", 30 + i, tr=tail_tr))
    P.append(box((-2, 8, -22.5), (2, 12, -21.5), "ember", 33, tr=tail_tr))
    for sx in (1, -1):
        group("drum_r" if sx > 0 else "drum_l")
        O = (sx * 3.1, 7.5, -5.5)
        P.append(card(O, 7, 5, spoked(7, seed=5)[:5], [(O, (0, 90, 0))] + tail_tr))
        group("pipes_r" if sx > 0 else "pipes_l")
        for k, (z, L) in enumerate(((-6, 6), (-8.5, 8), (-11, 10))):
            lo, hi = (sx * 1.2 - 1, sx * 1.2 + 1)
            P.append(box((min(lo, hi), 12, z - 1), (max(lo, hi), 12 + L, z + 1), "steel" if k == 1 else "brass", 10 + k + (sx > 0) * 3, framed=False, tr=[((0, 12, z), (-12, 0, sx * 7))] + tail_tr))
            a, b = sx * 1.2 - 1.5, sx * 1.2 + 1.5
            P.append(box((min(a, b), 12 + L, z - 1.5), (max(a, b), 13 + L, z + 1.5), "dark", 20 + k, framed=False, tr=[((0, 12, z), (-12, 0, sx * 7))] + tail_tr))
    group("body")
    P.append(box((-3, 9, -4), (3, 15, 4), "brass", 40, motif="spiral", tr=[((0, 12, 0), (6, 0, 0))]))
    P.append(box((-2, 15, -3), (2, 16, 3), "dark", 41))
    group("cog"); P.append(card((-4.5, 16.5, 4.5), 9, 9, spoked(9, seed=8), [((0, 16.5, 4.5), (-90, 0, 0))]))
    group("head"); P.append(box((-3, 10, 4), (3, 15, 8), "brass", 50, tr=[((0, 12, 5), (-8, 0, 0))]))
    group("jaw"); P.append(box((-1, 8, 7), (1, 11, 9), "iron", 52, framed=False, tr=[((0, 11, 7), (-20, 0, 0))]))
    for sx in (1, -1):
        group("eye_r" if sx > 0 else "eye_l")
        lo, hi = (3, 6) if sx > 0 else (-6, -3)
        P.append(box((lo, 11, 5), (hi, 14, 8), "lens", 51, tr=[((sx * 3, 12, 5), (-8, 0, 0))]))
        group("ant_r" if sx > 0 else "ant_l")
        P.append(card((sx * 2.5 - 2.5, 15, 7.5), 5, 9, fork(), [((sx * 2.5, 15, 7.5), (-32, sx * 22, 0))]))
        group("arm_r" if sx > 0 else "arm_l")
        lo, hi = (3, 5) if sx > 0 else (-5, -3)
        P.append(box((lo, 7, 1), (hi, 9, 7), "brass", 55, tr=[((sx * 4, 8, 1), (35, 0, 0))]))
        group("fore_r" if sx > 0 else "fore_l")
        P.append(box((lo, 6, 6), (hi, 8, 10), "steel", 56, framed=False, tr=[((sx * 4, 7, 6), (-30, 0, 0))]))
        group("wing_r" if sx > 0 else "wing_l")
        ww, wh = 16, 9; x0 = 3 if sx > 0 else -3 - ww; fl = sx < 0
        P.append(card((x0, 14, -3), ww, wh, wing_tex(ww, wh, fl), [((sx * 3, 14, -3), (-80, 0, 0)), ((sx * 3, 14, -3), (0, sx * 10, sx * -6))], wing_tex(ww, wh, not fl)))
    return P
