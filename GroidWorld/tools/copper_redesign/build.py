"""Rebuild the Copper Works and Magnetic Caves redesigns into assets/groidcinematics (geo, texture, glowmask) from their 3dixel models. The rigs (bone names and
pivots) are the old ones, so the animation files stay as they are. Usage (from GroidWorld/): python tools/copper_redesign/build.py [mob ...]"""
import json, os, sys, importlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import cu
sys.path.insert(0, os.path.join(os.path.dirname(HERE), "dwemer_redesign"))
import export

A = os.path.join(os.path.dirname(os.path.dirname(HERE)), "src", "main", "resources", "assets", "groidcinematics")
MOBS = {"rod_sentry": (1, True), "coil_wisp": (1, True), "verdigris_mite": (1, False), "coppersmith": (1, False), "patina_warden": (4, True),
        "observer_array": (1, True), "lodestone_shulker": (1, True), "ferrous_hound": (1, False), "shock_cube": (4, False),
        "degausser": (1, True), "magpie_drone": (1, True), "ferro_spiker": (1, True), "lodestone_maneater": (1, True),
        "wallwright": (1, True), "rubble_mimic": (1, True), "pillar_sentinel": (1, True),
        "fallout_fly": (1, True), "blistered_brute": (1, True), "sulfur_shellback": (1, True), "rad_tick": (1, True), "sludge_toad": (1, True),
        "isotope_beetle": (1, True), "quillback": (1, True)}
NEW = {"magpie_drone": (1.5, 1.2, 0.5), "ferro_spiker": (2.0, 1.5, 0.5), "lodestone_maneater": (3.0, 2.5, 0.75), "wallwright": (2.0, 2.2, 1.0),
       "rubble_mimic": (1.8, 1.2, 0.5), "pillar_sentinel": (4.5, 2.6, 1.2),
       "rad_tick": (1.2, 0.8, 0.3), "sludge_toad": (1.6, 1.2, 0.5), "isotope_beetle": (1.8, 1.6, 0.6), "quillback": (2.4, 1.6, 0.6)}          # new mobs (no old rig): visible bounds


def build(ident):
    stages, glow = MOBS[ident]
    m = importlib.import_module(ident); layout = None
    if ident in NEW:
        old = {"bones": [], "description": {"visible_bounds_width": NEW[ident][0], "visible_bounds_height": NEW[ident][1], "visible_bounds_offset": [0, NEW[ident][2], 0]}}
    else:
        old = json.load(open(os.path.join(A, "geo", "delve", ident + ".geo.json")))["minecraft:geometry"][0]
    for b in old["bones"]:                                      # the rig must match the old one (the animations use it)
        assert b["name"] in m.BONES, (ident, b["name"])
        assert [round(v, 3) for v in b["pivot"]] == [round(m.BONES[b["name"]][1][0], 3), round(m.BONES[b["name"]][1][1], 3), round(-m.BONES[b["name"]][1][2], 3)], (ident, b["name"])
    d = old["description"]
    for s in range(stages):
        cu.STAGE[0] = s
        suf = "" if s == 0 else "_%d" % s
        geo = export.export(m.build_parts(), m.BONES, ident, os.path.join(A, "geo", "delve", ident + ".geo.json"),
                            os.path.join(A, "textures", "entity", "delve", ident + suf + ".png"),
                            atlas_w=128, vis=(d["visible_bounds_width"], d["visible_bounds_height"], d["visible_bounds_offset"][1]))
        cubes = [c for b in geo["minecraft:geometry"][0]["bones"] for c in b.get("cubes", [])]
        assert layout is None or layout == [c["uv"] for c in cubes], "stage layouts differ"
        layout = [c["uv"] for c in cubes]
        if not glow: os.remove(os.path.join(A, "textures", "entity", "delve", ident + suf + "_glowmask.png"))
    cu.STAGE[0] = 0
    print(ident, len(layout), "cubes", geo["minecraft:geometry"][0]["description"]["texture_height"], "px tall")


if __name__ == "__main__":
    for k in (sys.argv[1:] or list(MOBS)): build(k)
