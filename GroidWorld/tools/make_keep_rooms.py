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
    elif t == 3: f.write(struct.pack(">i", v))
    elif t == 8: b = v.encode(); f.write(struct.pack(">H", len(b))); f.write(b)
    elif t == 9:
        et, items = v; f.write(bytes([et])); f.write(struct.pack(">i", len(items)))
        for x in items: _w(f, et, x)
    elif t == 10:
        for k, (ct, x) in v.items(): f.write(bytes([ct])); _w(f, 8, k); _w(f, ct, x)
        f.write(b"\0")

def S(s): return (8, s)
def I(n): return (3, n)
def C(d): return (10, d)
def L(et, items): return (9, (et, items))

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

    def shell(self, top=None):
        """Bricks everywhere: the room is carved out of it."""
        top = self.sy - 1 if top is None else top
        for x in range(self.sx):
            for y in range(top + 1):
                for z in range(self.sz):
                    self.mix(x, y, z, BRICK)

    def carve(self, x0, y0, z0, x1, y1, z1):
        self.fill(x0, y0, z0, x1, y1, z1, "air")

    def floor(self, x0, z0, x1, z1, y, pattern="tiles"):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                if pattern == "tiles": self.mix(x, y, z, TILE)
                elif pattern == "checker": self.set(x, y, z, "polished_deepslate" if (x + z) % 2 else "deepslate_tiles")
                else: self.set(x, y, z, pattern)

    def door(self, face, along, y, main=False):
        """A doorway on {north, south, west, east} at {along} (x for north/south, z for west/east), its floor at {y}."""
        x, z = {"north": (along, 0), "south": (along, self.sz - 1), "west": (0, along), "east": (self.sx - 1, along)}[face]
        side = (1, 0) if face in ("north", "south") else (0, 1)
        inward = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}[face]
        for s in (-1, 0, 1):
            for up in (1, 2, 3):
                for d in (0, 1):
                    self.air(x + side[0] * s + inward[0] * d, y + up, z + side[1] * s + inward[1] * d)
        for s in (-2, 2):                                                                          # a frame of pillars and a lintel
            for up in (1, 2, 3):
                self.set(x + side[0] * s, y + up, z + side[1] * s, G + "reinforced_deepslate_pillar", axis="y")
        for s in (-2, -1, 0, 1, 2):
            self.set(x + side[0] * s, y + 4, z + side[1] * s, G + "reinforced_polished_deepslate")
        self.set(x, y, z, "jigsaw", orientation=face + "_up")
        self.nbt[(x, y, z)] = C({
            "id": S("minecraft:jigsaw"), "joint": S("rollable"), "name": S(G + "archaion/room_in"), "target": S(G + "archaion/room_out"),
            "pool": S(G + "archaion/ancient_keep/rooms"), "final_state": S("minecraft:polished_deepslate")})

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

    def write(self, name):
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
        os.makedirs(OUT, exist_ok=True)
        with gzip.open(os.path.join(OUT, name + ".nbt"), "wb") as g: g.write(buf.getvalue())
        print(f"{name}: {self.sx}x{self.sy}x{self.sz}, {sum(1 for v in self.b.values() if v[0] != 'minecraft:air')} blocks, {len(self.nbt)} doorways")

BRICK = [("deepslate_bricks", 10), ("cracked_deepslate_bricks", 2), ("deepslate_tiles", 1)]
TILE = [("deepslate_tiles", 8), ("cracked_deepslate_tiles", 2), ("polished_deepslate", 2)]
TRIM = G + "reinforced_polished_deepslate"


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


if __name__ == "__main__":
    for f in (crucible, prison, cistern, gallery, vault, bridge): f()
