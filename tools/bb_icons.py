#!/usr/bin/env python3
"""A set's item icons rendered from the set itself: each piece's bones of geo/armor/<set>.geo.json drawn in Blockbench (MCP plugin on
:3000) with the set's own texture and glow, cropped and shrunk to 16x16 with a dark outline. Nothing is painted.

  python tools/bb_icons.py <set> [<set> ...]

Writes textures/item/<set>_<piece>.png and models/item/<set>_<piece>.json.
"""
import json
import os
import sys

from PIL import Image

import bb_armor
import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics')
# the armor bones each piece shows (GeoArmorRenderer's slots), and the camera that suits it
PIECES = {'helmet': (['armorHead'], (30, 32, -60), 29),
          'chestplate': (['armorBody', 'armorRightArm', 'armorLeftArm'], (10, 22, -60), 18),
          'leggings': (['armorRightLeg', 'armorLeftLeg', 'armorTail'], (35, 12, -60), 7),
          'boots': (['armorRightBoot', 'armorLeftBoot'], (15, 14, -50), 2)}


def piece_geo(geo, keep):
    """The geometry with only the piece's bones (and everything under them) left with cubes; the chestplate leaves out the tail."""
    g = json.loads(json.dumps(geo))
    bones = g['minecraft:geometry'][0]['bones']
    by = {b['name']: b for b in bones}

    def under(b):
        while b:
            if b['name'] == 'armorTail' and 'armorTail' not in keep:
                return False
            if b['name'] in keep:
                return True
            b = by.get(b.get('parent'))
        return False
    for b in bones:
        if not under(b):
            b.pop('cubes', None)
    return g


def shrink(im):
    box = im.getbbox()
    im = im.crop(box)
    k = 14 / max(im.size)
    im = im.resize((max(1, round(im.size[0] * k)), max(1, round(im.size[1] * k))), Image.BOX)
    out = Image.new('RGBA', (16, 16))
    out.paste(im, ((16 - im.size[0]) // 2, (16 - im.size[1]) // 2))
    px = out.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 110 else (0, 0, 0, 0)
    edge = out.copy()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3]
                                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.putpixel((x, y), (14, 12, 8, 255))
    return edge


def icons(name):
    geo = json.load(open(f'{RES}/geo/armor/{name}.geo.json'))
    tex = f'{RES}/textures/models/armor/{name}.png'.replace(chr(92), '/')
    for piece, (keep, cam, mid) in PIECES.items():
        path = os.path.join(bb_armor.TMP, f'{name}_{piece}.geo.json').replace(chr(92), '/')
        json.dump(piece_geo(geo, keep), open(path, 'w'))
        bb_armor.open_model(path, tex)
        bb_armor.view('icon', 400, 400)
        im = bb_armor.shot('icon', list(cam), [0, mid, 0])
        out = shrink(im)
        out.save(f'{RES}/textures/item/{name}_{piece}.png')
        json.dump({'parent': 'item/generated', 'textures': {'layer0': f'groidcinematics:item/{name}_{piece}'}},
                  open(f'{RES}/models/item/{name}_{piece}.json', 'w'), indent=2)
        print(name, piece)


if __name__ == '__main__':
    for n in sys.argv[1:]:
        icons(n)
