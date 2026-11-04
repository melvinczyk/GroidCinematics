"""The memory delve's Stone Labyrinth: rooms after Dungeon Now Loading's labyrinth and its Temple of Duality (DNL by HexNowLoading, CC0: its rooms
are ported freely), and rooms hand-built in its manner (delve_kit).

    python tools/make_stone_labyrinth_rooms.py [room ...] [--draft DIR] [--jar <DNL jar>]      (from GroidWorld/)

The look, read from DNL's own rooms (docs/delve/stone_labyrinth.md): stone-brick halls on a cobblestone footing with a smooth-stone course, a ceiling
about six over the floor ribbed with slabs, gone green with moss and grass; wooden wall racks and wall platforms as shelves and catwalks; dungeon
wall torches; ore and ingot piles, book piles, cobblestone pebbles, cobwebs and candles in the corners; spike pits and explosive barrels as the
hazards. The deeper rooms take the temple's finer stone: stone tiles, bordered-stone friezes, coiling stone pillars with capitals.

Every room is its own function: a drawn map of floor heights, then each wall, pier, stair, prop, trap and light placed at chosen coordinates.
Ported rooms: DNL's template, cropped, its own processor applied (seeded), its jigsaws, spawn nodes and decor slots turned into ours, then
re-dressed by hand. Writes src/main/resources/data/groidcinematics/structures/stone_labyrinth/delve/<room>.nbt (or to --draft).
"""
import argparse, glob, gzip, io, os, random, sys, zipfile

from delve_kit import Room, Palette, G, C, S, I, B, L, check, auto_markers, reach_lofts, INWARD, FACES, OPP
import room_check

FOLDER = "stone_labyrinth/delve"
POOL = "stone_labyrinth/delve"
D = "dungeonnowloading:"
DNL_JAR = (sorted(glob.glob(os.path.expanduser("~/Documents/curseforge/minecraft/Instances/*/mods/Dungeon Now Loading-*.jar"))) or [None])[0]

# ---- the look --------------------------------------------------------------------------------
BRICK = [("stone_bricks", 6), ("mossy_stone_bricks", 4), ("cracked_stone_bricks", 1)]
FOOT = [("cobblestone", 1), ("mossy_cobblestone", 1)]
COBBLE = [("cobblestone", 5), ("mossy_cobblestone", 4), ("stone", 1)]
TILES = [(D + "stone_tiles", 15), (D + "cracked_stone_tiles", 4), (D + "polished_stone", 1)]
MASS = [("stone", 3), ("stone_bricks", 2), ("cobblestone", 1)]
SL = Palette(
    wall=BRICK, floor=COBBLE, trim="chiseled_stone_bricks", pillar=("stone_bricks", {}), stairs="stone_brick_stairs", slab="stone_brick_slab",
    rail="stone_brick_wall", bars="iron_bars", grate="spruce_slab", deck="spruce_planks", lamp="lantern", hanging="lantern", chain="chain",
    door=dict(pillar=(D + "coiling_stone_pillar", {"axis": "y"}), lintel=D + "bordered_stone", final="cobblestone", pool=POOL),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})


def room(sx, sy, sz, seed, v):
    R = Room(sx, sy, sz, seed, v, SL); R.shell()
    return R


# ---- drawing ----------------------------------------------------------------------------------
def drawn(rows, width):
    for z, r in enumerate(rows):
        if len(r) != width: raise SystemExit(f"map row {z} is {len(r)} wide, not {width}: {r!r}")
    return {(x, z): c for z, r in enumerate(rows) for x, c in enumerate(r)}


HV = {c: i for i, c in enumerate("0123456789abcdefghijklmnopqrstuvwxyz")}


def lay(R, cells, top, floor=None, legend=None):
    """Carves the drawn map: digits (0-9, then a-z for 10-35) are floor heights (the floor block's y); '#' stays solid; letters in {legend} are
    their own height. Air from the floor up to {top} (a number, or top(x, z, h)); the floor itself from {floor} (a block mix, or floor(x, z, h))."""
    legend = legend or {}
    out = {}
    for (x, z), c in cells.items():
        h = legend.get(c, HV.get(c)) if c != "#" else None
        if h is None: continue
        out[(x, z)] = h
        t = top(x, z, h) if callable(top) else top
        for y in range(h + 1, t): R.air(x, y, z)
        f = floor(x, z, h) if callable(floor) else (floor or SL.floor)
        R.mix(x, h, z, f)
    return out


def step_check(fl, name=""):
    bad = [((x, z), (x + dx, z + dz)) for (x, z), h in fl.items() for dx, dz in ((1, 0), (0, 1))
           if (x + dx, z + dz) in fl and abs(fl[(x + dx, z + dz)] - h) > 1]
    return bad


def face_walls(R, fl, top, foot=FOOT, course="smooth_stone", band=None):
    """The wall faces round the drawn floor: a cobblestone footing at floor+1, stone brick above, a smooth-stone course under the ceiling."""
    for (x, z), h in fl.items():
        t = top(x, z, h) if callable(top) else top
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            wx, wz = x + dx, z + dz
            if (wx, wz) in fl or not R.inside(wx, 0, wz): continue
            for y in range(h + 1, t):
                if R.is_air(wx, y, wz) or R.get(wx, y, wz).endswith("jigsaw"): continue
                if R.get(wx, y, wz) in ("minecraft:" + b for b, _ in MASS + BRICK) or R.get(wx, y, wz) in ("minecraft:cobblestone", "minecraft:mossy_cobblestone"):
                    if y == h + 1: R.mix(wx, y, wz, foot)
                    elif y == t - 1 and course: R.set(wx, y, wz, course)
                    elif band and y == h + band: R.set(wx, y, wz, "chiseled_stone_bricks" if (wx + wz) % 4 == 0 else "stone_bricks")


def torch(R, x, y, z, facing, lit=True):
    """A dungeon wall torch on the wall behind it, pointing {facing}."""
    R.set(x, y, z, D + "dungeon_wall_torch", facing=facing, lit=lit)


def shelf(R, x0, x1, z, y, facing, along="x", props=()):
    """DNL's wall shelf: a rack at each end, wall platforms between, at y; {props}: [(i, block, props)] stood on it."""
    cells = [(a, z) if along == "x" else (z, a) for a in range(min(x0, x1), max(x0, x1) + 1)]
    for i, (x, zz) in enumerate(cells):
        end = i in (0, len(cells) - 1)
        R.set(x, y, zz, D + ("wooden_wall_rack" if end else "wooden_wall_platform"), facing=facing)
    for (i, b, p) in props:
        x, zz = cells[i]
        R.set(x, y + 1, zz, b, **p)


def rack(R, x, y, z, facing): R.set(x, y, z, D + "wooden_wall_rack", facing=facing)


def pebbles(R, x, y, z, n=1, mossy=False): R.set(x, y, z, D + ("mossy_cobblestone_pebbles" if mossy else "cobblestone_pebbles"), pile=n)
def books(R, x, y, z, n=2): R.set(x, y, z, D + "book_pile", pile=n)
def ingots(R, x, y, z, n=2, gold=False): R.set(x, y, z, D + ("gold_ingot_pile" if gold else "iron_ingot_pile"), pile=n)
def candle(R, x, y, z, n=2, lit=True): R.set(x, y, z, "candle", candles=n, lit=lit)
def barrel_x(R, x, y, z): R.set(x, y, z, D + "explosive_barrel")
def spike(R, x, y, z): R.set(x, y, z, D + "spikes")


def hang(R, x, y_top, z, n, end="lantern"):
    """A chain {n} long down from the ceiling block over y_top, a lantern at its end (DNL's chained features)."""
    for i in range(n): R.set(x, y_top - i, z, "chain", axis="y")
    if end: R.set(x, y_top - n, z, end, hanging="true") if end == "lantern" else R.set(x, y_top - n, z, end)


def pier(R, x, z, y0, y1, w=2, cap="chiseled_stone_bricks"):
    """A freestanding pier of stone brick {w} square, chiseled at its foot and its head, a cobble plinth."""
    for dx in range(w):
        for dz in range(w):
            for y in range(y0, y1 + 1):
                b = "chiseled_stone_bricks" if y in (y0 + 1, y1) and cap else ("cobblestone" if y == y0 else None)
                if b: R.set(x + dx, y, z + dz, b)
                else: R.mix(x + dx, y, z + dz, BRICK)


def coil(R, x, z, y0, y1, chisel=None):
    """A coiling stone pillar from y0 to y1, capitals at both ends (the temple's)."""
    for y in range(y0, y1 + 1):
        if y == y0: R.set(x, y, z, D + "coiling_stone_pillar_capital", facing="down")
        elif y == y1: R.set(x, y, z, D + "coiling_stone_pillar_capital", facing="up")
        elif chisel and y == chisel: R.set(x, y, z, D + "chiseled_coiling_stone_pillar", axis="y")
        else: R.set(x, y, z, D + "coiling_stone_pillar", axis="y")


def ribs(R, along, at, a0, a1, y, block="stone_brick_slab"):
    """A rib of top slabs across the ceiling at y (DNL's vault ribs): along 'x' at z=at from x=a0 to a1, or along 'z' at x=at."""
    for a in range(min(a0, a1), max(a0, a1) + 1):
        x, z = (a, at) if along == "x" else (at, a)
        if R.is_air(x, y, z): R.set(x, y, z, block, type="top")


def ore_heap(R, x, y, z, facing, ore="iron_ore", n=3):
    """An ore pile against a wall (DNL's decors/ore_piles): ore blocks heaped two high at the wall, ingots and pebbles spilled in front."""
    fx, fz = FACES[facing]
    sx, sz = -fz, fx
    R.set(x, y, z, ore); R.set(x + sx, y, z + sz, ore); R.set(x - sx, y, z - sz, ore); R.set(x, y + 1, z, ore)
    R.set(x + fx, y, z + fz, ore)
    gold = "gold" in ore
    if "coal" in ore:
        pebbles(R, x + fx + sx, y, z + fz + sz, 2); pebbles(R, x + fx - sx, y, z + fz - sz, 1, True)
    else:
        ingots(R, x + fx + sx, y, z + fz + sz, n, gold); pebbles(R, x + fx - sx, y, z + fz - sz, 2, True)
    if R.is_air(x + sx, y + 1, z + sz): ingots(R, x + sx, y + 1, z + sz, 1, gold) if "coal" not in ore else pebbles(R, x + sx, y + 1, z + sz, 1)


def bars_line(R, cells, y0, y1, block="iron_bars"):
    for (x, z) in cells:
        for y in range(y0, y1 + 1): R.set(x, y, z, block)


# ---- porting DNL's rooms -------------------------------------------------------------------------
from port_mod_assets import _rd


def conv(t, v):
    if t == 9: et, items = v; return (et, [conv(et, x) for x in items])
    if t == 10: return {name: (ct, conv(ct, x)) for ct, name, x in v}
    return v


def load(path):
    with zipfile.ZipFile(DNL_JAR) as z: raw = gzip.decompress(z.read(path))
    f = io.BytesIO(raw); t = f.read(1)[0]; _rd(f, 8)
    return {name: (ct, x) for ct, name, x in _rd(f, t)}


def _pick(rng, lst):
    t = sum(w for _, w in lst); k = rng.uniform(0, t)
    for n, w in lst:
        k -= w
        if k <= 0: return n
    return lst[-1][0]


CANDLES = [("candle[candles=1]", 2), ("candle[candles=2]", 2), ("candle[candles=3]", 2), ("candle[candles=4]", 2)]
PROPS_GLASS = [("air", 66), ("decorated_pot", 5), ("flower_pot", 8), (D + "explosive_barrel", 1)] + CANDLES
PEB = [(D + "cobblestone_pebbles[pile=1]", 4), (D + "cobblestone_pebbles[pile=2]", 3), (D + "cobblestone_pebbles[pile=3]", 2), (D + "cobblestone_pebbles[pile=4]", 1),
       (D + "mossy_cobblestone_pebbles[pile=1]", 4), (D + "mossy_cobblestone_pebbles[pile=2]", 3), (D + "mossy_cobblestone_pebbles[pile=3]", 2), (D + "mossy_cobblestone_pebbles[pile=4]", 1)]


def degrade(rng, name, props):
    """DNL's labyrinth/generic_degradation (and the temple's), applied with our seed: (name, props) -> (name, props)."""
    n = name.split(":")[-1]
    def st(s):
        if "[" in s:
            b, p = s[:-1].split("[")
            return (b if ":" in b else "minecraft:" + b), dict(kv.split("=") for kv in p.split(","))
        return (s if ":" in s else "minecraft:" + s), {}
    if name in ("minecraft:red_wool", "minecraft:red_stained_glass"): return "minecraft:stone", {}
    if name == "minecraft:cobblestone" and rng.random() < .5: return "minecraft:mossy_cobblestone", {}
    if name == "minecraft:stone_bricks" and rng.random() < .5: return "minecraft:mossy_stone_bricks", {}
    if name == "minecraft:smooth_stone" and rng.random() < .1: return "minecraft:smooth_stone_slab", {"type": "double"}
    if name == "minecraft:grass_block" and rng.random() < .6: return "minecraft:moss_block", {}
    if name == "minecraft:dirt" and rng.random() < .5: return "minecraft:packed_mud", {}
    if name == D + "cobblestone_pebbles": return st(_pick(rng, PEB))
    if name in ("minecraft:gray_stained_glass", "minecraft:light_gray_carpet"): return st(_pick(rng, [("cobweb", 1), ("air", 9)]))
    if name in ("minecraft:light_gray_stained_glass", "minecraft:white_stained_glass"): return st(_pick(rng, PROPS_GLASS))
    if name == "minecraft:red_carpet": return st(_pick(rng, [("air", 200), ("cobweb", 8), ("flower_pot", 8)] + CANDLES))
    if name == "minecraft:black_stained_glass": return st(_pick(rng, [("stone", 10), ("iron_ore", 10), ("gold_ore", 5), ("diamond_ore", 1)]))
    if name == "minecraft:orange_wool": return D + "redstone_stone_notch", {}
    if name == "minecraft:green_wool": return "minecraft:jungle_leaves", {"persistent": "true"}
    if name == D + "stone_tiles": return st(_pick(rng, [(D + "stone_tiles", 15), (D + "cracked_stone_tiles", 4), (D + "polished_stone", 1)]))
    if name == "minecraft:lily_pad" and rng.random() < .9: return "minecraft:air", {}
    if name == "minecraft:moss_carpet" and rng.random() < .5: return "minecraft:air", {}
    return name, props


DROP = ("dungeon_director", "spawn_node", "structure_void", "structure_block", "durite_queller", "stone_preserver", "fairkeeper_spawner", "spawner")


def port(path, box, seed, name, keep_wool=False):
    """DNL's room {path} cropped to {box} (x0, y0, z0, x1, y1, z1, inclusive), its processor applied. Returns (R, jigsaws, spawn spots): jigsaws
    [(x, y, z, orientation, pool, final)] in the crop's frame; spawn spots from its director's nodes and its spawners."""
    r = load(path)
    x0, y0, z0, x1, y1, z1 = box
    R = Room(x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1, seed, 0, SL)
    rng = random.Random(seed * 7 + 3)
    pal = [{n: (ct, x) for ct, n, x in e} for e in r["palette"][1][1]]
    jigs, spots = [], []
    for b in r["blocks"][1][1]:
        b = {n: (ct, x) for ct, n, x in b}
        x, y, z = b["pos"][1][1]
        e = pal[b["state"][1]]
        n = e["Name"][1]
        props = {k: x2 for _, k, x2 in e["Properties"][1]} if "Properties" in e else {}
        nb = conv(10, b["nbt"][1]) if "nbt" in b else None
        if n == D + "dungeon_director" and nb and "StoredNodes" in nb:                      # its spawn nodes: offsets from the director
            for node in nb["StoredNodes"][1][1]:
                spots.append((x + node["dx"][1] - x0, y + node["dy"][1] - y0, z + node["dz"][1] - z0))
        if n == "minecraft:spawner": spots.append((x - x0, y - y0 + 1, z - z0))
        if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1): continue
        lx, ly, lz = x - x0, y - y0, z - z0
        if n == "minecraft:jigsaw":
            jigs.append((lx, ly, lz, props.get("orientation", ""), nb.get("pool", (8, ""))[1], nb.get("final_state", (8, "minecraft:air"))[1]))
            fs = nb.get("final_state", (8, "minecraft:air"))[1]
            fn, fp = (fs.split("[")[0], dict(kv.split("=") for kv in fs.split("[")[1][:-1].split(","))) if "[" in fs else (fs, {})
            if "structure_void" in fn: fn = "minecraft:air"
            R.b[(lx, ly, lz)] = (fn, fp); continue
        if any(k in n for k in DROP): n, props = "minecraft:air", {}
        n, props = degrade(rng, n, props)
        if n == "minecraft:air": continue
        R.b[(lx, ly, lz)] = (n, {k: str(v).lower() for k, v in props.items()})
        if nb and "banner" in n: R.nbt[(lx, ly, lz)] = C({"id": S(D + "dungeon_banner" if n.startswith(D) else "minecraft:banner")})
    R.ported_spots = spots
    return R, jigs, spots


def port_door(R, x, y, z, face, fill="stone_bricks", wide=2):
    """DNL's connector stands in the floor of a 5 wide, 4 high opening; ours is a jigsaw in the floor under a 3 wide, 3 high one: the frame's two
    outer columns and its top course are closed with coiling pillars and bordered stone, the way in kept clear two deep."""
    R.doorway(x, y, z, face, R.state(x, y, z) if not R.is_air(x, y, z) else "minecraft:cobblestone", POOL)
    R.doors.append((face, x if face in ("north", "south") else z, y))
    side = (1, 0) if face in ("north", "south") else (0, 1)
    inward = INWARD[face]
    for s in (-1, 0, 1):
        for d in (0, 1):
            for up in (1, 2, 3):
                xx, zz = x + side[0] * s + inward[0] * d, z + side[1] * s + inward[1] * d
                if R.inside(xx, y + up, zz): R.air(xx, y + up, zz)
    for s in (-wide, wide):
        for up in (1, 2, 3):
            R.set(x + side[0] * s, y + up, z + side[1] * s, D + "coiling_stone_pillar", axis="y")
    for s in range(-wide, wide + 1):
        R.set(x + side[0] * s, y + 4, z + side[1] * s, D + "bordered_stone")


def spots_to_markers(R, spots, roles=("melee", "ranged", "melee", "skirmisher", "brute", "ranged")):
    n = 0
    for i, (x, y, z) in enumerate(spots):
        for dy in (0, 1, -1, 2):
            if R.inside(x, y + dy, z) and R.is_air(x, y + dy, z) and not R.is_air(x, y + dy - 1, z) and R.is_air(x, y + dy + 1, z):
                R.marker(x, y + dy, z, roles[n % len(roles)]); n += 1; break
    return n


# ---- passages -----------------------------------------------------------------------------------
def rack_corridor(v=0):
    """The Rack Corridor (passage): a stone-brick corridor five wide pinched to three by pilasters every four, a wall shelf of books and candles
    between them, ribs of slabs across the ceiling, a lantern on a chain in the middle bay."""
    R = room(7, 8, 11, 801, v)
    cells = drawn(["#######"] + ["#11111#"] * 9 + ["#######"], 7)
    fl = lay(R, cells, 7)
    face_walls(R, fl, 7)
    for z in (3, 7):                                                                                 # the pilasters, ribs over them
        for x in (1, 5):
            for y in range(2, 7): R.set(x, y, z, "chiseled_stone_bricks" if y in (2, 6) else "stone_bricks")
        torch(R, 2, 5, z, "east") if z == 3 else torch(R, 4, 5, z, "west")
        ribs(R, "x", z, 2, 4, 6)
    for z in range(1, 10): R.set(3, 1, z, "polished_andesite") if z % 4 else None                  # a worn runner down the middle
    for (x, z) in ((1, 1), (5, 9), (1, 9), (5, 1)): R.set(x, 1, z, "smooth_stone")
    if v == 0:
        shelf(R, 4, 6, 1, 4, "east", along="z", props=[(0, D + "book_pile", {"pile": 3}), (1, "candle", {"candles": 2, "lit": "true"}), (2, D + "book_pile", {"pile": 1})])
        shelf(R, 4, 6, 5, 4, "west", along="z", props=[(1, "flower_pot", {})])
        rack(R, 1, 3, 8, "east"); rack(R, 5, 3, 2, "west")
        pebbles(R, 1, 2, 5, 3, True); pebbles(R, 5, 2, 9, 2); pebbles(R, 2, 2, 1, 1); R.set(4, 2, 5, "moss_carpet")
        R.set(1, 6, 1, "cobweb"); R.set(5, 6, 9, "cobweb")
        hang(R, 3, 6, 5, 1)
        R.set(5, 2, 4, "barrel", facing="up"); R.set(5, 2, 5, "barrel", facing="west"); R.set(5, 3, 4, "candle", candles=3, lit="true")
        for (x, z) in ((2, 6), (4, 2), (2, 8)): R.set(x, 1, z, "moss_block")
    else:
        shelf(R, 4, 6, 5, 4, "west", along="z", props=[(0, D + "iron_ingot_pile", {"pile": 2}), (2, D + "gold_ingot_pile", {"pile": 1})])
        ore_heap(R, 1, 2, 5, "east", "coal_ore")
        rack(R, 1, 3, 2, "east"); rack(R, 5, 3, 8, "west")
        R.set(5, 6, 1, "cobweb"); R.set(1, 6, 9, "cobweb"); R.set(3, 6, 1, "cobweb")
        hang(R, 3, 6, 5, 2, end=None)
        R.set(1, 2, 8, "decorated_pot"); R.set(5, 2, 2, "anvil", facing="north"); pebbles(R, 4, 2, 9, 4, True)
        for (x, z) in ((3, 4), (4, 6), (2, 2)): R.set(x, 1, z, "grass_block")
        R.set(3, 2, 4, "grass")
    R.door("north", 3, 1); R.door("south", 3, 1)
    return R


def stone_stair(v=0):
    """The Stone Stair (passage): a flight three wide rising four between stepped plinths of stone brick, a landing at each end, a lantern over
    the flight and a shelf on the upper landing's wall."""
    R = room(7, 12, 13, 802, v)
    cells = drawn(["#######",
                   "#55555#", "#55555#", "#55555#", "#55555#",
                   "#44444#", "#33333#", "#22222#", "#11111#",
                   "#11111#", "#11111#", "#11111#",
                   "#######"], 7)
    fl = lay(R, cells, lambda x, z, h: min(11, h + 6 if 5 <= z <= 8 else h + 5))
    for z, y in ((8, 2), (7, 3), (6, 4), (5, 5)):                                                   # the flight, stepped plinths either side
        for x in (2, 3, 4): R.stairs(x, y, z, "north")
        for x in (1, 5):
            R.set(x, y, z, "stone_bricks"); R.set(x, y + 1, z, "stone_brick_wall")
    R.set(1, 6, 5, "stone_brick_wall"); R.set(5, 6, 5, "stone_brick_wall")
    face_walls(R, fl, lambda x, z, h: min(11, h + 6 if 5 <= z <= 8 else h + 5))
    for x in range(1, 6): R.set(x, 5, 4, "chiseled_stone_bricks" if x in (1, 5) else "stone_bricks")
    for (x, z) in ((2, 10), (4, 11), (3, 2)): R.set(x, fl[(x, z)], z, "polished_andesite")
    ribs(R, "x", 9, 1, 5, 6); ribs(R, "x", 4, 1, 5, 10)
    torch(R, 1, 4, 10, "east"); torch(R, 5, 8, 2, "west")
    if v == 0:
        hang(R, 3, 10, 7, 2)
        shelf(R, 1, 3, 1, 8, "south", props=[(0, D + "book_pile", {"pile": 2}), (2, "candle", {"candles": 1, "lit": "true"})])
        pebbles(R, 1, 2, 11, 2, True); pebbles(R, 5, 2, 9, 1); R.set(5, 2, 11, "barrel", facing="up"); R.set(4, 2, 11, "flower_pot")
        R.set(1, 6, 1, "decorated_pot"); R.set(5, 9, 3, "cobweb"); R.set(1, 6, 3, "moss_carpet")
        for (x, z) in ((2, 1), (4, 3)): R.set(x, 5, z, "moss_block")
    else:
        hang(R, 3, 10, 6, 1)
        ore_heap(R, 3, 6, 1, "south", "iron_ore")
        R.set(1, 2, 11, D + "explosive_barrel"); R.set(1, 2, 10, "barrel", facing="east"); pebbles(R, 4, 2, 11, 3)
        R.set(5, 9, 1, "cobweb"); R.set(1, 6, 4, "candle", candles=2, lit="true")
        for (x, z) in ((3, 10), (5, 10)): R.set(x, 1, z, "grass_block")
    R.door("south", 3, 1); R.door("north", 3, 5)
    return R


def stone_bend(v=0):
    """The Pier Bend (passage): a corridor turning a corner round a squat 3x3 pier, its corner pocket heaped with ore, ribs across both arms."""
    R = room(9, 8, 9, 803, v)
    rows = ["#########", "#1111111#", "#1111111#", "#1111111#", "#111###1#", "#111###1#", "#111###1#", "#1111111#", "#########"]
    cells = drawn(rows, 9)
    fl = lay(R, cells, 7)
    face_walls(R, fl, 7)
    for x in (4, 5, 6):                                                                               # the pier: chiseled at foot and head, a band
        for z in (4, 5, 6):
            for y in range(2, 7):
                corner = x in (4, 6) and z in (4, 6)
                if y == 2: R.mix(x, y, z, FOOT)
                elif y == 6: R.set(x, y, z, "smooth_stone" if not corner else "chiseled_stone_bricks")
                elif y == 4 and not corner: R.set(x, y, z, "chiseled_stone_bricks")
                else: R.mix(x, y, z, BRICK)
    ribs(R, "z", 2, 1, 7, 6); ribs(R, "x", 2, 1, 7, 6)
    torch(R, 4, 4, 3, "north") if R.is_air(4, 4, 3) else None
    torch(R, 3, 4, 5, "west")
    for z in range(1, 8): R.set(2, 1, z, "polished_andesite") if z % 3 else None
    if v == 0:
        ore_heap(R, 6, 2, 1, "south", "gold_ore", 2)
        rack(R, 1, 3, 5, "east"); rack(R, 1, 3, 6, "east")
        hang(R, 2, 6, 2, 1)
        pebbles(R, 7, 2, 7, 2, True); R.set(1, 2, 7, "barrel", facing="up"); R.set(1, 3, 7, "candle", candles=1, lit="true")
        R.set(7, 6, 7, "cobweb"); R.set(3, 2, 7, "moss_carpet"); R.set(2, 1, 6, "moss_block")
    else:
        ore_heap(R, 6, 2, 1, "south", "coal_ore")
        shelf(R, 4, 6, 1, 4, "east", along="z", props=[(1, D + "book_pile", {"pile": 4})])
        hang(R, 7, 6, 2, 2)
        R.set(1, 2, 1, D + "explosive_barrel"); R.set(7, 2, 7, "decorated_pot"); pebbles(R, 2, 2, 7, 1)
        R.set(1, 6, 7, "cobweb"); R.set(4, 1, 7, "grass_block"); R.set(4, 2, 7, "grass")
    R.door("south", 2, 1); R.door("east", 2, 1)
    return R


# ---- rooms built in the labyrinth's manner ---------------------------------------------------------
GRASSY = [("cobblestone", 5), ("mossy_cobblestone", 4), ("stone", 1), ("moss_block", 1)]


def hall(sx, sy, sz, seed, v, fy=1, top=None, floor=None):
    """A room shell carved from (1, 1) to (sx-2, sz-2), its floor at fy and its ceiling at {top} (default one under the shell's top)."""
    R = room(sx, sy, sz, seed, v)
    top = sy - 2 if top is None else top
    R.carve(1, fy + 1, 1, sx - 2, top, sz - 2)
    R.floor(1, 1, sx - 2, sz - 2, fy, floor or COBBLE)
    return R, fy, top


def _door_on(R, face, along):
    return any(f == face and abs(a - along) <= 1 for (f, a, _) in R.doors)


def dress(R, x0, z0, x1, z1, fy, top, band=None, step=4):
    """The wall round a hollow: a cobblestone footing at the floor, a smooth-stone course under the ceiling and a chiseled band, with pilasters
    every {step}; doorways are left alone."""
    band = fy + 3 if band is None else band
    for x in range(x0, x1 + 1):
        for z, face in ((z0 - 1, "north"), (z1 + 1, "south")):
            if not R.inside(x, fy, z) or _door_on(R, face, x): continue
            if not R.is_air(x, fy + 1, z): R.mix(x, fy + 1, z, FOOT)
            if not R.is_air(x, top - 1, z): R.set(x, top - 1, z, "smooth_stone")
            if (x - x0) % step == step // 2 and not R.is_air(x, band, z): R.set(x, band, z, "chiseled_stone_bricks")
    for z in range(z0, z1 + 1):
        for x, face in ((x0 - 1, "west"), (x1 + 1, "east")):
            if not R.inside(x, fy, z) or _door_on(R, face, z): continue
            if not R.is_air(x, fy + 1, z): R.mix(x, fy + 1, z, FOOT)
            if not R.is_air(x, top - 1, z): R.set(x, top - 1, z, "smooth_stone")
            if (z - z0) % step == step // 2 and not R.is_air(x, band, z): R.set(x, band, z, "chiseled_stone_bricks")


def wall_torches(R, x0, z0, x1, z1, y, step=6):
    """Dungeon wall torches round a hollow at y, every {step}, on all four walls (kept clear of the doorways)."""
    for x in range(x0 + 2, x1 - 1, step):
        if not _door_on(R, "north", x): torch(R, x, y, z0, "south")
        if not _door_on(R, "south", x): torch(R, x, y, z1, "north")
    for z in range(z0 + 2, z1 - 1, step):
        if not _door_on(R, "west", z): torch(R, x0, y, z, "east")
        if not _door_on(R, "east", z): torch(R, x1, y, z, "west")


def parapet(R, cells, y):
    for (x, z) in cells:
        if R.is_air(x, y, z): R.set(x, y, z, "stone_brick_wall")


def rubble(R, x0, z0, x1, z1, fy, n=6):
    for _ in range(n):
        x, z = R.v.randint(x0, x1), R.v.randint(z0, z1)
        if R.is_air(x, fy + 1, z) and not R.is_air(x, fy, z):
            b = R.v.choice(["cobblestone", "mossy_cobblestone", "stone", "cracked_stone_bricks"])
            R.set(x, fy + 1, z, "moss_carpet" if b == "moss_block" else b)


def pillar_sanctum(v=0):
    """The Pillar Sanctum (a floor's guardian room): the temple's hall. A tiled floor under four ranks of coiling pillars, a stepped square dais
    at the centre with a stone-tile crown, water channels cut round its foot, and jungle lattices on the walls. The ways in are the cardinal
    doors at the floor; the dais is climbed from south and north. Its variant has split the west colonnade, silted the channels and robbed the
    crown."""
    R, fy, top = hall(23, 13, 23, 821, v, 1, 11, TILES)
    R.door("south", 11, fy, main=True); R.door("north", 11, fy); R.door("west", 11, fy); R.door("east", 11, fy)
    dress(R, 1, 1, 21, 21, fy, top, band=4, step=4)
    # the dais: a low terrace and a higher one, each climbed from south and north
    R.platform(6, 6, 16, 16, 2, top=TILES, rail=False)
    R.platform(9, 9, 13, 13, 4, top=TILES, rail=False)
    R.flight(11, 17, "north", fy, 2, width=3)
    R.flight(11, 15, "north", 2, 4, width=3)
    R.flight(11, 5, "south", fy, 2, width=3)
    R.flight(11, 7, "south", 2, 4, width=3)
    # the colonnade: coiling pillars at the corners of every rank
    for (x, z) in ((3, 3), (11, 3), (19, 3), (3, 11), (19, 11), (3, 19), (11, 19), (19, 19)):
        if v == 1 and x == 3 and z in (3, 11, 19):
            for y in range(2, 6): R.mix(x, y, z, BRICK)
            R.set(x, 6, z, "cracked_stone_bricks")
        else:
            coil(R, x, z, 2, top - 1)
    # water channels round the dais foot, their rims bordered
    for x in range(5, 18):
        for z in (5, 17):
            if v == 0: R.set(x, fy, z, "water")
            R.set(x, fy + 1, z, D + "bordered_stone") if (x + z) % 3 == 0 else None
    for z in range(5, 18):
        for x in (5, 17):
            if v == 0: R.set(x, fy, z, "water")
    # wall lattices and offerings
    for (x, z) in ((1, 1), (21, 1), (1, 21), (21, 21)):
        for y in range(2, top - 1): R.set(x, y, z, "jungle_fence") if y % 2 == 0 else None
    for (x, z) in ((2, 8), (20, 8), (8, 2), (8, 20), (14, 20), (20, 14)):
        R.set(x, fy + 1, z, "decorated_pot") if R.is_air(x, fy + 1, z) else None
    for (x, z) in ((2, 2), (20, 2), (2, 20), (20, 20)): R.set(x, fy + 1, z, "moss_block")
    for (x, z) in ((4, 8), (18, 8), (8, 18), (16, 4)): R.set(x, fy, z, "moss_block")
    R.set(11, 6, 11, "chiseled_stone_bricks"); R.set(11, 7, 11, D + "bordered_stone")
    if v == 1: R.air(11, 7, 11); rubble(R, 7, 7, 15, 15, 4, 8)
    else:
        R.set(11, 8, 11, "lantern", hanging="true")
        R.set(9, 5, 9, "decorated_pot"); R.set(13, 5, 13, "decorated_pot")
    wall_torches(R, 1, 1, 21, 21, 5, step=6)
    hang(R, 11, 6, 11, 1, end=None)
    for (x, y, z, w) in ((6, 2, 12, "melee"), (16, 2, 10, "melee"), (12, 7, 11, "brute"), (8, 5, 12, "ranged"),
                         (14, 5, 8, "ranged"), (6, 5, 6, "skirmisher"), (16, 5, 16, "support"), (12, 2, 18, "flyer")):
        R.marker(x, y, z, w)
    return R


def duality_throne(v=0):
    """The Throne of Duality (the last floor's boss room): the temple's inner sanctum, a wide tiled arena under coiling pillars, three stepped
    tiers rising to the throne at its centre, causeways out to the cardinal walls, and galleries along the north and south walls reached by
    ladders. Its variant has brought down the west colonnade, cracked the tiers and robbed the throne."""
    R, fy, top = hall(29, 16, 29, 822, v, 1, 13, TILES)
    R.door("south", 14, fy, main=True); R.door("north", 14, fy); R.door("west", 14, fy); R.door("east", 14, fy)
    dress(R, 1, 1, 27, 27, fy, top, band=4, step=4)
    # three tiers to the throne
    R.platform(8, 8, 20, 20, 2, top=TILES, rail=False)
    R.platform(11, 11, 17, 17, 4, top=TILES, rail=False)
    R.platform(13, 13, 15, 15, 6, top=[("polished_stone", 1)], rail=False)
    for x in (13, 14, 15):
        R.stairs(x, 2, 21, "north"); R.stairs(x, 3, 19, "north"); R.stairs(x, 5, 18, "north")
    for x in (13, 14, 15):
        R.stairs(x, 2, 7, "south"); R.stairs(x, 3, 9, "south"); R.stairs(x, 5, 12, "south")
    # the throne itself
    for (x, z) in ((13, 13), (15, 13), (13, 15), (15, 15)):
        R.set(x, 7, z, D + "bordered_stone")
    R.set(14, 7, 14, D + "coiling_stone_pillar_capital", facing="up")
    R.set(14, 8, 14, D + "chiseled_coiling_stone_pillar", axis="y")
    R.set(14, 9, 14, D + "coiling_stone_pillar_capital", facing="down")
    if v == 1:
        R.air(14, 8, 14); R.air(14, 9, 14); R.air(14, 7, 14)
        R.set(14, 7, 14, "cracked_stone_bricks")
    # the cardinal causeways
    for (x, z) in [(x, 7) for x in range(6, 23)] + [(x, 21) for x in range(6, 23)]:
        if (x + z) % 3 == 0: R.set(x, fy, z, "polished_andesite")
    # corner colonnades and side galleries
    for (x, z) in ((4, 4), (10, 4), (18, 4), (24, 4), (4, 14), (24, 14), (4, 24), (10, 24), (18, 24), (24, 24)):
        if v == 1 and x == 4:
            for y in range(2, 7): R.mix(x, y, z, BRICK)
            R.set(x, 7, z, "cracked_stone_bricks")
        else: coil(R, x, z, 2, top - 1)
    R.balcony(1, 1, 27, 3, 7, deck=SL.deck, rail=False, posts=0)
    R.ladder(14, 2, fy, 7, "south")
    parapet(R, [(x, 3) for x in range(1, 28) if x not in (13, 14, 15)], 7)
    R.balcony(1, 25, 27, 27, 7, deck=SL.deck, rail=False, posts=0)
    R.ladder(14, 26, fy, 7, "north")
    parapet(R, [(x, 25) for x in range(1, 28) if x not in (13, 14, 15)], 7)
    # the throne's offerings, the galleries' chests, moss and rubble
    R.set(12, 8, 14, "chest", facing="east"); R.set(16, 8, 14, "chest", facing="west")
    R.set(4, 8, 2, "chest", facing="south"); R.set(24, 8, 26, "chest", facing="north")
    for (x, z) in ((2, 14), (26, 14), (14, 2), (14, 26)): R.set(x, fy + 1, z, "decorated_pot")
    for (x, z) in ((6, 6), (22, 6), (6, 22), (22, 22)): R.set(x, fy + 1, z, "moss_block")
    if v == 1: rubble(R, 5, 8, 24, 21, 2, 12)
    else:
        for (x, z) in ((9, 9), (19, 9), (9, 19), (19, 19)): R.set(x, 3, z, "candle", candles=3, lit="true")
    wall_torches(R, 1, 1, 27, 27, 5, step=6)
    for (x, y, z, w) in ((6, 2, 8, "melee"), (22, 2, 20, "melee"), (8, 2, 20, "brute"), (20, 2, 8, "brute"),
                         (14, 9, 14, "ranged"), (4, 8, 14, "ranged"), (24, 8, 14, "skirmisher"), (14, 8, 3, "support"),
                         (14, 3, 25, "flyer")):
        R.marker(x, y, z, w)
    return R


def six_pillars(v=0):
    """The Six Pillars: a fight hall of six stone piers two ranks deep under slab ribs, a gallery along the west wall at head height reached by a
    broad stair, ore heaps against the walls, shelves of books and candles, and a worn runner down the middle. Its variant has cracked two piers
    and scattered their stone across the floor."""
    R, fy, top = hall(21, 11, 19, 823, v, 1, 9, GRASSY)
    R.door("north", 10, fy); R.door("south", 10, fy); R.door("east", 10, fy); R.door("west", 10, fy)
    dress(R, 1, 1, 19, 17, fy, top, band=4, step=4)
    for (px, pz) in ((4, 4), (9, 4), (14, 4), (4, 12), (9, 12), (14, 12)):
        if v == 1 and (px, pz) in ((4, 4), (14, 12)):
            for dx in range(2):
                for dz in range(2):
                    for y in range(2, 5): R.mix(px + dx, y, pz + dz, BRICK)
                    R.set(px + dx, 5, pz + dz, "cracked_stone_bricks")
        else:
            pier(R, px, pz, 2, top - 1)
    # the west gallery: open under, its edge a flush parapet
    R.balcony(1, 1, 4, 17, 4, deck=SL.deck, rail=False, posts=0)
    for z in range(1, 18):
        if z not in (4, 5, 6): R.set(4, 4, z, "stone_brick_wall")
    R.flight(6, 6, "west", fy, 4, width=3)
    for z in range(1, 18): R.set(1, 4, z, "stone_brick_slab", type="top") if z % 3 == 0 else None
    R.set(4, 5, 2, "candle", candles=2, lit="true"); R.set(4, 5, 16, "candle", candles=1, lit="true")
    R.set(4, 5, 9, "decorated_pot") if v == 0 else None
    # the floor: runner, ore, shelves, moss
    for z in range(1, 18): R.set(10, fy, z, "polished_andesite") if z % 4 else R.set(10, fy, z, "chiseled_stone_bricks")
    ore_heap(R, 1, fy + 1, 14, "east", "coal_ore" if v else "iron_ore")
    ore_heap(R, 19, fy + 1, 6, "west", "gold_ore") if v == 0 else None
    shelf(R, 4, 8, 1, 3, "south", props=[(0, D + "book_pile", {"pile": 3}), (2, "candle", {"candles": 2, "lit": "true"}), (4, D + "book_pile", {"pile": 1})])
    shelf(R, 12, 16, 17, 3, "north", props=[(1, D + "iron_ingot_pile", {"pile": 2}), (3, "flower_pot", {})])
    R.set(16, fy + 1, 3, "barrel", facing="up"); R.set(17, fy + 1, 3, "barrel", facing="west")
    R.set(2, fy + 1, 3, "anvil", facing="east")
    R.set(6, fy, 8, "moss_block"); R.set(14, fy, 14, "moss_block"); R.set(7, fy + 1, 14, "grass")
    for (x, z) in ((2, 8), (18, 12), (6, 16), (16, 8)): R.set(x, top - 1, z, "cobweb")
    if v == 1:
        rubble(R, 3, 3, 17, 15, fy, 10)
        R.set(9, fy, 4, "mossy_cobblestone")
    wall_torches(R, 1, 1, 19, 17, 5, step=5)
    hang(R, 10, top - 1, 9, 2)
    return R


def ore_deposit(v=0):
    """The Ore Deposit: a worked chamber on three levels. A broad north terrace of stone tiles reached by a stair, a narrow east gallery above it
    reached by a ladder, and the low floor between, all heaped with ore: coal, iron and the odd gold against the walls with ingots and pebbles
    spilled before them. Its variant has collapsed the north stair and worked out the gold."""
    R, fy, top = hall(19, 12, 19, 824, v, 1, 10, GRASSY)
    R.door("west", 9, fy); R.door("south", 9, fy); R.door("east", 9, fy)
    dress(R, 1, 1, 17, 17, fy, top, band=4, step=4)
    # the north terrace at y3, its edge a flush parapet with a stair through it
    R.platform(1, 1, 17, 4, 3, top=TILES, rail=False)
    for x in range(1, 18):
        if x not in (7, 8, 9): R.set(x, 3, 4, "stone_brick_wall")
    if v == 0: R.flight(7, 6, "north", fy, 3, width=3)
    else:
        for x in (7, 8, 9): R.set(x, 3, 4, "air")
        R.set(7, 2, 4, "stone_brick_slab", type="bottom"); R.set(8, 2, 4, "stone_brick_slab", type="bottom")
    # the east gallery at y6, open under, ladder up from the terrace
    R.balcony(14, 1, 17, 17, 6, deck=SL.deck, rail=False, posts=0)
    R.ladder(16, 4, 3, 6, "west")
    for z in range(1, 18):
        if z != 4: R.set(14, 6, z, "stone_brick_wall")
    # ore everywhere
    ore_heap(R, 2, 4, 2, "south", "coal_ore", 3)
    ore_heap(R, 12, 4, 2, "south", "iron_ore")
    ore_heap(R, 17, 7, 9, "west", "gold_ore") if v == 0 else ore_heap(R, 17, 7, 9, "west", "iron_ore")
    ore_heap(R, 2, fy + 1, 14, "east", "iron_ore")
    ore_heap(R, 9, fy + 1, 16, "north", "coal_ore")
    ingots(R, 5, 4, 3, 3); ingots(R, 16, 7, 14, 2, gold=True)
    pebbles(R, 4, 4, 4, 3, True); pebbles(R, 11, 4, 3, 2)
    # mine furniture
    R.set(17, 4, 2, "anvil", facing="west"); R.set(16, 4, 2, "barrel", facing="up")
    R.set(1, 4, 1, "decorated_pot"); R.set(17, 7, 17, "decorated_pot")
    R.set(17, fy + 1, 16, "barrel", facing="up"); R.set(2, fy + 1, 7, "barrel", facing="east")
    shelf(R, 5, 9, 17, 3, "north", props=[(0, D + "iron_ingot_pile", {"pile": 2}), (2, "candle", {"candles": 2, "lit": "true"}), (4, D + "book_pile", {"pile": 1})])
    for (x, z) in ((1, 8), (3, 11), (12, 8), (16, 11)): R.set(x, fy, z, "moss_block")
    for (x, z) in ((2, 6), (15, 6), (8, 11)): R.set(x, fy + 1, z, "moss_carpet") if R.is_air(x, fy + 1, z) else None
    if v == 1:
        rubble(R, 3, 4, 14, 12, 3, 8); rubble(R, 2, 14, 16, 16, fy, 6)
        R.set(17, 7, 9, "mossy_cobblestone")
    wall_torches(R, 1, 1, 17, 17, 4, step=5)
    hang(R, 9, top - 1, 9, 2)
    for (x, y, z, w) in ((4, 4, 2, "ranged"), (14, 4, 2, "melee"), (16, 7, 8, "ranged"), (8, 2, 12, "melee"),
                         (12, 2, 14, "brute"), (3, 2, 8, "skirmisher"), (16, 2, 15, "support"), (9, 2, 6, "flyer")):
        R.marker(x, y, z, w)
    return R


def prison_cell(v=0):
    """The Prison Cell: a corridor of barred cells, five a side, their doors broken open. A guard loft stands at the north end over the corridor on
    posts, reached by a ladder; chains, skulls, cobwebs and the leavings of the last occupants fill the cells. Its variant has burst more doors,
    thrown down part of the loft and left a chest in the dark."""
    R, fy, top = hall(17, 9, 21, 825, v, 1, 7, GRASSY)
    R.door("north", 8, fy); R.door("south", 8, fy); R.door("east", 8, fy)
    dress(R, 1, 1, 15, 19, fy, top, band=4, step=4)
    # the cell walls: bars at x6 and x10 with broken openings
    for z in range(1, 20):
        for x in (6, 10):
            gap = z in (3, 4, 5, 12, 13, 14) or (v == 1 and z in (8, 9, 16, 17))
            for y in range(fy + 1, fy + 4):
                if gap: R.air(x, y, z)
                else: R.set(x, y, z, "iron_bars")
            R.set(x, fy + 4, z, "stone_brick_wall")
    # the loft over the north cells and corridor, open under
    R.balcony(1, 1, 15, 4, 4, deck=SL.deck, rail=False, posts=0)
    if v == 1:
        for x in range(6, 11):
            for z in range(1, 5): R.air(x, 4, z)
    for y in range(2, 5): R.set(8, y, 4, "stone_bricks")
    R.ladder(8, 5, fy, 4, "north")
    for x in range(1, 16):
        if x not in (7, 8, 9): R.set(x, 4, 4, "stone_brick_wall") if v == 0 else None
    for x in (3, 12): R.set(x, 4, 1, D + "wooden_wall_rack", facing="south")
    # cell furniture
    for (x, z) in ((2, 3), (4, 12), (12, 3), (14, 13)):
        R.set(x, fy + 1, z, "chest", facing="south") if v == 1 and (x, z) == (14, 13) else None
    for (x, z) in ((2, 7), (4, 17), (12, 7), (14, 18)):
        R.set(x, fy + 1, z, "decorated_pot")
    for (x, z) in ((3, 10), (13, 10), (2, 16), (14, 5)): hang(R, x, top - 1, z, 2, end=None)
    for (x, z) in ((2, 2), (4, 6), (12, 15), (14, 2), (2, 18)): R.set(x, fy + 1, z, "cobweb") if R.is_air(x, fy + 1, z) else None
    for (x, z) in ((3, 8), (13, 11), (4, 15), (12, 4)): R.set(x, fy + 1, z, "skeleton_skull") if R.is_air(x, fy + 1, z) else None
    R.set(3, fy + 1, 17, "barrel", facing="up"); R.set(13, fy + 1, 3, "barrel", facing="west")
    # the guard's table below the loft
    R.set(4, fy + 1, 8, "barrel", facing="up"); R.set(5, fy + 1, 8, "candle", candles=2, lit="true")
    for (x, z) in ((2, 9), (14, 9), (8, 18)): R.set(x, fy, z, "moss_block")
    if v == 1: rubble(R, 1, 5, 15, 18, fy, 8)
    wall_torches(R, 1, 1, 15, 19, 4, step=5)
    for (x, y, z, w) in ((3, 2, 4, "melee"), (13, 2, 4, "melee"), (4, 2, 14, "ranged"), (12, 2, 16, "skirmisher"),
                         (2, 5, 2, "ranged"), (14, 5, 2, "support"), (8, 2, 10, "brute"), (8, 2, 18, "flyer")):
        R.marker(x, y, z, w)
    return R


def spiral_tower(v=0):
    """The Spiral Tower: a square well sunk through the stone, four flights winding round its walls from the store at its foot to a beacon cell at
    the top, a chiseled spine up the middle with torches at its faces. Its variant has cracked the spine and dropped the top landing onto the
    store."""
    R, fy, top = hall(13, 22, 13, 826, v, 1, 19, GRASSY)
    R.door("west", 6, fy); R.door("north", 6, fy); R.door("east", 6, fy)
    dress(R, 1, 1, 11, 11, fy, top, band=5, step=3)
    # the store at the foot
    for (x, z) in ((3, 7), (9, 7), (3, 5), (9, 5)):
        if v == 0: R.set(x, fy, z, "moss_block")
    R.set(4, fy + 1, 8, "barrel", facing="up"); R.set(8, fy + 1, 4, "barrel", facing="west")
    R.set(5, fy + 1, 4, "decorated_pot"); R.set(7, fy + 1, 8, "decorated_pot")
    ore_heap(R, 2, fy + 1, 2, "south", "iron_ore" if v == 0 else "coal_ore")
    shelf(R, 9, 11, 1, 3, "south", props=[(0, D + "book_pile", {"pile": 2}), (2, "candle", {"candles": 1, "lit": "true"})])
    # the spine
    for y in range(2, top + 1): R.set(6, y, 6, "stone_bricks")
    for y in (5, 9, 13, 17): R.set(6, y, 6, "chiseled_stone_bricks")
    if v == 1:
        for y in (8, 9, 10): R.air(6, y, 6)
    # four flights and their landings
    R.flight(4, 9, "east", fy, 5, width=3)
    R.platform(8, 9, 11, 11, 5, top=SL.deck, rail=False)
    R.flight(9, 8, "north", 5, 9, width=3)
    R.balcony(9, 1, 11, 4, 9, deck=SL.deck, rail=False, posts=0)          # the upper landings hang open over the store (solid, the top one walled off
    R.flight(8, 3, "west", 9, 13, width=3)                                 # the way onto the first flight: the walk check found it in 2026-11)
    R.balcony(1, 1, 4, 3, 13, deck=SL.deck, rail=False, posts=0)
    R.flight(3, 4, "south", 13, 17, width=3)
    R.balcony(1, 8, 3, 11, 17, deck=SL.deck, rail=False, posts=0)
    # the beacon cell
    R.set(2, 18, 9, "lantern", hanging="true"); R.set(1, 18, 10, "chest", facing="east")
    R.set(2, 17, 10, "chiseled_stone_bricks"); R.set(3, 18, 10, "candle", candles=3, lit="true")
    if v == 1:
        R.air(2, 18, 9); R.set(1, 18, 10, "air"); R.air(3, 4, 9) if False else None
        rubble(R, 8, 9, 11, 11, 5, 4)
    # torches down the well, shelves on the landings
    for y in (4, 8, 12, 16): torch(R, 5, y, 6, "east")
    for (x, z, f) in ((10, 10, "north"), (10, 2, "west"), (2, 2, "south"), (2, 10, "east")):
        R.set(x, 6 if z > 8 else 10, z, D + "wooden_wall_rack", facing=f) if False else None
    for (x, y, z, w) in ((4, 2, 8, "melee"), (8, 2, 5, "melee"), (10, 6, 9, "ranged"), (2, 10, 2, "ranged"),
                         (2, 14, 9, "brute"), (9, 18, 2, "support"), (5, 6, 3, "skirmisher"), (9, 10, 2, "flyer")):
        R.marker(x, y, z, w)
    return R


def sunken_court(v=0):
    """The Sunken Court: a colonnaded court whose middle has fallen two blocks into a spiked pit, its edges a walkway of mossy cobble. Broad
    stairs descend from north and south; a gallery runs along the west wall above, reached by a ladder. Its variant has broken the east
    colonnade and heaped rubble in the pit."""
    R, fy, top = hall(19, 12, 19, 827, v, 2, 10, GRASSY)
    R.door("north", 9, fy); R.door("south", 9, fy); R.door("east", 9, fy)
    dress(R, 1, 1, 17, 17, fy, top, band=5, step=4)
    # the sunken middle, stepped down at both ends
    R.pit(4, 4, 14, 14, fy, 2, floor=GRASSY, steps=[(8, 3, "south"), (8, 15, "north")])
    for (x, z) in ((5, 5), (13, 5), (5, 13), (13, 13), (7, 9), (11, 9), (9, 7), (9, 11)):
        spike(R, x, fy - 2, z)
    for (x, z) in ((6, 7), (12, 7), (7, 12), (11, 12)): R.set(x, fy - 2, z, "moss_block")
    # the west gallery at y6, open under
    R.balcony(1, 1, 4, 17, 6, deck=SL.deck, rail=False, posts=0)
    R.ladder(2, 8, fy, 6, "east")
    for z in range(1, 18):
        if z not in (8, 9): R.set(4, 6, z, "stone_brick_wall")
    # the colonnade round the pit
    for (x, z) in ((2, 2), (16, 2), (2, 16), (16, 16)):
        if v == 1 and x == 16: 
            for y in range(3, 7): R.mix(x, y, z, BRICK)
            R.set(x, 7, z, "cracked_stone_bricks")
        else: pier(R, x, z, fy + 1, top - 1)
    # the court's dressing
    for (x, z) in ((2, 6), (16, 12), (6, 2), (12, 16)): R.set(x, fy + 1, z, "decorated_pot")
    for (x, z) in ((3, 12), (15, 4), (10, 2)): R.set(x, fy, z, "moss_block")
    shelf(R, 6, 10, 1, 4, "south", props=[(0, D + "book_pile", {"pile": 2}), (2, "candle", {"candles": 2, "lit": "true"}), (4, D + "iron_ingot_pile", {"pile": 1})])
    R.set(15, 5, 2, "chest", facing="south") if v == 0 else None
    R.set(3, fy + 1, 6, "barrel", facing="up"); R.set(15, fy + 1, 14, "barrel", facing="west")
    if v == 1: rubble(R, 5, 5, 13, 13, fy - 2, 12)
    wall_torches(R, 1, 1, 17, 17, 5, step=5)
    hang(R, 9, top - 1, 9, 3)
    for (x, y, z, w) in ((5, 1, 5, "melee"), (13, 1, 13, "melee"), (9, 3, 9, "brute"), (3, 7, 2, "ranged"),
                         (3, 7, 14, "ranged"), (15, 3, 8, "skirmisher"), (15, 3, 15, "support"), (9, 1, 3, "flyer")):
        R.marker(x, y, z, w)
    return R


def skeleton_bridge(v=0):
    """The Skeleton Bridge: a plank bridge three wide over a spiked undercroft, its parapets low, with stairs down into the pit at either end. The
    side walkways run the length of the room; four piers rise out of the dark. Its variant has burned part of the bridge and filled the pit with
    bones."""
    R, fy, top = hall(21, 10, 15, 828, v, 2, 8, GRASSY)
    R.door("west", 7, fy); R.door("east", 7, fy); R.door("north", 10, fy); R.door("south", 10, fy)
    dress(R, 1, 1, 19, 13, fy, top, band=5, step=4)
    # the pit and its stairs
    R.pit(3, 4, 17, 10, fy, 2, floor=GRASSY, steps=[(2, 6, "east"), (18, 8, "west")])
    for (x, z) in ((6, 6), (10, 6), (14, 6), (6, 9), (10, 9), (14, 9), (8, 7), (12, 7)):
        spike(R, x, fy - 2, z)
    for (x, z) in ((5, 5), (15, 10), (9, 10)): R.set(x, fy - 2, z, "moss_block")
    # the bridge
    for x in range(1, 20):
        for z in (6, 7, 8):
            if not (v == 1 and 8 <= x <= 11):
                R.set(x, fy, z, "spruce_planks" if x % 5 else "polished_andesite")
        if v == 1 and 9 <= x <= 10:
            for z in (6, 7, 8): R.air(x, fy, z)
    for x in range(1, 20):
        if v == 1 and 8 <= x <= 11: continue
        for z in (6, 8): R.set(x, fy + 1, z, "stone_brick_wall")
    for x in (4, 16):
        for z in (6, 8):
            R.set(x, fy + 1, z, "air")
    # the piers rising out of the pit and the chains
    for (x, z) in ((4, 4), (16, 4), (4, 10), (16, 10)):
        for y in range(fy - 1, top):
            R.set(x, y, z, "chiseled_stone_bricks" if y in (fy, top - 1) else "stone_bricks")
    hang(R, 10, top - 1, 7, 3); hang(R, 5, top - 1, 7, 2); hang(R, 15, top - 1, 7, 2)
    # side dressing
    for (x, z) in ((2, 2), (18, 2), (2, 12), (18, 12)): R.set(x, fy, z, "moss_block")
    for (x, z) in ((5, 2), (15, 12), (7, 12)): R.set(x, fy + 1, z, "decorated_pot")
    R.set(2, fy + 1, 11, "barrel", facing="up"); R.set(18, fy + 1, 3, "barrel", facing="west")
    if v == 1:
        rubble(R, 4, 5, 16, 9, fy - 2, 10)
        R.set(10, fy, 7, "polished_andesite")
    wall_torches(R, 1, 1, 19, 13, 5, step=5)
    for (x, y, z, w) in ((5, 3, 7, "melee"), (15, 3, 7, "melee"), (9, 3, 7, "brute"), (4, 1, 7, "ranged"),
                         (16, 1, 7, "ranged"), (2, 3, 3, "skirmisher"), (18, 3, 11, "support"), (10, 1, 6, "flyer")):
        R.marker(x, y, z, w)
    return R


def hollow_chamber(v=0):
    """The Hollow Chamber: a tall room with a gallery at head height on the east wall and a second, higher loft above it, both open to the drop.
    Chains hang down the middle and a ring of piers carries the ribs. Its variant has broken the upper loft and strewn the floor."""
    R, fy, top = hall(19, 15, 19, 829, v, 1, 12, GRASSY)
    R.door("west", 9, fy); R.door("south", 9, fy); R.door("north", 9, fy)
    dress(R, 1, 1, 17, 17, fy, top, band=5, step=4)
    # east gallery and upper loft, both open under
    R.balcony(13, 1, 17, 17, 5, deck=SL.deck, rail=False, posts=0)
    R.flight(11, 6, "east", fy, 5, width=3)
    for z in range(1, 18):
        if z not in (6, 7, 8): R.set(13, 5, z, "stone_brick_wall")
    R.balcony(13, 1, 17, 8, 9, deck=SL.deck, rail=False, posts=0)
    R.ladder(16, 3, 5, 9, "west")
    for x in range(13, 18):
        if x != 15: R.set(x, 9, 8, "stone_brick_wall")
    if v == 1:
        for x in range(13, 18):
            for z in range(1, 9): R.air(x, 9, z)
    # west hanging gallery at y8 (open, on chains)
    R.balcony(1, 5, 4, 13, 8, deck=[("spruce_planks", 1)], rail=False, posts=0)
    R.ladder(2, 9, fy, 8, "east")
    for z in range(5, 14):
        if z not in (9, 10): R.set(4, 8, z, "stone_brick_wall")
    # piers and ribs
    for (x, z) in ((5, 5), (11, 5), (5, 13), (11, 13)): pier(R, x, z, fy + 1, top - 1)
    for (x, z) in ((8, 3), (8, 15), (3, 8), (15, 8)): hang(R, x, top - 1, z, 3)
    hang(R, 9, top - 1, 9, 5, end=None)
    # dressing
    ore_heap(R, 2, fy + 1, 2, "south", "iron_ore")
    R.set(16, 6, 14, "chest", facing="west"); R.set(16, 10, 4, "chest", facing="west")
    shelf(R, 4, 8, 1, 3, "south", props=[(0, D + "book_pile", {"pile": 3}), (2, "candle", {"candles": 2, "lit": "true"})])
    for (x, z) in ((2, 15), (9, 2), (15, 15)): R.set(x, fy, z, "moss_block")
    for (x, z) in ((3, 5), (12, 12)): R.set(x, fy + 1, z, "decorated_pot")
    if v == 1: rubble(R, 2, 2, 16, 16, fy, 14)
    wall_torches(R, 1, 1, 17, 17, 5, step=5)
    for (x, y, z, w) in ((5, 2, 9, "melee"), (11, 2, 8, "melee"), (15, 6, 12, "ranged"), (3, 9, 8, "ranged"),
                         (9, 2, 14, "brute"), (15, 10, 3, "skirmisher"), (3, 6, 5, "support"), (9, 7, 9, "flyer")):
        R.marker(x, y, z, w)
    return R


def moss_shrine(v=0):
    """The Moss Shrine: a small vaulted cell fallen quiet. A raised apse carries a mossy stone idol, offerings of candles and pots lie before it,
    benches line the walls. The one room of the set with no fight in it."""
    R, fy, top = hall(11, 9, 11, 830, v, 1, 7, [("moss_block", 3), ("cobblestone", 4), ("mossy_cobblestone", 3)])
    R.door("south", 5, fy); R.door("north", 5, fy)
    dress(R, 1, 1, 9, 9, fy, top, band=4, step=3)
    # the apse
    R.platform(3, 2, 7, 4, 2, top=[("mossy_cobblestone", 1)], rail=False)
    for x in (4, 5, 6): R.stairs(x, 2, 5, "north")
    for x in (3, 7):
        R.set(x, 3, 3, "mossy_stone_bricks"); R.set(x, 2, 3, "cobblestone")
    # the idol
    R.set(5, 3, 3, "chiseled_stone_bricks"); R.set(5, 4, 3, "mossy_stone_bricks")
    R.set(5, 5, 3, "stone_brick_wall"); R.set(5, 4, 2, "moss_block")
    R.set(4, 5, 3, "stone_brick_stairs", facing="east", half="bottom"); R.set(6, 5, 3, "stone_brick_stairs", facing="west", half="bottom")
    # offerings and benches
    R.set(4, 3, 5, "candle", candles=3, lit="true"); R.set(6, 3, 5, "candle", candles=2, lit="true")
    R.set(3, 3, 5, "decorated_pot"); R.set(7, 3, 5, "decorated_pot")
    R.set(5, 3, 6, "chest", facing="north")
    for x in (2, 8):
        for z in (2, 3, 7, 8): R.set(x, fy + 1, z, "moss_carpet") if R.is_air(x, fy + 1, z) else None
    for (x, z) in ((2, 2), (8, 2), (2, 8), (8, 8)): R.set(x, fy, z, "moss_block")
    torch(R, 2, 4, 1, "south"); torch(R, 8, 4, 1, "south")
    hang(R, 5, top - 1, 5, 2)
    R.set(5, fy + 1, 8, "moss_carpet")
    if v == 0: R.set(9, fy + 1, 9, "flower_pot")
    for (x, y, z, w) in ((3, 3, 6, "support"), (7, 3, 7, "support")):
        R.marker(x, y, z, w)
    return R


def vault(v=0):
    """The Vault: an antechamber under a low barrel roof, a barred wall with a single opening, and the strongroom beyond, its floor a field of
    spikes round a narrow safe walk. A mezzanine of chests stands over the antechamber on a ladder; a dart dispenser guards the opening. Its
    variant has sprung the dart trap and emptied half the chests."""
    R, fy, top = hall(13, 10, 15, 831, v, 1, 8, GRASSY)
    R.door("south", 6, fy); R.door("east", 6, fy)
    dress(R, 1, 1, 11, 13, fy, top, band=4, step=3)
    # the barred wall
    for x in range(1, 12):
        if x not in (5, 6, 7):
            for y in range(fy + 1, fy + 4): R.set(x, y, 8, "iron_bars")
    R.set(4, fy + 4, 8, "stone_brick_wall"); R.set(8, fy + 4, 8, "stone_brick_wall")
    for x in range(1, 12): R.set(x, fy + 4, 8, "stone_brick_wall")
    for x in (5, 6, 7): R.air(x, fy + 4, 8)
    # the spike field, with a safe walk down the middle and a cross at the far end
    for x in range(2, 11):
        for z in range(2, 7):
            if x in (5, 6, 7) or z == 4: R.set(x, fy, z, "polished_andesite")
            else: spike(R, x, fy, z)
    # the mezzanine
    R.platform(1, 10, 5, 13, 4, top=SL.deck, rail=False)
    R.ladder(3, 9, fy, 4, "south")
    for x in range(1, 6):
        if x != 3: R.set(x, 4, 10, "stone_brick_wall")
    for (x, z) in ((1, 11), (1, 13), (5, 11), (5, 13)): R.set(x, 5, z, "chest", facing="south")
    # the strongroom's chests and the guard
    for (x, z, f) in ((2, 2, "east"), (10, 2, "west"), (2, 6, "east"), (10, 6, "west")):
        R.set(x, fy + 1, z, "chest", facing=f)
    R.set(9, fy + 1, 4, "barrel", facing="up"); R.set(3, fy + 1, 4, "barrel", facing="east")
    # the dart dispenser over the opening
    if v == 0:
        R.dispenser(6, fy + 4, 10, "north"); R.pulse(7, fy + 4, 10, 40, 0, 6)
    else:
        R.set(6, fy + 4, 10, "dispenser", facing="north")
    for (x, z) in ((1, 1), (11, 13), (1, 13)): R.set(x, fy, z, "moss_block")
    wall_torches(R, 1, 1, 11, 13, 4, step=4)
    hang(R, 6, top - 1, 11, 1)
    for (x, y, z, w) in ((3, 2, 11, "melee"), (9, 2, 11, "ranged"), (5, 2, 4, "brute"), (9, 5, 12, "support")):
        R.marker(x, y, z, w)
    return R


def spike_checker(v=0):
    """The Spike Checker: a stone floor laid as a checker of spikes and flagstones, with a dais of safe stone at the centre and four chiseled
    posts at its corners. The ring round it is whole. Its variant has torn up part of the ring and tilted the dais."""
    R, fy, top = hall(17, 9, 17, 832, v, 1, 7, GRASSY)
    R.door("north", 8, fy); R.door("south", 8, fy); R.door("west", 8, fy); R.door("east", 8, fy)
    dress(R, 1, 1, 15, 15, fy, top, band=4, step=3)
    for x in range(2, 14):
        for z in range(2, 14):
            if x in (2, 13) or z in (2, 13): R.set(x, fy, z, "polished_andesite")
            elif (x + z) % 2 == 0: spike(R, x, fy, z)
            else: R.mix(x, fy, z, COBBLE)
    # the dais
    R.platform(6, 6, 10, 10, 3, top=[("polished_andesite", 1)], rail=False)
    for (x, z, f) in ((7, 11, "north"), (9, 11, "north"), (7, 5, "south"), (9, 5, "south")):
        R.stairs(x, 2, z, f)
    for (x, z) in ((5, 5), (10, 5), (5, 10), (10, 10)):
        R.set(x, 2, z, "chiseled_stone_bricks"); R.set(x, 3, z, "chiseled_stone_bricks")
    R.set(8, 4, 8, "chest", facing="south") if v == 0 else R.set(8, 4, 8, "decorated_pot")
    for (x, z) in ((4, 4), (12, 4), (4, 12), (12, 12)): R.set(x, fy, z, "moss_block")
    for (x, z) in ((3, 7), (13, 9), (7, 13)): R.set(x, fy + 1, z, "moss_carpet") if R.is_air(x, fy + 1, z) else None
    R.set(2, fy + 1, 2, "barrel", facing="up"); R.set(13, fy + 1, 13, "barrel", facing="west")
    shelf(R, 5, 8, 1, 3, "south", props=[(0, D + "book_pile", {"pile": 2}), (3, "candle", {"candles": 2, "lit": "true"})])
    if v == 1:
        for (x, z) in ((6, 2), (7, 2), (6, 3), (11, 13), (12, 13)): R.set(x, fy, z, "cracked_stone_bricks") if R.get(x, fy, z) != "minecraft:air" else None
        rubble(R, 3, 3, 13, 13, fy, 8)
    wall_torches(R, 1, 1, 15, 15, 5, step=4)
    hang(R, 8, top - 1, 8, 2)
    for (x, y, z, w) in ((3, 2, 3, "melee"), (13, 2, 13, "melee"), (8, 4, 8, "brute"), (3, 2, 12, "ranged"),
                         (13, 2, 4, "ranged"), (8, 2, 14, "skirmisher"), (14, 2, 8, "support"), (8, 2, 2, "flyer")):
        R.marker(x, y, z, w)
    return R


def barrel_store(v=0):
    """The Barrel Store: a powder store of racks and barrels along the walls, the aisle between them swept and studded with pressure plates.
    Two fire-charge dispensers hang over the aisle on pulses. Its variant has already blown the east rack, and the aisle is ankle-deep in
    rubble."""
    R, fy, top = hall(15, 9, 17, 833, v, 1, 7, GRASSY)
    R.door("north", 7, fy); R.door("south", 7, fy); R.door("west", 7, fy); R.door("east", 7, fy)
    dress(R, 1, 1, 13, 15, fy, top, band=4, step=3)
    # the racks: barrels two deep, shelves above
    for z in range(2, 15, 2):
        for x in (2, 3):
            if v == 1 and x == 2 and z > 8: continue
            R.set(x, fy + 1, z, D + "explosive_barrel")
        for x in (11, 12):
            if not (v == 1 and x == 12 and z < 7): R.set(x, fy + 1, z, D + "explosive_barrel")
        if v == 0:
            R.set(x if False else 2, fy + 2, z, "barrel", facing="up") if False else None
    for x in (2, 12):
        shelf(R, 2, 14, x, 4, "east" if x == 2 else "west", along="z",
              props=[(1, D + "explosive_barrel", {}), (3, "barrel", {"facing": "up"}), (6, "candle", {"candles": 1, "lit": "true"})])
    for x in (5, 9):
        for z in (4, 8, 12): R.set(x, fy, z, D + "rotator_pressure_plate") if v == 0 else R.set(x, fy, z, "polished_andesite")
    # the dispensers
    for (x, z) in ((5, 6), (9, 10)):
        R.set(x, top, z, "dispenser", facing="down")
        R.nbt[(x, top, z)] = C({"id": S("minecraft:dispenser"), "Items": L(10, [
            {"Slot": B(0), "id": S("minecraft:fire_charge"), "Count": B(16)},
            {"Slot": B(1), "id": S("minecraft:fire_charge"), "Count": B(16)}])})
        R.pulse(x, top - 1, z, 60, 0, 4)
    # the south gallery over the racks, open under, reached by a ladder
    R.balcony(1, 13, 13, 15, 4, deck=SL.deck, rail=False, posts=0)
    for x in range(1, 14):
        if x != 13: R.set(x, 4, 13, "stone_brick_wall")
    R.ladder(13, 14, fy, 4, "east")
    R.set(11, 5, 14, "candle", candles=2, lit="true")
    R.set(3, 5, 14, "decorated_pot")
    # the aisle
    for z in range(1, 16): R.set(7, fy, z, "polished_andesite") if z % 2 else R.set(7, fy, z, "chiseled_stone_bricks")
    for (x, z) in ((5, 2), (9, 14), (4, 15)): R.set(x, fy + 1, z, "moss_carpet") if R.is_air(x, fy + 1, z) else None
    for (x, z) in ((4, 8), (10, 4), (6, 15)): R.set(x, fy, z, "moss_block")
    R.set(5, fy + 1, 15, "decorated_pot"); R.set(9, fy + 1, 1, "decorated_pot")
    R.set(7, fy + 1, 15, "barrel", facing="up")
    if v == 1: rubble(R, 4, 2, 10, 14, fy, 8)
    wall_torches(R, 1, 1, 13, 15, 4, step=4)
    for (x, y, z, w) in ((5, 2, 6, "melee"), (9, 2, 10, "melee"), (7, 2, 14, "ranged"), (5, 2, 12, "skirmisher"),
                         (9, 2, 2, "support"), (7, 2, 4, "flyer")):
        R.marker(x, y, z, w)
    return R


# ---- the rooms ------------------------------------------------------------------------------------
def gate_hall(v=0):
    """The Gate Hall (a floor's entrance): a cobbled court under a cross vault of slab ribs between two stone piers, and a terrace of stone tiles
    two steps up along the north behind a colonnade of coiling pillars, reached by a broad stair in the middle and a narrow one by the west wall.
    The way on (main) is the terrace's north door; ore heaped in the corners, shelves of books on the walls."""
    R = room(19, 9, 17, 811, v)
    rows = ["###################"] + ["#33333333333333333#"] * 6 + \
           ["#22111112221111111#", "#11111111111111111#"] + ["#11111111111111111#"] * 7 + ["###################"]
    cells = drawn(rows, 19)
    fl = lay(R, cells, 8, floor=lambda x, z, h: TILES if h == 3 else COBBLE)
    face_walls(R, fl, 8)
    for x in (1, 2, 8, 9, 10):                                                                        # the stairs up
        R.stairs(x, 3, 7, "north"); R.stairs(x, 2, 8, "north")
    for x in list(range(3, 8)) + list(range(11, 18)):                                                 # the terrace's lip and rail
        R.mix(x, 2, 6, FOOT)
        R.set(x, 4, 6, "stone_brick_wall")
    for x in (3, 7, 11, 15): coil(R, x, 6, 4, 7)                                                      # the colonnade
    for x in range(1, 18): R.set(x, 3, 1, D + "bordered_stone") if x not in (8, 9, 10) else None     # a bordered sill along the north wall
    pier(R, 4, 11, 1, 7); pier(R, 13, 11, 1, 7)
    ribs(R, "x", 11, 1, 17, 7); ribs(R, "z", 9, 8, 15, 7); ribs(R, "x", 6, 1, 17, 7)
    for z in range(9, 16): R.set(9, 1, z, "polished_andesite") if z != 12 else R.set(9, 1, z, "chiseled_stone_bricks")
    torch(R, 4, 4, 13, "south"); torch(R, 14, 4, 13, "south"); torch(R, 5, 4, 10, "north"); torch(R, 13, 4, 10, "north")
    torch(R, 1, 4, 11, "east"); torch(R, 17, 4, 15, "west")
    shelf(R, 3, 6, 1, 6, "south", props=[(0, D + "book_pile", {"pile": 3}), (1, "candle", {"candles": 2, "lit": "true"}), (3, D + "book_pile", {"pile": 1})])
    shelf(R, 12, 16, 1, 6, "south", props=[(1, D + "iron_ingot_pile", {"pile": 2}), (3, "flower_pot", {}), (4, D + "book_pile", {"pile": 2})])
    shelf(R, 8, 10, 1, 5, "east", along="z", props=[(1, D + "book_pile", {"pile": 4})])
    shelf(R, 8, 9, 17, 5, "west", along="z", props=[(0, "candle", {"candles": 3, "lit": "true"})])
    ore_heap(R, 2, 2, 15, "north", "iron_ore"); ore_heap(R, 14, 2, 7, "south", "coal_ore")
    R.set(16, 2, 15, "barrel", facing="up"); R.set(17, 2, 15, "barrel", facing="up"); R.set(17, 3, 15, "barrel", facing="west"); R.set(17, 2, 14, "barrel", facing="west")
    R.set(15, 2, 15, "candle", candles=1, lit="true")
    R.set(1, 4, 1, "decorated_pot"); R.set(17, 4, 1, "decorated_pot"); R.set(16, 4, 5, "anvil", facing="east"); R.set(17, 4, 5, "barrel", facing="up")
    R.set(4, 4, 3, "flower_pot"); R.set(14, 4, 2, "barrel", facing="south")
    hang(R, 9, 7, 13, 2); hang(R, 9, 7, 3, 1); hang(R, 5, 7, 3, 1, end=None)
    for (x, z) in ((3, 10), (4, 9), (6, 14), (12, 15), (15, 10), (16, 11), (7, 9)): R.set(x, 1, z, "moss_block")
    for (x, z) in ((5, 2), (13, 4), (16, 2)): R.set(x, 3, z, "moss_block")
    R.set(6, 2, 14, "grass"); R.set(15, 2, 10, "grass"); R.set(13, 4, 4, "moss_carpet")
    pebbles(R, 7, 2, 13, 1); pebbles(R, 11, 2, 9, 2, True); pebbles(R, 15, 2, 13, 3); pebbles(R, 6, 4, 4, 2, True)
    for (x, y, z) in ((1, 7, 15), (17, 7, 9), (1, 7, 1), (17, 7, 1)): R.set(x, y, z, "cobweb")
    R.door("south", 9, 1); R.door("north", 9, 3, main=True); R.door("east", 12, 1); R.door("west", 3, 3)
    return R


# ---- registry -----------------------------------------------------------------------------------
PASSAGE = dict(show=("quiet", "flat"), max_open=1.0)
# name: (fn, variants, check overrides)
ROOMS = {
    "gate_hall": (gate_hall, 1, dict(show=("quiet",))),
    "pillar_sanctum": (pillar_sanctum, 2, dict(max_open=0.2)),
    "duality_throne": (duality_throne, 2, dict(max_open=0.4)),
    "six_pillars": (six_pillars, 2, dict()),
    "ore_deposit": (ore_deposit, 2, dict()),
    "prison_cell": (prison_cell, 2, dict()),
    "spiral_tower": (spiral_tower, 2, dict()),
    "sunken_court": (sunken_court, 2, dict()),
    "skeleton_bridge": (skeleton_bridge, 2, dict()),
    "hollow_chamber": (hollow_chamber, 2, dict()),
    "moss_shrine": (moss_shrine, 1, dict()),
    "vault": (vault, 1, dict()),
    "spike_checker": (spike_checker, 2, dict()),
    "barrel_store": (barrel_store, 1, dict()),
    "rack_corridor": (rack_corridor, 2, PASSAGE), "stone_stair": (stone_stair, 2, PASSAGE), "stone_bend": (stone_bend, 2, PASSAGE),
}


def make(name, draft=None):
    fn, nv, chk = ROOMS[name]
    first = None
    out = []
    for v in range(nv):
        R = fn(v)
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        check(R, nm, **{"max_open": 0.15, **chk})
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)
        out.append(nm)
    return out


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS): make(name, o.draft)
