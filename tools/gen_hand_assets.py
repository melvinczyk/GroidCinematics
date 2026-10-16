#!/usr/bin/env python3
"""Builds the Open Hand's art from the Cult of Azazel's own assets (MIT; libs/cultofazazelforge-*.jar) and the Occult mod's models (MIT; the pack's mods/occult-*.jar).

  python tools/gen_hand_assets.py            # writes assets/groidcinematics/{geo,animations,textures}/entity/hand/*

What it makes
  * occultore / seeping / weaver: Occult's textures, recoloured so each wears the Cult's own colours. Every pixel keeps its place in Occult's UV layout and its light/dark
    rank; the colour comes from the same rank in a Cult of Azazel texture (the Gehinnom Guard, the Manipulator, the Believer), so the shading is Occult's and the palette is Azazel's.
    Occult's red eyes are kept and written to a glow mask.
  * hierophant: the Cult's Manipulator (its priest: cape, scepter, magic rings) with Azazel's own wings (all three pairs, three segments each, from azazel.geo.json) set on its back,
    on one texture atlas (Manipulator above, Azazel below) with a matching emissive atlas. Wings are animated by a separate "wings" clip built from Azazel's own idle wing tracks.

Never hand-edit the outputs.
"""
import copy
import glob
import io
import json
import os
import sys
import zipfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, "src/main/resources/assets/groidcinematics")
CULT = sorted(glob.glob(os.path.join(ROOT, "libs/cultofazazelforge-*.jar")))[-1]
OCCULT = os.environ.get("OCCULT_JAR") or glob.glob(os.path.expanduser("~/curseforge/minecraft/Instances/Groid Pack OG/mods/occult-*.jar"))[0]

# the colour each of the cult's bodies is drawn from (Cult of Azazel textures, blended in the order given)
SKINS = {
    "occultore": ["guardian"],
    "seeping": ["manipulator"],
    "weaver": ["manipulator", "guardian"],
}


def cult(path):
    with zipfile.ZipFile(CULT) as z:
        return z.read(path)


def occult(path):
    with zipfile.ZipFile(OCCULT) as z:
        return z.read(path)


def lum(p):
    return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]


def ramp(refs, n=64):
    """A colour ramp by light-to-dark rank from the opaque pixels of the Cult textures."""
    px = []
    for name in refs:
        im = Image.open(io.BytesIO(cult(f"assets/netherman/textures/entity/{name}.png"))).convert("RGBA")
        px += [p[:3] for p in im.getdata() if p[3] > 200 and (lum(p) < 45 or (max(p[:3]) - min(p[:3])) > 0.2 * max(p[:3]))]       # the Cult's reds, golds and its blacks; not the greys
    px.sort(key=lum)
    out = []
    for i in range(n):
        lo, hi = int(len(px) * i / n), max(int(len(px) * (i + 1) / n), int(len(px) * i / n) + 1)
        chunk = px[lo:hi]
        out.append(tuple(int(sum(c[k] for c in chunk) / len(chunk)) for k in range(3)))
    return out


def recolour(name):
    src = Image.open(io.BytesIO(occult(f"assets/occult/textures/entities/{name}.png"))).convert("RGBA")
    r = ramp(SKINS[name])
    opaque = [p for p in src.getdata() if p[3] > 8]
    ls = sorted(lum(p) for p in opaque)
    rank = lambda v: min(1.0, max(0.0, _bisect(ls, v) / max(1, len(ls) - 1)))
    out = Image.new("RGBA", src.size)
    glow = Image.new("RGBA", src.size, (0, 0, 0, 0))
    px, gp = [], []
    for p in src.getdata():
        if p[3] <= 8:
            px.append(p)
            gp.append((0, 0, 0, 0))
            continue
        if p[0] > 140 and p[1] < 100 and p[2] < 100:                   # Occult's red eyes and brands: kept, and lit
            px.append(p)
            gp.append(p)
            continue
        i = int(rank(lum(p)) ** 1.35 * (len(r) - 1))               # soft: most of a body sits in the Cult's darks; only the lit edges reach its gold
        c = r[i]
        px.append((c[0], c[1], c[2], p[3]))
        gp.append((0, 0, 0, 0))
    out.putdata(px)
    glow.putdata(gp)
    d = os.path.join(OUT, "textures/entity/hand")
    out.save(os.path.join(d, f"{name}.png"))
    glow.save(os.path.join(d, f"{name}_glowmask.png"))
    print("skin", name, src.size, "from", SKINS[name])


def _bisect(a, v):
    lo, hi = 0, len(a)
    while lo < hi:
        m = (lo + hi) // 2
        if a[m] < v:
            lo = m + 1
        else:
            hi = m
    return lo


LEFT = {"wing_left", "wingp_p", "wingppp", "wing_left2", "wingp_p3", "wingppp3", "wing_left3", "wingp_p4", "wingppp4"}
RIGHT = {"wing_right", "wingp_p2", "wingppp2", "wing_right2", "wingp_p5", "wingppp5", "wing_right3", "wingp_p6", "wingppp6"}
ROOTS = ["wing_left", "wing_left2", "wing_left3", "wing_right", "wing_right2", "wing_right3"]
DX_LEFT, DX_RIGHT, DY, DZ = -15.0, 15.5, -25.0, 3.0         # where Azazel's wings sprout on the Manipulator's back (model units)
WING_SCALE = 0.31                                             # Azazel's wings are boss-sized; on a priest they are a fraction of that (the renderer scales the whole body up)
ATLAS_W, ATLAS_H, AZ_V = 256, 384, 128


def shift_uv(cube, dv):
    c = copy.deepcopy(cube)
    uv = c.get("uv")
    if isinstance(uv, list):
        c["uv"] = [uv[0], uv[1] + dv]
    elif isinstance(uv, dict):
        for f in uv.values():
            f["uv"] = [f["uv"][0], f["uv"][1] + dv]
    return c


def move(v, dx, dy, dz):
    return [v[0] + dx, v[1] + dy, v[2] + dz]


def hierophant():
    man = json.loads(cult("assets/netherman/geo/manipulator.geo.json"))
    az = json.loads(cult("assets/netherman/geo/azazel.geo.json"))
    geo = copy.deepcopy(man)
    g = geo["minecraft:geometry"][0]
    g["description"]["identifier"] = "geometry.hierophant"
    g["description"]["texture_width"] = ATLAS_W
    g["description"]["texture_height"] = ATLAS_H
    g["description"]["visible_bounds_width"] = 16
    g["description"]["visible_bounds_height"] = 12
    g["description"]["visible_bounds_offset"] = [0, 2, 0]
    for b in az["minecraft:geometry"][0]["bones"]:
        n = b["name"]
        if n not in LEFT and n not in RIGHT:
            continue
        dx = DX_LEFT if n in LEFT else DX_RIGHT
        nb = copy.deepcopy(b)
        nb["pivot"] = move(b["pivot"], dx, DY, DZ)
        if n in ROOTS:
            nb["parent"] = "body"
        nb["cubes"] = []
        for c in b.get("cubes", []):
            nc = shift_uv(c, AZ_V)
            nc["origin"] = move(c["origin"], dx, DY, DZ)
            if "pivot" in nc:
                nc["pivot"] = move(c["pivot"], dx, DY, DZ)
            nb["cubes"].append(nc)
        g["bones"].append(nb)
    d = os.path.join(OUT, "geo/entity/hand")
    json.dump(geo, open(os.path.join(d, "hierophant.geo.json"), "w", encoding="utf8"), indent=1)

    # animations: the Manipulator's own, plus a looping "wings" built from Azazel's idle wing tracks
    ma = json.loads(cult("assets/netherman/animations/manipulator.animation.json"))
    aa = json.loads(cult("assets/netherman/animations/azazel.animation.json"))
    anims = {f"animation.hierophant.{k}": v for k, v in ma["animations"].items()}
    idle = aa["animations"]["idle"]
    wings = {"loop": True, "animation_length": idle.get("animation_length", 2), "bones": {}}
    for bn, tracks in idle.get("bones", {}).items():
        if bn in LEFT or bn in RIGHT:
            wings["bones"][bn] = copy.deepcopy(tracks)
    for r in ROOTS:
        wings["bones"].setdefault(r, {})["scale"] = [WING_SCALE, WING_SCALE, WING_SCALE]
    anims["animation.hierophant.wings"] = wings
    out = {"format_version": ma.get("format_version", "1.8.0"), "animations": anims}
    d = os.path.join(OUT, "animations/entity/hand")
    json.dump(out, open(os.path.join(d, "hierophant.animation.json"), "w", encoding="utf8"), indent=1)

    # texture atlas: the Manipulator above, Azazel below; and the emissive atlas the same way
    def atlas(man_name, az_name):
        im = Image.new("RGBA", (ATLAS_W, ATLAS_H), (0, 0, 0, 0))
        im.paste(Image.open(io.BytesIO(cult(f"assets/netherman/textures/entity/{man_name}.png"))).convert("RGBA"), (0, 0))
        im.paste(Image.open(io.BytesIO(cult(f"assets/netherman/textures/entity/{az_name}.png"))).convert("RGBA"), (0, AZ_V))
        return im
    d = os.path.join(OUT, "textures/entity/hand")
    atlas("manipulator", "azazel").save(os.path.join(d, "hierophant.png"))
    atlas("manipulator_emissive", "azazel_emissive").save(os.path.join(d, "hierophant_glowmask.png"))
    print("hierophant: Manipulator + Azazel's wings,", len(g["bones"]), "bones")


def main():
    for name in SKINS:
        recolour(name)
    hierophant()


if __name__ == "__main__":
    sys.exit(main())
