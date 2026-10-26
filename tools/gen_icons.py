#!/usr/bin/env python3
"""Boss armor item icons. Helvar, Nameless, Paladin and Realm are hand-drawn from how each set looks on the player. Ouros and Boros share one serpent helm (Epic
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
RES = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics')
PACK = os.path.expanduser('~/Documents/curseforge/minecraft/Instances/Groid Pack/mods')
PIECES = ('helmet', 'chestplate', 'leggings', 'boots')

# ---------------------------------------------------------------- hand-drawn sets
# Drawn from how each set looks on the player (tools/bb_armor.py renders). Each map is the LEFT half (8 columns, lit from the
# left); the right half is its mirror one body tone darker, and the outline goes round everything. Digits are the set's body
# ramp dark->light, letters its own materials (spikes, cloth, glow, visor, frame), '.' empty.
PAL = {
 'helvar': dict(o=(10,10,14), **{'1':(22,24,28),'2':(34,37,42),'3':(50,54,60),'4':(70,76,82),'5':(98,106,110)},
     A=(200,206,204), B=(146,154,154), C=(98,106,108), T=(56,130,126), t=(32,88,88), E=(190,255,255), e=(70,200,220)),
 'nameless': dict(o=(4,4,6), **{'1':(14,14,16),'2':(26,26,30),'3':(40,40,46),'4':(58,58,66),'5':(82,82,90),'6':(112,112,120)},
     W=(156,156,164)),
 'paladin': dict(o=(40,42,56), **{'1':(96,100,114),'2':(138,142,154),'3':(174,178,188),'4':(206,210,218),'5':(232,234,240),'6':(252,252,254)},
     K=(16,16,22), q=(16,96,116), x=(34,156,178), X=(110,222,236), c=(30,110,128)),
 'lux': dict(o=(8,6,10), **{'1':(25,21,27),'2':(36,34,40),'3':(51,50,54),'4':(70,68,72),'5':(92,90,94)},
     A=(222,216,196), B=(174,153,138), C=(142,122,104), R=(179,16,12), r=(113,16,27), E=(170,186,255), e=(106,116,206)),
 'realm': dict(o=(4,4,6), **{'1':(12,12,14),'2':(22,22,26),'3':(34,34,40),'4':(50,50,58),'5':(70,70,80)},
     G=(184,186,192), g=(130,132,140), b=(40,110,196), B=(110,190,246)),
}
H = {
 ('lux','helmet'): ["........","........","...44444","..455555","..4r3333","..4r3333","..433333","..4r1111",
                    "..4A1...","..4A1...","..433...","........","........","........","........","........"],
 ('lux','chestplate'): ["........","RR......","Rr5.....","rr4555AA","..4R44A3","..4r43A3","..443RA3","..443rA3",
                    "..3433A3","...33rA3","...rrr22","...r2r22","........","........","........","........"],
 ('lux','leggings'): ["........","........","...44444","...4R433","...4r43.","...4R43.","...4r43.","...A43..",
                    "...4A3..","...4R3..","...4r3..","...rr3..","........","........","........","........"],
 ('lux','boots'): ["........","........","........","........","........","........","...4R3..","...4r3..",
                    "A..4R3..","AB.443..","BB4433..","rrrrrr..","........","........","........","........"],
 ('helvar','helmet'): ["........",".......A",".....A.A","...A.B.B","...B.C.C","..455555","..434444","..433333",
                       "..3eEEE1","..31eEE1","..321111","..322222","..321212","...22222","........","........"],
 ('helvar','chestplate'): ["........",".455....","45454...","54545433","TtTtT443","t.t.3443","...3443T","...3443T",
                       "...3433t","...1111T","...3443t","...3433t","....222t","........","........","........"],
 ('helvar','leggings'): ["........","........","...44444","...4334T","...343Tt","...343Tt","...343Tt","...343..",
                       "...454..","...343..","...343..","...232..","...121..","........","........","........"],
 ('helvar','boots'): ["........","........","........","........","........","........","...TtT..","...343..",
                       "...343..","..4343..",".54432..",".ABBBC..","........","........","........","........"],
 ('nameless','helmet'): ["........","........","........","..566666","..455556","..222226","..455556","..444446",
                       "..111131","..444446","..222226","..434446","..333336","...33333","........","........"],
 ('nameless','chestplate'): ["........",".5.5....","45454...","535354..","3535354.","1212123.","...34456","...344W5",
                       "...34W12","...34WWW","...34444","...22222","...34333","....2222","........","........"],
 ('nameless','leggings'): ["........","........","...56666","...34444","...22222","...34444","...344..","...344..",
                       "...566..","...455..","...233..","...344..","...122..","........","........","........"],
 ('nameless','boots'): ["........","........","........","........","........","........","...456..","...344..",
                       "...233..","..3344..",".54433..",".22222..","........","........","........","........"],
 ('paladin','helmet'): ["........",".......X",".......x",".......q","...55566","...45555","...4KKK6","...43KKK",
                       "...434KK","...4344K","...43444","...32333","...21222","........","........","........"],
 ('paladin','chestplate'): ["........","X.......","xX......","qxX.....","qxX5665.","cqx45555","cq.44556","...34555",
                       "...3445X","...344xX","...34455","...23444","...34555","....2333","........","........"],
 ('paladin','leggings'): ["........","........","...55666","...34444","...22222","...456x.","...445..","...345..",
                       "...566..","...345..","...234..","...456..","...123..","........","........","........"],
 ('paladin','boots'): ["........","........","........","........","........","........","...456..","...345..",
                       "...234..","..3345..",".56544..",".22222..","........","........","........","........"],
 ('realm','helmet'): ["........","........","...GGGGG","...Gggg2","...G1233","...G1234","..BG1234","..bG1234",
                       "...G1123","...G1112","...gG111","...ggggg","........","........","........","........"],
 ('realm','chestplate'): ["........","........","GGgg....","4B43....","GGgg2233","4B431234","GGgg1G23","...31GGG",
                       "...31g11","...3B1gg","...31111","...Ggggg","...32222","....1111","........","........"],
 ('realm','leggings'): ["........","........","...GGGGG","...42332","...4232B","...423..","...423..","...BbB..",
                       "...423..","...423..","...Ggg..","...423..","...312..","........","........","........"],
 ('realm','boots'): ["........","........","........","........","........","........","...BbB..","...423..",
                       "...312..","..4423..",".44322..",".GGGgg..","........","........","........","........"],
}


def hand(name, piece):
    pal = PAL[name]
    img = Image.new('RGBA', (16, 16))
    for y, half in enumerate(H[name, piece]):
        assert len(half) == 8, (name, piece, y)
        right = ''.join(str(max(1, int(c) - 1)) if c.isdigit() else c for c in reversed(half))
        for x, ch in enumerate(half + right):
            if ch != '.':
                img.putpixel((x, y), pal[ch] + (255,))
    out = img.copy()
    for y in range(16):
        for x in range(16):
            if not img.getpixel((x, y))[3] and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and img.getpixel((x + dx, y + dy))[3]
                                                   for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.putpixel((x, y), pal['o'] + (255,))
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


# Orion and the Holy Paladin wear the Paladin's icons in their own colours: the ramp and the accents are sampled from each one's own
# texture in the mod (the same drawing, nothing painted)
LM_TEX = 'assets/legendary_monsters/textures/entity/posessed_paladin/'
VARIANT_TEX = {'orion': 'new_posessed_paladin_p2.png', 'holy': 'paladin_of_justice.png'}


def texture_pal(name):
    z = zipfile.ZipFile(jar('legendarymonsters-*.jar'))
    tex = Image.open(io.BytesIO(z.read(LM_TEX + name))).convert('RGBA')
    lum = lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]
    px = sorted((c[:3] for c in tex.getdata() if c[3] > 200 and lum(c) > 18), key=lum)
    at = lambda q, src=px: src[min(len(src) - 1, int(len(src) * q))]
    vivid = sorted((c for c in px if colorsys.rgb_to_hsv(*(v / 255 for v in c))[1] > 0.35 and max(c) > 100), key=lum)
    if len(vivid) < 20:
        vivid = px
    pal = {'o': tuple(int(v * 0.55) for v in at(0.02)), 'K': at(0.03)}
    for d, q in zip('123456', (0.08, 0.25, 0.45, 0.65, 0.82, 0.97)):
        pal[d] = at(q)
    for ch, q in (('c', 0.15), ('q', 0.35), ('x', 0.65), ('X', 0.92)):
        pal[ch] = at(q, vivid)
    return pal


for _v, _t in VARIANT_TEX.items():
    PAL[_v] = texture_pal(_t)
    for _pc in PIECES:
        H[(_v, _pc)] = H[('paladin', _pc)]

ICONS = {**{k: (lambda k=k: hand(*k)) for k in H},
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
