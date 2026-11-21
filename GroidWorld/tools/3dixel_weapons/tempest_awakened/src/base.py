"""The Reforged Tempest, loaded as 3dixel parts so the new model can be built on top of it.

The pack's model is 123 sub-unit voxel boxes on a 128x128 atlas, all in one plane. Everything here is scaled by 8, so one unit is one
voxel of the pack model (a 0.125-unit box becomes a 1-unit cube) and the wheel is ~48 units wide: the extension in model.py is drawn in
the same grid. The model is re-centred on the origin.
"""
import json
import math
import os
import zipfile
from io import BytesIO

import numpy as np
from PIL import Image

from kit import face_size, part

PACK = "/Users/nicholasburczyk/Documents/curseforge/minecraft/Instances/Groid Pack OG/resourcepacks/Simply Swords Reforged v2.1.zip"
S = 8  # 3dixel units per pack unit


# The awakened metal: the pack's forged gold and blued steel pulled into a deep violet cosmos. The hue is replaced, the light and
# shade of the original pixels are kept, so the pack's own modelling survives the recolour.
COSMIC = ((276.0, 0.46), (248.0, 0.42), (308.0, 0.55))   # gold -> violet, steel -> indigo, the red seam -> magenta


def _dust(u, v, seed=0):
    """A stable pseudo-random in 0..1 for a texel, so the star dust lands in the same place every build."""
    h = math.sin((u * 12.9898 + v * 78.233 + seed * 37.719) * 43758.5453)
    return h - math.floor(h)


def cosmic(col, u=0.0, v=0.0):
    import colorsys

    r, g, b = col[:3]
    dust = _dust(u, v)
    if dust < 0.013 and max(r, g, b) > 0.4:
        return np.array([1.0, 0.96, 1.0, col[3]])      # a star caught in the metal
    h, sat, v = colorsys.rgb_to_hsv(r, g, b)
    if sat < 0.12:
        return col
    hue = h * 360
    if 15 <= hue <= 75:
        th, ts = COSMIC[0]
    elif 170 <= hue <= 260:
        th, ts = COSMIC[1]
    elif hue <= 15 or hue >= 340:
        th, ts = COSMIC[2]
    else:
        th, ts = COSMIC[0]
    nh = (th + (hue - 30) * 0.06) / 360.0           # a little of the original hue survives, so the ramps do not flatten
    ns = ts * (0.55 + 0.55 * sat)
    nv = min(1.0, 0.10 + 0.80 * (v ** 1.9))          # the darks stay deep: a night-sky weapon, not a pink one
    nr, ng, nb = colorsys.hsv_to_rgb(nh % 1.0, ns, nv)
    if v > 0.84:                                     # the hottest pixels go pale lilac, like starlight
        k = (v - 0.84) / 0.16
        nr, ng, nb = nr + (0.96 - nr) * k * 0.7, ng + (0.92 - ng) * k * 0.7, nb + (1.0 - nb) * k * 0.5
    return np.array([nr, ng, nb, col[3]])


def _read_zip(path, name):
    with zipfile.ZipFile(path) as z:
        return z.read(name)


def _sources():
    base = os.path.dirname(os.path.abspath(__file__))
    cache = os.path.join(base, "..", "..")
    jpath = os.path.join(cache, "tempest_base.json")
    ppath = os.path.join(cache, "tempest_base.png")
    if False and os.path.exists(jpath) and os.path.exists(ppath):
        return json.load(open(jpath)), Image.open(ppath).convert("RGBA")
    model = json.loads(_read_zip(PACK, "assets/simplyswords/models/item/tempest.json"))
    atlas = Image.open(BytesIO(_read_zip(PACK, "assets/simplyswords/textures/item/tempest.png"))).convert("RGBA")
    return model, atlas


def load(recolor=True):
    model, atlas = _sources()
    px = np.array(atlas, dtype=float) / 255.0
    W, H = atlas.size

    def sample(u, v):
        # Minecraft UVs are 0..16 whatever the atlas resolution
        return px[int(v / 16 * H) % H, int(u / 16 * W) % W]

    els = model["elements"]
    cx = (min(e["from"][0] for e in els) + max(e["to"][0] for e in els)) / 2
    cy = (min(e["from"][1] for e in els) + max(e["to"][1] for e in els)) / 2

    def pt(v):
        return ((v[0] - cx) * S, (v[1] - cy) * S, (v[2] - 8) * S)

    parts = []
    for e in els:
        f, t = pt(e["from"]), pt(e["to"])
        tex = {k: None for k in ("front", "back", "right", "left", "top", "bottom")}
        for name, fc in e["faces"].items():
            key = {"north": "front", "south": "back", "east": "right", "west": "left", "up": "top", "down": "bottom"}[name]
            fh, fw = face_size(f, t, key)
            fh, fw = max(1, int(round(fh))), max(1, int(round(fw)))
            u0, v0, u1, v1 = fc["uv"]
            img = np.zeros((fh, fw, 4))
            clear = True
            for r in range(fh):
                for c in range(fw):
                    su = u0 + (u1 - u0) * ((c + 0.5) / fw)
                    sv = v0 + (v1 - v0) * ((r + 0.5) / fh)
                    src = sample(su, sv)
                    col = cosmic(src, su, sv) if recolor else src
                    img[r, c, :3] = col[:3]
                    hot = col[:3].max()
                    img[r, c, 3] = 0.0 if src[3] < 0.35 else (2.0 if hot > 0.86 else 1.0)
                    clear = clear and src[3] < 0.35
            tex[key] = None if clear else img
        tr = []
        rot = e.get("rotation") or {}
        if rot.get("angle"):
            o = pt(rot["origin"])
            ang, axis = rot["angle"], rot["axis"]
            tr.append((o, {"x": (ang, 0, 0), "y": (0, ang, 0), "z": (0, 0, ang)}[axis]))
        parts.append(part(f, t, tex, tr))
    return parts


def rim_point(angle, extra=0.0):
    """The outermost point of the pack model along a direction: where a new blade must be rooted."""
    rad = math.radians(angle)
    d = np.array([math.cos(rad), math.sin(rad), 0.0])
    cand = [np.array(v) for q in load() for v in (q["from"], q["to"])]
    best = max(cand, key=lambda v: (v[0] * d[0] + v[1] * d[1]))
    return tuple(best + d * extra)


def palettes(ramp=9):
    """The pack texture's own colour ramps, so anything added to the model is forged from the same metal."""
    _, atlas = _sources()
    px = np.array(atlas, dtype=float) / 255.0
    flat = px.reshape(-1, 4)
    flat = flat[flat[:, 3] > 0.5]
    import colorsys

    buckets = {"gold": [], "steel": []}
    for r, g, b, _ in flat:
        h, s, v = colorsys.rgb_to_hsv(r, g, b)
        hues = h * 360
        if v < 0.12:
            continue
        key = "gold" if 15 <= hues <= 70 and s > 0.25 else ("steel" if 170 <= hues <= 250 else None)
        if key:
            buckets[key].append((v, (r, g, b)))
    out = {}
    for key, vals in buckets.items():
        vals.sort()
        out[key] = [np.array(vals[min(len(vals) - 1, int((i + 0.5) / ramp * len(vals)))][1]) for i in range(ramp)] if vals else []
    return out


if __name__ == "__main__":
    print(len(load()), "parts")
    for k, v in palettes().items():
        print(k, ["#%02x%02x%02x" % tuple(int(c * 255) for c in col) for col in v])
