#!/usr/bin/env python3
"""The Soul Great Sword's Fractured Omen form: the Paladin's own blade (Legendary Monsters' soul_great_sword_3d) with its blue souls turned
red, as his second phase burns them, and the faces lit full bright.

  python tools/gen_paladin_blade.py

Writes (under GroidWorld/src/main/resources/assets/groidcinematics/):
  textures/item/weapon/soul_great_sword_omen.png(.mcmeta)   the mod's own animated texture, blues turned to reds
  models/item/weapon/soul_great_sword_omen.json             the mod's own 3D model on it, every face emissive
  models/item/weapon/soul_great_sword.json                  the steel-and-blue form: the mod's own model, as it is
Read from libs/legendarymonsters-*.jar (compile-only, gitignored), as gen_weapons.py does.
"""
import colorsys
import glob
import json
import os
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
JAR = sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'legendarymonsters-*.jar')))[-1]


def redden(img):
    img = img.convert('RGBA')
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if s > 0.15 and 0.38 <= h <= 0.78:      # cyan to violet-blue: the souls
                h = (h + 0.5) % 1.0
                s = min(1.0, s * 1.15)
            r, g, b = (round(c * 255) for c in colorsys.hsv_to_rgb(h, s, v))
            px[x, y] = (r, g, b, a)
    return img


def write(rel, data, mode='w'):
    path = os.path.join(RES, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, mode) as f:
        f.write(data)
    print('wrote', rel)


def main():
    z = zipfile.ZipFile(JAR)
    base = 'assets/legendary_monsters/'
    tex = Image.open(__import__('io').BytesIO(z.read(base + 'textures/item/soul_great_sword_3d.png')))
    out = os.path.join(RES, 'textures/item/weapon')
    os.makedirs(out, exist_ok=True)
    redden(tex).save(os.path.join(out, 'soul_great_sword_omen.png'))
    write('textures/item/weapon/soul_great_sword_omen.png.mcmeta', z.read(base + 'textures/item/soul_great_sword_3d.png.mcmeta').decode())
    model = json.loads(z.read(base + 'models/item/soul_great_sword_3d.json'))
    model.pop('overrides', None)
    model['textures'] = {'3': 'groidcinematics:item/weapon/soul_great_sword_omen', 'particle': 'groidcinematics:item/weapon/soul_great_sword_omen'}
    for el in model['elements']:
        for face in el['faces'].values():
            face['light_emission'] = 15
            face['forge_data'] = {'block_light': 15, 'sky_light': 15}
    write('models/item/weapon/soul_great_sword_omen.json', json.dumps(model, indent=1) + '\n')
    write('models/item/weapon/soul_great_sword.json', json.dumps({'parent': 'legendary_monsters:item/soul_great_sword_3d'}, indent=1) + '\n')


if __name__ == '__main__':
    main()
