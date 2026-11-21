"""Any structure as a delve room: set on the floor of a great cave (docs/delve/SETS.md, "Caves"). A surface building, a tower, a graveyard or a
whole fort is kept block for block as its mod built it; around it the cave gives it ground to stand on, rock walls with doorways at ground level,
and a domed ceiling of natural rock high over its roof. So a delve can hold any structure, from any mod, not only rooms built with doorways.

    R = wrap([(source_room, (x, z)), ...], cave=CAVES["dwemer"], palette=..., seed=...)

- **Where a structure stands.** Its own ground (the bottom layers whose rim is mostly solid: a surface piece is cut with some terrain under it) is
  the cave's ground; what lies under that (cellars, foundations, a crypt's stair) goes down into the cave's rock. A piece with no ground of its own
  stands on the cave floor.
- **The cave.** Rock all round, 2-5 thick with a ragged face; a ceiling that rises from head height at the walls to well over the tallest roof,
  never lower than 4 over anything built; a flat floor of the set's ground (one block, a second in broad patches: `calm`, never a per-block mix), so every doorway meets every other on
  foot round the buildings. Dripstone hangs from the ceiling and rises from the floor near the walls, clear of doorways and buildings.
- **Doorways** in the cave walls at floor level: the middle of each face, two on a face longer than 70.
- **Light**: the set's lamp in the ceiling rock (vault_lights) and its lanterns hung over the floor.
"""
import math, random

import delve_kit as K
import port_reference as P

# Per set: the rock, the floor's ground, the ceiling's lights.
CAVES = {
    "dwemer": dict(rock=[("stone", 6), ("andesite", 2)], ground=[("stone", 4), ("gravel", 2)],
                   lamp="shroomlight", drip=True),
    "draugr": dict(rock=[("stone", 5), ("andesite", 2)],
                   ground=[("coarse_dirt", 4), ("podzol", 2)], lamp="ochre_froglight", drip=True),
}


def _noise(rng, W, D, cell=9, amp=1.0):
    """Smooth value noise over a W x D field, in -amp..amp."""
    gx, gz = W // cell + 2, D // cell + 2
    g = [[rng.uniform(-1, 1) for _ in range(gz)] for _ in range(gx)]

    def at(x, z):
        fx, fz = x / cell, z / cell
        ix, iz = int(fx), int(fz)
        tx, tz = fx - ix, fz - iz
        tx, tz = tx * tx * (3 - 2 * tx), tz * tz * (3 - 2 * tz)
        a = g[ix][iz] * (1 - tx) + g[ix + 1][iz] * tx
        b = g[ix][iz + 1] * (1 - tx) + g[ix + 1][iz + 1] * tx
        return amp * (a * (1 - tz) + b * tz)
    return at


def _noise3(rng, cell=11):
    """Smooth 3D value noise in -1..1 (lattice every {cell} blocks, smoothstepped): broad blobs, never speckle."""
    g = {}

    def v(i, j, k):
        if (i, j, k) not in g: g[(i, j, k)] = rng.uniform(-1, 1)
        return g[(i, j, k)]

    def sm(t): return t * t * (3 - 2 * t)

    def at(x, y, z):
        fx, fy, fz = x / cell, y / cell, z / cell
        i, j, k = int(math.floor(fx)), int(math.floor(fy)), int(math.floor(fz))
        u, w, t = sm(fx - i), sm(fy - j), sm(fz - k)
        def lerp(a, b, q): return a + (b - a) * q
        c00 = lerp(v(i, j, k), v(i + 1, j, k), u); c10 = lerp(v(i, j + 1, k), v(i + 1, j + 1, k), u)
        c01 = lerp(v(i, j, k + 1), v(i + 1, j, k + 1), u); c11 = lerp(v(i, j + 1, k + 1), v(i + 1, j + 1, k + 1), u)
        return lerp(lerp(c00, c10, w), lerp(c01, c11, w), t)
    return at


def calm(mix, rng, cell=11):
    """A weighted block list as a quiet surface (GROID 2026-11-11, the owner: per-block mixes "look like noise"): the heaviest block everywhere, the
    second in broad patches (about a fifth of the surface), the third, if any, in rarer ones; the rest of the list is dropped."""
    if isinstance(mix, str): return lambda x, y, z: mix
    order = [n for n, _ in sorted(mix, key=lambda c: -c[1])]
    if len(order) == 1: return lambda x, y, z: order[0]
    a, b = _noise3(rng, cell), _noise3(rng, cell + 4)

    def at(x, y, z):
        if a(x, y, z) > 0.42: return order[1]
        if len(order) > 2 and b(x, y, z) > 0.58: return order[2]
        return order[0]
    return at


def ground_of(T):
    """How many bottom layers of source {T} are its own ground: layers solid over more than 80% of the whole footprint, from the bottom up (a surface piece
    is cut with terrain under it). Only the footprint counts, not the rim: a buried maze has solid outer walls on every layer, yet its ground is only its floor."""
    cells = T.sx * T.sz
    g = 0
    for y in range(T.sy):
        if sum(1 for x in range(T.sx) for z in range(T.sz) if not T.is_air(x, y, z)) > 0.8 * cells: g = y + 1
        else: break
    return g


def wrap(items, cave, palette, seed=1, pad=10, head=10, min_height=0, outcrops=0):
    """{items}: [(Room, (x, z))], the structures and where each stands in the cluster. Returns the cave as a Room with doorways (palette's door)."""
    rng = random.Random(seed)
    placed = []
    for T, (ox, oz) in items:
        g = ground_of(T)
        placed.append((T, ox, oz, g))
    below = max([g - 1 for *_, g in placed] + [0])               # source layers under the ground line
    G = below + 2                                                 # the cave floor's top block
    W0 = max(ox + T.sx for T, ox, oz, g in placed); D0 = max(oz + T.sz for T, ox, oz, g in placed)
    above = max(T.sy - max(g, 1) + (0 if g else 1) for T, ox, oz, g in placed)
    W, D = W0 + 2 * pad, D0 + 2 * pad
    H = max(G + 1 + above + head, min_height)
    R = K.Room(W, H, D, seed, P=palette)
    rock, ground = cave["rock"], cave["ground"]
    R.P.wall = rock
    R.P.lamp = cave["lamp"]
    wall_n = _noise(rng, W, D, 7, 1.0); ceil_n = _noise(rng, W, D, 11, 3.0)
    rock_at, ground_at = calm(rock, rng), calm(ground, rng, 8)
    # what is built: the top of each column a structure fills, to keep the ceiling over it
    built_top = {}
    for T, ox, oz, g in placed:
        base = G - (g - 1) if g else G                             # world y of source layer 0: its bottom layer (its floor) replaces the ground block
        for (x, y, z), (n, p) in T.b.items():
            if n.split(":")[-1] in ("air", "cave_air", "structure_void"): continue
            c = (x + ox + pad, z + oz + pad)
            built_top[c] = max(built_top.get(c, 0), base + y)
    ramp = max(6, min(pad + 6, 16))
    top = H - 2
    for x in range(W):
        for z in range(D):
            e = min(x, W - 1 - x, z, D - 1 - z)
            t = 3 + int(round(wall_n(x, z) * 1.5))                 # rock 2-5 thick
            if e < t:
                for y in range(H): R.set(x, y, z, rock_at(x, y, z))
                continue
            k = min(1.0, (e - t) / ramp)
            k = math.sin(k * math.pi / 2)
            c = int(G + 5 + (top - G - 5) * k + ceil_n(x, z) * k)
            near = max([built_top.get((x + a, z + b), 0) for a in (-2, 0, 2) for b in (-2, 0, 2)])
            c = max(c, near + 4) if near else c
            c = min(c, H - 1)
            for y in range(H):
                if y < G: R.set(x, y, z, rock_at(x, y, z))
                elif y == G: R.set(x, y, z, ground_at(x, y, z))
                elif y >= c: R.set(x, y, z, rock_at(x, y, z))
    # the structures, block for block (their air too: a building's rooms are its own)
    # rolling ground: away from what is built and from the doorways the floor rises a block in broad swells, each rise a slab or a stair (no hop)
    door_at = []
    for face in ("north", "south", "west", "east"):
        n = W if face in ("north", "south") else D
        for a in ([n // 3, 2 * n // 3] if n > 70 else [n // 2]):
            door_at.append({"north": (a, 0), "south": (a, D - 1), "west": (0, a), "east": (W - 1, a)}[face])
    swell = _noise(rng, W, D, 8, 1.0)
    lift = {}
    for x in range(W):
        for z in range(D):
            if R.is_air(x, G + 1, z) and not R.is_air(x, G, z) and swell(x, z) > 0.3 \
                    and all(built_top.get((x + a, z + b), 0) == 0 for a in range(-3, 4) for b in range(-3, 4)) \
                    and all(abs(x - dx) + abs(z - dz) > 12 for dx, dz in door_at):
                lift[(x, z)] = G + 1
    for (x, z) in lift:
        R.set(x, G + 1, z, ground_at(x, G + 1, z))
    cells = {(x, z): lift.get((x, z), G) for x in range(W) for z in range(D) if R.is_air(x, G + 1 + (1 if (x, z) in lift else 0), z)}
    import delve_big
    delve_big.soften(R, cells, palette.stairs, palette.slab)
    for T, ox, oz, g in placed:
        base = G - (g - 1) if g else G
        for (x, y, z), v in T.b.items():
            q = (x + ox + pad, base + y, z + oz + pad)
            if v[0].split(":")[-1] == "structure_void": continue
            if not R.inside(*q): continue
            if v[0].split(":")[-1] in ("air", "cave_air") and q[1] <= G: continue   # its air never cuts the cave floor
            R.b[q] = v
            R.nbt.pop(q, None)
        for (x, y, z), d in T.nbt.items():
            q = (x + ox + pad, base + y, z + oz + pad)
            if q in R.b: R.nbt[q] = d
    # doorways at floor level
    for face in ("north", "south", "west", "east"):
        n = W if face in ("north", "south") else D
        alongs = [n // 3, 2 * n // 3] if n > 70 else [n // 2]
        for a in alongs:
            P.open_way(R, face, a, G, R.P.door["final"], depth=8, height=4)
            R.door(face, a, G)
    _dress(R, rng, cave, G, built_top, pad, outcrops, rock_at)
    R.cave_floor = G
    return R


def _dress(R, rng, cave, G, built_top, pad, outcrops=0, rock_at=None):
    """Dripstone, ground patches, hung lanterns: clear of doorways and of what is built. {outcrops}: that many rock mounds on the open floor (cover, and
    no wide empty field: a cave round a small structure, like the stone circle)."""
    W, D = R.sx, R.sz

    def free(x, z):
        return not R._near_door(x, z) and all(built_top.get((x + a, z + b), 0) == 0 for a in (-2, 0, 2) for b in (-2, 0, 2))
    pool = [n for n, _ in cave["ground"]] if not isinstance(cave["ground"], str) else [cave["ground"]]
    for _ in range(W * D // 400):                                  # a few solid ground patches, of the set's own ground (no stray moss or cobble)
        x, z = rng.randrange(W), rng.randrange(D)
        if R.is_air(x, G + 1, z) and not R.is_air(x, G, z) and free(x, z):
            R.patch(x, G, z, rng.randint(2, 4), rng.choice(pool[1:] or pool), chance=0.95, rng=rng, over=False)
    placed = 0
    for _ in range(outcrops * 30):                                 # rock outcrops: a rounded mound 2-4 high, of the cave's own rock
        if placed >= outcrops: break
        r0 = rng.randint(3, 5)
        x, z = rng.randrange(pad, W - pad), rng.randrange(pad, D - pad)
        if not all(free(x + a, z + b) for a in (-r0, 0, r0) for b in (-r0, 0, r0)): continue
        placed += 1
        hgt = rng.randint(2, 4)
        for a in range(-r0, r0 + 1):
            for b in range(-r0, r0 + 1):
                d = math.hypot(a, b) / r0
                if d > 1: continue
                top = int(round(hgt * (1 - d * d))) + (1 if rng.random() < 0.3 else 0)
                for y in range(G + 1, G + 1 + top):
                    if R.is_air(x + a, y, z + b): R.set(x + a, y, z + b, rock_at(x + a, y, z + b))
    if cave.get("drip"):
        for _ in range(W * D // 45):                               # stalactites
            x, z = rng.randrange(W), rng.randrange(D)
            if not free(x, z): continue
            y = next((y for y in range(R.sy - 2, G + 6, -1) if R.is_air(x, y, z) and not R.is_air(x, y + 1, z)), None)
            if y is None: continue
            n = rng.randint(1, 4)
            if any(not R.is_air(x, y - i, z) for i in range(n + 3)): continue
            for i in range(n):
                th = "tip" if i == n - 1 else ("base" if i == 0 else "middle") if n > 2 else ("tip" if i == n - 1 else "frustum")
                R.set(x, y - i, z, "pointed_dripstone", thickness=th, vertical_direction="down", waterlogged="false")
        for _ in range(W * D // 140):                              # stalagmites by the walls
            x, z = rng.randrange(W), rng.randrange(D)
            e = min(x, W - 1 - x, z, D - 1 - z)
            if e > pad or not free(x, z) or not R.is_air(x, G + 1, z) or R.is_air(x, G, z): continue
            n = rng.randint(1, 3)
            if any(not R.is_air(x, G + 1 + i, z) for i in range(n + 2)): continue
            R.set(x, G, z, "dripstone_block")
            for i in range(n):
                th = "tip" if i == n - 1 else ("base" if i == 0 and n > 2 else "frustum")
                R.set(x, G + 1 + i, z, "pointed_dripstone", thickness=th, vertical_direction="up", waterlogged="false")
    R.vault_lights(step=7)
    for _ in range(W * D // 220):                                  # lanterns hung over the open floor
        x, z = rng.randrange(3, W - 3), rng.randrange(3, D - 3)
        if not free(x, z): continue
        y = next((y for y in range(R.sy - 2, G + 7, -1) if R.is_air(x, y, z) and not R.is_air(x, y + 1, z)), None)
        if y is None: continue
        n = rng.randint(2, 5)
        if any(not R.is_air(x, y - i, z) for i in range(n + 4)): continue
        for i in range(n - 1): R.set(x, y - i, z, R.P.chain, axis="y")
        R.set(x, y - n + 1, z, R.P.hanging, hanging="true")


SHELL = "groidcinematics:shell"       # a source's own outer skin, kept as the room's wall: enclose() paints it in the set's rock


def enclose(items, cave, palette, seed=1, skin=1, door_h=4, max_outside=0.25, door_y=None):
    """The structure IS the room (GROID 2026-11-16, the owner: "we should never see the outside of it, we should always only go inside"): no cave
    round it. A skin of {skin} rock, the piece's own shell (SHELL blocks) in the set's rock, every column the piece leaves empty filled, a roof of
    rock over it, the air outside its shell filled (a flood from the skin; skipped when it would take more than {max_outside} of the piece's air:
    a cut piece open on a face, which the skin then seals), and each doorway a short tunnel straight through the wall onto the floor inside."""
    rng = random.Random(seed)
    W0 = max(ox + T.sx for T, (ox, oz) in items); D0 = max(oz + T.sz for T, (ox, oz) in items)
    H0 = max(T.sy for T, _ in items)
    W, H, D = W0 + 2 * skin, H0 + 2 * skin, D0 + 2 * skin
    R = K.Room(W, H, D, seed, P=palette)
    R.P.wall = cave["rock"]
    R.P.lamp = cave["lamp"]
    rock_at = calm(cave["rock"], rng)
    for T, (ox, oz) in items:
        for (x, y, z), v in T.b.items():
            if v[0].split(":")[-1] in ("air", "cave_air", "structure_void"): continue
            q = (x + ox + skin, y + skin, z + oz + skin)
            R.b[q] = (rock_at(*q), {}) if v[0] == SHELL else v
        for (x, y, z), d in T.nbt.items():
            q = (x + ox + skin, y + skin, z + oz + skin)
            if q in R.b: R.nbt[q] = d
    top = {}
    for (x, y, z) in R.b: top[(x, z)] = max(top.get((x, z), -1), y)
    fill = set()
    for x in range(W):
        for z in range(D):
            t = top.get((x, z))
            edge = min(x, z, W - 1 - x, D - 1 - z) < skin
            for y in range(H):
                if (x, y, z) in R.b: continue
                if t is None or edge or y < skin or y >= H - skin: fill.add((x, y, z))   # an open shaft inside the piece stays: the skin's roof caps it
    # the air outside the shell: a flood from what is already rock, through air only
    inner_air = [(x, y, z) for x in range(W) for y in range(H) for z in range(D) if (x, y, z) not in R.b and (x, y, z) not in fill]
    air = set(inner_air)
    open_col = lambda x, z: top.get((x, z)) is None or min(x, z, W - 1 - x, D - 1 - z) < skin
    seen, todo = set(), [c for c in air if any(open_col(c[0] + a, c[2] + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]   # outside: beside an empty column, never through the floor or roof
    while todo:
        c = todo.pop()
        if c in seen or c not in air: continue
        seen.add(c)
        if len(seen) > max_outside * len(air): break
        for a, b, e in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)): todo.append((c[0] + a, c[1] + b, c[2] + e))
    outside = len(seen) <= max_outside * len(air)
    if outside: fill |= seen
    for c in fill: R.b[c] = (rock_at(*c), {})
    print(f"  enclose: {W}x{H}x{D}, {len(fill)} filled, outside air {'filled ' + str(len(seen)) if outside else 'left (an open cut, sealed by the skin)'}")
    # doorways: from the middle of each face (two on a face over 70) straight in to the first floor a body can stand on
    # the room's main space: its largest stretch of floor a player walks without a jump (the delve's walk); every door goes into it, never a pocket
    # behind the piece's first wall (lab_entry_wing's west doors met the top of a solid wall and ended, 2026-11-16)
    import room_check
    g = {p: nm for p, (nm, _) in R.b.items() if nm.split(":")[-1] not in room_check.AIR}
    walk = room_check.Walk((W, H, D), g, {p: pr for p, (nm, pr) in R.b.items()}, jumps=False)
    left, main = set(walk.floors()), set()
    while left:
        part = walk.reach([next(iter(left))])
        left -= part
        if len(part) > len(main): main = part
    print(f"  enclose: main space {len(main)} cells, y {min(p[1] for p in main) if main else 0}..{max(p[1] for p in main) if main else 0}, x {min(p[0] for p in main) if main else 0}..{max(p[0] for p in main) if main else 0}")
    def stand(x, y, z):
        return (x, y, z) in main if main else P.solid(R, x, y - 1, z) and all(R.is_air(x, y + k, z) for k in range(3))
    snapshot = (dict(R.b), dict(R.nbt), list(getattr(R, 'doors', [])) if hasattr(R, 'doors') else None)
    for reach_div in (3, 2):
        floors = []
        R.b, R.nbt = dict(snapshot[0]), dict(snapshot[1])
        if snapshot[2] is not None: R.doors = list(snapshot[2])
        for face in ("north", "south", "west", "east"):
            n = W if face in ("north", "south") else D
            if door_y is not None:                                        # an arena: one door a side, at its floor ({door_y}), straight in (a bridge over what lies between)
                a = n // 2
                x0, z0 = {"north": (a, 0), "south": (a, D - 1), "west": (0, a), "east": (W - 1, a)}[face]
                dx, dz = P.INWARD[face]
                op = lambda d: P.solid(R, x0 + dx * d, door_y, z0 + dz * d) and all(R.is_air(x0 + dx * d, door_y + k, z0 + dz * d) for k in range(1, 4))
                d = next((d for d in range(2, n) if op(d) and op(d + 1) and op(d + 2) and op(d + 4)), None)
                if d is None:
                    print(f"  enclose: no arena floor in from {face}")
                    continue
                P.open_way(R, face, a, door_y, R.P.door["final"], depth=d + 1, height=door_h)
                R.door(face, a, door_y)
                floors.append(door_y)
                continue
            used = []
            for want in ([n // 3, 2 * n // 3] if n > 70 else [n // 2]):
                hit = None
                for a in [want] + [n * k // 12 for k in (6, 4, 8, 3, 9, 5, 7)]:   # the middle first; then along the face, where two pieces leave a gap
                    if a < 4 or a > n - 5 or any(abs(a - u) < 8 for u in used): continue
                    x0, z0 = {"north": (a, 0), "south": (a, D - 1), "west": (0, a), "east": (W - 1, a)}[face]
                    dx, dz = P.INWARD[face]
                    for d in range(1, (D if face in ("north", "south") else W) // reach_div):      # a third of the way in at most (half, if fewer than two doors find the room)
                        x, z = x0 + dx * d, z0 + dz * d
                        ys = [y for y in range(1, H - 2) if stand(x, y, z)]
                        if ys:
                            hit = (a, d, min(ys) - 1)
                            break
                    if hit: break
                if hit is None:
                    print(f"  enclose: no floor in from {face} at {want}")
                    continue
                a, d, fy = hit
                used.append(a)
                P.open_way(R, face, a, fy, R.P.door["final"], depth=d + 1, height=door_h)
                R.door(face, a, fy)
                floors.append(fy)
        if len(floors) >= 2: break
    # what no doorway's air reaches is rock too: a cut's pockets, the space past a curved wall (no hidden void to see or fall into)
    if floors:
        doors = []
        for face, a, fy in R.doors:
            x0, z0 = {"north": (a, 0), "south": (a, D - 1), "west": (0, a), "east": (W - 1, a)}[face]
            doors += [(x0, y, z0) for y in range(H) if R.is_air(x0, y, z0)]
        seen, todo = set(), doors
        while todo:
            c = todo.pop()
            if c in seen or not R.inside(*c) or not R.is_air(*c): continue
            seen.add(c)
            for a, b, e in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)): todo.append((c[0] + a, c[1] + b, c[2] + e))
        dead = [(x, y, z) for x in range(W) for y in range(H) for z in range(D) if (x, y, z) not in seen and R.is_air(x, y, z)]
        for c in dead: R.b[c] = (rock_at(*c), {})
        print(f"  enclose: {len(dead)} air out of reach filled")
    R.cave_floor = min(floors) if floors else skin
    return R
