"""Draugr Jarl (Delve miniboss, Draugr Barrow): the barrow-king. Gaunt wrapped corpse in Ancient Nord war gear: a banded horned helm over a
face of dry skin and two cold-lit sockets, a fur mantle with gold brooches, turned breast plates over linen bindings, lames at the belt,
big pauldrons with fur trim, bracers, greaves, a round shield and a ragged cloak on his back, a war horn at his belt, an axe in each hand
(the old model's own ebony axes are grafted by build.py: owner rule, weapons stay the mod's item sprites)."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dr import *

SIDES = (("Right", -1), ("Left", 1))


def X(sg, a, b): return (a, b) if sg > 0 else (-b, -a)


def box(sg, x0, y0, z0, x1, y1, z1, kind, seed, tr=(), **kw):
    a = X(sg, x0, x1)
    return B((a[0], y0, z0), (a[1], y1, z1), kind, seed, tr=tr, **kw)


def build_parts():
    P = []
    # ------------------------------------------------------------------ Body
    group("Body")
    P.append(B((-4, 13, -2), (4, 24, 2), "wrap", 1))                                   # the linen-bound trunk
    for sg in (-1, 1):
        a = X(sg, 0.25, 4.25)
        P.append(B((a[0], 15, 2), (a[1], 22, 3), "iron", 2 + sg, tr=[(((a[0] if sg > 0 else a[1]), 18.5, 2.5), (0, -sg * 14, 0))]))   # breast plates turned toward the middle
    P.append(B((-0.5, 15, 2), (0.5, 22, 4), "iron", 5, d=-1))                          # the ridge between them
    P.append(B((-4.5, 12, -2.5), (4.5, 14, 2.5), "leather", 6))                         # belt lames: two courses, the upper one standing out
    P.append(B((-4.5, 14, -3.5), (4.5, 16, 3.5), "iron", 7, d=-1))
    P.append(B((-1, 13, 3.5), (1, 15, 4.5), "gold", 8))                                     # buckle
    group("jarl_mantle")
    P.append(B((-5.5, 22, -3.5), (5.5, 25, 3.5), "fur", 9))                             # fur collar over the shoulders
    P.append(B((-5, 7, -4), (5, 22, -3), "cloth", 10, hem=True, d=0))               # ragged cloak down the back (cloth = wrap tones, torn hem)
    for sg in (-1, 1):
        a = X(sg, 1.5, 3.5)
        P.append(B((a[0], 20.5, 3.5), (a[1], 22.5, 4.5), "gold", 11 + sg))              # brooches at the collar
    P.append(B((-1.5, 20, 3.5), (1.5, 21, 4.5), "gold", 14, d=-1))                       # the chain between them
    group("jarl_shield")                                                                 # a round shield on the back: three crossing boards, bands, a boss
    P.append(B((-4, 12.5, -5), (4, 23.5, -4), "wood", 15))
    P.append(B((-5, 13.5, -5.5), (5, 22.5, -4.5), "wood", 16, d=-1))
    P.append(B((-3, 11.5, -6), (3, 24.5, -5), "wood", 17, d=1))
    P.append(B((-0.5, 12, -7), (0.5, 24, -6), "iron", 18))
    P.append(B((-5, 17.5, -7.5), (5, 18.5, -6.5), "iron", 19))
    P.append(B((-1.5, 16.5, -8.5), (1.5, 19.5, -7.5), "gold", 20))
    group("jarl_horn")                                                                   # the war horn at the belt, curling down to its tip
    P.append(B((-1.5, 10.5, 3.5), (1.5, 11.5, 5.5), "iron", 21))
    P.append(rod((0, 10.5, 4.3), (0.2, 7, 4.6), 3, 3, "bone", 22))
    P.append(rod((0.2, 7, 4.6), (0.6, 4.5, 4.4), 2, 2, "bone", 23))
    P.append(B((0, 3, 4), (1, 5, 5), "iron", 24))
    # ------------------------------------------------------------------ Head
    group("Head")
    P.append(B((-4, 24, -4), (4, 32, 4), "face", 30))
    P.append(B((-4.5, 29, -4.5), (4.5, 30, 4.5), "iron", 31))                            # brow band
    P.append(B((-4.5, 30, -4.5), (4.5, 33, 4.5), "iron", 32, d=1))                       # banded dome
    P.append(B((-0.5, 33, -4.5), (0.5, 35, 4.5), "iron", 33))                             # crest ridge
    P.append(B((-0.5, 25.5, 4), (0.5, 30.5, 5), "iron", 34))                                # the nasal
    for sg in (-1, 1):
        a = X(sg, 4, 5)
        P.append(B((a[0], 25.5, -2), (a[1], 29.5, 3), "iron", 35 + sg))                  # cheek guards
        s = sg
        P.append(rod((s * 4.5, 31, 0), (s * 7, 32.5, 0), 3, 3, "bone", 40 + sg, hint=(0, 0, 1)))        # horns: root, sweep out, up, tip
        P.append(rod((s * 7, 32.5, 0), (s * 8.5, 36, 0), 2, 2, "bone", 42 + sg, hint=(0, 0, 1)))
        P.append(rod((s * 8.5, 36, 0), (s * 8, 39, 0), 2, 1, "bone", 44 + sg, hint=(0, 0, 1)))
    # ------------------------------------------------------------------ Arms
    for name, sg in SIDES:
        group(name + "Arm")
        P.append(box(sg, 4, 13, -2, 7, 24, 2, "skin", 50 + sg))                          # the dry arm
        P.append(box(sg, 3.5, 18, -2.5, 7.5, 21, 2.5, "wrap", 52 + sg))                  # linen on the upper arm
        P.append(box(sg, 3, 14, -3, 8, 17, 3, "iron", 54 + sg))                      # bracer
        P.append(box(sg, 3.5, 11, -3, 7.5, 13, 3, "leather", 56 + sg))            # gauntlet over the fist
        P.append(box(sg, 3.5, 21, -3, 7.5, 24, 3, "iron", 58 + sg, tr=[((5.5 * sg, 22, 0), (0, 0, sg * 10))]))     # pauldron
        P.append(box(sg, 3, 23.5, -4, 8, 25.5, 4, "fur", 62 + sg))                        # fur trim
    # ------------------------------------------------------------------ Legs
    for name, sg in SIDES:
        group(name + "Leg")
        P.append(box(sg, 0.5, 2, -2, 4.5, 12, 2, "skin", 70 + sg))
        P.append(box(sg, 0, 7, -2.5, 5, 12, 2.5, "wrap", 72 + sg))                  # thigh bindings
        P.append(box(sg, 0, 2, -3, 5, 7, 3, "iron", 74 + sg))                       # greave
        P.append(box(sg, 1, 4, 3, 4, 7, 4, "iron", 76 + sg, d=1))               # fur cuff at the knee
        P.append(box(sg, 0, 0, -3, 5, 2, 4, "leather", 78 + sg))                    # boot
    return P


def bones_from(old_geo):
    import json
    g = json.load(open(old_geo))["minecraft:geometry"][0]
    return {b["name"]: (b.get("parent"), (b["pivot"][0], b["pivot"][1], -b["pivot"][2])) for b in g["bones"]}
