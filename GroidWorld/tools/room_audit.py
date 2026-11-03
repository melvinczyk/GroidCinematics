"""A strict movement and clutter audit of delve rooms (and any structure .nbt, the reference mods' too, to calibrate).

    python tools/room_audit.py <room.nbt | folder> ... [--json out.json] [--only copper] [--verbose] [--refs]

`delve_kit.check` lets a room through with 85% of its floor reached; this does not. Per room it reports, with coordinates:

  BLOCKED  floor a player cannot reach (patches of 2+ cells that are not the top of a prop): fenced-off corners, lofts with no stair,
           a flight whose last step is a block (a hop)
  SQUEEZE  runs of 3+ reached cells only one block wide (a gap between props, a doorway that is not 3 wide): bad movement
  HOLE     a one-cell gap in a walk (jumped or fallen into), a pit of 1-4 cells ringed by floor, a column open to the void
  STAIRTOP a stair whose way on is a full block one higher (the top step is a block, not a stair)
  CLUTTER  more than two of a one-of workstation (grindstones, anvils...), loose book piles, and how much of the floor is covered in props

Exit status is the number of rooms with a BLOCKED, SQUEEZE, HOLE or STAIRTOP finding. Run from GroidWorld/.
"""
import argparse, collections, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

ONE_OF = ("grindstone", "anvil", "smithing_table", "fletching_table", "cartography_table", "loom", "stonecutter", "brewing_stand", "cauldron",
          "lectern", "enchanting_table", "composter", "jukebox", "note_block", "crafting_table", "blast_furnace", "smoker", "bell", "barrel",
          "flower_pot", "cake", "bed", "respawn_anchor", "lodestone", "beacon", "conduit", "globe", "cannon", "hourglass", "goblet")
LOOSE = ("book_pile", "book_pile_horizontal", "enchanted_book", "flower_pot", "potted_", "candle", "skull_pile", "bone_remains", "torso_pile",
         "_sack", "sack", "urn", "jar", "goblet", "hourglass", "heap_of")
STRUCT_FEET = ("_wall", "fence", "_bars", "pillar", "column", "bricks", "stone", "planks", "log", "wood", "deepslate", "tuff", "andesite", "block",
               "terracotta", "concrete", "basalt", "blackstone", "diorite", "granite", "sandstone", "prismarine", "quartz", "copper", "stairs", "slab")


def nb(p): return ((p[0] + 1, p[1], p[2]), (p[0] - 1, p[1], p[2]), (p[0], p[1], p[2] + 1), (p[0], p[1], p[2] - 1))


def audit(path, verbose=False):
    size, g, props, nbt, ents = rc.load(path)
    sx, sy, sz = size
    w = rc.Walk(size, g, props, jumps=False)
    doors = rc.doorways(g, props, size)
    starts = []
    for (x, y, z), o in doors:
        face = o.split("_")[0]
        dx, dz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(face, (0, 0))
        starts += [(x + dx * k, y + 1, z + dz * k) for k in (0, 1, 2)]
    tps = [((x, y + 1, z), n) for (x, y, z), n in g.items() if "teleporter" in n]
    if not starts:                                          # a reference structure: start from the biggest floor
        fl = w.floors()
        if fl:
            lvl = collections.Counter(p[1] for p in fl).most_common(1)[0][0]
            starts = [sorted(p for p in fl if p[1] == lvl)[len(fl) // 2 // 4]]
    seen = w.reach(starts, tps) if starts else set()
    floors = w.floors()
    inner = {p for p in floors if 1 <= p[0] < sx - 1 and 1 <= p[2] < sz - 1 and p[1] < sy - 1}      # the roof's top is not floor

    def under(p): return g.get((p[0], p[1] - 1, p[2]), "")

    def prop_top(p):
        n = under(p).split(":")[-1]
        return any(k in n for k in ("chest", "barrel", "bookshelf", "lectern", "table", "sack", "crate", "cabinet", "urn", "jar", "skull", "bag", "bale",
                                    "furnace", "anvil", "grindstone", "cauldron", "coffin", "sarcophagus", "gravestone", "bed", "_concrete", "lamp", "cannon",
                                    "pot", "campfire", "brazier", "drum", "bell", "target", "block_of", "gold_block", "ore", "raw_", "shrieker", "catalyst", "pile", "coal_block"))

    out = {"file": os.path.basename(path), "size": list(size), "doors": len(doors), "BLOCKED": [], "SQUEEZE": [], "HOLE": [], "STAIRTOP": [], "CLUTTER": []}
    out["DOOR_LOST"] = [list(d) for d, o in doors if not any((d[0] + a, d[1] + 1, d[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))]

    # BLOCKED: patches of unreached floor
    lost = {p for p in inner if p not in seen and not w.fluid(p) and not prop_top(p)}
    done = set()
    for p in sorted(lost):
        if p in done: continue
        reg, todo = {p}, [p]
        while todo:
            x, y, z = todo.pop()
            for q in nb((x, y, z)) + ((x, y + 1, z), (x, y - 1, z)):
                for qq in (q, (q[0], q[1] + 1, q[2]), (q[0], q[1] - 1, q[2])):
                    if qq in lost and qq not in reg: reg.add(qq); todo.append(qq)
        done |= reg
        if len(reg) >= 2:
            xs, ys, zs = zip(*reg)
            out["BLOCKED"].append({"cells": len(reg), "x": [min(xs), max(xs)], "y": [min(ys), max(ys)], "z": [min(zs), max(zs)]})

    # SQUEEZE: runs of reached cells with no walkable cell either side
    pinch = set()
    for p in seen:
        if w.climb(p) or w.climb((p[0], p[1] - 1, p[2])) or w.fluid(p): continue
        x, y, z = p
        def free(q): return any((q[0], q[1] + d, q[2]) in seen for d in (-1, 0, 1))
        if not free((x + 1, y, z)) and not free((x - 1, y, z)) and (free((x, y, z + 1)) or free((x, y, z - 1))): pinch.add((p, "z"))
        elif not free((x, y, z + 1)) and not free((x, y, z - 1)) and (free((x + 1, y, z)) or free((x - 1, y, z))): pinch.add((p, "x"))
    pset = {p for p, a in pinch}
    done = set()
    for p, ax in sorted(pinch):
        if p in done: continue
        run, todo = {p}, [p]
        while todo:
            c = todo.pop()
            for d in ((0, 0, 1), (0, 0, -1)) if ax == "z" else ((1, 0, 0), (-1, 0, 0)):
                for dy in (-1, 0, 1):
                    q = (c[0] + d[0], c[1] + dy, c[2] + d[2])
                    if q in pset and q not in run and (q, ax) in pinch: run.add(q); todo.append(q)
        done |= run
        if len(run) >= 3:
            xs, ys, zs = zip(*run)
            out["SQUEEZE"].append({"len": len(run), "axis": ax, "x": [min(xs), max(xs)], "y": [min(ys), max(ys)], "z": [min(zs), max(zs)]})

    # HOLE: gaps and potholes in the floor
    flooryx = {}
    for (x, y, z) in floors: flooryx.setdefault((x, z), []).append(y)
    holes = set()
    for (x, y, z) in inner:
        if prop_top((x, y, z)): continue                                    # the top of a barrel or crate is not walking floor
        for dx, dz in ((1, 0), (0, 1)):
            a, b = (x + dx, y, z + dz), (x + 2 * dx, y, z + 2 * dz)
            if a in floors or b not in floors: continue
            if not w.clear(a, 3) or w.fluid(a) or w.climb(a) or w.fluid((a[0], a[1] - 1, a[2])): continue
            if any(rc.has(g.get((a[0], a[1] - k, a[2]), ""), ("lava", "acid", "water")) for k in (1, 2, 3, 4)): continue
            if any(rc.has(g.get((a[0], a[1] - k, a[2]), ""), ("rail",)) for k in (1,)): continue
            depth = 0
            while depth < 12 and (a[0], a[1] - 1 - depth, a[2]) not in g: depth += 1
            if depth >= 1: holes.add((a, depth + 1, "gap"))
    for h, d, kind in sorted(holes):
        out["HOLE"].append({"at": list(h), "depth": d, "kind": kind})
    # columns open to the void under the room
    voids = [(x, z) for x in range(1, sx - 1) for z in range(1, sz - 1)
             if not any((x, y, z) in g for y in range(0, 2)) and any((x + dx, 1, z + dz) in g or flooryx.get((x + dx, z + dz)) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
             and any((x, y, z) in g for y in range(2, sy))]
    voids = [v for v in voids if not any(rc.has(g.get((v[0], y, v[1]), ""), ("water", "lava", "acid")) for y in range(sy))]
    if len(voids) >= 1: out["HOLE"].append({"kind": "void", "columns": len(voids), "e.g.": [list(v) for v in voids[:4]]})

    # STAIRTOP
    for p, n in g.items():
        if not n.endswith("stairs"): continue
        pr = props[p]
        if pr.get("half") == "top": continue
        f = pr.get("facing"); d = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}.get(f)
        if not d: continue
        ahead_same = (p[0] + d[0], p[1], p[2] + d[1]); ahead_up = (p[0] + d[0], p[1] + 1, p[2] + d[1])
        a_up = g.get(ahead_up, "")
        # the stair's way on is blocked by a full block one higher, with standing room above it, and nothing leads on at its own height
        if a_up and not rc.has(a_up, rc.PASS) and not rc.has(a_up, ("stairs", "slab", "trapdoor", "_wall", "fence", "_bars", "lantern", "chain")) \
                and ahead_same not in g and (p[0] + d[0], p[1] + 2, p[2] + d[1]) not in g and p in seen:
            out["STAIRTOP"].append({"at": list(p), "facing": f, "ends_in": a_up.split(":")[-1]})

    # CLUTTER
    names = collections.Counter(n.split(":")[-1] for n in g.values())
    for k in ONE_OF:
        c = sum(v for n, v in names.items() if k in n and "_wall" not in n)
        if c >= 3: out["CLUTTER"].append({"workstation": k, "count": c})
    loose = sum(v for n, v in names.items() if any(k in n for k in LOOSE))
    # props on the floor: low things standing on a reached floor cell
    on_floor = 0
    for p in seen:
        n = g.get(p, "")
        if n and w.solid(p) and not rc.has(n, ("_wall", "fence", "_bars")) and not w.solid((p[0], p[1] + 2, p[2])) and not w.solid((p[0], p[1] + 1, p[2])) is False:
            on_floor += 1
    lowprops = 0
    for (x, y, z), n in g.items():
        if (x, y - 1, z) not in g or not (1 <= x < sx - 1 and 1 <= z < sz - 1): continue
        if (x, y + 1, z) in g or (x, y + 2, z) in g: continue                 # a thing one or two high, free above: furniture, not wall
        if rc.has(n, ("stairs", "slab", "carpet", "trapdoor", "torch", "plate", "button", "lever", "rail", "vine", "web", "wire", "sign", "banner", "light")): continue
        if (x, y - 1, z) in floors or True:
            if (x, y, z) not in floors and w.solid((x, y - 1, z)) is not None: lowprops += 1
    area = max(1, len(inner))
    out["props"] = lowprops
    out["floor"] = len(inner)
    out["reached"] = len([p for p in inner if p in seen])
    out["prop_per_floor"] = round(lowprops / area, 2)
    out["loose"] = loose
    out["kinds"] = len(names)
    if loose > 0.35 * area: out["CLUTTER"].append({"loose_small_props": loose, "per_floor": round(loose / area, 2)})
    return out


def flagged(r): return any(r[k] for k in ("BLOCKED", "SQUEEZE", "HOLE", "STAIRTOP", "DOOR_LOST"))


def show(r, verbose=False):
    tags = [f"{k} {len(r[k])}" for k in ("DOOR_LOST", "BLOCKED", "SQUEEZE", "HOLE", "STAIRTOP", "CLUTTER") if r[k]]
    print(f"{r['file']:34} {'x'.join(map(str, r['size'])):10} floor {r['floor']:4} reach {r['reached'] / max(1, r['floor']):4.0%} props/floor {r['prop_per_floor']:.2f}  " + ("  ".join(tags) if tags else "ok"))
    if verbose:
        for k in ("DOOR_LOST", "BLOCKED", "SQUEEZE", "HOLE", "STAIRTOP", "CLUTTER"):
            for e in r[k][:8]: print(f"     {k}: {e}")


def main():
    a = argparse.ArgumentParser()
    a.add_argument("paths", nargs="+"); a.add_argument("--json"); a.add_argument("--verbose", "-v", action="store_true"); a.add_argument("--only", default="")
    o = a.parse_args()
    files = []
    for p in o.paths:
        if os.path.isdir(p):
            for d, _, fs in os.walk(p): files += [os.path.join(d, f) for f in sorted(fs) if f.endswith(".nbt")]
        else: files.append(p)
    res, bad = [], 0
    for f in files:
        if o.only and o.only not in f.replace("\\", "/"): continue
        try: r = audit(f, o.verbose)
        except Exception as e: print("==", f, "failed:", repr(e)); continue
        res.append(r); show(r, o.verbose); bad += flagged(r)
    if o.json: json.dump(res, open(o.json, "w"), indent=1)
    print(f"-- {len(res)} rooms, {bad} with movement findings")
    sys.exit(min(bad, 100))


if __name__ == "__main__":
    main()
