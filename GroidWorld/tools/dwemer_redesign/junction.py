"""Pressure Junction (Dwemer Ruin hazard): a Dwemer boiler-tower with a firebox, a gauge and two valve mains."""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from dw import *
import dw

BONES = {"root": (None, (0, 0, 0)), "boiler": ("root", (0, 11, 0)), "stack": ("boiler", (0, 24, 0)), "fire": ("boiler", (0, 7, 9)), "needle": ("boiler", (0, 13, 8.2)),
         "main_r": ("boiler", (8, 11, 0)), "main_l": ("boiler", (-8, 11, 0)), "wheel_r": ("main_r", (19, 11, 0)), "wheel_l": ("main_l", (-19, 11, 0))}


def dial():
    n = 7; img = np.zeros((n, n, 4)); c = 3
    for y in range(n):
        for x in range(n):
            r = math.hypot(x - c, y - c)
            if r < 2.2: img[y, x] = (0.93, 0.9, 0.78, 1)
            elif r < 3.4: img[y, x] = (*RAMP[5 if (x + y) % 2 else 7], 1)
    return img


def needle_img():
    img = np.zeros((7, 7, 4))
    for k in range(3): img[3 - k, 3] = (0.75, 0.1, 0.08, 1)
    img[3, 3] = (0.3, 0.05, 0.05, 1)
    return img


def build_parts():
    P = []
    group("root")
    P.append(box((-11, 0, -9), (11, 3, 9), "dark", 1))
    for sx in (1, -1):
        for sz in (1, -1):
            P.append(box((sx * 9 - 2, 3, sz * 7 - 2), (sx * 9 + 2, 6, sz * 7 + 2), "brass", 2 + sx + sz))
    group("boiler")
    P.append(box((-8, 3, -6), (8, 19, 6), "brass", 10, motif="spiral"))
    P.append(box((-6, 3, -8), (6, 19, 8), "brass", 11))
    for y in (6, 17):
        P.append(box((-8.5, y, -8.5), (8.5, y + 2, 8.5), "dark", 12, framed=True))
    P.append(box((-6, 19, -5), (6, 22, 5), "brass", 13))
    P.append(box((-4, 22, -4), (4, 24, 4), "dark", 14))
    P.append(box((-5, 4, 8), (5, 11, 9), "dark", 20))
    for x in (-3, -1, 1, 3):
        P.append(box((x - 0.5, 5, 10), (x + 0.5, 10, 11), "iron", 22, framed=False))
    P.append(box((-5, 8.5, 8), (5, 9.5, 9), "dark", 23, framed=False))
    P.append(card((-3.5, 9.5, 8.1), 7, 7, dial(), []))
    group("stack")
    P.append(box((-2, 24, -2), (2, 31, 2), "steel", 15, framed=False))
    P.append(box((-3, 30, -3), (3, 32, 3), "brass", 16))
    P.append(box((-1, 32, -1), (1, 33, 1), "ember", 17))
    group("fire"); P.append(box((-4, 5, 9), (4, 10, 10), "ember", 21))
    group("needle"); P.append(card((-3.5, 9.5, 8.3), 7, 7, needle_img(), []))
    for sx in (1, -1):
        group("main_r" if sx > 0 else "main_l")
        P.append(beam((sx * 8, 11, 0), (sx * 18, 11, 0), 4, 4, "steel", 30, hint=(0, 0, 1)))
        for x in (10, 14):
            P.append(box((min(sx * x - 1, sx * x + 1), 9, -3), (max(sx * x - 1, sx * x + 1), 13, 3), "brass", 31 + x))
        P.append(box((sx * 12 - 1, 13, -1), (sx * 12 + 1, 17, 1), "steel", 33, framed=False))
        P.append(box((min(sx * 16, sx * 18), 10, -2), (max(sx * 16, sx * 18), 12, 2), "dark", 34))
        group("wheel_r" if sx > 0 else "wheel_l")
        P.append(card((sx * 19, 7.5, -3.5), 7, 7, spoked(7, seed=9), [((sx * 19, 7.5, -3.5), (0, -90, 0))]))
    return P
