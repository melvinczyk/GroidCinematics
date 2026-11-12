"""Finds for the rooms already built (docs/delve/GRAND_ROOMS.md, section 3): a `find` data marker where a player has to go out of the way to stand,
so exploring a room pays. Run from GroidWorld/ (idempotent: a room that has a find keeps it):

    python tools/add_finds.py [set ...] [--dry]

Where: the highest floor a player can walk to, if it is three or more over the room's lowest walked floor (an overlook, a loft, a gallery: an
uncommon find six or more up, else common), otherwise the walked cell furthest on foot from every doorway (a dead end, a far corner: common). About
three rooms in five get one (by name, so a room and its variants agree); passages, entrances and arenas never do.
"""
import argparse, glob, json, os, sys
from collections import deque
from multiprocessing import Pool

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
NEVER = ("flow_", "entrance", "boss", "guardian", "arena")
SKIP_KINDS = {"passage"}


def place(rel, dry):
    R = room_edit.load(rel)
    if any(n.endswith("structure_block") and "find" in str(R.nbt.get(p, "")) for p, (n, _) in R.b.items()): return rel, "has"
    inner, seen, _, _, w = R.walk()
    cells = [p for p in seen if p in inner and not w.fluid(p) and R.is_air(*p) and R.is_air(p[0], p[1] + 1, p[2]) and not R.is_air(p[0], p[1] - 1, p[2])]
    if len(cells) < 40: return rel, "small"
    doors = [p for p, (n, _) in R.b.items() if n.endswith("jigsaw")]
    cs = set(cells)
    dist = {}
    q = deque()
    for d in doors:
        for c in cells:
            if abs(c[0] - d[0]) <= 2 and abs(c[2] - d[2]) <= 2 and abs(c[1] - d[1] - 1) <= 1 and c not in dist:
                dist[c] = 0; q.append(c)
    while q:
        c = q.popleft()
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (1, 1, 0), (-1, 1, 0), (0, 1, 1), (0, 1, -1), (1, -1, 0), (-1, -1, 0), (0, -1, 1), (0, -1, -1), (0, 1, 0), (0, -1, 0)):
            n = (c[0] + dx, c[1] + dy, c[2] + dz)
            if n in cs and n not in dist:
                dist[n] = dist[c] + 1; q.append(n)
    far = [c for c in cells if dist.get(c, 0) >= 8 and all(abs(c[0] - d[0]) + abs(c[2] - d[2]) > 5 for d in doors)]
    if not far: return rel, "nowhere"
    low = min(c[1] for c in cells)
    top = max(far, key=lambda c: (c[1], dist.get(c, 0)))
    if top[1] - low >= 3:
        spot, tier = top, ("uncommon" if top[1] - low >= 6 else "common")
    else:
        spot, tier = max(far, key=lambda c: dist.get(c, 0)), "common"
    if not dry:
        R.event(spot[0], spot[1], spot[2], f"find tier={tier}")
        room_edit.save(R, rel)
    return rel, f"{tier} at {spot} (+{spot[1] - low})"


def chosen(rid):
    return sum(map(ord, rid)) % 5 < 3


def targets(sets):
    data = json.load(open(THEMES, encoding="utf-8"))
    out = []
    for t in data["themes"]:
        if sets and t["id"] not in sets: continue
        for r in t["rooms"]:
            if r.get("weight", 0) <= 0 or set(r.get("kinds", [])) & SKIP_KINDS or any(k in r["id"] for k in NEVER): continue
            if not chosen(r["id"]): continue
            for tpl in [r["template"]] + list(r.get("variants", [])):
                rel = tpl.split(":", 1)[1]
                if os.path.exists(os.path.join(K.STRUCTURES, rel + ".nbt")): out.append(rel)
    return sorted(set(out))


def _one(a):
    try:
        return place(*a)
    except SystemExit as e:
        return a[0], f"error {e}"
    except Exception as e:
        return a[0], f"error {type(e).__name__}: {e}"


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("sets", nargs="*")
    ap.add_argument("--dry", action="store_true")
    a = ap.parse_args()
    ts = targets(a.sets)
    from collections import Counter
    tally = Counter()
    with Pool() as pool:
        for rel, what in pool.imap_unordered(_one, [(t, a.dry) for t in ts]):
            tally[what.split(" ")[0]] += 1
            if what.startswith("error"): print(rel, what)
    print(len(ts), "rooms:", dict(tally))
