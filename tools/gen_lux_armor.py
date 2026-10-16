#!/usr/bin/env python3
"""The Bone King's armor (Luxtructosaurus set): Travel Optics' Tectonic Crest model, made ours.

  python3 tools/gen_lux_armor.py

Takes the Tectonic Crest geo/texture out of the traveloptics jar (libs/ or a pack instance), drops its hood, adds a bone brow and fangs
to the helm, runs a bone ridge down the back, and
repaints everything in the Luxtructosaurus's own palette: charcoal plate, blood-red flesh, ivory bone, its molten seams now
crimson with the soul-blue of its eyes at the hottest points. Writes geo/armor/lux.geo.json,
textures/models/armor/lux[_glow].png and animations/armor/lux.animation.json.
"""
import colorsys
import glob
import io
import json
import os
import random
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
INSTANCES = os.path.expanduser('~/Documents/curseforge/minecraft/Instances')

# the Luxtructosaurus's palette (sampled from alexscaves' luxtructosaurus.png)
PLATE = [(14, 12, 16), (25, 21, 27), (36, 34, 40), (51, 50, 54), (70, 68, 72), (92, 90, 94)]
FLESH = [(31, 4, 8), (56, 6, 14), (90, 9, 19), (113, 16, 27), (140, 18, 24)]
SEAM = [(72, 6, 10), (130, 12, 16), (179, 16, 12), (226, 52, 40), (255, 112, 92)]
SOUL = [(73, 81, 154), (106, 116, 206), (170, 186, 255), (220, 230, 255)]
BONE = [(110, 94, 80), (142, 122, 104), (174, 153, 138), (191, 186, 164), (222, 216, 196)]


def jar(pattern):
    found = sorted(glob.glob(os.path.join(ROOT, 'libs', pattern))) or sorted(glob.glob(os.path.join(INSTANCES, '*', 'mods', pattern)))
    if not found:
        raise SystemExit(f'missing {pattern} (put it in libs/)')
    return zipfile.ZipFile(found[-1])


def ramp(grad, t):
    t = max(0.0, min(1.0, t)) * (len(grad) - 1)
    i = min(int(t), len(grad) - 2)
    return tuple(round(a + (b - a) * (t - i)) for a, b in zip(grad[i], grad[i + 1]))


def lum(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255


def repaint(src):
    """Base and glow: the Tectonic texture recoloured by what each pixel is (plate, flesh, molten seam, bone)."""
    base, glow = Image.new('RGBA', (128, 64)), Image.new('RGBA', (128, 64))
    for y in range(64):
        for x in range(64):
            c = src.getpixel((x, y))
            if not c[3]:
                continue
            h, s, v = colorsys.rgb_to_hsv(*(k / 255 for k in c[:3]))
            l = lum(c)
            if s > 0.55 and v > 0.6 and 0.0 <= h < 0.18:          # molten: crimson, white-hot cores turn soul-blue
                hot = (v - 0.6) / 0.4 * 0.5 + max(0.0, h - 0.05) * 4
                col = ramp(SOUL, (hot - 0.85) / 0.4) if hot > 0.85 else ramp(SEAM, hot / 0.85)
                glow.putpixel((x, y), col + (255,))
            elif s > 0.4 and (h < 0.05 or h > 0.9):               # dark red flesh
                col = ramp(FLESH, v / 0.6)
            elif s < 0.3 and v > 0.55:                            # bone
                col = ramp(BONE, (v - 0.55) / 0.45)
            else:                                                 # plate
                col = ramp(PLATE, l / 0.45)
            base.putpixel((x, y), col + (c[3],))
    return base, glow


# ---------------------------------------------------------------- new parts (painted into the free right half, x >= 64)
class Atlas:
    def __init__(self, base, glow):
        self.base, self.glow, self.x, self.y, self.row = base, glow, 64, 0, 0
        self.rng = random.Random(7)

    def patch(self, w, h, paint):
        w, h = max(1, round(w)), max(1, round(h))
        if self.x + w > 128:
            self.x, self.y, self.row = 64, self.y + self.row + 1, 0
        u, v = self.x, self.y
        for j in range(h):
            for i in range(w):
                paint(self, u + i, v + j, i, j, w, h)
        self.x += w + 1
        self.row = max(self.row, h)
        return u, v

    def bone_face(self, w, h, tip=False):
        def paint(a, px, py, i, j, w, h):
            t = 1 - j / max(1, h - 1) * 0.55 + a.rng.uniform(-0.08, 0.08)
            if tip:
                t += 0.2 * (1 - j / max(1, h))
            a.base.putpixel((px, py), ramp(BONE, t) + (255,))
        return self.patch(w, h, paint)

    def seam_face(self, w, h):
        def paint(a, px, py, i, j, w, h):
            col = ramp(SEAM, 0.55 + a.rng.uniform(-0.2, 0.25))
            a.base.putpixel((px, py), col + (255,))
            a.glow.putpixel((px, py), col + (255,))
        return self.patch(w, h, paint)


def faces(atlas, size, kind='bone'):
    """Per-face uv for a cube of this size, each face its own painted patch."""
    sx, sy, sz = size
    dims = {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}
    out = {}
    for f, (w, h) in dims.items():
        w, h = max(1, round(w)), max(1, round(h))
        u, v = atlas.seam_face(w, h) if kind == 'seam' else atlas.bone_face(w, h, tip=f in ('north', 'south', 'east', 'west'))
        out[f] = {'uv': [u, v], 'uv_size': [w, h]}
    return out


def cube(atlas, origin, size, rot=None, pivot=None, kind='bone', inflate=None):
    c = {'origin': list(origin), 'size': list(size), 'uv': faces(atlas, size, kind)}
    if rot:
        c['rotation'], c['pivot'] = list(rot), list(pivot)
    if inflate:
        c['inflate'] = inflate
    return c


def brow_and_jaw(atlas):
    """Bone added to the Tectonic helm: a brow band across the forehead and two fangs at the jaw."""
    cubes = [cube(atlas, (-4.5, 29.4, -4.95), (9, 1.2, 1))]
    for s in (-1, 1):
        cubes.append(cube(atlas, (3.3 * s - 0.5, 24.2, -4.75), (1, 2.2, 0.6)))
    return cubes


def spine(atlas):
    """Vertebrae down the back, a molten seam between each."""
    cubes = []
    for i, y in enumerate((21.5, 18.5, 15.5, 12.5)):
        w = 2.0 - i * 0.25
        cubes.append(cube(atlas, (-w / 2, y, 2.6), (w, 2, 1.6), rot=(18, 0, 0), pivot=(0, y, 2.6)))
        cubes.append(cube(atlas, (-w / 4, y - 0.8, 2.4), (w / 2, 0.8, 0.8), kind='seam'))
    return cubes


def main():
    z = jar('traveloptics-*.jar')
    geo = json.loads(z.read('assets/traveloptics/geo/tectonic_crest.geo.json'))
    src = Image.open(io.BytesIO(z.read('assets/traveloptics/textures/models/armor/tectonic_crest.png'))).convert('RGBA')
    base, glow = repaint(src)
    atlas = Atlas(base, glow)

    model = geo['minecraft:geometry'][0]
    model['description'].update(identifier='geometry.groidcinematics.lux', texture_width=128, texture_height=64)
    model['bones'] = [b for b in model['bones'] if b['name'] != 'hood']
    for b in model['bones']:
        if b['name'] == 'armorHead':
            b['cubes'] += brow_and_jaw(atlas)
        elif b['name'] == 'armorBody':
            b['cubes'] += spine(atlas)

    json.dump(geo, open(os.path.join(RES, 'geo/armor/lux.geo.json'), 'w'), indent=1)
    base.save(os.path.join(RES, 'textures/models/armor/lux.png'))
    glow.save(os.path.join(RES, 'textures/models/armor/lux_glow.png'))
    json.dump({'format_version': '1.8.0', 'animations': {'idle': {'loop': True, 'animation_length': 1.0, 'bones': {}}}},
              open(os.path.join(RES, 'animations/armor/lux.animation.json'), 'w'), indent=1)


if __name__ == '__main__':
    main()
