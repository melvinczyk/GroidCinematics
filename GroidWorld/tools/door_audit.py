"""Can a player get through a delve room's doors? Checks every room of every set in themes.json the way memory/delve/Floor places it.

    python tools/door_audit.py [--only copper] [--json out.json] [-v]

Per template (variants too), against what Floor does (the jigsaw's final state goes in, a spare doorway has its whole hole sealed, up to MAX_HOLE cells):

  NO_DOOR    no jigsaw at all: the room can only be reached if it is the start
  OFF_FACE   a jigsaw is not on the box's face it looks through: the next room cannot join it
  SILL       the doorway has nothing to stand on (its final state has no floor)
  SHUT       the 2 cells above the jigsaw are not clear: the doorway is walled up
  DEAD_DOOR  from just inside this doorway the player cannot walk into the room (a pocket of under 6 cells)
  SPLIT      door A cannot walk to door B inside the room (one way or both)
  TRAP       floor a player can drop to from a doorway and never climb back from (a patch of 6 cells or more): the fight ends and there is no way out
  LEAK       a place the player walks to is open to the outside of the box and no doorway's seal covers it: it leads to the void
  OPEN_WALL  a doorway's hole is over MAX_HOLE cells: not a door but a missing wall, which no seal can close

Per set: the start needs a way on besides the main door, the guardian and boss room need a main door. Exit status: number of templates with findings.
Run from GroidWorld/.
"""
import argparse, concurrent.futures, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

TAKEN_OUT = {"white_concrete", "light_gray_concrete", "gray_concrete", "black_concrete", "yellow_concrete", "cyan_concrete", "structure_block"}   # Floor.marks
MAX_HOLE = 64                                                     # Floor.MAX_HOLE
RES = "src/main/resources/data/groidcinematics"
OUT = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
SIDE = {"north": (1, 0), "south": (1, 0), "west": (0, 1), "east": (0, 1)}


def path_of(res):
    ns, rel = res.split(":", 1)
    return os.path.join(RES, "structures", rel + ".nbt") if ns == "groidcinematics" else None


def jigsaws(g, props, nbt):
    out = []
    for p, n in g.items():
        if n.endswith("jigsaw"):
            d = nbt.get(p, {})
            out.append((p, props[p].get("orientation", "north_up").split("_")[0], d.get("final_state", "minecraft:air"), "main_path" in d.get("pool", "")))
    return sorted(out)


def seal_cells(jig, face):
    x, y, z = jig
    if face in OUT:
        sx, sz = SIDE[face]
        return {(x + sx * s, y + u, z + sz * s) for u in range(1, 5) for s in range(-2, 3)}
    return {(x + a, y, z + b) for a in range(-3, 4) for b in range(-3, 4)}


def audit(path):
    size, g, props, nbt, _ = rc.load(path)
    sx, sy, sz = size
    doors = jigsaws(g, props, nbt)
    for p in [p for p, n in g.items() if n.split(":")[-1] in TAKEN_OUT]: del g[p]
    found = []
    if not doors: found.append(("NO_DOOR", ""))
    for p, face, final, _ in doors:                              # as placed: the jigsaw becomes its final state
        name = final.split("[")[0]
        if name.split(":")[-1] in rc.AIR: g.pop(p, None)
        else: g[p] = name
        props[p] = {}
    w = rc.Walk(size, g, props, jumps=True, cache=True)

    def on_edge(q): return q[0] in (0, sx - 1) or q[2] in (0, sz - 1)

    horizontal = []
    for i, (p, face, final, main) in enumerate(doors):
        x, y, z = p
        if face in OUT:
            ok = {"north": z == 0, "south": z == sz - 1, "west": x == 0, "east": x == sx - 1}[face]
            if not ok: found.append(("OFF_FACE", f"door {p} looks {face}"))
            horizontal.append(i)
        else:
            ok = (face == "up" and y == sy - 1) or (face == "down" and y == 0)
            if not ok: found.append(("OFF_FACE", f"door {p} looks {face}"))
            continue
        if not w.solid(p): found.append(("SILL", f"door {p} {face}: {final}"))
        if w.solid((x, y + 1, z)) or w.solid((x, y + 2, z)): found.append(("SHUT", f"door {p} {face}: {g.get((x, y + 1, z), 'air')} / {g.get((x, y + 2, z), 'air')}"))

    # walking from each doorway (the other doorways treated as open, stopping at the box)
    reach = {}
    for i in horizontal:
        (x, y, z), face, _, _ = doors[i]
        dx, dz = OUT[face]
        starts = [(x - dx * k, y + 1 + up, z - dz * k) for k in (0, 1, 2) for up in (0, 1, -1)]
        reach[i] = w.reach(starts)
        if len(reach[i]) < 6: found.append(("DEAD_DOOR", f"door {doors[i][0]} {face}: {len(reach[i])} cells"))

    def touches(seen, i):
        (x, y, z), face, _, _ = doors[i]
        dx, dz = OUT[face]
        sdx, sdz = SIDE[face]
        for k in (0, 1, 2):
            for s in (-1, 0, 1):
                for up in (0, 1, -1):
                    if (x - dx * k + sdx * s, y + 1 + up, z - dz * k + sdz * s) in seen: return True
        return False

    for i in horizontal:
        (x, y, z), face, _, _ = doors[i]
        dx, dz = OUT[face]
        home = {(x - dx * k + SIDE[face][0] * s, y + 1 + u, z - dz * k + SIDE[face][1] * s) for k in (0, 1, 2) for s in (-1, 0, 1) for u in (0, 1, -1)}
        bad = sum(len(p) for p, _ in traps(w, reach[i], home))
        if bad >= 6:
            found.append(("TRAP", f"door {doors[i][0]} {face}: {bad} cells with no way back"))
            break

    for i in horizontal:
        for j in horizontal:
            if i != j and not touches(reach[i], j):
                found.append(("SPLIT", f"door {doors[i][0]} {doors[i][1]} cannot walk to door {doors[j][0]} {doors[j][1]}"))

    # the hole round each doorway, flood-filled over open cells in the wall's plane, as Floor.opening seals it
    sealed = set()
    for p, face, _, _ in doors:
        if face not in OUT:
            sealed |= seal_cells(p, face); continue
        x, y, z = p
        sdx, sdz = SIDE[face]
        todo = [(x, y + 1, z)] if not w.solid((x, y + 1, z)) else []
        hole = set(todo)
        while todo:
            c = todo.pop()
            for n in ((c[0] + sdx, c[1], c[2] + sdz), (c[0] - sdx, c[1], c[2] - sdz), (c[0], c[1] + 1, c[2]), (c[0], c[1] - 1, c[2])):
                if n not in hole and n[1] > y and 0 <= n[0] < sx and n[1] < sy and 0 <= n[2] < sz and not w.solid(n): hole.add(n); todo.append(n)
        if len(hole) > MAX_HOLE: found.append(("OPEN_WALL", f"door {p} {face}: {len(hole)} cells"))
        else: sealed |= hole

    # the void: a walked-to cell beside the box's outside, where no doorway's seal stands
    seen = set().union(*reach.values()) if reach else set()
    leak = set()
    for (x, y, z) in seen:
        for h in (0, 1):
            q = (x, y + h, z)
            if on_edge(q) and q not in sealed and not w.solid(q): leak.add(q)
    if leak:
        found.append(("LEAK", f"{len(leak)} cells, e.g. {sorted(leak)[:4]}"))
    return {"size": size, "doors": [(list(p), f, m) for p, f, _, m in doors], "found": found}


def traps(w, seen, home):
    """The flat patches (4 cells or more) of {seen} from which {home} cannot be walked back to, as (patch, the cells they can reach). One reverse walk from home
    finds every cell with no way back; the old check walked on from each patch in turn."""
    stuck = w.trapped(seen, [c for c in home if c in seen])
    left, out = set(stuck), []
    while left:
        c = left.pop()
        patch, todo = {c}, [c]
        while todo:
            x, y, z = todo.pop()
            for q in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
                if q in left:
                    left.discard(q)
                    patch.add(q)
                    todo.append(q)
        if len(patch) >= 4: out.append((patch, ()))
    return out


def rooms_of(theme):
    for r in theme["rooms"]:
        v = r.get("variants", "")
        v = v.split() if isinstance(v, str) else v
        yield r, [r["template"]] + list(v)


def main():
    a = argparse.ArgumentParser(); a.add_argument("--only", default=""); a.add_argument("--json"); a.add_argument("-v", action="store_true")
    o = a.parse_args()
    themes = json.load(open(os.path.join(RES, "memory/delve/themes.json"), encoding="utf8"))["themes"]
    res, bad, sets = {}, 0, []
    tally = {}
    jobs = sorted({path_of(tp) for t in themes if not o.only or o.only == t["id"] for r, temps in rooms_of(t) for tp in temps if path_of(tp) and os.path.exists(path_of(tp))})
    with concurrent.futures.ProcessPoolExecutor() as pool:                                   # every template is its own job: the audit was minutes of one core
        done = dict(zip(jobs, pool.map(audit, jobs, chunksize=2)))
    for t in themes:
        if o.only and o.only != t["id"]: continue
        mains, plain = {}, {}
        for r, temps in rooms_of(t):
            for tp in temps:
                f = path_of(tp)
                if f is None or not os.path.exists(f):
                    print(f"{t['id']:16} {tp}: template missing"); bad += 1; continue
                x = done[f]
                res[tp] = x
                mains[r["id"]] = sum(1 for d in x["doors"] if d[2])
                plain[r["id"]] = sum(1 for d in x["doors"] if not d[2])
                if x["found"]:
                    bad += 1
                    for k, _ in x["found"]: tally[k] = tally.get(k, 0) + 1
                    kinds = sorted({k for k, _ in x["found"]})
                    print(f"{t['id']:16} {tp.split('/')[-1]:30} {'x'.join(map(str, x['size'])):10} {' '.join(kinds)}")
                    if o.v:
                        for k, m in x["found"]: print(f"      {k}: {m}")
        s = t["start"]
        if plain.get(s, 0) < 1: sets.append(f"{t['id']}: start {s} has no door but the main one ({mains.get(s)} main): the floor cannot grow from it")
        if mains.get(s, 0) < 1: sets.append(f"{t['id']}: start {s} has no main door: no floor can be laid")
        for k in ("guardian", "bossRoom", "boss_room"):
            if t.get(k) and t[k] in mains and mains[t[k]] < 1: sets.append(f"{t['id']}: {k} {t[k]} has no main door")
    print("-- per set:"); [print("  ", s) for s in sets] or print("   ok")
    print(f"-- {len(res)} templates, {bad} with findings; {tally}")
    if o.json: json.dump(res, open(o.json, "w"), indent=1)
    sys.exit(min(bad + len(sets), 100))


if __name__ == "__main__":
    main()
