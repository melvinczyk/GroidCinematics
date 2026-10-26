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
OUT = os.path.join(ROOT, "GroidWorld/src/main/resources/assets/groidcinematics")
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


def gold_ramp(n=64):
    """The Gilded Golem's golds, dark to light (its gilding, not its crimson cloth or its stone)."""
    im = Image.open(io.BytesIO(cult("assets/netherman/textures/entity/gilded_golem.png"))).convert("RGBA")
    px = sorted((p[:3] for p in im.getdata() if p[3] > 200 and p[0] > 120 and p[1] > 70 and p[2] < p[1] * 0.8), key=lum)
    return [px[min(len(px) - 1, int(len(px) * (i + 0.5) / n))] for i in range(n)]


def recolour(name, source=None, refs=None, power=1.35, trim=0.9):
    """Occult's texture {source} (default {name}) in the Cult's colours ({refs}, default SKINS[name]). The lightest ranks above {trim} become gilding: the Gilded Golem's
    gold, blended in softly so it reads as a trim on the edges, not a new colour."""
    source = source or name
    refs = refs or SKINS[name]
    src = Image.open(io.BytesIO(occult(f"assets/occult/textures/entities/{source}.png"))).convert("RGBA")
    g = gold_ramp()
    r = ramp(refs) if refs != ["gold"] else ramp(["guardian"])[:24] + [g[int(i * (len(g) - 1) / 39)] for i in range(40)]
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
        if p[0] > 140 and p[1] < 100 and p[2] < 100:                   # Occult's red eyes and brands: kept (deepened to crimson under gold), and lit
            q = p if refs != ["gold"] else (int(p[0] * 0.62), int(p[1] * 0.4), int(p[2] * 0.4), p[3])
            px.append(q)
            gp.append(q)
            continue
        k = rank(lum(p))
        c = r[int(k ** power * (len(r) - 1))]                       # soft: most of a body sits in the Cult's darks; only the lit edges reach its gold
        if k > trim:                                                 # the gilded trim
            t = (k - trim) / (1 - trim)
            gc = g[int((0.35 + 0.6 * t) * (len(g) - 1))]
            a = 0.35 + 0.4 * t
            c = tuple(int(c[j] * (1 - a) + gc[j] * a) for j in range(3))
        px.append((c[0], c[1], c[2], p[3]))
        gp.append((0, 0, 0, 0))
    out.putdata(px)
    glow.putdata(gp)
    print("skin", name, src.size, "from", refs)
    return out, glow


# ------------------------------------------------------------------ gear: pieces of the Gehinnom Guard (the Cult's) worn by Occult's bodies, at the Guard's own scale

GEAR = {
    # body: [(Guard bone, parent bone on the body, where its cube's centre sits (model units))]
    "occultore": [("wave", "head", [0, 33, 3.6])],                                    # the Guard's sun-disc behind the head
    "weaver": [("wave", "head", [0, 44, 3])],                                         # standing on its crown like a halo
    "gilded_occultore": [("wave", "head", [0, 33, 3.6])],
}


def with_gear(body, base_geo, base_tex, base_glow):
    """The body's geo and textures with GEAR[body] set on it: the Guard's texture is placed under the body's on one atlas and the gear's UVs moved to match."""
    guard = json.loads(cult("assets/netherman/geo/guardian.geo.json"))["minecraft:geometry"][0]
    gtex = Image.open(io.BytesIO(cult("assets/netherman/textures/entity/guardian.png"))).convert("RGBA")
    gglow = Image.open(io.BytesIO(cult("assets/netherman/textures/entity/guardian_emissive.png"))).convert("RGBA")
    geo = copy.deepcopy(base_geo)
    g = geo["minecraft:geometry"][0]
    bw, bh = base_tex.size
    aw, ah = max(bw, gtex.width), bh + gtex.height
    g["description"]["texture_width"], g["description"]["texture_height"] = aw, ah
    for bone, parent, centre in GEAR[body]:
        src = next(b for b in guard["bones"] if b["name"] == bone)
        cube = shift_uv(src["cubes"][0], bh)
        o, s = cube["origin"], cube["size"]
        cube["origin"] = [centre[i] - s[i] / 2 for i in range(3)]
        g["bones"].append({"name": "gear_" + bone, "parent": parent, "pivot": list(centre), "cubes": [cube]})
    tex = Image.new("RGBA", (aw, ah), (0, 0, 0, 0))
    tex.paste(base_tex, (0, 0))
    g_ramp = gold_ramp()                                             # the Guard's silver ring is gilded: Azazel's metal is gold
    gtex.putdata([(*g_ramp[int(min(1.0, lum(p) / 255) * 0.85 * (len(g_ramp) - 1))], p[3]) if p[3] > 8 and max(p[:3]) - min(p[:3]) < 30 and lum(p) > 70 else p
                  for p in gtex.getdata()])
    tex.paste(gtex, (0, bh))
    glow = Image.new("RGBA", (aw, ah), (0, 0, 0, 0))
    glow.paste(base_glow, (0, 0))
    glow.paste(gglow, (0, bh))
    return geo, tex, glow


def guard_body(name, source=None, refs=None, power=1.35, trim=0.9):
    """One of Occult's bodies in the Cult's colours, wearing its gear; its geo and animations are Occult's (the animation names stay the source's)."""
    source = source or name
    tex, glow = recolour(name, source, refs, power, trim)
    base = json.loads(occult(f"assets/occult/geo/{source}.geo.json"))
    if name in GEAR:
        geo, tex, glow = with_gear(name, base, tex, glow)
    else:
        geo = base
    d = os.path.join(OUT, "textures/entity/hand")
    tex.save(os.path.join(d, f"{name}.png"))
    glow.save(os.path.join(d, f"{name}_glowmask.png"))
    json.dump(geo, open(os.path.join(OUT, f"geo/entity/hand/{name}.geo.json"), "w", encoding="utf8"), indent=1)
    if source != name:
        anims = json.load(open(os.path.join(OUT, f"animations/entity/hand/{source}.animation.json"), encoding="utf8"))      # ours, as shipped
        json.dump(anims, open(os.path.join(OUT, f"animations/entity/hand/{name}.animation.json"), "w", encoding="utf8"), indent=1)


# ------------------------------------------------------------------ the Cult's own bodies, worn by ours: the Believer (the congregation) and the Bell-Ringer (the Bellemoth)

def rise_clip(bone, depth, length):
    """Climbing out of the ground: {bone} from {depth} model units under to where it stands."""
    return {"animation_length": length, "bones": {bone: {"position": {"0.0": [0, -depth, 0], str(length * 0.8): [0, 1, 0], str(length): [0, 0, 0]}}}}


def cult_body(name, source, texture, emissive, extra):
    geo = json.loads(cult(f"assets/netherman/geo/{source}.geo.json"))
    json.dump(geo, open(os.path.join(OUT, f"geo/entity/hand/{name}.geo.json"), "w", encoding="utf8"), indent=1)
    src = json.loads(cult(f"assets/netherman/animations/{source}.animation.json"))
    anims = {f"animation.{name}.{k}": v for k, v in src["animations"].items()}
    for k, v in extra.items():
        anims[f"animation.{name}.{k}"] = v
    json.dump({"format_version": src.get("format_version", "1.8.0"), "animations": anims},
              open(os.path.join(OUT, f"animations/entity/hand/{name}.animation.json"), "w", encoding="utf8"), indent=1)
    tex = Image.open(io.BytesIO(cult(f"assets/netherman/textures/entity/{texture}.png"))).convert("RGBA")
    d = os.path.join(OUT, "textures/entity/hand")
    tex.save(os.path.join(d, f"{name}.png"))
    if emissive:
        glow = Image.open(io.BytesIO(cult(f"assets/netherman/textures/entity/{emissive}.png"))).convert("RGBA")
    else:                                                            # no emissive of its own: its brightest golds (the lanterns) are lit
        glow = Image.new("RGBA", tex.size, (0, 0, 0, 0))
        glow.putdata([p if p[3] > 200 and p[0] > 200 and p[1] > 150 and p[2] < 120 else (0, 0, 0, 0) for p in tex.getdata()])
    glow.save(os.path.join(d, f"{name}_glowmask.png"))
    print("body", name, "from the Cult's", source, list(anims))


def toll_clip():
    """The Bell-Ringer tolls: the yoke lifts both hammers, holds, and brings them down on the bell; the bell swings with the blow."""
    lift, hold, hit, end = "0.0", "0.45", "0.6", "1.2"
    return {"animation_length": 1.2, "bones": {
        "ear_left": {"rotation": {lift: [0, 0, 0], hold: [0, 0, -22], hit: [0, 0, 4], end: [0, 0, 0]}},
        "ear_right": {"rotation": {lift: [0, 0, 0], hold: [0, 0, 22], hit: [0, 0, -4], end: [0, 0, 0]}},
        "hammer_left": {"rotation": {lift: [0, 0, 0], hold: [0, 0, -30], hit: [0, 0, 12], end: [0, 0, 0]}},
        "hammer_right": {"rotation": {lift: [0, 0, 0], hold: [0, 0, 30], hit: [0, 0, -12], end: [0, 0, 0]}},
        "bell": {"rotation": {lift: [0, 0, 0], hit: [0, 0, 0], "0.75": [7, 0, 0], "0.95": [-4, 0, 0], end: [0, 0, 0]}},
        "body": {"position": {lift: [0, 0, 0], hold: [0, 1.5, 0], hit: [0, -1.5, 0], end: [0, 0, 0]}},
    }}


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
        guard_body(name)
    guard_body("gilded_occultore", "occultore", ["gold"], power=0.9, trim=0.8)   # the elite: gold to the bone, Gehinnom's dark only in the creases
    cult_body("believer", "believer", "believer_pray", None, {"rise": rise_clip("main", 30, 1.0)})
    cult_body("bell_ringer", "bell_guardian", "bell_guardian", None, {"rise": rise_clip("main", 70, 1.75), "toll": toll_clip()})
    hierophant()


if __name__ == "__main__":
    sys.exit(main())
