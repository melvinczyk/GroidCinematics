#!/usr/bin/env python3
"""The dragon's flat cubes (a zero width, height or depth: the wing membranes, the dorsal fins) have two faces on the same plane but the
texture paints only one. Drawn with culling, the unpainted side is invisible; drawn without, its back is the front's mirror image and the
wing looks flipped from below. This copies each painted face onto the empty one, flipped the way Minecraft's box UV needs
(up/down: top-bottom; front/back and west/east: left-right), so the dragon can be drawn with culling and look right from both sides.

  python tools/dragon_flat_faces.py [texture.png ...]       default: body.png and awake.png
"""
import os
import re
import sys

from PIL import Image, ImageOps

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODEL = os.path.join(ROOT, 'GroidWorld/src/main/java/com/groid/cinematics/dragon/client/model/DragonModel.java')
TEXDIR = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/textures/entity/end_dragon')
CUBE = re.compile(r'texOffs\((\d+), (\d+)\)\.addBox\((-?[\d.]+)F, (-?[\d.]+)F, (-?[\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F')


def pairs():
    out = []
    for u, v, _x, _y, _z, w, h, d in CUBE.findall(open(MODEL).read()):
        u, v, w, h, d = int(u), int(v), int(float(w)), int(float(h)), int(float(d))
        if h == 0:
            out.append(((u + d, v, w, d), (u + d + w, v, w, d), 'v'))
        elif d == 0:
            out.append(((u, v, w, h), (u + w, v, w, h), 'h'))
        elif w == 0:
            out.append(((u, v + d, d, h), (u + d, v + d, d, h), 'h'))
    return out


def filled(im, r):
    x, y, w, h = r
    return im.crop((x, y, x + w, y + h)).getchannel('A').getbbox() is not None


def main(paths):
    for path in paths:
        im = Image.open(path).convert('RGBA')
        n = 0
        for a, b, axis in pairs():
            fa, fb = filled(im, a), filled(im, b)
            if fa == fb:
                continue
            src, dst = (a, b) if fa else (b, a)
            tile = im.crop((src[0], src[1], src[0] + src[2], src[1] + src[3]))
            tile = ImageOps.flip(tile) if axis == 'v' else ImageOps.mirror(tile)
            im.paste(tile, (dst[0], dst[1]))
            n += 1
        im.save(path)
        print(path, n, 'faces copied')


if __name__ == '__main__':
    main(sys.argv[1:] or [os.path.join(TEXDIR, f) for f in ('body.png', 'awake.png')])
