"""The Ancient Keep's rooms for the memory delve, built by hand in Archaion's own language (docs/proposals/DELVE_ROOMS_V2.md).

    python tools/make_keep_rooms.py [room ...] [--draft DIR]            (from GroidWorld/)

What Archaion's keep does, read from inside its rooms, and what these keep to: reinforced deepslate pillars in a close rhythm (every two or
three blocks) capped with chiseled deepslate and soul lamps, shelving or grates between them; galleries round sunken floors behind parapets
that alternate wall blocks; stairs at the corners; dark oak against the deepslate (the library's posts, brackets and decks); stored goods
(ore blocks, barrels, crates); sculk creeping in. Rooms are small and low. Each is placed block by block here, its coordinates chosen.

Writes src/main/resources/data/groidcinematics/structures/archaion/delve/<room>.nbt (or to --draft). Coloured concrete marks where an
Archaic stands: white Slated, light grey Wight, grey Brave, black Sentinel, yellow Grimoray, cyan Haunter. Listed in themes.json.
"""
import argparse, os, sys

from delve_kit import Room, Palette, G, C, S, I, check, auto_markers

FOLDER = "archaion/delve"
BRICK = [("deepslate_bricks", 10), ("cracked_deepslate_bricks", 2)]
TILE = [("deepslate_tiles", 8), ("cracked_deepslate_tiles", 1)]
TRIM = G + "reinforced_polished_deepslate"
PILLAR = G + "reinforced_deepslate_pillar"
KEEP = Palette(
    wall=BRICK, floor=TILE, trim=TRIM, pillar=(PILLAR, {"axis": "y"}), stairs="deepslate_tile_stairs", slab="deepslate_tile_slab",
    rail=G + "reinforced_polished_deepslate_wall", bars=G + "reinforced_bars", grate=G + "reinforced_grate", deck="polished_deepslate",
    lamp=G + "soul_lamp", hanging="soul_lantern", chain=G + "reinforced_chain",
    door=dict(pillar=(PILLAR, {"axis": "y"}), lintel=TRIM, final="minecraft:polished_deepslate", pool="archaion/ancient_keep"),
    markers={"slated": "white_concrete", "wight": "light_gray_concrete", "brave": "gray_concrete", "sentinel": "black_concrete",
             "grimoray": "yellow_concrete", "haunter": "cyan_concrete"})


def room(sx, sy, sz, seed, v, fy, top):
    """A room's mass, its hollow from x/z 1 to the far wall less one, floor at fy (tiled), air up to top (the ceiling is at top + 1)."""
    R = Room(sx, sy, sz, seed, v, KEEP); R.shell()
    R.carve(1, fy + 1, 1, sx - 2, top, sz - 2)
    R.floor(1, 1, sx - 2, sz - 2, fy)
    return R


# ---- Archaion's parts ----------------------------------------------------------------------------------
def pillar(R, x, z, y0, y1, lamp=False, cap="chiseled_deepslate"):
    """A reinforced pillar from y0 to y1, a chiseled cap on top, a soul lamp set in it at head height if {lamp}."""
    for y in range(y0, y1 + 1): R.set(x, y, z, PILLAR, axis="y")
    if cap: R.set(x, y1, z, cap)
    if lamp: R.set(x, y0 + 2, z, G + "soul_lamp")


def wall_rhythm(R, fy, top, step=3, panel=None, lamps=2, skip=()):
    """Pillars along every wall face every {step} (from x/z 1), {panel} between them (blocks bottom to top, or None for bare brick), a lamp in
    every {lamps}th pillar; {skip}: cells kept clear (doorways)."""
    sx, sz = R.sx, R.sz
    k = 0
    faces = [(x, 1) for x in range(1, sx - 1)] + [(x, sz - 2) for x in range(1, sx - 1)] + [(1, z) for z in range(2, sz - 2)] + [(sx - 2, z) for z in range(2, sz - 2)]
    for (x, z) in faces:
        if any(abs(x - a) <= 2 and abs(z - b) <= 2 for a, b in skip): continue
        along = x if z in (1, sz - 2) else z
        if (along - 1) % step == 0:
            pillar(R, x, z, fy + 1, top, lamp=(k % lamps == 0)); k += 1
        elif panel:
            for i, b in enumerate(panel):
                if R.is_air(x, fy + 1 + i, z): R.set(x, fy + 1 + i, z, b)


def runner(R, x0, z0, x1, z1, y, edge="polished_deepslate", cross="chiseled_deepslate"):
    """A floor runner: a border of {edge} round a rectangle, {cross} at its corners."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1): R.set(x, y, z, cross if (x in (x0, x1) and z in (z0, z1)) else edge)


def parapet(R, cells, y):
    """Archaion's parapet along [(x, z), ...] at y: reinforced polished walls and tile walls by turns."""
    for i, (x, z) in enumerate(cells):
        if R.is_air(x, y, z): R.set(x, y, z, G + "reinforced_polished_deepslate_wall" if i % 2 == 0 else "deepslate_tile_wall")


def sculk(R, cells, y, veins=True):
    """Sculk crept over the floor at [(x, z), ...] (its top at y), veins at its edge."""
    for (x, z) in cells:
        if not R.is_air(x, y, z) and R.is_air(x, y + 1, z): R.set(x, y, z, "sculk")
    if veins:
        for (x, z) in cells:
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if (x + dx, z + dz) not in cells and R.is_air(x + dx, y + 1, z + dz) and not R.is_air(x + dx, y, z + dz): R.set(x + dx, y + 1, z + dz, "sculk_vein", down="true")


def goods(R, x, y, z, kind):
    """Stored goods, one stack: 'ore' (blocks of ore and metal), 'crate' (dark oak with a trapdoor lid), 'barrel'."""
    if kind == "ore": R.set(x, y, z, "raw_iron_block")                                   # the keep stored its iron in blocks
    elif kind == "crate":
        R.set(x, y, z, "dark_oak_planks")
        if R.is_air(x, y + 1, z): R.set(x, y + 1, z, "dark_oak_trapdoor", half="bottom", facing="north")
    else: R.set(x, y, z, "barrel", facing="up")


def post(R, x, z, y0, y1, brackets=()):
    """A dark oak post, upside-down stair brackets fanning out under its top toward {brackets} (faces): the library's joinery."""
    for y in range(y0, y1 + 1): R.set(x, y, z, "dark_oak_log", axis="y")
    for f in brackets:
        dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[f]
        if R.is_air(x + dx, y1, z + dz): R.set(x + dx, y1, z + dz, "dark_oak_stairs", facing={"north": "south", "south": "north", "west": "east", "east": "west"}[f], half="top")


# ---- the rooms ------------------------------------------------------------------------------------------
def scriptorium(v=0):
    """The Scriptorium: copying desks in two rows on a tiled floor, shelves between the pillars all round, a dark-oak gallery along the north wall
    on posts with bracketed tops (a stair up at its west end, a door off it), a hologram on its stand at the south end, sculk crept into a
    corner. Small and low: a fight among the desks with archers on the gallery."""
    R = room(19, 10, 15, 501, v, fy=1, top=7)
    wall_rhythm(R, 1, 7, step=3, panel=["bookshelf", "bookshelf", "chiseled_bookshelf"], skip={(0, 10), (18, 10), (9, 0)})
    runner(R, 3, 5, 15, 12, 1)
    for x in range(1, 18):                                                                        # the gallery: a dark oak deck along the north wall
        for z in (1, 2, 3):
            if R.get(x, 4, z).endswith(("pillar", "chiseled_deepslate", "soul_lamp")) and z == 1: continue
            R.set(x, 4, z, "dark_oak_slab", type="top")
            for y in (5, 6, 7):
                if not (z == 1 and R.get(x, y, z).endswith(("pillar", "chiseled_deepslate", "soul_lamp"))): R.air(x, y, z)
    for x in (1, 2): R.set(x, 4, 4, "dark_oak_slab", type="top")                                    # its landing
    for x in (3, 6, 10, 14, 17): post(R, x, 3, 2, 3, brackets=("west", "east"))
    for x in range(3, 18): R.set(x, 5, 4, "dark_oak_fence")
    R.flight(1, 7, "north", 1, 4, width=2, name="dark_oak_stairs")
    for x in range(1, 18):                                                                        # its shelves behind
        if not R.get(x, 5, 1).endswith(("pillar", "chiseled_deepslate", "soul_lamp")): R.set(x, 5, 1, "bookshelf"); R.set(x, 6, 1, "bookshelf")
    for (x0, z) in ((5, 7), (11, 7), (5, 10), (11, 10)):                                             # desks: a slab top, candles and a lectern, chairs
        for k in range(3):
            R.set(x0 + k, 2, z, "dark_oak_slab", type="top")
            if R.v.random() < 0.8: R.set(x0 + k, 2, z + 1, "dark_oak_stairs", facing="north")
        R.set(x0, 3, z, "candle", candles=str(1 + (x0 + z) % 3), lit="true")
        if (x0 + z) % 2: R.set(x0 + 2, 3, z, "lectern", facing="south")
    R.set(9, 2, 12, "chiseled_deepslate"); R.set(9, 3, 12, G + "deepslate_hologram")
    R.set(8, 2, 12, "deepslate_tile_stairs", facing="east"); R.set(10, 2, 12, "deepslate_tile_stairs", facing="west")
    sculk(R, [(15, 11), (16, 11), (16, 12), (15, 12), (16, 10), (14, 12)], 1)
    if R.is_air(16, 2, 12): R.set(16, 2, 12, "sculk_sensor")
    for (x, z) in ((8, 6), (8, 9), (13, 9)): R.hang(x, 7, z, 2)
    R.door("west", 10, 1); R.door("east", 10, 1); R.door("north", 9, 4)
    for (x, y, z, w) in ((6, 5, 2, "wight"), (13, 5, 2, "wight"), (7, 2, 9, "slated"), (13, 2, 6, "slated"), (3, 2, 12, "haunter")): R.marker(x, y, z, w)
    return R


def cell_row(v=0):
    """The Cell Row: a low corridor between two rows of barred cells, pillars between the cells, a drain of grates down its middle; some cells torn
    open (a mob waits in them), one holding bones, one gone to sculk; a guard's alcove with his desk at the east end."""
    R = room(21, 9, 13, 502, v, fy=1, top=5)
    for x in range(1, 20):
        R.set(x, 1, 6, G + "reinforced_grate"); R.set(x, 0, 6, "deepslate_tiles")
    for side, (zc0, zc1, front) in enumerate(((1, 3, 4), (8, 10, 8))):
        for i, x0 in enumerate((2, 6, 10, 14)):
            for x in (x0 - 1, x0 + 3):                                                              # walls between the cells, a pillar at their front
                for z in range(min(zc0, front), max(zc1, front) + 1):
                    for y in range(2, 6):
                        if z == front: R.set(x, y, z, PILLAR, axis="y")
                        else: R.mix(x, y, z, BRICK)
            torn = (i + side + v) % 3 == 0
            for x in range(x0, x0 + 3):
                for y in (2, 3, 4):
                    if not torn or y == 4 or (x == x0 and y == 3): R.set(x, y, front, G + "reinforced_bars")
                R.set(x, 5, front, TRIM)
            inner = zc0 if side == 0 else zc1
            what = ("bones", "sculk", "chain", "empty")[(i * 2 + side + v) % 4]
            if what == "bones": R.set(x0 + 1, 2, inner, "bone_block", axis="x"); R.set(x0, 2, inner, "cobweb")
            if what == "sculk": sculk(R, [(x0, inner), (x0 + 1, inner), (x0 + 1, inner + (1 if side == 0 else -1))], 1)
            if what == "chain": R.set(x0 + 1, 3, inner, "chain", axis="z"); R.set(x0 + 2, 2, inner, "cobweb")
            if torn: R.marker(x0 + 1, 2, zc0 + 1, "slated")
    for z in (4, 8): R.set(18, 2, z, "deepslate_tile_wall")                                         # the guard's alcove
    R.set(19, 2, 3, "dark_oak_slab", type="top"); R.set(19, 2, 2, "dark_oak_stairs", facing="south"); R.set(19, 3, 3, "candle", candles="2", lit="true")
    R.set(19, 2, 10, "barrel", facing="up"); R.set(19, 2, 9, "chest", facing="west")
    for x in (4, 12): R.hang(x, 5, 6, 1)
    R.door("west", 6, 1); R.door("east", 6, 1)
    for (x, z, w) in ((17, 6, "brave"), (8, 6, "slated"), (19, 6, "wight")): R.marker(x, 2, z, w)
    return R


def ore_store(v=0):
    """The Ore Store: Archaion's storage in small: a grid of bays between pillars, some fronted with grates, some with tile walls, each holding
    stores (ore blocks, crates, barrels), a cross aisle through the middle; a ladder up a rack to its top; a sculk catalyst gone wild in one bay."""
    R = room(19, 9, 17, 503, v, fy=1, top=6)
    for x in (1, 5, 9, 13, 17):
        for z in (1, 5, 11, 15):
            pillar(R, x, z, 2, 6, lamp=(x + z) % 8 == 2)
    for z in range(1, 16): R.set(9, 1, z, "chiseled_deepslate" if z in (5, 11) else "polished_deepslate")
    for x in range(1, 18): R.set(x, 1, 8, "chiseled_deepslate" if x == 9 else "polished_deepslate")
    # each bay holds one store, stacked neatly to the back of the bay (a row of three, two high where it is ore), its front left clear
    bays = [(2, 2, "raw_iron_block", "grate", 4), (2, 12, "barrel", "grate", 11), (14, 2, "raw_copper_block", "wall", 4), (14, 12, "crate", "wall", 11),
            (10, 2, "crate", None, 0), (6, 12, "raw_gold_block", None, 0), (6, 2, "sculk", "grate", 4), (2, 9, "crate", None, 0), (14, 9, "barrel", None, 0)]
    for (x0, z0, kind, enclose, zf) in bays:
        if kind == "sculk": continue
        back = z0 if z0 < 8 else min(z0 + 2, 14)
        for x in range(x0, x0 + 3):
            if kind in ("barrel", "crate"): goods(R, x, 2, back, kind)
            else:
                R.set(x, 2, back, kind)
                if x != x0 + 1 or v == 0: R.set(x, 3, back, kind)
        if enclose:
            for x in range(x0, x0 + 3):
                if x == x0 + 1: continue
                for y in (2, 3): R.set(x, y, zf, G + "reinforced_grate" if enclose == "grate" else "deepslate_tile_wall")
    sculk(R, [(6, 2), (7, 2), (6, 3), (7, 3), (8, 3), (6, 4)], 1)
    R.set(7, 2, 2, "sculk_catalyst"); R.set(8, 2, 2, "sculk_sensor")
    for y in range(2, 5):
        if R.is_air(12, y, 9): R.set(12, y, 9, "ladder", facing="west")
    R.door("north", 9, 1); R.door("south", 9, 1); R.door("east", 8, 1)
    for (x, y, z, w) in ((9, 2, 4, "slated"), (9, 2, 13, "slated"), (5, 2, 8, "haunter"), (14, 2, 8, "brave"), (12, 2, 6, "slated")): R.marker(x, y, z, w)
    return R


def sentinel_hall(v=0):
    """The Sentinel Hall: a walk all round at the doors' height behind Archaion's parapet, a sunken floor in the middle down stairs on four sides,
    four sentinels standing in niches in the walls, and a hologram table on a stepped dais in the middle."""
    R = room(21, 11, 19, 504, v, fy=3, top=8)
    for x in range(4, 17):                                                                          # the sunken floor
        for z in range(4, 15):
            for y in (2, 3): R.air(x, y, z)
            R.mix(x, 1, z, TILE)
    runner(R, 4, 4, 16, 14, 1)
    ring = [(x, 3) for x in range(3, 18)] + [(x, 15) for x in range(3, 18)] + [(3, z) for z in range(4, 15)] + [(17, z) for z in range(4, 15)]
    for (x, z) in ring: R.set(x, 3, z, TRIM)
    stairs_at = {"south": [(9 + w, 4) for w in range(3)], "north": [(9 + w, 14) for w in range(3)], "east": [(4, 8 + w) for w in range(3)], "west": [(16, 8 + w) for w in range(3)]}
    gaps = {(x, 3) for x in (9, 10, 11)} | {(x, 15) for x in (9, 10, 11)} | {(3, z) for z in (8, 9, 10)} | {(17, z) for z in (8, 9, 10)}
    parapet(R, [c for c in ring if c not in gaps], 4)
    for f, cells in stairs_at.items():                                                              # stairs down on four sides
        for (x, z) in cells: R.stairs(x, 2, z, {"south": "north", "north": "south", "east": "west", "west": "east"}[f])
    for (x, z) in ((1, 5), (1, 13), (19, 5), (19, 13)):                                              # sentinels in niches: pillar legs, a chiseled body, soul-lantern eyes
        R.set(x, 4, z, PILLAR, axis="y"); R.set(x, 5, z, PILLAR, axis="y"); R.set(x, 6, z, "chiseled_deepslate"); R.set(x, 7, z, "soul_lantern")
    wall_rhythm(R, 3, 8, step=4, panel=None, lamps=2, skip={(0, 9), (20, 9), (10, 0), (1, 5), (1, 13), (19, 5), (19, 13)})
    for x in range(8, 13):                                                                          # the dais and its table
        for z in range(7, 12):
            if 9 <= x <= 11 and 8 <= z <= 10: R.set(x, 2, z, "polished_deepslate")
            else: R.set(x, 2, z, "deepslate_tile_slab", type="bottom")
    R.set(10, 3, 9, "chiseled_deepslate"); R.set(10, 4, 9, G + "deepslate_hologram")
    sculk(R, [(5, 12), (5, 13), (6, 13), (14, 5), (15, 5)], 1)
    for (x, z) in ((6, 6), (14, 12), (14, 6), (6, 12)): R.hang(x, 8, z, 2)
    R.door("west", 9, 3); R.door("east", 9, 3); R.door("north", 10, 3)
    for (x, y, z, w) in ((10, 3, 12, "brave"), (6, 2, 9, "slated"), (14, 2, 9, "slated"), (5, 4, 16, "wight"), (15, 4, 2, "wight")): R.marker(x, y, z, w)
    return R


def armory(v=0):
    """The Armoury: weapon racks of grindstones and fences between the pillars, an anvil and a smithing table by the door, stacks of iron in
    one corner, and a training pit a step down in the middle with a dummy (a pillar and a skull) and the drill master's raised stand."""
    R = room(19, 9, 17, 505, v, fy=2, top=7)
    wall_rhythm(R, 2, 7, step=3, panel=[("grindstone"), "deepslate_tile_wall"], skip={(0, 8), (18, 8), (9, 16)})
    for x in range(5, 14):                                                                          # the pit, a step down, its rim of trim
        for z in range(5, 12):
            R.air(x, 2, z); R.mix(x, 1, z, TILE)
            if x in (5, 13) or z in (5, 11): R.set(x, 2, z, "deepslate_tile_slab", type="bottom")
    for (x, z) in ((9, 8),):
        R.set(x, 2, z, PILLAR, axis="y"); R.set(x, 3, z, "chiseled_deepslate"); R.set(x, 4, z, "skeleton_skull") if False else R.set(x, 4, z, "carved_pumpkin", facing="north") if False else R.set(x, 4, z, "skeleton_skull")
        for dx, dz, f in ((1, 0, "east"), (-1, 0, "west")): R.set(x + dx, 3, z + dz, "deepslate_tile_wall")
    for (x, z) in ((7, 7), (11, 9)): R.set(x, 2, z, "target")
    R.platform(14, 12, 17, 15, 3, top="polished_deepslate", rail=False)                               # the drill master's stand
    R.set(14, 4, 12, "deepslate_tile_wall"); R.set(17, 4, 12, "deepslate_tile_wall")
    R.flight(15, 10, "south", 2, 3, width=2)
    R.set(2, 3, 3, "anvil", facing="east"); R.set(3, 3, 2, "smithing_table"); R.set(2, 3, 13, "chest", facing="east")
    for (x, z) in ((15, 2), (16, 2), (16, 3), (15, 3), (16, 4)):
        R.set(x, 3, z, "iron_block" if (x + z) % 2 else "raw_iron_block")
        if (x, z) in ((16, 2), (15, 3)): R.set(x, 4, z, "iron_block")
    for x in (4, 6, 12, 14):
        R.set(x, 3, 2, "armor_stand") if False else R.set(x, 3, 2, "dark_oak_fence"); R.set(x, 4, 2, "dark_oak_fence") if False else None
    for (x, z) in ((7, 3), (11, 3), (4, 10), (15, 7)): R.set(x, 3, z, "barrel", facing="up")
    for (x, z) in ((9, 4), (9, 12)): R.hang(x, 7, z, 2)
    sculk(R, [(2, 14), (3, 14), (2, 15), (3, 15)], 2)
    R.door("west", 8, 2); R.door("east", 8, 2); R.door("south", 9, 2)
    for (x, y, z, w) in ((9, 2, 6, "brave"), (7, 2, 10, "slated"), (11, 2, 7, "slated"), (16, 4, 14, "wight"), (4, 3, 5, "slated")): R.marker(x, y, z, w)
    return R


def pump_room(v=0):
    """The Pump Room: a channel of water across the room under grates, the pumps (pistons and observers on pedestals) along it, valve wheels on
    the wall, and a raised walk on the far side over the cistern's mouth, up a stair, with the third way out off it."""
    R = room(19, 10, 17, 506, v, fy=2, top=7)
    wall_rhythm(R, 2, 7, step=3, panel=None, skip={(0, 5), (18, 5), (9, 0)})
    for x in range(1, 18):                                                                          # the channel: water a block down, grates over it
        for z in (7, 8, 9):
            R.set(x, 1, z, "water"); R.set(x, 0, z, "deepslate_tiles")
            R.set(x, 2, z, G + "reinforced_grate" if z == 8 or (x % 4) else "air")
        R.set(x, 2, 6, TRIM); R.set(x, 2, 10, TRIM)
    for x in (4, 9, 14):                                                                            # pumps on pedestals by the channel
        R.set(x, 3, 5, "chiseled_deepslate"); R.set(x, 4, 5, "piston", facing="up"); R.set(x, 5, 5, "observer", facing="north")
        R.set(x - 1, 3, 5, "deepslate_tile_stairs", facing="east"); R.set(x + 1, 3, 5, "deepslate_tile_stairs", facing="west")
        R.set(x, 3, 11, "lightning_rod") if False else None
    for x in range(2, 17):
        R.set(x, 6, 1, "chain", axis="x") if x % 2 else R.set(x, 6, 1, G + "reinforced_polished_deepslate_wall")
    R.platform(1, 12, 17, 15, 4, top="polished_deepslate", gaps=[(x, 12) for x in (8, 9, 10)])         # the raised walk over the cistern's mouth
    R.flight(8, 10, "south", 2, 4, width=3)
    for (x, z) in ((3, 14), (15, 14)): R.set(x, 5, z, "barrel", facing="up")
    R.set(9, 5, 15, "lever", face="wall", facing="north")
    R.set(4, 3, 2, "copper_block"); R.set(4, 4, 2, "lightning_rod"); R.set(14, 3, 2, "copper_block"); R.set(14, 4, 2, "lightning_rod")
    for (x, z) in ((6, 4), (12, 4), (9, 13)): R.hang(x, 7, z, 2)
    R.door("west", 5, 2); R.door("east", 5, 2); R.door("south", 9, 4)
    for (x, y, z, w) in ((6, 3, 3, "slated"), (12, 3, 3, "slated"), (5, 5, 13, "wight"), (13, 5, 13, "wight"), (9, 3, 4, "haunter")): R.marker(x, y, z, w)
    return R


def smithy(v=0):
    """The Smithy: a forge alcove of blast furnaces under a hood, a trough of lava under grates before it, anvils and a quench tub, tongs (chains)
    and finished pieces racked on the walls; a soot-black corner and the smith's bench."""
    R = room(17, 9, 15, 507, v, fy=2, top=7)
    wall_rhythm(R, 2, 7, step=4, panel=None, skip={(0, 10), (16, 10), (8, 14)})
    for x in range(5, 12):                                                                          # the forge alcove and its hood
        for y in (3, 4): R.set(x, y, 1, "blast_furnace", facing="south", lit="true") if x % 2 else R.set(x, y, 1, "deepslate_bricks")
        R.set(x, 5, 2, "polished_deepslate_stairs", facing="north", half="top"); R.set(x, 6, 1, "polished_blackstone_bricks")
    for x in range(5, 12):
        R.set(x, 2, 3, G + "reinforced_grate"); R.set(x, 1, 3, "lava")
    for x in (4, 12): R.set(x, 2, 3, TRIM)
    for (x, z) in ((6, 6), (10, 6)): R.set(x, 3, z, "anvil", facing="east")
    R.set(8, 3, 7, "water_cauldron", level="3")
    R.platform(12, 8, 15, 13, 3, top="polished_deepslate", rail=False)                                # the smith's corner, a step up
    for z in (9, 10): R.stairs(11, 3, z, "east")
    R.set(13, 4, 9, "smithing_table"); R.set(14, 4, 11, "grindstone", face="floor", facing="north"); R.set(14, 4, 12, "chest", facing="west")
    for x in (2, 3): R.set(x, 3, 12, "coal_block"); R.set(2, 4, 12, "coal_block")
    for (x, z) in ((2, 11), (3, 13), (2, 13)): R.set(x, 2, z, "blackstone")
    for z in (5, 8): R.set(15, 4, z, "chain", axis="y"); R.set(15, 5, z, G + "reinforced_polished_deepslate_wall")
    for (x, z) in ((5, 11), (11, 11)): R.set(x, 3, z, "barrel", facing="up")
    R.set(13, 3, 4, "dark_oak_slab", type="top"); R.set(13, 3, 5, "dark_oak_stairs", facing="north")
    for (x, z) in ((6, 9), (7, 9), (8, 9), (9, 9)): R.set(x, 3, z, "dark_oak_slab", type="top")          # the work bench down the middle, its tools on it
    R.set(6, 4, 9, "chain", axis="x"); R.set(9, 4, 9, "candle", candles="2", lit="true"); R.set(7, 3, 10, "dark_oak_stairs", facing="north")
    for (x, z) in ((5, 9), (10, 9)): R.set(x, 3, z, "deepslate_tile_wall")
    R.hang(8, 7, 9, 2) if False else R.hang(8, 7, 11, 2)
    R.door("west", 10, 2); R.door("east", 10, 2); R.door("south", 8, 2)
    for (x, y, z, w) in ((8, 3, 5, "brave"), (5, 3, 9, "slated"), (11, 3, 9, "slated"), (3, 3, 6, "haunter")): R.marker(x, y, z, w)
    return R


def sculk_vault(v=0):
    """The Sculk Vault (treasure, shrine, altar, rest): a sealed strong-room the sculk has taken, its catalyst in the middle, veins over the
    walls, the vault still standing on its plinth behind a broken grate."""
    R = room(15, 9, 15, 508, v, fy=2, top=6)
    wall_rhythm(R, 2, 6, step=2, panel=None, skip={(0, 7), (14, 7)})
    cells = [(x, z) for x in range(2, 13) for z in range(2, 13) if (x - 7) ** 2 + (z - 7) ** 2 < 22 + (x * z) % 5]
    sculk(R, cells, 2)
    R.set(7, 3, 7, "sculk_catalyst")
    for (x, z) in ((5, 5), (9, 9), (9, 5)): R.set(x, 3, z, "sculk_sensor")
    R.set(7, 3, 11, "chiseled_deepslate"); R.set(7, 4, 11, G + "deepslate_hologram") if False else R.set(7, 4, 11, "vault") if False else R.set(7, 4, 11, "chest", facing="north")
    for x in (5, 6, 8, 9): R.set(x, 3, 10, G + "reinforced_grate") if x != 8 else None
    R.door("west", 7, 2); R.door("east", 7, 2)
    for (x, z) in ((4, 7), (10, 7), (7, 4), (7, 9)): R.marker(x, 3, z, "haunter")
    return R


def sentinel_forge(v=0):
    """The Sentinel Forge (a floor's guardian): where the keep's sentinels were made: a round forge floor round a casting pit (lava under grates,
    crossed by two bridges), the anvil-throne on a dais beyond it, galleries of dark oak on two sides on bracketed posts, pillars all round.
    One way in, from the south."""
    R = room(25, 12, 25, 509, v, fy=2, top=9)
    wall_rhythm(R, 2, 9, step=3, panel=["deepslate_tile_wall"], skip={(12, 24)})
    c = 12
    for x in range(1, 24):
        for z in range(1, 24):
            d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
            if 2.5 < d < 5.5 and not (abs(x - c) <= 1 or abs(z - c) <= 1):
                R.set(x, 2, z, G + "reinforced_grate"); R.air(x, 1, z); R.set(x, 0, z, "lava")
            elif 5.5 <= d < 6.5: R.set(x, 2, z, TRIM)
    for x in range(c - 1, c + 2):
        for z in range(c - 1, c + 2): R.set(x, 3, z, "polished_deepslate")
    R.set(c, 4, c, "anvil", facing="north")
    R.stairs(c, 3, c + 2, "north"); R.stairs(c, 3, c - 2, "south"); R.stairs(c + 2, 3, c, "west"); R.stairs(c - 2, 3, c, "east")   # steps up onto the dais
    for (x, z) in ((c - 2, c - 2), (c + 2, c - 2), (c - 2, c + 2), (c + 2, c + 2)): pillar(R, x, z, 3, 6, lamp=True)
    for side in (0, 1):                                                                             # galleries east and west on posts
        x0, x1 = (1, 4) if side == 0 else (20, 23)
        for x in range(x0, x1 + 1):
            for z in range(4, 21): R.set(x, 5, z, "dark_oak_slab", type="top") if not R.get(x, 5, z).endswith(("pillar", "chiseled_deepslate", "soul_lamp", "wall")) else None
        px = x1 if side == 0 else x0
        for z in (4, 8, 12, 16, 20): post(R, px, z, 3, 4, brackets=("north", "south"))
        for z in range(4, 21): R.set(px + (1 if side == 0 else -1), 6, z, "dark_oak_fence") if R.is_air(px + (1 if side == 0 else -1), 6, z) else None
    R.flight(1, 20, "north", 2, 5, width=2, name="dark_oak_stairs"); R.flight(22, 20, "north", 2, 5, width=2, name="dark_oak_stairs")
    for (x, z) in ((c, 4), (c, 20), (4, c), (20, c)): R.hang(x, 9, z, 2)
    sculk(R, [(6, 18), (7, 18), (6, 19), (17, 5), (18, 5)], 2)
    R.door("south", c, 2, main=True)
    for (x, y, z, w) in ((c, 4, c - 1, "sentinel"), (2, 6, 10, "wight"), (22, 6, 14, "wight"), (7, 3, c, "brave"), (17, 3, c, "brave")): R.marker(x, y, z, w)
    return R


def keep_corridor(v=0):
    """A keep corridor (a passage): pillars every two blocks down both walls with lamps between, a runner down its floor, a grate drain."""
    R = room(7, 8, 13, 520, v, fy=1, top=5)
    for z in range(1, 12):
        R.set(3, 1, z, "polished_deepslate" if z % 4 else "chiseled_deepslate")
        if z % 2 == 1:
            for x in (1, 5): pillar(R, x, z, 2, 5, lamp=(z % 4 == 3))
    R.set(3, 1, 6, G + "reinforced_grate")
    R.door("north", 3, 1); R.door("south", 3, 1)
    return R


def keep_stair(v=0):
    """A keep stair (a passage): a stair of deepslate tile climbing four between pillars, a landing half way with a lamp."""
    R = room(7, 12, 13, 521, v, fy=1, top=9)
    R.flight(2, 10, "north", 1, 3, width=3)
    for x in range(2, 5):
        for z in range(5, 8): R.set(x, 3, z, "polished_deepslate")
        for y in (1, 2): R.set(x, y, 6, "deepslate_bricks")
    R.flight(2, 4, "north", 3, 5, width=3)
    for x in range(1, 6):
        for z in range(1, 3):
            for y in range(1, 6): R.mix(x, y, z, BRICK)
            R.set(x, 5, z, "polished_deepslate")
    for z in (3, 7, 11): pillar(R, 1, z, 2, 9); pillar(R, 5, z, 2, 9, lamp=True)
    R.door("north", 3, 5); R.door("south", 3, 1)
    return R


# ---- more of the keep: arenas, traps, climbs (second pass) ----------------------------------------------
LM = "legendary_monsters:"
EB = "eeeabsmobs:"
AST = G + "asterion_"
RUBBLE = [("cobbled_deepslate", 5), ("deepslate_bricks", 3), ("cracked_deepslate_bricks", 3), ("deepslate", 2), ("tuff", 1)]


def rail(R, cells, y, name="dark_oak_fence"):
    """A fence (or wall) rail along [(x, z), ...] at y, each joined to its neighbours in the run, so it reads as a rail, not posts."""
    cs = set(cells)
    for (x, z) in cells:
        if not R.is_air(x, y, z): continue
        R.set(x, y, z, name, **{f: str((x + dx, z + dz) in cs).lower() for f, (dx, dz) in (("north", (0, -1)), ("south", (0, 1)), ("west", (-1, 0)), ("east", (1, 0)))})


def effigy(R, x, z, y):
    """A practice sentinel standing free: reinforced pillar legs, a chiseled body, soul-lantern eyes."""
    R.set(x, y, z, PILLAR, axis="y"); R.set(x, y + 1, z, PILLAR, axis="y"); R.set(x, y + 2, z, "chiseled_deepslate"); R.set(x, y + 3, z, "soul_lantern")


def pell(R, x, z, y, arms="x"):
    """A pell to cut at: a dark oak post, tile-wall arms, a skull for a head."""
    R.set(x, y, z, "dark_oak_log", axis="y"); R.set(x, y + 1, z, "dark_oak_log", axis="y"); R.set(x, y + 2, z, "skeleton_skull", rotation="8")
    for d in (-1, 1):
        ax, az = (x + d, z) if arms == "x" else (x, z + d)
        if R.is_air(ax, y + 1, az): R.set(ax, y + 1, az, "dark_oak_trapdoor", facing={(-1, "x"): "west", (1, "x"): "east", (-1, "z"): "north", (1, "z"): "south"}[(d, arms)], half="top", open="true")


def fire_trap(R, x, y, z, facing, every=70, phase=0):
    """Asterion's fire burst trap (ported) in a wall face at (x, y, z), breathing toward {facing}; its pulse cell is the block behind it."""
    R.set(x, y, z, AST + "fire_burst_trap", facing=facing, triggered="false")
    R.nbt[(x, y, z)] = C({"id": S(AST + "timed_trap"), "PeriodSeconds": I(0)})
    dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[facing]
    if R.is_air(x - dx, y, z - dz): R.set(x - dx, y, z - dz, "deepslate_bricks")
    R.pulse(x - dx, y, z - dz, every, phase, 4)


def dart_trap(R, x, y, z, facing, every=60, phase=0):
    """Eeeab's poison dart trap in an arrow slit at (x, y, z), shooting toward {facing}; its pulse cell is the block behind it."""
    R.set(x, y, z, EB + "redstone_poison_dart_trap", facing=facing, lit="false")
    dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[facing]
    if R.is_air(x - dx, y, z - dz): R.set(x - dx, y, z - dz, "deepslate_bricks")
    R.pulse(x - dx, y, z - dz, every, phase, 4)


def spikes(R, x, y, z, step=True):
    """A Legendary Monsters spike trap set flush in the floor at y: up when stepped on ({step}) or while its pulse cell under it is lit."""
    R.set(x, y, z, LM + "small_spike_trap_block", power_on_step=str(step).lower(), powered="false")


def drill_yard(v=0):
    """The Drill Yard (a miniboss arena): where the keep drilled its sentinels. A long yard of worn tile with a sparring ring sunk a step in its
    middle, roped with reinforced chain between four posts, two pells in it; practice sentinels, a target butt and a stack of iron about the
    yard for cover; spear racks along the south wall. A dark-oak gallery on bracketed posts runs along the north and east walls (stairs up at
    its west end and in the south east corner, the third way out off it), the drill master's box at its north east corner over the yard, the
    yard's stores stacked under it. The elite holds the ring; archers hold the gallery."""
    R = room(23, 10, 19, 530, v, fy=1, top=8)
    # the gallery: a deck at y4 along the north wall (z1-4) and the east wall (x18-21), planks at the joists, slabs between
    for x in range(1, 22):
        for z in range(1, 5):
            if x % 4 == 0: R.set(x, 4, z, "dark_oak_planks")
            else: R.set(x, 4, z, "dark_oak_slab", type="top")
    for x in range(18, 22):
        for z in range(5, 18):
            if z % 4 == 0: R.set(x, 4, z, "dark_oak_planks")
            else: R.set(x, 4, z, "dark_oak_slab", type="top")
    for x in (4, 8, 12, 16): post(R, x, 4, 2, 3, brackets=("west", "east"))
    post(R, 18, 4, 2, 3, brackets=("west", "south"))
    for z in (8, 12): post(R, 18, z, 2, 3, brackets=("north", "south"))
    rail(R, [(x, 4) for x in range(3, 19)] + [(18, z) for z in range(5, 16)], 5)
    for (x, z) in ((1, 5), (2, 5)): R.set(x, 4, z, "dark_oak_planks")                                # the west stair's landing
    R.flight(1, 8, "north", 1, 4, width=2, name="dark_oak_stairs")
    R.flight(15, 16, "east", 1, 4, width=2, name="dark_oak_stairs")
    # the walls: pillars above the gallery on the north, down to the floor on the south and west, lamps in every other
    for x in (3, 7, 11, 15, 19): pillar(R, x, 1, 5, 8, lamp=x in (7, 15))
    for x in (1, 4, 11, 14): pillar(R, x, 17, 2, 8, lamp=x in (4, 14))
    pillar(R, 1, 14, 2, 8, lamp=True)
    for z in (8, 12, 16): pillar(R, 21, z, 5, 8, lamp=z == 12)
    # the sparring ring, sunk a step: rough floor, a runner round it, chained posts at its corners
    for x in range(7, 14):
        for z in range(8, 14):
            R.air(x, 1, z); R.mix(x, 0, z, [("cobbled_deepslate", 4), ("tuff", 2), ("deepslate_tiles", 2), ("cracked_deepslate_tiles", 1)], rng=R.v)
    runner(R, 6, 7, 14, 14, 1)
    for (x, z) in ((6, 7), (14, 7), (6, 14), (14, 14)):
        R.set(x, 2, z, G + "reinforced_polished_deepslate_wall"); R.set(x, 3, z, G + "reinforced_polished_deepslate_wall"); R.set(x, 4, z, "soul_lantern")
    for x in range(7, 14):
        if x != 10: R.set(x, 3, 7, G + "reinforced_chain", axis="x"); R.set(x, 3, 14, G + "reinforced_chain", axis="x")
    for z in range(8, 14):
        if z not in (10, 11): R.set(6, 3, z, G + "reinforced_chain", axis="z"); R.set(14, 3, z, G + "reinforced_chain", axis="z")
    for (x, z) in ((7, 10), (13, 11)): R.set(x, 1, z, "deepslate_tile_slab", type="bottom")             # steps down into it
    pell(R, 9, 10, 1); pell(R, 12, 12, 1, arms="z")
    # the yard: practice sentinels, a target butt, iron stacked, spear racks, worn patches
    effigy(R, 4, 6, 2); effigy(R, 16, 9, 2); effigy(R, 5, 15, 2)
    for (x, y, z) in ((3, 2, 8), (3, 3, 8), (3, 2, 9), (4, 2, 8)): R.set(x, y, z, "target")
    R.set(4, 3, 8, "hay_block") if False else R.set(4, 3, 8, "dark_oak_slab", type="bottom")
    for (x, y, z, n) in ((15, 2, 13, "iron_block"), (16, 2, 13, "raw_iron_block"), (16, 2, 14, "iron_block"), (16, 3, 13, "raw_iron_block"), (15, 2, 14, "barrel")):
        R.set(x, y, z, n, **({"facing": "up"} if n == "barrel" else {}))
    for x in (2, 3, 12, 13):                                                                       # spear racks: tile walls with rods for spears
        R.set(x, 2, 16, "deepslate_tile_wall"); R.set(x, 3, 16, "lightning_rod")
    R.set(5, 2, 16, "grindstone", face="floor", facing="north"); R.set(15, 2, 16, "barrel", facing="up"); R.set(16, 2, 16, "chest", facing="north")
    for (x, z) in ((5, 7), (6, 6), (12, 15), (13, 15), (16, 7), (3, 13), (9, 15), (17, 11)):
        R.set(x, 1, z, R.v.choice(["cobbled_deepslate", "polished_deepslate", "cracked_deepslate_tiles", "tuff"]))
    sculk(R, [(2, 15), (3, 15), (2, 16), (4, 16), (3, 14)], 1)
    R.set(2, 2, 15, "sculk_sensor") if R.is_air(2, 2, 15) else None
    # under the gallery: the yard's stores
    for (x, z) in ((5, 1), (6, 1), (5, 2)): goods(R, x, 2, z, "crate")
    for (x, z) in ((9, 1), (10, 1), (10, 2)): R.set(x, 2, z, "barrel", facing="up")
    R.set(9, 3, 1, "barrel", facing="up"); R.set(13, 2, 1, "chest", facing="south"); R.set(14, 2, 1, "deepslate_tile_wall"); R.set(14, 3, 1, "lightning_rod")
    R.set(2, 3, 1, "cobweb"); R.set(17, 2, 1, "anvil", facing="east")
    for (x, z) in ((21, 6), (21, 7)): R.set(x, 2, z, "barrel", facing="up")
    for (x, z) in ((21, 14), (20, 15)): goods(R, x, 2, z, "crate")
    R.set(21, 2, 15, "raw_iron_block")
    # on the gallery: the drill master's box (lectern, chair, candles, his banner), arrows, crates
    R.set(15, 5, 1, "lectern", facing="south"); R.set(16, 5, 2, "dark_oak_stairs", facing="north"); R.set(14, 5, 1, "dark_oak_slab", type="bottom")
    R.set(14, 6, 1, "candle", candles="3", lit="true") if False else R.set(13, 5, 1, "candle", candles="3", lit="true")
    R.set(16, 6, 1, "black_wall_banner", facing="south")
    R.set(6, 5, 1, "barrel", facing="up"); R.set(10, 5, 1, "barrel", facing="up"); goods(R, 21, 5, 6, "crate"); R.set(21, 5, 14, "barrel", facing="up")
    R.set(20, 5, 17, "barrel", facing="up")
    # light: lanterns on chains over the yard and the ring, lanterns hung under the gallery
    R.hang(10, 8, 11, 3); R.hang(4, 8, 12, 2); R.hang(13, 8, 6, 1)
    for (x, z) in ((7, 2), (14, 3), (20, 10)): R.set(x, 3, z, "soul_lantern", hanging="true")
    R.door("west", 11, 1); R.door("south", 8, 1); R.door("east", 10, 4)
    for (x, y, z, w) in ((10, 1, 11, "sentinel"), (6, 5, 2, "wight"), (12, 5, 3, "wight"), (20, 5, 8, "wight"), (4, 2, 11, "brave"), (16, 2, 6, "slated"), (11, 2, 15, "slated")):
        R.marker(x, y, z, w)
    return R


def chain_bridge(v=0):
    """The Chained Bridge (a miniboss arena): a cleft under the keep, its floor gone to sculk eight blocks down, crossed north to south by a
    bridge of grates slung on reinforced chains from the vault, a stone pier at mid-span where the elite waits. Landings at both ends and narrow
    ledges along the walls go round; a stair down the east ledge and a ladder on the west reach the pit, and the pit's own way out is at its
    west foot. On the second and third waves stretches of the bridge give way (crumble) and the fight goes to the ledges or the pit."""
    R = room(19, 15, 23, 531, v, fy=1, top=12)
    pit = lambda x, z: 4 <= x <= 14 and 4 <= z <= 18
    for x in range(1, 18):                                                                          # ledges and landings, solid to the bridge's level
        for z in range(1, 22):
            if pit(x, z): continue
            for y in range(2, 8): R.mix(x, y, z, BRICK)
            edge = any(pit(x + dx, z + dz) for dx in (-1, 0, 1) for dz in (-1, 0, 1))
            R.set(x, 8, z, TRIM if edge else R.r.choice(["deepslate_tiles", "deepslate_tiles", "polished_deepslate", "cracked_deepslate_tiles"]))
    for x in range(4, 15):                                                                          # the pit's floor: sculk over rubble
        for z in range(4, 19):
            R.mix(x, 1, z, [("sculk", 6), ("deepslate", 2), ("cobbled_deepslate", 2), ("deepslate_tiles", 1)], rng=R.v)
    for (x, z) in ((3, 9), (3, 10), (15, 6), (15, 15), (15, 16), (9, 19), (10, 3)):                 # the ledges' faces broken back here and there
        for y in range(5, 8): R.air(x, y, z)
    # the pier at mid-span: reinforced brick, pillar corners with lamps, a chiseled cap
    for x in range(7, 12):
        for z in range(9, 14):
            for y in range(1, 8):
                corner = x in (7, 11) and z in (9, 13)
                R.set(x, y, z, PILLAR if corner else G + "reinforced_deepslate_bricks", **({"axis": "y"} if corner else {}))
            R.set(x, 8, z, "chiseled_deepslate" if (x in (7, 11) and z in (9, 13)) else "polished_deepslate")
    for (x, z) in ((7, 9), (11, 13), (7, 13), (11, 9)): R.set(x, 5, z, G + "soul_lamp")
    for (x, z) in ((7, 9), (11, 9), (7, 13), (11, 13)):
        R.set(x, 9, z, G + "reinforced_polished_deepslate_wall")
        for y in range(10, 13): R.set(x, y, z, G + "reinforced_chain", axis="y")
    R.set(9, 9, 11, "grindstone", face="floor", facing="north") if False else R.set(9, 9, 13, "dark_oak_log", axis="x")   # the bridge's winch drum
    R.set(8, 9, 13, G + "reinforced_chain", axis="x"); R.set(10, 9, 13, G + "reinforced_chain", axis="x")
    # the bridge: three grates wide, hung from chains on posts every two
    for z in range(4, 19):
        if 9 <= z <= 13: continue
        for x in (8, 9, 10): R.set(x, 8, z, G + "reinforced_grate")
        if z % 2 == 1:
            for x in (7, 11):
                R.set(x, 8, z, "polished_deepslate_slab", type="top"); R.set(x, 9, z, G + "reinforced_polished_deepslate_wall")
                for y in range(10, 13): R.set(x, y, z, G + "reinforced_chain", axis="y")
    for (x, z) in ((9, 6), (9, 16)): R.set(x, 7, z, "soul_lantern", hanging="true")
    R.event(9, 8, 6, "crumble r=1 depth=1 at=2", G + "reinforced_grate")
    R.event(9, 8, 16, "crumble r=1 depth=1 at=3", G + "reinforced_grate")
    # the way down: a stair along the east ledge, a ladder on the west, the pit's door at its west foot
    for x in (13, 14):
        for z in (9, 10):
            for y in range(1, 8): R.mix(x, y, z, BRICK)
            R.set(x, 8, z, "polished_deepslate")
    R.flight(13, 17, "north", 1, 8, width=2)
    R.ladder(4, 12, 1, 8, "east")
    for x in (1, 2, 3):
        for z in (15, 16, 17):
            for y in (2, 3, 4): R.air(x, y, z)
    for z in (14, 18): R.set(3, 2, z, PILLAR, axis="y"); R.set(3, 3, z, PILLAR, axis="y"); R.set(3, 4, z, PILLAR, axis="y")
    for z in range(14, 19): R.set(3, 5, z, TRIM)
    # the walls above the ledges: pillars every three with lamps, chains looped between
    for x in (1, 4, 14, 17):
        for z in (1, 21):
            if not (abs(x - 9) <= 2): pillar(R, x, z, 9, 12, lamp=x in (4, 14))
    for z in (4, 7, 13, 18):
        pillar(R, 1, z, 9, 12, lamp=z in (7, 18)); pillar(R, 17, z, 9, 12, lamp=z in (4, 13))
    # the pit: the sculk's heart, sensors, a shrieker, bones, a fallen sentinel, fallen grates, webs
    R.set(6, 2, 15, "sculk_catalyst"); R.set(12, 2, 6, "sculk_shrieker", can_summon="false", shrieking="false")
    for (x, z) in ((5, 7), (11, 16), (7, 5)): R.set(x, 2, z, "sculk_sensor")
    for (x, z, a) in ((5, 10, "x"), (6, 10, "x"), (5, 11, "z")): R.set(x, 2, z, "bone_block", axis=a)
    R.set(6, 2, 11, "skeleton_skull", rotation="3"); R.set(12, 2, 9, "skeleton_skull", rotation="11")
    R.set(12, 2, 14, PILLAR, axis="z"); R.set(12, 2, 15, PILLAR, axis="z"); R.set(12, 2, 16, "chiseled_deepslate")
    for (x, z) in ((8, 7), (9, 7), (10, 17)): R.set(x, 2, z, G + "reinforced_grate")
    for (x, z) in ((4, 5), (14, 5), (4, 17), (13, 4)): R.set(x, 2, z, "cobweb")
    for (x, y, z) in ((5, 3, 4), (6, 4, 4), (4, 3, 8), (14, 4, 7), (8, 3, 18), (14, 3, 12), (4, 5, 13)):
        if R.is_air(x, y, z): R.set(x, y, z, "sculk_vein", north=str(z == 4).lower(), south=str(z == 18).lower(), west=str(x == 4).lower(), east=str(x == 14).lower())
    for (x, z) in ((4, 9), (5, 9), (4, 14), (14, 8)): R.set(x, 2, z, R.r.choice(RUBBLE)[0])
    # the ledges' and landings' dressing: barrels, crates, a winch, the keepers' gear
    for (x, z) in ((2, 2), (3, 1)): R.set(x, 9, z, "barrel", facing="up")
    goods(R, 16, 9, 2, "crate"); goods(R, 15, 9, 1, "crate"); R.set(16, 9, 20, "barrel", facing="up"); R.set(1, 9, 20, "chest", facing="east")
    R.set(2, 9, 6, "dark_oak_log", axis="z"); R.set(2, 9, 7, G + "reinforced_chain", axis="z")
    R.set(16, 9, 14, "anvil", facing="north"); R.set(1, 9, 12, "cobweb")
    for (x, z) in ((5, 3), (13, 19)): R.set(x, 9, z, "deepslate_tile_wall")
    R.hang(4, 12, 11, 2); R.hang(14, 12, 11, 2); R.hang(9, 12, 7, 4); R.hang(9, 12, 15, 4)
    R.door("north", 9, 8); R.door("south", 9, 8); R.door("west", 16, 1)
    for (x, y, z, w) in ((9, 9, 11, "sentinel"), (2, 9, 2, "wight") if False else (3, 9, 3, "wight"), (15, 9, 19, "wight"), (2, 9, 11, "brave"), (16, 9, 8, "slated"),
                         (8, 2, 15, "slated"), (10, 2, 8, "haunter")):
        R.marker(x, y, z, w)
    return R




def chapter_house(v=0):
    """The Chapter House (a miniboss arena): where the keep's masters met. A square hall round one great cluster of pillars, dark-oak beams
    fanning from it to the walls; the floor steps down twice toward the cluster (a walk round the walls three up, a ring two up, the sunk
    floor where the sculk has come in); deepslate benches along the walk behind Archaion's parapet; a dark-oak gallery over the north side,
    climbed by a stair on the east walk. Doors: the walk (south and west), the gallery (north). Variant b's sculk has spread up the steps."""
    R = room(21, 14, 21, 813, v, 1, 12)
    for x in range(1, 20):
        for z in range(1, 20):
            ring = min(x, z, 20 - x, 20 - z)
            h = 3 if ring <= 3 else 2 if ring <= 5 else 1
            for y in range(2, h + 1): R.mix(x, y, z, BRICK)
            if h > 1: R.mix(x, h, z, TILE)
    runner(R, 6, 6, 14, 14, 1)
    for (x0, z0, f) in ((10, 3, "south"), (10, 17, "north"), (3, 10, "east"), (17, 10, "west")):            # steps down on each side
        dx, dz = {"south": (0, 1), "north": (0, -1), "east": (1, 0), "west": (-1, 0)}[f]
        for s in (-1, 0, 1):
            x, z = x0 + (s if dz else 0), z0 + (s if dx else 0)
            R.set(x + dx, 3, z + dz, "deepslate_tile_stairs", facing=OPP_[f]); R.set(x + 2 * dx, 2, z + 2 * dz, "deepslate_tile_stairs", facing=OPP_[f])
            R.air(x + dx, 4, z + dz)
    # the cluster: 3x3 of reinforced pillars, lamps in its faces, beams to the walls
    for x in range(9, 12):
        for z in range(9, 12): pillar(R, x, z, 2, 12, lamp=(x + z) % 2 == 1, cap=None)
    for (a, b, c, d) in ((10, 1, 10, 8), (10, 12, 10, 19), (1, 10, 8, 10), (12, 10, 19, 10)):
        for x in range(min(a, c), max(a, c) + 1):
            for z in range(min(b, d), max(b, d) + 1): R.set(x, 12, z, "dark_oak_log", axis="x" if b == d else "z")
    for (x, z, f) in ((10, 8, "south"), (10, 12, "north"), (8, 10, "east"), (12, 10, "west")):
        R.set(x, 11, z, "dark_oak_stairs", facing=f, half="top")
    # the walk: benches against the walls, parapet on its lip (gaps at the steps), pillars in the walls
    wall_rhythm(R, 3, 11, step=4, lamps=2, skip=((10, 0), (0, 10), (10, 20), (18, 7), (18, 8)))
    lip = [(x, 3) for x in range(3, 18)] + [(x, 17) for x in range(3, 18)] + [(3, z) for z in range(4, 17)] + [(17, z) for z in range(4, 17)]
    parapet(R, [(x, z) for (x, z) in lip if abs(x - 10) > 1 and abs(z - 10) > 1], 4)
    for a in range(5, 16, 3):
        for (x, z, f) in ((a, 1, "south"), (a, 19, "north"), (1, a, "east")):
            if abs(a - 10) > 1 and R.is_air(x, 4, z): R.set(x, 4, z, "deepslate_tile_stairs", facing=f)
    # the gallery over the north walk: a dark-oak deck on posts, brackets, a stair up the east walk
    for x in range(4, 20):
        for z in range(1, 4): R.set(x, 8, z, "dark_oak_planks" if (x + z) % 3 else "dark_oak_slab", **({} if (x + z) % 3 else {"type": "top"}))
    for x in (4, 8, 12, 16): post(R, x, 4, 3, 7, brackets=("north",))
    for x in range(4, 18): R.set(x, 9, 3, "dark_oak_fence") if R.is_air(x, 9, 3) else None
    R.flight(18, 8, "north", 3, 8, width=2, name="dark_oak_stairs")
    R.set(6, 9, 1, "lectern", facing="south"); R.set(14, 9, 2, "barrel", facing="up"); R.set(11, 9, 1, "chiseled_bookshelf", facing="south")
    for x in (9, 10, 12, 13): R.set(x, 9, 1, "bookshelf")
    # the sunk floor: sculk round the cluster (up the steps in b), an Archaic effigy, the masters' table
    near = [(x, z) for x in range(6, 15) for z in range(6, 15) if not (8 <= x <= 12 and 8 <= z <= 12) and (x * 7 + z * 3) % 4 != 0]
    sculk(R, near if v == 0 else near + [(x, z) for x in range(4, 17) for z in (4, 5, 15, 16) if (x + z) % 3 == 0], 1)
    R.set(7, 2, 13, "sculk_catalyst"); R.set(13, 2, 7, "sculk_sensor")
    for (x, z) in ((7, 7), (13, 13)): R.set(x, 2, z, "chiseled_deepslate")
    for (x, z) in ((5, 5), (15, 15), (5, 15), (15, 5)): R.hang(x, 11, z, 3)
    R.door("south", 10, 3); R.door("west", 10, 3); R.door("north", 12, 8)
    for (x, y, z, w) in ((10, 2, 7, "sentinel"), (7, 2, 11, "brave"), (13, 2, 9, "brave"), (2, 4, 6, "wight"), (17, 4, 14, "wight"), (8, 9, 2, "grimoray")):
        R.marker(x, y, z, w)
    return R


OPP_ = {"north": "south", "south": "north", "west": "east", "east": "west"}


def murder_gate(v=0):
    """The Murder Gate (a trap room): the keep's gate passage. A long passage under a vault between two raised portcullises; murder holes in
    the vault drop fire on a pulse (dispensers), dart traps shoot from slits in the west wall, and spike traps rise in the floor between the
    gates; a defenders' gallery runs along the east side over it all behind a parapet with arrow loops, climbed by a stair at the south end.
    Doors: the passage's ends (north and south), the gallery (east). Variant b: the fire comes from the slits and the darts from the vault."""
    R = room(13, 12, 25, 814, v, 1, 10)
    for z in range(1, 24):
        for y in range(2, 11): R.mix(1, y, z, BRICK)
        for x in range(8, 12):
            for y in range(2, 6): R.mix(x, y, z, BRICK)
            R.mix(x, 6, z, TILE)
    runner(R, 2, 1, 7, 23, 1)
    # the gallery's parapet with loops, its posts and the vault's ribs
    for z in range(1, 24):
        if not 16 <= z <= 18: R.set(8, 7, z, G + "reinforced_polished_deepslate_wall" if z % 3 else "deepslate_tile_wall")
    for z in (4, 10, 16, 22): pillar(R, 8, z, 7, 10, lamp=(z % 4 == 2))
    for z in range(2, 23, 4):
        for x in range(2, 8): R.set(x, 10, z, TRIM)
    # the portcullises: reinforced bars hung across the passage four up (raised), their chains
    for z in (7, 15):
        for x in range(2, 8):
            for y in (6, 7, 8): R.set(x, y, z, G + "reinforced_bars")
            R.set(x, 9, z, G + "reinforced_chain", axis="y")
    # the traps: murder holes in the vault (dispensers of fire charges), dart slits in the west wall, spikes in the floor
    fire_item, dart_side = ("minecraft:fire_charge", True) if v == 0 else ("minecraft:arrow", False)
    for (x, z) in ((4, 9), (5, 11), (4, 13)):
        R.dispenser(x, 10, z, "down", fire_item); R.pulse(x, 11, z, 80, z * 9 % 80, 4, 2)
    for z in (4, 10, 12, 19):
        if dart_side: dart_trap(R, 1, 3, z, "east", 60, z * 7 % 60)
        else: fire_trap(R, 1, 3, z, "east", 70, z * 5 % 70)
    for (x, z) in ((3, 9), (6, 9), (3, 12), (6, 12), (4, 10), (5, 13)):
        spikes(R, x, 1, z, step=False); R.pulse(x, 0, z, 50, (x + z) * 7 % 50, 20, 1)
    # the gallery: stair up at the south, racks and barrels, the portcullis winches
    R.flight(7, 22, "north", 1, 6, width=1, name="deepslate_tile_stairs")
    R.set(7, 6, 17, "polished_deepslate")
    for (x, z) in ((11, 7), (11, 15)): R.set(x, 7, z, "grindstone", face="floor", facing="west"); R.set(10, 7, z, G + "reinforced_chain", axis="x")
    for z in (3, 11, 19): goods(R, 11, 7, z, "barrel"); goods(R, 11, 7, z + 1, "crate")
    for z in (5, 13): R.set(10, 7, z, "dark_oak_fence"); R.set(10, 8, z, "lightning_rod", facing="up")
    for z in (3, 20): R.hang(4, 9, z, 2)
    R.door("north", 4, 1); R.door("south", 4, 1); R.door("east", 20, 6)
    for (x, y, z, w) in ((4, 2, 3, "slated"), (5, 2, 20, "slated"), (10, 7, 9, "wight"), (10, 7, 17, "wight")): R.marker(x, y, z, w)
    return R


def spike_hall(v=0):
    """The Spike Hall (a trap room): the sentinels' proving floor. A grid of spike traps set in the tile between lanes of polished deepslate
    (the safe lines, which turn), under a colonnade along both sides two up whose pillars breathe fire on a pulse; the proving dais at the
    north, a lever shrine on it. Doors: the floor (south), the colonnades (west and east). Variant b: the lanes run the other way."""
    R = room(17, 10, 19, 815, v, 1, 8)
    for z in range(1, 18):
        for x in list(range(1, 4)) + list(range(13, 16)):
            R.mix(x, 2, z, BRICK); R.mix(x, 3, z, TILE)
    for x in range(4, 13):
        for z in range(1, 4): R.mix(x, 2, z, BRICK); R.mix(x, 3, z, TILE)
    lanes = set([(8, z) for z in range(4, 18)] + [(x, 8) for x in range(4, 9)] + [(5, z) for z in range(8, 13)] + [(x, 12) for x in range(5, 12)] + [(11, z) for z in range(4, 13)]) \
        if v == 0 else set([(6, z) for z in range(4, 18)] + [(x, 10) for x in range(6, 12)] + [(11, z) for z in range(4, 11)] + [(x, 6) for x in range(9, 12)] + [(9, z) for z in range(4, 7)])
    for x in range(4, 13):
        for z in range(4, 18):
            if (x, z) in lanes: R.set(x, 1, z, "polished_deepslate")
            elif (x + z) % 2 == 0:
                spikes(R, x, 1, z, step=True); R.pulse(x, 0, z, 60, (x * 3 + z * 5) % 60, 20, 1)
    # the colonnades' pillars, fire traps facing into the floor
    for z in range(5, 18, 4):
        for (x, f) in ((3, "east"), (13, "west")):
            pillar(R, x, z, 4, 8, lamp=False)
    for i, z in enumerate((7, 11, 15)):
        for (x, f) in ((3, "east"), (13, "west")):
            R.set(x, 4, z, "polished_deepslate"); fire_trap(R, x, 5, z, f, 70, (i * 23 + (x == 13) * 35) % 70)
    parapet(R, [(3, z) for z in range(4, 18) if z % 4 != 1 and z not in (7, 11, 15)] + [(13, z) for z in range(4, 18) if z % 4 != 1 and z not in (7, 11, 15)], 4)
    for x in range(4, 13): R.set(x, 4, 3, G + "reinforced_polished_deepslate_wall") if x not in (7, 8, 9) else None
    for x in (7, 8, 9): R.set(x, 2, 4, "deepslate_tile_stairs", facing="north")
    R.set(4, 2, 17, "deepslate_tile_stairs", facing="west"); R.set(12, 2, 17, "deepslate_tile_stairs", facing="east")
    # the dais: the lever shrine, effigies, a soul lantern
    R.set(8, 4, 1, "chiseled_deepslate"); R.set(8, 5, 1, "lever", face="floor", facing="south"); R.set(7, 4, 1, G + "soul_lamp"); R.set(9, 4, 1, G + "soul_lamp")
    effigy(R, 5, 2, 4); effigy(R, 11, 2, 4)
    for (x, z) in ((2, 2), (14, 2), (2, 16), (14, 16)): goods(R, x, 4, z, "barrel")
    wall_rhythm(R, 3, 8, step=4, lamps=2, skip=((8, 18), (0, 9), (16, 9)))
    for z in (8, 14): R.hang(8, 7, z, 2)
    R.door("south", 8, 1); R.door("west", 9, 3); R.door("east", 9, 3)
    for (x, y, z, w) in ((2, 4, 6, "wight"), (14, 4, 12, "wight"), (8, 4, 2, "sentinel"), (8, 2, 15, "slated")): R.marker(x, y, z, w)
    return R


def stair_tower(v=0):
    """The Stair Tower (vertical): a square tower round a core of reinforced pillars, a stair of deepslate tile climbing its walls in three
    runs to landings at each storey, library shelves on the walls between the runs, a soul lantern hung down the middle. Doors: the foot
    (west), the first landing (east), the top (west). Variant b: the shelves are fallen and sculk has climbed the core."""
    R = room(13, 23, 13, 816, v, 1, 21)
    for x in range(5, 8):
        for z in range(5, 8): pillar(R, x, z, 2, 21, lamp=(x + z) % 2 == 1 and v == 0, cap=None)
    R.flight(3, 10, "east", 1, 6, width=2, name="deepslate_tile_stairs")
    for x in range(8, 12):
        for z in range(8, 12):
            for y in range(2, 6): R.mix(x, y, z, BRICK)
            R.mix(x, 6, z, TILE)
    R.flight(10, 7, "north", 6, 11, width=2, name="deepslate_tile_stairs")
    for x in range(7, 12):
        for z in (1, 2): R.mix(x, 11, z, TILE); R.set(x, 10, z, "dark_oak_stairs", facing="south", half="top") if x % 2 and z == 2 else None
    R.flight(6, 2, "west", 11, 16, width=2, name="deepslate_tile_stairs")
    for z in range(1, 6): R.mix(1, 16, z, TILE)
    for z in range(3, 6): R.mix(2, 16, z, TILE)
    for z in (3, 5): R.set(2, 15, z, "dark_oak_stairs", facing="east", half="top")
    # rails on the runs' open sides, the landings' parapets
    for x in range(3, 8): R.set(x, 2 + (x - 3) + 1, 9, "dark_oak_fence") if R.is_air(x, 2 + (x - 3) + 1, 9) else None
    for z in range(3, 8): R.set(9, 7 + (7 - z) + 1, z, "dark_oak_fence") if R.is_air(9, 7 + (7 - z) + 1, z) else None
    parapet(R, [(x, 7) for x in range(8, 10)] + [(8, z) for z in range(8, 12) if z not in (9, 10)], 7)
    parapet(R, [(3, z) for z in range(3, 6)], 17)
    # shelves on the walls between the runs, crates on the landings
    for (x, z, y) in ((1, 3, 2), (1, 4, 2), (1, 8, 2), (11, 3, 7), (11, 5, 7), (4, 11, 12), (7, 11, 12), (11, 9, 14), (11, 10, 14), (5, 1, 18), (8, 1, 18)):
        for k in range(3):
            if R.is_air(x, y + k, z): R.set(x, y + k, z, "bookshelf" if v == 0 or k == 0 else "air")
    for (x, y, z) in ((10, 7, 10), (9, 12, 1), (1, 17, 5)): goods(R, x, y, z, "crate")
    if v == 1:
        sculk(R, [(x, z) for x in range(2, 5) for z in range(2, 9)], 1)
        for y in range(2, 14, 3): R.set(4, y, 6, "sculk_vein", east="true") if R.is_air(4, y, 6) else None
    R.hang(9, 20, 9, 4); R.hang(3, 20, 3, 3)
    R.door("west", 7, 1); R.door("east", 9, 6); R.door("west", 3, 16)
    for (x, y, z, w) in ((3, 2, 4, "slated"), (9, 7, 9, "brave"), (9, 12, 2, "wight"), (2, 17, 2, "grimoray")): R.marker(x, y, z, w)
    return R


def archive_stack(v=0):
    """The Archive Stack (vertical): the keep's records, stacked. Three decks of dark oak climb the room in a turning stack round an open
    middle (the library's joinery: doubled posts with brackets, decks with fence rails, shelves between), each deck over a different side,
    joined by stairs and a ladder up the shelves; reading desks under the lowest. Doors: the floor (south), the second deck (east), the top
    deck (north). Variant b has lost the top deck's rails to sculk."""
    R = room(17, 18, 17, 817, v, 1, 16)
    decks = [(1, 11, 15, 15, 5), (12, 1, 15, 15, 9), (1, 1, 15, 4, 13)]
    for (x0, z0, x1, z1, y) in decks:
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1): R.set(x, y, z, "dark_oak_planks" if (x + z) % 4 else "dark_oak_slab", **({} if (x + z) % 4 else {"type": "top"}))
    for (x, z, y0, y1, br) in ((4, 11, 2, 4, ("north",)), (8, 11, 2, 4, ("north",)), (12, 11, 2, 8, ("north", "west")), (12, 5, 2, 8, ("west",)),
                               (4, 4, 2, 12, ("south",)), (8, 4, 2, 12, ("south",)), (12, 4, 10, 12, ("south",))):
        post(R, x, z, y0, y1, brackets=br)
    R.flight(2, 7, "south", 1, 5, width=2, name="dark_oak_stairs")
    R.flight(9, 14, "east", 5, 9, width=2, name="dark_oak_stairs")
    R.flight(13, 5, "north", 9, 13, width=2, name="dark_oak_stairs")
    rails = [(x, 11) for x in range(3, 12)] + [(12, z) for z in range(1, 11)] + [(x, 4) for x in range(1, 13)]
    for (x, z) in rails:
        for (x0, z0, x1, z1, y) in decks:
            if x0 <= x <= x1 and z0 <= z <= z1 and R.is_air(x, y + 1, z) and (v == 0 or y < 13): R.set(x, y + 1, z, "dark_oak_fence")
    # shelves on the walls under and over the decks; desks; ladders up the shelves
    for (x, z) in [(x, 15) for x in range(2, 9)] + [(15, z) for z in range(2, 10)] + [(x, 1) for x in range(5, 12)]:
        for y in range(2, 5):
            if R.is_air(x, y, z): R.set(x, y, z, "bookshelf" if (x + z + y) % 5 else "chiseled_bookshelf", **({} if (x + z + y) % 5 else {"facing": "south" if z == 1 else "north" if z == 15 else "west"}))
    for x in (4, 7):
        R.set(x, 2, 8, "dark_oak_slab", type="top"); R.set(x, 3, 8, "lectern", facing="north") if x == 4 else R.set(x, 3, 8, "candle", candles=3, lit="true")
        R.set(x, 2, 9, "dark_oak_stairs", facing="north")
    for (x, y, z) in ((14, 10, 8), (3, 14, 2), (10, 14, 3), (13, 10, 13), (2, 6, 13)): goods(R, x, y, z, "crate" if x % 2 else "barrel")
    R.set(6, 14, 2, "lectern", facing="south"); R.set(9, 6, 14, "lectern", facing="north")
    if v == 1: sculk(R, [(x, z) for x in range(1, 16) for z in (1, 2)], 13, veins=False)
    for (x, z) in ((7, 7), (9, 9)): R.hang(x, 15, z, 5)
    sculk(R, [(x, z) for x in range(5, 11) for z in range(6, 10) if (x + z) % 3 == 0], 1)
    R.door("west", 8, 1)
    R.door("east", 7, 9); R.door("north", 8, 13)
    for (x, y, z, w) in ((8, 2, 7, "slated"), (6, 6, 13, "wight"), (14, 10, 6, "wight"), (8, 14, 3, "haunter"), (3, 2, 9, "brave")): R.marker(x, y, z, w)
    return R


ROOMS = {"scriptorium": scriptorium, "cell_row": cell_row, "ore_store": ore_store, "sentinel_hall": sentinel_hall, "armory": armory, "pump_room": pump_room,
         "smithy": smithy, "sculk_vault": sculk_vault, "sentinel_forge": sentinel_forge, "keep_corridor": keep_corridor, "keep_stair": keep_stair,
         "drill_yard": drill_yard, "chain_bridge": chain_bridge, "chapter_house": chapter_house, "murder_gate": murder_gate,
         "spike_hall": spike_hall, "stair_tower": stair_tower, "archive_stack": archive_stack}
PASSAGES = {"keep_corridor", "keep_stair"}
CHECK = {"cell_row": dict(min_reach=0.6, show=("flat",)), "ore_store": dict(show=("flat",)), "sculk_vault": dict(show=("quiet", "flat")), "sentinel_forge": dict(max_open=0.25),
         **{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}}                                                          # its barred cells are floor no one reaches, by design

if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        R = ROOMS[name](0)
        if "quiet" not in CHECK.get(name, {}).get("show", ()): auto_markers(R)
        check(R, name, **{"max_open": 0.15, **CHECK.get(name, {})})
        R.write(FOLDER, name, path=os.path.join(o.draft, name + ".nbt") if o.draft else None)
