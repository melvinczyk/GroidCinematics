#!/usr/bin/env python3
"""Armor power HUD marks (textures/gui/power/<set>_<slot>.png, 16x16): one picture per move, taken from the boss mod's own art (item sprites, a crop of its
boss texture), Paimon's drawn here. PowerHud's MARKS name them as "gui:<set>_<n>". Usage: python tools/gen_power_icons.py [pack mods dir]"""
import glob, io, os, sys, zipfile
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics/textures/gui/power')
MODS = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser('~/curseforge/minecraft/Instances/Groid Pack OG/mods')
JAR = {'lm': 'legendarymonsters-*.jar', 'bfb': 'block_factorys_bosses-*.jar', 'eee': 'eeeabsmobs-*.jar', 'ac': 'alexscaves-*.jar',
       'hb': 'hadean_breathe-*.jar', 'yz': "Yazz's Dungeons*.jar"}
# set -> the four moves: "mod:path in the jar" or "mod:path@x,y,size" (a square crop of a texture)
ICONS = {
    'paladin': ['lm:item/soul_great_sword_2d.png', 'lm:item/eye_of_soul2.png', 'lm:item/corrupted_soul.png', 'lm:item/resurrected_javelin_2d.png'],
    'helvar': ['bfb:item/knight_sword.png', 'bfb:item/star.png', 'bfb:item/skull.png', 'bfb:item/knight.png'],
    'nameless': ['eee:item/guardian_axe_icon.png', 'eee:item/guardian_core.png', 'eee:item/ancient_drive_crystal.png', 'eee:item/boundary_brick.png'],
    'tremor': ['ac:item/heavy_bone.png', 'ac:item/uranium.png', 'ac:item/heavyweight.png', 'ac:item/corrodent_teeth.png'],
    'sandworm': ['bfb:item/sandworm_gauntlet.png', 'bfb:item/worm.png', 'bfb:item/worm_angry.png'],
    'dragon': ['bfb:item/dragon.png', 'bfb:item/timer.png', 'bfb:item/dragon_bone.png', 'bfb:item/dragon_shank.png'],
    'enforcer': ['hb:item/flamed_bone.png', 'hb:item/fury_inventory.png', 'hb:item/ash_hammer_inventory.png', 'hb:item/ember_inventory.png'],
    'twisted': ['yz:entity/twisted_warden/twisted_warden.png@170,48,61', 'yz:entity/twisted_warden/twisted_warden.png@0,199,41',
                'yz:entity/twisted_warden/twisted_warden.png@320,147,45', 'yz:entity/twisted_warden/twisted_warden.png@323,16,33'],
}


def jar(key):
    return zipfile.ZipFile(glob.glob(os.path.join(MODS, JAR[key]))[0])


def load(spec):
    key, rest = spec.split(':', 1)
    path, _, crop = rest.partition('@')
    z = jar(key)
    name = next(n for n in z.namelist() if n.endswith('/textures/' + path))
    img = Image.open(io.BytesIO(z.read(name))).convert('RGBA')
    if crop:
        x, y, s = map(int, crop.split(','))
        img = img.crop((x, y, x + s, y + s))
    else:
        img = img.crop(img.getbbox())
    side = max(img.size)
    sq = Image.new('RGBA', (side, side))
    sq.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
    return sq.resize((16, 16), Image.NEAREST if side <= 16 else Image.BOX)


def draw(fn):
    img = Image.new('RGBA', (16, 16))
    fn(ImageDraw.Draw(img))
    return img


RED, DK, BK, GD, WH, VI, LV = (214, 28, 44, 255), (110, 8, 24, 255), (16, 12, 20, 255), (246, 204, 96, 255), (255, 240, 240, 255), (150, 90, 230, 255), (222, 190, 255, 255)


def star(d, cx, cy, r, c, o):
    d.polygon([(cx, cy - r), (cx + 1, cy - 1), (cx + r, cy), (cx + 1, cy + 1), (cx, cy + r), (cx - 1, cy + 1), (cx - r, cy), (cx - 1, cy - 1)], fill=c, outline=o)


def paimon():
    def cleave(d):
        for i in range(14):
            d.point((1 + i, 14 - i), RED)
            d.point((2 + i, 14 - i), DK)
            d.point((i, 14 - i), WH if i % 3 == 0 else RED)
        d.line([(3, 2), (13, 12)], fill=BK)
    def cross(d):
        d.rectangle([7, 1, 8, 14], fill=RED)
        d.rectangle([2, 5, 13, 6], fill=RED)
        d.rectangle([7, 4, 8, 7], fill=WH)
    def stars(d):
        star(d, 8, 8, 7, BK, RED)
        star(d, 8, 8, 3, DK, DK)
    def spears(d):
        d.ellipse([3, 0, 12, 5], outline=GD)
        for x in (3, 7, 11):
            d.line([(x + 1, 6), (x + 1, 14)], fill=RED)
            d.point((x + 1, 15), WH)
    def cut3(d):
        for k in range(3):
            d.line([(1 + k * 4, 14), (5 + k * 4, 2)], fill=RED)
            d.line([(2 + k * 4, 14), (6 + k * 4, 2)], fill=DK)
    def shards(d):
        for x, y in ((3, 2), (8, 5), (12, 1), (5, 9), (11, 10)):
            d.polygon([(x, y), (x + 1, y + 3), (x, y + 5), (x - 1, y + 3)], fill=VI, outline=LV)
    def chain(d):
        for i, (x, y) in enumerate(((3, 3), (8, 6), (12, 10))):
            star(d, x, y, 3, LV, VI)
        d.line([(3, 3), (12, 10)], fill=VI)
    def nova(d):
        d.ellipse([4, 4, 11, 11], fill=LV, outline=WH)
        for a, b in (((8, 0), (8, 3)), ((8, 12), (8, 15)), ((0, 8), (3, 8)), ((12, 8), (15, 8)), ((2, 2), (4, 4)), ((13, 2), (11, 4)), ((2, 13), (4, 11)), ((13, 13), (11, 11))):
            d.line([a, b], fill=VI)
    return {'paimon': [draw(f) for f in (cleave, cross, stars, spears)], 'paimon_gem': [draw(f) for f in (cut3, shards, chain, nova)]}


def main():
    os.makedirs(OUT, exist_ok=True)
    sets = {k: [load(s) for s in v] for k, v in ICONS.items()}
    sets.update(paimon())
    for name, imgs in sets.items():
        for i, img in enumerate(imgs):
            img.save(os.path.join(OUT, f'{name}_{i}.png'))
    print('wrote', sum(len(v) for v in sets.values()), 'icons to', OUT)


if __name__ == '__main__':
    main()
