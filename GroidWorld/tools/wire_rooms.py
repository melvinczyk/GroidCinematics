"""Adds written room templates to a set in memory/delve/themes.json (idempotent: a room already listed is updated, not repeated).

    python3 tools/wire_rooms.py <theme id> <structures folder, e.g. frozen/delve> room:weight:max:kind,kind ...      (from GroidWorld/)

A room's variants are every <room>_b, <room>_c ... template on disk (same size and doorways: delve_kit.build checks that). Kinds: combat, ambush,
elite, boon, curse, rest, treasure, passage (docs/DELVE_ROOMS.md).
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources", "data", "groidcinematics")
THEMES = os.path.join(RES, "memory", "delve", "themes.json")


def main(theme, folder, specs):
    with open(THEMES) as f: d = json.load(f)
    t = next(x for x in d["themes"] if x["id"] == theme)
    have = {r["id"]: r for r in t["rooms"]}
    for spec in specs:
        rid, weight, mx, kinds = spec.split(":")
        entry = {"id": rid, "template": f"groidcinematics:{folder}/{rid}", "weight": int(weight), "max": int(mx)}
        if kinds: entry["kinds"] = kinds.split(",")
        variants = [f"groidcinematics:{folder}/{rid}_{c}" for c in "bcdefgh" if os.path.exists(os.path.join(RES, "structures", folder, f"{rid}_{c}.nbt"))]
        if not os.path.exists(os.path.join(RES, "structures", folder, rid + ".nbt")): raise SystemExit(f"{rid}: no template on disk")
        if variants: entry["variants"] = variants
        if rid in have: have[rid].clear(); have[rid].update(entry)
        else: t["rooms"].append(entry)
    with open(THEMES, "w") as f: f.write(json.dumps(d, indent=2) + "\n")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
