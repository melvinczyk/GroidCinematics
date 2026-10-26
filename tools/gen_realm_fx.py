#!/usr/bin/env python3
"""The Realm Warden's overload art: its own glow and booster-flame textures turned red, and Travel Optics' coral bolts.

  python3 tools/gen_realm_fx.py

Takes realm_warden_glow.png (the blue of its seams and eyes) and realm_warden_exhaust.png (the booster's orange flame) out of
the eeeabsmobs jar in libs/, keeps every pixel's brightness and shape, and swings the hue to the overload's red (the white-hot
cores stay near white, a little pink). Writes textures/entity/realm/realm_warden_glow_red.png and realm_warden_exhaust_red.png.
Also copies Travel Optics' blue and red coral bolts (the ground geysers of the Warden's waking and its overload) as
textures/entity/realm/coral_bolt_blue.png / coral_bolt_red.png, since that mod is not on the dev classpath.
"""
import colorsys
import glob
import io
import os
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/textures/entity/realm')
SRC = 'assets/eeeabsmobs/textures/entity/'


def jar(name='eeeabsmobs'):
    found = sorted(glob.glob(os.path.join(ROOT, 'libs', name + '-*.jar')))
    if not found:
        raise SystemExit('no ' + name + ' jar in libs/')
    return found[-1]


def redden(im, hue=0.0, sat_boost=1.15):
    im = im.convert('RGBA')
    px = im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            # near-white cores keep most of their whiteness; everything else goes to the red
            s2 = min(1.0, s * sat_boost) * (0.35 if l > 0.85 else 1.0)
            r2, g2, b2 = colorsys.hls_to_rgb(hue, min(1.0, l * 1.05), s2)
            px[x, y] = (round(r2 * 255), round(g2 * 255), round(b2 * 255), a)
    return im


def main():
    os.makedirs(OUT, exist_ok=True)
    with zipfile.ZipFile(jar()) as z:
        glow = Image.open(io.BytesIO(z.read(SRC + 'realm_warden_glow.png')))
        flame = Image.open(io.BytesIO(z.read(SRC + 'realm_warden_exhaust.png')))
    redden(glow, 0.0, 1.25).save(os.path.join(OUT, 'realm_warden_glow_red.png'))
    redden(flame, 0.985, 1.1).save(os.path.join(OUT, 'realm_warden_exhaust_red.png'))
    with zipfile.ZipFile(jar('traveloptics')) as z:
        for c in ('blue', 'red'):
            with open(os.path.join(OUT, 'coral_bolt_' + c + '.png'), 'wb') as f:
                f.write(z.read('assets/traveloptics/textures/entity/coral_bolt/' + c + '_coral_bolt.png'))
    print('wrote', OUT)


if __name__ == '__main__':
    main()
