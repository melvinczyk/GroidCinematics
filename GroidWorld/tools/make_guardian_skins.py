"""The Dungeon Guardian's skins (docs/delve/ENCOUNTERS.md, "The Dungeon Guardian").

From Zaevorath's own textures: the element plates are the texels where her Nature and Fire skins differ. They become one grey mask
(plates.png) that the renderer tints with the phase's colour, and her glow layer becomes a grey glow mask (glow.png). The rest of her
body is recoloured per delve set along a low-contrast ramp of the set's material, its shading kept (soft, never per-texel noise).

    python tools/make_guardian_skins.py [--sheet out.png]
"""
import argparse
import os

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "..", "src", "main", "resources", "assets", "traveloptics", "textures", "entity", "zaevorath")
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "groidcinematics", "textures", "entity", "dungeon_guardian")

# dark and light ends of each set's body ramp (the set's own material, sampled from its rooms' blocks)
RAMPS = {
    "toxic": ("#14180f", "#5c6b3a"),            # rusted radrock and moss
    "frozen": ("#1a222c", "#8ea4b8"),           # packed ice and frost
    "tomb": ("#241b11", "#b08f5c"),             # sandstone
    "copper": ("#21150d", "#a8683a"),           # weathered copper
    "stone_labyrinth": ("#1b1b1a", "#8c877d"),  # labyrinth stone
    "magnetic": ("#121622", "#56648a"),         # galena
    "archaion": ("#0c1012", "#36464c"),         # deepslate
    "asterion": ("#26170e", "#b07a3e"),         # bronze
    "draugr": ("#181d22", "#7e8e9a"),           # barrow stone under rime
    "dwemer": ("#26190c", "#c49a4c"),           # dwemer brass
    "sanctum": ("#0f131a", "#44546a"),          # soul slate
}


def hexc(h):
    h = h.lstrip("#")
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


def load(name):
    return np.asarray(Image.open(os.path.join(SRC, name)).convert("RGBA")).astype(float)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--sheet")
    a = ap.parse_args()
    os.makedirs(OUT, exist_ok=True)
    nature, fire, layer = load("zaevorath_nature.png"), load("zaevorath_fire.png"), load("zaevorath_nature_layer.png")
    opaque = nature[..., 3] > 0
    plates = opaque & (np.abs(nature[..., :3] - fire[..., :3]).sum(-1) > 24)

    # plates: the brightness of each plate texel, so the tint keeps the plate's shading
    val = nature[..., :3].max(-1)
    hi = np.percentile(val[plates], 98) if plates.any() else 255
    grey = np.clip(val / hi, 0, 1) * 255
    pm = np.zeros(nature.shape)
    pm[..., 0] = pm[..., 1] = pm[..., 2] = grey
    pm[..., 3] = plates * 255
    Image.fromarray(pm.astype(np.uint8)).save(os.path.join(OUT, "plates.png"), optimize=True)

    lv = layer[..., :3].max(-1)
    lhi = np.percentile(lv[layer[..., 3] > 0], 98) if (layer[..., 3] > 0).any() else 255
    gm = np.zeros(layer.shape)
    gm[..., 0] = gm[..., 1] = gm[..., 2] = np.clip(lv / lhi, 0, 1) * 255
    gm[..., 3] = layer[..., 3]
    Image.fromarray(gm.astype(np.uint8)).save(os.path.join(OUT, "glow.png"), optimize=True)

    body = opaque & ~plates
    lum = nature[..., :3] @ np.array([0.299, 0.587, 0.114])
    lo, top = np.percentile(lum[body], 2), np.percentile(lum[body], 98)
    t = np.clip((lum - lo) / max(top - lo, 1), 0, 1) ** 0.85
    sheet = []
    for sid, (dark, light) in RAMPS.items():
        d, l = hexc(dark), hexc(light)
        out = nature.copy()
        rgb = d + (l - d) * t[..., None]
        out[..., :3] = np.where(body[..., None], rgb, out[..., :3])
        out[..., 3] = np.where(plates, 0, out[..., 3])          # the plates are drawn by the tinted layer
        img = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8))
        img.save(os.path.join(OUT, sid + ".png"), optimize=True)
        sheet.append(img)
    print("wrote", len(RAMPS), "skins, plates.png, glow.png to", os.path.normpath(OUT), "| plate texels:", int(plates.sum()))
    if a.sheet:
        s = 256
        w = Image.new("RGBA", (s * len(sheet), s), (40, 40, 40, 255))
        for i, im in enumerate(sheet):
            w.alpha_composite(im.resize((s, s), Image.NEAREST), (i * s, 0))
        w.save(a.sheet)


if __name__ == "__main__":
    main()
