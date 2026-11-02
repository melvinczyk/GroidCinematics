"""New Ancient Keep rooms for the memory delve, in Archaion's style (reinforced deepslate, soul lamps, grates, chains, sculk).

    python tools/make_keep_rooms.py            (from GroidWorld/)

Writes structure templates to src/main/resources/data/groidcinematics/structures/archaion/delve/<room>.nbt. Each follows the keep's conventions so the
delve's floor builder (memory/delve/Floor, Layout) joins them like the ported rooms: a doorway is a jigsaw in the floor on the room's face under a 3x3
opening; coloured concrete marks where an Archaic stands (white Slated, light grey Wight, grey Brave, black Sentinel, yellow Grimoray, cyan Haunter).
Walls, bars and stairs connect when the template is placed. Rooms are listed in data/groidcinematics/memory/delve/themes.json.
"""
import gzip, io, math, os, random, struct

OUT = "src/main/resources/data/groidcinematics/structures/archaion/delve"
G = "groidcinematics:"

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

BRICK = [("deepslate_bricks", 10), ("cracked_deepslate_bricks", 2), ("deepslate_tiles", 1)]
TILE = [("deepslate_tiles", 8), ("cracked_deepslate_tiles", 2), ("polished_deepslate", 2)]
TRIM = G + "reinforced_polished_deepslate"


# ---- a room -----------------------------------------------------------------------------------
class Room:
    def __init__(self, sx, sy, sz, seed):
        self.sx, self.sy, self.sz = sx, sy, sz
        self.b = {}
        self.nbt = {}
        self.r = random.Random(seed)

    def inside(self, x, y, z):
        return 0 <= x < self.sx and 0 <= y < self.sy and 0 <= z < self.sz

    def set(self, x, y, z, name, **props):
        if not self.inside(x, y, z): return
        if ":" not in name: name = "minecraft:" + name
        self.b[(x, y, z)] = (name, {k: str(v).lower() for k, v in props.items()})

    def get(self, x, y, z):
        return self.b.get((x, y, z), ("minecraft:air", {}))[0]

    def air(self, x, y, z):
        self.set(x, y, z, "air")

    def fill(self, x0, y0, z0, x1, y1, z1, name, **p):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, name, **p)

    def mix(self, x, y, z, choices):
        """A block from a weighted list: [(name, weight), ...]."""
        t = sum(w for _, w in choices); k = self.r.uniform(0, t)
        for n, w in choices:
            k -= w
            if k <= 0: self.set(x, y, z, n); return
        self.set(x, y, z, choices[-1][0])

    def shell(self, top=None, brick=None):
        """Bricks everywhere: the room is carved out of it."""
        top = self.sy - 1 if top is None else top
        for x in range(self.sx):
            for y in range(top + 1):
                for z in range(self.sz):
                    self.mix(x, y, z, brick or BRICK)

    def carve(self, x0, y0, z0, x1, y1, z1):
        self.fill(x0, y0, z0, x1, y1, z1, "air")

    def floor(self, x0, z0, x1, z1, y, pattern="tiles"):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                if isinstance(pattern, list): self.mix(x, y, z, pattern)
                elif pattern == "tiles": self.mix(x, y, z, TILE)
                elif pattern == "checker": self.set(x, y, z, "polished_deepslate" if (x + z) % 2 else "deepslate_tiles")
                else: self.set(x, y, z, pattern)

    def door(self, face, along, y, main=False, pillar=None, lintel=TRIM, final="minecraft:polished_deepslate", pool="archaion/ancient_keep"):
        """A doorway on {north, south, west, east} at {along} (x for north/south, z for west/east), its floor at {y}. {main}: the start room's way to
        the guardian (its jigsaw's pool is a main_path). Another set gives its own frame, the block left in the jigsaw's place and its pool's folder."""
        pillar = pillar or (G + "reinforced_deepslate_pillar", {"axis": "y"})
        x, z = {"north": (along, 0), "south": (along, self.sz - 1), "west": (0, along), "east": (self.sx - 1, along)}[face]
        side = (1, 0) if face in ("north", "south") else (0, 1)
        inward = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}[face]
        for s in (-1, 0, 1):
            for up in (1, 2, 3):
                for d in (0, 1):
                    self.air(x + side[0] * s + inward[0] * d, y + up, z + side[1] * s + inward[1] * d)
        for s in (-2, 2):                                                                          # a frame of pillars and a lintel
            for up in (1, 2, 3):
                self.set(x + side[0] * s, y + up, z + side[1] * s, pillar[0], **pillar[1])
        for s in (-2, -1, 0, 1, 2):
            self.set(x + side[0] * s, y + 4, z + side[1] * s, lintel)
        self.doorway(x, y, z, face, final, pool, main)

    def doorway(self, x, y, z, face, final, pool, main=False):
        """The jigsaw alone: in the floor of a doorway on the room's {face}, {final} left in its place when the room is built."""
        self.set(x, y, z, "jigsaw", orientation=face + "_up")
        self.nbt[(x, y, z)] = C({
            "id": S("minecraft:jigsaw"), "joint": S("rollable"), "name": S(G + pool.split("/")[0] + "/room_in"), "target": S(G + pool.split("/")[0] + "/room_out"),
            "pool": S(G + pool + ("/main_path" if main else "/rooms")), "final_state": S(final)})

    def event(self, x, y, z, meta, base="minecraft:air"):
        """A data marker (memory/delve/RoomEvents): a structure block in DATA mode naming what happens here while the room is fought; {base} is put
        in its place when the room is built."""
        self.set(x, y, z, "structure_block", mode="data")
        self.nbt[(x, y, z)] = C({"id": S("minecraft:structure_block"), "mode": S("DATA"), "metadata": S(meta + " base=" + (base if ":" in base else "minecraft:" + base)),
                                 "name": S(""), "author": S("groid")})

    def pulse(self, x, y, z, every, phase=0, length=4, base=None, start=1):
        """A redstone pulse cell: whatever touches it (a trap, a dispenser, a piston) fires every {every} ticks while the room is fought."""
        self.event(x, y, z, f"pulse every={every} phase={phase} len={length} from={start}", base or self.get(x, y, z))

    def dispenser(self, x, y, z, facing, item="minecraft:arrow", count=64):
        self.set(x, y, z, "dispenser", facing=facing)
        self.nbt[(x, y, z)] = C({"id": S("minecraft:dispenser"), "Items": L(10, [{"Slot": B(0), "id": S(item), "Count": B(count)},
                                                                               {"Slot": B(1), "id": S(item), "Count": B(count)}])})

    def teleporter(self, x, y, z, color):
        """Archaion's teleporter pad: a player on it goes to the nearest pad of its colour."""
        self.set(x, y, z, G + "deepslate_teleporter", color=color)

    def marker(self, x, y, z, who):
        self.set(x, y, z, {"slated": "white_concrete", "wight": "light_gray_concrete", "brave": "gray_concrete", "sentinel": "black_concrete",
                            "grimoray": "yellow_concrete", "haunter": "cyan_concrete"}[who])

    def lamp_row_ceiling(self, x0, z0, x1, z1, y, step=5):
        for x in range(x0, x1 + 1, step):
            for z in range(z0, z1 + 1, step):
                self.set(x, y, z, G + "soul_lamp")

    def hang(self, x, y_top, z, length, end="soul_lantern"):
        for i in range(length): self.set(x, y_top - i, z, G + "reinforced_chain", axis="y")
        if end: self.set(x, y_top - length, z, end, hanging="true")

    def pillar(self, x, z, y0, y1, w=1, cap=True):
        for dx in range(w):
            for dz in range(w):
                for y in range(y0, y1 + 1): self.set(x + dx, y, z + dz, "deepslate_bricks" if w > 1 and 0 < y - y0 < y1 - y0 else G + "reinforced_deepslate_pillar", axis="y")
                if cap:
                    self.set(x + dx, y0, z + dz, "chiseled_deepslate")
                    self.set(x + dx, y1, z + dz, "chiseled_deepslate")

    def stairs(self, x, y, z, facing, half="bottom", name="deepslate_tile_stairs"):
        self.set(x, y, z, name, facing=facing, half=half)

    def sculk(self, cx, y, cz, rad, chance=0.55):
        """A patch of sculk spreading over the floor at y, veins at its edge."""
        for x in range(cx - rad, cx + rad + 1):
            for z in range(cz - rad, cz + rad + 1):
                d = math.hypot(x - cx, z - cz) + self.r.uniform(-1, 1)
                if not self.inside(x, y, z) or self.get(x, y + 1, z) != "minecraft:air": continue
                if d < rad * 0.6 and self.get(x, y, z) != "minecraft:air" and self.r.random() < chance: self.set(x, y, z, "sculk")
                elif d < rad and self.get(x, y, z) != "minecraft:air" and self.r.random() < chance * 0.6: self.set(x, y + 1, z, "sculk_vein", down="true")

    def write(self, name, out=None):
        pal, idx, blocks = [], {}, []
        for x in range(self.sx):
            for y in range(self.sy):
                for z in range(self.sz):
                    n, p = self.b.get((x, y, z), ("minecraft:air", {}))
                    key = (n, tuple(sorted(p.items())))
                    if key not in idx:
                        idx[key] = len(pal)
                        e = {"Name": S(n)}
                        if p: e["Properties"] = C({k: S(v) for k, v in p.items()})
                        pal.append(e)
                    e = {"pos": L(3, [x, y, z]), "state": I(idx[key])}
                    if (x, y, z) in self.nbt: e["nbt"] = self.nbt[(x, y, z)]
                    blocks.append(e)
        root = {"size": L(3, [self.sx, self.sy, self.sz]), "palette": L(10, pal), "blocks": L(10, blocks), "entities": L(10, []), "DataVersion": I(3465)}
        buf = io.BytesIO(); buf.write(b"\x0a"); _w(buf, 8, ""); _w(buf, 10, root)
        out = out or OUT
        os.makedirs(out, exist_ok=True)
        with open(os.path.join(out, name + ".nbt"), "wb") as fo, gzip.GzipFile(fileobj=fo, mode="wb", mtime=0) as g: g.write(buf.getvalue())   # no timestamp: unchanged rooms stay unchanged
        print(f"{name}: {self.sx}x{self.sy}x{self.sz}, {sum(1 for v in self.b.values() if v[0] != 'minecraft:air')} blocks, "
              f"{sum(1 for v in self.b.values() if v[0] == 'minecraft:jigsaw')} doorways, {sum(1 for v in self.b.values() if v[0] == 'minecraft:structure_block')} events")



# ---- the rooms --------------------------------------------------------------------------------
def crucible():
    """The Crucible: a forge hall around a pool of lava. A grated cross bridges it under a hanging cage; raised hearths in the corners hold the shooters."""
    R = Room(39, 18, 39, 1); R.shell(); fy = 4; c = 19
    R.carve(1, fy + 1, 1, 37, 15, 37)
    R.floor(1, 1, 37, 37, fy)
    for x in range(1, 38):                                                                      # the crucible: lava two below the floor, a lip of trim
        for z in range(1, 38):
            d = max(abs(x - c), abs(z - c))
            if d <= 9:
                R.set(x, fy, z, "air"); R.set(x, fy - 1, z, "air"); R.set(x, fy - 2, z, "lava")
                if d == 9: R.set(x, fy, z, TRIM)
    for i in range(c - 10, c + 11):                                                             # the grated cross over it
        for w in (-1, 0, 1):
            for (x, z) in ((i, c + w), (c + w, i)):
                if max(abs(x - c), abs(z - c)) < 9: R.set(x, fy, z, G + "reinforced_grate")
    for (x, z) in ((c - 9, c - 2), (c - 9, c + 2), (c + 9, c - 2), (c + 9, c + 2), (c - 2, c - 9), (c + 2, c - 9), (c - 2, c + 9), (c + 2, c + 9)):
        R.set(x, fy + 1, z, G + "reinforced_deepslate_tile_wall")                                 # bollards where the bridges meet the lip
    for x in range(c - 1, c + 2):                                                               # the hub of the cross and the cage above it
        for z in range(c - 1, c + 2): R.set(x, fy, z, "chiseled_deepslate")
    for x in range(c - 2, c + 3):
        for z in range(c - 2, c + 3):
            edge = abs(x - c) == 2 or abs(z - c) == 2
            for y in range(fy + 7, fy + 10):
                if edge: R.set(x, y, z, G + "reinforced_bars")
            R.set(x, fy + 10, z, TRIM); R.set(x, fy + 6, z, TRIM if edge else "air")
    R.set(c, fy + 7, c, "soul_lantern")
    for (x, z) in ((c - 2, c - 2), (c + 2, c - 2), (c - 2, c + 2), (c + 2, c + 2)): R.hang(x, 14, z, 14 - (fy + 10), None)
    for sx, sz in ((1, 1), (1, -1), (-1, 1), (-1, -1)):                                         # four raised hearths, stairs up from the floor
        x0, z0 = (2 if sx > 0 else 30), (2 if sz > 0 else 30)
        for x in range(x0, x0 + 7):
            for z in range(z0, z0 + 7):
                for y in range(fy + 1, fy + 3): R.mix(x, y, z, BRICK)
                R.set(x, fy + 3, z, "polished_deepslate")
        ex = x0 + 3; ez = z0 + 7 if sz > 0 else z0 - 1
        for k in range(3):                                                                      # a stair of three running out from the hearth
            zz = (ez + 2 - k) if sz > 0 else (ez - 2 + k)
            R.stairs(ex, fy + 1 + k, zz, "north" if sz > 0 else "south")
            for y in range(fy + 1, fy + 1 + k): R.mix(ex, y, zz, BRICK)
        for x in range(x0, x0 + 7):
            for z in (z0, z0 + 6): R.set(x, fy + 4, z, G + "reinforced_polished_deepslate_wall")
        for z in range(z0, z0 + 7):
            for x in (x0, x0 + 6): R.set(x, fy + 4, z, G + "reinforced_polished_deepslate_wall")
        R.set(ex, fy + 4, z0 + 6 if sz > 0 else z0, "air")
        R.set(x0 + 3, fy + 4, z0 + 3, "blast_furnace", facing="south" if sz > 0 else "north", lit="true")
        R.set(x0 + 3, fy + 5, z0 + 3, G + "reinforced_deepslate_pillar", axis="y")
        R.marker(x0 + 1, fy + 4, z0 + 3, "wight"); R.marker(x0 + 5, fy + 4, z0 + 3, "brave")
    for k in range(3, 36, 4):                                                                   # pilasters and lamps on the walls, lamps in the vault
        for y in range(fy + 1, 15):
            for (x, z) in ((1, k), (37, k), (k, 1), (k, 37)): R.set(x, y, z, G + "reinforced_deepslate_pillar", axis="y")
        for (x, z) in ((1, k), (37, k), (k, 1), (k, 37)): R.set(x, fy + 4, z, G + "soul_lamp")
    for (x, z) in ((7, c), (31, c), (c, 7), (c, 31)): R.set(x, 15, z, G + "soul_lamp")
    for (x, z) in ((10, 10), (28, 10), (10, 28), (28, 28)): R.hang(x, 15, z, 3)
    R.marker(c - 6, fy + 1, c, "slated"); R.marker(c + 6, fy + 1, c, "slated"); R.marker(c, fy + 1, c - 6, "haunter")
    for f in ("north", "south", "west", "east"): R.door(f, c, fy)
    R.write("crucible")


def prison():
    """The Cell Block: two rows of barred cells along a hall, some doors torn open, a grated gallery all round above them, stairs at both ends."""
    R = Room(33, 16, 43, 2); R.shell(); fy = 2; c = 16
    R.carve(1, fy + 1, 1, 31, 13, 41)
    R.floor(1, 1, 31, 41, fy)
    for z in range(1, 42): R.set(c, fy, z, "polished_deepslate"); R.set(c - 1, fy, z, TRIM); R.set(c + 1, fy, z, TRIM)
    cells = []
    for side in (-1, 1):                                                                        # cells: 5 deep, 5 wide, barred fronts
        xw = 1 if side < 0 else 26                                                              # the cell's outer x range
        for i in range(6):
            z0 = 6 + i * 5
            for y in range(fy + 1, fy + 6):                                                     # side walls between cells
                for x in range(xw, xw + 6): R.mix(x, y, z0, BRICK)
            front = xw + 5 if side < 0 else xw
            broken = R.r.random() < 0.35
            for z in range(z0 + 1, z0 + 5):
                for y in range(fy + 1, fy + 5):
                    if not broken or y > fy + 2 + R.r.randint(0, 1) or z in (z0 + 1, z0 + 4): R.set(front, y, z, G + "reinforced_bars")
                R.set(front, fy + 5, z, TRIM)
            R.set(xw + (1 if side < 0 else 4), fy + 1, z0 + 2, "chain", axis="x")
            if R.r.random() < 0.5: R.set(xw + (2 if side < 0 else 3), fy + 1, z0 + 3, "cobweb")
            R.sculk(xw + 3, fy, z0 + 2, 2, 0.4)
            cells.append((xw + (2 if side < 0 else 3), z0 + 2, broken))
        for y in range(fy + 1, fy + 6):
            for x in range(xw, xw + 6): R.mix(x, y, 36, BRICK)
    for (x, z, broken) in cells:
        if broken: R.marker(x, fy + 1, z, R.r.choice(["slated", "slated", "haunter"]))
    gy = fy + 6                                                                                 # the gallery: grates over the cells, a rail on the hall side
    for z in range(1, 42):
        for x in list(range(1, 7)) + list(range(26, 32)): R.set(x, gy, z, G + "reinforced_grate")
        R.set(7, gy + 1, z, G + "reinforced_polished_deepslate_wall"); R.set(25, gy + 1, z, G + "reinforced_polished_deepslate_wall")
    for x in range(1, 32):
        for z in list(range(1, 6)) + list(range(37, 42)): R.set(x, gy, z, G + "reinforced_grate")
    for x in range(7, 26):
        R.set(x, gy + 1, 6, G + "reinforced_polished_deepslate_wall"); R.set(x, gy + 1, 36, G + "reinforced_polished_deepslate_wall")
    for x in range(c - 1, c + 2):                                                               # gaps over the doorways
        for z in (1, 2, 3, 39, 40, 41): R.set(x, gy, z, "air"); R.set(x, gy + 1, z, "air")
    for k in range(6):                                                                          # stairs up at the north end, both sides
        for x in (8, 9):
            R.stairs(x, fy + 1 + k, 12 - k, "north")
            for y in range(fy + 1, fy + 1 + k): R.mix(x, y, 12 - k, BRICK)
        for x in (23, 24):
            R.stairs(x, fy + 1 + k, 30 + k, "south")
            for y in range(fy + 1, fy + 1 + k): R.mix(x, y, 30 + k, BRICK)
    for x in (8, 9): R.set(x, gy, 6, G + "reinforced_grate"); R.set(x, gy + 1, 6, "air")
    for x in (23, 24): R.set(x, gy, 36, G + "reinforced_grate"); R.set(x, gy + 1, 36, "air")
    for z in range(4, 40, 6): R.hang(c, 13, z, 4)
    for z in range(7, 40, 12): R.set(c, 13, z, G + "soul_lamp")
    R.marker(4, gy + 1, 20, "wight"); R.marker(28, gy + 1, 24, "wight"); R.marker(c, fy + 1, 20, "brave")
    R.door("north", c, fy); R.door("south", c, fy)
    R.write("prison_block")


def cistern():
    """The Cistern: a round shaft of water with a ramp spiralling up its wall; a doorway at the bottom and one at the top, so it joins two levels."""
    R = Room(33, 28, 33, 3); R.shell(); c = 16; rad = 14.6
    for x in range(33):
        for z in range(33):
            d = math.hypot(x - c, z - c)
            if d < rad:
                for y in range(1, 27): R.air(x, y, z)
                R.set(x, 0, z, "deepslate_tiles")
                if d < rad - 4:
                    for y in (1, 2): R.set(x, y, z, "water")
                    R.set(x, 0, z, "sculk" if R.r.random() < 0.15 else "deepslate_tiles")
    for x in range(33):                                                                         # the bottom ring: a walk round the water
        for z in range(33):
            d = math.hypot(x - c, z - c)
            if rad - 4 <= d < rad: R.set(x, 1, z, "polished_deepslate"); R.set(x, 2, z, "air")
    for a in range(0, 360, 45):                                                                 # pillars standing in the water
        x, z = c + round(7 * math.cos(math.radians(a))), c + round(7 * math.sin(math.radians(a)))
        R.pillar(x, z, 1, 26)
        R.set(x, 12, z, G + "soul_lamp"); R.set(x, 20, z, G + "soul_lamp")
    top = 17                                                                                    # the ramp: from the bottom ring (y 1) up to the top door (y 17)
    steps = 200
    for i in range(steps + 1):
        a = math.radians(-320 + i * 1.6)                                                      # a turn and a bit, ending east at the upper door
        h = 1 + i * (top - 1) / steps
        y = int(h); half = h - y >= 0.5
        for w in (0, 1, 2):
            rr = rad - 1.0 - w
            x, z = c + round(rr * math.cos(a)), c + round(rr * math.sin(a))
            R.set(x, y, z, "polished_deepslate")
            if half: R.set(x, y + 1, z, "polished_deepslate_slab", type="bottom")
            else: R.air(x, y + 1, z)
            R.air(x, y + 2, z); R.air(x, y + 3, z); R.air(x, y + 4, z)
        rr = rad - 3.6
        x, z = c + round(rr * math.cos(a)), c + round(rr * math.sin(a))
        if i % 3 == 0 and R.get(x, y + 1, z) == "minecraft:air" and R.get(x, y, z) == "minecraft:air": R.set(x, y + 1, z, G + "reinforced_deepslate_tile_wall")
    for x in range(33):                                                                         # the top landing by the upper door
        for z in range(33):
            if math.hypot(x - c, z - c) < rad and x >= 27: R.set(x, top, z, "polished_deepslate")
    for k in range(4): R.hang(c + R.r.randint(-3, 3), 26, c + R.r.randint(-3, 3), 6 + k * 2)
    R.marker(c, 3, c - 9, "grimoray"); R.marker(c + 9, 10, c, "grimoray"); R.marker(c - 9, 2, c, "slated"); R.marker(c, 2, c + 10, "wight")
    R.door("west", c, 1); R.door("east", c, top)
    R.write("cistern")


def gallery():
    """The Sentinel Gallery: a long hall of alcoves, each with a dormant figure on a plinth under a lamp; a carpet up the middle to a raised dais."""
    R = Room(27, 17, 47, 4); R.shell(); fy = 1; c = 13
    R.carve(1, fy + 1, 1, 25, 14, 45)
    R.floor(1, 1, 25, 45, fy, "checker")
    for z in range(2, 45): R.set(c, fy + 1, z, "gray_carpet"); R.set(c - 1, fy + 1, z, "gray_carpet") if z % 2 else None
    for x in range(1, 26):                                                                      # a barrel vault of stairs
        for y in range(11, 15):
            for z in range(1, 46):
                d = abs(x - c)
                lim = 14 - max(0, (d - 7))
                if y > lim: R.mix(x, y, z, BRICK)
    for z in range(1, 46, 4):                                                                   # ribs across the vault
        for x in range(1, 26):
            for y in range(10, 15):
                if R.get(x, y, z) == "minecraft:air" and (R.get(x, y + 1, z) != "minecraft:air" or y == 14): R.set(x, y, z, TRIM); break
    for side in (1, 25):                                                                        # alcoves: recesses two deep with a plinth and a figure
        inner = 3 if side == 1 else 23
        for z0 in range(5, 42, 6):
            if z0 == 23: continue                                                               # the side doorways
            for z in range(z0, z0 + 3):
                for y in range(fy + 1, fy + 8): R.mix(side, y, z, BRICK)
            for z in (z0 - 1, z0 + 3):
                for y in range(fy + 1, fy + 9):
                    R.set(inner, y, z, G + "reinforced_deepslate_pillar", axis="y")
                    R.set(2 if side == 1 else 24, y, z, G + "reinforced_deepslate_pillar", axis="y")
            for z in range(z0 - 1, z0 + 4): R.set(inner, fy + 8, z, TRIM); R.set(2 if side == 1 else 24, fy + 8, z, TRIM)
            px = 2 if side == 1 else 24
            R.set(px, fy + 1, z0 + 1, "chiseled_deepslate")
            if R.r.random() < 0.5: R.marker(px, fy + 2, z0 + 1, "sentinel" if R.r.random() < 0.25 else "slated")
            else:
                R.set(px, fy + 2, z0 + 1, G + "deepslate_pillar", axis="y"); R.set(px, fy + 3, z0 + 1, "chiseled_deepslate")
            R.set(side, fy + 6, z0 + 1, G + "soul_lamp")
    for x in range(c - 4, c + 5):                                                               # the dais at the south end
        for z in range(37, 45):
            R.set(x, fy + 1, z, "polished_deepslate")
            if c - 2 <= x <= c + 2 and z >= 40: R.set(x, fy + 2, z, TRIM)
    for x in range(c - 4, c + 5): R.stairs(x, fy + 1, 36, "south", name="polished_deepslate_stairs")
    for x in (c - 2, c + 2): R.stairs(x, fy + 2, 39, "south", name=G + "reinforced_polished_deepslate_stairs")
    R.set(c, fy + 3, 43, G + "deepslate_pillar", axis="y"); R.set(c, fy + 4, 43, G + "deepslate_pillar", axis="y"); R.set(c, fy + 5, 43, "soul_lantern")
    R.marker(c, fy + 3, 41, "brave")
    for z in range(4, 44, 8): R.hang(c, 13, z, 3)
    R.door("north", c, fy); R.door("west", 24, fy); R.door("east", 24, fy)
    R.write("sentinel_gallery")


def vault():
    """The Echo Vault: a treasure room. A ring of steps up to a dais, sculk creeping over everything, lamps in niches round the wall."""
    R = Room(27, 15, 27, 5); R.shell(); fy = 1; c = 13
    for x in range(27):
        for z in range(27):
            d = math.hypot(x - c, z - c)
            if d < 12.4:
                for y in range(fy + 1, 13 - int(max(0, d - 7) * 0.6)): R.air(x, y, z)
                R.mix(x, fy, z, TILE)
                if d < 3.6: R.set(x, fy + 2, z, TRIM)
                if d < 5.6: R.set(x, fy + 1, z, "polished_deepslate")
                elif d < 6.6: R.set(x, fy + 1, z, "polished_deepslate_slab", type="bottom")
    for a in range(0, 360, 30):                                                                 # niches round the wall
        x, z = c + round(12.2 * math.cos(math.radians(a))), c + round(12.2 * math.sin(math.radians(a)))
        R.air(x, fy + 2, z); R.air(x, fy + 3, z); R.set(x, fy + 2, z, "soul_lantern"); R.set(x, fy + 4, z, G + "soul_lamp")
    for a in range(45, 360, 90):
        x, z = c + round(5 * math.cos(math.radians(a))), c + round(5 * math.sin(math.radians(a)))
        R.pillar(x, z, fy + 2, 11)
    R.set(c, fy + 3, c, "chiseled_deepslate"); R.set(c, fy + 4, c, "soul_lantern")
    R.sculk(c, fy + 1, c, 9, 0.5); R.sculk(c + 6, fy, c - 5, 4, 0.6)
    R.hang(c, 12, c, 4, None)
    R.door("north", c, fy)
    R.write("echo_vault")


def bridge():
    """The Broken Bridge: a chasm with no floor, crossed by a bridge with gaps to jump, ledges along the walls, pillars rising out of the dark."""
    R = Room(43, 30, 27, 6); R.shell(); fy = 16; c = 13
    R.carve(1, 0, 1, 41, 27, 25)
    for x in range(1, 42):
        for z in range(1, 26): R.set(x, 0, z, "air")
    for x in range(0, 43):                                                                      # the bridge: three wide, broken in two places
        gap = 13 <= x <= 14 or 27 <= x <= 29
        for w in (-1, 0, 1):
            if not gap:
                R.set(x, fy, c + w, "polished_deepslate" if w == 0 else G + "reinforced_deepslate_tiles")
                R.set(x, fy - 1, c + w, "deepslate_tile_slab", type="top")
        if not gap and x % 2 == 0:
            R.set(x, fy + 1, c - 2, G + "reinforced_deepslate_tile_wall"); R.set(x, fy + 1, c + 2, G + "reinforced_deepslate_tile_wall")
        if not gap: R.set(x, fy, c - 2, TRIM); R.set(x, fy, c + 2, TRIM)
    for x in (12, 15, 26, 30):                                                                  # the broken ends crumble
        R.set(x, fy, c + R.r.choice([-1, 1]), "cracked_deepslate_tiles")
    for (x0, z0) in ((7, 4), (21, 21), (35, 5), (20, 4)):                                       # pillars from the dark; their tops are perches
        R.pillar(x0, z0, 1, fy - 2 + R.r.randint(0, 3), w=2)
    for z in (1, 2, 24, 25):                                                                    # ledges along the long walls, a step below the bridge
        for x in range(4, 39): R.set(x, fy - 2, z, "polished_deepslate")
    for x in range(1, 4):
        for z in range(1, 26): R.set(x, fy, z, "polished_deepslate")
    for x in range(39, 42):
        for z in range(1, 26): R.set(x, fy, z, "polished_deepslate")
    for z in (1, 2, 24, 25):
        R.stairs(4, fy - 1, z, "west"); R.stairs(38, fy - 1, z, "east")
    for x in range(3, 42, 6): R.hang(x, 26, c, 4 + (x % 3))
    for x in range(2, 42, 5):
        for z in (1, 25): R.set(x, fy + 4, z, G + "soul_lamp")
    R.marker(7, fy + 2, 5, "wight"); R.marker(35, fy + 2, 6, "wight"); R.marker(21, fy + 1, c, "brave"); R.marker(33, fy + 1, c, "slated"); R.marker(22, fy + 3, 22, "grimoray")
    R.door("west", c, fy); R.door("east", c, fy)
    R.write("broken_bridge")


# ---- the second set: rooms that fight back (memory/delve/RoomEvents) ------------------------------
LM = "legendary_monsters:"
HB = "hadean_breathe:"


def spikes(R, x, fy, z, every, phase, length=16, big=False):
    """A Legendary Monsters spike trap standing on the floor at {fy}, its pulse cell under it: up for {length} ticks every {every}."""
    if big:
        R.set(x, fy + 1, z, LM + "big_spike_trap_block", half="lower", powered="false")
        R.set(x, fy + 2, z, LM + "big_spike_trap_block", half="upper", powered="false")
    else: R.set(x, fy + 1, z, LM + "small_spike_trap_block", powered="false")
    R.pulse(x, fy, z, every, phase, length, base=R.get(x, fy, z))


def flame(R, x, fy, z, every, phase):
    """A Hadean Breathe flame trap set in the floor: it breathes a pillar of fire when stepped on, and every {every} ticks while the room is fought."""
    R.set(x, fy, z, HB + "shooting_flame_trap", facing="north", triggered="false")
    R.pulse(x, fy - 1, z, every, phase, 4, base=R.get(x, fy - 1, z) if R.get(x, fy - 1, z) != "minecraft:air" else "deepslate_bricks")


def press():
    """The Press: a long hall whose floor is ranked spike traps; they rise strip after strip down its length, a wave you time your way through. Raised
    alcoves on the west wall and a gallery on the east are the only still ground; the wights shoot down from it."""
    R = Room(23, 15, 47, 7); R.shell(); fy = 2; c = 11
    R.carve(1, fy + 1, 1, 21, 12, 45)
    R.floor(1, 1, 21, 45, fy)
    for z in range(1, 46):                                                                      # the lane: tiles set in trim
        R.set(5, fy, z, TRIM); R.set(17, fy, z, TRIM)
    for k, z in enumerate(range(6, 41, 3)):                                                     # twelve strips, the wave running north to south
        for x in range(6, 17):
            spikes(R, x, fy, z, 80, (80 - k * 6) % 80, 18)
    for z0 in (7, 19, 31):                                                                      # west alcoves: two up, a lamp, a perch
        for x in range(1, 5):
            for z in range(z0, z0 + 5):
                for y in range(fy + 1, fy + 3): R.mix(x, y, z, BRICK)
                R.set(x, fy + 2, z, "polished_deepslate")
        R.stairs(4, fy + 1, z0 + 2, "west")
        R.set(1, fy + 6, z0 + 2, G + "soul_lamp")
        for y in range(fy + 3, fy + 8): R.set(1, y, z0, G + "reinforced_deepslate_pillar", axis="y"); R.set(1, y, z0 + 4, G + "reinforced_deepslate_pillar", axis="y")
    R.marker(2, fy + 3, 21, "brave")
    gy = fy + 5                                                                                 # the east gallery
    for z in range(13, 46):
        for x in range(18, 22): R.set(x, gy, z, G + "reinforced_grate")
        R.set(17, gy + 1, z, G + "reinforced_polished_deepslate_wall")
        if z % 4 == 1:
            for y in range(fy + 1, gy): R.set(18, y, z, G + "deepslate_pillar", axis="y")
    for k in range(5):                                                                          # stairs up to it from the north end
        for x in (19, 20):
            R.stairs(x, fy + 1 + k, 12 - k + 4, "north")
            for y in range(fy + 1, fy + 1 + k): R.mix(x, y, 16 - k, BRICK)
    for x in (19, 20): R.set(x, gy, 12, G + "reinforced_grate")
    R.set(17, gy + 1, 13, "air"); R.set(17, gy + 1, 14, "air")
    R.marker(20, gy + 1, 26, "wight"); R.marker(20, gy + 1, 38, "wight")
    for z in range(4, 44, 5): R.hang(c + (2 if z % 2 else -2), 12, z, 3)
    for z in range(2, 45, 7): R.set(c, 12, z, G + "soul_lamp")
    for x in range(c - 3, c + 4):                                                               # the south dais, a broken figure on it
        for z in range(42, 46): R.set(x, fy + 1, z, "polished_deepslate")
    R.set(c, fy + 2, 44, "chiseled_deepslate"); R.set(c, fy + 3, 44, G + "deepslate_pillar", axis="y"); R.set(c + 1, fy + 2, 43, "cracked_deepslate_bricks")
    R.sculk(c, fy + 1, 44, 4, 0.5)
    R.marker(c, fy + 2, 42, "slated"); R.marker(8, fy + 1, 3, "slated"); R.marker(14, fy + 1, 22, "haunter")
    R.door("north", c, fy); R.door("south", 8, fy); R.door("east", 36, gy)
    R.write("the_press")


def nave():
    """The Sunken Nave: a hall laid over an undercroft. Its south-east corner has already fallen in, a slope of rubble down into the dark; on the
    second wave the middle of the floor goes too. The undercroft is wet, its way out is the rubble."""
    R = Room(41, 26, 31, 8); R.shell(); fy = 10; lo = 2
    R.carve(1, lo + 1, 1, 39, 23, 29)
    R.floor(1, 1, 39, 29, lo)
    for x in range(1, 40):                                                                      # the nave floor: a slab over the undercroft
        for z in range(1, 30): R.mix(x, fy, z, TILE)
    for x in range(1, 40):                                                                      # the fallen corner
        for z in range(1, 30):
            d = math.hypot(x - 39, z - 29) + R.r.uniform(-2, 2)
            if d < 17: R.air(x, fy, z)
            if 13 < d < 19 and R.r.random() < 0.4: R.set(x, fy, z, "cracked_deepslate_tiles")
    for i in range(0, 9):                                                                       # a slope of rubble from the undercroft up to the hole's lip
        x0 = 24 + i; h = lo + 1 + i
        for z in range(18, 27):
            for y in range(lo + 1, h + 1):
                if R.get(x0, y, z) == "minecraft:air": R.mix(x0, y, z, [("cobbled_deepslate", 5), ("deepslate", 3), ("deepslate_bricks", 2), ("gravel", 1)])
            if R.r.random() < 0.3: R.set(x0, h + 1, z, "cobbled_deepslate_slab", type="bottom")
    for (x, z) in ((8, 8), (8, 22), (20, 8), (20, 22), (32, 8)):                                 # columns through both levels; the ones in the fall are broken
        R.pillar(x, z, lo + 1, 23, w=2)
    for (x, z, h) in ((32, 22, 14), (27, 27, 8)):
        R.pillar(x, z, lo + 1, h, w=2, cap=False)
        R.set(x + 1, h + 1, z, "cobbled_deepslate_wall")
    for x in range(1, 40):                                                                      # the undercroft floods where it is lowest
        for z in range(1, 30):
            if math.hypot(x - 30, z - 23) < 6 and R.get(x, lo + 1, z) == "minecraft:air": R.set(x, lo + 1, z, "water")
    for (x, z) in ((5, 5), (14, 26), (18, 16), (10, 14), (25, 6)):
        R.set(x, lo + 1, z, "dungeonnowloading:spikes")
    R.sculk(16, lo, 12, 6, 0.5); R.sculk(30, lo, 23, 5, 0.6)
    for x in range(3, 38, 6):                                                                   # glow on the undercroft ceiling (under the slab)
        for z in range(3, 28, 6):
            if R.get(x, fy, z) != "minecraft:air": R.set(x, fy - 1, z, "glow_lichen", up="true")
    R.event(16, fy, 14, "crumble r=5 depth=1 at=2", R.get(16, fy, 14))
    for x in range(4, 30, 5):                                                                   # pews on what is left
        for z in (5, 6, 24):
            if R.get(x, fy, z) != "minecraft:air": R.stairs(x, fy + 1, z, "south"); R.stairs(x + 1, fy + 1, z, "south")
    for z in range(4, 28, 6): R.hang(14, 23, z, 5 + z % 3)
    for (x, z) in ((5, 2), (15, 2), (25, 2), (2, 15)): R.set(x, fy + 6, z, G + "soul_lamp")
    R.set(1, fy + 5, 9, G + "soul_lamp"); R.set(39, lo + 5, 12, G + "soul_lamp")
    R.set(4, fy + 1, 15, "lectern", facing="east"); R.set(4, fy + 1, 13, "candle", candles="3", lit="true"); R.set(4, fy + 1, 17, "candle", candles="2", lit="true")
    R.marker(10, fy + 1, 20, "slated"); R.marker(18, fy + 1, 4, "wight"); R.marker(12, lo + 1, 24, "slated"); R.marker(34, lo + 1, 14, "haunter"); R.marker(22, fy + 1, 10, "brave")
    R.door("west", 15, fy); R.door("north", 20, fy); R.door("east", 8, lo)
    R.write("sunken_nave")


def foundry():
    """The Foundry: a sunken casting floor under a web of grated catwalks. Once the doors bar the furnaces are let go: the floor fills with lava, a layer
    at a time, until only the walks are left."""
    R = Room(39, 18, 33, 9); R.shell(); fy = 5; lo = 2
    R.carve(1, lo + 1, 1, 37, 15, 31)
    R.floor(1, 1, 37, 31, lo, "polished_deepslate")
    for x in range(1, 38):
        for z in range(1, 32):
            if R.r.random() < 0.08: R.set(x, lo, z, "magma_block")
    walks = []                                                                                  # catwalks: a ring, a spine and a dog-leg
    for x in range(1, 38):
        for z in range(1, 32):
            if x <= 2 or x >= 36 or z <= 2 or z >= 30: walks.append((x, z))
    for z in range(3, 30):
        for x in (12, 13): walks.append((x, z))
    for x in range(14, 27):
        for z in (8, 9): walks.append((x, z))
    for i in range(10):
        for w in range(2): walks.append((26 + i // 2 + w, 9 + i))
    for x in range(26, 36):
        for z in (19, 20): walks.append((x, z))
    for (x, z) in walks: R.set(x, fy, z, G + "reinforced_grate")
    for (x, z) in walks:                                                                        # rails where a walk has open air beside it
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (x + dx, z + dz) not in walks and 1 <= x + dx <= 37 and 1 <= z + dz <= 31 and (x * 7 + z * 3) % 3 == 0:
                R.set(x, fy + 1, z, G + "reinforced_polished_deepslate_wall"); break
    for x in range(17, 24):                                                                     # the furnace island
        for z in range(17, 24):
            for y in range(lo + 1, fy + 1): R.mix(x, y, z, BRICK)
            R.set(x, fy, z, "polished_deepslate")
    for (x, z, f) in ((18, 18, "south"), (22, 18, "south"), (18, 22, "north"), (22, 22, "north")):
        R.set(x, fy + 1, z, "blast_furnace", facing=f, lit="true"); R.set(x, fy + 2, z, G + "reinforced_deepslate_pillar", axis="y")
    R.set(20, fy + 1, 20, "lava_cauldron")
    for k in range(4): R.stairs(17 - 1 - k, fy - k, 20, "east"); R.set(16 - k, fy - k - 1, 20, "deepslate_bricks")
    for x in range(18, 23):                                                                     # a crane over it with a cage on chains
        R.set(x, 14, 20, TRIM)
    for y in range(9, 14): R.set(20, y, 20, G + "reinforced_chain", axis="y")
    for x in range(19, 22):
        for z in range(19, 22):
            R.set(x, 8, z, TRIM)
            if x != 20 or z != 20:
                for y in (6, 7): R.set(x, y, z, G + "reinforced_bars")
    R.set(20, 7, 20, "soul_lantern")
    for (x, z) in ((6, 6), (30, 26), (8, 26), (31, 5)):                                          # hearths on the walk ring, campfires smoking
        R.set(x, fy + 1, z, "campfire", lit="true", signal_fire="true")
    for k in range(3, 37, 5):
        for (x, z) in ((k, 1), (k, 31)): R.set(x, fy + 4, z, G + "soul_lamp")
    for z in (8, 24): R.set(1, fy + 4, z, G + "soul_lamp"); R.set(37, fy + 4, z, G + "soul_lamp")
    R.event(19, lo + 1, 16, "rise fluid=lava h=2 r=24 every=220 from=1")
    R.marker(13, fy + 1, 16, "slated"); R.marker(20, fy + 1, 9, "slated"); R.marker(30, lo + 1, 6, "brave"); R.marker(33, fy + 1, 20, "wight")
    R.marker(6, lo + 1, 24, "slated"); R.marker(20, fy + 1, 30, "wight")
    R.door("west", 8, fy); R.door("north", 28, fy); R.door("south", 10, fy)
    R.write("foundry")


def choir():
    """The Hollow Choir: a chapel the sculk has taken. Pews, a pipe organ of bars and chains up the west wall, an apse round a catalyst. On the second
    wave the candles and lamps die and only stutter back."""
    R = Room(29, 22, 41, 10); R.shell(); fy = 1; c = 14
    R.carve(1, fy + 1, 1, 27, 19, 39)
    R.floor(1, 1, 27, 39, fy, "checker")
    for x in range(1, 28):                                                                      # a pointed vault
        for z in range(1, 40):
            d = abs(x - c)
            for y in range(13, 20):
                if y - 13 > 6 - d * 0.55: R.mix(x, y, z, BRICK)
    for x in range(1, 8):                                                                       # west chapels walled off, east open into the transept
        for z in range(2, 30):
            if z % 7 in (0, 1):
                for y in range(fy + 1, fy + 9): R.mix(x, y, z, BRICK)
    for z in range(1, 30):
        for x in (1, 2):
            for y in range(fy + 1, fy + 3): R.mix(x, y, z, BRICK)
    for z in range(4, 28, 3):                                                                   # pews either side of the aisle
        for x in list(range(8, 13)) + list(range(16, 22)):
            if R.r.random() < 0.88: R.stairs(x, fy + 1, z, "south", name="polished_deepslate_stairs")
    for x in range(3, 26):                                                                      # the apse: steps up to the catalyst
        for z in range(30, 40):
            d = math.hypot(x - c, z - 30)
            if d < 11.5:
                if d < 9: R.set(x, fy + 1, z, "polished_deepslate")
                if d < 6: R.set(x, fy + 2, z, TRIM)
            else:
                for y in range(fy + 1, 19): R.mix(x, y, z, BRICK)
    R.set(c, fy + 3, 32, "sculk_catalyst"); R.set(c - 3, fy + 3, 31, "sculk_shrieker", can_summon="false", shrieking="false"); R.set(c + 3, fy + 3, 31, "sculk_shrieker", can_summon="false", shrieking="false")
    for dx in (-5, -2, 2, 5): R.set(c + dx, fy + 2, 36, "candle", candles=str(1 + abs(dx) % 4), lit="true")
    for k, x in enumerate(range(3, 8)):                                                         # the organ, pipes stepping up to the vault
        for z in range(9, 14):
            h = 7 + (k * 3 + z) % 6
            for y in range(fy + 1, fy + 1 + h): R.set(x, y, z, G + "reinforced_bars" if (x + z) % 2 else G + "reinforced_chain", axis="y")
            R.set(x, fy + 1 + h, z, "soul_lantern")
    for x in range(3, 8):
        for z in range(14, 16): R.set(x, fy + 1, z, "polished_deepslate_stairs", facing="west")
    for z in range(4, 30, 6): R.hang(c, 19, z, 6)
    for z in range(3, 28, 7):
        for x in (8, 22): R.set(x, fy + 1, z, "candle", candles="4", lit="true")
    for z in (10, 20): R.set(27, fy + 6, z, G + "soul_lamp")
    R.sculk(c, fy, 33, 9, 0.6); R.sculk(20, fy, 14, 6, 0.4); R.sculk(5, fy, 24, 4, 0.5)
    R.event(c, fy, 2, "lights at=2 flicker=true", "deepslate_tiles")
    R.marker(c, fy + 1, 20, "slated"); R.marker(10, fy + 1, 26, "haunter"); R.marker(20, fy + 1, 8, "slated"); R.marker(c, fy + 3, 34, "brave")
    R.marker(4, fy + 1, 5, "slated"); R.marker(22, fy + 1, 28, "grimoray")
    R.door("north", c, fy); R.door("east", 22, fy); R.door("west", 26, fy)
    R.write("hollow_choir")


def spear_gallery():
    """The Spear Gallery: an L of two halls. The first breathes fire from its floor in alternating ranks; the second is set with tall spikes and raked by
    arrows from the south wall. A watch platform in the corner is the one safe place, and it is not big."""
    R = Room(37, 15, 37, 11); R.shell(); fy = 2
    R.carve(1, fy + 1, 1, 12, 12, 35); R.carve(1, fy + 1, 24, 35, 12, 35)
    R.floor(1, 1, 12, 35, fy); R.floor(1, 24, 35, 35, fy)
    for i, z in enumerate(range(4, 22, 2)):                                                     # the fire ranks: odd and even rows take turns
        for x in range(3, 11, 2): flame(R, x + (i % 2), fy, z, 70, 0 if i % 2 else 35)
    for x in range(14, 34, 3):                                                                  # tall spikes in the second hall
        for z in (27, 31):
            spikes(R, x + (z == 31), fy, z, 90, (x * 7) % 90, 24, big=True)
    for x in range(15, 35, 4):                                                                  # arrows from the south wall: the wall is thick there
        R.dispenser(x, fy + 2, 35, "north")
        R.pulse(x, fy + 2, 36, 50, (x * 11) % 50, 4, base="deepslate_bricks")
    for x in range(1, 8):                                                                       # the watch platform in the corner
        for z in range(28, 36):
            for y in range(fy + 1, fy + 4): R.mix(x, y, z, BRICK)
            R.set(x, fy + 4, z, "polished_deepslate")
        R.set(x, fy + 5, 28, G + "reinforced_polished_deepslate_wall")
    for k in range(3):
        R.stairs(10 - k, fy + 1 + k, 33, "west")
        for y in range(fy + 1, fy + 1 + k): R.mix(10 - k, y, 33, BRICK)
    R.marker(4, fy + 5, 32, "wight")
    for z in range(3, 24, 5): R.set(1, fy + 5, z, G + "soul_lamp"); R.set(12, fy + 5, z, G + "soul_lamp")
    for x in range(14, 35, 5): R.hang(x, 12, 29, 3)
    for z in range(4, 22, 4): R.set(6, 12, z, "redstone_lamp", lit="false")
    for (x, z) in ((3, 2), (10, 2), (34, 25), (34, 34)): R.set(x, fy + 1, z, "red_candle", candles="4", lit="true")
    R.marker(6, fy + 1, 12, "slated"); R.marker(20, fy + 1, 29, "slated"); R.marker(30, fy + 1, 26, "brave"); R.marker(26, fy + 1, 33, "slated")
    R.door("north", 6, fy); R.door("east", 30, fy); R.door("west", 26, fy)
    R.write("spear_gallery")


def orrery():
    """The Orrery: a round domed hall with a model of the heavens hung in it. A balcony runs round under the dome; one stair climbs to it, and three
    pairs of Archaion's pads, a colour each, carry you up and down."""
    R = Room(35, 26, 35, 12); R.shell(); fy = 1; c = 17; rad = 16.4; by = fy + 8
    for x in range(35):
        for z in range(35):
            d = math.hypot(x - c, z - c)
            if d < rad:
                top = 24 - int(max(0, d - 6) ** 1.25 * 0.55)
                for y in range(fy + 1, max(fy + 4, top)): R.air(x, y, z)
                R.set(x, fy, z, "polished_deepslate" if int(d) % 4 else "chiseled_deepslate")
                if 12 <= d: R.set(x, by, z, "polished_deepslate")
                if 12 <= d < 12.9: R.set(x, by + 1, z, G + "reinforced_polished_deepslate_wall")
    for a in range(0, 360, 30):                                                                 # pillars under the balcony
        x, z = c + round(14.2 * math.cos(math.radians(a))), c + round(14.2 * math.sin(math.radians(a)))
        for y in range(fy + 1, by): R.set(x, y, z, G + "reinforced_deepslate_pillar", axis="y")
        R.set(x, by - 1, z, G + "soul_lamp")
    for i in range(12):                                                                         # one stair, against the wall
        a = math.radians(300 + i * 6); x, z = c + round(14.3 * math.cos(a)), c + round(14.3 * math.sin(a))
        for w in (0, 1):
            xx, zz = c + round((14.3 - w) * math.cos(a)), c + round((14.3 - w) * math.sin(a))
            for y in range(fy + 1, fy + 1 + min(8, i * 8 // 11)): R.mix(xx, y, zz, BRICK)
            if i * 8 // 11 < 8: R.set(xx, fy + 1 + i * 8 // 11, zz, "polished_deepslate_slab", type="bottom")
    for (a, col) in ((20, "cyan"), (140, "purple"), (250, "blue")):                            # the pads
        R.teleporter(c + round(9 * math.cos(math.radians(a))), fy, c + round(9 * math.sin(math.radians(a))), col)
        R.teleporter(c + round(14 * math.cos(math.radians(a + 8))), by, c + round(14 * math.sin(math.radians(a + 8))), col)
    R.pillar(c, c, fy + 1, 23)                                                                   # the orrery: rings round a spindle, worlds on chains
    for (y, rr) in ((fy + 7, 4), (fy + 12, 6.5), (fy + 16, 3)):
        for t in range(0, 360, 6):
            x, z = c + round(rr * math.cos(math.radians(t))), c + round(rr * math.sin(math.radians(t)))
            R.set(x, y + (1 if 90 < t < 270 and rr > 5 else 0), z, G + "reinforced_polished_deepslate_slab", type="bottom")
    for (rr, t, y) in ((4, 30, fy + 8), (6.5, 200, fy + 13), (3, 120, fy + 17), (6.5, 300, fy + 13)):
        x, z = c + round(rr * math.cos(math.radians(t))), c + round(rr * math.sin(math.radians(t)))
        R.set(x, y, z, "end_rod", facing="up"); R.set(x, y + 1, z, "sea_lantern")
    R.set(c, 23, c, "sea_lantern")
    R.sculk(c + 7, fy, c - 6, 4, 0.5)
    R.event(c - 14, by, c, "crumble r=2 depth=1 at=3", "polished_deepslate")
    R.marker(c + 5, fy + 1, c, "slated"); R.marker(c - 5, fy + 1, c + 3, "slated"); R.marker(c, by + 1, c + 14, "wight"); R.marker(c + 13, by + 1, c - 5, "wight")
    R.marker(c, fy + 1, c - 7, "haunter"); R.marker(c - 4, fy + 6, c - 4, "grimoray")
    R.door("west", c, fy); R.door("north", c, fy); R.door("east", c, by)
    R.write("orrery")


def sluice():
    """The Sluice: a flooded archive. Bookstacks stand in the room like islands, channels cut the floor between them; the fight opens the sluices and
    the water climbs three blocks, until only the tops of the stacks are dry."""
    R = Room(35, 17, 29, 13); R.shell(); fy = 2
    R.carve(1, fy + 1, 1, 33, 14, 27)
    R.floor(1, 1, 33, 27, fy)
    for z in (9, 19):                                                                           # channels, grated
        for x in range(1, 34): R.set(x, fy, z, "water"); R.set(x, fy - 1, z, "sea_lantern" if x % 6 == 0 else "deepslate_tiles"); R.set(x, fy + 1, z, "air")
    for x in (11, 23):
        for z in range(1, 28): R.set(x, fy, z, "water"); R.set(x, fy - 1, z, "deepslate_tiles")
    stacks = [(3, 3, 6, 6, 4), (14, 3, 20, 6, 3), (26, 2, 31, 7, 5), (4, 12, 8, 16, 3), (15, 12, 19, 16, 5), (26, 12, 31, 17, 3), (3, 21, 9, 25, 4), (15, 22, 20, 25, 4), (27, 21, 31, 25, 4)]
    for (x0, z0, x1, z1, h) in stacks:                                                          # the bookstacks: shelves round a core, a lid to stand on
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                for y in range(fy + 1, fy + 1 + h): R.set(x, y, z, "bookshelf" if edge and (x + z + y) % 5 else "dark_oak_planks")
                R.set(x, fy + 1 + h, z, "dark_oak_slab", type="bottom")
        R.set((x0 + x1) // 2, fy + 2 + h, (z0 + z1) // 2, "lantern")
        for k in range(h):                                                                      # a ladder up its north face
            R.set((x0 + x1) // 2 + 1, fy + 1 + k, z0 - 1, "ladder", facing="north")
    for x in range(1, 34, 4):
        for z in (1, 27):
            R.set(x, fy + 7, z, G + "soul_lamp")
    for x in range(6, 30, 8): R.hang(x, 14, 14, 4)
    R.event(17, fy + 1, 10, "rise fluid=water h=3 r=22 every=160 from=1")
    R.marker(16, fy + 7, 14, "wight"); R.marker(28, fy + 9, 4, "wight"); R.marker(13, fy + 1, 18, "slated"); R.marker(24, fy + 1, 11, "slated"); R.marker(9, fy + 1, 10, "haunter")
    R.door("west", 14, fy); R.door("east", 5, fy); R.door("north", 24, fy)
    R.write("sluice")


def depot():
    """The Rail Depot: two sunken track lanes across a station hall. Dispensers in the west wall rake each lane with arrows in turn; a wrecked car on the
    south lane is the only cover in it."""
    R = Room(41, 15, 27, 14); R.shell(); fy = 3
    R.carve(2, fy + 1, 1, 39, 12, 25)
    R.floor(2, 1, 39, 25, fy)
    for (z0, ph) in ((6, 0), (18, 20)):                                                         # the lanes: two down, rails, dispensers at the head
        for x in range(2, 40):
            for z in range(z0, z0 + 3):
                R.set(x, fy, z, "air"); R.set(x, fy - 1, z, "air"); R.set(x, fy - 2, z, "deepslate_tiles")
                if z == z0 + 1: R.set(x, fy - 1, z, "rail", shape="east_west")
            R.set(x, fy, z0 - 1, G + "reinforced_deepslate_tiles"); R.set(x, fy, z0 + 3, G + "reinforced_deepslate_tiles")
        for z in range(z0, z0 + 3):
            for y in (fy - 1, fy):
                R.dispenser(1, y, z, "east")
                R.pulse(0, y, z, 40, ph + (z - z0) * 3, 4, base="deepslate_bricks")
    for x in range(22, 31):                                                                     # the wreck on the south lane
        for z in range(18, 21):
            for y in range(fy - 1, fy + 2):
                if y == fy + 1 and x in (22, 30): continue
                R.set(x, y, z, "polished_deepslate" if y < fy + 1 else ("glass_pane" if x % 2 else TRIM))
            R.set(x, fy + 2, z, G + "reinforced_polished_deepslate_slab", type="bottom")
    for x in range(24, 29): R.set(x, fy, 19, "air"); R.set(x, fy + 1, 19, "air")
    for x in range(6, 36, 6):                                                                   # benches on the platform, a ticket booth
        R.stairs(x, fy + 1, 12, "south", name="dark_oak_stairs"); R.stairs(x + 1, fy + 1, 12, "south", name="dark_oak_stairs")
        R.stairs(x, fy + 1, 14, "north", name="dark_oak_stairs"); R.stairs(x + 1, fy + 1, 14, "north", name="dark_oak_stairs")
    for x in range(30, 35):
        for z in range(11, 16):
            if x in (30, 34) or z in (11, 15):
                for y in range(fy + 1, fy + 4): R.set(x, y, z, "glass_pane" if y == fy + 2 else "polished_deepslate")
        R.set(x, fy + 4, 11, TRIM); R.set(x, fy + 4, 15, TRIM)
    for x in range(31, 34):
        for z in range(12, 15): R.set(x, fy + 4, z, TRIM)
    R.set(32, fy + 1, 13, "air"); R.set(30, fy + 1, 13, "air"); R.set(30, fy + 2, 13, "air")
    for x in range(5, 40, 6):
        for z in (4, 22): R.hang(x, 12, z, 3, "lantern")
    for x in range(4, 40, 9): R.set(x, 12, 13, G + "soul_lamp")
    for (x, z) in ((9, 2), (26, 24), (36, 3)): R.set(x, fy + 1, z, "barrel", facing="up")
    R.marker(32, fy + 1, 13, "wight"); R.marker(12, fy + 1, 13, "slated"); R.marker(20, fy + 1, 2, "slated"); R.marker(36, fy - 1, 7, "slated"); R.marker(15, fy + 1, 24, "brave")
    R.door("north", 12, fy); R.door("south", 34, fy); R.door("east", 13, fy)
    R.write("rail_depot")


def lift_shaft():
    """The Lift Shaft: three landings round a well with a bed of spikes at its foot. Stairs climb the walls; two pairs of pads skip the climb, if you can
    reach them. Caged lamps hang down the middle. Doorways at the bottom, the middle and the top."""
    R = Room(27, 31, 27, 15); R.shell(); c = 13; ys = (1, 10, 19)
    R.carve(1, 2, 1, 25, 28, 25)
    R.floor(1, 1, 25, 25, 1)
    for x in range(c - 4, c + 5):                                                               # the spike bed
        for z in range(c - 4, c + 5): R.set(x, 2, z, "supplementaries:bamboo_spikes", facing="up", tipped="false")
    for x in range(c - 5, c + 6):
        for z in (c - 5, c + 5): R.set(x, 1, z, TRIM); R.set(z, 1, x, TRIM)
    for y in ys[1:]:                                                                            # landings: a ring four wide
        for x in range(1, 26):
            for z in range(1, 26):
                if min(x, z, 26 - x, 26 - z) <= 4: R.mix(x, y, z, TILE)
                elif min(x, z, 26 - x, 26 - z) == 5: R.set(x, y + 1, z, G + "reinforced_polished_deepslate_wall")
    def flight(x0, z0, dx, dz, y0, n):
        for k in range(n):
            x, z = x0 + dx * k, z0 + dz * k
            f = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}[(dx, dz)]
            for w in (0, 1):
                xx, zz = x + (w if dz else 0), z + (w if dx else 0)
                R.stairs(xx, y0 + 1 + k, zz, f)
                for y in range(y0 + 1, y0 + 1 + k): R.mix(xx, y, zz, BRICK)
                for y in range(y0 + 2 + k, y0 + 6 + k): R.air(xx, y, zz)
    flight(6, 2, 1, 0, 1, 9); flight(24, 6, 0, 1, 10, 9)
    for x in range(6, 16):
        for z in (2, 3): R.air(x, 10, z)
    for z in range(6, 16):
        for x in (23, 24): R.air(x, 19, z)
    R.teleporter(3, 1, 22, "yellow"); R.teleporter(22, 19, 3, "yellow")
    R.teleporter(22, 1, 22, "green"); R.teleporter(3, 10, 3, "green")
    for (x, z, n) in ((c - 2, c - 2, 10), (c + 2, c + 1, 16), (c, c + 3, 6)):                     # caged lamps on chains
        for y in range(28 - n, 28): R.set(x, y, z, G + "reinforced_chain", axis="y")
        R.set(x, 27 - n, z, G + "reinforced_bars"); R.set(x, 26 - n, z, "soul_lantern", hanging="true")
    for y in ys:
        for (x, z) in ((1, c), (25, c), (c, 1), (c, 25)): R.set(x, y + 4, z, G + "soul_lamp")
    R.event(4, 10, c + 6, "crumble r=2 depth=1 at=2", "deepslate_tiles")
    R.marker(4, 2, 4, "slated"); R.marker(20, 11, 20, "wight"); R.marker(4, 20, 20, "wight"); R.marker(20, 2, 6, "slated"); R.marker(c, 21, 3, "brave")
    R.marker(c + 6, 15, c, "grimoray")
    R.door("west", c, 1); R.door("north", c, 10); R.door("east", c, 19)
    R.write("lift_shaft")


def bell_tower():
    """The Bell Tower: three storeys, each a floor of its own with a stairwell in a different corner; the bells hang in the top one. The middle floor gives
    way on the second wave; on the third the lamps go."""
    R = Room(23, 34, 23, 16); R.shell(); c = 11; ys = (1, 11, 21)
    R.carve(1, 2, 1, 21, 31, 21)
    for y in ys:
        R.floor(1, 1, 21, 21, y, "checker" if y == ys[1] else "tiles")
    for (x0, z0, dx), y0 in zip(((3, 15, 1), (19, 4, -1)), ys[:2]):                             # stairwells: a flight of ten up through a hole above it
        f = "east" if dx > 0 else "west"
        for k in range(10):
            x = x0 + dx * k
            for z in (z0, z0 + 1, z0 + 2):
                R.stairs(x, y0 + 1 + k, z, f)
                for y in range(y0 + 1, y0 + 1 + k): R.mix(x, y, z, BRICK)
                if k >= 4: R.air(x, y0 + 10, z)
    for (bx, bz, h) in ((c, c, 4), (c - 4, c + 3, 3), (c + 4, c - 2, 3)):                       # the bells, on beams
        for x in range(bx - 3, bx + 4): R.set(x, 30, bz, "dark_oak_log", axis="x")
        for y in range(30 - h + 1, 30): R.set(bx, y, bz, G + "reinforced_chain", axis="y")
        R.set(bx, 30 - h, bz, "bell", attachment="ceiling", facing="north")
    for y in ys:
        for (x, z) in ((1, 6), (21, 15), (6, 21), (15, 1)): R.set(x, y + 4, z, G + "soul_lamp")
        for x in range(4, 19, 7): R.set(x, y + 1, 21, "candle", candles="2", lit="true")
    for y in (8, 18, 28):                                                                       # arrow slits
        for k in (6, 16):
            for (x, z) in ((0, k), (22, k), (k, 0), (k, 22)): R.set(x, y, z, G + "reinforced_bars"); R.set(x, y + 1, z, G + "reinforced_bars")
    R.event(c, ys[1], c, "crumble r=4 depth=1 at=2", "deepslate_tiles")
    R.event(c, ys[0], 20, "lights at=3", "deepslate_tiles")
    R.marker(c, ys[1] + 1, c - 6, "slated"); R.marker(4, ys[2] + 1, 18, "wight"); R.marker(18, ys[0] + 1, 4, "slated"); R.marker(c + 5, ys[1] + 1, c + 5, "slated")
    R.marker(c, ys[2] + 1, c - 5, "brave"); R.marker(c, ys[0] + 6, c, "grimoray")
    R.door("north", c, ys[0]); R.door("east", c, ys[1]); R.door("south", c, ys[2])
    R.write("bell_tower")


def rift():
    """The Rift: no floor at all, only islands of keep hanging in the dark, amethyst growing out of them. A thin bridge and a broad one, and pads; the
    thin bridge goes on the second wave."""
    R = Room(41, 30, 41, 17); R.shell(); c = 20
    R.carve(1, 0, 1, 39, 27, 39)
    islands = [(5, 20, 14, 5.5, "w"), (35, 20, 14, 5.5, "e"), (20, 20, 12, 7.5, "c"), (10, 7, 19, 4, "nw"), (24, 33, 9, 4.5, "s")]
    for (ix, iz, iy, rr, _) in islands:
        for x in range(1, 40):
            for z in range(1, 40):
                d = math.hypot(x - ix, z - iz) + R.r.uniform(-0.7, 0.7)
                if d < rr:
                    depth = int((rr - d) * 1.3) + 1
                    for y in range(iy - depth, iy + 1): R.mix(x, y, z, BRICK if y < iy else TILE)
                    if depth > 3 and R.r.random() < 0.25: R.set(x, iy - depth - 1, z, "pointed_dripstone", vertical_direction="down", thickness="tip")
                    if d > rr - 1.2 and R.r.random() < 0.18: R.set(x, iy + 1, z, "amethyst_cluster", facing="up")
                    if d < 1.5 and _ == "c": R.set(x, iy, z, "crying_obsidian")
    for x in range(10, 16):                                                                     # the thin bridge, west to centre (it goes)
        R.set(x, 14, 20, "polished_deepslate"); R.set(x, 13, 20, "deepslate_tile_slab", type="top")
    R.event(13, 14, 20, "crumble r=3 depth=2 at=2", "polished_deepslate")
    for x in range(27, 31):                                                                     # the broad bridge, centre to east, stepping up
        for w in (19, 20, 21):
            y = 12 + (x - 27) // 2
            R.set(x, y, w, "polished_deepslate")
        R.set(x, 13 + (x - 27) // 2, 18, G + "reinforced_deepslate_tile_wall"); R.set(x, 13 + (x - 27) // 2, 22, G + "reinforced_deepslate_tile_wall")
    for x in range(31, 33):
        for w in (19, 20, 21): R.set(x, 14, w, "polished_deepslate")
    R.teleporter(4, 14, 18, "purple"); R.teleporter(10, 19, 8, "purple")
    R.teleporter(12, 19, 6, "cyan"); R.teleporter(19, 12, 24, "cyan")
    R.teleporter(22, 12, 24, "orange"); R.teleporter(24, 9, 32, "orange")
    for (x, z, n) in ((8, 30, 9), (30, 8, 12), (20, 4, 7), (33, 33, 10), (20, 20, 6)):
        R.hang(x, 27, z, n, "end_rod" if n % 2 else "soul_lantern")
    for (ix, iz, iy, rr, k) in islands: R.set(ix + (2 if k == "c" else 0), iy + 1, iz + (2 if k == "c" else 0), G + "soul_lamp")
    R.sculk(20, 12, 20, 6, 0.5)
    R.marker(20, 13, 16, "slated"); R.marker(23, 13, 22, "slated"); R.marker(10, 20, 7, "wight"); R.marker(24, 10, 34, "wight"); R.marker(35, 15, 10, "brave")
    R.marker(20, 18, 20, "grimoray")
    R.door("west", 20, 14); R.door("east", 20, 14); R.door("north", 10, 19)
    R.write("rift")


def boiler_room():
    """The Boiler Room: three great boilers, pipes into the dark, and a floor gridded with flame vents that fire in alternating squares while the room is
    fought (and whenever anything steps on one). The control gallery in the north-east corner is the only floor that does not burn."""
    R = Room(33, 17, 33, 18); R.shell(); fy = 2
    R.carve(1, fy + 1, 1, 31, 14, 31)
    R.floor(1, 1, 31, 31, fy)
    for i, x in enumerate(range(5, 29, 4)):                                                     # the vents, in a checker of two groups
        for j, z in enumerate(range(5, 29, 4)):
            if (x, z) in ((25, 5), (25, 9), (21, 5)): continue
            flame(R, x, fy, z, 80, 0 if (i + j) % 2 else 40)
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): R.set(x + dx, fy, z + dz, TRIM)
    for (bx, bz, h) in ((8, 22, 8), (17, 13, 10), (23, 25, 7)):                                  # boilers: round tanks with a fire under each
        for x in range(bx - 3, bx + 4):
            for z in range(bz - 3, bz + 4):
                d = math.hypot(x - bx, z - bz)
                if d < 2.9:
                    for y in range(fy + 1, fy + 1 + h): R.set(x, y, z, "polished_deepslate" if d > 1.9 or y in (fy + 1, fy + h) else "lava")
                    if d > 1.4: R.set(x, fy + 1 + h, z, TRIM)
                    else: R.set(x, fy + 1 + h, z, "campfire", lit="true", signal_fire="true")
        for y in range(fy + 2 + h, 15): R.set(bx + 2, y, bz, G + "reinforced_bars")                  # a flue to the vault
        R.set(bx - 3, fy + 1, bz, "blast_furnace", facing="west", lit="true")
    for x in range(1, 32, 3): R.set(x, 13, 16, "chain", axis="x"); R.set(16, 13, x, "chain", axis="z")
    for x in range(22, 32):                                                                     # the control gallery
        for z in range(1, 11):
            for y in range(fy + 1, fy + 4): R.mix(x, y, z, BRICK)
            R.set(x, fy + 4, z, "polished_deepslate")
        R.set(x, fy + 5, 11, G + "reinforced_polished_deepslate_wall")
    for z in range(1, 11): R.set(21, fy + 5, z, G + "reinforced_polished_deepslate_wall")
    for k in range(3):
        R.stairs(18 + k, fy + 1 + k, 12, "east")
        for y in range(fy + 1, fy + 1 + k): R.mix(18 + k, y, 12, BRICK)
    R.set(21, fy + 4, 12, "polished_deepslate"); R.set(21, fy + 5, 11, "air"); R.set(21, fy + 4, 11, "polished_deepslate")
    for (x, z) in ((26, 3), (28, 3), (30, 3)): R.set(x, fy + 5, z, "lever", face="floor", facing="south")
    R.set(27, fy + 5, 6, "lectern", facing="south")
    for x in range(3, 31, 7):
        for z in (1, 31): R.set(x, fy + 6, z, G + "soul_lamp")
    for (x, z) in ((3, 3), (29, 29), (3, 29)): R.set(x, fy + 1, z, "smoker", facing="south", lit="true")
    R.marker(26, fy + 5, 8, "wight"); R.marker(12, fy + 1, 9, "slated"); R.marker(26, fy + 1, 18, "slated"); R.marker(9, fy + 1, 14, "slated"); R.marker(16, fy + 1, 28, "brave")
    R.door("west", 8, fy); R.door("south", 16, fy); R.door("north", 8, fy)
    R.write("boiler_room")


if __name__ == "__main__":
    for f in (crucible, prison, cistern, gallery, vault, bridge, press, nave, foundry, choir, spear_gallery, orrery, sluice, depot, lift_shaft, bell_tower, rift,
              boiler_room): f()
