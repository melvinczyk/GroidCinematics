"""Gives every delve room's TRAP (door_audit.py: floor a player drops to and cannot climb back from) a way out: a ladder from the pit up to floor that leads back.

    python tools/fix_traps.py [--only frozen] [--dry]      (from GroidWorld/; then python tools/door_audit.py)

Per template with a TRAP: walk it from its doorways as door_audit does, find the cells with no way back (Walk.trapped), group them into patches, and for each
patch hang a ladder (delve_kit._ladder_for: on a wall, or a post set for it, cutting a hatch where a ceiling is in the way) from the pit to the nearest floor
that does lead back. Repeats until the room is clean or nothing more can be done; templates are rewritten only when something was set. A room it cannot mend
is printed, to be fixed by hand or left at weight 0.
"""
import argparse, concurrent.futures, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc
import delve_kit as K
import door_audit as da
import room_edit as re_

K.declutter = lambda R: None                                  # a fix adds a ladder; it must not tidy the rest of a shipped room


def state(R):
    """The room as door_audit walks it: jigsaws as their final state, a cached walker; the cells reached from the doorways, and the doorways' home cells."""
    g = {p: n for p, (n, _) in R.b.items() if n.split(":")[-1] not in rc.AIR}
    props = {p: pr for p, (n, pr) in R.b.items()}
    doors = []
    for p, n in list(g.items()):
        if not n.endswith("jigsaw"): continue
        o = props[p].get("orientation", "north_up").split("_")[0]
        d = R.nbt.get(p, (10, {}))[1]
        final = d.get("final_state", (8, "minecraft:air"))[1].split("[")[0]
        if final.split(":")[-1] in rc.AIR: g.pop(p)
        else: g[p] = final
        props[p] = {}
        doors.append((p, o))
    w = rc.Walk((R.sx, R.sy, R.sz), g, props, jumps=True, cache=True)
    reach, home = set(), set()
    for (x, y, z), face in doors:
        if face not in da.OUT: continue
        dx, dz = da.OUT[face]
        reach |= w.reach([(x - dx * k, y + 1 + up, z - dz * k) for k in (0, 1, 2) for up in (0, 1, -1)])
        home |= {(x - dx * k + da.SIDE[face][0] * s, y + 1 + u, z - dz * k + da.SIDE[face][1] * s) for k in (0, 1, 2) for s in (-1, 0, 1) for u in (0, 1, -1)}
    return w, reach, home


def patches(cells, least=4):
    left, out = set(cells), []
    while left:
        c = left.pop()
        reg, todo = {c}, [c]
        while todo:
            x, y, z = todo.pop()
            for q in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1), (x + 1, y + 1, z), (x - 1, y + 1, z), (x, y + 1, z + 1), (x, y + 1, z - 1),
                      (x + 1, y - 1, z), (x - 1, y - 1, z), (x, y - 1, z + 1), (x, y - 1, z - 1)):
                if q in left: left.discard(q); reg.add(q); todo.append(q)
        if len(reg) >= least: out.append(reg)
    return out


def rim_ladder(R, region, good, w, span=48):
    """For a pit no wall-hung ladder reaches the top of: a ladder up a wall of the pit, past the rim (the wall cut through where it is in the way), whose top
    steps sideways onto floor that leads back. (cost, x, z, lo, hi, facing, cuts). The wall behind the ladder must be solid the whole way."""
    best = None
    for (x, y, z) in region:
        for f, (dx, dz) in K.FACES.items():
            qx, qz = x + dx, z + dz
            if not (1 <= qx < R.sx - 1 and 1 <= qz < R.sz - 1): continue
            for back, (bx, bz) in K.FACES.items():
                px, pz = qx + bx, qz + bz
                if not (1 <= px < R.sx - 1 and 1 <= pz < R.sz - 1) or (px, pz) == (x, z): continue
                for L in range(y + 1, min(R.sy - 2, y + span)):
                    # the top steps out sideways (not back into the wall) onto good floor at feet height L
                    if not any((qx + ox, L, qz + oz) in good for o, (ox, oz) in K.FACES.items() if o != back): continue
                    cut = [yy for yy in range(y, L + 2) if w.solid((qx, yy, qz))]
                    if len(cut) > 4: continue
                    if not all(w.solid((px, yy, pz)) for yy in range(y, L + 1)): continue
                    cost = (L - y) + 4 * len(cut)
                    if best is None or cost < best[0]: best = (cost, qx, qz, y, L, K.OPP[back], len(cut))
                    break
    return best


def mend(path, dry=False):
    name = os.path.relpath(path, K.STRUCTURES)[:-4]
    R = re_.load(name)
    ladders, left = 0, 0
    for _ in range(12):
        w, reach, home = state(R)
        stuck = w.trapped(reach, [c for c in home if c in reach])
        regs = sorted(patches(stuck), key=len, reverse=True)
        if sum(map(len, regs)) < 6: left = 0; break
        good = reach - stuck
        best = None
        for reg in regs:
            best = K._ladder_for(R, reg, good, w, span=48)
            if best: break
        if best is not None:
            _, qx, qz, yb, y, facing, (bx, bz) = best
            for yy in range(yb, y):
                if R.is_air(bx, yy, bz): R.set(bx, yy, bz, R.P.pillar[0] if R.P else "stone_bricks", **(R.P.pillar[1] if R.P else {}))
                R.set(qx, yy, qz, "ladder", facing=facing)
            for yy in (y, y + 1): R.air(qx, yy, qz)
        else:
            rim = None
            for reg in regs:
                rim = rim_ladder(R, reg, good, w)
                if rim: break
            if rim is None: left = sum(map(len, regs)); break
            _, qx, qz, yb, top, facing, _ = rim
            for yy in range(yb, top + 1): R.set(qx, yy, qz, "ladder", facing=facing)
            R.air(qx, top + 1, qz)
        ladders += 1
    if ladders and not dry: re_.save(R, name)
    return name, ladders, left


def main():
    a = argparse.ArgumentParser(); a.add_argument("--only", default=""); a.add_argument("--dry", action="store_true")
    o = a.parse_args()
    themes = json.load(open(os.path.join(da.RES, "memory/delve/themes.json"), encoding="utf8"))["themes"]
    jobs = sorted({da.path_of(tp) for t in themes if not o.only or o.only == t["id"] for r, temps in da.rooms_of(t) for tp in temps
                   if da.path_of(tp) and os.path.exists(da.path_of(tp))})
    with concurrent.futures.ProcessPoolExecutor() as pool:
        bad = [f for f, x in zip(jobs, pool.map(da.audit, jobs, chunksize=2)) if any(k == "TRAP" for k, _ in x["found"])]
    print(len(bad), "templates with a TRAP")
    fixed = stuck = 0
    for f in bad:
        name, n, left = mend(f, o.dry)
        fixed += n > 0
        if left: stuck += 1
        print(f"  {name}: {n} ladder(s){'  STILL TRAPPED: %d cells' % left if left else ''}")
    print(f"-- {fixed} rooms given a way out, {stuck} could not be fully mended")


if __name__ == "__main__":
    main()
