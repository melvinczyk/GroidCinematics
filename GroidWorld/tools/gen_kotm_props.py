#!/usr/bin/env python3
"""The KOTM attack props (docs/beasts/KOTM.md): the models, textures and animations KotmPropEntity draws, and the parts added to a beast's own model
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

    def lift(self, origin, size, uv, src, src_uv, glow_src=None, inflate=0.0):
        """A cube whose faces are taken as they are from a beast's own texture: the box-UV footprint at `src_uv` of `src` is copied to `uv` here
        (and the same of its glow texture), so a prop made of a beast's part looks exactly like that part."""
        w, h, d = (int(math.ceil(v)) for v in size)
        box = (src_uv[0], src_uv[1], src_uv[0] + 2 * (w + d), src_uv[1] + d + h)
        self.img.paste(src.crop(box), tuple(uv))
        if glow_src is not None and glow_src.crop(box).getbbox():
            self.glow.paste(glow_src.crop(box), tuple(uv))
            self.any_glow = True
        c = {'origin': list(origin), 'size': list(size), 'uv': list(uv)}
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


def _beast(sub, model, tex):
    g = json.load(open(os.path.join(RES, 'geo', 'kotm', sub, model + '.geo.json')))
    d = os.path.join(RES, 'textures', 'kotm', sub, 'entities')
    skin = Image.open(os.path.join(d, tex + '.png')).convert('RGBA')
    glow = os.path.join(d, tex + '_e.png')
    return g, skin, Image.open(glow).convert('RGBA') if os.path.exists(glow) else None


def dragan_blades():
    """The Dragan's thrown weapons, made of its own parts and texture.
    `dragan_saw`: the saw at its waist (hub and toothed disc), lying flat, spinning about its axle; `run` adds a wobble as it bites along the ground.
    `dragan_saber`: an upper saber (blade, guard, grip) centred on the middle of its blade, cartwheeling end over end down its flight.
    The upper sabers' blades are moved from the hand bones to the (empty) `l_saber2`/`r_saber2` bones, so the model can hide a blade that is away."""
    path = os.path.join(RES, 'geo', 'kotm', 'sharp', 'thedragan.geo.json')
    g, skin, glow = _beast('sharp', 'thedragan', 'dragan')
    bones = {b['name']: b for b in g['minecraft:geometry'][0]['bones']}
    t = Tex(128, 64)
    disc = t.lift([-14, -1, -14], [28, 2, 28], [0, 0], skin, [1, 481], glow)
    hub = t.lift([-4, -3, -4], [8, 6, 8], [0, 32], skin, [432, 304], glow)
    spin = {'0.0': [0, 0, 0], '0.25': [0, -360, 0]}
    write('dragan_saw', geo('dragan_saw', 128, 64, [{'name': 'tilt', 'pivot': [0, 0, 0]}, {'name': 'saw', 'parent': 'tilt', 'pivot': [0, 0, 0], 'cubes': [disc, hub]}]), t,
          {'spin': {'loop': True, 'animation_length': 0.25, 'bones': {'saw': {'rotation': spin}}},
           'run': {'loop': True, 'animation_length': 0.5, 'bones': {'saw': {'rotation': {'0.0': [0, 0, 0], '0.25': [0, -360, 0], '0.5': [0, -720, 0]}},
                   'tilt': {'rotation': {'0.0': [7, 0, -5], '0.125': [-4, 0, 8], '0.25': [-7, 0, -6], '0.375': [5, 0, 5], '0.5': [7, 0, -5]}}}}})
    t = Tex(128, 128)
    cx, cy, cz = 0.0, -6.5, -27.5        # the middle of the blade, from the hand's pivot
    blade = t.lift([1 - cx, -21 - cy, -53 - cz], [0, 29, 51], [0, 0], skin, [0, 491], glow, inflate=0.001)
    guard = t.lift([-5 - cx, -5 - cy, -4 - cz], [10, 10, 4], [0, 82], skin, [440, 0], glow)
    grip = t.lift([-3 - cx, -3 - cy, -2 - cz], [6, 6, 5], [32, 82], skin, [386, 443], glow)
    write('dragan_saber', geo('dragan_saber', 128, 128, [{'name': 'saber', 'pivot': [0, 0, 0], 'cubes': [blade, guard, grip]}]), t,
          {'spin': {'loop': True, 'animation_length': 0.3, 'bones': {'saber': {'rotation': {'0.0': [0, 0, 0], '0.3': [-360, 0, 0]}}}}})
    for hand, saber in (('l_hand2', 'l_saber2'), ('r_hand2', 'r_saber2')):
        moved = [c for c in bones[hand].get('cubes', []) if c['size'][0] == 0]
        if moved:
            bones[hand]['cubes'] = [c for c in bones[hand]['cubes'] if c['size'][0] != 0]
            bones[saber].setdefault('cubes', []).extend(moved)
    json.dump(g, open(path, 'w'), indent='\t')


COPPER, COPPER_D, OXIDE = (196, 110, 78), (120, 62, 44), (84, 170, 140)


def flame(seed, hot=(255, 240, 170), mid=(255, 150, 40), cool=(220, 60, 20)):
    """A jet's flame, hot at the nozzle end (the low end of its long way) and ragged at the other."""
    rnd = random.Random(seed)
    n = [[rnd.random() for _ in range(64)] for _ in range(64)]

    def paint(f, x, y, w, h):
        along = (y / max(1, h - 1)) if f in ('up', 'down') else (x / max(1, w - 1)) if f in ('east', 'west') else 0.0
        k = along + (n[y % 64][x % 64] - 0.5) * 0.5
        if k > 0.95:
            return (0, 0, 0, 0)
        c = hot if k < 0.25 else mid if k < 0.6 else cool
        return c + (255,)
    return paint


def oxuwar_parts():
    """Jet Oxuwar's props.
    `oxuwar_fist`: its own forearm block and texture, laid along its flight knuckles first, a jet flame out of the wrist end (`fly` flickers it,
    `rest` has none: the fist lying where it fell).
    `oxuwar_slug`: a round of its guns: a copper casing with a white-hot nose and a tracer tail.
    `oxuwar_pod`: the captain's seat: a copper tub with a glass front, a headrest, two small jets under it."""
    g, skin, glow = _beast('kc', 'oxuwar', 'jet_jag')
    t = Tex(128, 128)
    block = t.lift([-9, -18.5, -9], [18, 37, 18], [0, 0], skin, [152, 0], glow)
    fl = flame(7)
    jet = t.cube([-5, -5, 18.5], [10, 10, 14], [0, 60], fl, glow=fl)
    core = t.cube([-3, -3, 18.5], [6, 6, 20], [50, 60], flame(8, mid=(255, 220, 120), cool=(255, 150, 40)), glow=flame(8, mid=(255, 220, 120), cool=(255, 150, 40)))
    bones = [{'name': 'fist', 'pivot': [0, 0, 0]},
             {'name': 'block', 'parent': 'fist', 'pivot': [0, 0, 0], 'rotation': [90, 0, 0], 'cubes': [block]},
             {'name': 'jet', 'parent': 'fist', 'pivot': [0, 0, 18.5], 'cubes': [jet, core]}]
    flick = {('%.2f' % (i * 0.05)): [1 + 0.15 * math.sin(i * 2.3), 1 + 0.15 * math.cos(i * 1.7), 0.8 + 0.5 * abs(math.sin(i * 1.9))] for i in range(9)}
    write('oxuwar_fist', geo('oxuwar_fist', 128, 128, bones), t,
          {'fly': {'loop': True, 'animation_length': 0.4, 'bones': {'jet': {'scale': flick}, 'fist': {'rotation': {'0.0': [0, 0, 0], '0.4': [0, 0, 360]}}}},
           'rest': {'loop': True, 'animation_length': 1.0, 'bones': {'jet': {'scale': [0.01, 0.01, 0.01]}}}})

    t = Tex(32, 32)
    hot = lambda f, x, y, w, h: (255, 244, 200, 255)
    tail = flame(9, hot=(255, 230, 150), mid=(255, 170, 60), cool=(255, 110, 30))
    cubes = [t.cube([-1.5, -1.5, -4], [3, 3, 7], [0, 0], metal(COPPER, 11, rivets=False, bands=[(5, 6, COPPER_D)])),
             t.cube([-1, -1, -6], [2, 2, 2], [0, 12], hot, glow=hot),
             t.cube([-1, -1, 3], [2, 2, 10], [0, 18], tail, glow=tail)]
    write('oxuwar_slug', geo('oxuwar_slug', 32, 32, [{'name': 'slug', 'pivot': [0, 0, 0], 'cubes': cubes}]), t, {})

    t = Tex(64, 64)
    glass = lambda f, x, y, w, h: (150, 230, 240, 255) if (x + y) % 5 else (230, 250, 255, 255)
    fl2 = flame(12)
    # the jets point down: the flame's long way is y, so paint it by hand along y
    down = lambda f, x, y, w, h: (0, 0, 0, 0) if f in ('up', 'down') and False else ((255, 240, 170, 255) if y < h * 0.3 else (255, 150, 40, 255) if y < h * 0.7 else (220, 60, 20, 255)) if f not in ('up', 'down') else (255, 200, 90, 255)
    cubes = [t.cube([-4, 0, -4], [8, 6, 8], [0, 0], metal(COPPER, 13, bands=[(0, 1, COPPER_D)])),
             t.cube([-3, 6, -4], [6, 5, 1], [0, 16], glass, glow=lambda f, x, y, w, h: (60, 110, 120, 255)),
             t.cube([-4, 6, 2], [8, 8, 2], [0, 24], metal(COPPER_D, 14)),
             t.cube([-2, 6, -2], [4, 4, 4], [22, 24], metal((60, 60, 70), 15, rivets=False)),      # the captain, helmeted
             t.cube([-2, 10, -2], [4, 3, 4], [40, 24], metal(OXIDE, 16, rivets=False))]
    jets = [t.cube([-3.5, -7, -1], [2, 7, 2], [0, 36], down, glow=down), t.cube([1.5, -7, -1], [2, 7, 2], [10, 36], down, glow=down)]
    write('oxuwar_pod', geo('oxuwar_pod', 64, 64, [{'name': 'pod', 'pivot': [0, 4, 0], 'cubes': cubes}, {'name': 'jets', 'parent': 'pod', 'pivot': [0, 0, 0], 'cubes': jets}]), t,
          {'fly': {'loop': True, 'animation_length': 0.3, 'bones': {'jets': {'scale': {'0.0': [1, 1, 1], '0.1': [1.2, 1.5, 1.2], '0.2': [0.9, 0.8, 0.9], '0.3': [1, 1, 1]}},
                   'pod': {'rotation': {'0.0': [0, 0, -4], '0.15': [0, 0, 4], '0.3': [0, 0, -4]}}}}})


def vissiyah_spine():
    """Vissiyah's tail spine: the spine row of her third tail joint (her own texture), as two crossed blades so it reads from every side, point
    toward -z. It flies point first and stands in the ground where it lands, a third of it buried; `hum` shivers it while it waits to be called back."""
    g, skin, glow = _beast('kc', 'vissiyah', 'des_four')
    t = Tex(128, 128)
    a = t.lift([0, -9.5, -30], [0, 19, 45], [0, 0], skin, [636, 658], glow, inflate=0.001)
    b = t.lift([0, -9.5, -30], [0, 19, 45], [0, 0], skin, [636, 658], glow, inflate=0.001)
    bones = [{'name': 'spine', 'pivot': [0, 0, 0], 'cubes': [a]}, {'name': 'cross', 'parent': 'spine', 'pivot': [0, 0, 0], 'rotation': [0, 0, 90], 'cubes': [b]}]
    write('vissiyah_spine', geo('vissiyah_spine', 128, 128, bones), t,
          {'hum': {'loop': True, 'animation_length': 0.2, 'bones': {'spine': {'rotation': {'0.0': [0, 0, -3], '0.1': [0, 0, 3], '0.2': [0, 0, -3]}}}},
           'fly': {'loop': True, 'animation_length': 0.4, 'bones': {'spine': {'rotation': {'0.0': [0, 0, 0], '0.4': [0, 0, 360]}}}}})


def _mean(img, box):
    c = img.crop(box)
    px = [p for p in (c.getpixel((x, y)) for y in range(c.height) for x in range(c.width)) if p[3] > 0]
    return tuple(sum(c[i] for c in px) // max(1, len(px)) for i in range(3)) if px else (128, 128, 128)


def anglopine_parts():
    """The Anglopine's props.
    `anglopine_quill`: one of the quill stubs of its back (its own texture), drawn out to a point: point toward -z. Shed, it stands point up in
    its track; called, it flies point first.
    `anglopine_lure`: the light: a pale bulb on a bent stalk of its hide's colour, a halo of four faint planes round it. `glow` breathes slowly (the
    true light), `false` beats quicker and unevenly (the false one: the tell)."""
    g, skin, glow = _beast('earth', 'anglopine', 'the_anglopine')
    t = Tex(64, 64)
    base = t.lift([-4, -4, 0], [8, 8, 12], [0, 0], skin, [128, 58], glow)
    hide = _mean(skin, (128, 58, 168, 78))
    tip_c = tuple(min(255, int(c * 1.25)) for c in hide)
    mid = t.cube([-3, -3, -7], [6, 6, 7], [0, 22], metal(hide, 31, rivets=False))
    fore = t.cube([-2, -2, -13], [4, 4, 6], [0, 36], metal(tip_c, 32, rivets=False))
    tip = t.cube([-1, -1, -17], [2, 2, 4], [20, 36], metal((240, 232, 210), 33, rivets=False))
    write('anglopine_quill', geo('anglopine_quill', 64, 64, [{'name': 'quill', 'pivot': [0, 0, 0], 'cubes': [base, mid, fore, tip]}]), t,
          {'stand': {'loop': True, 'animation_length': 2.0, 'bones': {'quill': {'rotation': {'0.0': [0, 0, 0], '0.1': [4, 3, 0], '0.25': [-2, -2, 0], '0.45': [0, 0, 0], '2.0': [0, 0, 0]}}}},
           'fly': {'loop': True, 'animation_length': 0.3, 'bones': {'quill': {'rotation': {'0.0': [0, 0, 0], '0.3': [0, 0, 360]}}}}})

    t = Tex(64, 128)
    light = lambda f, x, y, w, h: (255, 250, 200, 255) if 0 < x < w - 1 and 0 < y < h - 1 else (255, 220, 120, 255)
    halo = lambda f, x, y, w, h: (255, 236, 150, 90) if (x + y) % 2 == 0 and min(x, y, w - 1 - x, h - 1 - y) > 0 else (0, 0, 0, 0)
    stalk = metal(hide, 41, rivets=False)
    cubes = [t.cube([-1, 0, -1], [2, 10, 2], [0, 0], stalk), t.cube([-1, 9, -5], [2, 2, 5], [10, 0], stalk)]
    bulb = [t.cube([-3, 5, -11], [6, 6, 6], [0, 14], light, glow=light),
            t.cube([-6, 8, -14], [12, 0, 12], [0, 28], halo, glow=halo), t.cube([0, 2, -14], [0, 12, 12], [0, 42], halo, glow=halo)]
    pulse = lambda ks: {('%.2f' % k): [v, v, v] for k, v in ks}
    write('anglopine_lure', geo('anglopine_lure', 64, 128, [{'name': 'stalk', 'pivot': [0, 0, 0], 'cubes': cubes}, {'name': 'bulb', 'parent': 'stalk', 'pivot': [0, 8, -8], 'cubes': bulb}]), t,
          {'glow': {'loop': True, 'animation_length': 2.0, 'bones': {'bulb': {'scale': pulse([(0, 1.0), (1.0, 1.35), (2.0, 1.0)])},
                    'stalk': {'rotation': {'0.0': [0, 0, -4], '1.0': [0, 0, 4], '2.0': [0, 0, -4]}}}},
           'false': {'loop': True, 'animation_length': 1.3, 'bones': {'bulb': {'scale': pulse([(0, 1.0), (0.2, 1.4), (0.35, 0.9), (0.5, 1.3), (1.3, 1.0)])},
                     'stalk': {'rotation': {'0.0': [0, 0, -4], '0.65': [0, 0, 4], '1.3': [0, 0, -4]}}}}})


def salmon_parts():
    """The Titanosalmon's tide and props.
    `textures/kotm/fx/tide.png`: the water of its flood (KotmZoneEntity kind 5), a tiling sheet of deep blue with pale ripple lines.
    `salmon_wave`: the wall of water its tail sends down a lane: a curling crest 20 wide, dark at the foot, pale and foaming at the lip, travelling
    toward -z; `roll` heaves it.
    `salmon_roe`: a clutch of five eggs in its own belly's orange, each with a dark eye; `ripen` swells them over eight seconds and sets them twitching."""
    rnd = random.Random(51)
    w = Image.new('RGBA', (64, 64))
    for y in range(64):
        for x in range(64):
            v = math.sin((x + 9 * math.sin(y / 10.2)) * math.pi / 16) * math.sin((y + 7 * math.sin(x / 8.1)) * math.pi / 16)
            k = 0.5 + 0.5 * v + rnd.uniform(-0.05, 0.05)
            c = (150, 220, 250, 215) if k > 0.93 else (int(30 + 40 * k), int(90 + 70 * k), int(170 + 60 * k), 190)
            w.putpixel((x, y), c)
    d = os.path.join(RES, 'textures', 'kotm', 'fx')
    os.makedirs(d, exist_ok=True)
    w.save(os.path.join(d, 'tide.png'))

    t = Tex(128, 128)
    r2 = random.Random(52)
    noise = [[r2.random() for _ in range(128)] for _ in range(128)]

    def water(level):
        base = [(22, 70, 150), (40, 110, 190), (80, 160, 225), (170, 225, 250)][level]

        def paint(f, x, y, w_, h):
            n = noise[y % 128][x % 128]
            if level == 3 and n > 0.45:
                return (245, 252, 255, 255)
            if f == 'up' and n > 0.8:
                return (220, 245, 255, 255)
            return shade(base, FACE_LIGHT[f] * (0.9 + 0.2 * n))
        return paint
    foot = t.cube([-10, 0, -3], [20, 5, 9], [0, 0], water(0))
    mid = t.cube([-10, 5, -5], [20, 6, 8], [0, 16], water(1))
    top = t.cube([-10, 11, -8], [20, 5, 7], [0, 32], water(2))
    lip = t.cube([-10, 14, -12], [20, 3, 5], [0, 46], water(3))
    drip = t.cube([-9, 10, -13], [18, 4, 2], [0, 56], water(3))
    heave = {'0.0': [1, 1, 1], '0.25': [1.03, 1.12, 1.1], '0.5': [1, 0.94, 1], '0.75': [0.98, 1.08, 0.95], '1.0': [1, 1, 1]}
    write('salmon_wave', geo('salmon_wave', 128, 128, [{'name': 'wave', 'pivot': [0, 0, 0], 'cubes': [foot, mid]}, {'name': 'crest', 'parent': 'wave', 'pivot': [0, 11, -4], 'cubes': [top, lip, drip]}]), t,
          {'roll': {'loop': True, 'animation_length': 1.0, 'bones': {'wave': {'scale': heave},
                    'crest': {'rotation': {'0.0': [0, 0, 0], '0.5': [-14, 0, 0], '1.0': [0, 0, 0]}}}}})

    g, skin, glow = _beast('earth', 'titanosalmon', 'titansalmon')
    belly = _mean(skin, (0, 0, 256, 256))
    egg_c = (245, 120, 50)
    t = Tex(64, 64)

    def egg(seed):
        def paint(f, x, y, w_, h):
            if f == 'north' and w_ // 2 - 1 <= x <= w_ // 2 and h // 2 - 1 <= y <= h // 2:
                return (40, 20, 20, 255)
            edge = x in (0, w_ - 1) or y in (0, h - 1)
            return shade(egg_c, FACE_LIGHT[f] * (0.8 if edge else 1.12 if (x + y + seed) % 5 == 0 else 1.0))
        return paint
    lit = lambda f, x, y, w_, h: (255, 150, 70, 255) if not (x in (0, w_ - 1) or y in (0, h - 1)) else None
    spots = [([-3, 0, -3], 6), ([3, 0, 1], 5), ([-6, 0, 2], 4), ([0, 4, 0], 5), ([-2, 0, 4], 4)]
    bones, u = [{'name': 'roe', 'pivot': [0, 0, 0]}], 0
    anim = {}
    for i, (o, n) in enumerate(spots):
        bones.append({'name': 'egg%d' % i, 'parent': 'roe', 'pivot': [o[0] + n / 2, o[1] + n / 2, o[2] + n / 2], 'cubes': [t.cube(o, [n, n, n], [0, u], egg(i), glow=lit)]})
        u += n * 2
        keys = {}
        for k in range(0, 161, 4):
            tt = k / 20
            grow = 0.7 + 0.5 * tt / 8
            tw = 0.1 * math.sin(tt * (6 + i) + i) * (tt / 8) ** 2
            keys['%.2f' % tt] = [round(grow + tw, 3)] * 3
        anim['egg%d' % i] = {'scale': keys}
    write('salmon_roe', geo('salmon_roe', 64, 64, bones), t, {'ripen': {'loop': 'hold_on_last_frame', 'animation_length': 8.0, 'bones': anim}})


def anguirus_parts():
    """The Anguirus's spoil.
    `geode`: a boulder of the stone it digs through, split by a seam with amethyst showing in it; it tumbles as it flies.
    `amethyst_shard`: one crystal of that amethyst: a six-sided point 12 long, pale at the tip, point toward -z; it spins on its length."""
    AM, AM_L, AM_D, ROCK = (150, 96, 214), (214, 178, 255), (88, 52, 150), (112, 108, 116)
    r2 = random.Random(61)
    n = [[r2.random() for _ in range(64)] for _ in range(64)]

    def rock(seed):
        def paint(f, x, y, w, h):
            k = FACE_LIGHT[f] * (0.82 + 0.36 * n[(y + seed * 5) % 64][(x + seed * 9) % 64])
            seam = abs((x - w / 2) + 0.6 * math.sin(y * 1.3 + seed)) < 1.1
            if seam:
                return shade(AM_L if n[y % 64][(x + seed) % 64] > 0.6 else AM, FACE_LIGHT[f])
            return shade(ROCK, k)
        return paint

    def seam(seed):
        return lambda f, x, y, w, h: (190, 140, 255, 255) if abs((x - w / 2) + 0.6 * math.sin(y * 1.3 + seed)) < 1.1 else None
    t = Tex(128, 64)
    cubes = [t.cube([-5, -5, -5], [10, 10, 10], [0, 0], rock(1), glow=seam(1)),
             t.cube([-6, -3, -3], [12, 6, 6], [0, 20], rock(2), glow=seam(2)),
             t.cube([-3, -6, -4], [6, 12, 8], [0, 32], rock(3), glow=seam(3)),
             t.cube([-4, -4, -6], [7, 7, 12], [64, 0], rock(4), glow=seam(4))]
    write('geode', geo('geode', 128, 64, [{'name': 'geode', 'pivot': [0, 0, 0], 'cubes': cubes}]), t,
          {'tumble': {'loop': True, 'animation_length': 0.8, 'bones': {'geode': {'rotation': {'0.0': [0, 0, 0], '0.8': [-360, 0, 120]}}}}})

    def crystal(seed, tip=False):
        def paint(f, x, y, w, h):
            long = y if f in ('up', 'down') else x if f in ('east', 'west') else 0
            k = FACE_LIGHT[f] * (1.15 if (x + y + seed) % 4 == 0 else 0.95)
            base = AM_L if tip or long < 2 else AM_D if (x in (0, w - 1) or y in (0, h - 1)) else AM
            return shade(base, k)
        return paint
    lit = lambda f, x, y, w, h: (200, 150, 255, 255) if (x + y) % 3 == 0 else None
    t = Tex(32, 64)
    cubes = [t.cube([-1.5, -1.5, -3], [3, 3, 8], [0, 0], crystal(1), glow=lit),
             t.cube([-1, -1, -6], [2, 2, 3], [0, 12], crystal(2, tip=True), glow=lit),
             t.cube([-0.5, -0.5, -8], [1, 1, 2], [12, 12], crystal(3, tip=True), glow=lit),
             t.cube([-2, -0.5, -2], [4, 1, 5], [0, 18], crystal(4)), t.cube([-0.5, -2, -2], [1, 4, 5], [0, 24], crystal(5))]
    write('amethyst_shard', geo('amethyst_shard', 32, 64, [{'name': 'shard', 'pivot': [0, 0, 0], 'cubes': cubes}]), t,
          {'fly': {'loop': True, 'animation_length': 0.3, 'bones': {'shard': {'rotation': {'0.0': [0, 0, 0], '0.3': [0, 0, 360]}}}}})


def nostarion_parts():
    """The Nostarion's grove.
    `cherry_tree`: a young cherry: a dark trunk with one branch, a canopy of three pink masses with pale blossom. `grow` takes it from a shoot to
    full size in eight seconds and holds; `stand` sways it; `fall` tips it over at the root.
    `root_snare`: four roots come up out of the ground and close over what stands there: `hold` clenches them."""
    BARK, PINK, PALE, LEAFD = (62, 40, 46), (236, 150, 190), (255, 214, 232), (200, 104, 150)
    r2 = random.Random(71)
    n = [[r2.random() for _ in range(64)] for _ in range(64)]

    def bark(f, x, y, w, h):
        return shade(BARK, FACE_LIGHT[f] * (0.8 + 0.35 * n[y % 64][(x * 3) % 64]) * (0.85 if x % 3 == 0 else 1.0))

    def leaves(seed):
        def paint(f, x, y, w, h):
            v = n[(y + seed * 7) % 64][(x + seed * 13) % 64]
            if v > 0.9 and f != 'down':
                return (0, 0, 0, 0)
            return shade(PALE if v < 0.22 else LEAFD if v > 0.7 else PINK, FACE_LIGHT[f])
        return paint
    t = Tex(128, 128)
    trunk = [t.cube([-2, 0, -2], [4, 22, 4], [0, 0], bark), t.cube([1, 14, -1], [8, 2, 2], [16, 0], bark)]
    canopy = [t.cube([-9, 20, -9], [18, 10, 18], [0, 28], leaves(1)), t.cube([-6, 29, -6], [12, 6, 12], [0, 58], leaves(2)), t.cube([6, 14, -5], [9, 7, 9], [50, 58], leaves(3))]
    grow = {}
    for k in range(0, 161, 8):
        u = k / 160
        e = u * u * (3 - 2 * u)
        grow['%.2f' % (k / 20)] = [round(0.12 + 0.88 * e, 3), round(0.1 + 0.9 * e, 3), round(0.12 + 0.88 * e, 3)]
    cgrow = {('%.2f' % (k / 20)): [round(max(0.01, (k / 160 - 0.25) / 0.75), 3)] * 3 for k in range(0, 161, 8)}
    sway = {'0.0': [0, 0, -2], '1.5': [0, 0, 2], '3.0': [0, 0, -2]}
    bones = [{'name': 'tree', 'pivot': [0, 0, 0], 'cubes': trunk}, {'name': 'canopy', 'parent': 'tree', 'pivot': [0, 22, 0], 'cubes': canopy}]
    write('cherry_tree', geo('cherry_tree', 128, 128, bones), t,
          {'grow': {'loop': 'hold_on_last_frame', 'animation_length': 8.0, 'bones': {'tree': {'scale': grow}, 'canopy': {'scale': cgrow}}},
           'stand': {'loop': True, 'animation_length': 3.0, 'bones': {'canopy': {'rotation': sway}}},
           'fall': {'loop': 'hold_on_last_frame', 'animation_length': 1.0, 'bones': {'tree': {'rotation': {'0.0': [0, 0, 0], '0.15': [0, 0, 6], '0.8': [0, 0, 88], '0.9': [0, 0, 84], '1.0': [0, 0, 88]}}}}})

    t = Tex(64, 64)
    bones = [{'name': 'snare', 'pivot': [0, 0, 0]}]
    hold, rise = {}, {}
    for i in range(4):
        ang = i * 90
        low = t.cube([-1.5, 0, 5], [3, 9, 3], [0, i * 14], bark)
        top = t.cube([-1, 8, 1], [2, 2, 6], [14, i * 14], bark)
        tip = t.cube([-0.5, 7, -1], [1, 2, 3], [32, i * 14], bark)
        bones.append({'name': 'turn%d' % i, 'parent': 'snare', 'pivot': [0, 0, 0], 'rotation': [0, ang, 0]})
        bones.append({'name': 'root%d' % i, 'parent': 'turn%d' % i, 'pivot': [0, 0, 6.5], 'cubes': [low, top, tip]})
        hold['root%d' % i] = {'rotation': {'0.0': [-12, 0, 0], '0.3': [-20 - 3 * i, 0, 0], '0.6': [-12, 0, 0]}}
        rise['root%d' % i] = {'rotation': {'0.0': [60, 0, 0], '0.25': [-18, 0, 0], '0.35': [-12, 0, 0]}, 'scale': {'0.0': [1, 0.05, 1], '0.25': [1, 1.1, 1], '0.35': [1, 1, 1]}}
    write('root_snare', geo('root_snare', 64, 64, bones), t,
          {'hold': {'loop': True, 'animation_length': 0.6, 'bones': hold}, 'rise': {'loop': 'hold_on_last_frame', 'animation_length': 0.35, 'bones': rise}})


def nectra_parts():
    """The bee queen's props.
    `nectra_stinger`: her own stinger (her texture) with a barbed root, point toward -z: planted, it stands point down and `seep` shivers it.
    `bee_drone`: one of her drones: a banded body, a dark head, two pale wings (`buzz` beats them), a sting; nose toward -z.
    `honey_cell`: a cell of comb big enough to hold a man: six wax walls round an amber fill; `set` shudders as what is inside it strikes."""
    g, skin, glow = _beast('sharp', 'nectra', 'nectra')
    t = Tex(64, 64)
    hide = _mean(skin, (348, 413, 382, 430))
    sting = t.lift([-2, -2, -9], [4, 4, 13], [0, 0], skin, [348, 413], glow)
    root = [t.cube([-3, -3, 4], [6, 6, 3], [0, 20], metal(hide, 81, rivets=False)), t.cube([-4, -1, 5], [8, 2, 2], [0, 30], metal(tuple(int(c * 0.7) for c in hide), 82, rivets=False))]
    write('nectra_stinger', geo('nectra_stinger', 64, 64, [{'name': 'stinger', 'pivot': [0, 0, 0], 'cubes': [sting] + root}]), t,
          {'seep': {'loop': True, 'animation_length': 0.4, 'bones': {'stinger': {'rotation': {'0.0': [0, 0, -3], '0.2': [0, 0, 3], '0.4': [0, 0, -3]}}}}})

    YEL, BLK, WING = (246, 196, 40), (40, 30, 24), (236, 240, 250)

    def band(f, x, y, w, h):
        long = y if f in ('up', 'down') else x if f in ('east', 'west') else 0
        return shade(BLK if (long // 2) % 2 else YEL, FACE_LIGHT[f])
    wing = lambda f, x, y, w, h: WING + (255,) if (x + y) % 2 == 0 or x in (0, w - 1) else (0, 0, 0, 0)
    eye = lambda f, x, y, w, h: (255, 60, 40, 255) if f == 'north' and x in (0, w - 1) and y == 1 else shade(BLK, FACE_LIGHT[f])
    t = Tex(32, 32)
    body = [t.cube([-2, -2, -2], [4, 4, 7], [0, 0], band), t.cube([-1.5, -1.5, -4], [3, 3, 2], [0, 12], eye), t.cube([-0.5, -0.5, 5], [1, 1, 2], [12, 12], metal(BLK, 83, rivets=False))]
    wl = t.cube([2, 2, -1], [5, 0, 4], [0, 18], wing)
    wr = t.cube([-7, 2, -1], [5, 0, 4], [0, 24], wing)
    beat = lambda s: {'0.0': [0, 0, s * 30], '0.05': [0, 0, -s * 30], '0.1': [0, 0, s * 30]}
    write('bee_drone', geo('bee_drone', 32, 32, [{'name': 'drone', 'pivot': [0, 0, 0], 'cubes': body}, {'name': 'wl', 'parent': 'drone', 'pivot': [2, 2, 0], 'cubes': [wl]},
                                                 {'name': 'wr', 'parent': 'drone', 'pivot': [-2, 2, 0], 'cubes': [wr]}]), t,
          {'buzz': {'loop': True, 'animation_length': 0.1, 'bones': {'wl': {'rotation': beat(1)}, 'wr': {'rotation': beat(-1)}}}})

    WAX, AMB = (214, 150, 40), (250, 190, 60)

    def wax(f, x, y, w, h):
        edge = x in (0, w - 1) or y in (0, h - 1)
        hexy = ((x + (y // 3) * 2) % 4 == 0) or y % 3 == 0
        return shade(WAX if edge or hexy else AMB, FACE_LIGHT[f])
    amber = lambda f, x, y, w, h: (255, 200, 80, 255) if not (x in (0, w - 1) or y in (0, h - 1)) and not (((x + (y // 3) * 2) % 4 == 0) or y % 3 == 0) else None
    t = Tex(128, 64)
    walls = [{'name': 'cell', 'pivot': [0, 0, 0]}]
    for i in range(3):
        c = t.cube([-5, 0, -9], [10, 22, 18], [0, 0], wax, glow=amber)
        walls.append({'name': 'w%d' % i, 'parent': 'cell', 'pivot': [0, 0, 0], 'rotation': [0, i * 60, 0], 'cubes': [c]})
    write('honey_cell', geo('honey_cell', 128, 64, walls), t,
          {'set': {'loop': True, 'animation_length': 0.5, 'bones': {'cell': {'scale': {'0.0': [1, 1, 1], '0.1': [1.04, 0.97, 1.04], '0.25': [1, 1, 1], '0.5': [1, 1, 1]}}}}})


def hexer_parts():
    """`hex_sigil`: the hexer's sigil: a thin disc lying on the ground, a ring of marks round a six-pointed figure, lit from within; `turn` turns
    it slowly and beats it."""
    VIO, CY = (190, 110, 255), (120, 240, 255)

    def glyph(f, x, y, w, h):
        if f != 'up':
            return (0, 0, 0, 0)
        cx, cy = x - (w - 1) / 2, y - (h - 1) / 2
        r = math.hypot(cx, cy)
        an = math.degrees(math.atan2(cy, cx)) % 360
        if 13.2 <= r <= 15.2:
            return CY + (255,)
        if 10.5 <= r <= 12 and int(an / 15) % 2 == 0:
            return VIO + (255,)
        for k in range(6):                                  # the six-pointed figure: two triangles' edges
            a0, a1 = math.radians(k * 60 + 30), math.radians(k * 60 + 150)
            x0, y0, x1, y1 = 9.5 * math.cos(a0), 9.5 * math.sin(a0), 9.5 * math.cos(a1), 9.5 * math.sin(a1)
            den = math.hypot(x1 - x0, y1 - y0)
            if abs((x1 - x0) * (y0 - cy) - (x0 - cx) * (y1 - y0)) / den < 0.6:
                return VIO + (255,)
        if r < 2:
            return CY + (255,)
        return (0, 0, 0, 0)
    t = Tex(128, 64)
    plate = t.cube([-16, 0, -16], [32, 0, 32], [0, 0], glyph, glow=lambda f, x, y, w, h: glyph(f, x, y, w, h) if glyph(f, x, y, w, h)[3] else None)
    write('hex_sigil', geo('hex_sigil', 128, 64, [{'name': 'sigil', 'pivot': [0, 0, 0], 'cubes': [plate]}]), t,
          {'turn': {'loop': True, 'animation_length': 4.0, 'bones': {'sigil': {'rotation': {'0.0': [0, 0, 0], '4.0': [0, 360, 0]},
                    'scale': {'0.0': [1, 1, 1], '0.5': [1.08, 1, 1.08], '1.0': [1, 1, 1], '2.0': [1, 1, 1], '2.5': [1.08, 1, 1.08], '3.0': [1, 1, 1], '4.0': [1, 1, 1]}}}}})


def lucimus_parts():
    """`star_node`: a fallen star of the Lucimus: a white-gold core with four long points and four short, hanging over the ground; `shine` turns it
    and beats it, `fall` spins it fast as it comes down."""
    GOLD2, WHITE = (255, 214, 90), (255, 250, 225)
    core_p = lambda f, x, y, w, h: WHITE + (255,) if 0 < x < w - 1 and 0 < y < h - 1 else GOLD2 + (255,)
    ray_p = lambda f, x, y, w, h: (WHITE if (x + y) % 3 == 0 else GOLD2) + (255,)
    t = Tex(64, 64)
    cubes = [t.cube([-3, -3, -3], [6, 6, 6], [0, 0], core_p, glow=core_p),
             t.cube([-1, 3, -1], [2, 9, 2], [0, 14], ray_p, glow=ray_p), t.cube([-1, -12, -1], [2, 9, 2], [10, 14], ray_p, glow=ray_p),
             t.cube([3, -1, -1], [9, 2, 2], [0, 28], ray_p, glow=ray_p), t.cube([-12, -1, -1], [9, 2, 2], [0, 34], ray_p, glow=ray_p),
             t.cube([-1, -1, 3], [2, 2, 6], [0, 40], ray_p, glow=ray_p), t.cube([-1, -1, -9], [2, 2, 6], [18, 40], ray_p, glow=ray_p)]
    beat = {'0.0': [1, 1, 1], '0.5': [1.25, 1.25, 1.25], '1.0': [1, 1, 1]}
    write('star_node', geo('star_node', 64, 64, [{'name': 'star', 'pivot': [0, 0, 0], 'cubes': cubes}]), t,
          {'shine': {'loop': True, 'animation_length': 4.0, 'bones': {'star': {'rotation': {'0.0': [0, 0, 0], '4.0': [0, 360, 0]}, 'scale': {'0.0': [1, 1, 1], '2.0': [1.25, 1.25, 1.25], '4.0': [1, 1, 1]}}}},
           'fall': {'loop': True, 'animation_length': 0.5, 'bones': {'star': {'rotation': {'0.0': [0, 0, 0], '0.5': [360, 360, 0]}}}}})


# ---- round two (2026-11-10): one new signature move per beast, each with its own prop -------------------------------------------------------------

class Pack(Tex):
    """A Tex that lays its cubes out itself (shelf packing), so a prop with many cubes needs no hand-placed UVs. `rot`/`pivot` turn a cube."""

    def __init__(self, w, h):
        super().__init__(w, h)
        self.cx, self.cy, self.row = 0, 0, 0

    def put(self, origin, size, paint, glow=None, rot=None, pivot=None, inflate=0.0):
        w, h, d = (int(math.ceil(v)) for v in size)
        fw, fh = 2 * (w + d), d + h
        if self.cx + fw > self.w:
            self.cx, self.cy, self.row = 0, self.cy + self.row, 0
        if self.cy + fh > self.h:
            raise ValueError('texture full')
        uv = [self.cx, self.cy]
        self.cx += fw
        self.row = max(self.row, fh)
        c = self.cube(origin, [w, h, d], uv, paint, inflate=inflate, glow=glow)
        c['size'] = [v if not float(v).is_integer() else int(v) for v in size]      # painted on the whole pixels, drawn at the true size
        if rot:
            c['rotation'] = list(rot)
            c['pivot'] = list(pivot if pivot else [origin[0] + size[0] / 2, origin[1], origin[2] + size[2] / 2])
        return c


def mottle(cols, seed, edge=0.8, scale=1):
    """A face-lit mottle over a few colours (the noise picks among them), its rim darkened."""
    rnd = random.Random(seed)
    n = [[rnd.random() for _ in range(64)] for _ in range(64)]

    def paint(f, x, y, w, h):
        v = n[(y // scale) % 64][(x // scale) % 64]
        c = cols[min(len(cols) - 1, int(v * len(cols)))]
        k = FACE_LIGHT[f] * (0.92 + 0.16 * n[(x * 7) % 64][(y * 3) % 64])
        if x == 0 or y == 0 or x == w - 1 or y == h - 1:
            k *= edge
        return shade(c, k)
    return paint


def solid(c):
    return lambda f, x, y, w, h: tuple(c[:3]) + (255,)


def bone(name, cubes, parent=None, pivot=(0, 0, 0)):
    b = {'name': name, 'pivot': list(pivot), 'cubes': cubes}
    if parent:
        b['parent'] = parent
    return b


def keys(fn, length, step=0.05):
    return {('%.2f' % (i * step)): [round(v, 3) for v in fn(i * step)] for i in range(int(round(length / step)) + 1)}


def grug_flare():
    """`grug_flare`: the Grugantuar's spotter flare: an orange and white striped canopy with four cords down to a steel canister whose red head burns.
    `drift` sways it under its canopy; the burning head flickers."""
    t = Pack(128, 128)
    OR, WH = (236, 112, 28), (236, 232, 222)
    stripe = lambda f, x, y, w, h: shade(OR if (x // 3) % 2 == 0 else WH, FACE_LIGHT[f] * (0.82 if y == h - 1 or x in (0, w - 1) else 1))
    canopy = [t.put([-9, 22, -9], [18, 2, 18], stripe), t.put([-7, 24, -7], [14, 2, 14], stripe), t.put([-4, 26, -4], [8, 1, 8], stripe)]
    cord = solid((70, 64, 58))
    cords = [t.put([sx * 7.5 - 0.5, 9, sz * 7.5 - 0.5], [1, 14, 1], cord, rot=[sz * -24, 0, sx * 24], pivot=[sx * 7.5, 22, sz * 7.5])
             for sx in (-1, 1) for sz in (-1, 1)]
    can = t.put([-2, 0, -2], [4, 9, 4], metal(STEEL, 41, rivets=False, bands=[(0, 1, DARK)]))
    fire = lambda f, x, y, w, h: (255, 60 + (x * 37 + y * 11) % 90, 30, 255)
    head = t.put([-2.5, -3, -2.5], [5, 3, 5], fire, glow=fire)
    sway = lambda s: [6 * math.sin(s * math.pi), 0, 8 * math.sin(s * math.pi * 0.7 + 1)]
    flick = lambda s: [1 + 0.25 * math.sin(s * 40) + 0.15 * math.sin(s * 23), 1 + 0.3 * abs(math.sin(s * 31)), 1 + 0.25 * math.sin(s * 37)]
    write('grug_flare', geo('grug_flare', 128, 128, [bone('flare', canopy + cords + [can], pivot=(0, 24, 0)), bone('burn', [head], 'flare', (0, -1, 0))]), t,
          {'drift': {'loop': True, 'animation_length': 4.0, 'bones': {'flare': {'rotation': keys(sway, 4.0, 0.1)}, 'burn': {'scale': keys(flick, 4.0)}}}})


def sculk_bell():
    """`sculk_bell`: the Grumpzilla's listener: a mound of sculk with soul-lit pores, a bone stalk ringed with ribs, and a bell mouth open to the sky
    with a cyan throat. `listen` turns it slowly, mouth hunting; `ring` shakes it and swells the mouth."""
    t = Pack(128, 128)
    SC, SC2, TEAL, BONE = (16, 38, 48), (8, 22, 30), (40, 220, 220), (214, 206, 176)
    pores = lambda f, x, y, w, h: TEAL + (255,) if (x * 5 + y * 3) % 11 == 0 and f == 'up' else None
    mound = [t.put([-7, 0, -7], [14, 3, 14], mottle([SC, SC2, SC, (20, 60, 70)], 51), glow=pores),
             t.put([-5, 3, -5], [10, 2, 10], mottle([SC, SC2, (20, 60, 70)], 52), glow=pores)]
    stalk = [t.put([-1.5, 5, -1.5], [3, 12, 3], mottle([BONE, (190, 180, 150), BONE], 53))]
    ribs = [t.put([-2.5, 7 + 3 * i, -2.5], [5, 1, 5], mottle([SC, SC2], 54 + i)) for i in range(3)]
    throat = lambda f, x, y, w, h: (TEAL + (255,)) if f == 'up' and 0 < x < w - 1 and 0 < y < h - 1 else shade(SC2, FACE_LIGHT[f])
    bellm = [t.put([-4, 17, -4], [8, 5, 8], throat, glow=lambda f, x, y, w, h: TEAL + (255,) if f == 'up' and 0 < x < w - 1 and 0 < y < h - 1 else None),
             t.put([-5, 21, -5], [10, 1, 10], lambda f, x, y, w, h: (0, 0, 0, 0) if f in ('up', 'down') and 0 < x < w - 1 and 0 < y < h - 1 else shade(SC, FACE_LIGHT[f]))]
    tend = [t.put([sx * 4, 3, -0.5], [1, 9, 1], solid(TEAL), glow=solid(TEAL), rot=[0, 0, sx * -28], pivot=[sx * 4.5, 3, 0]) for sx in (-1, 1)]
    write('sculk_bell', geo('sculk_bell', 128, 128, [bone('base', mound + stalk + ribs + tend), bone('bell', bellm, 'base', (0, 17, 0))]), t,
          {'listen': {'loop': True, 'animation_length': 6.0, 'bones': {'bell': {'rotation': keys(lambda s: [8 * math.sin(s * 1.05), 60 * math.sin(s * 0.52), 8 * math.cos(s * 1.05)], 6.0, 0.1)}}},
           'ring': {'loop': True, 'animation_length': 0.75, 'bones': {'bell': {'rotation': keys(lambda s: [14 * math.sin(s * 50) * (1 - s / 0.75), 0, 14 * math.cos(s * 47) * (1 - s / 0.75)], 0.75),
                                                                                 'scale': keys(lambda s: [1 + 0.4 * math.sin(s / 0.75 * math.pi)] * 3, 0.75)}}}})


def vissiyah_pyre():
    """`vissiyah_pyre`: what the Vissiyah spits down to drop her prey into: a crust of cooling lava cracked with glowing seams, and six obsidian stakes
    leaning out round it, their tips red hot. `rise` drives the stakes up out of the crust; `burn` beats the seams."""
    t = Pack(256, 128)
    CRUST, CRUST2, LAVA, OBS, OBS2 = (52, 30, 24), (34, 20, 18), (255, 120, 20), (26, 16, 40), (52, 30, 74)
    seams = lambda f, x, y, w, h: (255, 150 + (x * 13) % 80, 30, 255) if (abs((x - y) % 9) < 1 or abs((x + y) % 13) < 1) else None
    crust_p = lambda f, x, y, w, h: seams(f, x, y, w, h) or shade(CRUST if (x * 3 + y * 7) % 5 else CRUST2, FACE_LIGHT[f])
    base = [t.put([-14, 0, -14], [28, 1, 28], crust_p, glow=seams), t.put([-9, 1, -9], [18, 1, 18], crust_p, glow=seams)]
    stakes = []
    for i in range(6):
        an = math.pi * 2 * i / 6
        x, z = math.cos(an) * 11, math.sin(an) * 11
        tip = lambda f, x_, y, w, h: (255, 80 + 20 * y, 20, 255) if y < 3 or f == 'up' else None
        stakes.append(t.put([x - 1.5, 0, z - 1.5], [3, 16, 3], lambda f, x_, y, w, h, tip=tip: tip(f, x_, y, w, h) or shade(OBS if (x_ + y) % 4 else OBS2, FACE_LIGHT[f]),
                            glow=tip, rot=[math.sin(an) * 18, 0, -math.cos(an) * 18], pivot=[x, 0, z]))
        stakes.append(t.put([x - 1, 0, z - 1], [2, 6, 2], solid(OBS2), rot=[math.sin(an + 0.5) * 30, 0, -math.cos(an + 0.5) * 30], pivot=[x, 0, z]))
    rise = lambda s: [1, max(0.02, min(1.0, s / 0.5) * (1 + 0.2 * math.sin(min(1.0, s / 0.5) * math.pi))), 1]
    write('vissiyah_pyre', geo('vissiyah_pyre', 256, 128, [bone('crust', base), bone('stakes', stakes, 'crust')]), t,
          {'rise': {'loop': 'hold_on_last_frame', 'animation_length': 0.8, 'bones': {'stakes': {'scale': keys(rise, 0.8)}}},
           'burn': {'loop': True, 'animation_length': 1.0, 'bones': {'crust': {'scale': keys(lambda s: [1, 1 + 0.6 * math.sin(s * math.pi * 2) ** 2, 1], 1.0)}}}})


def oxuwar_claw():
    """`oxuwar_claw`: the Jet Oxuwar's grapple: a copper palm with a dark cable socket behind and three jointed talons, nose toward -z. `open` spreads
    the talons for flight; `shut` closes them on what they caught."""
    t = Pack(128, 64)
    CU, CU2, VERD = (196, 112, 70), (150, 80, 48), (80, 170, 140)
    cu = metal(CU, 61, bands=[(0, 1, CU2)])
    palm = [t.put([-3, -3, -2], [6, 6, 5], cu), t.put([-1, -1, 3], [2, 2, 5], solid((40, 36, 34))),
            t.put([-2, -2, -3], [4, 4, 1], lambda f, x, y, w, h: (120, 255, 230, 255), glow=lambda f, x, y, w, h: (120, 255, 230, 255))]
    bones_ = [bone('claw', palm)]
    for i in range(3):
        an = math.pi * 2 * i / 3 + math.pi / 2
        x, y = math.cos(an) * 2.5, math.sin(an) * 2.5
        name = 'talon_%d' % i
        seg1 = t.put([x - 1, y - 1, -9], [2, 2, 7], metal(CU, 62 + i, rivets=False, bands=[(0, 1, VERD)]))
        seg2 = t.put([x - 0.75, y - 0.75, -13], [1.5, 1.5, 4], solid(CU2), rot=[-math.sin(an) * -40, math.cos(an) * -40, 0], pivot=[x, y, -9])
        bones_.append(bone(name, [seg1, seg2], 'claw', (x, y, -2)))
    spread = lambda k: {('talon_%d' % i): {'rotation': {'0.0': [math.sin(math.pi * 2 * i / 3 + math.pi / 2) * -k, math.cos(math.pi * 2 * i / 3 + math.pi / 2) * k, 0]}} for i in range(3)}
    write('oxuwar_claw', geo('oxuwar_claw', 128, 64, bones_), t,
          {'open': {'loop': True, 'animation_length': 0.1, 'bones': spread(30)}, 'shut': {'loop': True, 'animation_length': 0.1, 'bones': spread(-14)}})


def kinghog_club():
    """`kinghog_club`: the club Kinghog tears out of the ground: a crimson stem trunk for a haft, a head of gilded blackstone bound with gold bands and
    studded with gold spikes; nose (the head) toward -z, gripped at its origin."""
    t = Pack(256, 128)
    STEM, STEM2, BS, BS2, GLD = (120, 28, 42), (84, 22, 54), (42, 36, 44), (28, 24, 30), (236, 186, 40)
    bark = lambda f, x, y, w, h: shade(STEM if (x + (y // 3)) % 3 else STEM2, FACE_LIGHT[f] * (0.85 if x in (0, w - 1) else 1))
    haft = [t.put([-2, -2, -22], [4, 4, 26], bark), t.put([-2.5, -2.5, 0], [5, 5, 3], solid((60, 40, 30)))]
    gilt = lambda f, x, y, w, h: shade(GLD if (x * 7 + y * 5) % 17 == 0 else (BS if (x + y) % 3 else BS2), FACE_LIGHT[f])
    head = [t.put([-5, -5, -34], [10, 10, 12], gilt), t.put([-5.5, -5.5, -31], [11, 11, 2], metal(GLD, 71, rivets=False)),
            t.put([-5.5, -5.5, -26], [11, 11, 2], metal(GLD, 72, rivets=False)), t.put([-4, -4, -36], [8, 8, 2], gilt)]
    spikes = [t.put([sx * 5 - 1 + (1 if sx > 0 else -1), sy * 5 - 1 + (1 if sy > 0 else -1), -30], [2, 2, 2], metal(GLD, 73, rivets=False), inflate=0.2) for sx in (-1, 1) for sy in (-1, 1)]
    spikes += [t.put([-1, 5, -33], [2, 3, 2], metal(GLD, 74, rivets=False)), t.put([-1, -8, -33], [2, 3, 2], metal(GLD, 75, rivets=False)),
               t.put([5, -1, -33], [3, 2, 2], metal(GLD, 76, rivets=False)), t.put([-8, -1, -33], [3, 2, 2], metal(GLD, 77, rivets=False))]
    write('kinghog_club', geo('kinghog_club', 256, 128, [bone('club', haft + head + spikes)]), t, {})


def dragan_cross():
    """`dragan_cross`: the scar the Dragan cuts where it means to fall: two long gashes crossed, black at the bottom and pink fire at the lips.
    `mark` beats it; `cut` throws the gashes open as the cuts run out along them."""
    t = Pack(256, 64)
    PINK, HOT = (255, 70, 190), (255, 200, 240)
    lip = lambda f, x, y, w, h: (HOT if (x + y) % 5 == 0 else PINK) + (255,) if f == 'up' and (y in (0, h - 1) or x in (0, w - 1)) else None
    gash = lambda f, x, y, w, h: lip(f, x, y, w, h) or ((20, 6, 18, 255) if f == 'up' else shade((60, 20, 50), FACE_LIGHT[f]))
    arms = [t.put([-22, 0, -2], [44, 1, 4], gash, glow=lip, rot=[0, 45, 0], pivot=[0, 0, 0]), t.put([-22, 0, -2], [44, 1, 4], gash, glow=lip, rot=[0, -45, 0], pivot=[0, 0, 0])]
    core = [t.put([-3, 0, -3], [6, 1, 6], solid(HOT), glow=solid(HOT), rot=[0, 45, 0], pivot=[0, 0, 0])]
    write('dragan_cross', geo('dragan_cross', 256, 64, [bone('cross', arms), bone('core', core, 'cross')]), t,
          {'mark': {'loop': True, 'animation_length': 0.5, 'bones': {'core': {'scale': keys(lambda s: [1 + 0.8 * math.sin(s * math.pi * 2) ** 2] * 3, 0.5)},
                                                                       'cross': {'scale': keys(lambda s: [1, 1 + 2 * math.sin(s * math.pi * 2) ** 2, 1], 0.5)}}},
           'cut': {'loop': 'hold_on_last_frame', 'animation_length': 0.4, 'bones': {'cross': {'scale': keys(lambda s: [1 + 0.5 * s / 0.4, 4 * (1 - s / 0.4) + 1, 1 + 0.5 * s / 0.4], 0.4)}}}})


def anglopine_maw():
    """`anglopine_maw`: the Anglopine's pit mouth, open in the sand: a sunken rim of sand round a black throat, two crescents of bone fangs, and the
    lure's own light hung low in the middle. `lurk` breathes; `snap` shuts the two jaws over the middle and opens them again."""
    t = Pack(256, 128)
    SAND, SAND2, BONE_, GUM = (219, 200, 150), (196, 176, 124), (236, 228, 200), (110, 30, 40)
    s = mottle([SAND, SAND2, SAND, (206, 186, 136)], 81)
    rim = [t.put([-16, 0, -16], [32, 2, 6], s), t.put([-16, 0, 10], [32, 2, 6], s), t.put([-16, 0, -10], [6, 2, 20], s), t.put([10, 0, -10], [6, 2, 20], s),
           t.put([-10, -2, -10], [20, 1, 20], lambda f, x, y, w, h: (8, 4, 6, 255))]
    LURE = (180, 255, 200)
    lure = [t.put([-1.5, 1, -1.5], [3, 3, 3], solid(LURE), glow=solid(LURE)), t.put([-0.5, 4, -0.5], [1, 4, 1], solid((90, 70, 50)))]
    jaws = []
    for name, sz in (('jaw_a', -1), ('jaw_b', 1)):
        gum = [t.put([-9, -1, sz * 9 - (2 if sz > 0 else 0)], [18, 3, 2], mottle([GUM, (80, 20, 30)], 82 + sz))]
        fangs = [t.put([-8 + 2.3 * i, 1, sz * 9 - (1.5 if sz > 0 else 0.5)], [1.5, 6 - abs(i - 3), 1.5], solid(BONE_), rot=[sz * 22, 0, 0], pivot=[-7 + 2.3 * i, 1, sz * 9])
                 for i in range(7)]
        jaws.append(bone(name, gum + fangs, 'rim', (0, 0, sz * 9)))
    snap = lambda sz: (lambda u: [sz * 70 * math.sin(min(1.0, u / 0.3) * math.pi / 2) * (1 if u < 0.6 else max(0.0, 1 - (u - 0.6) / 0.4)), 0, 0])
    write('anglopine_maw', geo('anglopine_maw', 256, 128, [bone('rim', rim), bone('lure', lure, 'rim', (0, 1, 0))] + jaws), t,
          {'lurk': {'loop': True, 'animation_length': 2.0, 'bones': {'jaw_a': {'rotation': keys(lambda u: [-6 * math.sin(u * math.pi), 0, 0], 2.0)},
                                                                       'jaw_b': {'rotation': keys(lambda u: [6 * math.sin(u * math.pi), 0, 0], 2.0)},
                                                                       'lure': {'position': keys(lambda u: [0, 1.5 * math.sin(u * math.pi), 0], 2.0)}}},
           'snap': {'loop': True, 'animation_length': 1.0, 'bones': {'jaw_a': {'rotation': keys(snap(1), 1.0)}, 'jaw_b': {'rotation': keys(snap(-1), 1.0)}}}})


def salmon_bubble():
    """`salmon_bubble`: one column of the Titanosalmon's bubble net: five rounded bubbles of pale water, white at the rim and lit inside, rising
    up the column and starting again at its foot (`rise`)."""
    t = Pack(128, 128)
    rim = (230, 250, 255)

    def bub(f, x, y, w, h):
        if x in (0, w - 1) or y in (0, h - 1):
            return rim + (255,)
        if x == 1 and y == 1:
            return (255, 255, 255, 255)
        return (120, 200, 230, 255)
    glow = lambda f, x, y, w, h: (150, 230, 255, 255) if 1 < x < w - 2 and 1 < y < h - 2 else None
    bones_ = [bone('column', [])]
    for i in range(5):
        s = 6 - (i % 3)
        c = [t.put([-s / 2, -s / 2, -s / 2], [s, s, s], bub, glow=glow), t.put([-s / 2 + 1, -s / 2 - 1, -s / 2 + 1], [s - 2, s + 2, s - 2], bub)]
        bones_.append(bone('b%d' % i, c, 'column', (0, 0, 0)))
    anim = {}
    for i in range(5):
        ph = i / 5
        anim['b%d' % i] = {'position': keys(lambda u, ph=ph: [2.5 * math.sin((u + ph) * 9), ((u / 2 + ph) % 1) * 40, 2.5 * math.cos((u + ph) * 7)], 2.0),
                           'scale': keys(lambda u, ph=ph: [0.6 + 0.6 * ((u / 2 + ph) % 1)] * 3, 2.0)}
    write('salmon_bubble', geo('salmon_bubble', 128, 128, bones_), t, {'rise': {'loop': True, 'animation_length': 2.0, 'bones': anim}})


def bramble():
    """`bramble`: a length of the Nostarion's hedge: woven cherry wood, thorns out of both faces, clusters of blossom on it. `grow` drives it up
    out of the ground with an overshoot; it then stirs (`stir`)."""
    t = Pack(256, 128)
    WOOD, WOOD2, PINK, PINK2, THORN = (92, 52, 52), (62, 34, 38), (246, 168, 206), (226, 120, 172), (200, 180, 150)
    weave = lambda f, x, y, w, h: shade(WOOD if ((x + y) // 2) % 2 == 0 or ((x - y) // 2) % 2 == 0 else WOOD2, FACE_LIGHT[f])
    body = [t.put([-12, 0, -3], [24, 14, 6], weave), t.put([-10, 14, -2], [20, 4, 4], weave), t.put([-6, 18, -1.5], [12, 3, 3], weave)]
    rnd = random.Random(91)
    thorns, blooms = [], []
    for i in range(14):
        x, y, side = rnd.uniform(-11, 10), rnd.uniform(1, 16), rnd.choice((-1, 1))
        thorns.append(t.put([x, y, side * 3 - (3 if side < 0 else 0)], [1, 1, 3], solid(THORN), rot=[0, rnd.uniform(-25, 25), 0], pivot=[x, y, side * 3]))
    for i in range(7):
        x, y, side = rnd.uniform(-11, 8), rnd.uniform(2, 17), rnd.choice((-1, 1))
        blooms.append(t.put([x, y, side * 3 - (1.5 if side > 0 else 1.5)], [3, 3, 3], mottle([PINK, PINK2, (255, 220, 236)], 92 + i, edge=0.9), inflate=0.3))
    grow = lambda u: [1, max(0.02, min(1.0, u / 0.45) * (1 + 0.18 * math.sin(min(1.0, u / 0.45) * math.pi))), 1]
    write('bramble', geo('bramble', 256, 128, [bone('hedge', body + thorns + blooms)]), t,
          {'grow': {'loop': 'hold_on_last_frame', 'animation_length': 0.6, 'bones': {'hedge': {'scale': keys(grow, 0.6)}}},
           'stir': {'loop': True, 'animation_length': 3.0, 'bones': {'hedge': {'rotation': keys(lambda u: [0, 0, 1.5 * math.sin(u * math.pi * 2 / 3)], 3.0, 0.1)}}}})


def earth_slab():
    """`earth_slab`: the ground the Anguirus heaves up: a two-block square of turf with dirt and stones under it and roots hanging below, hinged along
    its +z edge. `heave` throws it up on its hinge (to 105 degrees) and lets it fall back."""
    t = Pack(256, 256)
    GR, GR2, DIRT, DIRT2, STONE, ROOT = (96, 158, 64), (74, 128, 48), (122, 86, 58), (98, 68, 44), (128, 128, 128), (150, 116, 80)

    def turf(f, x, y, w, h):
        if f == 'up':
            return shade(GR if (x * 31 + y * 17) % 7 else GR2, 1.1)
        if f == 'down':
            return shade(DIRT2, 0.7)
        if y < 2:
            return shade(GR2, FACE_LIGHT[f])
        return shade(STONE if (x * 13 + y * 7) % 19 == 0 else (DIRT if (x + y * 3) % 4 else DIRT2), FACE_LIGHT[f])
    slab = [t.put([-16, -6, -32], [32, 6, 32], turf)]
    rnd = random.Random(101)
    roots = [t.put([rnd.uniform(-14, 13), -6 - (L := rnd.uniform(2, 6)), rnd.uniform(-30, -2)], [1, L, 1], solid(ROOT)) for _ in range(10)]
    heave = lambda u: [-105 * math.sin(min(1.0, u / 0.35) * math.pi / 2) if u < 0.9 else -105 * max(0.0, 1 - (u - 0.9) / 0.5) ** 2, 0, 0]
    write('earth_slab', geo('earth_slab', 256, 256, [bone('slab', slab + roots, pivot=(0, 0, 0))]), t,
          {'heave': {'loop': 'hold_on_last_frame', 'animation_length': 1.4, 'bones': {'slab': {'rotation': keys(heave, 1.4)}}}})


def hive_mound():
    """`hive_mound`: the Nectra's hive: a dome of comb in three tiers, its cells dark, its doors glowing with honey, honey running down its sides.
    `breathe` swells it as the drones stir inside; `burst` when a drone leaves."""
    t = Pack(256, 128)
    WAX, WAX2, DARK_, HONEY = (226, 168, 54), (186, 124, 30), (70, 40, 16), (255, 200, 60)

    def comb(f, x, y, w, h):
        cx, cy = x % 4, (y + (x // 4) * 2) % 4
        if f != 'down' and cx in (1, 2) and cy in (1, 2):
            return shade(DARK_, 1.0)
        return shade(WAX if (x + y) % 5 else WAX2, FACE_LIGHT[f])
    drip = lambda f, x, y, w, h: HONEY + (255,) if f in ('north', 'south', 'east', 'west') and x % 5 == 2 and y < (x * 7) % 5 + 2 else None
    tiers = [t.put([-10, 0, -10], [20, 6, 20], comb, glow=drip), t.put([-7, 6, -7], [14, 5, 14], comb, glow=drip), t.put([-4, 11, -4], [8, 3, 8], comb)]
    door = lambda f, x, y, w, h: HONEY + (255,)
    doors = [t.put([-2, 0, -10.5], [4, 4, 1], door, glow=door), t.put([-2, 0, 9.5], [4, 4, 1], door, glow=door), t.put([-1.5, 6, -7.5], [3, 3, 1], door, glow=door)]
    write('hive_mound', geo('hive_mound', 256, 128, [bone('mound', tiers + doors)]), t,
          {'breathe': {'loop': True, 'animation_length': 1.6, 'bones': {'mound': {'scale': keys(lambda u: [1 + 0.04 * math.sin(u / 1.6 * math.pi * 2), 1 + 0.07 * math.sin(u / 1.6 * math.pi * 2), 1 + 0.04 * math.sin(u / 1.6 * math.pi * 2)], 1.6)}}},
           'burst': {'loop': True, 'animation_length': 0.4, 'bones': {'mound': {'scale': keys(lambda u: [1 + 0.15 * math.sin(u / 0.4 * math.pi), 1 - 0.1 * math.sin(u / 0.4 * math.pi), 1 + 0.15 * math.sin(u / 0.4 * math.pi)], 0.4)}}}})


def doom_rune():
    """`doom_rune`: the hexer's doom: three square rings of violet light, one inside the other, and an eye between them. `count` spins each ring on
    its own axis and draws them in over three seconds; the eye opens wider as they close."""
    t = Pack(256, 64)
    VI, VI2, EYE = (190, 80, 255), (120, 30, 200), (255, 230, 255)
    lit = lambda f, x, y, w, h: (VI if (x + y) % 4 else VI2) + (255,)
    bones_ = []
    for i, r in enumerate((14, 10, 6)):
        cubes = [t.put([-r, -0.5, -r], [2 * r, 1, 1], lit, glow=lit), t.put([-r, -0.5, r - 1], [2 * r, 1, 1], lit, glow=lit),
                 t.put([-r, -0.5, -r + 1], [1, 1, 2 * r - 2], lit, glow=lit), t.put([r - 1, -0.5, -r + 1], [1, 1, 2 * r - 2], lit, glow=lit)]
        bones_.append(bone('ring%d' % i, cubes, 'rune', (0, 0, 0)))
    eye = [t.put([-2, -2, -2], [4, 4, 4], solid(EYE), glow=solid(EYE), rot=[45, 0, 45], pivot=[0, 0, 0])]
    bones_ = [bone('rune', [])] + bones_ + [bone('eye', eye, 'rune')]
    close = lambda u: max(0.15, 1 - 0.85 * u / 3)
    write('doom_rune', geo('doom_rune', 256, 64, bones_), t,
          {'count': {'loop': 'hold_on_last_frame', 'animation_length': 3.0, 'bones': {
              'ring0': {'rotation': keys(lambda u: [0, u * 120, 0], 3.0), 'scale': keys(lambda u: [close(u)] * 3, 3.0)},
              'ring1': {'rotation': keys(lambda u: [u * 160, 45, 0], 3.0), 'scale': keys(lambda u: [close(u) * 1.1] * 3, 3.0)},
              'ring2': {'rotation': keys(lambda u: [0, 0, u * 220], 3.0), 'scale': keys(lambda u: [close(u) * 1.2] * 3, 3.0)},
              'eye': {'scale': keys(lambda u: [1 + u * 0.5 + 0.2 * math.sin(u * 20)] * 3, 3.0)}}}})


def lucimus_planet():
    """`lucimus_planet`: one world of the Lucimus's orrery: a rounded indigo globe banded in gold with a bright pole, inside a flat ring of white-gold
    light. `orbit` turns the globe and tilts its ring."""
    t = Pack(256, 128)
    IND, IND2, GLD2, WHITE = (60, 50, 150), (40, 30, 110), (255, 210, 90), (255, 248, 220)
    band = lambda f, x, y, w, h: shade(GLD2 if f in ('north', 'south', 'east', 'west') and h // 2 - 1 <= y <= h // 2 else (IND if (x * 3 + y) % 5 else IND2), FACE_LIGHT[f])
    pole = lambda f, x, y, w, h: WHITE + (255,) if f == 'up' and 1 < x < w - 2 and 1 < y < h - 2 else None
    globe = [t.put([-5, -5, -5], [10, 10, 10], band, glow=pole), t.put([-6, -4, -4], [12, 8, 8], band), t.put([-4, -6, -4], [8, 12, 8], band, glow=pole), t.put([-4, -4, -6], [8, 8, 12], band)]
    ringp = lambda f, x, y, w, h: (0, 0, 0, 0) if f in ('up', 'down') and 2 < x < w - 3 and 2 < y < h - 3 else WHITE + (255,)
    ring = [t.put([-11, -0.5, -11], [22, 1, 22], ringp, glow=lambda f, x, y, w, h: None if f in ('up', 'down') and 2 < x < w - 3 and 2 < y < h - 3 else GLD2 + (255,))]
    write('lucimus_planet', geo('lucimus_planet', 256, 128, [bone('globe', globe), bone('ring', ring, pivot=(0, 0, 0))]), t,
          {'orbit': {'loop': True, 'animation_length': 4.0, 'bones': {'globe': {'rotation': keys(lambda u: [0, u * 90, 0], 4.0, 0.1)},
                                                                         'ring': {'rotation': keys(lambda u: [22 + 6 * math.sin(u * math.pi / 2), u * -45, 10], 4.0, 0.1)}}}})


def round_two():
    grug_flare()
    sculk_bell()
    vissiyah_pyre()
    oxuwar_claw()
    kinghog_club()
    dragan_cross()
    anglopine_maw()
    salmon_bubble()
    bramble()
    earth_slab()
    hive_mound()
    doom_rune()
    lucimus_planet()


def grug_slug():
    """`grug_slug`: a round of the Grugantuar's rails (0.206, in place of their beams): a steel dart 14 long with a hardened gold tip, two green sabot
    rings that glow with the rail's charge, four fletching vanes and a green-white tail of plasma. Flying it spins about its length (`fly`); it is
    drawn at 1.6 for the rail slugs and 3.2 for the rail cannon's single round."""
    t = Pack(64, 64)
    ring = lambda f, x, y, w, h: LIME + (255,)
    body = t.put([-1.5, -1.5, -6], [3, 3, 12], metal(STEEL, 51, rivets=False, bands=[(2, 3, DARK), (9, 10, DARK)]))
    tip = t.put([-1, -1, -9], [2, 2, 3], metal(GOLD, 52, rivets=False))
    point = t.put([-0.5, -0.5, -10.5], [1, 1, 1.5], metal(GOLD, 53, rivets=False))
    rings = [t.put([-2, -2, z], [4, 4, 1], ring, glow=ring) for z in (-4, 2)]
    vanes = [t.put([-0.5, -3, 4], [1, 6, 3], metal(DARK, 54, rivets=False)), t.put([-3, -0.5, 4], [6, 1, 3], metal(DARK, 55, rivets=False))]
    plasma = lambda f, x, y, w, h: (200, 255, 190, 255) if y < h * 0.4 or x in (0, w - 1) else (90, 255, 80, 255)
    trail = t.put([-1, -1, 6], [2, 2, 9], plasma, glow=plasma)
    bones = [bone('slug', [body, tip, point] + rings + vanes, pivot=(0, 0, 0)), bone('trail', [trail], 'slug', (0, 0, 6))]
    flick = lambda s: [1 + 0.2 * math.sin(s * 50), 1 + 0.2 * math.cos(s * 41), 0.8 + 0.5 * abs(math.sin(s * 37))]
    write('grug_slug', geo('grug_slug', 64, 64, bones), t,
          {'fly': {'loop': True, 'animation_length': 0.4, 'bones': {'slug': {'rotation': {'0.0': [0, 0, 0], '0.4': [0, 0, 360]}}, 'trail': {'scale': keys(flick, 0.4)}}}})


def caligan_saw():
    """`caligan_saw`: Caligan's thrown saw (0.206, its own, not the Dragan's): a notched steel disc 20 across with sixteen hooked teeth, its hub
    bound in grave bandage, a rust-red bloom on the teeth. `spin` turns it flat (it is thrown flat and runs on its edge in flight); `stuck` is still."""
    t = Pack(128, 128)
    RUST, BAND = (150, 70, 40), (196, 182, 150)
    disc = [t.put([-8, -0.5, -4], [16, 1, 8], metal(STEEL, 61, rivets=False)), t.put([-4, -0.5, -8], [8, 1, 16], metal(STEEL, 62, rivets=False)),
            t.put([-6.5, -0.5, -6.5], [13, 1, 13], metal(STEEL, 63, rivets=False, bands=[(0, 1, DARK), (12, 13, DARK)]))]
    tooth = metal(RUST, 64, rivets=False)
    teeth = [t.put([-1, -0.5, -10.5], [2, 1, 3], tooth, rot=[0, i * 22.5, 0], pivot=[0, 0, 0]) for i in range(16)]
    wrap = lambda f, x, y, w, h: shade(BAND if (x + 2 * y) % 5 else (150, 136, 108), FACE_LIGHT[f])
    hub = [t.put([-2.5, -1.5, -2.5], [5, 3, 5], wrap), t.put([-1, -2, -1], [2, 4, 2], metal(DARK, 65, rivets=False))]
    write('caligan_saw', geo('caligan_saw', 128, 128, [bone('saw', disc + teeth + hub, pivot=(0, 0, 0))]), t,
          {'spin': {'loop': True, 'animation_length': 0.25, 'bones': {'saw': {'rotation': {'0.0': [0, 0, 0], '0.25': [0, -360, 0]}}}},
           'stuck': {'loop': True, 'animation_length': 1.0, 'bones': {'saw': {'rotation': [0, 0, 0]}}}})


def round_five():
    grug_slug()
    caligan_saw()


WATER = [(12, 34, 78), (20, 58, 114), (30, 92, 152), (52, 134, 188), (98, 180, 220), (166, 224, 244), (228, 249, 252)]   # deep blue-violet to foam white


def tide_wall():
    """`tide_wall`: one panel of the Titanoserpant's Tide Cage (docs/beasts/CALAMITY_NEW_MOVES.md): a standing sheet of water four blocks wide and five tall on a
    churning foam foot, curved (its ends come forward) and leaning in over the top into a curling crest with a foam lip. Its face (-z) looks at the caged quarry.
    Three columns, each a chain: the sheet, the upper sheet pitched in, the crest pitched further, so `surge` can ripple along it. `rise` heaves it out of the ground
    with an overshoot; `surge` keeps it alive; `burst` throws the crest forward as it collapses."""
    t = Pack(256, 256)
    W = WATER

    def tone(i, f):
        return shade(W[max(0, min(len(W) - 1, i))], FACE_LIGHT[f])

    def sheet(top, bottom, seed, foam_rows=0):
        """A water face: tone from `top` (its top row) to `bottom`; long flow streaks running down (each column its own period and phase, the phase drifting
        smoothly across the face so the streaks read as one flowing sheet), wavy ripple troughs across, and a stepped foam band at the foot."""
        def paint(f, x, y, w, h):
            if f == 'down':
                return tone(bottom - 1, f)
            if f == 'up':      # seen from the cage when it leans in: foam clumps running across, not one flat lid
                c = math.sin(x * 0.7 + seed) + math.sin(y * 1.3 + x * 0.25)
                return tone(top - 1 + (c > -0.4) + (c > 1.0), f)
            u = y / max(1, h - 1)
            v = top + (bottom - top) * u
            i = int(math.floor(v + 0.5 + 0.09 * math.sin(x * 0.8 + seed)))     # where two tones meet the edge wanders a few rows column to column, not a hard line
            if f in ('east', 'west'):
                return tone(i - 1, f)
            if x % 3 != 2:      # every third column is bare: the streaks stand apart
                p = 13 + (x * 5 + seed) % 7
                L = 5 + (x * 3 + seed) % 5
                k = (y + (x * 11 + seed * 7)) % p
                if k < L:
                    i += 2 if k == 0 else 1      # a long light streak with a bright head where it surges up
            if foam_rows and y >= h - foam_rows - int(round(1.2 + math.sin(x * 0.9 + seed))):
                i = 5 + ((x + y) % 4 == 0)
            return tone(i, f)
        return paint

    def churn(f, x, y, w, h):
        v = math.sin(x * 0.5) + math.sin(y * 0.8 + x * 0.21) + 0.6 * math.sin(x * 0.17 + y * 0.3)
        return tone(5 + (v > 0.9) - (v < -1.1) - (f in ('down', 'east', 'west')), f)

    def lip(f, x, y, w, h):
        """The foam lip: a stepped spray edge along its top (taller tufts every few pixels), foam white at the tips down to light water at the root."""
        tuft = 1 + int(round(2.5 * abs(math.sin(x * 0.62 + 0.4)))) + (2 if x % 7 == 3 else 0)
        if y < h - tuft - 2:
            return (0, 0, 0, 0)
        return tone(6 if y < h - 3 else (5 if y < h - 1 else 4), 'north')

    # 0.2 (owner: too small and thin): five blocks tall and seven pixels thick, columns 18 wide, the crest a deep curl
    bones = [bone('wall', [t.put([-32, -2, -8], [64, 7, 16], churn), t.put([-37, -2, -6], [7, 5, 11], churn, rot=[0, -18, 0], pivot=[-31, 0, 0]),
                           t.put([30, -2, -6], [7, 5, 11], churn, rot=[0, 18, 0], pivot=[31, 0, 0])])]
    for n, (x0, yaw) in enumerate(((-27, 16), (-9, 0), (9, -16))):
        x1, wd = (x0 - 1, 20) if yaw == 0 else (x0, 18)      # the middle column a pixel wider each side: it covers the seams where the curve opens them
        piv = (-9 if x0 < -9 else (9 if x0 > -9 and yaw else 0), 0, -4)     # turned about the front edge: the faces stay joined where the cage sees them
        col = {'name': 'col%d' % n, 'parent': 'wall', 'pivot': list(piv), 'rotation': [0, yaw, 0],
               'cubes': [t.put([x1, 0, -4], [wd, 50, 7], sheet(3, 2, n * 3 + 1, foam_rows=3))]}
        up = {'name': 'up%d' % n, 'parent': col['name'], 'pivot': [0, 50, 0], 'rotation': [14, 0, 0],
              'cubes': [t.put([x1, 48, -4], [wd, 30, 7], sheet(4, 3, n * 3 + 2))]}
        crest = {'name': 'crest%d' % n, 'parent': up['name'], 'pivot': [0, 78, 0], 'rotation': [38, 0, 0],
                 'cubes': [t.put([x1, 76, -5], [wd, 10, 8], sheet(5, 4, n * 3 + 3)), t.put([x1, 83, -5.5], [wd, 10, 0], lip)]}
        bones += [col, up, crest]

    # Animation values are offsets from each bone's own rest rotation (GeckoLib adds them to it).
    def ease(u):
        u = max(0.0, min(1.0, u))
        return u * u * (3 - 2 * u)

    # rise (0.7 s): the wall surges up out of the ground crest first, the crest standing straight up as it breaks the surface, overshoots, then the crest curls over
    rise = {'wall': {'position': keys(lambda u: [0, -90 * (1 - ease(u / 0.42)) + 6 * math.sin(math.pi * min(1.0, max(0.0, (u - 0.3) / 0.4))), 0], 0.7)}}
    for n in range(3):
        rise['up%d' % n] = {'rotation': keys(lambda u, n=n: [-14 * (1 - ease((u - 0.25) / 0.3)), 0, 0], 0.7)}
        rise['crest%d' % n] = {'rotation': keys(lambda u, n=n: [-38 * (1 - ease((u - 0.3) / 0.3)) + 18 * math.sin(math.pi * min(1.0, max(0.0, (u - 0.45) / 0.25))), 0, 0], 0.7)}
    # surge (2.0 s loop): the wall churns: the upper sheet and crest roll in and out in a wave along the columns, the columns breathe, the whole wall heaves
    surge = {'wall': {'position': keys(lambda s: [0, 2.0 * math.sin(s * math.pi * 2), 0], 2.0, 0.1)}}
    for n in range(3):
        surge['up%d' % n] = {'rotation': keys(lambda s, n=n: [9 * math.sin(s * math.pi - n * 0.22), 0, 0], 2.0, 0.1)}
        surge['crest%d' % n] = {'rotation': keys(lambda s, n=n: [18 * math.sin(s * math.pi - n * 0.22 - 0.7), 0, 0], 2.0, 0.1)}     # the columns nearly in step: out of step they split apart
    # burst (0.7 s): it crashes in on the quarry: the whole wall topples inward, accelerating, the upper sheet and crest whip over it, then it smashes flat and spreads
    burst = {'wall': {'rotation': keys(lambda u: [72 * min(1.0, u / 0.38) ** 2, 0, 0], 0.7),
                      'scale': keys(lambda u: [1 + 0.35 * ease((u - 0.38) / 0.3), max(0.03, 1 - 0.95 * ease((u - 0.38) / 0.3)), 1 + 0.35 * ease((u - 0.38) / 0.3)], 0.7)}}
    for n in range(3):
        burst['up%d' % n] = {'rotation': keys(lambda u: [26 * ease(u / 0.35), 0, 0], 0.7)}
        burst['crest%d' % n] = {'rotation': keys(lambda u: [60 * ease(u / 0.3), 0, 0], 0.7)}
    write('tide_wall', geo('tide_wall', 256, 256, bones), t,
          {'rise': {'loop': 'hold_on_last_frame', 'animation_length': 0.7, 'bones': rise},
           'surge': {'loop': True, 'animation_length': 2.0, 'bones': surge},
           'burst': {'loop': 'hold_on_last_frame', 'animation_length': 0.7, 'bones': burst}})


if __name__ == '__main__':
    import sys
    if sys.argv[1:] == ['tide_wall']:
        tide_wall()
        sys.exit(0)
    if sys.argv[1:] == ['round_five']:
        round_five()
        sys.exit(0)
    round_two()
    lucimus_parts()
    hexer_parts()
    nectra_parts()
    nostarion_parts()
    anguirus_parts()
    salmon_parts()
    anglopine_parts()
    vissiyah_spine()
    oxuwar_parts()
    dragan_blades()
    blackstone_pillar()
    mortar_shell()
    grugantuar_piston()
