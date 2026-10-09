#!/usr/bin/env python3
"""Helvar's reskins: other mods' (and the game's) undead, their own models and animations, in his colours.

  python tools/host_mobs/reskins.py            # writes textures/entity/host/<name>.png and <name>_glow.png

* soul_zombie          vanilla Zombie: its flesh turned to soul sand (Jaden's Nether Expansion's browns), cracked with soul light
* mutant_soul_zombie   Mutant Monsters' Mutant Zombie, the same
* mutant_soul_skeleton Mutant Monsters' Mutant Skeleton in the castle's soul-bleached bone, soul light in its seams
* charred_knight       Legendary Monsters' Beheaded Knight: a Builder warrior Helvar took to the Nether and burned black (charred
                       plate with a cold edge, his teal for its red cloth)
* charred_revenant     Legendary Monsters' Resurrected Knight, the same

Recolouring keeps each texture's own painting: every pixel is classed and its brightness mapped onto a ramp. Needs the pack jars in
libs/ (Mutant Monsters, Legendary Monsters) and the game's client-extra jar (ForgeGradle cache).
"""
import colorsys
import glob
import io
import os
import zipfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics', 'textures', 'entity', 'host')
MC = os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar')

SOULSAND = [(40, 28, 22), (62, 45, 36), (86, 64, 51), (110, 84, 67), (136, 108, 86)]
CHAR = [(10, 10, 12), (20, 20, 24), (32, 33, 38), (50, 54, 60), (84, 96, 102)]
TEAL = [(10, 30, 32), (18, 48, 50), (28, 72, 70), (44, 104, 96), (72, 140, 128)]
SOUL = [(24, 120, 140), (40, 170, 184), (64, 216, 216), (152, 248, 248), (216, 252, 252)]
DARK = [(14, 14, 16), (24, 24, 28), (36, 36, 42), (52, 52, 60), (72, 72, 82)]


def ramp_at(ramp, k):
    k = max(0.0, min(1.0, k)) * (len(ramp) - 1)
    i = min(len(ramp) - 2, int(k))
    f = k - i
    return tuple(int(ramp[i][c] * (1 - f) + ramp[i + 1][c] * f) for c in range(3))


def jar(pat):
    return zipfile.ZipFile(glob.glob(os.path.join(ROOT, 'libs', pat))[0])


def open_img(z, path):
    return Image.open(io.BytesIO(z.read(path))).convert('RGBA')


def remap(im, classify, ramps, glow_classes=('soul',)):
    """classify(h, s, v, (r, g, b)) -> ramp name; brightness kept within each class's own range."""
    px = im.load()
    cls, lum = {}, {}
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            c = classify(h * 360, s, v, (r, g, b))
            cls[x, y] = c
            lum.setdefault(c, []).append(v)
    span = {c: (sorted(v)[len(v) // 20], sorted(v)[-1 - len(v) // 20]) for c, v in lum.items()}
    glow = Image.new('RGBA', im.size, (0, 0, 0, 0))
    gp = glow.load()
    for (x, y), c in cls.items():
        r, g, b, a = px[x, y]
        v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)[2]
        lo, hi = span[c]
        col = ramp_at(ramps[c], (v - lo) / max(1e-3, hi - lo) * 0.9 + 0.05)
        px[x, y] = col + (a,)
        if c in glow_classes:
            gp[x, y] = col + (a,)
    im.info['classes'] = cls
    return im, glow


def _mix(a, b, k):
    return tuple(int(a[i] * (1 - k) + b[i] * k) for i in range(3))


def seams(im, glow, cls, classes=('flesh',), frac=0.09, glow_frac=0.35):
    """The soul light shows where the texture's own painter put the creases: the darkest {@code frac} of each class's pixels that sit
    in a fold (darker than their neighbours) are tinted toward a dim soul colour, the deepest of them glowing softly. It follows the
    original shading instead of being scattered over it (scattered bright pixels read as noise)."""
    px, gp = im.load(), glow.load()
    w, h = im.size

    def lum(p):
        return 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]

    cand = []
    for (x, y), c in cls.items():
        if c not in classes:
            continue
        here = lum(px[x, y])
        nb = [lum(px[x + dx, y + dy]) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
              if 0 <= x + dx < w and 0 <= y + dy < h and px[x + dx, y + dy][3] and cls.get((x + dx, y + dy)) == c]
        if len(nb) >= 2 and here < sum(nb) / len(nb) - 6:
            cand.append((here - sum(nb) / len(nb), x, y))
    cand.sort()
    n = int(len([1 for c in cls.values() if c in classes]) * frac)
    for i, (_, x, y) in enumerate(cand[:n]):
        deep = i < n * glow_frac
        col = _mix(px[x, y][:3], SOUL[1] if deep else SOUL[0], 0.75 if deep else 0.5)
        px[x, y] = col + (255,)
        if deep:
            gp[x, y] = col + (255,)


def zombie_class(hdeg, s, v, rgb):
    if 70 <= hdeg <= 170 and s > 0.2:            # green flesh
        return 'flesh'
    if 170 < hdeg <= 200 and s > 0.25:          # cyan shirt
        return 'cloth'
    if 200 < hdeg <= 260 and s > 0.2:           # blue trousers
        return 'dark'
    return 'flesh' if v > 0.2 else 'dark'


def soul_zombie():
    im = open_img(zipfile.ZipFile(MC), 'assets/minecraft/textures/entity/zombie/zombie.png')
    im, glow = remap(im, zombie_class, {'flesh': SOULSAND, 'cloth': TEAL, 'dark': DARK})
    # the eyes burn: vanilla's zombie face is at (8,8)-(16,16); eyes on row 12
    px, gp = im.load(), glow.load()
    for x in (9, 10, 13, 14):
        px[x, 12] = SOUL[2] + (255,)
        gp[x, 12] = SOUL[2] + (255,)
    seams(im, glow, im.info['classes'])
    return im, glow


def mutant_class(hdeg, s, v, rgb):
    if 60 <= hdeg <= 205 and s > 0.1:            # its skin runs green to teal
        return 'flesh'
    if 205 < hdeg <= 260 and s > 0.2:
        return 'cloth'
    if v < 0.18:
        return 'dark'
    return 'flesh'


def mutant_soul_zombie():
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_zombie.png')
    im, glow = remap(im, mutant_class, {'flesh': SOULSAND, 'cloth': TEAL, 'dark': DARK})
    seams(im, glow, im.info['classes'], frac=0.08)
    return im, glow


def knight_class(hdeg, s, v, rgb):
    if s > 0.35 and 160 <= hdeg <= 210 and v > 0.45:     # its ghost-light (cyan already): kept as soul
        return 'soul'
    if s > 0.35 and (hdeg < 30 or hdeg > 320):          # the Builders' red
        return 'cloth'
    if s > 0.3 and 30 <= hdeg <= 70:                    # gilt
        return 'trim'
    return 'plate'


def charred(path_jar, path):
    im = open_img(jar('legendarymonsters-*.jar'), path)
    trim = [(30, 40, 40), (44, 70, 66), (62, 104, 96), (90, 150, 136), (130, 196, 180)]
    im, glow = remap(im, knight_class, {'plate': CHAR, 'cloth': TEAL, 'trim': trim, 'soul': SOUL})
    seams(im, glow, im.info['classes'], classes=('plate',), frac=0.02, glow_frac=0.3)      # embers in the char's seams
    return im, glow


# the castle's soul-bleached bone (Block Factory's Soul Skeleton, measured): the host's mutant matches the host
SOULBONE = [(64, 80, 80), (88, 104, 104), (112, 128, 128), (150, 172, 166), (192, 216, 208)]
WOOD = [(26, 22, 22), (38, 32, 31), (52, 44, 41), (66, 56, 51), (82, 70, 63)]


def skeleton_class(hdeg, s, v, rgb):
    if s > 0.2 and 15 <= hdeg <= 60:                     # the wood and leather of its quiver and bow
        return 'wood'
    return 'bone'


def mutant_soul_skeleton():
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_skeleton.png')
    im, glow = remap(im, skeleton_class, {'bone': SOULBONE, 'wood': WOOD})
    seams(im, glow, im.info['classes'], classes=('bone',), frac=0.07)
    return im, glow


def main():
    os.makedirs(OUT, exist_ok=True)
    LM = 'assets/legendary_monsters/textures/entity/'
    for name, fn in (('soul_zombie', soul_zombie), ('mutant_soul_zombie', mutant_soul_zombie), ('mutant_soul_skeleton', mutant_soul_skeleton),
                     ('charred_knight', lambda: charred('knight', LM + 'beheaded_knight/beheaded_knight.png')),
                     ('charred_revenant', lambda: charred('revenant', LM + 'resurrected_knight/helmet.png'))):
        im, glow = fn()
        im.save(os.path.join(OUT, name + '.png'))
        glow.save(os.path.join(OUT, name + '_glow.png'))
        print(name, im.size)


if __name__ == '__main__':
    main()
