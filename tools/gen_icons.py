#!/usr/bin/env python3
"""Hand-drawn armor item icons (16x16), one silhouette and 2-3 materials per set. Art = LEFT half of each piece (8 cols, mirrored,
light from the left) then a texture pass (bevel + speckle) makes the halves differ. Roaring's icons are the Roaring mod's own;
Harbinger's come from tools/gen_armor.py.  Usage: python3 tools/gen_icons.py [sheet.png]
Chars: o edge | d m l h w body dark->specular | s a A B trim | z c C cloth | y g G glow | k void | . empty"""
import os, sys
from PIL import Image

RES = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/groidcinematics/textures/item')

def sc(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)

def pal(body, trim, cloth, glow):
    p = {'o': sc(body, 0.22), 'd': sc(body, 0.45), 'm': sc(body, 0.72), 'l': body, 'h': sc(body, 1.4), 'w': sc(body, 1.95),
         's': sc(trim, 0.5), 'a': sc(trim, 0.8), 'A': sc(trim, 1.15), 'B': sc(trim, 1.5),
         'z': sc(cloth, 0.5), 'c': sc(cloth, 0.85), 'C': sc(cloth, 1.3),
         'y': sc(glow, 0.55), 'g': glow, 'G': tuple(min(255, int(v * 0.45 + 140)) for v in glow), 'k': sc(body, 0.1)}
    return p

BODY = 'dmlhw'
def texture(px, p):
    """bevel against empty pixels and a deterministic speckle so the two halves are not mirror images"""
    out = dict(px)
    for (x, y), ch in px.items():
        if ch not in BODY: continue
        i = BODY.index(ch)
        up, lf = (x, y - 1) not in px, (x - 1, y) not in px
        dn, rt = (x, y + 1) not in px, (x + 1, y) not in px
        if (up or lf) and i < 3: i += 1
        if (dn or rt) and i > 0: i -= 1
        h = (x * 7 + y * 13 + (x * y) % 5) % 11
        if h == 0 and i < 4: i += 1
        elif h == 5 and i > 0: i -= 1
        out[(x, y)] = BODY[i]
    return out

KEEP = {'leggings': {1, 2, 8, 12}, 'boots': {3, 4, 10}}

def render(half, p, piece=None):
    px = {}
    for y, row in enumerate(half):
        if piece in KEEP and y not in KEEP[piece]:
            row = row.translate(str.maketrans('AaBs', 'lmhd'))
        row = row[:8].ljust(8, '.')
        for x, ch in enumerate(row):
            if ch == '.': continue
            px[(x, y)] = ch
            px[(15 - x, y)] = {'h': 'l', 'l': 'm', 'A': 'a', 'C': 'c', 'w': 'h'}.get(ch, ch) if x < 7 else ch
    px = texture(px, p)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for (x, y), ch in px.items(): img.putpixel((x, y), p[ch] + (255,))
    return img

SETS = {}

# ---- Possessed Paladin: silver plate + teal cloth, cyan soul-flame
SETS['paladin'] = dict(p=pal((178, 184, 196), (214, 178, 96), (40, 138, 146), (70, 224, 255)),
 helmet=['......yG', '.....yGG', '....oyGg', '..oooZAa'.replace('Z', 'h'), '.ohwllAa', 'ohwhllAa', 'ohlllmmm', 'oAAaaaaa', 'ohlkkkkk', 'ohlkkGgk', 'ohmkkkkk',
         'oamkdkdk', '.ohmdkdk', '..oAmddd', '...ooazz'],
 chestplate=['.oooo.oo', 'ohwhlozc', 'ohhllmoc', 'oAaAaoAa', 'ohlmmoah', '.ohlmoaC', '.oAaaoca', '.ohlmmdk', '.oAamoGg', '..odmmoG', '..oAaaoa', '...ocCcz', '....ozzc', '.....ozc'],
 leggings=['..oooooo', '.oAaAaAa', '.ohwhlll', '.ohlllmm', '.ohlmmdd', '.oAaAoadk'[:8], '..ohlmoo', '..ohlmoc', '..oAaaoC', '..ohlmoc', '..ohlmod', '..oAaaod', '..ohlmod', '..odmdoo', '..ooooo.'],
 boots=['........', '........', '........', '..oooo..', '..oAaao.', '..ohlmo.', '..ohlmo.', '.ooAaaoo', '.ohhllmo', 'ohwhllmd', 'oAaAaadd', 'ooddmddo', '.oooooo.'])

# ---- Helvar (Underworld Knight): slate steel, bone horns and ribs, teal rags, cyan eyes
SETS['helvar'] = dict(p=pal((78, 90, 98), (226, 218, 192), (40, 134, 130), (96, 240, 242)),
 helmet=['.oB...Bo', '.oAo.oAo', '..oAooAa', '..oaaoaB', '..ooooaa', '.ohwlllm', 'ohhllmmd', 'oAAaAaAa', 'ohlkkkkk', 'ohlkgGkk', 'ohmkgGkk', '.omdkkkk',
         '.oaAAdkk', '..osaaDD'.replace('D', 'd'), '...ossz'],
 chestplate=['.oo.ooBo', '.oAaoABa', 'oAaAaoaA', 'ohwhlmoa', 'ohlllmoo', 'oAaAaAaA', '.ohlmocz', '.oAaaoCc', '.ohlmocz', '..odmoGg', '..ooAaoG', '...ozcCc', '....ozcz', '.....ozc'],
 leggings=['..oooooo', '.oczczcz', '.ohwhlll', '.ohlllmm', '.ohlmmdd', '.oAaaAaoo', '..ohlmoc', '..oAaaoC', '..ohlmoc', '..ohlmod', '..oAaaod', '..ohlmod', '..odmdoo', '..ooooo.'],
 boots=['........', '........', '........', '..oooo..', '..ozczo.', '..ohlmo.', '..oAaao.', '..ohlmo.', '.ooAaaoo', '.ohhllmo', 'ohwhllmd', 'oAaAaadd', 'ooddmddo', '.oooooo.'])

# ---- Nameless Guardian: blackened plate, ash-white ribs/spikes, cyan core
SETS['nameless'] = dict(p=pal((56, 60, 78), (196, 196, 208), (36, 40, 62), (80, 222, 255)),
 helmet=['.......o', '......oa', '.....oaA', '....ohlA', '...ohhll', '..ohwhll', '..ohllmm', '.ooAaAaa', '.ohlkkkk', '.ohlkGgk', '.ohmkkkk', '.oamkAkA', '..ooakkd', '...ooAAa', '.....ooo'],
 chestplate=['oo......', 'oAo.....', 'oAAo.ooo', 'ohAaooAh', 'ohwhaoAa', '.ohhlmoA', '.oAaAaoo', '.ohlmmoG', '.oamdoGg', '..oddoGG', '..oAaaoG', '...oaAaoa', '....oddo.', '.....ooo'],
 leggings=['..oooooo', '.oAaAaAa', '.ohwhlll', '.ohlllmm', '.ohlmmdd', '.oaAaoooo', '..ohgGoo', '..ohlmoc', '..oAaaoC', '..ohlmoc', '..ohlmod', '..oAaaod', '.oohlmod', '.oAaaado', '.ooooooo'],
 boots=['........', '........', '..oooo..', '..oAAo..', '..ohlmo.', '..ohlmo.', '..oAaao.', '..ohlmo.', '.oohlmoo', '.ohhllmo', 'ohwhllmd', 'oAaAaadd', 'ooddmddo', '.oooooo.'])

# ---- Realm Warden: dark steel, tall silver horns, winged pauldrons, blue light
SETS['realm'] = dict(p=pal((52, 60, 74), (200, 204, 212), (30, 50, 100), (84, 190, 244)),
 helmet=['.oA....o', '.oAA..oA', '..oAAooA', '..oaAAoo', '..oaaaoo', '.ohwlllm', 'ohhllmmd', 'oAAaAaAa', 'ohlkkkkk', 'ohlkGgkk', 'ohmkkkkk', '.omdkkkk', '.oaAdkdk', '..ooaAdd', '....ooo.'],
 chestplate=['oo......', 'oAo.oo..', 'oAAoohlo', 'ohAaoAhl', 'ohwhaoAa', '.ohhlmoc', '.oAaAaoz', '.ohlmmoG', '.oamdoGg', '..oddoGG', '..oAaaoG', '...oaAaoa', '....oddo.', '.....ooo'],
 leggings=['.ooooooo', '.oAaAaAa', 'oohwhlll', 'ohhlllmm', 'oAlmmmdd', '.oAaooao', '..ohlmoc', '..ohgGoc', '..oAaaoC', '..ohlmoc', '..ohlmod', '..oAaaod', '..ohlmod', '..odmdoo', '..ooooo.'],
 boots=['........', '........', '........', '..oooo..', '..ohlmo.', '..ohlmo.', '..oAaao.', '..ohlmo.', '.ohhllmo', 'oAhwllmd', 'oAaAaadd', 'oAaaddoo', '.oooooo.'])

# ---- Dungeon Now Loading's Fairkeepers: stone maw helmets
SETS['ouros'] = dict(p=pal((140, 140, 148), (222, 218, 204), (150, 24, 8), (240, 44, 18)), only='helmet',
 helmet=['.oz.....', '.ozco...', '.occzooo', '.ozcohhh', '.oohwllll', '.ohhllllm'[:8], 'ohlllmmm', 'ohgkkkkk', 'ohlkkkkk', 'oAdAkAkA', 'oadkkkkk', 'oAdAkAkA', '.oamdddd', '..ooaadd', '....ooo.'])
SETS['boros'] = dict(p=pal((140, 140, 148), (222, 218, 204), (150, 24, 8), (240, 44, 18)), only='helmet',
 helmet=['.ooo....', '.ohlo...', '.olmoooo', '.ohwllll', 'ohhlllmm', 'ohlllmmm', 'ohgkkkkk', 'ohlkkkkk', 'oAdAkAkA', 'oadkkkkk', 'oAdAkAkA', '.oamdddd', '..ooaadd', '....ooo.'])

if __name__ == '__main__':
    for n, s in SETS.items():
        for piece in ('helmet', 'chestplate', 'leggings', 'boots'):
            if s.get('only', piece) != piece or piece not in s: continue
            render(s[piece], s['p'], piece).save(os.path.join(RES, f'{n}_{piece}.png'))
    if len(sys.argv) > 1:
        sh = Image.new('RGBA', (128 * 4, 128 * len(SETS)), (70, 70, 70, 255))
        for r, n in enumerate(SETS):
            for c, p in enumerate(('helmet', 'chestplate', 'leggings', 'boots')):
                f = os.path.join(RES, f'{n}_{p}.png')
                if os.path.exists(f): sh.alpha_composite(Image.open(f).convert('RGBA').resize((128, 128), 0), (c * 128, r * 128))
        sh.save(sys.argv[1])
