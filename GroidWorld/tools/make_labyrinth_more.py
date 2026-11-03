"""More Labyrinth of Asterion rooms (docs/DELVE_ROOMS.md): the bull ring (a big fight), the maze spire (tall), the flame gauntlet (a trap) and the
vine cistern, built in Asterion's own style (make_asterion_rooms.py): mazesteel framing, ancient brick, dead-wood lofts, Greek fire, vines.

    python3 tools/make_labyrinth_more.py [room ...] [--draft DIR]      (from GroidWorld/)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_asterion_rooms as M
import delve_decor as dec
from delve_parts import spiral
from make_asterion_rooms import (room, frame_walls, torches, loft, niche, bones, clutter, trap, vine, moss, lantern, wall_torch, A, WET, WOOD, BRICK, MAZE,
                                 FOLDER)
from delve_kit import check, auto_markers

STAIR = A + "ancient_brick_stairs"
SAND = [("sand", 3), ("packed_mud", 2), (A + "ancient_stone", 1)]


def bull_ring(v=0):
    """The Bull Ring (a big fight): Asterion's arena. A round sand pit three deep, sunk in three terraces (each one step) from the ring floor, eight
    mazesteel posts round its rim; spectators' lofts of dead wood along the west, east and north walls behind bars, a stair up each south end;
    skeletons in the niches under them. Doors: west, east and south (the ring), north (under the loft). Variant b: the pit is flooded
    to its first terrace by a broken sluice, and the posts are broken."""
    R = room(37, 15, 37, 921, v, 4, 13)
    cx = cz = 18
    for x in range(1, 36):
        for z in range(1, 36):
            d = math.hypot(x - cx, z - cz)
            h = 1 if d <= 8.5 else 2 if d <= 11.5 else 3 if d <= 14.5 else 4
            if h == 4: continue
            for y in range(h, 5): R.air(x, y, z)
            R.mix(x, h, z, SAND if h < 3 else WET)
            if v == 1 and h == 1: R.set(x, 1, z, "water")
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        x, z = round(cx + 15.5 * math.cos(a)), round(cz + 15.5 * math.sin(a))
        top = 9 if v == 0 or k % 2 else 6
        for y in range(5, top): R.set(x, y, z, MAZE)
        if v == 0 or k % 2: lantern(R, x, top, z)
    for (x0, x1) in ((1, 4), (32, 35)):
        loft(R, x0, 4, x1, 30, 8, bars_edge=[((x1 if x0 == 1 else x0), z) for z in range(4, 31)], posts=[((x1 if x0 == 1 else x0), z) for z in range(4, 31, 6)])
    loft(R, 5, 1, 31, 3, 8, bars_edge=[(x, 3) for x in range(5, 32)], posts=[(x, 3) for x in range(5, 32, 6)])
    R.flight(1, 33, "north", 4, 8, width=2, name=A + "dead_wood_stairs"); R.flight(34, 33, "north", 4, 8, width=2, name=A + "dead_wood_stairs")
    R.door("west", 18, 4); R.door("east", 18, 4); R.door("south", 18, 4); R.door("north", 18, 4)
    frame_walls(R, 4, 13, step=6, skip={(0, 18), (36, 18), (18, 36), (18, 0)})
    for z in range(6, 30, 6):
        niche(R, 0, 5, z, "east"); niche(R, 36, 5, z, "west")
    torches(R, 7, 6)
    for (x, z) in ((6, 6), (30, 6), (6, 30), (30, 30)): R.hang(x, 13, z, 4)
    moss(R, 4, 4, 33, 3, 0.4); moss(R, 33, 4, 33, 3, 0.4)
    bones(R, 18, 2, 14, 1); bones(R, 22, 2, 20, 2)
    for (x, y, z) in ((2, 9, 8), (34, 9, 14), (3, 9, 22), (33, 9, 26)): clutter(R, x, y, z, ("barrel", "chest", "gold", "crate")[(x + z) % 4])
    dec.skulls(R, 3, 9, 12); dec.skulls(R, 33, 9, 20); dec.sack(R, 2, 9, 28); dec.candles(R, 34, 9, 8, 3, False); dec.web(R, 1, 12, 1); dec.urn(R, 34, 9, 22)
    for (x, y, z, w) in ((18, 2, 18, "brute"), (14, 2, 14, "melee"), (22, 2, 22, "melee"), (14, 2, 22, "skirmisher"), (22, 2, 14, "skirmisher"),
                         (3, 9, 12, "ranged"), (33, 9, 12, "ranged"), (18, 9, 2, "ranged"), (3, 9, 24, "ranged"), (33, 9, 24, "ranged")):
        R.marker(x, y, z, w)
    return R


def maze_spire(v=0):
    """The Maze Spire (vertical): a tall shaft of ancient brick framed in mazesteel, a spiral of three flights up its walls to a ring loft near the
    roof, mazesteel bars on every drop, vines hung down the well and Greek fire on chains; niches of the dead in the walls of every flight.
    Doors: the foot (south), the first landing (north), the loft (north). Variant b: the vines have taken the well and the middle
    flight's rail is gone."""
    R = room(15, 36, 15, 922, v, 1, 33)
    yc = spiral(R, 1, 1, 13, 13, 1, 10, 9, 10, STAIR, A + "mazesteel_bricks", BRICK, rail=A + "mazesteel_bars")
    R.door("south", 7, 1); R.door("north", 12, 11); R.door("north", 7, yc)
    frame_walls(R, 1, 33, step=4, skip={(7, 0), (7, 14), (12, 0)})
    for x in range(5, 10):
        for z in (5, 9): R.set(x, 1, z, A + "mazesteel_bricks")
    for z in range(6, 9):
        for x in (5, 9): R.set(x, 1, z, A + "mazesteel_bricks")
    for (x, y, z, f) in ((0, 4, 5, "east"), (0, 9, 10, "east"), (14, 14, 5, "west"), (14, 18, 10, "west"), (4, 22, 14, "north"), (9, 26, 14, "north")):
        niche(R, x, y, z, f)
    for (x, z, n) in ((7, 7, 6), (6, 7, 9), (8, 7, 5), (7, 6, 4)) if v == 0 else ((7, 7, 12), (6, 7, 14), (8, 7, 10), (7, 6, 9), (7, 8, 11), (6, 6, 7), (8, 8, 6)):
        vine(R, x, 33, z, n)
    if v == 0:
        for y in (31, 27, 23): R.set(7, y, 7, A + "mazesteel_chain", axis="y")
    for (x, y, z) in ((12, 12, 2), (12, 21, 12), (2, yc + 1, 12)): lantern(R, x, y, z)
    moss(R, 4, 1, 4, 3, 0.4); moss(R, 11, 1, 11, 3, 0.4)
    clutter(R, 12, 11, 2, "chest"); clutter(R, 12, 11, 12, "barrel"); clutter(R, 2, yc + 1, 2, "crate"); clutter(R, 2, yc + 1, 5, "gold")
    dec.candles(R, 3, yc + 1, 12, 3, False); dec.skulls(R, 12, 11, 4); dec.sack(R, 3, yc + 1, 3); dec.web(R, 13, 32, 13); dec.urn(R, 12, 21, 3)
    for (x, y, z, w) in ((3, 2, 3, "melee"), (11, 2, 11, "melee"), (3, 2, 11, "skirmisher"), (11, 2, 3, "melee"), (12, 11, 12, "ranged"),
                         (7, yc + 1, 2, "ranged"), (2, yc + 1, 8, "ranged"), (12, yc + 1, 8, "ranged")):
        R.marker(x, y, z, w)
    return R


def flame_gauntlet(v=0):
    """The Flame Gauntlet (a trap room): a long lane of wet stone between two dead-wood ledges raised two blocks, with steps up from the lane; fire
    bursts in each ledge's lane face breathe across it in turn, a spewer at each end hangs poison in the lane's ends, and rune floor
    plates mark the safe stones. The ledges are the way round. Doors: south and north (the lane), west (a ledge). Variant b: the bursts come
    from the east ledge only and the west ledge is broken in the middle (the lane is the only way)."""
    R = room(15, 11, 33, 923, v, 2, 9)
    for (x0, x1) in ((1, 3), (11, 13)):
        R.platform(x0, 2, x1, 30, 4, top=A + "ancient_stone", rail=False)
    if v == 1:
        for z in range(13, 19):
            for x in (1, 2, 3):
                for y in range(3, 5): R.air(x, y, z)
    for z in (5, 16, 27):                                                     # two steps up onto each ledge, the top one flush with it
        R.stairs(4, 3, z, "west", name=STAIR); R.stairs(3, 4, z, "west", name=STAIR)
        R.stairs(10, 3, z, "east", name=STAIR); R.stairs(11, 4, z, "east", name=STAIR)
    for z in range(3, 31):
        for x in range(5, 10): R.mix(x, 2, z, WET)
    for i, z in enumerate((8, 13, 19, 24)):
        trap(R, 11, 4, z, "west", 70, (i * 17) % 70)
        if v == 0: trap(R, 3, 4, z + 2, "east", 70, (i * 17 + 35) % 70)
    trap(R, 7, 4, 1, "south", 90, 0, gas=True); trap(R, 7, 4, 31, "north", 90, 45, gas=True)
    for z in range(5, 29, 4):
        R.set(7, 2, z, A + "polished_mazesteel"); R.set(6 + (z // 4) % 3, 2, z + 2, A + "polished_mazesteel")
    R.door("south", 7, 2); R.door("north", 7, 2); R.door("west", 16, 4)
    frame_walls(R, 2, 9, step=4, skip={(7, 0), (7, 32), (0, 16)})
    torches(R, 6, 5)
    for z in (6, 14, 22, 30): R.hang(7, 9, z, 2)
    for (x, z, n) in ((6, 10, 3), (8, 20, 4), (7, 28, 2)): vine(R, x, 9, z, n)
    clutter(R, 2, 5, 29, "barrel"); clutter(R, 12, 5, 3, "chest"); clutter(R, 2, 5, 3, "crate"); bones(R, 12, 5, 20, 1); bones(R, 2, 5, 9, 1)
    dec.candles(R, 12, 5, 29, 3, False); dec.sack(R, 2, 5, 22); dec.skulls(R, 12, 5, 12); dec.web(R, 1, 9, 31); dec.jar(R, 3, 5, 14)
    for (x, y, z, w) in ((7, 3, 3, "melee"), (7, 3, 30, "melee"), (2, 5, 10, "ranged"), (12, 5, 22, "ranged"), (12, 5, 8, "skirmisher"), (2, 5, 25, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def vine_cistern(v=0):
    """The Vine Cistern: a drowned reservoir the labyrinth's vines have taken. Five brick islands stand in black water, each rising in terraces
    with a stair up every side; dead-wood bridges at the water line join them to each other and to a brick landing inside each door; mazesteel
    gates stand half-sunk between them; vines hang from the vault in curtains and a fire lantern on a chain lights each island. Doors: west,
    east and south. Variant b: the water has drained to mud and the bridges have rotted away (the islands are joined across the mud)."""
    R = room(33, 14, 29, 924, v, 2, 12)
    for x in range(1, 32):
        for z in range(1, 28):
            if v == 0: R.set(x, 2, z, "water")
            else: R.mix(x, 2, z, WET)
            R.mix(x, 1, z, WET)
    islands = [(3, 3, 11, 10), (21, 3, 29, 9), (12, 11, 20, 18), (3, 18, 10, 25), (22, 17, 30, 25)]
    for (x0, z0, x1, z1) in islands:                                        # terraces at the water line, then one and two up
        R.platform(x0, z0, x1, z1, 2, top=BRICK, rail=False)
        R.platform(x0 + 1, z0 + 1, x1 - 1, z1 - 1, 3, top=BRICK, rail=False)
        big = x1 - x0 >= 8
        if big: R.platform(x0 + 2, z0 + 2, x1 - 2, z1 - 2, 4, top=BRICK, rail=False)
        mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
        for k in range(1, 3 if big else 2):                                 # a stair up each side of each terrace, flush with its top
            y = 2 + k
            R.stairs(mx, y, z0 + k, "south", name=STAIR); R.stairs(mx, y, z1 - k, "north", name=STAIR)
            R.stairs(x0 + k, y, mz, "east", name=STAIR); R.stairs(x1 - k, y, mz, "west", name=STAIR)
    for (x0, z0, x1, z1) in ((1, 13, 2, 15), (30, 13, 31, 15), (15, 26, 17, 27)):   # landings inside the doors
        R.platform(x0, z0, x1, z1, 2, top=A + "ancient_stone", rail=False)
    bridges = [((12, 6), (20, 6)), ((16, 10), (16, 11)), ((6, 11), (6, 17)), ((26, 10), (26, 16)), ((11, 21), (21, 21)),
               ((3, 14), (11, 14)), ((21, 14), (29, 14)), ((16, 19), (16, 25))]
    if v == 0:
        for ((xa, za), (xb, zb)) in bridges:
            for x in range(min(xa, xb), max(xa, xb) + 1):
                for z in range(min(za, zb), max(za, zb) + 1):
                    if R.get(x, 2, z) == "minecraft:water": R.set(x, 2, z, A + "dead_wood_planks")
    for (x, z) in ((13, 4), (19, 4), (13, 8), (19, 8)):
        for y in range(3, 8): R.set(x, y, z, MAZE)
        R.set(x, 8, z, A + "mazesteel_bricks")
    for (x, z, n) in ((8, 14, 6), (9, 15, 8), (24, 13, 5), (25, 15, 7), (14, 5, 9), (18, 23, 7), (13, 24, 5), (5, 12, 6)):
        vine(R, x, 12, z, n)
    for (x, z) in ((7, 6), (25, 6), (16, 14), (6, 21), (26, 21)):
        R.hang(x, 12, z, 3 if v == 0 else 4)
    R.door("west", 14, 2); R.door("east", 14, 2); R.door("south", 16, 2)
    frame_walls(R, 2, 12, step=5, skip={(0, 14), (32, 14), (16, 28)})

    def top(x, z):                                                          # the first free cell over whatever stands at (x, z)
        for y in range(2, 12):
            if R.is_air(x, y, z) and not R.is_air(x, y - 1, z): return y
        return 3
    for (x, z) in ((7, 6), (25, 6), (16, 14), (6, 21), (26, 21)): moss(R, x, top(x, z) - 1, z, 2, 0.4)
    bones(R, 15, top(15, 13), 13, 1); bones(R, 7, top(7, 8), 8, 1)
    clutter(R, 27, top(27, 20), 20, "chest"); clutter(R, 5, top(5, 20), 20, "gold")                 # what the drowned kept: a chest, a gold block
    dec.skulls(R, 24, top(24, 6), 6); dec.candles(R, 14, top(14, 15), 15, 3, False); dec.sack(R, 9, top(9, 23), 23); dec.urn(R, 28, top(28, 8), 8)
    dec.web(R, 1, 11, 1); dec.web(R, 31, 11, 27)
    for (x, z, w) in ((7, 6, "melee"), (25, 6, "melee"), (16, 14, "skirmisher"), (6, 21, "ranged"), (26, 21, "ranged"), (17, 16, "melee"), (4, 5, "ranged"),
                      (28, 5, "ranged")):
        R.marker(x, top(x, z), z, w)
    return R


ROOMS = {"bull_ring": (bull_ring, 2), "maze_spire": (maze_spire, 2), "flame_gauntlet": (flame_gauntlet, 2), "vine_cistern": (vine_cistern, 2)}
CHECK = {"bull_ring": dict(max_open=0.5), "maze_spire": dict(max_open=0.3), "vine_cistern": dict(max_open=0.5)}


def make(name, fn, variants, draft=None, **chk):
    for v in range(variants):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.15, **CHECK.get(name, {})})
