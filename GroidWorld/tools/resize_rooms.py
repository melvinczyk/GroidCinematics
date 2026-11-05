"""Grows the rooms the room audit named (tools/room_audit.json), with the room's own design kept: a room is widened by repeating its plainest slice, as an architect adds a bay.

    python tools/resize_rooms.py [--dry] [set ...]        (from GroidWorld/)

For each room to grow, per axis, the slice repeated is the one with the fewest stairs, ladders, doorways and props in it; a room's variants get the same slices, so they still match.
Then the walk is measured again: a room whose doorways come apart or whose reach falls by more than five points is left as it was, and says so. Only growth is done here: the audit's
crops ("SMALLER") would cut floors a room is built on, and need a hand. Run tools/room_meta.py and tools/wire_flow.py after.
"""
import json, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
import port_flow as F

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
AUDIT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "room_audit.json")
BAD = ("stairs", "ladder", "jigsaw", "structure_block", "_slab", "scaffolding", "vine", "lever", "water", "lava", "acid", "door")


def cost(R, axis, at):
    c = 0
    for (x, y, z), (n, _) in R.b.items():
        if (x, y, z)[axis] != at or n.endswith("air"): continue
        if any(k in n for k in BAD): c += 25
        elif any(k in n for k in K.PROPS): c += 4
        else: c += 0.01
    return c


def best_slice(R, axis):
    size = (R.sx, R.sy, R.sz)[axis]
    if axis == 1:                                                                                   # a layer of the upper air, under the roof: more height, no new floor
        lo, hi = max(3, size // 2), size - 3
    else:
        lo, hi = size // 4, size - size // 4
    if hi < lo: lo, hi = 1, size - 2
    mid = (size - 1) / 2
    return min(range(lo, hi + 1), key=lambda a: (cost(R, axis, a) + abs(a - mid) * 0.02))


def insert(R, axis, at, n):
    """{n} copies of slice {at}, pushed in after it."""
    b, nbt = {}, {}
    def shift(p, k):
        q = list(p); q[axis] += k
        return tuple(q)
    for p, v in R.b.items():
        if p[axis] <= at: b[p] = v
        else: b[shift(p, n)] = v
        if p[axis] == at and not v[0].endswith("jigsaw"):
            for k in range(1, n + 1): b[shift(p, k)] = v
    for p, v in R.nbt.items():
        nbt[p if p[axis] <= at else shift(p, n)] = v
    R.b, R.nbt = b, nbt
    if axis == 0: R.sx += n
    elif axis == 1: R.sy += n
    else: R.sz += n


def walk_score(R):
    inner, seen, lost, _, _ = R.walk()
    return (sum(1 for p in inner if p in seen) / max(1, len(inner)), len(lost))


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    sets = [a for a in args if a != "--dry"]
    audit = json.load(open(AUDIT, encoding="utf-8"))
    data = json.load(open(THEMES, encoding="utf-8"))
    grown, left = 0, []
    for t in data["themes"]:
        s = t["id"]
        if sets and s not in sets: continue
        rooms = {r["id"]: r for r in t["rooms"]}
        for e in audit.get(s, {}).get("resize", []):
            r = rooms.get(e["id"])
            if r is None: continue
            to = tuple(int(v) for v in re.findall(r"\d+", str(e["to"])))[:3]
            name = r["template"].split(":")[1]
            base = room_edit.load(name)
            have = (base.sx, base.sy, base.sz)
            if len(to) < 3 or any(a < b for a, b in zip(to, have)): continue                       # a crop, or already done past this
            if to == have: continue
            before = walk_score(base)
            cuts = []
            for axis in (0, 2, 1):
                n = to[axis] - have[axis]
                if n > 0:
                    at = best_slice(base, axis)
                    insert(base, axis, at, n)
                    cuts.append((axis, at, n))
            after = walk_score(base)
            if after[1] > before[1] or after[0] < before[0] - 0.05:
                left.append(f"{s}/{e['id']} reach {before[0]:.0%}->{after[0]:.0%} lost doors {before[1]}->{after[1]}")
                continue
            names = [name] + [v.split(":")[1] for v in r.get("variants", [])]
            for n_ in names:
                R = room_edit.load(n_) if n_ != name else None
                if R is None:
                    R = base
                else:
                    for axis, at, n in cuts: insert(R, axis, at, n)
                if not dry: room_edit.save(R, n_)
            grown += 1
            print(f"  {s}/{e['id']} {have} -> {to} (reach {before[0]:.0%} -> {after[0]:.0%})")
    print(f"grown {grown}; left as they were {len(left)}")
    for l in left: print("  left:", l)


if __name__ == "__main__":
    main()
