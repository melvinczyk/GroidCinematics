#!/usr/bin/env python3
"""Boss armor item icons. Helvar, Nameless, Paladin and Realm are pack armor sets repainted in the colours each set wears
(Epic Paladins' sculk, Ice and Fire's black dragonscale, Epic Paladins' moonlight, Cataclysm's ignitium). Ouros and Boros share one serpent helm (Epic
Paladins' bloodstone helm, repainted in stone with its jaw opened and teeth added): Boros all grey, Ouros grey with red horns.
Roaring keeps its original icons and Harbinger its own (both from tools/gen_armor.py).
Usage: python3 tools/gen_icons.py [sheet.png]   (gen_armor.py also runs this after it, so a regen keeps these icons)"""
import colorsys
import glob
import io
import json
import os
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
PACK = os.path.expanduser('~/Documents/curseforge/minecraft/Instances/Groid Pack/mods')
PIECES = ('helmet', 'chestplate', 'leggings', 'boots')

# ---------------------------------------------------------------- sets cloned from pack armor
# Each set takes a pack armor set whose shape suits it and repaints it in the colours the set actually wears (see
# tools/bb_armor.py renders): every source pixel is sorted into a class by hue/saturation/brightness and repainted along that
# class's gradient by its brightness.
CHARCOAL = [(10, 10, 12), (22, 23, 27), (36, 38, 43), (54, 57, 63), (78, 83, 90)]
SPIKE = [(70, 76, 78), (120, 128, 130), (176, 184, 184)]
TEAL = [(18, 52, 54), (34, 92, 92), (60, 134, 130)]
EYE = [(40, 160, 176), (110, 230, 240), (190, 255, 255)]
BLACK = [(6, 6, 8), (16, 16, 19), (28, 28, 32), (44, 44, 50), (66, 66, 72), (96, 96, 102)]
WHITE = [(70, 74, 84), (130, 134, 142), (180, 184, 190), (218, 220, 226), (246, 247, 250)]
WING = [(16, 100, 120), (40, 170, 192), (130, 232, 242)]
CAPE = [(12, 50, 62), (24, 96, 112), (52, 150, 166)]
FRAME = [(84, 86, 92), (138, 140, 146), (186, 188, 194)]
IRON = [(8, 8, 10), (24, 24, 28), (42, 42, 48), (66, 66, 74), (98, 98, 106), (140, 140, 148)]
GLOW = [(28, 84, 160), (60, 140, 220), (140, 204, 250)]

warm = lambda h: h < 70 or h > 330
CLONES = {
    'helvar': ('epicpaladins-*.jar', 'assets/epicpaladins/textures/item/sculk_',
               [(lambda h, s, v: s > 0.4 and v > 0.6, EYE), (lambda h, s, v: s < 0.3 and v > 0.5, SPIKE),
                (lambda h, s, v: s > 0.35 and v > 0.3, TEAL), (lambda h, s, v: True, CHARCOAL)]),
    'nameless': ('iceandfire-*.jar', 'assets/iceandfire/textures/item/armor_black_',
                 [(lambda h, s, v: True, IRON)]),
    'paladin': ('epicpaladins-*.jar', 'assets/epicpaladins/textures/item/moonlight_',
                [(lambda h, s, v: s > 0.3 and 170 <= h <= 205, WING), (lambda h, s, v: s > 0.25 and 205 < h <= 290, CAPE),
                 (lambda h, s, v: True, WHITE)]),
    'realm': ('cataclysm-*.jar', 'assets/cataclysm/textures/item/ignitium_',
              [(lambda h, s, v: s > 0.5 and v > 0.9 and h < 40, GLOW), (lambda h, s, v: s > 0.4 and v > 0.5 and warm(h), FRAME),
               (lambda h, s, v: True, BLACK)]),
}
# each set's own changes on top of the repaint: the parts its own armor has and its source lacks
def _put(img, x, y, c):
    img.putpixel((x, y), tuple(c) + (255,))


def _lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def _regrad(img, test, grad):
    """repaint the opaque pixels test(x, y) picks along grad by their own brightness"""
    ks = [(x, y) for y in range(16) for x in range(16) if img.getpixel((x, y))[3] and test(x, y)]
    if not ks:
        return
    ls = [_lum(img.getpixel(k)) for k in ks]
    lo, hi = min(ls), max(ls)
    for k in ks:
        _put(img, *k, sample(grad, (_lum(img.getpixel(k)) - lo) / (hi - lo) if hi > lo else 0.6))


def _outline(img, c):
    src = img.copy()
    for y in range(16):
        for x in range(16):
            if not src.getpixel((x, y))[3] and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src.getpixel((x + dx, y + dy))[3]
                                                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                _put(img, x, y, c)


def helvar_helmet(img):
    # his crown of five grey spikes, tallest in the middle, over the helm; his two cyan eyes in the dark face
    for y in range(0, 4):
        for x in range(16):
            img.putpixel((x, y), (0, 0, 0, 0))
    for x, top in ((3, 2), (5, 1), (7, 0), (8, 0), (10, 1), (12, 2)):
        for y in range(top, 4):
            _put(img, x, y, SPIKE[2] if x < 8 else SPIKE[1])
    for x in range(2, 14):
        _put(img, x, 3, CHARCOAL[3] if x < 8 else CHARCOAL[2])
    for x in (5, 6, 9, 10):
        _put(img, x, 8, EYE[2])
    for x in (5, 10):
        _put(img, x, 9, EYE[1])
    _outline(img, CHARCOAL[0])


def nameless_helmet(img):
    # no horns: the plain banded helm, its eye slit a black bar
    for y in range(16):
        for x in range(16):
            if y < 4 or (y < 7 and (x < 3 or x > 12)):
                img.putpixel((x, y), (0, 0, 0, 0))
    for x in range(4, 12):
        _put(img, x, 9, IRON[0])
    for x in range(3, 13):
        _put(img, x, 6, IRON[4] if x < 8 else IRON[3])
        _put(img, x, 11, IRON[3] if x < 8 else IRON[2])
    _outline(img, IRON[0])


def paladin_horns_to_wings(img):
    # the moonlight horns become the paladin's cyan wings
    _regrad(img, lambda x, y: y <= 5 and (x <= 3 or x >= 12), WING)


def paladin_helmet(img):
    paladin_horns_to_wings(img)
    for y, c in ((1, WING[2]), (2, WING[2]), (3, WING[1]), (4, WING[1])):   # his plume
        _put(img, 7, y, c)
        _put(img, 8, y, WING[0] if y > 2 else WING[1])
    _outline(img, WHITE[0])


def realm_helmet(img):
    # blue lights in the visor slit
    for x in (4, 5, 10, 11):
        _put(img, x, 8, GLOW[2] if x in (5, 10) else GLOW[1])


EDITS = {('helvar', 'helmet'): helvar_helmet, ('nameless', 'helmet'): nameless_helmet, ('paladin', 'helmet'): paladin_helmet,
         ('paladin', 'chestplate'): paladin_horns_to_wings, ('realm', 'helmet'): realm_helmet}


def clone(name, piece):
    pattern, prefix, classes = CLONES[name]
    z = zipfile.ZipFile(jar(pattern))
    src = Image.open(io.BytesIO(z.read(f'{prefix}{piece}.png'))).convert('RGBA').crop((0, 0, 16, 16))
    lum = lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
    px = {(x, y): src.getpixel((x, y)) for y in range(16) for x in range(16) if src.getpixel((x, y))[3]}
    pick = {}
    for k, c in px.items():
        h, s, v = colorsys.rgb_to_hsv(*(t / 255 for t in c[:3]))
        pick[k] = next(i for i, (test, _) in enumerate(classes) if test(h * 360, s, v))
    out = Image.new('RGBA', (16, 16))
    for i, (_, grad) in enumerate(classes):
        ks = [k for k in px if pick[k] == i]
        if ks:
            ls = [lum(px[k]) for k in ks]
            lo, hi = min(ls), max(ls)
            for k in ks:
                out.putpixel(k, sample(grad, (lum(px[k]) - lo) / (hi - lo) if hi > lo else 0.6) + (255,))
    if (name, piece) in EDITS:
        EDITS[name, piece](out)
    return out


# ---------------------------------------------------------------- the serpent helm
STONE = [(30, 28, 32), (58, 56, 62), (86, 84, 90), (114, 112, 116), (146, 144, 144), (178, 176, 170)]
EMBER = [(90, 14, 6), (170, 36, 14), (236, 84, 40)]
MOUTH, TOOTH = (34, 28, 30), (206, 202, 188)


def jar(pattern):
    return (sorted(glob.glob(os.path.join(ROOT, 'libs', pattern))) or sorted(glob.glob(os.path.join(PACK, pattern))))[-1]


def sample(grad, t):
    t = max(0.0, min(1.0, t)) * (len(grad) - 1)
    i = min(int(t), len(grad) - 2)
    return tuple(round(a + (b - a) * (t - i)) for a, b in zip(grad[i], grad[i + 1]))


def serpent(red_horns):
    z = zipfile.ZipFile(jar('epicpaladins-*.jar'))
    src = Image.open(io.BytesIO(z.read('assets/epicpaladins/textures/item/bloodstone_helmet.png'))).convert('RGBA').crop((0, 0, 16, 16))
    lum = lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
    px = {(x, y): src.getpixel((x, y)) for y in range(16) for x in range(16) if src.getpixel((x, y))[3]}
    lo, hi = min(map(lum, px.values())), max(map(lum, px.values()))
    out = Image.new('RGBA', (16, 16))
    for (x, y), c in px.items():
        t = (lum(c) - lo) / (hi - lo)
        s = colorsys.rgb_to_hsv(*(v / 255 for v in c[:3]))[1]
        horn = y <= 3 and s > 0.45   # the two horns are the top four rows' red
        out.putpixel((x, y), sample(EMBER if horn and red_horns else STONE, t) + (255,))
    # open the jaw: a dark mouth with little teeth top and bottom
    for x in range(5, 11):
        out.putpixel((x, 10), (TOOTH if x % 2 else MOUTH) + (255,))
        out.putpixel((x, 11), MOUTH + (255,))
        out.putpixel((x, 12), (MOUTH if x % 2 else TOOTH) + (255,))
    return out


ICONS = {**{(n, p): (lambda n=n, p=p: clone(n, p)) for n in CLONES for p in PIECES},
         ('ouros', 'helmet'): lambda: serpent(True), ('boros', 'helmet'): lambda: serpent(False)}


def build(name):
    imgs = {}
    for (n, piece), make in ICONS.items():
        if n != name:
            continue
        img = make()
        img.save(os.path.join(RES, 'textures/item', f'{name}_{piece}.png'))
        json.dump({'parent': 'item/generated', 'textures': {'layer0': f'groidcinematics:item/{name}_{piece}'}},
                  open(os.path.join(RES, 'models/item', f'{name}_{piece}.json'), 'w'), indent=2)
        imgs[piece] = img
    return imgs


SETS = list(dict.fromkeys(n for n, _ in ICONS))

if __name__ == '__main__':
    built = {n: build(n) for n in SETS}
    if len(sys.argv) > 1:
        sheet = Image.new('RGBA', (4 * 136, len(built) * 136), (60, 60, 60, 255))
        for j, n in enumerate(built):
            for i, pc in enumerate(PIECES):
                if pc in built[n]:
                    a = built[n][pc].resize((128, 128), Image.NEAREST)
                    sheet.paste(a, (i * 136 + 4, j * 136 + 4), a)
        sheet.save(sys.argv[1])
