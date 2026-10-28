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
    return zipfile.ZipFile(glob.glob(os.path.join(ROOT, '..', 'libs', pat))[0])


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


def seams(im, glow, cls, classes=('flesh',), frac=0.09, glow_frac=0.35, soul=None):
    """The soul light shows where the texture's own painter put the creases: the darkest {@code frac} of each class's pixels that sit
    in a fold (darker than their neighbours) are tinted toward a dim soul colour, the deepest of them glowing softly. It follows the
    original shading instead of being scattered over it (scattered bright pixels read as noise)."""
    px, gp = im.load(), glow.load()
    w, h = im.size
    soul = soul or (SOUL[0], SOUL[1])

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
        col = _mix(px[x, y][:3], soul[1] if deep else soul[0], 0.75 if deep else 0.5)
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


# Jaden's Nether Expansion soul mobs, measured: banshee navy-teal, apparition/wisp cyan light, vessel cream bone
DROWNED = [(10, 28, 44), (12, 46, 66), (8, 68, 84), (10, 90, 100), (40, 112, 116)]
NAVY = [(8, 16, 30), (12, 26, 44), (16, 33, 51), (22, 44, 64), (30, 58, 78)]
CREAM = [(112, 108, 90), (154, 149, 119), (184, 180, 156), (205, 202, 182), (219, 216, 198)]
VEIN = [(11, 120, 130), (11, 152, 150), (31, 204, 214), (91, 227, 232), (213, 251, 252)]


def mutant_class(hdeg, s, v, rgb):
    r, g, b = rgb
    if s < 0.25 and v > 0.7:                       # its eyes
        return 'eye'
    if hdeg > 215 and s > 0.2:                     # the indigo drapery at its hem
        return 'cloth'
    if hdeg < 150 and s > 0.15:                    # the green rot, head, hands and feet: bone and claw
        return 'bone'
    if v < 0.18:
        return 'cloth'
    return 'flesh'                                 # its teal skin


def mutant_soul_zombie():
    """A drowned soul: navy-teal ectoplasm, cream bone and claw, cyan light in the folds of its flesh."""
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_zombie.png')
    im, glow = remap(im, mutant_class, {'flesh': DROWNED, 'cloth': NAVY, 'bone': CREAM, 'eye': VEIN}, glow_classes=('eye',))
    seams(im, glow, im.info['classes'], classes=('flesh',), frac=0.12, glow_frac=0.4, soul=VEIN[:3])
    return im, glow


def knight_class(hdeg, s, v, rgb):
    if s > 0.35 and 160 <= hdeg <= 210 and v > 0.45:     # its ghost-light (cyan already): kept as soul
        return 'soul'
    if s > 0.35 and (hdeg < 30 or hdeg > 320):          # the Builders' red
        return 'cloth'
    if s > 0.3 and 30 <= hdeg <= 70:                    # gilt
        return 'trim'
    return 'plate'


# --- the Mutant Soul Knight: Block Factory's soul knight (knight_boss.png) measured: obsidian black, dark teal trim, cyan ghost-light
OBSIDIAN = [(8, 10, 13), (14, 18, 23), (22, 28, 33), (32, 40, 46), (52, 66, 70)]
KNIGHT_TEAL = [(8, 24, 30), (14, 40, 46), (22, 58, 62), (34, 82, 84), (54, 110, 108)]
KNIGHT_TRIM = [(28, 54, 56), (46, 86, 86), (74, 124, 118), (104, 154, 144), (140, 188, 174)]
GHOST = [(11, 120, 130), (31, 180, 196), (60, 220, 226), (120, 240, 240), (200, 252, 252)]


def wither_class(hdeg, s, v, rgb):
    if s > 0.3 and 35 <= hdeg <= 70:                     # its gold
        return 'trim'
    if s > 0.12 and (hdeg < 35 or hdeg > 300):           # its red armour and cloth
        return 'cloth'
    if s > 0.1 and 35 <= hdeg <= 70:                     # its tan cord
        return 'trim'
    return 'body'


def mutant_soul_knight():
    path = 'assets/mutantmore/textures/entities/mutant_wither_skeleton.png'
    im = open_img(jar('mutantmore-*.jar'), path)
    im, glow = remap(im, wither_class, {'body': OBSIDIAN, 'cloth': KNIGHT_TEAL, 'trim': KNIGHT_TRIM})
    seams(im, glow, im.info['classes'], classes=('body',), frac=0.03, glow_frac=0.4, soul=(GHOST[0], GHOST[1]))
    seams(im, glow, im.info['classes'], classes=('cloth',), frac=0.03, glow_frac=0.3, soul=(GHOST[0], GHOST[1]))
    return im, glow


def charred(path_jar, path):
    """A Builder knight Helvar burned: dark gunmetal plate with its lighter edges kept as visible value steps, his teal for the red
    cloth, muted soul-teal for the gilt, the ghost-light left to glow. A notch lighter and bluer than the Mutant Soul Knight."""
    im = open_img(jar('legendarymonsters-*.jar'), path)
    plate = [(20, 26, 33), (32, 41, 50), (46, 58, 68), (66, 82, 92), (98, 118, 126)]
    cloth = [(10, 34, 38), (16, 54, 58), (26, 80, 82), (40, 108, 106), (62, 136, 128)]
    trim = [(34, 62, 62), (54, 94, 92), (84, 134, 124), (114, 164, 150), (150, 196, 180)]
    im, glow = remap(im, knight_class, {'plate': plate, 'cloth': cloth, 'trim': trim, 'soul': GHOST})
    seams(im, glow, im.info['classes'], classes=('plate',), frac=0.02, glow_frac=0.3)
    return im, glow


# the castle's soul-bleached bone (Block Factory's Soul Skeleton, measured): pale grey-teal bone, dark teal cloth, cyan in the ribs
SOULBONE = [(66, 84, 86), (92, 112, 112), (118, 140, 138), (146, 168, 167), (184, 206, 200)]
SKCLOTH = [(14, 24, 28), (22, 36, 42), (32, 50, 56), (46, 66, 72), (64, 86, 90)]
RIBLIGHT = [(11, 120, 130), (31, 180, 196), (60, 220, 226)]


def skeleton_class(hdeg, s, v, rgb):
    if s > 0.2 and 15 <= hdeg <= 60:                     # the wood and leather of its quiver and bow
        return 'wood'
    return 'bone'


def mutant_soul_skeleton():
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_skeleton.png')
    im, glow = remap(im, skeleton_class, {'bone': SOULBONE, 'wood': SKCLOTH})
    # cyan light shows in the ribs and sockets: the deepest folds of the bone, tinted and glowing
    seams(im, glow, im.info['classes'], classes=('bone',), frac=0.05, glow_frac=0.4, soul=(RIBLIGHT[0], RIBLIGHT[1]))
    return im, glow


# --- weapons and the tentacle
SBTEAL = [(14, 30, 34), (22, 44, 48), (32, 62, 64), (44, 82, 82), (60, 100, 98)]


def crossbow_class(hdeg, s, v, rgb):
    if s > 0.5 and 40 <= hdeg <= 65:                     # its brass fittings
        return 'bone'
    if s <= 0.5 and 30 <= hdeg <= 65 and v > 0.4:        # its string
        return 'string'
    return 'wood'


def mutant_soul_crossbow():
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_crossbow.png')
    im, glow = remap(im, crossbow_class, {'wood': SBTEAL, 'bone': SOULBONE, 'string': GHOST}, glow_classes=())
    return im, glow


def arrow_class(hdeg, s, v, rgb):
    return 'head' if s < 0.15 else 'shaft'


def mutant_soul_arrow():
    im = open_img(jar('mutantmonsters-*.jar'), 'assets/mutantmonsters/textures/entity/mutant_arrow.png')
    im, glow = remap(im, arrow_class, {'head': SOULBONE, 'shaft': GHOST}, glow_classes=())
    return im, glow


TENT_BODY = [(10, 34, 44), (14, 52, 64), (20, 76, 86), (32, 100, 108), (46, 124, 128)]
TENT_SUCKER = [(30, 100, 112), (46, 132, 142), (70, 168, 176), (110, 206, 210), (150, 232, 232)]


def tentacle_class(hdeg, s, v, rgb):
    return 'sucker' if hdeg >= 172 else 'body'


def soul_tentacle():
    z = jar('block_factorys_bosses-*.jar')
    im = open_img(z, 'assets/block_factorys_bosses/textures/entity/ghost_tentacle.png')
    im, glow = remap(im, tentacle_class, {'body': TENT_BODY, 'sucker': TENT_SUCKER}, glow_classes=())
    # the glow is only the lightest suckers, soft
    px, gp = im.load(), glow.load()
    cls = im.info['classes']
    lights = sorted(sum(px[k][:3]) for k, c in cls.items() if c == 'sucker')
    if lights:
        cut = lights[int(len(lights) * 0.55)]
        for k, c in cls.items():
            if c == 'sucker' and sum(px[k][:3]) >= cut:
                gp[k] = px[k][:3] + (150,)
    return im, glow


def main():
    os.makedirs(OUT, exist_ok=True)
    LM = 'assets/legendary_monsters/textures/entity/'
    jobs = [('mutant_soul_zombie', mutant_soul_zombie), ('mutant_soul_skeleton', mutant_soul_skeleton),
            ('mutant_soul_knight', mutant_soul_knight),
            ('charred_knight', lambda: charred('knight', LM + 'beheaded_knight/beheaded_knight.png')),
            ('charred_revenant', lambda: charred('revenant', LM + 'resurrected_knight/helmet.png')),
            ('mutant_soul_crossbow', mutant_soul_crossbow), ('mutant_soul_arrow', mutant_soul_arrow),
            ('soul_tentacle', soul_tentacle)]
    if os.path.exists(MC):
        jobs.insert(0, ('soul_zombie', soul_zombie))
    else:
        print('skipping soul_zombie: client-extra.jar not found at', MC)
    for name, fn in jobs:
        im, glow = fn()
        im.save(os.path.join(OUT, name + '.png'))
        if name not in ('mutant_soul_crossbow', 'mutant_soul_arrow'):
            glow.save(os.path.join(OUT, name + '_glow.png'))
        print(name, im.size)


if __name__ == '__main__':
    main()
