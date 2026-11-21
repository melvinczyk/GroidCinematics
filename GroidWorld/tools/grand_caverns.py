"""Grand caverns: each set's huge rooms (docs/delve/GRAND_ROOMS.md), built as places, not as a structure dropped on a flat field.

A cavern is drawn as a height map (terraces, a basin of the set's fluid, ramps between levels, rolling ground), then given a ceiling that domes
over it, then landmarks from the set's own source mod are set flush into the ground (a structure's bottom layer replaces the ground block: nothing
floats), then the reasons to explore: an overlook reached by a long climb, a grotto hidden in a terrace's cliff, a catwalk over the fluid, fume vents,
reward spots (data markers `find tier=...`, `hazard kind=...`, read by memory/delve/Delve), doorways at the height of the ground they open on.

    python tools/make_grand_caverns.py [room ...] [--dry]       (from GroidWorld/; this file is the engine, make_grand_caverns.py the rooms)
"""
import copy, math, os, random, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import delve_big as B
import delve_port as DP
import cave_wrap as CW
import port_reference as P
import make_cave_ports as MCP
import room_check as rc

REFS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "refs")
NEIGH = ((1, 0), (-1, 0), (0, 1), (0, -1))


def _n(name):
    return name if ":" in name else "minecraft:" + name


class Cave:
    """One cavern under construction. Heights {h}: the y of the floor's top block per (x, z); None is rock."""

    def __init__(self, set_, W, D, H, seed, G=6, rock=None, ground=None, stairs=None, slab=None, thick=(3, 6)):
        S = MCP.SETS[set_]
        self.set, self.folder = set_, S["folder"]
        pal = copy.copy(S["pal"]())
        self.R = K.Room(W, H, D, seed, P=pal)
        self.rng = random.Random(seed)
        self.W, self.D, self.H, self.G = W, D, H, G
        rock = rock or S["cave"]["rock"]
        ground = ground or S["cave"]["ground"]
        self.rock_at, self.ground_at = CW.calm(rock, self.rng), CW.calm(ground, self.rng, 8)
        self.rock_list = [n for n, _ in rock] if not isinstance(rock, str) else [rock]
        self.stairs, self.slab = stairs or pal.stairs, slab or pal.slab
        self.R.P.wall = rock
        wall_n = CW._noise(self.rng, W, D, 9, 1.0)
        lo, hi = thick
        self.h, self.soft, self.keep = {}, set(), set()
        for x in range(W):
            for z in range(D):
                e = min(x, W - 1 - x, z, D - 1 - z)
                t = lo + (hi - lo) * (wall_n(x, z) + 1) / 2
                if e >= t:
                    self.h[(x, z)] = G
                    self.soft.add((x, z))
                else: self.h[(x, z)] = None
        self.fluid = {}                     # (x, z) -> (block, surface y)
        self.sites = []                     # (ref path, ox, oy, oz, rot, remap)
        self.built_top = {}
        self.doors = []                     # (face, along)
        self.events = []                    # (x, y, z, meta)
        self.after = []                     # functions run on the built room
        self.head_min = 5

    # ---- the ground ----
    def interior(self, x, z):
        return self.h.get((x, z)) is not None

    def ell(self, cx, cz, rx, rz, ragged=0.0):
        n = CW._noise(self.rng, self.W, self.D, 6, 1.0)
        for (x, z), v in self.h.items():
            if v is None: continue
            d = ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2
            if d <= 1 + ragged * n(x, z): yield (x, z), d

    def plateau(self, cx, cz, rx, rz, top, ragged=0.25):
        """A terrace: its top level at {top}, its edge a cliff (climbed by a ramp, a flight or scaffold)."""
        for c, _ in list(self.ell(cx, cz, rx, rz, ragged)):
            self.h[c] = top
            self.soft.discard(c)

    def rect(self, x0, z0, x1, z1, top, soft=False):
        """A terrace box; a side within the wall's thickness of the cave's edge runs on to the wall (no sunken strip between, where a doorway
        would open under a cliff)."""
        x0, x1, z0, z1 = min(x0, x1), max(x0, x1), min(z0, z1), max(z0, z1)
        if x0 <= 7: x0 = 0
        if z0 <= 7: z0 = 0
        if x1 >= self.W - 8: x1 = self.W - 1
        if z1 >= self.D - 8: z1 = self.D - 1
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                if self.interior(x, z):
                    self.h[(x, z)] = top
                    (self.soft.add if soft else self.soft.discard)((x, z))

    def hill(self, cx, cz, r, height):
        """A rounded mound, its flanks a block a step (soft: rolling ground)."""
        for c, d in list(self.ell(cx, cz, r, r, 0.2)):
            if c in self.soft: self.h[c] = max(self.h[c], self.G + int(round(height * (1 - d))))

    def basin(self, cx, cz, rx, rz, depth, fluid, surface=None):
        """A hollow of {fluid}, its shore a gentle slope: the fluid stands a block under the ground round it."""
        surface = self.G - 1 if surface is None else surface
        for c, d in list(self.ell(cx, cz, rx, rz, 0.3)):
            if c not in self.soft: continue
            f = self.G - int(round((depth + 1) * (1 - d)))
            self.h[c] = min(self.h[c], f)
            if self.h[c] < surface: self.fluid[c] = (fluid, surface)

    def ramp(self, pts, width=3):
        """A climb along a polyline of (x, z, y): heights run evenly between its points (a block a step at most: the run must be long enough)."""
        for (x0, z0, y0), (x1, z1, y1) in zip(pts, pts[1:]):
            L = max(1, int(math.hypot(x1 - x0, z1 - z0)))
            if abs(y1 - y0) > L: raise SystemExit(f"ramp too steep: {abs(y1 - y0)} up over {L}")
            for k in range(L * 3 + 1):
                t = k / (L * 3)
                x, z = x0 + (x1 - x0) * t, z0 + (z1 - z0) * t
                y = int(round(y0 + (y1 - y0) * t))
                for a in range(-width, width + 1):
                    for b in range(-width, width + 1):
                        if math.hypot(a, b) > width / 2 + 0.3: continue
                        c = (int(round(x + a)), int(round(z + b)))
                        if self.interior(*c) and c not in self.keep:
                            self.h[c] = y
                            self.soft.discard(c)
                            self.fluid.pop(c, None)

    def relief(self, amp=1.0, cell=7):
        """Rolling ground: soft cells rise and fall a block or two in broad swells, never a step of more than one."""
        n = CW._noise(self.rng, self.W, self.D, cell, amp)
        for c in list(self.soft):
            if c in self.fluid: continue
            v = n(*c)
            if v > 0.35: self.h[c] += 1
            if v > 0.75: self.h[c] += 1
            if v < -0.6: self.h[c] -= 1
        self.smooth()

    def smooth(self, rounds=12):
        """Soft cells never more than a block from a soft neighbour (a cliff stays only where a terrace or a ramp made it)."""
        for _ in range(rounds):
            moved = False
            for c in list(self.soft):
                h = self.h[c]
                nb = [self.h.get((c[0] + a, c[1] + b)) for a, b in NEIGH if (c[0] + a, c[1] + b) in self.soft]
                nb = [v for v in nb if v is not None]
                if not nb: continue
                lo, hi = min(nb), max(nb)
                if h > lo + 1: self.h[c] = lo + 1; moved = True
                elif h < hi - 1: self.h[c] = hi - 1; moved = True
            if not moved: break

    # ---- what stands in it ----
    def site(self, rel, cx, cz, top, rot=0, pad=2, remap=None, sink=None):
        """A landmark: a structure of the set's own source mod, flush in the ground. Its pad is a terrace at {top}; its bottom layer (or the top
        layer of its own ground) replaces the floor block, so it sits in the ground, never a block over it."""
        path = os.path.join(REFS, rel)
        size, g, props, _, _ = rc.load(path)
        sx, sy, sz = size
        if rot % 2: sx, sz = sz, sx
        x0, z0 = cx - sx // 2, cz - sz // 2
        self.rect(x0 - pad, z0 - pad, x0 + sx - 1 + pad, z0 + sz - 1 + pad, top)
        for x in range(x0, x0 + sx):
            for z in range(z0, z0 + sz): self.keep.add((x, z))
        T = _Src(g, size)
        gl = CW.ground_of(T) if sink is None else sink
        oy = top - (gl - 1) if gl else top                 # layer 0 (or its ground's top layer) at the floor's own height
        for (x, y, z) in g:
            tx, tz = DP._rot(x, z, size[0], size[2], rot)
            c = (x0 + tx, z0 + tz)
            self.built_top[c] = max(self.built_top.get(c, 0), oy + y)
        self.sites.append((path, x0, oy, z0, rot, remap))
        return x0, oy, z0, sx, sy, sz

    def door(self, face, along):
        self.doors.append((face, along))

    def find(self, x, z, tier, secret=False, y=None):
        """A reward spot: a pedestal of {tier} (common, uncommon, rare, special, major) rises here the first time the room is entered;
        a {secret} one only when the player comes within a few blocks."""
        self.events.append((x, y, z, f"find tier={tier}" + (" secret=1" if secret else "")))

    def spot(self, x, z, y=None, secret=False):
        """A candidate loot spot (0.297.0): a grand room carries a dozen or more of them, hand-placed (ledges, nooks, crags, vaults); each run Delve
        picks six to eight and gives each a random tier, so no two visits put the rewards in the same places. {secret}: always hidden till near."""
        self.events.append((x, y, z, "spot" + (" secret=1" if secret else "")))

    def hazard(self, x, z, kind, r, y=None):
        """A place that hurts to stand in (fumes, cold, soul fire): Delve shows it and applies it while the player is within {r}."""
        self.events.append((x, y, z, f"hazard kind={kind} r={r}"))

    def lair(self, x, z, tier="rare", r=8, y=None):
        """An optional fight out of the way: an elite of the set sleeps here (its breath shows) and wakes when the player comes within {r};
        a find of {tier} rises where it falls (memory/delve/Delve.Lair)."""
        self.events.append((x, y, z, f"lair tier={tier} r={r}"))

    def camp(self, x, z, light, junk, bed="white_carpet", tier=None):
        """A delver's last camp, for the story and a reason to look: a cold fire, a bedroll, a light set down, a skull, the set's junk round it
        ({junk}: block names), and a find of {tier} beside it when given. Nothing is placed where it would block the walk (only on open ground)."""
        cells = [(x, z), (x + 2, z), (x + 2, z + 1), (x - 1, z + 1), (x + 1, z - 2)]
        for c in cells: self.keep.add(c)

        def go(cave):
            R = cave.R
            def put(cx, cz, name, **props):
                g = cave.h.get((cx, cz))
                if g is None or (cx, cz) in cave.fluid or not R.is_air(cx, g + 1, cz) or R._near_door(cx, cz): return
                R.set(cx, g + 1, cz, name, **props)
            put(x, z, "campfire", lit="false")
            put(x + 2, z, bed); put(x + 2, z + 1, bed)
            put(x - 1, z + 1, light)
            put(x + 1, z - 2, "skeleton_skull", rotation=str(cave.rng.randrange(16)))
            for name in junk:
                for _ in range(12):
                    a, b = cave.rng.randint(-3, 3), cave.rng.randint(-3, 3)
                    if (x + a, z + b) in cells or abs(a) + abs(b) < 2: continue
                    g = cave.h.get((x + a, z + b))
                    if g is not None and R.is_air(x + a, g + 1, z + b):
                        put(x + a, z + b, name)
                        break
        self.after.append(go)
        if tier: self.find(x - 1, z - 1, tier)

    # ---- building ----
    def build(self):
        R, G = self.R, self.G
        # doorways: a landing at the ground's height where each opens, so a doorway is never a step up or down
        dpos = []
        for face, a in self.doors:
            x, z, dx, dz = self._face_cell(face, a)
            k = 0
            while not self.interior(x + dx * k, z + dz * k): k += 1
            y = self.h[(x + dx * k, z + dz * k)]
            if (x + dx * k, z + dz * k) in self.fluid: y = G; self.fluid.pop((x + dx * k, z + dz * k))
            for d in range(0, k + 4):
                for s in range(-2, 3):
                    c = (x + dx * d + (s if dz else 0), z + dz * d + (s if dx else 0))
                    if c in self.h:
                        self.h[c] = y
                        self.soft.discard(c)
                        self.fluid.pop(c, None)
            dpos.append((face, a, y, k))
        self.smooth()
        # the ceiling: from head height at the walls to a dome over the middle, never within 4 of what stands
        top = self.H - 2
        ceil_n = CW._noise(self.rng, self.W, self.D, 11, 3.0)
        dist = self._wall_dist()
        hmax = max(v for v in self.h.values() if v is not None)
        ceil = {}
        for c, v in self.h.items():
            if v is None: continue
            k = math.sin(min(1.0, dist[c] / 16.0) * math.pi / 2)
            cy = int(v + self.head_min + (top - v - self.head_min) * k + ceil_n(*c) * k)
            near = max([self.built_top.get((c[0] + a, c[1] + b), 0) for a in (-2, 0, 2) for b in (-2, 0, 2)])
            if near: cy = max(cy, near + 4)
            cy = max(cy, v + self.head_min)
            ceil[c] = min(cy, self.H - 1)
        self.ceil = ceil
        # blocks: rock, the ground's top, air, fluid
        for x in range(self.W):
            for z in range(self.D):
                v = self.h[(x, z)]
                if v is None:
                    for y in range(self.H): R.set(x, y, z, self.rock_at(x, y, z))
                    continue
                cy = ceil[(x, z)]
                for y in range(self.H):
                    if y < v: R.set(x, y, z, self.rock_at(x, y, z))
                    elif y == v: R.set(x, y, z, self.ground_at(x, y, z))
                    elif y >= cy: R.set(x, y, z, self.rock_at(x, y, z))
                f = self.fluid.get((x, z))
                if f:
                    for y in range(v + 1, f[1] + 1): R.set(x, y, z, f[0])
        # soften every rise of one block (a slab, or a stair where it keeps rising): no hop anywhere on the ground
        cells = {c: v for c, v in self.h.items() if v is not None and c not in self.fluid and c not in self.keep}
        B.soften(R, cells, self.stairs, self.slab)
        # landmarks, block for block
        for path, x0, oy, z0, rot, remap in self.sites:
            DP.stamp(R, path, x0, oy, z0, remap=remap, rot=rot)
        # doorways
        for face, a, y, k in dpos:
            P.open_way(R, face, a, y, R.P.door["final"], depth=k + 3, height=4)
            R.door(face, a, y)
        for fn in self.after: fn(self)
        for x, y, z, meta in self.events:
            if meta.startswith("spot") and y is None:                                     # a candidate spot lands on the nearest dry ground
                best = None
                for a in range(-6, 7):
                    for b in range(-6, 7):
                        q = (x + a, z + b)
                        if self.h.get(q) is None or q in self.fluid or not (3 <= q[0] < self.W - 3 and 3 <= q[1] < self.D - 3): continue
                        if best is None or a * a + b * b < best[0]: best = (a * a + b * b, q)
                if best is None: continue
                x, z = best[1]
            yy = y if y is not None else self.h[(x, z)] + 1
            for u in range(yy, yy + 3):
                if not R.is_air(x, u, z): R.air(x, u, z)
            R.event(x, yy, z, meta)
        return R

    def _face_cell(self, face, a):
        return {"north": (a, 0, 0, 1), "south": (a, self.D - 1, 0, -1), "west": (0, a, 1, 0), "east": (self.W - 1, a, -1, 0)}[face]

    def _wall_dist(self):
        from collections import deque
        dist, q = {}, deque()
        for c, v in self.h.items():
            if v is None: continue
            if any(self.h.get((c[0] + a, c[1] + b)) is None for a, b in NEIGH): dist[c] = 0; q.append(c)
        while q:
            c = q.popleft()
            for a, b in NEIGH:
                n = (c[0] + a, c[1] + b)
                if self.h.get(n) is not None and n not in dist:
                    dist[n] = dist[c] + 1
                    q.append(n)
        return dist

    # ---- after the blocks: dressing that reads what was built ----
    def ground_y(self, x, z):
        return self.h.get((x, z))

    def free(self, x, z, r=1):
        """Open ground: no landmark, no fluid, no doorway landing within {r}."""
        for a in range(-r, r + 1):
            for b in range(-r, r + 1):
                c = (x + a, z + b)
                if self.h.get(c) is None or c in self.keep or c in self.fluid or self.R._near_door(*c): return False
        return True

    def vault(self, cx, cz, w, d, face, dress=None):
        """A hidden chamber behind a crack (see grotto) holding a candidate loot spot, not a fixed find."""
        self.grotto(cx, cz, w, d, face, tier="spot", dress=dress)

    def grotto(self, cx, cz, w, d, face, tier="rare", dress=None):
        """A chamber hidden inside a terrace (cx, cz its middle), its floor at the ground outside, reached through a crack a body wide in the
        terrace's {face} cliff, hung with what grows in the set's caves. The find inside is a secret one."""
        def go(cave):
            R = cave.R
            top = cave.h[(cx, cz)]
            y0 = cave.G
            fy = y0
            hh = max(3, min(5, top - y0 - 2))
            for x in range(cx - w // 2, cx + w // 2 + 1):
                for z in range(cz - d // 2, cz + d // 2 + 1):
                    e = min(x - (cx - w // 2), (cx + w // 2) - x, z - (cz - d // 2), (cz + d // 2) - z)
                    hx = hh - (1 if e == 0 else 0)
                    R.set(x, fy, z, cave.ground_at(x, fy, z))
                    for y in range(fy + 1, fy + 1 + hx): R.air(x, y, z)
            dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[face]
            x, z = cx + dx * (w // 2 if dx else 0), cz + dz * (d // 2 if dz else 0)
            n = 0
            while n < 30:
                x, z = x + dx, z + dz
                n += 1
                gy = cave.h.get((x, z))
                if gy is None: break
                for y in range(fy + 1, fy + 3): R.air(x, y, z)
                R.set(x, fy, z, cave.ground_at(x, fy, z))
                if gy <= fy + 1 and R.is_air(x, fy + 3, z): break               # out on open ground
            if dress: dress(cave, cx, cz, w, d, fy)
            cave.events.append((cx, fy + 1, cz, "spot secret=1" if tier == "spot" else f"find tier={tier} secret=1"))
        self.after.append(go)

    def overlook(self, x, z, tier="uncommon"):
        self.find(x, z, tier)

    def columns(self, n, rmin=1, rmax=3, avoid=()):
        """Natural columns from floor to ceiling: cover, and something to fight round."""
        def go(cave):
            R, placed = cave.R, 0
            for _ in range(n * 40):
                if placed >= n: break
                x, z = cave.rng.randrange(6, cave.W - 6), cave.rng.randrange(6, cave.D - 6)
                r = cave.rng.uniform(rmin, rmax)
                if not cave.free(x, z, int(r) + 3) or any(math.hypot(x - a, z - b) < 10 for a, b in avoid): continue
                placed += 1
                for a in range(-int(r) - 1, int(r) + 2):
                    for b in range(-int(r) - 1, int(r) + 2):
                        c = (x + a, z + b)
                        if math.hypot(a, b) > r or cave.h.get(c) is None: continue
                        for y in range(cave.h[c] + 1, cave.ceil[c]): R.set(c[0], y, c[1], cave.rock_at(c[0], y, c[1]))
        self.after.append(go)

    def scatter(self, n, fn, r=1, avoid_keep=True):
        """{fn}(cave, x, y, z) at {n} free spots on the ground (y: the first air over the floor)."""
        def go(cave):
            for _ in range(n):
                for _try in range(30):
                    x, z = cave.rng.randrange(2, cave.W - 2), cave.rng.randrange(2, cave.D - 2)
                    if cave.free(x, z, r) and cave.R.is_air(x, cave.h[(x, z)] + 1, z):
                        fn(cave, x, cave.h[(x, z)] + 1, z)
                        break
        self.after.append(go)

    def on_walls(self, n, fn, y_lo=2, y_hi=12):
        """{fn}(cave, x, y, z, facing) on {n} rock faces: a cell of air against rock, {y_lo}-{y_hi} over the ground (growths, pipes, lamps)."""
        def go(cave):
            R = cave.R
            rocks = {_n(s) for s in cave.rock_list}
            for _ in range(n):
                for _try in range(60):
                    x, z = cave.rng.randrange(2, cave.W - 2), cave.rng.randrange(2, cave.D - 2)
                    g = cave.h.get((x, z))
                    if g is None or (x, z) in cave.keep or R._near_door(x, z): continue
                    y = g + cave.rng.randint(y_lo, y_hi)
                    if not R.is_air(x, y, z) or y >= cave.ceil[(x, z)] - 1: continue
                    hit = None
                    for (a, b), f in (((1, 0), "west"), ((-1, 0), "east"), ((0, 1), "north"), ((0, -1), "south")):
                        if (x + a, z + b) not in cave.keep and R.get(x + a, y, z + b) in rocks: hit = f; break
                    if hit:
                        fn(cave, x, y, z, hit)
                        break
        self.after.append(go)

    def hung(self, n, fn):
        """{fn}(cave, x, y, z) under {n} ceiling cells (y: the air under the rock)."""
        def go(cave):
            for _ in range(n):
                for _try in range(30):
                    x, z = cave.rng.randrange(3, cave.W - 3), cave.rng.randrange(3, cave.D - 3)
                    c = cave.ceil.get((x, z))
                    if c is None or (x, z) in cave.keep or cave.R._near_door(x, z): continue
                    if c - cave.h[(x, z)] < 8: continue
                    fn(cave, x, c - 1, z)
                    break
        self.after.append(go)


class _Src:
    """Enough of a room for cave_wrap.ground_of."""
    def __init__(self, g, size):
        self.sx, self.sy, self.sz = size
        self.g = g

    def is_air(self, x, y, z):
        return (x, y, z) not in self.g


def dry_doors(R):
    """Doorways joined without swimming (memory/delve/Floor.walk swims water only: acid and ectoplasm are walls to it). Returns the faces of any doorway
    not reached from the first, or [] when every doorway meets every other on foot."""
    g = {p: n for p, (n, _) in R.b.items() if n.split(":")[-1] not in rc.AIR}
    for p, n in list(g.items()):
        if "ectoplasm" in n or "acid" in n: g[p] = "minecraft:lava"
    props = {p: pr for p, (n, pr) in R.b.items()}
    w = rc.Walk((R.sx, R.sy, R.sz), g, props, jumps=True)
    doors = [p for p, n in g.items() if n.endswith("jigsaw")]
    if not doors: return []
    def starts(d):
        dx, dz = K.INWARD[props[d]["orientation"].split("_")[0]]
        return [(d[0] + dx * k, d[1] + 1, d[2] + dz * k) for k in (0, 1, 2)]
    seen = w.reach(starts(doors[0]))
    return [(props[e]["orientation"], e) for e in doors if not any((e[0] + a, e[1] + 1, e[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))]


def finish(cave, name, min_reach=0.6, max_open=0.6, dry=False, markers=8):
    import grand_secrets
    grand_secrets.author(cave, name)
    R = cave.build()
    DP.fix_hops(R)
    K.reach_lofts(R, label=name)
    K.auto_markers(R, n=markers)
    K.check(R, name, min_reach=min_reach, max_open=max_open, show=("hops",) if cave.sites else ())   # a landmark's own ledges are its builders'
    cut = dry_doors(R)
    if cut: raise SystemExit(f"{name}: doorways reached only by swimming acid or ectoplasm (the game's floor walk does not swim them): {cut}")
    out = os.environ.get("GRAND_OUT")
    if out: R.write(cave.folder, name, path=os.path.join(out, name + ".nbt"))
    elif not dry: R.write(cave.folder, name)
    return R
