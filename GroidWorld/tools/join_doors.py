"""Every doorway of a delve room must meet the others on foot, both ways (docs/delve/FLOW.md): the audit of how rooms connect.

    python tools/join_doors.py [--dry] [set ...]        (from GroidWorld/)

For each room the largest set of doorways a player can walk between, in both directions and with no hop up a full block, is kept; any other doorway is walled up, in the room and in
its variants alike, so a floor is never routed through a door that leads nowhere. Lists what it did, and rooms left with no doorway that joins anything.
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
import port_flow as F
import fix_fluids as FX

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"


def wall_up(R, d, wall):
    face = R.b[d][1].get("orientation", "north_up").split("_")[0]
    side = (1, 0) if face in ("north", "south") else (0, 1)
    R.nbt.pop(d, None)
    R.b[d] = (wall, {})
    for s in range(-3, 4):
        for up in range(1, 6):
            q = (d[0] + side[0] * s, d[1] + up, d[2] + side[1] * s)
            if R.inside(*q) and not FX.holds(R.b.get(q, ("minecraft:air", {}))[0]): R.b[q] = (wall, {})


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    sets = [a for a in args if a != "--dry"]
    data = json.load(open(THEMES, encoding="utf-8"))
    for t in data["themes"]:
        if sets and t["id"] not in sets: continue
        changed, dead = 0, []
        special = {t["start"], t["guardian"], t.get("boss_room")}
        for r in t["rooms"]:
            name = r["template"].split(":")[1]
            if not os.path.exists(os.path.join(K.STRUCTURES, name + ".nbt")): continue
            R = room_edit.load(name)
            doors = F.door_cells(R)
            if len(doors) < 2: continue
            reach = {d: F.walk_from(R, d) for d in doors}
            best = []
            for d in doors:
                group = [e for e in doors if F.meets(reach[d], e) and F.meets(reach[e], d)]
                if len(group) > len(best): best = group
            gone = [d for d in doors if d not in best]
            if not gone: continue
            if len(best) < 2 and r.get("weight", 0) > 0 and r["id"] not in special: dead.append(r["id"])
            changed += 1
            print(f"  {t['id']}/{r['id']}: {len(doors)} doors, {len(best)} join, {len(gone)} walled")
            if dry: continue
            wall = FX._wall(R)
            for nm in [name] + [v.split(":")[1] for v in r.get("variants", [])]:
                V = R if nm == name else room_edit.load(nm)
                for d in gone:
                    if d in V.b: wall_up(V, d, wall)
                room_edit.save(V, nm)
        print(f"{t['id']}: {changed} rooms changed; left with one working door: {dead}")


if __name__ == "__main__":
    main()
