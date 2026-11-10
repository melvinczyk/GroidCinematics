#!/usr/bin/env python3
"""The KOTM attack props (docs/KOTM_OVERHAUL.md): the models, textures and animations KotmPropEntity draws, and the parts added to a beast's own model
for a move. Everything is written from here, so a prop is changed by editing its function and running:

    python3 tools/gen_kotm_props.py            # all

Models are Bedrock geometry (16 px to the block), nose toward -z (north), built from box-UV cubes; `Tex` paints each cube's faces where the box UV puts
them. Look at them in Blockbench: python3 tools/bb_kotm.py sheet <out.png> prop/<name> <anim>:<t> ....
"""
import json
import math
import os
import random

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')


class Tex:
    """A texture with box-UV cubes laid out on it. `paint(face, x, y, w, h) -> colour` is asked for every pixel of a cube's face (face in
    'north south east west up down'; x, y within the face; w, h its size)."""

    def __init__(self, w, h):
        self.w, self.h = w, h
        self.img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        self.any_glow = False

    def cube(self, origin, size, uv, paint, inflate=0.0, glow=None):
        w, h, d = size
        u, v = uv
        faces = {'east': (u, v + d, d, h), 'north': (u + d, v + d, w, h), 'west': (u + d + w, v + d, d, h), 'south': (u + d + w + d, v + d, w, h),
                 'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d)}
        for f, (fx, fy, fw, fh) in faces.items():
            for y in range(fh):
                for x in range(fw):
                    self.img.putpixel((fx + x, fy + y), paint(f, x, y, fw, fh))
                    if glow:
                        g = glow(f, x, y, fw, fh)
                        if g:
                            self.glow.putpixel((fx + x, fy + y), g)
                            self.any_glow = True
        c = {'origin': list(origin), 'size': list(size), 'uv': [u, v]}
        if inflate:
            c['inflate'] = inflate
        return c

    def save(self, path):
        self.img.save(path)
        if self.any_glow:
            self.glow.save(path[:-4] + '_glow.png')


def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


FACE_LIGHT = {'up': 1.12, 'north': 1.0, 'south': 0.9, 'east': 0.82, 'west': 0.94, 'down': 0.66}


def metal(base, seed, rivets=True, bands=()):
    """Plated steel in the Grugantuar's own manner: face-lit, a darker rim, a brushed grain, rivets in the corners, coloured bands across the long way."""
    rnd = random.Random(seed)
    grain = [[rnd.uniform(-0.05, 0.05) for _ in range(64)] for _ in range(64)]

    def paint(f, x, y, w, h):
        k = FACE_LIGHT[f] + grain[y % 64][x % 64]
        if x == 0 or y == 0 or x == w - 1 or y == h - 1:
            k *= 0.78
        elif (x == 1 or y == 1) and w > 4 and h > 4:
            k *= 1.08
        if rivets and w >= 6 and h >= 6 and (x in (1, w - 2)) and (y in (1, h - 2)):
            k *= 0.6
        col = base
        long = y if f in ('up', 'down') else (x if f in ('east', 'west') else None)
        if long is not None:
            for lo, hi, c in bands:
                if lo <= long < hi:
                    col = c
        return shade(col, k)
    return paint


def geo(name, tw, th, bones):
    return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.' + name, 'texture_width': tw, 'texture_height': th,
            'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 0, 0]}, 'bones': bones}]}


def write(name, g, tex, anims):
    for sub, ext, data in (('geo', '.geo.json', g), ('animations', '.animation.json', {'format_version': '1.8.0', 'animations': anims})):
        d = os.path.join(RES, sub, 'kotm', 'prop')
        os.makedirs(d, exist_ok=True)
        json.dump(data, open(os.path.join(d, name + ext), 'w'), indent=1)
    d = os.path.join(RES, 'textures', 'kotm', 'prop')
    os.makedirs(d, exist_ok=True)
    tex.save(os.path.join(d, name + '.png'))


STEEL, DARK, GOLD, GREEN, LIME = (118, 126, 134), (58, 62, 70), (232, 184, 32), (40, 150, 48), (120, 255, 110)


def mortar_shell():
    """Grugantuar's mortar shell: a riveted steel casing 12 long with the reactor's green band round it, a gold stepped nose, a dark tail boom with four
    fins. Flying it spins about its length; as a dud it stands nose-down (its origin is 5 px behind the nose tip, so that much is buried), and a
    fuse light in its tail beats faster and faster."""
    t = Tex(64, 64)
    band = lambda f, x, y, w, h: LIME + (255,) if (f in ('up', 'down') and 5 <= y < 7) or (f in ('east', 'west') and 5 <= x < 7) else None
    body = t.cube([-3, -3, -5], [6, 6, 12], [0, 0], metal(STEEL, 1, bands=[(4, 5, DARK), (5, 7, GREEN), (7, 8, DARK)]), glow=band)
    nose1 = t.cube([-2, -2, -8], [4, 4, 3], [0, 18], metal(GOLD, 2, rivets=False, bands=[(0, 1, DARK)]))
    nose2 = t.cube([-1, -1, -10], [2, 2, 2], [14, 18], metal(GOLD, 3, rivets=False))
    boom = t.cube([-1.5, -1.5, 7], [3, 3, 5], [0, 26], metal(DARK, 4, rivets=False))
    finv = t.cube([-0.5, -4.5, 8], [1, 9, 4], [16, 26], metal(STEEL, 5, rivets=False, bands=[(0, 1, GOLD)]))
    finh = t.cube([-4.5, -0.5, 8], [9, 1, 4], [0, 40], metal(STEEL, 6, rivets=False, bands=[(0, 1, GOLD)]))
    lamp = lambda f, x, y, w, h: (255, 70, 40, 255)
    fuse = t.cube([-1, -1, 11.5], [2, 2, 2], [28, 40], lamp, glow=lamp)
    bones = [{'name': 'shell', 'pivot': [0, 0, 0], 'cubes': [body, nose1, nose2, boom, finv, finh]},
             {'name': 'fuse', 'parent': 'shell', 'pivot': [0, 0, 12.5], 'cubes': [fuse]}]
    beat = {}
    tt, gap = 0.0, 0.5
    while tt < 11.9:        # 12 s of fuse: the lamp swells on each beat, the beats closing up
        beat['%.2f' % tt] = [0.2, 0.2, 0.2]
        beat['%.2f' % (tt + min(0.08, gap / 3))] = [2.2, 2.2, 1.6]
        tt += gap
        gap = max(0.12, gap * 0.9)
    beat['12.00'] = [2.6, 2.6, 2.0]
    anims = {'fly': {'loop': True, 'animation_length': 0.5, 'bones': {'shell': {'rotation': {'0.0': [0, 0, 0], '0.5': [0, 0, 360]}}, 'fuse': {'scale': [0.2, 0.2, 0.2]}}},
             'dud': {'loop': 'hold_on_last_frame', 'animation_length': 12.0, 'bones': {'fuse': {'scale': beat},
                     'shell': {'rotation': {'0.0': [0, 0, 0], '0.1': [5, 0, -4], '0.25': [-3, 0, 3], '0.45': [1, 0, -1], '0.7': [0, 0, 0]}}}}}
    write('mortar_shell', geo('mortar_shell', 64, 64, bones), t, anims)


def grugantuar_piston():
    """The rod of the Grugantuar's piston fist: a bone `right_piston` on its right upper arm, a steel rod hidden inside the forearm until k_piston
    stretches it. Painted into free space of its four skins at (320, 400)."""
    path = os.path.join(RES, 'geo', 'kotm', 'grug', 'grugantuar.geo.json')
    g = json.load(open(path))
    bones = g['minecraft:geometry'][0]['bones']
    bones[:] = [b for b in bones if b['name'] != 'right_piston']
    t = Tex(512, 512)
    ring = lambda f, x, y, w, h: shade(DARK if (f not in ('up', 'down') and y % 4 == 3) else (176, 184, 192), FACE_LIGHT[f] * (1.15 if x in (2, 3) else 0.9 if x in (0, w - 1) else 1.0))
    cube = t.cube([-30, 42, 4], [8, 16, 8], [320, 400], ring)
    i = next(k for k, b in enumerate(bones) if b['name'] == 'right_middle_arm')
    bones.insert(i, {'name': 'right_piston', 'parent': 'right_arm', 'pivot': [-26, 58, 8], 'cubes': [cube]})
    json.dump(g, open(path, 'w'), indent='\t')
    d = os.path.join(RES, 'textures', 'kotm', 'grug', 'entities')
    for skin in ('grugantuar', 'grugantuar75', 'grugantuar50', 'grugantuar25'):
        im = Image.open(os.path.join(d, skin + '.png')).convert('RGBA')
        im.paste(t.img.crop((320, 400, 352, 424)), (320, 400))
        im.save(os.path.join(d, skin + '.png'))


def blackstone_pillar():
    """Kinghog's thrown pillar: a jagged column of blackstone 26 long, thick at the root it was torn out by, magma still glowing in its cracks. It flies
    thin end first and stands on that end where it lands (its origin is 6 px behind the tip)."""
    t = Tex(64, 64)
    rnd = random.Random(21)
    veins = {(rnd.randrange(64), rnd.randrange(64)) for _ in range(150)}

    def stone(seed):
        r2 = random.Random(seed)
        n = [[r2.uniform(-0.16, 0.16) for _ in range(64)] for _ in range(64)]

        def paint(f, x, y, w, h):
            k = FACE_LIGHT[f] + n[y % 64][x % 64]
            if (x * 3 + y * 5 + seed) % 11 == 0:
                k *= 0.7
            if ((x + seed * 7) % 64, (y + seed * 3) % 64) in veins:
                return (255, 140, 30, 255)
            return shade((52, 46, 54), k)
        return paint

    def lava(seed):
        return lambda f, x, y, w, h: (255, 150, 40, 255) if ((x + seed * 7) % 64, (y + seed * 3) % 64) in veins else None
    cubes = [t.cube([-2, -2, -6], [4, 4, 5], [0, 0], stone(1), glow=lava(1)),
             t.cube([-3, -3, -1], [6, 6, 8], [0, 10], stone(2), glow=lava(2)),
             t.cube([-4, -4, 7], [8, 8, 8], [0, 26], stone(3), glow=lava(3)),
             t.cube([-5, -3, 15], [9, 7, 5], [0, 44], stone(4), glow=lava(4)),
             t.cube([1, 2, 3], [4, 4, 5], [30, 0], stone(5), glow=lava(5)),
             t.cube([-6, -1, 10], [3, 4, 4], [30, 10], stone(6), glow=lava(6))]
    write('blackstone_pillar', geo('blackstone_pillar', 64, 64, [{'name': 'pillar', 'pivot': [0, 0, 0], 'cubes': cubes}]), t, {})


if __name__ == '__main__':
    blackstone_pillar()
    mortar_shell()
    grugantuar_piston()
