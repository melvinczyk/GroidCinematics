#!/usr/bin/env python3
"""Hand-drawn armor item icons (16x16): each set has its own silhouette. Art is the LEFT half of each piece (8 columns,
mirrored; the lit side stays on the left). Roaring's icons are the Roaring mod's own; Harbinger's come from tools/gen_armor.py.
Usage: python3 tools/gen_icons.py [sheet.png]"""
import os, sys
from PIL import Image

RES = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/groidcinematics/textures/item')

def tones(c, k=(0.35, 0.55, 0.78, 1.0, 1.3, 1.65)):
    return [tuple(min(255, int(v * f)) for v in c) for f in k]

def pal(body, trim, glow, outline=(12, 12, 16)):
    d, s, m, _, l, h = tones(body)[0], tones(body)[1], tones(body)[3], 0, tones(body)[4], tones(body)[5]
    ts, tm, tl = tones(trim)[1], tones(trim)[3], tones(trim)[5]
    return {'o': outline, 'd': tones(body)[1], 's': ts, 'm': m, 'l': l, 'h': h, 'a': tm, 'A': tl, 'g': glow,
            'G': tuple(min(255, int(v * 0.4 + 150)) for v in glow), 'k': (8, 8, 12), 'e': tones(body)[2], 't': tones(trim)[2]}

def render(half, p):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        row = half[y] if y < len(half) else ''
        row = row.ljust(8, '.')
        assert len(row) == 8, (y, row)
        for x, ch in enumerate(row):
            if ch == '.': continue
            img.putpixel((x, y), p[ch] + (255,))
            mir = {'h': 'l', 'l': 'm', 'A': 'a'}.get(ch, ch)  # light falls from the left
            img.putpixel((15 - x, y), p[mir] + (255,))
    return img

SETS = {}

# ---- Possessed Paladin: bright silver plate, round pauldrons, cyan soul-flame crest
SETS['paladin'] = dict(p=pal((176, 182, 192), (56, 160, 168), (70, 220, 255)),
 helmet=['......oG', '......og', '.....ooA', '...ooolm', '..ohhlll', '..ohllll', '..ohllll', '..ohlllm', '..oakkkk', '..oakggk', '..odmkkk',
         '...odmmd', '....oodd', '.....ooo'],
 chestplate=['...ooo..', '..ohhlo.', '.ohhllmo', '.ohllmmo', '.oAaaaso', '.ohlmoll', '.ohlmoll', '.odmmomm', '.oodoomg', '...oooog', '.....oom'],
 leggings=['..oooooo', '..oAaaaa', '..ohllll', '..ohllll', '..ohllmm', '..ohlmoo', '..ohlmo.', '..oAaao.', '..ohlmo.', '..ohlmo.', '..ohlmo.', '..odmdo.', '..oaaao.', '...ooo..'],
 boots=['........', '........', '........', '........', '........', '........', '..oooo..', '..ohlmo.', '..ohlmo.', '..oAaao.', '..ohlmo.', '.ohhllmo', '.oAlllmo', '.oodddoo', '..oooooo'])

# ---- Helvar (Underworld Knight): slate steel, bone horns, teal tabard
SETS['helvar'] = dict(p=pal((74, 84, 92), (222, 214, 188), (96, 238, 240), (6, 8, 10)),
 helmet=['.o....ao', '.oa..oAo', '..oaooAa', '..oaaoAa', '..ooooAA', '..ohllll', '..ohllll', '..oommmm', '..odkkkk', '..odkgkk', '..odkgkk', '...odmmm', '....oddd', '.....ooo'],
 chestplate=['.oo.oo..', '.oAaoAa.', '.oaAaAao', '.ohhllmo', '.ohllmmo', '.ohlmoll', '.ohlmosl', '.odmmost', '..oddotg', '...ootgt', '....ottg', '....ostt', '.....ott'],
 leggings=['..oooooo', '..osssss', '..ohllll', '..ohllll', '..ohllmm', '..ohlmoo', '..ohlmo.', '..oAAao.', '..ohlmo.', '..ohlmo.', '..odddo.', '..ossso.', '...ooo..'],
 boots=['........', '........', '........', '........', '........', '........', '..oooo..', '..ossso..'[:8], '..ohlmo.', '..ohlmo.', '.ohhllmo', '.oAAaamo', '.ooooooo'])

# ---- Nameless Guardian: black cowled plate, ash shoulders, cyan core
SETS['nameless'] = dict(p=pal((52, 54, 66), (172, 172, 184), (80, 220, 255), (4, 4, 8)),
 helmet=['.......o', '......om', '.....omm', '....ohmm', '...ohlmm', '...ohlmm', '..oohmmm', '..oakkkk', '..oaskgk', '..odkkkk', '..oodkkk', '...oodmm', '....ooAA'],
 chestplate=['.oo.....', 'ohAo.oo.', 'ohhaoohl', 'ohlmoohl', '.ohlmooh', '.ohaaaoo', '.ohlmoga', '.odmmoGg', '..oddoGg', '...oooog', '.....oom'],
 leggings=['..oooooo', '..ohllmm', '..ohgggm', '..ohlmmd', '..ohlmoo', '..oahmo.', '..oalmo.', '..ohlmo.', '..oaaao.', '..ohlmo.', '.oohlmo.', '.oaaaao.', '..oooooo'],
 boots=['........', '........', '..oooo..', '..ohlmo.', '..ohlmo.', '..ohlmo.', '..oaaao.', '..ohlmo.', '.ohhllmo', '.ohllmmd', '.oAaadoo', '.ooooo..'])

# ---- Realm Warden: dark plate, tall silver horns, winged pauldrons, blue light
SETS['realm'] = dict(p=pal((46, 50, 58), (192, 194, 200), (80, 190, 240), (4, 4, 8)),
 helmet=['.oA....o', '.oAA..oA', '..oAAooA', '..oaAAoo', '...oaaao', '..ohllmo', '..ohllll', '..oommmm', '..oakkkk', '..odkgkk', '..odkkkk', '...odmmm', '....ooAA'],
 chestplate=['oo......', 'oAo.....', 'oAAo.ooo', 'ohAaoohl', '.ohhaohl', '.ohllmoo', '.ohlmoGg', '.odmmogg', '..oddoGg', '...oooog', '.....oom'],
 leggings=['.ooooooo', '.oAaaaaa', 'oohllllm', 'ohhllllm', 'oAlllmmd', '.ohlmooo', '..ohlmo.', '..oggmo.', '..ohlmo.', '..ohlmo.', '..odmdo.', '..oaaao.', '...ooo..'],
 boots=['........', '........', '........', '........', '..oooo..', '..ohlmo.', '..ohlmo.', '..oaaao.', '.ohhllmo', 'oAhllmmd', 'oAaadooo', '.oooo...'])

# ---- Dungeon Now Loading's Fairkeepers: stone maw helmets
SETS['ouros'] = dict(p=pal((136, 136, 142), (214, 212, 202), (240, 40, 16), (24, 24, 28)), only='helmet',
 helmet=['.og.....', '.ogo....', '.oggoooo', '.ohhllll', '.ohllllm', '.ohllmmm', '.oglkkkk', '.ohlkkkk', '.oddAkAk', '.oddkkkk', '.ooAkAkA', '..oodddd', '....oooo'])
SETS['boros'] = dict(p=pal((136, 136, 142), (214, 212, 202), (240, 40, 16), (24, 24, 28)), only='helmet',
 helmet=['.ooo....', '.ohlo...', '.oldoooo', '.ohhlllm', '.ohllllm', '.ohllmmm', '.oglkkkk', '.ohlkkkk', '.oddAkAk', '.oddkkkk', '.ooAkAkA', '..oodddd', '....oooo'])

if __name__ == '__main__':
    for n, s in SETS.items():
        for piece in ('helmet', 'chestplate', 'leggings', 'boots'):
            if s.get('only', piece) != piece or piece not in s: continue
            render(s[piece], s['p']).save(os.path.join(RES, f'{n}_{piece}.png'))
    if len(sys.argv) > 1:
        sh = Image.new('RGBA', (128 * 4, 128 * len(SETS)), (70, 70, 70, 255))
        for r, n in enumerate(SETS):
            for c, p in enumerate(('helmet', 'chestplate', 'leggings', 'boots')):
                f = os.path.join(RES, f'{n}_{p}.png')
                if os.path.exists(f): sh.alpha_composite(Image.open(f).convert('RGBA').resize((128, 128), 0), (c * 128, r * 128))
        sh.save(sys.argv[1])
