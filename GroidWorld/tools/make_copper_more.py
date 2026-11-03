"""More Copper Works rooms (docs/delve/copper.md): the foundry hall (a big fight), the crane shaft (tall), the foreman's office, the steam
gallery (a trap) and the gear hall, drawn the Works' way (make_copper_rooms.py): a map of floor heights, then every machine placed by hand.

    python3 tools/make_copper_more.py [room ...]      (from GroidWorld/)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_copper_rooms as C
import delve_decor as dec
from delve_parts import spiral
from make_copper_rooms import (works, skin, frame, risers, deck, rail, pipe, hang, furnace, lamp, pile, finish, cu, flame_trap, spike_trap, stairs, E,
                               GRATE, DARK, TILE, FLOOR, FOLDER)
from delve_kit import build


class Grid:
    """A character map painted by rectangles: one char a block, '#' the wall's mass."""
    def __init__(self, W, D): self.W, self.D, self.g = W, D, [["#"] * W for _ in range(D)]

    def paint(self, x0, z0, x1, z1, ch):
        for z in range(z0, z1 + 1):
            for x in range(x0, x1 + 1): self.g[z][x] = ch
        return self

    def rows(self): return ["".join(r) for r in self.g]


def foundry_hall(v=0):
    """The Foundry Hall (a big fight): the Works' casting floor. A lava channel runs east to west across the hall, bridged by three grated
    decks; a casting platform two up spans the north with the furnaces on its back wall (a broad stair up at the middle); the south floor
    holds the mould racks and a dais with the great crucible, between two side galleries three up, each with a stair at its south end.
    Doors: west and east (the middle floor), north (the platform). Variant b: the middle bridge is cut, the crucible has spilled."""
    W, Ht, D = 31, 14, 27
    g = Grid(W, D)
    g.paint(1, 1, 29, 6, "4").paint(12, 7, 18, 7, "4").paint(1, 8, 29, 25, "2").paint(1, 11, 29, 14, "1")
    g.paint(12, 20, 18, 25, "3").paint(1, 15, 3, 22, "5").paint(27, 15, 29, 22, "5")
    R, cells = works(W, Ht, D, 601, v, g.rows(), lambda x, z, h: {1: 11, 2: 10, 3: 8, 4: 8, 5: 6}[h])
    skin(R, cells)
    frame(R, cells, step=5, off=2, bands=(1,), age=lambda x, z: 2 if z < 7 else 1, lamp=3)
    for x in range(1, 30):
        for z in range(11, 15): R.set(x, 1, z, "lava")
    for bx in ((8, 15, 22) if v == 0 else (8, 22)):
        deck(R, bx - 1, 11, bx + 1, 14, 2, GRATE)
        for z in (11, 14):
            for x in (bx - 1, bx + 1): R.set(x, 3, z, "polished_deepslate_wall")
    R.flight(12, 9, "north", 2, 4, width=7)
    R.flight(1, 25, "north", 2, 5, width=2); R.flight(28, 25, "north", 2, 5, width=2)
    for x in range(12, 19): stairs(R, x, 3, 19, "south")                 # the dais is one up: a full-width step, not a hop
    risers(R, cells, off=2, band=1, rail_y=True)
    for i, x in enumerate(range(3, 28, 5)):                             # five bays: two lit furnaces, three cold copper housings
        if i < 2:
            furnace(R, x, 5, 1, "south", lit=(i == 0)); R.set(x + 1, 5, 1, "coal_block")
        else:
            R.set(x, 5, 1, cu("block", 2))
        pipe(R, [(x, 6, 1), (x, 11, 1)], age=0)
    for x in (4, 26): R.set(x, 5, 3, "anvil", facing="south")
    if v == 0:                                                         # the crucible on its dais, hung from chains
        for z in (22, 23):
            R.set(15, 4, z, cu("block", 0))
            for x in (14, 16): R.set(x, 4, z, cu("slab", 0), type="bottom")
        R.set(15, 5, 22, "lava_cauldron"); R.set(15, 5, 23, "lava_cauldron")
        for (x, z) in ((13, 22), (17, 22), (13, 23), (17, 23)): R.set(x, 4, z, "polished_deepslate_wall"); R.set(x, 5, z, "chain", axis="y")
        for y in (6, 7, 8, 9): R.set(15, y, 22, "chain", axis="y")
    else:
        for (x, z) in ((14, 22), (15, 22), (16, 23), (13, 24)): R.set(x, 4, z, cu("slab", 2), type="bottom")
        for (x, z) in ((12, 21), (11, 21), (12, 20), (11, 22)): R.set(x, 3, z, "magma_block" if (x + z) % 2 else "obsidian")
    for x in (2, 28): R.set(x, 3, 9, "barrel", facing="up")
    for x in range(5, 11, 2): R.set(x, 3, 24, "iron_bars")
    R.set(5, 3, 23, "smithing_table"); R.set(7, 3, 23, "grindstone", face="floor", facing="north")
    pile(R, 22, 3, 24, 3); pile(R, 24, 3, 24, 2, "gold_ingot_pile"); pile(R, 8, 3, 21, 3)
    dec.sack(R, 27, 3, 24); dec.sack(R, 26, 3, 24); dec.sack(R, 2, 3, 10)
    dec.jar(R, 26, 5, 5); dec.hourglass(R, 6, 5, 5); dec.web(R, 29, 12, 1)
    for (x, z) in ((6, 18), (24, 18), (15, 9), (7, 3), (23, 3)): hang(R, x, 12, z, 3)
    R.door("west", 9, 2); R.door("east", 9, 2); R.door("north", 15, 4)
    return finish(R, [(6, 3, 9, "melee"), (24, 3, 9, "melee"), (15, 4, 18, "skirmisher"), (15, 5, 4, "ranged"), (6, 5, 4, "ranged"),
                      (25, 5, 4, "ranged"), (2, 6, 18, "ranged"), (28, 6, 18, "ranged"), (15, 5, 24, "brute")])


def crane_shaft(v=0):
    """The Crane Shaft (vertical): a deep square shaft over a sump of lava. A stair of three flights spirals up its walls (north, east, south)
    to a ring gallery near the vault; a crane trolley hangs a ladle of lava in the well on chains; pipe stacks run the walls. Doors: the
    foot (south), the first landing (north), the gallery (north). Variant b: the ladle has fallen and sits spilled in the sump's rim."""
    W, Ht, D = 19, 34, 19
    rows = ["#" * 19] + ["#" + "1" * 17 + "#"] * 17 + ["#" * 19]
    R, cells = works(W, Ht, D, 602, v, rows, lambda x, z, h: 31)
    yc = spiral(R, 1, 1, 17, 17, 1, 9, 8, 9, "polished_deepslate_stairs", cu("cut", 1), "polished_deepslate", rail="iron_bars")
    for x in range(3, 7):                                                                                 # the last flight lands on a stub that runs on to the west gallery
        for z in (15, 16): R.set(x, yc, z, cu("cut", 1))
    for z in (15, 16): R.air(3, yc + 1, z)                                                                # the rail opens where the stair arrives
    for x in range(3, 7): R.set(x, yc + 1, 14, "iron_bars")                                               # a rail along the stub's well edge
    for x in range(7, 12):
        for z in range(7, 12): R.set(x, 1, z, "lava")
    for x in range(6, 13):
        for z in (6, 12): R.set(x, 1, z, cu("cut", 2))
    for z in range(7, 12):
        for x in (6, 12): R.set(x, 1, z, cu("cut", 2))
    R.door("south", 9, 1); R.door("north", 16, 10); R.door("north", 9, yc)
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(1, 8, 16), age=lambda x, z: 1, lamp=3, only=lambda x, z: x in (0, 18) or z in (0, 18))
    for (x, z) in ((1, 1), (17, 1), (1, 17)):
        pipe(R, [(x, 2 if (x, z) != (1, 1) else 11, z), (x, 28, z)], age=2)
    for y in range(20 if v == 0 else 27, 33): R.set(9, y, 9, "chain", axis="y")
    if v == 0:
        R.set(9, 19, 9, "lava_cauldron")
    else:
        R.set(8, 2, 6, "lava_cauldron"); R.set(7, 2, 6, cu("block", 2))
    for (x, y, z) in ((17, 11, 1), (17, 20, 17), (1, yc + 1, 17), (17, yc + 1, 1)):
        R.set(x, y, z, "campfire", lit="true", facing="west")
    dec.crates(R, 17, 11, 2, 2); dec.sack(R, 16, 11, 1); dec.jar(R, 2, yc + 1, 2); dec.hourglass(R, 3, yc + 1, 16); dec.web(R, 1, 32, 17)
    for (x, z, n) in ((4, 4, 3), (14, 14, 3), (4, 14, 4), (14, 4, 2)): hang(R, x, 32, z, n)
    return finish(R, [(3, 2, 3, "melee"), (15, 2, 15, "melee"), (3, 2, 15, "skirmisher"), (15, 2, 3, "ranged"), (13, 11, 2, "ranged"),
                      (9, yc + 1, 2, "ranged"), (2, yc + 1, 9, "ranged"), (16, yc + 1, 9, "ranged")])


def foremans_office(v=0):
    """The Foreman's Office: a small, dense room off the floor. A step up at the north end is the foreman's desk (a smithing table, lecterns,
    a ledger stack), a vault door set in its back wall, shelves of sample jars; the south is a cramped bench room with a blast furnace for tests,
    a tool rack and crates. A gallery-ledge four up along the west wall holds the plan chests. Doors: south, east, and west (the ledge).
    Variant b: the desk is turned over, the vault door stands ajar."""
    W, Ht, D = 13, 10, 17
    g = Grid(W, D)
    g.paint(1, 1, 11, 4, "3").paint(1, 5, 11, 15, "2").paint(1, 6, 3, 12, "5")
    R, cells = works(W, Ht, D, 603, v, g.rows(), lambda x, z, h: {2: 7, 3: 6, 5: 4}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(1,), age=lambda x, z: 1, lamp=3)
    R.flight(1, 14, "north", 2, 5, width=2)
    # the desk is one step up from the floor: a full-width row of stairs makes it walk-on, not a jump
    for x in range(1, 12): stairs(R, x, 3, 5, "north")
    risers(R, cells, off=1, band=1)
    C.sliding_door(R, 5, 4, 1, "south", locked=(v == 0))
    R.set(2, 4, 2, "smithing_table"); R.set(3, 4, 2, "lectern", facing="south"); R.set(9, 4, 2, "lectern", facing="south")
    for x in (8, 10): R.set(x, 4, 4, "barrel", facing="up")
    if v == 0:
        for x in range(5, 8): R.set(x, 4, 3, "spruce_slab", type="top")
        R.set(6, 5, 3, "candle", candles=3, lit="true")
    else:
        R.set(5, 4, 3, "spruce_slab", type="top"); R.set(7, 4, 4, "spruce_slab", type="bottom"); R.set(6, 4, 4, "spruce_stairs", facing="west", half="bottom")
    for z in (7, 9, 11):                                               # plan chests on the ledge
        R.set(1, 6, z, "chest", facing="east")
    for x in (3, 9): furnace(R, x, 3, 14, "north", lit=(x == 3))
    R.set(6, 3, 14, "grindstone", face="floor", facing="north"); R.set(5, 3, 14, "anvil", facing="east")
    for z in (8, 10, 12):
        R.set(11, 3, z, "barrel", facing="up"); R.set(11, 4, z, "barrel", facing="up") if z == 10 else None
    dec.jar(R, 4, 4, 1); dec.jar(R, 8, 4, 1); dec.jar(R, 10, 4, 1); dec.sack(R, 11, 3, 6); dec.crates(R, 11, 3, 14, 2); dec.hourglass(R, 3, 4, 3)
    dec.candles(R, 10, 4, 2, 2); dec.web(R, 11, 8, 15)
    for (x, z) in ((6, 8), (6, 12)): hang(R, x, 8, z, 2)
    R.door("south", 6, 2); R.door("east", 9, 2); R.door("west", 9, 5)
    return finish(R, [(6, 3, 10, "melee"), (9, 3, 8, "melee"), (4, 3, 13, "skirmisher"), (2, 6, 9, "ranged"), (8, 4, 3, "ranged"), (10, 3, 13, "melee")])


def steam_gallery(v=0):
    """The Steam Gallery (a trap room): a long deck of grate over a lava sump, with solid beams of polished deepslate every eighth block as the
    safe lines across it; patches of grate give way while the room is fought and the lava creeps up. Raised benches down both walls (solid)
    with fire-charge dispensers firing across the deck on a pulse, and pipes venting steam. Doors: south and north (the deck), west (a bench).
    Variant b: the beams run lengthways, the dispensers are on the west bench only."""
    W, Ht, D = 15, 10, 33
    g = Grid(W, D)
    g.paint(1, 1, 13, 31, "4")
    R, cells = works(W, Ht, D, 604, v, g.rows(), lambda x, z, h: 5)
    skin(R, cells)
    frame(R, cells, step=4, off=2, bands=(1, 3), age=lambda x, z: 2, lamp=3)
    for x in range(4, 11):
        for z in range(2, 31):
            for y in (2, 3): R.air(x, y, z)
            R.set(x, 1, z, "lava"); R.set(x, 4, z, GRATE)
    beams = [(x, z) for z in (3, 11, 19, 27) for x in range(4, 11)] if v == 0 else [(x, z) for x in (5, 9) for z in range(2, 31)]
    for (x, z) in beams:
        R.set(x, 4, z, "polished_deepslate")
        if R.is_air(x, 3, z): R.set(x, 3, z, "polished_deepslate_wall"); R.set(x, 2, z, "polished_deepslate_wall")
    for (x, z) in (((6, 7), (8, 15), (6, 23), (8, 30)) if v == 0 else ((7, 6), (7, 14), (7, 22), (7, 29))):
        R.event(x, 4, z, "crumble r=1 depth=1 at=2", base=GRATE)
    R.event(7, 1, 16, "rise fluid=lava h=2 r=8 every=140 from=2", base="magma_block")
    for z in range(1, 32):                                             # the benches: solid, with props
        for x in (1, 2, 12, 13):
            R.mix(x, 4, z, DARK)
    for z in (6, 12, 18, 24):
        if v == 0 or z % 12 == 6:
            R.dispenser(1, 6, z, "east", "minecraft:fire_charge"); R.pulse(0, 6, z, 64, (z * 5) % 64, 4, 1)
        if v == 0: R.dispenser(13, 6, z + 3, "west", "minecraft:fire_charge"); R.pulse(14, 6, z + 3, 64, (z * 5 + 32) % 64, 4, 1)
    for z in (4, 9, 15, 21, 28):
        pipe(R, [(13, 5, z), (13, 8, z)], age=2) if z % 2 else pipe(R, [(1, 5, z), (1, 8, z)], age=2)
    for z in (5, 10, 16, 22, 29):
        R.set(2, 5, z, "water_cauldron", level="3") if z % 2 else pile(R, 12, 5, z, 2)
    dec.sack(R, 13, 5, 2); dec.sack(R, 2, 5, 31 - 1); dec.crates(R, 12, 5, 30, 2); dec.jar(R, 2, 5, 14); dec.web(R, 1, 8, 1); dec.hourglass(R, 13, 5, 18)
    for (x, z) in ((7, 7), (7, 15), (7, 23)): hang(R, x, 9, z, 2)
    R.door("south", 7, 4); R.door("north", 7, 4); R.door("west", 16, 4)
    return finish(R, [(7, 5, 3, "melee"), (7, 5, 19, "melee"), (7, 5, 27, "skirmisher"), (2, 5, 9, "ranged"), (12, 5, 22, "ranged"), (2, 5, 26, "ranged")])


def gear_hall(v=0):
    """The Gear Hall: the Works' drive hall. A ring walk three up round a sunken pit; in the pit a great gear lies flat, a ring of copper with
    four spokes round a hub whose axle rises to the vault (the players' arena, a step up from the pit floor); stairs down at the four middles; four
    corner towers six up with a stair each, rails along every drop. Doors: the four middles of the ring. Variant b: the gear has seized and
    broken: half its rim is missing, and the axle has dropped a plate across the pit."""
    W, Ht, D = 25, 14, 25
    g = Grid(W, D)
    g.paint(1, 1, 23, 23, "3").paint(6, 6, 18, 18, "1")
    for (x0, z0) in ((1, 1), (20, 1), (1, 20), (20, 20)): g.paint(x0, z0, x0 + 3, z0 + 3, "5")
    R, cells = works(W, Ht, D, 605, v, g.rows(), lambda x, z, h: {1: 12, 3: 10, 5: 8}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(1,), age=lambda x, z: 1 if h_of(cells, x, z) < 4 else 2, lamp=3)
    R.flight(11, 6, "north", 1, 3, width=3); R.flight(13, 18, "south", 1, 3, width=3)
    R.flight(6, 13, "west", 1, 3, width=3); R.flight(18, 11, "east", 1, 3, width=3)
    R.flight(6, 2, "west", 3, 5, width=2); R.flight(18, 2, "east", 3, 5, width=2)
    R.flight(6, 21, "west", 3, 5, width=2); R.flight(18, 21, "east", 3, 5, width=2)
    risers(R, cells, off=1, band=1, rail_y=True)
    cx, cz = 12, 12                                                    # the gear: a rim ring, four spokes, a hub, an axle to the vault
    for x in range(6, 19):
        for z in range(6, 19):
            d = math.hypot(x - cx, z - cz)
            on_rim = 4.0 <= d <= 5.2
            spoke = (abs(x - cx) <= 0 or abs(z - cz) <= 0) and d <= 4.6
            if v == 1 and x < cx and z < cz and on_rim: continue
            if on_rim or spoke or d <= 1.5: R.set(x, 2, z, cu("cut", 1) if (x + z) % 2 else cu("block", 1))
    for y in range(3, 12): R.set(cx, y, cz, cu("block", 0) if y % 3 else "polished_deepslate")
    if v == 1:
        for (x, z) in ((10, 12), (11, 12), (12, 11), (12, 12)): R.air(x, 3, z)
        for y in range(3, 7): R.air(cx, y, cz)
        for x in range(9, 12):
            for z in (8, 9): R.set(x, 2, z, cu("block", 2))
    for (x, z) in ((3, 12), (21, 12), (12, 3), (12, 21)):
        R.set(x, 4, z, "barrel", facing="up")
    furnace(R, 2, 4, 8, "east", lit=False); furnace(R, 22, 4, 16, "west", lit=False)
    pile(R, 3, 4, 8, 3); pile(R, 21, 4, 16, 2, "gold_ingot_pile")
    dec.sack(R, 2, 4, 15); dec.sack(R, 22, 4, 9); dec.crates(R, 3, 6, 3, 2); dec.jar(R, 21, 6, 3)
    dec.hourglass(R, 3, 6, 21); dec.web(R, 23, 11, 23)
    for (x, z) in ((9, 9), (15, 15), (9, 15), (15, 9)): hang(R, x, 12, z, 3)
    R.door("north", 12, 3); R.door("south", 12, 3); R.door("west", 12, 3); R.door("east", 12, 3)
    return finish(R, [(4, 4, 12, "melee"), (20, 4, 12, "melee"), (12, 4, 4, "skirmisher"), (12, 4, 20, "melee"), (2, 6, 2, "ranged"),
                      (22, 6, 22, "ranged"), (2, 6, 22, "ranged"), (22, 6, 2, "ranged"), (12, 3, 8, "brute")])


def h_of(cells, x, z):
    c = cells.get((x, z), "#")
    return int(c) if c.isdigit() else 9


ROOMS = {"foremans_office": (foremans_office, 2, dict()), "steam_gallery": (steam_gallery, 2, dict(max_open=0.5)), "gear_hall": (gear_hall, 2, dict(max_open=0.3)), "foundry_hall": (foundry_hall, 2, dict(max_open=0.4)), "crane_shaft": (crane_shaft, 2, dict(max_open=0.3))}


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n, chk = ROOMS[name]
        build(FOLDER, name, fn, variants=n, **chk)
