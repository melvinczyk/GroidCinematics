#!/usr/bin/env python3
"""Builds the bodies of the altar's ladder (docs/AGE_OF_THE_OPEN_HAND.md 9.2): a pack mob's own body wearing pieces of the Cult of Azazel's, every texture packed side
by side on one atlas, the body recoloured toward the cult's palette (a share of its own kept, so its detail stays soft and its own).

  python tools/gen_ladder_bodies.py          # writes assets/groidcinematics/{geo,animations,textures}/entity/hand/{called_thing,lord_of_gehinnom}*

  * called_thing: Metus Oblita's Flayer (used with permission) in dark crimson and gold, Azazel's armour wings on its back (Cult of Azazel, MIT), the Gehinnom Guard's
    ring stood up behind its head as a gilded halo. Clips: the Flayer's own (idle, walk, attack, sweep, bash, death) and a generated rise.
  * lord_of_gehinnom: RealmRPG Imps & Demons' Demon Lord (used with permission), its own wings stripped, blackened with crimson and gold, the same wings and halo.
    Clips: the Demon Lord's own (idle, walk, attack) and ours: rise, death, cast, slam, sweep, charge, roar, leap, grab, stomp.

Each piece's wings beat with the body's clips (Azazel's wings_idle, fitted to each clip's length). Glow mask: the halo, and the Demon Lord's own glow (its eyes).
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
MODS = os.environ.get("PACK_MODS") or os.path.expanduser("~/curseforge/minecraft/Instances/Groid Pack OG/mods")
CULT = sorted(glob.glob(os.path.join(ROOT, "libs/cultofazazelforge-*.jar")))[-1]


def jar(prefix):
    return sorted(glob.glob(os.path.join(MODS, prefix + "*.jar")))[-1]


def read(jar_path, path):
    with zipfile.ZipFile(jar_path) as z:
        return z.read(path)


def rjson(jar_path, path):
    return json.loads(read(jar_path, path))


def rimg(jar_path, path):
    return Image.open(io.BytesIO(read(jar_path, path))).convert("RGBA")


# the cult's palettes, dark to light (from the Hierophant's and the Gilded Occultore's own)
GILD = [(0.0, (34, 22, 12)), (0.4, (110, 70, 26)), (0.7, (196, 148, 60)), (1.0, (250, 222, 140))]
# the Lord: blackened skin, crimson in the mid-tones, gold on the highlights (horns, chains)
LORD = [(0.0, (10, 8, 10)), (0.38, (34, 20, 22)), (0.62, (92, 22, 26)), (0.82, (172, 112, 48)), (1.0, (236, 200, 120))]
# the Called Thing: dark crimson flesh, gold where it catches the light
CALLED = [(0.0, (26, 12, 14)), (0.3, (82, 22, 26)), (0.6, (150, 40, 40)), (0.85, (206, 140, 70)), (1.0, (240, 206, 130))]


def ramp(pal, t):
    for (a, ca), (b, cb) in zip(pal, pal[1:]):
        if t <= b:
            k = (t - a) / (b - a) if b > a else 0
            return tuple(ca[i] + (cb[i] - ca[i]) * k for i in range(3))
    return pal[-1][1]


def recolour(img, pal, keep):
    """Each pixel to the palette by its lightness, keeping {keep} of the original."""
    img = img.convert("RGBA")
    px = img.load()
    lum = [0.299 * r + 0.587 * g + 0.114 * b for r, g, b, a in img.getdata() if a > 0]
    lo, hi = (min(lum), max(lum)) if lum else (0, 255)
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            t = ((0.299 * r + 0.587 * g + 0.114 * b) - lo) / max(1, hi - lo)
            c = ramp(pal, t)
            px[x, y] = tuple(int(c[i] * (1 - keep) + (r, g, b)[i] * keep) for i in range(3)) + (a,)
    return img


def per_face(c):
    """Box UV to per-face UV, from the cube's own size, so the cube can be scaled without its texture changing (Blockbench's box layout)."""
    uv = c.get("uv")
    if not isinstance(uv, list):
        return c
    u, v = uv
    w, h, d = (int(s) for s in c["size"])
    faces = {
        "east": ([u, v + d], [d, h]),
        "north": ([u + d, v + d], [w, h]),
        "west": ([u + d + w, v + d], [d, h]),
        "south": ([u + 2 * d + w, v + d], [w, h]),
        "up": ([u + d + w, v + d], [-w, -d]),
        "down": ([u + d + 2 * w, v], [-w, d]),
    }
    if c.get("mirror"):
        faces["east"], faces["west"] = faces["west"], faces["east"]
        for k in faces:
            (fu, fv), (fw, fh) = faces[k]
            faces[k] = ([fu + fw, fv], [-fw, fh])
        c.pop("mirror")
    c["uv"] = {k: {"uv": f[0], "uv_size": f[1]} for k, f in faces.items()}
    return c


def _isnum(t):
    try:
        float(t)
        return True
    except ValueError:
        return False


# ------------------------------------------------------------------ the pieces every body wears

def wings(parent, scale, dst):
    """Azazel's armour wings (both pairs), posed up and out, beating to his wings_idle."""
    return {"geo": (CULT, "assets/netherman/geo/azazel_armor.geo.json"), "tex": (CULT, "assets/netherman/textures/models/armor/believer_armor.png"),
            "roots": ["o_wing1", "dopwing2", "o_wing2", "dopwing1"], "hollow": ["o_wing1", "dopwing2", "o_wing2", "dopwing1"],
            "pose": {"o_wing1": [0, 0, 28], "o_wing2": [0, 0, -28], "dopwing2": [0, 0, 8], "dopwing1": [0, 0, -8]},
            "anim": (CULT, "assets/netherman/animations/azazel_armor.animation.json"), "clip": "wings_idle",
            "parent": parent, "scale": scale, "src": [0, 19.75, 4.625], "dst": dst}


def halo(parent, scale, dst):
    """The Gehinnom Guard's ring, stood up behind the head and gilded; it is the glow mask too."""
    return {"geo": (CULT, "assets/netherman/geo/guardian.geo.json"), "tex": (CULT, "assets/netherman/textures/entity/guardian_emissive.png"),
            "roots": ["nimb"], "rotate": [90, 0, 0], "recolour": GILD, "keep": 0.2, "glow": True,
            "parent": parent, "scale": scale, "src": [0, 97, 0], "dst": dst}


# ------------------------------------------------------------------ generated clips

def rise_clip(bone, depth, length):
    """Climbing out of the ground: {bone} from {depth} model units under to where it stands."""
    return {"animation_length": length, "bones": {bone: {"position": {"0.0": [0, -depth, 0], str(round(length * 0.8, 3)): [0, 1, 0], str(length): [0, 0, 0]}}}}


def lord_death():
    """The Lord goes to his knees, his head drops, and he falls forward onto his face; the wings stay as they were (turned, they show edge-on)."""
    return {"animation_length": 2.4, "bones": {
        "demon_lord": {"position": {"0.0": [0, 0, 0], "0.6": [0, -7, 0], "1.4": [0, -8, 0], "2.2": [0, -16, -6]},
                       "rotation": {"0.0": [0, 0, 0], "0.6": [-6, 0, 0], "1.4": [8, 0, 0], "2.2": [78, 0, 0]}},
        "head": {"rotation": {"0.0": [0, 0, 0], "0.8": [32, 0, 0], "2.2": [20, 0, 0]}},
        "left_arm": {"rotation": {"0.0": [0, 0, 0], "0.6": [-20, 0, -12], "1.4": [-14, 0, -18], "2.2": [-150, 0, -10]}},
        "right_arm": {"rotation": {"0.0": [0, 0, 0], "0.6": [-20, 0, 12], "1.4": [-14, 0, 18], "2.2": [-150, 0, 10]}},
        "left_leg": {"rotation": {"0.0": [0, 0, 0], "0.6": [-70, 0, 0], "2.2": [-80, 0, 0]}},
        "right_leg": {"rotation": {"0.0": [0, 0, 0], "0.6": [-70, 0, 0], "2.2": [-80, 0, 0]}},
    }}


def lord_cast():
    """The Lord raises both arms over his head, holds, and brings them down: his workings (the brand, the gate)."""
    up, hold, down, end = "0.0", "0.5", "1.1", "1.5"
    return {"animation_length": 1.5, "bones": {
        "left_arm": {"rotation": {up: [0, 0, 0], hold: [-165, 0, -18], "0.95": [-170, 0, -22], down: [-30, 0, -6], end: [0, 0, 0]}},
        "right_arm": {"rotation": {up: [0, 0, 0], hold: [-165, 0, 18], "0.95": [-170, 0, 22], down: [-30, 0, 6], end: [0, 0, 0]}},
        "head": {"rotation": {up: [0, 0, 0], hold: [-22, 0, 0], down: [14, 0, 0], end: [0, 0, 0]}},
        "torso": {"rotation": {up: [0, 0, 0], hold: [-8, 0, 0], down: [12, 0, 0], end: [0, 0, 0]}},
        "demon_lord": {"position": {up: [0, 0, 0], hold: [0, 1.5, 0], down: [0, -2, 0], end: [0, 0, 0]}},
        "p0_o_wing1": {"rotation": {up: [0, 0, 0], hold: [0, 0, 22], down: [0, 0, -8], end: [0, 0, 0]}},
        "p0_o_wing2": {"rotation": {up: [0, 0, 0], hold: [0, 0, -22], down: [0, 0, 8], end: [0, 0, 0]}},
    }}


def clip(length, keys):
    """A clip from {bone: {channel: {time: [x, y, z]}}}, times as numbers."""
    return {"animation_length": length, "bones": {b: {c: {str(t): v for t, v in ks.items()} for c, ks in ch.items()} for b, ch in keys.items()}}


# the Flayer's stance (its idle at rest): arms raised and leaning forward, forearms folded down in front, the small arms tucked
F_ARM_L, F_ARM_R, F_FORE_L, F_FORE_R = [45, 0, 0], [45, 0, 0], [66.5, -10.5, 10.7], [66.1, 12.3, -12.6]


def flayer(t_end, frames):
    """A Flayer clip that starts and ends in its stance; {frames}: {time: {bone: rotation}} (position for body1, given as ('pos', v))."""
    keys = {}
    stance = {"armleft1": F_ARM_L, "armright1": F_ARM_R, "armleft2": F_FORE_L, "armright2": F_FORE_R, "body2": [0, 0, 0], "head1": [0, 0, 0],
              "legleft1": [0, 0, 0], "legright1": [0, 0, 0], "legleft2": [0, 0, 0], "legright2": [0, 0, 0]}
    used = {b for f in frames.values() for b in f}
    for b in used:
        if b == "body1":
            keys[b] = {"position": {0.0: [0, 0, 0], t_end: [0, 0, 0]}}
        else:
            keys[b] = {"rotation": {0.0: stance[b], t_end: stance[b]}}
    for t, f in frames.items():
        for b, v in f.items():
            if b == "body1":
                keys[b]["position"][t] = v
            else:
                keys[b]["rotation"][t] = v
    for b in ("armleft1", "armright1"):
        keys.setdefault(b, {})["position"] = {0.0: [-1 if b == "armleft1" else 1, 0, -2]}
    return clip(t_end, keys)


def called_clips():
    return {
        # the stab: drawn back, both forearms driven straight out, the body thrown after them
        "lunge": flayer(0.5, {
            0.14: {"body1": [0, -2, 3], "body2": [-15, 0, 0], "armleft1": [5, 0, -8], "armright1": [5, 0, 8], "armleft2": [15, -10, 10], "armright2": [15, 10, -10]},
            0.26: {"body1": [0, -3, -7], "body2": [32, 0, 0], "armleft1": [98, 0, 4], "armright1": [98, 0, -4], "armleft2": [0, -4, 4], "armright2": [0, 4, -4]},
            0.36: {"body1": [0, -3, -7], "body2": [28, 0, 0], "armleft1": [92, 0, 4], "armright1": [92, 0, -4], "armleft2": [8, -4, 4], "armright2": [8, 4, -4]}}),
        # the rake: the left forearm comes down across, then the right; the body twists into each
        "rake": flayer(0.6, {
            0.1: {"body2": [5, 25, 0], "armleft1": [5, 0, -25], "armleft2": [10, -10, 10]},
            0.2: {"body2": [20, -20, 0], "armleft1": [115, 0, 15], "armleft2": [85, -10, 10]},
            0.3: {"body2": [5, -25, 0], "armright1": [5, 0, 25], "armright2": [10, 10, -10]},
            0.4: {"body2": [20, 20, 0], "armright1": [115, 0, -15], "armright2": [85, 10, -10], "armleft1": [60, 0, 0]}}),
        # the leap: down on its haunches, up with both arms over its head, and down on them
        "leap": flayer(0.8, {
            0.2: {"body1": [0, -6, 0], "body2": [22, 0, 0], "legleft1": [-45, 0, 0], "legright1": [-45, 0, 0], "legleft2": [60, 0, 0], "legright2": [60, 0, 0],
                  "armleft1": [-10, 0, -15], "armright1": [-10, 0, 15]},
            0.4: {"body1": [0, 2, 0], "body2": [-12, 0, 0], "legleft1": [15, 0, 0], "legright1": [15, 0, 0], "legleft2": [10, 0, 0], "legright2": [10, 0, 0],
                  "armleft1": [-5, 0, -5], "armright1": [-5, 0, 5], "armleft2": [5, -5, 5], "armright2": [5, 5, -5]},
            0.62: {"body1": [0, -4, -2], "body2": [38, 0, 0], "legleft1": [-30, 0, 0], "legright1": [-30, 0, 0], "legleft2": [40, 0, 0], "legright2": [40, 0, 0],
                   "armleft1": [125, 0, 5], "armright1": [125, 0, -5], "armleft2": [30, -5, 5], "armright2": [30, 5, -5]}}),
        # the howl: thrown back, arms flung wide, head up
        "howl": flayer(1.0, {
            0.25: {"body2": [-24, 0, 0], "head1": [-35, 0, 0], "armleft1": [10, 0, -55], "armright1": [10, 0, 55], "armleft2": [20, -20, -25], "armright2": [20, 20, 25]},
            0.8: {"body2": [-28, 0, 0], "head1": [-40, 0, 0], "armleft1": [8, 0, -60], "armright1": [8, 0, 60], "armleft2": [15, -20, -30], "armright2": [15, 20, 30]}}),
        # the burrow: folding over its arms and down into the ground (Dragged Through, the comet's going)
        "burrow": flayer(0.5, {
            0.15: {"body1": [0, -8, 0], "body2": [30, 0, 0], "armleft1": [65, 0, 30], "armright1": [65, 0, -30]},
            0.45: {"body1": [0, -58, 0], "body2": [35, 0, 0], "armleft1": [70, 0, 35], "armright1": [70, 0, -35]},
            0.5: {"body1": [0, -60, 0]}}),
    }


def lord(t_end, frames):
    """A Demon Lord clip that starts and ends at rest; {frames}: {time: {bone: rotation}}, and ('demon_lord', 'pos') as 'pos'."""
    rest = {"left_arm": [0, 0, -2.5], "right_arm": [0, 0, 2.5]}
    keys = {}
    for t, f in frames.items():
        for b, v in f.items():
            chan, bone = ("position", "demon_lord") if b == "pos" else ("position", b[:-4]) if b.endswith("_pos") else ("rotation", b)
            ks = keys.setdefault(bone, {}).setdefault(chan, {0.0: rest.get(bone, [0, 0, 0]) if chan == "rotation" else [0, 0, 0]})
            ks[t] = v
    for bone, ch in keys.items():
        for chan, ks in ch.items():
            ks[t_end] = rest.get(bone, [0, 0, 0]) if chan == "rotation" else [0, 0, 0]
    return clip(t_end, keys)


def lord_clips():
    return {
        # the slam: both fists over his head and down into the ground
        "slam": lord(0.9, {
            0.32: {"left_arm": [-172, 0, -12], "right_arm": [-172, 0, 12], "torso": [-12, 0, 0], "head": [-15, 0, 0], "pos": [0, 1.5, 0]},
            0.48: {"left_arm": [-25, 0, -6], "right_arm": [-25, 0, 6], "torso": [32, 0, 0], "head": [18, 0, 0], "pos": [0, -5, -2]},
            0.65: {"left_arm": [-30, 0, -6], "right_arm": [-30, 0, 6], "torso": [28, 0, 0], "pos": [0, -4, -2]}}),
        # the backhand: wound across his body, then flung out wide
        "sweep": lord(0.7, {
            0.2: {"torso": [0, 50, 0], "right_arm": [-90, 0, -35], "left_arm": [-20, 0, -10]},
            0.36: {"torso": [5, -55, 0], "right_arm": [-90, 0, 70], "left_arm": [10, 0, -20]},
            0.5: {"torso": [5, -60, 0], "right_arm": [-80, 0, 75]}}),
        # the charge: bent low, arms back, a hard run
        "charge": lord(0.5, {
            0.12: {"pos": [0, -2, 0], "torso": [28, 0, 0], "left_arm": [45, 0, -12], "right_arm": [45, 0, 12], "left_leg": [-50, 0, 0], "right_leg": [35, 0, 0], "head": [-20, 0, 0]},
            0.37: {"pos": [0, -2, 0], "torso": [28, 0, 0], "left_arm": [45, 0, -12], "right_arm": [45, 0, 12], "left_leg": [35, 0, 0], "right_leg": [-50, 0, 0], "head": [-20, 0, 0]}}),
        # the roar: head back, arms flung wide
        "roar": lord(1.2, {
            0.3: {"head": [-38, 0, 0], "torso": [-14, 0, 0], "left_arm": [-35, 0, -72], "right_arm": [-35, 0, 72]},
            1.0: {"head": [-42, 0, 0], "torso": [-16, 0, 0], "left_arm": [-40, 0, -76], "right_arm": [-40, 0, 76]}}),
        # the leap: down on his haunches, then up with both arms raised
        "leap": lord(0.6, {
            0.2: {"pos": [0, -7, 0], "torso": [26, 0, 0], "left_arm": [35, 0, -8], "right_arm": [35, 0, 8], "left_leg": [-40, 0, 0], "right_leg": [-40, 0, 0]},
            0.45: {"pos": [0, 3, 0], "torso": [-8, 0, 0], "left_arm": [-165, 0, -10], "right_arm": [-165, 0, 10], "left_leg": [10, 0, 0], "right_leg": [10, 0, 0]},
            0.58: {"pos": [0, 3, 0], "left_arm": [-165, 0, -10], "right_arm": [-165, 0, 10]}}),
        # the grab: a hand thrown out, closed, hauled back
        "grab": lord(0.7, {
            0.2: {"right_arm": [-105, 8, 0], "right_arm_pos": [0, 0, -7], "torso": [12, -15, 0]},
            0.32: {"right_arm": [-100, 8, 0], "right_arm_pos": [0, 0, -7], "torso": [12, -15, 0]},
            0.5: {"right_arm": [-25, 0, 0], "right_arm_pos": [0, 0, 2], "torso": [-6, 10, 0]}}),
        # the stomp: a foot raised and brought down
        "stomp": lord(0.6, {
            0.25: {"left_leg": [-55, 0, 0], "torso": [-8, 0, 0], "left_arm": [-20, 0, -25], "right_arm": [-20, 0, 25]},
            0.34: {"left_leg": [6, 0, 0], "torso": [10, 0, 0], "pos": [0, -2, 0]}}),
    }


BODIES = [
    {"name": "called_thing", "prefix": "flayer_",
     "base": {"jar": "metus_oblita", "geo": "assets/metus_oblita/geo/flayer.geo.json", "tex": "assets/metus_oblita/textures/entities/flayer.png",
              "anim": "assets/metus_oblita/animations/flayer.animation.json"},
     "recolour": CALLED, "keep": 0.5,
     "pieces": [wings("body2", 1.15, [0, 41, 10]), halo("head1", 1.25, [0, 54, 3])],
     "extra": dict(rise=rise_clip("body1", 56, 1.75), **called_clips())},
    {"name": "lord_of_gehinnom", "prefix": "",
     "base": {"jar": "realmrpg_imps_and_demons", "geo": "assets/realmrpg_demons/geo/demon_lord.geo.json",
              "tex": "assets/realmrpg_demons/textures/entities/demon_lord.png", "anim": "assets/realmrpg_demons/animations/demon_lord.animation.json",
              "glow": "assets/realmrpg_demons/textures/entities/demon_lord_glow.png"},
     "recolour": LORD, "keep": 0.3, "strip": ["wing_right", "wing_left"],
     "pieces": [wings("torso", 1.35, [0, 34, 7]), halo("head", 1.0, [0, 52, 9])],
     "extra": dict(rise=rise_clip("demon_lord", 60, 2.0), death=lord_death(), cast=lord_cast(), **lord_clips())},
]


def build(spec):
    name = spec["name"]
    bj = jar(spec["base"]["jar"])
    doc = rjson(bj, spec["base"]["geo"])
    g = doc["minecraft:geometry"][0]
    bw, bh = g["description"]["texture_width"], g["description"]["texture_height"]
    base_tex = recolour(rimg(bj, spec["base"]["tex"]), spec["recolour"], spec["keep"]).resize((bw, bh), Image.NEAREST)
    base_glow = rimg(bj, spec["base"]["glow"]).resize((bw, bh), Image.NEAREST) if spec["base"].get("glow") else Image.new("RGBA", (bw, bh))
    tiles, glows = [base_tex], [base_glow]
    width, height = bw, bh
    for b in g["bones"]:
        for c in b.get("cubes", []):
            per_face(c)
        if b["name"] in spec.get("strip", []):
            b["cubes"] = []
    grafts = []
    for i, p in enumerate(spec["pieces"]):
        pg = rjson(*p["geo"])["minecraft:geometry"][0]
        pw, ph = pg["description"]["texture_width"], pg["description"]["texture_height"]
        tex = rimg(*p["tex"]).resize((pw, ph), Image.NEAREST)
        if p.get("recolour"):
            tex = recolour(tex, p["recolour"], p["keep"])
        du = width
        tiles.append(tex)
        glows.append(tex if p.get("glow") else Image.new("RGBA", (pw, ph)))
        width += pw
        height = max(height, ph)
        bones = {b["name"]: b for b in pg["bones"]}
        names = []
        for b in pg["bones"]:
            if b["name"] in p["roots"] or b.get("parent") in names:
                names.append(b["name"])
        s, src, dst = p["scale"], p["src"], p["dst"]

        def at(v):
            return [dst[k] + (v[k] - src[k]) * s for k in range(3)]
        tag = "p%d_" % i
        for n in names:
            b = copy.deepcopy(bones[n])
            b["name"] = tag + n
            b["parent"] = tag + b["parent"] if b.get("parent") in names else p["parent"]
            if "pivot" in b:
                b["pivot"] = at(b["pivot"])
            if n in p.get("hollow", []):
                b["cubes"] = []
            add = [0, 0, 0]
            if n in p["roots"] and p.get("rotate"):
                add = [add[k] + p["rotate"][k] for k in range(3)]
            if n in p.get("pose", {}):
                add = [add[k] + p["pose"][n][k] for k in range(3)]
            if any(add):
                b["rotation"] = [b.get("rotation", [0, 0, 0])[k] + add[k] for k in range(3)]
            for c in b.get("cubes", []):
                per_face(c)
                for f in c["uv"].values():
                    f["uv"] = [f["uv"][0] + du, f["uv"][1]]
                c["origin"] = at(c["origin"])
                c["size"] = [c["size"][k] * s for k in range(3)]
                if "pivot" in c:
                    c["pivot"] = at(c["pivot"])
                if "inflate" in c:
                    c["inflate"] *= s
            g["bones"].append(b)
        if p.get("anim"):
            grafts.append((rjson(*p["anim"])["animations"][p["clip"]], tag, set(names)))

    def atlas(parts):
        im, x = Image.new("RGBA", (width, height)), 0
        for t in parts:
            im.paste(t, (x, 0))
            x += t.size[0]
        return im
    g["description"]["texture_width"], g["description"]["texture_height"] = width, height
    g["description"]["identifier"] = "geometry." + name

    # the body's clips, each with the wings' clip fitted to its length, renamed animation.<name>.<clip>
    src = rjson(bj, spec["base"]["anim"])
    anims = {}
    for key, clip in src["animations"].items():
        short = key.split(".")[-1]
        if spec["prefix"] and short.startswith(spec["prefix"]):
            short = short[len(spec["prefix"]):]
        clip = copy.deepcopy(clip)
        length = float(clip.get("animation_length") or 1.0)
        bones = clip.setdefault("bones", {})
        for d, tag, names in grafts:
            k = length / float(d.get("animation_length") or 1.0)
            for bn, ch in d.get("bones", {}).items():
                if bn not in names:
                    continue
                bones[tag + bn] = {chan: ({"%.4f" % (float(t) * k): v for t, v in keys.items()} if isinstance(keys, dict) and all(_isnum(t) for t in keys) else keys)
                                   for chan, keys in ch.items()}
        anims[f"animation.{name}.{short}"] = clip
    for short, clip in spec["extra"].items():
        anims[f"animation.{name}.{short}"] = clip

    json.dump(doc, open(os.path.join(OUT, f"geo/entity/hand/{name}.geo.json"), "w", encoding="utf8"), indent=1)
    json.dump({"format_version": src.get("format_version", "1.8.0"), "animations": anims},
              open(os.path.join(OUT, f"animations/entity/hand/{name}.animation.json"), "w", encoding="utf8"), indent=1)
    d = os.path.join(OUT, "textures/entity/hand")
    atlas(tiles).save(os.path.join(d, f"{name}.png"))
    atlas(glows).save(os.path.join(d, f"{name}_glowmask.png"))
    print(name, "bones", len(g["bones"]), "atlas", (width, height), "clips", sorted(anims))


def main():
    for spec in BODIES:
        build(spec)


if __name__ == "__main__":
    sys.exit(main())
