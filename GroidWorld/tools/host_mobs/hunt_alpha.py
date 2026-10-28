#!/usr/bin/env python3
"""The Hunt Alpha's skin: the Annihilation Pursuer's own texture (read from libs/legendarymonsters-*.jar) with its cream bone plating eased
into the mod's pale glow green, the light of every texel kept, nothing else touched. Writes
src/main/resources/assets/groidcinematics/textures/entity/hunt/hunt_alpha.png.

  python tools/host_mobs/hunt_alpha.py
"""
import colorsys
import glob
import io
import os
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TEX = 'assets/legendary_monsters/textures/entity/flameborn/annihilation_pursuer/annihilation_pursuer.png'
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'textures', 'entity', 'hunt', 'hunt_alpha.png')


def main():
    jar = sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'legendarymonsters-*.jar')))[-1]
    with zipfile.ZipFile(jar) as z:
        im = Image.open(io.BytesIO(z.read(TEX))).convert('RGBA')
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            if r > b + 25 and r >= g - 10 and l > 0.45:            # the bone plating
                px[x, y] = tuple(int(c * 255) for c in colorsys.hls_to_rgb(0.33, l * 0.92, 0.32)) + (a,)
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)


if __name__ == '__main__':
    main()
