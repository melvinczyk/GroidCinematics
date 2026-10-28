#!/usr/bin/env python3
"""Generates the boss weapons' models: each boss's own weapon, lifted out of the boss's model, so the one a player holds is his.

  python tools/gen_weapons.py helvar|roaring|all

Writes (under GroidWorld/src/main/resources/assets/groidcinematics/):
  helvar   geo/weapon/helvar_sword.geo.json + animations/weapon/empty.animation.json: the sword bones of Helvar's own model
           (Block Factory's Bosses' knight_boss.geo.json), cubes untouched, moved so the grip sits at the origin and the blade
           runs up +Y. Drawn with his own textures (normal / phase 2 for the soul form) straight from the mod: nothing copied.
  roaring  textures/item/weapon/roaring_blade[_glow].png: the curved blade the Knight holds (the Weapom plane of the Roaring
           Knight's model, a 30x23 patch of its texture), on a 32x32 canvas, handle bottom-left, for an item/handheld model.

Boss models and textures are read from the pack jars in libs/ (compile-only, gitignored), as gen_armor.py does.
"""
import io
import json
import math
import os
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
LIBS = os.path.join(ROOT, '..', 'libs')


def jar(prefix):
    jars = sorted(f for f in os.listdir(LIBS) if f.startswith(prefix) and f.endswith('.jar'))
    if not jars:
        raise SystemExit(f'missing libs/{prefix}*.jar (copy it from the pack)')
    return zipfile.ZipFile(os.path.join(LIBS, jars[-1]))


def write_json(rel, data):
    path = os.path.join(RES, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', newline='\n') as f:
        json.dump(data, f, indent=1)
        f.write('\n')
    print('wrote', rel)


# ---------------------------------------------------------------- Helvar
# His sword hangs off his right forearm: arm_R > sword (the grip, rotated so the blade points away from the hand) > sword6 (the cubes).
HELVAR_GRIP = (-27, 41, 91 + 13)   # his fist closes on the middle of the handle (the sword bone's pivot, 91, is its butt end)


def rot(v, deg):
    """Bedrock bone rotation (x, then y, then z, degrees) applied to a vector, the way GeckoLib applies a bone's rotation."""
    x, y, z = v
    rx, ry, rz = (math.radians(a) for a in deg)
    # GeckoLib: rotZ, then rotY, then rotX on the pose stack = the vector rotated by X first? It builds Rz*Ry*Rx, applied to v: Rx first
    y, z = y * math.cos(rx) - z * math.sin(rx), y * math.sin(rx) + z * math.cos(rx)
    x, z = x * math.cos(ry) + z * math.sin(ry), -x * math.sin(ry) + z * math.cos(ry)
    x, y = x * math.cos(rz) - y * math.sin(rz), x * math.sin(rz) + y * math.cos(rz)
    return x, y, z


def helvar():
    z = jar('block_factorys_bosses')
    geo = json.loads(z.read('assets/block_factorys_bosses/geo/entity/knight_boss.geo.json'))['minecraft:geometry'][0]
    bones = {b['name']: b for b in geo['bones']}
    sword, cubes = bones['sword'], bones['sword6']
    gx, gy, gz = HELVAR_GRIP

    def shift(p):
        return [round(p[0] - gx, 4), round(p[1] - gy, 4), round(p[2] - gz, 4)]

    out_cubes = []
    for c in cubes['cubes']:
        c = json.loads(json.dumps(c))
        c['origin'] = shift(c['origin'])
        if 'pivot' in c:
            c['pivot'] = shift(c['pivot'])
        out_cubes.append(c)
    data = {
        'format_version': '1.12.0',
        'minecraft:geometry': [{
            'description': {
                'identifier': 'geometry.helvar_sword',
                'texture_width': geo['description']['texture_width'],
                'texture_height': geo['description']['texture_height'],
                'visible_bounds_width': 8, 'visible_bounds_height': 8, 'visible_bounds_offset': [0, 2, 0]},
            'bones': [
                # the grip at the origin; his sword bone's own rotation turns the blade out of the fist as he holds it
                {'name': 'grip', 'pivot': [0, 0, 0], 'rotation': sword.get('rotation', [0, 0, 0])},
                {'name': 'blade', 'parent': 'grip', 'pivot': shift(cubes['pivot']), 'cubes': out_cubes},
            ]}]}
    write_json('geo/weapon/helvar_sword.geo.json', data)
    write_json('animations/weapon/empty.animation.json', {'format_version': '1.8.0', 'animations': {}})


# ---------------------------------------------------------------- Roaring Knight
def roaring():
    z = jar('roaring')

    def patch(path):
        tex = Image.open(io.BytesIO(z.read(path))).convert('RGBA')
        img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
        img.paste(tex.crop((0, 23, 30, 46)), (1, 5))   # the Weapom plane's east face: handle bottom-left, the curve up to the right
        return img

    folder = os.path.join(RES, 'textures', 'item', 'weapon')
    os.makedirs(folder, exist_ok=True)
    patch('assets/roaring/textures/entities/roaring_knight.png').save(os.path.join(folder, 'roaring_blade.png'))
    glow = patch('assets/roaring/textures/entities/roaring_knight_glow.png')
    if glow.getbbox():
        glow.save(os.path.join(folder, 'roaring_blade_glow.png'))
    print('wrote textures/item/weapon/roaring_blade*.png')


if __name__ == '__main__':
    what = sys.argv[1] if len(sys.argv) > 1 else 'all'
    for name, fn in (('helvar', helvar), ('roaring', roaring)):
        if what in (name, 'all'):
            fn()
