"""Measures every delve room for the encounter system (docs/delve/FLOW.md): what the room can actually hold, by its collision geometry, not its box.

    python tools/room_meta.py            (from GroidWorld/) writes data/groidcinematics/memory/delve/room_meta.json
    python tools/room_meta.py --report   prints each set's rooms by kind, tightest arenas first; writes nothing

For a room: `clear`, the side of the largest square of level floor with nothing in it and at least 4 of head room (a pillar or a prop breaks the square, so
a big room full of columns scores low); `head`, the air over that square; `floor`, the cells a player can stand on; `w`/`h`/`d`, its size; `doors`, its doorways.
`Theme.Piece` reads these; `Floor` and `Plan` place a boss only where its body and its moves fit. Re-run after changing any room (RoomMetaTest fails if stale).
"""
import collections, concurrent.futures, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
STRUCT = "src/main/resources/data/groidcinematics/structures/"
OUT = "src/main/resources/data/groidcinematics/memory/delve/room_meta.json"


def clear_square(w):
    """(side, height of its feet, air over it, its middle x, z): the largest square of one height's floor with head room for a big foe."""
    by_y = collections.defaultdict(set)
    for (x, y, z) in w.floors():
        if w.only is not None and (x, y, z) not in w.only: continue
        if all(not w.solid((x, y + k, z)) for k in range(4)):
            by_y[y].add((x, z))
    best = (0, 0, 0, 0, 0)
    for y, cells in sorted(by_y.items(), key=lambda kv: -len(kv[1])):
        if len(cells) <= best[0] ** 2: continue
        dp = {}
        for x, z in sorted(cells):
            s = 1 + min(dp.get((x - 1, z), 0), dp.get((x, z - 1), 0), dp.get((x - 1, z - 1), 0))
            dp[(x, z)] = s
            if s > best[0]:
                # the lowest ceiling over the square, not just one corner of it: a boss needs all of it
                head = w.size[1] - y
                for a in range(x - s + 1, x + 1, max(1, s // 4)):
                    for b in range(z - s + 1, z + 1, max(1, s // 4)):
                        k = 0
                        while y + k < w.size[1] and not w.solid((a, y + k, b)): k += 1
                        head = min(head, k)
                best = (s, y, head, x - s // 2, z - s // 2)
    return best


def measure(path):
    size, g, props, nbt, ents = rc.load(path)
    for q in [q for q, n in g.items() if n.endswith("_concrete") and "powder" not in n or n.endswith("structure_block")]: del g[q]   # spawn markers and data marks: gone when the room is placed
    w = rc.Walk(size, g, props, cache=True)
    starts = []                                                                                     # only floor a walk from the doorways reaches counts: never a roof or a walled-off loft
    for q, n in g.items():
        if n.endswith("jigsaw"):
            dx, dz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(props[q].get("orientation", "north").split("_")[0], (0, 0))
            starts += [(q[0] + dx * k, q[1] + 1, q[2] + dz * k) for k in (0, 1, 2)]
    w.only = w.reach(starts) if starts else None
    side, y, head, mx, mz = clear_square(w)
    doors = sum(1 for n in g.values() if n.endswith("jigsaw"))
    return {"w": size[0], "h": size[1], "d": size[2], "clear": side, "head": head, "floor": len(w.floors()), "doors": doors, "sx": mx, "sy": y, "sz": mz}


def main():
    data = json.load(open(THEMES, encoding="utf-8"))
    todo = {}
    for t in data["themes"]:
        if t.get("keeper_room"): t["rooms"] = t["rooms"] + [dict(id="_keeper", template=t["keeper_room"])]   # the Dungeon Guardian's arena is no room of the list
        for r in t["rooms"]:
            ns, path = r["template"].split(":")
            f = STRUCT + path + ".nbt"
            if os.path.exists(f) and r["template"] not in todo:
                todo[r["template"]] = f
    with concurrent.futures.ProcessPoolExecutor() as pool:                                          # a room is its own job: this was a minute of one core
        meta = dict(zip(todo, pool.map(measure, todo.values(), chunksize=4)))
    if "--report" in sys.argv:
        for t in data["themes"]:
            print(f"\n=== {t['id']}  size {t.get('size')}  rooms {len(t['rooms'])}  start {t['start']}  guardian {t['guardian']}  boss {t.get('boss_room')}")
            n = collections.Counter()
            for r in t["rooms"]:
                ks = r.get("kinds", [])
                for k in ks or ["combat?"]: n[k] += 1 if r.get("weight", 0) > 0 else 0
            print("   by kind (weight>0):", dict(n))
            for label, want in (("guardian", [t["guardian"]]), ("boss", [t.get("boss_room")])):
                for r in t["rooms"]:
                    if r["id"] in want and r["template"] in meta:
                        m = meta[r["template"]]
                        print(f"   {label:9} {r['id']:26} {m['w']}x{m['h']}x{m['d']} clear {m['clear']} head {m['head']} doors {m['doors']}")
            for k in ("miniboss", "nemesis"):
                rows = [(meta[r["template"]]["clear"], meta[r["template"]]["head"], r["id"], meta[r["template"]]) for r in t["rooms"] if k in r.get("kinds", []) and r["template"] in meta]
                rows.sort(key=lambda a: a[:2])
                print(f"   {k}: " + ", ".join(f"{i} c{c}/h{h} ({m['w']}x{m['d']})" for c, h, i, m in rows))
            passage = [r for r in t["rooms"] if r.get("kinds") == ["passage"] and r["template"] in meta]
            print("   passages:", ", ".join(f"{r['id']} {meta[r['template']]['w']}x{meta[r['template']]['d']}" for r in passage))
            fights = [meta[r["template"]] for r in t["rooms"] if r["template"] in meta and r.get("weight", 0) > 0 and "combat" in r.get("kinds", [])]
            if fights:
                cl = sorted(m["clear"] for m in fights)
                fl = sorted(m["floor"] for m in fights)
                print(f"   combat rooms: {len(fights)}, clear median {cl[len(cl) // 2]}, floor median {fl[len(fl) // 2]}")
        return
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        json.dump(dict(sorted(meta.items())), f, indent=0, sort_keys=True)
        f.write("\n")
    print(len(meta), "rooms measured")


if __name__ == "__main__":
    main()
