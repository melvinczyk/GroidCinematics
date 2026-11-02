#!/usr/bin/env python3
"""The Mech Monstrosity's own effect textures and its gatling guns, drawn here (no art is taken from any other mod).

    python3 tools/gen_mech_fx.py

Writes textures/mechmonstrosity/fx/*.png (the laser beam, bolts, glow, shockwave band and tracer; all are drawn additively and full-bright by the renderers in
added/mechmonstrosity/client/fx) and adds two gatling guns (bones gun1, gun2: housing, six spinning barrels, two rings, and a muzzle marker) to the boss's geo,
painting their pixels into spare rows added under mechbehemoth.png and its glow layer mechbehemoth02.png (their height grows from 176 to 240; every existing
UV is in pixels, so nothing moves). Safe to run again: the gun bones are replaced, the rows are redrawn.
"""
import json
import math
import os
import random
import zlib

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
FX = os.path.join(RES, 'textures', 'mechmonstrosity', 'fx')
ENT = os.path.join(RES, 'textures', 'mechmonstrosity', 'entities')
GEO = os.path.join(RES, 'geo', 'mechmonstrosity', 'mechbehemoth.geo.json')

CY = (70, 200, 255)       # the mech's blue
WH = (235, 250, 255)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def save(im, name):
    px = im.load()                                  # premultiplied: the layers add light, so anything clear must add nothing whatever the blend does with alpha
    for x in range(im.size[0]):
        for y in range(im.size[1]):
            r, g, b, a = px[x, y]
            px[x, y] = (r * a // 255, g * a // 255, b * a // 255, a)
    os.makedirs(FX, exist_ok=True)
    im.save(os.path.join(FX, name))


def beam():
    """256 x 64: across the beam (V) bright white core -> cyan -> clear; along it (U) streaks that scroll."""
    w, h = 256, 64
    rnd = random.Random(7)
    im = Image.new('RGBA', (w, h))
    px = im.load()
    streaks = [(rnd.random() * h, rnd.random() * 0.6 + 0.4, rnd.random() * 20 + 8) for _ in range(14)]
    for x in range(w):
        wob = 0.5 + 0.5 * math.sin(x / w * math.tau * 4)
        for y in range(h):
            d = abs(y - (h - 1) / 2) / ((h - 1) / 2)            # 0 centre .. 1 edge
            core = max(0.0, 1.0 - d / 0.30) ** 1.4
            halo = max(0.0, 1.0 - d) ** 1.8
            s = 0.0
            for cy, amp, wid in streaks:
                s += amp * max(0.0, 1 - abs(y - cy) / 2.2) * (0.5 + 0.5 * math.sin(x / wid * math.tau + cy)) * 0.35
            a = min(1.0, halo * (0.55 + 0.25 * wob) + core + s * halo)
            col = mix(CY, WH, min(1.0, core * 1.2 + s * 0.3))
            px[x, y] = (*col, int(255 * a))
    save(im, 'beam.png')


def glow():
    """64 x 64 round glow: white hot centre, blue falloff."""
    n = 64
    im = Image.new('RGBA', (n, n))
    px = im.load()
    for x in range(n):
        for y in range(n):
            d = math.hypot(x - (n - 1) / 2, y - (n - 1) / 2) / (n / 2)
            a = max(0.0, 1 - d) ** 2.2
            core = max(0.0, 1 - d / 0.35) ** 1.5
            px[x, y] = (*mix(CY, WH, core), int(255 * min(1.0, a + core)))
    save(im, 'glow.png')


def flare():
    """64 x 64: a glow with a ring and four long spikes, for the muzzle flash and the beam's start."""
    n = 64
    im = Image.new('RGBA', (n, n))
    px = im.load()
    for x in range(n):
        for y in range(n):
            dx, dy = (x - (n - 1) / 2) / (n / 2), (y - (n - 1) / 2) / (n / 2)
            d = math.hypot(dx, dy)
            base = max(0.0, 1 - d) ** 2.5
            spike = max(0.0, 1 - abs(dx) * 14) * max(0.0, 1 - abs(dy)) ** 1.5 + max(0.0, 1 - abs(dy) * 14) * max(0.0, 1 - abs(dx)) ** 1.5
            ring = max(0.0, 1 - abs(d - 0.62) * 12) * 0.6
            a = min(1.0, base + spike * 0.9 + ring)
            px[x, y] = (*mix(CY, WH, min(1.0, base * 1.6 + spike * 0.5)), int(255 * a))
    save(im, 'flare.png')


def bolt():
    """16 x 64: a lightning bolt's cross-section (V across): white core, blue halo."""
    w, h = 16, 64
    im = Image.new('RGBA', (w, h))
    px = im.load()
    for x in range(w):
        for y in range(h):
            d = abs(y - (h - 1) / 2) / ((h - 1) / 2)
            core = max(0.0, 1 - d / 0.22) ** 1.2
            halo = max(0.0, 1 - d) ** 2.4
            px[x, y] = (*mix(CY, WH, core), int(255 * min(1.0, halo * 0.9 + core)))
    save(im, 'bolt.png')


def wave():
    """64 x 64: the EMP band: U round the ring (tiles), V up it: bright at the foot, fading to the top, with a hot lower edge."""
    n = 64
    im = Image.new('RGBA', (n, n))
    px = im.load()
    rnd = random.Random(11)
    cols = [rnd.random() for _ in range(n)]
    for x in range(n):
        for y in range(n):
            v = y / (n - 1)                                        # 0 bottom .. 1 top
            fade = max(0.0, 1 - v) ** 1.6
            edge = max(0.0, 1 - v / 0.07) * 1.0
            streak = 0.65 + 0.35 * math.sin(x / n * math.tau * 8 + cols[x] * 3)
            a = min(1.0, fade * streak + edge)
            px[x, y] = (*mix(CY, WH, min(1.0, edge + fade * 0.25)), int(255 * a))
    save(im, 'wave.png')


def streak():
    """64 x 16: a bullet's tracer: U along it (head at U=1 bright white, tail fading blue), V across."""
    w, h = 64, 16
    im = Image.new('RGBA', (w, h))
    px = im.load()
    for x in range(w):
        for y in range(h):
            along = x / (w - 1)
            d = abs(y - (h - 1) / 2) / ((h - 1) / 2)
            body = (along ** 1.8) * max(0.0, 1 - d) ** 1.4
            head = max(0.0, (along - 0.86) / 0.14) * max(0.0, 1 - d / 0.7)
            a = min(1.0, body + head)
            px[x, y] = (*mix(CY, WH, min(1.0, head + body * 0.4)), int(255 * a))
    save(im, 'streak.png')


# --- the gatling guns -----------------------------------------------------------------------------------
# (name, u, v, w, h, d, base colour): box-UV regions below the old texture, in the order cubes are declared
REGIONS = {
    'housing': (0, 180, 7, 7, 7),
    'barrel': (32, 180, 2, 16, 2),
    'ring_front': (44, 180, 8, 2, 8),
    'ring_mid': (80, 180, 7, 1, 7),
}
NEW_H = 240


def region_size(w, h, d):
    return 2 * (d + w), d + h


def paint_region(im, name, glow=False):
    u, v, w, h, d = REGIONS[name]
    rw, rh = region_size(w, h, d)
    px = im.load()
    rnd = random.Random(zlib.crc32(name.encode()))
    for x in range(rw):
        for y in range(rh):
            if glow:
                col = None
                if name in ('ring_front', 'ring_mid'):
                    col = (*CY, 255) if (x + y) % 5 else (*WH, 255)
                if name == 'barrel' and y > rh - 5:
                    col = (*CY, 255)
                px[u + x, v + y] = col or (0, 0, 0, 0)
                continue
            n = rnd.random()
            if name == 'housing':
                base = (62, 66, 80) if (x // 7 + y // 7) % 2 == 0 else (74, 79, 96)
                if x % 14 == 0 or y % 7 == 0:
                    base = (38, 40, 50)
            elif name == 'barrel':
                base = (44, 47, 58) if x % 2 == 0 else (92, 98, 116)
                if y < 3:
                    base = (150, 158, 176)
            else:
                base = (96, 104, 124) if (x + y) % 6 else (50, 54, 66)
            k = int((n - 0.5) * 12)
            px[u + x, v + y] = (max(0, min(255, base[0] + k)), max(0, min(255, base[1] + k)), max(0, min(255, base[2] + k)), 255)


def extend(path, glow):
    im = Image.open(path).convert('RGBA')
    if im.size[1] < NEW_H:
        big = Image.new('RGBA', (im.size[0], NEW_H), (0, 0, 0, 0))
        big.paste(im, (0, 0))
        im = big
    # clear the gun rows first so a re-run redraws them
    d = ImageDraw.Draw(im)
    d.rectangle([0, 176, im.size[0] - 1, NEW_H - 1], fill=(0, 0, 0, 0))
    for name in REGIONS:
        paint_region(im, name, glow)
    im.save(path)


def guns():
    extend(os.path.join(ENT, 'mechbehemoth.png'), False)
    extend(os.path.join(ENT, 'mechbehemoth02.png'), True)
    doc = json.load(open(GEO))
    g = doc['minecraft:geometry'][0]
    g['description']['texture_height'] = NEW_H
    g['bones'] = [b for b in g['bones'] if not b['name'].startswith('gun')]
    # each gun hangs from the forearm's centre, its barrels pointing down the hand's -y (forward when the arm is raised)
    for n, parent, cx, cz in ((1, 'arml03', -24.04, -0.13), (2, 'arml4', 24.2, -1.1)):
        py = 4.0
        mirror = n == 2
        g['bones'].append({'name': 'gun%d' % n, 'parent': parent, 'pivot': [cx, py, cz],
                           'cubes': [{'origin': [cx - 3.5, py - 0.5, cz - 3.5], 'size': [7, 7, 7], 'uv': [0, 180]}]})
        barrels = []
        for k in range(6):
            a = k * math.tau / 6
            barrels.append({'origin': [round(cx + 2.7 * math.cos(a) - 1, 3), py - 16.5, round(cz + 2.7 * math.sin(a) - 1, 3)], 'size': [2, 16, 2], 'uv': [32, 180]})
        barrels.append({'origin': [cx - 4, py - 16.5, cz - 4], 'size': [8, 2, 8], 'uv': [44, 180]})
        barrels.append({'origin': [cx - 3.5, py - 8.5, cz - 3.5], 'size': [7, 1, 7], 'uv': [80, 180]})
        g['bones'].append({'name': 'gun%d_rot' % n, 'parent': 'gun%d' % n, 'pivot': [cx, py, cz], 'cubes': barrels})
        g['bones'].append({'name': 'gun%d_tip' % n, 'parent': 'gun%d' % n, 'pivot': [cx, py - 17, cz]})
    with open(GEO, 'w') as f:
        json.dump(doc, f, separators=(',', ':'))
    print('guns added; geo texture_height', NEW_H)


if __name__ == '__main__':
    for fn in (beam, glow, flare, bolt, wave, streak):
        fn()
    guns()
    print('fx textures in', os.path.abspath(FX))
