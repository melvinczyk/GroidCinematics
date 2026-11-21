"""Copper / flow_court_b: THE STAMPING MILL (35 x 13 x 35, gates W and E on z = 17). Miniboss court.
One row of three drop-stamps stands in the north half (the south row was stripped for scrap: bolt holes left flush in the floor, so the south is open fight floor, 17+ across): each a polished-deepslate bed with a die on it, four guide posts and a copper ram on an
iron-bar shaft from the roof. One ram is jammed halfway down, one dropped through its die and lies in bits. A catwalk of grate runs the north wall five up (stair at the north-west corner)
over the die racks and the coal bunker; the south wall has the quench trough (oxidised: it has leaked for years) and a bay of worn belts. A drive-shaft of copper pipe runs the roof.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_court_b.nbt. Run from GroidWorld/: python tools/rooms/copper_court_b.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 35
f(0, 0, 0, 34, 12, 34, DB); f(0, 1, 0, 34, 1, 34, PA)
air(E, 2, 2, 2, 32, 10, 32); f(2, 11, 2, 32, 11, 32, DT)
gate(E, "w", 17, N); gate(E, "e", 17, N)
# floor: tiled aisle on the gate axis, smooth-stone patches round the presses
f(2, 1, 16, 32, 1, 18, DT)
for (x, z) in ((6, 17), (11, 16), (23, 18), (29, 17), (17, 17)): s(x, 1, z, CDT)
for (x0, z0, x1, z1) in ((3, 3, 8, 7), (26, 27, 31, 32), (3, 27, 7, 31), (27, 3, 32, 6)): f(x0, 1, z0, x1, 1, z1, SM)
# pilasters on the long walls (z=2 north, z=32 south) at x = 8,14,20,26
for z in (2, 32):
    for x in (8, 14, 20, 26): f(x, 2, z, x, 9, z, PD); s(x, 10, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
# --- the presses: rows at z=9 and z=25, x = 9, 17, 25. bed 3x3, die, guide posts, ram
state = {(17, 9): "jam", (25, 9): "broken"}
for z in (9,):
    for x in (9, 17, 25):
        f(x - 1, 2, z - 1, x + 1, 2, z + 1, PD); s(x, 3, z, "anvil[facing=%s]" % ("north" if z == 9 else "south"))
        for dx in (-2, 2):
            for dz in (-2, 2): f(x + dx, 2, z + dz, x + dx, 9, z + dz, PD); s(x + dx, 9, z + dz, cu("cut_copper", 1))
        for (a, b) in ((-2, 0), (2, 0)): f(x + a, 6, z + b, x + a, 6, z + b, "iron_bars")
        k = state.get((x, z))
        if k == "broken":
            s(x, 3, z, "air"); f(x - 1, 2, z - 1, x + 1, 2, z + 1, CDB)
            for (dx, dz) in ((0, 0), (1, 0), (-1, 1)): s(x + dx, 3, z + dz, cu("copper_block", 2) if (dx + dz) % 2 else cu("cut_copper_slab", 2, "[type=bottom]"))
            s(x, 6, z, "air")
            continue
        top = 5 if k == "jam" else 8
        f(x, top + 1, z, x, 10, z, "iron_bars")                                   # shaft from the roof
        f(x - 1, top, z - 1, x + 1, top, z + 1, cu("copper_block", 1))            # the ram head
        s(x, top, z, cu("cut_copper", 2))
        for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(x + dx, top - 1, z + dz, cu("cut_copper_slab", 1, "[type=top]"))
# the south press row was stripped for scrap: only its bolt holes are left, flush in the floor
for x in (9, 17, 25):
    for (dx, dz) in ((-2, -2), (2, -2), (-2, 2), (2, 2)): s(x + dx, 1, 25 + dz, CDT)
    f(x - 1, 1, 24, x + 1, 1, 26, CDB)
# --- drive shaft: copper pipe along the roof over each press row, a cross-shaft, hung lamps on the aisle
for z in (9,): f(3, 10, z, 31, 10, z, cu("cut_copper", 2))
f(5, 10, 9, 5, 10, 14, cu("cut_copper", 1)); f(29, 10, 9, 29, 10, 14, cu("cut_copper", 1))
for x in (12, 22):
    for z in (14, 20): f(x, 10, z, x, 10, z, PD); hang(E, x, z, 10, 1)
# --- north catwalk at y=6 over the bays: grate deck z=3..4, posts, rails, stair up in the NW corner
for x in range(3, 32):
    for z in (3, 4): s(x, 6, z, GRATE)
    s(x, 7, 5, "iron_bars")
for x in (8, 14, 20, 26, 31): f(x, 2, 5, x, 5, 5, PDW)
# stair up the west end: five steps along z = 9..5 (x = 3,4), the top step flush with the deck at z=4
for i in range(5):
    z = 9 - i
    for x in (3, 4):
        s(x, 2 + i, z, PSTAIR + "[facing=north,half=bottom]")
        for y in range(2, 2 + i): s(x, y, z, PD)
for x in (3, 4): s(x, 7, 5, "air")
# --- north bays (face z=1): die racks, a coal bunker, a plate of oxidised copper
f(9, 2, 1, 13, 2, 1, "air");
for x in (9, 10, 11, 12, 13): s(x, 3, 1, "iron_bars") if False else None
for x in (9, 11, 13):
    s(x, 2, 2, cu("copper_block", 1)); s(x, 3, 2, cu("cut_copper_slab", 1, "[type=bottom]"))
f(15, 2, 2, 19, 3, 2, "coal_block"); f(16, 4, 2, 18, 4, 2, "coal_block"); s(17, 5, 2, "coal_block")
f(21, 2, 1, 25, 5, 1, cu("cut_copper", 3)); f(21, 2, 1, 25, 2, 1, cu("cut_copper", 2)); s(23, 4, 1, cu("cut_copper", 2))
for x in (27, 29, 31): f(x, 2, 1, x, 3, 1, "barrel[facing=south]") if False else s(x, 2, 2, "barrel[facing=up]")
# --- south wall (face z=33): the quench trough, belts, a plain bay
f(9, 2, 31, 13, 2, 31, cu("cut_copper", 3)); f(9, 3, 31, 13, 3, 31, "water_cauldron" if False else "air")
for x in (9, 10, 11, 12, 13): s(x, 2, 31, cu("cut_copper", 3)); s(x, 3, 31, "water_cauldron[level=3]") if x in (10, 12) else None
for x in (15, 16, 17, 18, 19): f(x, 2, 33, x, 7, 33, "iron_bars") if False else None
for x in (16, 18): f(x, 3, 33, x, 7, 33, EDB)
f(21, 2, 33, 25, 7, 33, cu("cut_copper", 1)); s(23, 5, 33, "redstone_lamp[lit=true]")
# --- the jammed ram has bent its guides: two cracked cells below it, and a small heap
for (x, z) in ((18, 10), (16, 8), (19, 9)): s(x, 2, z, CDB)
# the dross channel under the catwalk: lava in the floor row at z=3 from x=10 to 29 (floor row solid either side; kerb z=4; caps x=9 and x=30)
for x in range(9, 31):
    s(x, 1, 4, PD)
    s(x, 1, 3, PD if x in (9, 30) else "lava")
# spawn markers
markers(E, [(5, 2, 12, "white"), (29, 2, 12, "white"), (5, 2, 22, "light_gray"), (29, 2, 22, "light_gray"), (13, 2, 17, "black"), (21, 2, 17, "gray"), (13, 2, 6, "cyan"), (21, 2, 28, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
