"""More Stone Labyrinth rooms (docs/delve/stone_labyrinth.md): the great nave (a big fight), the labyrinth well (tall), the spike trenches (a trap)
and the catacomb maze, in make_stone_labyrinth_rooms.py's stone and Dungeon Now Loading's blocks.

    python3 tools/make_stone_more.py [room ...] [--draft DIR]      (from GroidWorld/)
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_stone_labyrinth_rooms as S
import delve_decor as dec
from delve_parts import spiral
from make_stone_labyrinth_rooms import (hall, dress, wall_torches, parapet, rubble, torch, shelf, pebbles, books, ingots, candle, barrel_x, spike, hang,
                                        pier, coil, ore_heap, COBBLE, BRICK, TILES, FOLDER, D)
from delve_kit import check, auto_markers


def great_nave(v=0):
    """The Great Nave (a big fight): a hall of the labyrinth's makers. A sunken floor in the middle, stepped, with a dais of chiseled stone and an ore
    heap and spikes in its corners; four rows of paired piers and coiled pillars; galleries along the west and east walls (a stair up each south
    end) joined by a walkway over the north door. Doors: west, east and south (the floor), north (the walkway). Variant b: the dais has
    fallen in and two piers are down."""
    R, fy, top = hall(35, 16, 31, 931, v, 3, 14, COBBLE)
    R.pit(13, 10, 21, 20, fy, 2, steps=[(17, 9, "south"), (17, 21, "north"), (12, 15, "east"), (22, 15, "west")])
    gy = 8
    R.balcony(1, 3, 4, 22, gy, deck="stone_bricks", rail=True, posts=6)
    R.balcony(30, 3, 33, 22, gy, deck="stone_bricks", rail=True, posts=6)
    R.balcony(5, 1, 29, 3, gy, deck="stone_bricks", rail=True, posts=6)
    R.flight(1, 27, "north", fy, gy, width=2); R.flight(32, 27, "north", fy, gy, width=2)
    for z in (6, 12, 18, 24):
        for x in (7, 26):
            if v == 1 and z in (12, 18) and x == 7:
                for y in range(fy + 1, fy + 3): R.set(x, y, z, "stone_bricks"); R.set(x + 1, y, z, "stone_bricks")
                R.set(x + 2, fy + 1, z + 1, "cobblestone"); R.set(x + 1, fy + 1, z + 2, "mossy_cobblestone")
            else: pier(R, x, z, fy, top - 1)
        coil(R, 11, z, fy, top - 1) if z in (6, 24) else None
        coil(R, 23, z, fy, top - 1) if z in (6, 24) else None
    for x in range(15, 20):                                            # the dais in the pit
        for z in range(14, 17):
            R.set(x, fy - 1, z, "chiseled_stone_bricks") if v == 0 else R.set(x, fy - 1, z, "cracked_stone_bricks")
    if v == 0:
        R.set(17, fy, 15, "chest", facing="south")
    else:
        R.set(17, fy - 1, 15, "air"); R.set(16, fy - 1, 15, "air")
        ore_heap(R, 17, fy - 1, 17, "north", "iron_ore", 3)
    for (x, z) in ((14, 11), (20, 11), (14, 19), (20, 19)): spike(R, x, fy - 1, z)
    ore_heap(R, 14, fy - 1, 15, "east", "gold_ore", 2)
    R.door("west", 15, fy); R.door("east", 15, fy); R.door("south", 17, fy); R.door("north", 17, gy)
    dress(R, 1, 1, 33, 29, fy, top, band=gy + 2, step=6)
    wall_torches(R, 1, 1, 33, 29, 6, step=6)
    for (x, z) in ((9, 15), (25, 15), (17, 5), (17, 25)): hang(R, x, top, z, 4)
    rubble(R, 2, 2, 32, 28, fy, 12)
    dec.crates(R, 2, fy + 1, 28, 2); dec.sack(R, 32, fy + 1, 28); dec.skulls(R, 2, gy + 1, 20); dec.candles(R, 31, gy + 1, 6, 3); dec.web(R, 1, top - 1, 1)
    dec.urn(R, 32, gy + 1, 18); dec.jar(R, 3, gy + 1, 6)
    for (x, y, z, w) in ((5, fy + 1, 8, "melee"), (30, fy + 1, 8, "melee"), (17, fy + 1, 6, "skirmisher"), (17, fy + 1, 25, "melee"), (9, fy + 1, 15, "melee"),
                         (25, fy + 1, 15, "skirmisher"), (3, gy + 1, 14, "ranged"), (32, gy + 1, 14, "ranged"), (17, gy + 1, 2, "ranged"), (17, fy - 1, 12, "brute")):
        R.marker(x, y, z, w)
    return R


def labyrinth_well(v=0):
    """The Labyrinth Well (vertical): a deep shaft round a core of coiled pillars, a stair of three flights spiralling up its walls to a ring gallery
    under the roof, torches on every landing, explosive barrels stacked on the first. Doors: the foot (south), the first landing (north), the
    gallery (north). Variant b: the core's top has fallen and lies in rubble at the foot."""
    R, fy, top = hall(15, 36, 15, 932, v, 1, 33, COBBLE)
    yc = spiral(R, 1, 1, 13, 13, fy, 10, 9, 10, "stone_brick_stairs", "stone_bricks", BRICK, rail="stone_brick_wall")
    for x in range(6, 9):
        for z in range(6, 9):
            coil(R, x, z, fy + 1, 20 if v == 0 else 9)
    R.door("south", 7, fy); R.door("north", 12, 11); R.door("north", 7, yc)
    dress(R, 1, 1, 13, 13, fy, top, band=6, step=4)
    for (x, y, z, f) in ((1, 5, 4, "east"), (13, 14, 5, "west"), (4, 22, 13, "north"), (1, 8, 11, "east"), (13, 24, 8, "west")): torch(R, x, y, z, f)
    for (x, y, z) in ((12, 12, 2), (12, 12, 3)): barrel_x(R, x, y, z)
    if v == 1:
        rubble(R, 3, 3, 11, 11, fy, 14)
        for (x, z) in ((5, 5), (9, 9), (5, 9), (9, 6)): R.set(x, fy + 1, z, "stone_bricks")
    hang(R, 4, 33, 4, 6); hang(R, 10, 33, 10, 5)
    dec.crates(R, 12, 11, 12, 2); dec.sack(R, 2, yc + 1, 2); dec.skulls(R, 3, yc + 1, 12); dec.candles(R, 12, yc + 1, 7, 3); dec.web(R, 13, 32, 13)
    for (x, y, z, w) in ((3, 2, 3, "melee"), (11, 2, 11, "melee"), (3, 2, 11, "skirmisher"), (11, 2, 3, "melee"), (12, 11, 12, "ranged"),
                         (7, yc + 1, 2, "ranged"), (2, yc + 1, 8, "ranged"), (12, yc + 1, 8, "ranged")):
        R.marker(x, y, z, w)
    return R


def spike_trenches(v=0):
    """The Spike Trenches (a trap room): a long hall cut across by three trenches two deep, their floors set with spikes; a bridge of stone three
    wide crosses each at a different place, and arrow dispensers in the walls cover every bridge on a pulse. A stair at each end of a trench
    climbs out of it. Doors: south and north (the hall), west (the middle landing). Variant b: the bridges are one block wide and the
    dispensers fire from the north end only."""
    R, fy, top = hall(15, 11, 33, 933, v, 3, 9, COBBLE)
    trenches = [(7, 9, 4), (15, 17, 9), (23, 25, 5)]
    for (z0, z1, bx) in trenches:
        for x in range(1, 14):
            for z in range(z0, z1 + 1):
                R.air(x, fy, z); R.air(x, fy - 1, z); R.mix(x, fy - 2, z, COBBLE)
                bridge = (bx <= x < bx + (3 if v == 0 else 1)) or (bx + 6 <= x < bx + (9 if v == 0 else 7) and z0 == 15)
                if bridge: R.mix(x, fy, z, TILES)
                elif (x + z) % 2 == 0: spike(R, x, fy - 2, z)
    for (z0, z1, bx) in trenches:                                      # steps climbing out at each end of a trench
        R.mix(1, fy - 1, z0 + 1, COBBLE); R.stairs(1, fy, z0 + 1, "north"); R.mix(1, fy - 2, z0 + 1, COBBLE)
        R.mix(13, fy - 1, z1 - 1, COBBLE); R.stairs(13, fy, z1 - 1, "south"); R.mix(13, fy - 2, z1 - 1, COBBLE)
    for i, (z0, z1, bx) in enumerate(trenches):
        if v == 0 or i == 2:
            R.dispenser(1, fy + 2, z1 + 2, "east", "minecraft:arrow"); R.pulse(0, fy + 2, z1 + 2, 60, (i * 20) % 60, 4, 1)
        R.dispenser(13, fy + 2, z0 - 2, "west", "minecraft:arrow"); R.pulse(14, fy + 2, z0 - 2, 60, (i * 20 + 30) % 60, 4, 1)
    R.door("south", 7, fy); R.door("north", 7, fy); R.door("west", 16, fy)
    dress(R, 1, 1, 13, 31, fy, top, band=6, step=4)
    wall_torches(R, 1, 1, 13, 31, 6, step=5)
    for z in (4, 13, 21, 29): hang(R, 7, top, z, 2)
    rubble(R, 2, 2, 12, 30, fy, 8)
    dec.crates(R, 12, fy + 1, 29, 2); dec.sack(R, 2, fy + 1, 29); dec.skulls(R, 12, fy + 1, 20); dec.candles(R, 2, fy + 1, 13, 2); dec.web(R, 13, top - 1, 31)
    for (x, y, z, w) in ((7, fy + 1, 4, "melee"), (7, fy + 1, 13, "melee"), (7, fy + 1, 21, "skirmisher"), (7, fy + 1, 29, "melee"), (2, fy + 1, 20, "ranged"), (12, fy + 1, 6, "ranged")):
        R.marker(x, y, z, w)
    return R


def catacomb_maze(v=0):
    """The Catacomb Maze: a square labyrinth of three rings of walls, each with a gap on a different side so the way winds round; a raised dais of
    worn stone in the middle with a chest and a skeleton, bone niches along the walls, wall torches low. Doors: west, east and south, all on the
    outer ring. Variant b: a few walls have fallen and rubble blocks others."""
    R, fy, top = hall(27, 9, 27, 934, v, 1, 7, COBBLE)
    R.door("west", 13, fy); R.door("east", 13, fy); R.door("south", 13, fy)
    rings = [(5, 21, {"n": 8, "s": 17, "w": 15, "e": 6}), (9, 17, {"n": 15, "s": 10, "w": 12, "e": 13})]
    for (a, b, gaps) in rings:
        cut = lambda g: [(g, 3, 4)]
        R.partition(a, a, b, a, fy + 1, 6, ways=cut(gaps["n"]))
        R.partition(a, b, b, b, fy + 1, 6, ways=cut(gaps["s"]))
        R.partition(a, a, a, b, fy + 1, 6, ways=cut(gaps["w"]))
        R.partition(b, a, b, b, fy + 1, 6, ways=cut(gaps["e"]))
    if v == 1:
        for (x, z) in ((5, 12), (5, 13), (21, 8), (14, 9), (14, 17)):
            for y in range(fy + 1, 6): R.air(x, y, z)
        rubble(R, 2, 2, 24, 24, fy, 14)
    R.platform(11, 11, 15, 15, 2, top=TILES, rail=False)
    R.set(13, 3, 13, "chest", facing="south") if v == 0 else R.set(13, 3, 13, "decorated_pot")
    for (x, z) in ((11, 11), (15, 11), (11, 15), (15, 15)): R.set(x, 3, z, "chiseled_stone_bricks"); R.set(x, 4, z, "chiseled_stone_bricks")
    for z in range(3, 24, 5):
        for (x, f) in ((1, "east"), (25, "west")):
            if abs(z - 13) > 2: R.air(x, 2, z); R.set(x, 2, z, "skeleton_skull", rotation=(z * 3) % 16) if (z + v) % 2 else R.set(x, 2, z, "bone_block")
    dress(R, 1, 1, 25, 25, fy, top, band=4, step=4)
    for (x, z, f) in ((6, 5, "south"), (20, 21, "north"), (8, 9, "south"), (18, 17, "north")): torch(R, x, 4, z, f)
    wall_torches(R, 1, 1, 25, 25, 4, step=6)
    pebbles(R, 3, 2, 3, 2); books(R, 23, 2, 23, 2); candle(R, 13, 3, 12, 3)
    dec.sack(R, 2, fy + 1, 24); dec.skulls(R, 24, fy + 1, 2); dec.jar(R, 12, 3, 14); dec.web(R, 1, 6, 1); dec.web(R, 25, 6, 25); dec.urn(R, 24, fy + 1, 24)
    for (x, y, z, w) in ((3, 2, 3, "melee"), (23, 2, 3, "melee"), (3, 2, 23, "skirmisher"), (23, 2, 23, "melee"), (7, 2, 13, "ranged"), (19, 2, 13, "ranged"),
                         (13, 2, 7, "melee"), (13, 3, 14, "brute")):
        R.marker(x, y, z, w)
    return R


ROOMS = {"great_nave": (great_nave, 2), "labyrinth_well": (labyrinth_well, 2), "spike_trenches": (spike_trenches, 2), "catacomb_maze": (catacomb_maze, 2)}
CHECK = {"great_nave": dict(max_open=0.5), "labyrinth_well": dict(max_open=0.3), "spike_trenches": dict(max_open=0.5), "catacomb_maze": dict(max_open=0.5)}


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
