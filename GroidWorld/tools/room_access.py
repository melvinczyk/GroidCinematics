"""Can a player really walk every part of a delve room? (jumping one block allowed, as in the game)

    python tools/room_access.py <room.nbt | folder> ... [--json out.json] [-v] [--only text]

room_audit.py is strict (no hops) and counts the tops of walls, beams and props; this counts what a player would call a blocked place:
  LOST     a patch of real floor (2x2 of standing cells, headroom 3) that no walk from a doorway reaches, with the reason
           (a step of 2+ blocks, a fence/wall/bars line, a block or prop on the stair, no link at all)
  DOOR     a doorway the walk cannot start from or leave
Run from GroidWorld/.
"""
import argparse, collections, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

D4 = ((1, 0), (-1, 0), (0, 1), (0, -1))


def starts_of(g, props):
    doors = rc.doorways(g, props, None)
    starts = []
    for (x, y, z), o in doors:
        face = o.split("_")[0]
        dx, dz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(face, (0, 0))
        starts += [(x + dx * k, y + 1, z + dz * k) for k in (0, 1, 2)]
    return doors, starts


def scan(size, g, props):
    """-> (walker, seen, doors, patches). Each patch: dict(reg=set of cells, why=Counter, links=[(cell, other, kind)])."""
    sx, sy, sz = size
    w = rc.Walk(size, g, props, jumps=True)
    doors, starts = starts_of(g, props)
    if not starts: return w, set(), doors, []
    tps = [((x, y + 1, z), n) for (x, y, z), n in g.items() if "teleporter" in n]
    seen = w.reach(starts, tps)
    floors = w.floors()

    def real(p):
        x, y, z = p
        if not (1 <= x < sx - 1 and 1 <= z < sz - 1 and 1 <= y < sy - 3): return False
        if w.fluid(p) or w.k((x, y - 1, z))[6]: return False
        if not w.clear(p, 3): return False
        return any(w.solid((x, yy, z)) for yy in range(y + 3, min(sy, y + 40)))
    lost = {p for p in floors if p not in seen and real(p)}
    core = {p for p in lost if any(all((p[0] + a, p[1], p[2] + b) in lost for a in (0, da) for b in (0, db)) for da in (-1, 1) for db in (-1, 1))}
    done, patches = set(), []
    for p in sorted(core):
        if p in done: continue
        reg, todo = {p}, [p]
        while todo:
            x, y, z = todo.pop()
            for dx, dz in D4:
                for dy in (0, 1, -1):
                    q = (x + dx, y + dy, z + dz)
                    if q in core and q not in reg: reg.add(q); todo.append(q)
        done |= reg
        if len(reg) < 4: continue
        why = collections.Counter(); links = []
        for (x, y, z) in reg:
            for dx, dz in D4:
                for yy in range(y - 4, y + 5):
                    q = (x + dx, yy, z + dz)
                    if q in seen:
                        rise = y - yy
                        if rise >= 2: why["step %d high" % rise] += 1; links.append(((x, y, z), q, "step%d" % rise))
                        elif rise <= 0: why["drop: no way back"] += 1
                        else: why["hop blocked"] += 1
            for dx, dz in D4:
                for k in (1, 2):
                    c = (x + dx * k, y, z + dz * k)
                    n = g.get(c, "")
                    if n and rc.has(n, ("fence", "_wall", "_bars")) and not rc.has(n, ("wall_torch", "wall_sign", "wall_banner")):
                        beyond = (x + dx * (k + 1), y, z + dz * (k + 1))
                        if beyond in seen or any((beyond[0], beyond[1] + d, beyond[2]) in seen for d in (-1, 0, 1)):
                            why["fenced"] += 1; links.append(((x, y, z), c, "fence"))
        patches.append({"reg": reg, "why": why, "links": links, "floors": floors, "real": real})
    return w, seen, doors, patches


def analyse(path):
    size, g, props, nbt, ents = rc.load(path)
    sx, sy, sz = size
    out = {"file": os.path.basename(path), "size": [sx, sy, sz], "LOST": [], "DOOR": []}
    w, seen, doors, patches = scan(size, g, props)
    out["doors"] = len(doors)
    out["DOOR"] = [list(d) for d, o in doors if not any((d[0] + a, d[1] + 1, d[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))]
    for pt in patches:
        reg = pt["reg"]; xs, ys, zs = zip(*reg)
        out["LOST"].append({"cells": len(reg), "x": [min(xs), max(xs)], "y": [min(ys), max(ys)], "z": [min(zs), max(zs)],
                            "why": dict(pt["why"].most_common(4)) or {"no link": 1}, "links": [[list(a), list(b), k] for a, b, k in pt["links"][:6]]})
    if patches:
        real = patches[0]["real"]; fl = patches[0]["floors"]
        out["floor_real"] = len([p for p in fl if real(p)])
    return out


def main():
    a = argparse.ArgumentParser()
    a.add_argument("paths", nargs="+"); a.add_argument("--json"); a.add_argument("-v", action="store_true"); a.add_argument("--only", default="")
    o = a.parse_args()
    files = []
    for p in o.paths:
        if os.path.isdir(p):
            for d, _, fs in os.walk(p): files += [os.path.join(d, f) for f in sorted(fs) if f.endswith(".nbt")]
        else: files.append(p)
    res, bad = [], 0
    for f in files:
        if o.only and o.only not in f.replace("\\", "/"): continue
        try: r = analyse(f)
        except Exception as e: print("==", f, "failed:", repr(e)); continue
        r["path"] = f.replace("\\", "/"); res.append(r)
        cells = sum(l["cells"] for l in r["LOST"])
        if r["LOST"] or r["DOOR"]:
            bad += 1
            print(f"{r['file']:32} lost patches {len(r['LOST']):2} cells {cells:4}  doors lost {len(r['DOOR'])}  real floor {r.get('floor_real', 0)}")
            if o.v:
                for l in r["LOST"]: print("    ", l["cells"], "x", l["x"], "y", l["y"], "z", l["z"], l["why"])
    if o.json: json.dump(res, open(o.json, "w"), indent=1)
    print(f"-- {len(res)} rooms, {bad} with blocked places")


if __name__ == "__main__": main()
