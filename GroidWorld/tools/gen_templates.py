"""The boss armor smithing templates, made the way the pack's are: vanilla's netherite upgrade plaque, the plaque shaded in the set's
material and the arrow in its armor's glow (each colour sampled from textures/models/armor/<set>.png and <set>_glow.png), plus a
small mark of the set. Realm's is EEEAB's own Relicron template; Roaring's and Kaizo's are bielgg_spells' own icons.
Usage: python tools/gen_templates.py [minecraft client jar] [eeeabsmobs jar] [bielgg_spells jar]"""
import sys, os, zipfile, io, glob
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics/textures/item/%s_upgrade_smithing_template.png')

# vanilla's plaque: its five body shades (dark to light) and three arrow shades
BODY = [(52, 14, 14), (81, 21, 21), (101, 40, 40), (114, 50, 50), (133, 66, 66)]
ARROW = [(32, 154, 184), (75, 201, 201), (96, 232, 232)]

# set: (body ramp dark to light, arrow ramp dark to light, {(x, y): colour} marks)
SETS = {
    # gunmetal witherite, the Harbinger's red-orange core, red lights at the corners
    'harbinger': ([(22, 22, 26), (40, 40, 48), (58, 60, 72), (72, 76, 90), (96, 102, 118)],
                  [(150, 20, 40), (220, 50, 45), (245, 120, 40)],
                  {(4, 2): (220, 50, 45), (12, 2): (220, 50, 45), (4, 12): (150, 20, 40), (12, 12): (150, 20, 40)}),
    # the Paladin's pale steel and cyan gem
    'paladin': ([(78, 82, 92), (112, 118, 130), (146, 152, 162), (176, 182, 190), (212, 216, 222)],
                [(24, 96, 120), (48, 160, 170), (60, 225, 225)],
                {(8, 2): (60, 225, 225)}),
    # Helvar's underworld black-teal and the ice light in his helm
    'helvar': ([(4, 10, 12), (12, 24, 26), (20, 36, 38), (28, 48, 50), (42, 66, 68)],
               [(40, 120, 125), (72, 200, 185), (170, 245, 235)],
               {(5, 3): (72, 200, 185), (11, 3): (72, 200, 185)}),
    # the Fairkeepers' stone; Ouros wears its red horns, Boros its ember eyes
    'ouros': ([(40, 4, 4), (72, 8, 4), (104, 16, 6), (134, 24, 8), (168, 40, 14)],
              [(70, 70, 74), (110, 110, 114), (150, 150, 154)],
              {(4, 1): (216, 30, 6), (12, 1): (216, 30, 6)}),
    'boros': ([(26, 26, 30), (46, 46, 50), (66, 66, 70), (84, 84, 88), (110, 110, 114)],
              [(130, 6, 0), (180, 24, 0), (226, 50, 10)],
              {(6, 3): (216, 30, 6), (10, 3): (216, 30, 6)}),
    # the Nameless Guardian's dark stone and pale blue runes
    'nameless': ([(14, 14, 16), (32, 32, 36), (56, 58, 62), (80, 84, 88), (112, 118, 122)],
                 [(48, 130, 180), (96, 172, 214), (170, 220, 230)],
                 {(4, 6): (96, 172, 214), (12, 6): (96, 172, 214)}),
    # the Bone King: blood-black plate, a bone arrow, magma in the seams
    'lux': ([(18, 2, 8), (40, 4, 6), (66, 6, 6), (92, 10, 8), (128, 18, 10)],
            [(150, 136, 110), (206, 194, 164), (238, 230, 206)],
            {(5, 11): (216, 60, 20), (11, 11): (216, 60, 20), (8, 13): (192, 30, 10)}),
    # the Twisted Warden: its sculk-blue hide, the cyan of its tendrils in the arrow, its soul vortex glowing at the top
    'twisted': ([(8, 26, 36), (9, 35, 50), (11, 49, 68), (8, 66, 103), (20, 110, 160)],
                [(0, 111, 213), (16, 136, 244), (122, 224, 255)],
                {(7, 2): (122, 224, 255), (9, 2): (122, 224, 255)}),
    # Sirok, the Sandworm: its sand-gold hide, the red of its maw in the arrow, two of its teeth
    'sandworm': ([(74, 52, 30), (110, 82, 48), (146, 112, 66), (172, 138, 84), (206, 176, 118)],
                 [(92, 22, 22), (140, 36, 32), (190, 60, 48)],
                 {(7, 2): (236, 222, 184), (9, 2): (236, 222, 184)}),
    # Ashlord, the Infernal Dragon: its red scales, the lava under them in the arrow, its yellow eyes
    'dragon': ([(48, 10, 6), (88, 20, 10), (124, 34, 14), (158, 52, 20), (196, 82, 30)],
               [(190, 70, 10), (240, 130, 20), (255, 200, 60)],
               {(5, 2): (255, 214, 0), (11, 2): (255, 214, 0)}),
    # the Tremorzilla: its olive hide, the green of its spines in the arrow, two lit spines
    'tremor': ([(40, 34, 20), (63, 55, 33), (71, 63, 41), (78, 69, 41), (104, 86, 49)],
               [(12, 152, 0), (15, 190, 0), (140, 255, 8)],
               {(5, 2): (140, 255, 8), (11, 2): (140, 255, 8)}),
    # Paimon: the ash-grey of his robe, the gold of his halo and wing edges in the arrow, his two lit eyes
    'paimon': ([(32, 24, 24), (45, 42, 42), (60, 52, 52), (72, 64, 64), (96, 82, 82)],
               [(194, 108, 67), (235, 159, 100), (244, 223, 146)],
               {(5, 2): (244, 223, 146), (11, 2): (244, 223, 146)}),
}


def jar(arg, i, pattern):
    if len(arg) > i and arg[i]:
        return arg[i]
    hits = sorted(glob.glob(os.path.expanduser(pattern)))
    return hits[0] if hits else None


def read(path, entry):
    with zipfile.ZipFile(path) as z:
        return Image.open(io.BytesIO(z.read(entry))).convert('RGBA')


base = read(jar(sys.argv, 1, '~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar'),
            'assets/minecraft/textures/item/netherite_upgrade_smithing_template.png')
for sid, (body, arrow, marks) in SETS.items():
    im = base.copy()
    px = im.load()
    swap = {**dict(zip(BODY, body)), **dict(zip(ARROW, arrow))}
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a and (r, g, b) in swap:
                px[x, y] = (*swap[(r, g, b)], a)
    for (x, y), col in marks.items():
        px[x, y] = (*col, 255)
    im.save(OUT % sid)

eeeab = jar(sys.argv, 2, os.path.join(ROOT, '..', 'libs', 'eeeabsmobs-*.jar'))
read(eeeab, 'assets/eeeabsmobs/textures/item/relicron_upgrade_smithing_template.png').save(OUT % 'realm')

biel = jar(sys.argv, 3, os.path.join(ROOT, '..', 'libs', 'bielgg_spells-*.jar'))
if biel:
    read(biel, 'assets/bielgg_spells/textures/item/roaring_smithing_template.png').save(OUT % 'roaring')
    read(biel, 'assets/bielgg_spells/textures/item/kaizo_armor_upgrade_template.png').save(OUT % 'kaizo')
else:
    print('no bielgg_spells jar: Roaring and Kaizo kept as they are')
