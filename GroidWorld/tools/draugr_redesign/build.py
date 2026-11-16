"""Build a redesigned Draugr-wave mob into assets/groidcinematics (geo, texture, glowmask). Animations are not touched: they are keyed on the rig's
bone names, which this keeps (bones and pivots are read from the geo being replaced). Usage (from GroidWorld/): python tools/draugr_redesign/build.py jarl [...]
Item-sprite weapons (owner rule: weapons stay the mod's own item sprites) are grafted from the previous geo: their cubes and the texture rows they use."""
import importlib, json, os, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(os.path.dirname(HERE), "dwemer_redesign"))
import export
ROOT = os.path.dirname(os.path.dirname(HERE))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "groidcinematics")
MOBS = {"jarl": ("draugr_jarl", ("weapon_l", "weapon_r")), "wraith": ("wraith_lord", ()), "volva": ("frost_volva", ("weapon_l", "weapon_r")),
        "herald": ("skull_herald", ("weapon_l", "weapon_r")), "herald_head": ("herald_head", ()), "cairn": ("cairnbearer", ())}


def rects(cubes):
    for c in cubes:
        uv = c.get("uv")
        if isinstance(uv, dict):
            for f in uv.values():
                (u, v), (du, dv) = f["uv"], f["uv_size"]
                yield min(u, u + du), min(v, v + dv), abs(du), abs(dv)


def build(key, old_src=None):
    ident, graft = MOBS[key]; m = importlib.import_module(key)
    geo_p = os.path.join(A, "geo", "delve", ident + ".geo.json"); tex_p = os.path.join(A, "textures", "entity", "delve", ident + ".png")
    old = json.load(open(old_src or geo_p))["minecraft:geometry"][0]
    old_tex = Image.open(old_src.replace(".geo.json", ".png") if old_src else tex_p).convert("RGBA")
    old_glow = Image.open((old_src.replace(".geo.json", "_glowmask.png") if old_src else tex_p.replace(".png", "_glowmask.png"))).convert("RGBA")
    bones = m.bones_from(old_src or geo_p)
    parts = m.build_parts()
    for p in parts: assert p["g"] in bones, ("part in unknown bone", p["g"])
    geo = export.export(parts, bones, ident, geo_p, tex_p, atlas_w=128, vis=(4, 4, 1.5))
    g = geo["minecraft:geometry"][0]
    if graft:
        cubes = [c for b in old["bones"] if b["name"] in graft for c in b.get("cubes", [])]
        rs = list(rects(cubes)); v0 = min(r[1] for r in rs); v1 = max(r[1] + r[3] for r in rs)
        tex = Image.open(tex_p).convert("RGBA"); glow = Image.open(tex_p.replace(".png", "_glowmask.png")).convert("RGBA")
        H = tex.size[1]; newH = int(np.ceil((H + (v1 - v0)) / 16.0) * 16); dv = H - v0
        for src_img, dst in ((old_tex, tex), (old_glow, glow)):
            canvas = Image.new("RGBA", (128, newH), (0, 0, 0, 0)); canvas.paste(dst, (0, 0))
            canvas.paste(src_img.crop((0, int(v0), 128, int(v1))), (0, H)); canvas.save(tex_p if dst is tex else tex_p.replace(".png", "_glowmask.png"))
        for b in old["bones"]:
            if b["name"] in graft:
                nb = next(x for x in g["bones"] if x["name"] == b["name"]); nb["cubes"] = json.loads(json.dumps(b.get("cubes", [])))
                for c in nb["cubes"]:
                    if isinstance(c.get("uv"), dict):
                        for f in c["uv"].values(): f["uv"][1] += dv
        g["description"]["texture_height"] = newH
        json.dump(geo, open(geo_p, "w"), indent=1)
    print(ident, len(parts), "new cubes +", sum(len(b.get("cubes", [])) for b in g["bones"]) - len(parts), "grafted;", g["description"]["texture_height"], "px tall")


if __name__ == "__main__":
    for k in sys.argv[1:]: build(k)
