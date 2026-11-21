"""GROID: the fire sprite sheet for the KOTM swarm effects (Vissiyah's Wing Cyclone): 4 flame frames (rows) x 3 heats (columns: hot, warm, cool),
12x16 cells, the codixel ember ramp (5 flat colours, no dither). The mod draws hundreds of these as camera-facing sprites. Usage: python tools/vfx_art/fire_swarm.py"""
import math, numpy as np
from PIL import Image
PAL = [(44, 7, 23), (129, 14, 27), (223, 54, 12), (238, 166, 89), (242, 231, 176)]
W, H = 12, 16

def lick(f, shift):
    im = np.zeros((H, W, 4), np.uint8)
    for y in range(H):
        t = y / (H - 1)                      # 0 tip .. 1 base
        half = (W / 2) * (math.sin(min(1, t * 1.25) * math.pi * .5) ** .9) * (math.cos(max(0, t - .62) / .38 * math.pi * .5) ** .7)
        sway = math.sin(f * math.pi / 2 + t * 2.2) * (1 - t) * W * .35
        for x in range(W):
            d = abs(x + .5 - W / 2 - sway)
            if d <= half:
                v = t * .55 + (1 - d / max(half, .01)) * .55
                i = 4 if v > .95 else 3 if v > .72 else 2 if v > .45 else 1 if v > .2 else 0
                im[y, x] = (*PAL[max(0, i - shift)], 255)
    return im

sheet = Image.new("RGBA", (W * 3, H * 4))
for f in range(4):
    for s in range(3):
        sheet.paste(Image.fromarray(lick(f, s)), (s * W, f * H))
out = "src/main/resources/assets/groidcinematics/textures/kotm/fx/swarm_fire.png"
sheet.save(out); print(out, sheet.size)
