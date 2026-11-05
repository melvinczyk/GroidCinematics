"""Every doorway of a delve room must meet the others on foot, both ways (docs/delve/FLOW.md): the audit of how rooms connect.

    python tools/join_doors.py [--dry] [set ...]        (from GroidWorld/)

For each room the largest set of doorways a player can walk between, in both directions and with no hop up a full block, is kept; any other doorway is walled up, in the room and in
its variants alike, so a floor is never routed through a door that leads nowhere. Before that, where one block or two of height is all that parts them, a step of the set's own stone is laid
(a slab for a rise of one, a block under it for two): a door walled is a way lost. Lists what it did, and rooms left with no doorway that joins anything.
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
import port_flow as F
import fix_fluids as FX
import level_doors as LD
import room_check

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


def broken(R, doors):
    """Doorways' pairs that cannot be walked, with each door's walk: [(from, to)], {door: cells}."""
    reach = {d: F.walk_from(R, d) for d in doors}
    return [(a, b) for a in doors for b in doors if a != b and not F.meets(reach[a], b)], reach


def lay(R, p, rise, set_):
    """The step at feet cell {p} that takes a rise of {rise} to the floor beside it. What it replaced, to put back."""
    _, _, brick, _, slab, _ = LD.SETS[set_]
    cells = [(p, (slab, {"type": "bottom"}))] if rise == 1 else [(p, (brick, {})), ((p[0], p[1] + 1, p[2]), (slab, {"type": "bottom"}))]
    old = [(q, R.b.get(q)) for q, _ in cells]
    for q, st in cells: R.b[q] = st
    return old


def undo(R, old):
    for q, st in old:
        if st is None: R.b.pop(q, None)
        else: R.b[q] = st


def steps(R, set_):
    """Lays steps until every doorway walks to every other, or none helps. Every step laid: [(feet cell, rise)]."""
    doors = F.door_cells(R)
    bad, reach = broken(R, doors)
    laid = []
    for _ in range(5):
        if not bad: break
        g = {p: n for p, (n, _) in R.b.items() if n.split(":")[-1] not in room_check.AIR}
        w = room_check.Walk((R.sx, R.sy, R.sz), g, {p: pr for p, (_, pr) in R.b.items()}, jumps=False)
        floors = w.floors()
        seen = reach[bad[0][0]]
        tries = []
        for (x, y, z) in seen:
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                for rise in (1, 2):
                    q = (x + dx, y + rise, z + dz)
                    if q not in floors or q in seen: continue
                    if any(w.solid((x, y + k, z)) for k in range(rise + 2)): continue             # room over the step for the player on it
                    if any(abs(x - d[0]) + abs(z - d[2]) <= 2 for d in doors): continue             # a threshold stays clear
                    tries.append(((x, y, z), rise))
        best = None
        for t in sorted(set(tries), key=lambda t: (t[1], t[0]))[:60]:
            old = lay(R, t[0], t[1], set_)
            b2, _ = broken(R, doors)
            undo(R, old)
            if best is None or len(b2) < best[0]: best = (len(b2), t)
        if best is None or best[0] >= len(bad): break
        lay(R, best[1][0], best[1][1], set_)
        laid.append(best[1])
        bad, reach = broken(R, doors)
    return laid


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
            if os.environ.get("ROOM_ONLY") and not __import__("re").search(os.environ["ROOM_ONLY"], r["id"]): continue
            name = r["template"].split(":")[1]
            if not os.path.exists(os.path.join(K.STRUCTURES, name + ".nbt")): continue
            R = room_edit.load(name)
            doors = F.door_cells(R)
            if len(doors) < 2: continue
            if broken(R, doors)[0]:
                laid = steps(R, t["id"])
                if laid:
                    print(f"  {t['id']}/{r['id']}: steps laid {laid}")
                    if not dry:
                        room_edit.save(R, name)
                        for v in r.get("variants", []):
                            V = room_edit.load(v.split(":")[1])
                            for p, rise in laid:
                                lay(V, p, rise, t["id"])
                            room_edit.save(V, v.split(":")[1])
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
