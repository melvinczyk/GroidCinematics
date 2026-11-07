#!/usr/bin/env python3
"""Textures of the KOTM attack kit (added/kotm/fx), into assets/groidcinematics/textures/kotm/fx/.

  python3 tools/port_kotm_fx.py <unzipped alexscaves jar> <unzipped benstitans jar>      (from GroidWorld/)

Copied: Alex's Caves' Tremorzilla beams (green, tectonic red, retro violet) and mushroom cloud (LGPL-3.0, AlexModGuy), Ben's Titans' Dagonzilla beams
(blue, evolved pink), pulse blasts and titan portals (GPL-3.0). Made here: a gold and an orange beam (the green one hue-turned), a pulse for every palette,
and the kit's own sprites: the ground telegraph ring and disc, the slash crescent, the orb glow, the shockwave band, the rock spike's crack decal.
Palettes: green red violet blue pink gold orange (FxPalette in Java uses the same names).
"""
import colorsys
import math
import os
import shutil
import sys

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'textures', 'kotm', 'fx')
PALETTES = ['green', 'red', 'violet', 'blue', 'pink', 'gold', 'orange']


def hue_turn(im, to_hue, sat=1.0):
    """Every pixel's hue set to to_hue (0..1), value kept: turns the green beam gold or orange."""
    im = im.convert('RGBA')
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            r2, g2, b2 = colorsys.hsv_to_rgb(to_hue, min(1, s * sat), v)
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    return im


def save(im, name):
    im.save(os.path.join(OUT, name))


def main():
    ac = os.path.join(sys.argv[1], 'assets', 'alexscaves', 'textures')
    bt = os.path.join(sys.argv[2], 'assets', 'benstitans', 'textures')
    os.makedirs(OUT, exist_ok=True)
    tz = os.path.join(ac, 'entity', 'tremorzilla')
    beams = {'green': (tz, 'tremorzilla_beam_'), 'red': (tz, 'tremorzilla_tectonic_beam_'), 'violet': (tz, 'tremorzilla_retro_beam_'),
             'blue': (os.path.join(bt, 'entities'), 'dagonzilla_beam_'), 'pink': (os.path.join(bt, 'entities'), 'dagonzillaevolved_beam_')}
    parts = ['inner', 'outer', 'end_0', 'end_1', 'end_2']
    for pal, (d, pre) in beams.items():
        for p in parts:
            shutil.copy(os.path.join(d, pre + p + '.png'), os.path.join(OUT, f'beam_{pal}_{p}.png'))
    for pal, hue in (('gold', 0.13), ('orange', 0.06)):
        for p in parts:
            save(hue_turn(Image.open(os.path.join(OUT, f'beam_green_{p}.png')), hue, 1.1), f'beam_{pal}_{p}.png')
    # pulses: Ben's three, the others turned from the green one
    fx = os.path.join(bt, 'effect')
    shutil.copy(os.path.join(fx, 'tremorzilla_pulse_blast.png'), os.path.join(OUT, 'pulse_green.png'))
    shutil.copy(os.path.join(fx, 'nuclear_pulse_blast.png'), os.path.join(OUT, 'pulse_pink.png'))
    shutil.copy(os.path.join(fx, 'dagonzilla_pulse_blast.png'), os.path.join(OUT, 'pulse_blue.png'))
    base = Image.open(os.path.join(OUT, 'pulse_green.png'))
    for pal, hue in (('red', 0.0), ('violet', 0.76), ('gold', 0.13), ('orange', 0.06)):
        save(hue_turn(base, hue, 1.05), f'pulse_{pal}.png')
    shutil.copy(os.path.join(fx, 'titan_portal.png'), os.path.join(OUT, 'portal_pink.png'))
    shutil.copy(os.path.join(fx, 'titan_portal_blue.png'), os.path.join(OUT, 'portal_blue.png'))
    for n in ('mushroom_cloud', 'mushroom_cloud_glow', 'mushroom_cloud_pink', 'mushroom_cloud_pink_glow'):
        shutil.copy(os.path.join(ac, 'particle', n + '.png'), os.path.join(OUT, n + '.png'))
    made()


def made():
    """The kit's own sprites: white, so a palette colours them by vertex colour."""
    S = 256
    # telegraph ring: a bright rim with ticks, soft inside
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = S / 2
    for i in range(12):
        r = c - 4 - i
        d.ellipse([c - r, c - r, c + r, c + r], outline=(255, 255, 255, int(255 * (1 - i / 12) ** 1.5)), width=2)
    for k in range(24):
        a = k * math.pi / 12
        d.line([c + math.cos(a) * (c - 30), c + math.sin(a) * (c - 30), c + math.cos(a) * (c - 18), c + math.sin(a) * (c - 18)], fill=(255, 255, 255, 200), width=4)
    save(im, 'telegraph_ring.png')
    # telegraph fill: radial, brighter at the edge
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    px = im.load()
    for y in range(S):
        for x in range(S):
            r = math.hypot(x - c, y - c) / c
            if r <= 1:
                px[x, y] = (255, 255, 255, int(255 * (0.25 + 0.75 * r ** 3)))
    save(im, 'telegraph_fill.png')
    # slash crescent: a thick arc, hot edge, fading tail (u along the arc, v across)
    W, H = 256, 64
    im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    px = im.load()
    for y in range(H):
        for x in range(W):
            v = abs(y - H / 2) / (H / 2)
            u = x / (W - 1)
            edge = max(0, 1 - v) ** 1.6
            along = math.sin(math.pi * u) ** 0.6
            core = 1 if v < 0.18 else 0
            a = edge * along
            px[x, y] = (255, 255, 255, int(255 * min(1, a + core * along * 0.5)))
    save(im.filter(ImageFilter.GaussianBlur(1.2)), 'slash.png')
    # orb glow: soft round sprite with a bright core
    im = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
    px = im.load()
    for y in range(128):
        for x in range(128):
            r = math.hypot(x - 63.5, y - 63.5) / 64
            if r < 1:
                px[x, y] = (255, 255, 255, int(255 * ((1 - r) ** 2.2 + (0.6 if r < 0.25 else 0))) if r < 1 else 0)
    save(im, 'glow.png')
    # shockwave band: bright at the bottom (the ground), streaks fading up
    W, H = 256, 64
    im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    px = im.load()
    import random
    rnd = random.Random(7)
    streak = [rnd.random() for _ in range(W)]
    for y in range(H):
        for x in range(W):
            up = 1 - y / (H - 1)
            a = (1 - up) ** 1.8 * (0.55 + 0.45 * streak[x]) + (0.35 if y > H - 6 else 0)
            px[x, y] = (255, 255, 255, int(255 * min(1, a)))
    save(im, 'wave_band.png')
    # crack decal for the ground under a spike or a slam
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    rnd = random.Random(3)
    for k in range(11):
        a = rnd.random() * math.pi * 2
        x, y = c, c
        for s in range(9):
            a += rnd.uniform(-0.5, 0.5)
            nx, ny = x + math.cos(a) * rnd.uniform(8, 16), y + math.sin(a) * rnd.uniform(8, 16)
            d.line([x, y, nx, ny], fill=(20, 14, 10, 230), width=max(1, 6 - s // 2))
            x, y = nx, ny
    save(im, 'crack.png')


if __name__ == '__main__':
    main()
