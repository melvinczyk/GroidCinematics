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


def flat(col, seed, pattern=None):
    """A plain material: face-lit, grained, a darker rim. pattern 'ring': only a rune ring and a six-pointed star drawn on the up/down faces, the rest clear."""
    rnd = random.Random(seed)
    n = [[rnd.uniform(-0.08, 0.08) for _ in range(64)] for _ in range(64)]

    def paint(f, x, y, w, h):
        if pattern == 'ring':
            if f not in ('up', 'down'):
                return (0, 0, 0, 0)
            cx, cy = x - (w - 1) / 2, y - (h - 1) / 2
            r = math.hypot(cx, cy) / (w / 2)
            ang = math.atan2(cy, cx)
            star = abs(math.cos(ang * 3)) > 0.93 and r < 0.8
            ring = 0.82 < r < 0.97 or 0.5 < r < 0.56
            rune = 0.62 < r < 0.76 and int((ang + math.pi) * 6) % 2 == 0
            return shade(col, 1.0 + n[y % 64][x % 64]) if (star or ring or rune) else (0, 0, 0, 0)
        k = FACE_LIGHT[f] + n[y % 64][x % 64]
        if x == 0 or y == 0 or x == w - 1 or y == h - 1:
            k *= 0.8
        return shade(col, k)
    return paint


def simple(name, parts, anims=None, bones=None, size=128):
    """A prop from plain parts: (origin, size, colour, glows[, pattern]); UVs are packed in rows. bones: {bone: [part indices]} (default one bone "main")."""
    t = Tex(size, size)
    u = v = rowh = 0
    cubes = []
    for i, part in enumerate(parts):
        o, sz, col, glows = part[:4]
        pat = part[4] if len(part) > 4 else None
        w, h, d = [max(1, int(math.ceil(x))) for x in sz]
        fw, fh = 2 * d + 2 * w, d + h
        if u + fw > size:
            u, v, rowh = 0, v + rowh, 0
        paint = flat(col, i + 1, pat)
        c = t.cube(o, [w, h, d], [u, v], paint, glow=(paint if glows else None))
        c['size'] = list(sz)
        cubes.append(c)
        u += fw
        rowh = max(rowh, fh)
    assert v + rowh <= size, name
    bl = [{'name': b, 'pivot': [0, 0, 0], 'cubes': [cubes[i] for i in idx]} for b, idx in (bones or {'main': list(range(len(cubes)))}).items()]
    write(name, geo(name, size, size, bl), t, anims or {})


def spin(bone='main', secs=0.4, axis=1):
    r = [0, 0, 0]
    r[axis] = 360
    return {'spin': {'loop': True, 'animation_length': secs, 'bones': {bone: {'rotation': {'0.0': [0, 0, 0], str(secs): r}}}}}


PINK, COPPER, BONE, BLOOD, TAN, VIOLET, BARK, BLOSSOM, AMBER, MANA, STARG = ((255, 90, 200), (196, 112, 70), (226, 214, 190), (120, 22, 26), (200, 170, 110),
                                                                           (170, 96, 240), (92, 58, 40), (250, 170, 205), (232, 160, 30), (70, 150, 255), (255, 226, 120))


def overhaul_props():
    """The rest of docs/KOTM_OVERHAUL.md's props, one per attack that throws, plants or leaves something."""
    # Dragan: the tail saw thrown flat along the ground; a saber thrown to come back
    simple('saw_disc', [([-6, -0.5, -6], [12, 1, 12], STEEL, False), ([-8, -0.5, -3], [16, 1, 6], STEEL, False), ([-3, -0.5, -8], [6, 1, 16], STEEL, False),
                        ([-6.5, -0.5, -1], [13, 1, 2], DARK, False), ([-2, -1, -2], [4, 2, 4], PINK, True)], spin(secs=0.25))
    simple('saber', [([-0.5, -1.5, -14], [1, 3, 22], PINK, True), ([-2, -2.5, 8], [4, 5, 1], DARK, False), ([-0.5, -1, 9], [1, 2, 5], GOLD, False)], spin(secs=0.35))
    # Jet Oxuwar: the fist that leaves the wrist on its rocket; a gun's bolt
    simple('oxuwar_fist', [([-4, -4, -10], [8, 8, 8], COPPER, False), ([-4.5, -1, -10.5], [9, 2, 2], DARK, False), ([-3, -3, -2], [6, 6, 6], DARK, False),
                           ([-2, -2, 4], [4, 4, 6], (255, 150, 40), True), ([-1, -1, 10], [2, 2, 4], (255, 230, 120), True)])
    simple('copper_bolt', [([-1, -1, -6], [2, 2, 9], (255, 170, 60), True), ([-0.5, -0.5, 3], [1, 1, 5], (255, 240, 180), True)], size=64)
    # Vissiyah: a spine off her tail
    simple('tail_spine', [([-1, -1, -13], [2, 2, 6], BONE, False), ([-2, -2, -7], [4, 4, 10], BLOOD, False), ([-3, -3, 3], [6, 6, 4], (60, 12, 16), False),
                          ([-1.5, -1.5, -8], [3, 3, 1], (255, 90, 30), True)], size=64)
    # Anglopine: a shed quill; the false lure
    simple('quill', [([-0.5, -0.5, -13], [1, 1, 8], BONE, False), ([-1, -1, -5], [2, 2, 11], TAN, False), ([-1.5, -1.5, 0], [3, 3, 1], DARK, False)], size=64)
    simple('lure_light', [([-3, 20, -3], [6, 6, 6], STARG, True), ([-4, 21, -4], [8, 4, 8], (255, 250, 200), True), ([-0.5, 0, -0.5], [1, 20, 1], TAN, False)],
           {'spin': {'loop': True, 'animation_length': 2.0, 'bones': {'main': {'rotation': {'0.0': [0, 0, -6], '1.0': [0, 0, 6], '2.0': [0, 0, -6]}}}}}, size=64)
    # Anguirus: the spoil it digs out
    simple('geode', [([-5, -5, -5], [10, 10, 10], (96, 92, 100), False), ([-2, 4, -2], [4, 6, 4], VIOLET, True), ([4, -1, -1], [5, 3, 3], VIOLET, True),
                     ([-8, 0, 1], [4, 2, 2], VIOLET, True), ([-1, -2, 4], [3, 3, 5], (214, 170, 255), True), ([1, -8, -1], [2, 4, 2], VIOLET, True)], spin(secs=0.8, axis=0), size=64)
    # Nostarion: a cherry tree of its grove (upright; its scale is its growth)
    simple('cherry_tree', [([-2, 0, -2], [4, 22, 4], BARK, False), ([-9, 16, -9], [18, 9, 18], BLOSSOM, False), ([-6, 25, -6], [12, 6, 12], BLOSSOM, False),
                           ([-11, 19, -4], [22, 4, 8], (255, 196, 222), False), ([-1, 13, -1], [2, 2, 2], MANA, True)])
    # Nectra: a comb cell that seals its prey; the stinger she leaves in the ground
    simple('honey_cell', [([-10, 0, -10], [20, 30, 1], AMBER, False), ([-10, 0, 9], [20, 30, 1], AMBER, False), ([-10, 0, -9], [1, 30, 18], AMBER, False),
                          ([9, 0, -9], [1, 30, 18], AMBER, False), ([-10, 30, -10], [20, 1, 20], (255, 200, 70), True), ([-11, 13, -11], [22, 2, 22], (150, 92, 16), False)])
    simple('stinger', [([-1, -1, -14], [2, 2, 8], (20, 18, 16), False), ([-2, -2, -6], [4, 4, 8], (60, 44, 16), False), ([-3, -3, 2], [6, 6, 6], (150, 230, 60), True)], size=64)
    # Nectra (fish): a hex drawn on the ground
    simple('hex_sigil', [([-16, 0, -16], [32, 0.2, 32], MANA, True, 'ring')], spin(secs=6.0), size=128)
    # Lucimus: a fallen star, a node of its constellation
    simple('star_node', [([-3, -3, -3], [6, 6, 6], STARG, True), ([-1, -8, -1], [2, 16, 2], (255, 250, 210), True), ([-8, -1, -1], [16, 2, 2], (255, 250, 210), True),
                         ([-1, -1, -8], [2, 2, 16], (255, 250, 210), True)], spin(secs=1.6), size=64)


if __name__ == '__main__':
    overhaul_props()
    blackstone_pillar()
    mortar_shell()
    grugantuar_piston()
