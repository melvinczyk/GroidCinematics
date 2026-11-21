#!/usr/bin/env python3
"""The Hunt Alpha's skins: an albino Annihilation Pursuer. Its own texture (read from libs/legendarymonsters-*.jar) drained of colour and lifted
to bone white, each texel's light kept as soft shading (the darkest hollows take a faint flesh pink), and its eyes, wherever its glow texture
lights them, turned blood red. The glow texture is turned red the same way. The skin also carries the flat swatches the Alpha's added
head hardware (lens housings, brow visor, cheek vents, jaw clamps, rear fins, neck collar) is box-UV mapped onto. Writes, in
src/main/resources/assets/groidcinematics/textures/entity/hunt/, hunt_alpha.png and hunt_alpha_glow.png.

  python tools/host_mobs/hunt_alpha.py
"""
import colorsys
import glob
import io
import os
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DIR = 'assets/legendary_monsters/textures/entity/flameborn/annihilation_pursuer/'
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'textures', 'entity', 'hunt')

WHITE_FLOOR, WHITE_SPAN = 0.72, 0.26      # body lightness: 0.72 in the darkest hollow, 0.98 on the brightest plate
PINK_HUE, PINK_SAT = 0.98, 0.06           # the faintest flesh in the shadows, fading out toward the light
RED_HUE = 0.0
# The add-on parts' flat colours, painted into rows the Pursuer's own model never uses (its boxes end by y=170): name -> (u, v, w, h) texels.
SWATCH_BONE, SWATCH_SHADE = (0, 184, 48, 40), (50, 184, 48, 40)
BONE_RGB, SHADE_RGB = (0xe8, 0xe4, 0xe0), (0xb9, 0xb2, 0xad)


def albino(r, g, b):
    _, l, _ = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    nl = WHITE_FLOOR + WHITE_SPAN * l ** 0.8
    return colorsys.hls_to_rgb(PINK_HUE, nl, PINK_SAT * (1 - l))


def red(r, g, b):
    _, l, _ = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
    return colorsys.hls_to_rgb(RED_HUE, 0.22 + 0.4 * l, 0.95)


def rgb(c, a):
    return tuple(int(round(v * 255)) for v in c) + (a,)


def main():
    jar = sorted(glob.glob(os.path.join(ROOT, '..', 'libs', 'legendarymonsters-*.jar')))[-1]
    with zipfile.ZipFile(jar) as z:
        skin = Image.open(io.BytesIO(z.read(DIR + 'annihilation_pursuer.png'))).convert('RGBA')
        glow = Image.open(io.BytesIO(z.read(DIR + 'annihilation_pursuer_glow.png'))).convert('RGBA')
    sp, gp = skin.load(), glow.load()
    for y in range(skin.height):
        for x in range(skin.width):
            r, g, b, a = sp[x, y]
            if a == 0:
                continue
            sp[x, y] = rgb(red(r, g, b) if gp[x, y][3] > 0 else albino(r, g, b), a)
    for (u, v, w, h), c in ((SWATCH_BONE, BONE_RGB), (SWATCH_SHADE, SHADE_RGB)):
        for y in range(v, v + h):
            for x in range(u, u + w):
                assert sp[x, y][3] == 0, 'swatch region is used by the model'
                sp[x, y] = c + (255,)
    for y in range(glow.height):
        for x in range(glow.width):
            r, g, b, a = gp[x, y]
            if a > 0:
                gp[x, y] = rgb(red(r, g, b), a)
    os.makedirs(OUT, exist_ok=True)
    for im, name in ((skin, 'hunt_alpha.png'), (glow, 'hunt_alpha_glow.png')):
        im.save(os.path.join(OUT, name))
        print(os.path.join(OUT, name))


if __name__ == '__main__':
    main()
