"""Soul props from the Nether Expansion mod's own art (Jaden's block models and wisp texture; docs/THIRD_PARTY.md): the three-candle cluster and the wisp.

  python tools/keepers/ne_port.py          run from GroidWorld/; reads ../libs/Jadens-Nether-Expansion-2.3.5.jar

soul_candle: block model netherexp:block/soul_candle/north/three_lit converted element by element to a geo (its own UVs), on a base slab of its soul slate tiles.
soul_wisp: the wisp entity's own 32x32 texture on a head box (uv origin 0,0) with a tail of rings cut from the strip at the bottom of the texture."""
import json, os, zipfile, io, sys
from PIL import Image
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
JAR = os.path.join(ROOT, "..", "libs", "Jadens-Nether-Expansion-2.3.5.jar")
RES = os.path.join(ROOT, "src", "main", "resources", "assets", "groidcinematics")
GEO, TEX = os.path.join(RES, "geo", "keeper"), os.path.join(RES, "textures", "entity", "keeper")
FACES = ("north", "east", "south", "west", "up", "down")


def glow_of(img, hue_cyan=True):
    a = np.asarray(img.convert("RGBA")).astype(int)
    m = (a[..., 2] > 150) & (a[..., 0] < 190) & (a[..., 3] > 0)
    out = np.zeros_like(a, dtype=np.uint8)
    out[m] = a[m].astype(np.uint8)
    out[m, 3] = 255
    return Image.fromarray(out)


def save(kind, geo, img, glow):
    os.makedirs(GEO, exist_ok=True); os.makedirs(TEX, exist_ok=True)
    json.dump(geo, open(os.path.join(GEO, kind + ".geo.json"), "w"), indent=1)
    img.save(os.path.join(TEX, kind + ".png"))
    glow.save(os.path.join(TEX, kind + "_glowmask.png"))


def geo_doc(kind, w, h, cubes):
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + kind, "texture_width": w, "texture_height": h,
            "visible_bounds_width": 4, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1, 0]}, "bones": [{"name": "root", "pivot": [0, 0, 0], "cubes": cubes}]}]}


def candle():
    z = zipfile.ZipFile(JAR)
    model = json.loads(z.read("assets/netherexp/models/block/soul_candle/north/three_lit.json"))
    tex = Image.open(io.BytesIO(z.read("assets/netherexp/textures/block/soul_candle_lit.png"))).convert("RGBA")
    slate = Image.open(io.BytesIO(z.read("assets/netherexp/textures/block/chiseled_soul_slate_tiles.png"))).convert("RGBA")
    atlas = Image.new("RGBA", (32, 16))
    atlas.paste(tex, (0, 0)); atlas.paste(slate, (16, 0))
    # the cluster sits in a corner of its block (x 1.5..14.5, z 2.5..14.5): centre it on the prop's origin
    cubes = []
    for e in model["elements"]:
        f, t = e["from"], e["to"]
        c = {"origin": [f[0] - 8, f[1] + 2, f[2] - 8], "size": [t[0] - f[0], t[1] - f[1], t[2] - f[2]], "uv": {}}
        r = e.get("rotation")
        if r and r.get("angle"):
            o = r["origin"]
            c["pivot"] = [o[0] - 8, o[1] + 2, o[2] - 8]
            c["rotation"] = [0, -r["angle"], 0]
        for fk in FACES:
            fc = e["faces"].get(fk)
            if fc:
                u0, v0, u1, v1 = fc["uv"]
                c["uv"][fk] = {"uv": [u0, v0], "uv_size": [u1 - u0, v1 - v0]}
        cubes.append(c)
    # a base slab of the Sanctum's own soul slate under the candles
    base = {"origin": [-8, 0, -8], "size": [16, 2, 16], "uv": {}}
    for fk, (w, h) in zip(FACES, ((16, 2), (16, 2), (16, 2), (16, 2), (16, 16), (16, 16))):
        base["uv"][fk] = {"uv": [16, 0], "uv_size": [w, h]}
    cubes.append(base)
    save("soul_candle", geo_doc("soul_candle", 32, 16, cubes), atlas, glow_of(atlas.crop((0, 0, 16, 16))).resize((16, 16)) if False else _pad(glow_of(tex), 32, 16))


def _pad(img, w, h):
    c = Image.new("RGBA", (w, h)); c.paste(img, (0, 0)); return c


def wisp():
    z = zipfile.ZipFile(JAR)
    img = Image.open(io.BytesIO(z.read("assets/netherexp/textures/entity/wisp.png"))).convert("RGBA")
    glow = Image.open(io.BytesIO(z.read("assets/netherexp/textures/entity/wisp_glow.png"))).convert("RGBA")
    # the unused cyan head texels double as glow: the whole thing glows a little, the face most
    g = np.asarray(img).copy()
    g[..., 3] = np.where(g[..., 3] > 0, 255, 0)
    gl = np.asarray(glow).copy()
    cubes = [{"origin": [-4, 0, -4], "size": [8, 8, 8], "uv": {"north": {"uv": [8, 8], "uv_size": [8, 8]}, "south": {"uv": [24, 8], "uv_size": [8, 8]},
                                                          "east": {"uv": [16, 8], "uv_size": [8, 8]}, "west": {"uv": [0, 8], "uv_size": [8, 8]},
                                                          "up": {"uv": [8, 0], "uv_size": [8, 8]}, "down": {"uv": [16, 0], "uv_size": [8, 8]}}}]
    y = -1
    for i, w in enumerate((6, 4, 3)):                      # a tail of rings trailing behind (+z), cut from the strip at the foot of the texture
        z0 = 4 + i * 3
        cubes.append({"origin": [-w / 2, 2.5 - i * 0.5, z0], "size": [w, 3, 3],
                      "uv": {"north": {"uv": [0, 25], "uv_size": [8, 3]}, "south": {"uv": [8, 25], "uv_size": [8, 3]}, "east": {"uv": [16, 25], "uv_size": [3, 3]},
                             "west": {"uv": [24, 25], "uv_size": [3, 3]}, "up": {"uv": [0, 25], "uv_size": [8, 3]}, "down": {"uv": [0, 25], "uv_size": [8, 3]}}})
    gmask = np.zeros_like(g)
    m = g[..., 3] > 0
    gmask[m] = g[m]
    gmask[..., 3] = np.where((np.asarray(glow)[..., 3] > 0) | (g[..., 0] > 200), 255, 0)      # eyes and the pale streaks
    save("soul_wisp", geo_doc("soul_wisp", 32, 32, cubes), img, Image.fromarray(gmask))


def build(kind):
    {"soul_candle": candle, "soul_wisp": wisp}[kind]()
    print(kind, "from Nether Expansion")


if __name__ == "__main__":
    for k in ("soul_candle", "soul_wisp"):
        build(k)
