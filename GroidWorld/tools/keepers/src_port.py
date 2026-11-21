"""Props from the pack's own mods' models (the owner: hand-made, from source art, not generated): block models converted element by element (their own UVs and textures
packed in one atlas), and entity geos copied whole. Run from GroidWorld/:  python tools/keepers/src_port.py [kind ...]

Sources: the Groid Pack instance's mods/ (block models: Alex's Caves magnets, The Graveyard's bone staff and rib cage, Spelunker's Charm rock piles, Yazz's twisted shrieker,
Dungeon Now Loading's coiling stone pillar) and this repo's own ported geos (Block Factory's Bosses' ice spikes, Antarchy's steam geyser, the Asterion brazier and obelisk).
docs/THIRD_PARTY.md lists them."""
import glob, io, json, math, os, sys, zipfile
from PIL import Image
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
MODS = "/Users/nicholasburczyk/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods"
RES = os.path.join(ROOT, "src", "main", "resources", "assets", "groidcinematics")
GEO, TEX = os.path.join(RES, "geo", "keeper"), os.path.join(RES, "textures", "entity", "keeper")
FACES = ("north", "east", "south", "west", "up", "down")
_jars = {}


def jar(prefix):
    if prefix not in _jars:
        _jars[prefix] = zipfile.ZipFile(glob.glob(os.path.join(MODS, prefix + "*.jar"))[0])
    return _jars[prefix]


def model(j, ns, path):
    z = jar(j)
    m = json.loads(z.read(f"assets/{ns}/models/{path}.json"))
    if "parent" in m and not m["parent"].startswith(("minecraft:block/cube", "block/cube", "minecraft:builtin", "builtin")):
        pns, ppath = (m["parent"].split(":") + [None])[:2] if ":" in m["parent"] else (ns, m["parent"])
        if ppath is None: pns, ppath = ns, m["parent"]
        try:
            p = model(j, pns, ppath)
            tex = dict(p.get("textures", {})); tex.update(m.get("textures", {}))
            m = {**p, **m, "textures": tex}
            if "elements" not in m and "elements" in p: m["elements"] = p["elements"]
        except KeyError:
            pass
    return m


def block(j, ns, path, scale=1.0, yoff=0.0, rot_sign=(-1, -1, 1)):
    """-> (geo cubes, atlas image). Block coordinates 0..16 centred on x/z = 8."""
    z = jar(j)
    m = model(j, ns, path)
    if "elements" not in m:                                  # a plain cube model (column, all): one element from its texture names
        t = m.get("textures", {})
        pick = lambda *ks: next((k for k in ks if k in t), next(iter(t)))
        side, top, bot = pick("side", "north", "all", "wall"), pick("up", "top", "end", "all"), pick("down", "bottom", "end", "all")
        fc = lambda k: {"uv": [0, 0, 16, 16], "texture": "#" + k}
        m["elements"] = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {"north": fc(side), "east": fc(side), "south": fc(side), "west": fc(side), "up": fc(top), "down": fc(bot)}}]
    texs = {}
    def res(k, depth=0):
        v = m["textures"].get(k, k)
        return res(v[1:], depth + 1) if isinstance(v, str) and v.startswith("#") and depth < 8 else v
    tsz = m.get("texture_size", [16, 16])
    keys = []
    for e in m["elements"]:
        for fc in e["faces"].values():
            k = fc["texture"][1:]
            if k not in keys: keys.append(k)
    imgs, x = {}, 0
    H = 0
    for k in keys:
        r = res(k)
        tns, tp = r.split(":") if ":" in r else ("minecraft", r)
        try:
            im = Image.open(io.BytesIO(z.read(f"assets/{tns}/textures/{tp}.png"))).convert("RGBA")
        except KeyError:
            im = Image.new("RGBA", (16, 16), (128, 128, 128, 255))
        if im.height > im.width: im = im.crop((0, 0, im.width, im.width))              # an animation strip: first frame
        im = im.resize((tsz[0], tsz[1]), Image.NEAREST) if im.size != tuple(tsz) else im
        imgs[k] = (x, im); x += im.width; H = max(H, im.height)
    atlas = Image.new("RGBA", (x, H))
    for k, (ox, im) in imgs.items(): atlas.paste(im, (ox, 0))
    cubes = []
    for e in m["elements"]:
        f, t = e["from"], e["to"]
        c = {"origin": [round((f[0] - 8) * scale, 4), round(f[1] * scale + yoff, 4), round((f[2] - 8) * scale, 4)],
             "size": [round((t[0] - f[0]) * scale, 4), round((t[1] - f[1]) * scale, 4), round((t[2] - f[2]) * scale, 4)], "uv": {}}
        r = e.get("rotation")
        if r and r.get("angle"):
            o = r["origin"]
            c["pivot"] = [round((o[0] - 8) * scale, 4), round(o[1] * scale + yoff, 4), round((o[2] - 8) * scale, 4)]
            rot = [0, 0, 0]; rot["xyz".index(r["axis"])] = r["angle"] * rot_sign["xyz".index(r["axis"])]
            c["rotation"] = rot
        for fk in FACES:
            fc = e["faces"].get(fk)
            if not fc: continue
            u0, v0, u1, v1 = fc.get("uv", [0, 0, 16, 16])
            ox = imgs[fc["texture"][1:]][0]
            c["uv"][fk] = {"uv": [u0 + ox, v0], "uv_size": [u1 - u0, v1 - v0]}
        cubes.append(c)
    return cubes, atlas


def geo_doc(kind, w, h, bones):
    return {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + kind, "texture_width": w, "texture_height": h,
            "visible_bounds_width": 6, "visible_bounds_height": 6, "visible_bounds_offset": [0, 2, 0]}, "bones": bones}]}


def clear_glow(kind):
    """A glowmask must match its texture's size: a rebuilt prop drops the old one."""
    os.makedirs(GEO, exist_ok=True); os.makedirs(TEX, exist_ok=True)
    m = os.path.join(TEX, kind + "_glowmask.png")
    if os.path.exists(m): os.remove(m)


def save(kind, geo, img, glow=None):
    clear_glow(kind)
    json.dump(geo, open(os.path.join(GEO, kind + ".geo.json"), "w"), indent=1)
    img.save(os.path.join(TEX, kind + ".png"))
    if glow is not None: glow.save(os.path.join(TEX, kind + "_glowmask.png"))


def from_blocks(kind, parts, glow_cyan=False):
    """parts: [(jar, ns, path, scale, (dx, dy, dz), yaw)] merged into one geo + atlas stacked in a column."""
    cubes_all, atlases, y0 = [], [], 0
    W = 0
    for (j, ns, path, scale, d, yaw) in parts:
        cubes, at = block(j, ns, path, scale, d[1])
        for c in cubes:
            c["origin"][0] += d[0]; c["origin"][2] += d[2]
            if "pivot" in c: c["pivot"][0] += d[0]; c["pivot"][2] += d[2]
            for fk, u in c["uv"].items(): u["uv"][1] += y0
            if yaw:
                c.setdefault("pivot", [d[0], d[1], d[2]]); c["rotation"] = [c.get("rotation", [0, 0, 0])[0], c.get("rotation", [0, 0, 0])[1] + yaw, c.get("rotation", [0, 0, 0])[2]]
        cubes_all += cubes; atlases.append((y0, at)); y0 += at.height; W = max(W, at.width)
    img = Image.new("RGBA", (W, y0))
    for yy, at in atlases: img.paste(at, (0, yy))
    save(kind, geo_doc(kind, W, y0, [{"name": "root", "pivot": [0, 0, 0], "cubes": cubes_all}]), img)


def copy_geo(kind, geo, tex, glow=None):
    d = json.load(open(os.path.join(RES, geo)))
    d["minecraft:geometry"][0]["description"]["identifier"] = "geometry." + kind
    clear_glow(kind)
    json.dump(d, open(os.path.join(GEO, kind + ".geo.json"), "w"))
    Image.open(os.path.join(RES, tex)).convert("RGBA").save(os.path.join(TEX, kind + ".png"))
    if glow: Image.open(os.path.join(RES, glow)).convert("RGBA").save(os.path.join(TEX, kind + "_glowmask.png"))


def bfb(kind, name, texname):
    z = jar("block_factorys_bosses")
    d = json.loads(z.read(f"assets/block_factorys_bosses/geo/entity/{name}.geo.json"))
    d["minecraft:geometry"][0]["description"]["identifier"] = "geometry." + kind
    clear_glow(kind)
    json.dump(d, open(os.path.join(GEO, kind + ".geo.json"), "w"))
    Image.open(io.BytesIO(z.read(f"assets/block_factorys_bosses/textures/entity/{texname}.png"))).convert("RGBA").save(os.path.join(TEX, kind + ".png"))


def jar_geo(kind, j, geo, tex, glow=None):
    z = jar(j)
    d = json.loads(z.read(geo))
    d["minecraft:geometry"][0]["description"]["identifier"] = "geometry." + kind
    clear_glow(kind)
    json.dump(d, open(os.path.join(GEO, kind + ".geo.json"), "w"))
    Image.open(io.BytesIO(z.read(tex))).convert("RGBA").save(os.path.join(TEX, kind + ".png"))
    if glow:
        m = Image.open(io.BytesIO(z.read(glow))).convert("RGBA")
        if m.size == Image.open(os.path.join(TEX, kind + ".png")).size: m.save(os.path.join(TEX, kind + "_glowmask.png"))


AC = ("alexscaves", "alexscaves")
BUILD = {
    "ice_spike": lambda: bfb("ice_spike", "ice_spike_big", "ice_spike"),
    "icicle": lambda: bfb("icicle", "ice_spike_medium", "ice_spike"),
    "ice_cluster": lambda: bfb("ice_cluster", "ice_spike_cluster", "ice_spike_cluster"),
    "pipe_vent": lambda: copy_geo("pipe_vent", "geo/delve/pressure_junction.geo.json", "textures/entity/delve/pressure_junction.png", "textures/entity/delve/pressure_junction_glowmask.png"),
    "steam_geyser": lambda: copy_geo("steam_geyser", "geo/antarchy/prop/king_steam_geyser.geo.json", "textures/antarchy/prop/king_steam_geyser.png", "textures/antarchy/prop/king_steam_geyser_glow.png"),
    "magnet": lambda: from_blocks("magnet", [("alexscaves", "alexscaves", "block/scarlet_magnet", 1.0, (-9, 0, 0), 0), ("alexscaves", "alexscaves", "block/azure_magnet", 1.0, (9, 0, 0), 0)]),
    "bone_spike": lambda: from_blocks("bone_spike", [("Jadens-Nether-Expansion", "netherexp", "block/bone_rod3", 2.2, (0, 0, 0), 0), ("Jadens-Nether-Expansion", "netherexp", "block/bone_rod2", 1.7, (12, 0, 5), 40),
                                                   ("Jadens-Nether-Expansion", "netherexp", "block/bone_rod1", 1.7, (-12, 0, -4), -30), ("Jadens-Nether-Expansion", "netherexp", "block/bone_rod2", 1.3, (-4, 0, 13), 130),
                                                   ("Jadens-Nether-Expansion", "netherexp", "block/bone_rod3", 1.2, (6, 0, -14), 200)]),
    "magnet_red": lambda: from_blocks("magnet_red", [("alexscaves", "alexscaves", "block/scarlet_magnet", 1.0, (0, 0, 0), 0)]),
    "magnet_blue": lambda: from_blocks("magnet_blue", [("alexscaves", "alexscaves", "block/azure_magnet", 1.0, (0, 0, 0), 0)]),
    "greek_brazier": lambda: from_blocks("greek_brazier", [("Yazz", "ydtwo", "block/deepslate_brazier_lit", 1.0, (0, 0, 0), 0)]),
    "copper_rod": lambda: copy_geo("copper_rod", "geo/delve/rod_sentry.geo.json", "textures/entity/delve/rod_sentry.png", "textures/entity/delve/rod_sentry_glowmask.png"),
    "stone_ridge": lambda: from_blocks("stone_ridge", [("Dungeon Now Loading", "dungeonnowloading", "block/coiling_stone_pillar", 1.0, (0, 0, 0), 0), ("Dungeon Now Loading", "dungeonnowloading", "block/coiling_stone_pillar", 1.0, (0, 16, 0), 0), ("Dungeon Now Loading", "dungeonnowloading", "block/coiling_stone_pillar_capital", 1.0, (0, 32, 0), 0),
                                                      ("spelunkers_charm", "spelunkers_charm", "block/deepslate_rock_pile_2", 1.0, (12, 0, 4), 25)]),
    "boulder": lambda: from_blocks("boulder", [("spelunkers_charm", "spelunkers_charm", "block/deepslate_rock_pile_3", 1.0, (0, 0, 0), 0)]),
}

if __name__ == "__main__":
    for k in (sys.argv[1:] or list(BUILD)):
        BUILD[k](); print("built", k)
