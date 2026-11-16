"""Rebuild the Dwemer redesigns into assets/groidcinematics (geo, texture, glowmask, animations) from their 3dixel models.
Usage (from GroidWorld/): python tools/dwemer_redesign/build.py [roller bolt cicada arc junction bowlder]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import export, importlib

ROOT = os.path.dirname(os.path.dirname(HERE))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "groidcinematics")
MOBS = {"roller": ("brass_roller", "roller_anim"), "bolt": ("bolt_thrower", "bolt_anim"), "cicada": ("bronze_cicada", "cicada_anim"),
        "arc": ("arc_spider", "arc_anim"), "junction": ("pressure_junction", "junction_anim"), "bowlder": ("brass_bowlder", "bowlder_anim")}


def build(key):
    ident, anim_mod = MOBS[key]
    m = importlib.import_module(key); a = importlib.import_module(anim_mod)
    parts = m.build_parts()
    geo = export.export(parts, m.BONES, ident, os.path.join(A, "geo", "delve", ident + ".geo.json"), os.path.join(A, "textures", "entity", "delve", ident + ".png"),
                        vis=(6, 4, 1.5))
    clips = a.clips()
    for name, c in clips.items():
        for b in c["bones"]:
            assert b in m.BONES, (ident, name, b)
    doc = {"format_version": "1.8.0", "geckolib_format_version": 2, "animations": {n: export.sample(c) for n, c in clips.items()}}
    json.dump(doc, open(os.path.join(A, "animations", "delve", ident + ".animation.json"), "w"))
    print(ident, len(parts), "cubes", geo["minecraft:geometry"][0]["description"]["texture_height"], "px tall;", len(clips), "clips")


if __name__ == "__main__":
    for k in (sys.argv[1:] or list(MOBS)): build(k)
