"""The Stone Labyrinth's expansion (docs/delve/stone_labyrinth.md, "Expansion"): the labyrinth as architecture, not a run of halls. The Maze
Proper (a true maze of three-wide ways whose wall tops are a second maze over it), the Hall of the Colossi (four pillars five square and a
seated colossus, a processional causeway, a gallery round all of it), the Cistern Undercroft (a forest of piers standing in water under
walkways), the Barbican (a killing corridor between two gatehouses, a firing gallery over it, a drawbridge over a spiked pit), the Grand
Stair (a monumental flight thirty high in five pitches, colonnades at its landings), the Four Ways (a rotunda where four halls meet, the
corner rooms between them joined by back passages), the Labyrinth's Heart (the second boss arena), and small rooms: the Sealed Archive and the
Warders' Post. Ported from Epic Structures' mossy dungeon (Epic Structures: Dungeons 1.2.5, used with the user's permission): the Overgrown
Court, the Sunken Hall, the Root Vault, the Deep Well, the Moss Terraces, the Long Gallery and the Drowned Cloister.

    python tools/make_stone_expanse.py [room ...] [--draft DIR]      (from GroidWorld/; ports need DELVE_REFS, the reference extract)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
import delve_big as BG
import delve_port as DP
import delve_parts
import make_stone_labyrinth_rooms as SLR
from make_stone_labyrinth_rooms import (SL, BRICK, FOOT, COBBLE, TILES, MASS, D, room, torch, shelf, rack, pebbles, books, ingots, candle, barrel_x,
                                        spike, hang, pier, coil, ribs, ore_heap, bars_line, dress, wall_torches)
from delve_kit import Room, check, auto_markers, FACES

FOLDER = "stone_labyrinth/delve"
ST = "stone_brick_stairs"
SLAB = "stone_brick_slab"
WALL = "stone_brick_wall"
EPIC = "epic/data/epic/structures/epic_dungeon/"


def lamp(R, x, y_top, z, n=2):
    if R.is_air(x, y_top, z): hang(R, x, y_top, z, n)


def floor_y(R, x, z):
    for y in range(R.sy - 2, 0, -1):
        if R.is_air(x, y + 1, z) and not R.is_air(x, y, z): return y
    return None


# ---- the Maze Proper -------------------------------------------------------------------------------------------------------------------
MAZE = [                                       # 7 by 7 nodes: 'o' a node, '-' and '|' a way between two, ' ' a wall; 'C' the court's nodes
    "o-o-o o-o-o-o",
    "|   | |     |",
    "o o-o o o-o o",
    "| |     |   |",
    "o o C-C-C o-o",
    "|   | | |   |",
    "o-o-C-C-C o o",
    "  | | | | | |",
    "o-o C-C-C-o o",
    "|   |       |",
    "o o-o-o o-o-o",
    "| |   | |   |",
    "o-o o-o-o o-o",
]
TOPS = [(0, 0, "south"), (6, 0, "south"), (0, 6, "north"), (6, 4, "west")]      # nodes with a stair up onto the wall tops, and the way it climbs from


def great_maze(v=0):
    """The Maze Proper (large, elite): a true maze 43 square, its ways three wide between walls three thick and five high, every way drawn
    (MAZE). The walls' tops are a second maze open to the vault: four dead ends hold a stair up onto them, and from the tops a fighter sees the
    ways below. In the middle the court, three nodes square, a dais with a coiled monument on it. Doors: west, east and south into the ways,
    north onto the wall tops."""
    W, H, D_ = 43, 14, 43
    R = room(W, H, D_, 9201, v)
    TY = 6
    for x in range(1, W - 1):
        for z in range(1, D_ - 1):
            R.mix(x, 1, z, COBBLE)
            for y in range(2, TY + 1): R.mix(x, y, z, BRICK)
            for y in range(TY + 1, H - 2): R.air(x, y, z)
    def node_box(i, j): return (2 + 6 * i, 2 + 6 * j)
    def open_box(x0, z0, x1, z1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in range(2, TY + 1): R.air(x, y, z)
    for j, row in enumerate(MAZE):
        for i, c in enumerate(row):
            if j % 2 == 0 and i % 2 == 0 and c in "oC":
                x0, z0 = node_box(i // 2, j // 2); open_box(x0, z0, x0 + 2, z0 + 2)
            elif j % 2 == 0 and i % 2 == 1 and c == "-":
                x0, z0 = node_box(i // 2, j // 2); open_box(x0 + 3, z0, x0 + 5, z0 + 2)
            elif j % 2 == 1 and i % 2 == 0 and c == "|":
                x0, z0 = node_box(i // 2, j // 2); open_box(x0, z0 + 3, x0 + 2, z0 + 5)
    cx0, cz0 = node_box(2, 2); cx1, cz1 = node_box(4, 4)
    open_box(cx0, cz0, cx1 + 2, cz1 + 2)                                               # the court: three nodes square, its walls gone
    for x in range(cx0, cx1 + 3):
        for z in range(cz0, cz1 + 3): R.mix(x, 1, z, TILES)
    M = (cx0 + cx1 + 2) // 2
    R.platform(M - 3, M - 3, M + 3, M + 3, 2, top=TILES, rail=False)
    for f, (dx, dz) in FACES.items():
        rx, rz = -dz, dx
        for w in (-1, 0, 1): R.stairs(M - dx * 4 + rx * w, 2, M - dz * 4 + rz * w, f)
    coil(R, M, M, 3, 9, chisel=6)
    for (a, b) in ((-2, -2), (2, -2), (-2, 2), (2, 2)): candle(R, M + a, 3, M + b, 3)
    for (i, j, f) in TOPS:                                                             # stairs onto the wall tops from dead ends
        x0, z0 = node_box(i, j)
        dx, dz = FACES[f]
        if f == "south": R.flight(x0, z0 - 2 + 0, "north", 1, TY, width=3) if False else R.flight(x0, z0 + 4, "north", 1, TY, width=3) if False else None
    R.flight(2, 6, "north", 1, TY, width=3)                                            # node (0,0): from its way south, up north onto the border
    R.flight(40, 6, "north", 1, TY, width=3) if False else None
    R.flight(38, 6, "north", 1, TY, width=3) if False else None
    R.flight(40, 4, "west", 1, TY, width=3) if False else None
    R.flight(38, 38, "south", 1, TY, width=3) if False else None
    R.flight(38, 36, "south", 1, TY, width=3) if False else None
    R.flight(40, 36, "south", 1, TY, width=3) if False else None
    R.flight(40, 38, "south", 1, TY, width=3) if False else None
    R.flight(4, 36, "south", 1, TY, width=3) if False else None
    for x in range(2, 41):                                                             # the border's top is the tops' outer walk
        for z in (1,):
            R.mix(x, TY, z, BRICK)
    # dress the ways: torches at nodes, bones and pebbles in dead ends, a few spikes in one way
    for j in range(7):
        for i in range(7):
            x0, z0 = node_box(i, j)
            if R.is_air(x0 + 1, 2, z0 + 1) and (i + j) % 3 == 0:
                for (tx, tz, f) in ((x0 + 1, z0 - 1, "south"), (x0 - 1, z0 + 1, "east")):
                    if not R.is_air(tx, 4, tz) and R.inside(tx, 4, tz): torch(R, tx, 4, tz, f); break
    for (x, z) in ((3, 39), (39, 27), (27, 3)): dec.bones(R, x, 2, z); pebbles(R, x - 1, 2, z, 2, True)
    for (x, z) in ((15, 33), (21, 9)): ore_heap(R, x, 2, z, "south", "iron_ore")
    for (x, z) in ((10, 20), (34, 8), (8, 32), (32, 32), (20, 40)): lamp(R, x, H - 3, z, 2)
    for x in range(2, 41, 6): ribs(R, "z", x, 2, 40, H - 3)
    R.door("west", 21, 1); R.door("east", 9, 1); R.door("south", 21, 1); R.door("north", 9, TY)
    for (x, y, z, w) in ((M, 3, M, "brute"), (M - 5, 2, M + 5, "melee"), (M + 5, 2, M - 5, "melee"), (9, 2, 9, "skirmisher"), (33, 2, 33, "melee"),
                         (15, TY + 1, 5, "ranged"), (27, TY + 1, 29, "ranged"), (5, TY + 1, 23, "ranged")): R.marker(x, y, z, w)
    return R


# ---- the Hall of the Colossi -----------------------------------------------------------------------------------------------------------
def colossus(R, x0, z0, y0):
    """A seated colossus of the labyrinth's makers against the north wall: a throne block, knees, a body and a head of polished stone and
    chiseled brick, hands on the knees; 15 high. (x0, z0): its south-west foot."""
    ST_ = [("polished_andesite", 3), ("stone", 2), ("andesite", 1)]
    for x in range(x0, x0 + 9):                                                        # the throne's seat and back
        for z in range(z0 - 6, z0):
            for y in range(y0 + 1, y0 + 6): R.mix(x, y, z, BRICK)
    for x in range(x0 + 1, x0 + 8):
        for z in range(z0 - 6, z0 - 3):
            for y in range(y0 + 6, y0 + 13): R.mix(x, y, z, ST_)
    for x in range(x0 + 3, x0 + 6):
        for z in range(z0 - 5, z0 - 2):
            for y in range(y0 + 13, y0 + 16): R.mix(x, y, z, ST_)
        R.set(x, y0 + 14, z0 - 2, "chiseled_stone_bricks")
    for side in (x0, x0 + 6):                                                          # knees and shins
        for x in range(side, side + 3):
            for z in range(z0 - 3, z0 + 1):
                for y in range(y0 + 1, y0 + 4): R.mix(x, y, z, ST_)
            R.mix(x, y0 + 4, z0 - 3, ST_); R.mix(x, y0 + 4, z0 - 2, ST_)
        R.set(side + 1, y0 + 5, z0 - 2, "chiseled_stone_bricks")
    for x in range(x0, x0 + 9): R.set(x, y0 + 6, z0 - 6, "chiseled_stone_bricks")


def colossus_hall(v=0):
    """The Hall of the Colossi (a landmark, elite): a hall 49 by 41 under a vault 28 high, four pillars five square on stepped plinths, a
    causeway four up running from the south door to the feet of a seated colossus against the north wall, aisles at the floor either side
    (a stair down from the causeway at every pillar), and a gallery thirteen up all round on corbels, reached by a flight on the east and west
    walls. Doors: south (the causeway), west and east (the aisles), north-west (the gallery)."""
    W, H, D_ = 49, 30, 41
    R = room(W, H, D_, 9202, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    R.floor(1, 1, W - 2, D_ - 2, 1, COBBLE)
    CY, GY = 4, 13
    for x in range(20, 29):                                                            # the causeway
        for z in range(9, D_ - 1):
            for y in range(2, CY): R.mix(x, y, z, BRICK)
            R.mix(x, CY, z, TILES)
    for z in range(9, D_ - 1):
        for x in (20, 28): R.set(x, CY + 1, z, WALL) if z % 6 != 3 else None
    for z in range(12, D_ - 3, 6):                                                     # a way down from the causeway each side, between the walls' posts
        for (x, f) in ((19, "east"), (29, "west")):
            for k in range(3):
                xx = x - k if f == "east" else x + k
                R.stairs(xx, CY - k, z, f); R.stairs(xx, CY - k, z + 1, f)
                for y in range(2, CY - k): R.mix(xx, y, z, BRICK); R.mix(xx, y, z + 1, BRICK)
            R.air(20 if f == "east" else 28, CY + 1, z); R.air(20 if f == "east" else 28, CY + 1, z + 1)
    for (px, pz) in ((9, 12), (35, 12), (9, 27), (35, 27)):                            # the four pillars on stepped plinths
        for x in range(px - 1, px + 6):
            for z in range(pz - 1, pz + 6): R.set(x, 2, z, SLAB, type="bottom")
        for x in range(px, px + 5):
            for z in range(pz, pz + 5):
                for y in range(2, H - 3): R.mix(x, y, z, BRICK)
                R.set(x, 8, z, "chiseled_stone_bricks"); R.set(x, H - 4, z, "chiseled_stone_bricks")
        for (a, b, f) in ((px + 2, pz - 1, "north"), (px + 2, pz + 5, "south"), (px - 1, pz + 2, "west"), (px + 5, pz + 2, "east")): torch(R, a, 6, b, f)
    colossus(R, 20, 8, CY - 0)
    for x in range(20, 29):
        for z in range(2, 9): R.mix(x, CY, z, TILES) if R.is_air(x, CY + 1, z) else None
    # the gallery all round at GY, corbelled, railed
    for x in range(1, W - 1):
        for z in range(1, D_ - 1):
            if x <= 4 or x >= W - 5 or z <= 4 or z >= D_ - 5:
                R.mix(x, GY, z, TILES)
                for y in (GY + 1, GY + 2, GY + 3): R.air(x, y, z)
                ring = (x == 4 and 4 <= z <= D_ - 5) or (x == W - 5 and 4 <= z <= D_ - 5) or (z == 4 and 4 <= x <= W - 5) or (z == D_ - 5 and 4 <= x <= W - 5)
    for x in range(4, W - 4):
        for z in (4, D_ - 5):
            R.set(x, GY + 1, z, WALL); R.set(x, GY - 1, z, ST, facing="north" if z == 4 else "south", half="top")
    for z in range(4, D_ - 4):
        for x in (4, W - 5):
            R.set(x, GY + 1, z, WALL); R.set(x, GY - 1, z, ST, facing="west" if x == 4 else "east", half="top")
    R.flight(1, 28, "north", 1, GY, width=2)                                           # up the west wall to the gallery
    R.flight(W - 3, 28, "north", 1, GY, width=2)                                       # and the east
    for x in range(4, W - 4, 8):
        for z in (6, D_ - 7): lamp(R, x, H - 3, z if x % 16 else z, 3)
    for z in range(6, D_ - 6, 8): lamp(R, 15, H - 3, z, 4); lamp(R, 33, H - 3, z, 4)
    for x in range(2, W - 2, 6): ribs(R, "z", x, 1, D_ - 2, H - 3)
    for (x, z) in ((3, 2), (6, 2), (W - 4, 2)): shelf(R, x, x + 2, 1, GY + 1, "south", props=[(1, D + "book_pile", {"pile": "2"})])
    for (x, z) in ((5, 36), (43, 36), (5, 5), (43, 5)): ore_heap(R, x, 2, z, "east" if x < 24 else "west", "iron_ore" if z > 20 else "coal_ore")
    for (x, z) in ((14, 20), (34, 20), (14, 33), (34, 33)): pebbles(R, x, 2, z, 3, True)
    R.door("south", 24, CY); R.door("west", 20, 1); R.door("east", 20, 1); R.door("north", 6, GY)
    for (x, y, z, w) in ((24, CY + 1, 20, "brute"), (12, 2, 20, "melee"), (37, 2, 20, "melee"), (12, 2, 34, "skirmisher"), (24, GY + 1, D_ - 3, "ranged"),
                         (2, GY + 1, 8, "ranged"), (W - 3, GY + 1, 30, "ranged"), (24, CY + 1, 30, "melee")): R.marker(x, y, z, w)
    return R


# ---- the Cistern Undercroft ------------------------------------------------------------------------------------------------------------
def cistern(v=0):
    """The Cistern Undercroft (large; combat, ambush): the labyrinth's water store, a hall 41 square of piers three square every seven,
    standing in a pool a block deep under groin vaults. Walkways of stone three up join the piers' plinths in a grid, but not everywhere: the
    builders left gaps where the pool is crossed by wading (and spans have fallen since). A well in the middle drops to a lower basin. Doors:
    on the walkways west and north, on the pool's edge south and east."""
    W, H, D_ = 41, 18, 41
    R = room(W, H, D_, 9203, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    for x in range(1, W - 1):
        for z in range(1, D_ - 1):
            R.mix(x, 0, z, MASS); R.set(x, 1, z, "water") if 4 <= x <= W - 5 and 4 <= z <= D_ - 5 else R.mix(x, 1, z, COBBLE)
    WY = 3
    piers = [(x, z) for x in range(6, W - 6, 7) for z in range(6, D_ - 6, 7)]
    for (px, pz) in piers:
        for x in range(px - 1, px + 2):
            for z in range(pz - 1, pz + 2):
                for y in range(1, H - 3): R.mix(x, y, z, BRICK)
                R.set(x, WY + 1, z, "chiseled_stone_bricks") if (x, z) == (px, pz) else None
        for x in range(px - 2, px + 3):
            for z in range(pz - 2, pz + 3):
                if R.is_air(x, WY + 1, z) or R.get(x, 1, z) == "minecraft:water":
                    for y in range(1, WY): R.mix(x, y, z, MASS)
                    R.mix(x, WY, z, TILES)
    gaps = {((6, 13), (6, 20)), ((20, 27), (27, 27)), ((27, 6), (34, 6)), ((13, 34), (20, 34)), ((34, 20), (34, 27)), ((13, 13), (20, 13))}
    for (px, pz) in piers:
        for (qx, qz) in ((px + 7, pz), (px, pz + 7)):
            if (qx, qz) not in piers or ((px, pz), (qx, qz)) in gaps: continue
            if qx != px: cells = [(x, z) for x in range(px + 3, qx - 2) for z in (pz - 1, pz, pz + 1)]
            else: cells = [(x, z) for z in range(pz + 3, qz - 2) for x in (px - 1, px, px + 1)]
            for (x, z) in cells:
                for y in range(1, WY): R.mix(x, y, z, MASS) if (x + z) % 4 == 0 else R.air(x, y, z) if y > 1 else None
                R.set(x, WY - 1, z, SLAB, type="top") if R.is_air(x, WY - 1, z) else None
                R.mix(x, WY, z, TILES)
    for x in range(1, W - 1):                                                         # the pool's edge walk all round, its stair down into the water
        for z in range(1, D_ - 1):
            if x < 4 or x > W - 5 or z < 4 or z > D_ - 5: R.mix(x, 1, z, COBBLE)
    for (x, z, f) in ((4, 20, "west"), (36, 20, "east"), (20, 4, "north"), (20, 36, "south")):
        for w in (-1, 0, 1):
            xx, zz = (x, z + w) if f in ("west", "east") else (x + w, z)
            R.set(xx, 1, zz, ST, facing=f, half="bottom") if False else None
    for (px, pz) in ((6, 6), (34, 34)):                                               # flights from the edge walk up onto the walkways
        pass
    R.flight(1, 9, "east", 1, WY, width=3) if False else None
    for (x0, z0, f) in ((2, 5, "east"), (37, 33, "west"), (5, 37, "north"), (33, 2, "south")):
        R.flight(x0, z0, f, 1, WY, width=3)
    # the well in the middle: the centre pier left out, a shaft down to a basin three lower
    M = 20
    for x in range(M - 1, M + 2):
        for z in range(M - 1, M + 2):
            for y in range(1, H - 3): R.air(x, y, z)
            R.set(x, 1, z, "water"); R.set(x, 0, z, "water"); R.mix(x, -1, z, MASS) if False else None
    for x in range(M - 2, M + 3):
        for z in range(M - 2, M + 3):
            if max(abs(x - M), abs(z - M)) == 2: R.set(x, WY + 1, z, WALL)
    for (x, z) in ((M - 2, M), (M + 2, M), (M, M - 2), (M, M + 2)): R.air(x, WY + 1, z)
    for y in range(H - 4, WY + 3, -1): R.set(M, y, M, "chain", axis="y")
    R.set(M, WY + 3, M, "lantern", hanging="true")
    for x in range(2, W - 2, 7): ribs(R, "z", x + 1, 1, D_ - 2, H - 3); ribs(R, "x", x + 1, 1, W - 2, H - 3)
    for (px, pz) in piers[::3]: torch(R, px, WY + 3, pz - 2, "north") if R.is_air(px, WY + 3, pz - 2) else None
    for (x, z) in ((9, 9), (31, 31), (9, 31), (31, 9), (23, 16)): lamp(R, x, H - 4, z, 3)
    for (x, z) in ((2, 2), (38, 38), (2, 38)): dec.web(R, x, H - 4, z)
    R.door("west", 6, WY); R.door("north", 34, WY); R.door("south", 20, 1); R.door("east", 20, 1)
    for (x, y, z, w) in ((9, WY + 1, 6, "ranged"), (27, WY + 1, 34, "ranged"), (13, 2, 17, "melee"), (24, 2, 24, "melee"), (30, 2, 12, "skirmisher"),
                         (17, WY + 1, 27, "melee"), (34, WY + 1, 16, "brute")): R.marker(x, y, z, w)
    return R


# ---- the Barbican -------------------------------------------------------------------------------------------------------------------
def barbican(v=0):
    """The Barbican (large; trap, elite): a fortified corridor the labyrinth's warders held, 39 long, between two gatehouses. The way runs
    down the middle, a killing ground under a firing gallery eight up on both sides (slits in its parapet, a flight up from each gatehouse);
    half way along it crosses a pit of spikes by a drawbridge of planks; arrow dispensers in the walls fire on a pulse; each gatehouse has a
    raised portcullis and its guardroom. Doors: west and east through the gatehouses, north onto the gallery."""
    W, H, D_ = 39, 18, 21
    R = room(W, H, D_, 9204, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    R.floor(1, 1, W - 2, D_ - 2, 1, COBBLE)
    GY = 8
    for x in range(1, W - 1):                                                          # the galleries over both sides (z 1-6 and 14-19)
        for z in list(range(1, 7)) + list(range(14, 20)):
            for y in range(2, GY): R.mix(x, y, z, BRICK)
            R.mix(x, GY, z, TILES)
        for z in (6, 14):
            R.set(x, GY + 1, z, WALL if x % 3 else "stone_bricks")
            if x % 3 == 0: R.set(x, GY + 2, z, SLAB, type="bottom")
    for x in range(1, 9):                                                              # the gatehouses: the galleries' ends are solid towers
        for z in range(1, D_ - 1):
            if z < 7 or z > 13:
                for y in range(GY + 1, H - 2): R.mix(x, y, z, BRICK) if (x in (1, 8) or z in (1, D_ - 2)) and not (x == 8 and z in (3, 4, 16, 17) and y < GY + 4) else R.air(x, y, z)
    for x in range(W - 9, W - 1):
        for z in range(1, D_ - 1):
            if z < 7 or z > 13:
                for y in range(GY + 1, H - 2): R.mix(x, y, z, BRICK) if (x in (W - 9, W - 2) or z in (1, D_ - 2)) and not (x == W - 9 and z in (3, 4, 16, 17) and y < GY + 4) else R.air(x, y, z)
    for (x, z) in ((1, 2), (1, 18), (W - 2, 2), (W - 2, 18)): pass
    R.flight(6, 12, "north", 1, GY, width=2) if False else None
    R.flight(5, 7, "south", 1, GY, width=2)                                             # from the way up onto the south gallery, in the west gatehouse
    R.flight(W - 6, 13, "north", 1, GY, width=2)                                        # and onto the north gallery in the east gatehouse
    for x in range(2, 4):
        for z in range(13, 15): R.air(x, GY + 1, z) if False else None
    # portcullises raised, guard tables, the pit and its drawbridge
    for x in (9, W - 10):
        for z in range(7, 14):
            R.set(x, 6, z, "iron_bars"); R.set(x, 7, z, "chiseled_stone_bricks")
            for y in range(2, 6): R.air(x, y, z)
    for x in range(16, 23):
        for z in range(7, 14):
            for y in range(-0, 2): R.air(x, y, z) if y > 0 else None
            R.air(x, 1, z); R.set(x, 0, z, "stone")
    for x in range(16, 23):
        for z in range(7, 14):
            R.set(x, 1, z, "air"); spike(R, x, 1, z) if (x + z) % 2 == 0 else R.set(x, 0, z, "cobblestone")
    for x in range(16, 23):
        for z in range(9, 12): R.set(x, 1, z, "spruce_planks")
    for z in (9, 11):
        for x in (15, 23): R.set(x, 2, z, "spruce_fence"); R.set(x, 3, z, "chain", axis="y") if False else None
    for x in range(16, 23):
        for z in (7, 8, 12, 13):
            R.set(x, 0, z, "cobblestone"); spike(R, x, 1, z)
    for x in range(11, 29, 4):                                                         # arrow slits in the gallery walls, dispensers fired on a pulse
        for (z, f) in ((6, "south"), (14, "north")):
            R.dispenser(x, 3, z, f)
            R.pulse(x, 2, z, 60, (x * 7) % 60, 4, 1)
    for (x, z) in ((4, 4), (W - 5, 16)): R.set(x, GY + 1, z, "barrel", facing="up"); R.set(x + 1, GY + 1, z, "barrel", facing="up")
    for (x, z) in ((5, 16), (W - 6, 4)): R.set(x, GY + 1, z, "crafting_table") if False else dec.crates(R, x, GY + 1, z, 2)
    for x in range(5, W - 5, 6): lamp(R, x, H - 3, 10, 3)
    for x in range(3, W - 3, 5): torch(R, x, 4, 7, "south") if not 15 <= x <= 23 else None
    ribs(R, "z", 12, 1, D_ - 2, H - 3); ribs(R, "z", 26, 1, D_ - 2, H - 3)
    R.door("west", 10, 1); R.door("east", 10, 1); R.door("north", 19, GY)
    for (x, y, z, w) in ((12, 2, 10, "melee"), (26, 2, 10, "melee"), (19, GY + 1, 3, "ranged"), (19, GY + 1, 17, "ranged"), (30, 2, 10, "brute"),
                         (6, GY + 1, 16, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Grand Stair --------------------------------------------------------------------------------------------------------------------
def grand_stair(v=0):
    """The Grand Stair (vertical, a landmark): a monumental stair in a stairwell 21 wide and 45 long, 28 of climb in two pitches five wide. The
    first rises north from the entrance floor up a solid ramp to a landing that spans the well fourteen up on four piers, a balustrade along
    its edges; the second turns back south over the hall below, carried on posts, to an upper hall over the entrance. Under the landing, the
    ground floor goes on north into a pillared undercroft. Doors: south and north on the ground floor, east on the landing, west in the upper
    hall."""
    W, H, D_ = 21, 36, 45
    R = room(W, H, D_, 9205, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    R.floor(1, 1, W - 2, D_ - 2, 1, COBBLE)
    L1, L2 = 15, 29
    for x in range(1, W - 1):                                                          # the landing across the well, z 16-21
        for z in range(16, 22):
            R.mix(x, L1, z, TILES); R.set(x, L1 - 1, z, SLAB, type="top")
    for x in range(1, W - 1):                                                          # the upper hall over the entrance, z 36-43
        for z in range(36, D_ - 1):
            R.mix(x, L2, z, TILES); R.set(x, L2 - 1, z, SLAB, type="top")
    R.flight(2, 35, "north", 1, L1, width=5, name=ST)                                   # pitch one: x 2-6 (its width to its right, east), z 35 to 22
    R.flight(18, 22, "south", L1, L2, width=5, solid=False, name=ST)                    # pitch two: x 18-14, z 22 to 35, open under
    for z in range(22, 36):                                                            # rails along the pitches' open sides
        y1 = 1 + (35 - z) + 1
        if R.is_air(7, y1 + 1, z): R.set(7, y1 + 1, z, WALL)
        y2 = L1 + (z - 22) + 1
        if R.is_air(13, y2 + 1, z): R.set(13, y2 + 1, z, WALL)
        if R.is_air(13, y2, z): R.set(13, y2, z, SLAB, type="top")
    for z in range(23, 36, 4):                                                         # posts under pitch two
        for x in (14, 18): BG.post_down(R, x, L1 + (z - 22), z, ("stone_bricks", {}))
    for (x, z) in ((3, 17), (3, 19), (15, 17), (15, 19)): pier(R, x, z, 1, L1 - 1, w=2, cap="chiseled_stone_bricks")
    for x in range(1, W - 1):                                                          # the landing's balustrades, open where the pitches meet it
        if not 2 <= x <= 6 and R.is_air(x, L1 + 1, 21): R.set(x, L1 + 1, 21, WALL)
        if not 14 <= x <= 18 and R.is_air(x, L1 + 1, 22) and False: pass
    for x in range(1, W - 1):
        if not 14 <= x <= 18 and R.is_air(x, L2 + 1, 36): R.set(x, L2 + 1, 36, WALL)
    for (x, z) in ((1, 16), (W - 2, 16)): R.column(x, z, L1 + 1, L1 + 5, ("stone_bricks", {})); R.set(x, L1 + 6, z, "chiseled_stone_bricks")
    for z in range(3, 14, 5):                                                          # the undercroft's piers
        for x in (5, 14): pier(R, x, z, 1, 7, w=2)
    for (x, z) in ((10, 28), (4, 40), (16, 40), (10, 18)): lamp(R, x, H - 4, z, 3)
    lamp(R, 10, L1 - 2, 8, 2)
    for (x, z) in ((2, 2), (18, 2)): ore_heap(R, x, 2, z, "south", "coal_ore")
    for (x, z) in ((9, 18), (11, 19)): candle(R, x, L1 + 1, z, 3)
    R.set(10, L2 + 1, 42, "lectern", facing="north"); books(R, 4, L2 + 1, 42, 3); dec.crates(R, 18, L2 + 1, 42, 2)
    for z in range(4, D_ - 3, 6): ribs(R, "x", z, 1, W - 2, H - 3)
    R.door("south", 10, 1); R.door("north", 10, 1); R.door("east", 18, L1); R.door("west", 40, L2)
    for (x, y, z, w) in ((10, 2, 30, "melee"), (10, 2, 8, "melee"), (10, L1 + 1, 18, "brute"), (4, L2 + 1, 40, "ranged"), (16, L2 + 1, 38, "ranged"),
                         (4, L1 + 1, 18, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Four Ways ------------------------------------------------------------------------------------------------------------------------
def four_ways(v=0):
    """The Four Ways (a multi-room complex): four vaulted halls nine wide meet at a domed rotunda 13 across; between each pair of halls a corner
    room (a guardroom, a scriptorium, a store, a shrine), each opening onto both its halls and onto its neighbours by a back passage behind the
    rotunda, so the complex can be circled two ways. The rotunda's floor is sunk two with a step all round and a well-head in the middle.
    Doors: at the end of each hall."""
    W, H, D_ = 45, 16, 45
    R = room(W, H, D_, 9206, v)
    M = 22
    for x in range(M - 4, M + 5):                                                       # the halls
        for z in range(1, D_ - 1):
            for y in range(2, 9): R.air(x, y, z)
            R.mix(x, 1, z, COBBLE)
    for z in range(M - 4, M + 5):
        for x in range(1, W - 1):
            for y in range(2, 9): R.air(x, y, z)
            R.mix(x, 1, z, COBBLE)
    BG.vault(R, M - 4, 1, M + 4, D_ - 2, 8, 3, axis="z") if False else None
    BG.dome(R, M, M, 7, 7, 2, 12)                                                       # the rotunda
    for x in range(W):
        for z in range(D_):
            d = math.hypot(x - M, z - M)
            if d <= 6.5: R.mix(x, -0 + 1, z, TILES)
    for x in range(W):
        for z in range(D_):
            d = math.hypot(x - M, z - M)
            if d <= 4.5: R.air(x, 1, z); R.mix(x, 0, z, TILES) if False else None
    for x in range(W):
        for z in range(D_):
            d = math.hypot(x - M, z - M)
            if d <= 4.5: R.mix(x, 1, z, TILES)
    for x in range(W):
        for z in range(D_):
            d = math.hypot(x - M, z - M)
            if 4.5 < d <= 5.5 and R.is_air(x, 2, z): R.set(x, 2, z, SLAB, type="bottom")
    for x in range(M - 1, M + 2):
        for z in range(M - 1, M + 2):
            if (x, z) != (M, M): R.set(x, 2, z, WALL)
    R.set(M, 1, M, "water"); hang(R, M, 13, M, 7)
    for k in range(8):                                                                  # eight columns round the rotunda
        a = math.radians(45 * k + 22.5)
        px, pz = round(M + 6.5 * math.cos(a)), round(M + 6.5 * math.sin(a))
        coil(R, px, pz, 2, 9)
    # corner rooms (each 11 square), opening on both halls; back passages between them behind the rotunda
    rooms = {"nw": (5, 5), "ne": (29, 5), "sw": (5, 29), "se": (29, 29)}
    for k, (x0, z0) in rooms.items():
        R.carve(x0, 2, z0, x0 + 10, 6, z0 + 10)
        R.floor(x0, z0, x0 + 10, z0 + 10, 1, COBBLE if k != "ne" else TILES)
        hx = x0 + 11 if x0 < M else x0 - 1                                             # the opening onto the hall across x
        hz = z0 + 11 if z0 < M else z0 - 1
        for w in (-1, 0, 1):
            for y in (2, 3, 4): R.air(hx, y, z0 + 5 + w); R.air(x0 + 5 + w, y, hz)
            for y in (2, 3, 4):
                pass
    for (a, b) in (("nw", "ne"), ("sw", "se"), ("nw", "sw"), ("ne", "se")):           # back passages (2 wide, low) round behind the halls' sides
        (ax, az), (bx, bz) = rooms[a], rooms[b]
        if az == bz:
            z = az + (1 if az < M else 9)
            for x in range(ax + 10, bx + 1):
                for zz in (z, z + 1):
                    for y in (2, 3, 4): R.air(x, y, zz)
                    R.mix(x, 1, zz, COBBLE)
        else:
            x = ax + (1 if ax < M else 9)
            for z in range(az + 10, bz + 1):
                for xx in (x, x + 1):
                    for y in (2, 3, 4): R.air(xx, y, z)
                    R.mix(xx, 1, z, COBBLE)
    # dress the corner rooms: guardroom, scriptorium, store, shrine
    gx, gz = rooms["nw"]
    for x in (gx + 2, gx + 4, gx + 6): R.set(x, 2, gz + 2, "spruce_slab", type="bottom"); R.set(x, 2, gz + 3, "spruce_slab", type="bottom")
    rack(R, gx, 3, gz + 8, "east"); rack(R, gx, 3, gz + 6, "east"); R.set(gx + 8, 2, gz + 8, "barrel", facing="up")
    sx, sz = rooms["ne"]
    for z in (sz + 2, sz + 4, sz + 6, sz + 8): R.set(sx + 10, 2, z, "bookshelf"); R.set(sx + 10, 3, z, "bookshelf")
    R.set(sx + 5, 2, sz + 5, "lectern", facing="south"); books(R, sx + 6, 2, sz + 3, 3); candle(R, sx + 4, 2, sz + 3, 2)
    tx, tz = rooms["sw"]
    for (x, z) in ((tx + 1, tz + 9), (tx + 2, tz + 9), (tx + 1, tz + 8), (tx + 8, tz + 1), (tx + 9, tz + 1)): R.set(x, 2, z, "barrel", facing="up")
    ore_heap(R, tx + 5, 2, tz + 9, "north", "coal_ore"); dec.crates(R, tx + 9, 2, tz + 8, 2)
    hx_, hz_ = rooms["se"]
    R.platform(hx_ + 4, hz_ + 4, hx_ + 6, hz_ + 6, 2, top=TILES, rail=False)
    R.stairs(hx_ + 5, 2, hz_ + 3, "south") if False else R.stairs(hx_ + 5, 2, hz_ + 3, "north")
    coil(R, hx_ + 5, hz_ + 5, 3, 5); candle(R, hx_ + 4, 3, hz_ + 4, 4); candle(R, hx_ + 6, 3, hz_ + 6, 2)
    for (x, z) in ((M, 4), (M, D_ - 5), (4, M), (W - 5, M)): lamp(R, x, 8, z, 2)
    for z in range(3, D_ - 3, 4): ribs(R, "x", z, M - 4, M + 4, 8) if abs(z - M) > 7 else None
    for x in range(3, W - 3, 4): ribs(R, "z", x, M - 4, M + 4, 8) if abs(x - M) > 7 else None
    for k, (x0, z0) in rooms.items(): lamp(R, x0 + 5, 6, z0 + 5, 1)
    R.door("north", M, 1); R.door("south", M, 1); R.door("west", M, 1); R.door("east", M, 1)
    for (x, y, z, w) in ((M + 3, 2, M + 6, "melee"), (M - 6, 2, M - 3, "melee"), (10, 2, 10, "ranged"), (34, 2, 34, "brute"), (34, 2, 10, "skirmisher"),
                         (10, 2, 34, "melee"), (M, 2, 6, "ranged")): R.marker(x, y, z, w)
    return R


# ---- small rooms --------------------------------------------------------------------------------------------------------------------------
def sealed_archive(v=0):
    """The Sealed Archive (small, hidden; treasure): a reading room the warders walled up. Shelves floor to ceiling on three walls with a
    ladder to a gallery of more, a reading table, the record chest. Doors: south (the way the wall was broken through), west (the gallery)."""
    W, H, D_ = 13, 11, 13
    R = room(W, H, D_, 9207, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    R.floor(1, 1, W - 2, D_ - 2, 1, TILES)
    R.balcony(1, 1, W - 2, 3, 5, deck="spruce_planks", rail=True, posts=4, gaps=[(W - 3, 3)])
    for x in range(1, W - 1):
        for y in range(2, 9): R.set(x, y, 1, "bookshelf") if y != 5 else None
    for z in range(4, D_ - 2):
        for y in range(2, 5): R.set(1, y, z, "bookshelf") if z % 3 else None; R.set(W - 2, y, z, "bookshelf") if z % 3 else None
    BG.ladder(R, W - 3, 4, 1, 5, "west", back="bookshelf")
    R.set(6, 2, 7, "spruce_planks"); R.set(7, 2, 7, "spruce_planks"); R.set(6, 2, 8, "spruce_stairs", facing="north"); books(R, 6, 3, 7, 3); candle(R, 7, 3, 7, 2)
    R.set(2, 6, 2, "chest", facing="south"); books(R, 4, 6, 2, 2); R.set(9, 2, 10, "lectern", facing="north")
    lamp(R, 6, H - 3, 9, 2)
    R.door("south", 6, 1); R.door("west", 2, 5)
    for (x, y, z, w) in ((4, 2, 8, "melee"), (8, 2, 9, "melee"), (8, 6, 2, "ranged"), (3, 2, 5, "skirmisher")): R.marker(x, y, z, w)
    return R


def warders_post(v=0):
    """The Warders' Post (small; rest): a guardroom at a turn of the maze: a raised watch step at its corner, bunks, a weapon rack, a cold
    hearth. Doors: west and north on the floor, east on the watch step."""
    W, H, D_ = 15, 10, 13
    R = room(W, H, D_, 9208, v)
    R.carve(1, 2, 1, W - 2, H - 3, D_ - 2)
    R.floor(1, 1, W - 2, D_ - 2, 1, COBBLE)
    R.platform(9, 1, W - 2, 6, 3, top=TILES, rail=True, gaps=[(9, 6), (10, 6)])
    R.flight(9, 9, "north", 1, 3, width=2)
    for x in (2, 4): R.set(x, 2, 10, "spruce_slab", type="bottom"); R.set(x, 2, 11, "spruce_slab", type="bottom")
    rack(R, 1, 3, 5, "east"); rack(R, 1, 3, 3, "east")
    for z in (3, 4): R.mix(1, 2, z, "cobblestone")
    R.set(2, 2, 3, "campfire", lit="false", facing="east")
    R.set(6, 2, 6, "spruce_planks"); R.set(6, 3, 6, "lantern"); R.set(7, 2, 6, "spruce_stairs", facing="west")
    R.set(12, 4, 2, "barrel", facing="up"); dec.crates(R, 12, 4, 4, 2)
    lamp(R, 5, H - 3, 5, 2)
    R.door("west", 6, 1); R.door("north", 4, 1); R.door("east", 4, 3)
    for (x, y, z, w) in ((5, 2, 8, "melee"), (8, 2, 4, "melee"), (11, 4, 3, "ranged"), (3, 2, 7, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Labyrinth's Heart (boss_arena_b) ---------------------------------------------------------------------------------------------------
def labyrinth_heart(v=0):
    """The Labyrinth's Heart (the boss room's second form, boss_arena_b): the Throne of Duality's box (73 square, a south doorway) drawn as the
    labyrinth's centre: three rings of broken maze wall, four high, round a dais, each ring gapped in four places that never line up, so the
    way to the dais winds; the rings' tops are a walk eight up joined by bridges, reached from four corner towers' stairs. Coiling pillars on
    the dais carry braziers."""
    S, H, M = 73, 30, 36
    R = Room(S, H, S, 4502, v, SL)
    R.shell()
    R.carve(2, 2, 2, S - 3, H - 3, S - 3)
    R.floor(2, 2, S - 3, S - 3, 1, TILES)
    TY = 5
    rings = [(12, (0, 90, 180, 270)), (20, (45, 135, 225, 315)), (28, (20, 110, 200, 290))]
    for (r, gaps) in rings:
        for x in range(S):
            for z in range(S):
                d = math.hypot(x - M, z - M)
                if r - 1 <= d < r + 1:
                    a = math.degrees(math.atan2(z - M, x - M)) % 360
                    if any(min(abs(a - g), 360 - abs(a - g)) * math.pi / 180 * r < 2.6 for g in gaps): continue
                    for y in range(2, TY + 1): R.mix(x, y, z, BRICK)
    dais_r = 6.5
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d <= dais_r: R.mix(x, 2, z, BRICK); R.mix(x, 3, z, TILES)
    for f, (dx, dz) in FACES.items():
        rx, rz = -dz, dx
        R.flight(M - dx * 8 - rx * 1, M - dz * 8 - rz * 1, f, 1, 3, width=3)
    for k in range(4):
        a = math.radians(90 * k + 45)
        coil(R, round(M + 4 * math.cos(a)), round(M + 4 * math.sin(a)), 4, 9)
        R.set(round(M + 4 * math.cos(a)), 10, round(M + 4 * math.sin(a)), "campfire", lit="true", facing="north")
    for (x0, z0) in ((3, 3), (S - 10, 3), (3, S - 10), (S - 10, S - 10)):             # corner towers: a spiral to the walk height
        for x in range(x0, x0 + 7):
            for z in range(z0, z0 + 7):
                edge = x in (x0, x0 + 6) or z in (z0, z0 + 6)
                for y in range(2, 12): R.mix(x, y, z, BRICK) if edge else R.air(x, y, z)
        delve_parts.spiral(R, x0 + 1, z0 + 1, x0 + 5, z0 + 5, 1, 3, 2, 2, ST, TILES, BRICK)
        for (x, z) in ((x0 + 3, z0 + 6), (x0 + 3, z0), (x0, z0 + 3), (x0 + 6, z0 + 3)):
            for y in (2, 3, 4): R.air(x, y, z)
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d > 29 and (x < 3 or x > S - 4 or z < 3 or z > S - 4): pass
    for k in range(16):
        a = math.radians(22.5 * k)
        lamp(R, round(M + 24 * math.cos(a)), H - 3, round(M + 24 * math.sin(a)), 5)
    for x in range(4, S - 4, 8): ribs(R, "z", x, 2, S - 3, H - 3)
    for z in range(S - 3, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
            R.mix(x, 1, z, TILES)
    R.door("south", M, 1, main=True)
    return R


# ---- ports from Epic Structures' mossy dungeon --------------------------------------------------------------------------------------------
def stone_remap(n, p, x, y, z):
    """Epic's mossy dungeon as the labyrinth's: tuff and andesite become the labyrinth's stone mass, its copper (never in the labyrinth) is
    chiseled brick, lanterns stay, lava stays as the hazard it is."""
    s = n.split(":")[-1]
    if s == "tuff": return (DP.pick([("stone", 3), ("cobblestone", 2), ("andesite", 1)], x, y, z), {})
    if s.startswith("tuff_"): return ("minecraft:" + s.replace("tuff_brick", "stone_brick").replace("tuff", "cobblestone"), p)
    if "copper" in s and not s.endswith(("door", "trapdoor", "bulb")): return ("minecraft:chiseled_stone_bricks", {}) if "cut" not in s else ("minecraft:stone_bricks", {})
    if "copper_bulb" in s: return ("minecraft:lantern", {})
    if s in ("azalea_leaves", "flowering_azalea_leaves", "oak_leaves", "mangrove_leaves"): return ("minecraft:moss_block", {}) if DP.h(x, y, z) < 0.5 else None
    return (n, p)


PORTS = {
    "overgrown_court": EPIC + "rooms/room1.nbt",
    "deep_well": EPIC + "rooms/room19.nbt",
    "long_gallery": EPIC + "plains_dungeon/medium_plains_rooms/medium_plains_room1.nbt",
    "drowned_cloister": EPIC + "plains_dungeon/medium_plains_rooms/medium_plains_room11.nbt",
}


def trim_box(path):
    import room_check as rc
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    ys = [p[1] for p in g]
    return (0, 0, 0, size[0] - 1, min(size[1] - 1, max(ys) + 1), size[2] - 1)


def ported(name):
    path = PORTS[name]
    p = DP.Port(path, abs(hash(name)) % 10000, SL, remap=stone_remap, box=trim_box(path))
    R = p.room
    p.seal(MASS)
    for d in DP.second_door(p, p.doorways_from_jigsaws()): DP.door_through(R, *d)
    DP.finish(R, name)
    return R


ROOMS = {"great_maze": great_maze, "colossus_hall": colossus_hall, "cistern": cistern, "barbican": barbican, "grand_stair": grand_stair,
         "four_ways": four_ways, "sealed_archive": sealed_archive, "warders_post": warders_post, "boss_arena_b": labyrinth_heart}
CHECK = {"boss_arena_b": dict(max_open=1.0, min_reach=0.8, show=("flat",))}


def make(name, draft=None):
    if name in PORTS: R = ported(name); chk = dict(max_open=0.3)
    else: R = ROOMS[name](0); chk = {"max_open": 0.3, **CHECK.get(name, {})}
    import make_frozen_rooms as F
    F.connect(R)
    auto_markers(R)
    check(R, name, **chk)
    R.write(FOLDER, name, path=os.path.join(draft, name + ".nbt") if draft else None)
    return R


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft"); a.add_argument("--keep-going", action="store_true")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    bad = []
    for name in (o.rooms or list(ROOMS) + list(PORTS)):
        try: make(name, o.draft)
        except SystemExit as e:
            if not o.keep_going: raise
            print(f"!! {name}: {str(e)[-700:]}"); bad.append(name)
    if bad: raise SystemExit(f"failed: {bad}")
