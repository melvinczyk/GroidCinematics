"""More Frozen Prison rooms (docs/delve/frozen.md): the barracks, kitchen, torture chamber, gallows court, frozen lake, watch stair and reliquary,
in the manner make_frozen_rooms.py describes. No size limit: the lake and the barracks are big on purpose, for fights that need room to move.

    python3 tools/make_frozen_more.py [room ...] [--draft DIR]      (from GroidWorld/)
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_frozen_rooms as F
import delve_decor as dec
from make_frozen_rooms import (room, terrain, tiles, post, beam, bars, lantern, brazier, icicle, drift, ice, cot, shackles, frame, glaciate,
                               spike, table, post_lamp, STEEL, STAIR, TILE, BRICK, CA)
from delve_kit import check


def barracks(v=0):
    """The Guard Barracks: a long bunk hall for the prison's watch. Two rows of bunk bays split off an aisle by low walls and posts, a long
    table down the aisle; at the east end a loft (the officers' room: a table, shelves, a brazier, banners) over a steel rail, reached by a
    stair from the aisle. Doors: west (the aisle), south (a bay's end), east (the loft). Variant b: the south bays are cleared into a
    brawl pit of sparring stones and the officers' table is overturned."""
    W, Ht, D = 27, 10, 19
    R = room(W, Ht, D, 801, v)
    rows = ["#" * 27] + ["#" + "1" * 16 + "4" * 9 + "#"] * 17 + ["#" * 27]
    terrain(R, rows, {"1": (1, TILE, 7), "4": (4, TILE, 5)})
    for x in range(17, 26):
        for z in range(1, 18): R.mix(x, 4, z, TILE)
    R.flight(12, 9, "east", 1, 4, width=3, name=STAIR)
    for z in range(1, 18):
        if not 8 <= z <= 10: R.set(17, 5, z, STEEL)
    for z in (1, 17): post(R, 17, z, 5, 8)
    # the bays: north bays z1-5, south bays z13-17, split from the aisle by low walls with a gap every fourth
    for z in (6, 12):
        for x in range(2, 16):
            if x % 5 not in (0, 1): R.set(x, 2, z, CA + "frosted_stone_brick_wall")
            if x % 5 == 2: post(R, x, z, 2, 4) if x < 15 else None
    for x in range(3, 16, 4):
        if v == 0 or x < 7:
            cot(R, x, 1, 2, "x"); cot(R, x, 1, 4, "x")
        if v == 0 or x < 7: cot(R, x, 1, 14, "x"); cot(R, x, 1, 16, "x")
    if v == 1:
        for (x, z) in ((5, 14), (9, 15), (12, 14), (8, 16)): R.set(x, 1, z, "polished_andesite"); R.set(x, 2, z, "iron_bars") if (x + z) % 2 == 0 else None
        R.set(4, 2, 9, "spruce_slab", type="top"); R.set(5, 3, 9, "spruce_slab", type="bottom")
    else:
        table(R, 3, 9, 10, 9, 1, v)
    if v == 1: table(R, 20, 9, 22, 9, 4, v)
    # the loft: table, shelves on the east wall, brazier, banners
    if v == 0: table(R, 19, 8, 19, 10, 4, v)
    for z in (4, 7, 11, 14): dec.shelf(R, 25, 6, z, "west", z)
    for z in (3, 15): R.set(25, 5, z, "spruce_planks"); R.set(25, 6, z, "spruce_planks")
    brazier(R, 23, 5, 5) if v == 0 else brazier(R, 23, 5, 13)
    for (x, z) in ((6, 9), (14, 9), (21, 6), (21, 12)): lantern(R, x, 8, z, 1 if x > 17 else 2)
    for (x, z) in ((2, 8), (2, 10)): dec.sack(R, x, 1, z)
    dec.crates(R, 25, 5, 16, 2); dec.crates(R, 25, 5, 2, 2); dec.crates(R, 1, 1, 17, 2)
    dec.candles(R, 8, 2, 9) if v == 0 else None
    for (x, z, n) in ((6, 8, 2), (11, 10, 2), (20, 7, 1)): icicle(R, x, 9, z, n)
    dec.web(R, 1, 7, 1); dec.web(R, 1, 7, 17)
    frame(R, 1, 1, 25, 17, 1, 8, step=6, skip=[(1, 9), (13, 17), (25, 9)])
    R.door("west", 9, 1); R.door("south", 6, 1); R.door("east", 9, 4)
    for (x, y, z, w) in ((8, 1, 9, "melee"), (4, 1, 3, "melee"), (13, 1, 15, "melee"), (21, 4, 4, "ranged"), (21, 4, 14, "ranged"), (14, 1, 3, "skirmisher")): R.marker(x, y, z, w)
    return R


def kitchen(v=0):
    """The Frozen Kitchen: the cooks' hall, half-buried in a drift that fell through the roof. A hearth wall of furnaces and smokers with a
    cauldron stew; a butchers' block with hooks; at the north a cold store sunk two below the hall behind a steel screen, reached by a stair,
    its shelves of barrels and dried stores and a stack of cut ice. Doors: south (the hall), west (the larders), north (the cold store).
    Variant b: the drift has buried the hall's west half and the cold store's ice has spilled across it."""
    W, Ht, D = 17, 11, 23
    R = room(W, Ht, D, 802, v)
    rows = ["#" * 17] + ["#" + "1" * 15 + "#"] * 6 + ["#" * 7 + "s" * 3 + "#" * 7] * 2 + ["#" + "3" * 15 + "#"] * 13 + ["#" * 17]
    terrain(R, rows, {"1": (1, TILE, 7), "s": (1, BRICK, 8), "3": (3, TILE, 6)})
    R.flight(7, 7, "south", 1, 3, width=3, name=STAIR)
    for x in range(1, 16):                                               # the steel screen between the store and the hall
        if x not in (7, 8, 9) and x % 3: bars(R, [(x, 6)], 2, 3)
    for x in (4, 12): post(R, x, 6, 2, 6)
    for x in (3, 5, 11, 13):                                             # provisions hung from the store's ceiling
        for y in (7, 6, 5): R.set(x, y, 2, "chain", axis="y")
        R.set(x, 4, 2, "dried_kelp_block")
    for x in (2, 3, 13, 14):
        R.set(x, 2, 4, "barrel", facing="up")
    R.set(2, 2, 5, "barrel", facing="up"); R.set(14, 2, 5, "barrel", facing="up")
    for (x, z) in ((1, 1), (2, 1), (1, 2), (1, 3)):                      # cut ice in the store's corner
        for k in range(2 + (x + z) % 2): R.set(x, 2 + k, z, "packed_ice" if k else "blue_ice")
    # the hearth along the east wall
    for z in range(11, 20, 2):
        R.set(15, 4, z, "furnace" if z % 4 == 3 else "smoker", facing="west", lit="true")
        R.set(15, 5, z, "smoker" if z % 4 == 3 else "furnace", facing="west", lit="false")
    for z in (12, 14, 16, 18): R.set(15, 4, z, "polished_andesite"); R.set(15, 5, z, "polished_andesite")
    R.set(14, 4, 15, "cauldron"); R.set(14, 4, 13, "campfire", lit="true", facing="west")
    for y in range(6, 10):
        for z in range(10, 21): R.mix(15, y, z, BRICK)
    # the butchers' block, hooks over it
    for x in range(5, 10):
        for z in (14, 15): R.set(x, 4, z, "spruce_slab", type="top")
    for x in (5, 9): R.set(x, 4, 13, "spruce_stairs", facing="south"); R.set(x, 4, 16, "spruce_stairs", facing="north")
    for x in (6, 8):
        for y in (9, 8, 7): R.set(x, y, 14, "chain", axis="y")
        R.set(6 + (x == 8) * 0, 6, 14, "iron_bars")
    # the drift
    for (x, z, h) in ((2, 11, 3), (3, 12, 2), (2, 13, 2), (1, 14, 4), (2, 15, 1), (3, 16, 1), (1, 19, 2)):
        for k in range(h): R.set(x, 4 + k, z, "snow_block")
    if v == 1:
        for x in range(1, 7):
            for z in range(10, 22):
                for k in range(1, 4 - x // 3):
                    if (x + z) % 4: R.set(x, 3 + k, z, "snow_block")
    dec.sack(R, 14, 4, 21 - 1); dec.sack(R, 13, 4, 20); dec.crates(R, 1, 4, 20, 2); dec.jar(R, 7, 5, 14); dec.candles(R, 8, 5, 15, 2, False)
    dec.urn(R, 14, 4, 11); dec.urn(R, 3, 2, 5); dec.web(R, 14, 9, 10)
    for (x, z) in ((8, 11), (8, 19), (8, 3)): lantern(R, x, 9 if z > 8 else 7, z, 2)
    for (x, z, n) in ((4, 11, 3), (10, 18, 2), (12, 10, 1), (6, 3, 2)): icicle(R, x, 9 if z > 8 else 7, z, n)
    frame(R, 1, 9, 15, 21, 3, 9, step=5, skip=[(8, 21), (1, 15)])
    R.door("south", 8, 3); R.door("west", 15, 3); R.door("north", 8, 1)
    for (x, y, z, w) in ((8, 3, 11, "melee"), (4, 3, 19, "melee"), (11, 3, 19, "ranged"), (8, 1, 3, "melee"), (4, 1, 3, "skirmisher"), (12, 1, 4, "ranged")): R.marker(x, y, z, w)
    return R


def torture_chamber(v=0):
    """The Question Chamber's cousin, the Torture Chamber (a trap room): a square room round a trench. A dais at the heart (a rack, a brazier,
    the inquisitor's chair) stands over a spiked trench whose spikes rise on a pulse; four plank bridges cross it. Cages with their bones in
    the corners, shackles on every wall. Doors: west, east, north, all on the ring. Variant b: two bridges are gone; the dais has a second step."""
    W, Ht, D = 17, 9, 17
    R = room(W, Ht, D, 803, v)
    rows = ["#" * 17] + ["#" + "1" * 15 + "#"] * 15 + ["#" * 17]
    terrain(R, rows, {"1": (2, TILE, 6)})
    for x in range(4, 13):
        for z in range(4, 13):
            if x in (4, 5, 11, 12) or z in (4, 5, 11, 12):
                R.set(x, 2, z, "air"); R.set(x, 1, z, "polished_andesite"); R.set(x, 0, z, "stone_bricks")
                for y in (3, 4, 5, 6): R.air(x, y, z)
            else:
                R.set(x, 3, z, TILE[0][0]); R.mix(x, 3, z, TILE)
                for y in range(4, 8): R.air(x, y, z)
    bridges = [(8, z) for z in (4, 5)] + [(8, z) for z in (11, 12)] + [(x, 8) for x in (4, 5)] + [(x, 8) for x in (11, 12)]
    if v == 1: bridges = [(8, z) for z in (4, 5)] + [(x, 8) for x in (11, 12)]
    for (x, z) in bridges: R.set(x, 2, z, "spruce_planks"); R.set(x, 1, z, "polished_andesite")
    for x in range(4, 13):
        for z in range(4, 13):
            if (x in (4, 5, 11, 12) or z in (4, 5, 11, 12)) and (x, z) not in bridges:
                spike(R, x, 2, z) if (x + z) % 2 == 0 else None
                if (x + z) % 2 == 0: R.pulse(x, 1, z, 50, ((x * 5 + z * 3) % 50), 22, 1)
    # the dais: a rack of stripped logs, a brazier, the inquisitor's chair
    for z in (6, 7, 8, 9, 10): R.set(8, 4, z, "stripped_spruce_log", axis="z") if z in (6, 10) else None
    R.set(7, 4, 7, "grindstone", face="floor", facing="east"); R.set(9, 4, 9, "smithing_table")
    R.set(10, 4, 7, "soul_campfire", lit="true", facing="west")
    R.set(6, 4, 9, "spruce_stairs", facing="east"); R.set(7, 4, 10, "lectern", facing="north")
    # cages and shackles round the ring
    for (cx, cz) in ((2, 2), (14, 2), (2, 14), (14, 14)):
        for dx in (0, 1):
            for dz in (0, 1): bars(R, [(cx + dx - (dx and 0), cz + dz)], 3, 5, "iron_bars") if (dx, dz) != (0, 0) else None
        for dx in (0, 1):
            for dz in (0, 1):
                if (dx, dz) == (0, 0): dec.bones(R, cx, 3, cz)
    for (x, z, f) in ((1, 6, "east"), (1, 10, "east"), (15, 6, "west"), (15, 10, "west"), (6, 1, "south"), (10, 15, "north")): shackles(R, x, 2, z, f)
    for (x, z) in ((6, 6), (10, 10)): lantern(R, x, 7, z, 2)
    for (x, z) in ((3, 8), (13, 8)): dec.candles(R, x, 3, z, 3); dec.sack(R, x, 3, z + 1)
    dec.skulls(R, 8, 3, 2); dec.web(R, 1, 6, 1); dec.web(R, 15, 6, 15); dec.holder(R, 8, 3, 14)
    for (x, z, n) in ((5, 3, 2), (11, 13, 2), (3, 11, 1)): icicle(R, x, 7, z, n)
    frame(R, 1, 1, 15, 15, 2, 7, step=7, skip=[(0, 8), (16, 8), (8, 0)])
    R.door("west", 8, 2); R.door("east", 8, 2); R.door("north", 8, 2)
    for (x, y, z, w) in ((8, 4, 8, "ranged"), (2, 3, 8, "melee"), (14, 3, 8, "melee"), (8, 3, 2, "skirmisher"), (3, 3, 13, "ranged"), (13, 3, 13, "melee")): R.marker(x, y, z, w)
    return R


def gallows_court(v=0):
    """The Gallows Court: the prison's open yard, a cavern-high hall with a gallows on a stepped platform in the middle (a frame of spruce
    with chains and a hanged skeleton), a colonnade gallery along the north wall (ranged cover) reached by a stair at each end, drifts in
    the corners, a stone pen at the south-east. Doors: south and west (the yard), north (the gallery). Variant b: the gallows has been torn
    down and its platform is a firing step for a ring of dispensers' worth of cover: broken beams and a collapsed gallery stair."""
    W, Ht, D = 25, 13, 25
    R = room(W, Ht, D, 804, v)
    rows = ["#" * 25] + ["#" + "1" * 23 + "#"] * 23 + ["#" * 25]
    terrain(R, rows, {"1": (1, TILE, 11)})
    R.platform(9, 9, 15, 15, 3, top=TILE, rail=False)
    R.platform(10, 10, 14, 14, 4, top=TILE, rail=False)
    for (x, z, f) in ((12, 8, "south"), (12, 16, "north"), (8, 12, "east"), (16, 12, "west")):
        R.stairs(x, 2, z, f); R.mix(x, 1, z, TILE)
        dx, dz = {"south": (0, 1), "north": (0, -1), "east": (1, 0), "west": (-1, 0)}[f]
    for (x, z, f) in ((12, 8, "south"), (12, 16, "north"), (8, 12, "east"), (16, 12, "west")):
        dx, dz = {"south": (0, 1), "north": (0, -1), "east": (1, 0), "west": (-1, 0)}[f]
        R.stairs(x + dx, 3, z + dz, f)
    if v == 0:                                                           # the gallows frame and its hanged man
        for y in range(5, 10): R.set(10, y, 10, "spruce_fence"); R.set(14, y, 10, "spruce_fence")
        for x in range(10, 15): R.set(x, 10, 10, "spruce_planks")
        R.set(10, 9, 11, "spruce_stairs", facing="south", half="top"); R.set(14, 9, 11, "spruce_stairs", facing="south", half="top")
        for y in (9, 8, 7): R.set(12, y, 10, "chain", axis="y")
        R.set(12, 6, 10, "skeleton_skull", rotation=0); R.set(12, 5, 10, "air")
        R.set(12, 4, 11, "spruce_trapdoor", facing="north", half="bottom", open="false")
    else:
        for (x, y, z) in ((10, 5, 10), (10, 6, 10), (14, 5, 10), (13, 5, 12), (11, 5, 13)): R.set(x, y, z, "spruce_fence")
        for (x, z) in ((11, 11), (13, 13)): R.set(x, 5, z, "spruce_planks"); R.set(x, 6, z, "spruce_slab", type="bottom")
    # the gallery: a colonnade along the north wall at y6, over the yard's north strip
    R.balcony(2, 1, 22, 3, 6, deck="spruce_planks", rail=True, gaps=[(2, 3), (22, 3)], posts=4)
    for x in range(2, 23, 4):
        for y in (2, 3, 4, 5): R.set(x, y, 4, CA + "stone_pillar", axis="y")
        R.set(x, 5, 4, CA + "chiseled_stone_brick_pillar", axis="y")
    for k in range(5):                                                   # a stair at each end of the gallery, climbing north along the side walls
        R.stairs(1, 2 + k, 8 - k, "north"); R.mix(1, 1, 8 - k, TILE)
        R.stairs(23, 2 + k, 8 - k, "north")
        for y in range(1, 2 + k): R.mix(1, y, 8 - k, BRICK); R.mix(23, y, 8 - k, BRICK)
        for y in range(3 + k, 6 + k): R.air(1, y, 8 - k); R.air(23, y, 8 - k)
    for x in (1, 23): R.air(x, 6, 3); R.air(x, 6, 4)
    # the pen: a corner of iron-barred stalls at the south-east, bones in it
    for x in range(17, 23):
        bars(R, [(x, 18)], 2, 4)
    for z in range(18, 23): bars(R, [(17, z)], 2, 4) if z != 20 else None
    for x in (19, 21): bars(R, [(x, 20)], 2, 4)
    dec.bones(R, 20, 1 + 1, 22); dec.bones(R, 18, 2, 21); dec.skulls(R, 22, 2, 19); dec.web(R, 22, 5, 22)
    for (x, z, h) in ((1, 20, 3), (2, 22, 2), (1, 22, 4), (22, 22, 1), (3, 21, 1), (23, 12, 2), (22, 11, 1)):
        for k in range(h): R.set(x, 2 + k, z, "snow_block")
    for (x, z) in ((6, 8), (18, 8), (6, 18), (12, 20)): post_lamp(R, x, 1, z, 3)
    for (x, z, n) in ((5, 12, 4), (19, 14, 3), (12, 6, 2), (9, 20, 3), (12, 12 if v else 14, 2)): icicle(R, x, 12, z, n)
    dec.sack(R, 3, 2, 12); dec.crates(R, 3, 2, 14, 2); dec.urn(R, 21, 2, 9); dec.candles(R, 11, 5, 11, 2, False)
    R.door("south", 12, 1); R.door("west", 12, 1); R.door("north", 12, 6)
    for (x, y, z, w) in ((6, 2, 6, "melee"), (18, 2, 18, "melee"), (4, 2, 18, "skirmisher"), (12, 7, 2, "ranged"), (6, 7, 2, "ranged"), (19, 7, 2, "ranged"), (12, 5, 12, "brute")): R.marker(x, y, z, w)
    return R


def frozen_lake(v=0):
    """The Frozen Lake (a big fight): a buried cavern round a frozen lake. The lake is a sunk sheet of packed and blue ice (slick) with
    three stone islands set with broken pillars and a half-sunk longship's ribs; a shore ledge round it, then a bank terrace; on the north
    terrace a watchers' hut with a cot and a brazier. Four doors: shore (west, east, south) and the terrace (north). Variant b: the ice has
    cracked in the middle: a black rift down to a frozen floor two lower, crossed by the islands' stones only."""
    W, Ht, D = 33, 15, 29
    R = room(W, Ht, D, 805, v)
    glaciate(R, 0, 0, 0, W - 1, Ht - 1, D - 1)
    cx, cz = 16, 14
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            d = ((x - cx) / 12.0) ** 2 + ((z - cz) / 9.5) ** 2
            if d < 1.0: fy, top = 1, [("packed_ice", 2), ("blue_ice", 1)]
            elif d < 1.35: fy, top = 2, "snow_block"
            elif z < 8 and 6 < x < 26: fy, top = 5, TILE
            else: fy, top = 3, TILE
            R.mix(x, fy, z, top)
            for y in range(fy + 1, 13): R.air(x, y, z)
            for y in range(1, fy): R.mix(x, y, z, "packed_ice" if d < 1 else BRICK)
    for z, y in ((9, 4), (8, 5)):
        for x in range(12, 21):
            if z == 9: R.set(x, 4, z, STAIR, facing="north"); R.air(x, 5, z)
            R.mix(x, 3, z, TILE); [R.mix(x, yy, z, BRICK) for yy in range(1, 4)] if z == 9 else None
    for x in range(12, 21): R.set(x, 4, 9, STAIR, facing="north")
    # the islands: stone tops with broken pillars
    for (ix, iz, r) in ((10, 17, 2), (21, 11, 2), (17, 20, 1)):
        for x in range(ix - r, ix + r + 1):
            for z in range(iz - r, iz + r + 1):
                if (x - ix) ** 2 + (z - iz) ** 2 <= r * r + 1: R.mix(x, 2, z, BRICK); R.mix(x, 1, z, BRICK)
    for (x, z, h) in ((10, 17, 5), (9, 16, 2), (21, 11, 6), (22, 12, 2), (17, 20, 3)):
        for y in range(3, 3 + h): R.set(x, y, z, CA + "stone_pillar", axis="y")
    # the longship's ribs, half-sunk in the south-west shore
    for z in range(18, 27, 2):
        w = 4 - abs(z - 22) // 2
        for x in (4 + (4 - w), 4 + (4 + w)): 
            for y in (3, 4, 5): R.set(x, y, z, "spruce_planks" if y < 5 else "spruce_slab", **({"type": "bottom"} if y == 5 else {}))
    for z in range(18, 27): R.set(8, 3, z, "spruce_slab", type="bottom") if z % 3 else None
    for y in (3, 4, 5, 6): R.set(8, y, 22, "spruce_log", axis="y")
    # the watchers' hut on the north terrace
    for x in range(10, 17):
        for z in (1, 5):
            for y in (6, 7, 8): R.mix(x, y, z, BRICK) if not (x in (12, 13) and z == 5 and y < 8) else None
    for z in range(1, 6):
        for x in (10, 16):
            for y in (6, 7, 8): R.mix(x, y, z, BRICK)
    for x in range(10, 17):
        for z in range(1, 6): R.set(x, 9, z, "spruce_planks") if (x in (10, 16) or z in (1, 5)) else R.set(x, 9, z, "spruce_slab", type="bottom")
    R.set(15, 6, 2, "soul_campfire", lit="true", facing="west"); R.set(15, 7, 2, STEEL)
    dec.crates(R, 15, 6, 4, 2); dec.sack(R, 11, 6, 4); dec.candles(R, 13, 6, 1, 3)
    if v == 1:
        for x in range(8, 25):
            for z in range(11, 17):
                if ((x - 16) / 8.0) ** 2 + ((z - 14) / 3.0) ** 2 < 1: R.air(x, 1, z); R.mix(x, 0, z, "blue_ice")
        for (x, z) in ((14, 13), (15, 14), (17, 15), (18, 14), (19, 13)): R.mix(x, 1, z, BRICK)
    for (x, z) in ((5, 5), (27, 5), (4, 24), (28, 22)):
        for y in range(3, 8): R.mix(x, y, z, "packed_ice")
    for (x, z, n) in ((8, 8, 4), (24, 9, 3), (14, 16, 3), (20, 17, 4), (6, 12, 2), (27, 15, 3)): icicle(R, x, 13, z, n)
    for (x, z) in ((11, 7), (21, 7), (3, 14), (29, 14)): post_lamp(R, x, 5 if z == 7 else 3, z, 3)
    for (x, z, h) in ((2, 2, 3), (30, 2, 3), (2, 26, 2), (30, 26, 3), (29, 3, 2), (3, 8, 1)):
        for k in range(h): R.set(x, 4 + k + (2 if z < 8 else 0), z, "snow_block")
    dec.skulls(R, 24, 3, 24); dec.urn(R, 27, 3, 20); dec.web(R, 7, 8, 1)
    R.door("west", 14, 3); R.door("east", 14, 3); R.door("south", 16, 3); R.door("north", 16, 5)
    for (x, y, z, w) in ((10, 2, 14, "melee"), (22, 2, 14, "melee"), (16, 2, 8, "ranged"), (10, 3, 22, "ranged"), (24, 3, 22, "skirmisher"), (16, 2, 18, "brute"), (13, 6, 3, "ranged")): R.marker(x, y, z, w)
    return R


def watch_stair(v=0):
    """The Watch Stair (vertical): a tall square tower round an open well. The stair is a spiral of three flights up the walls, along the north
    (climbing east), down the east side (climbing south) and along the south (climbing west) to a ring gallery round the well at the top. A
    bronze-cold bell hangs on chains in the well. Doors: the bottom (south), the first landing (north) and the top gallery (north).
    Variant b: the east flight has fallen in; a spruce scaffold climbs in its place, one block at a time."""
    W, Ht, D = 13, 32, 13
    R = room(W, Ht, D, 806, v)
    R.carve(1, 2, 1, 11, 28, 11)
    R.floor(1, 1, 11, 11, 1, TILE)
    R.flight(1, 1, "east", 1, 9, width=2, name=STAIR)                      # A: x1-8, lands on the north-east landing
    for x in range(9, 12):
        for z in (1, 2):
            for y in range(1, 9): R.mix(x, y, z, BRICK)
            R.mix(x, 9, z, TILE)
    if v == 0:
        R.flight(10, 3, "south", 9, 16, width=2, name=STAIR)                # B: z3-9
    else:
        for k in range(7):
            R.set(10, 10 + k, 3 + k, "spruce_planks" if k % 2 else "stripped_spruce_log", **({} if k % 2 else {"axis": "z"}))
            for y in range(11 + k, 15 + k): R.air(10, y, 3 + k)
        for y in range(10, 16): R.set(11, y, 3 + (y - 10), "chain", axis="y") if y % 2 else None
    for x in (10, 11):
        for z in (10, 11):
            for y in range(2, 16): R.air(x, y, z) if v else R.mix(x, y, z, BRICK)
            R.mix(x, 16, z, TILE)
    R.flight(9, 10, "west", 16, 24, width=2, name=STAIR)                   # C: x9-2, lands at the west strip
    for z in range(1, 12):
        for x in (1, 2):
            R.mix(x, 24, z, TILE)
    for x in range(3, 12):
        for z in (1, 2): R.mix(x, 24, z, TILE)
    for z in range(3, 12):
        for x in (10, 11): R.mix(x, 24, z, TILE)
    for x in range(3, 10):                                                 # a rail along the well's edge, open where the stair arrives
        for z in (3,):
            R.set(x, 25, z, CA + "frosted_stone_brick_wall")
    for z in range(3, 10): R.set(9, 25, z, CA + "frosted_stone_brick_wall")
    for z in range(3, 12): R.set(3, 25, z, CA + "frosted_stone_brick_wall") if z < 10 else None
    # the bell and its chains hang in the well
    for y in range(28, 21, -1): R.set(6, y, 6, "chain", axis="y")
    R.set(6, 21, 6, "bell", attachment="ceiling", facing="north")
    # landings: braziers and posts
    for (x, y, z) in ((11, 10, 1), (11, 17, 11), (1, 25, 11), (11, 25, 1)):
        R.set(x, y, z, "soul_campfire", lit="true", facing="west"); R.set(x, y + 1, z, STEEL)
    for (x, z, top) in ((4, 4, 12), (8, 8, 20)): lantern(R, x, top, z, 2)
    dec.candles(R, 2, 25, 2, 3); dec.sack(R, 10, 25, 10); dec.crates(R, 11, 10, 2, 2); dec.web(R, 11, 27, 11); dec.holder(R, 2, 25, 9)
    for (x, z, n) in ((5, 5, 3), (8, 8, 2), (4, 8, 4)): icicle(R, x, 28, z, n)
    for (x, y, z) in ((1, 3, 6), (11, 3, 6), (6, 3, 11), (11, 9, 5)): drift(R, x, y - 1, z, 0)
    R.door("south", 6, 1); R.door("north", 10, 9); R.door("north", 6, 24)
    for (x, y, z, w) in ((6, 1, 6, "melee"), (4, 1, 4, "melee"), (8, 1, 8, "skirmisher"), (11, 9, 2, "ranged"), (6, 24, 2, "ranged"), (2, 24, 8, "ranged"), (10, 24, 8, "ranged")): R.marker(x, y, z, w)
    return R


ROOMS = {"frozen_lake": (frozen_lake, 2), "watch_stair": (watch_stair, 2), "gallows_court": (gallows_court, 2), "barracks": (barracks, 2), "kitchen": (kitchen, 2), "torture_chamber": (torture_chamber, 2)}


def make(name, fn, variants, draft=None, **chk):
    out = []
    for v in range(variants):
        R = fn(v)
        F.connect(R)
        from delve_kit import auto_markers
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        check(R, nm, **chk)
        R.write(F.FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)
        out.append(nm)
    return out


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.25, **getattr(sys.modules[__name__], "CHECK", {}).get(name, {})})
