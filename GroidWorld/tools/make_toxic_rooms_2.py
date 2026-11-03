"""Toxic Caves rooms, round 5 (docs/delve/toxic.md): radrock caverns shaped like caves, with the ruins of the old town in them (Alex's Caves'
toxic ruins: stone and smooth-stone brick shells broken to different heights, oxidised copper windows, rusty scaffold frames and rebar, waste
drums), no lanterns (the light is the acid's, the uranium's and the waste's), toxic waste spilled through every room.

    python3 tools/make_toxic_rooms_2.py [room ...] [--draft DIR]      (from GroidWorld/)

A cave's floor is painted from shapes laid by hand, each at chosen coordinates (an ellipse of shore, a rectangle of terrace), then carved, its
rises softened into slabs and stairs (make_toxic_rooms.soften: a slope is walked, never jumped); ruins, props, traps and spills are placed cell
by cell.
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
from make_toxic_rooms import (TOX, X, ROCK, ACID, FOLDER, step_check, carve, soften, ceiling, drip, dress_walls, stain, ruin, rack, catwalk, spill,
                              headroom)
from delve_kit import Room, check, auto_markers

HAD = "hadean_breathe:"
EB = "eeeabsmobs:"


# ---- painting a cave floor ----------------------------------------------------------------------------------
def paint(W, D, layers):
    """A cave's floor map from layers laid in order over rock: ("ell", cx, cz, rx, rz, ch), ("rect", x0, z0, x1, z1, ch), ("disc", cx, cz, r, ch),
    ("cell", x, z, ch). A later layer covers an earlier one; '#' is rock."""
    cells = {(x, z): "#" for x in range(W) for z in range(D)}
    for L in layers:
        k = L[0]
        for x in range(W):
            for z in range(D):
                if k == "ell": inside = ((x - L[1]) / L[3]) ** 2 + ((z - L[2]) / L[4]) ** 2 <= 1
                elif k == "rect": inside = L[1] <= x <= L[3] and L[2] <= z <= L[4]
                elif k == "disc": inside = math.hypot(x - L[1], z - L[2]) <= L[3]
                else: inside = (x, z) == (L[1], L[2])
                if inside and 1 <= x < W - 1 and 1 <= z < D - 1: cells[(x, z)] = L[-1]
    return cells


FLOOR = lambda c: None if c == "#" else 1 if c in "AU" else int(c)


def cave(W, H, D, seed, v, cells, head_base, bonus=lambda x, z: 0):
    """A room of radrock carved to the painted floor: acid in the 'A' cells, a pool of glowing uranium waste in the 'U' cells, rises softened."""
    step_check(cells, FLOOR)
    R = Room(W, H, D, seed, v, TOX); R.shell()
    carve(R, cells, FLOOR, headroom(cells, head_base, bonus))
    for (x, z), c in cells.items():
        if c == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
        if c == "U": R.set(x, 1, z, X + "unrefined_waste")
    soften(R, cells, FLOOR)
    return R


def top(R, x, z):
    """The first free cell over the ground at (x, z)."""
    for y in range(1, R.sy - 1):
        if R.is_air(x, y, z) and not R.is_air(x, y - 1, z) and R.get(x, y - 1, z) != ACID: return y
    return None


def mark(R, spots):
    for (x, z, who) in spots:
        y = top(R, x, z)
        if y: R.marker(x, y, z, who)


def drums(R, cells, h=1, kind="waste_drum"):
    """Drums stood in a lot, upright, in the order given (the dump's rows)."""
    for (x, z) in cells:
        y = top(R, x, z)
        if y is None: continue
        for k in range(h):
            if R.is_air(x, y + k, z): R.set(x, y + k, z, X + kind, facing="up")


# ---- the rooms ----------------------------------------------------------------------------------------------
def acid_lake(v=0):
    """The Acid Lake (a miniboss arena, a big fight): a great cavern round a lake of acid. A pump station stands in ruins on the island in the
    middle; rusted catwalks on scaffold legs cross from the west shore and the north shore to it, and a third reaches the south-east shore by way
    of a rock islet; the shore rises in three banks to the cave wall. Doors: west, east and south (the high shore). Variant b: the north
    catwalk has fallen into the lake (its legs stand in the acid) and the station's roof is gone."""
    W, H, D = 35, 16, 31
    cells = paint(W, D, [("ell", 17, 15, 16.5, 14.5, "5"), ("ell", 17, 15, 14.5, 12.5, "4"), ("ell", 17, 15, 13, 11, "3"), ("ell", 17, 15, 11.5, 9.5, "2"),
                         ("ell", 17, 15, 10.5, 8.5, "A"), ("ell", 17, 15, 4.5, 3.5, "2"), ("ell", 17, 15, 3.5, 2.5, "3"),
                         ("disc", 9, 10, 1.5, "2"), ("disc", 25, 19, 1.5, "2")])
    R = cave(W, H, D, 501, v, cells, 9, lambda x, z: 2 if math.hypot(x - 17, z - 15) < 9 else 0)
    # the catwalks, plate at shore height on scaffold legs
    west = [(x, z) for x in range(6, 14) for z in (14, 15)]
    catwalk(R, west, 3, legs=[(8, 14), (11, 15)], rail=[(7, 13), (10, 13), (7, 16), (10, 16)])
    north = [(x, z) for x in (17, 18) for z in range(5, 13)]
    if v == 0: catwalk(R, north, 3, legs=[(17, 7), (18, 10)], rail=[(16, 6), (19, 9), (16, 11)])
    else:
        for (x, z) in ((17, 7), (18, 10)):
            for y in (2, 3): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
        R.set(17, 2, 8, X + "rusty_scrap_metal_plate"); R.set(18, 2, 9, X + "rusty_scrap_metal_plate")
    east = [(x, z) for x in range(21, 27) for z in (17, 18)] + [(x, z) for x in (25, 26) for z in range(19, 23)]
    catwalk(R, east, 3, legs=[(23, 17), (25, 21)], rail=[(22, 16), (24, 19), (27, 21)])
    # the pump station on the island: walls broken to different heights, copper windows, a door each way, the pump inside
    ruin(R, 14, 13, 20, 17, 3, height=4, low=[(14, 13, 2), (20, 17, 3), (17, 13, 1)], gone=[(20, 13), (20, 14)],
         ways=[(14, 15), (17, 13), (17, 17), (20, 15)], windows=[(15, 5, 17, "waxed_oxidized_copper"), (19, 5, 13, "waxed_oxidized_copper")],
         roof=None if v == 1 else (15, 14, 19, 16), holes=[(16, 15), (18, 14)], rebar=[(14, 17, 2), (20, 16, 1)])
    for (x, y) in ((16, 4), (16, 5)): R.set(x, y, 15, X + "metal_barrel", facing="up")                # the pump: barrels under a scrap housing,
    R.set(17, 4, 15, X + "scrap_metal"); R.set(17, 5, 15, X + "rusty_scrap_metal_plate"); R.set(18, 4, 15, X + "nuclear_furnace_component")
    if v == 0:
        for y in range(6, 8): R.set(17, y, 15, "chain", axis="y")                                  # its hoist chain, to the roof
    # lots of drums dumped at the shore's top, spills, the waste glowing in the lake's shallows
    drums(R, [(3, 8), (4, 8), (3, 9), (30, 22), (31, 21), (30, 21)]); drums(R, [(4, 23), (5, 24)], h=2, kind="metal_barrel")
    for (x, z, r) in ((6, 22, 2), (28, 7, 2), (12, 4, 1), (24, 26, 1)): spill(R, x, z, r, R.v)
    for (x, z) in ((9, 10), (25, 19)): R.set(x, 2, z, X + "radrock_uranium_ore")             # the islets glow
    for (x, z, n) in ((10, 20, 2), (24, 9, 2), (17, 23, 1), (7, 6, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FLOOR, 0.3)
    stain(R, cells, FLOOR, [(6, 22), (28, 7)], 4)
    mark(R, [(17, 15, "brute"), (11, 14, "melee"), (17, 9, "melee"), (24, 18, "skirmisher"), (4, 15, "ranged"), (30, 13, "ranged"), (17, 27, "ranged"),
             (9, 25, "melee"), (27, 5, "flyer")])
    R.door("west", 15, 5); R.door("east", 15, 5); R.door("south", 17, 5)
    return R


def waste_dump(v=0):
    """The Waste Dump (a miniboss arena): a cave the town filled with its waste. The floor climbs in three terraces from the dump's low west end
    to its high east bank; the drums stand in lots on every terrace in rows (lanes between them), and a loading crane rusts over the low end:
    a scaffold tower to climb, its plate jib reaching east with a drum hung from it on a chain. Doors: west (the low end), east (the high
    bank), south. Variant b: the crane's jib has come down across the second terrace and the lots have been knocked over into the lanes."""
    W, H, D = 27, 14, 25
    cells = paint(W, D, [("ell", 13, 12, 12.5, 11.5, "2"), ("rect", 15, 2, 25, 22, "3"), ("rect", 18, 4, 25, 20, "4"), ("rect", 21, 6, 25, 18, "5")])
    for (x, z), c in list(cells.items()):                                                  # the terraces only inside the cave's outline
        if c != "#" and ((x - 13) / 12.5) ** 2 + ((z - 12) / 11.5) ** 2 > 1: cells[(x, z)] = "#"
    R = cave(W, H, D, 502, v, cells, 9)
    # the lots: rows of drums with lanes between them, on every terrace
    lots = [[(x, 5) for x in range(4, 9)], [(x, 19) for x in range(4, 9)], [(x, 8) for x in range(16, 18)] + [(16, 9)],
            [(x, 16) for x in range(16, 18)], [(19, z) for z in range(7, 10)], [(19, z) for z in range(14, 17)], [(23, z) for z in range(9, 12)]]
    for i, lot in enumerate(lots):
        if v == 1 and i % 2: lot = lot[::2]
        drums(R, lot, h=2 if i in (0, 1) else 1, kind="waste_drum" if i % 3 else "metal_barrel")
    if v == 1:
        for (x, z) in ((5, 7), (7, 17), (17, 12)): R.set(x, top(R, x, z), z, X + "waste_drum", facing="east")   # knocked over into the lanes
    # the crane: a scaffold tower (climbed), a plate deck on top, its jib east
    for x in (9, 10):
        for z in (11, 12):
            for y in range(3, 10): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    for x in range(8, 12):
        for z in range(10, 14):
            R.set(x, 10, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((8, 10), (11, 13), (8, 13)): R.set(x, 11, z, X + "rusty_rebar")
    if v == 0:
        for x in range(12, 17): R.set(x, 10, 11, X + "rusty_scrap_metal")
        for y in range(7, 10): R.set(16, y, 11, "chain", axis="y")
        R.set(16, 6, 11, X + "waste_drum", facing="up")
    else:
        for (x, y) in ((12, 9), (13, 8), (14, 7), (15, 6), (16, 5)): R.set(x, y, 11, X + "rusty_scrap_metal")
    for (x, z, r) in ((5, 12, 2), (18, 12, 1), (22, 20, 1)): spill(R, x, z, r, R.v)
    for (x, z, n) in ((6, 9, 2), (20, 4, 1), (13, 20, 2)): drip(R, x, z, n)
    dress_walls(R, cells, FLOOR, 0.3)
    stain(R, cells, FLOOR, [(5, 12), (13, 18)], 4)
    mark(R, [(12, 12, "brute"), (5, 9, "melee"), (5, 15, "melee"), (17, 12, "skirmisher"), (9, 11, "ranged"), (23, 7, "ranged"), (23, 17, "ranged"),
             (14, 4, "support")])
    R.door("west", 12, 2); R.door("east", 12, 5); R.door("south", 11, 2)
    return R


def bomb_crater(v=0):
    """The Bomb Crater (a miniboss arena): where something fell through the town into the caves. A round crater sunk in rings from the cave's
    rim walk down to a pool of glowing waste in the middle, a twisted steel frame standing in it (scaffold legs, plate decks at two heights,
    rebar wrenched out of it); the rim walk is broken by fallen rock. Doors: north, south and west (the rim). Variant b: the frame has
    collapsed into the pool, leaving one deck standing."""
    W, H, D = 29, 15, 29
    def ring(d):
        return "5" if d >= 12 else "4" if d >= 10.5 else "3" if d >= 8.5 else "2" if d >= 6.5 else "1" if d >= 4 else "U"
    layers = [("disc", 14, 14, 13.6, "5")]
    for r_, ch in ((12, "4"), (10.5, "3"), (8.5, "2"), (6.5, "1"), (4, "U")): layers.append(("disc", 14, 14, r_ - 0.01, ch))
    cells = paint(W, D, layers)
    for (x, z) in ((5, 4), (6, 4), (23, 22), (24, 21), (3, 18)): cells[(x, z)] = "#" if cells.get((x, z)) == "5" else cells.get((x, z))   # fallen rock on the rim
    R = cave(W, H, D, 503, v, cells, 9, lambda x, z: 3 if math.hypot(x - 14, z - 14) < 8 else 0)
    # the frame: four scaffold legs from the pool, decks at +4 and +8 (climbed by the legs), rebar wrenched out
    legs = ((12, 12), (16, 12), (12, 16), (16, 16))
    for (x, z) in legs:
        for y in range(2, 10 if v == 0 or (x, z) == (12, 12) else 5): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    for (y, (x0, z0, x1, z1)) in ((5, (12, 12, 16, 16)), (9, (12, 12, 14, 14))):
        if v == 1 and y == 9: continue
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x, z) not in legs and (x + z) % 5: R.set(x, y, z, X + "rusty_scrap_metal_plate")
    for (x, z, h) in ((16, 12, 3), (12, 16, 2), (14, 11, 2)):
        for k in range(h): R.set(x, (10 if v == 0 else 6) + k, z, X + "rusty_rebar")
    if v == 1:
        for (x, y, z) in ((15, 2, 15), (13, 2, 15), (14, 2, 16)): R.set(x, y, z, X + "rusty_scrap_metal")
    R.set(14, 1, 14, X + "block_of_uranium")                                                     # what fell, still glowing under the waste
    for (x, z, r) in ((4, 14, 1), (24, 10, 1), (14, 25, 1)): spill(R, x, z, r, R.v)
    drums(R, [(7, 3), (8, 3), (21, 25), (2, 11)])
    for (x, z, n) in ((8, 9, 2), (20, 19, 2), (19, 7, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FLOOR, 0.35)
    mark(R, [(14, 18, "brute"), (9, 14, "melee"), (19, 14, "melee"), (14, 6, "skirmisher"), (13, 13, "ranged"), (3, 14, "ranged"), (25, 14, "ranged"),
             (14, 24, "melee")])
    R.door("north", 14, 5); R.door("south", 14, 5); R.door("west", 14, 5)
    return R


def rising_sump(v=0):
    """The Rising Sump (a trap room): a low cave round a sump, its floor falling in steps to a drain in the middle; while the room is fought acid
    wells up out of the drain a layer at a time, three deep, and the only dry ground left is the ring of ledges round the wall and the valve stage, a
    plate deck on scaffold legs over the east ledge (a flight up to it). Doors: west and north (the ledges), south (the sump floor). Variant b:
    the stage's plates have rusted through in two places and the acid rises faster."""
    W, H, D = 23, 13, 21
    cells = paint(W, D, [("ell", 11, 10, 10.5, 9.5, "5"), ("ell", 11, 10, 8.5, 7.5, "4"), ("ell", 11, 10, 7, 6, "3"), ("ell", 11, 10, 5.5, 4.5, "2"),
                         ("ell", 11, 10, 3.5, 2.5, "1"), ("rect", 8, 15, 14, 19, "4"), ("rect", 9, 14, 13, 19, "3"), ("rect", 10, 13, 12, 19, "2")])
    R = cave(W, H, D, 504, v, cells, 7)
    R.set(11, 1, 10, "iron_bars")                                                                # the drain grate
    R.event(11, 1, 9, f"rise fluid=acid h=3 r=8 every={140 if v == 0 else 100} from=2", base=X + "acidic_radrock")
    # the valve stage over the east ledge: a plate deck on scaffold legs, a flight up to it from the south-east, the valves and their pipes on it
    deck = [(x, z) for x in range(16, 21) for z in range(7, 12)]
    catwalk(R, deck, 9, legs=[(16, 7), (20, 7), (16, 11), (20, 11)], rail=[(16, 9), (20, 8), (19, 7)])
    R.flight(17, 15, "north", 5, 9, width=2, name="stone_brick_stairs")
    for z in range(12, 16):                                                                   # the flight stands on rubble, not on air
        for x in (17, 18):
            y = 8
            while y > 1 and not R.get(x, y, z).endswith("stairs"): y -= 1
            for yy in range(y - 1, 0, -1):
                if not R.is_air(x, yy, z): break
                R.set(x, yy, z, "cobblestone")
    for (x, z) in ((18, 8), (19, 10)): R.set(x, 10, z, X + "metal_barrel", facing="up")
    R.set(17, 10, 9, "lever", face="floor", facing="east", powered="false")                   # the drain valve's handle
    for y in range(2, 9):                                                                    # the valve's pipe, down into the rock
        if R.is_air(20, y, 9): R.set(20, y, 9, "waxed_oxidized_cut_copper")
    if v == 1:
        for (x, z) in ((18, 10), (19, 8)): R.air(x, 9, z)                                         # b: the stage's plates rusted through
    for (x, z, r) in ((4, 5, 1), (18, 16, 1)): spill(R, x, z, r, R.v)
    drums(R, [(3, 12), (4, 13), (19, 4)])
    for (x, z, n) in ((7, 7, 2), (15, 13, 1), (11, 3, 2)): drip(R, x, z, n)
    dress_walls(R, cells, FLOOR, 0.3)
    mark(R, [(11, 8, "melee"), (8, 12, "melee"), (14, 11, "skirmisher"), (3, 9, "ranged"), (11, 2, "ranged"), (18, 9, "ranged")])
    R.door("west", 10, 5); R.door("north", 11, 5); R.door("south", 11, 2)
    return R


def crumble_gallery(v=0):
    """The Crumble Gallery (a trap room): an old mine gallery crossing a pit. Two plate decks span the pit between the west and east ledges, on
    scaffold legs; while the room is fought their plates give way a few at a time; stepping flame traps are set in the ledges' approaches; a
    rock ramp climbs out of the pit to the east ledge along the south wall. Doors: west and east (the ledges), north (the far end of the west
    ledge). Variant b: the narrow deck is already down and the pit floor is spiked with rebar."""
    W, H, D = 23, 12, 17
    rows = [
        "#######################",
        "#55555###########55555#",
        "#555554#########455555#",
        "#555554#########455555#",
        "#55555422222222224555##",
        "#5555542222222222455555",
        "555555422222222224555555"[:23],
        "#55555422222222224555555"[:23],
        "#55555422222222224555555"[:23],
        "#55555422222222224555555"[:23],
        "#5555542222222222455555#",
        "#555554222222222234555##",
        "##555542222222233455###",
        "###55542222223333445###",
        "####55#222233344455####",
        "######################"[:22] + "#",
        "#######################",
    ]
    rows = [r.ljust(23, "#")[:23] for r in rows]
    cells = {(x, z): rows[z][x] for z in range(D) for x in range(W)}
    for (x, z), c in list(cells.items()):
        if c == "2": cells[(x, z)] = "1"
        if c == "3": cells[(x, z)] = "2"
        if c == "4" and 7 <= x <= 16: cells[(x, z)] = "3"
    cells = {k: v_ for k, v_ in cells.items()}
    R = Room(W, H, D, 505, v, TOX); R.shell()
    step_fix = {(x, z): c for (x, z), c in cells.items()}
    carve(R, step_fix, FLOOR, headroom(step_fix, 7))
    soften(R, step_fix, FLOOR)
    # the decks at ledge height (top 5): a broad one at z 7-9, a narrow one at z 3-4
    broad = [(x, z) for x in range(7, 17) for z in (7, 8, 9)]
    narrow = [(x, z) for x in range(7, 17) for z in (4,)]
    catwalk(R, broad, 5, legs=[(9, 7), (14, 9), (9, 9), (14, 7)])
    if v == 0: catwalk(R, narrow, 5, legs=[(10, 4), (14, 4)])
    for i, (x, z) in enumerate(((9, 8), (12, 7), (15, 9), (11, 9), (13, 8))):
        R.event(x, 5, z, f"crumble r=1 depth=1 at={2 + i % 3}", base=X + "rusty_scrap_metal_plate")
    if v == 0:
        for i, x in enumerate((10, 13)): R.event(x, 5, 4, f"crumble r=1 depth=1 at={2 + i}", base=X + "rusty_scrap_metal_plate")
    for (x, z) in ((5, 7), (5, 9), (18, 8)): R.set(x, 5, z, EB + "stepping_flame_trap", open="false")
    if v == 1:
        for (x, z) in ((9, 6), (12, 10), (14, 5), (11, 12)): R.set(x, 2, z, X + "rusty_rebar"); R.set(x, 3, z, X + "rusty_rebar")
    drums(R, [(2, 2), (3, 2), (20, 2)]); spill(R, 11, 11, 1, R.v); spill(R, 3, 12, 1, R.v)
    for (x, z, n) in ((10, 6, 2), (13, 11, 1)): drip(R, x, z, n)
    dress_walls(R, step_fix, FLOOR, 0.25)
    mark(R, [(3, 5, "melee"), (20, 6, "melee"), (11, 8, "skirmisher"), (2, 10, "ranged"), (19, 3, "ranged"), (12, 13, "melee")])
    R.door("west", 7, 5); R.door("east", 7, 5); R.door("north", 3, 5)
    return R


def vent_field(v=0):
    """The Vent Field (a trap room): a cave floor split by fissures where the deep heat comes up: flame vents set in the floor fire on a pulse,
    two at a time round the cave, and thin geothermal vents smoke between rock columns that are the cover; a terrace of dry rock round the north
    and east walls is safe. Doors: west, east (the terrace) and south. Variant b: the vents fire in a ring, all at once."""
    W, H, D = 21, 10, 21
    cells = paint(W, D, [("ell", 10, 10, 9.6, 9.6, "2"), ("rect", 1, 1, 19, 4, "3"), ("rect", 15, 1, 19, 19, "3"), ("rect", 17, 1, 19, 19, "4"),
                         ("rect", 1, 1, 19, 2, "4")])
    for (x, z), c in list(cells.items()):
        if c != "#" and ((x - 10) / 9.6) ** 2 + ((z - 10) / 9.6) ** 2 > 1: cells[(x, z)] = "#"
    for (x, z) in ((6, 9), (7, 9), (6, 10), (11, 14), (12, 14), (9, 6), (13, 9), (13, 10)): cells[(x, z)] = "#"   # rock columns
    R = cave(W, H, D, 506, v, cells, 6)
    vents = ((4, 12), (8, 12), (10, 9), (11, 11), (7, 15), (14, 13), (10, 16), (4, 7), (12, 6))
    for i, (x, z) in enumerate(vents):
        y = top(R, x, z) - 1
        R.set(x, y, z, HAD + "shooting_flame_trap", facing="up", triggered="false")
        R.pulse(x, y - 1, z, 80, 0 if v == 1 else (i // 2) * 20, 10)
    for (x, z) in ((5, 14), (9, 13), (12, 8), (3, 10)):
        y = top(R, x, z)
        if y: R.set(x, y, z, X + "geothermal_vent_thin")
    drums(R, [(17, 3), (18, 3), (18, 4)]); spill(R, 16, 15, 1, R.v)
    for (x, z, n) in ((8, 8, 1), (12, 12, 2)): drip(R, x, z, n)
    dress_walls(R, cells, FLOOR, 0.3)
    mark(R, [(9, 10, "melee"), (5, 16, "melee"), (13, 15, "skirmisher"), (17, 10, "ranged"), (10, 3, "ranged"), (3, 5, "melee")])
    R.door("west", 10, 2); R.door("east", 10, 4); R.door("south", 10, 2)
    return R

def chasm_volume(R, cx, cz, bands):
    """A chasm carved by hand: for each band (y0, y1, rx, rz) the air between y0 and y1 inside that ellipse; rock everywhere else."""
    for (y0, y1, rx, rz) in bands:
        for x in range(1, R.sx - 1):
            for z in range(1, R.sz - 1):
                if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1:
                    for y in range(y0, y1 + 1): R.air(x, y, z)


def apartment_chasm(v=0):
    """The Apartment Chasm (vertical): a block of flats that fell into a chasm and stands on its foot at the bottom, three storeys and a roof,
    its walls broken open to the cave. Its own stairs climb inside it, a flight up each storey on alternate sides; a plate bridge reaches its
    second floor from a ledge on the west wall; its roof meets a rock shelf along the north wall. Doors: the chasm floor (south), the west
    ledge (west), the north shelf (north). Variant b: the second floor has a hole fallen through it and the bridge has lost its middle plates."""
    R = Room(19, 30, 19, 507, v, TOX); R.shell()
    chasm_volume(R, 9, 9, [(2, 9, 8.6, 8.6), (10, 18, 8.2, 8.6), (19, 28, 8.6, 8.0)])
    for x in range(1, 18):
        for z in range(1, 18):
            if R.is_air(x, 2, z): R.set(x, 1, z, ROCK)
    # the ledge on the west wall (top 7) and the shelf on the north wall (top 19): rock built out of the wall
    for x in range(1, 4):
        for z in range(6, 13):
            for y in range(2, 8): R.set(x, y, z, ROCK)
    for x in range(2, 17):
        for z in range(1, 4):
            for y in range(14, 20): R.set(x, y, z, ROCK)
    # the building: x 5-13, z 5-13, floors at 1, 7, 13, roof at 19
    for y in (7, 13, 19):
        for x in range(5, 14):
            for z in range(5, 14): R.set(x, y, z, "smooth_stone" if (x + z) % 3 else "polished_andesite")
    for x in range(5, 14):
        for z in range(5, 14):
            if not (x in (5, 13) or z in (5, 13)): continue
            for y in range(2, 19):
                if y in (7, 13): continue
                if x in (5, 13) and z in (5, 13): R.set(x, y, z, "smooth_stone")                     # the corner piers
                else: R.mix(x, y, z, [("stone_bricks", 5), ("cracked_stone_bricks", 4), ("smooth_stone", 1)])
    # broken open to the cave: the walls fallen away in places on every storey, windows of copper where they stand
    for (x0, x1, z0, z1, y0, y1) in ((5, 5, 7, 11, 8, 11), (8, 11, 13, 13, 2, 5), (13, 13, 8, 10, 14, 17), (7, 10, 5, 5, 14, 18), (5, 5, 9, 11, 2, 4),
                                     (13, 13, 6, 8, 8, 10), (9, 11, 13, 13, 14, 16)):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in range(y0, y1 + 1): R.air(x, y, z)
    for (x, y, z) in ((5, 9, 6), (13, 4, 11), (8, 16, 13), (13, 15, 6)): R.set(x, y, z, "waxed_oxidized_copper")
    # the stairs inside: holes in each floor over the flight's upper steps, then the flight
    for z in range(8, 13):
        for x in (6, 7): R.air(x, 7, z)
    R.flight(6, 12, "north", 1, 7, width=2, name="stone_brick_stairs")
    for z in range(6, 11):
        for x in (11, 12): R.air(x, 13, z)
    R.flight(12, 6, "south", 7, 13, width=2, name="stone_brick_stairs")
    for x in range(7, 12):
        for z in (6, 7): R.air(x, 19, z)
    R.flight(7, 6, "east", 13, 19, width=2, name="stone_brick_stairs")
    if v == 1:
        for (x, z) in ((9, 10), (10, 10), (9, 11)): R.air(x, 7, z)
    # the bridge from the west ledge to the second floor's broken west wall, and the roof's join to the north shelf
    bridge = [(4, z) for z in (8, 9, 10)]
    for (x, z) in bridge:
        if v == 0 or z != 9: R.set(x, 7, z, X + "rusty_scrap_metal_plate")
    for x in range(6, 13): R.set(x, 19, 4, X + "rusty_scrap_metal_plate")
    for (x, z) in ((5, 4), (13, 4)): R.set(x, 20, z, X + "rusty_rebar")
    # inside: what the flats held
    for (x, y, z, b) in ((7, 8, 11, X + "metal_barrel"), (11, 8, 8, "smoker"), (10, 14, 11, X + "waste_drum"), (6, 14, 11, "crafting_table")):
        if not R.is_air(x, y, z) or R.is_air(x, y - 1, z): continue
        if "barrel" in b or "drum" in b: R.set(x, y, z, b, facing="up")
        else: R.set(x, y, z, b)
    # the cave: rubble fallen from the storeys, waste, the uranium in the walls
    for (x, z) in ((3, 15), (15, 4), (15, 15)): spill(R, x, z, 1, R.v)
    for (x, y, z) in ((2, 1, 14), (16, 1, 4), (16, 1, 14)): R.set(x, y + 1, z, "cobblestone")
    for (x, y, z) in ((1, 12, 15), (17, 22, 9), (9, 25, 17), (1, 24, 6)):
        if not R.is_air(x, y, z): R.set(x, y, z, X + "radrock_uranium_ore")
    for (x, z, n) in ((3, 4, 3), (15, 12, 2), (15, 6, 4)): drip(R, x, z, n)
    mark(R, [(3, 16, "melee"), (15, 15, "melee"), (9, 9, "skirmisher"), (10, 10, "ranged"), (2, 9, "ranged"), (8, 2, "ranged"), (10, 15, "melee")])
    R.door("south", 9, 1); R.door("west", 9, 7); R.door("north", 9, 19)
    return R


def lab_office(v=0):
    """The Lab Office (small): a surviving office of the old works, dug out of the rock: cinder-block walls, two desks with their papers, a bench
    of jars and a sink, filing cabinets, a hazard locker; an observation booth two steps up at the back looks out through a copper window.
    Doors: west and south. Variant b: the office has been ransacked: the cabinets stand open and the desk is overturned."""
    R = Room(15, 8, 13, 508, v, TOX); R.shell()
    R.carve(1, 2, 1, 13, 5, 11)
    for x in range(1, 14):
        for z in range(1, 12): R.set(x, 1, z, "smooth_stone" if (x + z) % 2 else "polished_andesite")
    for x in range(1, 14):
        for z in (1, 11): 
            for y in range(2, 6): R.set(x, y, z, X + "cinder_block")
    for z in range(1, 12):
        for x in (1, 13):
            for y in range(2, 6): R.set(x, y, z, X + "cinder_block")
    # the observation booth: a raised floor at the north (two steps), its window
    R.platform(2, 2, 12, 4, 2, top="polished_andesite", base="smooth_stone", rail=False)
    for x in (4, 9): R.set(x, 2, 5, "andesite_stairs", facing="north")                           # the booth's two steps
    R.set(6, 3, 2, "lectern", facing="south")                                                    # the observer's log
    R.set(7, 4, 1, "waxed_oxidized_copper"); R.set(6, 4, 1, "waxed_oxidized_copper")
    # desks, jars, cabinets
    for (x, z) in ((4, 8), (9, 8)):
        if v == 0: R.set(x, 2, z, X + "cinder_block_slab", type="top"); R.set(x + 1, 2, z, X + "cinder_block_slab", type="top"); R.set(x, 2, z + 1, "andesite_stairs", facing="north")
        else: R.set(x, 2, z, X + "cinder_block_slab", type="bottom")
    if v == 0: dec.prop(R, 4, 3, 8, "supplementaries:book_pile_horizontal", facing="north")
    for x in (11, 12): R.set(x, 2, 10, X + "cinder_block_slab", type="top")
    for (x, j) in ((11, "jar"), (12, "jar_tinted")): dec.prop(R, x, 3, 10, "supplementaries:" + j)
    for z in (6, 7, 8): R.set(12, 2, z, "farmersdelight:spruce_cabinet", facing="west", open=str(v == 1).lower())
    R.set(2, 2, 10, "iron_block")                                                                # the hazard locker
    R.set(2, 3, 10, "iron_trapdoor", facing="east", half="bottom", open="false")
    # the booth's glazed front, its door gap by each step
    for x in range(2, 13):
        if x in (4, 9): continue
        if x in (2, 12): R.set(x, 3, 5, X + "cinder_block_wall")
        else: R.set(x, 3, 5, "glass_pane", east="true", west="true")
    for x in range(2, 13): R.set(x, 5, 5, X + "cinder_block_slab", type="top")
    # the lab bench down the middle: cinder slabs on a cabinet base, the sample oven at its end, a tray of jars
    for x in range(5, 9): R.set(x, 2, 7, X + "cinder_block_slab", type="top")
    R.set(9, 2, 7, X + ("nuclear_furnace" if v == 0 else "cinder_block"))
    for x in (5, 7): dec.prop(R, x, 3, 7, "supplementaries:jar")
    dec.prop(R, 6, 3, 7, "supplementaries:hourglass")
    # the wall: a blackboard of figures, warning plates, the filing barrels
    R.set(7, 4, 11, "supplementaries:blackboard", facing="north")
    for (x, y, z) in ((1, 4, 7), (13, 4, 8)): R.set(x, y, z, X + "hazmat_warning_block")      # warning plates set in the walls
    for z in (8, 9): R.set(1, 2, z, X + "metal_barrel", facing="east")
    spill(R, 3, 9, 1, R.v)
    for (x, y, z, w) in ((3, 2, 7, "melee"), (10, 2, 9, "melee"), (7, 3, 3, "ranged"), (6, 2, 9, "support")): R.marker(x, y, z, w)
    R.door("west", 7, 1); R.door("south", 7, 1)
    return R

def reactor_well(v=0):
    """The Reactor Well (vertical): the shaft the old works sank round its reactor. The core stands in a moat of acid at the foot, a column of
    furnace components bound by uranium rods and scaffolding; plate decks run round the shaft wall at three heights, and a cinder-block flight
    climbs to each one along a different wall (west, north, east), the deck giving way to the flight where it runs; a spoke from the first deck
    reaches the core's control desk. Doors: the foot (south), the first deck (west), the top deck (north). Variant b: the core has split and the
    moat has spread under the spoke."""
    R = Room(17, 28, 17, 509, v, TOX); R.shell()
    R.carve(1, 2, 1, 15, 26, 15)
    for x in range(1, 16):
        for z in range(1, 16): R.set(x, 1, z, ROCK)
    ring = lambda x, z: x <= 3 or x >= 13 or z <= 3 or z >= 13                                 # three wide: a flight on the outer two rows leaves a way past it
    gaps = {7: {(x, z) for x in (1, 2) for z in range(8, 14)}, 13: {(x, z) for x in range(8, 14) for z in (1, 2)}, 19: {(x, z) for x in (14, 15) for z in range(8, 14)}}
    for y, gap in gaps.items():
        for x in range(1, 16):
            for z in range(1, 16):
                if ring(x, z) and (x, z) not in gap: R.set(x, y, z, X + "rusty_scrap_metal_plate")
    R.flight(1, 13, "north", 1, 7, width=2, name=X + "cinder_block_stairs")
    R.flight(8, 1, "east", 7, 13, width=2, solid=False, name=X + "cinder_block_stairs")
    R.flight(15, 8, "south", 13, 19, width=2, solid=False, name=X + "cinder_block_stairs")
    # rebar posts along the decks' inner edges, every third, clear of the way past each flight
    for y, gap in gaps.items():
        near = {(x + dx, z + dz) for (x, z) in gap for dx in (-1, 0, 1) for dz in (-1, 0, 1)}
        for a in range(4, 13, 3):
            for (x, z) in ((a, 3), (a, 13), (3, a), (13, a)):
                if (x, z) not in near and R.get(x, y, z).endswith("plate") and R.is_air(x, y + 1, z): R.set(x, y + 1, z, X + "rusty_rebar")
    # the moat and the core
    for x in range(4, 13):
        for z in range(4, 13):
            if 6 <= x <= 10 and 6 <= z <= 10: continue
            if v == 0 and not (5 <= x <= 11 and 5 <= z <= 11): continue
            R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    for x in range(7, 10):
        for z in range(7, 10):
            for y in range(2, 17):
                if v == 1 and x == 8 and 9 <= y <= 12: continue
                R.set(x, y, z, X + "nuclear_furnace_component" if (x + z) % 2 == 0 else X + "rusty_scrap_metal")
    for (x, z) in ((6, 6), (10, 6), (6, 10), (10, 10)):
        for y in range(2, 15): R.set(x, y, z, X + "uranium_rod", axis="y")
    for (x, z) in ((7, 6), (9, 10)):
        for y in range(2, 16, 3): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    R.set(8, 17, 8, X + ("nuclear_siren" if v == 0 else "rusty_scrap_metal"))                  # the alarm on the core's crown
    # the spoke from the first deck's north side to the control desk at the core
    for z in range(3, 7): R.set(8, 7, z, X + "rusty_scrap_metal_plate")
    R.set(7, 8, 5, X + "cinder_block_slab", type="top"); R.set(9, 8, 5, "lever", face="floor", facing="north", powered="false")
    # the decks' stores
    drums(R, [(13, 13), (14, 12)])
    for (x, y, z) in ((1, 8, 2), (15, 14, 15), (2, 20, 14)): R.set(x, y, z, X + "metal_barrel", facing="up")
    for (x, z, r) in ((2, 3, 1), (14, 3, 1)): spill(R, x, z, r, R.v)
    for (x, y, z) in ((0, 10, 6), (16, 16, 10), (5, 23, 0), (16, 24, 4)): R.set(x, y, z, X + "radrock_uranium_ore")
    mark(R, [(3, 3, "melee"), (13, 13, "melee"), (2, 5, "ranged"), (11, 2, "ranged"), (14, 5, "skirmisher"), (4, 14, "ranged"), (12, 14, "flyer")])
    for (x, y, z, w) in ((4, 8, 2, "ranged"), (12, 14, 14, "melee"), (3, 20, 15, "ranged")): R.marker(x, y, z, w)
    R.door("south", 8, 1); R.door("west", 4, 7); R.door("north", 4, 19)
    return R


def locker_room(v=0):
    """The Locker Room (small): where the works' shift changed. Rows of lockers (barrels shut in a cinder frame) down both walls, benches between
    them, a shower stall at the back under rusted heads behind a half-wall, and the foreman's mezzanine over it on scaffold legs, a flight up to
    it. Doors: west and east. Variant b: the lockers have been forced open and a drum has leaked across the floor."""
    R = Room(13, 9, 15, 510, v, TOX); R.shell()
    R.carve(1, 2, 1, 11, 7, 13)
    for x in range(1, 12):
        for z in range(1, 14): R.set(x, 1, z, "smooth_stone" if (x + z) % 2 else "polished_andesite")
    for x in range(1, 12):
        for z in (1, 13):
            for y in range(2, 8): R.set(x, y, z, X + "cinder_block")
    for z in range(1, 14):
        for x in (1, 11):
            for y in range(2, 8): R.set(x, y, z, X + "cinder_block")
    for z in range(2, 9):                                                                        # the lockers, two high, in their frame
        if z == 5: continue
        for (x, f) in ((2, "east"), (10, "west")):
            for y in (2, 3): R.set(x, y, z, "barrel", facing=f, open=str(v == 1 and (z + y) % 3 == 0).lower())
            R.set(x, 4, z, X + "cinder_block_slab", type="bottom")
    for z in (3, 7): R.set(6, 2, z, X + "cinder_block_slab", type="bottom")                          # benches
    # the showers behind a half-wall, the mezzanine over them
    for x in range(2, 11):
        if x in (5, 6, 7): continue
        R.set(x, 2, 10, X + "cinder_block_wall")
    for x in (3, 6, 9):
        R.set(x, 7, 12, "chain", axis="y"); R.set(x, 1, 12, "iron_bars")
    for x in range(2, 11):
        for z in range(10, 13): R.set(x, 5, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((2, 10), (10, 10)):
        for y in (2, 3, 4): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    R.flight(9, 6, "south", 1, 5, width=1, name=X + "cinder_block_stairs")
    for x in range(2, 9, 2): R.set(x, 6, 10, X + "rusty_rebar")                                 # the mezzanine's rail posts
    R.set(3, 6, 12, X + "cinder_block_slab", type="top"); R.set(4, 6, 11, "andesite_stairs", facing="north")      # the foreman's desk and chair
    dec.prop(R, 3, 7, 12, "supplementaries:book_pile_horizontal", facing="south")
    if v == 1:
        R.set(7, 2, 6, X + "waste_drum", facing="east"); spill(R, 5, 6, 1, R.v)
    for (x, y, z, w) in ((4, 2, 4, "melee"), (8, 2, 8, "melee"), (5, 6, 11, "ranged"), (6, 2, 11, "support")): R.marker(x, y, z, w)
    R.door("west", 5, 1); R.door("east", 5, 1)
    return R


def tunnel_fork(v=0):
    """A tunnel fork (a passage): the tunnel splits round a pillar of rock and joins again; acid has eaten one side's floor."""
    W, H, D = 11, 8, 13
    cells = paint(W, D, [("ell", 5, 6, 4.6, 6.2, "2"), ("ell", 5, 6, 1.3, 2.6, "#")])
    for z in (0, 12): cells[(5, z)] = "2"
    R = cave(W, H, D, 511, v, cells, 4)
    stain(R, cells, FLOOR, [(3, 6)], 3)
    drip(R, 7, 4, 1); drip(R, 3, 9, 1)
    R.door("south", 5, 2); R.door("north", 5, 2)
    return R

ROOMS = {"acid_lake": (acid_lake, 2), "waste_dump": (waste_dump, 2), "bomb_crater": (bomb_crater, 2), "rising_sump": (rising_sump, 2),
         "crumble_gallery": (crumble_gallery, 2), "vent_field": (vent_field, 2),
         "apartment_chasm": (apartment_chasm, 2), "lab_office": (lab_office, 2),
         "reactor_well": (reactor_well, 2), "locker_room": (locker_room, 2), "tunnel_fork": (tunnel_fork, 1)}
CHECK = {"tunnel_fork": dict(show=("quiet", "flat"), max_open=1.0), "acid_lake": dict(max_open=0.35), "waste_dump": dict(max_open=0.3), "bomb_crater": dict(max_open=0.35)}


def make(name, fn, variants, draft=None, **chk):
    first = None
    for v in range(variants):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.15, **CHECK.get(name, {})})
