"""Blistered Brute (second revamp): a devolved beast in dark sludge-brown hide, hunched: a tall chest tilted forward, a lower rear tilted down
behind, a heavy head hanging below the shoulder line and reaching forward (slanted brow block, acid-lit pupils, an open jaw with bone teeth),
splayed forelegs with clawed paws, crouched hind legs, a few bone spines on its back. Three waste boils: swollen domes with an acid-lit crown
and crystal shards growing out of them (the boils hide as they pop). Rig kept: body1, head1, legs, arms, boil_back, boil_l, boil_r."""
from tox2 import *
import numpy as np
BONES = {"body1": (None, (0, 9, -1)), "head1": ("body1", (0, 12, 5)), "legleft1": ("body1", (7, 9, -5)), "legright1": ("body1", (-7, 9, -5)),
         "armleft1": ("body1", (4, 9, 3)), "armright1": ("body1", (-4, 9, 3)), "boil_back": ("body1", (0, 16, -2)), "boil_l": ("body1", (5, 10.5, -0.5)),
         "boil_r": ("body1", (-5, 10.5, -0.5))}
CHEST = [((0, 15, -1), (8, 0, 0))]
REAR = [((0, 13, -1), (-12, 0, 0))]
HEAD = [((0, 12, 5), (14, 0, 0))]
JAW = [((0, 8, 7), (20, 0, 0))] + HEAD
SPINE = ["..2", ".23", "234", "234"]
CLAW = ["4.4.4", "3.3.3", "2.2.2"]


def teeth(w, down):
    rows = ["".join("4" if i % 2 == 0 else "." for i in range(w)), "".join("3" if i % 4 == 0 else "." for i in range(w))]
    img = sprite(rows, BONE)
    return img if down else img[::-1]


def skull_front():
    img = tone("front", 6, 7, 11, SLUDGE, fold="h", pebble=0.2)
    img[0, :, :3] = SLUDGE[1]
    eye_glow(img, ((1, 1), (1, 5)))
    img[1, 2, :3] = SLUDGE[2]; img[1, 4, :3] = SLUDGE[2]
    return img


def boil(f, t, seed, crown):
    tx_ = make(f, t, "sludge", seed, d=1)
    h, w = tx_[crown].shape[:2]; g = glow(h, w, ACID)
    yy, xx = np.mgrid[0:h, 0:w]; r = np.hypot(yy - (h - 1) / 2, xx - (w - 1) / 2) / max(1, min(h, w) / 2)
    tx_[crown] = np.where((r < 1.0)[..., None], g, tx_[crown])
    return dw._tag(part(f, t, tx_))


def shards(x, y, z, tilt, n=3, h=6):
    out = []
    for k, (lean, yaw, hh) in enumerate(((0, 0, h), (24, 60, h - 2), (-22, 130, h - 1))[:n]):
        img = crystal(hh)
        for a in (0, 90):
            out.append(C((x - img.shape[1] / 2, y, z), img.shape[1], hh, img, tr=[((x, y, z), (lean, yaw + a, 0)), ((x, y, z), tilt)]))
    return out


def build_parts():
    P = []
    group("body1")
    P.append(B((-5, 7, -2), (5, 16, 6), "sludge", 1, tr=CHEST))
    P.append(B((-4, 6, -10), (4, 13, -1), "sludge", 2, d=-1, tr=REAR))
    sp = sprite(SPINE, BONE)
    for z in (3, -2, -7):
        y = 16 if z > -1 else 13
        P.append(C((0, y - 0.5, z - 1), 3, 4, sp, axis="x", tr=CHEST if z > -1 else REAR))
    group("head1")
    t = make((-3.5, 8, 6), (3.5, 14, 12), "sludge", 10, d=1); t["front"] = skull_front(); P.append(dw._tag(part((-3.5, 8, 6), (3.5, 14, 12), t, HEAD)))
    P.append(B((-4, 13, 11), (4, 14, 13), "sludge", 11, d=2, tr=[((0, 13.5, 12), (12, 0, 0))] + HEAD))      # the brow
    P.append(B((-2.5, 8, 12), (2.5, 11, 16), "sludge", 12, tr=HEAD))                                            # muzzle
    P.append(C((-2.5, 6.6, 16.2), 5, 2, teeth(5, True), tr=HEAD))
    P.append(B((-2.5, 6, 8), (2.5, 8, 15), "sludge", 13, d=-1, tr=JAW))
    P.append(C((-2.5, 8, 15.2), 5, 2, teeth(5, False), tr=JAW))
    for x in (2.8, -2.8): P.append(C((x, 8, 9), 6, 2, teeth(6, False), axis="x", tr=JAW))
    for g, s in (("armleft1", 1), ("armright1", -1)):
        group(g)
        x0 = 3 if s > 0 else -7
        sp_ = [((4 * s, 9, 3), (0, 0, -10 * s))]
        P.append(B((x0, 4, 0), (x0 + 4, 11, 6), "sludgev", 20 + s, tr=sp_))
        P.append(B((x0 + 0.5 + 0.8 * s, 1, 1), (x0 + 3.5 + 0.8 * s, 5, 5), "sludgev", 22 + s, d=-1))
        P.append(B((x0 + 0.8 * s, 0, 1), (x0 + 4 + 0.8 * s, 1, 7), "sludge", 24 + s, d=-2))
        P.append(C((x0 + 0.8 * s - 0.5, 0, 7.25), 5, 3, sprite(CLAW, BONE)))
    for g, s in (("legleft1", 1), ("legright1", -1)):
        group(g)
        x0 = 4 if s > 0 else -8
        P.append(B((x0, 5, -9), (x0 + 4, 12, -3), "sludgev", 30 + s))
        P.append(B((x0 + 0.5, 1, -9.5), (x0 + 3.5, 6, -6.5), "sludgev", 32 + s, d=-1))
        P.append(B((x0, 0, -10), (x0 + 4, 1, -5), "sludge", 34 + s, d=-2))
    group("boil_back"); P.append(boil((-2, 15.5, -4), (2, 18.5, 0), 40, "top")); P += shards(0, 18.5, -2, (0, 0, 0))
    group("boil_l"); P.append(boil((5, 9, -2.5), (7, 12, 1.5), 41, "right")); P += shards(7, 10.5, -0.5, (0, 0, -70), n=2, h=5)
    group("boil_r"); P.append(boil((-7, 9, -2.5), (-5, 12, 1.5), 42, "left")); P += shards(-7, 10.5, -0.5, (0, 0, 70), n=2, h=5)
    return P
