"""Marks each delve set's miniboss and optional-boss arenas in themes.json (docs/delve/ENCOUNTERS.md).

    python tools/wire_encounters.py [--dry]        (from GroidWorld/)

A room is a **miniboss arena** when it was built as one (its kinds list `elite` first, the rule of docs/DELVE_ROOMS.md) or it is a set's grand hall,
and it is at least 17 across. A miniboss arena at least 25 across also takes **nemesis** (an optional boss may wait there, when the floor puts it in a
dead end). The entrance, guardian and boss rooms are never touched. Re-running it is safe: it only adds the two kinds, and never twice.
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
STRUCT = "src/main/resources/data/groidcinematics/structures/"


def size(template):
    ns, path = template.split(":")
    f = STRUCT + path + ".nbt"
    if not os.path.exists(f): return None
    return rc.load(f)[0]


def main():
    dry = "--dry" in sys.argv
    data = json.load(open(THEMES, encoding="utf-8"))
    for t in data["themes"]:
        special = {t["start"], t["guardian"], t.get("boss_room")}
        mini, nem = [], []
        for r in t["rooms"]:
            kinds = r.get("kinds", [])
            if r["id"] in special or not kinds or "passage" in kinds: continue
            built = kinds[0] == "elite" or r["id"].startswith("grand_hall")
            s = size(r["template"])
            if not built or s is None: continue
            across = max(s[0], s[2])
            if across < 17: continue
            if "miniboss" not in kinds: kinds.append("miniboss")
            mini.append(f"{r['id']} {s[0]}x{s[2]}")
            if across >= 25:
                if "nemesis" not in kinds: kinds.append("nemesis")
                nem.append(r["id"])
            r["kinds"] = kinds
        print(f"{t['id']}: miniboss {len(mini)} ({', '.join(mini)}); nemesis {len(nem)} ({', '.join(nem)})")
    if not dry:
        with open(THEMES, "w", encoding="utf-8", newline="\n") as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
            f.write("\n")


if __name__ == "__main__":
    main()
