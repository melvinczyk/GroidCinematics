"""Tempest, Awakened: the pack's chakram pulled into a deep violet cosmos.

The Reforged Tempest is loaded as-is (base.py recolours its gold and blued steel into deep violet and indigo, keeping the pack's own
modelling and shading), and then given the awakened detail, in the same voxel grid:

 - a slowly turning vortex of violet light inside the ring, three arms spiralling into the pale core at the hub
 - stars: one-voxel specks, some of them crossed, strewn through the vortex and along the rim
 - the seam where the two halves meet, glowing magenta and open at the top and the bottom

Run from the 3dixel core:  python render.py src --out . --name v1
"""
import math
import os
import sys

import numpy as np

CORE = "/Users/nicholasburczyk/Developer/tools/3dixel/core"
sys.path.insert(0, CORE)
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import FACES, face_size, hexc, part  # noqa: E402

import base  # noqa: E402

# ---------------------------------------------------------------- palette

VIOLET = [hexc(c) for c in ("#0a0612", "#150a24", "#221038", "#301a4e", "#432568", "#5a3288",
                            "#7648a8", "#9464c4", "#b48ade", "#cea8ef", "#e4ccfa", "#f4ecff")]
INDIGO = [hexc(c) for c in ("#080a16", "#0e1226", "#151b36", "#1e2748", "#2a3560", "#3a477c",
                            "#5262a0", "#7284c0", "#9aabdc", "#c4d0f0", "#e2e9ff")]
MAGENTA = [hexc(c) for c in ("#1c0614", "#2e0a24", "#4a1038", "#6c1650", "#94206c", "#c02a88",
                             "#e04aa4", "#f47ac0", "#ffb0e0", "#ffdcf4")]
STAR = [hexc(c) for c in ("#2a1440", "#5a3a80", "#8f70bc", "#c0a8dc", "#e8dcf6", "#fbeaff", "#ffffff")]

FACE_LIGHT = {"top": 1, "front": 1, "left": 0, "right": -1, "back": -2, "bottom": -2}

HUB = (-4.5, 2.4)      # the ring's centre, fitted to the pack model's rim
RING = 16.0            # the rim's inner radius


# ---------------------------------------------------------------- helpers


def metal(f, t, pal, tone, tr=()):
    """A flat-shaded voxel box, the way the pack's own model is built."""
    tex = {}
    for face in FACES:
        fh, fw = face_size(f, t, face)
        fh, fw = max(1, int(round(fh))), max(1, int(round(fw)))
        idx = np.clip(tone + FACE_LIGHT[face], 0, len(pal) - 1)
        tex[face] = np.concatenate([np.full((fh, fw, 3), pal[idx]),
                                    np.full((fh, fw, 1), 2.0 if tone >= 6 else 1.0)], -1)
    return part(f, t, tex, list(tr))


def card(img, f, t, tr=()):
    p = part(f, t, {"front": img, "back": img[:, ::-1], "right": None, "left": None, "top": None, "bottom": None}, list(tr))
    p["double"] = True
    return p


def polar(angle, r, z=0.0):
    a = math.radians(angle)
    return (HUB[0] + r * math.cos(a), HUB[1] + r * math.sin(a), z)


def pixel(tone, pal, glow=None):
    col = pal[int(np.clip(tone, 0, len(pal) - 1))]
    return [col[0], col[1], col[2], 2.0 if tone >= (glow if glow is not None else 6) else 1.0]


# ---------------------------------------------------------------- the cosmos


def vortex(parts):
    """Three arms of violet light spiralling into the hub: a galaxy caught in the ring."""
    arms, wind = 3, 58.0
    for y in range(int(HUB[1] - RING - 2), int(HUB[1] + RING + 3)):
        for x in range(int(HUB[0] - RING - 2), int(HUB[0] + RING + 3)):
            dx, dy = x - HUB[0], y - HUB[1]
            r = math.hypot(dx, dy)
            if r < 3.0 or r > RING - 2.0:
                continue
            a = math.degrees(math.atan2(dy, dx))
            best = 999.0
            for i in range(arms):
                t = math.log(max(1.0, r / 3.0)) * wind
                off = abs(((a - (i * 360.0 / arms + t) + 180) % 360) - 180)
                best = min(best, math.radians(off) * r)      # the arm's distance from this voxel, in voxels
            if best > 1.5:
                continue
            k = 1.0 - best / 1.5
            tone = int(np.clip(3 + 6 * k * (1.0 - (r / RING) ** 1.5) + 2 * k, 0, len(VIOLET) - 1))
            parts.append(metal((x, y, -1.9), (x + 1, y + 1, -1.2), VIOLET, tone))


def core(parts):
    """The pale heart the arms wind into, with a flat cross-flare that reads from the side as well."""
    img = np.zeros((11, 11, 4))
    c = 5
    for y in range(11):
        for x in range(11):
            d = math.hypot(y - c, x - c)
            if d > 4.6:
                continue
            tone = int(np.clip(10 - 1.5 * d, 0, len(STAR) - 1))
            img[y, x] = pixel(tone, STAR, glow=3)
    for i in range(1, 6):
        for s in (-1, 1):
            if c + s * i < 11:
                img[c, c + s * i] = pixel(9 - i, STAR, glow=3)
                img[c + s * i, c] = pixel(9 - i, STAR, glow=3)
    parts.append(card(img, (HUB[0] - 5.5, HUB[1] - 5.5, -2.2), (HUB[0] + 5.5, HUB[1] + 5.5, -1.5)))


def stars(parts, n=14, seed=7):
    """A few single specks of starlight out in the arms."""
    rng = np.random.default_rng(seed)
    placed = []
    for _ in range(n * 10):
        if len(placed) >= n:
            break
        r = float(rng.uniform(7.0, RING - 3.0))
        a = float(rng.uniform(0, 360))
        if any(abs(((a - b + 180) % 360) - 180) < 12 and abs(r - rr) < 5 for b, rr in placed):
            continue
        placed.append((a, r))
        p = polar(a, r, -0.9)
        tone = int(rng.integers(4, 7))
        parts.append(metal((p[0] - 0.5, p[1] - 0.5, -1.05), (p[0] + 0.5, p[1] + 0.5, -0.45), STAR, tone))


def nebula(parts):
    """The galaxy the ring frames: one flat disc of violet light behind the chakram, mottled with dust and stars."""
    n = 33
    img = np.zeros((n, n, 4))
    c = (n - 1) / 2
    rng = np.random.default_rng(21)
    for y in range(n):
        for x in range(n):
            dx, dy = (x - c) / c, (y - c) / c
            d = math.hypot(dx, dy)
            if d > 0.98:
                continue
            swirl = 0.5 + 0.5 * math.sin(3.0 * math.atan2(dy, dx) + 9.5 * d)
            arms = swirl ** 1.7
            glow = max(0.0, 1.0 - d ** 1.1)
            k = max(0.0, glow * (0.14 + 0.9 * arms))
            k = max(k, 1.05 * math.exp(-((d / 0.26) ** 2)))            # the bright heart of the galaxy
            k *= 1.0 - 0.5 * math.exp(-((d - 0.62) / 0.12) ** 2) * (1 - math.exp(-((d / 0.3) ** 2)))   # a dark dust lane
            if k < 0.05:
                continue
            tone = int(np.clip(1 + 10 * k ** 1.25, 0, len(VIOLET) - 1))
            col = VIOLET[tone]
            img[y, x] = [col[0], col[1], col[2], 1.0]
    for _ in range(26):                                  # stars in the disc
        a = float(rng.uniform(0, 2 * math.pi))
        r = float(rng.uniform(0.1, 0.92)) ** 0.8
        x, y = int(round(c + math.cos(a) * r * c)), int(round(c + math.sin(a) * r * c))
        tone = int(rng.integers(3, len(STAR)))
        col = STAR[tone]
        img[y, x] = [col[0], col[1], col[2], 2.0]
    h = c
    parts.append(card(img, (HUB[0] - 11.6, HUB[1] - 11.6, -2.9), (HUB[0] + 11.6, HUB[1] + 11.6, -2.7)))


def build_parts():
    parts = list(base.load())
    nebula(parts)
    return parts
