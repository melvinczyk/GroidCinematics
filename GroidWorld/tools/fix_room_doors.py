"""Repairs what tools/door_audit.py finds in shipped delve rooms, so that a player can walk between every door of a room and nowhere out of it.

    python tools/fix_room_doors.py [--only copper] [--dry] [room/path ...]       (from GroidWorld/)

What it does, and nothing else:
  - clears props and fill out of a doorway's 3 wide, 3 high way (a walled-up door opened)
  - walls the box's outer skin wherever a player can walk to it and no doorway is there (an opening onto the void closed, with the wall's own block)
  - fills or floors a shaft that runs out of the box's bottom, where a player can fall through it (a hole up to 12 columns is filled to the floor it opens in)
  - takes out stray jigsaws inside a room
  - joins doors that cannot walk to each other: up to 3 ladders a room (against the ledge's own wall, the shortest climb); a door still cut off, such as a
    gallery behind a railing, is retired: walled up, its jigsaw gone, in the room and its variants alike (a variant must keep its room's doors)

Rooms it does not change are not rewritten. The audit is the gate: run it after any maker.
"""
import argparse, collections, json, multiprocessing, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc
import room_edit
import door_audit as A

NOT_WALL = ("stairs", "slab", "_wall", "fence", "_bars", "pane", "door", "lantern", "torch", "chain", "button", "ladder", "vine", "sign", "carpet", "jigsaw",
            "concrete", "structure_block", "chest", "barrel", "lamp", "urn", "leaves", "glass")
DIRS = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def view(R):
    g, props = {}, {}
    for p, (n, pr) in R.b.items():
        if n.split(":", 1)[-1] in rc.AIR or n.split(":")[-1] in A.TAKEN_OUT: continue      # Floor takes these out as it places the room
        g[p] = n
        props[p] = pr
    return g, props


def doors_of(R):
    out = []
    for p, (n, pr) in sorted(R.b.items()):
        if n.endswith("jigsaw"):
            d = R.nbt.get(p)
            final = d[1]["final_state"][1] if d else "minecraft:air"
            out.append((p, pr.get("orientation", "north_up").split("_")[0], final))
    return out


def walker(R, doors):
    g, props = view(R)
    for p, _, final in doors:
        name = final.split("[")[0]
        if name.split(":")[-1] in rc.AIR: g.pop(p, None)
        else: g[p] = name
        props[p] = {}
    return rc.Walk((R.sx, R.sy, R.sz), g, props, jumps=True)


def seeds(p, face):
    dx, dz = DIRS[face]
    return [(p[0] - dx * k, p[1] + 1 + u, p[2] - dz * k) for k in (0, 1, 2) for u in (0, 1, -1)]


def near_door(seen, p, face):
    dx, dz = DIRS[face]
    sx, sz = A.SIDE[face]
    return any((p[0] - dx * k + sx * s, p[1] + 1 + u, p[2] - dz * k + sz * s) in seen for k in (0, 1, 2) for s in (-1, 0, 1) for u in (0, 1, -1))


def unshut(R, doors, w):
    n = 0
    for p, face, _ in doors:
        if face not in DIRS: continue
        x, y, z = p
        if not (w.solid((x, y + 1, z)) or w.solid((x, y + 2, z))): continue
        dx, dz = DIRS[face]
        sx, sz = A.SIDE[face]
        for s in (-1, 0, 1):
            for d in (0, 1):
                for u in (1, 2, 3):
                    q = (x - dx * d + sx * s, y + u, z - dz * d + sz * s)
                    if R.inside(*q) and not R.is_air(*q):
                        R.air(*q)
                        n += 1
    return n


def wall_block(R, w):
    c = collections.Counter()
    for (x, y, z), n in w.g.items():
        if (x in (0, R.sx - 1) or z in (0, R.sz - 1)) and w.solid((x, y, z)) and not rc.has(n.split(":")[-1], NOT_WALL): c[n] += 1
    return c.most_common(1)[0][0] if c else "minecraft:stone_bricks"


def door_window(doors, w):
    """The cells of each doorway's own hole: 5 wide, 5 high at most round the jigsaw, joined to it."""
    keep = set()
    for p, face, _ in doors:
        if face not in DIRS: continue
        x, y, z = p
        sx, sz = A.SIDE[face]
        win = {(x + sx * s, y + u, z + sz * s) for s in range(-2, 3) for u in range(1, 6)}
        todo = [(x, y + 1, z)]
        while todo:
            c = todo.pop()
            if c in keep or c not in win or w.solid(c): continue
            keep.add(c)
            todo += [(c[0] + sx, c[1], c[2] + sz), (c[0] - sx, c[1], c[2] - sz), (c[0], c[1] + 1, c[2]), (c[0], c[1] - 1, c[2])]
    return keep


def reaches(w, doors):
    return {i: w.reach(seeds(p, f)) for i, (p, f, _) in enumerate(doors) if f in DIRS}


def seal_skin(R, doors, w, reach):
    keep = door_window(doors, w)
    block = wall_block(R, w)
    sx, sz = R.sx, R.sz
    seen = set().union(*reach.values()) if reach else set()
    todo = []
    for (x, y, z) in seen:
        for h in (0, 1):
            q = (x, y + h, z)
            if (x in (0, sx - 1) or z in (0, sz - 1)) and q not in keep and not w.solid(q): todo.append(q)
    done = set()
    while todo:
        c = todo.pop()
        if c in done or c in keep or not R.inside(*c) or w.solid(c): continue
        done.add(c)
        x, y, z = c
        steps = [(x, y + 1, z), (x, y - 1, z)]
        if x in (0, sx - 1): steps += [(x, y, z + 1), (x, y, z - 1)]
        if z in (0, sz - 1): steps += [(x + 1, y, z), (x - 1, y, z)]
        todo += [q for q in steps if q[0] in (0, sx - 1) or q[2] in (0, sz - 1)]
    for c in done: R.set(*c, block)
    return len(done)


def floor_shafts(R, w, reach):
    """A column open from beside a walked cell down through the box's bottom: a fall out of the room. A small hole is filled up to the floor it
    opens in; a chasm keeps its depth and gets a floor."""
    seen = set().union(*reach.values()) if reach else set()
    block = wall_block(R, w)
    cols = {}
    for (x, y, z) in seen:
        for dx, dz in DIRS.values():
            n = (x + dx, z + dz)
            if R.inside(n[0], 0, n[1]) and all(not w.solid((n[0], yy, n[1])) and not rc.has(w.g.get((n[0], yy, n[1]), ""), rc.FLUID) for yy in range(0, y)):
                cols[n] = max(cols.get(n, 0), y)
    done, count = set(), 0
    for c in sorted(cols):
        if c in done: continue
        part, todo = set(), [c]
        while todo:
            q = todo.pop()
            if q in part or q not in cols: continue
            part.add(q)
            todo += [(q[0] + dx, q[1] + dz) for dx, dz in DIRS.values()]
        done |= part
        for x, z in part:
            for yy in range(0, cols[(x, z)] if len(part) <= 12 else 1):
                if R.is_air(x, yy, z): R.set(x, yy, z, block)
            count += 1
    return count


def ladder(R, doors, w, low, high):
    """A ladder from floor already walked (low) up to a ledge that is not (high): against a wall the whole way, the shortest climb."""
    best = None
    busy = set()
    for p, face, _ in doors:                                         # never in a doorway's way
        if face not in DIRS: continue
        dx, dz = DIRS[face]
        sx, sz = A.SIDE[face]
        for d in (0, 1, 2):
            for s in (-1, 0, 1): busy.add((p[0] - dx * d + sx * s, p[2] - dz * d + sz * s))
    for (x, y1, z) in high:
        for face, (dx, dz) in DIRS.items():
            nx, nz = x + dx, z + dz
            if not (0 < nx < R.sx - 1 and 0 < nz < R.sz - 1) or (nx, nz) in busy: continue
            if w.solid((nx, y1, nz)) or w.solid((nx, y1 + 1, nz)): continue
            y0 = y1 - 1
            while y0 > 0 and not w.solid((nx, y0, nz)): y0 -= 1
            y0 += 1
            h = y1 - y0
            if h < 2 or (nx, y0, nz) not in low: continue
            if not all(w.solid((x, yy, z)) and not w.tall((x, yy, z)) for yy in range(y0, y1)): continue
            if any((nx, yy, nz) in w.g for yy in range(y0, y1)): continue
            if best is None or h < best[0]: best = (h, nx, y0, nz, y1, face)
    if not best: return False
    _, nx, y0, nz, y1, face = best
    for yy in range(y0, y1): R.set(nx, yy, nz, "minecraft:ladder", facing=face, waterlogged="false")
    return True


def retire(R, p, face, final, block):
    """A door given up: its sill the final block, its hole walled two deep, its jigsaw gone."""
    x, y, z = p
    R.nbt.pop(p, None)
    R.set(x, y, z, final.split("[")[0])
    if face not in DIRS: return
    dx, dz = DIRS[face]
    sx, sz = A.SIDE[face]
    for d in (0, 1):
        for s_ in range(-3, 4):
            for u in range(1, 7):
                q = (x - dx * d + sx * s_, y + u, z - dz * d + sz * s_)
                if R.inside(*q) and R.is_air(*q) and (d == 0 or abs(s_) <= 2): R.set(*q, block)


def is_main(R, p):
    d = R.nbt.get(p)
    return bool(d) and "main_path" in d[1].get("pool", (8, ""))[1]


def join_doors(R, log):
    """Every door walks to every other, both ways, or is retired. The room's part is the one with its main door, else the one with the most floor."""
    retired = []
    for _ in range(24):
        doors = doors_of(R)
        w = walker(R, doors)
        reach = reaches(w, doors)
        if len(reach) < 2: break
        joined = lambda i, j: near_door(reach[i], doors[j][0], doors[j][1])
        parts = []
        for i in reach:
            for q in parts:
                if joined(i, q[0]) and joined(q[0], i):
                    q.append(i)
                    break
            else: parts.append([i])
        if len(parts) == 1: break
        parts.sort(key=lambda q: (not any(is_main(R, doors[i][0]) for i in q), -len(reach[q[0]]), q[0]))
        hub = parts[0][0]
        other = parts[-1][0]
        placed = False
        if log["ladders"] < 3:
            if not joined(hub, other): placed = ladder(R, doors, w, reach[hub], reach[other] - reach[hub])
            elif not joined(other, hub): placed = ladder(R, doors, w, reach[other], reach[hub] - reach[other])
        if placed:
            log["ladders"] += 1
            continue
        p, face, final = doors[other]
        retire(R, p, face, final, wall_block(R, w))
        retired.append(p)
        log["retired"] += 1
    return retired


def untrap(R, log):
    """Floor that can be dropped to and not climbed back from: a ladder out (up to 3 more), else a small pit filled level with what it hangs from."""
    made = 0
    for _ in range(16):
        doors = doors_of(R)
        w = walker(R, doors)
        reach = reaches(w, doors)
        if not reach: return
        i = next(iter(reach))
        p, face, _ = doors[i]
        dx, dz = DIRS[face]
        sx, sz = A.SIDE[face]
        home = {(p[0] - dx * k + sx * s, p[1] + 1 + u, p[2] - dz * k + sz * s) for k in (0, 1, 2) for s in (-1, 0, 1) for u in (0, 1, -1)}
        bad = A.traps(w, reach[i], home)
        if sum(len(q) for q, _ in bad) < 6: return
        bad.sort(key=lambda t: -len(t[0]))
        patch, can = bad[0]
        good = reach[i] - can
        if made < 3 and ladder(R, doors, w, can, good):
            made += 1
            log["ladders"] += 1
            continue
        if len(patch) > 40:
            log["trap_left"] += 1
            return
        block = wall_block(R, w)
        for (x, y, z) in patch:
            R.set(x, y, z, block)
        log["pits_filled"] += 1


def repair(path, also_retire=()):
    R = room_edit.load(None, file=path)
    before = dict(R.b)
    log = collections.Counter()
    w = walker(R, doors_of(R))
    for p, face, final in doors_of(R):
        on = {"north": p[2] == 0, "south": p[2] == R.sz - 1, "west": p[0] == 0, "east": p[0] == R.sx - 1, "up": p[1] == R.sy - 1, "down": p[1] == 0}[face]
        if not on:
            R.nbt.pop(p, None)
            R.set(*p, final.split("[")[0])
            log["stray"] += 1
    for p, face, final in doors_of(R):
        if p in also_retire:
            retire(R, p, face, final, wall_block(R, w))
            log["retired"] += 1
    doors = doors_of(R)
    log["unshut"] = unshut(R, doors, walker(R, doors))
    w = walker(R, doors)
    log["skin"] = seal_skin(R, doors, w, reaches(w, doors))
    w = walker(R, doors)
    log["floored"] = floor_shafts(R, w, reaches(w, doors))
    retired = join_doors(R, log)
    untrap(R, log)
    return R, R.b != before, {k: v for k, v in log.items() if v}, retired


def work(job):
    """One room and its variants: the doors any of them gives up, all of them give up."""
    files, dry = job
    gone, out = set(), {}
    for _ in range(4):                                                # the room first: its variants start from the doors it gave up
        again = False
        for f in files:
            out[f] = repair(f, gone)
            if set(out[f][3]) - gone:
                gone |= set(out[f][3])
                again = True
        if not again: break
    report = []
    for f, (R, changed, log, _) in out.items():
        if changed and not dry: R.write("", "", path=f)
        report.append((f, changed, log, len(doors_of(R))))
    return report


def main():
    a = argparse.ArgumentParser()
    a.add_argument("rooms", nargs="*")
    a.add_argument("--only", default="")
    a.add_argument("--dry", action="store_true")
    o = a.parse_args()
    themes = json.load(open(os.path.join(A.RES, "memory/delve/themes.json"), encoding="utf8"))["themes"]
    jobs, seen = [], set()
    for t in themes:
        if o.only and o.only != t["id"]: continue
        for r, temps in A.rooms_of(t):
            fs = [A.path_of(tp) for tp in temps]
            fs = [f for f in fs if f and os.path.exists(f) and f not in seen and (not o.rooms or any(x in f.replace(os.sep, "/") for x in o.rooms))]
            seen.update(fs)
            if fs: jobs.append((fs, o.dry))
    total = collections.Counter()
    with multiprocessing.Pool(max(2, os.cpu_count() - 4)) as pool:
        results = pool.map(work, jobs, chunksize=1)
    for rep_ in results:
        for f, changed, log, ndoors in rep_:
            if not changed: continue
            name = os.path.relpath(f, os.path.join(A.RES, "structures")).replace(os.sep, "/")[:-4]
            print(f"{name:45} doors {ndoors}  {log}")
            total.update(log)
            total["rooms"] += 1
    print("--", dict(total))


if __name__ == "__main__":
    main()
