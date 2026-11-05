"""Water and shell audit of every delve room (docs/delve/FLOW.md): nothing may flood a floor or show the void.

    python tools/fix_fluids.py [--dry] [set ...]        (from GroidWorld/)

- **Ice melts.** Plain `ice` and `frosted_ice` turn to water at block light over 11, and any lantern does that: the floor goes, and the water runs. They become packed ice.
- **A fluid must be held.** A connected body of water, lava, acid or ectoplasm with air beside or under any of it runs out when the room is placed. In the Frozen set the
  body freezes to packed ice; elsewhere it is taken out and its cells become the block under it (the lowest layer) or air, so the room stays walkable. Bodies held on every side stay.
- **Waterlogged blocks flow too**: a waterlogged block with air beside or under it is dried.
- **A room's shell must be whole.** Air reached from a doorway may not reach the box's face except at a doorway: such a cell becomes the room's wall block.

Prints what it changed per room; `--dry` changes nothing.
"""
import collections, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
FLUIDS = ("minecraft:water", "minecraft:lava", "alexscaves:acid", "netherexp:ectoplasm")
MELTS = {"minecraft:ice": "minecraft:packed_ice", "minecraft:frosted_ice": "minecraft:packed_ice"}
NB = ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1))
SOFT = ("air", "torch", "lantern", "chain", "light", "vine", "carpet", "snow", "candle", "sign", "banner", "button", "rail", "ladder", "grass", "fern", "flower", "bars", "fence", "structure_void")


def is_fluid(n): return n in FLUIDS


def holds(n):
    """Whether a block stops a fluid: anything but air and what water washes away or runs through."""
    b = n.split(":")[-1]
    return not any(k == b or b.endswith(k) for k in ("air", "torch", "lantern", "chain", "light", "vine", "carpet", "snow", "candle", "sign", "banner", "button", "rail", "ladder", "grass", "fern", "flower", "structure_void", "web", "lever", "skull", "head", "seagrass", "kelp"))


def fix_room(R, frozen):
    """Repairs {R} in place; returns what changed {what: cells}."""
    done = collections.Counter()
    for p, (n, pr) in list(R.b.items()):
        if n in MELTS:
            R.b[p] = (MELTS[n], {})
            done["ice"] += 1
    def get(q): return R.b.get(q, ("minecraft:air", {}))[0]
    for p, (n, _) in list(R.b.items()):
        if n.startswith("amendments:"):                                                             # not in the pack: it would load as air anyway
            R.b[p] = ("minecraft:air", {})
            done["amendments"] += 1
    if frozen:                                                                                      # the speckled ice floors: a lone block of snow or ice on a flat floor is a hop for nothing
        for (x, y, z), (n, _) in list(R.b.items()):
            if n not in ("minecraft:snow_block", "minecraft:packed_ice", "minecraft:blue_ice"): continue
            if get((x, y + 1, z)).split(":")[-1] not in ("air", "cave_air", "light"): continue
            low = sum(1 for a, b, c in NB if get((x + a, y, z + c)).split(":")[-1] in ("air", "cave_air", "snow", "light") and holds(get((x + a, y - 1, z + c))))
            if low >= 2 and holds(get((x, y - 1, z))) and get((x, y + 2, z)).split(":")[-1] in ("air", "cave_air", "light"):
                R.b[(x, y, z)] = ("minecraft:air", {})
                done["bump"] += 1
    for d in [p for p, (n, _) in R.b.items() if n.endswith("jigsaw")]:                              # nothing stands in a doorway's way
        face = R.b[d][1].get("orientation", "north_up").split("_")[0]
        ix, iz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(face, (0, 0))
        sx, sz = abs(iz), abs(ix)
        for depth in (0, 1, 2, 3):
            for w in (-1, 0, 1):
                for up in (1, 2):
                    q = (d[0] + ix * depth + sx * w, d[1] + up, d[2] + iz * depth + sz * w)
                    m = get(q)
                    if any(k in m for k in K.PROPS) and not m.endswith(("_stairs", "_slab")):
                        R.b[q] = ("minecraft:air", {})
                        done["door prop"] += 1
    seen = set()
    for p, (n, _) in list(R.b.items()):
        if p in seen or not is_fluid(n): continue
        body, todo, leak = {p}, [p], False
        while todo:
            x, y, z = todo.pop()
            for dx, dy, dz in NB + ((0, -1, 0), (0, 1, 0)):
                q = (x + dx, y + dy, z + dz)
                if q in body: continue
                m = get(q)
                if is_fluid(m):
                    body.add(q); todo.append(q)
                elif dy <= 0 and not holds(m):                                                      # beside or under: it would run there. Air over it is only a surface.
                    leak = True
        seen |= body
        if not leak: continue
        lowest = min(c[1] for c in body)
        for (x, y, z) in body:
            if frozen and get((x, y, z)) == "minecraft:water":
                R.b[(x, y, z)] = ("minecraft:packed_ice", {})
            elif y == lowest:
                under = get((x, y - 1, z))
                R.b[(x, y, z)] = (under, {}) if holds(under) and not is_fluid(under) and not under.endswith("jigsaw") else (_wall(R), {})
            else:
                R.b[(x, y, z)] = ("minecraft:air", {})
        done["fluid body"] += 1
        done["fluid cells"] += len(body)
    for p, (n, pr) in list(R.b.items()):
        if pr.get("waterlogged") != "true": continue
        if any(not holds(get((p[0] + a, p[1] + b, p[2] + c))) for a, b, c in NB + ((0, -1, 0),)):
            R.b[p] = (n, dict(pr, waterlogged="false"))
            done["waterlogged"] += 1
    done.update(seal(R))
    return done


def _wall(R):
    c = collections.Counter(n for n, _ in R.b.values() if n.split(":")[-1] not in ("air", "cave_air", "jigsaw") and holds(n) and not is_fluid(n))
    return c.most_common(1)[0][0] if c else "minecraft:stone_bricks"


def seal(R):
    """Air reached from a doorway that comes to the box's face away from any doorway: walled. Opening cells within three of a doorway are its own."""
    doors = [p for p, (n, _) in R.b.items() if n.endswith("jigsaw")]
    if not doors: return {}
    def get(q): return R.b.get(q, ("minecraft:air", {}))[0]
    def passes(q): return not holds(get(q)) or is_fluid(get(q))
    todo, seen = [], set()
    for d in doors:
        face = R.b[d][1].get("orientation", "north_up").split("_")[0]
        ix, iz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(face, (0, 0))
        q = (d[0] + ix, d[1] + 1, d[2] + iz)
        if R.inside(*q) and passes(q): seen.add(q); todo.append(q)
    wall = None
    n = 0
    while todo:
        x, y, z = todo.pop()
        for a, b, c in NB + ((0, -1, 0), (0, 1, 0)):
            q = (x + a, y + b, z + c)
            if not R.inside(*q) or q in seen or not passes(q): continue
            on_face = q[0] in (0, R.sx - 1) or q[2] in (0, R.sz - 1) or q[1] in (0, R.sy - 1)
            if on_face and not any(abs(q[0] - d[0]) <= 4 and abs(q[2] - d[2]) <= 4 and -1 <= q[1] - d[1] <= 7 for d in doors):
                wall = wall or _wall(R)
                R.b[q] = (wall, {})
                n += 1
                continue
            seen.add(q); todo.append(q)
    return {"shell": n} if n else {}


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    sets = [a for a in args if a != "--dry"]
    data = json.load(open(THEMES, encoding="utf-8"))
    total = collections.Counter()
    for t in data["themes"]:
        if sets and t["id"] not in sets: continue
        names = set()
        for r in t["rooms"]:
            if os.environ.get("ROOM_ONLY") and not __import__("re").search(os.environ["ROOM_ONLY"], r["id"]): continue
            names.add(r["template"].split(":")[1])
            for v in r.get("variants", []): names.add(v.split(":")[1])
        fixed = 0
        for name in sorted(names):
            f = os.path.join(K.STRUCTURES, name + ".nbt")
            if not os.path.exists(f): continue
            R = room_edit.load(name)
            done = fix_room(R, t["id"] == "frozen")
            if not done: continue
            fixed += 1
            total.update(done)
            print(f"  {name}: {dict(done)}")
            if not dry: room_edit.save(R, name)
        print(f"{t['id']}: {fixed} of {len(names)} rooms changed")
    print("total", dict(total))


if __name__ == "__main__":
    main()
