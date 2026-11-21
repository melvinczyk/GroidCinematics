"""Quillback: mutated cave porcupine. Long low body, high haunch, fan of crystallised-waste quills, one drill spine over the shoulder. Faces +z."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
from toxkit import *
import numpy as np

HIDE = [hexc(c) for c in ("#0b0f10", "#121a1b", "#1b2827", "#263635", "#344846", "#455d55", "#587467", "#6f8a78")]
QUILL = [hexc(c) for c in ("#10231a", "#17382a", "#1f5238", "#2b7448", "#3b9a58", "#62c876", "#a2ec9e", "#e2ffd8")]


def blk(P, f, t, seed, tr=(), pal=HIDE, veins=0.0):
    tex = scale_tex(f, t, seed, pal=pal, direction="down")
    if veins:
        tex = veined(tex, f, t, seed + 1, veins)
    P.append(part(f, t, tex, tr))


def build_parts():
    P = []
    PIV = (0, 26, 0)
    # body: high rump, chest lower and forward, humped at the shoulder join
    blk(P, (-12, 16, -30), (12, 40, 0), 10, [((0, 30, -2), (-8, 0, 0))])
    blk(P, (-10, 14, -2), (10, 32, 22), 20, [((0, 30, -2), (12, 0, 0))])
    # head hangs low: skull, long tapering snout (two rods), jaw
    blk(P, (-6, 12, 22), (6, 24, 34), 30, [((0, 18, 24), (14, 0, 0))])
    P += chain_rods([(0, 18, 33), (0, 14, 44), (0, 11, 52)], [8, 5], lambda f, t, s: scale_tex(f, t, s, pal=HIDE), 40)
    blk(P, (-4, 10, 28), (4, 13, 46), 50, [((0, 18, 24), (14, 0, 0))])
    # nose glow and eyes
    P.append(glowbox((-2, 10, 52), (2, 14, 54), base=4))
    for s in (-1, 1):
        P.append(glowbox((s * 5 - 1, 19, 30), (s * 5 + 1, 22, 33), [((0, 18, 24), (14, 0, 0))], base=4))
    # teeth: two long incisors
    for s in (-1, 1):
        P.append(card((s * 2, 5, 53), 2, 7, BONE, 60, [((0, 10, 52), (8, 0, 0))]))
    # quills: rows of cards fanned over the back (xy cards at fixed z), tips glow
    rng = np.random.default_rng(3)
    for r, z in enumerate((-26, -20, -14, -8, -2, 4, 10)):
        top = 40 - r * 0.6 if z < 0 else 32 - (z - 0) * 0.15 + 2
        for k, x in enumerate((-8, -4, 0, 4, 8)):
            if z > 4 and abs(x) > 6:
                continue
            ang = x * 3.5
            L = 12 + 3 * ((r + k) % 3)
            P.append(card((x, top - 1, z + (k % 2)), 4, L, QUILL, 80 + r * 7 + k, [((x, top - 1, z), (-18 + r * 0.5, 0, -ang))], tip=(QUILL[7], QUILL[7])))
    # the drill spine: a thick barbed lance over the left shoulder, tip glowing
    pts = [(9, 34, 4), (14, 44, 8), (20, 56, 14), (26, 66, 24)]
    P += chain_rods(pts, [5, 4, 3], lambda f, t, s: scale_tex(f, t, s, pal=QUILL), 100)
    P.append(card((26, 66, 24), 5, 12, QUILL, 120, [((26, 66, 24), (-60, 0, -20))], tip=(QUILL[7], QUILL[7])))
    for i in range(3):
        P.append(card((14 + i * 5, 44 + i * 6, 8 + i * 5), 3, 5, QUILL, 130 + i, [((14 + i * 5, 44 + i * 6, 8 + i * 5), (0, 0, -70))]))
    # legs: thick front forelegs with claws, crouched hind legs
    for s in (1, -1):
        P += chain_rods([(s * 11, 22, 12), (s * 14, 12, 16), (s * 13, 2, 22)], [8, 6], lambda f, t, sd: scale_tex(f, t, sd, pal=HIDE), 140)
        P.append(part((s * 13 - 4, 0, 18), (s * 13 + 4, 3, 28), scale_tex((0, 0, 0), (8, 3, 10), 150, pal=HIDE)))
        for k, dx in enumerate((-3, 0, 3)):
            P.append(card((s * 13 + dx, 0, 28.5), 2, 4, BONE, 160 + k, [((s * 13 + dx, 0, 28), (-80, 0, 0))]))
        P += chain_rods([(s * 12, 28, -22), (s * 18, 20, -14), (s * 15, 12, -22), (s * 14, 2, -18)], [12, 9, 6], lambda f, t, sd: scale_tex(f, t, sd, pal=HIDE), 170)
        P.append(part((s * 14 - 4, 0, -18), (s * 14 + 4, 3, -6), scale_tex((0, 0, 0), (8, 3, 12), 180, pal=HIDE)))
    # club tail: tapering rods ending in a spiked mace
    P += chain_rods([(0, 34, -30), (0, 28, -42), (0, 22, -54)], [10, 7], lambda f, t, s: scale_tex(f, t, s, pal=HIDE), 190)
    blk(P, (-7, 17, -64), (7, 31, -52), 200, veins=0.5)
    for i, (x, y) in enumerate([(0, 31), (-7, 24), (7, 24), (0, 17)]):
        P.append(card((x, y, -58), 4, 7, QUILL, 210 + i, [((x, y, -58), (0, 0, {0: 0, 1: 90, 2: -90, 3: 180}[i]))], tip=(QUILL[7], QUILL[7])))
    return P
