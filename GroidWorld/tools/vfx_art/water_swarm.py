"""GROID: the water sprite sheet for the KOTM swarm effects (Titanoserpant's Undertow): 4 spout frames (rows) x 3 shades (columns: foam-bright, mid, deep),
12x16 cells, a hue-shifted water ramp of 5 flat colours (deep blue-violet shadow to warm foam), no dither, a foam cap and a lit edge on the left (light from the top left).
The mod draws hundreds of these as camera-facing upright sprites (KSwarm.water). Usage: python tools/vfx_art/water_swarm.py [--preview out.png]"""
import math, sys
import numpy as np
from PIL import Image

PAL = [(12, 22, 62), (20, 62, 124), (38, 124, 170), (118, 198, 212), (236, 248, 244)]   # shadow (cool violet) .. foam (warm white)
W, H = 12, 16


def spout(f, shift):
    """One water droplet-plume: a teardrop (round belly, a tip that leans along the spin), a bright window highlight on the lit upper left, a foam rim on the lit
    edge and a dark core low on the right; frame f stretches and squashes it and drops a satellite droplet."""
    im = np.zeros((H, W, 4), np.uint8)
    cy = 10.2 + [0, -.6, .4, -.2][f]              # belly centre
    ry = 5.2 + [0, .7, -.5, .3][f]
    rx = 4.3 + [0, -.4, .5, -.1][f]
    lean = [0, .9, .3, -.7][f]                    # the tip leans
    for y in range(H):
        for x in range(W):
            dx = x + .5 - W / 2
            if y >= cy:
                k = (y + .5 - cy) / ry
                half = rx * math.sqrt(max(0, 1 - k * k))
                off = 0
            else:
                k = (cy - (y + .5)) / (cy + .5)                 # 0 at the belly .. 1 at the tip
                half = rx * (1 - k) ** 1.25
                off = lean * k * k * 3.2
            if abs(dx - off) > half or half < .35:
                continue
            u = (dx - off) / max(half, .01)                     # -1 lit edge .. +1 shaded edge
            v = .5 - u * .34 + ((y - cy) / ry) * -.16
            i = 2 + (1 if v > .62 else 0) - (1 if v < .38 else 0) - (1 if u > .55 and y > cy - 2 else 0)
            if u < -.62:                                        # the foam rim on the lit edge
                i = 3
            if x == int(W / 2 - 2.3 + off) and cy - 3 <= y <= cy - 1:   # the window highlight
                i = 4
            if y < cy - 5.5:                                    # a foam tip
                i = max(i, 3)
            im[y, x] = (*PAL[max(0, min(4, i - shift))], 255)
    if f in (1, 3):                                             # a satellite droplet
        sx, sy = (9, 2) if f == 1 else (2, 3)
        im[sy, sx] = (*PAL[max(0, 3 - shift)], 255)
    return im


def build():
    sheet = Image.new("RGBA", (W * 3, H * 4))
    for f in range(4):
        for s in range(3):
            sheet.paste(Image.fromarray(spout(f, s)), (s * W, f * H))
    return sheet


if __name__ == '__main__':
    s = build()
    if '--preview' in sys.argv:
        out = sys.argv[sys.argv.index('--preview') + 1]
        big = Image.new('RGBA', (s.width * 8 + 8, s.height * 8 + 8), (28, 30, 38, 255))
        big.alpha_composite(s.resize((s.width * 8, s.height * 8), Image.NEAREST), (4, 4))
        big.save(out)
        print(out)
    else:
        out = "src/main/resources/assets/groidcinematics/textures/kotm/fx/swarm_water.png"
        s.save(out)
        print(out, s.size)
