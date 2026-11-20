"""A contact sheet of keeper arenas from their .nbt (no game): plan at standing height, a section through the middle, colour by material.
    python tools/keepers/arena_sheet.py out.png set [set ...]      (from GroidWorld/)"""
import os, sys, hashlib
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import room_edit
import make_keeper_arenas as K

KEY = [('water', (40, 90, 200)), ('lava', (240, 120, 20)), ('acid', (110, 230, 40)), ('ice', (150, 200, 240)), ('snow', (235, 240, 245)), ('sand', (210, 190, 130)),
       ('glass', (120, 220, 230)), ('lantern', (255, 230, 150)), ('froglight', (255, 230, 150)), ('shroomlight', (255, 190, 90)), ('copper', (190, 110, 70)), ('magma', (200, 80, 20)),
       ('moss', (80, 120, 50)), ('sculk', (20, 90, 100)), ('galena', (80, 90, 120)), ('slate', (60, 80, 100)), ('sandstone', (200, 170, 110)), ('deepslate', (60, 60, 66)),
       ('radrock', (70, 85, 50)), ('mazesteel', (150, 120, 70)), ('ancient', (140, 120, 90)), ('magnet', (200, 60, 90)), ('neodymium', (80, 110, 220)), ('lightning', (230, 150, 60)),
       ('tuff', (110, 110, 100)), ('stone', (130, 130, 128)), ('brick', (120, 110, 100)), ('terracotta', (150, 90, 70)), ('scrap', (110, 100, 90))]

def col(n):
    for k, c in KEY:
        if k in n: return c
    v = int(hashlib.md5(n.encode()).hexdigest()[:6], 16)
    return (90 + v % 60, 90 + (v >> 8) % 60, 90 + (v >> 16) % 60)

def view(R, sid):
    W, H = 105, 49
    S = 4
    im = Image.new('RGB', (W * S * 2 + 30, W * S + 24), (20, 20, 24))
    d = ImageDraw.Draw(im)
    d.text((4, 4), sid, fill=(255, 220, 120))
    for x in range(W):
        for z in range(W):
            top = None
            for y in range(40, 14, -1):
                b = R.b.get((x, y, z))
                if b and 'air' not in b[0]: top = (y, b[0]); break
            if top is None: continue
            c = col(top[1]); sh = 0.55 + 0.45 * min(1, max(0, (top[0] - 15) / 26))
            d.rectangle([x * S, 20 + z * S, x * S + S - 1, 20 + z * S + S - 1], fill=tuple(int(v * sh) for v in c))
    ox = W * S + 30
    for x in range(W):
        for y in range(H):
            b = R.b.get((x, y, 52))
            if b and 'air' not in b[0] and not (y < 8):
                d.rectangle([ox + x * S, 20 + (H - y) * S, ox + x * S + S - 1, 20 + (H - y) * S + S - 1], fill=col(b[0]))
    return im

if __name__ == '__main__':
    out, ids = sys.argv[1], sys.argv[2:]
    ims = []
    for s in ids:
        name = 'toxic/delve/zaevorath_lab' if s == 'toxic' else K.SETS[s].folder + '/keeper_arena'
        ims.append(view(room_edit.load(name), s))
    w = max(i.width for i in ims); h = sum(i.height for i in ims)
    sheet = Image.new('RGB', (w, h)); y = 0
    for i in ims: sheet.paste(i, (0, y)); y += i.height
    sheet.save(out)
