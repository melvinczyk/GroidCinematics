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


if __name__ == '__main__':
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
