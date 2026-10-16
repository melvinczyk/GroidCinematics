#!/usr/bin/env python3
"""Armor item icons (16x16, shaded silhouettes + per-set trim/glow). Run after tools/gen_armor.py: it overwrites these icons
(Harbinger's are left as generated there). Usage: python3 tools/gen_icons.py [sheet.png]"""
import os, sys
from PIL import Image

RES = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/groidcinematics/textures/item')

BASE = {
 'helmet': ['................', '................', '................', '...XXXXXXXXXX...', '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..',
            '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..', '..XXX......XXX..', '..XXX......XXX..', '................',
            '................', '................', '................', '................'],
 'chestplate': ['................', '................', '..XXXX....XXXX..', '.XXXXXX..XXXXXX.', '.XXXXXXXXXXXXXX.', '.XXXXXXXXXXXXXX.',
                '.XXXXXXXXXXXXXX.', '.XXXXXXXXXXXXXX.', '.XXX.XXXXXX.XXX.', '.XXX.XXXXXX.XXX.', '.XXX.XXXXXX.XXX.', '.....XXXXXX.....',
                '.....XXXXXX.....', '................', '................', '................'],
 'leggings': ['................', '................', '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..', '..XXXXXXXXXXXX..',
              '..XXXXXXXXXXXX..', '..XXXXX..XXXXX..', '..XXXX....XXXX..', '..XXXX....XXXX..', '..XXXX....XXXX..', '..XXXX....XXXX..',
              '..XXXX....XXXX..', '..XXXX....XXXX..', '................', '................'],
 'boots': ['................', '................', '................', '................', '................', '................',
           '..XXXX....XXXX..', '..XXXX....XXXX..', '..XXXX....XXXX..', '..XXXX....XXXX..', '.XXXXX....XXXXX.', '.XXXXX....XXXXX.',
           '.XXXXX....XXXXX.', '................', '................', '................'],
}

def ramp(c):  # highlight, mid, shade, dark
    f = lambda k: tuple(max(0, min(255, int(v * k))) for v in c)
    return [f(1.45), c, f(0.72), f(0.5)]

def shade(rows, body):
    hl, mid, sh, dk = ramp(body)
    m = {(x, y) for y, r in enumerate(rows) for x, ch in enumerate(r) if ch == 'X'}
    out = {}
    for (x, y) in m:
        up, lf = (x, y - 1) not in m, (x - 1, y) not in m
        dn, rt = (x, y + 1) not in m, (x + 1, y) not in m
        c = mid
        if up or lf: c = hl
        if dn or rt: c = sh
        if (dn and rt) or (dn and lf and not up) or (rt and up and not lf): c = dk if (dn and rt) else sh
        if c == mid and ((x + y) % 7 == 0): c = hl if y < 8 else sh  # faint plating texture
        out[(x, y)] = c
    return out

def make(piece, body, pal, overlay, outline):
    px = shade(BASE[piece], body)
    for y, row in enumerate(overlay):
        for x, ch in enumerate(row):
            if ch != '.': px[(x, y)] = pal[ch]
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), c in px.items(): img.putpixel((x, y), c + (255,))
    out = img.copy()
    for y in range(16):
        for x in range(16):
            if (x, y) not in px and any((x + dx, y + dy) in px for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), outline + (255,))
    return out

def pad(rows): return [r.ljust(16, '.') for r in rows] + ['.' * 16] * (16 - len(rows))

# overlay chars: b trim light, t trim dark, g glow, G glow bright, k black, a accent
def common(trim_waist=True):
    return {
     'chestplate': {2: '..bbbb....bbbb..', 3: '.bttbb..bbttb.b.'[:16], 12: '.....tttttt.....'},
     'leggings': {2: '..bbbbbbbbbbbb..', 7: '..bbbb....bbbb..'},
     'boots': {6: '..bbbb....bbbb..', 10: '.tttt.....tttt...'[:16]},
    }

def build(name, body, pal, outline, helm, chest, legs, boots):
    for piece, ov in (('helmet', helm), ('chestplate', chest), ('leggings', legs), ('boots', boots)):
        grid = [list('.' * 16) for _ in range(16)]
        for y, row in ov.items():
            for x, ch in enumerate(row):
                if ch != '.': grid[y][x] = ch
        make(piece, body, pal, [''.join(r) for r in grid], outline).save(os.path.join(RES, f'{name}_{piece}.png'))

SETS = {}

# Roaring Knight: black steel, bone-white trim and horns, white eyes
SETS['roaring'] = dict(body=(52, 54, 66), outline=(14, 14, 20),
  pal={'b': (236, 236, 240), 't': (170, 172, 184), 'g': (255, 255, 255), 'k': (8, 8, 12)},
  helm={0: '.b............b.', 1: '.bb..........bb.', 2: '..bb........bb..', 3: '...b........b...', 4: '..bbbbbbbbbbbb..',
        6: '...kkkkkkkkkk...', 7: '...kgkkkkkkgk...', 8: '..tttttttttttt..', 9: '..bkb......bkb..'},
  chest={2: '..bbbb....bbbb..', 3: '.bbbbbb..bbbbbb.', 5: '.......bb.......', 6: '......bggb......', 7: '.......bb.......',
         8: '.ttt.bbbbbb.ttt.', 10: '.bbb.tttttt.bbb.', 12: '.....bbbbbb.....'},
  legs={2: '..bbbbbbbbbbbb..', 4: '.......kk.......', 5: '.......kk.......', 7: '..bbbb....bbbb..', 9: '..tttt....tttt..', 13: '..bbbb....bbbb..'},
  boots={6: '..bbbb....bbbb..', 9: '..tttt....tttt..', 12: '.bbbbb....bbbbb.'})

# Possessed Paladin: bright silver plate, teal cloth, cyan soul-light
SETS['paladin'] = dict(body=(168, 174, 184), outline=(26, 30, 38),
  pal={'b': (60, 168, 172), 't': (34, 110, 116), 'g': (96, 232, 255), 'k': (28, 30, 38)},
  helm={0: '.......bb.......', 1: '......bbbb......', 2: '......bttb......', 3: '...XXXbbXXXX....'.replace('X', '.'), 6: '...kkkkkkkkkk...',
        7: '...kgkkkkkkgk...', 8: '...kkkktkkkk....'.replace('t', 'k'), 9: '..bkk......kkb..'},
  chest={2: '..bbbb....bbbb..', 5: '.......gg.......', 6: '......gbbg......', 7: '.......gg.......', 8: '.bbb.tttttt.bbb.',
         10: '.bbb.tttttt.bbb.', 12: '.....bbbbbb.....'},
  legs={2: '..tttttttttttt..', 4: '.......bb.......', 5: '.......bb.......', 7: '..gggg....gggg..', 12: '..bbbb....bbbb..'},
  boots={6: '..tttt....tttt..', 10: '.bbbbb....bbbbb.', 12: '.bbbbb....bbbbb.'})

# Helvar (Underworld Knight): slate steel, bone horns, teal cloth, cyan eyes
SETS['helvar'] = dict(body=(66, 76, 82), outline=(8, 10, 12),
  pal={'b': (222, 214, 190), 't': (36, 130, 128), 'g': (90, 236, 240), 'k': (10, 12, 14)},
  helm={0: '..b.b......b.b..', 1: '..bbb......bbb..', 2: '...bbbbbbbbbb...', 3: '...bXXXXXXXb....'.replace('X', 'b'), 6: '...kkkkkkkkkk...',
        7: '...kggkkkkggk...', 8: '..kkkkkkkkkkkk..', 9: '..tkk......kkt..'},
  chest={2: '..bbbb....bbbb..', 3: '.bbbbbb..bbbbbb.', 5: '.tttttttttttttt.', 6: '.......gg.......', 7: '.......gg.......',
         8: '.bbb.tttttt.bbb.', 10: '.bbb.tttttt.bbb.', 12: '.....bbbbbb.....'},
  legs={2: '..tttttttttttt..', 3: '..tttttttttttt..', 7: '..bbbb....bbbb..', 9: '..tttt....tttt..', 13: '..bbbb....bbbb..'},
  boots={6: '..tttt....tttt..', 7: '..tttt....tttt..', 10: '.bbbbb....bbbbb.', 12: '.bbbbb....bbbbb.'})

# Nameless Guardian: near-black, pale ash plates, cyan core
SETS['nameless'] = dict(body=(44, 46, 56), outline=(6, 6, 10),
  pal={'b': (176, 176, 186), 't': (110, 112, 124), 'g': (80, 220, 255), 'k': (8, 8, 10)},
  helm={2: '....bbbbbbbb....', 3: '...bbbbbbbbbb...', 6: '...kkkkkkkkkk...', 7: '...kgkkkkkkgk...', 8: '...kkkkggkkk....'.replace('gg', 'kk'),
        9: '..bkk......kkb..', 10: '..b..........b..'.replace('..b..........b..', '..b........ b..').replace(' ', '.')},
  chest={2: '..bbbb....bbbb..', 3: '.bttbb..bbttb.b.'[:16], 5: '.......gg.......', 6: '......gggg......', 7: '.......gg.......',
         8: '.ttt.bbbbbb.ttt.', 10: '.ttt.tttttt.ttt.', 12: '.....bbbbbb.....'},
  legs={2: '..bbbbbbbbbbbb..', 5: '..tttttttttttt..', 7: '..bbbb....bbbb..', 9: '..gggg....gggg..', 13: '..tttt....tttt..'},
  boots={6: '..bbbb....bbbb..', 9: '..tttt....tttt..', 12: '.bbbbb....bbbbb.'})

# Realm Warden: dark plate, silver horns/pauldrons, blue light
SETS['realm'] = dict(body=(46, 48, 54), outline=(6, 6, 10),
  pal={'b': (190, 192, 198), 't': (136, 138, 146), 'g': (80, 190, 240), 'k': (10, 10, 12)},
  helm={0: '...b........b...', 1: '...bb......bb...', 2: '...bb.bbbb.bb...', 3: '...bbbbbbbbbb...', 6: '...kkkkkkkkkk...', 7: '...kgkkkkkkgk...',
        8: '..tttttttttttt..', 9: '..tkk......kkt..'},
  chest={1: '..bb........bb..', 2: '.bbbbb....bbbbb.', 3: '.bttbbb..bbbttb.', 5: '.......gg.......', 6: '......gbbg......', 7: '.......gg.......',
         8: '.ttt.bbbbbb.ttt.', 10: '.bbb.tttttt.bbb.', 12: '.....bbbbbb.....'},
  legs={2: '..bbbbbbbbbbbb..', 4: '.......gg.......', 7: '..bbbb....bbbb..', 9: '..gggg....gggg..', 13: '..tttt....tttt..'},
  boots={6: '..bbbb....bbbb..', 9: '..tttt....tttt..', 12: '.bbbbb....bbbbb.'})

HELM_ONLY = {  # Dungeon Now Loading's Fairkeepers: stone-grey, red eyes, toothed maw
 'ouros': dict(body=(132, 132, 136), outline=(24, 24, 28),
   pal={'b': (214, 212, 202), 't': (88, 88, 94), 'g': (240, 40, 16), 'k': (30, 26, 28), 'r': (176, 24, 4)},
   helm={0: '..r..........r..', 1: '..rr........rr..', 2: '...r........r...', 6: '...kkkkkkkkkk...', 7: '...gkkkkkkkkg...', 8: '..tbtbtbtbtbtt..',
         9: '..tkkkkkkkkkkt..', 10: '..tbtbtbtbtbtt..'}),
 'boros': dict(body=(132, 132, 136), outline=(24, 24, 28),
   pal={'b': (214, 212, 202), 't': (88, 88, 94), 'g': (240, 40, 16), 'k': (30, 26, 28), 'r': (150, 150, 156)},
   helm={0: '..rr........rr..', 1: '..rkr......rkr..', 2: '..rrr......rrr..', 6: '...kkkkkkkkkk...', 7: '...gkkkkkkkkg...', 8: '..tbtbtbtbtbtt..',
         9: '..tkkkkkkkkkkt..', 10: '..tbtbtbtbtbtt..'}),
}

def pad_rows(d): return {y: r.ljust(16, '.')[:16] for y, r in d.items()}

if __name__ == '__main__':
    for n, s in SETS.items():
        build(n, s['body'], s['pal'], s['outline'], pad_rows(s['helm']), pad_rows(s['chest']), pad_rows(s['legs']), pad_rows(s['boots']))
    for n, s in HELM_ONLY.items():
        make('helmet', s['body'], s['pal'], [''.join(r) for r in [list(pad_rows(s['helm']).get(y, '.' * 16)) for y in range(16)]], s['outline']).save(
            os.path.join(RES, f'{n}_helmet.png'))
    if len(sys.argv) > 1:
        names = list(SETS) + list(HELM_ONLY)
        sh = Image.new('RGBA', (128 * 4, 128 * len(names)), (70, 70, 70, 255))
        for r, n in enumerate(names):
            for c, p in enumerate(('helmet', 'chestplate', 'leggings', 'boots')):
                f = os.path.join(RES, f'{n}_{p}.png')
                if os.path.exists(f): sh.alpha_composite(Image.open(f).convert('RGBA').resize((128, 128), 0), (c * 128, r * 128))
        sh.save(sys.argv[1])
