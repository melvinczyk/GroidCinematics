"""The boss armor smithing templates: one frame (the Harbinger's), recoloured per set. Realm's is EEEAB's own Relicron template.
Usage: python tools/gen_templates.py [path to eeeabsmobs jar]"""
import sys, zipfile, io
from PIL import Image

OUT = 'src/main/resources/assets/groidcinematics/textures/item/%s_upgrade_smithing_template.png'
ACCENT = {
    'harbinger': (250, 70, 50),    # red
    'roaring': (238, 238, 244),    # black and white
    'kaizo': (150, 215, 255),      # the blizzard's ice blue
    'paladin': (50, 225, 235),     # cyan
    'helvar': (160, 60, 255),      # soul purple
    'ouros': (255, 120, 25),       # orange
    'boros': (225, 40, 125),       # magenta
    'nameless': (60, 130, 255),    # blue
    'lux': (255, 205, 45),         # gold
}
FRAME = {(250, 70, 50), (255, 70, 50)}

base = Image.open(OUT % 'harbinger').convert('RGBA')
for sid, col in ACCENT.items():
    im = base.copy()
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if (r, g, b) in FRAME:
                px[x, y] = (*col, a)
    im.save(OUT % sid)

jar = sys.argv[1] if len(sys.argv) > 1 else 'libs/eeeabsmobs-0.98.1.jar'
with zipfile.ZipFile(jar) as z:
    Image.open(io.BytesIO(z.read('assets/eeeabsmobs/textures/item/relicron_upgrade_smithing_template.png'))).convert('RGBA').save(OUT % 'realm')
