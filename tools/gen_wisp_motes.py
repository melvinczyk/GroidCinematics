"""A mote for every Wisp colour: Jaden's Nether Expansion's own wisp sprite, recoloured exactly the way the Wisp's own body texture is.

The body textures (textures/entity/wisp*.png) were painted by taking the base cyan wisp and, per pixel, keeping its brightness and
saturation while turning its hue to the colour's own -- bar the two plain ones, which are the base pushed to a near-white and a near-black.
This does the same to the Nether Expansion mote sprite, so a red Wisp sheds red motes the same shade as its red body, and so on.

Writes assets/groidcinematics/textures/particle/wisp_mote_<colour>_<0..4>.png and the matching particles/wisp_mote_<colour>.json.

Run: python3 tools/gen_wisp_motes.py
"""
import colorsys
import io
import json
import zipfile
from collections import Counter
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ENTITY = ROOT / "GroidWorld/src/main/resources/assets/groidcinematics/textures/entity"
OUT_TEX = ROOT / "GroidWorld/src/main/resources/assets/groidcinematics/textures/particle"
OUT_JSON = ROOT / "GroidWorld/src/main/resources/assets/groidcinematics/particles"

# name, entity-texture suffix (as WispColor), particle name suffix
COLOURS = [
    ("BLUE", "", "cyan"),
    ("GREEN", "_green", "green"),
    ("RED", "_red", "red"),
    ("YELLOW", "_yellow", "yellow"),
    ("ORANGE", "_orange", "orange"),
    ("BLACK", "_black", "black"),
    ("WHITE", "_white", "white"),
    ("PURPLE", "_purple", "purple"),
]

FRAMES = 5


def dominant(im):
    op = [p[:3] for p in im.getdata() if p[3] > 0]
    return Counter(op).most_common(1)[0][0]


def hsv(rgb):
    return colorsys.rgb_to_hsv(rgb[0] / 255, rgb[1] / 255, rgb[2] / 255)


def load_motes():
    jar = next(ROOT.glob("libs/*ether*xpansion*.jar"))
    with zipfile.ZipFile(jar) as z:
        out = []
        for i in range(FRAMES):
            data = z.read(f"assets/netherexp/textures/particle/wisp_{i}.png")
            out.append(Image.open(io.BytesIO(data)).convert("RGBA"))
        return out


def recolour(im, hue, smul, vmul):
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            h, s, v = hsv((r, g, b))
            if hue is not None:
                h = hue
            s = min(1.0, s * smul)
            v = min(1.0, v * vmul)
            r, g, b = colorsys.hsv_to_rgb(h, s, v)
            px[x, y] = (round(r * 255), round(g * 255), round(b * 255), a)
    return im


def main():
    base = Image.open(ENTITY / "wisp.png").convert("RGBA")
    base_dom = dominant(base)
    bh, bs, bv = hsv(base_dom)

    OUT_TEX.mkdir(parents=True, exist_ok=True)
    OUT_JSON.mkdir(parents=True, exist_ok=True)
    motes = load_motes()

    for _, suffix, name in COLOURS:
        if not suffix:                                                  # the plain cyan: kept exactly as the mod painted it
            hue, smul, vmul = None, 1.0, 1.0
        else:
            cd = dominant(Image.open(ENTITY / f"wisp{suffix}.png").convert("RGBA"))
            ch, cs, cv = hsv(cd)
            if name in ("white", "black"):                              # the two plain ones: the base desaturated / darkened
                hue, smul, vmul = ch, cs / max(1e-6, bs), cv / max(1e-6, bv)
            else:                                                       # a colour: its hue, its saturation and brightness kept
                hue, smul, vmul = ch, 1.0, 1.0
        for i in range(FRAMES):
            frame = recolour(motes[i].copy(), hue, smul, vmul)
            frame.save(OUT_TEX / f"wisp_mote_{name}_{i}.png")
        (OUT_JSON / f"wisp_mote_{name}.json").write_text(json.dumps(
            {"textures": [f"groidcinematics:wisp_mote_{name}_{i}" for i in range(FRAMES)]}, indent=2) + "\n")
        print(f"wrote {name}: hue={'base' if hue is None else round(hue * 360, 1)} smul={smul:.3f} vmul={vmul:.3f}")


if __name__ == "__main__":
    main()
