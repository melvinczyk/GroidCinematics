"""The room kit the delve's room generators share (make_keep_rooms.py, make_asterion_rooms.py, make_toxic_rooms.py): structure templates written
as Minecraft reads them, a Room to build one in, the parts rooms are made of, and the walk check every room must pass before it is written.

How a delve room is built (docs/delve/ROOMS.md, "Designing a room"): a place, not a hall. Two to four zones split by partitions with more than one
way between them, two or more floor levels joined by stairs, cover a player and a mob can use, and nowhere a player has to jump more than one
block. Each room comes in variants: the same shell and doorways (a room's variants are placed in its stead, so they must match), other cover,
traps and props. Structure is built from the room's own seed (R.r), dressing from the variant's (R.v).
"""
import gzip, io, math, os, random, struct, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check

G = "groidcinematics:"
HERE = os.path.dirname(os.path.abspath(__file__))
STRUCTURES = os.path.join(HERE, "..", "src", "main", "resources", "data", "groidcinematics", "structures")


# ---- NBT --------------------------------------------------------------------------------------
def _w(f, t, v):
    if t == 1: f.write(struct.pack(">b", v))
    elif t == 2: f.write(struct.pack(">h", v))
    elif t == 3: f.write(struct.pack(">i", v))
    elif t == 4: f.write(struct.pack(">q", v))
    elif t == 5: f.write(struct.pack(">f", v))
    elif t == 6: f.write(struct.pack(">d", v))
    elif t == 7: f.write(struct.pack(">i", len(v))); f.write(v)
    elif t == 11: f.write(struct.pack(">i", len(v))); f.write(struct.pack(f">{len(v)}i", *v))
    elif t == 12: f.write(struct.pack(">i", len(v))); f.write(struct.pack(f">{len(v)}q", *v))
    elif t == 8: b = v.encode(); f.write(struct.pack(">H", len(b))); f.write(b)
    elif t == 9:
        et, items = v; f.write(bytes([et])); f.write(struct.pack(">i", len(items)))
        for x in items: _w(f, et, x)
    elif t == 10:
        for k, (ct, x) in v.items(): f.write(bytes([ct])); _w(f, 8, k); _w(f, ct, x)
        f.write(b"\0")


def S(s): return (8, s)
def B(n): return (1, n)
def I(n): return (3, n)
def C(d): return (10, d)
def L(et, items): return (9, (et, items))


FACES = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPP = {"north": "south", "south": "north", "west": "east", "east": "west"}
INWARD = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}


# ---- a palette ----------------------------------------------------------------------------------
class Palette:
    """What a set builds with. Blocks are names (vanilla without a namespace) or weighted lists [(name, weight), ...]."""
    def __init__(self, **k):
        self.wall = k["wall"]                      # the mass rooms are carved from
        self.floor = k.get("floor", k["wall"])
        self.trim = k["trim"]                      # edges, lintels, steps' lips
        self.pillar = k["pillar"]                  # (name, axis-able)
        self.stairs = k["stairs"]
        self.slab = k["slab"]
        self.rail = k["rail"]                      # a wall block: railings and half-walls
        self.bars = k["bars"]
        self.grate = k.get("grate", k["slab"])     # a see-through walkable floor for balconies
        self.deck = k.get("deck", k["trim"])       # balcony and loft floors
        self.lamp = k["lamp"]                      # a block set in a wall or pillar that lights
        self.hanging = k["hanging"]                # a lantern hung from a chain
        self.chain = k["chain"]
        self.liquid = k.get("liquid", "lava")
        self.door = k["door"]                      # Room.door keywords: pillar, lintel, final, pool
        self.markers = k["markers"]                # who -> concrete


# ---- a room -----------------------------------------------------------------------------------
class Room:
    def __init__(self, sx, sy, sz, seed, variant=0, P=None):
        self.sx, self.sy, self.sz = sx, sy, sz
        self.b = {}
        self.nbt = {}
        self.r = random.Random(seed)               # structure: the same in every variant
        self.v = random.Random(seed * 31 + variant * 7919 + 1)   # dressing: this variant's
        self.variant = variant
        self.P = P
        self.doors = []

    # -- blocks
    def inside(self, x, y, z):
        return 0 <= x < self.sx and 0 <= y < self.sy and 0 <= z < self.sz

    def set(self, x, y, z, name, **props):
        if not self.inside(x, y, z): return
        if isinstance(name, list): return self.mix(x, y, z, name, **props)
        if ":" not in name: name = "minecraft:" + name
        self.b[(x, y, z)] = (name, {k: str(v).lower() for k, v in props.items()})
        self.nbt.pop((x, y, z), None)

    def get(self, x, y, z):
        return self.b.get((x, y, z), ("minecraft:air", {}))[0]

    def is_air(self, x, y, z):
        return self.get(x, y, z) in ("minecraft:air", "minecraft:cave_air")

    def air(self, x, y, z):
        self.set(x, y, z, "air")

    def fill(self, x0, y0, z0, x1, y1, z1, name, **p):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, name, **p)

    def mix(self, x, y, z, choices, rng=None, **props):
        if isinstance(choices, str): return self.set(x, y, z, choices, **props)
        rng = rng or self.r
        t = sum(w for _, w in choices); k = rng.uniform(0, t)
        for n, w in choices:
            k -= w
            if k <= 0: return self.set(x, y, z, n, **props)
        self.set(x, y, z, choices[-1][0], **props)

    def shell(self, top=None):
        top = self.sy - 1 if top is None else top
        for x in range(self.sx):
            for y in range(top + 1):
                for z in range(self.sz):
                    self.mix(x, y, z, self.P.wall)

    def carve(self, x0, y0, z0, x1, y1, z1):
        self.fill(x0, y0, z0, x1, y1, z1, "air")

    def floor(self, x0, z0, x1, z1, y, pattern=None):
        pattern = pattern or self.P.floor
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                self.mix(x, y, z, pattern)

    # -- doorways and markers
    def door(self, face, along, y, main=False):
        """A doorway on {face} at {along} (x for north/south, z for west/east), its floor at {y}: a 3 wide, 4 high way through the wall (was 3 high until 2026-11-18) with a
        frame of pillars and a lintel, and the jigsaw in the floor (the delve's floor builder joins rooms on these)."""
        D = self.P.door
        pillar = D["pillar"]; lintel = D["lintel"]
        x, z = {"north": (along, 0), "south": (along, self.sz - 1), "west": (0, along), "east": (self.sx - 1, along)}[face]
        side = (1, 0) if face in ("north", "south") else (0, 1)
        inward = INWARD[face]
        for s in (-1, 0, 1):
            for up in (1, 2, 3, 4):
                for d in (0, 1):
                    self.air(x + side[0] * s + inward[0] * d, y + up, z + side[1] * s + inward[1] * d)
            for d in (0, 1):                                                                     # something under the threshold
                xx, zz = x + side[0] * s + inward[0] * d, z + side[1] * s + inward[1] * d
                if self.is_air(xx, y, zz): self.set(xx, y, zz, D["final"])
        for s in (-2, 2):
            for up in (1, 2, 3, 4):
                self.set(x + side[0] * s, y + up, z + side[1] * s, pillar[0], **pillar[1])
        for s in (-2, -1, 0, 1, 2):
            self.set(x + side[0] * s, y + 5, z + side[1] * s, lintel)
        self.doorway(x, y, z, face, D["final"], D["pool"], main)
        self.doors.append((face, along, y))

    def doorway(self, x, y, z, face, final, pool, main=False):
        self.set(x, y, z, "jigsaw", orientation=face + "_up")
        set_ = pool.split("/")[0]
        self.nbt[(x, y, z)] = C({
            "id": S("minecraft:jigsaw"), "joint": S("rollable"), "name": S(G + set_ + "/room_in"), "target": S(G + set_ + "/room_out"),
            "pool": S(G + pool + ("/main_path" if main else "/rooms")), "final_state": S(final if ":" in final else "minecraft:" + final)})

    def marker(self, x, y, z, who):
        """Where a mob of {who}'s role stands (the floor's spawn spots): the set's coloured concrete at foot height, taken out when the room is placed."""
        if self.is_air(x, y, z) and not self.is_air(x, y - 1, z): self.set(x, y, z, self.P.markers[who])

    def event(self, x, y, z, meta, base="minecraft:air"):
        """A data marker (memory/delve/RoomEvents): a structure block in DATA mode naming what happens here while the room is fought; {base} is put
        in its place when the room is built."""
        if ":" not in base and "[" not in base: base = "minecraft:" + base
        self.set(x, y, z, "structure_block", mode="data")
        self.nbt[(x, y, z)] = C({"id": S("minecraft:structure_block"), "mode": S("DATA"), "metadata": S(meta + " base=" + base), "name": S(""), "author": S("groid")})

    def state(self, x, y, z):
        n, p = self.b.get((x, y, z), ("minecraft:air", {}))
        return n + ("[" + ",".join(f"{k}={v}" for k, v in sorted(p.items())) + "]" if p else "")

    def pulse(self, x, y, z, every, phase=0, length=4, start=1):
        """A redstone pulse cell where a block stands: the trap, dispenser or piston touching it fires every {every} ticks while the room is fought."""
        self.event(x, y, z, f"pulse every={every} phase={phase} len={length} from={start}", self.state(x, y, z))

    def dispenser(self, x, y, z, facing, item="minecraft:arrow", count=64):
        self.set(x, y, z, "dispenser", facing=facing)
        self.nbt[(x, y, z)] = C({"id": S("minecraft:dispenser"), "Items": L(10, [{"Slot": B(0), "id": S(item), "Count": B(count)},
                                                                               {"Slot": B(1), "id": S(item), "Count": B(count)}])})

    def chest(self, x, y, z, facing="north", block="chest"):
        self.set(x, y, z, block, facing=facing)

    # -- parts
    def column(self, x, z, y0, y1, name=None):
        name = name or self.P.pillar
        for y in range(y0, y1 + 1):
            if isinstance(name, tuple): self.set(x, y, z, name[0], **name[1])
            else: self.mix(x, y, z, name)

    def pillar(self, x, z, y0, y1, w=1, cap=None, lamp=False):
        """A pillar {w} wide from y0 to y1, capped with {cap} at both ends; a lamp set in its face at head height."""
        for dx in range(w):
            for dz in range(w):
                self.column(x + dx, z + dz, y0, y1)
                if cap:
                    self.set(x + dx, y0, z + dz, cap); self.set(x + dx, y1, z + dz, cap)
        if lamp: self.set(x, y0 + 2, z, self.P.lamp)

    def stairs(self, x, y, z, facing, half="bottom", name=None):
        self.set(x, y, z, name or self.P.stairs, facing=facing, half=half)

    def flight(self, x, z, facing, y0, y1, width=1, solid=True, name=None):
        """A flight of stairs climbing from floor y0 to floor y1, starting at (x, z) and going {facing}, {width} wide to its right; solid under each
        step (or open under, on a stringer of slabs, when not {solid}). Returns where its top step lands (the cell past it)."""
        dx, dz = FACES[facing]
        rx, rz = (-dz, dx)
        for k in range(y1 - y0):
            for w in range(width):
                xx, zz = x + dx * k + rx * w, z + dz * k + rz * w
                y = y0 + 1 + k
                self.stairs(xx, y, zz, facing, name=name)
                for yy in range(y + 1, y + 4):
                    if not self.is_air(xx, yy, zz) and not self.get(xx, yy, zz).endswith("jigsaw"): self.air(xx, yy, zz)
                if solid:
                    for yy in range(y0 + 1, y): self.mix(xx, yy, zz, self.P.wall)
        k = y1 - y0
        for w in range(width):                                                                   # a railing where it lands is opened
            for yy in (y1 + 1, y1 + 2):
                lx, lz = x + dx * k + rx * w, z + dz * k + rz * w
                if self.get(lx, yy, lz) == (self.P.rail if ":" in self.P.rail else "minecraft:" + self.P.rail): self.air(lx, yy, lz)
        return (x + dx * k, z + dz * k)

    def platform(self, x0, z0, x1, z1, y, top=None, base=None, rail=True, gaps=()):
        """A raised floor, solid down to the room's floor: its top at y. Railings round its open edges, except at {gaps} (cells left open for
        stairs: [(x, z), ...])."""
        top = top or self.P.deck
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                for yy in range(y - 1, -1, -1):
                    if not self.is_air(x, yy, z): break
                    self.mix(x, yy, z, base or self.P.wall)
                self.mix(x, y, z, top)
        if rail: self.railing(x0, z0, x1, z1, y + 1, gaps)

    def balcony(self, x0, z0, x1, z1, y, deck=None, rail=True, gaps=(), posts=4):
        """A floor hung over the room at y (open under: cover and a second line of fire), on posts every {posts} along its open edge."""
        deck = deck or self.P.grate
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                self.mix(x, y, z, deck)
        if rail: self.railing(x0, z0, x1, z1, y + 1, gaps)
        if posts:
            for x in range(min(x0, x1), max(x0, x1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    edge = x in (x0, x1) or z in (z0, z1)
                    if edge and ((x - x0) % posts == 0 or x == x1) and ((z - z0) % posts == 0 or z == z1) and self._open_below(x, y, z):
                        for yy in range(y - 1, -1, -1):
                            if not self.is_air(x, yy, z): break
                            self.column(x, z, yy, yy)

    def _open_below(self, x, y, z):
        return self.inside(x, y - 1, z) and self.is_air(x, y - 1, z)

    def railing(self, x0, z0, x1, z1, y, gaps=()):
        """A rail along the edges of a raised area whose top is at y-1, only where the edge drops away."""
        xa, xb, za, zb = min(x0, x1), max(x0, x1), min(z0, z1), max(z0, z1)
        gaps = set(gaps)
        for x in range(xa, xb + 1):
            for z in range(za, zb + 1):
                if not (x in (xa, xb) or z in (za, zb)) or (x, z) in gaps: continue
                drops = False
                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, nz = x + dx, z + dz
                    if xa <= nx <= xb and za <= nz <= zb: continue
                    if self.inside(nx, y - 1, nz) and self.is_air(nx, y - 1, nz): drops = True
                if drops and self.is_air(x, y, z): self.set(x, y, z, self.P.rail)

    def partition(self, x0, z0, x1, z1, y0, y1, ways=(), name=None):
        """A wall from (x0, z0) to (x1, z1) (one axis), floor y0 to top y1, with ways through it: [(along, width, height), ...]."""
        name = name or self.P.wall
        horiz = z0 == z1
        for a in range(min(x0, x1) if horiz else min(z0, z1), (max(x0, x1) if horiz else max(z0, z1)) + 1):
            for y in range(y0, y1 + 1):
                x, z = (a, z0) if horiz else (x0, a)
                cut = any(abs(a - c) <= w // 2 and y < y0 + h for c, w, h in ways)
                if cut: self.air(x, y, z)
                else: self.mix(x, y, z, name)

    def pit(self, x0, z0, x1, z1, y, depth, floor=None, steps=()):
        """A sunken area {depth} below floor y, its rim trimmed; {steps}: flights down into it, [(x, z, facing), ...] from the rim."""
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                for yy in range(y - depth + 1, y + 1): self.air(x, yy, z)
                self.mix(x, y - depth, z, floor or self.P.floor)
        for x in range(min(x0, x1) - 1, max(x0, x1) + 2):
            for z in range(min(z0, z1) - 1, max(z0, z1) + 2):
                if (x in (min(x0, x1) - 1, max(x0, x1) + 1) or z in (min(z0, z1) - 1, max(z0, z1) + 1)) and not self.is_air(x, y, z): self.set(x, y, z, self.P.trim)
        for (sx, sz, f) in steps:
            dx, dz = FACES[f]
            for k in range(depth):
                xx, zz = sx + dx * k, sz + dz * k
                self.stairs(xx, y - k, zz, OPP[f])
                for yy in range(y - depth, y - k): self.mix(xx, yy, zz, self.P.wall)
                for yy in range(y - k + 1, y + 1): self.air(xx, yy, zz)

    def ladder(self, x, z, y0, y1, facing):
        """A ladder from floor y0 up to floor y1 against the block on its back (facing away from it), the way through its top cleared."""
        for y in range(y0 + 1, y1 + 1): self.set(x, y, z, "ladder", facing=facing)
        for y in (y1 + 1, y1 + 2): self.air(x, y, z)

    def hang(self, x, y_top, z, length, end=True):
        for i in range(length): self.set(x, y_top - i, z, self.P.chain, axis="y")
        if end: self.set(x, y_top - length, z, self.P.hanging, hanging="true")

    def wall_lamps(self, y, step=6, inset=0):
        """Lamps set into the walls at y, every {step}, skipping doorways."""
        for x in range(2, self.sx - 2, step):
            for z in (inset, self.sz - 1 - inset):
                if not self.is_air(x, y, z) and not self._near_door(x, z): self.set(x, y, z, self.P.lamp)
        for z in range(2, self.sz - 2, step):
            for x in (inset, self.sx - 1 - inset):
                if not self.is_air(x, y, z) and not self._near_door(x, z): self.set(x, y, z, self.P.lamp)

    def vault_lights(self, step=6):
        """A lamp set into the ceiling every {step}: the first solid block over the room's air, where it is the room's own mass."""
        for x in range(3, self.sx - 2, step):
            for z in range(3, self.sz - 2, step):
                for y in range(self.sy - 2, 1, -1):
                    if self.is_air(x, y, z):
                        n = self.get(x, y + 1, z)
                        mass = self.P.wall if isinstance(self.P.wall, list) else [(self.P.wall, 1)]
                        if any(n == (m if ":" in m else "minecraft:" + m) for m, _ in mass): self.set(x, y + 1, z, self.P.lamp)
                        break

    def _near_door(self, x, z):
        for f, a, _ in self.doors:
            dx, dz = {"north": (a, 0), "south": (a, self.sz - 1), "west": (0, a), "east": (self.sx - 1, a)}[f]
            if abs(dx - x) <= 3 and abs(dz - z) <= 3: return True
        return False

    def scatter(self, cells, n, fn, rng=None):
        """{fn}(x, z) at {n} of {cells} drawn by the variant."""
        rng = rng or self.v
        cells = list(cells); rng.shuffle(cells)
        for c in cells[:n]: fn(*c)

    def patch(self, cx, y, cz, rad, name, chance=0.5, rng=None, over=True):
        """A ragged patch of {name} on the floor at y (over=True: on top of it, at y+1, where there is room)."""
        rng = rng or self.v
        for x in range(cx - rad, cx + rad + 1):
            for z in range(cz - rad, cz + rad + 1):
                d = math.hypot(x - cx, z - cz) + rng.uniform(-1, 1)
                if d > rad or rng.random() > chance or not self.inside(x, y, z): continue
                if over:
                    if self.is_air(x, y + 1, z) and not self.is_air(x, y, z): self.set(x, y + 1, z, name)
                elif not self.is_air(x, y, z) and self.is_air(x, y + 1, z): self.set(x, y, z, name)

    # -- write
    def write(self, folder, name, path=None):
        declutter(self)
        pal, idx = [], {}
        # the block list is most of the file (a grand room has half a million): each block's bytes are packed directly (GROID 2026-11-11, speed),
        # in the same order and form as _w writes them (pos, state, nbt)
        pos_head = b"\x09" + struct.pack(">H", 3) + b"pos" + b"\x03" + struct.pack(">i", 3)
        st_head = b"\x03" + struct.pack(">H", 5) + b"state"
        nbt_head = b"\x0a" + struct.pack(">H", 3) + b"nbt"
        p3i, p1i = struct.Struct(">3i").pack, struct.Struct(">i").pack
        chunks, count = [], 0
        get, nbts = self.b.get, self.nbt
        air = ("minecraft:air", {})
        for x in range(self.sx):
            for y in range(self.sy):
                for z in range(self.sz):
                    n, p = get((x, y, z), air)
                    key = (n, tuple(sorted(p.items())) if p else ())
                    i = idx.get(key)
                    if i is None:
                        i = idx[key] = len(pal)
                        e = {"Name": S(n)}
                        if p: e["Properties"] = C({k: S(v) for k, v in p.items()})
                        pal.append(e)
                    chunks.append(pos_head + p3i(x, y, z) + st_head + p1i(i))
                    if (x, y, z) in nbts:
                        nb = io.BytesIO(); _w(nb, 10, nbts[(x, y, z)][1]); chunks.append(nbt_head + nb.getvalue())
                    chunks.append(b"\0")
                    count += 1
        buf = io.BytesIO(); buf.write(b"\x0a"); _w(buf, 8, "")
        for k, (t, v) in (("size", L(3, [self.sx, self.sy, self.sz])), ("palette", L(10, pal))):
            buf.write(bytes([t])); _w(buf, 8, k); _w(buf, t, v)
        buf.write(b"\x09"); _w(buf, 8, "blocks"); buf.write(b"\x0a" + struct.pack(">i", count)); buf.write(b"".join(chunks))
        for k, (t, v) in (("entities", L(10, [])), ("DataVersion", I(3465))):
            buf.write(bytes([t])); _w(buf, 8, k); _w(buf, t, v)
        buf.write(b"\0")
        out = os.path.join(STRUCTURES, folder) if path is None else os.path.dirname(path)
        os.makedirs(out, exist_ok=True)
        target = path or os.path.join(out, name + ".nbt")
        if _hand_locked(target):                                                                    # the 2026-11-19 hand audit: never regenerate over a hand-built room
            print(f"  {os.path.relpath(target, STRUCTURES)}: hand-audited (tools/hand_rooms.txt), not overwritten")
            return
        for attempt in range(20):                                                                  # Windows: a file sync or scanner holding the file refuses the open for a moment
            try:
                fo = open(target, "wb")
                break
            except OSError:
                if attempt == 19: raise
                time.sleep(1.5)
        with fo, gzip.GzipFile(fileobj=fo, mode="wb", mtime=0, compresslevel=6) as g: g.write(buf.getvalue())   # level 6: a third the time of 9

    # -- the walk check
    def walk(self):
        """The room as room_check sees it: (floor cells, reached cells, doorways unreached, openness)."""
        g = {p: n for p, (n, _) in self.b.items() if n.split(":")[-1] not in room_check.AIR}
        props = {p: pr for p, (n, pr) in self.b.items()}
        w = room_check.Walk((self.sx, self.sy, self.sz), g, props, jumps=False)            # no hopping up a full block: stairs reach every level
        fl = w.floors()
        inner = {p for p in fl if 1 <= p[0] < self.sx - 1 and 1 <= p[2] < self.sz - 1 and p[1] < self.sy - 1}   # the roof's top is not floor
        starts, doors = [], []
        for p, n in g.items():
            if n.endswith("jigsaw"):
                face = props[p]["orientation"].split("_")[0]
                dx, dz = INWARD.get(face, (0, 0))
                doors.append(p)
                starts += [(p[0] + dx * k, p[1] + 1, p[2] + dz * k) for k in (0, 1, 2)]
        tps = [((x, y + 1, z), n) for (x, y, z), n in g.items() if "teleporter" in n]
        seen = w.reach(starts, tps)
        lost_doors = [d for d in doors if not any((d[0] + a, d[1] + 1, d[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))]
        open_ = sum(1 for (x, y, z) in inner if all((x + a, y, z + b) in inner for a in range(-3, 4) for b in range(-3, 4))) / max(1, len(inner))
        return inner, seen, lost_doors, open_, w


PROPS = ("bookshelf", "barrel", "lectern", "carpet", "_bed", "chest", "furnace", "anvil", "grindstone", "cauldron", "crafting", "smithing",
         "enchanting", "lantern", "candle", "pot", "skull", "head", "campfire", "brazier", "drum", "lamp", "chain", "rod", "trapdoor", "button",
         "sack", "cabinet", "crate", "_table", "smoker", "bag", "bale", "hay_block", "target", "urn", "jar", "coffin", "sarcophagus", "gravestone",
         "catalyst", "shrieker", "sensor", "bell", "cannon", "globe", "gold_block", "ore_block", "raw_")


WORKSTATIONS = ("grindstone", "anvil", "chipped_anvil", "damaged_anvil", "smithing_table", "crafting_table", "fletching_table", "cartography_table",
                "stonecutter", "loom")
LOOSE_STORE = ("minecraft:barrel", "_crate", ":sack", "explosive_barrel")     # not Alex's Caves' drums: in the caves they are the cover and the spill
BOOKS = ("book_pile",)
BOOK_REST = ("bookshelf", "lectern", "_table", "desk", "shelf", "cabinet", "drawers")


HAND_ROOMS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "hand_rooms.txt")


def _hand_locked(target):
    """Rooms rebuilt or fixed by hand in the structure MCP (tools/hand_rooms.txt, one path under structures/ per line, no extension):
    a generator run skips them, so hand work is never lost. Set GROID_REGEN_HAND=1 to write them anyway."""
    if os.environ.get("GROID_REGEN_HAND") or not os.path.exists(HAND_ROOMS): return False
    rel = os.path.splitext(os.path.relpath(os.path.abspath(target), STRUCTURES))[0].replace(os.sep, "/")
    with open(HAND_ROOMS, encoding="utf-8") as f:
        return rel in {l.split("#")[0].strip() for l in f}


def declutter(R):
    """The user's rule, "every block needs a reason": a room keeps one of each workstation (the one against a wall), no storage prop standing
    alone in the open (a barrel, crate or sack with nothing beside it is a scatter, not a store: rows and stacks against walls and furniture
    stay), and at most two book piles, only beside a shelf or a table. Chests, markers, furnaces and cauldrons are never touched. Returns
    what it took out, {kind: n}."""
    import collections
    out = collections.Counter()
    def solid_side(x, y, z):
        return sum(1 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) if not R.is_air(x + dx, y, z + dz) and R.get(x + dx, y, z + dz).split(":")[-1] not in ("water", "lava"))
    for kind in WORKSTATIONS:
        cells = [p for p, (n, _) in R.b.items() if n == "minecraft:" + kind]
        if len(cells) <= 1: continue
        cells.sort(key=lambda p: -solid_side(*p))
        for p in cells[1:]: R.air(*p); out[kind] += 1
    loose = {n for n, _ in R.b.values() if any(k in n for k in LOOSE_STORE)}      # per name, once (a grand room has half a million cells)
    for p, (n, _) in list(R.b.items()):
        if n not in loose: continue
        x, y, z = p
        col = [y]
        yy = y - 1
        while R.get(x, yy, z) in loose: col.append(yy); yy -= 1
        yy = y + 1
        while R.get(x, yy, z) in loose: col.append(yy); yy += 1
        if any(solid_side(x, c, z) for c in col): continue
        for c in col: R.air(x, c, z); out["lone " + n.split(":")[-1]] += 1
    booky = {n for n, _ in R.b.values() if any(k in n for k in BOOKS)}
    books = [p for p, (n, _) in R.b.items() if n in booky]
    keep = [p for p in books if any(any(k in R.get(p[0] + dx, p[1] + dy, p[2] + dz) for k in BOOK_REST)
                                    for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)))][:2]
    for p in books:
        if p not in keep: R.air(*p); out["book_pile"] += 1
    return dict(out)


def _region(p, inner, seen):
    """How big the patch of unreached floor round {p} is (at most 12 counted): a few cells are a ledge or the top of something, not floor."""
    todo, got = [p], {p}
    while todo and len(got) < 12:
        x, y, z = todo.pop()
        for q in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
            if q in inner and q not in seen and q not in got: got.add(q); todo.append(q)
    return len(got)


def chk_top(R):
    return int(os.environ.get("TOP", R.sy - 2))


def hop_ups(R, w, seen, inner):
    """Floor next to reached floor that a player could only get onto by jumping (a rise of more than a step: onto a full block from the floor
    below it, or a block up from a slab): each is a climb the room's stairs should have made smooth. Only real floor counts (a loft, a terrace:
    twelve cells or more), not the top of a prop or a ledge. Returns [(x, y, z), ...] of the floor so reached."""
    out = []
    for (x, y, z) in seen:
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for t in ((x + dx, y, z + dz), (x + dx, y + 1, z + dz)):
                if t in seen or t in out or not w.stand(t): continue
                under = (t[0], t[1] - 1, t[2])
                if not w.solid(under) or w.tall(under) or any(k in R.get(*under) for k in PROPS) or R.get(*under).endswith("_concrete"): continue
                if t[1] == y + 1 and (w.solid((x + dx, y, z + dz)) is False): continue
                if t[1] == y and not w.stand(t): continue
                if w.smooth((x, y, z), t) or not w.clear((x, y, z), 3): continue
                if _region(t, inner, seen) >= 12: out.append(t)
    return sorted(out)


def check(R, name, min_reach=0.85, max_open=0.12, show=()):
    """A room is written only if a player can walk it: every doorway reached from the others, nearly all its floor reached (what is not is
    decoration: tops of shelves, furniture), and no big flat field. Raises otherwise, saying what failed."""
    inner, seen, lost_doors, open_, w = R.walk()
    floor = [p for p in inner if not w.fluid(p) and not any(k in R.get(p[0], p[1] - 1, p[2]) for k in PROPS)]
    floor = [p for p in floor if p in seen or _region(p, inner, seen) >= 12]
    reach = sum(1 for p in floor if p in seen) / max(1, len(floor))
    levels = sorted(y for y, c in __import__("collections").Counter(p[1] for p in floor).items() if c >= 8)
    markers = sum(1 for n, _ in R.b.values() if n.endswith("_concrete"))
    hops = hop_ups(R, w, seen, inner)
    msg = f"{name}: {R.sx}x{R.sy}x{R.sz}, levels {levels}, reach {reach:.0%}, open {open_:.0%}, doors {len(R.doors)}, spawns {markers}" + (f", HOPS {hops[:6]}" if hops else "")
    bad = []
    if hops and "hops" not in show: bad.append(f"{len(hops)} place(s) climbed only by hopping up a full block (put a stair there, flush with the top): {hops[:8]}")
    if lost_doors: bad.append(f"doorway(s) unreachable at {lost_doors}")
    if reach < min_reach: bad.append(f"reach {reach:.0%} < {min_reach:.0%}")
    if open_ > max_open: bad.append(f"open {open_:.0%} > {max_open:.0%}")
    if len(levels) < 2 and "flat" not in show: bad.append("one level only")
    if markers < 4 and "quiet" not in show: bad.append(f"{markers} spawn markers")
    if bad:
        lost = __import__("collections").Counter(p[1] for p in floor if p not in seen)
        g = {p: n for p, (n, _) in R.b.items() if n.split(":")[-1] not in room_check.AIR}
        print(room_check.plan_rows((R.sx, R.sy, R.sz), g, {p: pr for p, (n, pr) in R.b.items()}, chk_top(R), seen))
        raise SystemExit(msg + "\n  FAILED: " + "; ".join(bad) + f"\n  unreached floor by height: {dict(sorted(lost.items()))}")
    print(msg)
    return reach


def build(folder, name, fn, variants=3, **chk):
    """Builds room {name} with fn(variant) -> Room for each variant, checks and writes them: name, name_b, name_c..."""
    out = []
    for v in range(variants):
        R = fn(v)
        R.vault_lights()
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s (a variant must match: build them from R.r, dress from R.v)")
        check(R, nm, **chk)
        R.write(folder, nm)
        out.append(nm)
    return out


def reach_lofts(R, most=8, min_cells=8, label=""):
    """For a ported room: gives every patch of floor a player cannot reach (a loft, a gallery its builders reached by a vine or a jump) a ladder
    up from floor that is reached, cutting a hatch through at most two blocks on the way. Returns how many ladders it set."""
    import collections
    n = 0
    for _ in range(most):
        inner, seen, lost_doors, open_, w = R.walk()
        lost = {p for p in inner if p not in seen and not w.fluid(p) and not any(k in R.get(p[0], p[1] - 1, p[2]) for k in PROPS)}
        regions, done = [], set()
        for p in lost:
            if p in done: continue
            todo, reg = [p], {p}
            while todo:
                x, y, z = todo.pop()
                for q in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1), (x + 1, y + 1, z), (x - 1, y + 1, z), (x, y + 1, z + 1),
                          (x, y + 1, z - 1), (x + 1, y - 1, z), (x - 1, y - 1, z), (x, y - 1, z + 1), (x, y - 1, z - 1)):
                    if q in lost and q not in reg: reg.add(q); todo.append(q)
            done |= reg
            if len(reg) >= min_cells: regions.append(reg)
        if not regions: break
        regions.sort(key=len, reverse=True)
        best = None
        for reg in regions:
            best = _ladder_for(R, reg, seen, w)
            if best: break
        if best is None:
            print(f"  {label}: {sum(map(len, regions))} cells of floor in {len(regions)} patch(es) could not be given a ladder "
                  f"(at y{sorted({min(p[1] for p in r) for r in regions})})")
            break
        _, qx, qz, yb, y, facing, (bx, bz) = best                                               # a ladder from feet yb up to feet y
        for yy in range(yb, y):
            if R.is_air(bx, yy, bz): R.set(bx, yy, bz, R.P.pillar[0], **R.P.pillar[1])      # a post to hang it on where there is no wall
            R.set(qx, yy, qz, "ladder", facing=facing)
        for yy in (y, y + 1): R.air(qx, yy, qz)
        n += 1
    return n


def _ladder_for(R, region, seen, w, span=12):
    """The cheapest ladder joining {region} to reached floor: in a column beside one of its cells, up from floor below it or down from floor
    above it (through a hatch), hung on a wall or on a post set for it. (cost, x, z, lo, hi, facing, post)."""
    best = None
    for (x, y, z) in region:
        for f, (dx, dz) in FACES.items():
            qx, qz = x + dx, z + dz
            if not (1 <= qx < R.sx - 1 and 1 <= qz < R.sz - 1): continue
            for L in range(max(1, y - span), min(R.sy - 2, y + span + 1)):
                if L == y or (qx, L, qz) not in seen: continue
                lo, hi = min(L, y), max(L, y)
                if w.solid((qx, hi, qz)) or w.solid((qx, hi + 1, qz)): continue
                cuts = [yy for yy in range(lo, hi) if w.solid((qx, yy, qz))]
                if len(cuts) > 3: continue
                for back, (bx, bz) in FACES.items():
                    px, pz = qx + bx, qz + bz
                    if (px, pz) == (x, z) and L > y: continue
                    hold = [w.solid((px, yy, pz)) for yy in range(lo, hi)]
                    free = all(h or R.is_air(px, yy, pz) for h, yy in zip(hold, range(lo, hi))) and 1 <= px < R.sx - 1 and 1 <= pz < R.sz - 1 and (px, pz) != (x, z)
                    if all(hold) or free:
                        cost = (hi - lo) + 4 * len(cuts) + (0 if all(hold) else 6)
                        if best is None or cost < best[0]: best = (cost, qx, qz, lo, hi, OPP[back], (px, pz))
    return best

def auto_markers(R, n=6, roles=("melee", "melee", "ranged", "skirmisher", "support", "ranged", "brute", "flyer"), keep_from_doors=5):
    """Spawn spots for a room that has too few: {n} reached cells spread through it (each as far from the others as can be), away from doorways,
    high ground first for the ranged."""
    inner, seen, _, _, w = R.walk()
    have = [p for p, (nm, _) in R.b.items() if nm.endswith("_concrete")]
    if len(have) >= 4: return 0
    doors = [p for p, (nm, _) in R.b.items() if nm.endswith("jigsaw")]
    cand = [p for p in seen if p in inner and not w.fluid(p) and R.is_air(*p) and all(abs(p[0] - d[0]) + abs(p[2] - d[2]) > keep_from_doors for d in doors)]
    if not cand: return 0
    chosen = list(have) or [max(cand, key=lambda p: p[1])]
    out = 0
    while out < n and cand:
        p = max(cand, key=lambda q: min(abs(q[0] - c[0]) + abs(q[2] - c[2]) + 2 * abs(q[1] - c[1]) for c in chosen))
        role = roles[out % len(roles)]
        if role not in R.P.markers: role = list(R.P.markers)[out % len(R.P.markers)]                 # the set's own roles when it names them otherwise
        R.marker(p[0], p[1], p[2], role); chosen.append(p); out += 1
        cand.remove(p)
    return out
