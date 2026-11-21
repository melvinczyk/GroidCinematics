"""The Frozen keeper's added parts on Zaevorath's own geo (docs/delve/KEEPERS.md, pilot).

The base is Zaevorath's model and his skin as fitted to the Frozen Prison (textures/entity/dungeon_guardian/frozen.png). On top: an ice crown on the head and
horns, a hoar mane of icicles down the back of the neck, chest and body, and frozen chains hanging from the jaw. The parts are cubes added to his own bones
(so every clip carries them) with a small painted tile in the free right half of his atlas.

    python3 tools/keepers/frozen_parts.py <out_dir>        writes frozen.geo.json and frozen.png (the atlas with the tile)
    python3 tools/bb_variants.py host <out_dir>/frozen.geo.json <out_dir>/frozen.png <sheet.png>
"""
import copy
import json
import math
import os
import random
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', '..', 'src', 'main', 'resources', 'assets')
GEO = os.path.join(RES, 'traveloptics', 'geo', 'zaevorath.geo.json')
SKIN = os.path.join(RES, 'groidcinematics', 'textures', 'entity', 'dungeon_guardian', 'frozen.png')

# the tile atlas: three 32x32 tiles in the free right half of the 1024 atlas
TX, TY = 640, 0
TILES = {'ice': (TX, TY), 'crystal': (TX + 32, TY), 'iron': (TX + 64, TY)}
SPRITES = {'icicle': (TX, TY + 32), 'shard': (TX + 32, TY + 32)}      # 16x32 pointed cards, tip at the top
SW, SH = 16, 32
TILE = 32

# calm ramps, hue-shifted: shadow toward blue-violet, light toward cyan-white
ICE = ['#33466a', '#46618c', '#5f82ad', '#84a9c9', '#add0e2', '#d6ecf4']
CRYSTAL = ['#2f4f86', '#3f72b0', '#58a0d2', '#8cd0ea', '#c9f0f8', '#f4fdff']
IRON = ['#1a1e26', '#272d38', '#363e4c', '#4b5666', '#66758a']


def rgb(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def paint_tile(img, name, ramp, rnd):
    ox, oy = TILES[name]
    n = len(ramp)
    for y in range(TILE):
        for x in range(TILE):
            # light from the upper left: broad diagonal bands, facets as stepped lines, never speckle
            d = (x + y) / (2.0 * TILE)
            t = 0.25 + 0.55 * (1 - d)
            band = int(t * (n - 1) + 0.5)
            if (x - y) % 11 == 0 and name != 'iron':
                band = min(n - 1, band + 1)                       # a facet edge, one tone up
            if (x * 3 + y * 2) % 29 == 0:
                band = max(0, band - 1)                           # a seam, one tone down
            if name == 'iron' and (x // 8 + y // 8) % 2:
                band = max(0, band - 1)                           # riveted plate squares
            img.putpixel((ox + x, oy + y), rgb(ramp[max(0, min(n - 1, band))]))


def paint_sprite(img, name, ramp):
    ox, oy = SPRITES[name]
    n = len(ramp)
    for y in range(SH):
        half = max(0.5, 7.5 * (y / (SH - 1.0)) ** 0.85)          # a point at the top, widening evenly to the root
        for x in range(SW):
            dx = x - 7.5
            if abs(dx) > half:
                continue
            side = dx / half                                       # -1 lit left edge .. +1 shadow right edge
            t = 0.78 - 0.42 * (side + 1) / 2 - 0.12 * (y / SH)
            if abs(abs(dx) - half) < 1.0:
                t -= 0.12                                          # a darker rim
            if abs(dx) < 0.6:
                t += 0.14                                          # a bright ridge down the middle
            img.putpixel((ox + x, oy + y), rgb(ramp[max(0, min(n - 1, int(t * (n - 1) + 0.5)))]))


def card_faces(name, axis):
    ox, oy = SPRITES[name]
    u = {'uv': [ox, oy], 'uv_size': [SW, SH]}
    return {f: dict(u, uv=list(u['uv'])) for f in (('north', 'south') if axis == 'z' else ('east', 'west'))}


def faces(tile):
    ox, oy = TILES[tile]
    u = {'uv': [ox, oy], 'uv_size': [TILE, TILE]}
    return {f: dict(u, uv=list(u['uv'])) for f in ('north', 'east', 'south', 'west', 'up', 'down')}


def cube(origin, size, tile='ice', pivot=None, rot=None):
    c = {'origin': list(origin), 'size': list(size), 'uv': faces(tile)}
    if rot:
        c['pivot'] = list(pivot if pivot else [origin[0] + size[0] / 2, origin[1] + size[1] / 2, origin[2] + size[2] / 2])
        c['rotation'] = list(rot)
    return c


def spike_old(base, height, width, lean, tile='crystal'):
    """A tapering spike as three stacked, narrowing cubes leaning by `lean` (degrees about x then z): base is the centre of its root."""
    out = []
    bx, by, bz = base
    h = height / 3.0
    for k, f in enumerate((1.0, 0.62, 0.3)):
        w = max(1, round(width * f))
        out.append(cube([bx - w / 2, by + k * h * 0.92, bz - w / 2], [w, round(h) + 1, w], tile,
                        pivot=[bx, by, bz], rot=[lean[0], 0, lean[1]]))
    return out


def spike(base, height, width, lean, tile='shard'):
    """A pointed card pair (crossed planes, tip up), root centred on `base`, leaning by `lean` degrees about x and z."""
    bx, by, bz = base
    w = float(width)
    zc = {'origin': [bx - w / 2, by, bz], 'size': [w, float(height), 0], 'uv': card_faces(tile, 'z'),
          'pivot': [bx, by, bz], 'rotation': [lean[0], 0, lean[1]]}
    xc = {'origin': [bx, by, bz - w / 2], 'size': [0, float(height), w], 'uv': card_faces(tile, 'x'),
          'pivot': [bx, by, bz], 'rotation': [lean[0], 0, lean[1]]}
    return [zc, xc]


def build(out_dir):
    g = json.load(open(GEO))
    geo = g['minecraft:geometry'][0]
    bones = {b['name']: b for b in geo['bones']}
    rnd = random.Random(7)

    def add(bone, cubes):
        bones[bone].setdefault('cubes', []).extend(cubes)

    # --- the ice crown: five crystals on the head's top, a crystal growing along each horn
    for i, (x, z, hgt, lx, lz) in enumerate([(13, -38, 40, -10, 0), (7, -32, 30, -8, 16), (19, -32, 30, -8, -16), (3, -24, 24, 4, 24), (23, -24, 24, 4, -24)]):
        add('Head', spike([x, 170.5, z], hgt, 12 if i == 0 else 10, (lx, lz), 'shard'))
    for bone, sign in (('hornRight', -1), ('hornLeft', 1)):
        for k in range(3):
            x = 7 - 21 * 0 if False else (-6.5 if sign < 0 else 32.5)
            add(bone, spike([x, 176.5, -4 + 14 * k], 26 - 4 * k, 9, (-14, sign * 22), 'shard'))

    # --- the hoar mane: icicles down the back (+z) of neck, chest and body, long at the shoulders, shorter below
    rows = [('Neck', 21.5, 138, 34, 3), ('Neck', 21.5, 152, 26, 2),
            ('Chest', 50, 112, 46, 3), ('Chest', 50, 132, 40, 3), ('Chest', 50, 148, 30, 2),
            ('Midbody', 40, 80, 38, 3), ('Midbody', 40, 100, 40, 3),
            ('Bodymidlast', 14, 46, 30, 3), ('Bodymidlast', 14, 62, 32, 3)]
    for bone, zback, y, h, n in rows:
        xs = {2: (9, 17), 3: (3, 13, 23)}[n]
        for x in xs:
            add(bone, spike([x + rnd.uniform(-1, 1), y, zback], h + rnd.randint(-3, 4), 12, (rnd.uniform(-58, -40), rnd.uniform(-6, 6)), 'icicle'))

    # --- chains from the jaw: links alternate their turn, an ice block at the end
    for x in (1, 25):
        y = 135.0
        for k in range(7):
            flat = k % 2 == 0
            add('Jaw', [cube([x - (2 if flat else 1), y - 8, -22 - (1 if flat else 2)], [4 if flat else 2, 8, 2 if flat else 4], 'iron')])
            y -= 7
        add('Jaw', [cube([x - 6, y - 14, -28], [12, 15, 12], 'ice', pivot=[x, y, -22], rot=[0, 20, 8])] + spike([x, y - 14, -22], -22, 10, (0, 0), 'shard'))

    os.makedirs(out_dir, exist_ok=True)
    json.dump(g, open(os.path.join(out_dir, 'frozen.geo.json'), 'w'))
    img = Image.open(SKIN).convert('RGBA')
    paint_tile(img, 'ice', ICE, rnd)
    paint_tile(img, 'crystal', CRYSTAL, rnd)
    paint_tile(img, 'iron', IRON, rnd)
    paint_sprite(img, 'icicle', ICE)
    paint_sprite(img, 'shard', CRYSTAL)
    img.save(os.path.join(out_dir, 'frozen.png'))
    print('cubes added:', sum(len(b.get('cubes', [])) for b in bones.values()) - 0)


if __name__ == '__main__':
    build(sys.argv[1] if len(sys.argv) > 1 else '/tmp/keepers')
